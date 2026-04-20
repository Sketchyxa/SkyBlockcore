package org.heartix.skyblockaddon.command;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.command.subcommand.IslandSubcommand;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockPlatformFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandWorkflowService;

public final class IslandCommand implements CommandExecutor, TabCompleter {

    private final SkyblockPlatformFacade platformFacade;
    private final MessageService messageService;
    private final IslandWorkflowService islandWorkflowService;
    private final Map<String, IslandSubcommand> subcommands = new LinkedHashMap<>();

    public IslandCommand(
            final SkyblockPlatformFacade platformFacade,
            final MessageService messageService,
            final IslandWorkflowService islandWorkflowService,
            final List<IslandSubcommand> subcommands
    ) {
        this.platformFacade = platformFacade;
        this.messageService = messageService;
        this.islandWorkflowService = islandWorkflowService;
        subcommands.forEach(subcommand -> this.subcommands.put(subcommand.name(), subcommand));
    }

    @Override
    public boolean onCommand(
            final CommandSender sender,
            final Command command,
            final String label,
            final String[] args
    ) {
        if (!(sender instanceof Player player)) {
            this.messageService.sendToCommandSender(sender, "general.player-only", Map.of());
            return true;
        }
        if (!this.platformFacade.isReady()) {
            this.messageService.send(player, "general.platform-not-ready", Map.of());
            return true;
        }
        if (args.length == 0) {
            this.islandWorkflowService.openEntryMenu(player);
            return true;
        }
        final IslandSubcommand subcommand = this.subcommands.get(args[0].toLowerCase());
        if (subcommand == null) {
            this.islandWorkflowService.sendHelp(player);
            return true;
        }
        return subcommand.execute(player, args);
    }

    @Override
    public List<String> onTabComplete(
            final CommandSender sender,
            final Command command,
            final String alias,
            final String[] args
    ) {
        if (!(sender instanceof Player player)) {
            return List.of();
        }
        if (args.length == 1) {
            return this.subcommands.keySet().stream()
                    .filter(name -> name.startsWith(args[0].toLowerCase()))
                    .toList();
        }
        if (args.length > 1) {
            final IslandSubcommand subcommand = this.subcommands.get(args[0].toLowerCase());
            if (subcommand != null) {
                final List<String> completions = new ArrayList<>(subcommand.tabComplete(player, args));
                completions.removeIf(entry -> !entry.toLowerCase().startsWith(args[args.length - 1].toLowerCase()));
                return completions;
            }
        }
        return List.of();
    }
}
