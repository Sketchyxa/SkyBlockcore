package org.heartix.skyblockaddon.bootstrap;

import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.heartix.skyblockaddon.command.IslandCommand;
import org.heartix.skyblockaddon.command.StarterAdminCommand;
import org.heartix.skyblockaddon.command.subcommand.AcceptSubcommand;
import org.heartix.skyblockaddon.command.subcommand.CreateSubcommand;
import org.heartix.skyblockaddon.command.subcommand.DeclineSubcommand;
import org.heartix.skyblockaddon.command.subcommand.DeleteSubcommand;
import org.heartix.skyblockaddon.command.subcommand.HelpSubcommand;
import org.heartix.skyblockaddon.command.subcommand.HomeSubcommand;
import org.heartix.skyblockaddon.command.subcommand.InviteSubcommand;
import org.heartix.skyblockaddon.command.subcommand.KickSubcommand;
import org.heartix.skyblockaddon.command.subcommand.LeaveSubcommand;
import org.heartix.skyblockaddon.command.subcommand.MenuSubcommand;
import org.heartix.skyblockaddon.command.subcommand.PermissionSubcommand;
import org.heartix.skyblockaddon.command.subcommand.RoleSubcommand;
import org.heartix.skyblockaddon.command.subcommand.TransferSubcommand;
import org.heartix.skyblockaddon.command.subcommand.UpgradeSubcommand;
import org.heartix.skyblockaddon.config.ConfigManager;
import org.heartix.skyblockaddon.core.runtime.SkyblockCorePlatform;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimePersistence;
import org.heartix.skyblockaddon.core.runtime.SkyblockRuntimeStore;
import org.heartix.skyblockaddon.economy.EconomyService;
import org.heartix.skyblockaddon.gui.MenuRegistry;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockCapabilityGuard;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockDataFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockIslandFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockMessageFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockPlayerFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockPlatformFacade;
import org.heartix.skyblockaddon.integration.skyblock.SkyblockSpawnFacade;
import org.heartix.skyblockaddon.listener.IslandProtectionListener;
import org.heartix.skyblockaddon.listener.IslandWorldBorderListener;
import org.heartix.skyblockaddon.listener.MenuListener;
import org.heartix.skyblockaddon.listener.PlayerJoinListener;
import org.heartix.skyblockaddon.listener.StarterKitEditorListener;
import org.heartix.skyblockaddon.message.MessageService;
import org.heartix.skyblockaddon.model.AddonKeys;
import org.heartix.skyblockaddon.service.IslandMemberService;
import org.heartix.skyblockaddon.service.IslandPermissionService;
import org.heartix.skyblockaddon.service.IslandTerritoryService;
import org.heartix.skyblockaddon.service.IslandWorkflowService;
import org.heartix.skyblockaddon.service.OnboardingService;
import org.heartix.skyblockaddon.service.StarterKitService;
import org.heartix.skyblockaddon.service.impl.EffectService;
import org.heartix.skyblockaddon.service.impl.IslandMemberServiceImpl;
import org.heartix.skyblockaddon.service.impl.IslandPermissionServiceImpl;
import org.heartix.skyblockaddon.service.impl.IslandTerritoryServiceImpl;
import org.heartix.skyblockaddon.service.impl.IslandWorkflowServiceImpl;
import org.heartix.skyblockaddon.service.impl.OnboardingServiceImpl;
import org.heartix.skyblockaddon.service.impl.StarterKitServiceImpl;
import org.heartix.skyblockaddon.service.impl.WorldBorderServiceImpl;
import org.heartix.skyblockaddon.service.WorldBorderService;
import org.heartix.skyblockapi.api.event.platform.SkyblockPlatformReadyEvent;
import org.heartix.skyblockapi.api.event.platform.SkyblockPlatformShutdownEvent;
import org.heartix.skyblockapi.api.service.SkyblockPlatform;

public final class HeartSkyBlockCorePlugin extends JavaPlugin {

    private ConfigManager configManager;
    private SkyblockPlatformFacade platformFacade;
    private SkyblockCorePlatform runtimePlatform;
    private SkyblockRuntimePersistence runtimePersistence;
    private NamespacedKey addonKey;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.loadAll();

