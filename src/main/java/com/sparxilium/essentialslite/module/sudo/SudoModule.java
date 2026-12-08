package com.sparxilium.essentialslite.module.sudo;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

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
 * {@code /sudo <player|*> <command|c:message>} - makes a player run a command or chat.
 * The command runs with the target's own permissions.
 * <p>
 * {@code /sudo <玩家|*> <指令|c:訊息>}：讓玩家執行指令或發送聊天訊息。
 * 指令以目標玩家自己的權限執行。
 */
public final class SudoModule implements Module {

    /** Permission to use /sudo on one player. / 對單一玩家使用 /sudo 的權限。 */
    static final String PERMISSION = "essentialslite.sudo";
    /** Permission to use /sudo * on everyone. / 對所有玩家使用 /sudo * 的權限。 */
    static final String PERMISSION_ALL = "essentialslite.sudo.all";
    /** Players with this permission cannot be sudo'd. / 有此權限的玩家不能被 sudo。 */
    static final String PERMISSION_EXEMPT = "essentialslite.sudo.exempt";

    /** Literal that targets every player. / 代表所有玩家的 literal。 */
    private static final String ALL = "*";
    /** Prefix that turns the action into a chat message. / 讓動作變成聊天訊息的前綴。 */
    private static final String CHAT_PREFIX = "c:";

    /** Plugin instance, set in {@link #enable}. / 插件實例，在 {@link #enable} 時設定。 */
    private EssentialsLite plugin;

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public SudoModule() {
    }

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
                // "*" 不是 Brigadier 允許的未加引號字詞，所以獨立成一個 literal 分支。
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

    /**
     * Runs {@code /sudo <player> <action>}.
     * <p>
     * 執行 {@code /sudo <玩家> <動作>}。
     *
     * @param ctx the command context / 指令上下文
     * @return the Brigadier result / Brigadier 結果值
     */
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
            Messages.send(sender, "sudo.exempt", arg("player", player.getName()));
            return 0;
        }

        run(player, action);
        plugin.getLogger().info(sender.getName() + " sudo " + player.getName() + ": " + action.describe());
        Messages.send(sender, action.chat() ? "sudo.chat" : "sudo.command",
            arg("player", player.getName()), arg(action.chat() ? "message" : "command", action.text()));
        return Command.SINGLE_SUCCESS;
    }

    /**
     * Runs {@code /sudo * <action>}: every online player except the sender and exempt players.
     * <p>
     * 執行 {@code /sudo * <動作>}：所有線上玩家，但略過執行者自己與受保護的玩家。
     *
     * @param sender who ran the command / 執行指令的人
     * @param action what the players should do / 玩家要執行的動作
     * @return the Brigadier result / Brigadier 結果值
     */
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

        Messages.send(sender, action.chat() ? "sudo.all-chat" : "sudo.all-command",
            arg("count", targets.size()), arg(action.chat() ? "message" : "command", action.text()));
        if (exempt > 0) {
            Messages.send(sender, "sudo.all-skipped", arg("count", exempt));
        }
        return targets.isEmpty() ? 0 : Command.SINGLE_SUCCESS;
    }

    /**
     * Makes the player perform the action. Folia: the target's command or chat must run
     * on the target's own region thread.
     * <p>
     * 讓玩家執行動作。Folia：目標的指令或聊天必須在目標自己的 region 執行緒上執行。
     *
     * @param player the player who acts / 執行動作的玩家
     * @param action the command or chat message / 指令或聊天訊息
     */
    private void run(Player player, Action action) {
        player.getScheduler().run(plugin, task -> {
            if (action.chat()) {
                player.chat(action.text());
            } else {
                player.performCommand(action.text());
            }
        }, null);
    }

    /**
     * A parsed sudo action.
     * <p>
     * 解析後的 sudo 動作。
     *
     * @param chat true for a chat message, false for a command / true 為聊天訊息，false 為指令
     * @param text the message, or the command without the leading slash / 訊息內容，或不含開頭斜線的指令
     */
    private record Action(boolean chat, String text) {

        /**
         * Parses {@code c:message}, {@code /command} or {@code command}.
         * <p>
         * 解析 {@code c:訊息}、{@code /指令} 或 {@code 指令}。
         *
         * @param raw the text typed after the target / 目標後面輸入的文字
         * @return the action / 動作
         */
        static Action parse(String raw) {
            String trimmed = raw.strip();
            if (trimmed.regionMatches(true, 0, CHAT_PREFIX, 0, CHAT_PREFIX.length())) {
                return new Action(true, trimmed.substring(CHAT_PREFIX.length()).strip());
            }
            String command = trimmed.startsWith("/") ? trimmed.substring(1).strip() : trimmed;
            return new Action(false, command);
        }

        /**
         * English description for the server log.
         * <p>
         * 寫進伺服器 log 的英文描述。
         *
         * @return the description / 描述
         */
        String describe() {
            return chat ? "chat: " + text : "/" + text;
        }
    }
}
