package com.sparxilium.essentialslite;

import com.sparxilium.essentialslite.i18n.Messages;
import com.sparxilium.essentialslite.module.ModuleManager;
import com.sparxilium.essentialslite.module.burn.BurnModule;
import com.sparxilium.essentialslite.module.feed.FeedModule;
import com.sparxilium.essentialslite.module.heal.HealModule;
import com.sparxilium.essentialslite.module.ice.IceModule;
import com.sparxilium.essentialslite.module.lightning.LightningModule;
import com.sparxilium.essentialslite.module.nuke.NukeModule;
import com.sparxilium.essentialslite.module.sellhand.SellHandModule;
import com.sparxilium.essentialslite.module.sudo.SudoModule;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.List;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Plugin entry point. Every feature is a {@link com.sparxilium.essentialslite.module.Module}
 * that stays off until it is enabled under {@code modules:} in config.yml.
 * <p>
 * 插件主類別。每個功能都是一個模組，要在 config.yml 的 {@code modules:} 底下啟用才會載入。
 */
public final class EssentialsLite extends JavaPlugin {

    /** The enabled modules. / 已啟用的模組。 */
    private ModuleManager modules;

    /**
     * Created by the server; do not instantiate.
     * <p>
     * 由伺服器建立，請勿自行建立。
     */
    public EssentialsLite() {
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // Add keys for modules introduced in newer versions (they stay disabled).
        // 把新版本加入的模組 key 補進使用者的 config.yml（新模組一樣預設停用）。
        getConfig().options().copyDefaults(true);
        saveConfig();

        // Pick the message source before any module can send a message.
        // 在任何模組發訊息之前，先決定訊息來源（EssentialsI18N 或內建文本）。
        Messages.init(this);

        // Every module the plugin knows about; only the enabled ones are loaded.
        // 插件提供的所有模組；只有設定為啟用的才會載入。
        modules = new ModuleManager(this, List.of(
            new SudoModule(),
            new SellHandModule(),
            new LightningModule(),
            new NukeModule(),
            new BurnModule(),
            new IceModule(),
            new HealModule(),
            new FeedModule()
        ));
        modules.enableConfigured();

        // Brigadier commands are registered through the lifecycle API, only for enabled modules.
        // Brigadier 指令透過 lifecycle API 註冊，而且只替已啟用的模組註冊。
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
