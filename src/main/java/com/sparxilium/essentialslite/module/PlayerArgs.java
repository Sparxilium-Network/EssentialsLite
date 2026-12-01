package com.sparxilium.essentialslite.module;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Shared helpers for commands that take an online player name. */
public final class PlayerArgs {

    private PlayerArgs() {
    }

    /** Suggests online player names that start with what has been typed. */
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

    /** Online player with exactly this name, or null after telling the sender. */
    public static Player find(CommandSender sender, String name) {
        Player player = Bukkit.getPlayerExact(name);
        if (player == null) {
            sender.sendMessage(Component.text("找不到在線玩家：" + name, NamedTextColor.RED));
        }
        return player;
    }

    /** The sender as a player, or null after telling a console sender to name a player. */
    public static Player self(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        sender.sendMessage(Component.text("主控台請指定玩家。", NamedTextColor.RED));
        return null;
    }
}
