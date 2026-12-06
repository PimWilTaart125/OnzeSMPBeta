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
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.extra.SafeInvoke162;
import onzesmp.plugin.update.Theme196;

public final class FeatureUpgrade134 {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77";
    private static volatile boolean initialized;
    private static Object plugin;
    private static final List<Object> KEEP;
    private static final Map<String, Map<Integer, String>> TPA_SLOTS;
    private static Object oldTpaExecutor;
    private static Object oldTpaTab;
    private static Object oldCreateExecutor;
    private static Object oldCreateTab;
    private static Object oldCrateExecutor;
    private static Object oldCrateTab;

    private FeatureUpgrade134() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            FeatureUpgrade134.wrapTpa();
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("TPA GUI kon niet laden: " + FeatureUpgrade134.err(throwable), true);
        }
        try {
            FeatureUpgrade134.wrapCreateCrate();
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("CrateCreate wrapper kon niet laden: " + FeatureUpgrade134.err(throwable), true);
        }
        try {
            FeatureUpgrade134.wrapCrateDelete();
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("Crate delete kon niet laden: " + FeatureUpgrade134.err(throwable), true);
        }
        try {
            FeatureUpgrade134.hookCrateDeleteCommand();
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("/cratedelete kon niet laden: " + FeatureUpgrade134.err(throwable), true);
        }
        try {
            FeatureUpgrade134.registerInventoryEvents();
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("TPA GUI events konden niet laden: " + FeatureUpgrade134.err(throwable), true);
        }
        try {
            FeatureUpgrade134.schedule(() -> FeatureUpgrade134.tryVault(true), 1L);
            FeatureUpgrade134.schedule(() -> FeatureUpgrade134.tryVault(false), 40L);
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("Vault herstel kon niet gepland worden: " + FeatureUpgrade134.err(throwable), true);
        }
        FeatureUpgrade134.log("GUI, crates, TPA en Vault polish geladen.", false);
    }

    private static void wrapTpa() throws Throwable {
    }

    private static void wrapCreateCrate() throws Throwable {
        Object object2 = FeatureUpgrade134.getCommand("createcrate");
        if (object2 == null) {
            return;
        }
        oldCreateExecutor = FeatureUpgrade134.invoke0(object2, "getExecutor");
        oldCreateTab = FeatureUpgrade134.invoke0(object2, "getTabCompleter");
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return FeatureUpgrade134.objectMethod(object, method, objectArray, "OnzeSMP CrateCreate Proxy");
            }
            if ("onCommand".equals(method.getName())) {
                Object sender = objectArray[0];
                Object block = FeatureUpgrade134.isPlayer(sender) ? FeatureUpgrade134.targetBlock(sender, 7) : null;
                Object object4 = FeatureUpgrade134.delegate(oldCreateExecutor, "onCommand", objectArray, Boolean.TRUE);
                if (block != null) {
                    FeatureUpgrade134.schedule(() -> FeatureUpgrade134.orientBlockToPlayer(block, sender), 1L);
                    FeatureUpgrade134.schedule(() -> FeatureUpgrade134.orientBlockToPlayer(block, sender), 5L);
                }
                return object4;
            }
            if ("onTabComplete".equals(method.getName())) {
                return FeatureUpgrade134.delegate(oldCreateTab, "onTabComplete", objectArray, List.of("common", "rare", "epic", "end"));
            }
            return null;
        });
        KEEP.add(object3);
        FeatureUpgrade134.invoke1ByType(object2, "setExecutor", clazz, object3);
        FeatureUpgrade134.invoke1ByType(object2, "setTabCompleter", clazz2, object3);
    }

    private static void wrapCrateDelete() throws Throwable {
        Object object2 = FeatureUpgrade134.getCommand("crate");
        if (object2 == null) {
            return;
        }
        oldCrateExecutor = FeatureUpgrade134.invoke0(object2, "getExecutor");
        oldCrateTab = FeatureUpgrade134.invoke0(object2, "getTabCompleter");
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return FeatureUpgrade134.objectMethod(object, method, objectArray, "OnzeSMP Crate Delete Proxy");
            }
            if ("onCommand".equals(method.getName())) {
                Object sender = objectArray[0];
                String[] stringArray = (String[])objectArray[3];
                boolean bl = stringArray.length > 0 && (stringArray[0].equalsIgnoreCase("remove") || stringArray[0].equalsIgnoreCase("delete"));
                Object block = bl && FeatureUpgrade134.isPlayer(sender) ? FeatureUpgrade134.targetBlock(sender, 7) : null;
                boolean bl2 = block != null && FeatureUpgrade134.isRegisteredCrate(block);
                Object object4 = FeatureUpgrade134.delegate(oldCrateExecutor, "onCommand", objectArray, Boolean.TRUE);
                if (bl2) {
                    FeatureUpgrade134.schedule(() -> FeatureUpgrade134.cleanupPhysicalCrate(block), 1L);
                }
                return object4;
            }
            if ("onTabComplete".equals(method.getName())) {
                return FeatureUpgrade134.delegate(oldCrateTab, "onTabComplete", objectArray, List.of());
            }
            return null;
        });
        KEEP.add(object3);
        FeatureUpgrade134.invoke1ByType(object2, "setExecutor", clazz, object3);
        FeatureUpgrade134.invoke1ByType(object2, "setTabCompleter", clazz2, object3);
    }

    private static void hookCrateDeleteCommand() throws Throwable {
        Object object2 = FeatureUpgrade134.getCommand("cratedelete");
        if (object2 == null) {
            return;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return FeatureUpgrade134.objectMethod(object, method, objectArray, "OnzeSMP CrateDelete Command");
            }
            if ("onCommand".equals(method.getName())) {
                Object sender = objectArray[0];
                if (!FeatureUpgrade134.isPlayer(sender)) {
                    FeatureUpgrade134.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik dit command in-game.");
                    return Boolean.TRUE;
                }
                if (!FeatureUpgrade134.hasPerm(sender, "onzesmp.crates.admin")) {
                    FeatureUpgrade134.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe hebt geen toegang tot crate-beheer.");
                    return Boolean.TRUE;
                }
                FeatureUpgrade134.invoke1(sender, "performCommand", String.class, "crate remove");
                return Boolean.TRUE;
            }
            return null;
        });
        KEEP.add(object3);
        FeatureUpgrade134.invoke1ByType(object2, "setExecutor", clazz, object3);
    }

    private static void registerInventoryEvents() throws Throwable {
    }

    private static void onInventoryClick(Object object) throws Throwable {
        Object object2 = FeatureUpgrade134.invoke0(object, "getView");
        if (object2 == null) {
            return;
        }
        String string = String.valueOf(FeatureUpgrade134.invoke0(object2, "getTitle"));
        if (string == null || !FeatureUpgrade134.strip(string).startsWith("OnzeSMP \u2022 TPA")) {
            return;
        }
        FeatureUpgrade134.invoke1(object, "setCancelled", Boolean.TYPE, true);
        Object object3 = FeatureUpgrade134.invoke0(object, "getWhoClicked");
        if (!FeatureUpgrade134.isPlayer(object3)) {
            return;
        }
        int n = ((Number)FeatureUpgrade134.invoke0(object, "getRawSlot")).intValue();
        String string2 = FeatureUpgrade134.uuid(object3);
        Map<Integer, String> map = TPA_SLOTS.get(string2);
        if (map == null) {
            return;
        }
        String string3 = map.get(n);
        if (string3 == null) {
            return;
        }
        FeatureUpgrade134.invoke0(object3, "closeInventory");
        FeatureUpgrade134.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77TPA-verzoek naar \u00a7b" + string3 + "\u00a77 wordt verstuurd...");
        FeatureUpgrade134.invoke1(object3, "performCommand", String.class, "tpa " + string3);
    }

    private static void openTpaGui(Object object) throws Throwable {
        Object object2 = FeatureUpgrade134.createInventory(54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fTPA");
        int[] nArray = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 45, 46, 47, 48, 49, 50, 51, 52, 53, 9, 17, 18, 26, 27, 35, 36, 44};
        Object object3 = FeatureUpgrade134.item("LIGHT_BLUE_STAINED_GLASS_PANE", "\u00a7b", List.of());
        for (int n : nArray) {
            FeatureUpgrade134.setItem(object2, n, object3);
        }
        FeatureUpgrade134.setItem(object2, 4, FeatureUpgrade134.item("ENDER_PEARL", "\u00a7b\u00a7lOnzeSMP \u00a7fTPA", List.of("\u00a77Klik op een speler om", "\u00a77een teleportverzoek te sturen.")));
        int[] nArray2 = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n = 0;
        for (Object obj : FeatureUpgrade134.onlinePlayers()) {
            if (FeatureUpgrade134.uuid(obj).equals(FeatureUpgrade134.uuid(object))) continue;
            if (n >= nArray2.length) break;
            String string = FeatureUpgrade134.name(obj);
            Object object4 = FeatureUpgrade134.playerHead(obj, string);
            int n2 = nArray2[n++];
            FeatureUpgrade134.setItem(object2, n2, object4);
            hashMap.put(n2, string);
        }
        if (hashMap.isEmpty()) {
            FeatureUpgrade134.setItem(object2, 22, FeatureUpgrade134.item("BARRIER", "\u00a7cGeen andere spelers online", List.of("\u00a77Er is nu niemand om een TPA", "\u00a77verzoek naartoe te sturen.")));
        }
        TPA_SLOTS.put(FeatureUpgrade134.uuid(object), hashMap);
        FeatureUpgrade134.invoke1ByName(object, "openInventory", object2);
        FeatureUpgrade134.play(object, "ui.button.click", 0.8f, 1.25f);
    }

    private static Object playerHead(Object object, String string) throws Throwable {
        Object object2 = FeatureUpgrade134.item("PLAYER_HEAD", "\u00a7b\u00a7l" + string, List.of("\u00a77Klik om een TPA-verzoek", "\u00a77naar \u00a7f" + string + " \u00a77te sturen.", "", "\u00a7b\u25b6 Klik om te versturen"));
        Object object3 = FeatureUpgrade134.invoke0(object2, "getItemMeta");
        if (object3 != null) {
            for (Method method : object3.getClass().getMethods()) {
                if (!method.getName().equals("setOwningPlayer") || method.getParameterCount() != 1) continue;
                try {
                    method.invoke(object3, object);
                }
                catch (Throwable throwable) {}
                break;
            }
            FeatureUpgrade134.invoke1ByName(object2, "setItemMeta", object3);
        }
        return object2;
    }

    private static void tryVault(boolean bl) {
        block12: {
            try {
                Class<?> clazz;
                ClassLoader classLoader = plugin.getClass().getClassLoader();
                Class<?> clazz2 = Class.forName("net.milkbowl.vault.economy.Economy", true, classLoader);
                Field field = FeatureUpgrade134.findField(plugin.getClass(), "economyManager");
                if (field == null) {
                    return;
                }
                field.setAccessible(true);
                Object object = field.get(plugin);
                if (object == null) {
                    return;
                }
                Object object2 = FeatureUpgrade134.invoke0(plugin, "getServer");
                Object object3 = FeatureUpgrade134.invoke0(object2, "getServicesManager");
                Object object4 = null;
                try {
                    object4 = FeatureUpgrade134.invoke1(object3, "getRegistration", Class.class, clazz2);
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                if (object4 != null && (clazz = (Class<?>)FeatureUpgrade134.invoke0(object4, "getProvider")) != null && clazz.getClass().getName().equals("onzesmp.plugin.hooks.VaultEconomyProvider")) {
                    if (bl) {
                        FeatureUpgrade134.log("Vault economy provider is actief.", false);
                    }
                    return;
                }
                clazz = Class.forName("onzesmp.plugin.hooks.VaultEconomyProvider", true, classLoader);
                Constructor<?> constructor = clazz.getDeclaredConstructors()[0];
                constructor.setAccessible(true);
                Object obj = constructor.newInstance(object);
                Class<?> clazz3 = Class.forName("org.bukkit.plugin.ServicePriority", true, classLoader);
                Object obj2 = Enum.valueOf(clazz3.asSubclass(Enum.class), "Highest");
                Method method = null;
                for (Method method2 : object3.getClass().getMethods()) {
                    if (!method2.getName().equals("register") || method2.getParameterCount() != 4) continue;
                    method = method2;
                    break;
                }
                if (method == null) {
                    throw new NoSuchMethodException("ServicesManager.register");
                }
                method.invoke(object3, clazz2, obj, plugin, obj2);
                FeatureUpgrade134.log("OnzeSMP economy opnieuw als Vault provider geregistreerd.", false);
            }
            catch (ClassNotFoundException classNotFoundException) {
                if (bl) {
                    FeatureUpgrade134.log("Vault is niet ge\u00efnstalleerd; %vault_eco_balance% kan dan niet werken.", true);
                }
            }
            catch (Throwable throwable) {
                if (!bl) break block12;
                FeatureUpgrade134.log("Vault provider herstel mislukt: " + FeatureUpgrade134.err(throwable), true);
            }
        }
    }

    private static void orientBlockToPlayer(Object object, Object object2) {
        try {
            Object object3 = FeatureUpgrade134.invoke0(object, "getBlockData");
            if (object3 == null) {
                return;
            }
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.block.data.Directional", true, classLoader);
            if (!clazz.isInstance(object3)) {
                return;
            }
            Object object4 = FeatureUpgrade134.invoke0(object2, "getFacing");
            if (object4 == null) {
                return;
            }
            Object object5 = FeatureUpgrade134.invoke0(object4, "getOppositeFace");
            Method method = clazz.getMethod("setFacing", Class.forName("org.bukkit.block.BlockFace", true, classLoader));
            method.invoke(object3, object5);
            for (Method method2 : object.getClass().getMethods()) {
                if (!method2.getName().equals("setBlockData") || method2.getParameterCount() < 1) continue;
                if (method2.getParameterCount() == 2) {
                    method2.invoke(object, object3, false);
                } else {
                    method2.invoke(object, object3);
                }
                break;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean isRegisteredCrate(Object object) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ExtraBootstrap", true, plugin.getClass().getClassLoader());
            Field field = clazz.getDeclaredField("crateManager");
            field.setAccessible(true);
            Object object2 = field.get(null);
            if (object2 == null) {
                return false;
            }
            Field field2 = FeatureUpgrade134.findField(object2.getClass(), "crates");
            field2.setAccessible(true);
            Object object3 = field2.get(object2);
            if (!(object3 instanceof Map)) {
                return false;
            }
            Map map = (Map)object3;
            Class<?> clazz2 = Class.forName("onzesmp.plugin.extra.CrateManager$BlockPos", true, plugin.getClass().getClassLoader());
            Method method = clazz2.getDeclaredMethod("of", Class.forName("org.bukkit.block.Block", true, plugin.getClass().getClassLoader()));
            method.setAccessible(true);
            Object object4 = method.invoke(null, object);
            return map.containsKey(object4);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void cleanupPhysicalCrate(Object object) {
        try {
            FeatureUpgrade134.removeHolos(object);
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
            Object obj = Enum.valueOf(clazz.asSubclass(Enum.class), "AIR");
            Method method = object.getClass().getMethod("setType", clazz);
            method.invoke(object, obj);
        }
        catch (Throwable throwable) {
            FeatureUpgrade134.log("Crate block kon niet volledig worden opgeruimd: " + FeatureUpgrade134.err(throwable), true);
        }
    }

    private static void removeHolos(Object object) {
        try {
            Object object2 = FeatureUpgrade134.invoke0(object, "getWorld");
            Object object3 = FeatureUpgrade134.invoke0(object, "getLocation");
            FeatureUpgrade134.invoke3(object3, "add", Double.TYPE, Double.TYPE, Double.TYPE, 0.5, 1.35, 0.5);
            Object object4 = null;
            for (Method object5 : object2.getClass().getMethods()) {
                if (!object5.getName().equals("getNearbyEntities") || object5.getParameterCount() != 4) continue;
                object4 = object5.invoke(object2, object3, 2.0, 2.0, 2.0);
                break;
            }
            if (object4 instanceof Iterable) {
                Iterable iterable = (Iterable)object4;
                Iterator iterator = iterable.iterator();
                while (iterator.hasNext()) {
                    Set set;
                    Object t = iterator.next();
                    Object object5 = FeatureUpgrade134.invoke0(t, "getScoreboardTags");
                    if (!(object5 instanceof Set) || !(set = (Set)object5).contains("onzesmp_crate_holo")) continue;
                    try {
                        FeatureUpgrade134.invoke0(t, "remove");
                    }
                    catch (Throwable throwable) {}
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object createInventory(int n, String string) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals("createInventory") || method.getParameterCount() != 3 || method.getParameterTypes()[1] != Integer.TYPE || method.getParameterTypes()[2] != String.class) continue;
            return method.invoke(null, null, n, string);
        }
        throw new NoSuchMethodException("Bukkit.createInventory");
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Object obj = Enum.valueOf(clazz.asSubclass(Enum.class), string);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        Object obj2 = clazz2.getConstructor(clazz).newInstance(obj);
        Object object = FeatureUpgrade134.invoke0(obj2, "getItemMeta");
        if (object != null) {
            Class<?> clazz3 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, classLoader);
            clazz3.getMethod("setDisplayName", String.class).invoke(object, string2);
            try {
                clazz3.getMethod("setLore", List.class).invoke(object, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            FeatureUpgrade134.invoke1ByName(obj2, "setItemMeta", object);
        }
        return obj2;
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals("setItem") || method.getParameterCount() != 2) continue;
            method.invoke(object, n, object2);
            return;
        }
    }

    private static Collection<?> onlinePlayers() {
        try {
            Collection collection;
            Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
            Object object = clazz.getMethod("getOnlinePlayers", new Class[0]).invoke(null, new Object[0]);
            if (object instanceof Collection) {
                Collection collection2 = (Collection)object;
                collection = collection2;
            } else {
                collection = List.of();
            }
            return collection;
        }
        catch (Throwable throwable) {
            return List.of();
        }
    }

    private static Object targetBlock(Object object, int n) {
        try {
            return FeatureUpgrade134.invoke1(object, "getTargetBlockExact", Integer.TYPE, n);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static boolean isPlayer(Object object) {
        return object != null && FeatureUpgrade134.implementsName(object.getClass(), "org.bukkit.entity.Player");
    }

    private static boolean implementsName(Class<?> clazz, String string) {
        if (clazz == null) {
            return false;
        }
        for (Class<?> clazz2 : clazz.getInterfaces()) {
            if (!clazz2.getName().equals(string) && !FeatureUpgrade134.implementsName(clazz2, string)) continue;
            return true;
        }
        return FeatureUpgrade134.implementsName(clazz.getSuperclass(), string);
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return (Boolean)FeatureUpgrade134.invoke1(object, "hasPermission", String.class, string);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(FeatureUpgrade134.invoke0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String name(Object object) {
        try {
            return String.valueOf(FeatureUpgrade134.invoke0(object, "getName"));
        }
        catch (Throwable throwable) {
            return "Speler";
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = FeatureUpgrade134.invoke0(object, "getLocation");
            for (Method method : object.getClass().getMethods()) {
                if (!method.getName().equals("playSound") || method.getParameterCount() != 4 || method.getParameterTypes()[1] != String.class) continue;
                method.invoke(object, object2, string, Float.valueOf(f), Float.valueOf(f2));
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            FeatureUpgrade134.invoke1(object, "sendMessage", String.class, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void schedule(Runnable runnable, long l) throws Throwable {
        Object object = FeatureUpgrade134.invoke0(plugin, "getServer");
        Object object2 = FeatureUpgrade134.invoke0(object, "getScheduler");
        for (Method method : object2.getClass().getMethods()) {
            if (!method.getName().equals("runTaskLater") || method.getParameterCount() != 3) continue;
            method.invoke(object2, plugin, runnable, l);
            return;
        }
    }

    private static Object getCommand(String string) throws Exception {
        return plugin.getClass().getMethod("getCommand", String.class).invoke(plugin, string);
    }

    private static Object delegate(Object object, String string, Object[] objectArray, Object object2) throws Throwable {
        if (object == null) {
            return object2;
        }
        Method method = FeatureUpgrade134.findCompatible(object.getClass(), string, objectArray);
        if (method == null) {
            return object2;
        }
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Method findCompatible(Class<?> clazz, String string, Object[] objectArray) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) continue;
            return method;
        }
        return null;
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

    private static Object invoke0(Object object, String string) throws Throwable {
        return SafeInvoke162.call0(object, string);
    }

    private static Object invoke1(Object object, String string, Class<?> clazz, Object object2) throws Throwable {
        Method method = object.getClass().getMethod(string, clazz);
        return method.invoke(object, object2);
    }

    private static Object invoke3(Object object, String string, Class<?> clazz, Class<?> clazz2, Class<?> clazz3, Object object2, Object object3, Object object4) throws Throwable {
        Method method = object.getClass().getMethod(string, clazz, clazz2, clazz3);
        return method.invoke(object, object2, object3, object4);
    }

    private static void invoke1ByType(Object object, String string, Class<?> clazz, Object object2) throws Exception {
        object.getClass().getMethod(string, clazz).invoke(object, object2);
    }

    private static Object invoke1ByName(Object object, String string, Object object2) throws Throwable {
        return SafeInvoke162.invoke(object, string, object2);
    }

    private static Method findByName(Class<?> clazz, String string, int n) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            return method;
        }
        return null;
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray, String string) {
        return switch (method.getName()) {
            case "toString" -> string;
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null ? null : objectArray[0]);
            default -> null;
        };
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
    }

    private static String err(Throwable throwable) {
        InvocationTargetException invocationTargetException;
        Throwable throwable2 = throwable instanceof InvocationTargetException && (invocationTargetException = (InvocationTargetException)throwable).getCause() != null ? invocationTargetException.getCause() : throwable;
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = FeatureUpgrade134.invoke0(plugin, "getLogger");
            Method method = object.getClass().getMethod(bl ? "warning" : "info", String.class);
            method.invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static /* synthetic */ Object lambda$registerInventoryEvents$10(Object object, Method method, Object[] objectArray) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return FeatureUpgrade134.objectMethod(object, method, objectArray, "OnzeSMP GUI Executor");
        }
        if ("execute".equals(method.getName()) && objectArray != null && objectArray.length >= 2) {
            FeatureUpgrade134.onInventoryClick(objectArray[1]);
        }
        return null;
    }

    private static /* synthetic */ Object lambda$registerInventoryEvents$9(Object object, Method method, Object[] objectArray) throws Throwable {
        return FeatureUpgrade134.objectMethod(object, method, objectArray, "OnzeSMP GUI Listener");
    }

    private static /* synthetic */ Object lambda$wrapTpa$2(Object object, Method method, Object[] objectArray) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return FeatureUpgrade134.objectMethod(object, method, objectArray, "OnzeSMP TPA GUI Proxy");
        }
        if ("onCommand".equals(method.getName())) {
            Object object2 = objectArray[0];
            String[] stringArray = (String[])objectArray[3];
            if (FeatureUpgrade134.isPlayer(object2) && (stringArray.length == 0 || stringArray.length == 1 && stringArray[0].equalsIgnoreCase("gui"))) {
                FeatureUpgrade134.openTpaGui(object2);
                return Boolean.TRUE;
            }
            return FeatureUpgrade134.delegate(oldTpaExecutor, "onCommand", objectArray, Boolean.TRUE);
        }
        if ("onTabComplete".equals(method.getName())) {
            Object object3;
            Object object4;
            Object object5;
            String[] stringArray = (String[])objectArray[3];
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
            if (stringArray.length <= 1) {
                linkedHashSet.add("gui");
            }
            if ((object5 = FeatureUpgrade134.delegate(oldTpaTab, "onTabComplete", objectArray, null)) instanceof Collection) {
                object4 = (Collection)object5;
                for (Object object6 : (Collection)object4) {
                    if (object6 == null) continue;
                    linkedHashSet.add(String.valueOf(object6));
                }
            }
            object4 = stringArray.length == 0 ? "" : stringArray[stringArray.length - 1].toLowerCase(Locale.ROOT);
            object3 = new ArrayList();
            for (String string : linkedHashSet) {
                if (!string.toLowerCase(Locale.ROOT).startsWith((String)object4)) continue;
                ((ArrayList)object3).add(string);
            }
            return object3;
        }
        return null;
    }

    static {
        KEEP = new ArrayList<Object>();
        TPA_SLOTS = new ConcurrentHashMap<String, Map<Integer, String>>();
    }

    private static Object unwrap(Method method, Object object, Object[] objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }
}

