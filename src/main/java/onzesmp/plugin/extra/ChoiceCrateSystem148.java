/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import onzesmp.plugin.extra.CrateGuiFix152;
import onzesmp.plugin.extra.CustomCratePools;
import onzesmp.plugin.update.Theme196;

public final class ChoiceCrateSystem148 {
    private static Object plugin;
    private static boolean initialized;
    private static final Random RNG;
    private static final Map<String, Session> SESSIONS;
    private static final Map<Object, Boolean> HANDLED;
    private static final List<Object> KEEP;
    private static final String TITLE_MARK = "OnzeSMP \u2022 Select 1 Reward";

    private ChoiceCrateSystem148() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            ChoiceCrateSystem148.registerEvent("org.bukkit.event.inventory.InventoryClickEvent", ChoiceCrateSystem148::onClick);
        }
        catch (Throwable throwable) {
            ChoiceCrateSystem148.log("Choice Crates click-listener kon niet laden: " + ChoiceCrateSystem148.root(throwable), true);
        }
        try {
            ChoiceCrateSystem148.registerEvent("org.bukkit.event.inventory.InventoryDragEvent", ChoiceCrateSystem148::onDrag);
        }
        catch (Throwable throwable) {
            ChoiceCrateSystem148.log("Choice Crates drag-listener kon niet laden: " + ChoiceCrateSystem148.root(throwable), true);
        }
        ChoiceCrateSystem148.log("Random Roll Crates actief: fysieke crates rollen automatisch een willekeurige reward.", false);
    }

    public static boolean interceptNormal(Object object) {
        return false;
    }

    public static boolean interceptSpecial(Object object) {
        return false;
    }

    private static boolean isRightClickMainHand(Object object) throws Throwable {
        Object object2 = null;
        try {
            object2 = ChoiceCrateSystem148.call0(object, "getHand");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (object2 != null && !String.valueOf(object2).equalsIgnoreCase("HAND")) {
            return false;
        }
        Object object3 = ChoiceCrateSystem148.call0(object, "getAction");
        return String.valueOf(object3).equalsIgnoreCase("RIGHT_CLICK_BLOCK");
    }

    private static void open(Object object, String string, boolean bl, Object object2) throws Throwable {
        if (!ChoiceCrateSystem148.isPlayer(object)) {
            return;
        }
        String string2 = ChoiceCrateSystem148.uuid(object);
        Session session = SESSIONS.get(string2);
        long l = System.currentTimeMillis();
        if (session == null || !session.type.equals(string) || l - session.created > 600000L) {
            List<Reward> list = ChoiceCrateSystem148.choose(string);
            session = new Session(string, bl, object2, list, l);
            SESSIONS.put(string2, session);
        } else if (object2 != null) {
            session.normalTypeObj = object2;
        }
        ChoiceCrateSystem148.render(object, session);
    }

    private static void render(Object object, Session session) throws Throwable {
        int n;
        Object object2 = ChoiceCrateSystem148.createInventory(54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fSelect 1 Reward");
        Object object3 = ChoiceCrateSystem148.item("CYAN_STAINED_GLASS_PANE", "\u00a7b", List.of());
        Object object4 = ChoiceCrateSystem148.item("BLUE_STAINED_GLASS_PANE", "\u00a79", List.of());
        for (int i = 0; i < 54; ++i) {
            int n2 = i / 9;
            n = i % 9;
            if (n2 != 0 && n2 != 5 && n != 0 && n != 8) continue;
            ChoiceCrateSystem148.setItem(object2, i, (i + n2) % 2 == 0 ? object3 : object4);
        }
        String string = ChoiceCrateSystem148.crateName(session.type);
        ChoiceCrateSystem148.setItem(object2, 4, ChoiceCrateSystem148.item(ChoiceCrateSystem148.crateIcon(session.type), "\u00a7b\u00a7l" + string + " \u00a7fRewards", List.of("\u00a77Kies \u00a7f1 \u00a77van de rewards hieronder.", "\u00a77Hoe beter de crate, hoe beter de keuzes.", "", "\u00a7eKlik een reward om hem te selecteren.")));
        int[] nArray = ChoiceCrateSystem148.positions(session.choices.size());
        session.slotToReward.clear();
        for (n = 0; n < session.choices.size() && n < nArray.length; ++n) {
            int n3 = nArray[n];
            Reward reward = session.choices.get(n);
            boolean bl = n == session.selected;
            String string2 = bl ? "\u00a7a\u2714 \u00a7f" + reward.display : ChoiceCrateSystem148.colorFor(session.type) + "\u00a7l" + reward.display;
            List<String> list = bl ? List.of("", "\u00a7a\u00a7lGESELECTEERD", "\u00a77Klik een andere reward om te wisselen.") : List.of("", "\u00a7e\u279c Klik om deze reward te kiezen");
            ChoiceCrateSystem148.setItem(object2, n3, ChoiceCrateSystem148.itemAmount(reward.icon, Math.max(1, Math.min(64, reward.previewAmount())), string2, list));
            session.slotToReward.put(n3, n);
        }
        if (session.selected >= 0) {
            Reward reward = session.choices.get(session.selected);
            ChoiceCrateSystem148.setItem(object2, 49, ChoiceCrateSystem148.item("LIME_CONCRETE", "\u00a7a\u00a7l\u2714 CONFIRM", List.of("\u00a77Je ontvangt:", "\u00a7f" + reward.display, "", "\u00a7a\u279c Klik om te bevestigen")));
        } else {
            ChoiceCrateSystem148.setItem(object2, 49, ChoiceCrateSystem148.item("RED_CONCRETE", "\u00a7c\u00a7lCONFIRM", List.of("\u00a77Selecteer eerst \u00e9\u00e9n reward.", "", "\u00a7cNog geen reward geselecteerd.")));
        }
        ChoiceCrateSystem148.setItem(object2, 45, ChoiceCrateSystem148.item("BARRIER", "\u00a7c\u00a7lSluiten", List.of("\u00a77Je selectie blijft 10 minuten bewaard.")));
        ChoiceCrateSystem148.setItem(object2, 53, ChoiceCrateSystem148.item("TRIPWIRE_HOOK", ChoiceCrateSystem148.colorFor(session.type) + "\u00a7l" + string + " Key", List.of("\u00a77De key wordt pas gebruikt", "\u00a77wanneer je op \u00a7aConfirm \u00a77klikt.")));
        ChoiceCrateSystem148.openInventory(object, object2);
        ChoiceCrateSystem148.play(object, "ui.button.click", 0.8f, 1.2f);
    }

    private static void onClick(Object object) {
        try {
            Object object2 = ChoiceCrateSystem148.call0(object, "getView");
            if (object2 == null) {
                return;
            }
            String string = ChoiceCrateSystem148.strip(String.valueOf(ChoiceCrateSystem148.call0(object2, "getTitle")));
            if (!string.startsWith(TITLE_MARK)) {
                return;
            }
            ChoiceCrateSystem148.callCompatible(object, "setCancelled", true);
            Object object3 = ChoiceCrateSystem148.call0(object, "getWhoClicked");
            if (!ChoiceCrateSystem148.isPlayer(object3)) {
                return;
            }
            int n = ((Number)ChoiceCrateSystem148.call0(object, "getRawSlot")).intValue();
            Session session = SESSIONS.get(ChoiceCrateSystem148.uuid(object3));
            if (session == null) {
                ChoiceCrateSystem148.close(object3);
                return;
            }
            if (n == 45) {
                ChoiceCrateSystem148.close(object3);
                return;
            }
            Integer n2 = session.slotToReward.get(n);
            if (n2 != null) {
                session.selected = n2;
                ChoiceCrateSystem148.play(object3, "ui.button.click", 0.8f, 1.6f);
                ChoiceCrateSystem148.schedule(() -> {
                    try {
                        ChoiceCrateSystem148.render(object3, session);
                    }
                    catch (Throwable throwable) {
                        ChoiceCrateSystem148.log(ChoiceCrateSystem148.root(throwable), true);
                    }
                }, 1L);
                return;
            }
            if (n == 49) {
                if (session.selected < 0 || session.selected >= session.choices.size()) {
                    ChoiceCrateSystem148.send(object3, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7cKies eerst een reward.");
                    ChoiceCrateSystem148.play(object3, "entity.villager.no", 0.8f, 1.0f);
                    return;
                }
                Reward reward = session.choices.get(session.selected);
                if (!ChoiceCrateSystem148.consumeKey(object3, session)) {
                    ChoiceCrateSystem148.send(object3, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7cJe hebt een " + ChoiceCrateSystem148.colorFor(session.type) + ChoiceCrateSystem148.crateName(session.type) + " Key \u00a7cnodig.");
                    ChoiceCrateSystem148.play(object3, "entity.villager.no", 0.8f, 0.9f);
                    return;
                }
                ChoiceCrateSystem148.grant(object3, reward);
                SESSIONS.remove(ChoiceCrateSystem148.uuid(object3));
                ChoiceCrateSystem148.close(object3);
                ChoiceCrateSystem148.play(object3, "ui.toast.challenge_complete", 1.0f, 1.1f);
                ChoiceCrateSystem148.broadcast("\u00a7bOnzeSMP \u00a78\u00bb \u00a7f" + ChoiceCrateSystem148.name(object3) + " \u00a77heeft in de " + ChoiceCrateSystem148.colorFor(session.type) + ChoiceCrateSystem148.crateName(session.type) + " \u00a77een \u00a7f" + reward.display + " \u00a7aGewonnen!!!");
            }
        }
        catch (Throwable throwable) {
            ChoiceCrateSystem148.log("Choice crate click fout: " + ChoiceCrateSystem148.root(throwable), true);
        }
    }

    private static void onDrag(Object object) {
        try {
            Object object2 = ChoiceCrateSystem148.call0(object, "getView");
            if (object2 == null) {
                return;
            }
            String string = ChoiceCrateSystem148.strip(String.valueOf(ChoiceCrateSystem148.call0(object2, "getTitle")));
            if (string.startsWith(TITLE_MARK)) {
                ChoiceCrateSystem148.callCompatible(object, "setCancelled", true);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean consumeKey(Object object, Session session) throws Throwable {
        if (session.special) {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.SurvivalUpdate147", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("consumeSpecialKey", Object.class, String.class);
            method.setAccessible(true);
            return Boolean.TRUE.equals(method.invoke(null, object, session.type));
        }
        Object object2 = ChoiceCrateSystem148.crateManager();
        if (object2 == null || session.normalTypeObj == null) {
            return false;
        }
        Method method = ChoiceCrateSystem148.findMethod(object2.getClass(), "consumeKey", 2);
        method.setAccessible(true);
        return Boolean.TRUE.equals(method.invoke(object2, object, session.normalTypeObj));
    }

    private static void grant(Object object, Reward reward) throws Throwable {
        Object object2;
        Object object3;
        Object object4 = ChoiceCrateSystem148.crateManager();
        if (reward.money > 0.0) {
            if (object4 != null) {
                Method method = ChoiceCrateSystem148.findMethod(object4.getClass(), "depositMoney", 2);
                method.setAccessible(true);
                method.invoke(object4, object, reward.money);
            }
            ChoiceCrateSystem148.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7a+\u20ac" + ChoiceCrateSystem148.trim(reward.money));
            return;
        }
        if (reward.gems > 0L) {
            if (object4 != null) {
                Method method = ChoiceCrateSystem148.findMethod(object4.getClass(), "addGems", 2);
                method.setAccessible(true);
                method.invoke(object4, object, reward.gems);
            }
            ChoiceCrateSystem148.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7d+" + reward.gems + " Gems");
            return;
        }
        if (reward.endId != null && object4 != null) {
            object3 = ChoiceCrateSystem148.findMethod(object4.getClass(), "createEndItem", 1);
            ((Method)object3).setAccessible(true);
            object2 = ((Method)object3).invoke(object4, reward.endId);
        } else {
            object2 = ChoiceCrateSystem148.itemStack(reward.icon, reward.amount);
        }
        if (object2 == null) {
            return;
        }
        if (object4 != null) {
            object3 = ChoiceCrateSystem148.findMethod(object4.getClass(), "giveItem", 2);
            ((Method)object3).setAccessible(true);
            ((Method)object3).invoke(object4, object, object2);
        } else {
            object3 = ChoiceCrateSystem148.call0(object, "getInventory");
            ChoiceCrateSystem148.callCompatible(object3, "addItem", ChoiceCrateSystem148.itemStackArray(object2));
        }
        ChoiceCrateSystem148.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7aJe hebt \u00a7f" + reward.display + " \u00a7aontvangen!");
    }

    private static List<Reward> choose(String string) {
        ArrayList<Reward> arrayList = new ArrayList<Reward>(ChoiceCrateSystem148.pool(string));
        Collections.shuffle(arrayList, RNG);
        int n = switch (string) {
            case "daily" -> 5;
            case "common" -> 5;
            case "rare" -> 6;
            case "epic" -> 7;
            case "weekly" -> 7;
            case "end" -> 8;
            default -> 5;
        };
        return new ArrayList<Reward>(arrayList.subList(0, Math.min(n, arrayList.size())));
    }

    private static List<Reward> pool(String string) {
        return (List)CustomCratePools.pool(string);
    }

    private static Reward i(String string, String string2, int n) {
        return new Reward(string, string2, n, 0.0, 0L, null);
    }

    private static Reward money(String string, double d) {
        return new Reward(string, "GOLD_INGOT", 1, d, 0L, null);
    }

    private static Reward gems(String string, long l) {
        return new Reward(string, "AMETHYST_SHARD", 1, 0.0, l, null);
    }

    private static Reward end(String string, String string2, String string3) {
        return new Reward(string, string2, 1, 0.0, 0L, string3);
    }

    private static int[] positions(int n) {
        int[] nArray;
        switch (n) {
            case 5: {
                int[] nArray2 = new int[5];
                nArray2[0] = 20;
                nArray2[1] = 21;
                nArray2[2] = 22;
                nArray2[3] = 23;
                nArray = nArray2;
                nArray2[4] = 24;
                break;
            }
            case 6: {
                int[] nArray3 = new int[6];
                nArray3[0] = 19;
                nArray3[1] = 20;
                nArray3[2] = 21;
                nArray3[3] = 23;
                nArray3[4] = 24;
                nArray = nArray3;
                nArray3[5] = 25;
                break;
            }
            case 7: {
                int[] nArray4 = new int[7];
                nArray4[0] = 19;
                nArray4[1] = 20;
                nArray4[2] = 21;
                nArray4[3] = 22;
                nArray4[4] = 23;
                nArray4[5] = 24;
                nArray = nArray4;
                nArray4[6] = 25;
                break;
            }
            case 8: {
                int[] nArray5 = new int[8];
                nArray5[0] = 10;
                nArray5[1] = 12;
                nArray5[2] = 14;
                nArray5[3] = 16;
                nArray5[4] = 28;
                nArray5[5] = 30;
                nArray5[6] = 32;
                nArray = nArray5;
                nArray5[7] = 34;
                break;
            }
            default: {
                int[] nArray6 = new int[5];
                nArray6[0] = 20;
                nArray6[1] = 21;
                nArray6[2] = 22;
                nArray6[3] = 23;
                nArray = nArray6;
                nArray6[4] = 24;
            }
        }
        return nArray;
    }

    private static String crateName(String string) {
        return switch (string) {
            case "daily" -> "Daily Crate";
            case "common" -> "Common Crate";
            case "rare" -> "Rare Crate";
            case "epic" -> "Epic Crate";
            case "weekly" -> "Weekly Crate";
            case "end" -> "End Crate";
            default -> ChoiceCrateSystem148.pretty(string) + " Crate";
        };
    }

    private static String colorFor(String string) {
        return switch (string) {
            case "daily" -> "\u00a7b";
            case "common" -> "\u00a77";
            case "rare" -> "\u00a79";
            case "epic" -> "\u00a7d";
            case "weekly" -> "\u00a76";
            case "end" -> "\u00a75";
            default -> "\u00a7f";
        };
    }

    private static String crateIcon(String string) {
        return switch (string) {
            case "daily" -> "CLOCK";
            case "common" -> "CHEST";
            case "rare" -> "LAPIS_LAZULI";
            case "epic" -> "AMETHYST_SHARD";
            case "weekly" -> "NETHER_STAR";
            case "end" -> "ENDER_EYE";
            default -> "CHEST";
        };
    }

    private static Object crateManager() throws Throwable {
        Class<?> clazz = Class.forName("onzesmp.plugin.extra.ExtraBootstrap", true, plugin.getClass().getClassLoader());
        Field field = ChoiceCrateSystem148.findField(clazz, "crateManager");
        field.setAccessible(true);
        return field.get(null);
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        return ChoiceCrateSystem148.itemAmount(string, 1, string2, list);
    }

    private static Object itemAmount(String string, int n, String string2, List<String> list) throws Throwable {
        return CrateGuiFix152.make(string, n, string2, list);
    }

    private static Object itemStack(String string, int n) throws Throwable {
        Class<?> clazz = ChoiceCrateSystem148.cls("org.bukkit.Material");
        Object obj = Enum.valueOf((Class)clazz, string);
        Class<?> clazz2 = ChoiceCrateSystem148.cls("org.bukkit.inventory.ItemStack");
        try {
            return clazz2.getConstructor(clazz, Integer.TYPE).newInstance(obj, n);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            Object obj2 = clazz2.getConstructor(clazz).newInstance(obj);
            ChoiceCrateSystem148.callCompatible(obj2, "setAmount", n);
            return obj2;
        }
    }

    private static Object itemStackArray(Object object) throws Throwable {
        Class<?> clazz = ChoiceCrateSystem148.cls("org.bukkit.inventory.ItemStack");
        Object object2 = Array.newInstance(clazz, 1);
        Array.set(object2, 0, object);
        return object2;
    }

    private static Object createInventory(int n, String string) throws Throwable {
        Class<?> clazz = ChoiceCrateSystem148.cls("org.bukkit.Bukkit");
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals("createInventory") || method.getParameterCount() != 3 || method.getParameterTypes()[1] != Integer.TYPE || method.getParameterTypes()[2] != String.class) continue;
            return method.invoke(null, null, n, string);
        }
        throw new NoSuchMethodException("Bukkit.createInventory");
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        ChoiceCrateSystem148.callCompatible(object, "setItem", n, object2);
    }

    private static void openInventory(Object object, Object object2) throws Throwable {
        ChoiceCrateSystem148.callCompatible(object, "openInventory", object2);
    }

    private static void close(Object object) {
        try {
            ChoiceCrateSystem148.call0(object, "closeInventory");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void registerEvent(String string, Consumer<Object> consumer) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Class<?> clazz4 = Class.forName(string, true, classLoader);
        Object object2 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> switch (method.getName()) {
            case "equals" -> objectArray != null && objectArray.length > 0 && object == objectArray[0];
            case "hashCode" -> System.identityHashCode(object);
            case "toString" -> "OnzeSMPListener";
            default -> null;
        });
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> switch (method.getName()) {
            case "execute" -> {
                if (objectArray != null && objectArray.length > 1) {
                    consumer.accept(objectArray[1]);
                }
                yield null;
            }
            case "equals" -> objectArray != null && objectArray.length > 0 && object == objectArray[0];
            case "hashCode" -> System.identityHashCode(object);
            case "toString" -> "OnzeSMPExecutor";
            default -> null;
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = ChoiceCrateSystem148.call0(plugin, "getServer");
        Object object5 = ChoiceCrateSystem148.call0(object4, "getPluginManager");
        Object obj = Enum.valueOf((Class)clazz3, "NORMAL");
        Method method2 = null;
        for (Method method3 : object5.getClass().getMethods()) {
            if (!method3.getName().equals("registerEvent") || method3.getParameterCount() != 6) continue;
            method2 = method3;
            break;
        }
        if (method2 == null) {
            throw new NoSuchMethodException("registerEvent");
        }
        method2.invoke(object5, clazz4, object2, obj, object3, plugin, false);
    }

    private static void schedule(Runnable runnable, long l) throws Throwable {
        Object object = ChoiceCrateSystem148.call0(plugin, "getServer");
        Object object2 = ChoiceCrateSystem148.call0(object, "getScheduler");
        for (Method method : object2.getClass().getMethods()) {
            if (!method.getName().equals("runTaskLater") || method.getParameterCount() != 3) continue;
            try {
                method.invoke(object2, plugin, runnable, l);
                return;
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        runnable.run();
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            ChoiceCrateSystem148.callCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void broadcast(String string) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.utils.MessageUtil", true, plugin.getClass().getClassLoader());
            Method method = clazz.getMethod("broadcast", String.class);
            method.invoke(null, string);
        }
        catch (Throwable throwable) {
            ChoiceCrateSystem148.log("Broadcast fout: " + ChoiceCrateSystem148.root(throwable), true);
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = ChoiceCrateSystem148.call0(object, "getLocation");
            ChoiceCrateSystem148.callCompatible(object, "playSound", object2, string, Float.valueOf(f), Float.valueOf(f2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean isPlayer(Object object) {
        if (object == null) {
            return false;
        }
        try {
            return ChoiceCrateSystem148.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(ChoiceCrateSystem148.call0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return String.valueOf(System.identityHashCode(object));
        }
    }

    private static String name(Object object) {
        try {
            return String.valueOf(ChoiceCrateSystem148.call0(object, "getName"));
        }
        catch (Throwable throwable) {
            return "Player";
        }
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Field findField(Class<?> clazz, String string) throws NoSuchFieldException {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                return clazz2.getDeclaredField(string);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static Method findMethod(Class<?> clazz, String string, int n) throws NoSuchMethodException {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            for (Method method : clazz2.getDeclaredMethods()) {
                if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
                return method;
            }
        }
        throw new NoSuchMethodException(string);
    }

    private static Method findCompatibleStatic(Class<?> clazz, String string, Object ... objectArray) throws NoSuchMethodException {
        for (Method method : clazz.getDeclaredMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals(string) || !ChoiceCrateSystem148.compatible(method.getParameterTypes(), objectArray)) continue;
            return method;
        }
        throw new NoSuchMethodException(string);
    }

    private static Object call0(Object object, String string) throws Throwable {
        Method method = ChoiceCrateSystem148.findCompatible(object.getClass(), string, new Object[0]);
        method.setAccessible(true);
        return ChoiceCrateSystem148.unwrapInvoke(method, object, new Object[0]);
    }

    private static Object callExact(Object object, String string, Class<?>[] classArray, Object[] objectArray) throws Throwable {
        Method method = object.getClass().getMethod(string, classArray);
        return ChoiceCrateSystem148.unwrapInvoke(method, object, objectArray);
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        Method method = ChoiceCrateSystem148.findCompatible(object.getClass(), string, objectArray);
        method.setAccessible(true);
        return ChoiceCrateSystem148.unwrapInvoke(method, object, objectArray);
    }

    private static Method findCompatible(Class<?> clazz, String string, Object ... objectArray) throws NoSuchMethodException {
        Method[] methodArray = clazz.getMethods();
        int n = methodArray.length;
        for (int i = 0; i < n; ++i) {
            Method method = methodArray[i];
            if (!method.getName().equals(string) || !ChoiceCrateSystem148.compatible(method.getParameterTypes(), objectArray)) continue;
            return method;
        }
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            for (Method method : clazz2.getDeclaredMethods()) {
                if (!method.getName().equals(string) || !ChoiceCrateSystem148.compatible(method.getParameterTypes(), objectArray)) continue;
                return method;
            }
        }
        throw new NoSuchMethodException(string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            if (objectArray[i] == null) {
                if (!classArray[i].isPrimitive()) continue;
            } else {
                Class<?> clazz = ChoiceCrateSystem148.wrap(classArray[i]);
                if (clazz.isInstance(objectArray[i])) continue;
            }
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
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
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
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

    private static Object unwrapInvoke(Method method, Object object, Object ... objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
    }

    private static String pretty(String string) {
        if (string == null || string.isEmpty()) {
            return "Crate";
        }
        return Character.toUpperCase(string.charAt(0)) + string.substring(1).toLowerCase(Locale.ROOT);
    }

    private static String trim(double d) {
        if (d == (double)((long)d)) {
            return String.format(Locale.US, "%,d", (long)d).replace(',', '.');
        }
        return String.format(Locale.US, "%,.2f", d).replace(',', '.');
    }

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = ChoiceCrateSystem148.call0(plugin, "getLogger");
            ChoiceCrateSystem148.callCompatible(object, bl ? "warning" : "info", "[ChoiceCrates] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        RNG = new Random();
        SESSIONS = new ConcurrentHashMap<String, Session>();
        HANDLED = Collections.synchronizedMap(new WeakHashMap());
        KEEP = new ArrayList<Object>();
    }

    private static final class Session {
        final String type;
        final boolean special;
        volatile Object normalTypeObj;
        final List<Reward> choices;
        final long created;
        int selected = -1;
        final Map<Integer, Integer> slotToReward = new HashMap<Integer, Integer>();

        Session(String string, boolean bl, Object object, List<Reward> list, long l) {
            this.type = string;
            this.special = bl;
            this.normalTypeObj = object;
            this.choices = list;
            this.created = l;
        }
    }

    private static final class Reward {
        final String display;
        final String icon;
        final int amount;
        final double money;
        final long gems;
        final String endId;

        Reward(String string, String string2, int n, double d, long l, String string3) {
            this.display = string;
            this.icon = string2;
            this.amount = n;
            this.money = d;
            this.gems = l;
            this.endId = string3;
        }

        int previewAmount() {
            return this.amount > 0 ? this.amount : 1;
        }
    }
}

