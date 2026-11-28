package com.sparxilium.essentialslite;

import com.sparxilium.essentialslite.module.ModuleManager;
import com.sparxilium.essentialslite.module.hello.HelloModule;
import com.sparxilium.essentialslite.module.sellhand.SellHandModule;
import com.sparxilium.essentialslite.module.sudo.SudoModule;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.List;
import org.bukkit.plugin.java.JavaPlugin;

public final class EssentialsLite extends JavaPlugin {

    private ModuleManager modules;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // Add keys for modules introduced in newer versions (they stay disabled).
        getConfig().options().copyDefaults(true);
        saveConfig();

        modules = new ModuleManager(this, List.of(
            new HelloModule(),
            new SudoModule(),
            new SellHandModule()
        ));
        modules.enableConfigured();

        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
            event -> modules.registerCommands(event.registrar()));
    }

    @Override
    public void onDisable() {
        if (modules != null) {
            modules.disableAll();
        }
    }
}
