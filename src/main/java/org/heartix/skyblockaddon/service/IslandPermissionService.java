package org.heartix.skyblockaddon.service;

import org.bukkit.entity.Player;

public interface IslandPermissionService {

    void updateRolePermission(Player player, String permissionName, String roleName, String stateName);
}
