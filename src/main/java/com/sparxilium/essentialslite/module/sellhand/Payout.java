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

    record Result(boolean success, String error) {

        static Result ok() {
            return new Result(true, "");
        }

        static Result fail(String error) {
            return new Result(false, error == null || error.isBlank() ? "未知錯誤" : error);
        }
    }
}
