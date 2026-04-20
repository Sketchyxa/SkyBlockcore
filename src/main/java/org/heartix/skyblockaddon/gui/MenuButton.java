package org.heartix.skyblockaddon.gui;

import org.bukkit.event.inventory.InventoryClickEvent;

@FunctionalInterface
public interface MenuButton {

    void handle(InventoryClickEvent event);
}
