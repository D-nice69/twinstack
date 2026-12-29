package com.twinstack.pantrykeep.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameLikeTest {

    @Test
    void blankQueryMatchesEverything() {
        assertTrue(NameLike.matches("Sữa tươi", null));
        assertTrue(NameLike.matches("Sữa tươi", "  "));
    }

    @Test
    void substringIsCaseInsensitiveLikeSqlLike() {
        assertTrue(NameLike.matches("Sữa tươi demo", "sữa"));
        assertTrue(NameLike.matches("Sữa tươi demo", "TƯƠI"));
        assertFalse(NameLike.matches("Gạo demo", "sữa"));
    }

    @Test
    void percentAndUnderscoreAreLiterals() {
        assertFalse(NameLike.matches("Sữa tươi", "%"));
        assertTrue(NameLike.matches("100% sữa", "100%"));
        assertFalse(NameLike.matches("Sữa", "_"));
    }
}
