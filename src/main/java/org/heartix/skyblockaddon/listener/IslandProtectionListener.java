package org.heartix.skyblockaddon.listener;

import java.util.Set;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockapi.api.island.IslandRole;

public final class IslandProtectionListener implements Listener {

    private final SkyblockIslandFacade islandFacade;
    private final NamespacedKey buildPermissionKey;
    private final NamespacedKey interactPermissionKey;
    private final NamespacedKey containerPermissionKey;

    public IslandProtectionListener(
            final SkyblockIslandFacade islandFacade,
            final NamespacedKey buildPermissionKey,
            final NamespacedKey interactPermissionKey,
            final NamespacedKey containerPermissionKey
    ) {
        this.islandFacade = islandFacade;
        this.buildPermissionKey = buildPermissionKey;
        this.interactPermissionKey = interactPermissionKey;
        this.containerPermissionKey = containerPermissionKey;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(final BlockBreakEvent event) {
        if (!this.canUse(event.getPlayer(), event.getBlock(), this.buildPermissionKey)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(final BlockPlaceEvent event) {
        if (!this.canUse(event.getPlayer(), event.getBlockPlaced(), this.buildPermissionKey)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(final PlayerInteractEvent event) {
        final Block clicked = event.getClickedBlock();
        if (clicked == null) {
            return;
        }
        final NamespacedKey permission = clicked.getState() instanceof org.bukkit.block.Container
                ? this.containerPermissionKey
                : this.interactPermissionKey;
        if (!this.canUse(event.getPlayer(), clicked, permission)) {
            event.setCancelled(true);
        }
    }

    private boolean canUse(final Player player, final Block block, final NamespacedKey permissionKey) {
        final UUID islandUniqueId = this.islandFacade.getIslandAt(block.getLocation()).map(value -> value.uniqueId()).orElse(null);
        if (islandUniqueId == null) {
            return true;
        }
        if (player.hasPermission("heartskyblockcore.admin")) {
            return true;
        }
        return this.islandFacade.hasPermission(
                islandUniqueId,
                player.getUniqueId(),
                permissionKey,
                Set.of(IslandRole.OWNER, IslandRole.ADMIN, IslandRole.MEMBER)
        );
    }
}
