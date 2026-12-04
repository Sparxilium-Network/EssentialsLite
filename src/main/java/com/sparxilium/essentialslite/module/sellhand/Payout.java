package com.sparxilium.essentialslite.module.sellhand;

import java.math.BigDecimal;
import java.util.UUID;

/** Pays players for sold items. Keeps economy API classes out of SellHandModule. */
interface Payout {

    /** True if an economy provider is currently registered. */
    boolean available();

    /** Deposit money. May be called off the main/region thread. */
    Result deposit(UUID player, BigDecimal amount);

    String format(BigDecimal amount);

    /**
     * Outcome of a deposit. On failure either {@code errorKey} (a message key of ours) or
     * {@code error} (text from the economy plugin) is set.
     */
    record Result(boolean success, String errorKey, String error) {

        static Result ok() {
            return new Result(true, null, null);
        }

        /** Failure described by one of our message keys. */
        static Result failKey(String key) {
            return new Result(false, key, null);
        }

        /** Failure described by the economy plugin; falls back to a generic message. */
        static Result fail(String error) {
            return error == null || error.isBlank() ? failKey("sell.error-unknown") : new Result(false, null, error);
        }
    }
}
