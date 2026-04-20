package org.heartix.skyblockaddon.core.model;

import java.util.Optional;
import org.bukkit.Location;
import org.heartix.skyblockapi.api.island.IslandBounds;
import org.heartix.skyblockapi.api.island.IslandGeometry;
import org.jetbrains.annotations.NotNull;

public final class RuntimeIslandGeometry implements IslandGeometry {

    private final String worldName;
    private final Location center;
    private final Location home;
    private IslandBounds bounds;

    public RuntimeIslandGeometry(
            final @NotNull String worldName,
            final @NotNull Location center,
            final @NotNull Location home,
            final @NotNull IslandBounds bounds
    ) {
        this.worldName = worldName;
        this.center = center.clone();
        this.home = home.clone();
        this.bounds = bounds;
    }

    @Override
    public @NotNull String worldName() {
        return this.worldName;
    }

    @Override
    public @NotNull Optional<Location> center() {
        return Optional.of(this.center.clone());
    }

    @Override
    public @NotNull Optional<Location> home() {
        return Optional.of(this.home.clone());
    }

    @Override
    public @NotNull Optional<IslandBounds> bounds() {
        return Optional.of(this.bounds);
    }

    public void setBounds(final @NotNull IslandBounds bounds) {
        this.bounds = bounds;
    }
}
