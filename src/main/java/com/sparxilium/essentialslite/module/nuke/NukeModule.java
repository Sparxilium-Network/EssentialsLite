package com.sparxilium.essentialslite.module.nuke;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.persistence.PersistentDataType;

/**
 * /nuke &lt;player|*&gt; - drop a grid of primed TNT on players.
 * The TNT is tagged and its explosions never break blocks (or item frames / paintings).
 */
public final class NukeModule implements Module, Listener {

    static final String PERMISSION = "essentialslite.nuke";

    private static final String ALL = "*";
    /** Offsets of the 5x5 TNT grid around the target. */
    private static final int[] GRID = {-8, -4, 0, 4, 8};
    private static final int HEIGHT = 20;
    private static final int FUSE_TICKS = 80;

    private EssentialsLite plugin;
    private NamespacedKey nukeKey;

    @Override
    public String id() {
        return "nuke";
    }

    @Override
    public void enable(EssentialsLite plugin) {
        this.plugin = plugin;
        this.nukeKey = new NamespacedKey(plugin, "nuke");
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public void disable() {
        HandlerList.unregisterAll(this);
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal("nuke")
                .requires(src -> src.getSender().hasPermission(PERMISSION))
                // "*" is not a valid unquoted Brigadier word, so it gets its own literal branch.
                .then(Commands.literal(ALL)
                    .executes(ctx -> nukeAll(ctx.getSource().getSender())))
                .then(Commands.argument("player", StringArgumentType.word())
                    .suggests(PlayerArgs.onlinePlayers())
                    .executes(ctx -> {
                        CommandSender sender = ctx.getSource().getSender();
                        Player target = PlayerArgs.find(sender, StringArgumentType.getString(ctx, "player"));
                        if (target == null) {
                            return 0;
                        }
                        nuke(target);
                        sender.sendMessage(Component.text("已對 " + target.getName() + " 投下核彈。", NamedTextColor.GREEN));
                        return Command.SINGLE_SUCCESS;
                    }))
                .build(),
            "Drop TNT on players (does not break blocks)");
    }

    private int nukeAll(CommandSender sender) {
        List<Player> targets = new ArrayList<>(Bukkit.getOnlinePlayers());
        targets.forEach(this::nuke);
        sender.sendMessage(Component.text("已對 " + targets.size() + " 位玩家投下核彈。", NamedTextColor.GREEN));
        return targets.isEmpty() ? 0 : Command.SINGLE_SUCCESS;
    }

    private void nuke(Player target) {
        target.getScheduler().run(plugin, task -> {
            Location center = target.getLocation();
            World world = center.getWorld();
            double y = Math.min(center.getY() + HEIGHT, world.getMaxHeight() - 1);
            for (int dx : GRID) {
                for (int dz : GRID) {
                    Location spot = new Location(world, center.getBlockX() + dx + 0.5, y, center.getBlockZ() + dz + 0.5);
                    // Folia: each spot may belong to a different region.
                    Bukkit.getRegionScheduler().execute(plugin, spot, () -> world.spawn(spot, TNTPrimed.class, tnt -> {
                        tnt.setFuseTicks(FUSE_TICKS);
                        tnt.getPersistentDataContainer().set(nukeKey, PersistentDataType.BYTE, (byte) 1);
                    }));
                }
            }
            target.sendMessage(Component.text("核彈來襲！", NamedTextColor.RED));
        }, null);
    }

    private boolean isNukeTnt(Entity entity) {
        return entity instanceof TNTPrimed && entity.getPersistentDataContainer().has(nukeKey);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (isNukeTnt(event.getEntity())) {
            event.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHangingBreak(HangingBreakByEntityEvent event) {
        if (event.getRemover() != null && isNukeTnt(event.getRemover())) {
            event.setCancelled(true);
        }
    }
}
