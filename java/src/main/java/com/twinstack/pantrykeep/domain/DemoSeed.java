package com.twinstack.pantrykeep.domain;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Seed demo cho từng menu Chủ hộ và Admin shop. Idempotent theo tên món + vị trí
 * và email thành viên; không xóa dữ liệu sẵn có trong SQLite.
 */
public final class DemoSeed {
    public static final String HOUSEHOLD_MEMBER_EMAIL = "member@local";
    public static final String HOUSEHOLD_MEMBER_PASSWORD = "Member@local1";
    public static final String SHOP_MEMBER_EMAIL = "shop.member@local";
    public static final String SHOP_MEMBER_PASSWORD = "ShopMember@local1";

    private static final String OWNER_PASSWORD = "Admin@local1";
    private static final String SHOP_PASSWORD = "Shop@local1";
    private static final String SUPER_PASSWORD = "Super@local1";

    private DemoSeed() {
    }

    public static void seed(UserStore users, ItemStore items, PasswordEncoder passwords, LocalDate today) {
        users.seedOwnerIfMissing(passwords.encode(OWNER_PASSWORD));
        users.seedShopAdminIfMissing(passwords.encode(SHOP_PASSWORD));
        users.seedSuperAdminIfMissing(passwords.encode(SUPER_PASSWORD));
        TenantBootstrap.ensure(users, items);

        User owner = users.findByEmail(User.SEED_EMAIL).orElseThrow();
        User shopAdmin = users.findByEmail(User.SEED_SHOP_EMAIL).orElseThrow();
        seedMember(
                users,
                passwords,
                "Thành viên hộ",
                HOUSEHOLD_MEMBER_EMAIL,
                HOUSEHOLD_MEMBER_PASSWORD,
                UserRole.HOUSEHOLD_MEMBER,
                owner);
        seedMember(
                users,
                passwords,
                "Nhân viên shop",
                SHOP_MEMBER_EMAIL,
                SHOP_MEMBER_PASSWORD,
                UserRole.SHOP_MEMBER,
                shopAdmin);

        try {
            ActorContext.set(owner.getEmail(), Catalog.HOUSEHOLD, groupIdOf(owner, Catalog.HOUSEHOLD));
            seedHousehold(items, today);
            ActorContext.set(shopAdmin.getEmail(), Catalog.SHOP, groupIdOf(shopAdmin, Catalog.SHOP));
            seedShop(items, today);
        } finally {
            ActorContext.clear();
        }
    }

    private static void seedHousehold(ItemStore items, LocalDate today) {
        addHouseholdIfMissing(
                items,
                "Sữa tươi demo",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                qty(2),
                qty(1),
                today.plusDays(2),
                "Sắp hết hạn");
        addHouseholdIfMissing(
                items,
                "Trứng gà demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KE_BEP,
                ItemUnit.CAI,
                qty(10),
                qty(4),
                today.plusDays(10),
                "Tồn kho ổn");
        addHouseholdIfMissing(
                items,
                "Sữa chua demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                qty(2),
                qty(1),
                today.minusDays(1),
                "Đã hết hạn");
        Seeded noodles = addHouseholdIfMissing(
                items,
                "Mì gói demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KHO,
                ItemUnit.GOI,
                qty(1),
                qty(3),
                today.plusDays(60),
                "Dưới ngưỡng, cần đi chợ");
        if (noodles.created()) {
            markOpen(items, noodles.item());
        }
        Seeded fishSauce = addHouseholdIfMissing(
                items,
                "Nước mắm demo",
                ItemCategory.GIA_VI,
                ItemLocation.KE_BEP,
                ItemUnit.CAI,
                qty(1),
                qty(2),
                today.plusDays(90),
                "Đã mua, chờ nhập kho");
        if (fishSauce.created()) {
            markPurchased(items, fishSauce.item());
        }
        Seeded bread = addHouseholdIfMissing(
                items,
                "Bánh mì demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KE_BEP,
                ItemUnit.CAI,
                qty(2),
                qty(1),
                today.minusDays(2),
                "Bỏ vì hết hạn");
        Item breadItem = bread.item();
        if (bread.created()
                && breadItem.getQuantity().signum() > 0
                && breadItem.getExpiryDate() != null
                && breadItem.getExpiryDate().isBefore(today)) {
            items.discardExpired(breadItem.getId(), today, null);
        }
        addHouseholdIfMissing(
                items,
                "Gạo demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KHO,
                ItemUnit.G,
                qty(5000),
                qty(1000),
                null,
                "Không hạn dùng");
    }

