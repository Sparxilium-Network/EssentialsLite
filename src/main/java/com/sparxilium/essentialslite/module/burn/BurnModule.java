package com.sparxilium.essentialslite.module.burn;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /burn &lt;player&gt; &lt;seconds&gt; - set a player on fire. */
public final class BurnModule implements Module {

    static final String PERMISSION = "essentialslite.burn";
    private static final int MAX_SECONDS = 3600;

    private EssentialsLite plugin;

    @Override
    public String id() {
        return "burn";
    }

    @Override
    public void enable(EssentialsLite plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal("burn")
                .requires(src -> src.getSender().hasPermission(PERMISSION))
                .then(Commands.argument("player", StringArgumentType.word())
                    .suggests(PlayerArgs.onlinePlayers())
                    .then(Commands.argument("seconds", IntegerArgumentType.integer(1, MAX_SECONDS))
                        .executes(this::execute)))
                .build(),
            "Set a player on fire");
    }

    private int execute(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        Player target = PlayerArgs.find(sender, StringArgumentType.getString(ctx, "player"));
        if (target == null) {
            return 0;
        }
        int seconds = IntegerArgumentType.getInteger(ctx, "seconds");

        target.getScheduler().run(plugin, task -> {
            target.setFireTicks(seconds * 20);
            sender.sendMessage(Component.text(
                "已讓 " + target.getName() + " 燃燒 " + seconds + " 秒。", NamedTextColor.GREEN));
        }, () -> sender.sendMessage(Component.text(target.getName() + " 已離線。", NamedTextColor.RED)));
        return Command.SINGLE_SUCCESS;
    }
}
