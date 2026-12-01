package com.sparxilium.essentialslite.module.heal;

import com.sparxilium.essentialslite.module.PlayerActionModule;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectTypeCategory;

/** /heal [player] - full health and hunger, put out fire, remove harmful effects. */
public final class HealModule extends PlayerActionModule {

    @Override
    protected String command() {
        return "heal";
    }

    @Override
    protected String description() {
        return "Restore health and hunger";
    }

    @Override
    protected String verb() {
        return "治療";
    }

    @Override
    protected String targetMessage() {
        return "你已被治療。";
    }

    @Override
    protected void apply(Player target) {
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
