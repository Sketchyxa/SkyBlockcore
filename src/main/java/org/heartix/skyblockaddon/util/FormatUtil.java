package org.heartix.skyblockaddon.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import org.bukkit.NamespacedKey;

public final class FormatUtil {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat(
            "#,##0.##",
            DecimalFormatSymbols.getInstance(Locale.US)
    );

    private FormatUtil() {
    }

    public static String formatNumber(final double value) {
        return DECIMAL_FORMAT.format(value);
    }

    public static String formatNumber(final long value) {
        return DECIMAL_FORMAT.format(value);
    }

    public static String key(final NamespacedKey key) {
        return key.getNamespace() + ":" + key.getKey();
    }
}
