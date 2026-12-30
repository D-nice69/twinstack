package com.twinstack.pantrykeep.domain;

import com.twinstack.pantrykeep.persistence.PantryDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Chạy {@link ItemStore} trên file SQLite tạm, mỗi test một file riêng.
 */
class ItemStoreTest {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @TempDir
    Path tempDir;

    private Path dbFile;
    private ItemStore store;
    private LocalDate today;

    @BeforeEach
    void openStore() {
        dbFile = tempDir.resolve("pantry.db");
        store = ItemStore.open(dbFile);
        today = LocalDate.now(ZONE);
    }

    @AfterEach
    void closeStore() {
        ActorContext.clear();
        store.close();
    }

    @Test
    void addWithStockRecordsInMovement() {
        Item milk = milk("2", "1", today.plusDays(10));

        store.add(milk);

        List<StockMovement> ins = movements(MovementType.IN);
        assertEquals(1, ins.size());
        assertEquals(0, ins.get(0).getQuantityDelta().compareTo(new BigDecimal("2")));
        assertEquals("Thêm món", ins.get(0).getReason());
    }

    @Test
    void addWithZeroStockRecordsNoMovementButOpensShopping() {
        store.add(milk("0", "1", null));

        assertTrue(movements(MovementType.IN).isEmpty());
        List<ShoppingItem> lines = store.shoppingList();
        assertEquals(1, lines.size());
        assertEquals(ShoppingStatus.OPEN, lines.get(0).getStatus());
    }

    @Test
    void addRejectsDuplicateNameInSameLocation() {
        store.add(milk("2", "1", null));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.add(new Item(
                        "sữa TƯƠI",
                        ItemCategory.DO_UONG,
                        ItemLocation.TU_LANH,
                        ItemUnit.HOP,
                        BigDecimal.ONE,
                        BigDecimal.ONE,
                        null,
                        null)));

