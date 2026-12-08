package com.sparxilium.essentialslite.i18n;

import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * All player-facing messages. Uses EssentialsI18N (each player's language) when it is
 * installed, otherwise the built-in Traditional Chinese texts.
 * Texts are in the jar's {@code lang/<locale>.json} files; namespace {@value #NAMESPACE}.
 * Arguments are named: {@code {player}} in a text is filled by {@code arg("player", name)}.
 * <p>
 * 所有給玩家看的訊息。有安裝 EssentialsI18N 時依每位玩家的語言顯示，否則使用內建的繁體中文。
 * 文本在 jar 內的 {@code lang/<語言代碼>.json}；namespace 為 {@value #NAMESPACE}。
 * 參數採具名寫法：文本中的 {@code {player}} 由 {@code arg("player", name)} 代入。
 */
public final class Messages {

    /** EssentialsI18N namespace of this plugin. / 本插件在 EssentialsI18N 的 namespace。 */
    public static final String NAMESPACE = "essentialslite";

    /** Folder of the language files inside the jar. / jar 內語言檔所在的資料夾。 */
    static final String LANG_DIR = "lang";

    /** Current message source; built-in until {@link #init} runs. / 目前的訊息來源；{@link #init} 執行前為內建文本。 */
    private static volatile TextSource source = BuiltinTextSource.load();

    /**
     * Static members only.
     * <p>
     * 只有靜態成員，不可建立實例。
     */
    private Messages() {
    }

    /**
     * Chooses the message source. Call once on plugin enable.
     * <p>
     * 決定訊息來源；在插件啟用時呼叫一次。
     *
     * @param plugin the plugin, used for the plugin manager and logging / 插件實例，用於查詢插件與記錄 log
     */
    public static void init(JavaPlugin plugin) {
        // Check first, so the EssentialsI18N API classes are never loaded when it is missing.
        // 先檢查插件是否存在，沒安裝時完全不會載入 EssentialsI18N 的 API 類別。
        if (plugin.getServer().getPluginManager().getPlugin("EssentialsI18N") == null) {
            source = BuiltinTextSource.load();
            plugin.getLogger().info("EssentialsI18N not installed; using built-in Traditional Chinese messages.");
            return;
        }
        try {
            source = new I18nTextSource();
            plugin.getLogger().info("Using EssentialsI18N for messages (namespace '" + NAMESPACE + "').");
        } catch (RuntimeException | LinkageError e) {
            // Incompatible or broken EssentialsI18N: keep working with the built-in texts.
            // EssentialsI18N 版本不相容或無法使用時，改用內建文本繼續運作。
            source = BuiltinTextSource.load();
            plugin.getLogger().log(Level.WARNING,
                "EssentialsI18N is installed but could not be used; using built-in messages.", e);
        }
    }

    /**
     * The message in the recipient's language.
     * <p>
     * 以收件者的語言產生訊息。
     *
     * @param recipient who will read the message / 收件者
     * @param key the message key / 訊息 key
     * @param args the named arguments, see {@link #arg} / 具名參數，見 {@link #arg}
     * @return the message / 訊息
     */
    public static Component get(CommandSender recipient, String key, MessageArg... args) {
        return source.render(recipient, key, args);
    }

    /**
     * Sends a message in the recipient's language.
     * <p>
     * 以收件者的語言送出訊息。
     *
     * @param recipient who receives the message / 收件者
     * @param key the message key / 訊息 key
     * @param args the named arguments, see {@link #arg} / 具名參數，見 {@link #arg}
     */
    public static void send(CommandSender recipient, String key, MessageArg... args) {
        recipient.sendMessage(get(recipient, key, args));
    }

    /**
     * A named argument for {@link #send} and {@link #get}.
     * <p>
     * 建立給 {@link #send}、{@link #get} 用的具名參數。
     *
     * @param name the name used in the text as {@code {name}} / 文本中寫成 {@code {name}} 的名稱
     * @param value the value; strings are plain text, Components are kept / 值；字串為純文字，Component 原樣保留
     * @return the argument / 參數
     */
    public static MessageArg arg(String name, Object value) {
        return new MessageArg(name, value);
    }
}
