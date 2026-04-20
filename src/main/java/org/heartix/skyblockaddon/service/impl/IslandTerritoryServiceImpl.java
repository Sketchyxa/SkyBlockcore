package org.heartix.skyblockaddon.service.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.heartix.skyblockaddon.config.ConfigManager;
import org.heartix.skyblockaddon.economy.EconomyService;
import org.heartix.skyblockaddon.gui.MenuHolder;
import org.heartix.skyblockaddon.gui.MenuRegistry;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockDataFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.model.AddonKeys;
import org.heartix.skyblockaddon.service.IslandTerritoryService;
import org.heartix.skyblockaddon.service.WorldBorderService;
import org.heartix.skyblockaddon.util.ItemFactory;

public final class IslandTerritoryServiceImpl implements IslandTerritoryService {

    private final org.bukkit.plugin.Plugin plugin;
    private final ConfigManager configManager;
    private final MessageService messageService;
    private final EffectService effectService;
    private final EconomyService economyService;
    private final SkyblockIslandFacade islandFacade;
    private final SkyblockDataFacade dataFacade;
    private final MenuRegistry menuRegistry;
    private final WorldBorderService worldBorderService;

    public IslandTerritoryServiceImpl(
            final org.bukkit.plugin.Plugin plugin,
            final ConfigManager configManager,
            final MessageService messageService,
            final EffectService effectService,
            final EconomyService economyService,
            final SkyblockIslandFacade islandFacade,
            final SkyblockDataFacade dataFacade,
            final MenuRegistry menuRegistry,
            final WorldBorderService worldBorderService
    ) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.messageService = messageService;
        this.effectService = effectService;
        this.economyService = economyService;
        this.islandFacade = islandFacade;
        this.dataFacade = dataFacade;
        this.menuRegistry = menuRegistry;
        this.worldBorderService = worldBorderService;
    }

    @Override
    public void openMenu(final Player player) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        final MenuHolder menuHolder = new MenuHolder(
                this.messageService.deserializeTemplate(this.configManager.menu("territory").title(), Map.of()),
                this.configManager.menu("territory").size()
        );
        final var menuSpec = this.configManager.menu("territory");
        menuHolder.fill(ItemFactory.fromSpec(menuSpec.filler(), this.messageService, Map.of()));

        final int currentLevel = this.currentLevel(islandUniqueId);
        final int nextLevel = currentLevel + 1;
        final int currentRadius = this.radiusForLevel(currentLevel);
        final int nextRadius = this.radiusForLevel(nextLevel);
        final double nextCost = this.costForLevel(nextLevel);
        final boolean maxed = nextLevel >= this.upgradeCosts().size();

        final List<String> lore = new java.util.ArrayList<>();
        lore.add("<gray>Текущий радиус: <white>" + currentRadius + "</white>");
        if (maxed) {
            lore.add("<green>Территория расширена до максимума</green>");
        } else {
            lore.add("<gray>Следующий радиус: <white>" + nextRadius + "</white>");
            lore.add("<gray>Стоимость: <gold>" + this.economyService.format(nextCost) + "</gold>");
            lore.add("<gray>Нажмите, чтобы расширить остров</gray>");
        }
        final ItemStack item = ItemFactory.create(
                Material.GRASS_BLOCK,
                1,
                "<gold><bold>Расширение острова</bold></gold>",
                lore,
                !maxed,
                this.messageService,
                Map.of()
        );
        menuHolder.setButton(13, item, event -> this.purchaseNextUpgrade(player));
        menuHolder.setButton(
                menuSpec.backSlot(),
                ItemFactory.fromSpec(menuSpec.backItem(), this.messageService, Map.of()),
                event -> this.menuRegistry.open("main", player)
        );
        this.effectService.openMenu(player);
        menuHolder.open(player);
    }

    @Override
    public void purchaseNextUpgrade(final Player player) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        if (!this.islandFacade.hasManagementPermission(islandUniqueId, player.getUniqueId(), AddonKeys.managePermission(this.plugin, "manage"))) {
            this.messageService.send(player, "general.no-permission", Map.of());
            this.effectService.failure(player);
            return;
        }
        final int currentLevel = this.currentLevel(islandUniqueId);
        final int nextLevel = currentLevel + 1;
        if (nextLevel >= this.upgradeCosts().size()) {
            this.messageService.send(player, "territory.maxed", Map.of());
            this.effectService.failure(player);
            return;
        }
        final double cost = this.costForLevel(nextLevel);
        if (!this.economyService.has(player, cost)) {
            this.messageService.send(player, "territory.insufficient-funds", Map.of("cost", this.economyService.format(cost)));
            this.effectService.failure(player);
            return;
        }
        final var withdrawal = this.economyService.withdraw(player, cost);
        if (!withdrawal.successful()) {
            this.messageService.send(player, withdrawal.failureKey(), Map.of("cost", this.economyService.format(cost)));
            this.effectService.failure(player);
            return;
        }
        final int newRadius = this.radiusForLevel(nextLevel);
        if (!this.islandFacade.resizeIslandBounds(islandUniqueId, newRadius)) {
            this.economyService.refund(player, cost);
            this.messageService.send(player, "territory.purchase-failed", Map.of());
            this.effectService.failure(player);
            return;
        }
        this.islandFacade.getIsland(islandUniqueId).ifPresent(island ->
                island.members().forEach(member -> {
                    final Player online = Bukkit.getPlayer(member.playerUniqueId());
                    if (online != null && online.isOnline()) {
                        this.worldBorderService.apply(online);
                    }
                })
        );
        this.messageService.send(player, "territory.purchased", Map.of(
                "radius", Integer.toString(newRadius),
                "cost", this.economyService.format(cost)
        ));
        this.effectService.success(player);
        this.openMenu(player);
    }

    private int currentLevel(final UUID islandUniqueId) {
        final int radius = this.islandFacade.islandBorderRadius(islandUniqueId);
        final List<Integer> radii = this.upgradeRadii();
        int level = 0;
        for (int index = 0; index < radii.size(); index++) {
            if (radius >= radii.get(index)) {
                level = index;
            }
        }
        return level;
    }

    private int radiusForLevel(final int level) {
        final List<Integer> radii = this.upgradeRadii();
        return radii.get(Math.min(Math.max(0, level), radii.size() - 1));
    }

    private double costForLevel(final int level) {
        return this.upgradeCosts().get(Math.min(Math.max(0, level), this.upgradeCosts().size() - 1));
    }

    private List<Integer> upgradeRadii() {
        final List<Integer> values = this.configManager.config().getIntegerList("territory.radii");
        return values.isEmpty() ? List.of(6, 9, 12, 16, 20, 24) : values;
    }

    private List<Double> upgradeCosts() {
        final List<Double> costs = this.configManager.config().getDoubleList("territory.costs");
        return costs.isEmpty() ? List.of(0.0D, 500.0D, 1500.0D, 4000.0D, 9000.0D, 16000.0D) : costs;
    }
}
