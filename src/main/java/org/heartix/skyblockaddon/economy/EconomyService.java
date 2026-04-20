package org.heartix.skyblockaddon.economy;

import org.bukkit.entity.Player;
import org.heartix.skyblockaddon.config.ConfigManager;
import org.heartix.skyblockaddon.integration.vault.VaultEconomyHook;
import org.heartix.skyblockaddon.util.FormatUtil;

public final class EconomyService {

    private final ConfigManager configManager;
    private final VaultEconomyHook vaultEconomyHook;

    public EconomyService(final ConfigManager configManager, final VaultEconomyHook vaultEconomyHook) {
        this.configManager = configManager;
        this.vaultEconomyHook = vaultEconomyHook;
    }

    public boolean isEnabled() {
        return this.configManager.config().getBoolean("economy.enabled", true);
    }

    public boolean isAvailable() {
        return !this.isEnabled() || this.vaultEconomyHook.isHooked();
    }

    public PurchaseResult withdraw(final Player player, final double amount) {
        if (amount <= 0 || !this.isEnabled()) {
            return PurchaseResult.success();
        }
        if (!this.vaultEconomyHook.isHooked()) {
            return PurchaseResult.failure("general.economy-missing");
        }
        return this.vaultEconomyHook.withdraw(player, amount)
                ? PurchaseResult.success()
                : PurchaseResult.failure("economy.insufficient-funds");
    }

    public void refund(final Player player, final double amount) {
        if (amount <= 0 || !this.isEnabled() || !this.vaultEconomyHook.isHooked()) {
            return;
        }
        this.vaultEconomyHook.deposit(player, amount);
    }

    public boolean has(final Player player, final double amount) {
        return amount <= 0
                || !this.isEnabled()
                || this.vaultEconomyHook.isHooked() && this.vaultEconomyHook.has(player, amount);
    }

    public String format(final double amount) {
        if (!this.isEnabled()) {
            return "0";
        }
        return this.vaultEconomyHook.isHooked()
                ? this.vaultEconomyHook.format(amount)
                : FormatUtil.formatNumber(amount);
    }
}
