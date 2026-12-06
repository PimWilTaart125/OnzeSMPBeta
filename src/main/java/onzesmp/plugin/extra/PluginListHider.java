/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collection;
import java.util.Locale;
import onzesmp.plugin.extra.CreateCrateBridge;
import onzesmp.plugin.extra.OnzeSMPPlaceholderExpansion;

public final class PluginListHider {
    private static Object listenerProxy;
    private static Object preprocessExecutorProxy;
    private static Object commandSendExecutorProxy;

    private PluginListHider() {
    }

    public static void register(Object object2) {
        try {
            ClassLoader classLoader = object2.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
            Class<?> clazz3 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
            Class<?> clazz4 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
            Class<?> clazz5 = Class.forName("org.bukkit.event.player.PlayerCommandPreprocessEvent", true, classLoader);
            Class<?> clazz6 = Class.forName("org.bukkit.event.player.PlayerCommandSendEvent", true, classLoader);
            listenerProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> PluginListHider.defaultValue(method.getReturnType()));
            preprocessExecutorProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz3}, (object, method, objectArray) -> {
                if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                    PluginListHider.handlePreprocess(objectArray[1]);
                }
                return PluginListHider.defaultValue(method.getReturnType());
            });
            commandSendExecutorProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz3}, (object, method, objectArray) -> {
                if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                    PluginListHider.handleCommandSend(objectArray[1]);
                }
                return PluginListHider.defaultValue(method.getReturnType());
            });
            Object object3 = object2.getClass().getMethod("getServer", new Class[0]).invoke(object2, new Object[0]);
            Object object4 = object3.getClass().getMethod("getPluginManager", new Class[0]).invoke(object3, new Object[0]);
            Method method2 = object4.getClass().getMethod("registerEvent", Class.class, clazz, clazz2, clazz3, clazz4, Boolean.TYPE);
            Enum enum_ = Enum.valueOf(clazz2.asSubclass(Enum.class), "HIGHEST");
            method2.invoke(object4, clazz5, listenerProxy, enum_, preprocessExecutorProxy, object2, false);
            method2.invoke(object4, clazz6, listenerProxy, enum_, commandSendExecutorProxy, object2, false);
            PluginListHider.log(object2, "Pluginlijst-beveiliging ingeschakeld voor /plugins en /pl.");
        }
        catch (Throwable throwable) {
            PluginListHider.log(object2, "Pluginlijst-beveiliging kon niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
        try {
            OnzeSMPPlaceholderExpansion.tryRegister(object2);
        }
        catch (Throwable throwable) {
            PluginListHider.log(object2, "PlaceholderAPI bridge kon niet laden: " + throwable.getClass().getSimpleName());
        }
        try {
            CreateCrateBridge.register(object2);
        }
        catch (Throwable throwable) {
            PluginListHider.log(object2, "CreateCrate bridge kon niet laden: " + throwable.getClass().getSimpleName());
        }
    }

    private static void handlePreprocess(Object object) {
        try {
            String string;
            int n;
            String string2 = String.valueOf(object.getClass().getMethod("getMessage", new Class[0]).invoke(object, new Object[0])).trim();
            if (string2.startsWith("/")) {
                string2 = string2.substring(1);
            }
            if ((n = string2.indexOf(32)) >= 0) {
                string2 = string2.substring(0, n);
            }
            if (!(string = PluginListHider.baseLabel(string2)).equals("plugins") && !string.equals("pl")) {
                return;
            }
            Object object2 = object.getClass().getMethod("getPlayer", new Class[0]).invoke(object, new Object[0]);
            if (PluginListHider.hasBypass(object2)) {
                return;
            }
            object.getClass().getMethod("setCancelled", Boolean.TYPE).invoke(object, true);
            object2.getClass().getMethod("sendMessage", String.class).invoke(object2, "Niet jou zaken -_-");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void handleCommandSend(Object object2) {
        try {
            Object object3 = object2.getClass().getMethod("getPlayer", new Class[0]).invoke(object2, new Object[0]);
            if (PluginListHider.hasBypass(object3)) {
                return;
            }
            Object object4 = object2.getClass().getMethod("getCommands", new Class[0]).invoke(object2, new Object[0]);
            if (object4 instanceof Collection) {
                Collection collection = (Collection)object4;
                collection.removeIf(object -> {
                    String string = PluginListHider.baseLabel(String.valueOf(object));
                    return string.equals("plugins") || string.equals("pl");
                });
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String baseLabel(String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT).trim();
        int n = string2.indexOf(58);
        if (n >= 0) {
            string2 = string2.substring(n + 1);
        }
        return string2;
    }

    private static boolean hasBypass(Object object) {
        try {
            Method method = object.getClass().getMethod("hasPermission", String.class);
            if (Boolean.TRUE.equals(method.invoke(object, "onzesmp.plugins.bypass"))) {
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

