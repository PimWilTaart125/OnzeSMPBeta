/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.staff;

import onzesmp.plugin.staff.StaffTools;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffBootstrap {
    private StaffBootstrap() {
    }

    public static void init(JavaPlugin javaPlugin) {
        String[] stringArray;
        StaffTools staffTools = new StaffTools(javaPlugin);
        for (String string : stringArray = new String[]{"staff", "stafftools", "invsee", "endersee", "freeze", "unfreeze", "vanish", "staffmode", "heal", "feed", "fly", "stafftp", "tphere", "whois", "stafflist", "punish"}) {
            PluginCommand pluginCommand = javaPlugin.getCommand(string);
            if (pluginCommand == null) continue;
            pluginCommand.setExecutor((CommandExecutor)staffTools);
            pluginCommand.setTabCompleter((TabCompleter)staffTools);
        }
        Bukkit.getPluginManager().registerEvents((Listener)staffTools, (Plugin)javaPlugin);
    }
}

