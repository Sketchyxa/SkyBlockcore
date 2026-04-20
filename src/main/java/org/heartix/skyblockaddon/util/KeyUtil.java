package org.heartix.skyblockaddon.util;

import java.util.Locale;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class KeyUtil {

    private KeyUtil() {
    }

    public static NamespacedKey parseKey(final Plugin plugin, final String rawValue) {
        final String value = rawValue == null ? "" : rawValue.trim();
        final NamespacedKey parsed = NamespacedKey.fromString(value, plugin);
        if (parsed != null) {
            return parsed;
        }
        return new NamespacedKey(plugin, normalize(value));
    }

    public static String normalize(final String value) {
        return value.toLowerCase(Locale.ROOT).replace(' ', '_');
    }
}