        final SkyblockRuntimeStore runtimeStore = new SkyblockRuntimeStore();
        this.runtimePersistence = new SkyblockRuntimePersistence(
                this,
                runtimeStore,
                this.configManager.config().getString("worlds.islands-world", "skyblock_islands")
        );
        this.runtimePersistence.load();
        final org.heartix.skyblockaddon.integration.vault.VaultEconomyHook vaultEconomyHook = new org.heartix.skyblockaddon.integration.vault.VaultEconomyHook();
        vaultEconomyHook.hook();

        this.platformFacade = new SkyblockPlatformFacade(this);
        final SkyblockCapabilityGuard capabilityGuard = new SkyblockCapabilityGuard(this.platformFacade);
        final SkyblockMessageFacade skyblockMessageFacade = new SkyblockMessageFacade(this.platformFacade, capabilityGuard);
        final MessageService messageService = new MessageService(this.configManager, skyblockMessageFacade);
        final EffectService effectService = new EffectService(this.configManager);
        final StarterKitService starterKitService = new StarterKitServiceImpl(this, messageService, effectService);

        this.runtimePlatform = new SkyblockCorePlatform(
                this,
                runtimeStore,
                this.configManager.config().getString("worlds.islands-world", "skyblock_islands"),
                starterKitService
        );
        this.getServer().getServicesManager().register(SkyblockPlatform.class, this.runtimePlatform, this, ServicePriority.Normal);
        Bukkit.getPluginManager().callEvent(new SkyblockPlatformReadyEvent(this.runtimePlatform));

        final SkyblockIslandFacade islandFacade = new SkyblockIslandFacade(this, this.platformFacade, capabilityGuard);
        final SkyblockPlayerFacade playerFacade = new SkyblockPlayerFacade(this, this.platformFacade);
        final SkyblockSpawnFacade spawnFacade = new SkyblockSpawnFacade(this.platformFacade, capabilityGuard);
        final SkyblockDataFacade dataFacade = new SkyblockDataFacade(this.platformFacade);
        final MenuRegistry menuRegistry = new MenuRegistry();
        final WorldBorderService worldBorderService = new WorldBorderServiceImpl(this, islandFacade);
        final EconomyService economyService = new EconomyService(this.configManager, vaultEconomyHook);

        this.addonKey = AddonKeys.addonKey(this, this.configManager.config().getString("addon.key", "heart_skyblock_core"));
        final NamespacedKey managementPermissionKey = AddonKeys.managePermission(this, "manage");
        final NamespacedKey buildPermissionKey = AddonKeys.buildPermission(this);
        final NamespacedKey interactPermissionKey = AddonKeys.interactPermission(this);
        final NamespacedKey containerPermissionKey = AddonKeys.containerPermission(this);

        final IslandWorkflowService islandWorkflowService = new IslandWorkflowServiceImpl(
                this,
                this.configManager,
                messageService,
                effectService,
                dataFacade,
                islandFacade,
                spawnFacade,
                menuRegistry,
                worldBorderService
        );
        final IslandTerritoryService territoryService = new IslandTerritoryServiceImpl(
                this,
                this.configManager,
                messageService,
                effectService,
                economyService,
                islandFacade,
                dataFacade,
                menuRegistry,
                worldBorderService
        );
        final IslandMemberService memberService = new IslandMemberServiceImpl(
                this,
                messageService,
                effectService,
                islandFacade,
                playerFacade
        );
        final IslandPermissionService permissionService = new IslandPermissionServiceImpl(
                this,
                messageService,
                effectService,
                islandFacade
        );
        final OnboardingService onboardingService = new OnboardingServiceImpl(
                this,
                this.configManager,
                messageService,
                this.platformFacade,
                islandFacade,
                dataFacade,
                menuRegistry
        );

        menuRegistry.register("create", islandWorkflowService::openCreateMenu);
        menuRegistry.register("main", islandWorkflowService::openMainMenu);
        menuRegistry.register("territory", territoryService::openMenu);

