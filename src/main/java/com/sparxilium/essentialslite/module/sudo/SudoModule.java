package com.sparxilium.essentialslite.module.sudo;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.module.Module;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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
                    .suggests((ctx, builder) -> {
                        String remaining = builder.getRemainingLowerCase();
                        for (Player player : Bukkit.getOnlinePlayers()) {
                            if (player.getName().toLowerCase(Locale.ROOT).startsWith(remaining)) {
                                builder.suggest(player.getName());
                            }
                        }
                        return builder.buildFuture();
                    })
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
            sender.sendMessage(Component.text("請輸入要執行的指令或訊息。", NamedTextColor.RED));
            return 0;
        }

        Player player = Bukkit.getPlayerExact(target);
        if (player == null) {
            sender.sendMessage(Component.text("找不到在線玩家：" + target, NamedTextColor.RED));
            return 0;
        }
        if (player.hasPermission(PERMISSION_EXEMPT)) {
            sender.sendMessage(Component.text(player.getName() + " 受到保護，不能被 sudo。", NamedTextColor.RED));
            return 0;
        }

        run(player, action);
        plugin.getLogger().info(sender.getName() + " sudo " + player.getName() + ": " + action.describe());
        sender.sendMessage(Component.text("已讓 " + player.getName() + " " + action.describe(), NamedTextColor.GREEN));
        return Command.SINGLE_SUCCESS;
    }

    private int executeAll(CommandSender sender, Action action) {
        if (action.text().isEmpty()) {
            sender.sendMessage(Component.text("請輸入要執行的指令或訊息。", NamedTextColor.RED));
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

        String skipped = exempt > 0 ? "（略過 " + exempt + " 位受保護的玩家）" : "";
        sender.sendMessage(Component.text(
            "已讓 " + targets.size() + " 位玩家 " + action.describe() + skipped, NamedTextColor.GREEN));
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

        String describe() {
            return chat ? "說：" + text : "執行：/" + text;
        }
    }
}
