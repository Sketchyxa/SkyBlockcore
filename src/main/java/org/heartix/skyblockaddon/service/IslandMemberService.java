package org.heartix.skyblockaddon.service;

import java.util.List;
import org.bukkit.entity.Player;

public interface IslandMemberService {

    void invite(Player player, String targetName);

    void accept(Player player, String inviterName);

    void decline(Player player, String inviterName);

    void kick(Player player, String targetName);

    void leave(Player player);

    void transfer(Player player, String targetName);

    void setRole(Player player, String targetName, String roleName);

    List<String> pendingInviteNames(Player player);
}
