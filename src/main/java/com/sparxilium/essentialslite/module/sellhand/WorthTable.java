package com.sparxilium.essentialslite.module.sellhand;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * Unit prices loaded from worth.yml. Items not listed cannot be sold.
 * <p>
 * 從 worth.yml 讀取的單價。沒有列出的物品不能出售。
 */
final class WorthTable {

    /** Unit price of each sellable item. / 每種可出售物品的單價。 */
    private final Map<Material, BigDecimal> prices;

    /**
     * Use {@link #load} instead.
     * <p>
     * 請改用 {@link #load}。
     *
     * @param prices the prices / 價格表
     */
    private WorthTable(Map<Material, BigDecimal> prices) {
        this.prices = prices;
    }

    /**
     * Reads prices, skipping (with a warning) unknown items and prices that are not positive numbers.
     * <p>
     * 讀取價格；未知物品、不是數字或不大於 0 的價格會略過並發出警告。
     *
     * @param yaml the loaded worth.yml / 已載入的 worth.yml
     * @param logger logger for warnings / 記錄警告用的 logger
     * @return the price table / 價格表
     */
    static WorthTable load(YamlConfiguration yaml, Logger logger) {
        Map<Material, BigDecimal> prices = new EnumMap<>(Material.class);
        for (String key : yaml.getKeys(false)) {
            Material material = Material.matchMaterial(key);
            if (material == null || !material.isItem() || material.isAir()) {
                logger.warning("worth.yml: unknown item '" + key + "', skipped");
                continue;
            }
            BigDecimal price;
            try {
                // Via String so that 0.1 stays exactly 0.1 (no double rounding).
                // 經過字串轉換，讓 0.1 精確保持 0.1（避免 double 誤差）。
                price = new BigDecimal(String.valueOf(yaml.get(key)));
            } catch (NumberFormatException e) {
                logger.warning("worth.yml: price of '" + key + "' is not a number, skipped");
                continue;
            }
            if (price.signum() <= 0) {
                logger.warning("worth.yml: price of '" + key + "' must be greater than 0, skipped");
                continue;
            }
            prices.put(material, price);
        }
        return new WorthTable(prices);
    }

    /**
     * Unit price of an item.
     * <p>
     * 物品的單價。
     *
     * @param material the item type / 物品種類
     * @return the price, or null if the item cannot be sold / 單價；不能出售時為 null
     */
    BigDecimal price(Material material) {
        return prices.get(material);
    }

    /**
     * Number of sellable items.
     * <p>
     * 可出售的物品種類數。
     *
     * @return the count / 數量
     */
    int size() {
        return prices.size();
    }
}
