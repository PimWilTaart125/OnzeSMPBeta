/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.feature.sellconfirm;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;

public final class SellGuard230 {
    private static final String RELEASE = "onzesmp.plugin.extra.ReleaseSystems160";
    private static final Map<String, Long> PENDING = new ConcurrentHashMap<String, Long>();
    private static volatile Object plugin;

    private SellGuard230() {}

    public static synchronized void install(Object object) throws Exception {
        if (plugin != null) {
            return;
        }
        plugin = object;
        SellGuard230.listen("org.bukkit.event.player.PlayerCommandPreprocessEvent", "HIGHEST", SellGuard230::onCommand);
        SellGuard230.listen("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", SellGuard230::onQuit);
    }

    public static void confirmSell(Object object) {
        try {
            Object object2 = SellGuard230.session(object);
            if (object2 == null || SellGuard230.processing(object2)) {
                SellGuard230.callRelease("confirmSellOriginal230", object);
                return;
            }
            if (SellGuard230.containsRisky(object2)) {
                SellGuard230.warn(object);
                return;
            }
            SellGuard230.callRelease("confirmSellOriginal230", object);
        } catch (Throwable throwable) {
            SellGuard230.log("Verkoop kon niet worden bevestigd", throwable);
        }
    }

    public static void onClose(Object object) {
        block7:
        {
            Object object2 = null;
            try {
                object2 = SellGuard230.call(object, "getPlayer", new Object[0]);
                Object object3 = SellGuard230.session(object2);
                if (object3 == null || SellGuard230.processing(object3)) {
                    return;
                }
                if (SellGuard230.containsRisky(object3)) {
                    SellGuard230.warn(object2);
                    return;
                }
                SellGuard230.callRelease("confirmSell", object2);
                if (SellGuard230.session(object2) != null) {
                    SellGuard230.callRelease("returnSell", object2);
                    SellGuard230.closeInventory(object2);
                }
            } catch (Throwable throwable) {
                SellGuard230.log("Items uit de sell-GUI konden niet veilig worden verwerkt", throwable);
                if (object2 == null) break block7;
                try {
                    SellGuard230.callRelease("returnSell", object2);
                } catch (Throwable throwable2) {
                    SellGuard230.log("Terugzetten van sell-items is mislukt", throwable2);
                }
            }
        }
    }

    public static boolean closeButton(Object object) {
        try {
            int n = ((Number) SellGuard230.call(object, "getRawSlot", new Object[0])).intValue();
            String string = String.valueOf(SellGuard230.call(object, "getClick", new Object[0]));
            if (n != 45 || !string.equals("LEFT") && !string.equals("RIGHT")) {
                return false;
            }
            Object object2 = SellGuard230.call(object, "getWhoClicked", new Object[0]);
            Object object3 = SellGuard230.session(object2);
            if (object3 == null
                    || !SellGuard230.sameInventory(
                            object3,
                            SellGuard230.call(
                                    SellGuard230.call(object, "getView", new Object[0]),
                                    "getTopInventory",
                                    new Object[0]))) {
                return false;
            }
            SellGuard230.call(object, "setCancelled", true);
            boolean bl = SellGuard230.containsRisky(object3);
            SellGuard230.callRelease("confirmSell", object2);
            if (!bl && SellGuard230.session(object2) != null) {
                SellGuard230.callRelease("returnSell", object2);
                SellGuard230.closeInventory(object2);
            }
            return true;
        } catch (Throwable throwable) {
            SellGuard230.log("Sell-GUI sluitknop kon niet worden verwerkt", throwable);
            return false;
        }
    }

