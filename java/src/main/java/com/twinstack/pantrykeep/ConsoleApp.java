package com.twinstack.pantrykeep;

import com.twinstack.pantrykeep.domain.ExpiryCalculator;
import com.twinstack.pantrykeep.domain.ExpiryStatus;
import com.twinstack.pantrykeep.domain.Item;
import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.LookupKind;
import com.twinstack.pantrykeep.domain.LookupValue;
import com.twinstack.pantrykeep.domain.ShoppingItem;
import com.twinstack.pantrykeep.domain.ShoppingStatus;
import com.twinstack.pantrykeep.domain.TenantBootstrap;
import com.twinstack.pantrykeep.domain.UserStore;
import com.twinstack.pantrykeep.domain.WasteLine;
import com.twinstack.pantrykeep.i18n.Messages;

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
        try (UserStore users = UserStore.open(DB_FILE);
             ItemStore store = ItemStore.open(DB_FILE)) {
            TenantBootstrap.ensure(users, store);
            loop(store);
        } catch (IllegalStateException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void loop(ItemStore store) {
        while (true) {
            printMenu();
            String line = readLine(Messages.get("console.prompt.choice"));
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
                        System.out.println(Messages.get("console.bye"));
                        return;
                    }
                    default -> System.out.println(Messages.get("console.menu.invalid"));
                }
            } catch (IllegalStateException ex) {
                System.out.println(ex.getMessage());
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println(Messages.get("console.brand"));
        System.out.println(Messages.get("console.menu.add"));
        System.out.println(Messages.get("console.menu.list"));
        System.out.println(Messages.get("console.menu.expiry"));
        System.out.println(Messages.get("console.menu.stock"));
        System.out.println(Messages.get("console.menu.shopping"));
        System.out.println(Messages.get("console.menu.report"));
        System.out.println(Messages.get("console.menu.exit"));
    }

    private void addItem(ItemStore store) {
        try {
            String name = readRequired(Messages.get("console.prompt.name"));
            if (name.isBlank()) {
                throw new IllegalArgumentException(Messages.get("error.item.name.blank"));
            }
            String category = readLookup(store, LookupKind.CATEGORY, Messages.get("field.category"));
            String location = readLookup(store, LookupKind.LOCATION, Messages.get("field.location"));
            String unit = readLookup(store, LookupKind.UNIT, Messages.get("field.unit"));
            BigDecimal quantity = readDecimal(Messages.get("console.prompt.quantity"));
            BigDecimal threshold = readDecimal(Messages.get("console.prompt.threshold"));
            LocalDate expiry = readOptionalDate(Messages.get("console.prompt.expiry"));
            String note = readLine(Messages.get("console.prompt.note"));

            Item item = new Item(name, category, location, unit, quantity, threshold, expiry, note);
            store.add(item);
            System.out.println(Messages.get("console.added", item.getId()));
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void listItems(ItemStore store) {
        List<Item> items = store.allNewestFirst();
        if (items.isEmpty()) {
            System.out.println(Messages.get("console.items.empty"));
            return;
        }
        LocalDate today = today();
        for (Item item : items) {
            System.out.println(formatItem(store, item, today));
        }
    }

    private void listExpiry(ItemStore store) {
        LocalDate today = today();
        List<Item> soon = store.soon(today);
        List<Item> expired = store.expired(today);

        System.out.println(Messages.get(
                "console.expiry.soon",
                String.valueOf(ExpiryCalculator.SOON_DAYS),
                today.format(DATE_UI)));
        printAlertGroup(store, soon, today);
        System.out.println(Messages.get("console.expiry.expired"));
        printAlertGroup(store, expired, today);
    }

    private void adjustStock(ItemStore store) {
        try {
            Item item = pickItem(store);
            if (item == null) {
                return;
            }
            LocalDate today = today();
            System.out.println(Messages.get("console.stock.selected", formatItem(store, item, today)));
            System.out.println(Messages.get("console.stock.types"));
            System.out.println(Messages.get("console.stock.consume"));
            System.out.println(Messages.get("console.stock.in"));
            System.out.println(Messages.get("console.stock.adjust"));
            System.out.println(Messages.get("console.stock.discard"));
            String type = readRequired(Messages.get("console.prompt.number")).trim();
            String reason = readOptionalReason();
            Item updated = switch (type) {
                case "1" -> store.consume(item.getId(), readDecimal(Messages.get("console.prompt.consume")), reason);
                case "2" -> store.receive(item.getId(), readDecimal(Messages.get("console.prompt.receive")), reason);
                case "3" -> store.adjustTo(item.getId(), readDecimal(Messages.get("console.prompt.counted")), reason);
                case "4" -> discard(store, item, today, reason);
                default -> throw new IllegalArgumentException(
                        Messages.get("error.input.invalid", Messages.get("field.movementType")));
            };
            System.out.println(Messages.get(
                    "console.stock.saved",
                    updated.getQuantity().toPlainString(),
                    store.unitLabel(updated.getUnit())));
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private Item discard(ItemStore store, Item item, LocalDate today, String reason) {
        String confirm = readRequired(Messages.get("console.discard.confirm")).trim();
        if (!confirm.equalsIgnoreCase(Messages.get("console.discard.yes"))
                && !confirm.equalsIgnoreCase(Messages.get("console.discard.yesAscii"))) {
            throw new IllegalArgumentException(Messages.get("console.discard.cancelled"));
        }
        return store.discardExpired(item.getId(), today, reason);
    }

    private void shoppingMenu(ItemStore store) {
        while (true) {
            System.out.println(Messages.get("console.shopping.title"));
            System.out.println(Messages.get("console.shopping.list"));
            System.out.println(Messages.get("console.shopping.toggle"));
            System.out.println(Messages.get("console.shopping.receive"));
            System.out.println(Messages.get("console.shopping.back"));
            String line = readLine(Messages.get("console.prompt.choice"));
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
                    default -> System.out.println(Messages.get("console.shopping.invalid"));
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
            System.out.println(Messages.get("console.shopping.empty"));
            return;
        }
        System.out.println(Messages.get("console.shopping.open"));
        printShoppingGroup(store, lines, ShoppingStatus.OPEN);
        System.out.println(Messages.get("console.shopping.purchased"));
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
            System.out.println(Messages.get(
                    "console.shopping.line",
                    item.getName(),
                    line.getSuggestedQty().toPlainString(),
                    store.unitLabel(item.getUnit()),
                    item.getQuantity().toPlainString(),
                    item.getReorderThreshold().toPlainString()));
        }
        if (!any) {
            System.out.println(Messages.get("console.shopping.none"));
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
            System.out.println(Messages.get("console.shopping.ticked", item.getName()));
        } else {
            System.out.println(Messages.get("console.shopping.unticked", item.getName()));
        }
    }

    private void receiveShopping(ItemStore store) {
        ShoppingItem line = pickShopping(store, ShoppingStatus.PURCHASED);
        if (line == null) {
            return;
        }
        BigDecimal received = readDecimal(Messages.get("console.prompt.received"));
        Item updated = store.receivePurchased(line.getId(), received);
        System.out.println(Messages.get(
                "console.shopping.received",
                updated.getQuantity().toPlainString(),
                store.unitLabel(updated.getUnit())));
    }

    private void wasteReport(ItemStore store) {
        try {
            YearMonth current = YearMonth.now(ZONE);
            String raw = readLine(Messages.get("console.prompt.month"));
            if (raw == null) {
                return;
            }
            YearMonth month = current;
            if (!raw.isBlank()) {
                try {
                    month = YearMonth.parse(raw.trim(), MONTH_UI);
                } catch (DateTimeParseException ex) {
                    System.out.println(Messages.get("console.report.invalidMonth"));
                    month = current;
                }
            }
            String label = month.format(MONTH_UI);
            List<WasteLine> rows = store.wasteReport(month);
            if (rows.isEmpty()) {
                System.out.println(Messages.get("console.report.empty", label));
                return;
            }
            int total = 0;
            for (WasteLine row : rows) {
                total += row.getDiscardCount();
                System.out.println(Messages.get(
                        "console.report.line",
                        row.getItemName(),
                        String.valueOf(row.getDiscardCount()),
                        row.getDiscardedQty().toPlainString(),
                        store.unitLabel(row.getUnit())));
            }
            System.out.println(Messages.get("console.report.total", String.valueOf(total)));
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private Item pickItem(ItemStore store) {
        List<Item> items = store.allNewestFirst();
        if (items.isEmpty()) {
            System.out.println(Messages.get("console.items.empty"));
            return null;
        }
        LocalDate today = today();
        for (int i = 0; i < items.size(); i++) {
            System.out.println(Messages.get(
                    "console.pick.item", String.valueOf(i + 1), formatItem(store, items.get(i), today)));
        }
        int choice = readIndex(Messages.get("console.prompt.pickItem"), items.size());
        return items.get(choice);
    }

    private ShoppingItem pickShopping(ItemStore store, ShoppingStatus onlyStatus) {
        List<ShoppingItem> all = store.shoppingList();
        List<ShoppingItem> lines = all.stream()
                .filter(line -> onlyStatus == null || line.getStatus() == onlyStatus)
                .toList();
        if (lines.isEmpty()) {
            System.out.println(onlyStatus == ShoppingStatus.PURCHASED
                    ? Messages.get("console.shopping.needPurchased")
                    : Messages.get("console.shopping.empty"));
            return null;
        }
        for (int i = 0; i < lines.size(); i++) {
            ShoppingItem line = lines.get(i);
            Item item = store.requireItem(line.getItemId());
            System.out.println(Messages.get(
                    "console.shopping.pickLine",
                    String.valueOf(i + 1),
                    item.getName(),
                    line.getStatus().label(),
                    line.getSuggestedQty().toPlainString(),
                    store.unitLabel(item.getUnit())));
        }
        int choice = readIndex(Messages.get("console.prompt.pickLine"), lines.size());
        return lines.get(choice);
    }

    private int readIndex(String prompt, int size) {
        String raw = readRequired(prompt).trim();
        int choice;
        try {
            choice = Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.number"));
        }
        if (choice < 1 || choice > size) {
            throw new IllegalArgumentException(Messages.get("error.input.number"));
        }
        return choice - 1;
    }

    private String readOptionalReason() {
        String raw = readLine(Messages.get("console.prompt.reason"));
        if (raw == null || raw.isBlank()) {
            return null;
        }
        if (raw.trim().length() > Item.NOTE_MAX) {
            throw new IllegalArgumentException(Messages.get("error.stock.reason.tooLong"));
        }
        return raw;
    }

    private void printAlertGroup(ItemStore store, List<Item> items, LocalDate today) {
        if (items.isEmpty()) {
            System.out.println(Messages.get("console.shopping.none"));
            return;
        }
        for (Item item : items) {
            System.out.println(Messages.get("console.alert.item", formatItem(store, item, today)));
        }
    }

    private String formatItem(ItemStore store, Item item, LocalDate today) {
        ExpiryStatus status = ExpiryCalculator.status(item, today);
        String expiry = item.getExpiryDate() == null
                ? Messages.get("console.emptyDate")
                : item.getExpiryDate().format(DATE_UI);
        String qty = Messages.get("console.qty", item.getQuantity().toPlainString(), store.unitLabel(item.getUnit()));
        String threshold = Messages.get(
                "console.qty", item.getReorderThreshold().toPlainString(), store.unitLabel(item.getUnit()));
        return Messages.get(
                "console.item.line",
                item.getName(),
                store.lookupLabel(LookupKind.LOCATION, item.getLocation()),
                qty,
                threshold,
                expiry,
                status.label());
    }

    private String readLookup(ItemStore store, LookupKind kind, String title) {
        List<LookupValue> values = store.lookups(kind);
        System.out.println(Messages.get("console.enum.header", title));
        for (int i = 0; i < values.size(); i++) {
            System.out.println(Messages.get(
                    "console.enum.option", String.valueOf(i + 1), values.get(i).label()));
        }
        String raw = readRequired(Messages.get("console.prompt.number"));
        int choice;
        try {
            choice = Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", title));
        }
        if (choice < 1 || choice > values.size()) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", title));
        }
        return values.get(choice - 1).code();
    }

    private BigDecimal readDecimal(String prompt) {
        String raw = readRequired(prompt);
        try {
            return new BigDecimal(raw.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.number"));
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
            throw new IllegalArgumentException(Messages.get("error.item.expiry.invalid"));
        }
    }

    private String readRequired(String prompt) {
        String raw = readLine(prompt);
        if (raw == null) {
            throw new IllegalArgumentException(Messages.get("error.input.eof"));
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
}
