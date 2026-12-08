package com.sparxilium.essentialslite.module;

import com.sparxilium.essentialslite.EssentialsLite;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Loads only the modules enabled in config.yml. A module that fails is logged and
 * skipped without affecting the others.
 * <p>
 * 只載入 config.yml 裡啟用的模組。單一模組失敗只記錄 log 並略過，不影響其他模組。
 */
public final class ModuleManager {

    /** Plugin instance. / 插件實例。 */
    private final EssentialsLite plugin;
    /** Every module the plugin provides. / 插件提供的所有模組。 */
    private final List<Module> available;
    /** Modules that were enabled successfully, in order. / 成功啟用的模組（依啟用順序）。 */
    private final List<Module> enabled = new ArrayList<>();

    /**
     * Creates a manager for the given modules.
     * <p>
     * 建立管理這些模組的 ModuleManager。
     *
     * @param plugin the plugin instance / 插件實例
     * @param available every module the plugin provides / 插件提供的所有模組
     */
    public ModuleManager(EssentialsLite plugin, List<Module> available) {
        this.plugin = plugin;
        this.available = List.copyOf(available);
    }

    /**
     * Enables every module whose {@code modules.<id>.enabled} is true and logs the result.
     * <p>
     * 啟用所有 {@code modules.<id>.enabled} 為 true 的模組，並把結果寫進 log。
     */
    public void enableConfigured() {
        warnUnknownModules();

        for (Module module : available) {
            if (!plugin.getConfig().getBoolean("modules." + module.id() + ".enabled", false)) {
                continue;
            }
            try {
                module.enable(plugin);
                enabled.add(module);
            } catch (RuntimeException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to enable module '" + module.id() + "'", e);
            }
        }

        if (enabled.isEmpty()) {
            plugin.getLogger().info("No modules enabled. Enable them under 'modules:' in config.yml.");
        } else {
            plugin.getLogger().info("Enabled modules: "
                + enabled.stream().map(Module::id).collect(Collectors.joining(", ")));
        }
    }

    /**
     * Registers the commands of the enabled modules.
     * <p>
     * 註冊已啟用模組的指令。
     *
     * @param commands the Brigadier command registrar / Brigadier 指令註冊器
     */
    public void registerCommands(Commands commands) {
        for (Module module : enabled) {
            try {
                module.registerCommands(commands);
            } catch (RuntimeException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to register commands for module '" + module.id() + "'", e);
            }
        }
    }

    /**
     * Disables the enabled modules in reverse order of enabling.
     * <p>
     * 依啟用的相反順序停用所有已啟用的模組。
     */
    public void disableAll() {
        for (Module module : enabled.reversed()) {
            try {
                module.disable();
            } catch (RuntimeException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to disable module '" + module.id() + "'", e);
            }
        }
        enabled.clear();
    }

    /**
     * Warns about keys under {@code modules:} that match no module (usually a typo).
     * <p>
     * {@code modules:} 底下有對不上任何模組的 key 時發出警告（通常是打錯字）。
     */
    private void warnUnknownModules() {
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("modules");
        if (section == null) {
            return;
        }
        Set<String> known = available.stream().map(Module::id).collect(Collectors.toSet());
        for (String key : section.getKeys(false)) {
            if (!known.contains(key)) {
                plugin.getLogger().warning("Unknown module in config.yml: '" + key + "'");
            }
        }
    }
}
