package org.heartix.skyblockaddon.core.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.bukkit.NamespacedKey;
import org.heartix.skyblockapi.api.progression.IslandProgression;
import org.jetbrains.annotations.NotNull;

public final class RuntimeIslandProgression implements IslandProgression {

    private double experience;
    private final Map<NamespacedKey, Integer> upgradeLevels = new LinkedHashMap<>();
    private final Set<NamespacedKey> unlocks = new java.util.LinkedHashSet<>();

    @Override
    public long level() {
        return Math.max(1L, (long) Math.floor(this.experience / 100.0D) + 1L);
    }

    @Override
    public double experience() {
        return this.experience;
    }

    public double addExperience(final double amount) {
        this.experience = Math.max(0.0D, this.experience + amount);
        return this.experience;
    }

    @Override
    public int getUpgradeLevel(final @NotNull NamespacedKey upgradeKey) {
        return this.upgradeLevels.getOrDefault(upgradeKey, 0);
    }

    @Override
    public @NotNull Map<NamespacedKey, Integer> upgradeLevels() {
        return Map.copyOf(this.upgradeLevels);
    }

    public int setUpgradeLevel(final NamespacedKey upgradeKey, final int level) {
        this.upgradeLevels.put(upgradeKey, Math.max(0, level));
        return this.upgradeLevels.get(upgradeKey);
    }

    @Override
    public @NotNull Set<NamespacedKey> unlocks() {
        return Set.copyOf(this.unlocks);
    }

    public boolean unlock(final NamespacedKey unlockKey) {
        return this.unlocks.add(unlockKey);
    }
}
