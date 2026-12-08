package com.sparxilium.essentialslite.i18n;

import java.util.Map;

/**
 * Built-in message texts (MiniMessage, {@code {0}} = argument).
 * Registered with EssentialsI18N as defaults; used directly when it is not installed.
 * Both maps must contain the same keys.
 * <p>
 * 內建訊息文本（MiniMessage 格式，{@code {0}} 為參數）。
 * 有 EssentialsI18N 時註冊為預設文本；沒安裝時直接使用。兩份 Map 必須包含相同的 key。
 */
final class DefaultTexts {

    /** English locale code. / 英文語言代碼。 */
    static final String EN_US = "en_us";
    /** Traditional Chinese locale code. / 繁體中文語言代碼。 */
    static final String ZH_TW = "zh_tw";

    /**
     * Static members only.
     * <p>
     * 只有靜態成員，不可建立實例。
     */
    private DefaultTexts() {
    }

    /** English texts. / 英文文本。 */
    static final Map<String, String> ENGLISH = Map.ofEntries(
        // Shared / 共用
        Map.entry("player-not-found", "<red>Player not online: {0}"),
        Map.entry("player-offline", "<red>{0} went offline."),
        Map.entry("console-needs-player", "<red>Please specify a player when using the console."),
        Map.entry("players-only", "<red>Only players can use this command."),

        // sudo
        Map.entry("sudo.empty", "<red>Enter a command or message to run."),
        Map.entry("sudo.exempt", "<red>{0} is protected and cannot be sudo'd."),
        Map.entry("sudo.command", "<green>Made {0} run: /{1}"),
        Map.entry("sudo.chat", "<green>Made {0} say: {1}"),
        Map.entry("sudo.all-command", "<green>Made {0} player(s) run: /{1}"),
        Map.entry("sudo.all-chat", "<green>Made {0} player(s) say: {1}"),
        Map.entry("sudo.all-skipped", "<yellow>Skipped {0} protected player(s)."),

        // sellHand
        Map.entry("sell.empty-hand", "<red>You are not holding anything."),
        Map.entry("sell.not-sellable", "<red>This item cannot be sold."),
        Map.entry("sell.enchanted", "<red>Enchanted items cannot be sold."),
        Map.entry("sell.damaged", "<red>Damaged items cannot be sold."),
        Map.entry("sell.special-data", "<red>This item has special data and cannot be sold."),
        Map.entry("sell.not-enough", "<red>You only have {0} in your hand."),
        Map.entry("sell.no-economy", "<red>No economy is available, so nothing can be sold right now."),
        Map.entry("sell.sold", "<green>Sold {0} x {1} for {2}."),
        Map.entry("sell.failed", "<red>Sale failed: {0}. Your items were returned."),
        Map.entry("sell.error-unknown", "unknown error"),
        Map.entry("sell.error-no-economy", "no economy available"),
        Map.entry("sell.error-economy", "the economy plugin reported an error"),

        // lightning
        Map.entry("lightning.no-block", "<red>No block in sight within {0} blocks."),
        Map.entry("lightning.struck", "<green>Struck {0} with lightning."),

        // nuke
        Map.entry("nuke.done", "<green>Nuked {0}."),
        Map.entry("nuke.done-all", "<green>Nuked {0} player(s)."),
        Map.entry("nuke.incoming", "<red>Nuke incoming!"),

        // burn
        Map.entry("burn.done", "<green>Set {0} on fire for {1} second(s)."),

        // heal / feed / ice
        Map.entry("heal.self", "<green>You have been healed."),
        Map.entry("heal.done", "<green>Healed {0}."),
        Map.entry("heal.dead", "<red>{0} is dead and cannot be healed."),
        Map.entry("feed.self", "<green>You have been fed."),
        Map.entry("feed.done", "<green>Fed {0}."),
        Map.entry("feed.dead", "<red>{0} is dead and cannot be fed."),
        Map.entry("ice.self", "<aqua>You have been frozen!"),
        Map.entry("ice.done", "<green>Froze {0}."),
        Map.entry("ice.dead", "<red>{0} is dead and cannot be frozen.")
    );

    /** Traditional Chinese texts. / 繁體中文文本。 */
    static final Map<String, String> TRADITIONAL_CHINESE = Map.ofEntries(
        // Shared / 共用
        Map.entry("player-not-found", "<red>找不到在線玩家：{0}"),
        Map.entry("player-offline", "<red>{0} 已離線。"),
        Map.entry("console-needs-player", "<red>主控台請指定玩家。"),
        Map.entry("players-only", "<red>只有玩家可以使用這個指令。"),

        // sudo
        Map.entry("sudo.empty", "<red>請輸入要執行的指令或訊息。"),
        Map.entry("sudo.exempt", "<red>{0} 受到保護，不能被 sudo。"),
        Map.entry("sudo.command", "<green>已讓 {0} 執行：/{1}"),
        Map.entry("sudo.chat", "<green>已讓 {0} 說：{1}"),
        Map.entry("sudo.all-command", "<green>已讓 {0} 位玩家執行：/{1}"),
        Map.entry("sudo.all-chat", "<green>已讓 {0} 位玩家說：{1}"),
        Map.entry("sudo.all-skipped", "<yellow>略過 {0} 位受保護的玩家。"),

        // sellHand
        Map.entry("sell.empty-hand", "<red>你手上沒有物品。"),
        Map.entry("sell.not-sellable", "<red>這個物品不能出售。"),
        Map.entry("sell.enchanted", "<red>附魔過的物品不能出售。"),
        Map.entry("sell.damaged", "<red>有耐久損耗的物品不能出售。"),
        Map.entry("sell.special-data", "<red>這個物品帶有特殊資料，不能出售。"),
        Map.entry("sell.not-enough", "<red>你手上只有 {0} 個。"),
        Map.entry("sell.no-economy", "<red>目前沒有可用的經濟系統，無法出售。"),
        Map.entry("sell.sold", "<green>已賣出 {0} 個 {1}，獲得 {2}。"),
        Map.entry("sell.failed", "<red>出售失敗：{0}，物品已退回。"),
        Map.entry("sell.error-unknown", "未知錯誤"),
        Map.entry("sell.error-no-economy", "沒有可用的經濟系統"),
        Map.entry("sell.error-economy", "經濟系統發生錯誤"),

        // lightning
        Map.entry("lightning.no-block", "<red>{0} 格內沒有看到方塊。"),
        Map.entry("lightning.struck", "<green>已用閃電擊中 {0}。"),

        // nuke
        Map.entry("nuke.done", "<green>已對 {0} 投下核彈。"),
        Map.entry("nuke.done-all", "<green>已對 {0} 位玩家投下核彈。"),
        Map.entry("nuke.incoming", "<red>核彈來襲！"),

        // burn
        Map.entry("burn.done", "<green>已讓 {0} 燃燒 {1} 秒。"),

        // heal / feed / ice
        Map.entry("heal.self", "<green>你已被治療。"),
        Map.entry("heal.done", "<green>已治療 {0}。"),
        Map.entry("heal.dead", "<red>{0} 已死亡，無法治療。"),
        Map.entry("feed.self", "<green>你已被餵飽。"),
        Map.entry("feed.done", "<green>已餵飽 {0}。"),
        Map.entry("feed.dead", "<red>{0} 已死亡，無法餵飽。"),
        Map.entry("ice.self", "<aqua>你被冰凍了！"),
        Map.entry("ice.done", "<green>已冰凍 {0}。"),
        Map.entry("ice.dead", "<red>{0} 已死亡，無法冰凍。")
    );
}
