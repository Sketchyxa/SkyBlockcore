package org.heartix.skyblockaddon.core.service;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.core.model.RuntimeIsland;
import org.heartix.skyblockaddon.core.model.RuntimeIslandInvite;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.player.IslandInvite;
import org.heartix.skyblockapi.api.player.IslandPlayerActionResult;
import org.heartix.skyblockapi.api.player.IslandPlayerActionStatus;
import org.heartix.skyblockapi.api.player.IslandPlayerService;
import org.jetbrains.annotations.NotNull;

public final class CorePlayerService implements IslandPlayerService {

    private final SkyblockRuntimeStore store;

    public CorePlayerService(final SkyblockRuntimeStore store) {
        this.store = store;
    }

    @Override
    public @NotNull Optional<UUID> getPrimaryIslandUniqueId(final @NotNull UUID playerUniqueId) {
        return Optional.ofNullable(this.store.primaryIslands.get(playerUniqueId));
    }

    @Override
    public @NotNull Collection<IslandInvite> getPendingInvites(final @NotNull UUID playerUniqueId) {
        return List.copyOf(this.store.invitesByTarget.getOrDefault(playerUniqueId, List.of()));
    }

    @Override
    public @NotNull Optional<IslandInvite> getPendingInvite(final @NotNull UUID islandUniqueId, final @NotNull UUID playerUniqueId) {
        return this.store.invitesByTarget.getOrDefault(playerUniqueId, List.of()).stream()
                .filter(invite -> invite.islandUniqueId().equals(islandUniqueId))
                .findFirst()
                .map(invite -> (IslandInvite) invite);
    }

