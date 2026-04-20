package org.heartix.skyblockaddon.core.service;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.resource.IslandResourceMutation;
import org.heartix.skyblockapi.api.resource.IslandResourceService;
import org.heartix.skyblockapi.api.resource.IslandResourceSnapshot;
import org.heartix.skyblockapi.api.resource.IslandResourceType;
import org.heartix.skyblockapi.api.resource.ResourceBatchTransactionResult;
import org.heartix.skyblockapi.api.resource.ResourceBatchTransactionStatus;
import org.heartix.skyblockapi.api.resource.ResourceTransactionResult;
import org.jetbrains.annotations.NotNull;

public final class CoreResourceService implements IslandResourceService {

    private final SkyblockRuntimeStore store;

    public CoreResourceService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public void registerResourceType(final @NotNull Plugin owner, final @NotNull IslandResourceType resourceType) {
        this.store.resourceTypes.put(resourceType.key(), resourceType);
    }

    @Override
    public @NotNull Optional<IslandResourceType> getResourceType(final @NotNull NamespacedKey resourceKey) {
        return Optional.ofNullable(this.store.resourceTypes.get(resourceKey));
    }

    @Override
    public @NotNull Collection<IslandResourceType> getResourceTypes() {
        return List.copyOf(this.store.resourceTypes.values());
    }

    @Override
    public long getValue(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey resourceKey) {
        return this.store.resourcesByIsland.getOrDefault(islandUniqueId, Map.of()).getOrDefault(resourceKey, 0L);
    }

    @Override
    public boolean canAfford(final @NotNull UUID islandUniqueId, final @NotNull NamespacedKey resourceKey, final long amount) {
        return this.getValue(islandUniqueId, resourceKey) >= amount;
    }

    @Override
    public @NotNull IslandResourceSnapshot getSnapshot(final @NotNull UUID islandUniqueId) {
        final Map<NamespacedKey, Long> values = new LinkedHashMap<>();
        this.store.resourceTypes.values().forEach(type -> values.put(type.key(), this.getValue(islandUniqueId, type.key())));
        return new IslandResourceSnapshot(islandUniqueId, values);
    }

    @Override
    public @NotNull ResourceTransactionResult setValue(
            final @NotNull UUID islandUniqueId,
            final @NotNull NamespacedKey resourceKey,
            final long newValue,
            final @NotNull Plugin source
    ) {
        final long oldValue = this.getValue(islandUniqueId, resourceKey);
        this.store.resourcesByIsland.computeIfAbsent(islandUniqueId, ignored -> new LinkedHashMap<>()).put(resourceKey, newValue);
        return new ResourceTransactionResult(true, oldValue, newValue);
    }

    @Override
    public @NotNull ResourceTransactionResult deposit(
            final @NotNull UUID islandUniqueId,
            final @NotNull NamespacedKey resourceKey,
            final long amount,
            final @NotNull Plugin source
    ) {
        final long oldValue = this.getValue(islandUniqueId, resourceKey);
        final long newValue = oldValue + Math.max(0L, amount);
        this.store.resourcesByIsland.computeIfAbsent(islandUniqueId, ignored -> new LinkedHashMap<>()).put(resourceKey, newValue);
        return new ResourceTransactionResult(true, oldValue, newValue);
    }

    @Override
    public @NotNull ResourceTransactionResult withdraw(
            final @NotNull UUID islandUniqueId,
            final @NotNull NamespacedKey resourceKey,
            final long amount,
            final @NotNull Plugin source
    ) {
        final long oldValue = this.getValue(islandUniqueId, resourceKey);
        if (oldValue < amount) {
            return new ResourceTransactionResult(false, oldValue, oldValue);
        }
        final long newValue = oldValue - Math.max(0L, amount);
        this.store.resourcesByIsland.computeIfAbsent(islandUniqueId, ignored -> new LinkedHashMap<>()).put(resourceKey, newValue);
        return new ResourceTransactionResult(true, oldValue, newValue);
    }

    @Override
    public @NotNull ResourceBatchTransactionResult transact(
            final @NotNull UUID islandUniqueId,
            final @NotNull Collection<IslandResourceMutation> mutations,
            final @NotNull Plugin source
    ) {
        final IslandResourceSnapshot before = this.getSnapshot(islandUniqueId);
        for (final IslandResourceMutation mutation : mutations) {
            if (mutation.amountDelta() < 0 && !this.canAfford(islandUniqueId, mutation.resourceKey(), -mutation.amountDelta())) {
                return new ResourceBatchTransactionResult(ResourceBatchTransactionStatus.INSUFFICIENT_RESOURCES, before, before, mutations);
            }
        }
        for (final IslandResourceMutation mutation : mutations) {
            if (mutation.amountDelta() >= 0) {
                this.deposit(islandUniqueId, mutation.resourceKey(), mutation.amountDelta(), source);
            } else {
                this.withdraw(islandUniqueId, mutation.resourceKey(), -mutation.amountDelta(), source);
            }
        }
        return new ResourceBatchTransactionResult(ResourceBatchTransactionStatus.SUCCESS, before, this.getSnapshot(islandUniqueId), mutations);
    }
}
