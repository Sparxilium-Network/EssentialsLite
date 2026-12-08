package com.sparxilium.essentialslite.i18n;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;

/**
 * Used when EssentialsI18N is not installed: one fixed language for everyone, read from the
 * same {@code lang/*.json} files and formatted the same way EssentialsI18N does
 * ({@code {name}} becomes a placeholder, string arguments are inserted as plain text and
 * never parsed as tags).
 * <p>
 * 沒有安裝 EssentialsI18N 時使用：所有人看到同一種語言，讀取同一組 {@code lang/*.json}，
 * 格式化方式與 EssentialsI18N 相同（{@code {name}} 轉成 placeholder，字串參數以純文字插入，不會被解析成標籤）。
 */
final class BuiltinTextSource implements TextSource {

    /** Language everyone sees. / 所有人看到的語言。 */
    private static final String MAIN_LOCALE = "zh_tw";
    /** Language used for keys the main one lacks. / 主要語言缺少 key 時使用的語言。 */
    private static final String FALLBACK_LOCALE = "en_us";
    /** Matches {@code {name}}, same rule as EssentialsI18N. / 比對 {@code {name}}，規則與 EssentialsI18N 相同。 */
    private static final Pattern NAMED = Pattern.compile("\\{([a-z][a-z0-9_]{0,31})}");
    /** Prefix of the generated MiniMessage tags. / 產生的 MiniMessage 標籤前綴。 */
    private static final String PREFIX = "ph_";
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
    private BuiltinTextSource(Map<String, String> texts, Map<String, String> fallback) {
        this.texts = texts;
        this.fallback = fallback;
    }

    /**
     * Reads Traditional Chinese with English for missing keys from the jar.
     * <p>
     * 從 jar 讀取繁體中文，缺少的 key 用英文補。
     *
     * @return the built-in source / 內建文本來源
     * @throws UncheckedIOException if a language file is missing or invalid / 語言檔不存在或格式錯誤時
     */
    static BuiltinTextSource load() {
        return new BuiltinTextSource(read(MAIN_LOCALE), read(FALLBACK_LOCALE));
    }

    /**
     * Reads one {@code lang/<locale>.json}. Nested objects are joined with {@code .},
     * arrays are joined with newlines, matching EssentialsI18N.
     * <p>
     * 讀取一個 {@code lang/<語言代碼>.json}。巢狀物件以 {@code .} 接成 key，陣列以換行接成一段，與 EssentialsI18N 相同。
     *
     * @param locale the locale code / 語言代碼
     * @return key to text / key 對應文本
     */
    private static Map<String, String> read(String locale) {
        String path = Messages.LANG_DIR + "/" + locale + ".json";
        try (InputStream in = BuiltinTextSource.class.getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Missing " + path + " in the jar");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                Map<String, String> out = new HashMap<>();
                flatten("", JsonParser.parseReader(reader).getAsJsonObject(), out);
                return Map.copyOf(out);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + path, e);
        }
    }

    /**
     * Recursive step of {@link #read}.
     * <p>
     * {@link #read} 的遞迴步驟。
     *
     * @param prefix key prefix so far, empty at the top / 目前的 key 前綴，最上層為空字串
     * @param object the object to walk / 要走訪的物件
     * @param out where the flat keys go / 放平面 key 的 Map
     */
    private static void flatten(String prefix, JsonObject object, Map<String, String> out) {
        for (Map.Entry<String, JsonElement> e : object.entrySet()) {
            String key = prefix + e.getKey();
            JsonElement value = e.getValue();
            if (value.isJsonObject()) {
                flatten(key + ".", value.getAsJsonObject(), out);
            } else if (value.isJsonArray()) {
                StringBuilder joined = new StringBuilder();
                value.getAsJsonArray().forEach(line -> {
                    if (!joined.isEmpty()) {
                        joined.append('\n');
                    }
                    joined.append(line.getAsString());
                });
                out.put(key, joined.toString());
            } else {
                out.put(key, value.getAsString());
            }
        }
    }

    @Override
    public Component render(CommandSender recipient, String key, MessageArg... args) {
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
     * A {@code {name}} without a matching argument is left as it is.
     * <p>
     * 格式化 MiniMessage 模板。字串參數以不解析的方式插入，玩家輸入無法注入標籤；
     * {@link ComponentLike} 參數則原樣插入。沒有對應參數的 {@code {name}} 保持原樣。
     *
     * @param template the text with {@code {name}} arguments / 含 {@code {name}} 參數的文本
     * @param args the arguments / 參數
     * @return the formatted message / 格式化後的訊息
     */
    static Component format(String template, MessageArg... args) {
        TagResolver.Builder resolvers = TagResolver.builder();
        Map<String, Object> named = new HashMap<>();
        for (MessageArg arg : args) {
            if (named.putIfAbsent(arg.name(), Objects.requireNonNullElse(arg.value(), "null")) != null) {
                throw new IllegalArgumentException("Duplicate argument name '" + arg.name() + "'");
            }
            String tag = PREFIX + arg.name();
            resolvers.resolver(arg.value() instanceof ComponentLike component
                ? Placeholder.component(tag, component)
                : Placeholder.unparsed(tag, String.valueOf(arg.value())));
        }
        String tagged = NAMED.matcher(template).replaceAll(m -> named.containsKey(m.group(1))
            ? "<" + PREFIX + m.group(1) + ">"
            : Matcher.quoteReplacement(m.group()));
        return MINI.deserialize(tagged, resolvers.build());
    }
}
