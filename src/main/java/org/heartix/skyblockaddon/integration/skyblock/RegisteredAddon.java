package org.heartix.skyblockaddon.integration.skyblock;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockapi.api.addon.SkyblockAddon;
import org.jetbrains.annotations.NotNull;

public record RegisteredAddon(
        @NotNull NamespacedKey key,
        @NotNull Plugin plugin,
        @NotNull String displayName
) implements SkyblockAddon {
}
