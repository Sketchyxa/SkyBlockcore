package org.heartix.skyblockaddon.core.runtime;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.model.RuntimeIsland;
import org.heartix.skyblockaddon.core.model.RuntimeIslandGeometry;
import org.heartix.skyblockaddon.core.world.EmptySkyblockChunkGenerator;
import org.heartix.skyblockapi.api.island.IslandBounds;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.spawn.SimpleIslandSpawnPoint;

public final class SkyblockRuntimePersistence {

    private final Plugin plugin;
    private final SkyblockRuntimeStore store;
    private final String islandsWorldName;
    private final File file;

    public SkyblockRuntimePersistence(
            final Plugin plugin,
            final SkyblockRuntimeStore store,
            final String islandsWorldName
    ) {
        this.plugin = plugin;
        this.store = store;
        this.islandsWorldName = islandsWorldName;
        this.file = new File(plugin.getDataFolder(), "runtime-data.yml");
    }

    public void load() {
        if (!this.file.exists()) {
            return;
        }
        this.ensureIslandsWorldLoaded();
        final YamlConfiguration yaml = YamlConfiguration.loadConfiguration(this.file);
        this.store.setNextIslandIndex(yaml.getInt("next-island-index", 0));
        this.loadIslands(yaml.getConfigurationSection("islands"));
        this.loadPlayerData(yaml.getConfigurationSection("player-data"));
        this.loadIslandData(yaml.getConfigurationSection("island-data"));
        this.loadRolePermissionOverrides(yaml.getConfigurationSection("role-permissions"));
        this.loadPlayerPermissionOverrides(yaml.getConfigurationSection("player-permissions"));
    }

    public void save() {
        if (!this.plugin.getDataFolder().exists() && !this.plugin.getDataFolder().mkdirs()) {
            this.plugin.getLogger().warning("Не удалось создать папку плагина для runtime-data.yml");
            return;
        }
        final YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("next-island-index", this.estimatedNextIslandIndex());
        this.saveIslands(yaml.createSection("islands"));
        this.saveDataMap(yaml.createSection("player-data"), this.store.playerData);
        this.saveDataMap(yaml.createSection("island-data"), this.store.islandData);
        this.saveRolePermissionOverrides(yaml.createSection("role-permissions"));
        this.savePlayerPermissionOverrides(yaml.createSection("player-permissions"));
        try {
            yaml.save(this.file);
        } catch (final IOException exception) {
            this.plugin.getLogger().warning("Не удалось сохранить runtime-data.yml: " + exception.getMessage());
        }
    }

    private void loadIslands(final ConfigurationSection islandsSection) {
        if (islandsSection == null) {
            return;
        }
        for (final String islandIdKey : islandsSection.getKeys(false)) {
            final ConfigurationSection section = islandsSection.getConfigurationSection(islandIdKey);
            if (section == null) {
                continue;
            }
            final UUID islandUniqueId = this.parseUuid(islandIdKey);
            final UUID ownerUniqueId = this.parseUuid(section.getString("owner"));
            final String worldName = section.getString("world", this.islandsWorldName);
            final World world = this.ensureWorldLoaded(worldName);
            if (islandUniqueId == null || ownerUniqueId == null || world == null) {
                continue;
            }
            final Location center = new Location(
                    world,
                    section.getDouble("center.x"),
                    section.getDouble("center.y"),
                    section.getDouble("center.z")
            );
            final Location home = new Location(
                    world,
                    section.getDouble("home.x"),
                    section.getDouble("home.y"),
                    section.getDouble("home.z")
            );
            final IslandBounds bounds = new IslandBounds(
                    worldName,
                    section.getInt("bounds.min-x"),
                    section.getInt("bounds.min-y"),
                    section.getInt("bounds.min-z"),
                    section.getInt("bounds.max-x"),
                    section.getInt("bounds.max-y"),
                    section.getInt("bounds.max-z")
            );
            final RuntimeIsland island = new RuntimeIsland(
                    islandUniqueId,
                    ownerUniqueId,
                    new RuntimeIslandGeometry(worldName, center, home, bounds)
            );
            final ConfigurationSection membersSection = section.getConfigurationSection("members");
            if (membersSection != null) {
                for (final String playerIdKey : membersSection.getKeys(false)) {
                    final UUID playerUniqueId = this.parseUuid(playerIdKey);
                    final String rawRole = membersSection.getString(playerIdKey, IslandRole.MEMBER.name());
                    if (playerUniqueId == null) {
                        continue;
                    }
                    try {
                        island.setRole(playerUniqueId, IslandRole.valueOf(rawRole));
                    } catch (final IllegalArgumentException ignored) {
                        island.setRole(playerUniqueId, IslandRole.MEMBER);
                    }
                }
            }
            island.setRole(ownerUniqueId, IslandRole.OWNER);
            island.setOwnerUniqueId(ownerUniqueId);
            this.store.islands.put(islandUniqueId, island);
            island.members().forEach(member -> this.store.primaryIslands.put(member.playerUniqueId(), islandUniqueId));

            final NamespacedKey homeKey = new NamespacedKey(this.plugin, "home");
            this.store.spawnPoints.computeIfAbsent(islandUniqueId, ignored -> new java.util.LinkedHashMap<>())
                    .put(homeKey, new SimpleIslandSpawnPoint(islandUniqueId, homeKey, home));
            this.store.defaultSpawnKeys.put(islandUniqueId, homeKey);
        }
    }

