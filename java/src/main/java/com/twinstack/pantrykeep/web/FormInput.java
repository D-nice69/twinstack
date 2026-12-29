package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.i18n.Messages;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Đọc chuỗi tháng/ngày thành kiểu domain. API báo cáo dùng {@code monthOrNull}.
 */
public final class FormInput {
    public static final DateTimeFormatter DATE_UI =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter MONTH_UI =
            DateTimeFormatter.ofPattern("MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_ISO =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private FormInput() {
    }

    public static BigDecimal decimal(String raw, String field) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(Messages.get("error.input.blank", field));
        }
        try {
            return new BigDecimal(raw.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(Messages.get("error.input.notNumber", field));
        }
    }

    public static <E extends Enum<E>> E choice(Class<E> type, String raw, String field) {
        E value = choiceOrNull(type, raw);
        if (value == null) {
            throw new IllegalArgumentException(Messages.get("error.input.invalid", field));
        }
        return value;
    }

    public static <E extends Enum<E>> E choiceOrNull(Class<E> type, String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(type, raw.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static LocalDate optionalDate(String raw) {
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
            throw new IllegalArgumentException(Messages.get("error.item.expiry.invalid"));
        }
    }

    public static YearMonth monthOrNull(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return YearMonth.parse(raw.trim(), MONTH_UI);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public static String trimToNull(String raw) {
        return raw == null || raw.isBlank() ? null : raw.trim();
    }
}
