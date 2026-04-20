package org.heartix.skyblockaddon.service.impl;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.config.ConfigManager;
import org.heartix.skyblockaddon.config.model.MenuItemSpec;
import org.heartix.skyblockaddon.config.model.MenuSpec;
import org.heartix.skyblockaddon.gui.MenuHolder;
import org.heartix.skyblockaddon.gui.MenuRegistry;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockDataFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockSpawnFacade;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.model.AddonKeys;
import org.heartix.skyblockaddon.service.IslandWorkflowService;
import org.heartix.skyblockaddon.service.WorldBorderService;
import org.heartix.skyblockaddon.util.ItemFactory;

public final class IslandWorkflowServiceImpl implements IslandWorkflowService {

    private final ConfigManager configManager;
    private final MessageService messageService;
    private final EffectService effectService;
    private final org.bukkit.plugin.Plugin plugin;
    private final SkyblockDataFacade dataFacade;
    private final SkyblockIslandFacade islandFacade;
    private final SkyblockSpawnFacade spawnFacade;
    private final MenuRegistry menuRegistry;
    private final WorldBorderService worldBorderService;

    public IslandWorkflowServiceImpl(
            final org.bukkit.plugin.Plugin plugin,
            final ConfigManager configManager,
            final MessageService messageService,
            final EffectService effectService,
            final SkyblockDataFacade dataFacade,
            final SkyblockIslandFacade islandFacade,
            final SkyblockSpawnFacade spawnFacade,
            final MenuRegistry menuRegistry,
            final WorldBorderService worldBorderService
    ) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.messageService = messageService;
        this.effectService = effectService;
        this.dataFacade = dataFacade;
        this.islandFacade = islandFacade;
        this.spawnFacade = spawnFacade;
        this.menuRegistry = menuRegistry;
        this.worldBorderService = worldBorderService;
    }

    @Override
    public void openEntryMenu(final Player player) {
        if (this.islandFacade.findPrimaryIsland(player.getUniqueId()).isPresent()) {
            this.openMainMenu(player);
            return;
        }
        this.openCreateMenu(player);
    }

    @Override
    public void openCreateMenu(final Player player) {
        if (this.islandFacade.findPrimaryIsland(player.getUniqueId()).isPresent()) {
            this.messageService.send(player, "create.already-has-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        final MenuSpec menuSpec = this.configManager.menu("create");
        final MenuHolder menuHolder = new MenuHolder(
                this.messageService.deserializeTemplate(menuSpec.title(), Map.of()),
                menuSpec.size()
        );
        menuHolder.fill(ItemFactory.fromSpec(menuSpec.filler(), this.messageService, Map.of()));
        final MenuItemSpec confirm = menuSpec.buttons().get("confirm");
        menuHolder.setButton(confirm.slot(), ItemFactory.fromSpec(confirm, this.messageService, Map.of()), event -> {
            this.effectService.click(player, confirm.sound());
            player.closeInventory();
            this.createIsland(player);
        });
        final MenuItemSpec cancel = menuSpec.buttons().get("cancel");
        menuHolder.setButton(cancel.slot(), ItemFactory.fromSpec(cancel, this.messageService, Map.of()), event -> {
            this.effectService.click(player, cancel.sound());
            player.closeInventory();
        });
        this.effectService.openMenu(player);
        menuHolder.open(player);
    }

    @Override
    public void openMainMenu(final Player player) {
        if (this.islandFacade.findPrimaryIsland(player.getUniqueId()).isEmpty()) {
            this.openCreateMenu(player);
            return;
        }
        final MenuSpec menuSpec = this.configManager.menu("main");
        final MenuHolder menuHolder = new MenuHolder(
                this.messageService.deserializeTemplate(menuSpec.title(), Map.of()),
                menuSpec.size()
        );
        menuHolder.fill(ItemFactory.fromSpec(menuSpec.filler(), this.messageService, Map.of()));
        this.bindMenuButton(player, menuHolder, menuSpec, "home", () -> this.goHome(player));
        this.bindMenuButton(player, menuHolder, menuSpec, "territory", () -> this.menuRegistry.open("territory", player));
        this.bindMenuButton(player, menuHolder, menuSpec, "help", () -> this.sendHelp(player));
        this.effectService.openMenu(player);
        menuHolder.open(player);
    }

    @Override
    public void createIsland(final Player player) {
        if (this.islandFacade.findPrimaryIsland(player.getUniqueId()).isPresent()) {
            this.messageService.send(player, "create.already-has-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        final long recreateAt = this.dataFacade.getPlayerData(player.getUniqueId(), AddonKeys.recreateAvailableAt(this.plugin)).orElse(0L);
        if (recreateAt > System.currentTimeMillis()) {
            final long seconds = Math.max(1L, (recreateAt - System.currentTimeMillis()) / 1000L);
            this.messageService.send(player, "create.cooldown", Map.of("seconds", Long.toString(seconds)));
            this.effectService.failure(player);
            return;
        }
        final var result = this.islandFacade.createIsland(player.getUniqueId());
        switch (result.getStatus()) {
            case SUCCESS -> {
                final Optional<UUID> islandUniqueId = result.getIslandUniqueId()
                        .or(() -> this.islandFacade.findPrimaryIsland(player.getUniqueId()));
                final Map<String, String> placeholders = Map.of("player", player.getName());
                this.messageService.send(player, "create.success-chat", placeholders);
                this.messageService.sendActionBar(player, "create.success-actionbar", placeholders);
                this.messageService.sendTitle(player, "create.success-title", "create.success-subtitle", placeholders);
                islandUniqueId.ifPresent(id -> this.messageService.sendIsland(id, "create.island-broadcast", placeholders));
                this.effectService.playConfiguredSound(player, "sounds.island-create");
                this.effectService.spawnConfiguredParticle(player, "particles.island-create");
                if (islandUniqueId.isPresent() && this.spawnFacade.isSupported() && this.spawnFacade.teleportHome(player, islandUniqueId.get())) {
                    this.worldBorderService.apply(player);
                    this.messageService.sendActionBar(player, "home.success-actionbar", Map.of());
                    this.effectService.playConfiguredSound(player, "sounds.home-teleport");
                    return;
                }
                this.messageService.send(player, "create.home-failed", Map.of());
            }
            case UNSUPPORTED -> {
                this.messageService.send(player, "create.unsupported", Map.of());
                this.effectService.failure(player);
            }
            default -> {
                this.messageService.send(player, "create.failed", Map.of("status", result.getStatus().name()));
                this.effectService.failure(player);
            }
        }
    }

    @Override
    public void deleteIsland(final Player player) {
        final UUID islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId()).orElse(null);
        if (islandUniqueId == null) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        final var island = this.islandFacade.getIsland(islandUniqueId).orElse(null);
        if (island == null || island.ownerUniqueId().filter(player.getUniqueId()::equals).isEmpty()) {
            this.messageService.send(player, "delete.owner-only", Map.of());
            this.effectService.failure(player);
            return;
        }
        final java.util.List<Player> onlineMembers = island.members().stream()
                .map(member -> Bukkit.getPlayer(member.playerUniqueId()))
                .filter(java.util.Objects::nonNull)
                .toList();
        final var result = this.islandFacade.deleteIsland(islandUniqueId);
        if (!"SUCCESS".equals(result.getStatus().name())) {
            this.messageService.send(player, "delete.failed", Map.of("status", result.getStatus().name()));
            this.effectService.failure(player);
            return;
        }
        final long cooldownSeconds = this.configManager.config().getLong("island.recreate-cooldown-seconds", 300L);
        this.dataFacade.setPlayerData(
                player.getUniqueId(),
                AddonKeys.recreateAvailableAt(this.plugin),
                System.currentTimeMillis() + cooldownSeconds * 1000L,
                this.plugin
        );
        if (!Bukkit.getWorlds().isEmpty()) {
            final var fallbackLocation = Bukkit.getWorlds().get(0).getSpawnLocation();
            onlineMembers.forEach(member -> {
                this.worldBorderService.clear(member);
                member.teleport(fallbackLocation);
            });
        }
        this.messageService.send(player, "delete.success", Map.of("seconds", Long.toString(cooldownSeconds)));
        this.effectService.success(player);
    }

    @Override
    public void goHome(final Player player) {
        final Optional<UUID> islandUniqueId = this.islandFacade.findPrimaryIsland(player.getUniqueId());
        if (islandUniqueId.isEmpty()) {
            this.messageService.send(player, "general.no-island", Map.of());
            this.effectService.failure(player);
            return;
        }
        if (!this.spawnFacade.isSupported()) {
            this.messageService.send(player, "general.feature-disabled", Map.of());
            this.effectService.failure(player);
            return;
        }
        if (this.spawnFacade.teleportHome(player, islandUniqueId.get())) {
            this.worldBorderService.apply(player);
            this.messageService.sendActionBar(player, "home.success-actionbar", Map.of());
            this.effectService.playConfiguredSound(player, "sounds.home-teleport");
            return;
        }
        this.messageService.send(player, "home.no-spawn", Map.of());
        this.effectService.failure(player);
    }

    @Override
    public void sendHelp(final Player player) {
        this.messageService.renderList("help.lines", Map.of()).forEach(player::sendMessage);
    }

    private void bindMenuButton(
            final Player player,
            final MenuHolder menuHolder,
            final MenuSpec menuSpec,
            final String buttonKey,
            final Runnable action
    ) {
        final MenuItemSpec itemSpec = menuSpec.buttons().get(buttonKey);
        menuHolder.setButton(itemSpec.slot(), ItemFactory.fromSpec(itemSpec, this.messageService, Map.of()), event -> {
            this.effectService.click(player, itemSpec.sound());
            action.run();
        });
    }
}
