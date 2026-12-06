/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.update.Theme196;

public final class JailFood143 {
    private static final String PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f";
    private static final long COOLDOWN = 180000L;
    private static final Map<UUID, Long> COOLDOWNS = new ConcurrentHashMap<UUID, Long>();
    private static Object plugin;
    private static Object jailManager;
    private static Object executor;
    private static boolean initialized;

    private JailFood143() {
    }

    public static synchronized void init(Object object2) {
        if (initialized || object2 == null) {
            return;
        }
        initialized = true;
        plugin = object2;
        try {
            Field field = JailFood143.findField(object2.getClass(), "jailManager");
            if (field == null) {
                throw new NoSuchFieldException("jailManager");
            }
            field.setAccessible(true);
            jailManager = field.get(object2);
            if (jailManager == null) {
                throw new IllegalStateException("JailManager is null");
            }
            ClassLoader classLoader = object2.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
            executor = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> {
                if (method.getName().equals("onCommand")) {
                    return JailFood143.onCommand(objectArray == null ? null : objectArray[0]);
                }
                if (method.getName().equals("toString")) {
                    return "OnzeSMP-JailFoodExecutor";
                }
                if (method.getName().equals("hashCode")) {
                    return System.identityHashCode(object);
                }
                if (method.getName().equals("equals")) {
                    return object == (objectArray == null ? null : objectArray[0]);
                }
                return JailFood143.defaultValue(method.getReturnType());
            });
            Method method2 = object2.getClass().getMethod("getCommand", String.class);
            Object object3 = method2.invoke(object2, "eten");
            if (object3 == null) {
                throw new IllegalStateException("/eten ontbreekt in plugin.yml");
            }
            Method method3 = object3.getClass().getMethod("setExecutor", clazz);
            method3.invoke(object3, executor);
            JailFood143.log("/eten geladen: 10 steak, alleen in jail, cooldown 3 minuten.");
        }
        catch (Throwable throwable) {
            JailFood143.log("Kon /eten niet laden: " + JailFood143.root(throwable));
        }
    }

    private static boolean onCommand(Object object) throws Throwable {
        Map map;
        if (object == null) {
            return true;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.entity.Player", true, classLoader);
        if (!clazz.isInstance(object)) {
            JailFood143.send(object, "\u00a7cAlleen spelers kunnen /eten gebruiken.");
            return true;
        }
        UUID uUID = (UUID)clazz.getMethod("getUniqueId", new Class[0]).invoke(object, new Object[0]);
        Method method = jailManager.getClass().getMethod("isJailed", UUID.class);
        boolean bl = Boolean.TRUE.equals(method.invoke(jailManager, uUID));
        if (!bl) {
            COOLDOWNS.remove(uUID);
            JailFood143.send(object, "\u00a7c/eten werkt alleen terwijl je in jail zit.");
            return true;
        }
        long l = System.currentTimeMillis();
        long l2 = COOLDOWNS.getOrDefault(uUID, 0L);
        if (l2 > l) {
            long l3 = (l2 - l + 999L) / 1000L;
            long l4 = l3 / 60L;
            JailFood143.send(object, "\u00a7eWacht nog \u00a7f" + (String)(l4 > 0L ? l4 + "m " : "") + (l3 %= 60L) + "s \u00a7evoordat je opnieuw eten kunt krijgen.");
            return true;
        }
        Object object2 = clazz.getMethod("getInventory", new Class[0]).invoke(object, new Object[0]);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.PlayerInventory", true, classLoader);
        int n = ((Number)clazz2.getMethod("firstEmpty", new Class[0]).invoke(object2, new Object[0])).intValue();
        if (n < 0) {
            JailFood143.send(object, "\u00a7cMaak eerst minstens 1 vrij inventory-slot voor je steak.");
            return true;
        }
        Class<?> clazz3 = Class.forName("org.bukkit.Material", true, classLoader);
        Enum enum_ = Enum.valueOf(clazz3.asSubclass(Enum.class), "COOKED_BEEF");
        Class<?> clazz4 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        Object obj = clazz4.getConstructor(clazz3, Integer.TYPE).newInstance(enum_, 10);
        Object object3 = Array.newInstance(clazz4, 1);
        Array.set(object3, 0, obj);
        Method method2 = clazz2.getMethod("addItem", object3.getClass());
        Object object4 = method2.invoke(object2, object3);
        if (object4 instanceof Map && !(map = (Map)object4).isEmpty()) {
            JailFood143.send(object, "\u00a7cJe inventory heeft niet genoeg ruimte voor 10 steak.");
            return true;
        }
        COOLDOWNS.put(uUID, l + 180000L);
        JailFood143.send(object, "\u00a7aJe hebt \u00a7f10 Steak \u00a7agekregen. \u00a77Cooldown: 3 minuten.");
        return true;
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            Class<?> clazz = Class.forName("org.bukkit.command.CommandSender", true, plugin.getClass().getClassLoader());
            clazz.getMethod("sendMessage", String.class).invoke(object, PREFIX + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Field findField(Class<?> clazz, String string) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                return clazz2.getDeclaredField(string);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        return null;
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

    private static void log(String string) {
        try {
            Object object = plugin.getClass().getMethod("getLogger", new Class[0]).invoke(plugin, new Object[0]);
            object.getClass().getMethod("info", String.class).invoke(object, "[Jail] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String root(Throwable throwable) {
        InvocationTargetException invocationTargetException;
        while (throwable instanceof InvocationTargetException && (invocationTargetException = (InvocationTargetException)throwable).getCause() != null) {
            throwable = invocationTargetException.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }
}

