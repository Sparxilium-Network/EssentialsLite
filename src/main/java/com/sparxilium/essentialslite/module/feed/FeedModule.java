package com.sparxilium.essentialslite.module.feed;

import com.sparxilium.essentialslite.module.PlayerActionModule;
import org.bukkit.entity.Player;

/** /feed [player] - fill hunger and saturation. */
public final class FeedModule extends PlayerActionModule {

    @Override
    protected String command() {
        return "feed";
    }

    @Override
    protected String description() {
        return "Fill hunger";
    }

    @Override
    protected String verb() {
        return "餵飽";
    }

    @Override
    protected String targetMessage() {
        return "你已被餵飽。";
    }

    @Override
    protected void apply(Player target) {
        target.setFoodLevel(20);
        target.setSaturation(10f);
        target.setExhaustion(0f);
    }
}
