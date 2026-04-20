package org.heartix.skyblockaddon.service.impl;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.gui.StarterKitEditorHolder;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.StarterKitService;

public final class StarterKitServiceImpl implements StarterKitService {

    private final Plugin plugin;
    private final MessageService messageService;
    private final EffectService effectService;
    private final File file;
    private YamlConfiguration configuration;

    public StarterKitServiceImpl(
            final Plugin plugin,
            final MessageService messageService,
            final EffectService effectService
    ) {
        this.plugin = plugin;
        this.messageService = messageService;
        this.effectService = effectService;
        this.file = new File(plugin.getDataFolder(), "starter-kit.yml");
        this.reload();
    }

    @Override
    public void openEditor(final Player player) {
        final Component title = this.messageService.deserializeTemplate(
                this.configuration.getString("title", "<gold>Стартовый сундук</gold>"),
                Map.of()
        );
        final int size = this.configuration.getInt("size", 27);
        final StarterKitEditorHolder holder = new StarterKitEditorHolder(title, size);
        holder.getInventory().setContents(this.starterContents());
        this.effectService.openMenu(player);
        player.openInventory(holder.getInventory());
    }

    @Override
    public void saveEditorInventory(final Inventory inventory) {
        final List<ItemStack> contents = new ArrayList<>();
        for (final ItemStack itemStack : inventory.getContents()) {
            contents.add(itemStack);
        }
        this.configuration.set("contents", contents);
        this.save();
    }

    @Override
    public ItemStack[] starterContents() {
        final int size = this.configuration.getInt("size", 27);
        final ItemStack[] contents = new ItemStack[size];
        final List<?> rawContents = this.configuration.getList("contents", List.of());
        for (int index = 0; index < Math.min(size, rawContents.size()); index++) {
            final Object raw = rawContents.get(index);
            if (raw instanceof ItemStack itemStack) {
                contents[index] = itemStack.clone();
            }
        }
        return contents;
    }

    private void reload() {
        if (!this.file.exists()) {
            this.plugin.saveResource("starter-kit.yml", false);
        }
        this.configuration = YamlConfiguration.loadConfiguration(this.file);
    }

    private void save() {
        try {
            this.configuration.save(this.file);
        } catch (final IOException exception) {
            this.plugin.getLogger().warning("Не удалось сохранить starter-kit.yml: " + exception.getMessage());
        }
    }
}
