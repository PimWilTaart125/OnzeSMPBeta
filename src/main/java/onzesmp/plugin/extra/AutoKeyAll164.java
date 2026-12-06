/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import onzesmp.plugin.extra.AutoKeyAllWeighted165;

public final class AutoKeyAll164 {
    private static final Object LOCK = new Object();
    private static volatile Object plugin;
    private static volatile boolean initialized;
    private static volatile long nextRunAtMillis;
    private static volatile String nextKeyType;

    private AutoKeyAll164() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void init(Object object) {
        if (object == null) {
            return;
        }
        Object object2 = LOCK;
        synchronized (object2) {
            plugin = object;
            if (initialized) {
                return;
            }
            initialized = true;
            if (!AutoKeyAll164.configBoolean("auto-keyall.autorun", true)) {
                nextRunAtMillis = 0L;
                AutoKeyAll164.log("Auto KeyAll staat uit in config.yml.");
                return;
            }
            AutoKeyAll164.scheduleNext();
            AutoKeyAll164.log("Auto KeyAll actief: elke 10-30 minuten (configurable) met common/rare/epic/end.");
        }
    }

    private static void scheduleNext() {
        int n;
        long l;
        Object object = plugin;
        if (object == null || !AutoKeyAll164.configBoolean("auto-keyall.autorun", true)) {
            nextRunAtMillis = 0L;
            return;
        }
        int n2 = AutoKeyAll164.clamp(AutoKeyAll164.configInt("auto-keyall.min-minutes", 10), 10, 1440);
        long l2 = (long)n2 * 60L;
        long l3 = l2 == (l = (long)(n = AutoKeyAll164.clamp(AutoKeyAll164.configInt("auto-keyall.max-minutes", 30), 30, 1440)) * 60L) ? l2 : ThreadLocalRandom.current().nextLong(l2, l + 1L);
        List<String> list = AutoKeyAll164.configuredTypes();
        nextKeyType = AutoKeyAllWeighted165.choose(list);
        nextRunAtMillis = System.currentTimeMillis() + l3 * 1000L;
        Runnable runnable = () -> {
            try {
                AutoKeyAll164.executeKeyAll();
            }
            catch (Throwable throwable) {
                AutoKeyAll164.log("Auto KeyAll fout: " + throwable.getClass().getSimpleName() + ": " + AutoKeyAll164.safeMessage(throwable));
            }
            finally {
                Object object4 = LOCK;
                synchronized (object4) {
                    AutoKeyAll164.scheduleNext();
                }
            }
        };
        try {
            Object object2 = AutoKeyAll164.call(object, "getServer", new Object[0]);
            Object object3 = AutoKeyAll164.call(object2, "getScheduler", new Object[0]);
            AutoKeyAll164.call(object3, "runTaskLater", object, runnable, l3 * 20L);
        }
        catch (Throwable throwable) {
            nextRunAtMillis = 0L;
            AutoKeyAll164.log("Auto KeyAll kon niet worden ingepland: " + throwable.getClass().getSimpleName() + ": " + AutoKeyAll164.safeMessage(throwable));
        }
    }

    private static void executeKeyAll() throws Exception {
        Boolean bl;
        Collection collection;
        Object object = plugin;
        if (object == null) {
            return;
        }
        Object object2 = AutoKeyAll164.call(object, "getServer", new Object[0]);
        Object object3 = AutoKeyAll164.call(object2, "getOnlinePlayers", new Object[0]);
        if (object3 instanceof Collection && (collection = (Collection)object3).isEmpty()) {
            return;
        }
        int n = AutoKeyAll164.clamp(AutoKeyAll164.configInt("auto-keyall.amount", 1), 1, 64);
        String string = AutoKeyAll164.sanitizeType(nextKeyType);
        Object object4 = AutoKeyAll164.call(object2, "getConsoleSender", new Object[0]);
        Object object5 = AutoKeyAll164.call(object2, "dispatchCommand", object4, "keyall " + string + " " + n);
        if (object5 instanceof Boolean && !(bl = (Boolean)object5).booleanValue()) {
            AutoKeyAll164.log("Auto KeyAll command werd niet geaccepteerd: /keyall " + string + " " + n);
        }
    }

    public static String resolve(Object object, Object object2, String string) {
        String string2;
        if (string == null) {
            return null;
        }
        switch (string2 = string.trim().toLowerCase(Locale.ROOT)) {
            case "keyall_next": 
            case "next_keyall": 
            case "keyall_countdown": {
                return AutoKeyAll164.countdown();
            }
            case "keyall_next_seconds": {
                return Long.toString(AutoKeyAll164.secondsRemaining());
            }
            case "keyall_type": 
            case "next_keyall_type": {
                return AutoKeyAll164.pretty(nextKeyType);
            }
            case "keyall_status": {
                return nextRunAtMillis <= 0L ? "Uit" : AutoKeyAll164.pretty(nextKeyType) + " over " + AutoKeyAll164.countdown();
            }
            case "rank": {
                String string3 = AutoKeyAll164.resolveCore(object, object2, string);
                if (string3 == null || string3.isBlank() || string3.equalsIgnoreCase("default") || string3.equalsIgnoreCase("member")) {
                    return "Speler";
                }
                return string3;
            }
        }
        return AutoKeyAll164.resolveCore(object, object2, string);
    }

