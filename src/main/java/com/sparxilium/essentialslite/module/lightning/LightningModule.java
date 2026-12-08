package com.sparxilium.essentialslite.module.lightning;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.i18n.Messages;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * {@code /lightning} - strikes the block you are looking at.
 * {@code /lightning <player>} - strikes a player (needs {@code essentialslite.lightning.others}).
 * <p>
 * {@code /lightning}：對準星指向的方塊打雷。
 * {@code /lightning <玩家>}：對玩家打雷（需要 {@code essentialslite.lightning.others}）。
 */
public final class LightningModule implements Module {

    /** Permission to strike where you look. / 對準星位置打雷的權限。 */
    static final String PERMISSION = "essentialslite.lightning";
    /** Permission to strike a player. / 對玩家打雷的權限。 */
    static final String PERMISSION_OTHERS = "essentialslite.lightning.others";
    /** How far to look for a target block. / 尋找目標方塊的最遠距離。 */
    private static final int MAX_DISTANCE = 100;

    /** Plugin instance, set in {@link #enable}. / 插件實例，在 {@link #enable} 時設定。 */
    private EssentialsLite plugin;

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public LightningModule() {
    }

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

    /**
     * Strikes the block the player is looking at.
     * <p>
     * 對玩家準星指向的方塊打雷。
     *
     * @param player the player who looks / 看向目標的玩家
     */
    private void strikeLookedAt(Player player) {
        player.getScheduler().run(plugin, task -> {
            Block block = player.getTargetBlockExact(MAX_DISTANCE);
            if (block == null) {
                Messages.send(player, "lightning.no-block", arg("distance", MAX_DISTANCE));
                return;
            }
            Location location = block.getLocation().add(0.5, 1, 0.5);
            // Folia: the target block may belong to another region.
            // Folia：目標方塊可能屬於另一個 region。
            Bukkit.getRegionScheduler().execute(plugin, location,
                () -> location.getWorld().strikeLightning(location));
        }, null);
    }

    /**
     * Strikes a player and tells the sender.
     * <p>
     * 對玩家打雷並通知執行者。
     *
     * @param sender who ran the command / 執行指令的人
     * @param target the player to strike / 被打雷的玩家
     */
    private void strikePlayer(CommandSender sender, Player target) {
        target.getScheduler().run(plugin, task -> {
            target.getWorld().strikeLightning(target.getLocation());
            Messages.send(sender, "lightning.struck", arg("player", target.getName()));
        }, () -> Messages.send(sender, "player-offline", arg("player", target.getName())));
    }
}
