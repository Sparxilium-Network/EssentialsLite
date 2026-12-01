package com.sparxilium.essentialslite.module;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sparxilium.essentialslite.EssentialsLite;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Base for {@code /<command> [player]} modules: no argument acts on the sender,
 * a player name acts on that player and needs {@code essentialslite.<command>.others}.
 */
public abstract class PlayerActionModule implements Module {

    private EssentialsLite plugin;

    /** Command name; also the module id and the permission suffix. */
    protected abstract String command();

    protected abstract String description();

    /** Verb used in messages, e.g. "治療". */
    protected abstract String verb();

    /** Message the affected player receives. */
    protected abstract String targetMessage();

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
                sender.sendMessage(Component.text(target.getName() + " 已死亡，無法" + verb() + "。", NamedTextColor.RED));
                return;
            }
            apply(target);
            target.sendMessage(Component.text(targetMessage(), NamedTextColor.GREEN));
            if (!sender.equals(target)) {
                sender.sendMessage(Component.text("已" + verb() + " " + target.getName() + "。", NamedTextColor.GREEN));
            }
        }, () -> sender.sendMessage(Component.text(target.getName() + " 已離線。", NamedTextColor.RED)));
        return Command.SINGLE_SUCCESS;
    }
}
