package com.sparxilium.essentialslite.i18n;

import java.util.logging.Level;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * All player-facing messages. Uses EssentialsI18N (each player's language) when it is
 * installed, otherwise the built-in Traditional Chinese texts.
 * Keys and default texts are in {@link DefaultTexts}; namespace {@value #NAMESPACE}.
 */
public final class Messages {

    public static final String NAMESPACE = "essentialslite";

    private static volatile TextSource source = builtin();

    private Messages() {
    }

    public static void init(JavaPlugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("EssentialsI18N") == null) {
            source = builtin();
            plugin.getLogger().info("EssentialsI18N not installed; using built-in Traditional Chinese messages.");
            return;
        }
        try {
            source = new I18nTextSource();
            plugin.getLogger().info("Using EssentialsI18N for messages (namespace '" + NAMESPACE + "').");
        } catch (RuntimeException | LinkageError e) {
            source = builtin();
            plugin.getLogger().log(Level.WARNING,
                "EssentialsI18N is installed but could not be used; using built-in messages.", e);
        }
    }

    /** The message in the recipient's language. String args are plain text; Component args are kept. */
    public static Component get(CommandSender recipient, String key, Object... args) {
        return source.render(recipient, key, args);
    }

    public static void send(CommandSender recipient, String key, Object... args) {
        recipient.sendMessage(get(recipient, key, args));
    }

    private static TextSource builtin() {
        return new BuiltinTextSource(DefaultTexts.TRADITIONAL_CHINESE, DefaultTexts.ENGLISH);
    }
}
