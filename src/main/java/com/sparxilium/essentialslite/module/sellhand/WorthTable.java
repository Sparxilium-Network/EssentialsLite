package com.sparxilium.essentialslite.module.sellhand;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;

/** Unit prices loaded from worth.yml. Items not listed cannot be sold. */
final class WorthTable {

    private final Map<Material, BigDecimal> prices;

    private WorthTable(Map<Material, BigDecimal> prices) {
        this.prices = prices;
    }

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

    /** Unit price, or null if the item cannot be sold. */
    BigDecimal price(Material material) {
        return prices.get(material);
    }

    int size() {
        return prices.size();
    }
}
