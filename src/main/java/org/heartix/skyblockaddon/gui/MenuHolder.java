package org.heartix.skyblockaddon.gui;

import java.util.HashMap;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public final class MenuHolder implements InventoryHolder {

    private final Component title;
    private final int size;
    private Inventory inventory;
    private final Map<Integer, MenuButton> buttons = new HashMap<>();

    public MenuHolder(final Component title, final int size) {
        this.title = title;
        this.size = size;
    }

    @Override
    public Inventory getInventory() {
        if (this.inventory == null) {
            this.inventory = Bukkit.createInventory(this, this.size, this.title);
        }
        return this.inventory;
    }

    public void fill(final ItemStack filler) {
        final Inventory inventory = this.getInventory();
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            if (inventory.getItem(slot) == null) {
                inventory.setItem(slot, filler.clone());
            }
        }
    }

    public void setButton(final int slot, final ItemStack itemStack, final MenuButton menuButton) {
        this.getInventory().setItem(slot, itemStack);
        this.buttons.put(slot, menuButton);
    }

    public MenuButton button(final int slot) {
        return this.buttons.get(slot);
    }

    public void open(final Player player) {
        player.openInventory(this.getInventory());
    }
}
