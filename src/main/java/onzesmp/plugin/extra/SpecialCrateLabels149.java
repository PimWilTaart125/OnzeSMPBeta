/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public final class SpecialCrateLabels149 {
    private static final String TAG_PREFIX = "onzesmp_special_crate_label:";
    private static Object plugin;
    private static boolean initialized;
    private static final List<Object> KEEP;

    private SpecialCrateLabels149() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            SpecialCrateLabels149.schedule(SpecialCrateLabels149::safeRefresh, 40L);
            SpecialCrateLabels149.scheduleTimer(SpecialCrateLabels149::safeRefresh, 200L, 200L);
            SpecialCrateLabels149.log("Daily/Weekly crate labels geladen.", false);
        }
        catch (Throwable throwable) {
            SpecialCrateLabels149.log("Crate labels konden niet starten: " + SpecialCrateLabels149.root(throwable), true);
        }
    }

    public static void refreshSoon() {
        if (plugin == null) {
            return;
        }
        try {
            SpecialCrateLabels149.schedule(SpecialCrateLabels149::safeRefresh, 1L);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void safeRefresh() {
        try {
            SpecialCrateLabels149.refresh();
        }
        catch (Throwable throwable) {
            SpecialCrateLabels149.log("Crate labels refresh: " + SpecialCrateLabels149.root(throwable), true);
        }
    }

    private static void refresh() throws Throwable {
        Map<String, String> map = SpecialCrateLabels149.readCrates();
        HashSet<String> hashSet = new HashSet<String>(map.keySet());
        SpecialCrateLabels149.removeStaleLabels(hashSet);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String string;
            String string2 = entry.getKey();
            String string3 = string = entry.getValue() == null ? "" : entry.getValue().trim().toUpperCase(Locale.ROOT);
            if (!string.equals("DAILY") && !string.equals("WEEKLY")) continue;
            if (!SpecialCrateLabels149.hasLabel(string2, "title")) {
                SpecialCrateLabels149.spawnLine(string2, string, "title");
            }
            if (SpecialCrateLabels149.hasLabel(string2, "hint")) continue;
            SpecialCrateLabels149.spawnLine(string2, string, "hint");
        }
    }

    private static Map<String, String> readCrates() {
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        try {
            File file = (File)SpecialCrateLabels149.call0(plugin, "getDataFolder");
            File file2 = new File(file, "special-crates.properties");
            if (!file2.isFile()) {
                return linkedHashMap;
            }
            Properties properties = new Properties();
            try (FileInputStream fileInputStream = new FileInputStream(file2);){
                properties.load(fileInputStream);
            }
            for (String string : properties.stringPropertyNames()) {
                linkedHashMap.put(string, properties.getProperty(string));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return linkedHashMap;
    }

    private static void removeStaleLabels(Set<String> set) throws Throwable {
        Object object = SpecialCrateLabels149.call0(plugin, "getServer");
        Collection collection = (Collection)SpecialCrateLabels149.call0(object, "getWorlds");
        for (Object e : collection) {
            Collection collection2 = (Collection)SpecialCrateLabels149.call0(e, "getEntities");
            block5: for (Object e2 : new ArrayList(collection2)) {
                Set set2;
                try {
                    set2 = (Set)SpecialCrateLabels149.call0(e2, "getScoreboardTags");
                }
                catch (Throwable throwable) {
                    continue;
                }
                if (set2 == null) continue;
                for (Object e3 : set2) {
                    String string = String.valueOf(e3);
                    if (!string.startsWith(TAG_PREFIX)) continue;
                    String string2 = string.substring(TAG_PREFIX.length());
                    int n = string2.lastIndexOf(58);
                    String string3 = n > 0 ? string2.substring(0, n) : string2;
                    if (set.contains(string3)) continue block5;
                    try {
                        SpecialCrateLabels149.call0(e2, "remove");
                    }
                    catch (Throwable throwable) {}
                    continue block5;
                }
            }
        }
    }

    private static boolean hasLabel(String string, String string2) throws Throwable {
        String string3 = TAG_PREFIX + string + ":" + string2;
        String[] stringArray = SpecialCrateLabels149.parseKey(string);
        if (stringArray == null) {
            return true;
        }
        Object object = SpecialCrateLabels149.call0(plugin, "getServer");
        Object object2 = SpecialCrateLabels149.callCompatible(object, "getWorld", stringArray[0]);
        if (object2 == null) {
            return true;
        }
        Collection collection = (Collection)SpecialCrateLabels149.call0(object2, "getEntities");
        for (Object e : collection) {
            try {
                Set set = (Set)SpecialCrateLabels149.call0(e, "getScoreboardTags");
                if (set == null || !set.contains(string3)) continue;
                return true;
            }
            catch (Throwable throwable) {
            }
        }
        return false;
    }

    private static void spawnLine(String string, String string2, String string3) throws Throwable {
        Class<?> clazz;
        Enum enum_;
        String[] stringArray = SpecialCrateLabels149.parseKey(string);
        if (stringArray == null) {
            return;
        }
        Object object = SpecialCrateLabels149.call0(plugin, "getServer");
        Object object2 = SpecialCrateLabels149.callCompatible(object, "getWorld", stringArray[0]);
        if (object2 == null) {
            return;
        }
        int n = Integer.parseInt(stringArray[1]);
        int n2 = Integer.parseInt(stringArray[2]);
        int n3 = Integer.parseInt(stringArray[3]);
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz2 = Class.forName("org.bukkit.World", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.Location", true, classLoader);
        Object obj = clazz3.getConstructor(clazz2, Double.TYPE, Double.TYPE, Double.TYPE).newInstance(object2, (double)n + 0.5, (double)n2 + (string3.equals("title") ? 1.75 : 1.48), (double)n3 + 0.5);
        Object object3 = SpecialCrateLabels149.callCompatible(object2, "spawnEntity", obj, enum_ = Enum.valueOf((clazz = Class.forName("org.bukkit.entity.EntityType", true, classLoader)).asSubclass(Enum.class), "ARMOR_STAND"));
        if (object3 == null) {
            return;
        }
        String string4 = string3.equals("title") ? (string2.equals("DAILY") ? "\u00a7b\u00a7l\u2726 DAILY CRATE \u2726" : "\u00a7d\u00a7l\u2726 WEEKLY CRATE \u2726") : (string2.equals("DAILY") ? "\u00a7eRight-click \u00a77to open \u2022 Daily Key" : "\u00a76Right-click \u00a77to open \u2022 Weekly Key");
        SpecialCrateLabels149.tryCall(object3, "setVisible", false);
        SpecialCrateLabels149.tryCall(object3, "setGravity", false);
        SpecialCrateLabels149.tryCall(object3, "setMarker", true);
        SpecialCrateLabels149.tryCall(object3, "setSmall", true);
        SpecialCrateLabels149.tryCall(object3, "setInvulnerable", true);
        SpecialCrateLabels149.tryCall(object3, "setCustomName", string4);
        SpecialCrateLabels149.tryCall(object3, "setCustomNameVisible", true);
        SpecialCrateLabels149.tryCall(object3, "setPersistent", false);
        SpecialCrateLabels149.tryCall(object3, "addScoreboardTag", TAG_PREFIX + string + ":" + string3);
        KEEP.add(object3);
    }

    private static String[] parseKey(String string) {
        if (string == null) {
            return null;
        }
        String[] stringArray = string.split(",", -1);
        if (stringArray.length != 4) {
            return null;
        }
        try {
            Integer.parseInt(stringArray[1]);
            Integer.parseInt(stringArray[2]);
            Integer.parseInt(stringArray[3]);
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
        return stringArray;
    }

    private static void schedule(Runnable runnable, long l) throws Throwable {
        Object object = SpecialCrateLabels149.call0(SpecialCrateLabels149.call0(plugin, "getServer"), "getScheduler");
        SpecialCrateLabels149.callCompatible(object, "runTaskLater", plugin, runnable, l);
    }

    private static void scheduleTimer(Runnable runnable, long l, long l2) throws Throwable {
        Object object = SpecialCrateLabels149.call0(SpecialCrateLabels149.call0(plugin, "getServer"), "getScheduler");
        Object object2 = SpecialCrateLabels149.callCompatible(object, "runTaskTimer", plugin, runnable, l, l2);
        if (object2 != null) {
            KEEP.add(object2);
        }
    }

    private static Object call0(Object object, String string) throws Throwable {
        return SpecialCrateLabels149.callCompatible(object, string, new Object[0]);
    }

    private static void tryCall(Object object, String string, Object ... objectArray) {
        try {
            SpecialCrateLabels149.callCompatible(object, string, objectArray);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        if (object == null) {
            return null;
        }
        for (Method method : object.getClass().getMethods()) {
            Class<?>[] classArray;
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !SpecialCrateLabels149.compatible(classArray = method.getParameterTypes(), objectArray)) continue;
            try {
                return method.invoke(object, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause() == null ? invocationTargetException : invocationTargetException.getCause();
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = SpecialCrateLabels149.wrap(classArray[i])).isInstance(objectArray[i]))) continue;
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = SpecialCrateLabels149.call0(plugin, "getLogger");
            SpecialCrateLabels149.callCompatible(object, bl ? "warning" : "info", "[CrateLabels] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        KEEP = new ArrayList<Object>();
    }
}

