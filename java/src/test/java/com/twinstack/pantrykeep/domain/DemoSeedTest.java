package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoSeedTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @TempDir
    Path tempDir;

    @Test
    void seedsEachMenuForHouseholdOwnerAndShopAdmin() {
        Path db = tempDir.resolve("demo-seed.db");
        PasswordEncoder passwords = new BCryptPasswordEncoder();
        LocalDate today = LocalDate.now(ZONE);
        try (UserStore users = UserStore.open(db); ItemStore items = ItemStore.open(db)) {
            DemoSeed.seed(users, items, passwords, today);

            User owner = users.findByEmail(User.SEED_EMAIL).orElseThrow();
            User shopAdmin = users.findByEmail(User.SEED_SHOP_EMAIL).orElseThrow();
            assertTrue(users.findByEmail(DemoSeed.HOUSEHOLD_MEMBER_EMAIL).isPresent());
            assertTrue(users.findByEmail(DemoSeed.SHOP_MEMBER_EMAIL).isPresent());
            assertEquals(UserRole.HOUSEHOLD_MEMBER, users.findByEmail(DemoSeed.HOUSEHOLD_MEMBER_EMAIL).orElseThrow().getRole());
            assertEquals(UserRole.SHOP_MEMBER, users.findByEmail(DemoSeed.SHOP_MEMBER_EMAIL).orElseThrow().getRole());

            ActorContext.set(owner.getEmail(), Catalog.HOUSEHOLD, owner.getGroupId());
            List<Item> household = items.allNewestFirst();
            assertTrue(household.size() >= 6);
            assertFalse(items.soon(today).isEmpty());
            assertFalse(items.expired(today).isEmpty());
            assertTrue(items.shoppingList().stream().anyMatch(line -> line.getStatus() == ShoppingStatus.OPEN));
            assertTrue(items.shoppingList().stream().anyMatch(line -> line.getStatus() == ShoppingStatus.PURCHASED));
            assertFalse(items.wasteReport(YearMonth.from(today)).isEmpty());

            ActorContext.set(shopAdmin.getEmail(), Catalog.SHOP, shopAdmin.getGroupId());
            List<Item> shop = items.allNewestFirst();
            assertTrue(shop.size() >= 6);
            assertFalse(items.soon(today).isEmpty());
            assertFalse(items.expired(today).isEmpty());
            assertTrue(items.shoppingList().stream().anyMatch(line -> line.getStatus() == ShoppingStatus.OPEN));
            assertTrue(items.shoppingList().stream().anyMatch(line -> line.getStatus() == ShoppingStatus.PURCHASED));
            List<ShopMonthLine> shopMonth = items.shopMonthReport(YearMonth.from(today));
            assertTrue(shopMonth.stream().anyMatch(line -> line.soldQty().signum() > 0));
            assertTrue(shopMonth.stream().anyMatch(line -> line.wastedQty().signum() > 0
                    || line.consumedQty().signum() > 0));
        } finally {
            ActorContext.clear();
        }
    }

    @Test
    void secondSeedDoesNotDuplicateItemsOrMembers() {
        Path db = tempDir.resolve("demo-seed-twice.db");
        PasswordEncoder passwords = new BCryptPasswordEncoder();
        LocalDate today = LocalDate.now(ZONE);
        try (UserStore users = UserStore.open(db); ItemStore items = ItemStore.open(db)) {
            DemoSeed.seed(users, items, passwords, today);
            User owner = users.findByEmail(User.SEED_EMAIL).orElseThrow();
            ActorContext.set(owner.getEmail(), Catalog.HOUSEHOLD, owner.getGroupId());
            int householdCount = items.allNewestFirst().size();
            int userCount = users.all().size();

            DemoSeed.seed(users, items, passwords, today);
            ActorContext.set(owner.getEmail(), Catalog.HOUSEHOLD, owner.getGroupId());
            assertEquals(householdCount, items.allNewestFirst().size());
            assertEquals(userCount, users.all().size());
        } finally {
            ActorContext.clear();
        }
    }
}
