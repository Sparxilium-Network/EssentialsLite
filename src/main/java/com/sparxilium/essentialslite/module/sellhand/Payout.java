package com.sparxilium.essentialslite.module.sellhand;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Pays players for sold items. Keeps economy API classes out of SellHandModule.
 * <p>
 * 支付賣出物品的款項。讓 SellHandModule 不直接依賴經濟 API 的類別。
 */
interface Payout {

    /**
     * Whether an economy provider is currently registered.
     * <p>
     * 目前是否有已註冊的經濟系統。
     *
     * @return true if money can be paid / 可以付款時為 true
     */
    boolean available();

    /**
     * Deposits money. May be called off the main/region thread.
     * <p>
     * 存入金額；可以在主執行緒／region 執行緒以外呼叫。
     *
     * @param player the player to pay / 收款的玩家
     * @param amount the amount to deposit / 存入金額
     * @return the outcome / 結果
     */
    Result deposit(UUID player, BigDecimal amount);

    /**
     * Formats an amount the way the economy plugin shows money.
     * <p>
     * 依經濟插件的顯示方式格式化金額。
     *
     * @param amount the amount / 金額
     * @return the formatted amount, e.g. {@code $100.00} / 格式化後的金額，例如 {@code $100.00}
     */
    String format(BigDecimal amount);

    /**
     * Outcome of a deposit. On failure either {@code errorKey} (a message key of ours) or
     * {@code error} (text from the economy plugin) is set.
     * <p>
     * 存款結果。失敗時會設定 {@code errorKey}（本插件的訊息 key）或 {@code error}（經濟插件回傳的文字）其中之一。
     *
     * @param success whether the deposit succeeded / 是否成功
     * @param errorKey our message key describing the failure, or null / 描述失敗的訊息 key，或 null
     * @param error the economy plugin's error text, or null / 經濟插件的錯誤文字，或 null
     */
    record Result(boolean success, String errorKey, String error) {

        /**
         * A successful deposit.
         * <p>
         * 成功的存款結果。
         *
         * @return the result / 結果
         */
        static Result ok() {
            return new Result(true, null, null);
        }

        /**
         * Failure described by one of our message keys.
         * <p>
         * 以本插件的訊息 key 描述的失敗。
         *
         * @param key the message key / 訊息 key
         * @return the result / 結果
         */
        static Result failKey(String key) {
            return new Result(false, key, null);
        }

        /**
         * Failure described by the economy plugin; falls back to a generic message.
         * <p>
         * 以經濟插件的文字描述的失敗；沒有文字時改用通用訊息。
         *
         * @param error the economy plugin's error text / 經濟插件的錯誤文字
         * @return the result / 結果
         */
        static Result fail(String error) {
            return error == null || error.isBlank() ? failKey("sell.error-unknown") : new Result(false, null, error);
        }
    }
}
