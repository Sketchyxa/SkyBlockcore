package org.heartix.skyblockaddon.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class StarterKitEditorHolder implements InventoryHolder {

    private final Component title;
    private final int size;
    private Inventory inventory;

    public StarterKitEditorHolder(final Component title, final int size) {
        this.title = title;
        this.size = size;
    }

    @Override
    public @NotNull Inventory getInventory() {
        if (this.inventory == null) {
            this.inventory = Bukkit.createInventory(this, this.size, this.title);
        }
        return this.inventory;
    }
}
