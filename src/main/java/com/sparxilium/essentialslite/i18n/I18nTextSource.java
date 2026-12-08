package com.sparxilium.essentialslite.i18n;

import com.sparxilium.essentialsi18n.api.Arg;
import com.sparxilium.essentialsi18n.api.EssentialsI18NProvider;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

/**
 * Messages in each player's language via EssentialsI18N. The console gets the server's
 * default language. Only loaded when EssentialsI18N is installed.
 * <p>
 * 透過 EssentialsI18N 以每位玩家的語言顯示訊息，主控台使用伺服器預設語言。
 * 只有安裝 EssentialsI18N 時才會載入這個類別。
 */
final class I18nTextSource implements TextSource {

    /** Our namespace in EssentialsI18N. / 本插件在 EssentialsI18N 的 namespace。 */
    private final com.sparxilium.essentialsi18n.api.Messages messages;

    /**
     * Connects to EssentialsI18N and registers every {@code lang/*.json} in the jar as defaults.
     * <p>
     * 連接 EssentialsI18N，並把 jar 內所有 {@code lang/*.json} 註冊為預設文本。
     */
    I18nTextSource() {
        this.messages = EssentialsI18NProvider.get().namespace(Messages.NAMESPACE)
            .registerResources(I18nTextSource.class, Messages.LANG_DIR);
    }

    @Override
    public Component render(CommandSender recipient, String key, MessageArg... args) {
        Object[] converted = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            converted[i] = Arg.of(args[i].name(), args[i].value());
        }
        // Player: their /lang choice, then client language, then server default; console: server default.
        // 玩家：先看 /lang 的選擇，再看客戶端語言，最後是伺服器預設語言；主控台：伺服器預設語言。
        return messages.component(recipient, key, converted);
    }
}
