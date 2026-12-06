/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import onzesmp.plugin.extra.SafeInvoke162;
import onzesmp.plugin.update.Theme196;

public final class ReleaseFix162 {
    private static final String MAIN = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fSpawner Shop";
    private static final String QTY_PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fAantal: ";
    private static final String CONF_PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fBevestig: ";
    private static final int[] SPAWNER_SLOTS = new int[]{10, 12, 14, 16, 28, 30};
    private static final String[] TYPES = new String[]{"zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton"};
    private static final int[] QTY_SLOTS = new int[]{19, 20, 21, 23, 24};
    private static final int[] QUANTITIES = new int[]{1, 5, 10, 32, 64};
    private static final String[] QTY_MATS = new String[]{"LIME_DYE", "ORANGE_DYE", "EMERALD", "GOLD_INGOT", "DIAMOND"};
    private static final Map<String, BuySession> BUY = new ConcurrentHashMap<String, BuySession>();
    private static final Map<String, Object> BEAMS = new ConcurrentHashMap<String, Object>();
    private static final Pattern COLOR = Pattern.compile("(?i)\u00a7[0-9A-FK-ORX]");
    private static Object plugin;
    private static volatile boolean initialized;

    private ReleaseFix162() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            ReleaseFix162.registerEvent("org.bukkit.event.inventory.InventoryClickEvent", ReleaseFix162::onClick, "LOWEST");
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("click guard", throwable);
        }
        try {
            ReleaseFix162.registerEvent("org.bukkit.event.inventory.InventoryDragEvent", ReleaseFix162::onDrag, "LOWEST");
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("drag guard", throwable);
        }
        try {
            ReleaseFix162.registerEvent("org.bukkit.event.player.PlayerDropItemEvent", ReleaseFix162::onDrop, "LOWEST");
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("drop guard", throwable);
        }
        try {
            ReleaseFix162.registerEvent("org.bukkit.event.player.PlayerQuitEvent", ReleaseFix162::onQuit, "NORMAL");
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("quit", throwable);
        }
        ReleaseFix162.info("ReleaseFix162 geladen: beveiligde Gems Shop + crate Q-guard + beacon beam.");
    }

    public static void openMain(Object object) {
        try {
            if (!ReleaseFix162.isPlayer(object)) {
                return;
            }
            Object object2 = ReleaseFix162.inventory(54, MAIN);
            ReleaseFix162.border(object2, "CYAN_STAINED_GLASS_PANE", "\u00a7b");
            ReleaseFix162.set(object2, 4, ReleaseFix162.item("AMETHYST_SHARD", 1, "\u00a7b\u00a7lJOUW GEMS", Arrays.asList("\u00a77Huidige Gems: \u00a7d" + ReleaseFix162.gems(object), "", "\u00a77Kies hieronder een virtual spawner.")));
            for (int i = 0; i < TYPES.length; ++i) {
                Def def = ReleaseFix162.def(TYPES[i]);
                ArrayList<String> arrayList = new ArrayList<String>();
                arrayList.add("\u00a77Prijs: \u00a7d" + def.price + " Gems \u00a78per spawner");
                arrayList.add("\u00a77Productie: \u00a7f1 cycle / " + def.interval + "s");
                arrayList.add("\u00a77XP/cycle: \u00a7e" + def.xp);
                arrayList.add("\u00a77Opslag: \u00a7f" + def.capacity);
                arrayList.add("");
                arrayList.add("\u00a7a\u279c Klik om aantal te kiezen");
                ReleaseFix162.set(object2, SPAWNER_SLOTS[i], ReleaseFix162.item(def.icon, 1, ReleaseFix162.colorFor(TYPES[i]) + "\u00a7l" + def.name, arrayList));
            }
            ReleaseFix162.set(object2, 49, ReleaseFix162.item("BOOK", 1, "\u00a7b\u00a7lHOE WERKT HET?", Arrays.asList("\u00a771. Kies een spawner", "\u00a772. Kies \u00a7f1 / 5 / 10 / 32 / 64", "\u00a773. Controleer prijs", "\u00a774. Bevestig aankoop", "", "\u00a78Geen echte mobs: alles is virtual.")));
            ReleaseFix162.open(object, object2);
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("open main", throwable);
            ReleaseFix162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7cGems Shop kon niet openen.");
        }
    }

    private static void openQuantity(Object object, String string) {
        try {
            Def def = ReleaseFix162.def(string);
            BUY.put(ReleaseFix162.uuid(object), new BuySession(string, 0));
            Object object2 = ReleaseFix162.inventory(54, QTY_PREFIX + def.name);
            ReleaseFix162.border(object2, "BLUE_STAINED_GLASS_PANE", "\u00a79");
            ReleaseFix162.set(object2, 4, ReleaseFix162.item("NETHER_STAR", 1, "\u00a7b\u00a7lKIES AANTAL", Collections.singletonList("\u00a77Kies hoeveel spawners je wilt kopen.")));
            ReleaseFix162.set(object2, 13, ReleaseFix162.item(def.icon, 1, ReleaseFix162.colorFor(string) + "\u00a7l" + def.name, Arrays.asList("\u00a77Prijs per spawner: \u00a7d" + def.price + " Gems", "\u00a77Jouw Gems: \u00a7d" + ReleaseFix162.gems(object))));
            long l = ReleaseFix162.gems(object);
            for (int i = 0; i < QUANTITIES.length; ++i) {
                int n = QUANTITIES[i];
                long l2 = ReleaseFix162.safeMul(def.price, n);
                ArrayList<String> arrayList = new ArrayList<String>();
                arrayList.add("\u00a77Totaal: \u00a7a" + l2 + " Gems");
                arrayList.add("\u00a77Jij hebt: \u00a7d" + l + " Gems");
                arrayList.add("");
                arrayList.add((String)(l >= l2 ? "\u00a7a\u279c Klik om \u00a7f" + n + "x \u00a7ate selecteren" : "\u00a7c\u2716 Niet genoeg Gems"));
                ReleaseFix162.set(object2, QTY_SLOTS[i], ReleaseFix162.item(QTY_MATS[i], Math.min(64, Math.max(1, n)), "\u00a7a\u00a7lKOOP \u00a7f" + n + "x", arrayList));
            }
            ReleaseFix162.set(object2, 45, ReleaseFix162.item("ARROW", 1, "\u00a7e\u00a7lTERUG", Collections.singletonList("\u00a77Terug naar Spawner Shop")));
            ReleaseFix162.open(object, object2);
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("open quantity", throwable);
        }
    }

    private static void openConfirm(Object object, String string, int n) {
        try {
            Def def = ReleaseFix162.def(string);
            long l = ReleaseFix162.safeMul(def.price, n);
            long l2 = ReleaseFix162.gems(object);
            BUY.put(ReleaseFix162.uuid(object), new BuySession(string, n));
            Object object2 = ReleaseFix162.inventory(45, CONF_PREFIX + def.name + " x" + n);
            ReleaseFix162.border45(object2, "LIGHT_BLUE_STAINED_GLASS_PANE", "\u00a7b");
            ReleaseFix162.set(object2, 4, ReleaseFix162.item("NETHER_STAR", 1, "\u00a7b\u00a7lAANKOOP BEVESTIGEN", Collections.singletonList("\u00a77Controleer alles voordat Gems worden afgeschreven.")));
            ReleaseFix162.set(object2, 22, ReleaseFix162.item(def.icon, Math.min(64, Math.max(1, n)), ReleaseFix162.colorFor(string) + "\u00a7l" + def.name + " \u00a7fx" + n, Arrays.asList("\u00a77Prijs per stuk: \u00a7d" + def.price + " Gems", "\u00a77Totale prijs: \u00a7a" + l + " Gems", "\u00a77Jouw Gems: \u00a7d" + l2, "", l2 >= l ? "\u00a7aJe hebt genoeg Gems." : "\u00a7cNiet genoeg Gems.")));
            ReleaseFix162.set(object2, 20, ReleaseFix162.item("RED_CONCRETE", 1, "\u00a7c\u00a7lANNULEREN", Collections.singletonList("\u00a77Terug naar aantallen")));
            ReleaseFix162.set(object2, 24, ReleaseFix162.item(l2 >= l ? "LIME_CONCRETE" : "GRAY_CONCRETE", 1, l2 >= l ? "\u00a7a\u00a7lBEVESTIG AANKOOP" : "\u00a7c\u00a7lNIET GENOEG GEMS", Arrays.asList("\u00a77Aantal: \u00a7f" + n, "\u00a77Totaal: \u00a7a" + l + " Gems", "", l2 >= l ? "\u00a7a\u279c Klik om te kopen" : "\u00a7cJe mist \u00a7f" + (l - l2) + " \u00a7cGems")));
            ReleaseFix162.open(object, object2);
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("open confirm", throwable);
        }
    }

    private static void purchase(Object object, BuySession buySession) {
        if (buySession == null || buySession.qty <= 0 || buySession.qty > 64) {
            return;
        }
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
            Field field = clazz.getDeclaredField("GEM_SESSIONS");
            field.setAccessible(true);
            Map map = (Map)field.get(null);
            Class<?> clazz2 = Class.forName("onzesmp.plugin.extra.ReleaseSystems160$GemSession", true, plugin.getClass().getClassLoader());
            Constructor<?> constructor = clazz2.getDeclaredConstructor(String.class, Integer.TYPE);
            constructor.setAccessible(true);
            map.put(ReleaseFix162.uuid(object), constructor.newInstance(buySession.type, buySession.qty));
            Method method = clazz.getDeclaredMethod("buySpawners", Object.class);
            method.setAccessible(true);
            method.invoke(null, object);
        }
        catch (InvocationTargetException invocationTargetException) {
            ReleaseFix162.log("purchase", invocationTargetException.getCause());
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("purchase", throwable);
            ReleaseFix162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7cAankoop kon niet worden afgerond.");
        }
    }

    private static void onClick(Object object) {
        try {
            String string = ReleaseFix162.titleFromEvent(object);
            if (string == null) {
                return;
            }
            Object object2 = ReleaseFix162.publicCall(object, "org.bukkit.event.inventory.InventoryClickEvent", "getWhoClicked", new Object[0]);
            int n = ((Number)ReleaseFix162.publicCall(object, "org.bukkit.event.inventory.InventoryClickEvent", "getRawSlot", new Object[0])).intValue();
            if (ReleaseFix162.isOurGemTitle(string)) {
                ReleaseFix162.cancelEvent(object, "org.bukkit.event.inventory.InventoryClickEvent");
                if (!ReleaseFix162.isPlayer(object2) || n < 0) {
                    return;
                }
                if (ReleaseFix162.eq(string, MAIN)) {
                    for (int i = 0; i < SPAWNER_SLOTS.length; ++i) {
                        if (n != SPAWNER_SLOTS[i]) continue;
                        ReleaseFix162.openQuantity(object2, TYPES[i]);
                        return;
                    }
                    return;
                }
                if (ReleaseFix162.strip(string).startsWith(ReleaseFix162.strip(QTY_PREFIX))) {
                    BuySession buySession = BUY.get(ReleaseFix162.uuid(object2));
                    if (buySession == null) {
                        return;
                    }
                    if (n == 45) {
                        ReleaseFix162.openMain(object2);
                        return;
                    }
                    for (int i = 0; i < QTY_SLOTS.length; ++i) {
                        if (n != QTY_SLOTS[i]) continue;
                        ReleaseFix162.openConfirm(object2, buySession.type, QUANTITIES[i]);
                        return;
                    }
                    return;
                }
                if (ReleaseFix162.strip(string).startsWith(ReleaseFix162.strip(CONF_PREFIX))) {
                    BuySession buySession = BUY.get(ReleaseFix162.uuid(object2));
                    if (buySession == null) {
                        return;
                    }
                    if (n == 20) {
                        ReleaseFix162.openQuantity(object2, buySession.type);
                        return;
                    }
                    if (n == 24) {
                        ReleaseFix162.purchase(object2, buySession);
                        return;
                    }
                }
                return;
            }
            if (ReleaseFix162.isCrateTitle(string)) {
                ReleaseFix162.cancelEvent(object, "org.bukkit.event.inventory.InventoryClickEvent");
            }
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("GUI click", throwable);
        }
    }

    private static void onDrag(Object object) {
        try {
            String string = ReleaseFix162.titleFromEvent(object);
            if (string != null && (ReleaseFix162.isOurGemTitle(string) || ReleaseFix162.isCrateTitle(string))) {
                ReleaseFix162.cancelEvent(object, "org.bukkit.event.inventory.InventoryDragEvent");
            }
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("GUI drag", throwable);
        }
    }

    private static void onDrop(Object object) {
        try {
            Object object2 = ReleaseFix162.publicCall(object, "org.bukkit.event.player.PlayerDropItemEvent", "getPlayer", new Object[0]);
            String string = ReleaseFix162.currentTitle(object2);
            if (string != null && (ReleaseFix162.isOurGemTitle(string) || ReleaseFix162.isCrateTitle(string))) {
                ReleaseFix162.cancelEvent(object, "org.bukkit.event.player.PlayerDropItemEvent");
            }
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("Q guard", throwable);
        }
    }

    private static void onQuit(Object object) {
        try {
            Object object2 = ReleaseFix162.publicCall(object, "org.bukkit.event.player.PlayerQuitEvent", "getPlayer", new Object[0]);
            BUY.remove(ReleaseFix162.uuid(object2));
            ReleaseFix162.removeBeam(ReleaseFix162.uuid(object2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void handleFancyClick(Object object) {
        try {
            String string;
            String string2 = ReleaseFix162.titleFromEvent(object);
            if (string2 == null || !ReleaseFix162.isCrateTitle(string2)) {
                return;
            }
            ReleaseFix162.cancelEvent(object, "org.bukkit.event.inventory.InventoryClickEvent");
            String string3 = ReleaseFix162.strip(string2);
            if (!string3.contains("OnzeSMP Crates")) {
                return;
            }
            int n = ((Number)ReleaseFix162.publicCall(object, "org.bukkit.event.inventory.InventoryClickEvent", "getRawSlot", new Object[0])).intValue();
            String string4 = n == 10 ? "common" : (n == 12 ? "rare" : (n == 14 ? "epic" : (n == 16 ? "end" : null)));
            if (string4 == null) {
                return;
            }
            Object object2 = ReleaseFix162.publicCall(object, "org.bukkit.event.inventory.InventoryClickEvent", "getWhoClicked", new Object[0]);
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.FancyCrateSystem", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("manager", new Class[0]);
            method.setAccessible(true);
            Object object3 = method.invoke(null, new Object[0]);
            Method method2 = clazz.getDeclaredMethod("openPreview", Object.class, String.class, Object.class);
            method2.setAccessible(true);
            method2.invoke(null, object2, string4, object3);
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("Fancy click", ReleaseFix162.unwrap(throwable));
        }
    }

    public static void handleFancyDrag(Object object) {
        try {
            String string = ReleaseFix162.titleFromEvent(object);
            if (string != null && ReleaseFix162.isCrateTitle(string)) {
                ReleaseFix162.cancelEvent(object, "org.bukkit.event.inventory.InventoryDragEvent");
            }
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("Fancy drag", throwable);
        }
    }

    public static void beamPulse(Object object, String string, int n) {
        try {
            if (object == null || n < 0) {
                return;
            }
            String string2 = ReleaseFix162.uuid(object);
            Object object2 = ReleaseFix162.crateLocation(object);
            if (object2 == null) {
                return;
            }
            if (n % 2 == 0) {
                ReleaseFix162.updateBeam(string2, object2, string, n);
            }
            if (n % 3 == 0) {
                ReleaseFix162.verticalParticles(object2, string, n);
            }
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("beam pulse", throwable);
        }
    }

    public static void beamFinal(Object object, String string) {
        try {
            if (object == null) {
                return;
            }
            String string2 = ReleaseFix162.uuid(object);
            Object object2 = ReleaseFix162.crateLocation(object);
            if (object2 != null) {
                ReleaseFix162.verticalParticles(object2, string, 99);
                ReleaseFix162.burst(object2, string);
            }
            ReleaseFix162.schedule(() -> ReleaseFix162.removeBeam(string2), 30L);
        }
        catch (Throwable throwable) {
            ReleaseFix162.log("beam final", throwable);
        }
    }

    private static Object crateLocation(Object object) throws Throwable {
        Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
        Field field = clazz.getDeclaredField("LAST_CRATE_LOC");
        field.setAccessible(true);
        Map map = (Map)field.get(null);
        return map.get(ReleaseFix162.uuid(object));
    }

    private static void updateBeam(String string, Object object, String string2, int n) throws Throwable {
        Object object2 = BEAMS.get(string);
        if (object2 == null || !ReleaseFix162.isValidEntity(object2)) {
            object2 = ReleaseFix162.spawnBeamDisplay(object, string2, n);
            if (object2 != null) {
                BEAMS.put(string, object2);
                String string3 = string;
                ReleaseFix162.schedule(() -> ReleaseFix162.removeBeam(string3), 240L);
            }
        } else {
            ReleaseFix162.setBeamBlock(object2, string2, n);
        }
    }

    private static Object spawnBeamDisplay(Object object, String string, int n) throws Throwable {
        Object object2;
        Object object3 = ReleaseFix162.cloneLocation(object);
        ReleaseFix162.add(object3, 0.41, 1.0, 0.41);
        Object object4 = ReleaseFix162.publicCall(object3, "org.bukkit.Location", "getWorld", new Object[0]);
        if (object4 == null) {
            return null;
        }
        Class<?> clazz = Class.forName("org.bukkit.entity.EntityType", true, plugin.getClass().getClassLoader());
        Object obj = Enum.valueOf((Class)clazz, "BLOCK_DISPLAY");
        Class<?> clazz2 = Class.forName("org.bukkit.Location", true, plugin.getClass().getClassLoader());
        Method method = Class.forName("org.bukkit.World", true, plugin.getClass().getClassLoader()).getMethod("spawnEntity", clazz2, clazz);
        Object object5 = method.invoke(object4, object3, obj);
        ReleaseFix162.setBeamBlock(object5, string, n);
        try {
            object2 = Class.forName("org.bukkit.entity.Display", true, plugin.getClass().getClassLoader());
            ((Class)object2).getMethod("setGlowing", Boolean.TYPE).invoke(object5, true);
            ((Class)object2).getMethod("setViewRange", Float.TYPE).invoke(object5, Float.valueOf(96.0f));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            object2 = plugin.getClass().getClassLoader();
            Class<?> clazz3 = Class.forName("org.joml.Vector3f", true, (ClassLoader)object2);
            Class<?> clazz4 = Class.forName("org.joml.AxisAngle4f", true, (ClassLoader)object2);
            Class<?> clazz5 = Class.forName("org.bukkit.util.Transformation", true, (ClassLoader)object2);
            Object obj2 = clazz3.getConstructor(Float.TYPE, Float.TYPE, Float.TYPE).newInstance(Float.valueOf(0.0f), Float.valueOf(0.0f), Float.valueOf(0.0f));
            Object obj3 = clazz4.getConstructor(new Class[0]).newInstance(new Object[0]);
            Object obj4 = clazz3.getConstructor(Float.TYPE, Float.TYPE, Float.TYPE).newInstance(Float.valueOf(0.18f), Float.valueOf(80.0f), Float.valueOf(0.18f));
            Object obj5 = clazz5.getConstructor(clazz3, clazz4, clazz3, clazz4).newInstance(obj2, obj3, obj4, obj3);
            Class.forName("org.bukkit.entity.Display", true, (ClassLoader)object2).getMethod("setTransformation", clazz5).invoke(object5, obj5);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return object5;
    }

    private static void setBeamBlock(Object object, String string, int n) throws Throwable {
        String[] stringArray = new String[]{"WHITE_STAINED_GLASS", "LIGHT_BLUE_STAINED_GLASS", "LIME_STAINED_GLASS", "YELLOW_STAINED_GLASS", "MAGENTA_STAINED_GLASS", "PURPLE_STAINED_GLASS", "BLUE_STAINED_GLASS"};
        int n2 = ReleaseFix162.tier(string);
        String string2 = stringArray[Math.floorMod(n + n2 * 2, stringArray.length)];
        Class<?> clazz = Class.forName("org.bukkit.Material", true, plugin.getClass().getClassLoader());
        Object obj = Enum.valueOf((Class)clazz, string2);
        Object object2 = clazz.getMethod("createBlockData", new Class[0]).invoke(obj, new Object[0]);
        Class<?> clazz2 = Class.forName("org.bukkit.block.data.BlockData", true, plugin.getClass().getClassLoader());
        Class.forName("org.bukkit.entity.BlockDisplay", true, plugin.getClass().getClassLoader()).getMethod("setBlock", clazz2).invoke(object, object2);
    }

    private static boolean isValidEntity(Object object) {
        try {
            Object object2 = SafeInvoke162.call0(object, "isValid");
            return Boolean.TRUE.equals(object2);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void removeBeam(String string) {
        Object object = BEAMS.remove(string);
        if (object != null) {
            try {
                SafeInvoke162.call0(object, "remove");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    private static void verticalParticles(Object object, String string, int n) throws Throwable {
        String[] stringArray = new String[]{"END_ROD", "ELECTRIC_SPARK", "HAPPY_VILLAGER", "PORTAL", "WITCH"};
        int n2 = ReleaseFix162.tier(string);
        String string2 = stringArray[Math.floorMod(n + n2, stringArray.length)];
        for (int i = 1; i <= 40 + n2 * 6; i += 2) {
            Object object2 = ReleaseFix162.cloneLocation(object);
            ReleaseFix162.add(object2, 0.5, i, 0.5);
            ReleaseFix162.spawnParticle(object2, string2, 1 + n2 / 2);
        }
    }

    private static void burst(Object object, String string) throws Throwable {
        String[] stringArray;
        for (String string2 : stringArray = new String[]{"FIREWORK", "TOTEM_OF_UNDYING", "END_ROD", "ELECTRIC_SPARK"}) {
            Object object2 = ReleaseFix162.cloneLocation(object);
            ReleaseFix162.add(object2, 0.5, 1.2, 0.5);
            ReleaseFix162.spawnParticle(object2, string2, 8 + ReleaseFix162.tier(string) * 4);
        }
    }

    private static void spawnParticle(Object object, String string, int n) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("spawnParticle", Object.class, String.class, Integer.TYPE);
            method.setAccessible(true);
            method.invoke(null, object, string, n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean isOurGemTitle(String string) {
        String string2 = ReleaseFix162.strip(string);
        return string2.equals(ReleaseFix162.strip(MAIN)) || string2.startsWith(ReleaseFix162.strip(QTY_PREFIX)) || string2.startsWith(ReleaseFix162.strip(CONF_PREFIX));
    }

    private static boolean isCrateTitle(String string) {
        String string2 = ReleaseFix162.strip(string).toUpperCase(Locale.ROOT);
        return string2.contains("CRATE ROLL") || string2.contains("ONZESMP CRATES") || string2.contains("CRATE PREVIEW") || string2.contains("DAILY CRATE") || string2.contains("WEEKLY CRATE");
    }

    private static boolean eq(String string, String string2) {
        return ReleaseFix162.strip(string).equals(ReleaseFix162.strip(string2));
    }

    private static String strip(String string) {
        if (string == null) {
            return "";
        }
        return COLOR.matcher(string).replaceAll("").replace("\u00a7l", "").replace("\u00a7r", "").trim();
    }

    private static String colorFor(String string) {
        return switch (string) {
            case "zombie" -> "\u00a72";
            case "spider" -> "\u00a77";
            case "creeper" -> "\u00a7a";
            case "iron_golem" -> "\u00a7f";
            case "breeze" -> "\u00a7b";
            case "skeleton" -> "\u00a76";
            default -> "\u00a7b";
        };
    }

    private static int tier(String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        return string2.contains("end") ? 5 : (string2.contains("epic") ? 4 : (string2.contains("weekly") ? 4 : (string2.contains("rare") ? 3 : (string2.contains("common") ? 2 : 1))));
    }

    private static long safeMul(long l, int n) {
        try {
            return Math.multiplyExact(l, (long)n);
        }
        catch (ArithmeticException arithmeticException) {
            return Long.MAX_VALUE;
        }
    }

    private static Def def(String string) throws Throwable {
        Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
        Method method = clazz.getDeclaredMethod("def", String.class);
        method.setAccessible(true);
        Object object = method.invoke(null, string);
        return new Def(ReleaseFix162.strField(object, "name"), ReleaseFix162.strField(object, "icon"), ReleaseFix162.longField(object, "gemPrice"), ReleaseFix162.intField(object, "intervalSec"), ReleaseFix162.intField(object, "xpPerCycle"), ReleaseFix162.longField(object, "capacity"));
    }

    private static String strField(Object object, String string) throws Throwable {
        Field field = object.getClass().getDeclaredField(string);
        field.setAccessible(true);
        return String.valueOf(field.get(object));
    }

    private static long longField(Object object, String string) throws Throwable {
        Field field = object.getClass().getDeclaredField(string);
        field.setAccessible(true);
        return ((Number)field.get(object)).longValue();
    }

    private static int intField(Object object, String string) throws Throwable {
        Field field = object.getClass().getDeclaredField(string);
        field.setAccessible(true);
        return ((Number)field.get(object)).intValue();
    }

    private static long gems(Object object) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("getGems", Object.class);
            method.setAccessible(true);
            return ((Number)method.invoke(null, object)).longValue();
        }
        catch (Throwable throwable) {
            return 0L;
        }
    }

    private static String uuid(Object object) throws Throwable {
        return String.valueOf(ReleaseFix162.publicCall(object, "org.bukkit.entity.Player", "getUniqueId", new Object[0]));
    }

    private static boolean isPlayer(Object object) {
        try {
            return Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader()).isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static Object inventory(int n, String string) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.InventoryHolder", true, classLoader);
        return clazz.getMethod("createInventory", clazz2, Integer.TYPE, String.class).invoke(null, null, n, string);
    }

    private static Object item(String string, int n, String string2, List<String> list) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Object obj = Enum.valueOf((Class)clazz, string);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        Object obj2 = clazz2.getConstructor(clazz, Integer.TYPE).newInstance(obj, Math.max(1, Math.min(64, n)));
        Object object = clazz2.getMethod("getItemMeta", new Class[0]).invoke(obj2, new Object[0]);
        if (object != null) {
            Class<?> clazz3 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, classLoader);
            clazz3.getMethod("setDisplayName", String.class).invoke(object, string2);
            clazz3.getMethod("setLore", List.class).invoke(object, list);
            clazz2.getMethod("setItemMeta", clazz3).invoke(obj2, object);
        }
        return obj2;
    }

    private static void set(Object object, int n, Object object2) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.inventory.Inventory", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        clazz.getMethod("setItem", Integer.TYPE, clazz2).invoke(object, n, object2);
    }

    private static void open(Object object, Object object2) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.entity.Player", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.Inventory", true, classLoader);
        clazz.getMethod("openInventory", clazz2).invoke(object, object2);
    }

    private static void border(Object object, String string, String string2) throws Throwable {
        for (int i = 0; i < 54; ++i) {
            int n = i / 9;
            int n2 = i % 9;
            if (n != 0 && n != 5 && n2 != 0 && n2 != 8) continue;
            ReleaseFix162.set(object, i, ReleaseFix162.item(string, 1, string2, Collections.emptyList()));
        }
    }

    private static void border45(Object object, String string, String string2) throws Throwable {
        for (int i = 0; i < 45; ++i) {
            int n = i / 9;
            int n2 = i % 9;
            if (n != 0 && n != 4 && n2 != 0 && n2 != 8) continue;
            ReleaseFix162.set(object, i, ReleaseFix162.item(string, 1, string2, Collections.emptyList()));
        }
    }

    private static void registerEvent(String string, Consumer<Object> consumer, String string2) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Class<?> clazz4 = Class.forName(string, true, classLoader);
        Class<?> clazz5 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
        Object object2 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> ReleaseFix162.defaultVal(method.getReturnType()));
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                consumer.accept(objectArray[1]);
            }
            return null;
        });
        Object obj = Enum.valueOf((Class)clazz3, string2);
        Class<?> clazz6 = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Object object4 = clazz6.getMethod("getPluginManager", new Class[0]).invoke(null, new Object[0]);
        Class<?> clazz7 = Class.forName("org.bukkit.plugin.PluginManager", true, classLoader);
        clazz7.getMethod("registerEvent", Class.class, clazz, clazz3, clazz2, clazz5, Boolean.TYPE).invoke(object4, clazz4, object2, obj, object3, plugin, false);
    }

    private static Object defaultVal(Class<?> clazz) {
        if (clazz == Boolean.TYPE) {
            return false;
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
        if (clazz == Character.TYPE) {
            return Character.valueOf('\u0000');
        }
        return null;
    }

    private static Object publicCall(Object object, String string, String string2, Object ... objectArray) throws Throwable {
        Class<?> clazz = Class.forName(string, true, plugin.getClass().getClassLoader());
        Method method = ReleaseFix162.find(clazz, string2, objectArray);
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Method find(Class<?> clazz, String string, Object[] objectArray) throws Exception {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || !ReleaseFix162.compatible(method.getParameterTypes(), objectArray)) continue;
            return method;
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !ReleaseFix162.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass()))) continue;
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
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static void cancelEvent(Object object, String string) throws Throwable {
        ReleaseFix162.publicCall(object, string, "setCancelled", true);
    }

    private static String titleFromEvent(Object object) throws Throwable {
        Object object2 = SafeInvoke162.call0(object, "getView");
        return String.valueOf(ReleaseFix162.publicCall(object2, "org.bukkit.inventory.InventoryView", "getTitle", new Object[0]));
    }

    private static String currentTitle(Object object) throws Throwable {
        Object object2 = ReleaseFix162.publicCall(object, "org.bukkit.entity.Player", "getOpenInventory", new Object[0]);
        return String.valueOf(ReleaseFix162.publicCall(object2, "org.bukkit.inventory.InventoryView", "getTitle", new Object[0]));
    }

    private static Object cloneLocation(Object object) throws Throwable {
        return ReleaseFix162.publicCall(object, "org.bukkit.Location", "clone", new Object[0]);
    }

    private static void add(Object object, double d, double d2, double d3) throws Throwable {
        ReleaseFix162.publicCall(object, "org.bukkit.Location", "add", d, d2, d3);
    }

    private static void schedule(Runnable runnable, long l) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("schedule", Runnable.class, Long.TYPE);
            method.setAccessible(true);
            method.invoke(null, runnable, l);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Throwable unwrap(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        return throwable;
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            ReleaseFix162.publicCall(object, "org.bukkit.command.CommandSender", "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void info(String string) {
        try {
            Object object = SafeInvoke162.call0(plugin, "getLogger");
            SafeInvoke162.invoke(object, "info", "[ReleaseFix162] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void log(String string, Throwable throwable) {
        try {
            Object object = SafeInvoke162.call0(plugin, "getLogger");
            SafeInvoke162.invoke(object, "warning", "[ReleaseFix162] " + string + ": " + throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage()));
        }
        catch (Throwable throwable2) {
            // empty catch block
        }
    }

    private record Def(String name, String icon, long price, int interval, int xp, long capacity) {
    }

    private record BuySession(String type, int qty) {
    }
}

