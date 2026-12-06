/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import onzesmp.plugin.extra.ExtraBootstrap;
import onzesmp.plugin.update.Theme196;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class AdminDebugTools
implements CommandExecutor {
    private static final String PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f";
    private static final String VERSION = "1.12.1";
    private final JavaPlugin plugin;

    public AdminDebugTools(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        if (!commandSender.hasPermission("onzesmp.admin")) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7c\u2716 Geen toestemming.");
            return true;
        }
        String string3 = string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        if (string2.contains("reload")) {
            this.doReload(commandSender);
            return true;
        }
        if (string2.contains("pluginfile") || string2.contains("buildinfo") || string2.contains("jarinfo") || string2.contains("onzesmpfile")) {
            this.sendFileInfo(commandSender);
            return true;
        }
        this.runTest(commandSender);
        return true;
    }

    private void doReload(CommandSender commandSender) {
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7eAlle OnzeSMP bestanden worden herladen...");
        ArrayList<String> arrayList = new ArrayList<String>();
        int n = 0;
        try {
            this.plugin.reloadConfig();
            ++n;
        }
        catch (Throwable throwable) {
            arrayList.add("config.yml: " + AdminDebugTools.shortError(throwable));
        }
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        linkedHashMap.put("ClaimManager", "rebuildRegionCache");
        linkedHashMap.put("LanguageManager", "load");
        linkedHashMap.put("JailManager", "reloadTasks");
        linkedHashMap.put("AntiCheatManager", "reload");
        linkedHashMap.put("PerformanceManager", "reload");
        linkedHashMap.put("EconomyManager", "reload");
        linkedHashMap.put("ChatMinigameManager", "reload");
        for (Field field : this.plugin.getClass().getDeclaredFields()) {
            try {
                String string;
                field.setAccessible(true);
                Object object = field.get(this.plugin);
                if (object == null || (string = (String)linkedHashMap.get(object.getClass().getSimpleName())) == null || !this.invokeNoArgs(object, string)) continue;
                ++n;
            }
            catch (LinkageError linkageError) {
                arrayList.add(field.getName() + ": optionele dependency ontbreekt");
            }
            catch (Throwable throwable) {
                arrayList.add(field.getName() + ": " + AdminDebugTools.shortError(throwable));
            }
        }
        try {
            n += ExtraBootstrap.reloadExtras();
        }
        catch (Throwable throwable) {
            arrayList.add("extra/crates: " + AdminDebugTools.shortError(throwable));
        }
        if (arrayList.isEmpty()) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 Reload klaar. \u00a7f" + n + " onderdelen opnieuw geladen.");
        } else {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7eReload klaar met \u00a7c" + arrayList.size() + " \u00a7efout(en).");
            for (String string : arrayList) {
                Theme196.send(commandSender, "\u00a78\u2022 \u00a7c" + string);
            }
        }
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Actieve build: \u00a7f" + this.jarFileName());
    }

    private boolean invokeNoArgs(Object object, String string) throws Exception {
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

    private void runTest(CommandSender commandSender) {
        Theme196.send(commandSender, "\u00a78\u00a7m----------------------------------------");
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP TEST \u00a78\u00bb \u00a7aBuild 1.12.1");
        Theme196.send(commandSender, "\u00a77Status: \u00a7a\u2713 Plugin draait");
        Theme196.send(commandSender, "\u00a77Actieve JAR: \u00a7f" + this.jarFileName());
        Theme196.send(commandSender, "\u00a77Crate command: \u00a7f" + (this.plugin.getCommand("crate") != null ? "\u00a7a\u2713" : "\u00a7c\u2716"));
        Theme196.send(commandSender, "\u00a77Pregen command: \u00a7f" + (this.plugin.getCommand("pregen") != null ? "\u00a7a\u2713" : "\u00a7c\u2716"));
        Theme196.send(commandSender, "\u00a77Admin reload: \u00a7f" + (this.plugin.getCommand("osreload") != null ? "\u00a7a\u2713" : "\u00a7c\u2716"));
        Theme196.send(commandSender, "\u00a78\u00a7m----------------------------------------");
    }

    private void sendFileInfo(CommandSender commandSender) {
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Actieve JAR: \u00a7f" + this.jarFileName());
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Interne build: \u00a7fOnzeSMPBeta v1.12.1");
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Namespaced command: \u00a7f/onzesmpbeta:pluginfile");
    }

    private String jarFileName() {
        try {
            URI uRI = this.plugin.getClass().getProtectionDomain().getCodeSource().getLocation().toURI();
            return new File(uRI).getName();
        }
        catch (Throwable throwable) {
            return "Onbekend (build 1.12.1)";
        }
    }

    private static String shortError(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + (String)(throwable2.getMessage() == null ? "" : ": " + throwable2.getMessage());
    }
}

