package com.twinstack.pantrykeep.api;

import java.util.Locale;

/**
 * Khớp tên kiểu SQL {@code LIKE '%query%'}, không phân biệt hoa thường.
 * {@code %} và {@code _} được hiểu là ký tự thường, không phải wildcard.
 */
public final class NameLike {
    private static final Locale VI = Locale.forLanguageTag("vi-VN");

    private NameLike() {
    }

    public static boolean matches(String value, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        if (value == null) {
            return false;
        }
        return value.toLowerCase(VI).contains(query.trim().toLowerCase(VI));
    }
}
