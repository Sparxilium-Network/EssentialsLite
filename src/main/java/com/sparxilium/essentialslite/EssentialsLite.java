package com.sparxilium.essentialslite;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.plugin.java.JavaPlugin;

public final class EssentialsLite extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Hello, world! EssentialsLite enabled.");

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(
                Commands.literal("hello")
                    .executes(ctx -> {
                        String name = ctx.getSource().getSender().getName();
                        ctx.getSource().getSender().sendMessage(
                            Component.text("Hello, " + name + "!", NamedTextColor.GREEN));
                        return Command.SINGLE_SUCCESS;
                    })
                    .build(),
                "Say hello"
            );
        });
    }

    @Override
    public void onDisable() {
        getLogger().info("Goodbye, world! EssentialsLite disabled.");
    }
}
