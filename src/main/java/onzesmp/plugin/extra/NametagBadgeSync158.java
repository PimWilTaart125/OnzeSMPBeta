/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;
import onzesmp.plugin.extra.LuckPermsPrefix156;
import onzesmp.plugin.extra.ResourcePackBadges157;
import onzesmp.plugin.extra.TagOverhaul149;

public final class NametagBadgeSync158 {
    private static Object plugin;
    private static volatile boolean initialized;
    private static volatile boolean tabMissingLogged;

    private NametagBadgeSync158() {
    }

    public static synchronized void init(Object object) {
        // TAB gebruikt nu %luckperms-suffix%; de oude prefix-override met glyphs is uit.
        return;
    }

    private static synchronized void initOriginal(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            Object object2 = NametagBadgeSync158.call0(object, "getServer");
            Object object3 = NametagBadgeSync158.call0(object2, "getScheduler");
            Runnable runnable = NametagBadgeSync158::syncAll;
            NametagBadgeSync158.callCompatible(object3, "runTaskTimer", object, runnable, 40L, 20L);
            NametagBadgeSync158.log("TAB nametag badge sync geladen.", false);
        }
        catch (Throwable throwable) {
            NametagBadgeSync158.log("Kon nametag badge sync niet starten: " + NametagBadgeSync158.root(throwable), true);
        }
    }

    public static void refresh(Object object) {
        if (object == null) {
            return;
        }
        try {
            NametagBadgeSync158.syncPlayer(object);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void syncAll() {
        try {
            Object object = NametagBadgeSync158.call0(plugin, "getServer");
            Object object2 = NametagBadgeSync158.call0(object, "getOnlinePlayers");
            if (object2 instanceof Iterable) {
                Iterable iterable = (Iterable)object2;
                for (Object t : iterable) {
                    try {
                        NametagBadgeSync158.syncPlayer(t);
                    }
                    catch (Throwable throwable) {}
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void syncPlayer(Object object) throws Throwable {
        String string;
        Object object2;
        String string2;
        String string3;
        Object object3 = NametagBadgeSync158.call0(plugin, "getServer");
        Object object4 = NametagBadgeSync158.call0(object3, "getPluginManager");
        Object object5 = NametagBadgeSync158.invokeExact(object4, "getPlugin", new Class[]{String.class}, new Object[]{"TAB"});
        if (object5 == null) {
            if (!tabMissingLogged) {
                tabMissingLogged = true;
                NametagBadgeSync158.log("TAB niet gevonden; nametag badge sync wordt overgeslagen.", false);
            }
            return;
        }
        ClassLoader classLoader = object5.getClass().getClassLoader();
        Class<?> clazz = Class.forName("me.neznamy.tab.api.TabAPI", true, classLoader);
        Object object6 = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
        if (object6 == null) {
            return;
        }
        UUID uUID = (UUID)NametagBadgeSync158.call0(object, "getUniqueId");
        Object object7 = NametagBadgeSync158.invokeExact(object6, "getPlayer", new Class[]{UUID.class}, new Object[]{uUID});
        if (object7 == null) {
            return;
        }
        Object object8 = null;
        try {
            object8 = NametagBadgeSync158.call0(object6, "getNameTagManager");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (object8 == null) {
            try {
                object8 = NametagBadgeSync158.call0(object6, "getTeamManager");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        if (object8 == null) {
            return;
        }
        String string4 = NametagBadgeSync158.originalPrefix(object8, object7);
        if (string4 == null) {
            string4 = "";
        }
        if ((string3 = ResourcePackBadges157.glyph(string2 = NametagBadgeSync158.currentTag(object))) == null || string3.isEmpty()) {
            object2 = string4;
        } else {
            string = string4.isEmpty() || string4.endsWith(" ") ? "" : " ";
            object2 = string4 + string + "\u00a7f" + string3 + "\u00a7r ";
        }
        string = null;
        try {
            Object object9 = NametagBadgeSync158.callCompatible(object8, "getCustomPrefix", object7);
            if (object9 != null) {
                string = String.valueOf(object9);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (((String)object2).equals(string)) {
            return;
        }
        NametagBadgeSync158.callCompatible(object8, "setPrefix", object7, object2);
    }

    private static String originalPrefix(Object object, Object object2) {
        String[] stringArray = new String[]{"getOriginalReplacedPrefix", "getOriginalPrefix", "getOriginalRawPrefix"};
        for (String string : stringArray) {
            try {
                Object object3 = NametagBadgeSync158.callCompatible(object, string, object2);
                if (object3 == null) continue;
                return String.valueOf(object3);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        try {
            Method method = LuckPermsPrefix156.class.getDeclaredMethod("getPrefix", Object.class);
            method.setAccessible(true);
            Object object4 = method.invoke(null, NametagBadgeSync158.tabPlayerPlatformPlayer(object2));
            if (object4 != null) {
                return String.valueOf(object4);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "";
    }

    private static Object tabPlayerPlatformPlayer(Object object) {
        try {
            return NametagBadgeSync158.call0(object, "getPlayer");
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static String currentTag(Object object) {
        try {
            Method method = TagOverhaul149.class.getDeclaredMethod("current", Object.class);
            method.setAccessible(true);
            Object object2 = method.invoke(null, object);
            if (object2 != null && !String.valueOf(object2).isBlank()) {
                return String.valueOf(object2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "newbie";
    }

    private static Object call0(Object object, String string) throws Throwable {
        Method method = object.getClass().getMethod(string, new Class[0]);
        return NametagBadgeSync158.unwrap(method, object, new Object[0]);
    }

    private static Object invokeExact(Object object, String string, Class<?>[] classArray, Object[] objectArray) throws Throwable {
        Method method = object.getClass().getMethod(string, classArray);
        return NametagBadgeSync158.unwrap(method, object, objectArray);
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) continue;
            Class<?>[] classArray = method.getParameterTypes();
            boolean bl = true;
            for (int i = 0; i < classArray.length; ++i) {
                Class<?> clazz;
                Object object2 = objectArray[i];
                if (object2 == null || (clazz = NametagBadgeSync158.wrap(classArray[i])).isInstance(object2)) continue;
                bl = false;
                break;
            }
            if (!bl) continue;
            try {
                return NametagBadgeSync158.unwrap(method, object, objectArray);
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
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

    private static Object unwrap(Method method, Object object, Object[] objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = NametagBadgeSync158.call0(plugin, "getLogger");
            Method method = object.getClass().getMethod(bl ? "warning" : "info", String.class);
            method.invoke(object, "[OnzeSMP] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }
}

