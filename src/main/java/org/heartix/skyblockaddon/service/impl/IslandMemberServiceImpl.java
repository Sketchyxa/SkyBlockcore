package org.heartix.skyblockaddon.service.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockPlayerFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.service.IslandMemberService;
import org.heartix.skyblockapi.api.island.IslandRole;
import org.heartix.skyblockapi.api.player.IslandInvite;
import org.heartix.skyblockapi.api.player.IslandPlayerActionResult;
import org.heartix.skyblockapi.api.player.IslandPlayerActionStatus;

public final class IslandMemberServiceImpl implements IslandMemberService {

    private final org.bukkit.plugin.Plugin plugin;
    private final MessageService messageService;
    private final EffectService effectService;
    private final SkyblockIslandFacade islandFacade;
    private final SkyblockPlayerFacade playerFacade;

    public IslandMemberServiceImpl(
            final org.bukkit.plugin.Plugin plugin,
            final MessageService messageService,
            final EffectService effectService,
            final SkyblockIslandFacade islandFacade,
            final SkyblockPlayerFacade playerFacade
    ) {
        this.plugin = plugin;
        this.messageService = messageService;
        this.effectService = effectService;
        this.islandFacade = islandFacade;
        this.playerFacade = playerFacade;
    }

    @Override
    public void invite(final Player player, final String targetName) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        final Player target = Bukkit.getPlayerExact(targetName);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        if (target == null) {
            this.messageService.send(player, "members.player-not-found", Map.of("player", targetName));
            this.effectService.failure(player);
            return;
        }
        final IslandPlayerActionResult result = this.playerFacade.invitePlayer(islandUniqueId, player.getUniqueId(), target.getUniqueId());
        this.handleResult(player, result, target.getName(), "invite");
        if (result.isSuccessful()) {
            this.messageService.send(target, "members.invite-received", Map.of("player", player.getName()));
        }
    }

    @Override
    public void accept(final Player player, final String inviterName) {
        final IslandInvite invite = this.findInvite(player, inviterName);
        if (invite == null) {
            this.messageService.send(player, "members.invite-not-found", Map.of("player", inviterName));
            this.effectService.failure(player);
            return;
        }
        this.handleResult(player, this.playerFacade.acceptInvite(invite.islandUniqueId(), player.getUniqueId()), inviterName, "accept");
    }

    @Override
    public void decline(final Player player, final String inviterName) {
        final IslandInvite invite = this.findInvite(player, inviterName);
        if (invite == null) {
            this.messageService.send(player, "members.invite-not-found", Map.of("player", inviterName));
            this.effectService.failure(player);
            return;
        }
        this.handleResult(player, this.playerFacade.declineInvite(invite.islandUniqueId(), player.getUniqueId()), inviterName, "decline");
    }

    @Override
    public void kick(final Player player, final String targetName) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        final OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        this.handleResult(player, this.playerFacade.kickPlayer(islandUniqueId, player.getUniqueId(), target.getUniqueId()), targetName, "kick");
    }

    @Override
    public void leave(final Player player) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        this.handleResult(player, this.playerFacade.leaveIsland(islandUniqueId, player.getUniqueId()), player.getName(), "leave");
    }

    @Override
    public void transfer(final Player player, final String targetName) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        final OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        this.handleResult(player, this.playerFacade.transferOwnership(islandUniqueId, player.getUniqueId(), target.getUniqueId()), targetName, "transfer");
    }

    @Override
    public void setRole(final Player player, final String targetName, final String roleName) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        final OfflinePlayer target = Bukkit.getOfflinePlayer(targetName);
        final IslandRole role;
        try {
            role = IslandRole.valueOf(roleName.toUpperCase());
        } catch (final IllegalArgumentException exception) {
            this.messageService.send(player, "members.invalid-role", Map.of("role", roleName));
            this.effectService.failure(player);
            return;
        }
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        this.handleResult(player, this.playerFacade.setRole(islandUniqueId, player.getUniqueId(), target.getUniqueId(), role), targetName, "role", Map.of("role", role.name().toLowerCase()));
    }

    @Override
    public List<String> pendingInviteNames(final Player player) {
        return this.playerFacade.pendingInvites(player.getUniqueId()).stream()
                .map(IslandInvite::inviterPlayerUniqueId)
                .map(Bukkit::getOfflinePlayer)
                .map(OfflinePlayer::getName)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    private IslandInvite findInvite(final Player player, final String inviterName) {
        return this.playerFacade.pendingInvites(player.getUniqueId()).stream()
                .filter(invite -> {
                    final String name = Bukkit.getOfflinePlayer(invite.inviterPlayerUniqueId()).getName();
                    return name != null && name.equalsIgnoreCase(inviterName);
                })
                .findFirst()
                .orElse(null);
    }

    private void handleResult(final Player player, final IslandPlayerActionResult result, final String targetName, final String actionKey) {
        this.handleResult(player, result, targetName, actionKey, Map.of());
    }

    private void handleResult(
            final Player player,
            final IslandPlayerActionResult result,
            final String targetName,
            final String actionKey,
            final Map<String, String> extra
    ) {
        if (result.isSuccessful()) {
            final java.util.Map<String, String> placeholders = new java.util.HashMap<>(extra);
            placeholders.put("player", targetName);
            this.messageService.send(player, "members." + actionKey + "-success", placeholders);
            this.effectService.success(player);
            return;
        }
        final String reason = switch (result.getStatus()) {
            case PLAYER_NOT_FOUND -> "members.player-not-found";
            case ALREADY_MEMBER -> "members.already-member";
            case NOT_MEMBER -> "members.not-member";
            case INVITE_NOT_FOUND -> "members.invite-not-found";
            case INVITE_ALREADY_EXISTS -> "members.invite-exists";
            case TARGET_IS_OWNER -> "members.target-is-owner";
            case ACTOR_NOT_ALLOWED -> "members.actor-not-allowed";
            case INVALID_ROLE -> "members.invalid-role";
            case NO_STATE_CHANGE -> "members.no-state-change";
            default -> "members.failed";
        };
        final java.util.Map<String, String> placeholders = new java.util.HashMap<>(extra);
        placeholders.put("player", targetName);
        placeholders.put("status", result.getStatus().name());
        this.messageService.send(player, reason, placeholders);
        this.effectService.failure(player);
    }
}
