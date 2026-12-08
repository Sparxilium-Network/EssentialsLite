package com.sparxilium.essentialslite.module.ice;

import com.sparxilium.essentialslite.module.PlayerActionModule;
import org.bukkit.entity.Player;

/**
 * {@code /ice [player]} - freezes a player as if stuck in powder snow (wears off on its own).
 * <p>
 * {@code /ice [玩家]}：讓玩家像卡在細雪中一樣被凍結（之後會自然消退）。
 */
public final class IceModule extends PlayerActionModule {

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public IceModule() {
    }

    @Override
    protected String command() {
        return "ice";
    }

    @Override
    protected String description() {
        return "Freeze a player";
    }

    @Override
    protected void apply(Player target) {
        target.setFreezeTicks(target.getMaxFreezeTicks());
    }
}
