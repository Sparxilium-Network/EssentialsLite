package com.sparxilium.essentialslite.module.sellhand;

import static com.sparxilium.essentialslite.i18n.Messages.arg;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.sparxilium.essentialslite.EssentialsLite;
import com.sparxilium.essentialslite.i18n.Messages;
import com.sparxilium.essentialslite.module.Module;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import java.io.File;
import java.math.BigDecimal;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * {@code /sell hand [amount]} - sells the item in the main hand for the price in worth.yml.
 * Requires VaultUnlocked with an economy provider.
 * <p>
 * {@code /sell hand [數量]}：依 worth.yml 的價格賣出主手物品。
 * 需要 VaultUnlocked 與一個已註冊的經濟插件。
 */
public final class SellHandModule implements Module {

    /** Permission to use /sell hand. / 使用 /sell hand 的權限。 */
    static final String PERMISSION = "essentialslite.sell.hand";
    /** Price file inside the plugin folder (and the jar). / 價格檔在插件資料夾（與 jar）內的路徑。 */
    private static final String WORTH_FILE = "module/sellHand/worth.yml";

    /** Plugin instance, set in {@link #enable}. / 插件實例，在 {@link #enable} 時設定。 */
    private EssentialsLite plugin;
    /** Prices from worth.yml. / worth.yml 的價格表。 */
    private WorthTable worth;
    /** Pays the player. / 負責付款給玩家。 */
    private Payout payout;

    /**
     * Creates the module; it does nothing until enabled in config.yml.
     * <p>
     * 建立模組；在 config.yml 啟用前不會做任何事。
     */
    public SellHandModule() {
    }

    @Override
    public String id() {
        return "sellHand";
    }

    @Override
    public void enable(EssentialsLite plugin) {
        // Check before touching VaultPayout, so Vault classes are never loaded without Vault.
        // 先檢查再使用 VaultPayout，沒裝 Vault 時不會載入 Vault 的類別。
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            throw new IllegalStateException("sellHand requires VaultUnlocked (plugin 'Vault')");
        }
        this.plugin = plugin;

        // worth.yml is only created once the module is enabled.
        // worth.yml 只在模組啟用時才產生。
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

    /**
     * Runs {@code /sell hand [amount]}.
     * <p>
     * 執行 {@code /sell hand [數量]}。
     *
     * @param ctx the command context / 指令上下文
     * @param requested how many to sell, or null for the whole stack / 要賣的數量；null 表示整疊
     * @return the Brigadier result / Brigadier 結果值
     */
    private int sell(CommandContext<CommandSourceStack> ctx, Integer requested) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            Messages.send(ctx.getSource().getSender(), "players-only");
            return 0;
        }
        // Folia: inventory changes must happen on the player's own region thread.
        // Folia：背包變更必須在玩家自己的 region 執行緒上進行。
        player.getScheduler().run(plugin, task -> sellOnPlayerThread(player, requested), null);
        return Command.SINGLE_SUCCESS;
    }

    /**
     * Checks the item, takes it from the hand, then pays asynchronously.
     * The items are taken first so they cannot be sold twice while the payment is pending.
     * <p>
     * 檢查物品、從手上取走，再以非同步方式付款。
     * 先取走物品，避免付款進行中被重複賣出。
     *
     * @param player the seller / 賣家
     * @param requested how many to sell, or null for the whole stack / 要賣的數量；null 表示整疊
     */
    private void sellOnPlayerThread(Player player, Integer requested) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.isEmpty()) {
            Messages.send(player, "sell.empty-hand");
            return;
        }

        Material type = hand.getType();
        BigDecimal unitPrice = worth.price(type);
        if (unitPrice == null) {
            Messages.send(player, "sell.not-sellable");
            return;
        }

        String refusal = refusal(hand);
        if (refusal != null) {
            Messages.send(player, refusal);
            return;
        }

        int held = hand.getAmount();
        int amount = requested == null ? held : requested;
        if (amount > held) {
            Messages.send(player, "sell.not-enough", arg("amount", held));
            return;
        }

        if (!payout.available()) {
            Messages.send(player, "sell.no-economy");
            return;
        }

        ItemStack sold = hand.clone();
        sold.setAmount(amount);
        ItemStack remaining = hand.clone();
        remaining.setAmount(held - amount);
        player.getInventory().setItemInMainHand(remaining.getAmount() > 0 ? remaining : null);

        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(amount));
        // The economy may do I/O (e.g. a database), so deposit off the region thread,
        // then come back to the player's thread to report or refund.
        // 經濟插件可能做 I/O（例如資料庫），所以在 region 執行緒外存款，再回到玩家的執行緒回報或退貨。
        Bukkit.getAsyncScheduler().runNow(plugin, task -> {
            Payout.Result result = payout.deposit(player.getUniqueId(), total);
            player.getScheduler().run(plugin,
                back -> finish(player, sold, total, result),
                () -> {
                    // The player left: a failed sale cannot be refunded, so log it for staff.
                    // 玩家已離線：失敗的交易無法退貨，記錄下來讓管理員處理。
                    if (!result.success()) {
                        plugin.getLogger().severe("sellHand: deposit failed and " + player.getName()
                            + " left before refund; lost " + sold.getAmount() + " x " + sold.getType());
                    }
                });
        });
    }

    /**
     * Reports the sale, or refunds the items when the deposit failed.
     * <p>
     * 回報交易結果；存款失敗時把物品退回。
     *
     * @param player the seller / 賣家
     * @param sold the items that were taken / 被取走的物品
     * @param total the total price / 總價
     * @param result the deposit outcome / 存款結果
     */
    private void finish(Player player, ItemStack sold, BigDecimal total, Payout.Result result) {
        if (result.success()) {
            Messages.send(player, "sell.sold", arg("amount", sold.getAmount()),
                arg("item", Component.translatable(sold.getType())), arg("price", payout.format(total)));
            return;
        }
        // Refund; whatever does not fit in the inventory is dropped at the player's feet.
        // 退回物品；背包放不下的掉在玩家腳下。
        player.getInventory().addItem(sold).values()
            .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        Messages.send(player, "sell.failed", arg("reason",
            result.errorKey() != null ? Messages.get(player, result.errorKey()) : result.error()));
    }

    /**
     * Enchanted or damaged items cannot be sold. A custom name is allowed (sold at the normal
     * price); any other extra data (lore, contents, potion effects, ...) is refused.
     * <p>
     * 附魔或有耐久損耗的物品不能出售。自訂名稱可以（照原價）；其他額外資料
     * （lore、內容物、藥水效果等）一律拒絕。
     *
     * @param item the item to check / 要檢查的物品
     * @return the message key explaining why, or null if the item may be sold / 拒絕原因的訊息 key；可以出售時為 null
     */
    static String refusal(ItemStack item) {
        if (!item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta.hasEnchants() || meta instanceof EnchantmentStorageMeta stored && stored.hasStoredEnchants()) {
            return "sell.enchanted";
        }
        if (meta instanceof Damageable damageable && damageable.hasDamage()) {
            return "sell.damaged";
        }
        // Drop the custom name, then the item must match a plain item of the same type.
        // 去掉自訂名稱後，物品必須與同種類的普通物品完全相同。
        ItemStack plain = item.clone();
        plain.setAmount(1);
        plain.editMeta(m -> m.displayName(null));
        if (!plain.isSimilar(new ItemStack(item.getType()))) {
            return "sell.special-data";
        }
        return null;
    }
}
