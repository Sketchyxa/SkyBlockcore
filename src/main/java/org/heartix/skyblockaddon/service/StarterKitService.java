package org.heartix.skyblockaddon.service;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public interface StarterKitService {

    void openEditor(Player player);

    void saveEditorInventory(Inventory inventory);

    ItemStack[] starterContents();
}
