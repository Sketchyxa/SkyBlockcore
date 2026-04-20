package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.addon.SkyblockAddon;
import org.heartix.skyblockapi.api.addon.SkyblockAddonRegistry;
import org.jetbrains.annotations.NotNull;

public final class CoreAddonRegistry implements SkyblockAddonRegistry {

    private final SkyblockRuntimeStore store;

    public CoreAddonRegistry(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public void registerAddon(final @NotNull SkyblockAddon addon) {
        this.store.addons.put(addon.key(), addon);
    }

    @Override
    public void unregisterAddon(final @NotNull NamespacedKey addonKey) {
        this.store.addons.remove(addonKey);
    }

    @Override
    public @NotNull Optional<SkyblockAddon> getAddon(final @NotNull NamespacedKey addonKey) {
        return Optional.ofNullable(this.store.addons.get(addonKey));
    }

    @Override
    public @NotNull Collection<SkyblockAddon> getAddons() {
        return this.store.addons.values();
    }
}
