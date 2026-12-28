package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemTest {

    @Test
    void trimsNameAndBlankNoteBecomesNull() {
        Item item = milk("  Sữa tươi  ", "2", "1", "   ");

        assertEquals("Sữa tươi", item.getName());
        assertNull(item.getNote());
    }

    @Test
    void rejectsBlankName() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> milk("   ", "2", "1", null));

        assertEquals("Tên món không được để trống.", ex.getMessage());
    }

    @Test
    void rejectsNameLongerThan80() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> milk("a".repeat(81), "2", "1", null));

        assertEquals("Tên món tối đa 80 ký tự.", ex.getMessage());
    }

    @Test
    void rejectsNegativeQuantity() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> milk("Sữa tươi", "-1", "1", null));

        assertEquals("Số lượng phải lớn hơn hoặc bằng 0.", ex.getMessage());
    }

    @Test
    void rejectsMoreThanThreeDecimals() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> milk("Sữa tươi", "1.2345", "1", null));

        assertEquals("Số lượng tối đa 3 chữ số thập phân.", ex.getMessage());
    }

    @Test
    void rejectsNoteLongerThan200() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> milk("Sữa tươi", "2", "1", "x".repeat(201)));

        assertEquals("Ghi chú tối đa 200 ký tự.", ex.getMessage());
    }

    @Test
    void withQuantityKeepsIdAndCreatedAt() {
        Item item = milk("Sữa tươi", "2", "1", null);

        Item updated = item.withQuantity(new BigDecimal("1"));

        assertEquals(item.getId(), updated.getId());
        assertEquals(item.getCreatedAt(), updated.getCreatedAt());
        assertEquals(0, updated.getQuantity().compareTo(BigDecimal.ONE));
        assertEquals(0, item.getQuantity().compareTo(new BigDecimal("2")));
    }

    @Test
    void withQuantityStillRejectsNegative() {
        Item item = milk("Sữa tươi", "2", "1", null);

        assertThrows(IllegalArgumentException.class, () -> item.withQuantity(new BigDecimal("-1")));
    }

    @Test
    void belowOrAtThresholdIncludesEqual() {
        assertTrue(milk("Sữa tươi", "1", "1", null).belowOrAtThreshold());
        assertTrue(milk("Sữa tươi", "0", "1", null).belowOrAtThreshold());
        assertFalse(milk("Sữa tươi", "2", "1", null).belowOrAtThreshold());
    }

    @Test
    void suggestedBuyQtyIsAtLeastOneForCountUnits() {
        assertEquals(0, milk("Sữa tươi", "1", "1", null).suggestedBuyQty().compareTo(BigDecimal.ONE));
        assertEquals(0, milk("Sữa tươi", "0", "3", null).suggestedBuyQty().compareTo(new BigDecimal("3")));
    }

    @Test
    void suggestedBuyQtyUsesExactGapForGrams() {
        Item rice = new Item(
                "Gạo",
                ItemCategory.THUC_PHAM,
                ItemLocation.KHO,
                ItemUnit.G,
                new BigDecimal("500"),
                new BigDecimal("1000"),
                null,
                null);

        assertEquals(0, rice.suggestedBuyQty().compareTo(new BigDecimal("500")));
    }

    @Test
    void sameNameAndLocationIgnoresCase() {
        Item item = milk("Sữa tươi", "2", "1", null);

        assertTrue(item.sameNameAndLocation("  SỮA TƯƠI ", ItemLocation.TU_LANH));
        assertFalse(item.sameNameAndLocation("Sữa tươi", ItemLocation.KHO));
    }

    private static Item milk(String name, String qty, String threshold, String note) {
        return new Item(
                name,
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal(qty),
                new BigDecimal(threshold),
                LocalDate.of(2026, 12, 22),
                note);
    }
}
