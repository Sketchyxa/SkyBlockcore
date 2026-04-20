package org.heartix.skyblockaddon.integration.skyblock;

import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.service.SkyblockCapability;

public final class SkyblockMessageFacade {

    private final SkyblockPlatformFacade platformFacade;
    private final SkyblockCapabilityGuard capabilityGuard;

    public SkyblockMessageFacade(
            final SkyblockPlatformFacade platformFacade,
            final SkyblockCapabilityGuard capabilityGuard
    ) {
        this.platformFacade = platformFacade;
        this.capabilityGuard = capabilityGuard;
    }

    public void sendPlayerMessage(final UUID playerUniqueId, final Component component) {
        if (this.capabilityGuard.supports(SkyblockCapability.MESSAGING)) {
            this.platformFacade.platform().ifPresent(platform -> platform.messages().sendPlayerMessage(playerUniqueId, component));
            return;
        }
        final Player player = Bukkit.getPlayer(playerUniqueId);
        if (player != null) {
            player.sendMessage(component);
        }
    }

    public void sendPlayerActionBar(final UUID playerUniqueId, final Component component) {
        if (this.capabilityGuard.supports(SkyblockCapability.MESSAGING)) {
            this.platformFacade.platform().ifPresent(platform -> platform.messages().sendPlayerActionBar(playerUniqueId, component));
            return;
        }
        final Player player = Bukkit.getPlayer(playerUniqueId);
        if (player != null) {
            player.sendActionBar(component);
        }
    }

    public void sendPlayerTitle(final UUID playerUniqueId, final Component title, final Component subtitle) {
        if (this.capabilityGuard.supports(SkyblockCapability.MESSAGING)) {
            this.platformFacade.platform().ifPresent(platform -> platform.messages().sendPlayerTitle(playerUniqueId, title, subtitle));
            return;
        }
        final Player player = Bukkit.getPlayer(playerUniqueId);
        if (player != null) {
            player.showTitle(net.kyori.adventure.title.Title.title(title, subtitle));
        }
    }

    public void sendIslandMessage(final UUID islandUniqueId, final Component component) {
        if (this.capabilityGuard.supports(SkyblockCapability.MESSAGING)) {
            this.platformFacade.platform().ifPresent(platform -> platform.messages().sendIslandMessage(islandUniqueId, component));
        }
    }

    public void sendIslandRoleMessage(final UUID islandUniqueId, final IslandRole minimumRole, final Component component) {
        if (this.capabilityGuard.supports(SkyblockCapability.MESSAGING)) {
            this.platformFacade.platform().ifPresent(
                    platform -> platform.messages().sendIslandRoleMessage(islandUniqueId, minimumRole, component)
            );
        }
    }
}
