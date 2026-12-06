/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import onzesmp.plugin.extra.OnzeSMPPlaceholderExpansion;
import onzesmp.plugin.extra.SmpCommands;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

public final class SmpEnhancements {
    private static volatile boolean initialized;

    private SmpEnhancements() {
    }

    public static synchronized void init(Object object) {
        if (initialized || !(object instanceof JavaPlugin)) {
            return;
        }
        JavaPlugin javaPlugin = (JavaPlugin)object;
        initialized = true;
        try {
            OnzeSMPPlaceholderExpansion.tryRegister(javaPlugin);
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("OnzeSMP PAPI init: " + String.valueOf(throwable));
        }
        try {
            SmpCommands smpCommands = new SmpCommands(javaPlugin);
            for (String string : new String[]{"stats", "ping", "seen", "coords", "serverinfo", "rules"}) {
                PluginCommand pluginCommand = javaPlugin.getCommand(string);
                if (pluginCommand != null) {
                    pluginCommand.setExecutor((CommandExecutor)smpCommands);
                    pluginCommand.setTabCompleter((TabCompleter)smpCommands);
                    continue;
                }
                javaPlugin.getLogger().warning("SMP command ontbreekt in plugin.yml: " + string);
            }
            javaPlugin.getLogger().info("SMP extras geladen: /stats, /ping, /seen, /coords, /serverinfo, /rules.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("SMP extras konden niet volledig laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }
}

