package org.heartix.skyblockaddon.integration.skyblock;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.service.CoreIslandService;
import org.heartix.skyblockapi.api.island.IslandOperationResult;
import org.heartix.skyblockapi.api.island.IslandOperationStatus;
import org.heartix.skyblockapi.api.island.IslandPermission;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.island.SimpleIslandPermission;
import org.heartix.skyblockapi.api.island.SkyblockIsland;
import org.heartix.skyblockapi.api.service.SkyblockCapability;

public final class SkyblockIslandFacade {

    private final Plugin plugin;
    private final SkyblockPlatformFacade platformFacade;
    private final SkyblockCapabilityGuard capabilityGuard;

    public SkyblockIslandFacade(
            final Plugin plugin,
            final SkyblockPlatformFacade platformFacade,
            final SkyblockCapabilityGuard capabilityGuard
    ) {
        this.plugin = plugin;
        this.platformFacade = platformFacade;
        this.capabilityGuard = capabilityGuard;
    }

    public Optional<UUID> findPrimaryIsland(final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .flatMap(platform -> platform.players().getPrimaryIslandUniqueId(playerUniqueId))
                .or(() -> this.getIslands(playerUniqueId).stream().findFirst().map(SkyblockIsland::uniqueId));
    }

    public Collection<SkyblockIsland> getIslands(final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.islands().getIslands(playerUniqueId))
                .orElse(List.of());
    }

    public Optional<SkyblockIsland> getIsland(final UUID islandUniqueId) {
        return this.platformFacade.platform().flatMap(platform -> platform.islands().getIsland(islandUniqueId));
    }

    public Optional<SkyblockIsland> getIslandAt(final Location location) {
        return this.platformFacade.platform().flatMap(platform -> platform.islands().getIslandAt(location));
    }

    public IslandOperationResult createIsland(final UUID ownerUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.islands().createIsland(ownerUniqueId, this.plugin))
                .orElseGet(() -> new IslandOperationResult(IslandOperationStatus.FAILED, null));
    }

    public IslandOperationResult deleteIsland(final UUID islandUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.islands().deleteIsland(islandUniqueId, this.plugin))
                .orElseGet(() -> new IslandOperationResult(IslandOperationStatus.FAILED, islandUniqueId));
    }

    public void registerManagementPermission(final NamespacedKey permissionKey, final String description) {
        this.registerPermission(new SimpleIslandPermission(permissionKey, description, Set.of(IslandRole.OWNER, IslandRole.ADMIN)));
    }

    public void registerPermission(final IslandPermission permission) {
        this.platformFacade.platform().ifPresent(platform -> {
            if (!this.capabilityGuard.supports(SkyblockCapability.ISLAND_PERMISSION_REGISTRY)) {
                return;
            }
            if (platform.islands().isPermissionRegistered(permission.key())) {
                return;
            }
            platform.islands().registerPermission(this.plugin, permission);
        });
    }

    public boolean hasManagementPermission(
            final UUID islandUniqueId,
            final UUID playerUniqueId,
            final NamespacedKey permissionKey
    ) {
        return this.hasPermission(islandUniqueId, playerUniqueId, permissionKey, Set.of(IslandRole.OWNER, IslandRole.ADMIN));
    }

    public boolean hasPermission(
            final UUID islandUniqueId,
            final UUID playerUniqueId,
            final NamespacedKey permissionKey,
            final Set<IslandRole> fallbackRoles
    ) {
        final Optional<SkyblockIsland> islandOptional = this.getIsland(islandUniqueId);
        if (islandOptional.isEmpty()) {
            return false;
        }
        if (this.capabilityGuard.supports(SkyblockCapability.ISLAND_PERMISSION_CHECKS)) {
            return this.platformFacade.platform()
                    .map(platform -> platform.islands().hasPermission(islandUniqueId, playerUniqueId, permissionKey))
                    .orElse(false);
        }
        return islandOptional.get()
                .member(playerUniqueId)
                .map(member -> fallbackRoles.contains(member.role()))
                .orElse(false);
    }

    public boolean resizeIslandBounds(final UUID islandUniqueId, final int newRadius) {
        return this.platformFacade.platform()
                .map(platform -> platform.islands())
                .filter(CoreIslandService.class::isInstance)
                .map(CoreIslandService.class::cast)
                .map(service -> service.resizeIslandBounds(islandUniqueId, newRadius))
                .orElse(false);
    }

    public boolean setRolePermissionOverride(
            final UUID islandUniqueId,
            final IslandRole role,
            final NamespacedKey permissionKey,
            final Boolean allowed
    ) {
        return this.platformFacade.platform()
                .map(platform -> platform.islands().setRolePermissionOverride(islandUniqueId, role, permissionKey, allowed, this.plugin))
                .orElse(false);
    }

    public int islandBorderRadius(final UUID islandUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.islands())
                .filter(CoreIslandService.class::isInstance)
                .map(CoreIslandService.class::cast)
                .map(service -> service.borderRadiusForIsland(islandUniqueId))
                .orElse(4);
    }
}
