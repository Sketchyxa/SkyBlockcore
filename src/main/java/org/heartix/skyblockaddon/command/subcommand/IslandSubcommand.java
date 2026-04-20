package org.heartix.skyblockaddon.command.subcommand;

import java.util.List;
import org.bukkit.entity.Player;

public interface IslandSubcommand {

    String name();

    boolean execute(Player player, String[] args);

    List<String> tabComplete(Player player, String[] args);
}
