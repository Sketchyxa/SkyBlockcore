package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.service.IslandWorkflowService;

public final class MenuSubcommand implements IslandSubcommand {

    private final IslandWorkflowService islandWorkflowService;

    public MenuSubcommand(final IslandWorkflowService islandWorkflowService) {
        this.islandWorkflowService = islandWorkflowService;
    }

    @Override
    public String name() {
        return "menu";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        this.islandWorkflowService.openEntryMenu(player);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        return List.of();
    }
}
