package com.sparxilium.essentialslite.module.sudo;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.i18n.Messages;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /sudo &lt;player|*&gt; &lt;command|c:message&gt; - make a player run a command or chat.
 * The command runs with the target's own permissions.
 */
public final class SudoModule implements Module {

    static final String PERMISSION = "essentialslite.sudo";
    static final String PERMISSION_ALL = "essentialslite.sudo.all";
    static final String PERMISSION_EXEMPT = "essentialslite.sudo.exempt";

    private static final String ALL = "*";
    private static final String CHAT_PREFIX = "c:";

    private EssentialsLite plugin;

    @Override
    public String id() {
        return "sudo";
    }

    @Override
    public void enable(EssentialsLite plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal("sudo")
                .requires(src -> src.getSender().hasPermission(PERMISSION))
                // "*" is not a valid unquoted Brigadier word, so it gets its own literal branch.
                .then(Commands.literal(ALL)
                    .requires(src -> src.getSender().hasPermission(PERMISSION_ALL))
                    .then(Commands.argument("action", StringArgumentType.greedyString())
                        .executes(ctx -> executeAll(ctx.getSource().getSender(),
                            Action.parse(StringArgumentType.getString(ctx, "action"))))))
                .then(Commands.argument("target", StringArgumentType.word())
                    .suggests(PlayerArgs.onlinePlayers())
                    .then(Commands.argument("action", StringArgumentType.greedyString())
                        .executes(this::execute)))
                .build(),
            "Make a player run a command or chat (c:<message>)");
    }

    private int execute(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        String target = StringArgumentType.getString(ctx, "target");
        Action action = Action.parse(StringArgumentType.getString(ctx, "action"));

        if (action.text().isEmpty()) {
            Messages.send(sender, "sudo.empty");
            return 0;
        }

        Player player = PlayerArgs.find(sender, target);
        if (player == null) {
            return 0;
        }
        if (player.hasPermission(PERMISSION_EXEMPT)) {
            Messages.send(sender, "sudo.exempt", player.getName());
            return 0;
        }

        run(player, action);
        plugin.getLogger().info(sender.getName() + " sudo " + player.getName() + ": " + action.describe());
        Messages.send(sender, action.chat() ? "sudo.chat" : "sudo.command", player.getName(), action.text());
        return Command.SINGLE_SUCCESS;
    }

    private int executeAll(CommandSender sender, Action action) {
        if (action.text().isEmpty()) {
            Messages.send(sender, "sudo.empty");
            return 0;
        }

        List<Player> targets = new ArrayList<>();
        int exempt = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.equals(sender)) {
                continue;
            }
            if (player.hasPermission(PERMISSION_EXEMPT)) {
                exempt++;
                continue;
            }
            targets.add(player);
        }

        targets.forEach(player -> run(player, action));
        plugin.getLogger().info(sender.getName() + " sudo * (" + targets.size() + " players): " + action.describe());

        Messages.send(sender, action.chat() ? "sudo.all-chat" : "sudo.all-command", targets.size(), action.text());
        if (exempt > 0) {
            Messages.send(sender, "sudo.all-skipped", exempt);
        }
        return targets.isEmpty() ? 0 : Command.SINGLE_SUCCESS;
    }

    /** Folia: the target's command/chat must run on the target's own region thread. */
    private void run(Player player, Action action) {
        player.getScheduler().run(plugin, task -> {
            if (action.chat()) {
                player.chat(action.text());
            } else {
                player.performCommand(action.text());
            }
        }, null);
    }

    private record Action(boolean chat, String text) {

        static Action parse(String raw) {
            String trimmed = raw.strip();
            if (trimmed.regionMatches(true, 0, CHAT_PREFIX, 0, CHAT_PREFIX.length())) {
                return new Action(true, trimmed.substring(CHAT_PREFIX.length()).strip());
            }
            String command = trimmed.startsWith("/") ? trimmed.substring(1).strip() : trimmed;
            return new Action(false, command);
        }

        /** For the server log. */
        String describe() {
            return chat ? "chat: " + text : "/" + text;
        }
    }
}
