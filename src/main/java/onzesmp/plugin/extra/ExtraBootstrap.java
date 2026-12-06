/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import onzesmp.plugin.extra.AdminDebugTools;
import onzesmp.plugin.extra.ClaimVisualFix;
import onzesmp.plugin.extra.CrateManager;
import onzesmp.plugin.extra.ExtraFeatures;
import onzesmp.plugin.extra.HomeWarpGuiManager;
import onzesmp.plugin.extra.WorldPregenManager;
import onzesmp.plugin.managers.ClaimManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExtraBootstrap {
    private static volatile WorldPregenManager worldPregen;
    private static volatile ExtraFeatures extraFeatures;
    private static volatile CrateManager crateManager;
    private static volatile HomeWarpGuiManager homeWarpGui;

    private ExtraBootstrap() {
    }

    public static void init(JavaPlugin javaPlugin) {
        PluginCommand pluginCommand;
        String string;
        int n;
        int n2;
        String[] stringArray;
        try {
            AdminDebugTools adminDebugTools = new AdminDebugTools(javaPlugin);
            stringArray = new String[]{"reload", "osreload", "onzesmpreload", "test", "osmptest", "onzesmptest", "pluginfile", "buildinfo", "jarinfo", "onzesmpfile"};
            n2 = stringArray.length;
            for (n = 0; n < n2; ++n) {
                string = stringArray[n];
                pluginCommand = javaPlugin.getCommand(string);
                if (pluginCommand == null) continue;
                pluginCommand.setExecutor((CommandExecutor)adminDebugTools);
            }
            javaPlugin.getLogger().info("Admin tools geladen: /osreload, /osmptest en /pluginfile.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().severe("Admin tools konden niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
        try {
            worldPregen = new WorldPregenManager(javaPlugin);
            boolean bl = false;
            stringArray = new String[]{"pregen", "worldgen"};
            n2 = stringArray.length;
            for (n = 0; n < n2; ++n) {
                string = stringArray[n];
                pluginCommand = javaPlugin.getCommand(string);
                if (pluginCommand == null) continue;
                pluginCommand.setExecutor((CommandExecutor)worldPregen);
                pluginCommand.setTabCompleter((TabCompleter)worldPregen);
                bl = true;
            }
            if (!bl) {
                javaPlugin.getLogger().severe("World Pregen: commands ontbreken in plugin.yml.");
            } else {
                worldPregen.start();
                javaPlugin.getLogger().info("World Pregen geladen. Gebruik /pregen status.");
            }
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().severe("World Pregen kon niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
        try {
            extraFeatures = new ExtraFeatures(javaPlugin);
            for (String string2 : new String[]{"rtp", "npc"}) {
                pluginCommand = javaPlugin.getCommand(string2);
                if (pluginCommand == null) continue;
                pluginCommand.setExecutor((CommandExecutor)extraFeatures);
                pluginCommand.setTabCompleter((TabCompleter)extraFeatures);
            }
            Bukkit.getPluginManager().registerEvents((Listener)extraFeatures, (Plugin)javaPlugin);
            extraFeatures.start();
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("Extra features konden niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
        try {
            crateManager = new CrateManager(javaPlugin);
            for (String string3 : new String[]{"crate", "keyall"}) {
                pluginCommand = javaPlugin.getCommand(string3);
                if (pluginCommand == null) continue;
                pluginCommand.setExecutor((CommandExecutor)crateManager);
                pluginCommand.setTabCompleter((TabCompleter)crateManager);
            }
            Bukkit.getPluginManager().registerEvents((Listener)crateManager, (Plugin)javaPlugin);
            javaPlugin.getLogger().info("Crates geladen: /crates, /crate preview en fysieke crate-blocks.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().severe("Crates konden niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
        try {
            homeWarpGui = new HomeWarpGuiManager(javaPlugin);
            homeWarpGui.hookCommands();
            Bukkit.getPluginManager().registerEvents((Listener)homeWarpGui, (Plugin)javaPlugin);
            javaPlugin.getLogger().info("Home/Warp GUI geladen: /home, /homes, /warp en /warps.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().severe("Home/Warp GUI kon niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
        try {
            Field field = javaPlugin.getClass().getField("claimManager");
            field.setAccessible(true);
            Object object = field.get(javaPlugin);
            if (object instanceof ClaimManager) {
                ClaimManager claimManager = (ClaimManager)object;
                Bukkit.getPluginManager().registerEvents((Listener)new ClaimVisualFix(javaPlugin, claimManager), (Plugin)javaPlugin);
            }
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("Claim visuals konden niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    static int reloadExtras() {
        int n = 0;
        try {
            if (crateManager != null) {
                crateManager.reload();
                ++n;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            if (homeWarpGui != null) {
                homeWarpGui.reload();
                ++n;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (extraFeatures != null) {
            if (ExtraBootstrap.invokeNoArgs(extraFeatures, "refreshRegions")) {
                ++n;
            }
            if (ExtraBootstrap.invokeNoArgs(extraFeatures, "loadNpcs")) {
                ++n;
            }
        }
        if (worldPregen != null && ExtraBootstrap.invokeNoArgs(worldPregen, "loadSettings")) {
            ++n;
        }
        return n;
    }

    private static boolean invokeNoArgs(Object object, String string) {
        try {
            Method method = null;
            Class<?> clazz = object.getClass();
            while (clazz != null && method == null) {
                try {
                    method = clazz.getDeclaredMethod(string, new Class[0]);
                }
                catch (NoSuchMethodException noSuchMethodException) {
                    clazz = clazz.getSuperclass();
                }
            }
            if (method == null) {
                return false;
            }
            method.setAccessible(true);
            method.invoke(object, new Object[0]);
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    public static boolean isInsideSpawn(Location location) {
        return extraFeatures.insideSpawn(location);
    }
}

