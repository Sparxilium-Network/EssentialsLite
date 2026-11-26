package com.sparxilium.essentialslite.module.hello;

import com.mojang.brigadier.Command;
import com.sparxilium.essentialslite.module.Module;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

/** Sample module: /hello replies with a greeting. */
public final class HelloModule implements Module {

    static final String PERMISSION = "essentialslite.hello";

    @Override
    public String id() {
        return "hello";
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal("hello")
                .requires(src -> src.getSender().hasPermission(PERMISSION))
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    sender.sendMessage(Component.text("Hello, " + sender.getName() + "!", NamedTextColor.GREEN));
                    return Command.SINGLE_SUCCESS;
                })
                .build(),
            "Say hello");
    }
}
