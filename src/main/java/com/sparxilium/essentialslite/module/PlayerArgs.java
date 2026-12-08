package com.sparxilium.essentialslite.module;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.sparxilium.essentialslite.i18n.Messages;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Shared helpers for commands that take an online player name.
 * <p>
 * 需要線上玩家名稱參數的指令共用的工具。
 */
public final class PlayerArgs {

    /**
     * Static members only.
     * <p>
     * 只有靜態成員，不可建立實例。
     */
    private PlayerArgs() {
    }

    /**
     * Suggests online player names that start with what has been typed.
     * <p>
     * 補全以已輸入文字開頭的線上玩家名稱。
     *
     * @return the suggestion provider / 補全提供者
     */
    public static SuggestionProvider<CommandSourceStack> onlinePlayers() {
        return (ctx, builder) -> {
            String remaining = builder.getRemainingLowerCase();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase(Locale.ROOT).startsWith(remaining)) {
                    builder.suggest(player.getName());
                }
            }
            return builder.buildFuture();
        };
    }

    /**
     * Finds the online player with exactly this name, telling the sender when there is none.
     * <p>
     * 找名稱完全相同的線上玩家；找不到時通知執行者。
     *
     * @param sender who receives the "not found" message / 找不到時收到訊息的執行者
     * @param name the player name / 玩家名稱
     * @return the player, or {@code null} if not online / 玩家；不在線時為 {@code null}
     */
    public static Player find(CommandSender sender, String name) {
        Player player = Bukkit.getPlayerExact(name);
        if (player == null) {
            Messages.send(sender, "player-not-found", arg("player", name));
        }
        return player;
    }

    /**
     * Returns the sender as a player, or tells a console sender to name a player.
     * <p>
     * 把執行者當成玩家回傳；執行者是主控台時提示要指定玩家。
     *
     * @param sender the command sender / 指令執行者
     * @return the player, or {@code null} for the console / 玩家；主控台時為 {@code null}
     */
    public static Player self(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        Messages.send(sender, "console-needs-player");
        return null;
    }
}
