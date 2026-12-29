package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.i18n.Messages;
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

    public synchronized void backfillMissingGroups(String householdGroupId, String shopGroupId) {
        database.backfillMissingGroup(Catalog.HOUSEHOLD, householdGroupId);
        database.backfillMissingGroup(Catalog.SHOP, shopGroupId);
    }

    public synchronized List<Item> allNewestFirst() {
        Catalog catalog = ActorContext.catalog();
        return database.findAllNewestFirst().stream()
                .filter(item -> item.getCatalog() == catalog)
                .filter(this::inCurrentGroup)
                .toList();
    }

    public synchronized Item requireItem(String itemId) {
        Item item = database.findItemById(itemId)
                .orElseThrow(() -> new IllegalArgumentException(Messages.get("error.item.notFound")));
        if (item.isDeleted() || item.getCatalog() != ActorContext.catalog() || !inCurrentGroup(item)) {
            throw new IllegalArgumentException(Messages.get("error.item.notFound"));
        }
        return item;
    }

    public synchronized void add(Item item) {
        Item catalogued = item.getCatalog() == ActorContext.catalog()
                ? item
                : item.withCatalog(ActorContext.catalog());
        Item stored = catalogued.getGroupId() == null
                ? catalogued.withGroupId(ActorContext.groupId())
                : catalogued;
        boolean duplicate = allNewestFirst().stream()
                .anyMatch(existing -> existing.sameNameAndLocation(stored.getName(), stored.getLocation()));
        if (duplicate) {
            throw new IllegalArgumentException(Messages.get("error.item.duplicate"));
        }
        database.inTransaction(() -> {
            database.insertItem(stored);
            if (stored.getQuantity().signum() > 0) {
                database.insertMovement(new StockMovement(
                        stored, MovementType.IN, stored.getQuantity(), Messages.get("movement.reason.add")));
            }
            syncShopping(stored);
        });
    }

    public synchronized Item update(String itemId, Item changes) {
        Item current = requireItem(itemId);
        boolean duplicate = allNewestFirst().stream()
                .filter(existing -> !existing.getId().equals(itemId))
                .anyMatch(existing -> existing.sameNameAndLocation(changes.getName(), changes.getLocation()));
        if (duplicate) {
            throw new IllegalArgumentException(Messages.get("error.item.duplicate"));
        }
        int cost = current.getCatalog() == Catalog.SHOP ? changes.getCostPrice() : 0;
        int sell = current.getCatalog() == Catalog.SHOP ? changes.getSellPrice() : 0;
        Item updated = current.withDetails(
                changes.getName(),
                changes.getCategory(),
                changes.getLocation(),
                changes.getUnit(),
                changes.getReorderThreshold(),
                changes.getExpiryDate(),
                changes.getNote(),
                cost,
                sell);
        database.inTransaction(() -> {
            database.updateItem(updated);
            syncShopping(updated);
        });
        return updated;
    }

    public synchronized void delete(String itemId) {
        Item item = requireItem(itemId);
        database.inTransaction(() -> {
            database.deleteShoppingByItemId(itemId);
            if (item.getCatalog() == Catalog.SHOP) {
                database.updateItem(item.withDeleted(true));
            } else {
                database.deleteItem(itemId);
            }
        });
    }

    public synchronized ShoppingItem addManualShopping(
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
            BigDecimal suggestedQty) {
        requirePositive(suggestedQty, Messages.get("error.shopping.suggested.positive"));
        Item item = ActorContext.catalog() == Catalog.SHOP
                ? Item.shop(name, category, location, unit, BigDecimal.ZERO, suggestedQty, null, null, 0, 0)
                : new Item(name, category, location, unit, BigDecimal.ZERO, suggestedQty, null, null);
        add(item);
        return shoppingList().stream()
                .filter(line -> line.getItemId().equals(item.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(Messages.get("error.shopping.notFound")));
    }

    public synchronized Item consume(String itemId, BigDecimal amount, String reason) {
        requirePositive(amount, Messages.get("error.stock.amount.positive"));
        Item item = requireItem(itemId);
        if (amount.compareTo(item.getQuantity()) > 0) {
            throw new IllegalArgumentException(Messages.get(
                    "error.stock.consume.exceeds",
                    item.getQuantity().toPlainString(),
                    item.getUnit().label()));
        }
        return applyChange(item, item.getQuantity().subtract(amount), MovementType.CONSUME, amount.negate(), reason);
    }

    public synchronized Item sell(String itemId, BigDecimal amount) {
        requirePositive(amount, Messages.get("error.stock.amount.positive"));
        Item item = requireItem(itemId);
        if (item.getCatalog() != Catalog.SHOP) {
            throw new IllegalArgumentException(Messages.get("error.item.notFound"));
        }
        if (amount.compareTo(item.getQuantity()) > 0) {
            throw new IllegalArgumentException(Messages.get(
                    "error.stock.sell.exceeds",
                    item.getQuantity().toPlainString(),
                    item.getUnit().label()));
        }
        return applyChange(item, item.getQuantity().subtract(amount), MovementType.SELL, amount.negate(), null);
    }

    public synchronized Item receive(String itemId, BigDecimal amount, String reason) {
        return receive(itemId, amount, reason, null, LocalDate.now(ZONE));
    }

    public synchronized Item receive(
            String itemId,
            BigDecimal amount,
            String reason,
            LocalDate newExpiry,
            LocalDate today) {
        requirePositive(amount, Messages.get("error.stock.receive.positive"));
        Item item = requireItem(itemId);
        LocalDate expiry = resolveRestockExpiry(item, newExpiry, today);
        Item updated = item.withStock(item.getQuantity().add(amount), expiry);
        database.inTransaction(() -> {
            database.updateStock(item.getId(), updated.getQuantity(), updated.getExpiryDate());
            database.insertMovement(new StockMovement(updated, MovementType.IN, amount, reason));
            syncShopping(updated);
        });
        return updated;
    }

    public synchronized Item adjustTo(String itemId, BigDecimal counted, String reason) {
        if (counted == null || counted.signum() < 0) {
            throw new IllegalArgumentException(Messages.get("error.stock.adjust.negative"));
        }
        Item item = requireItem(itemId);
        BigDecimal delta = counted.subtract(item.getQuantity());
        if (delta.signum() == 0) {
            throw new IllegalArgumentException(Messages.get("error.stock.adjust.same"));
        }
        return applyChange(item, counted, MovementType.ADJUST, delta, reason);
    }

    public synchronized Item discardExpired(String itemId, LocalDate today, String reason) {
        Item item = requireItem(itemId);
        if (ExpiryCalculator.status(item, today) != ExpiryStatus.EXPIRED) {
            throw new IllegalArgumentException(Messages.get("error.stock.discard.notExpired"));
        }
        if (item.getQuantity().signum() <= 0) {
            throw new IllegalArgumentException(Messages.get("error.stock.discard.empty"));
        }
        return applyChange(
                item,
                BigDecimal.ZERO,
                MovementType.DISCARD,
                item.getQuantity().negate(),
                reason == null || reason.isBlank() ? Messages.get("movement.reason.discard") : reason);
    }

    public synchronized Item waste(String itemId, BigDecimal amount, String reason) {
        requirePositive(amount, Messages.get("error.stock.amount.positive"));
        Item item = requireItem(itemId);
        if (item.getCatalog() != Catalog.SHOP) {
            throw new IllegalArgumentException(Messages.get("error.item.notFound"));
        }
        if (amount.compareTo(item.getQuantity()) > 0) {
            throw new IllegalArgumentException(Messages.get(
                    "error.stock.waste.exceeds",
                    item.getQuantity().toPlainString(),
                    item.getUnit().label()));
        }
        return applyChange(
                item,
                item.getQuantity().subtract(amount),
                MovementType.DISCARD,
                amount.negate(),
                reason);
    }

    public synchronized List<ShoppingItem> shoppingList() {
        Map<String, Item> visible = itemsById();
        database.inTransaction(() -> {
            for (Item item : allNewestFirst()) {
                syncShopping(item);
            }
        });
        return database.findAllShopping().stream()
                .filter(line -> visible.containsKey(line.getItemId()))
                .toList();
    }

    public synchronized void markPurchased(String shoppingId, boolean purchased) {
        ShoppingItem line = requireShopping(shoppingId);
        if (purchased) {
            if (line.getStatus() == ShoppingStatus.PURCHASED) {
                return;
            }
            database.updateShopping(line.markPurchased(Instant.now(), ActorContext.current()));
            return;
        }
        if (line.getStatus() == ShoppingStatus.OPEN) {
            return;
        }
        database.updateShopping(line.reopen());
    }

    public synchronized Item receivePurchased(String shoppingId, BigDecimal receivedQty) {
        return receivePurchased(shoppingId, receivedQty, null, LocalDate.now(ZONE));
    }

    public synchronized Item receivePurchased(
            String shoppingId,
            BigDecimal receivedQty,
            LocalDate newExpiry,
            LocalDate today) {
        requirePositive(receivedQty, Messages.get("error.stock.receive.positive"));
        ShoppingItem line = requireShopping(shoppingId);
        if (line.getStatus() != ShoppingStatus.PURCHASED) {
            throw new IllegalArgumentException(Messages.get("error.shopping.receive.notPurchased"));
        }
        Item item = requireItem(line.getItemId());
        LocalDate expiry = resolveRestockExpiry(item, newExpiry, today);
        Item updated = item.withStock(item.getQuantity().add(receivedQty), expiry);
        database.inTransaction(() -> {
            database.updateStock(item.getId(), updated.getQuantity(), updated.getExpiryDate());
            database.insertMovement(new StockMovement(
                    updated, MovementType.IN, receivedQty, Messages.get("movement.reason.receiveShopping")));
            database.deleteShoppingById(shoppingId);
            syncShopping(updated);
        });
        return updated;
    }

    public synchronized List<WasteLine> wasteReport(YearMonth month) {
        Map<String, WasteLine> grouped = new LinkedHashMap<>();
        for (StockMovement movement : database.findMovementsByType(MovementType.DISCARD)) {
            if (movement.getCatalog() != Catalog.HOUSEHOLD || !movementInCurrentGroup(movement)) {
                continue;
            }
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

    public synchronized List<ShopMonthLine> shopMonthReport(YearMonth month) {
        Instant monthEnd = month.atEndOfMonth().atTime(23, 59, 59, 999_000_000).atZone(ZONE).toInstant();
        YearMonth currentMonth = YearMonth.now(ZONE);
        Map<String, List<StockMovement>> byItem = new LinkedHashMap<>();
        for (StockMovement movement : database.findAllMovements()) {
            if (movement.getCatalog() != Catalog.SHOP || !movementInCurrentGroup(movement)) {
                continue;
            }
            byItem.computeIfAbsent(movement.getItemId(), key -> new ArrayList<>()).add(movement);
        }
        List<ShopMonthLine> lines = new ArrayList<>();
        for (Item item : database.findAllIncludingDeleted()) {
            if (item.getCatalog() != Catalog.SHOP || !inCurrentGroup(item)) {
                continue;
            }
            List<StockMovement> movements = byItem.getOrDefault(item.getId(), List.of());
            boolean activity = movements.stream().anyMatch(movement -> inMonth(movement, month)
                    && (movement.getType() == MovementType.CONSUME
                    || movement.getType() == MovementType.SELL
                    || movement.getType() == MovementType.DISCARD));
            if (item.isDeleted() && !activity) {
                continue;
            }
            BigDecimal sold = BigDecimal.ZERO;
            BigDecimal consumed = BigDecimal.ZERO;
            BigDecimal wasted = BigDecimal.ZERO;
            long revenue = 0;
            long cogs = 0;
            BigDecimal closingFromMoves = BigDecimal.ZERO;
            for (StockMovement movement : movements) {
                Instant at = movement.getCreatedAt();
                if (!at.isAfter(monthEnd)) {
                    closingFromMoves = closingFromMoves.add(movement.getQuantityDelta());
                }
                if (!inMonth(movement, month)) {
                    continue;
                }
                BigDecimal qty = movement.getQuantityDelta().abs();
                if (movement.getType() == MovementType.SELL) {
                    sold = sold.add(qty);
                    int sell = movement.getUnitSellPrice() == null ? 0 : movement.getUnitSellPrice();
                    int cost = movement.getUnitCostPrice() == null ? 0 : movement.getUnitCostPrice();
                    revenue += qty.multiply(BigDecimal.valueOf(sell)).longValue();
                    cogs += qty.multiply(BigDecimal.valueOf(cost)).longValue();
                } else if (movement.getType() == MovementType.CONSUME) {
                    consumed = consumed.add(qty);
                } else if (movement.getType() == MovementType.DISCARD) {
                    wasted = wasted.add(qty);
                }
            }
            BigDecimal closing;
            if (item.isDeleted()) {
                closing = BigDecimal.ZERO;
            } else if (month.equals(currentMonth)) {
                closing = item.getQuantity();
            } else {
                closing = closingFromMoves.max(BigDecimal.ZERO);
            }
            lines.add(new ShopMonthLine(
                    item.getId(),
                    item.getName(),
                    item.getUnit(),
                    item.isDeleted(),
                    closing,
                    sold,
                    consumed,
                    wasted,
                    revenue,
                    cogs));
        }
        return lines;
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

    private ShoppingItem requireShopping(String shoppingId) {
        ShoppingItem line = database.findShoppingById(shoppingId)
                .orElseThrow(() -> new IllegalArgumentException(Messages.get("error.shopping.notFound")));
        requireItem(line.getItemId());
        return line;
    }

    private Map<String, Item> itemsById() {
        Map<String, Item> items = new LinkedHashMap<>();
        for (Item item : allNewestFirst()) {
            items.put(item.getId(), item);
        }
        return items;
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

    private static boolean inMonth(StockMovement movement, YearMonth month) {
        return YearMonth.from(movement.getCreatedAt().atZone(ZONE)).equals(month);
    }

    private static LocalDate resolveRestockExpiry(Item item, LocalDate newExpiry, LocalDate today) {
        boolean expired = ExpiryCalculator.status(item, today) == ExpiryStatus.EXPIRED;
        if (expired && newExpiry == null) {
            throw new IllegalArgumentException(Messages.get("error.stock.expiry.required"));
        }
        if (newExpiry != null && newExpiry.isBefore(today)) {
            throw new IllegalArgumentException(Messages.get("error.stock.expiry.past"));
        }
        return newExpiry != null ? newExpiry : item.getExpiryDate();
    }

    private static void requirePositive(BigDecimal amount, String message) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    private boolean inCurrentGroup(Item item) {
        return TenantGroups.itemInCurrentGroup(item.getGroupId(), item.getCatalog());
    }

    private boolean movementInCurrentGroup(StockMovement movement) {
        return TenantGroups.itemInCurrentGroup(movement.getGroupId(), movement.getCatalog());
    }
}
