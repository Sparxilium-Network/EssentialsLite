package com.sparxilium.essentialslite.module.feed;

import com.sparxilium.essentialslite.module.PlayerActionModule;
import org.bukkit.entity.Player;

/**
 * {@code /feed [player]} - fills hunger and saturation.
 * <p>
 * {@code /feed [玩家]}：補滿飽食度與飽和度。
 */
public final class FeedModule extends PlayerActionModule {

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public FeedModule() {
    }

    @Override
    protected String command() {
        return "feed";
    }

    @Override
    protected String description() {
        return "Fill hunger";
    }

    @Override
    protected void apply(Player target) {
        target.setFoodLevel(20);
        target.setSaturation(10f);
        target.setExhaustion(0f);
    }
}