    private static void onQuit(Object object) {
        try {
            PENDING.remove(SellGuard230.uuid(SellGuard230.call(object, "getPlayer", new Object[0])));
        } catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void onCommand(Object object) {
        try {
            Object object2 = SellGuard230.call(object, "getPlayer", new Object[0]);
            String string = String.valueOf(SellGuard230.call(object, "getMessage", new Object[0]))
                    .trim();
            if (!string.startsWith("/")) {
                return;
            }
            String[] stringArray = string.substring(1).trim().split("\\s+");
            if (stringArray.length == 0) {
                return;
            }
            String string2 = stringArray[0].toLowerCase(Locale.ROOT);
            if (string2.contains(":")) {
                string2 = string2.substring(string2.lastIndexOf(58) + 1);
            }
            if (!string2.equals("sell")) {
                return;
            }
            if (stringArray.length == 1) {
                PENDING.remove(SellGuard230.uuid(object2));
                return;
            }
            if (stringArray.length != 2
                    || !stringArray[1].equalsIgnoreCase("confirm") && !stringArray[1].equalsIgnoreCase("cancel")) {
                return;
            }
            SellGuard230.call(object, "setCancelled", true);
            if (stringArray[1].equalsIgnoreCase("confirm")) {
                SellGuard230.confirm(object2);
            } else {
                SellGuard230.cancel(object2);
            }
        } catch (Throwable throwable) {
            SellGuard230.log("/sell confirm/cancel kon niet worden verwerkt", throwable);
        }
    }

    private static void confirm(Object object) throws Exception {
        String string = SellGuard230.uuid(object);
        Long l = PENDING.get(string);
        if (l == null) {
            SellGuard230.send(object, "\u00a7cEr staat geen verkoopbevestiging open.");
            return;
        }
        if (l < System.currentTimeMillis()) {
            PENDING.remove(string);
            SellGuard230.callRelease("returnSell", object);
            SellGuard230.send(object, "\u00a7cDe bevestiging is verlopen. Je items zijn teruggegeven.");
            return;
        }
        if (SellGuard230.session(object) == null) {
            PENDING.remove(string);
            SellGuard230.send(object, "\u00a7cDe sell-GUI is niet meer actief.");
            return;
        }
        PENDING.remove(string);
        SellGuard230.callRelease("confirmSellOriginal230", object);
        if (SellGuard230.session(object) != null && !SellGuard230.processing(SellGuard230.session(object))) {
            SellGuard230.callRelease("returnSell", object);
            SellGuard230.closeInventory(object);
        }
    }

    private static void cancel(Object object) throws Exception {
        PENDING.remove(SellGuard230.uuid(object));
        if (SellGuard230.session(object) != null) {
            SellGuard230.callRelease("returnSell", object);
            SellGuard230.closeInventory(object);
            SellGuard230.send(object, "\u00a7aVerkoop geannuleerd; je items zijn teruggegeven.");
        } else {
            SellGuard230.send(object, "\u00a7cEr staat geen sell-GUI open.");
        }
    }

    private static void warn(Object object) throws Exception {
        String string = SellGuard230.uuid(object);
        PENDING.put(string, System.currentTimeMillis() + 90000L);
        SellGuard230.send(
                object,
                "\u00a7eWeet je zeker dat je deze items wilt verkopen? Typ \u00a7a/sell confirm\u00a7e om te bevestigen of \u00a7c/sell cancel\u00a7e om ze terug te krijgen.");
    }

    private static boolean containsRisky(Object object) throws Exception {
        Object object2 = SellGuard230.field(object, "inv");
        int n = Math.min(45, ((Number) SellGuard230.call(object2, "getSize", new Object[0])).intValue());
        for (int i = 0; i < n; ++i) {
            String string;
            Object object3 = SellGuard230.call(object2, "getItem", i);
            if (object3 == null
                    || ((Number) SellGuard230.call(object3, "getAmount", new Object[0])).intValue() <= 0
                    || !SellGuard230.isRiskyMaterial(
                            string = String.valueOf(SellGuard230.call(object3, "getType", new Object[0]))
                                    .toUpperCase(Locale.ROOT))) continue;
            return true;
        }
        return false;
    }

    static boolean isRiskyMaterial(String string) {
        if (string.contains("NETHERITE") || string.equals("ANCIENT_DEBRIS")) {
            return true;
        }
        return string.endsWith("_PICKAXE")
                || string.endsWith("_AXE")
                || string.endsWith("_SHOVEL")
                || string.endsWith("_HOE")
                || string.endsWith("_SWORD")
                || string.equals("BOW")
                || string.equals("CROSSBOW")
                || string.equals("TRIDENT")
                || string.equals("MACE")
                || string.equals("FISHING_ROD")
                || string.equals("SHEARS")
                || string.equals("FLINT_AND_STEEL");
    }

    private static Object session(Object object) throws Exception {
        Field field = Class.forName(RELEASE).getDeclaredField("SELL_SESSIONS");
        field.setAccessible(true);
        return ((Map) field.get(null)).get(SellGuard230.uuid(object));
    }

    private static boolean sameInventory(Object object, Object object2) throws Exception {
        return SellGuard230.field(object, "inv") == object2;
    }

    private static boolean processing(Object object) throws Exception {
        return (Boolean) SellGuard230.field(object, "processing");
    }

    private static String uuid(Object object) throws Exception {
        return String.valueOf(
                SellGuard230.call(SellGuard230.call(object, "getUniqueId", new Object[0]), "toString", new Object[0]));
    }

    private static void closeInventory(Object object) {
        try {
            SellGuard230.call(object, "closeInventory", new Object[0]);
        } catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void send(Object object, String string) throws Exception {
        SellGuard230.call(object, "sendMessage", "\u00a7b\u00a7lOnzeSMP \u00a78| " + string);
    }

    private static void callRelease(String string, Object object) throws Exception {
        Class<?> clazz = Class.forName(RELEASE);
        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 1) continue;
            method.setAccessible(true);
            method.invoke(null, object);
            return;
        }
        throw new NoSuchMethodException("onzesmp.plugin.extra.ReleaseSystems160." + string);
    }

