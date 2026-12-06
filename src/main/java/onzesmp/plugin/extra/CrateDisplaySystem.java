/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public final class CrateDisplaySystem {
    private static final String TAG = "onzesmp_crate_display:";
    private static final String LEGACY_HOLO_TAG = "onzesmp_crate_holo";
    private static final String LEGACY_SPECIAL_PREFIX = "onzesmp_special_crate_label:";
    private static Object plugin;
    private static boolean initialized;
    private static final List<Object> KEEP;

    private CrateDisplaySystem() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            Object object2 = CrateDisplaySystem.scheduleTimer(CrateDisplaySystem::safeRefresh, 40L, 200L);
            if (object2 != null) {
                KEEP.add(object2);
            }
            CrateDisplaySystem.log("Crate displays geladen: TextDisplays voor common, rare, epic, end, daily en weekly.", false);
        }
        catch (Throwable throwable) {
            CrateDisplaySystem.log("Crate displays konden niet starten: " + CrateDisplaySystem.root(throwable), true);
        }
    }

    public static void refreshSoon() {
        if (plugin == null) {
            return;
        }
        try {
            CrateDisplaySystem.schedule(CrateDisplaySystem::safeRefresh, 1L);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void safeRefresh() {
        try {
            CrateDisplaySystem.refresh();
        }
        catch (Throwable throwable) {
            CrateDisplaySystem.log("Crate display refresh: " + CrateDisplaySystem.root(throwable), true);
        }
    }

    private static void refresh() throws Throwable {
        Iterator iterator;
        Object object222;
        Map<String, String> map = CrateDisplaySystem.readCrates();
        Object object3 = CrateDisplaySystem.call0(plugin, "getServer");
        Collection collection = (Collection)CrateDisplaySystem.call0(object3, "getWorlds");
        HashMap hashMap = new HashMap();
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (Object w : collection) {
            iterator = (Iterator)((Collection)CrateDisplaySystem.call0(w, "getEntities")).iterator();
            Iterator object4 = iterator;
            while (object4.hasNext()) {
                Set set;
                Object e = object4.next();
                try {
                    set = (Set)CrateDisplaySystem.call0(e, "getScoreboardTags");
                }
                catch (Throwable throwable) {
                    continue;
                }
                if (set == null || set.isEmpty()) continue;
                for (Object e2 : set) {
                    String string = String.valueOf(e2);
                    if (string.startsWith(TAG)) {
                        String string2 = string.substring(TAG.length());
                        if (hashMap.putIfAbsent(string2, e) == null) continue;
                        arrayList.add(e);
                        continue;
                    }
                    if (!string.equals(LEGACY_HOLO_TAG) && !string.startsWith(LEGACY_SPECIAL_PREFIX)) continue;
                    arrayList2.add(e);
                }
            }
        }
        for (Object object222a : arrayList2) {
            try {
                CrateDisplaySystem.call0(object222a, "remove");
            }
            catch (Throwable throwable) {}
        }
        for (Object object222b : arrayList) {
            try {
                CrateDisplaySystem.call0(object222b, "remove");
            }
            catch (Throwable throwable) {}
        }
        HashSet hashSet = new HashSet(hashMap.keySet());
        object222 = new ArrayList();
        iterator = hashSet.iterator();
        while (iterator.hasNext()) {
            String string = (String)iterator.next();
            if (map.containsKey(string)) continue;
            ((ArrayList)object222).add(string);
        }
        iterator = ((ArrayList)object222).iterator();
        while (iterator.hasNext()) {
            String string = (String)iterator.next();
            CrateDisplaySystem.removeDisplay(collection, string);
            hashSet.remove(string);
        }
        for (Map.Entry entry : map.entrySet()) {
            if (hashSet.contains(entry.getKey())) continue;
            CrateDisplaySystem.spawn((String)entry.getKey(), (String)entry.getValue());
        }
    }

    private static void removeDisplay(Collection<?> collection, String string) throws Throwable {
        String string2 = TAG + string;
        for (Object obj : collection) {
            Collection collection2 = (Collection)CrateDisplaySystem.call0(obj, "getEntities");
            for (Object e : collection2) {
                Set set;
                try {
                    set = (Set)CrateDisplaySystem.call0(e, "getScoreboardTags");
                }
                catch (Throwable throwable) {
                    continue;
                }
                if (set == null || !set.contains(string2)) continue;
                try {
                    CrateDisplaySystem.call0(e, "remove");
                }
                catch (Throwable throwable) {}
            }
        }
    }

    private static Map<String, String> readCrates() {
        HashMap<String, String> hashMap = new HashMap<String, String>();
        try {
            File file = (File)CrateDisplaySystem.call0(plugin, "getDataFolder");
            CrateDisplaySystem.readFile(new File(file, "crates.properties"), ";", hashMap);
            CrateDisplaySystem.readFile(new File(file, "special-crates.properties"), ",", hashMap);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return hashMap;
    }

    private static void readFile(File file, String string, Map<String, String> map) {
        if (!file.isFile()) {
            return;
        }
        Properties properties = new Properties();
        try (FileInputStream fileInputStream = new FileInputStream(file);
             InputStreamReader object = new InputStreamReader((InputStream)fileInputStream, StandardCharsets.UTF_8);){
            properties.load(object);
        }
        catch (Throwable throwable) {
            return;
        }
        for (String string2 : properties.stringPropertyNames()) {
            String[] stringArray = string2.split(string, -1);
            if (stringArray.length != 4) continue;
            String string3 = stringArray[0].trim();
            String string4 = stringArray[1].trim();
            String string5 = stringArray[2].trim();
            String string6 = stringArray[3].trim();
            String string7 = CrateDisplaySystem.type(properties.getProperty(string2));
            if (string3.isEmpty() || string7 == null) continue;
            try {
                int n = Integer.parseInt(string4);
                int n2 = Integer.parseInt(string5);
                int n3 = Integer.parseInt(string6);
                map.put(string3 + "," + n + "," + n2 + "," + n3, string7);
            }
            catch (NumberFormatException numberFormatException) {}
        }
    }

    private static String type(String string) {
        if (string == null) {
            return null;
        }
        String string2 = string.trim().toUpperCase(Locale.ROOT).replace("_CRATE", "");
        if (string2.equals("COMMON") || string2.equals("RARE") || string2.equals("EPIC") || string2.equals("END") || string2.equals("DAILY") || string2.equals("WEEKLY")) {
            return string2;
        }
        return null;
    }

    private static void spawn(String string, String string2) throws Throwable {
        Object object;
        String[] stringArray = string.split(",", -1);
        if (stringArray.length != 4) {
            return;
        }
        int n = Integer.parseInt(stringArray[1]);
        int n2 = Integer.parseInt(stringArray[2]);
        int n3 = Integer.parseInt(stringArray[3]);
        Object object2 = CrateDisplaySystem.call0(plugin, "getServer");
        Object object3 = CrateDisplaySystem.callCompatible(object2, "getWorld", stringArray[0]);
        if (object3 == null) {
            return;
        }
        try {
            object = CrateDisplaySystem.callCompatible(object3, "isChunkLoaded", n >> 4, n3 >> 4);
            if (object instanceof Boolean && !((Boolean)object).booleanValue()) {
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        object = CrateDisplaySystem.cls("org.bukkit.World");
        Class<?> clazz = CrateDisplaySystem.cls("org.bukkit.Location");
        Object obj = clazz.getConstructor(new Class[]{(Class)object, Double.TYPE, Double.TYPE, Double.TYPE}).newInstance(object3, (double)n + 0.5, (double)n2 + 1.65, (double)n3 + 0.5);
        Object object4 = CrateDisplaySystem.callCompatible(object3, "spawnEntity", obj, CrateDisplaySystem.enumOf("org.bukkit.entity.EntityType", "TEXT_DISPLAY"));
        if (object4 == null) {
            return;
        }
        CrateDisplaySystem.setText(object4, CrateDisplaySystem.text(string2));
        CrateDisplaySystem.tryCall(object4, "setPersistent", Boolean.TRUE);
        CrateDisplaySystem.tryCall(object4, "setInvulnerable", Boolean.TRUE);
        CrateDisplaySystem.tryCall(object4, "setShadowed", Boolean.TRUE);
        CrateDisplaySystem.tryCall(object4, "setSeeThrough", Boolean.FALSE);
        CrateDisplaySystem.tryCall(object4, "setLineWidth", 360);
        CrateDisplaySystem.tryCall(object4, "setBillboard", CrateDisplaySystem.enumOf("org.bukkit.entity.Display$Billboard", "CENTER"));
        CrateDisplaySystem.tryCall(object4, "addScoreboardTag", TAG + string);
    }

    private static String text(String string) {
        if (string.equals("COMMON")) {
            return "\u00a76\u00a7l\u2726 COMMON CRATE \u2726\n\u00a7eRight-click \u00a77to open \u2022 Common Key";
        }
        if (string.equals("RARE")) {
            return "\u00a7b\u00a7l\u2727\u2727 RARE CRATE \u2727\u2727\n\u00a7bRight-click \u00a77to open \u2022 Rare Key";
        }
        if (string.equals("EPIC")) {
            return "\u00a7d\u00a7l\u2726\u2726 EPIC CRATE \u2726\u2726\n\u00a7dRight-click \u00a77to open \u2022 Epic Key";
        }
        if (string.equals("END")) {
            return "\u00a75\u00a7l\u2726\u00a7d\u2726\u00a76\u2726 \u00a75END CRATE \u00a76\u2726\u00a7d\u2726\u00a75\u2726\n\u00a75Right-click \u00a77to open \u2022 End Key";
        }
        if (string.equals("DAILY")) {
            return "\u00a7b\u00a7l\u2726 DAILY CRATE \u2726\n\u00a7eRight-click \u00a77to open \u2022 Daily Key";
        }
        return "\u00a7d\u00a7l\u2726 WEEKLY CRATE \u2726\n\u00a76Right-click \u00a77to open \u2022 Weekly Key";
    }

    private static void setText(Object object, String string) throws Throwable {
        try {
            CrateDisplaySystem.callCompatible(object, "setText", string);
            return;
        }
        catch (Throwable throwable) {
            Class<?> clazz = CrateDisplaySystem.cls("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer");
            Object object2 = CrateDisplaySystem.staticCall(clazz, "legacySection", new Object[0]);
            Object object3 = CrateDisplaySystem.callCompatible(object2, "deserialize", string);
            CrateDisplaySystem.callCompatible(object, "text", object3);
            return;
        }
    }

    private static Object schedule(Runnable runnable, long l) throws Throwable {
        Object object = CrateDisplaySystem.call0(plugin, "getServer");
        Object object2 = CrateDisplaySystem.call0(object, "getScheduler");
        return CrateDisplaySystem.callCompatible(object2, "runTaskLater", plugin, runnable, l);
    }

    private static Object scheduleTimer(Runnable runnable, long l, long l2) throws Throwable {
        Object object = CrateDisplaySystem.call0(plugin, "getServer");
        Object object2 = CrateDisplaySystem.call0(object, "getScheduler");
        return CrateDisplaySystem.callCompatible(object2, "runTaskTimer", plugin, runnable, l, l2);
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object enumOf(String string, String string2) throws Throwable {
        Class<?> clazz = CrateDisplaySystem.cls(string);
        return Enum.valueOf(clazz.asSubclass(Enum.class), string2);
    }

    private static Object staticCall(Class<?> clazz, String string, Object ... objectArray) throws Throwable {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || !CrateDisplaySystem.compatible(method.getParameterTypes(), objectArray)) continue;
            return CrateDisplaySystem.unwrap(method, null, objectArray);
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static Object call0(Object object, String string) throws Throwable {
        return CrateDisplaySystem.callCompatible(object, string, new Object[0]);
    }

    private static void tryCall(Object object, String string, Object ... objectArray) {
        try {
            CrateDisplaySystem.callCompatible(object, string, objectArray);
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
            if (!method.getName().equals(string) || !CrateDisplaySystem.compatible(method.getParameterTypes(), objectArray)) continue;
            return CrateDisplaySystem.unwrap(method, object, objectArray);
        }
        throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !CrateDisplaySystem.wrap(classArray[i]).isInstance(objectArray[i]))) continue;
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

    private static Object unwrap(Method method, Object object, Object ... objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause() == null ? invocationTargetException : invocationTargetException.getCause();
        }
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = CrateDisplaySystem.call0(plugin, "getLogger");
            CrateDisplaySystem.callCompatible(object, bl ? "warning" : "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        KEEP = new ArrayList<Object>();
    }
}

