package com.sparxilium.essentialslite.i18n;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

/**
 * Where message texts come from: EssentialsI18N or the built-in texts.
 * <p>
 * 訊息文本的來源：EssentialsI18N 或內建文本。
 */
interface TextSource {

    /**
     * Renders a message for a recipient.
     * <p>
     * 替收件者產生訊息。
     *
     * @param recipient who will receive the message (decides the language) / 收件者（決定語言）
     * @param key the message key / 訊息 key
     * @param args the {@code {0}}, {@code {1}}... arguments / {@code {0}}、{@code {1}}… 參數
     * @return the rendered message / 產生的訊息
     */
    Component render(CommandSender recipient, String key, Object... args);
}
