package com.sparxilium.essentialslite.module;

import com.sparxilium.essentialslite.EssentialsLite;
import io.papermc.paper.command.brigadier.Commands;

/**
 * A feature module. Modules are disabled by default and only loaded when
 * {@code modules.<id>.enabled} is true in config.yml.
 */
public interface Module {

    /** Config key under {@code modules:}. Lowercase, no spaces. */
    String id();

    /** Called once on plugin enable, only if the module is enabled in config. */
    default void enable(EssentialsLite plugin) {
    }

    /** Register this module's commands. Only called for enabled modules. */
    default void registerCommands(Commands commands) {
    }

    /** Called on plugin disable, only if the module was enabled. */
    default void disable() {
    }
}
