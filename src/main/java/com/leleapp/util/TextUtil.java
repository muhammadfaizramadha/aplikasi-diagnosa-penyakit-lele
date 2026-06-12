package com.leleapp.util;

import java.util.Locale;

public final class TextUtil {
    private TextUtil() {
    }

    public static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public static String upperCode(String value) {
        return clean(value).toUpperCase(Locale.ROOT);
    }

    public static boolean isBlank(String value) {
        return clean(value).isEmpty();
    }
}
