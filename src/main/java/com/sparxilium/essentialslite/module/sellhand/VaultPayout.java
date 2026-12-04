package com.sparxilium.essentialslite.module.sellhand;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;

/**
 * Payout through the VaultUnlocked modern economy API.
 * Only load this class after checking that the Vault plugin is installed.
 */
final class VaultPayout implements Payout {

    private final String pluginName;
    private final Logger logger;

    VaultPayout(String pluginName, Logger logger) {
        this.pluginName = pluginName;
        this.logger = logger;
    }

    /** Looked up on every call so a provider that registers late is still found. */
    private Economy economy() {
        RegisteredServiceProvider<Economy> registration =
            Bukkit.getServicesManager().getRegistration(Economy.class);
        return registration == null ? null : registration.getProvider();
    }

    @Override
    public boolean available() {
        return economy() != null;
    }

    @Override
    public Result deposit(UUID player, BigDecimal amount) {
        Economy economy = economy();
        if (economy == null) {
            return Result.failKey("sell.error-no-economy");
        }
        try {
            EconomyResponse response = economy.deposit(pluginName, player, amount);
            return response.transactionSuccess() ? Result.ok() : Result.fail(response.errorMessage);
        } catch (RuntimeException e) {
            logger.log(Level.SEVERE, "Economy deposit failed for " + player, e);
            return Result.failKey("sell.error-economy");
        }
    }

    @Override
    public String format(BigDecimal amount) {
        Economy economy = economy();
        if (economy == null) {
            return amount.toPlainString();
        }
        try {
            return economy.format(pluginName, amount);
        } catch (RuntimeException e) {
            return amount.toPlainString();
        }
    }
}
