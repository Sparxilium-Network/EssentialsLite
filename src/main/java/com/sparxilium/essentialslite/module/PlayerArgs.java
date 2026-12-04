package com.sparxilium.essentialslite.module;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.sparxilium.essentialslite.i18n.Messages;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Locale;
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
            Messages.send(sender, "player-not-found", name);
        }
        return player;
    }

    /** The sender as a player, or null after telling a console sender to name a player. */
    public static Player self(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        Messages.send(sender, "console-needs-player");
        return null;
    }
}
