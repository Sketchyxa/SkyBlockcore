package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.spawn.IslandSpawnPoint;
import org.heartix.skyblockapi.api.spawn.IslandSpawnService;
import org.heartix.skyblockapi.api.spawn.SimpleIslandSpawnPoint;
import org.jetbrains.annotations.NotNull;

public final class CoreSpawnService implements IslandSpawnService {

    private final SkyblockRuntimeStore store;

    public CoreSpawnService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public @NotNull Optional<IslandSpawnPoint> getSpawnPoint(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey spawnKey) {
        return Optional.ofNullable(this.store.spawnPoints.getOrDefault(islandUniqueId, java.util.Map.of()).get(spawnKey));
    }

    @Override
    public @NotNull Collection<IslandSpawnPoint> getSpawnPoints(final @NotNull UUID islandUniqueId) {
        return List.copyOf(this.store.spawnPoints.getOrDefault(islandUniqueId, java.util.Map.of()).values());
    }

    @Override
    public @NotNull Optional<IslandSpawnPoint> getDefaultSpawnPoint(final @NotNull UUID islandUniqueId) {
        final NamespacedKey key = this.store.defaultSpawnKeys.get(islandUniqueId);
        return key == null ? Optional.empty() : this.getSpawnPoint(islandUniqueId, key);
    }

    @Override
    public @NotNull IslandSpawnPoint setSpawnPoint(
            final @NotNull UUID islandUniqueId,
            final @NotNull NamespacedKey spawnKey,
            final @NotNull Location location,
            final @NotNull Plugin source
    ) {
        final IslandSpawnPoint spawnPoint = new SimpleIslandSpawnPoint(islandUniqueId, spawnKey, location);
        this.store.spawnPoints.computeIfAbsent(islandUniqueId, ignored -> new java.util.LinkedHashMap<>()).put(spawnKey, spawnPoint);
        return spawnPoint;
    }

    @Override
    public boolean removeSpawnPoint(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey spawnKey, final @NotNull Plugin source) {
        return this.store.spawnPoints.getOrDefault(islandUniqueId, java.util.Map.of()).remove(spawnKey) != null;
    }

    @Override
    public boolean setDefaultSpawnPoint(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey spawnKey, final @NotNull Plugin source) {
        if (this.getSpawnPoint(islandUniqueId, spawnKey).isEmpty()) {
            return false;
        }
        this.store.defaultSpawnKeys.put(islandUniqueId, spawnKey);
        return true;
    }

    @Override
    public boolean teleportToDefaultSpawn(final @NotNull Player player, final @NotNull UUID islandUniqueId) {
        final Optional<IslandSpawnPoint> spawnPoint = this.getDefaultSpawnPoint(islandUniqueId);
        if (spawnPoint.isEmpty()) {
            return false;
        }
        return player.teleport(spawnPoint.get().location());
    }
}