        assertEquals("Tên món đã tồn tại ở vị trí này.", ex.getMessage());
        assertEquals(1, store.allNewestFirst().size());
    }

    @Test
    void consumeLowersStockRecordsMovementAndOpensShopping() {
        Item milk = milk("2", "2", today.plusDays(10));
        store.add(milk);

        Item updated = store.consume(milk.getId(), BigDecimal.ONE, "Pha cafe");

        assertEquals(0, updated.getQuantity().compareTo(BigDecimal.ONE));
        assertEquals(0, store.requireItem(milk.getId()).getQuantity().compareTo(BigDecimal.ONE));
        List<StockMovement> consumes = movements(MovementType.CONSUME);
        assertEquals(1, consumes.size());
        assertEquals(0, consumes.get(0).getQuantityDelta().compareTo(new BigDecimal("-1")));
        assertEquals("Pha cafe", consumes.get(0).getReason());

        List<ShoppingItem> lines = store.shoppingList();
        assertEquals(1, lines.size());
        assertEquals(milk.getId(), lines.get(0).getItemId());
        assertEquals(0, lines.get(0).getSuggestedQty().compareTo(BigDecimal.ONE));
    }

    @Test
    void consumeOverStockIsRejectedAndNothingChanges() {
        Item milk = milk("1", "0", null);
        store.add(milk);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.consume(milk.getId(), new BigDecimal("3"), null));

        assertEquals("Số lượng tiêu dùng vượt tồn hiện tại (còn 1 hộp).", ex.getMessage());
        assertEquals(0, store.requireItem(milk.getId()).getQuantity().compareTo(BigDecimal.ONE));
        assertTrue(movements(MovementType.CONSUME).isEmpty());
    }

    @Test
    void consumeZeroIsRejected() {
        Item milk = milk("2", "1", null);
        store.add(milk);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.consume(milk.getId(), BigDecimal.ZERO, null));

        assertEquals("Số lượng phải lớn hơn 0.", ex.getMessage());
    }

    @Test
    void receiveAboveThresholdClosesOpenLine() {
        Item milk = milk("0", "1", null);
        store.add(milk);
        assertEquals(1, store.shoppingList().size());

        store.receive(milk.getId(), new BigDecimal("2"), null);

        assertTrue(store.shoppingList().isEmpty());
        assertEquals(0, store.requireItem(milk.getId()).getQuantity().compareTo(new BigDecimal("2")));
    }

    @Test
    void equalStockAndThresholdDoesNotOpenShopping() {
        store.add(milk("1", "1", null));

        assertTrue(store.shoppingList().isEmpty());
    }

    @Test
    void reachingThresholdClosesOpenShopping() {
        Item milk = milk("0", "1", null);
        store.add(milk);
        assertEquals(1, store.shoppingList().size());

        store.receive(milk.getId(), BigDecimal.ONE, null);

        assertTrue(store.shoppingList().isEmpty());
        assertEquals(0, store.requireItem(milk.getId()).getQuantity().compareTo(BigDecimal.ONE));
    }

    @Test
    void adjustRecordsSignedDifference() {
        Item eggs = eggs("10");
        store.add(eggs);

        store.adjustTo(eggs.getId(), new BigDecimal("7"), "Đếm lại");

        List<StockMovement> adjusts = movements(MovementType.ADJUST);
        assertEquals(1, adjusts.size());
        assertEquals(0, adjusts.get(0).getQuantityDelta().compareTo(new BigDecimal("-3")));
        assertEquals(0, store.requireItem(eggs.getId()).getQuantity().compareTo(new BigDecimal("7")));
    }

    @Test
    void adjustToSameQuantityIsRejected() {
        Item eggs = eggs("10");
        store.add(eggs);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.adjustTo(eggs.getId(), new BigDecimal("10"), null));

        assertEquals("Tồn kiểm kê trùng tồn hiện tại.", ex.getMessage());
    }

    @Test
    void discardRejectsItemThatIsNotExpired() {
        Item milk = milk("2", "1", today.plusDays(1));
        store.add(milk);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.discardExpired(milk.getId(), today, null));

        assertEquals("Chỉ bỏ món đã hết hạn.", ex.getMessage());
        assertTrue(movements(MovementType.DISCARD).isEmpty());
    }

    @Test
    void discardExpiredSetsZeroAndRecordsWholeQuantity() {
        Item milk = milk("3", "1", today.minusDays(3));
        store.add(milk);

        Item updated = store.discardExpired(milk.getId(), today, null);

        assertEquals(0, updated.getQuantity().signum());
        List<StockMovement> discards = movements(MovementType.DISCARD);
        assertEquals(1, discards.size());
        assertEquals(0, discards.get(0).getQuantityDelta().compareTo(new BigDecimal("-3")));
        assertEquals("Bỏ hết hạn", discards.get(0).getReason());
    }

    @Test
    void tickPurchasedDoesNotChangeStockAndCanBeUndone() {
        Item milk = milk("0", "1", null);
        store.add(milk);
        ShoppingItem line = store.shoppingList().get(0);

        store.markPurchased(line.getId(), true);

        assertEquals(ShoppingStatus.PURCHASED, store.shoppingList().get(0).getStatus());
        assertEquals(0, store.requireItem(milk.getId()).getQuantity().compareTo(BigDecimal.ZERO));

        store.markPurchased(line.getId(), false);

        assertEquals(ShoppingStatus.OPEN, store.shoppingList().get(0).getStatus());
    }

    @Test
    void receivePurchasedRequiresTick() {
        Item milk = milk("0", "1", null);
        store.add(milk);
        ShoppingItem line = store.shoppingList().get(0);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.receivePurchased(line.getId(), new BigDecimal("2")));

        assertEquals("Chỉ nhập kho dòng đã tick Đã mua.", ex.getMessage());
    }

    @Test
    void receivePurchasedRejectsZero() {
        Item milk = milk("0", "1", null);
        store.add(milk);
        ShoppingItem line = store.shoppingList().get(0);
        store.markPurchased(line.getId(), true);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> store.receivePurchased(line.getId(), BigDecimal.ZERO));

        assertEquals("Số lượng nhập phải lớn hơn 0.", ex.getMessage());
    }

    @Test
    void receiveAfterDiscardRequiresNewExpiry() {
        Item milk = milk("2", "1", today.minusDays(1));
        store.add(milk);
        store.discardExpired(milk.getId(), today, null);
        ShoppingItem line = store.shoppingList().get(0);
        store.markPurchased(line.getId(), true);

        IllegalArgumentException missing = assertThrows(
                IllegalArgumentException.class,
                () -> store.receivePurchased(line.getId(), new BigDecimal("2"), null, today));
        assertEquals("Hàng mới cần hạn dùng mới.", missing.getMessage());

        Item updated = store.receivePurchased(
                line.getId(), new BigDecimal("2"), today.plusDays(10), today);
        assertEquals(0, updated.getQuantity().compareTo(new BigDecimal("2")));
        assertEquals(today.plusDays(10), updated.getExpiryDate());
        assertEquals(ExpiryStatus.FRESH, ExpiryCalculator.status(updated, today));
    }

    @Test
    void receivePurchasedAddsStockRecordsInAndRemovesLine() {
        Item milk = milk("0", "1", null);
        store.add(milk);
        ShoppingItem line = store.shoppingList().get(0);
        store.markPurchased(line.getId(), true);

        Item updated = store.receivePurchased(line.getId(), new BigDecimal("2"));

        assertEquals(0, updated.getQuantity().compareTo(new BigDecimal("2")));
        assertTrue(store.shoppingList().isEmpty());
        assertTrue(movements(MovementType.IN).stream()
                .anyMatch(m -> "Nhập kho sau đi chợ".equals(m.getReason())));
    }

    @Test
    void wasteReportGroupsDiscardsAndIgnoresConsume() {
        Item milk = milk("3", "0", today.minusDays(3));
        store.add(milk);
        store.consume(milk.getId(), BigDecimal.ONE, null);
        store.discardExpired(milk.getId(), today, null);

        List<WasteLine> rows = store.wasteReport(YearMonth.now(ZONE));

        assertEquals(1, rows.size());
        assertEquals("Sữa tươi", rows.get(0).getItemName());
        assertEquals(1, rows.get(0).getDiscardCount());
        assertEquals(0, rows.get(0).getDiscardedQty().compareTo(new BigDecimal("2")));
        assertEquals("HOP", rows.get(0).getUnit());
    }

    @Test
    void wasteReportForOtherMonthIsEmpty() {
        Item milk = milk("3", "0", today.minusDays(3));
        store.add(milk);
        store.discardExpired(milk.getId(), today, null);

        assertTrue(store.wasteReport(YearMonth.now(ZONE).minusMonths(1)).isEmpty());
    }

    @Test
    void shopCatalogIsHiddenFromHouseholdList() {
        store.add(milk("2", "1", null));
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        store.add(Item.shop(
                "Sữa shop",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("4"),
                BigDecimal.ONE,
                today.plusDays(5),
                null,
                9000,
                12000));

        assertEquals(1, store.allNewestFirst().size());
        assertEquals("Sữa shop", store.allNewestFirst().get(0).getName());

        ActorContext.clear();
        assertEquals(1, store.allNewestFirst().size());
        assertEquals("Sữa tươi", store.allNewestFirst().get(0).getName());
    }

    @Test
    void sellSnapshotsPricesAndLowersStock() {
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        Item milk = Item.shop(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("2"),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                9000,
                12000);
        store.add(milk);

        Item updated = store.sell(milk.getId(), BigDecimal.ONE);
        assertEquals(0, updated.getQuantity().compareTo(BigDecimal.ONE));

        store.update(milk.getId(), Item.shop(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                updated.getQuantity(),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                10000,
                15000));

        List<StockMovement> sells = movements(MovementType.SELL);
        assertEquals(1, sells.size());
        assertEquals(9000, sells.get(0).getUnitCostPrice());
        assertEquals(12000, sells.get(0).getUnitSellPrice());
    }

    @Test
    void shopWasteCanBePartialAndUnexpired() {
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        Item milk = Item.shop(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("5"),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                0,
                0);
        store.add(milk);

        Item updated = store.waste(milk.getId(), new BigDecimal("2"), "Đổ");
        assertEquals(0, updated.getQuantity().compareTo(new BigDecimal("3")));
        assertEquals(1, movements(MovementType.DISCARD).size());
    }

    @Test
    void shopDeleteKeepsItemForMonthReport() {
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        Item milk = Item.shop(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("2"),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                9000,
                12000);
        store.add(milk);
        store.sell(milk.getId(), BigDecimal.ONE);
        store.delete(milk.getId());

        assertTrue(store.allNewestFirst().isEmpty());
        List<ShopMonthLine> rows = store.shopMonthReport(YearMonth.now(ZONE));
        assertEquals(1, rows.size());
        assertTrue(rows.get(0).deleted());
        assertEquals(0, rows.get(0).closingQty().signum());
        assertEquals(0, rows.get(0).soldQty().compareTo(BigDecimal.ONE));
        assertEquals(12000, rows.get(0).revenue());
        assertEquals(9000, rows.get(0).cogs());
        assertEquals(18000, store.shopMonthInvested(YearMonth.now(ZONE)));
    }

    @Test
    void shopInvestedUsesInboundCostSnapshot() {
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        Item milk = Item.shop(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("2"),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                9000,
                12000);
        store.add(milk);
        store.update(milk.getId(), Item.shop(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                milk.getQuantity(),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                1000,
                12000));
        store.receive(milk.getId(), BigDecimal.ONE, "Nhập thêm");

        assertEquals(19000, store.shopMonthInvested(YearMonth.now(ZONE)));
        List<StockMovement> inbound = movements(MovementType.IN);
        assertEquals(2, inbound.size());
        assertEquals(1000, inbound.get(0).getUnitCostPrice());
        assertEquals(9000, inbound.get(1).getUnitCostPrice());
    }

    @Test
    void shopOverviewProfitSubtractsWasteThenConsume() {
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        Item milk = Item.shop(
                "Sữa tổng",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("5"),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                9000,
                12000);
        store.add(milk);
        store.sell(milk.getId(), BigDecimal.ONE);
        store.waste(milk.getId(), BigDecimal.ONE, "Đổ");
        store.consume(milk.getId(), BigDecimal.ONE, "Pha");
        store.update(milk.getId(), Item.shop(
                "Sữa tổng",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("2"),
                BigDecimal.ONE,
                today.plusDays(10),
                null,
                1000,
                12000));

        assertEquals(9000, movements(MovementType.DISCARD).get(0).getUnitCostPrice());
        assertEquals(9000, movements(MovementType.CONSUME).get(0).getUnitCostPrice());

        ShopOverview overview = store.shopOverview();
        assertEquals(45000, overview.invested());
        assertEquals(12000, overview.revenue());
        assertEquals(9000, overview.cogs());
        assertEquals(9000, overview.wasteCost());
        assertEquals(9000, overview.consumeCost());
        assertEquals(-6000, overview.profit());
        assertEquals(-15000, overview.salesProfit());
    }

    @Test
    void householdDiscardDoesNotEnterShopWasteWhenShopHasNone() {
        store.add(milk("3", "0", today.minusDays(3)));
        store.discardExpired(store.allNewestFirst().get(0).getId(), today, null);
        ActorContext.set("shop.admin@local", Catalog.SHOP);
        assertTrue(store.shopMonthReport(YearMonth.now(ZONE)).isEmpty());
        ActorContext.clear();
        assertFalse(store.wasteReport(YearMonth.now(ZONE)).isEmpty());
    }

    @Test
    void dataSurvivesReopen() {
        Item milk = milk("2", "2", null);
        store.add(milk);
        store.consume(milk.getId(), BigDecimal.ONE, null);
        store.close();

        store = ItemStore.open(dbFile);

        assertEquals(0, store.requireItem(milk.getId()).getQuantity().compareTo(BigDecimal.ONE));
        assertEquals(1, store.shoppingList().size());
    }

    private List<StockMovement> movements(MovementType type) {
        try (PantryDatabase db = PantryDatabase.open(dbFile)) {
            return db.findMovementsByType(type);
        }
    }

    private static Item milk(String qty, String threshold, LocalDate expiry) {
        return new Item(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal(qty),
                new BigDecimal(threshold),
                expiry,
                null);
    }

    private static Item eggs(String qty) {
        return new Item(
                "Trứng gà",
                ItemCategory.THUC_PHAM,
                ItemLocation.KE_BEP,
                ItemUnit.CAI,
                new BigDecimal(qty),
                new BigDecimal("4"),
                null,
                null);
    }
}