    @Override
    public @NotNull IslandPlayerActionResult invitePlayer(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID actorPlayerUniqueId,
            final @NotNull UUID targetPlayerUniqueId,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ISLAND_NOT_FOUND, islandUniqueId, targetPlayerUniqueId);
        }
        final IslandRole actorRole = island.member(actorPlayerUniqueId).map(org.heartix.skyblockapi.api.island.IslandMember::role).orElse(null);
        if (actorRole == null || actorRole.ordinal() > IslandRole.ADMIN.ordinal()) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ACTOR_NOT_ALLOWED, islandUniqueId, targetPlayerUniqueId);
        }
        if (island.isMember(targetPlayerUniqueId)) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ALREADY_MEMBER, islandUniqueId, targetPlayerUniqueId);
        }
        final List<RuntimeIslandInvite> invites = this.store.invitesByTarget.computeIfAbsent(targetPlayerUniqueId, ignored -> new java.util.ArrayList<>());
        final boolean exists = invites.stream().anyMatch(invite -> invite.islandUniqueId().equals(islandUniqueId));
        if (exists) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.INVITE_ALREADY_EXISTS, islandUniqueId, targetPlayerUniqueId);
        }
        invites.add(new RuntimeIslandInvite(islandUniqueId, actorPlayerUniqueId, targetPlayerUniqueId, Instant.now()));
        return new IslandPlayerActionResult(IslandPlayerActionStatus.SUCCESS, islandUniqueId, targetPlayerUniqueId);
    }

    @Override
    public @NotNull IslandPlayerActionResult acceptInvite(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID playerUniqueId,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ISLAND_NOT_FOUND, islandUniqueId, playerUniqueId);
        }
        final List<RuntimeIslandInvite> invites = this.store.invitesByTarget.getOrDefault(playerUniqueId, List.of());
        final RuntimeIslandInvite invite = invites.stream()
                .filter(value -> value.islandUniqueId().equals(islandUniqueId))
                .findFirst()
                .orElse(null);
        if (invite == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.INVITE_NOT_FOUND, islandUniqueId, playerUniqueId);
        }
        final UUID currentPrimaryIsland = this.store.primaryIslands.get(playerUniqueId);
        if (currentPrimaryIsland != null && !currentPrimaryIsland.equals(islandUniqueId)) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.NO_STATE_CHANGE, islandUniqueId, playerUniqueId);
        }
        island.setRole(playerUniqueId, IslandRole.MEMBER);
        this.store.primaryIslands.put(playerUniqueId, islandUniqueId);
        invites.remove(invite);
        return new IslandPlayerActionResult(IslandPlayerActionStatus.SUCCESS, islandUniqueId, playerUniqueId);
    }

    @Override
    public @NotNull IslandPlayerActionResult declineInvite(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID playerUniqueId,
            final @NotNull Plugin source
    ) {
        final List<RuntimeIslandInvite> invites = this.store.invitesByTarget.getOrDefault(playerUniqueId, List.of());
        final boolean removed = invites.removeIf(invite -> invite.islandUniqueId().equals(islandUniqueId));
        return new IslandPlayerActionResult(
                removed ? IslandPlayerActionStatus.SUCCESS : IslandPlayerActionStatus.INVITE_NOT_FOUND,
                islandUniqueId,
                playerUniqueId
        );
    }

    @Override
    public @NotNull IslandPlayerActionResult kickPlayer(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID actorPlayerUniqueId,
            final @NotNull UUID targetPlayerUniqueId,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ISLAND_NOT_FOUND, islandUniqueId, targetPlayerUniqueId);
        }
        final IslandRole actorRole = island.member(actorPlayerUniqueId).map(org.heartix.skyblockapi.api.island.IslandMember::role).orElse(null);
        final IslandRole targetRole = island.member(targetPlayerUniqueId).map(org.heartix.skyblockapi.api.island.IslandMember::role).orElse(null);
        if (actorRole == null || actorRole.ordinal() > IslandRole.ADMIN.ordinal()) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ACTOR_NOT_ALLOWED, islandUniqueId, targetPlayerUniqueId);
        }
        if (targetRole == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.NOT_MEMBER, islandUniqueId, targetPlayerUniqueId);
        }
        if (targetRole == IslandRole.OWNER) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.TARGET_IS_OWNER, islandUniqueId, targetPlayerUniqueId);
        }
        if (actorRole.ordinal() >= targetRole.ordinal()) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ACTOR_NOT_ALLOWED, islandUniqueId, targetPlayerUniqueId);
        }
        island.removeMember(targetPlayerUniqueId);
        this.store.primaryIslands.remove(targetPlayerUniqueId, islandUniqueId);
        return new IslandPlayerActionResult(IslandPlayerActionStatus.SUCCESS, islandUniqueId, targetPlayerUniqueId);
    }

    @Override
    public @NotNull IslandPlayerActionResult leaveIsland(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID playerUniqueId,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island != null && island.ownerUniqueId().filter(playerUniqueId::equals).isPresent()) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.TARGET_IS_OWNER, islandUniqueId, playerUniqueId);
        }
        return this.kickPlayer(islandUniqueId, playerUniqueId, playerUniqueId, source);
    }

    @Override
    public @NotNull IslandPlayerActionResult transferOwnership(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID actorPlayerUniqueId,
            final @NotNull UUID targetPlayerUniqueId,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ISLAND_NOT_FOUND, islandUniqueId, targetPlayerUniqueId);
        }
        if (island.ownerUniqueId().filter(actorPlayerUniqueId::equals).isEmpty()) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ACTOR_NOT_ALLOWED, islandUniqueId, targetPlayerUniqueId);
        }
        if (!island.isMember(targetPlayerUniqueId)) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.NOT_MEMBER, islandUniqueId, targetPlayerUniqueId);
        }
        island.setRole(actorPlayerUniqueId, IslandRole.ADMIN);
        island.setRole(targetPlayerUniqueId, IslandRole.OWNER);
        island.setOwnerUniqueId(targetPlayerUniqueId);
        this.store.primaryIslands.put(targetPlayerUniqueId, islandUniqueId);
        return new IslandPlayerActionResult(IslandPlayerActionStatus.SUCCESS, islandUniqueId, targetPlayerUniqueId);
    }

    @Override
    public @NotNull IslandPlayerActionResult setRole(
            final @NotNull UUID islandUniqueId,
            final @NotNull UUID actorPlayerUniqueId,
            final @NotNull UUID targetPlayerUniqueId,
            final @NotNull IslandRole newRole,
            final @NotNull Plugin source
    ) {
        final RuntimeIsland island = this.store.islands.get(islandUniqueId);
        if (island == null) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ISLAND_NOT_FOUND, islandUniqueId, targetPlayerUniqueId);
        }
        if (island.ownerUniqueId().filter(actorPlayerUniqueId::equals).isEmpty()) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.ACTOR_NOT_ALLOWED, islandUniqueId, targetPlayerUniqueId);
        }
        if (!island.isMember(targetPlayerUniqueId)) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.NOT_MEMBER, islandUniqueId, targetPlayerUniqueId);
        }
        if (targetPlayerUniqueId.equals(actorPlayerUniqueId) || newRole == IslandRole.OWNER) {
            return new IslandPlayerActionResult(IslandPlayerActionStatus.INVALID_ROLE, islandUniqueId, targetPlayerUniqueId);
        }
        island.setRole(targetPlayerUniqueId, newRole);
        return new IslandPlayerActionResult(IslandPlayerActionStatus.SUCCESS, islandUniqueId, targetPlayerUniqueId);
    }
}
