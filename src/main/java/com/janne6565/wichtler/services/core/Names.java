package com.janne6565.wichtler.services.core;

import java.util.Locale;

/** Display names are trimmed and single-spaced; uniqueness ignores case. */
public final class Names {

    private Names() {}

    public static String clean(String name) {
        return name == null ? "" : name.strip().replaceAll("\\s+", " ");
    }

    public static String key(String name) {
        return clean(name).toLowerCase(Locale.ROOT);
    }

    /** Optional free text: blank becomes null so "cleared" and "never set" look the same. */
    public static String optional(String text) {
        if (text == null) {
            return null;
        }
        String stripped = text.strip();
        return stripped.isEmpty() ? null : stripped;
    }
}
