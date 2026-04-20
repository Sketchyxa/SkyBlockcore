package org.heartix.skyblockaddon.service;

import org.bukkit.entity.Player;

public interface IslandWorkflowService {

    void openEntryMenu(Player player);

    void openCreateMenu(Player player);

    void openMainMenu(Player player);

    void createIsland(Player player);

    void deleteIsland(Player player);

    void goHome(Player player);

    void sendHelp(Player player);
}
