package org.heartix.skyblockaddon.model;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockapi.api.data.CommonDataCodecs;
import org.heartix.skyblockapi.api.data.DataKey;

public final class AddonKeys {

    private AddonKeys() {
    }

    public static NamespacedKey addonKey(final Plugin plugin, final String value) {
        return new NamespacedKey(plugin, value);
    }

    public static NamespacedKey managePermission(final Plugin plugin, final String value) {
        return new NamespacedKey(plugin, value);
    }

    public static NamespacedKey buildPermission(final Plugin plugin) {
        return new NamespacedKey(plugin, "build");
    }

    public static NamespacedKey interactPermission(final Plugin plugin) {
        return new NamespacedKey(plugin, "interact");
    }

    public static NamespacedKey containerPermission(final Plugin plugin) {
        return new NamespacedKey(plugin, "container");
    }

    public static DataKey<Boolean> onboardingSeen(final Plugin plugin) {
        return new DataKey<>(new NamespacedKey(plugin, "onboarding_seen"), CommonDataCodecs.BOOLEAN);
    }

    public static DataKey<Long> recreateAvailableAt(final Plugin plugin) {
        return new DataKey<>(new NamespacedKey(plugin, "recreate_available_at"), CommonDataCodecs.LONG);
    }

    public static DataKey<Integer> islandUpgradeLevel(final Plugin plugin) {
        return new DataKey<>(new NamespacedKey(plugin, "island_upgrade_level"), CommonDataCodecs.INTEGER);
    }
}
