package com.sparxilium.essentialslite.module.nuke;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.i18n.Messages;
import com.sparxilium.essentialslite.module.Module;
import com.sparxilium.essentialslite.module.PlayerArgs;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;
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
 * {@code /nuke <player|*>} - drops a grid of primed TNT on players.
 * The TNT is tagged and its explosions never break blocks (or item frames / paintings),
 * but still hurt entities.
 * <p>
 * {@code /nuke <玩家|*>}：在玩家上空投下一整片點燃的 TNT。
 * 這些 TNT 帶有標記，爆炸不會破壞方塊（也不會破壞展示框與畫），但仍會傷害生物。
 */
public final class NukeModule implements Module, Listener {

    /** Permission to use /nuke. / 使用 /nuke 的權限。 */
    static final String PERMISSION = "essentialslite.nuke";

    /** Literal that targets every player. / 代表所有玩家的 literal。 */
    private static final String ALL = "*";
    /** Offsets of the 5x5 TNT grid around the target. / 目標周圍 5x5 TNT 陣列的偏移量。 */
    private static final int[] GRID = {-8, -4, 0, 4, 8};
    /** Blocks above the target where the TNT appears. / TNT 出現在目標上方幾格。 */
    private static final int HEIGHT = 20;
    /** Fuse length (4 seconds). / 引信長度（4 秒）。 */
    private static final int FUSE_TICKS = 80;

    /** Plugin instance, set in {@link #enable}. / 插件實例，在 {@link #enable} 時設定。 */
    private EssentialsLite plugin;
    /** PDC key that marks TNT spawned by this module. / 標記本模組產生之 TNT 的 PDC key。 */
    private NamespacedKey nukeKey;

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public NukeModule() {
    }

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
                // "*" 不是 Brigadier 允許的未加引號字詞，所以獨立成一個 literal 分支。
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
                        Messages.send(sender, "nuke.done", arg("player", target.getName()));
                        return Command.SINGLE_SUCCESS;
                    }))
                .build(),
            "Drop TNT on players (does not break blocks)");
    }

    /**
     * Nukes every online player.
     * <p>
     * 對所有線上玩家投下核彈。
     *
     * @param sender who ran the command / 執行指令的人
     * @return the Brigadier result / Brigadier 結果值
     */
    private int nukeAll(CommandSender sender) {
        List<Player> targets = new ArrayList<>(Bukkit.getOnlinePlayers());
        targets.forEach(this::nuke);
        Messages.send(sender, "nuke.done-all", arg("count", targets.size()));
        return targets.isEmpty() ? 0 : Command.SINGLE_SUCCESS;
    }

    /**
     * Spawns the TNT grid above a player and warns them.
     * <p>
     * 在玩家上空產生 TNT 陣列並警告玩家。
     *
     * @param target the player to nuke / 目標玩家
     */
    private void nuke(Player target) {
        // Read the target's position on its own thread.
        // 在目標自己的執行緒上讀取它的位置。
        target.getScheduler().run(plugin, task -> {
            Location center = target.getLocation();
            World world = center.getWorld();
            double y = Math.min(center.getY() + HEIGHT, world.getMaxHeight() - 1);
            for (int dx : GRID) {
                for (int dz : GRID) {
                    Location spot = new Location(world, center.getBlockX() + dx + 0.5, y, center.getBlockZ() + dz + 0.5);
                    // Folia: each spot may belong to a different region.
                    // Folia：每個位置都可能屬於不同的 region。
                    Bukkit.getRegionScheduler().execute(plugin, spot, () -> world.spawn(spot, TNTPrimed.class, tnt -> {
                        tnt.setFuseTicks(FUSE_TICKS);
                        tnt.getPersistentDataContainer().set(nukeKey, PersistentDataType.BYTE, (byte) 1);
                    }));
                }
            }
            Messages.send(target, "nuke.incoming");
        }, null);
    }

    /**
     * Whether an entity is TNT spawned by this module.
     * <p>
     * 判斷實體是否為本模組產生的 TNT。
     *
     * @param entity the entity / 實體
     * @return true for nuke TNT / 是核彈 TNT 時為 true
     */
    private boolean isNukeTnt(Entity entity) {
        return entity instanceof TNTPrimed && entity.getPersistentDataContainer().has(nukeKey);
    }

    /**
     * Keeps the explosion (and its damage) but removes every block from it.
     * <p>
     * 保留爆炸（與傷害），但清空會被破壞的方塊清單。
     *
     * @param event the explosion event / 爆炸事件
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        if (isNukeTnt(event.getEntity())) {
            event.blockList().clear();
        }
    }

    /**
     * Item frames and paintings are entities, not blocks, so they are protected separately.
     * <p>
     * 展示框與畫是實體而不是方塊，所以另外保護。
     *
     * @param event the hanging break event / 懸掛物破壞事件
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHangingBreak(HangingBreakByEntityEvent event) {
        if (event.getRemover() != null && isNukeTnt(event.getRemover())) {
            event.setCancelled(true);
        }
    }
}
