package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.persistence.PantryDatabase;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kho đọc/ghi SQLite: món, điều chỉnh tồn, đi chợ, báo cáo hao hụt.
 *
 * <p>Mọi method public đều {@code synchronized}: web có nhiều thread request
 * nhưng cả kho chỉ giữ một JDBC Connection, và transaction trên Connection đó
 * không được để hai thread chen nhau.
 */
public final class ItemStore implements AutoCloseable {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final PantryDatabase database;

    private ItemStore(PantryDatabase database) {
        this.database = database;
    }

    public static ItemStore open(Path dbFile) {
        return new ItemStore(PantryDatabase.open(dbFile));
    }

    public synchronized List<Item> allNewestFirst() {
        return database.findAllNewestFirst();
    }

    public synchronized Item requireItem(String itemId) {
        return database.findItemById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy món."));
    }

    public synchronized void add(Item item) {
        boolean duplicate = allNewestFirst().stream()
                .anyMatch(existing -> existing.sameNameAndLocation(item.getName(), item.getLocation()));
        if (duplicate) {
            throw new IllegalArgumentException("Tên món đã tồn tại ở vị trí này.");
        }
        database.inTransaction(() -> {
            database.insertItem(item);
            if (item.getQuantity().signum() > 0) {
                database.insertMovement(new StockMovement(item, MovementType.IN, item.getQuantity(), "Thêm món"));
            }
            syncShopping(item);
        });
    }

    public synchronized Item consume(String itemId, BigDecimal amount, String reason) {
        requirePositive(amount, "Số lượng phải lớn hơn 0.");
        Item item = requireItem(itemId);
        if (amount.compareTo(item.getQuantity()) > 0) {
            throw new IllegalArgumentException(
                    "Số lượng tiêu dùng vượt tồn hiện tại (còn "
                            + item.getQuantity().toPlainString() + " " + item.getUnit().label() + ").");
        }
        return applyChange(item, item.getQuantity().subtract(amount), MovementType.CONSUME, amount.negate(), reason);
    }

    public synchronized Item receive(String itemId, BigDecimal amount, String reason) {
        requirePositive(amount, "Số lượng nhập phải lớn hơn 0.");
        Item item = requireItem(itemId);
        return applyChange(item, item.getQuantity().add(amount), MovementType.IN, amount, reason);
    }

    public synchronized Item adjustTo(String itemId, BigDecimal counted, String reason) {
        if (counted == null || counted.signum() < 0) {
            throw new IllegalArgumentException("Tồn kiểm kê phải lớn hơn hoặc bằng 0.");
        }
        Item item = requireItem(itemId);
        BigDecimal delta = counted.subtract(item.getQuantity());
        if (delta.signum() == 0) {
            throw new IllegalArgumentException("Tồn kiểm kê trùng tồn hiện tại.");
        }
        return applyChange(item, counted, MovementType.ADJUST, delta, reason);
    }

    public synchronized Item discardExpired(String itemId, LocalDate today, String reason) {
        Item item = requireItem(itemId);
        if (ExpiryCalculator.status(item, today) != ExpiryStatus.EXPIRED) {
            throw new IllegalArgumentException("Chỉ bỏ món đã hết hạn.");
        }
        if (item.getQuantity().signum() <= 0) {
            throw new IllegalArgumentException("Món này không còn tồn để bỏ.");
        }
        return applyChange(
                item,
                BigDecimal.ZERO,
                MovementType.DISCARD,
                item.getQuantity().negate(),
                reason == null || reason.isBlank() ? "Bỏ hết hạn" : reason);
    }

    public synchronized List<ShoppingItem> shoppingList() {
        database.inTransaction(() -> {
            for (Item item : allNewestFirst()) {
                syncShopping(item);
            }
        });
        return database.findAllShopping();
    }

