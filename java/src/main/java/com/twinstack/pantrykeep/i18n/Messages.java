package com.twinstack.pantrykeep.i18n;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Properties;

/**
 * Đọc chữ người dùng từ {@code messages.properties} (mặc định vi-VN).
 * Console không chạy Spring nên không dùng {@code MessageSource}.
 */
public final class Messages {
    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final Properties BUNDLE = load();

    private Messages() {
    }

    public static String get(String key, Object... args) {
        String pattern = BUNDLE.getProperty(key);
        if (pattern == null) {
            throw new IllegalStateException("Missing message key: " + key);
        }
        if (args == null || args.length == 0) {
            return pattern;
        }
        return new MessageFormat(pattern, DEFAULT_LOCALE).format(args);
    }

    public static boolean matches(String key, String message) {
        return get(key).equals(message);
    }

    public static boolean has(String key) {
        return BUNDLE.containsKey(key);
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Messages.class.getClassLoader().getResourceAsStream("messages.properties")) {
            if (in == null) {
                throw new IllegalStateException("Missing messages.properties");
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return properties;
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
