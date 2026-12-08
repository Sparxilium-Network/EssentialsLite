package com.sparxilium.essentialslite.i18n;

import com.sparxilium.essentialsi18n.api.EssentialsI18NProvider;
import com.sparxilium.essentialsi18n.api.I18n;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Messages in each player's language via EssentialsI18N. The console gets the server's
 * default language. Only loaded when EssentialsI18N is installed.
 * <p>
 * 透過 EssentialsI18N 以每位玩家的語言顯示訊息，主控台使用伺服器預設語言。
 * 只有安裝 EssentialsI18N 時才會載入這個類別。
 */
final class I18nTextSource implements TextSource {

    /** The EssentialsI18N service. / EssentialsI18N 服務。 */
    private final I18n i18n;

    /**
     * Connects to EssentialsI18N and registers the English and Traditional Chinese defaults.
     * <p>
     * 連接 EssentialsI18N，並註冊英文與繁體中文的預設文本。
     */
    I18nTextSource() {
        this.i18n = EssentialsI18NProvider.get();
        i18n.registerDefaults(Messages.NAMESPACE, DefaultTexts.EN_US, DefaultTexts.ENGLISH);
        i18n.registerDefaults(Messages.NAMESPACE, DefaultTexts.ZH_TW, DefaultTexts.TRADITIONAL_CHINESE);
    }

    @Override
    public Component render(CommandSender recipient, String key, Object... args) {
        if (recipient instanceof Player player) {
            // Player: their /lang choice, then client language, then server default.
            // 玩家：先看 /lang 的選擇，再看客戶端語言，最後是伺服器預設語言。
            return i18n.component(player.getUniqueId(), Messages.NAMESPACE, key, args);
        }
        return i18n.component(i18n.defaultLocale(), Messages.NAMESPACE, key, args);
    }
}