        final IslandCommand islandCommand = new IslandCommand(
                this.platformFacade,
                messageService,
                islandWorkflowService,
                List.of(
                        new MenuSubcommand(islandWorkflowService),
                        new CreateSubcommand(islandWorkflowService),
                        new HomeSubcommand(islandWorkflowService),
                        new UpgradeSubcommand(territoryService),
                        new InviteSubcommand(memberService, messageService),
                        new AcceptSubcommand(memberService, messageService),
                        new DeclineSubcommand(memberService, messageService),
                        new KickSubcommand(memberService, messageService),
                        new LeaveSubcommand(memberService),
                        new TransferSubcommand(memberService, messageService),
                        new RoleSubcommand(memberService, messageService),
                        new PermissionSubcommand(messageService, permissionService),
                        new DeleteSubcommand(islandWorkflowService, messageService),
                        new HelpSubcommand(islandWorkflowService)
                )
        );
        final PluginCommand islandPluginCommand = this.getCommand("is");
        if (islandPluginCommand != null) {
            islandPluginCommand.setExecutor(islandCommand);
            islandPluginCommand.setTabCompleter(islandCommand);
        }

        final PluginCommand starterAdminCommand = this.getCommand("isadmin");
        if (starterAdminCommand != null) {
            final StarterAdminCommand adminCommand = new StarterAdminCommand(
                    messageService,
                    starterKitService,
                    islandFacade,
                    worldBorderService
            );
            starterAdminCommand.setExecutor(adminCommand);
            starterAdminCommand.setTabCompleter(adminCommand);
        }

        this.getServer().getPluginManager().registerEvents(new MenuListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(onboardingService), this);
        this.getServer().getPluginManager().registerEvents(new IslandProtectionListener(islandFacade, buildPermissionKey, interactPermissionKey, containerPermissionKey), this);
        this.getServer().getPluginManager().registerEvents(new IslandWorldBorderListener(this, worldBorderService), this);
        this.getServer().getPluginManager().registerEvents(new StarterKitEditorListener(starterKitService), this);

        this.platformFacade.bind(
                this.runtimePlatform,
                this.addonKey,
                this.configManager.config().getString("addon.display-name", "Heart SkyBlock Core")
        );
        this.afterPlatformBind(this.runtimePlatform, islandFacade, managementPermissionKey, buildPermissionKey, interactPermissionKey, containerPermissionKey);
    }

    @Override
    public void onDisable() {
        if (this.runtimePersistence != null) {
            this.runtimePersistence.save();
        }
        if (this.runtimePlatform != null) {
            Bukkit.getPluginManager().callEvent(new SkyblockPlatformShutdownEvent(this.runtimePlatform));
            this.getServer().getServicesManager().unregister(SkyblockPlatform.class, this.runtimePlatform);
        }
        if (this.platformFacade != null) {
            this.platformFacade.shutdown();
        }
    }

    private void afterPlatformBind(
            final SkyblockPlatform platform,
            final SkyblockIslandFacade islandFacade,
            final NamespacedKey managementPermissionKey,
            final NamespacedKey buildPermissionKey,
            final NamespacedKey interactPermissionKey,
            final NamespacedKey containerPermissionKey
    ) {
        islandFacade.registerManagementPermission(
                managementPermissionKey,
                "Управление островом"
        );
        islandFacade.registerPermission(new org.heartix.skyblockapi.api.island.SimpleIslandPermission(
                buildPermissionKey,
                "Строительство на острове",
                java.util.Set.of(org.heartix.skyblockapi.api.island.IslandRole.OWNER, org.heartix.skyblockapi.api.island.IslandRole.ADMIN, org.heartix.skyblockapi.api.island.IslandRole.MEMBER)
        ));
        islandFacade.registerPermission(new org.heartix.skyblockapi.api.island.SimpleIslandPermission(
                interactPermissionKey,
                "Использование механизмов острова",
                java.util.Set.of(org.heartix.skyblockapi.api.island.IslandRole.OWNER, org.heartix.skyblockapi.api.island.IslandRole.ADMIN, org.heartix.skyblockapi.api.island.IslandRole.MEMBER)
        ));
        islandFacade.registerPermission(new org.heartix.skyblockapi.api.island.SimpleIslandPermission(
                containerPermissionKey,
                "Использование контейнеров острова",
                java.util.Set.of(org.heartix.skyblockapi.api.island.IslandRole.OWNER, org.heartix.skyblockapi.api.island.IslandRole.ADMIN, org.heartix.skyblockapi.api.island.IslandRole.MEMBER)
        ));
        this.getLogger().info(
                "Подключено к " + platform.implementationName() + " " + platform.implementationVersion()
        );
    }
}
