package io.qastarter.config;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    public static BrowserType from(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Unsupported browser '" + value + "'. Use one of: "
                    + Arrays.stream(values()).map(b -> b.name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(", ")), e);
        }
    }
}