    public synchronized void markPurchased(String shoppingId, boolean purchased) {
        ShoppingItem line = database.findShoppingById(shoppingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dòng đi chợ."));
        if (purchased) {
            if (line.getStatus() == ShoppingStatus.PURCHASED) {
                return;
            }
            database.updateShopping(line.markPurchased(Instant.now(), StockMovement.CONSOLE_ACTOR));
            return;
        }
        if (line.getStatus() == ShoppingStatus.OPEN) {
            return;
        }
        database.updateShopping(line.reopen());
    }

    public synchronized Item receivePurchased(String shoppingId, BigDecimal receivedQty) {
        requirePositive(receivedQty, "Số lượng nhập phải lớn hơn 0.");
        ShoppingItem line = database.findShoppingById(shoppingId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy dòng đi chợ."));
        if (line.getStatus() != ShoppingStatus.PURCHASED) {
            throw new IllegalArgumentException("Chỉ nhập kho dòng đã tick Đã mua.");
        }
        Item item = requireItem(line.getItemId());
        Item updated = item.withQuantity(item.getQuantity().add(receivedQty));
        database.inTransaction(() -> {
            database.updateQuantity(item.getId(), updated.getQuantity());
            database.insertMovement(new StockMovement(
                    updated, MovementType.IN, receivedQty, "Nhập kho sau đi chợ"));
            database.deleteShoppingById(shoppingId);
            syncShopping(updated);
        });
        return updated;
    }

    public synchronized List<WasteLine> wasteReport(YearMonth month) {
        Map<String, WasteLine> grouped = new LinkedHashMap<>();
        for (StockMovement movement : database.findMovementsByType(MovementType.DISCARD)) {
            YearMonth movementMonth = YearMonth.from(movement.getCreatedAt().atZone(ZONE));
            if (!movementMonth.equals(month)) {
                continue;
            }
            BigDecimal qty = movement.getQuantityDelta().abs();
            WasteLine current = grouped.get(movement.getItemId());
            if (current == null) {
                grouped.put(
                        movement.getItemId(),
                        new WasteLine(movement.getItemName(), movement.getUnit(), 1, qty));
            } else {
                grouped.put(
                        movement.getItemId(),
                        new WasteLine(
                                current.getItemName(),
                                current.getUnit(),
                                current.getDiscardCount() + 1,
                                current.getDiscardedQty().add(qty)));
            }
        }
        return new ArrayList<>(grouped.values());
    }

    public synchronized List<Item> soon(LocalDate today) {
        return alerts(today, ExpiryStatus.SOON);
    }

    public synchronized List<Item> expired(LocalDate today) {
        return alerts(today, ExpiryStatus.EXPIRED);
    }

    @Override
    public synchronized void close() {
        database.close();
    }

    private Item applyChange(
            Item item,
            BigDecimal newQuantity,
            MovementType type,
            BigDecimal delta,
            String reason) {
        Item updated = item.withQuantity(newQuantity);
        database.inTransaction(() -> {
            database.updateQuantity(item.getId(), updated.getQuantity());
            database.insertMovement(new StockMovement(updated, type, delta, reason));
            syncShopping(updated);
        });
        return updated;
    }

    private void syncShopping(Item item) {
        if (item.belowOrAtThreshold()) {
            if (!database.hasActiveShoppingForItem(item.getId())) {
                database.insertShopping(new ShoppingItem(item.getId(), item.suggestedBuyQty()));
            }
            return;
        }
        database.deleteOpenShoppingByItemId(item.getId());
    }

    private List<Item> alerts(LocalDate today, ExpiryStatus wanted) {
        return allNewestFirst().stream()
                .filter(item -> ExpiryCalculator.isAlert(item, today))
                .filter(item -> ExpiryCalculator.status(item, today) == wanted)
                .sorted(Comparator.comparing(Item::getExpiryDate).thenComparing(Item::getName))
                .toList();
    }

    private static void requirePositive(BigDecimal amount, String message) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(message);
        }
    }
}
