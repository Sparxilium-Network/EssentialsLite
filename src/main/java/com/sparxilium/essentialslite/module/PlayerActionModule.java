package com.sparxilium.essentialslite.module;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.i18n.Messages;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Base for {@code /<command> [player]} modules: no argument acts on the sender,
 * a player name acts on that player and needs {@code essentialslite.<command>.others}.
 * Messages use the keys {@code <command>.self} (to the target), {@code <command>.done}
 * (to the sender when acting on someone else) and {@code <command>.dead}.
 */
public abstract class PlayerActionModule implements Module {

    private EssentialsLite plugin;

    /** Command name; also the module id and the permission suffix. */
    protected abstract String command();

    protected abstract String description();

    /** Applies the effect. Runs on the target's own region thread. */
    protected abstract void apply(Player target);

    @Override
    public final String id() {
        return command();
    }

    @Override
    public void enable(EssentialsLite plugin) {
        this.plugin = plugin;
    }

    protected final String permission() {
        return "essentialslite." + command();
    }

    protected final String permissionOthers() {
        return permission() + ".others";
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal(command())
                .requires(src -> src.getSender().hasPermission(permission()))
                .executes(ctx -> {
                    CommandSender sender = ctx.getSource().getSender();
                    Player self = PlayerArgs.self(sender);
                    return self == null ? 0 : run(sender, self);
                })
                .then(Commands.argument("player", StringArgumentType.word())
                    .requires(src -> src.getSender().hasPermission(permissionOthers()))
                    .suggests(PlayerArgs.onlinePlayers())
                    .executes(ctx -> {
                        CommandSender sender = ctx.getSource().getSender();
                        Player target = PlayerArgs.find(sender, StringArgumentType.getString(ctx, "player"));
                        return target == null ? 0 : run(sender, target);
                    }))
                .build(),
            description());
    }

    private int run(CommandSender sender, Player target) {
        // Folia: the target's state may only be touched on its own region thread.
        target.getScheduler().run(plugin, task -> {
            if (target.isDead()) {
                Messages.send(sender, command() + ".dead", target.getName());
                return;
            }
            apply(target);
            Messages.send(target, command() + ".self");
            if (!sender.equals(target)) {
                Messages.send(sender, command() + ".done", target.getName());
            }
        }, () -> Messages.send(sender, "player-offline", target.getName()));
        return Command.SINGLE_SUCCESS;
    }
}
