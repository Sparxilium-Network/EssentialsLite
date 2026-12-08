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
 * <p>
 * 透過 VaultUnlocked 的新版經濟 API 付款。確認 Vault 插件已安裝後才能載入這個類別。
 */
final class VaultPayout implements Payout {

    /** Our plugin name, passed to the economy API. / 本插件名稱，傳給經濟 API。 */
    private final String pluginName;
    /** Logger for economy errors. / 記錄經濟錯誤用的 logger。 */
    private final Logger logger;

    /**
     * Creates the payout.
     * <p>
     * 建立付款處理器。
     *
     * @param pluginName our plugin name, passed to the economy API / 本插件名稱，傳給經濟 API
     * @param logger logger for economy errors / 記錄經濟錯誤用的 logger
     */
    VaultPayout(String pluginName, Logger logger) {
        this.pluginName = pluginName;
        this.logger = logger;
    }

    /**
     * Looked up on every call so a provider that registers late is still found.
     * <p>
     * 每次呼叫都重新查詢，這樣較晚註冊的經濟系統也找得到。
     *
     * @return the economy, or null if none is registered / 經濟系統；沒有註冊時為 null
     */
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
            // A broken economy plugin must not lose the player's items: report a failure so they are refunded.
            // 經濟插件出錯時不能讓玩家損失物品：回報失敗，讓物品退回。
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
