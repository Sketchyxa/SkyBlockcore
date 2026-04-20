package org.heartix.skyblockaddon.service.impl;

import java.util.UUID;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockapi.api.island.IslandGeometry;

public final class WorldBorderServiceImpl implements org.heartix.skyblockaddon.service.WorldBorderService {

    private final Plugin plugin;
    private final SkyblockIslandFacade islandFacade;

    public WorldBorderServiceImpl(final Plugin plugin, final SkyblockIslandFacade islandFacade) {
        this.plugin = plugin;
        this.islandFacade = islandFacade;
    }

    @Override
    public void apply(final Player player) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        if (islandUniqueId == null) {
            this.clear(player);
            return;
        }
        this.islandFacade.getIsland(islandUniqueId)
                .flatMap(island -> island.geometry())
                .ifPresentOrElse(
                        geometry -> this.applyBorder(player, islandUniqueId, geometry),
                        () -> this.clear(player)
                );
    }

    @Override
    public void clear(final Player player) {
        player.setWorldBorder(null);
    }

    private void applyBorder(final Player player, final UUID islandUniqueId, final IslandGeometry geometry) {
        final var center = geometry.center().orElse(null);
        if (center == null) {
            this.clear(player);
            return;
        }
        final int radius = this.islandFacade.islandBorderRadius(islandUniqueId);
        final WorldBorder border = this.plugin.getServer().createWorldBorder();
        border.setCenter(center.getX(), center.getZ());
        border.setSize((radius * 2.0D) + 1.0D);
        border.setWarningDistance(1);
        border.setDamageBuffer(0.0D);
        border.setDamageAmount(0.5D);
        player.setWorldBorder(border);
    }
}
