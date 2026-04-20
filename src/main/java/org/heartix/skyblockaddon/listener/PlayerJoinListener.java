package org.heartix.skyblockaddon.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.heartix.skyblockaddon.service.OnboardingService;

public final class PlayerJoinListener implements Listener {

    private final OnboardingService onboardingService;

    public PlayerJoinListener(final OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @EventHandler
    public void onPlayerJoin(final PlayerJoinEvent event) {
        this.onboardingService.handleJoin(event.getPlayer());
    }
}
