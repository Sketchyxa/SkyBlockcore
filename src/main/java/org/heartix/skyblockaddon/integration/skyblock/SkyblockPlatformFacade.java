package org.heartix.skyblockaddon.integration.skyblock;

import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockapi.api.SkyblockAPI;
import org.heartix.skyblockapi.api.service.SkyblockCapability;
import org.heartix.skyblockapi.api.service.SkyblockPlatform;

public final class SkyblockPlatformFacade {

    private final Plugin plugin;
    private SkyblockPlatform platform;
    private RegisteredAddon registeredAddon;

    public SkyblockPlatformFacade(final Plugin plugin) {
        this.plugin = plugin;
    }

    public void bind(final SkyblockPlatform platform, final NamespacedKey addonKey, final String displayName) {
        this.platform = platform;
        this.registeredAddon = new RegisteredAddon(addonKey, this.plugin, displayName);
        this.platform.addons().registerAddon(this.registeredAddon);
    }

    public void bindFromApi(final NamespacedKey addonKey, final String displayName) {
        this.bind(SkyblockAPI.platformOrThrow(), addonKey, displayName);
    }

    public void shutdown() {
        if (this.platform != null && this.registeredAddon != null) {
            this.platform.addons().unregisterAddon(this.registeredAddon.key());
        }
    }

    public boolean isReady() {
        return this.platform != null;
    }

    public Optional<SkyblockPlatform> platform() {
        return Optional.ofNullable(this.platform);
    }

    public boolean supports(final SkyblockCapability capability) {
        return this.platform != null && this.platform.supports(capability);
    }
}
