package org.heartix.skyblockaddon.core.model;

import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.heartix.skyblockapi.api.generator.IslandGenerator;
import org.jetbrains.annotations.NotNull;

public final class RuntimeIslandGenerator implements IslandGenerator {

    private final UUID uniqueId;
    private final UUID islandUniqueId;
    private final NamespacedKey typeKey;
    private final Location location;
    private boolean enabled;

    public RuntimeIslandGenerator(
            final UUID uniqueId,
            final UUID islandUniqueId,
            final NamespacedKey typeKey,
            final Location location,
            final boolean enabled
    ) {
        this.uniqueId = uniqueId;
        this.islandUniqueId = islandUniqueId;
        this.typeKey = typeKey;
        this.location = location.clone();
        this.enabled = enabled;
    }

    @Override
    public @NotNull UUID uniqueId() {
        return this.uniqueId;
    }

    @Override
    public @NotNull UUID islandUniqueId() {
        return this.islandUniqueId;
    }

    @Override
    public @NotNull NamespacedKey typeKey() {
        return this.typeKey;
    }

    @Override
    public @NotNull Location location() {
        return this.location.clone();
    }

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }
}
