package org.heartix.skyblockaddon.service.impl;

import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.config.ConfigManager;
import org.heartix.skyblockaddon.gui.MenuRegistry;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockDataFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockPlatformFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.model.AddonKeys;
import org.heartix.skyblockaddon.service.OnboardingService;

public final class OnboardingServiceImpl implements OnboardingService {

    private final org.bukkit.plugin.Plugin plugin;
    private final ConfigManager configManager;
    private final MessageService messageService;
    private final SkyblockPlatformFacade platformFacade;
    private final SkyblockIslandFacade islandFacade;
    private final SkyblockDataFacade dataFacade;
    private final MenuRegistry menuRegistry;

    public OnboardingServiceImpl(
            final org.bukkit.plugin.Plugin plugin,
            final ConfigManager configManager,
            final MessageService messageService,
            final SkyblockPlatformFacade platformFacade,
            final SkyblockIslandFacade islandFacade,
            final SkyblockDataFacade dataFacade,
            final MenuRegistry menuRegistry
    ) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.messageService = messageService;
        this.platformFacade = platformFacade;
        this.islandFacade = islandFacade;
        this.dataFacade = dataFacade;
        this.menuRegistry = menuRegistry;
    }

    @Override
    public void handleJoin(final Player player) {
        if (!this.platformFacade.isReady()
                || this.islandFacade.findPrimaryIsland(player.getUniqueId()).isPresent()
                || this.dataFacade.getPlayerData(player.getUniqueId(), AddonKeys.onboardingSeen(this.plugin)).orElse(false)) {
            return;
        }
        final long delayTicks = this.configManager.config().getLong("onboarding.first-hint-delay-ticks", 40L);
        Bukkit.getScheduler().runTaskLater(this.plugin, () -> {
            if (!player.isOnline() || this.islandFacade.findPrimaryIsland(player.getUniqueId()).isPresent()) {
                return;
            }
            this.messageService.renderList("onboarding.chat", Map.of()).forEach(player::sendMessage);
            this.messageService.sendTitle(player, "onboarding.title", "onboarding.subtitle", Map.of());
            this.messageService.sendActionBar(player, "onboarding.actionbar", Map.of());
            this.dataFacade.setPlayerData(player.getUniqueId(), AddonKeys.onboardingSeen(this.plugin), true, this.plugin);
            if (this.configManager.config().getBoolean("onboarding.auto-open-create-menu", true)) {
                this.menuRegistry.open("create", player);
            }
        }, delayTicks);
    }
}
