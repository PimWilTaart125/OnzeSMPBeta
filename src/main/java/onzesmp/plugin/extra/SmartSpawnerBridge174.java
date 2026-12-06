/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.update.Theme196;

public final class SmartSpawnerBridge174 {
    private static final Set<String> LOCK = ConcurrentHashMap.newKeySet();

    private SmartSpawnerBridge174() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void buy(Object object) {
        AccessibleObject accessibleObject;
        Class<?> clazz;
        if (object == null) {
            return;
        }
        String string = SmartSpawnerBridge174.safeUuid(object);
        if (string == null) {
            return;
        }
        if (!LOCK.add(string)) {
            SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Je aankoop wordt al verwerkt.");
            return;
        }
        boolean bl = false;
        long l = 0L;
        try {
            ClassLoader classLoader = SmartSpawnerBridge174.class.getClassLoader();
            clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, classLoader);
            accessibleObject = clazz.getDeclaredField("GEM_SESSIONS");
            ((Field)accessibleObject).setAccessible(true);
            Map map = (Map)((Field)accessibleObject).get(null);
            Object v = map.get(string);
            if (v == null) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cGeen geldige spawner-aankoop gevonden.");
                return;
            }
            String string2 = String.valueOf(SmartSpawnerBridge174.readField(v, "type")).toLowerCase(Locale.ROOT);
            int n = ((Number)SmartSpawnerBridge174.readField(v, "qty")).intValue();
            if (n != 1 && n != 5 && n != 10 && n != 32 && n != 64) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldig aantal.");
                return;
            }
            String string3 = SmartSpawnerBridge174.entityName(string2);
            if (string3 == null) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDit spawner-type wordt niet ondersteund.");
                return;
            }
            Object object2 = SmartSpawnerBridge174.findPlugin(object, "SmartSpawner");
            if (object2 == null) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSmartSpawner is niet geladen. Er zijn geen Gems afgeschreven.");
                return;
            }
            ClassLoader classLoader2 = object2.getClass().getClassLoader();
            Class<?> clazz2 = Class.forName("github.nighter.smartspawner.api.SmartSpawnerProvider", true, classLoader2);
            Method method = clazz2.getMethod("getAPI", new Class[0]);
            Object object3 = method.invoke(null, new Object[0]);
            if (object3 == null) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSmartSpawner API is nog niet beschikbaar. Probeer opnieuw na een restart.");
                return;
            }
            Class<?> clazz3 = Class.forName("org.bukkit.entity.EntityType", false, classLoader2);
            Enum enum_ = Enum.valueOf(clazz3.asSubclass(Enum.class), string3);
            Method method2 = object3.getClass().getMethod("createSpawnerItem", clazz3, Integer.TYPE);
            Object object4 = method2.invoke(object3, enum_, n);
            if (object4 == null) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSmartSpawner kon dit spawner-item niet maken.");
                return;
            }
            Object object5 = SmartSpawnerBridge174.playerInventory(object);
            if (object5 == null || SmartSpawnerBridge174.firstEmpty(object5) < 0) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cMaak minimaal 1 vrij inventory-slot voordat je deze spawners koopt.");
                return;
            }
            Object object6 = SmartSpawnerBridge174.invokeDeclaredStatic(clazz, "def", new Class[]{String.class}, string2);
            Field field = object6.getClass().getDeclaredField("gemPrice");
            field.setAccessible(true);
            long l2 = ((Number)field.get(object6)).longValue();
            l = Math.multiplyExact(l2, (long)n);
            Method method3 = clazz.getDeclaredMethod("getGems", Object.class);
            Method method4 = clazz.getDeclaredMethod("takeGems", Object.class, Long.TYPE);
            Method method5 = clazz.getDeclaredMethod("addGems", Object.class, Long.TYPE);
            method3.setAccessible(true);
            method4.setAccessible(true);
            method5.setAccessible(true);
            long l3 = ((Number)method3.invoke(null, object)).longValue();
            if (l3 < l) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe hebt niet genoeg Gems. Nodig: \u00a7d" + l + " Gems\u00a7c.");
                return;
            }
            boolean bl2 = Boolean.TRUE.equals(method4.invoke(null, object, l));
            if (!bl2) {
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAankoop mislukt: Gems konden niet veilig worden afgeschreven.");
                return;
            }
            bl = true;
            if (!SmartSpawnerBridge174.addItem(object5, object4)) {
                method5.invoke(null, object, l);
                bl = false;
                SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSmartSpawner kon het item niet geven. Je Gems zijn teruggezet.");
                return;
            }
            map.remove(string);
            SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aJe kocht \u00a7f" + n + "x \u00a7a" + SmartSpawnerBridge174.pretty(string2) + " SmartSpawner \u00a77voor \u00a7d" + l + " Gems\u00a77.");
            SmartSpawnerBridge174.tryOpenMain(object);
        }
        catch (Throwable throwable) {
            if (bl && l > 0L) {
                try {
                    clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, SmartSpawnerBridge174.class.getClassLoader());
                    accessibleObject = clazz.getDeclaredMethod("addGems", Object.class, Long.TYPE);
                    ((Method)accessibleObject).setAccessible(true);
                    ((Method)accessibleObject).invoke(null, object, l);
                    bl = false;
                }
                catch (Throwable throwable2) {
                    // empty catch block
                }
            }
            SmartSpawnerBridge174.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSpawner-aankoop kon niet veilig worden afgerond.");
            SmartSpawnerBridge174.log("SmartSpawner aankoopfout", throwable);
        }
        finally {
            LOCK.remove(string);
        }
    }

    private static Object findPlugin(Object object, String string) throws Exception {
        Object object2 = SmartSpawnerBridge174.callPublic(object, "org.bukkit.entity.Player", "getServer", new Class[0], new Object[0]);
        Object object3 = SmartSpawnerBridge174.callPublic(object2, "org.bukkit.Server", "getPluginManager", new Class[0], new Object[0]);
        return SmartSpawnerBridge174.callPublic(object3, "org.bukkit.plugin.PluginManager", "getPlugin", new Class[]{String.class}, string);
    }

    private static Object playerInventory(Object object) throws Exception {
        return SmartSpawnerBridge174.callPublic(object, "org.bukkit.entity.Player", "getInventory", new Class[0], new Object[0]);
    }

    private static int firstEmpty(Object object) throws Exception {
        Object object2 = SmartSpawnerBridge174.callPublic(object, "org.bukkit.inventory.Inventory", "firstEmpty", new Class[0], new Object[0]);
        return object2 instanceof Number ? ((Number)object2).intValue() : -1;
    }

    private static boolean addItem(Object object, Object object2) throws Exception {
        ClassLoader classLoader = SmartSpawnerBridge174.class.getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack", false, classLoader);
        Object object3 = Array.newInstance(clazz, 1);
        Array.set(object3, 0, object2);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.Inventory", false, classLoader);
        Method method = clazz2.getMethod("addItem", object3.getClass());
        Object object4 = method.invoke(object, object3);
        return !(object4 instanceof Map) || ((Map)object4).isEmpty();
    }

    private static Object invokeDeclaredStatic(Class<?> clazz, String string, Class<?>[] classArray, Object ... objectArray) throws Exception {
        Method method = clazz.getDeclaredMethod(string, classArray);
        method.setAccessible(true);
        return method.invoke(null, objectArray);
    }

    private static Object readField(Object object, String string) throws Exception {
        Field field = object.getClass().getDeclaredField(string);
        field.setAccessible(true);
        return field.get(object);
    }

    private static Object callPublic(Object object, String string, String string2, Class<?>[] classArray, Object ... objectArray) throws Exception {
        Class<?> clazz = Class.forName(string, false, SmartSpawnerBridge174.class.getClassLoader());
        Method method = clazz.getMethod(string2, classArray);
        return method.invoke(object, objectArray);
    }

    private static String safeUuid(Object object) {
        try {
            Object object2 = SmartSpawnerBridge174.callPublic(object, "org.bukkit.entity.Player", "getUniqueId", new Class[0], new Object[0]);
            return object2 instanceof UUID ? object2.toString() : String.valueOf(object2);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            SmartSpawnerBridge174.callPublic(object, "org.bukkit.command.CommandSender", "sendMessage", new Class[]{String.class}, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void tryOpenMain(Object object) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseFix162", true, SmartSpawnerBridge174.class.getClassLoader());
            Method method = clazz.getDeclaredMethod("openMain", Object.class);
            method.setAccessible(true);
            method.invoke(null, object);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String entityName(String string) {
        return switch (string) {
            case "zombie" -> "ZOMBIE";
            case "spider" -> "SPIDER";
            case "creeper" -> "CREEPER";
            case "iron_golem" -> "IRON_GOLEM";
            case "breeze" -> "BREEZE";
            case "skeleton" -> "SKELETON";
            default -> null;
        };
    }

    private static String pretty(String string) {
        return switch (string) {
            case "zombie" -> "Zombie";
            case "spider" -> "Spider";
            case "creeper" -> "Creeper";
            case "iron_golem" -> "Iron Golem";
            case "breeze" -> "Breeze";
            case "skeleton" -> "Skeleton";
            default -> string;
        };
    }

    private static void log(String string, Throwable throwable) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseExpansion163", false, SmartSpawnerBridge174.class.getClassLoader());
            Field field = clazz.getDeclaredField("plugin");
            field.setAccessible(true);
            Object object = field.get(null);
            if (object != null) {
                Method method = object.getClass().getMethod("getLogger", new Class[0]);
                Object object2 = method.invoke(object, new Object[0]);
                Method method2 = object2.getClass().getMethod("warning", String.class);
                method2.invoke(object2, "[OnzeSMPBeta] " + string + ": " + SmartSpawnerBridge174.rootMessage(throwable));
                return;
            }
        }
        catch (Throwable throwable2) {
            // empty catch block
        }
        System.err.println("[OnzeSMPBeta] " + string + ": " + SmartSpawnerBridge174.rootMessage(throwable));
    }

    private static String rootMessage(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        String string = throwable2.getMessage();
        return throwable2.getClass().getSimpleName() + (String)(string == null ? "" : ": " + string);
    }
}

