package org.heartix.skyblockaddon.core.service;

import java.util.Map;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.model.RuntimeIsland;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.island.IslandValueDomain;
import org.heartix.skyblockapi.api.island.IslandValueMutationService;
import org.jetbrains.annotations.NotNull;

public final class CoreValueMutationService implements IslandValueMutationService {

    private final SkyblockRuntimeStore store;

    public CoreValueMutationService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public void setString(
            final @NotNull UUID islandUniqueId,
            final @NotNull IslandValueDomain domain,
            final @NotNull NamespacedKey key,
            final @NotNull String value,
            final @NotNull Plugin source
    ) {
        this.valueMap(islandUniqueId, domain).put(key, value);
    }

    @Override
    public void setInt(final @NotNull UUID islandUniqueId, final @NotNull IslandValueDomain domain, final @NotNull NamespacedKey key, final int value, final @NotNull Plugin source) {
        this.valueMap(islandUniqueId, domain).put(key, value);
    }

    @Override
    public void setLong(final @NotNull UUID islandUniqueId, final @NotNull IslandValueDomain domain, final @NotNull NamespacedKey key, final long value, final @NotNull Plugin source) {
        this.valueMap(islandUniqueId, domain).put(key, value);
    }

    @Override
    public void setDouble(final @NotNull UUID islandUniqueId, final @NotNull IslandValueDomain domain, final @NotNull NamespacedKey key, final double value, final @NotNull Plugin source) {
        this.valueMap(islandUniqueId, domain).put(key, value);
    }

    @Override
    public void setBoolean(final @NotNull UUID islandUniqueId, final @NotNull IslandValueDomain domain, final @NotNull NamespacedKey key, final boolean value, final @NotNull Plugin source) {
        this.valueMap(islandUniqueId, domain).put(key, value);
    }

    @Override
    public boolean remove(
            final @NotNull UUID islandUniqueId,
            final @NotNull IslandValueDomain domain,
            final @NotNull NamespacedKey key,
            final @NotNull Plugin source
    ) {
        return this.valueMap(islandUniqueId, domain).remove(key) != null;
    }

    private Map<NamespacedKey, Object> valueMap(final UUID islandUniqueId, final IslandValueDomain domain) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return java.util.Map.of();
        }
        return switch (domain) {
            case METADATA -> island.metadataMutable().backing();
            case SETTINGS -> island.settingsMutable().backing();
            case STATE -> island.stateMutable().backing();
        };
    }
}
