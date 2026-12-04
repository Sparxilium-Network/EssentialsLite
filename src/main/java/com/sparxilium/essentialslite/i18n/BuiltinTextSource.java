package com.sparxilium.essentialslite.i18n;

import java.util.Map;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;

/**
 * Used when EssentialsI18N is not installed: one fixed language for everyone,
 * formatted the same way EssentialsI18N does ({@code {0}} becomes a placeholder,
 * string arguments are inserted as plain text and never parsed as tags).
 */
final class BuiltinTextSource implements TextSource {

    private static final Pattern ARG = Pattern.compile("\\{(\\d{1,2})}");
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final Map<String, String> texts;
    private final Map<String, String> fallback;

    BuiltinTextSource(Map<String, String> texts, Map<String, String> fallback) {
        this.texts = texts;
        this.fallback = fallback;
    }

    @Override
    public Component render(CommandSender recipient, String key, Object... args) {
        String template = texts.getOrDefault(key, fallback.get(key));
        if (template == null) {
            return Component.text(Messages.NAMESPACE + ":" + key);
        }
        return format(template, args);
    }

    static Component format(String template, Object... args) {
        String tagged = ARG.matcher(template).replaceAll("<arg$1>");
        TagResolver.Builder resolvers = TagResolver.builder();
        for (int i = 0; i < args.length; i++) {
            String name = "arg" + i;
            if (args[i] instanceof ComponentLike component) {
                resolvers.resolver(Placeholder.component(name, component));
            } else {
                resolvers.resolver(Placeholder.unparsed(name, String.valueOf(args[i])));
            }
        }
        return MINI.deserialize(tagged, resolvers.build());
    }
}
