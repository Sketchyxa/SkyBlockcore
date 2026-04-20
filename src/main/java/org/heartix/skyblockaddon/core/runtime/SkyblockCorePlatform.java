package org.heartix.skyblockaddon.core.runtime;

import java.util.Optional;
import java.util.Set;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.service.CoreAddonRegistry;
import org.heartix.skyblockaddon.core.service.CoreDataService;
import org.heartix.skyblockaddon.core.service.CoreEncounterService;
import org.heartix.skyblockaddon.core.service.CoreGeneratorService;
import org.heartix.skyblockaddon.core.service.CoreIslandService;
import org.heartix.skyblockaddon.core.service.CoreMessageService;
import org.heartix.skyblockaddon.core.service.CorePlayerService;
import org.heartix.skyblockaddon.core.service.CoreProgressionService;
import org.heartix.skyblockaddon.core.service.CoreResourceService;
import org.heartix.skyblockaddon.core.service.CoreSpawnService;
import org.heartix.skyblockaddon.core.service.CoreValueMutationService;
import org.heartix.skyblockaddon.service.StarterKitService;
import org.heartix.skyblockapi.api.addon.SkyblockAddonRegistry;
import org.heartix.skyblockapi.api.data.SkyblockDataService;
import org.heartix.skyblockapi.api.encounter.EncounterService;
import org.heartix.skyblockapi.api.generator.IslandGeneratorService;
import org.heartix.skyblockapi.api.island.IslandService;
import org.heartix.skyblockapi.api.island.IslandValueMutationService;
import org.heartix.skyblockapi.api.message.SkyblockMessageService;
import org.heartix.skyblockapi.api.player.IslandPlayerService;
import org.heartix.skyblockapi.api.progression.IslandProgressionService;
import org.heartix.skyblockapi.api.resource.IslandResourceService;
import org.heartix.skyblockapi.api.service.SkyblockCapability;
import org.heartix.skyblockapi.api.service.SkyblockPlatform;
import org.heartix.skyblockapi.api.spawn.IslandSpawnService;
import org.jetbrains.annotations.NotNull;

public final class SkyblockCorePlatform implements SkyblockPlatform {

    private final Plugin plugin;
    private final CoreIslandService islands;
    private final CoreProgressionService progression;
    private final CoreResourceService resources;
    private final CoreDataService data;
    private final CorePlayerService players;
    private final CoreSpawnService spawns;
    private final CoreGeneratorService generators;
    private final CoreEncounterService encounters;
    private final CoreMessageService messages;
    private final CoreValueMutationService islandValues;
    private final CoreAddonRegistry addons;
    private final Set<SkyblockCapability> capabilities;

    public SkyblockCorePlatform(
            final Plugin plugin,
            final SkyblockRuntimeStore store,
            final String islandsWorldName,
            final StarterKitService starterKitService
    ) {
        this.plugin = plugin;
        this.islands = new CoreIslandService(plugin, store, islandsWorldName, starterKitService);
        this.progression = new CoreProgressionService(store);
        this.resources = new CoreResourceService(store);
        this.data = new CoreDataService(store);
        this.players = new CorePlayerService(store);
        this.spawns = new CoreSpawnService(store);
        this.generators = new CoreGeneratorService(store);
        this.encounters = new CoreEncounterService(store);
        this.messages = new CoreMessageService(store);
        this.islandValues = new CoreValueMutationService(store);
        this.addons = new CoreAddonRegistry(store);
        this.capabilities = Set.of(
                SkyblockCapability.ISLAND_LOOKUP,
                SkyblockCapability.ISLAND_MANAGEMENT,
                SkyblockCapability.ISLAND_LOCATION_LOOKUP,
                SkyblockCapability.ISLAND_GEOMETRY,
                SkyblockCapability.ISLAND_IDENTITY,
                SkyblockCapability.ISLAND_PERMISSION_CHECKS,
                SkyblockCapability.ISLAND_PERMISSION_REGISTRY,
                SkyblockCapability.PLAYER_MANAGEMENT,
                SkyblockCapability.PROGRESSION,
                SkyblockCapability.PROGRESSION_QUOTES,
                SkyblockCapability.RESOURCES,
                SkyblockCapability.ADDON_DATA,
                SkyblockCapability.PLAYER_DATA,
                SkyblockCapability.SPAWN_POINTS,
                SkyblockCapability.GENERATORS,
                SkyblockCapability.ENCOUNTERS,
                SkyblockCapability.ENCOUNTER_TYPE_REGISTRY,
                SkyblockCapability.MESSAGING,
                SkyblockCapability.ISLAND_VALUE_MUTATIONS
        );
    }

    @Override
    public @NotNull Plugin runtimePlugin() {
        return this.plugin;
    }

    @Override
    public @NotNull String implementationName() {
        return "HeartSkyBlockCore";
    }

    @Override
    public @NotNull String implementationVersion() {
        return this.plugin.getPluginMeta().getVersion();
    }

    @Override
    public @NotNull Set<SkyblockCapability> capabilities() {
        return this.capabilities;
    }

    @Override
    public @NotNull IslandService islands() {
        return this.islands;
    }

    @Override
    public @NotNull IslandProgressionService progression() {
        return this.progression;
    }

    @Override
    public @NotNull IslandResourceService resources() {
        return this.resources;
    }

    @Override
    public @NotNull SkyblockDataService data() {
        return this.data;
    }

    @Override
    public @NotNull IslandPlayerService players() {
        return this.players;
    }

    @Override
    public @NotNull IslandSpawnService spawns() {
        return this.spawns;
    }

    @Override
    public @NotNull IslandGeneratorService generators() {
        return this.generators;
    }

    @Override
    public @NotNull EncounterService encounters() {
        return this.encounters;
    }

    @Override
    public @NotNull SkyblockMessageService messages() {
        return this.messages;
    }

    @Override
    public @NotNull Optional<IslandValueMutationService> islandValues() {
        return Optional.of(this.islandValues);
    }

    @Override
    public @NotNull SkyblockAddonRegistry addons() {
        return this.addons;
    }
}