    private static String resolveCore(Object object, Object object2, String string) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.PlaceholderCore", true, AutoKeyAll164.class.getClassLoader());
            for (Method method : clazz.getDeclaredMethods()) {
                if (!method.getName().equals("resolve") || !Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 3) continue;
                method.setAccessible(true);
                Object object3 = method.invoke(null, object, object2, string);
                return object3 == null ? null : String.valueOf(object3);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static long secondsRemaining() {
        long l = nextRunAtMillis;
        if (l <= 0L) {
            return 0L;
        }
        return Math.max(0L, (l - System.currentTimeMillis() + 999L) / 1000L);
    }

    private static String countdown() {
        long l = AutoKeyAll164.secondsRemaining();
        long l2 = l / 60L;
        long l3 = l % 60L;
        return String.format(Locale.ROOT, "%02d:%02d", l2, l3);
    }

    private static List<String> configuredTypes() {
        ArrayList<String> arrayList = new ArrayList<String>();
        try {
            Object object = AutoKeyAll164.call(plugin, "getConfig", new Object[0]);
            Object object2 = AutoKeyAll164.call(object, "getStringList", "auto-keyall.key-types");
            if (object2 instanceof Iterable) {
                Iterable iterable = (Iterable)object2;
                for (Object t : iterable) {
                    String string = AutoKeyAll164.sanitizeType(String.valueOf(t));
                    if (arrayList.contains(string)) continue;
                    arrayList.add(string);
                }
            } else if (object2 != null && object2.getClass().isArray()) {
                int n = Array.getLength(object2);
                for (int i = 0; i < n; ++i) {
                    String string = AutoKeyAll164.sanitizeType(String.valueOf(Array.get(object2, i)));
                    if (arrayList.contains(string)) continue;
                    arrayList.add(string);
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (arrayList.isEmpty()) {
            arrayList.add("common");
            arrayList.add("rare");
            arrayList.add("epic");
            arrayList.add("end");
        }
        return arrayList;
    }

    private static String sanitizeType(String string) {
        if (string == null) {
            return "common";
        }
        return switch (string.trim().toLowerCase(Locale.ROOT)) {
            case "rare" -> "rare";
            case "epic" -> "epic";
            case "end" -> "end";
            default -> "common";
        };
    }

    private static String pretty(String string) {
        String string2 = AutoKeyAll164.sanitizeType(string);
        return Character.toUpperCase(string2.charAt(0)) + string2.substring(1);
    }

    private static int configInt(String string, int n) {
        try {
            Object object = AutoKeyAll164.call(plugin, "getConfig", new Object[0]);
            Object object2 = AutoKeyAll164.call(object, "getInt", string, n);
            if (object2 instanceof Number) {
                Number number = (Number)object2;
                return number.intValue();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return n;
    }

    private static boolean configBoolean(String string, boolean bl) {
        try {
            Object object = AutoKeyAll164.call(plugin, "getConfig", new Object[0]);
            Object object2 = AutoKeyAll164.call(object, "getBoolean", string, bl);
            if (object2 instanceof Boolean) {
                Boolean bl2 = (Boolean)object2;
                return bl2;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return bl;
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        if (object == null) {
            throw new IllegalStateException("Reflectie-target is null voor " + string);
        }
        Method method = null;
        for (Method method2 : object.getClass().getMethods()) {
            if (!method2.getName().equals(string) || method2.getParameterCount() != objectArray.length) continue;
            Class<?>[] classArray = method2.getParameterTypes();
            boolean bl = true;
            for (int i = 0; i < classArray.length; ++i) {
                if (AutoKeyAll164.compatible(classArray[i], objectArray[i])) continue;
                bl = false;
                break;
            }
            if (!bl) continue;
            method = method2;
            break;
        }
        if (method == null) {
            throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
        }
        method.setAccessible(true);
        return method.invoke(object, objectArray);
    }

    private static boolean compatible(Class<?> clazz, Object object) {
        if (object == null) {
            return !clazz.isPrimitive();
        }
        Class<?> clazz2 = object.getClass();
        if (clazz.isAssignableFrom(clazz2)) {
            return true;
        }
        if (!clazz.isPrimitive()) {
            return false;
        }
        return clazz == Boolean.TYPE && clazz2 == Boolean.class || clazz == Byte.TYPE && clazz2 == Byte.class || clazz == Short.TYPE && (clazz2 == Short.class || clazz2 == Byte.class) || clazz == Integer.TYPE && (clazz2 == Integer.class || clazz2 == Short.class || clazz2 == Byte.class) || clazz == Long.TYPE && Number.class.isAssignableFrom(clazz2) || clazz == Float.TYPE && Number.class.isAssignableFrom(clazz2) || clazz == Double.TYPE && Number.class.isAssignableFrom(clazz2) || clazz == Character.TYPE && clazz2 == Character.class;
    }

    private static void log(String string) {
        try {
            Object object = plugin;
            if (object == null) {
                return;
            }
            Object object2 = AutoKeyAll164.call(object, "getLogger", new Object[0]);
            AutoKeyAll164.call(object2, "info", "[AutoKeyAll] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String safeMessage(Throwable throwable) {
        String string = throwable.getMessage();
        return string == null || string.isBlank() ? "geen details" : string;
    }

    static {
        nextKeyType = "common";
    }
}

