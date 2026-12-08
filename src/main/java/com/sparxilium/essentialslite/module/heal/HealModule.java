package com.sparxilium.essentialslite.module.heal;

import com.sparxilium.essentialslite.module.PlayerActionModule;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectTypeCategory;

/**
 * {@code /heal [player]} - full health and hunger, puts out fire, removes harmful effects.
 * Beneficial effects are kept.
 * <p>
 * {@code /heal [玩家]}：補滿血量與飽食度、滅火、移除負面效果；正面效果會保留。
 */
public final class HealModule extends PlayerActionModule {

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public HealModule() {
    }

    @Override
    protected String command() {
        return "heal";
    }

    @Override
    protected String description() {
        return "Restore health and hunger";
    }

    @Override
    protected void apply(Player target) {
        // Respect raised or lowered max health; 20 is the vanilla default.
        // 依玩家實際的最大血量補滿；20 是原版預設值。
        AttributeInstance maxHealth = target.getAttribute(Attribute.MAX_HEALTH);
        target.setHealth(maxHealth != null ? maxHealth.getValue() : 20.0);
        target.setFoodLevel(20);
        target.setSaturation(10f);
        target.setExhaustion(0f);
        target.setFireTicks(0);
        target.setFreezeTicks(0);
        for (PotionEffect effect : target.getActivePotionEffects()) {
            if (effect.getType().getCategory() == PotionEffectTypeCategory.HARMFUL) {
                target.removePotionEffect(effect.getType());
            }
        }
    }
}