    private void saveIslands(final ConfigurationSection islandsSection) {
        for (final RuntimeIsland island : this.store.islands.values()) {
            final ConfigurationSection section = islandsSection.createSection(island.uniqueId().toString());
            final UUID ownerUniqueId = island.ownerUniqueId().orElse(null);
            final var geometry = island.geometry().orElse(null);
            final var center = geometry == null ? null : geometry.center().orElse(null);
            final var home = geometry == null ? null : geometry.home().orElse(null);
            final var bounds = geometry == null ? null : geometry.bounds().orElse(null);
            if (ownerUniqueId == null || geometry == null || center == null || home == null || bounds == null) {
                continue;
            }
            section.set("owner", ownerUniqueId.toString());
            section.set("world", geometry.worldName());
            section.set("center.x", center.getX());
            section.set("center.y", center.getY());
            section.set("center.z", center.getZ());
            section.set("home.x", home.getX());
            section.set("home.y", home.getY());
            section.set("home.z", home.getZ());
            section.set("bounds.min-x", bounds.minX());
            section.set("bounds.min-y", bounds.minY());
            section.set("bounds.min-z", bounds.minZ());
            section.set("bounds.max-x", bounds.maxX());
            section.set("bounds.max-y", bounds.maxY());
            section.set("bounds.max-z", bounds.maxZ());
            final ConfigurationSection membersSection = section.createSection("members");
            island.members().forEach(member -> membersSection.set(member.playerUniqueId().toString(), member.role().name()));
        }
    }

    private void loadPlayerData(final ConfigurationSection dataSection) {
        this.loadDataMap(dataSection, this.store.playerData);
    }

    private void loadIslandData(final ConfigurationSection dataSection) {
        this.loadDataMap(dataSection, this.store.islandData);
    }

    private void loadDataMap(
            final ConfigurationSection rootSection,
            final Map<UUID, Map<NamespacedKey, String>> target
    ) {
        if (rootSection == null) {
            return;
        }
        for (final String idKey : rootSection.getKeys(false)) {
            final UUID uniqueId = this.parseUuid(idKey);
            final ConfigurationSection entriesSection = rootSection.getConfigurationSection(idKey);
            if (uniqueId == null || entriesSection == null) {
                continue;
            }
            final Map<NamespacedKey, String> values = target.computeIfAbsent(uniqueId, ignored -> new java.util.LinkedHashMap<>());
            for (final String entryKey : entriesSection.getKeys(false)) {
                final String rawValue = entriesSection.getString(entryKey);
                if (rawValue == null) {
                    continue;
                }
                values.put(this.parseKey(entryKey), rawValue);
            }
        }
    }

    private void saveDataMap(
            final ConfigurationSection rootSection,
            final Map<UUID, Map<NamespacedKey, String>> source
    ) {
        for (final Map.Entry<UUID, Map<NamespacedKey, String>> entry : source.entrySet()) {
            final ConfigurationSection entriesSection = rootSection.createSection(entry.getKey().toString());
            for (final Map.Entry<NamespacedKey, String> valueEntry : entry.getValue().entrySet()) {
                entriesSection.set(this.keyToString(valueEntry.getKey()), valueEntry.getValue());
            }
        }
    }

