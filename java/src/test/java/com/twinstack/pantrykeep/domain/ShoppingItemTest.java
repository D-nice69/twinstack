package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShoppingItemTest {

    @Test
    void newLineIsOpen() {
        ShoppingItem line = new ShoppingItem("item-1", BigDecimal.ONE);

        assertEquals(ShoppingStatus.OPEN, line.getStatus());
        assertNull(line.getPurchasedAt());
        assertNull(line.getPurchasedBy());
    }

    @Test
    void rejectsSuggestedQtyZero() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new ShoppingItem("item-1", BigDecimal.ZERO));

        assertEquals("Số lượng đề xuất phải lớn hơn 0.", ex.getMessage());
    }

    @Test
    void markPurchasedThenReopenKeepsId() {
        ShoppingItem line = new ShoppingItem("item-1", BigDecimal.ONE);
        Instant at = Instant.parse("2026-12-25T03:00:00Z");

        ShoppingItem purchased = line.markPurchased(at, "chu-ho");
        ShoppingItem reopened = purchased.reopen();

        assertEquals(line.getId(), purchased.getId());
        assertEquals(ShoppingStatus.PURCHASED, purchased.getStatus());
        assertEquals(at, purchased.getPurchasedAt());
        assertEquals("chu-ho", purchased.getPurchasedBy());
        assertEquals(line.getId(), reopened.getId());
        assertEquals(ShoppingStatus.OPEN, reopened.getStatus());
        assertNull(reopened.getPurchasedAt());
        assertNull(reopened.getPurchasedBy());
    }
}