    private static void seedShop(ItemStore items, LocalDate today) {
        Seeded milk = addShopIfMissing(
                items,
                "Sữa hộp demo",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                qty(12),
                qty(4),
                today.plusDays(14),
                "Hàng bán chạy",
                8000,
                12000);
        if (milk.created()) {
            items.sell(milk.item().getId(), qty(2));
        }
        Seeded snack = addShopIfMissing(
                items,
                "Bánh snack demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KE_BEP,
                ItemUnit.GOI,
                qty(8),
                qty(2),
                today.plusDays(20),
                "Nhân viên lấy dùng",
                5000,
                9000);
        if (snack.created()) {
            items.consume(snack.item().getId(), qty(1), "Nhân viên dùng");
        }
        addShopIfMissing(
                items,
                "Nước suối demo",
                ItemCategory.DO_UONG,
                ItemLocation.KHO,
                ItemUnit.CAI,
                qty(20),
                qty(6),
                today.plusDays(1),
                "Sắp hết hạn",
                3000,
                5000);
        addShopIfMissing(
                items,
                "Trứng shop demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KE_BEP,
                ItemUnit.CAI,
                qty(6),
                qty(2),
                today.minusDays(1),
                "Đã hết hạn",
                2500,
                4000);
        Seeded instantNoodles = addShopIfMissing(
                items,
                "Mì ly demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KHO,
                ItemUnit.HOP,
                qty(1),
                qty(4),
                today.plusDays(45),
                "Dưới ngưỡng, cần đi chợ",
                6000,
                10000);
        if (instantNoodles.created()) {
            markOpen(items, instantNoodles.item());
        }
        Seeded oil = addShopIfMissing(
                items,
                "Dầu ăn demo",
                ItemCategory.GIA_VI,
                ItemLocation.KHO,
                ItemUnit.CAI,
                qty(1),
                qty(3),
                today.plusDays(120),
                "Đã mua, chờ nhập kho",
                35000,
                45000);
        if (oil.created()) {
            markPurchased(items, oil.item());
        }
        Seeded expiredSnack = addShopIfMissing(
                items,
                "Kẹo hết hạn demo",
                ItemCategory.THUC_PHAM,
                ItemLocation.TU_DONG,
                ItemUnit.GOI,
                qty(5),
                qty(1),
                today.minusDays(3),
                "Hao hụt tháng này",
                4000,
                7000);
        if (expiredSnack.created()) {
            items.waste(expiredSnack.item().getId(), qty(2), "Hỏng bao bì");
        }
    }

    private static Seeded addHouseholdIfMissing(
            ItemStore items,
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
            BigDecimal quantity,
            BigDecimal threshold,
            LocalDate expiry,
            String note) {
        Optional<Item> existing = findByNameAndLocation(items, name, location);
        if (existing.isPresent()) {
            return new Seeded(existing.get(), false);
        }
        items.add(new Item(name, category, location, unit, quantity, threshold, expiry, note));
        return new Seeded(findByNameAndLocation(items, name, location).orElseThrow(), true);
    }

    private static Seeded addShopIfMissing(
            ItemStore items,
            String name,
            ItemCategory category,
            ItemLocation location,
            ItemUnit unit,
            BigDecimal quantity,
            BigDecimal threshold,
            LocalDate expiry,
            String note,
            int cost,
            int sell) {
        Optional<Item> existing = findByNameAndLocation(items, name, location);
        if (existing.isPresent()) {
            return new Seeded(existing.get(), false);
        }
        items.add(Item.shop(name, category, location, unit, quantity, threshold, expiry, note, cost, sell));
        return new Seeded(findByNameAndLocation(items, name, location).orElseThrow(), true);
    }

    private static void markOpen(ItemStore items, Item item) {
        shoppingOf(items, item).ifPresent(line -> {
            if (line.getStatus() != ShoppingStatus.OPEN) {
                items.markPurchased(line.getId(), false);
            }
        });
    }

    private static void markPurchased(ItemStore items, Item item) {
        shoppingOf(items, item).ifPresent(line -> items.markPurchased(line.getId(), true));
    }

    private static Optional<ShoppingItem> shoppingOf(ItemStore items, Item item) {
        return items.shoppingList().stream()
                .filter(line -> line.getItemId().equals(item.getId()))
                .findFirst();
    }

    private static Optional<Item> findByNameAndLocation(ItemStore items, String name, ItemLocation location) {
        return items.allNewestFirst().stream()
                .filter(item -> item.sameNameAndLocation(name, location))
                .findFirst();
    }

    private static void seedMember(
            UserStore users,
            PasswordEncoder passwords,
            String displayName,
            String email,
            String password,
            UserRole role,
            User owner) {
        if (users.findByEmail(email).isPresent()) {
            return;
        }
        User.requirePassword(password);
        users.insert(User.createdByOwner(
                displayName,
                User.normalizeEmail(email),
                passwords.encode(password),
                role,
                owner.getEmail(),
                groupIdOf(owner, role.catalog())));
    }

    private static String groupIdOf(User user, Catalog catalog) {
        if (user.getGroupId() != null && !user.getGroupId().isBlank()) {
            return user.getGroupId();
        }
        return catalog == Catalog.SHOP ? ActorContext.seedShopGroupId() : ActorContext.seedHouseholdGroupId();
    }

    private static BigDecimal qty(int value) {
        return BigDecimal.valueOf(value);
    }

    private record Seeded(Item item, boolean created) {
    }
}
