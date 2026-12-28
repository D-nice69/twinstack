package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StockMovementTest {

    @Test
    void snapshotsItemNameUnitAndActor() {
        Item milk = milk();

        StockMovement movement = new StockMovement(milk, MovementType.CONSUME, new BigDecimal("-1"), " Pha cafe ");

        assertEquals(milk.getId(), movement.getItemId());
        assertEquals("Sữa tươi", movement.getItemName());
        assertEquals(ItemUnit.HOP, movement.getUnit());
        assertEquals("Pha cafe", movement.getReason());
        assertEquals(StockMovement.CONSOLE_ACTOR, movement.getCreatedBy());
    }

    @Test
    void blankReasonBecomesNull() {
        StockMovement movement = new StockMovement(milk(), MovementType.IN, BigDecimal.ONE, "  ");

        assertNull(movement.getReason());
    }

    @Test
    void rejectsZeroDelta() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new StockMovement(milk(), MovementType.ADJUST, BigDecimal.ZERO, null));

        assertEquals("Biến động tồn phải khác 0.", ex.getMessage());
    }

    @Test
    void rejectsReasonLongerThan200() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new StockMovement(milk(), MovementType.IN, BigDecimal.ONE, "x".repeat(201)));

        assertEquals("Lý do tối đa 200 ký tự.", ex.getMessage());
    }

    private static Item milk() {
        return new Item(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal("2"),
                BigDecimal.ONE,
                LocalDate.of(2026, 12, 22),
                null);
    }
}
