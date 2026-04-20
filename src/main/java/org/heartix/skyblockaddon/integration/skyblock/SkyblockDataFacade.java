package org.heartix.skyblockaddon.integration.skyblock;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.heartix.skyblockapi.api.data.DataKey;

public final class SkyblockDataFacade {

    private final SkyblockPlatformFacade platformFacade;
    private final Map<UUID, Map<NamespacedKey, Object>> localFallback = new HashMap<>();

    public SkyblockDataFacade(final SkyblockPlatformFacade platformFacade) {
        this.platformFacade = platformFacade;
    }

    public <T> Optional<T> getPlayerData(final UUID playerUniqueId, final DataKey<T> key) {
        final Optional<T> fromPlatform = this.platformFacade.platform()
                .flatMap(platform -> platform.data().getPlayerData(playerUniqueId, key));
        if (fromPlatform.isPresent()) {
            return fromPlatform;
        }
        return this.getFallbackValue(playerUniqueId, key);
    }

    public <T> Optional<T> getIslandData(final UUID islandUniqueId, final DataKey<T> key) {
        return this.platformFacade.platform()
                .flatMap(platform -> platform.data().getIslandData(islandUniqueId, key));
    }

    public <T> void setPlayerData(final UUID playerUniqueId, final DataKey<T> key, final T value, final org.bukkit.plugin.Plugin source) {
        this.platformFacade.platform().ifPresentOrElse(
                platform -> platform.data().setPlayerData(playerUniqueId, key, value, source),
                () -> this.localFallback.computeIfAbsent(playerUniqueId, ignored -> new HashMap<>()).put(key.key(), value)
        );
    }

    public <T> void setIslandData(final UUID islandUniqueId, final DataKey<T> key, final T value, final org.bukkit.plugin.Plugin source) {
        this.platformFacade.platform().ifPresent(platform -> platform.data().setIslandData(islandUniqueId, key, value, source));
    }

    public void removePlayerData(final UUID playerUniqueId, final NamespacedKey key, final org.bukkit.plugin.Plugin source) {
        this.platformFacade.platform().ifPresentOrElse(
                platform -> platform.data().removePlayerData(playerUniqueId, key, source),
                () -> this.localFallback.computeIfAbsent(playerUniqueId, ignored -> new HashMap<>()).remove(key)
        );
    }

    @SuppressWarnings("unchecked")
    private <T> Optional<T> getFallbackValue(final UUID playerUniqueId, final DataKey<T> key) {
        return Optional.ofNullable(this.localFallback.getOrDefault(playerUniqueId, Map.of()).get(key.key()))
                .map(value -> (T) value);
    }
}
