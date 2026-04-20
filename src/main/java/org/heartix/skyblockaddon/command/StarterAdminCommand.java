package org.heartix.skyblockaddon.command;

import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.StarterKitService;
import org.heartix.skyblockaddon.service.WorldBorderService;

public final class StarterAdminCommand implements CommandExecutor, TabCompleter {

    private final MessageService messageService;
    private final StarterKitService starterKitService;
    private final SkyblockIslandFacade islandFacade;
    private final WorldBorderService worldBorderService;

    public StarterAdminCommand(
            final MessageService messageService,
            final StarterKitService starterKitService,
            final SkyblockIslandFacade islandFacade,
            final WorldBorderService worldBorderService
    ) {
        this.messageService = messageService;
        this.starterKitService = starterKitService;
        this.islandFacade = islandFacade;
        this.worldBorderService = worldBorderService;
    }

    @Override
    public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
        if (!(sender instanceof Player player)) {
            this.messageService.sendToCommandSender(sender, "general.player-only", Map.of());
            return true;
        }
        if (!player.hasPermission("heartskyblockcore.admin")) {
            this.messageService.send(player, "general.no-permission", Map.of());
            return true;
        }
        if (args.length == 0) {
            this.messageService.send(player, "usage.isadmin", Map.of());
            return true;
        }
        if ("starter".equalsIgnoreCase(args[0])) {
            this.starterKitService.openEditor(player);
            return true;
        }
        if ("border".equalsIgnoreCase(args[0])) {
            if (args.length < 2) {
                this.messageService.send(player, "usage.isadmin", Map.of());
                return true;
            }
            final int radius;
            try {
                radius = Integer.parseInt(args[1]);
            } catch (final NumberFormatException exception) {
                this.messageService.send(player, "admin.radius-not-number", Map.of());
                return true;
            }
            if (radius < 4) {
                this.messageService.send(player, "admin.radius-too-small", Map.of());
                return true;
            }
            final var islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
            if (islandUniqueId == null) {
                this.messageService.send(player, "general.no-island", Map.of());
                return true;
            }
            if (!this.islandFacade.resizeIslandBounds(islandUniqueId, radius)) {
                this.messageService.send(player, "admin.border-failed", Map.of());
                return true;
            }
            this.islandFacade.getIsland(islandUniqueId).ifPresent(island ->
                    island.members().forEach(member -> {
                        final Player online = Bukkit.getPlayer(member.playerUniqueId());
                        if (online != null && online.isOnline()) {
                            this.worldBorderService.apply(online);
                        }
                    })
            );
            this.messageService.send(player, "admin.border-success", Map.of("radius", Integer.toString(radius)));
            return true;
        }
        this.messageService.send(player, "usage.isadmin", Map.of());
        return true;
    }

    @Override
    public List<String> onTabComplete(final CommandSender sender, final Command command, final String alias, final String[] args) {
        if (args.length == 1) {
            return List.of("starter", "border");
        }
        if (args.length == 2 && "border".equalsIgnoreCase(args[0])) {
            return List.of("6", "8", "12", "16");
        }
        return List.of();
    }
}
