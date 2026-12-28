package com.twinstack.pantrykeep.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpiryCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 25);

    @Test
    void noExpiryIsNone() {
        assertEquals(ExpiryStatus.NONE, ExpiryCalculator.status(itemExpiring(null, "1"), TODAY));
    }

    @Test
    void yesterdayIsExpired() {
        assertEquals(ExpiryStatus.EXPIRED, ExpiryCalculator.status(itemExpiring(TODAY.minusDays(1), "1"), TODAY));
    }

    @Test
    void todayIsSoon() {
        assertEquals(ExpiryStatus.SOON, ExpiryCalculator.status(itemExpiring(TODAY, "1"), TODAY));
    }

    @Test
    void todayPlusThreeIsSoon() {
        assertEquals(ExpiryStatus.SOON, ExpiryCalculator.status(itemExpiring(TODAY.plusDays(3), "1"), TODAY));
    }

    @Test
    void todayPlusFourIsFresh() {
        assertEquals(ExpiryStatus.FRESH, ExpiryCalculator.status(itemExpiring(TODAY.plusDays(4), "1"), TODAY));
    }

    @Test
    void alertNeedsStock() {
        assertTrue(ExpiryCalculator.isAlert(itemExpiring(TODAY.minusDays(1), "1"), TODAY));
        assertFalse(ExpiryCalculator.isAlert(itemExpiring(TODAY.minusDays(1), "0"), TODAY));
    }

    @Test
    void freshOrNoExpiryIsNotAlert() {
        assertFalse(ExpiryCalculator.isAlert(itemExpiring(TODAY.plusDays(4), "1"), TODAY));
        assertFalse(ExpiryCalculator.isAlert(itemExpiring(null, "1"), TODAY));
    }

    private static Item itemExpiring(LocalDate expiry, String qty) {
        return new Item(
                "Sữa tươi",
                ItemCategory.DO_UONG,
                ItemLocation.TU_LANH,
                ItemUnit.HOP,
                new BigDecimal(qty),
                BigDecimal.ONE,
                expiry,
                null);
    }
}
