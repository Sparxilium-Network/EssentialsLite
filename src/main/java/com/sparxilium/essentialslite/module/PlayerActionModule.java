package com.sparxilium.essentialslite.module;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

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
 * <p>
 * {@code /<指令> [玩家]} 類模組的基底：不帶參數時作用在執行者自己；帶玩家名稱時作用在該玩家，
 * 並需要 {@code essentialslite.<指令>.others} 權限。訊息使用 {@code <指令>.self}（給目標）、
 * {@code <指令>.done}（對別人使用時給執行者）與 {@code <指令>.dead} 三個 key。
 */
public abstract class PlayerActionModule implements Module {

    /** Plugin instance, set in {@link #enable}. / 插件實例，在 {@link #enable} 時設定。 */
    private EssentialsLite plugin;

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    protected PlayerActionModule() {
    }

    /**
     * Command name; also the module id and the permission suffix.
     * <p>
     * 指令名稱，同時也是模組 id 與權限後綴。
     *
     * @return the command name / 指令名稱
     */
    protected abstract String command();

    /**
     * Short English description shown in command help.
     * <p>
     * 指令說明中顯示的簡短英文描述。
     *
     * @return the description / 指令描述
     */
    protected abstract String description();

    /**
     * Applies the effect. Runs on the target's own region thread.
     * <p>
     * 套用效果；在目標玩家自己的 region 執行緒上執行。
     *
     * @param target the player to act on / 要作用的玩家
     */
    protected abstract void apply(Player target);

    @Override
    public final String id() {
        return command();
    }

    @Override
    public void enable(EssentialsLite plugin) {
        this.plugin = plugin;
    }

    /**
     * Permission to use the command on yourself.
     * <p>
     * 對自己使用指令所需的權限。
     *
     * @return {@code essentialslite.<command>}
     */
    protected final String permission() {
        return "essentialslite." + command();
    }

    /**
     * Permission to use the command on other players.
     * <p>
     * 對其他玩家使用指令所需的權限。
     *
     * @return {@code essentialslite.<command>.others}
     */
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
                // Acting on someone else needs the .others permission.
                // 對別人使用需要 .others 權限。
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

    /**
     * Schedules the effect on the target's thread and sends the result messages.
     * <p>
     * 排程在目標的執行緒上套用效果，並送出結果訊息。
     *
     * @param sender who ran the command / 執行指令的人
     * @param target the player to act on / 要作用的玩家
     * @return the Brigadier result / Brigadier 結果值
     */
    private int run(CommandSender sender, Player target) {
        // Folia: the target's state may only be touched on its own region thread.
        // Folia：目標的狀態只能在它自己的 region 執行緒上修改。
        target.getScheduler().run(plugin, task -> {
            if (target.isDead()) {
                Messages.send(sender, command() + ".dead", arg("player", target.getName()));
                return;
            }
            apply(target);
            Messages.send(target, command() + ".self");
            if (!sender.equals(target)) {
                Messages.send(sender, command() + ".done", arg("player", target.getName()));
            }
            // Retired callback: the target left before the task ran.
            // 退役回呼：任務執行前目標已離線。
        }, () -> Messages.send(sender, "player-offline", arg("player", target.getName())));
        return Command.SINGLE_SUCCESS;
    }
}
