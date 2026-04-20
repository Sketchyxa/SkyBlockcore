package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.model.RuntimeIslandProgression;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.progression.IslandProgression;
import org.heartix.skyblockapi.api.progression.IslandProgressionService;
import org.heartix.skyblockapi.api.progression.IslandUpgradeType;
import org.jetbrains.annotations.NotNull;

public final class CoreProgressionService implements IslandProgressionService {

    private final SkyblockRuntimeStore store;

    public CoreProgressionService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public @NotNull Optional<IslandProgression> getProgression(final @NotNull UUID islandUniqueId) {
        return Optional.ofNullable(this.store.progressionByIsland.get(islandUniqueId)).map(value -> (IslandProgression) value);
    }

    @Override
    public void registerUpgradeType(final @NotNull Plugin owner, final @NotNull IslandUpgradeType upgradeType) {
        this.store.upgradeTypes.put(upgradeType.key(), upgradeType);
    }

    @Override
    public @NotNull Collection<IslandUpgradeType> getUpgradeTypes() {
        return List.copyOf(this.store.upgradeTypes.values());
    }

    @Override
    public double addExperience(final @NotNull UUID islandUniqueId, final double amount, final @NotNull Plugin source) {
        return this.store.progressionByIsland.computeIfAbsent(islandUniqueId, ignored -> new RuntimeIslandProgression())
                .addExperience(amount);
    }

    @Override
    public boolean isUnlocked(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey unlockKey) {
        return this.store.progressionByIsland.computeIfAbsent(islandUniqueId, ignored -> new RuntimeIslandProgression())
                .unlocks()
                .contains(unlockKey);
    }

    @Override
    public boolean unlock(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey unlockKey, final @NotNull Plugin source) {
        return this.store.progressionByIsland.computeIfAbsent(islandUniqueId, ignored -> new RuntimeIslandProgression())
                .unlock(unlockKey);
    }

    @Override
    public int setUpgradeLevel(
            final @NotNull UUID islandUniqueId,
            final @NotNull NamespacedKey upgradeKey,
            final int newLevel,
            final @NotNull Plugin source
    ) {
        return this.store.progressionByIsland.computeIfAbsent(islandUniqueId, ignored -> new RuntimeIslandProgression())
                .setUpgradeLevel(upgradeKey, newLevel);
    }
}
