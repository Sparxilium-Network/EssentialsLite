package com.sparxilium.essentialslite.i18n;

import com.sparxilium.essentialsi18n.api.EssentialsI18NProvider;
import com.sparxilium.essentialsi18n.api.I18n;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Messages in each player's language via EssentialsI18N. The console gets the server's
 * default language. Only loaded when EssentialsI18N is installed.
 */
final class I18nTextSource implements TextSource {

    private final I18n i18n;

    I18nTextSource() {
        this.i18n = EssentialsI18NProvider.get();
        i18n.registerDefaults(Messages.NAMESPACE, DefaultTexts.EN_US, DefaultTexts.ENGLISH);
        i18n.registerDefaults(Messages.NAMESPACE, DefaultTexts.ZH_TW, DefaultTexts.TRADITIONAL_CHINESE);
    }

    @Override
    public Component render(CommandSender recipient, String key, Object... args) {
        if (recipient instanceof Player player) {
            return i18n.component(player.getUniqueId(), Messages.NAMESPACE, key, args);
        }
        return i18n.component(i18n.defaultLocale(), Messages.NAMESPACE, key, args);
    }
}
