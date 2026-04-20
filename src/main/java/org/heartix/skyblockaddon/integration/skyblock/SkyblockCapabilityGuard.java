package org.heartix.skyblockaddon.integration.skyblock;

import org.heartix.skyblockapi.api.service.SkyblockCapability;

public final class SkyblockCapabilityGuard {

    private final SkyblockPlatformFacade platformFacade;

    public SkyblockCapabilityGuard(final SkyblockPlatformFacade platformFacade) {
        this.platformFacade = platformFacade;
    }

    public boolean supports(final SkyblockCapability capability) {
        return this.platformFacade.supports(capability);
    }
}
