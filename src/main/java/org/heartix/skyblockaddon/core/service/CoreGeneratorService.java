package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.model.RuntimeIslandGenerator;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.generator.IslandGenerator;
import org.heartix.skyblockapi.api.generator.IslandGeneratorService;
import org.heartix.skyblockapi.api.generator.IslandGeneratorType;
import org.jetbrains.annotations.NotNull;

public final class CoreGeneratorService implements IslandGeneratorService {

    private final SkyblockRuntimeStore store;

    public CoreGeneratorService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public void registerGeneratorType(final @NotNull Plugin owner, final @NotNull IslandGeneratorType generatorType) {
        this.store.generatorTypes.put(generatorType.key(), generatorType);
    }

    @Override
    public @NotNull Optional<IslandGeneratorType> getGeneratorType(final @NotNull NamespacedKey generatorTypeKey) {
        return Optional.ofNullable(this.store.generatorTypes.get(generatorTypeKey));
    }

    @Override
    public @NotNull Collection<IslandGeneratorType> getGeneratorTypes() {
        return List.copyOf(this.store.generatorTypes.values());
    }

    @Override
    public @NotNull Optional<IslandGenerator> getGenerator(final @NotNull UUID generatorUniqueId) {
        return this.store.generatorsByIsland.values().stream()
                .map(map -> map.get(generatorUniqueId))
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .map(value -> (IslandGenerator) value);
    }

    @Override
    public @NotNull Collection<IslandGenerator> getGenerators(final @NotNull UUID islandUniqueId) {
        return this.store.generatorsByIsland.getOrDefault(islandUniqueId, java.util.Map.of()).values().stream()
                .map(value -> (IslandGenerator) value)
                .toList();
    }

    @Override
    public @NotNull Optional<IslandGenerator> getGeneratorAt(final @NotNull UUID islandUniqueId, final @NotNull Location location) {
        return this.store.generatorsByIsland.getOrDefault(islandUniqueId, java.util.Map.of()).values().stream()
                .filter(generator -> generator.location().getWorld() != null
                        && generator.location().getWorld().equals(location.getWorld())
                        && generator.location().distanceSquared(location) < 1.0D)
                .findFirst()
                .map(value -> (IslandGenerator) value);
    }

    @Override
    public @NotNull Optional<IslandGenerator> createGenerator(
            final @NotNull UUID islandUniqueId,
            final @NotNull NamespacedKey generatorTypeKey,
            final @NotNull Location location,
            final @NotNull Plugin source
    ) {
        final IslandGeneratorType type = this.store.generatorTypes.get(generatorTypeKey);
        if (type == null) {
            return Optional.empty();
        }
        final RuntimeIslandGenerator generator = new RuntimeIslandGenerator(
                UUID.randomUUID(),
                islandUniqueId,
                generatorTypeKey,
                location,
                type.defaultEnabled()
        );
        this.store.generatorsByIsland.computeIfAbsent(islandUniqueId, ignored -> new java.util.LinkedHashMap<>())
                .put(generator.uniqueId(), generator);
        return Optional.of(generator);
    }

    @Override
    public boolean removeGenerator(final @NotNull UUID generatorUniqueId, final @NotNull Plugin source) {
        return this.store.generatorsByIsland.values().stream().anyMatch(map -> map.remove(generatorUniqueId) != null);
    }

    @Override
    public boolean setEnabled(final @NotNull UUID generatorUniqueId, final boolean enabled, final @NotNull Plugin source) {
        final RuntimeIslandGenerator generator = this.store.generatorsByIsland.values().stream()
                .map(map -> map.get(generatorUniqueId))
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
        if (generator == null || generator.enabled() == enabled) {
            return false;
        }
        generator.setEnabled(enabled);
        return true;
    }
}
