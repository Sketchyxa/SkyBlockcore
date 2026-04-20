package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.encounter.BossType;
import org.heartix.skyblockapi.api.encounter.EncounterService;
import org.heartix.skyblockapi.api.encounter.EncounterType;
import org.heartix.skyblockapi.api.encounter.IslandEncounter;
import org.jetbrains.annotations.NotNull;

public final class CoreEncounterService implements EncounterService {

    private final SkyblockRuntimeStore store;

    public CoreEncounterService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public void registerEncounterType(final @NotNull Plugin owner, final @NotNull EncounterType encounterType) {
        this.store.encounterTypes.put(encounterType.key(), encounterType);
    }

    @Override
    public void registerBossType(final @NotNull Plugin owner, final @NotNull BossType bossType) {
        this.store.bossTypes.put(bossType.key(), bossType);
    }

    @Override
    public @NotNull Collection<EncounterType> getEncounterTypes() {
        return List.copyOf(this.store.encounterTypes.values());
    }

    @Override
    public @NotNull Collection<BossType> getBossTypes() {
        return List.copyOf(this.store.bossTypes.values());
    }

    @Override
    public @NotNull Collection<IslandEncounter> getActiveEncounters(final @NotNull UUID islandUniqueId) {
        return List.copyOf(this.store.activeEncounters.getOrDefault(islandUniqueId, java.util.Map.of()).values());
    }

    @Override
    public @NotNull Optional<IslandEncounter> getActiveEncounter(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey encounterKey) {
        return Optional.ofNullable(this.store.activeEncounters.getOrDefault(islandUniqueId, java.util.Map.of()).get(encounterKey));
    }
}
