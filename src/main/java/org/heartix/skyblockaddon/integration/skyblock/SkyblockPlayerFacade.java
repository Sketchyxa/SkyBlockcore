package org.heartix.skyblockaddon.integration.skyblock;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.player.IslandInvite;
import org.heartix.skyblockapi.api.player.IslandPlayerActionResult;

public final class SkyblockPlayerFacade {

    private final Plugin plugin;
    private final SkyblockPlatformFacade platformFacade;

    public SkyblockPlayerFacade(final Plugin plugin, final SkyblockPlatformFacade platformFacade) {
        this.plugin = plugin;
        this.platformFacade = platformFacade;
    }

    public Collection<IslandInvite> pendingInvites(final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().getPendingInvites(playerUniqueId))
                .orElse(List.of());
    }

    public Optional<IslandInvite> pendingInvite(final UUID islandUniqueId, final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .flatMap(platform -> platform.players().getPendingInvite(islandUniqueId, playerUniqueId));
    }

    public IslandPlayerActionResult invitePlayer(final UUID islandUniqueId, final UUID actorUniqueId, final UUID targetUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().invitePlayer(islandUniqueId, actorUniqueId, targetUniqueId, this.plugin))
                .orElseThrow();
    }

    public IslandPlayerActionResult acceptInvite(final UUID islandUniqueId, final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().acceptInvite(islandUniqueId, playerUniqueId, this.plugin))
                .orElseThrow();
    }

    public IslandPlayerActionResult declineInvite(final UUID islandUniqueId, final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().declineInvite(islandUniqueId, playerUniqueId, this.plugin))
                .orElseThrow();
    }

    public IslandPlayerActionResult kickPlayer(final UUID islandUniqueId, final UUID actorUniqueId, final UUID targetUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().kickPlayer(islandUniqueId, actorUniqueId, targetUniqueId, this.plugin))
                .orElseThrow();
    }

    public IslandPlayerActionResult leaveIsland(final UUID islandUniqueId, final UUID playerUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().leaveIsland(islandUniqueId, playerUniqueId, this.plugin))
                .orElseThrow();
    }

    public IslandPlayerActionResult transferOwnership(final UUID islandUniqueId, final UUID actorUniqueId, final UUID targetUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().transferOwnership(islandUniqueId, actorUniqueId, targetUniqueId, this.plugin))
                .orElseThrow();
    }

    public IslandPlayerActionResult setRole(final UUID islandUniqueId, final UUID actorUniqueId, final UUID targetUniqueId, final IslandRole role) {
        return this.platformFacade.platform()
                .map(platform -> platform.players().setRole(islandUniqueId, actorUniqueId, targetUniqueId, role, this.plugin))
                .orElseThrow();
    }
}
