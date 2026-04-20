package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import java.util.Map;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandWorkflowService;

public final class DeleteSubcommand implements IslandSubcommand {

    private final IslandWorkflowService islandWorkflowService;
    private final MessageService messageService;

    public DeleteSubcommand(final IslandWorkflowService islandWorkflowService, final MessageService messageService) {
        this.islandWorkflowService = islandWorkflowService;
        this.messageService = messageService;
    }

    @Override
    public String name() {
        return "delete";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        if (args.length < 2 || !"confirm".equalsIgnoreCase(args[1])) {
            this.messageService.send(player, "usage.delete", Map.of());
            return true;
        }
        this.islandWorkflowService.deleteIsland(player);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        return args.length == 2 ? List.of("confirm") : List.of();
    }
}
