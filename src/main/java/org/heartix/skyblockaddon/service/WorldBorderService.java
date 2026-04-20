package org.heartix.skyblockaddon.service;

import org.bukkit.entity.Player;

public interface WorldBorderService {

    void apply(Player player);

    void clear(Player player);
}
