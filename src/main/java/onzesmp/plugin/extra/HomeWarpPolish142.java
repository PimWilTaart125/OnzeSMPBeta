/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.update.Theme196;

public final class HomeWarpPolish142 {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77";
    private static final String HOME_TITLE = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fHome Hub";
    private static final String WARP_TITLE = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fWarp Hub";
    private static final int[] CONTENT = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
    private static final Map<String, Object> OLD_EXEC = new HashMap<String, Object>();
    private static final Map<String, Object> OLD_TAB = new HashMap<String, Object>();
    private static final Map<String, View> VIEWS = new ConcurrentHashMap<String, View>();
    private static final List<Object> KEEP = new ArrayList<Object>();
    private static Object plugin;
    private static Object homeManager;
    private static Object warpManager;
    private static Object claimManager;
    private static volatile boolean initialized;

    private HomeWarpPolish142() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            claimManager = HomeWarpPolish142.readField(plugin, "claimManager");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        for (String string : List.of("home", "homes", "claimManager", "delhome", "warp", "warps", "setwarp", "delwarp")) {
            try {
                HomeWarpPolish142.hook(string);
            }
            catch (Throwable throwable) {
                HomeWarpPolish142.log("Home/Warp command hook fout voor /" + string + ": " + HomeWarpPolish142.err(throwable), true);
            }
        }
        try {
            HomeWarpPolish142.resolveManagers();
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Home/Warp managers nog niet gevonden: " + HomeWarpPolish142.err(throwable), true);
        }
        try {
            HomeWarpPolish142.registerEvents();
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Home/Warp GUI events konden niet laden: " + HomeWarpPolish142.err(throwable), true);
        }
        HomeWarpPolish142.log("Nieuwe OnzeSMP Home/Warp GUI actief + claim-eigenaar controle op /sethome en /setwarp.", false);
    }

    private static void hook(String string) throws Throwable {
        Object object2 = HomeWarpPolish142.getCommand(string);
        if (object2 == null) {
            return;
        }
        Object object3 = HomeWarpPolish142.invoke0(object2, "getExecutor");
        Object object4 = null;
        try {
            object4 = HomeWarpPolish142.invoke0(object2, "getTabCompleter");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        OLD_EXEC.put(string, object3);
        OLD_TAB.put(string, object4);
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object5 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return HomeWarpPolish142.objectMethod(object, method, objectArray, "OnzeSMP HomeWarp 1.13.12");
            }
            if (method.getName().equals("onCommand")) {
                return HomeWarpPolish142.handle(string, objectArray[0], objectArray[1], String.valueOf(objectArray[2]), (String[])objectArray[3]);
            }
            return false;
        });
        Object object6 = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return HomeWarpPolish142.objectMethod(object, method, objectArray, "OnzeSMP HomeWarp Tab 1.13.12");
            }
            if (method.getName().equals("onTabComplete")) {
                return HomeWarpPolish142.delegateTab(string, objectArray[0], objectArray[1], String.valueOf(objectArray[2]), (String[])objectArray[3]);
            }
            return List.of();
        });
        KEEP.add(object5);
        KEEP.add(object6);
        HomeWarpPolish142.invoke1ByType(object2, "setExecutor", clazz, object5);
        HomeWarpPolish142.invoke1ByType(object2, "setTabCompleter", clazz2, object6);
    }

    private static Object handle(String string, Object object, Object object2, String string2, String[] stringArray) throws Throwable {
        boolean bl = HomeWarpPolish142.isPlayer(object);
        if ((string.equals("sethome") || string.equals("setwarp")) && bl && !HomeWarpPolish142.ownsCurrentClaim(object)) {
            return true;
        }
        if (bl && stringArray.length == 0) {
            if (string.equals("home") || string.equals("homes")) {
                HomeWarpPolish142.openHomes(object, 0);
                return true;
            }
            if (string.equals("warp") || string.equals("warps")) {
                HomeWarpPolish142.openWarps(object, 0);
                return true;
            }
        }
        return HomeWarpPolish142.delegate(string, object, object2, string2, stringArray);
    }

    private static boolean ownsCurrentClaim(Object object) {
        try {
            if (claimManager == null) {
                claimManager = HomeWarpPolish142.readField(plugin, "claimManager");
            }
            if (claimManager == null) {
                HomeWarpPolish142.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cClaims zijn nog niet geladen. Probeer het zo opnieuw.");
                return false;
            }
            Object object2 = HomeWarpPolish142.invoke0(object, "getLocation");
            boolean bl = Boolean.TRUE.equals(HomeWarpPolish142.invokeOneCompatible(claimManager, "exists", object2));
            if (!bl) {
                HomeWarpPolish142.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe moet deze plek eerst zelf claimen voordat je hier een home of warp maakt. \u00a77Gebruik \u00a7f/claim\u00a77.");
                HomeWarpPolish142.play(object, "entity.villager.no", 0.8f, 0.9f);
                return false;
            }
            boolean bl2 = Boolean.TRUE.equals(HomeWarpPolish142.invokeTwoCompatible(claimManager, "isOwner", object, object2));
            if (!bl2) {
                HomeWarpPolish142.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDeze claim is niet van jou. \u00a77Homes en warps mogen alleen in je eigen claim worden gemaakt.");
                HomeWarpPolish142.play(object, "entity.villager.no", 0.8f, 0.9f);
                return false;
            }
            return true;
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Claim check fout: " + HomeWarpPolish142.err(throwable), true);
            HomeWarpPolish142.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cClaimcontrole kon niet worden uitgevoerd. Home/warp is niet aangemaakt.");
            return false;
        }
    }

    private static void resolveManagers() throws Throwable {
        for (Object object : OLD_EXEC.values()) {
            if (object == null || !object.getClass().getName().equals("onzesmp.plugin.extra.HomeWarpGuiManager")) continue;
            try {
                Method method = object.getClass().getDeclaredMethod("resolveManagers", new Class[0]);
                method.setAccessible(true);
                method.invoke(object, new Object[0]);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                if (homeManager == null) {
                    homeManager = HomeWarpPolish142.readField(object, "homeManager");
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                if (warpManager != null) continue;
                warpManager = HomeWarpPolish142.readField(object, "warpManager");
            }
            catch (Throwable throwable) {}
        }
        if (homeManager == null || warpManager == null) {
            throw new IllegalStateException("HomeManager/WarpManager niet gevonden");
        }
    }

    private static List<String> homes(Object object) {
        try {
            Object object2;
            if (homeManager == null) {
                HomeWarpPolish142.resolveManagers();
            }
            if ((object2 = HomeWarpPolish142.invokeOneCompatible(homeManager, "getHomes", object)) instanceof List) {
                List list = (List)object2;
                ArrayList<String> arrayList = new ArrayList<String>();
                for (Object e : list) {
                    arrayList.add(String.valueOf(e));
                }
                arrayList.sort(String.CASE_INSENSITIVE_ORDER);
                return arrayList;
            }
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Homes ophalen fout: " + HomeWarpPolish142.err(throwable), true);
        }
        return List.of();
    }

    private static int homeLimit(Object object) {
        try {
            if (homeManager == null) {
                HomeWarpPolish142.resolveManagers();
            }
            return ((Number)HomeWarpPolish142.invokeOneCompatible(homeManager, "getLimit", object)).intValue();
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static List<String> warps() {
        try {
            Object object;
            if (warpManager == null) {
                HomeWarpPolish142.resolveManagers();
            }
            if ((object = HomeWarpPolish142.invoke0(warpManager, "getWarps")) instanceof List) {
                List list = (List)object;
                ArrayList<String> arrayList = new ArrayList<String>();
                for (Object e : list) {
                    arrayList.add(String.valueOf(e));
                }
                arrayList.sort(String.CASE_INSENSITIVE_ORDER);
                return arrayList;
            }
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Warps ophalen fout: " + HomeWarpPolish142.err(throwable), true);
        }
        return List.of();
    }

    private static void openHomes(Object object, int n) throws Throwable {
        List<String> list = HomeWarpPolish142.homes(object);
        int n2 = HomeWarpPolish142.maxPage(list.size());
        n = Math.max(0, Math.min(n, n2));
        Object object2 = HomeWarpPolish142.createInventory(54, HOME_TITLE, "home");
        HomeWarpPolish142.fillFrame(object2);
        View view = new View("home", n);
        HomeWarpPolish142.setItem(object2, 4, HomeWarpPolish142.item("RESPAWN_ANCHOR", "\u00a7b\u00a7lOnzeSMP \u00a7fHomes", List.of("\u00a77Jouw veilige teleportpunten.", "", "\u00a7fHomes: \u00a7b" + list.size() + "\u00a78/\u00a7b" + HomeWarpPolish142.homeLimit(object), "\u00a7fPagina: \u00a7b" + (n + 1) + "\u00a78/\u00a7b" + (n2 + 1))));
        int n3 = n * CONTENT.length;
        for (int i = 0; i < CONTENT.length && n3 + i < list.size(); ++i) {
            String string = list.get(n3 + i);
            int n4 = CONTENT[i];
            String string2 = HomeWarpPolish142.homeIcon(string);
            HomeWarpPolish142.setItem(object2, n4, HomeWarpPolish142.item(string2, "\u00a7b\u00a7l\u2302 \u00a7f" + HomeWarpPolish142.pretty(string), List.of("\u00a78Persoonlijke home", "", "\u00a7b\u25b6 Klik om te teleporteren", "", "\u00a78Naam: \u00a77" + string)));
            view.slots.put(n4, string);
        }
        if (list.isEmpty()) {
            HomeWarpPolish142.setItem(object2, 22, HomeWarpPolish142.item("LIGHT_BLUE_BED", "\u00a7b\u00a7lNog geen homes", List.of("\u00a77Maak je eerste home met:", "\u00a7f/sethome <naam>", "", "\u00a7e\u26a0 De locatie moet door jou geclaimed zijn.")));
        }
        if (n > 0) {
            HomeWarpPolish142.setItem(object2, 45, HomeWarpPolish142.item("ARROW", "\u00a7b\u00a7l\u2190 Vorige", List.of("\u00a77Ga naar pagina \u00a7f" + n)));
        }
        HomeWarpPolish142.setItem(object2, 47, HomeWarpPolish142.item("LIME_DYE", "\u00a7a\u00a7lNieuwe Home", List.of("\u00a77Ga naar de gewenste plek en gebruik:", "\u00a7f/sethome <naam>", "", "\u00a7e\u26a0 Alleen in je eigen claim.")));
        HomeWarpPolish142.setItem(object2, 49, HomeWarpPolish142.item("OAK_DOOR", "\u00a7c\u00a7lSluiten", List.of("\u00a77Sluit het Home-menu.")));
        HomeWarpPolish142.setItem(object2, 51, HomeWarpPolish142.item("BOOK", "\u00a7b\u00a7lHome Info", List.of("\u00a77Left click op een home om te teleporteren.", "\u00a77Verwijderen: \u00a7f/delhome <naam>", "", "\u00a7bOnzeSMP \u00a77houdt homes en warps apart.")));
        if (n < n2) {
            HomeWarpPolish142.setItem(object2, 53, HomeWarpPolish142.item("ARROW", "\u00a7b\u00a7lVolgende \u2192", List.of("\u00a77Ga naar pagina \u00a7f" + (n + 2))));
        }
        VIEWS.put(HomeWarpPolish142.uuid(object), view);
        HomeWarpPolish142.openInventory(object, object2);
        HomeWarpPolish142.play(object, "block.ender_chest.open", 0.65f, 1.25f);
    }

    private static void openWarps(Object object, int n) throws Throwable {
        List<String> list = HomeWarpPolish142.warps();
        int n2 = HomeWarpPolish142.maxPage(list.size());
        n = Math.max(0, Math.min(n, n2));
        Object object2 = HomeWarpPolish142.createInventory(54, WARP_TITLE, "warp");
        HomeWarpPolish142.fillFrame(object2);
        View view = new View("warp", n);
        HomeWarpPolish142.setItem(object2, 4, HomeWarpPolish142.item("COMPASS", "\u00a7b\u00a7lOnzeSMP \u00a7fWarps", List.of("\u00a77Serverlocaties en handige bestemmingen.", "", "\u00a7fWarps: \u00a7b" + list.size(), "\u00a7fPagina: \u00a7b" + (n + 1) + "\u00a78/\u00a7b" + (n2 + 1))));
        int n3 = n * CONTENT.length;
        for (int i = 0; i < CONTENT.length && n3 + i < list.size(); ++i) {
            String string = list.get(n3 + i);
            int n4 = CONTENT[i];
            HomeWarpPolish142.setItem(object2, n4, HomeWarpPolish142.item(HomeWarpPolish142.warpIcon(string), "\u00a7b\u00a7l\u2726 \u00a7f" + HomeWarpPolish142.pretty(string), List.of("\u00a78OnzeSMP Server Warp", "", "\u00a7b\u25b6 Klik om te teleporteren", "", "\u00a78Warp: \u00a77" + string)));
            view.slots.put(n4, string);
        }
        if (list.isEmpty()) {
            HomeWarpPolish142.setItem(object2, 22, HomeWarpPolish142.item("COMPASS", "\u00a7b\u00a7lNog geen warps", List.of("\u00a77Er zijn nog geen server warps ingesteld.")));
        }
        if (n > 0) {
            HomeWarpPolish142.setItem(object2, 45, HomeWarpPolish142.item("ARROW", "\u00a7b\u00a7l\u2190 Vorige", List.of("\u00a77Ga naar pagina \u00a7f" + n)));
        }
        if (HomeWarpPolish142.hasPerm(object, "onzesmp.warp.admin")) {
            HomeWarpPolish142.setItem(object2, 47, HomeWarpPolish142.item("LIME_DYE", "\u00a7a\u00a7lNieuwe Warp", List.of("\u00a77Ga naar de gewenste plek en gebruik:", "\u00a7f/setwarp <naam>", "", "\u00a7e\u26a0 Alleen in je eigen claim.")));
        } else {
            HomeWarpPolish142.setItem(object2, 47, HomeWarpPolish142.item("ENDER_EYE", "\u00a7b\u00a7lWarp Netwerk", List.of("\u00a77Klik op een warp om direct te reizen.")));
        }
        HomeWarpPolish142.setItem(object2, 49, HomeWarpPolish142.item("OAK_DOOR", "\u00a7c\u00a7lSluiten", List.of("\u00a77Sluit het Warp-menu.")));
        HomeWarpPolish142.setItem(object2, 51, HomeWarpPolish142.item("MAP", "\u00a7b\u00a7lWarp Info", List.of("\u00a77Warps zijn serverlocaties.", "\u00a77Homes blijven priv\u00e9 en worden \u00a7cnooit \u00a77warps.", "", "\u00a7bOnzeSMP \u00a77\u2022 Survival")));
        if (n < n2) {
            HomeWarpPolish142.setItem(object2, 53, HomeWarpPolish142.item("ARROW", "\u00a7b\u00a7lVolgende \u2192", List.of("\u00a77Ga naar pagina \u00a7f" + (n + 2))));
        }
        VIEWS.put(HomeWarpPolish142.uuid(object), view);
        HomeWarpPolish142.openInventory(object, object2);
        HomeWarpPolish142.play(object, "block.ender_chest.open", 0.65f, 1.25f);
    }

    public static void onClickDirect(Object object, int n, String string) {
        try {
            String string2;
            if (!HomeWarpPolish142.isPlayer(object)) {
                return;
            }
            View view = VIEWS.get(HomeWarpPolish142.uuid(object));
            if (view == null) {
                return;
            }
            if (n == 49) {
                HomeWarpPolish142.invoke0(object, "closeInventory");
                return;
            }
            if (n == 45 && view.page > 0) {
                int n2 = view.page - 1;
                HomeWarpPolish142.nextTick(() -> {
                    try {
                        if (view.type.equals("home")) {
                            HomeWarpPolish142.openHomes(object, n2);
                        } else {
                            HomeWarpPolish142.openWarps(object, n2);
                        }
                    }
                    catch (Throwable throwable) {
                        HomeWarpPolish142.log("GUI vorige pagina fout: " + HomeWarpPolish142.err(throwable), true);
                    }
                });
                return;
            }
            int n3 = view.type.equals("home") ? HomeWarpPolish142.homes(object).size() : HomeWarpPolish142.warps().size();
            int n4 = HomeWarpPolish142.maxPage(n3);
            if (n == 53 && view.page < n4) {
                int n5 = view.page + 1;
                HomeWarpPolish142.nextTick(() -> {
                    try {
                        if (view.type.equals("home")) {
                            HomeWarpPolish142.openHomes(object, n5);
                        } else {
                            HomeWarpPolish142.openWarps(object, n5);
                        }
                    }
                    catch (Throwable throwable) {
                        HomeWarpPolish142.log("GUI volgende pagina fout: " + HomeWarpPolish142.err(throwable), true);
                    }
                });
                return;
            }
            String string3 = view.slots.get(n);
            if (string3 == null) {
                return;
            }
            String string4 = string2 = string == null ? "" : string.toUpperCase(Locale.ROOT);
            if (string2.contains("MIDDLE") || string2.contains("DROP") || string2.contains("NUMBER") || string2.contains("DOUBLE") || string2.contains("CREATIVE") || string2.contains("SWAP")) {
                return;
            }
            HomeWarpPolish142.invoke0(object, "closeInventory");
            HomeWarpPolish142.play(object, "entity.enderman.teleport", 0.65f, 1.3f);
            String string5 = (view.type.equals("home") ? "home " : "warp ") + string3;
            HomeWarpPolish142.nextTick(() -> {
                try {
                    HomeWarpPolish142.invokeOneCompatible(object, "performCommand", string5);
                }
                catch (Throwable throwable) {
                    HomeWarpPolish142.log("Teleport command fout: " + HomeWarpPolish142.err(throwable), true);
                }
            });
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Home/Warp GUI click fout: " + HomeWarpPolish142.err(throwable), true);
        }
    }

    private static int maxPage(int n) {
        return Math.max(0, (n - 1) / CONTENT.length);
    }

    private static String homeIcon(String string) {
        String[] stringArray = new String[]{"LIGHT_BLUE_BED", "LODESTONE", "ENDER_PEARL", "CHEST", "CRAFTING_TABLE", "LANTERN"};
        return stringArray[Math.floorMod(string.toLowerCase(Locale.ROOT).hashCode(), stringArray.length)];
    }

    private static String warpIcon(String string) {
        String[] stringArray = new String[]{"COMPASS", "ENDER_EYE", "ENDER_PEARL", "RECOVERY_COMPASS", "MAP", "BEACON"};
        return stringArray[Math.floorMod(string.toLowerCase(Locale.ROOT).hashCode(), stringArray.length)];
    }

    private static void fillFrame(Object object) throws Throwable {
        int[] nArray = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53};
        String[] stringArray = new String[]{"CYAN_STAINED_GLASS_PANE", "LIGHT_BLUE_STAINED_GLASS_PANE", "BLUE_STAINED_GLASS_PANE"};
        for (int n : nArray) {
            Object object2 = HomeWarpPolish142.item(stringArray[Math.floorMod(n, 3)], "\u00a7b", List.of());
            if (object2 == null) continue;
            HomeWarpPolish142.setItem(object, n, object2);
        }
    }

    private static Object createInventory(int n, String string, String string2) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.InventoryHolder", true, classLoader);
        Object obj = Class.forName("onzesmp.plugin.extra.HomeWarpHolder142", true, classLoader).getDeclaredConstructor(String.class).newInstance(string2);
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals("createInventory") || method.getParameterCount() != 3 || method.getParameterTypes()[1] != Integer.TYPE || method.getParameterTypes()[2] != String.class || !method.getParameterTypes()[0].isAssignableFrom(obj.getClass())) continue;
            Object object = method.invoke(null, obj, n, string);
            HomeWarpPolish142.invokeOneCompatible(obj, "bind", object);
            return object;
        }
        throw new NoSuchMethodException("createInventory");
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        Object obj;
        Object object = HomeWarpPolish142.material(string);
        if (object == null) {
            return null;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        try {
            obj = clazz2.getConstructor(clazz, Integer.TYPE).newInstance(object, 1);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            obj = clazz2.getConstructor(clazz).newInstance(object);
        }
        Object object2 = HomeWarpPolish142.invoke0(obj, "getItemMeta");
        if (object2 != null) {
            Class<?> clazz3 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, classLoader);
            clazz3.getMethod("setDisplayName", String.class).invoke(object2, string2);
            try {
                clazz3.getMethod("setLore", List.class).invoke(object2, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            HomeWarpPolish142.invokeOneCompatible(obj, "setItemMeta", object2);
        }
        return obj;
    }

    private static Object material(String string) {
        try {
            Class<?> clazz = Class.forName("org.bukkit.Material", true, plugin.getClass().getClassLoader());
            return Enum.valueOf((Class)clazz, string);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        if (object2 == null) {
            return;
        }
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals("setItem") || method.getParameterCount() != 2 || !HomeWarpPolish142.compatible(method.getParameterTypes()[0], n) || !HomeWarpPolish142.compatible(method.getParameterTypes()[1], object2)) continue;
            method.invoke(object, n, object2);
            return;
        }
    }

    private static void openInventory(Object object, Object object2) throws Throwable {
        HomeWarpPolish142.invokeOneCompatible(object, "openInventory", object2);
    }

    private static void registerEvents() throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
        Object obj = Class.forName("onzesmp.plugin.extra.HomeWarpListener142", true, classLoader).getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
        KEEP.add(obj);
        Object object = HomeWarpPolish142.invoke0(HomeWarpPolish142.invoke0(plugin, "getServer"), "getPluginManager");
        Class<?> clazz3 = Class.forName("org.bukkit.plugin.PluginManager", true, classLoader);
        clazz3.getMethod("registerEvents", clazz, clazz2).invoke(object, obj, plugin);
    }

    private static void nextTick(Runnable runnable) {
        try {
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Object object = HomeWarpPolish142.invoke0(HomeWarpPolish142.invoke0(plugin, "getServer"), "getScheduler");
            Class<?> clazz = Class.forName("org.bukkit.scheduler.BukkitScheduler", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
            clazz.getMethod("runTask", clazz2, Runnable.class).invoke(object, plugin, runnable);
        }
        catch (Throwable throwable) {
            HomeWarpPolish142.log("Scheduler fout: " + HomeWarpPolish142.err(throwable), true);
        }
    }

    private static Object delegate(String string, Object object, Object object2, String string2, String[] stringArray) throws Throwable {
        Object object3 = OLD_EXEC.get(string);
        if (object3 == null) {
            return false;
        }
        for (Method method : object3.getClass().getMethods()) {
            if (!method.getName().equals("onCommand") || method.getParameterCount() != 4) continue;
            return HomeWarpPolish142.unwrap(method, object3, new Object[]{object, object2, string2, stringArray});
        }
        return false;
    }

    private static Object delegateTab(String string, Object object, Object object2, String string2, String[] stringArray) {
        try {
            Object object3 = OLD_TAB.get(string);
            if (object3 == null) {
                return List.of();
            }
            for (Method method : object3.getClass().getMethods()) {
                if (!method.getName().equals("onTabComplete") || method.getParameterCount() != 4) continue;
                Object object4 = HomeWarpPolish142.unwrap(method, object3, new Object[]{object, object2, string2, stringArray});
                return object4 == null ? List.of() : object4;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return List.of();
    }

    private static Object getCommand(String string) throws Throwable {
        return plugin.getClass().getMethod("getCommand", String.class).invoke(plugin, string);
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return Boolean.TRUE.equals(HomeWarpPolish142.invokeOneCompatible(object, "hasPermission", string));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean isPlayer(Object object) {
        return object != null && HomeWarpPolish142.implementsName(object.getClass(), "org.bukkit.entity.Player");
    }

    private static boolean implementsName(Class<?> clazz, String string) {
        if (clazz == null) {
            return false;
        }
        for (Class<?> clazz2 : clazz.getInterfaces()) {
            if (!clazz2.getName().equals(string) && !HomeWarpPolish142.implementsName(clazz2, string)) continue;
            return true;
        }
        return HomeWarpPolish142.implementsName(clazz.getSuperclass(), string);
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(HomeWarpPolish142.invoke0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String pretty(String string) {
        String string2 = string.replace('_', ' ').replace('-', ' ');
        StringBuilder stringBuilder = new StringBuilder();
        for (String string3 : string2.split(" +")) {
            if (string3.isEmpty()) continue;
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string3.charAt(0))).append(string3.substring(1));
        }
        return stringBuilder.toString();
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            HomeWarpPolish142.invokeOneCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = HomeWarpPolish142.invoke0(object, "getLocation");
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

    private static Object readField(Object object, String string) throws Throwable {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static Object invoke0(Object object, String string) throws Throwable {
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 0) continue;
            return HomeWarpPolish142.unwrap(method, object, new Object[0]);
        }
        throw new NoSuchMethodException(string);
    }

    private static Object invokeOneCompatible(Object object, String string, Object object2) throws Throwable {
        Throwable throwable = null;
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 1 || !HomeWarpPolish142.compatible(method.getParameterTypes()[0], object2)) continue;
            try {
                return HomeWarpPolish142.unwrap(method, object, new Object[]{object2});
            }
            catch (Throwable throwable2) {
                throwable = throwable2;
            }
        }
        if (throwable != null) {
            throw throwable;
        }
        throw new NoSuchMethodException(string);
    }

    private static Object invokeTwoCompatible(Object object, String string, Object object2, Object object3) throws Throwable {
        Throwable throwable = null;
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 2 || !HomeWarpPolish142.compatible(method.getParameterTypes()[0], object2) || !HomeWarpPolish142.compatible(method.getParameterTypes()[1], object3)) continue;
            try {
                return HomeWarpPolish142.unwrap(method, object, new Object[]{object2, object3});
            }
            catch (Throwable throwable2) {
                throwable = throwable2;
            }
        }
        if (throwable != null) {
            throw throwable;
        }
        throw new NoSuchMethodException(string);
    }

    private static boolean compatible(Class<?> clazz, Object object) {
        if (object == null) {
            return !clazz.isPrimitive();
        }
        Class<?> clazz2 = clazz.isPrimitive() ? HomeWarpPolish142.boxed(clazz) : clazz;
        return clazz2.isInstance(object);
    }

    private static Class<?> boxed(Class<?> clazz) {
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

    private static Object unwrap(Method method, Object object, Object[] objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static void invoke1ByType(Object object, String string, Class<?> clazz, Object object2) throws Throwable {
        object.getClass().getMethod(string, clazz).invoke(object, object2);
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray, String string) {
        return switch (method.getName()) {
            case "toString" -> string;
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null ? null : objectArray[0]);
            default -> null;
        };
    }

    private static String err(Throwable throwable) {
        InvocationTargetException invocationTargetException;
        Throwable throwable2 = throwable instanceof InvocationTargetException && (invocationTargetException = (InvocationTargetException)throwable).getCause() != null ? invocationTargetException.getCause() : throwable;
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = HomeWarpPolish142.invoke0(plugin, "getLogger");
            object.getClass().getMethod(bl ? "warning" : "info", String.class).invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static final class View {
        final String type;
        final int page;
        final Map<Integer, String> slots = new HashMap<Integer, String>();

        View(String string, int n) {
            this.type = string;
            this.page = n;
        }
    }
}