    private void loadRolePermissionOverrides(final ConfigurationSection rootSection) {
        if (rootSection == null) {
            return;
        }
        for (final String islandIdKey : rootSection.getKeys(false)) {
            final UUID islandUniqueId = this.parseUuid(islandIdKey);
            final ConfigurationSection islandSection = rootSection.getConfigurationSection(islandIdKey);
            if (islandUniqueId == null || islandSection == null) {
                continue;
            }
            final Map<IslandRole, Map<NamespacedKey, Boolean>> islandOverrides =
                    this.store.rolePermissionOverrides.computeIfAbsent(islandUniqueId, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
            for (final String roleKey : islandSection.getKeys(false)) {
                final ConfigurationSection roleSection = islandSection.getConfigurationSection(roleKey);
                if (roleSection == null) {
                    continue;
                }
                try {
                    final IslandRole role = IslandRole.valueOf(roleKey);
                    final Map<NamespacedKey, Boolean> values = islandOverrides.computeIfAbsent(role, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
                    for (final String permissionKey : roleSection.getKeys(false)) {
                        values.put(this.parseKey(permissionKey), roleSection.getBoolean(permissionKey));
                    }
                } catch (final IllegalArgumentException ignored) {
                }
            }
        }
    }

    private void saveRolePermissionOverrides(final ConfigurationSection rootSection) {
        for (final Map.Entry<UUID, Map<IslandRole, Map<NamespacedKey, Boolean>>> islandEntry : this.store.rolePermissionOverrides.entrySet()) {
            final ConfigurationSection islandSection = rootSection.createSection(islandEntry.getKey().toString());
            for (final Map.Entry<IslandRole, Map<NamespacedKey, Boolean>> roleEntry : islandEntry.getValue().entrySet()) {
                final ConfigurationSection roleSection = islandSection.createSection(roleEntry.getKey().name());
                for (final Map.Entry<NamespacedKey, Boolean> permissionEntry : roleEntry.getValue().entrySet()) {
                    roleSection.set(this.keyToString(permissionEntry.getKey()), permissionEntry.getValue());
                }
            }
        }
    }

    private void loadPlayerPermissionOverrides(final ConfigurationSection rootSection) {
        if (rootSection == null) {
            return;
        }
        for (final String islandIdKey : rootSection.getKeys(false)) {
            final UUID islandUniqueId = this.parseUuid(islandIdKey);
            final ConfigurationSection islandSection = rootSection.getConfigurationSection(islandIdKey);
            if (islandUniqueId == null || islandSection == null) {
                continue;
            }
            final Map<UUID, Map<NamespacedKey, Boolean>> islandOverrides =
                    this.store.playerPermissionOverrides.computeIfAbsent(islandUniqueId, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
            for (final String playerIdKey : islandSection.getKeys(false)) {
                final UUID playerUniqueId = this.parseUuid(playerIdKey);
                final ConfigurationSection playerSection = islandSection.getConfigurationSection(playerIdKey);
                if (playerUniqueId == null || playerSection == null) {
                    continue;
                }
                final Map<NamespacedKey, Boolean> values = islandOverrides.computeIfAbsent(playerUniqueId, ignored -> new java.util.concurrent.ConcurrentHashMap<>());
                for (final String permissionKey : playerSection.getKeys(false)) {
                    values.put(this.parseKey(permissionKey), playerSection.getBoolean(permissionKey));
                }
            }
        }
    }

    private void savePlayerPermissionOverrides(final ConfigurationSection rootSection) {
        for (final Map.Entry<UUID, Map<UUID, Map<NamespacedKey, Boolean>>> islandEntry : this.store.playerPermissionOverrides.entrySet()) {
            final ConfigurationSection islandSection = rootSection.createSection(islandEntry.getKey().toString());
            for (final Map.Entry<UUID, Map<NamespacedKey, Boolean>> playerEntry : islandEntry.getValue().entrySet()) {
                final ConfigurationSection playerSection = islandSection.createSection(playerEntry.getKey().toString());
                for (final Map.Entry<NamespacedKey, Boolean> permissionEntry : playerEntry.getValue().entrySet()) {
                    playerSection.set(this.keyToString(permissionEntry.getKey()), permissionEntry.getValue());
                }
            }
        }
    }

    private int estimatedNextIslandIndex() {
        int nextIndex = 0;
        for (final RuntimeIsland island : this.store.islands.values()) {
            final int centerX = island.geometry()
                    .flatMap(geometry -> geometry.center())
                    .map(Location::getBlockX)
                    .orElse(0);
            nextIndex = Math.max(nextIndex, Math.floorDiv(centerX, 256) + 1);
        }
        return nextIndex;
    }

    private void ensureIslandsWorldLoaded() {
        this.ensureWorldLoaded(this.islandsWorldName);
    }

    private World ensureWorldLoaded(final String worldName) {
        final World existingWorld = Bukkit.getWorld(worldName);
        if (existingWorld != null) {
            return existingWorld;
        }
        final WorldCreator creator = new WorldCreator(worldName);
        creator.generator(new EmptySkyblockChunkGenerator());
        creator.generateStructures(false);
        return creator.createWorld();
    }

    private UUID parseUuid(final String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (final IllegalArgumentException exception) {
            return null;
        }
    }

    private NamespacedKey parseKey(final String raw) {
        if (raw == null || raw.isBlank()) {
            return new NamespacedKey(this.plugin, "unknown");
        }
        final int separator = raw.indexOf(':');
        if (separator <= 0 || separator >= raw.length() - 1) {
            return new NamespacedKey(this.plugin, raw.replace(':', '_'));
        }
        return new NamespacedKey(raw.substring(0, separator), raw.substring(separator + 1));
    }

    private String keyToString(final NamespacedKey key) {
        return key.getNamespace() + ":" + key.getKey();
    }
}
