package org.heartix.skyblockaddon.core.service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.data.DataKey;
import org.heartix.skyblockapi.api.data.DataPersistenceGuarantee;
import org.heartix.skyblockapi.api.data.DataThreadingModel;
import org.heartix.skyblockapi.api.data.SkyblockDataService;
import org.jetbrains.annotations.NotNull;

public final class CoreDataService implements SkyblockDataService {

    private final SkyblockRuntimeStore store;

    public CoreDataService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public @NotNull DataThreadingModel threadingModel() {
        return DataThreadingModel.MAIN_THREAD_ONLY;
    }

    @Override
    public @NotNull DataPersistenceGuarantee persistenceGuarantee() {
        return DataPersistenceGuarantee.RUNTIME_DEFINED;
    }

    @Override
    public @NotNull Set<NamespacedKey> getIslandKeys(final @NotNull UUID islandUniqueId) {
        return Set.copyOf(this.store.islandData(islandUniqueId).keySet());
    }

    @Override
    public @NotNull Set<NamespacedKey> getPlayerKeys(final @NotNull UUID playerUniqueId) {
        return Set.copyOf(this.store.playerData(playerUniqueId).keySet());
    }

    @Override
    public <T> @NotNull Optional<T> getIslandData(final @NotNull UUID islandUniqueId, final @NotNull DataKey<T> key) {
        final String encoded = this.store.islandData(islandUniqueId).get(key.key());
        return encoded == null ? Optional.empty() : Optional.of(key.codec().decode(encoded));
    }

    @Override
    public @NotNull Map<NamespacedKey, String> getIslandEntries(final @NotNull UUID islandUniqueId) {
        return Map.copyOf(this.store.islandData(islandUniqueId));
    }

    @Override
    public <T> void setIslandData(
            final @NotNull UUID islandUniqueId,
            final @NotNull DataKey<T> key,
            final @NotNull T value,
            final @NotNull Plugin source
    ) {
        this.store.islandData(islandUniqueId).put(key.key(), key.codec().encode(value));
    }

    @Override
    public void removeIslandData(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey key, final @NotNull Plugin source) {
        this.store.islandData(islandUniqueId).remove(key);
    }

    @Override
    public <T> @NotNull Optional<T> getPlayerData(final @NotNull UUID playerUniqueId, final @NotNull DataKey<T> key) {
        final String encoded = this.store.playerData(playerUniqueId).get(key.key());
        return encoded == null ? Optional.empty() : Optional.of(key.codec().decode(encoded));
    }

    @Override
    public @NotNull Map<NamespacedKey, String> getPlayerEntries(final @NotNull UUID playerUniqueId) {
        return Map.copyOf(this.store.playerData(playerUniqueId));
    }

    @Override
    public <T> void setPlayerData(
            final @NotNull UUID playerUniqueId,
            final @NotNull DataKey<T> key,
            final @NotNull T value,
            final @NotNull Plugin source
    ) {
        this.store.playerData(playerUniqueId).put(key.key(), key.codec().encode(value));
    }

    @Override
    public void removePlayerData(final @NotNull UUID playerUniqueId, final @NotNull NamespacedKey key, final @NotNull Plugin source) {
        this.store.playerData(playerUniqueId).remove(key);
    }
}
