package org.heartix.skyblockaddon.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.heartix.skyblockaddon.gui.StarterKitEditorHolder;
import org.heartix.skyblockaddon.service.StarterKitService;

public final class StarterKitEditorListener implements Listener {

    private final StarterKitService starterKitService;

    public StarterKitEditorListener(final StarterKitService starterKitService) {
        this.starterKitService = starterKitService;
    }

    @EventHandler
    public void onInventoryClose(final InventoryCloseEvent event) {
        if (event.getInventory().getHolder() instanceof StarterKitEditorHolder) {
            this.starterKitService.saveEditorInventory(event.getInventory());
        }
    }
}
