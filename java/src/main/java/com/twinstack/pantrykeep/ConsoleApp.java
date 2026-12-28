package com.twinstack.pantrykeep;

import com.twinstack.pantrykeep.domain.ExpiryCalculator;
import com.twinstack.pantrykeep.domain.ExpiryStatus;
import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemCategory;
import com.twinstack.pantrykeep.domain.ItemLocation;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.ItemUnit;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import com.twinstack.pantrykeep.domain.WasteLine;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public final class ConsoleApp {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Path DB_FILE = Path.of("data", "pantry.db");
    private static final DateTimeFormatter DATE_UI =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_ISO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter MONTH_UI =
            DateTimeFormatter.ofPattern("MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        try (ItemStore store = ItemStore.open(DB_FILE)) {
            loop(store);
        } catch (IllegalStateException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void loop(ItemStore store) {
        while (true) {
            printMenu();
            String line = readLine("Chọn: ");
            if (line == null) {
                return;
            }
            try {
                switch (line.trim()) {
                    case "1" -> addItem(store);
                    case "2" -> listItems(store);
                    case "3" -> listExpiry(store);
                    case "4" -> adjustStock(store);
                    case "5" -> shoppingMenu(store);
                    case "6" -> wasteReport(store);
                    case "0" -> {
                        System.out.println("Tạm biệt.");
                        return;
                    }
                    default -> System.out.println("Hãy nhập 0–6.");
                }
            } catch (IllegalStateException ex) {
                System.out.println(ex.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("PantryKeep");
        System.out.println("1. Thêm món");
        System.out.println("2. Xem kho");
        System.out.println("3. Xem hạn dùng (3 ngày)");
        System.out.println("4. Điều chỉnh tồn");
        System.out.println("5. Đi chợ");
        System.out.println("6. Báo cáo hao hụt");
        System.out.println("0. Thoát");
    }

    private void addItem(ItemStore store) {
        try {
            String name = readRequired("Tên: ");
            if (name.isBlank()) {
                throw new IllegalArgumentException("Tên món không được để trống.");
            }
            ItemCategory category = readEnum("Nhóm", ItemCategory.values(), ItemCategory::label);
            ItemLocation location = readEnum("Vị trí", ItemLocation.values(), ItemLocation::label);
            ItemUnit unit = readEnum("Đơn vị", ItemUnit.values(), ItemUnit::label);
            BigDecimal quantity = readDecimal("Số lượng: ");
            BigDecimal threshold = readDecimal("Ngưỡng đi chợ: ");
            LocalDate expiry = readOptionalDate("Hạn dùng (DD/MM/YYYY, Enter để bỏ trống): ");
            String note = readLine("Ghi chú (Enter để bỏ trống): ");

            Item item = new Item(name, category, location, unit, quantity, threshold, expiry, note);
            store.add(item);
            System.out.println("Đã thêm. id=" + item.getId());
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void listItems(ItemStore store) {
        List<Item> items = store.allNewestFirst();
        if (items.isEmpty()) {
            System.out.println("Kho đang trống.");
            return;
        }
        LocalDate today = today();
        for (Item item : items) {
            System.out.println(formatItem(item, today));
        }
    }

    private void listExpiry(ItemStore store) {
        LocalDate today = today();
        List<Item> soon = store.soon(today);
        List<Item> expired = store.expired(today);

        System.out.println("Sắp hết hạn (" + ExpiryCalculator.SOON_DAYS + " ngày) — hôm nay "
                + today.format(DATE_UI));
        printAlertGroup(soon, today);
        System.out.println("Đã hết hạn");
        printAlertGroup(expired, today);
    }

    private void adjustStock(ItemStore store) {
        try {
            Item item = pickItem(store);
            if (item == null) {
                return;
            }
            LocalDate today = today();
            System.out.println("Đang chọn: " + formatItem(item, today));
            System.out.println("Loại điều chỉnh:");
            System.out.println("  1. Tiêu dùng");
            System.out.println("  2. Nhập thêm");
            System.out.println("  3. Kiểm kê");
            System.out.println("  4. Bỏ hết hạn");
            String type = readRequired("Chọn số: ").trim();
            String reason = readOptionalReason();
            Item updated = switch (type) {
                case "1" -> store.consume(item.getId(), readDecimal("Số lượng tiêu dùng: "), reason);
                case "2" -> store.receive(item.getId(), readDecimal("Số lượng nhập thêm: "), reason);
                case "3" -> store.adjustTo(item.getId(), readDecimal("Tồn thực tế: "), reason);
                case "4" -> discard(store, item, today, reason);
                default -> throw new IllegalArgumentException("Loại điều chỉnh không hợp lệ.");
            };
            System.out.println("Đã lưu. Tồn mới: "
                    + updated.getQuantity().toPlainString() + " " + updated.getUnit().label());
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private Item discard(ItemStore store, Item item, LocalDate today, String reason) {
        String confirm = readRequired("Xác nhận bỏ hết hạn? (có/không): ").trim();
        if (!confirm.equalsIgnoreCase("có") && !confirm.equalsIgnoreCase("co")) {
            throw new IllegalArgumentException("Đã hủy bỏ hết hạn.");
        }
        return store.discardExpired(item.getId(), today, reason);
    }

    private void shoppingMenu(ItemStore store) {
        while (true) {
            System.out.println("Đi chợ");
            System.out.println("1. Xem danh sách");
            System.out.println("2. Tick / bỏ tick đã mua");
            System.out.println("3. Nhập kho dòng đã mua");
            System.out.println("0. Quay lại menu chính");
            String line = readLine("Chọn: ");
            if (line == null) {
                return;
            }
            try {
                switch (line.trim()) {
                    case "1" -> printShopping(store);
                    case "2" -> togglePurchased(store);
                    case "3" -> receiveShopping(store);
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Hãy nhập 0, 1, 2 hoặc 3.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println(ex.getMessage());
            }
            System.out.println();
        }
    }

    private void printShopping(ItemStore store) {
        List<ShoppingItem> lines = store.shoppingList();
        if (lines.isEmpty()) {
            System.out.println("Danh sách đi chợ trống.");
            return;
        }
        System.out.println("Cần mua");
        printShoppingGroup(store, lines, ShoppingStatus.OPEN);
        System.out.println("Đã mua");
        printShoppingGroup(store, lines, ShoppingStatus.PURCHASED);
    }

    private void printShoppingGroup(ItemStore store, List<ShoppingItem> lines, ShoppingStatus status) {
        boolean any = false;
        for (ShoppingItem line : lines) {
            if (line.getStatus() != status) {
                continue;
            }
            any = true;
            Item item = store.requireItem(line.getItemId());
            System.out.println("  " + item.getName()
                    + " | đề xuất " + line.getSuggestedQty().toPlainString()
                    + " " + item.getUnit().label()
                    + " | tồn " + item.getQuantity().toPlainString()
                    + " | ngưỡng " + item.getReorderThreshold().toPlainString());
        }
        if (!any) {
            System.out.println("  (không có)");
        }
    }

    private void togglePurchased(ItemStore store) {
        ShoppingItem line = pickShopping(store, null);
        if (line == null) {
            return;
        }
        boolean markPurchased = line.getStatus() == ShoppingStatus.OPEN;
        store.markPurchased(line.getId(), markPurchased);
        Item item = store.requireItem(line.getItemId());
        if (markPurchased) {
            System.out.println("Đã tick Đã mua: " + item.getName() + ". Tồn chưa đổi.");
        } else {
            System.out.println("Đã bỏ tick: " + item.getName() + ".");
        }
    }

    private void receiveShopping(ItemStore store) {
        ShoppingItem line = pickShopping(store, ShoppingStatus.PURCHASED);
        if (line == null) {
            return;
        }
        BigDecimal received = readDecimal("Số lượng thực nhận: ");
        Item updated = store.receivePurchased(line.getId(), received);
        System.out.println("Đã nhập kho. Tồn mới: "
                + updated.getQuantity().toPlainString() + " " + updated.getUnit().label());
    }

    private void wasteReport(ItemStore store) {
        try {
            YearMonth current = YearMonth.now(ZONE);
            String raw = readLine("Tháng (MM/YYYY, Enter = tháng hiện tại): ");
            if (raw == null) {
                return;
            }
            YearMonth month = current;
            if (!raw.isBlank()) {
                try {
                    month = YearMonth.parse(raw.trim(), MONTH_UI);
                } catch (DateTimeParseException ex) {
                    System.out.println("Tháng không hợp lệ. Đang xem tháng hiện tại.");
                    month = current;
                }
            }
            String label = month.format(MONTH_UI);
            List<WasteLine> rows = store.wasteReport(month);
            if (rows.isEmpty()) {
                System.out.println("Tháng " + label + " không có món bỏ vì hết hạn.");
                return;
            }
            int total = 0;
            for (WasteLine row : rows) {
                total += row.getDiscardCount();
                System.out.println(row.getItemName()
                        + " — " + row.getDiscardCount() + " lần — "
                        + row.getDiscardedQty().toPlainString() + " " + row.getUnit().label());
            }
            System.out.println("Tổng số lần bỏ: " + total);
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private Item pickItem(ItemStore store) {
        List<Item> items = store.allNewestFirst();
        if (items.isEmpty()) {
            System.out.println("Kho đang trống.");
            return null;
        }
        LocalDate today = today();
        for (int i = 0; i < items.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + formatItem(items.get(i), today));
        }
        int choice = readIndex("Chọn món: ", items.size());
        return items.get(choice);
    }

    private ShoppingItem pickShopping(ItemStore store, ShoppingStatus onlyStatus) {
        List<ShoppingItem> all = store.shoppingList();
        List<ShoppingItem> lines = all.stream()
                .filter(line -> onlyStatus == null || line.getStatus() == onlyStatus)
                .toList();
        if (lines.isEmpty()) {
            System.out.println(onlyStatus == ShoppingStatus.PURCHASED
                    ? "Chưa có dòng Đã mua để nhập kho."
                    : "Danh sách đi chợ trống.");
            return null;
        }
        for (int i = 0; i < lines.size(); i++) {
            ShoppingItem line = lines.get(i);
            Item item = store.requireItem(line.getItemId());
            System.out.println("  " + (i + 1) + ". " + item.getName()
                    + " | " + line.getStatus().label()
                    + " | đề xuất " + line.getSuggestedQty().toPlainString()
                    + " " + item.getUnit().label());
        }
        int choice = readIndex("Chọn dòng: ", lines.size());
        return lines.get(choice);
    }

    private int readIndex(String prompt, int size) {
        String raw = readRequired(prompt).trim();
        int choice;
        try {
            choice = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Số không hợp lệ.");
        }
        if (choice < 1 || choice > size) {
            throw new IllegalArgumentException("Số không hợp lệ.");
        }
        return choice - 1;
    }

    private String readOptionalReason() {
        String raw = readLine("Lý do (Enter để bỏ trống): ");
        if (raw == null || raw.isBlank()) {
            return null;
        }
        if (raw.trim().length() > Item.NOTE_MAX) {
            throw new IllegalArgumentException("Lý do tối đa 200 ký tự.");
        }
        return raw;
    }

    private void printAlertGroup(List<Item> items, LocalDate today) {
        if (items.isEmpty()) {
            System.out.println("  (không có)");
            return;
        }
        for (Item item : items) {
            System.out.println("  " + formatItem(item, today));
        }
    }

    private String formatItem(Item item, LocalDate today) {
        ExpiryStatus status = ExpiryCalculator.status(item, today);
        String expiry = item.getExpiryDate() == null ? "—" : item.getExpiryDate().format(DATE_UI);
        String qty = item.getQuantity().toPlainString() + " " + item.getUnit().label();
        String threshold = item.getReorderThreshold().toPlainString() + " " + item.getUnit().label();
        return item.getName()
                + " | " + item.getLocation().label()
                + " | " + qty
                + " | ngưỡng " + threshold
                + " | " + expiry
                + " | " + status.label();
    }

    private <E extends Enum<E>> E readEnum(String title, E[] values, LabelFn<E> labelFn) {
        System.out.println(title + ":");
        for (int i = 0; i < values.length; i++) {
            System.out.println("  " + (i + 1) + ". " + labelFn.label(values[i]));
        }
        String raw = readRequired("Chọn số: ");
        int choice;
        try {
            choice = Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(title + " không hợp lệ.");
        }
        if (choice < 1 || choice > values.length) {
            throw new IllegalArgumentException(title + " không hợp lệ.");
        }
        return values[choice - 1];
    }

    private BigDecimal readDecimal(String prompt) {
        String raw = readRequired(prompt);
        try {
            return new BigDecimal(raw.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Số không hợp lệ.");
        }
    }

    private LocalDate readOptionalDate(String prompt) {
        String raw = readLine(prompt);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim();
        try {
            if (trimmed.contains("/")) {
                return LocalDate.parse(trimmed, DATE_UI);
            }
            return LocalDate.parse(trimmed, DATE_ISO);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Hạn dùng phải là ngày hợp lệ (DD/MM/YYYY).");
        }
    }

    private String readRequired(String prompt) {
        String raw = readLine(prompt);
        if (raw == null) {
            throw new IllegalArgumentException("Hết dữ liệu nhập.");
        }
        return raw;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    private static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    @FunctionalInterface
    private interface LabelFn<E> {
        String label(E value);
    }
}
