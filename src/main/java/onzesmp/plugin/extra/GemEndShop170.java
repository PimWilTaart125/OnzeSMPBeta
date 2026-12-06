/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryOpenEvent
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;
import onzesmp.plugin.update.Theme196;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;

public final class GemEndShop170
implements Listener {
    private static Object plugin;
    private static GemEndShop170 instance;
    private static final Map<Integer, Offer> OFFERS;

    private GemEndShop170() {
    }

    public static void init(Object object) {
        plugin = object;
        try {
            instance = new GemEndShop170();
            Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, object.getClass().getClassLoader());
            Object object2 = clazz.getMethod("getPluginManager", new Class[0]).invoke(null, new Object[0]);
            Method method = null;
            for (Method method2 : object2.getClass().getMethods()) {
                if (!method2.getName().equals("registerEvents") || method2.getParameterCount() != 2) continue;
                method = method2;
                break;
            }
            if (method == null) {
                throw new NoSuchMethodException("PluginManager.registerEvents");
            }
            method.invoke(object2, instance, object);
            GemEndShop170.logInfo("Gem End Shop geladen: End Tools + End Armor via /gemsshop.");
        }
        catch (Throwable throwable) {
            GemEndShop170.logWarn("Gem End Shop kon niet laden: " + GemEndShop170.shortErr(throwable));
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onOpen(InventoryOpenEvent inventoryOpenEvent) {
        try {
            String string = GemEndShop170.title(inventoryOpenEvent);
            if (!GemEndShop170.isMainGemShop(string)) {
                return;
            }
            Object object = GemEndShop170.call(inventoryOpenEvent, "getInventory");
            if (object == null) {
                return;
            }
            for (Map.Entry<Integer, Offer> entry : OFFERS.entrySet()) {
                Object object2 = GemEndShop170.createEndItem(entry.getValue().id);
                if (object2 == null) continue;
                GemEndShop170.decorateOffer(object2, entry.getValue());
                GemEndShop170.callCompatible(object, "setItem", entry.getKey(), object2);
            }
        }
        catch (Throwable throwable) {
            GemEndShop170.logWarn("End Shop GUI fout: " + GemEndShop170.shortErr(throwable));
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onClick(InventoryClickEvent inventoryClickEvent) {
        try {
            String string = GemEndShop170.title(inventoryClickEvent);
            if (!GemEndShop170.isMainGemShop(string)) {
                return;
            }
            int n = GemEndShop170.number(GemEndShop170.call(inventoryClickEvent, "getRawSlot"), -1);
            Offer offer = OFFERS.get(n);
            if (offer == null) {
                return;
            }
            try {
                GemEndShop170.callCompatible(inventoryClickEvent, "setCancelled", true);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            Object object = GemEndShop170.call(inventoryClickEvent, "getWhoClicked");
            if (object == null || !GemEndShop170.isPlayer(object)) {
                return;
            }
            Object object2 = GemEndShop170.call(object, "getInventory");
            int n2 = GemEndShop170.number(GemEndShop170.call(object2, "firstEmpty"), -1);
            if (n2 < 0) {
                GemEndShop170.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe inventory zit vol.");
                return;
            }
            long l = GemEndShop170.getGems(object);
            if (l < offer.price) {
                GemEndShop170.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cNiet genoeg Gems. \u00a77Je hebt \u00a7d" + l + "\u00a77, nodig: \u00a7d" + offer.price + "\u00a77.");
                return;
            }
            Object object3 = GemEndShop170.createEndItem(offer.id);
            if (object3 == null) {
                GemEndShop170.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cEnd item kon niet worden gemaakt.");
                return;
            }
            if (!GemEndShop170.takeGems(object, offer.price)) {
                GemEndShop170.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAankoop mislukt: Gems konden niet worden afgeschreven.");
                return;
            }
            boolean bl = false;
            try {
                GemEndShop170.callCompatible(object2, "setItem", n2, object3);
                Object object4 = GemEndShop170.callCompatible(object2, "getItem", n2);
                bl = object4 != null;
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            if (!bl) {
                GemEndShop170.addGems(object, offer.price);
                GemEndShop170.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAankoop geannuleerd en Gems teruggegeven.");
                return;
            }
            GemEndShop170.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aJe kocht \u00a75" + offer.label + " \u00a7avoor \u00a7d" + offer.price + " Gems\u00a7a!");
            try {
                GemEndShop170.call(object, "closeInventory");
            }
            catch (Throwable throwable) {}
        }
        catch (Throwable throwable) {
            GemEndShop170.logWarn("End Shop aankoop fout: " + GemEndShop170.shortErr(throwable));
        }
    }

    private static boolean isMainGemShop(String string) {
        if (string == null) {
            return false;
        }
        String string2 = GemEndShop170.strip(string).toLowerCase(Locale.ROOT);
        return string2.contains("onzesmp") && string2.contains("spawner shop");
    }

    private static String title(Object object) throws Throwable {
        Object object2 = GemEndShop170.call(object, "getView");
        Object object3 = GemEndShop170.call(object2, "getTitle");
        return object3 == null ? null : String.valueOf(object3);
    }

    private static Object createEndItem(String string) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("onzesmp.plugin.extra.ExtraBootstrap", true, classLoader);
        Field field = clazz.getDeclaredField("crateManager");
        field.setAccessible(true);
        Object object = field.get(null);
        if (object == null) {
            return null;
        }
        Method method = object.getClass().getDeclaredMethod("createEndItem", String.class);
        method.setAccessible(true);
        return method.invoke(object, string);
    }

    private static void decorateOffer(Object object, Offer offer) throws Throwable {
        Object object2 = GemEndShop170.call(object, "getItemMeta");
        if (object2 == null) {
            return;
        }
        ArrayList<Object> arrayList = new ArrayList<Object>();
        try {
            Object object3 = GemEndShop170.call(object2, "getLore");
            if (object3 instanceof List) {
                for (Object e : (List)object3) {
                    arrayList.add(String.valueOf(e));
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        arrayList.add("");
        arrayList.add("\u00a7d\u00a7lGEMS SHOP");
        arrayList.add("\u00a77Prijs: \u00a7d" + offer.price + " Gems");
        arrayList.add("\u00a7a\u279c Klik om te kopen");
        GemEndShop170.callCompatible(object2, "setLore", arrayList);
        GemEndShop170.callCompatible(object, "setItemMeta", object2);
    }

    private static long getGems(Object object) {
        try {
            return GemEndShop170.numberLong(GemEndShop170.invokeRelease("getGems", new Class[]{Object.class}, object), 0L);
        }
        catch (Throwable throwable) {
            return 0L;
        }
    }

    private static boolean takeGems(Object object, long l) {
        try {
            Object object2 = GemEndShop170.invokeRelease("takeGems", new Class[]{Object.class, Long.TYPE}, object, l);
            return object2 instanceof Boolean && (Boolean)object2 != false;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void addGems(Object object, long l) {
        try {
            GemEndShop170.invokeRelease("addGems", new Class[]{Object.class, Long.TYPE}, object, l);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object invokeRelease(String string, Class<?>[] classArray, Object ... objectArray) throws Throwable {
        Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
        Method method = clazz.getDeclaredMethod(string, classArray);
        method.setAccessible(true);
        return method.invoke(null, objectArray);
    }

    private static boolean isPlayer(Object object) {
        if (object == null) {
            return false;
        }
        Object object2 = object.getClass().getInterfaces();
        int n = ((Class<?>[])object2).length;
        for (int i = 0; i < n; ++i) {
            Class<?> clazz = ((Class<?>[])object2)[i];
            if (!clazz.getName().equals("org.bukkit.entity.Player")) continue;
            return true;
        }
        for (object2 = object.getClass(); object2 != null; object2 = ((Class)object2).getSuperclass()) {
            for (Class<?> clazz : ((Class)object2).getInterfaces()) {
                if (!clazz.getName().equals("org.bukkit.entity.Player")) continue;
                return true;
            }
        }
        return object.getClass().getName().contains("CraftPlayer");
    }

    private static Object call(Object object, String string) throws Throwable {
        Method method = object.getClass().getMethod(string, new Class[0]);
        try {
            method.setAccessible(true);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return method.invoke(object, new Object[0]);
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        Method method = null;
        block2: for (Method method2 : object.getClass().getMethods()) {
            if (!method2.getName().equals(string) || method2.getParameterCount() != objectArray.length) continue;
            Class<?>[] classArray = method2.getParameterTypes();
            for (int i = 0; i < classArray.length; ++i) {
                Class<?> clazz;
                Object object2 = objectArray[i];
                if (object2 != null && !(clazz = GemEndShop170.box(classArray[i])).isAssignableFrom(object2.getClass())) continue block2;
            }
            method = method2;
            break;
        }
        if (method == null) {
            throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
        }
        try {
            method.setAccessible(true);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return method.invoke(object, objectArray);
    }

    private static Class<?> box(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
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

    private static int number(Object object, int n) {
        return object instanceof Number ? ((Number)object).intValue() : n;
    }

    private static long numberLong(Object object, long l) {
        return object instanceof Number ? ((Number)object).longValue() : l;
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            GemEndShop170.callCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("(?i)\u00a7[0-9A-FK-ORX]", "");
    }

    private static Logger logger() {
        try {
            return (Logger)GemEndShop170.call(plugin, "getLogger");
        }
        catch (Throwable throwable) {
            return Logger.getLogger("OnzeSMPBeta");
        }
    }

    private static void logInfo(String string) {
        GemEndShop170.logger().info(string);
    }

    private static void logWarn(String string) {
        GemEndShop170.logger().warning(string);
    }

    private static String shortErr(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    static {
        OFFERS = new HashMap<Integer, Offer>();
        OFFERS.put(19, new Offer("sword", "End Sword", 150L));
        OFFERS.put(20, new Offer("pickaxe", "End Pickaxe", 200L));
        OFFERS.put(21, new Offer("axe", "End Axe", 125L));
        OFFERS.put(22, new Offer("shovel", "End Shovel", 75L));
        OFFERS.put(23, new Offer("hoe", "End Hoe", 75L));
        OFFERS.put(31, new Offer("helmet", "End Helmet", 150L));
        OFFERS.put(32, new Offer("chestplate", "End Chestplate", 250L));
        OFFERS.put(33, new Offer("leggings", "End Leggings", 225L));
        OFFERS.put(34, new Offer("boots", "End Boots", 125L));
    }

    private static final class Offer {
        final String id;
        final String label;
        final long price;

        Offer(String string, String string2, long l) {
            this.id = string;
            this.label = string2;
            this.price = l;
        }
    }
}