    private static void listen(String string, String string2, Consumer<Object> consumer) throws Exception {
        Class<?> clazz = Class.forName(string);
        Class<?> clazz2 = Class.forName("org.bukkit.event.Listener");
        Class<?> clazz3 = Class.forName("org.bukkit.plugin.EventExecutor");
        Object object2 = Proxy.newProxyInstance(
                clazz2.getClassLoader(),
                new Class[] {clazz2},
                (object, method, objectArray) -> switch (method.getName()) {
                    case "equals" -> objectArray != null && objectArray.length > 0 && object == objectArray[0];
                    case "hashCode" -> System.identityHashCode(object);
                    case "toString" -> "OnzeSMPListener";
                    default -> null;
                });
        Object object3 = Proxy.newProxyInstance(
                clazz3.getClassLoader(),
                new Class[] {clazz3},
                (object, method, objectArray) -> switch (method.getName()) {
                    case "execute" -> {
                        if (objectArray != null && objectArray.length == 2 && clazz.isInstance(objectArray[1])) {
                            try {
                                consumer.accept(objectArray[1]);
                            } catch (Throwable throwable) {
                                SellGuard230.log("Eventverwerking voor " + string + " is mislukt", throwable);
                            }
                        }
                        yield null;
                    }
                    case "equals" -> objectArray != null && objectArray.length > 0 && object == objectArray[0];
                    case "hashCode" -> System.identityHashCode(object);
                    case "toString" -> "OnzeSMPExecutor";
                    default -> null;
                });
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority");
        Object obj = Enum.valueOf((Class) clazz4, string2);
        Object object4 = SellGuard230.staticCall("org.bukkit.Bukkit", "getPluginManager", new Object[0]);
        SellGuard230.call(object4, "registerEvent", clazz, object2, obj, object3, plugin, false);
    }

    private static Object field(Object object, String string) throws Exception {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            } catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static Object staticCall(String string, String string2, Object... objectArray) throws Exception {
        return SellGuard230.invoke(Class.forName(string), null, string2, objectArray);
    }

    private static Object call(Object object, String string, Object... objectArray) throws Exception {
        if (object == null) {
            throw new NullPointerException("Target for " + string + " is null");
        }
        return SellGuard230.invoke(object.getClass(), object, string, objectArray);
    }

    private static Object invoke(Class<?> methodArray, Object object, String string, Object[] objectArray)
            throws Exception {
        for (Class<?> clazz = methodArray; clazz != null; clazz = clazz.getSuperclass()) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (!method.getName().equals(string)
                        || method.getParameterCount() != objectArray.length
                        || !SellGuard230.compatible(method.getParameterTypes(), objectArray)) continue;
                method.setAccessible(true);
                return method.invoke(object, objectArray);
            }
        }
        for (Method method : methodArray.getMethods()) {
            if (!method.getName().equals(string)
                    || method.getParameterCount() != objectArray.length
                    || !SellGuard230.compatible(method.getParameterTypes(), objectArray)) continue;
            return method.invoke(object, objectArray);
        }
        throw new NoSuchMethodException(methodArray.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            if (!(objectArray[i] == null
                    ? classArray[i].isPrimitive()
                    : !SellGuard230.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass()))) continue;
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
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static void log(String string, Throwable throwable) {
        try {
            Object object = SellGuard230.call(plugin, "getLogger", new Object[0]);
            SellGuard230.call(object, "log", Level.WARNING, string + ": " + SellGuard230.root(throwable));
        } catch (Throwable throwable2) {
            // empty catch block
        }
    }

    private static String root(Throwable throwable) {
        Throwable throwable2 = throwable;
        while (throwable2.getCause() != null) {
            throwable2 = throwable2.getCause();
        }
        return throwable2.getClass().getSimpleName()
                + (String) (throwable2.getMessage() == null ? "" : ": " + throwable2.getMessage());
    }
}
