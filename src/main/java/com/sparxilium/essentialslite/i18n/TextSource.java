package com.sparxilium.essentialslite.i18n;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

/** Where message texts come from: EssentialsI18N or the built-in texts. */
interface TextSource {

    Component render(CommandSender recipient, String key, Object... args);
}
