package com.sparxilium.essentialslite.module;

import com.sparxilium.essentialslite.EssentialsLite;
import io.papermc.paper.command.brigadier.Commands;

/**
 * A feature module. Modules are disabled by default and only loaded when
 * {@code modules.<id>.enabled} is true in config.yml.
 * <p>
 * 功能模組。模組預設停用，只有 config.yml 裡 {@code modules.<id>.enabled} 為 true 時才會載入。
 */
public interface Module {

    /**
     * Config key under {@code modules:}. Lowercase, no spaces.
     * <p>
     * 在 {@code modules:} 底下使用的設定 key，小寫、不含空白。
     *
     * @return the module id / 模組 id
     */
    String id();

    /**
     * Called once on plugin enable, only if the module is enabled in config.
     * <p>
     * 插件啟用時呼叫一次；只有在設定中啟用的模組才會被呼叫。
     *
     * @param plugin the plugin instance / 插件實例
     */
    default void enable(EssentialsLite plugin) {
    }

    /**
     * Registers this module's commands. Only called for enabled modules.
     * <p>
     * 註冊此模組的指令；只會替已啟用的模組呼叫。
     *
     * @param commands the Brigadier command registrar / Brigadier 指令註冊器
     */
    default void registerCommands(Commands commands) {
    }

    /**
     * Called on plugin disable, only if the module was enabled.
     * <p>
     * 插件停用時呼叫；只有已啟用的模組才會被呼叫。
     */
    default void disable() {
    }
}
