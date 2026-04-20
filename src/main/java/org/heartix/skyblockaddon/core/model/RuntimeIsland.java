package org.heartix.skyblockaddon.core.model;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.heartix.skyblockapi.api.island.IslandGeometry;
import org.heartix.skyblockapi.api.island.IslandMember;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.island.NamespacedValueView;
import org.heartix.skyblockapi.api.island.SkyblockIsland;
import org.jetbrains.annotations.NotNull;

public final class RuntimeIsland implements SkyblockIsland {

    private final UUID uniqueId;
    private UUID ownerUniqueId;
    private final Map<UUID, IslandRole> members = new LinkedHashMap<>();
    private final RuntimeIslandGeometry geometry;
    private final RuntimeNamespacedValueView metadata = new RuntimeNamespacedValueView();
    private final RuntimeNamespacedValueView settings = new RuntimeNamespacedValueView();
    private final RuntimeNamespacedValueView state = new RuntimeNamespacedValueView();
    private final Instant createdAt;
    private volatile Instant lastActiveAt;

    public RuntimeIsland(final UUID uniqueId, final UUID ownerUniqueId, final RuntimeIslandGeometry geometry) {
        this.uniqueId = uniqueId;
        this.ownerUniqueId = ownerUniqueId;
        this.geometry = geometry;
        this.createdAt = Instant.now();
        this.lastActiveAt = this.createdAt;
        this.members.put(ownerUniqueId, IslandRole.OWNER);
    }

    @Override
    public @NotNull UUID uniqueId() {
        return this.uniqueId;
    }

    @Override
    public @NotNull Optional<UUID> ownerUniqueId() {
        return Optional.ofNullable(this.ownerUniqueId);
    }

    public void setOwnerUniqueId(final UUID ownerUniqueId) {
        this.ownerUniqueId = ownerUniqueId;
    }

    @Override
    public @NotNull Collection<IslandMember> members() {
        return this.members.entrySet().stream().map(entry -> new IslandMember(entry.getKey(), entry.getValue())).toList();
    }

    @Override
    public @NotNull Optional<IslandMember> member(final @NotNull UUID playerUniqueId) {
        final IslandRole role = this.members.get(playerUniqueId);
        return role == null ? Optional.empty() : Optional.of(new IslandMember(playerUniqueId, role));
    }

    @Override
    public boolean isMember(final @NotNull UUID playerUniqueId) {
        return this.members.containsKey(playerUniqueId);
    }

    public void setRole(final UUID playerUniqueId, final IslandRole role) {
        this.members.put(playerUniqueId, role);
        this.touch();
    }

    public void removeMember(final UUID playerUniqueId) {
        this.members.remove(playerUniqueId);
        this.touch();
    }

    @Override
    public @NotNull Optional<String> displayName() {
        return Optional.of("Остров " + this.uniqueId.toString().substring(0, 8));
    }

    @Override
    public @NotNull Optional<Instant> createdAt() {
        return Optional.of(this.createdAt);
    }

    @Override
    public @NotNull Optional<Instant> lastActiveAt() {
        return Optional.of(this.lastActiveAt);
    }

    @Override
    public @NotNull Optional<IslandGeometry> geometry() {
        return Optional.of(this.geometry);
    }

    @Override
    public @NotNull NamespacedValueView metadata() {
        return this.metadata;
    }

    @Override
    public @NotNull NamespacedValueView settings() {
        return this.settings;
    }

    @Override
    public @NotNull NamespacedValueView state() {
        return this.state;
    }

    public RuntimeNamespacedValueView metadataMutable() {
        return this.metadata;
    }

    public RuntimeNamespacedValueView settingsMutable() {
        return this.settings;
    }

    public RuntimeNamespacedValueView stateMutable() {
        return this.state;
    }

    public void touch() {
        this.lastActiveAt = Instant.now();
    }
}
