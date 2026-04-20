package org.heartix.skyblockaddon.integration.vault;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public final class VaultEconomyHook {

    private static final String VAULT_PLUGIN_NAME = "Vault";
    private static final String ECONOMY_CLASS_NAME = "net.milkbowl.vault.economy.Economy";

    private Object economy;

    public void hook() {
        this.economy = null;
        if (Bukkit.getPluginManager().getPlugin(VAULT_PLUGIN_NAME) == null) {
            return;
        }
        try {
            final Class<?> economyClass = Class.forName(ECONOMY_CLASS_NAME);
            final RegisteredServiceProvider<?> registration = Bukkit.getServicesManager().getRegistration(economyClass);
            this.economy = registration == null ? null : registration.getProvider();
        } catch (final ReflectiveOperationException ignored) {
            this.economy = null;
        }
    }

    public boolean isHooked() {
        return this.economy != null;
    }

    public boolean has(final Player player, final double amount) {
        if (!this.isHooked()) {
            return false;
        }
        final Object result = this.invokeEconomy("has", new Class<?>[]{OfflinePlayer.class, double.class}, player, amount);
        return result instanceof Boolean value && value;
    }

    public boolean withdraw(final Player player, final double amount) {
        if (!this.isHooked()) {
            return false;
        }
        final Object response = this.invokeEconomy(
                "withdrawPlayer",
                new Class<?>[]{OfflinePlayer.class, double.class},
                player,
                amount
        );
        return this.isTransactionSuccessful(response);
    }

    public boolean deposit(final Player player, final double amount) {
        if (!this.isHooked()) {
            return false;
        }
        final Object response = this.invokeEconomy(
                "depositPlayer",
                new Class<?>[]{OfflinePlayer.class, double.class},
                player,
                amount
        );
        return this.isTransactionSuccessful(response);
    }

    public String format(final double amount) {
        if (!this.isHooked()) {
            return Double.toString(amount);
        }
        final Object result = this.invokeEconomy("format", new Class<?>[]{double.class}, amount);
        return result instanceof String formatted ? formatted : Double.toString(amount);
    }

    private Object invokeEconomy(final String methodName, final Class<?>[] parameterTypes, final Object... arguments) {
        try {
            return this.economy.getClass().getMethod(methodName, parameterTypes).invoke(this.economy, arguments);
        } catch (final ReflectiveOperationException exception) {
            return null;
        }
    }

    private boolean isTransactionSuccessful(final Object response) {
        if (response == null) {
            return false;
        }
        try {
            final Object result = response.getClass().getMethod("transactionSuccess").invoke(response);
            return result instanceof Boolean value && value;
        } catch (final ReflectiveOperationException exception) {
            return false;
        }
    }
}
