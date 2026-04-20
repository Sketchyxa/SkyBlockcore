package org.heartix.skyblockaddon.integration.skyblock;

import java.util.UUID;
import org.bukkit.entity.Player;
import org.heartix.skyblockapi.api.service.SkyblockCapability;

public final class SkyblockSpawnFacade {

    private final SkyblockPlatformFacade platformFacade;
    private final SkyblockCapabilityGuard capabilityGuard;

    public SkyblockSpawnFacade(
            final SkyblockPlatformFacade platformFacade,
            final SkyblockCapabilityGuard capabilityGuard
    ) {
        this.platformFacade = platformFacade;
        this.capabilityGuard = capabilityGuard;
    }

    public boolean isSupported() {
        return this.capabilityGuard.supports(SkyblockCapability.SPAWN_POINTS);
    }

    public boolean teleportHome(final Player player, final UUID islandUniqueId) {
        return this.platformFacade.platform()
                .map(platform -> platform.spawns().teleportToDefaultSpawn(player, islandUniqueId))
                .orElse(false);
    }
}
