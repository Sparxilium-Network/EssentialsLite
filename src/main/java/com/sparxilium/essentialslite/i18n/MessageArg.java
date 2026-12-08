package com.sparxilium.essentialslite.i18n;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * A named message argument: fills {@code {name}} in a text. Our own type, so modules
 * work whether or not EssentialsI18N is installed. Create with {@link Messages#arg}.
 * <p>
 * 具名訊息參數：代入文本中的 {@code {name}}。使用本插件自己的型別，
 * 有沒有安裝 EssentialsI18N 模組都能用。用 {@link Messages#arg} 建立。
 *
 * @param name the argument name, {@code [a-z][a-z0-9_]{0,31}} / 參數名稱，{@code [a-z][a-z0-9_]{0,31}}
 * @param value the value; strings are inserted as plain text, Components as they are
 *              / 值；字串以純文字插入，Component 原樣插入
 */
public record MessageArg(String name, Object value) {

    /** Same name rule as EssentialsI18N. / 與 EssentialsI18N 相同的名稱規則。 */
    private static final Pattern NAME = Pattern.compile("[a-z][a-z0-9_]{0,31}");

    /**
     * Checks the name.
     * <p>
     * 檢查參數名稱。
     *
     * @param name the argument name / 參數名稱
     * @param value the value / 值
     * @throws IllegalArgumentException if the name is invalid / 名稱不合法時
     */
    public MessageArg {
        Objects.requireNonNull(name, "name");
        if (!NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("Invalid argument name '" + name + "'");
        }
    }
}
