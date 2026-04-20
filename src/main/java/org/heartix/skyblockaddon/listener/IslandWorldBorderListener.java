package org.heartix.skyblockaddon.listener;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.heartix.skyblockaddon.service.WorldBorderService;

public final class IslandWorldBorderListener implements Listener {

    private final Plugin plugin;
    private final WorldBorderService worldBorderService;

    public IslandWorldBorderListener(final Plugin plugin, final WorldBorderService worldBorderService) {
        this.plugin = plugin;
        this.worldBorderService = worldBorderService;
    }

    @EventHandler
    public void onJoin(final PlayerJoinEvent event) {
        this.applySoon(event.getPlayer().getUniqueId(), 1L);
        this.applySoon(event.getPlayer().getUniqueId(), 20L);
    }

    @EventHandler
    public void onChangedWorld(final PlayerChangedWorldEvent event) {
        this.applySoon(event.getPlayer().getUniqueId(), 1L);
    }

    @EventHandler
    public void onRespawn(final PlayerRespawnEvent event) {
        this.applySoon(event.getPlayer().getUniqueId(), 1L);
        this.applySoon(event.getPlayer().getUniqueId(), 10L);
    }

    private void applySoon(final java.util.UUID playerUniqueId, final long delayTicks) {
        Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            final var player = Bukkit.getPlayer(playerUniqueId);
            if (player != null && player.isOnline()) {
                this.worldBorderService.apply(player);
            }
        }, delayTicks);
    }
}
