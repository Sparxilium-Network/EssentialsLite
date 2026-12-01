package com.sparxilium.essentialslite.module.lightning;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /lightning - strike the block you are looking at.
 * /lightning &lt;player&gt; - strike a player (needs essentialslite.lightning.others).
 */
public final class LightningModule implements Module {

    static final String PERMISSION = "essentialslite.lightning";
    static final String PERMISSION_OTHERS = "essentialslite.lightning.others";
    private static final int MAX_DISTANCE = 100;

    private EssentialsLite plugin;

    @Override
    public String id() {
        return "lightning";
    }

    @Override
    public void enable(EssentialsLite plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal("lightning")
                .requires(src -> src.getSender().hasPermission(PERMISSION))
                .executes(ctx -> {
                    Player self = PlayerArgs.self(ctx.getSource().getSender());
                    if (self == null) {
                        return 0;
                    }
                    strikeLookedAt(self);
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.argument("player", StringArgumentType.word())
                    .requires(src -> src.getSender().hasPermission(PERMISSION_OTHERS))
                    .suggests(PlayerArgs.onlinePlayers())
                    .executes(ctx -> {
                        CommandSender sender = ctx.getSource().getSender();
                        Player target = PlayerArgs.find(sender, StringArgumentType.getString(ctx, "player"));
                        if (target == null) {
                            return 0;
                        }
                        strikePlayer(sender, target);
                        return Command.SINGLE_SUCCESS;
                    }))
                .build(),
            "Strike lightning where you look or at a player");
    }

    private void strikeLookedAt(Player player) {
        player.getScheduler().run(plugin, task -> {
            Block block = player.getTargetBlockExact(MAX_DISTANCE);
            if (block == null) {
                player.sendMessage(Component.text(
                    MAX_DISTANCE + " 格內沒有看到方塊。", NamedTextColor.RED));
                return;
            }
            Location location = block.getLocation().add(0.5, 1, 0.5);
            // Folia: the target block may belong to another region.
            Bukkit.getRegionScheduler().execute(plugin, location,
                () -> location.getWorld().strikeLightning(location));
        }, null);
    }

    private void strikePlayer(CommandSender sender, Player target) {
        target.getScheduler().run(plugin, task -> {
            target.getWorld().strikeLightning(target.getLocation());
            sender.sendMessage(Component.text("已用閃電擊中 " + target.getName() + "。", NamedTextColor.GREEN));
        }, () -> sender.sendMessage(Component.text(target.getName() + " 已離線。", NamedTextColor.RED)));
    }
}
