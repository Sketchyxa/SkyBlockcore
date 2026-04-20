package org.heartix.skyblockaddon.core.runtime;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.NamespacedKey;
import org.heartix.skyblockaddon.core.model.RuntimeIsland;
import org.heartix.skyblockaddon.core.model.RuntimeIslandGenerator;
import org.heartix.skyblockaddon.core.model.RuntimeIslandInvite;
import org.heartix.skyblockaddon.core.model.RuntimeIslandProgression;
import org.heartix.skyblockapi.api.generator.IslandGeneratorType;
import org.heartix.skyblockapi.api.island.IslandPermission;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.progression.IslandUpgradeType;
import org.heartix.skyblockapi.api.resource.IslandResourceType;

public final class SkyblockRuntimeStore {

    public final Map<UUID, RuntimeIsland> islands = new ConcurrentHashMap<>();
    public final Map<UUID, UUID> primaryIslands = new ConcurrentHashMap<>();
    public final Map<UUID, RuntimeIslandProgression> progressionByIsland = new ConcurrentHashMap<>();
    public final Map<UUID, Map<NamespacedKey, String>> islandData = new ConcurrentHashMap<>();
    public final Map<UUID, Map<NamespacedKey, String>> playerData = new ConcurrentHashMap<>();
    public final Map<UUID, java.util.List<RuntimeIslandInvite>> invitesByTarget = new ConcurrentHashMap<>();
    public final Map<UUID, Map<NamespacedKey, org.heartix.skyblockapi.api.spawn.IslandSpawnPoint>> spawnPoints = new ConcurrentHashMap<>();
    public final Map<UUID, NamespacedKey> defaultSpawnKeys = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, IslandPermission> permissions = new ConcurrentHashMap<>();
    public final Map<UUID, Map<UUID, Map<NamespacedKey, Boolean>>> playerPermissionOverrides = new ConcurrentHashMap<>();
    public final Map<UUID, Map<IslandRole, Map<NamespacedKey, Boolean>>> rolePermissionOverrides = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, IslandUpgradeType> upgradeTypes = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, IslandGeneratorType> generatorTypes = new ConcurrentHashMap<>();
    public final Map<UUID, Map<UUID, RuntimeIslandGenerator>> generatorsByIsland = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, IslandResourceType> resourceTypes = new ConcurrentHashMap<>();
    public final Map<UUID, Map<NamespacedKey, Long>> resourcesByIsland = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, org.heartix.skyblockapi.api.addon.SkyblockAddon> addons = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, org.heartix.skyblockapi.api.encounter.EncounterType> encounterTypes = new ConcurrentHashMap<>();
    public final Map<NamespacedKey, org.heartix.skyblockapi.api.encounter.BossType> bossTypes = new ConcurrentHashMap<>();
    public final Map<UUID, Map<NamespacedKey, org.heartix.skyblockapi.api.encounter.IslandEncounter>> activeEncounters = new ConcurrentHashMap<>();
    public final Map<UUID, Integer> islandOrder = new ConcurrentHashMap<>();
    private int nextIslandIndex;

    public synchronized int nextIslandIndex() {
        return this.nextIslandIndex++;
    }

    public synchronized void setNextIslandIndex(final int nextIslandIndex) {
        this.nextIslandIndex = Math.max(0, nextIslandIndex);
    }

    public Map<NamespacedKey, String> islandData(final UUID islandUniqueId) {
        return this.islandData.computeIfAbsent(islandUniqueId, ignored -> new LinkedHashMap<>());
    }

    public Map<NamespacedKey, String> playerData(final UUID playerUniqueId) {
        return this.playerData.computeIfAbsent(playerUniqueId, ignored -> new LinkedHashMap<>());
    }
}
