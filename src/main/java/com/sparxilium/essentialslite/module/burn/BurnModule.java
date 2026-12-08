package com.sparxilium.essentialslite.module.burn;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.i18n.Messages;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * {@code /burn <player> <seconds>} - sets a player on fire.
 * <p>
 * {@code /burn <玩家> <秒數>}：讓玩家著火。
 */
public final class BurnModule implements Module {

    /** Permission to use /burn. / 使用 /burn 的權限。 */
    static final String PERMISSION = "essentialslite.burn";
    /** Longest burn allowed (one hour). / 允許的最長燃燒時間（一小時）。 */
    private static final int MAX_SECONDS = 3600;

    /** Plugin instance, set in {@link #enable}. / 插件實例，在 {@link #enable} 時設定。 */
    private EssentialsLite plugin;

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public BurnModule() {
    }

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

    /**
     * Runs {@code /burn <player> <seconds>}.
     * <p>
     * 執行 {@code /burn <玩家> <秒數>}。
     *
     * @param ctx the command context / 指令上下文
     * @return the Brigadier result / Brigadier 結果值
     */
    private int execute(CommandContext<CommandSourceStack> ctx) {
        CommandSender sender = ctx.getSource().getSender();
        Player target = PlayerArgs.find(sender, StringArgumentType.getString(ctx, "player"));
        if (target == null) {
            return 0;
        }
        int seconds = IntegerArgumentType.getInteger(ctx, "seconds");

        // Folia: change the target on its own region thread.
        // Folia：在目標自己的 region 執行緒上修改目標。
        target.getScheduler().run(plugin, task -> {
            target.setFireTicks(seconds * 20);
            Messages.send(sender, "burn.done", arg("player", target.getName()), arg("seconds", seconds));
        }, () -> Messages.send(sender, "player-offline", arg("player", target.getName())));
        return Command.SINGLE_SUCCESS;
    }
}
