package org.heartix.skyblockaddon.core.service;

import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.message.SkyblockMessageService;
import org.jetbrains.annotations.NotNull;

public final class CoreMessageService implements SkyblockMessageService {

    private final SkyblockRuntimeStore store;

    public CoreMessageService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public void sendPlayerMessage(final @NotNull UUID playerUniqueId, final @NotNull Component message) {
        final Player player = Bukkit.getPlayer(playerUniqueId);
        if (player != null) {
            player.sendMessage(message);
        }
    }

    @Override
    public void sendPlayerActionBar(final @NotNull UUID playerUniqueId, final @NotNull Component message) {
        final Player player = Bukkit.getPlayer(playerUniqueId);
        if (player != null) {
            player.sendActionBar(message);
        }
    }

    @Override
    public void sendPlayerTitle(final @NotNull UUID playerUniqueId, final @NotNull Component title, final @NotNull Component subtitle) {
        final Player player = Bukkit.getPlayer(playerUniqueId);
        if (player != null) {
            player.showTitle(Title.title(title, subtitle));
        }
    }

    @Override
    public void sendIslandMessage(final @NotNull UUID islandUniqueId, final @NotNull Component message) {
        final var island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return;
        }
        island.members().forEach(member -> this.sendPlayerMessage(member.playerUniqueId(), message));
    }

    @Override
    public void sendIslandRoleMessage(final @NotNull UUID islandUniqueId, final @NotNull IslandRole minimumRole, final @NotNull Component message) {
        final var island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return;
        }
        island.members().stream()
                .filter(member -> member.role().ordinal() <= minimumRole.ordinal())
                .forEach(member -> this.sendPlayerMessage(member.playerUniqueId(), message));
    }
}
