package com.sparxilium.essentialslite.module.sellhand;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.module.Module;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import java.io.File;
import java.math.BigDecimal;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * /sell hand [amount] - sell the item in the main hand for the price in worth.yml.
 * Requires VaultUnlocked with an economy provider.
 */
public final class SellHandModule implements Module {

    static final String PERMISSION = "essentialslite.sell.hand";
    private static final String WORTH_FILE = "module/sellHand/worth.yml";

    private EssentialsLite plugin;
    private WorthTable worth;
    private Payout payout;

    @Override
    public String id() {
        return "sellHand";
    }

    @Override
    public void enable(EssentialsLite plugin) {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            throw new IllegalStateException("sellHand requires VaultUnlocked (plugin 'Vault')");
        }
        this.plugin = plugin;

        File file = new File(plugin.getDataFolder(), WORTH_FILE);
        if (!file.exists()) {
            plugin.saveResource(WORTH_FILE, false);
        }
        worth = WorthTable.load(YamlConfiguration.loadConfiguration(file), plugin.getLogger());
        plugin.getLogger().info("sellHand: loaded " + worth.size() + " prices from " + WORTH_FILE);

        payout = new VaultPayout(plugin.getName(), plugin.getLogger());
        if (!payout.available()) {
            plugin.getLogger().warning("sellHand: no economy provider registered with VaultUnlocked yet; "
                + "/sell hand will fail until one is available");
        }
    }

    @Override
    public void registerCommands(Commands commands) {
        commands.register(
            Commands.literal("sell")
                .requires(src -> src.getSender().hasPermission(PERMISSION))
                .then(Commands.literal("hand")
                    .executes(ctx -> sell(ctx, null))
                    .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                        .executes(ctx -> sell(ctx, IntegerArgumentType.getInteger(ctx, "amount")))))
                .build(),
            "Sell items");
    }

    private int sell(CommandContext<CommandSourceStack> ctx, Integer requested) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(Component.text("只有玩家可以使用這個指令。", NamedTextColor.RED));
            return 0;
        }
        // Folia: inventory changes must happen on the player's own region thread.
        player.getScheduler().run(plugin, task -> sellOnPlayerThread(player, requested), null);
        return Command.SINGLE_SUCCESS;
    }

    private void sellOnPlayerThread(Player player, Integer requested) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.isEmpty()) {
            error(player, "你手上沒有物品。");
            return;
        }

        Material type = hand.getType();
        BigDecimal unitPrice = worth.price(type);
        if (unitPrice == null) {
            error(player, "這個物品不能出售。");
            return;
        }

        String refusal = refusal(hand);
        if (refusal != null) {
            error(player, refusal);
            return;
        }

        int held = hand.getAmount();
        int amount = requested == null ? held : requested;
        if (amount > held) {
            error(player, "你手上只有 " + held + " 個。");
            return;
        }

        if (!payout.available()) {
            error(player, "目前沒有可用的經濟系統，無法出售。");
            return;
        }

        ItemStack sold = hand.clone();
        sold.setAmount(amount);
        ItemStack remaining = hand.clone();
        remaining.setAmount(held - amount);
        player.getInventory().setItemInMainHand(remaining.getAmount() > 0 ? remaining : null);

        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(amount));
        Bukkit.getAsyncScheduler().runNow(plugin, task -> {
            Payout.Result result = payout.deposit(player.getUniqueId(), total);
            player.getScheduler().run(plugin,
                back -> finish(player, sold, total, result),
                () -> {
                    if (!result.success()) {
                        plugin.getLogger().severe("sellHand: deposit failed and " + player.getName()
                            + " left before refund; lost " + sold.getAmount() + " x " + sold.getType());
                    }
                });
        });
    }

    private void finish(Player player, ItemStack sold, BigDecimal total, Payout.Result result) {
        if (result.success()) {
            player.sendMessage(Component.text("已賣出 " + sold.getAmount() + " 個 ", NamedTextColor.GREEN)
                .append(Component.translatable(sold.getType()))
                .append(Component.text("，獲得 " + payout.format(total) + "。")));
            return;
        }
        player.getInventory().addItem(sold).values()
            .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        error(player, "出售失敗：" + result.error() + "，物品已退回。");
    }

    /**
     * Enchanted or damaged items cannot be sold. A custom name is allowed (sold at the normal
     * price); any other extra data (lore, contents, potion effects, ...) is refused.
     */
    static String refusal(ItemStack item) {
        if (!item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.hasEnchants() || meta instanceof EnchantmentStorageMeta stored && stored.hasStoredEnchants()) {
            return "附魔過的物品不能出售。";
        }
        if (meta instanceof Damageable damageable && damageable.hasDamage()) {
            return "有耐久損耗的物品不能出售。";
        }
        ItemStack plain = item.clone();
        plain.setAmount(1);
        plain.editMeta(m -> m.displayName(null));
        if (!plain.isSimilar(new ItemStack(item.getType()))) {
            return "這個物品帶有特殊資料，不能出售。";
        }
        return null;
    }

    private static void error(Player player, String message) {
        player.sendMessage(Component.text(message, NamedTextColor.RED));
    }
}
