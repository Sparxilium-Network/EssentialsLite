package com.sparxilium.essentialslite.module;

import com.sparxilium.essentialslite.EssentialsLite;
import io.papermc.paper.command.brigadier.Commands;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.bukkit.configuration.ConfigurationSection;

/** Loads only the modules enabled in config.yml. */
public final class ModuleManager {

    private final EssentialsLite plugin;
    private final List<Module> available;
    private final List<Module> enabled = new ArrayList<>();

    public ModuleManager(EssentialsLite plugin, List<Module> available) {
        this.plugin = plugin;
        this.available = List.copyOf(available);
    }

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

    public void registerCommands(Commands commands) {
        for (Module module : enabled) {
            try {
                module.registerCommands(commands);
            } catch (RuntimeException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to register commands for module '" + module.id() + "'", e);
            }
        }
    }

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
