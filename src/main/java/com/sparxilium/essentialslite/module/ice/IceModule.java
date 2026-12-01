package com.sparxilium.essentialslite.module.ice;

import com.sparxilium.essentialslite.module.PlayerActionModule;
import org.bukkit.entity.Player;

/** /ice [player] - freeze a player as if stuck in powder snow (wears off on its own). */
public final class IceModule extends PlayerActionModule {

    @Override
    protected String command() {
        return "ice";
    }

    @Override
    protected String description() {
        return "Freeze a player";
    }

    @Override
    protected String verb() {
        return "冰凍";
    }

    @Override
    protected String targetMessage() {
        return "你被冰凍了！";
    }

    @Override
    protected void apply(Player target) {
        target.setFreezeTicks(target.getMaxFreezeTicks());
    }
}
