package org.heartix.skyblockaddon.service.impl;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.model.AddonKeys;
import org.heartix.skyblockaddon.service.IslandPermissionService;
import org.heartix.skyblockapi.api.island.IslandRole;

public final class IslandPermissionServiceImpl implements IslandPermissionService {

    private static final Set<IslandRole> MANAGE_ROLES = Set.of(IslandRole.OWNER, IslandRole.ADMIN);

    private final Plugin plugin;
    private final MessageService messageService;
    private final EffectService effectService;
    private final SkyblockIslandFacade islandFacade;

    public IslandPermissionServiceImpl(
            final Plugin plugin,
            final MessageService messageService,
            final EffectService effectService,
            final SkyblockIslandFacade islandFacade
    ) {
        this.plugin = plugin;
        this.messageService = messageService;
        this.effectService = effectService;
        this.islandFacade = islandFacade;
    }

    @Override
    public void updateRolePermission(
            final Player player,
            final String permissionName,
            final String roleName,
            final String stateName
    ) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        if (!this.islandFacade.hasPermission(
                islandUniqueId,
                player.getUniqueId(),
                AddonKeys.managePermission(this.plugin, "manage"),
                MANAGE_ROLES
        )) {
            this.messageService.send(player, "general.no-permission", Map.of());
            this.effectService.failure(player);
            return;
        }
        final NamespacedKey permissionKey = this.permissionKey(permissionName);
        if (permissionKey == null) {
            this.messageService.send(player, "permissions.invalid-permission", Map.of("permission", permissionName));
            this.effectService.failure(player);
            return;
        }
        final IslandRole role = this.role(roleName);
        if (role == null || role == IslandRole.OWNER) {
            this.messageService.send(player, "permissions.invalid-role", Map.of("role", roleName));
            this.effectService.failure(player);
            return;
        }
        final Boolean allowed = this.permissionState(stateName);
        if (!"allow".equalsIgnoreCase(stateName)
                && !"deny".equalsIgnoreCase(stateName)
                && !"default".equalsIgnoreCase(stateName)
                && !"reset".equalsIgnoreCase(stateName)) {
            this.messageService.send(player, "permissions.invalid-state", Map.of("state", stateName));
            this.effectService.failure(player);
            return;
        }
        if (!this.islandFacade.setRolePermissionOverride(islandUniqueId, role, permissionKey, allowed)) {
            this.messageService.send(player, "permissions.update-failed", Map.of());
            this.effectService.failure(player);
            return;
        }
        this.messageService.send(player, "permissions.updated", Map.of(
                "permission", permissionName.toLowerCase(Locale.ROOT),
                "role", role.name().toLowerCase(Locale.ROOT),
                "state", allowed == null ? "default" : allowed ? "allow" : "deny"
        ));
        this.effectService.success(player);
    }

    private NamespacedKey permissionKey(final String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "build", "place", "break" -> AddonKeys.buildPermission(this.plugin);
            case "interact", "use" -> AddonKeys.interactPermission(this.plugin);
            case "container", "chest", "containers" -> AddonKeys.containerPermission(this.plugin);
            default -> null;
        };
    }

    private IslandRole role(final String roleName) {
        try {
            return IslandRole.valueOf(roleName.toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException exception) {
            return null;
        }
    }

    private Boolean permissionState(final String stateName) {
        return switch (stateName.toLowerCase(Locale.ROOT)) {
            case "allow" -> Boolean.TRUE;
            case "deny" -> Boolean.FALSE;
            case "default", "reset" -> null;
            default -> null;
        };
    }
}
