package org.heartix.skyblockaddon.config;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.heartix.skyblockaddon.config.model.MenuItemSpec;
import org.heartix.skyblockaddon.config.model.MenuSpec;

public final class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private YamlConfiguration messages;
    private YamlConfiguration menus;
    private final Map<String, MenuSpec> menuSpecs = new LinkedHashMap<>();

    public ConfigManager(final JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        this.plugin.saveDefaultConfig();
        this.saveIfMissing("messages.yml");
        this.saveIfMissing("menus.yml");
        this.plugin.reloadConfig();
        this.config = this.plugin.getConfig();
        this.messages = this.loadYaml("messages.yml");
        this.menus = this.loadYaml("menus.yml");
        this.menuSpecs.clear();
        this.parseMenus();
    }

    public FileConfiguration config() {
        return this.config;
    }

    public YamlConfiguration messages() {
        return this.messages;
    }

    public MenuSpec menu(final String id) {
        return this.menuSpecs.get(id);
    }

    public Optional<Sound> sound(final String path) {
        final String raw = this.config.getString(path);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Sound.valueOf(raw.toUpperCase()));
        } catch (final IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    public Optional<Particle> particle(final String path) {
        final String raw = this.config.getString(path);
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Particle.valueOf(raw.toUpperCase()));
        } catch (final IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    private void parseMenus() {
        for (final String key : List.of("create", "main", "territory")) {
            final ConfigurationSection section = this.menus.getConfigurationSection(key);
            if (section == null) {
                continue;
            }
            final MenuItemSpec filler = this.parseItem(section.getConfigurationSection("filler"), -1);
            final Map<String, MenuItemSpec> buttons = new LinkedHashMap<>();
            final ConfigurationSection buttonSection = section.getConfigurationSection("buttons");
            if (buttonSection != null) {
                for (final String buttonKey : buttonSection.getKeys(false)) {
                    buttons.put(buttonKey, this.parseItem(buttonSection.getConfigurationSection(buttonKey), -1));
                }
            }
            final int backSlot = section.getInt("back-slot", -1);
            final MenuItemSpec backItem = this.parseItem(section.getConfigurationSection("back-item"), backSlot);
            this.menuSpecs.put(
                    key,
                    new MenuSpec(
                            section.getString("title", key),
                            section.getInt("size", 54),
                            filler,
                            buttons,
                            section.getIntegerList("content-slots"),
                            backSlot,
                            backItem
                    )
            );
        }
    }

    private MenuItemSpec parseItem(final ConfigurationSection section, final int defaultSlot) {
        if (section == null) {
            return new MenuItemSpec(defaultSlot, Material.STONE, 1, " ", List.of(), false, null);
        }
        final Sound sound = this.parseSound(section.getString("sound"));
        return new MenuItemSpec(
                section.getInt("slot", defaultSlot),
                this.parseMaterial(section.getString("material"), Material.STONE),
                Math.max(1, section.getInt("amount", 1)),
                section.getString("name", " "),
                section.getStringList("lore"),
                section.getBoolean("glow", false),
                sound
        );
    }

    private Material parseMaterial(final String rawMaterial, final Material fallback) {
        if (rawMaterial == null || rawMaterial.isBlank()) {
            return fallback;
        }
        final Material material = Material.matchMaterial(rawMaterial);
        return material == null ? fallback : material;
    }

    private Sound parseSound(final String rawSound) {
        if (rawSound == null || rawSound.isBlank()) {
            return null;
        }
        try {
            return Sound.valueOf(rawSound.toUpperCase());
        } catch (final IllegalArgumentException exception) {
            return null;
        }
    }

    private void saveIfMissing(final String fileName) {
        final File file = new File(this.plugin.getDataFolder(), fileName);
        if (!file.exists()) {
            this.plugin.saveResource(fileName, false);
        }
    }

    private YamlConfiguration loadYaml(final String fileName) {
        return YamlConfiguration.loadConfiguration(new File(this.plugin.getDataFolder(), fileName));
    }
}
