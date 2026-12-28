package com.twinstack.pantrykeep.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Đọc chuỗi từ form HTML thành kiểu domain. Lỗi luôn là IllegalArgumentException
 * với câu tiếng Việt để controller hiện lại trên form.
 */
final class FormInput {
    static final DateTimeFormatter DATE_UI =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    static final DateTimeFormatter MONTH_UI =
            DateTimeFormatter.ofPattern("MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_ISO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private FormInput() {
    }

    static BigDecimal decimal(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(field + " không được để trống.");
        }
        try {
            return new BigDecimal(raw.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(field + " phải là số.");
        }
    }

    static <E extends Enum<E>> E choice(Class<E> type, String raw, String field) {
        E value = choiceOrNull(type, raw);
        if (value == null) {
            throw new IllegalArgumentException(field + " không hợp lệ.");
        }
        return value;
    }

    static <E extends Enum<E>> E choiceOrNull(Class<E> type, String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, raw.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    static LocalDate optionalDate(String raw) {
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
            throw new IllegalArgumentException("Hạn dùng phải là ngày hợp lệ (DD/MM/YYYY).");
        }
    }

    static YearMonth monthOrNull(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return YearMonth.parse(raw.trim(), MONTH_UI);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    static String trimToNull(String raw) {
        return raw == null || raw.isBlank() ? null : raw.trim();
    }
}
