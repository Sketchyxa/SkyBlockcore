package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.model.RuntimeIsland;
import org.heartix.skyblockaddon.core.model.RuntimeIslandGeometry;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockaddon.core.world.EmptySkyblockChunkGenerator;
import org.heartix.skyblockaddon.core.world.StarterIslandRenderer;
import org.heartix.skyblockaddon.service.StarterKitService;
import org.heartix.skyblockapi.api.island.IslandOperationResult;
import org.heartix.skyblockapi.api.island.IslandOperationStatus;
import org.heartix.skyblockapi.api.island.IslandPermission;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.island.SkyblockIsland;
import org.heartix.skyblockapi.api.island.IslandBounds;
import org.heartix.skyblockapi.api.spawn.SimpleIslandSpawnPoint;
import org.heartix.skyblockapi.api.island.IslandService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class CoreIslandService implements IslandService {

    private static final int ISLAND_SPACING = 256;
    private static final int BASE_BORDER_RADIUS = 6;
    private static final int BORDER_RADIUS_STEP = 3;
    private static final int ISLAND_Y = 120;

    private final Plugin plugin;
    private final SkyblockRuntimeStore store;
    private final String islandsWorldName;
    private final StarterKitService starterKitService;

    public CoreIslandService(
            final Plugin plugin,
            final SkyblockRuntimeStore store,
            final String islandsWorldName,
            final StarterKitService starterKitService
    ) {
        this.plugin = plugin;
        this.store = store;
        this.islandsWorldName = islandsWorldName;
        this.starterKitService = starterKitService;
    }

    @Override
    public @NotNull Optional<SkyblockIsland> getIsland(final @NotNull UUID islandUniqueId) {
        return Optional.ofNullable(this.store.islands.get(islandUniqueId));
    }

    @Override
    public @NotNull Collection<SkyblockIsland> getIslands(final @NotNull UUID playerUniqueId) {
        return this.store.islands.values().stream()
                .filter(island -> island.isMember(playerUniqueId))
                .map(island -> (SkyblockIsland) island)
                .toList();
    }

    @Override
    public @NotNull Optional<SkyblockIsland> getIslandAt(final @NotNull Location location) {
        return this.store.islands.values().stream()
                .filter(island -> island.geometry().map(geometry -> geometry.contains(location)).orElse(false))
                .findFirst()
                .map(island -> (SkyblockIsland) island);
    }

    @Override
    public @NotNull IslandOperationResult createIsland(final @NotNull UUID ownerUniqueId, final @NotNull Plugin source) {
        if (this.store.primaryIslands.containsKey(ownerUniqueId)) {
            return new IslandOperationResult(IslandOperationStatus.PLAYER_ALREADY_HAS_ISLAND, null);
        }
        final World world = this.pickWorld();
        if (world == null) {
            return new IslandOperationResult(IslandOperationStatus.FAILED, null);
        }
        final int index = this.store.nextIslandIndex();
        final int baseX = index * ISLAND_SPACING;
        final int baseZ = 0;
        final Location center = new Location(world, baseX + 0.5D, ISLAND_Y, baseZ + 0.5D);
        final Location home = center.clone().add(0.0D, 1.0D, 0.0D);
        final int borderRadius = this.borderRadiusForLevel(0);
        final IslandBounds bounds = new IslandBounds(
                world.getName(),
                baseX - borderRadius,
                ISLAND_Y - 32,
                baseZ - borderRadius,
                baseX + borderRadius,
                ISLAND_Y + 64,
                baseZ + borderRadius
        );
        final RuntimeIsland island = new RuntimeIsland(
                UUID.randomUUID(),
                ownerUniqueId,
                new RuntimeIslandGeometry(world.getName(), center, home, bounds)
        );
        this.store.islands.put(island.uniqueId(), island);
        this.store.primaryIslands.put(ownerUniqueId, island.uniqueId());
        this.store.progressionByIsland.put(island.uniqueId(), new org.heartix.skyblockaddon.core.model.RuntimeIslandProgression());
        this.store.spawnPoints.computeIfAbsent(island.uniqueId(), ignored -> new java.util.LinkedHashMap<>())
                .put(new NamespacedKey(this.plugin, "home"), new SimpleIslandSpawnPoint(island.uniqueId(), new NamespacedKey(this.plugin, "home"), home));
        this.store.defaultSpawnKeys.put(island.uniqueId(), new NamespacedKey(this.plugin, "home"));
        StarterIslandRenderer.generateStarterIsland(
                world,
                baseX,
                ISLAND_Y,
                baseZ,
                this.starterKitService.starterContents()
        );
        return new IslandOperationResult(IslandOperationStatus.SUCCESS, island.uniqueId());
    }

    @Override
    public @NotNull IslandOperationResult deleteIsland(final @NotNull UUID islandUniqueId, final @NotNull Plugin source) {
        final RuntimeIsland island = this.store.islands.remove(islandUniqueId);
        if (island == null) {
            return new IslandOperationResult(IslandOperationStatus.ISLAND_NOT_FOUND, islandUniqueId);
        }
        island.members().forEach(member -> this.store.primaryIslands.remove(member.playerUniqueId(), islandUniqueId));
        this.store.progressionByIsland.remove(islandUniqueId);
        this.store.spawnPoints.remove(islandUniqueId);
        this.store.defaultSpawnKeys.remove(islandUniqueId);
        this.store.generatorsByIsland.remove(islandUniqueId);
        this.store.resourcesByIsland.remove(islandUniqueId);
        this.store.islandData.remove(islandUniqueId);
        return new IslandOperationResult(IslandOperationStatus.SUCCESS, islandUniqueId);
    }

    @Override
    public void registerPermission(final @NotNull Plugin owner, final @NotNull IslandPermission permission) {
        this.store.permissions.put(permission.key(), permission);
    }

    @Override
    public @NotNull Collection<IslandPermission> getPermissions() {
        return this.store.permissions.values();
    }

    @Override
    public @NotNull Optional<Boolean> getPlayerPermissionOverride(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID playerUniqueId,
            final @NotNull NamespacedKey permissionKey
    ) {
        return Optional.ofNullable(
                this.store.playerPermissionOverrides
                        .getOrDefault(islandUniqueId, java.util.Map.of())
                        .getOrDefault(playerUniqueId, java.util.Map.of())
                        .get(permissionKey)
        );
    }

    @Override
    public @NotNull Optional<Boolean> getRolePermissionOverride(
            final @NotNull UUID islandUniqueId,
            final @NotNull IslandRole role,
            final @NotNull NamespacedKey permissionKey
    ) {
        return Optional.ofNullable(
                this.store.rolePermissionOverrides
                        .getOrDefault(islandUniqueId, java.util.Map.of())
                        .getOrDefault(role, java.util.Map.of())
                        .get(permissionKey)
        );
    }

    @Override
    public boolean setPlayerPermissionOverride(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID playerUniqueId,
            final @NotNull NamespacedKey permissionKey,
            final @Nullable Boolean allowed,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return false;
        }
        final var byIsland = this.store.playerPermissionOverrides.computeIfAbsent(islandUniqueId, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
        final var byPlayer = byIsland.computeIfAbsent(playerUniqueId, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
        if (allowed == null) {
            byPlayer.remove(permissionKey);
            if (byPlayer.isEmpty()) {
                byIsland.remove(playerUniqueId);
            }
            if (byIsland.isEmpty()) {
                this.store.playerPermissionOverrides.remove(islandUniqueId);
            }
            return true;
        }
        byPlayer.put(permissionKey, allowed);
        return true;
    }

    @Override
    public boolean setRolePermissionOverride(
            final @NotNull UUID islandUniqueId,
            final @NotNull IslandRole role,
            final @NotNull NamespacedKey permissionKey,
            final @Nullable Boolean allowed,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return false;
        }
        final var byIsland = this.store.rolePermissionOverrides.computeIfAbsent(islandUniqueId, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
        final var byRole = byIsland.computeIfAbsent(role, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
        if (allowed == null) {
            byRole.remove(permissionKey);
            if (byRole.isEmpty()) {
                byIsland.remove(role);
            }
            if (byIsland.isEmpty()) {
                this.store.rolePermissionOverrides.remove(islandUniqueId);
            }
            return true;
        }
        byRole.put(permissionKey, allowed);
        return true;
    }

    @Override
    public boolean hasPermission(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID playerUniqueId,
            final @NotNull NamespacedKey permissionKey
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return false;
        }
        final IslandRole role = island.member(playerUniqueId)
                .map(org.heartix.skyblockapi.api.island.IslandMember::role)
                .orElse(IslandRole.VISITOR);
        if (role == IslandRole.OWNER) {
            return true;
        }
        final Optional<Boolean> playerOverride = this.getPlayerPermissionOverride(islandUniqueId, playerUniqueId, permissionKey);
        if (playerOverride.isPresent()) {
            return playerOverride.get();
        }
        final Optional<Boolean> roleOverride = this.getRolePermissionOverride(islandUniqueId, role, permissionKey);
        if (roleOverride.isPresent()) {
            return roleOverride.get();
        }
        final IslandPermission permission = this.store.permissions.get(permissionKey);
        if (permission == null) {
            return role == IslandRole.ADMIN;
        }
        return permission.defaultAllowedRoles().contains(role);
    }

    private World pickWorld() {
        final World existingWorld = Bukkit.getWorld(this.islandsWorldName);
        if (existingWorld != null) {
            return existingWorld;
        }
        final WorldCreator creator = new WorldCreator(this.islandsWorldName);
        creator.generator(new EmptySkyblockChunkGenerator());
        creator.generateStructures(false);
        return creator.createWorld();
    }

    public boolean resizeIslandBounds(final UUID islandUniqueId, final int newRadius) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return false;
        }
        final RuntimeIslandGeometry geometry = (RuntimeIslandGeometry) island.geometry().orElse(null);
        if (geometry == null) {
            return false;
        }
        final World world = Bukkit.getWorld(geometry.worldName());
        final Location center = geometry.center().orElse(null);
        final IslandBounds currentBounds = geometry.bounds().orElse(null);
        if (world == null || center == null || currentBounds == null) {
            return false;
        }
        final int oldRadius = this.radiusFromBounds(center, currentBounds);
        if (newRadius <= oldRadius) {
            return true;
        }
        geometry.setBounds(new IslandBounds(
                geometry.worldName(),
                center.getBlockX() - newRadius,
                currentBounds.minY(),
                center.getBlockZ() - newRadius,
                center.getBlockX() + newRadius,
                currentBounds.maxY(),
                center.getBlockZ() + newRadius
        ));
        return true;
    }

    public int borderRadiusForIsland(final UUID islandUniqueId) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return this.borderRadiusForLevel(0);
        }
        final RuntimeIslandGeometry geometry = (RuntimeIslandGeometry) island.geometry().orElse(null);
        if (geometry == null) {
            return this.borderRadiusForLevel(0);
        }
        final Location center = geometry.center().orElse(null);
        final IslandBounds bounds = geometry.bounds().orElse(null);
        if (center == null || bounds == null) {
            return this.borderRadiusForLevel(0);
        }
        return this.radiusFromBounds(center, bounds);
    }

    private int borderRadiusForLevel(final int level) {
        return BASE_BORDER_RADIUS + (Math.max(0, level) * BORDER_RADIUS_STEP);
    }

    private int radiusFromBounds(final Location center, final IslandBounds bounds) {
        return (int) Math.round(Math.max(
                Math.abs(bounds.maxX() - center.getBlockX()),
                Math.abs(bounds.maxZ() - center.getBlockZ())
        ));
    }

}
