/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import onzesmp.plugin.extra.FancyCrateSystem;
import onzesmp.plugin.update.Theme196;

public final class CreateCrateBridge {
    private static final String PREFIX = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private static final String HOLO_TAG = "onzesmp_crate_holo";
    private static Object executorProxy;
    private static Object tabProxy;

    private CreateCrateBridge() {
    }

    public static void register(Object object3) {
        try {
            ClassLoader classLoader = object3.getClass().getClassLoader();
            Object object4 = object3.getClass().getMethod("getCommand", String.class).invoke(object3, "createcrate");
            if (object4 == null) {
                CreateCrateBridge.log(object3, "CreateCrate: command ontbreekt in plugin.yml.");
                return;
            }
            Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
            executorProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object2, method, objectArray) -> {
                if (method.getName().equals("onCommand") && objectArray != null && objectArray.length >= 4) {
                    return CreateCrateBridge.handleCreate(object3, objectArray[0], objectArray[1], String.valueOf(objectArray[2]), (String[])objectArray[3]);
                }
                return CreateCrateBridge.defaultValue(method.getReturnType());
            });
            tabProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
                if (method.getName().equals("onTabComplete") && objectArray != null && objectArray.length >= 4) {
                    String[] stringArray = (String[])objectArray[3];
                    if (stringArray.length <= 1) {
                        return CreateCrateBridge.filter(List.of("common", "rare", "epic", "end", "crate"), stringArray.length == 0 ? "" : stringArray[0]);
                    }
                    if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("crate")) {
                        return CreateCrateBridge.filter(List.of("common", "rare", "epic", "end"), stringArray[1]);
                    }
                    return List.of();
                }
                return List.of();
            });
            object4.getClass().getMethod("setExecutor", clazz).invoke(object4, executorProxy);
            object4.getClass().getMethod("setTabCompleter", clazz2).invoke(object4, tabProxy);
            CreateCrateBridge.scheduleVisualRefresh(object3);
            CreateCrateBridge.scheduleManagerHealthCheck(object3);
            FancyCrateSystem.register(object3);
            CreateCrateBridge.log(object3, "CreateCrate geladen: /createcrate <common|rare|epic|end>.");
        }
        catch (Throwable throwable) {
            CreateCrateBridge.log(object3, "CreateCrate kon niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    private static boolean handleCreate(Object object, Object object2, Object object3, String string, String[] stringArray) {
        try {
            if (!CreateCrateBridge.hasAdmin(object2)) {
                CreateCrateBridge.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe hebt geen toegang tot /createcrate.");
                return true;
            }
            if (!CreateCrateBridge.isPlayer(object2)) {
                CreateCrateBridge.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik dit command in-game.");
                return true;
            }
            if (stringArray.length == 0) {
                CreateCrateBridge.sendUsage(object2);
                return true;
            }
            String string2 = stringArray[0].equalsIgnoreCase("crate") ? (stringArray.length == 1 ? "common" : CreateCrateBridge.normalize(stringArray[1])) : CreateCrateBridge.normalize(stringArray[0]);
            if (string2 == null) {
                CreateCrateBridge.sendUsage(object2);
                return true;
            }
            Object object4 = object2.getClass().getMethod("getTargetBlockExact", Integer.TYPE).invoke(object2, 7);
            if (object4 == null) {
                CreateCrateBridge.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cKijk naar het block dat de crate moet worden.");
                return true;
            }
            Object object5 = CreateCrateBridge.ensureCrateManager(object);
            if (object5 == null) {
                CreateCrateBridge.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cCrateManager kon niet worden geladen. Check de console voor de exacte fout.");
                return true;
            }
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.command.CommandSender", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.command.Command", true, classLoader);
            Method method = object5.getClass().getMethod("onCommand", clazz, clazz2, String.class, String[].class);
            Object object6 = method.invoke(object5, object2, object3, "crate", new String[]{"set", string2});
            CreateCrateBridge.styleBlock(object, object4, string2, true);
            CreateCrateBridge.sendFancyConfirmation(object2, string2);
            return object6 instanceof Boolean ? (Boolean)object6 : true;
        }
        catch (Throwable throwable) {
            CreateCrateBridge.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cKon crate niet maken: " + throwable.getClass().getSimpleName());
            CreateCrateBridge.log(object, "CreateCrate fout: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
            return true;
        }
    }

    private static Object ensureCrateManager(Object object) {
        try {
            Object throwable;
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz2 = Class.forName("onzesmp.plugin.extra.ExtraBootstrap", true, classLoader);
            Field field = clazz2.getDeclaredField("crateManager");
            field.setAccessible(true);
            Object object2 = field.get(null);
            if (object2 != null) {
                return object2;
            }
            CreateCrateBridge.log(object, "CrateManager ontbrak; automatische herstelpoging gestart.");
            Class<?> clazz3 = Class.forName("onzesmp.plugin.extra.CrateManager", true, classLoader);
            Class<?> clazz4 = Class.forName("org.bukkit.plugin.java.JavaPlugin", true, classLoader);
            Object obj = clazz3.getConstructor(clazz4).newInstance(object);
            field.set(null, obj);
            Class<?> clazz5 = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
            Class<?> clazz6 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
            for (String object3 : List.of("crate", "keyall")) {
                try {
                    throwable = object.getClass().getMethod("getCommand", String.class).invoke(object, object3);
                    if (throwable == null) continue;
                    throwable.getClass().getMethod("setExecutor", clazz5).invoke(throwable, obj);
                    throwable.getClass().getMethod("setTabCompleter", clazz6).invoke(throwable, obj);
                }
                catch (Throwable throwable2) {}
            }
            try {
                Object object4 = object.getClass().getMethod("getServer", new Class[0]).invoke(object, new Object[0]);
                Object object3 = object4.getClass().getMethod("getPluginManager", new Class[0]).invoke(object4, new Object[0]);
                throwable = Class.forName("org.bukkit.event.Listener", true, classLoader);
                Class<?> clazz = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
                object3.getClass().getMethod("registerEvents", new Class[]{(Class)throwable, clazz}).invoke(object3, new Object[]{obj, object});
            }
            catch (Throwable throwable3) {
                CreateCrateBridge.log(object, "CrateManager hersteld, maar events konden niet koppelen: " + throwable3.getClass().getSimpleName() + ": " + throwable3.getMessage());
            }
            CreateCrateBridge.log(object, "CrateManager automatisch hersteld en geladen.");
            return obj;
        }
        catch (Throwable throwable) {
            CreateCrateBridge.log(object, "CrateManager herstel mislukt: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
            return null;
        }
    }

    private static String normalize(String string) {
        String string2;
        if (string == null) {
            return null;
        }
        return switch (string2 = string.toLowerCase(Locale.ROOT).replace("_crate", "").replace("crate", "").trim()) {
            case "common", "rare", "epic", "end" -> string2;
            default -> null;
        };
    }

    private static void sendUsage(Object object) {
        CreateCrateBridge.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/createcrate <common|rare|epic|end>\u00a7f.");
        CreateCrateBridge.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a77Ook geldig: \u00a7d/createcrate crate <type>\u00a77.");
    }

    private static void sendFancyConfirmation(Object object, String string) {
        String string2 = switch (string) {
            case "rare" -> "\u00a7b\u00a7l\u2727\u2727 RARE CRATE \u2727\u2727";
            case "epic" -> "\u00a7d\u00a7l\u2726\u2726 EPIC CRATE \u2726\u2726";
            case "end" -> "\u00a75\u00a7l\u2726\u00a7d\u2726\u00a76\u2726 END CRATE \u00a76\u2726\u00a7d\u2726\u00a75\u2726";
            default -> "\u00a76\u00a7l\u2726 COMMON CRATE \u2726";
        };
        String string3 = switch (string) {
            case "rare" -> "block.amethyst_block.chime";
            case "epic" -> "entity.evoker.prepare_summon";
            case "end" -> "entity.ender_dragon.growl";
            default -> "block.barrel.open";
        };
        try {
            object.getClass().getMethod("sendTitle", String.class, String.class, Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(object, string2, "\u00a7eKlaar! \u00a7fLeft-click met een key", 5, 35, 10);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            Object object2 = object.getClass().getMethod("getLocation", new Class[0]).invoke(object, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.Location", true, object.getClass().getClassLoader());
            object.getClass().getMethod("playSound", clazz, String.class, Float.TYPE, Float.TYPE).invoke(object, object2, string3, Float.valueOf(1.0f), Float.valueOf(string.equals("end") ? 0.75f : 1.15f));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        CreateCrateBridge.send(object, PREFIX + string2 + " \u00a7faangemaakt! \u00a7eLEFT-CLICK \u00a7fmet de juiste key om de roulette te openen!");
    }

    private static void styleBlock(Object object, Object object2, String string, boolean bl) {
        try {
            if (bl) {
                String string2 = switch (string) {
                    case "rare" -> "TRAPPED_CHEST";
                    case "epic" -> "ENDER_CHEST";
                    case "end" -> "ENDER_CHEST";
                    default -> "CHEST";
                };
                Object object3 = object.getClass().getClassLoader();
                Class<?> clazz = Class.forName("org.bukkit.Material", true, (ClassLoader)object3);
                Object object4 = clazz.getMethod("matchMaterial", String.class).invoke(null, string2);
                if (object4 != null) {
                    object2.getClass().getMethod("setType", clazz).invoke(object2, object4);
                }
            }
            CreateCrateBridge.spawnHologram(object, object2, string);
        }
        catch (Throwable throwable) {
            CreateCrateBridge.log(object, "Crate styling waarschuwing: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    private static void spawnHologram(Object object, Object object2, String string) {
        try {
            Object object3 = object2.getClass().getMethod("getLocation", new Class[0]).invoke(object2, new Object[0]);
            Object object4 = object2.getClass().getMethod("getWorld", new Class[0]).invoke(object2, new Object[0]);
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.Location", true, classLoader);
            clazz.getMethod("add", Double.TYPE, Double.TYPE, Double.TYPE).invoke(object3, 0.5, 1.35, 0.5);
            CreateCrateBridge.removeNearbyHolos(object4, object3);
            Class<?> clazz2 = Class.forName("org.bukkit.entity.EntityType", true, classLoader);
            Object object5 = clazz2.getField("ARMOR_STAND").get(null);
            Object object6 = object4.getClass().getMethod("spawnEntity", clazz, clazz2).invoke(object4, object3, object5);
            String string2 = switch (string) {
                case "rare" -> "\u00a7b\u00a7l\u2727\u2727 RARE CRATE \u2727\u2727";
                case "epic" -> "\u00a7d\u00a7l\u2726\u2726 EPIC CRATE \u2726\u2726";
                case "end" -> "\u00a75\u00a7l\u2726\u00a7d\u2726\u00a76\u2726 \u00a75END CRATE \u00a76\u2726\u00a7d\u2726\u00a75\u2726";
                default -> "\u00a76\u00a7l\u2726 COMMON CRATE \u2726";
            };
            CreateCrateBridge.invokeIfPresent(object6, "setCustomName", new Class[]{String.class}, string2);
            CreateCrateBridge.invokeIfPresent(object6, "setCustomNameVisible", new Class[]{Boolean.TYPE}, true);
            CreateCrateBridge.invokeIfPresent(object6, "setInvisible", new Class[]{Boolean.TYPE}, true);
            CreateCrateBridge.invokeIfPresent(object6, "setMarker", new Class[]{Boolean.TYPE}, true);
            CreateCrateBridge.invokeIfPresent(object6, "setGravity", new Class[]{Boolean.TYPE}, false);
            CreateCrateBridge.invokeIfPresent(object6, "setInvulnerable", new Class[]{Boolean.TYPE}, true);
            CreateCrateBridge.invokeIfPresent(object6, "setSilent", new Class[]{Boolean.TYPE}, true);
            CreateCrateBridge.invokeIfPresent(object6, "setSmall", new Class[]{Boolean.TYPE}, true);
            CreateCrateBridge.invokeIfPresent(object6, "addScoreboardTag", new Class[]{String.class}, HOLO_TAG);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void removeNearbyHolos(Object object, Object object2) {
        try {
            Class<?> clazz = object2.getClass();
            Object object3 = object.getClass().getMethod("getNearbyEntities", clazz, Double.TYPE, Double.TYPE, Double.TYPE).invoke(object, object2, 1.25, 2.25, 1.25);
            if (object3 instanceof Iterable) {
                Iterable iterable = (Iterable)object3;
                for (Object t : iterable) {
                    try {
                        Set set;
                        Object object4 = t.getClass().getMethod("getScoreboardTags", new Class[0]).invoke(t, new Object[0]);
                        if (!(object4 instanceof Set) || !(set = (Set)object4).contains(HOLO_TAG)) continue;
                        t.getClass().getMethod("remove", new Class[0]).invoke(t, new Object[0]);
                    }
                    catch (Throwable throwable) {}
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void scheduleManagerHealthCheck(Object object) {
        try {
            Object object2 = object.getClass().getMethod("getServer", new Class[0]).invoke(object, new Object[0]);
            Object object3 = object2.getClass().getMethod("getScheduler", new Class[0]).invoke(object2, new Object[0]);
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
            Method method = object3.getClass().getMethod("runTaskLater", clazz, Runnable.class, Long.TYPE);
            method.invoke(object3, new Object[]{object, (Runnable)() -> CreateCrateBridge.ensureCrateManager(object), 1L});
        }
        catch (Throwable throwable) {
            CreateCrateBridge.log(object, "CrateManager health-check kon niet gepland worden: " + throwable.getClass().getSimpleName());
        }
    }

    private static void scheduleVisualRefresh(Object object) {
        try {
            Object object2 = object.getClass().getMethod("getServer", new Class[0]).invoke(object, new Object[0]);
            Object object3 = object2.getClass().getMethod("getScheduler", new Class[0]).invoke(object2, new Object[0]);
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
            Method method = object3.getClass().getMethod("runTaskLater", clazz, Runnable.class, Long.TYPE);
            method.invoke(object3, new Object[]{object, (Runnable)() -> CreateCrateBridge.refreshAllVisuals(object), 40L});
        }
        catch (Throwable throwable) {
            CreateCrateBridge.log(object, "Crate visual refresh kon niet gepland worden: " + throwable.getClass().getSimpleName());
        }
    }

    private static void refreshAllVisuals(Object object) {
        try {
            File file = (File)object.getClass().getMethod("getDataFolder", new Class[0]).invoke(object, new Object[0]);
            File file2 = new File(file, "crates.properties");
            if (!file2.exists()) {
                return;
            }
            Properties properties = new Properties();
            try (Reader reader = new InputStreamReader((InputStream)new FileInputStream(file2), StandardCharsets.UTF_8);){
                properties.load(reader);
            }
            Object object2 = object.getClass().getMethod("getServer", new Class[0]).invoke(object, new Object[0]);
            for (String string : properties.stringPropertyNames()) {
                String string2;
                String[] stringArray = string.split(";");
                if (stringArray.length != 4 || (string2 = CreateCrateBridge.normalize(properties.getProperty(string))) == null) continue;
                try {
                    Object object3 = object2.getClass().getMethod("getWorld", String.class).invoke(object2, stringArray[0]);
                    if (object3 == null) continue;
                    Object object4 = object3.getClass().getMethod("getBlockAt", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(object3, Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3]));
                    CreateCrateBridge.styleBlock(object, object4, string2, true);
                }
                catch (Throwable throwable) {}
            }
        }
        catch (Throwable throwable) {
            CreateCrateBridge.log(object, "Crate visuals refresh fout: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    private static boolean isPlayer(Object object) {
        try {
            return Class.forName("org.bukkit.entity.Player", true, object.getClass().getClassLoader()).isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean hasAdmin(Object object) {
        try {
            Method method = object.getClass().getMethod("hasPermission", String.class);
            if (Boolean.TRUE.equals(method.invoke(object, "onzesmp.crates.admin"))) {
                return true;
            }
            if (Boolean.TRUE.equals(method.invoke(object, "onzesmp.admin"))) {
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            return Boolean.TRUE.equals(object.getClass().getMethod("isOp", new Class[0]).invoke(object, new Object[0]));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            object.getClass().getMethod("sendMessage", String.class).invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static List<String> filter(List<String> list, String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static void invokeIfPresent(Object object, String string, Class<?>[] classArray, Object ... objectArray) {
        try {
            object.getClass().getMethod(string, classArray).invoke(object, objectArray);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object defaultValue(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return null;
        }
        if (clazz == Boolean.TYPE) {
            return false;
        }
        if (clazz == Character.TYPE) {
            return Character.valueOf('\u0000');
        }
        if (clazz == Byte.TYPE) {
            return (byte)0;
        }
        if (clazz == Short.TYPE) {
            return (short)0;
        }
        if (clazz == Integer.TYPE) {
            return 0;
        }
        if (clazz == Long.TYPE) {
            return 0L;
        }
        if (clazz == Float.TYPE) {
            return Float.valueOf(0.0f);
        }
        if (clazz == Double.TYPE) {
            return 0.0;
        }
        return null;
    }

    private static void log(Object object, String string) {
        try {
            Object object2 = object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]);
            object2.getClass().getMethod("info", String.class).invoke(object2, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

