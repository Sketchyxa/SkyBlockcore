package org.heartix.skyblockaddon.config.model;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.jetbrains.annotations.Nullable;

public record MenuItemSpec(
        int slot,
        Material material,
        int amount,
        String name,
        List<String> lore,
        boolean glow,
        @Nullable Sound sound
) {
}
