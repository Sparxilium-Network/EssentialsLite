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
 * <p>
 * 沒有安裝 EssentialsI18N 時使用：所有人看到同一種語言，格式化方式與 EssentialsI18N 相同
 * （{@code {0}} 轉成 placeholder，字串參數以純文字插入，不會被解析成標籤）。
 */
final class BuiltinTextSource implements TextSource {

    /** Matches {@code {0}} to {@code {99}}. / 比對 {@code {0}} 到 {@code {99}}。 */
    private static final Pattern ARG = Pattern.compile("\\{(\\d{1,2})}");
    /** Shared MiniMessage parser. / 共用的 MiniMessage 解析器。 */
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    /** Texts everyone sees. / 所有人看到的文本。 */
    private final Map<String, String> texts;
    /** Used for keys missing from {@link #texts}. / {@link #texts} 缺少 key 時使用。 */
    private final Map<String, String> fallback;

    /**
     * Creates a source with a main language and a fallback for missing keys.
     * <p>
     * 建立一個有主要語言、並以備用語言補缺少 key 的文本來源。
     *
     * @param texts texts in the language everyone sees / 所有人看到的語言文本
     * @param fallback texts used when a key is missing / key 缺少時使用的文本
     */
    BuiltinTextSource(Map<String, String> texts, Map<String, String> fallback) {
        this.texts = texts;
        this.fallback = fallback;
    }

    @Override
    public Component render(CommandSender recipient, String key, Object... args) {
        String template = texts.getOrDefault(key, fallback.get(key));
        if (template == null) {
            // Unknown key: show it so the mistake is visible.
            // 未知的 key：直接顯示 key，讓錯誤容易被發現。
            return Component.text(Messages.NAMESPACE + ":" + key);
        }
        return format(template, args);
    }

    /**
     * Formats a MiniMessage template. Strings are inserted unparsed, so player input
     * can never inject tags; {@link ComponentLike} arguments are inserted as they are.
     * <p>
     * 格式化 MiniMessage 模板。字串參數以不解析的方式插入，玩家輸入無法注入標籤；
     * {@link ComponentLike} 參數則原樣插入。
     *
     * @param template the text with {@code {n}} arguments / 含 {@code {n}} 參數的文本
     * @param args the arguments / 參數
     * @return the formatted message / 格式化後的訊息
     */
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
