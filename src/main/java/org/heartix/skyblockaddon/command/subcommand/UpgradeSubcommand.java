package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.service.IslandTerritoryService;

public final class UpgradeSubcommand implements IslandSubcommand {

    private final IslandTerritoryService territoryService;

    public UpgradeSubcommand(final IslandTerritoryService territoryService) {
        this.territoryService = territoryService;
    }

    @Override
    public String name() {
        return "upgrade";
    }

    @Override
    public boolean execute(final Player player, final String[] args) {
        this.territoryService.openMenu(player);
        return true;
    }

    @Override
    public List<String> tabComplete(final Player player, final String[] args) {
        return List.of();
    }
}
