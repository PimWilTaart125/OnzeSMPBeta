/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import onzesmp.plugin.update.ClaimRules229;
import onzesmp.plugin.update.DuelExpansion217;
import onzesmp.plugin.update.DuelMenu216;
import onzesmp.plugin.update.DuelRecovery216;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Opening203;
import onzesmp.feature.rewards.Season1Features;

public final class ClaimSettings229 {
    static Object manager;
    static Object data;
    static Path file;
    static final Map<UUID, Menu> menus;
    static final List<Flag> FLAGS;
    static final int[] SLOTS;
    static final Map<String, Method> internals;

    static Object field(Object object, String string) throws Exception {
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

    static Object internal(String string, Object ... objectArray) throws Throwable {
        String string2 = manager.getClass().getName() + "#" + string;
        Method method = internals.get(string2);
        if (method == null) {
            block0: for (Class<?> clazz = manager.getClass(); clazz != null && method == null; clazz = clazz.getSuperclass()) {
                for (Method method2 : clazz.getDeclaredMethods()) {
                    if (!method2.getName().equals(string) || !Season1Features.compatible(method2.getParameterTypes(), objectArray)) continue;
                    method = method2;
                    continue block0;
                }
            }
            if (method == null) {
                throw new NoSuchMethodException(string);
            }
            method.setAccessible(true);
            internals.put(string2, method);
        }
        return method.invoke(manager, objectArray);
    }

    public static void install(Object object3) {
        try {
            manager = ClaimSettings229.field(object3, "claimManager");
            data = ClaimSettings229.field(manager, "data");
            file = ((File)ClaimSettings229.field(data, "file")).toPath();
            Season1Features.event("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", false, ClaimSettings229::click);
            Season1Features.event("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", false, object -> {
                if (ClaimSettings229.ours(object)) {
                    Season1Features.invoke(object, "setCancelled", true);
                }
            });
            Season1Features.event("org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", false, object -> {
                UUID uUID = Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0]));
                Menu menu = menus.get(uUID);
                if (menu != null && menu.inventory == Season1Features.invoke(object, "getInventory", new Object[0])) {
                    menus.remove(uUID);
                }
            });
            Season1Features.event("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", false, object -> menus.remove(Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0]))));
            Season1Features.event("org.bukkit.event.server.PluginDisableEvent", "MONITOR", false, object2 -> {
                if (Season1Features.invoke(object2, "getPlugin", new Object[0]) == object3) {
                    for (Object player : Season1Features.elements(Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers", new Object[0]))) {
                        if (!menus.containsKey(Season1Features.uuid(player))) continue;
                        Season1Features.invoke(player, "closeInventory", new Object[0]);
                    }
                    menus.clear();
                }
            });
            ClaimRules229.install();
            ClaimSettings229.wrap(object3, "claim");
            ClaimSettings229.wrap(object3, "claimsettings");
            Season1Features.log("Claim settings GUI geladen: /claim settings");
        }
        catch (Throwable throwable) {
            Season1Features.log("Claim settings kon niet laden: " + String.valueOf(throwable));
        }
    }

    static void wrap(Object object, String string) throws Throwable {
        Object object3 = Season1Features.invoke(object, "getCommand", string);
        if (object3 == null) {
            throw new IllegalStateException("Command ontbreekt: " + string);
        }
        Object object4 = Season1Features.invoke(object3, "getExecutor", new Object[0]);
        Object object5 = Season1Features.invoke(object3, "getTabCompleter", new Object[0]);
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor");
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter");
        Season1Features.invoke(object3, "setExecutor", Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, (object2, method, objectArray) -> {
            if (!method.getName().equals("onCommand")) {
                return Season1Features.proxyObject(object2, method, objectArray);
            }
            String[] stringArray = (String[])objectArray[3];
            if (string.equals("claim") && stringArray.length > 0 && stringArray[0].equalsIgnoreCase("settings") || string.equals("claimsettings") && stringArray.length == 0) {
                if (string.equals("claim") && stringArray.length != 1) {
                    Season1Features.msg(objectArray[0], "\u00a7eGebruik /claim settings terwijl je in je claim staat.");
                    return true;
                }
                try {
                    ClaimSettings229.open(objectArray[0]);
                }
                catch (Throwable throwable) {
                    Season1Features.log("Claimmenu: " + String.valueOf(throwable));
                    Season1Features.msg(objectArray[0], "\u00a7cHet claimmenu kon niet worden geopend. Laat staff de console controleren.");
                }
                return true;
            }
            return Season1Features.invoke(object4, "onCommand", objectArray);
        }));
        Season1Features.invoke(object3, "setTabCompleter", Proxy.newProxyInstance(clazz2.getClassLoader(), new Class[]{clazz2}, (object2, method, objectArray) -> {
            Object tabRes;
            if (!method.getName().equals("onTabComplete")) {
                return Season1Features.proxyObject(object2, method, objectArray);
            }
            String[] stringArray = (String[])objectArray[3];
            ArrayList<String> arrayList = new ArrayList<String>();
            Object tabOut = tabRes = object5 == null ? null : Season1Features.invoke(object5, "onTabComplete", objectArray);
            if (tabRes instanceof Collection) {
                Collection collection = (Collection)tabRes;
                for (Object e : collection) {
                    arrayList.add(e.toString());
                }
            }
            if (string.equals("claim") && stringArray.length == 1 && "settings".startsWith(stringArray[0].toLowerCase(Locale.ROOT))) {
                arrayList.add("settings");
            }
            return arrayList.stream().distinct().toList();
        }));
    }

    static Claim at(Object object) throws Throwable {
        if (object == null || !Season1Features.invokeBoolean(manager, "exists", object)) {
            return null;
        }
        Object object2 = ClaimSettings229.internal("findRegion", object);
        String string = object2 != null ? "regions." + String.valueOf(ClaimSettings229.field(object2, "id")) : String.valueOf(ClaimSettings229.internal("legacyKey", object));
        Object object3 = Season1Features.invoke(manager, "owner", object);
        return object3 instanceof UUID ? new Claim(string, (UUID)object3) : null;
    }

    static Object yaml() throws Throwable {
        return Season1Features.invoke(data, "get", new Object[0]);
    }

    static String setting(Claim claim, String string) {
        return claim.key + (String)(string.equals("mobs") ? ".protect-mobs" : (string.equals("explosions") ? ".protect-explosions" : ".settings229." + string));
    }

    static boolean enabled(Claim claim, String string) throws Throwable {
        boolean bl;
        Object object = Season1Features.invoke(ClaimSettings229.yaml(), "get", ClaimSettings229.setting(claim, string));
        boolean bl2 = string.equals("mobs") || string.equals("explosions");
        boolean bl3 = bl = object instanceof Boolean ? (Boolean)object : true;
        return bl2 ? !bl : bl;
    }

    static boolean denied(Object object, String string) throws Throwable {
        Claim claim = ClaimSettings229.at(object);
        return claim != null && !ClaimSettings229.enabled(claim, string);
    }

    static boolean authorized(Object object, Claim claim) throws Throwable {
        return claim != null && (Season1Features.uuid(object).equals(claim.owner) || Season1Features.perm(object, "onzesmp.admin"));
    }

    static boolean busy(Object object) throws Throwable {
        return Duels216.active(object) || DuelExpansion217.spectators.containsKey(Season1Features.uuid(object));
    }

    static boolean toggle(Object object, Claim claim, int n) throws Throwable {
        if (n < 0 || n >= FLAGS.size() || ClaimSettings229.busy(object)) {
            return false;
        }
        Claim claim2 = ClaimSettings229.at(Season1Features.invoke(object, "getLocation", new Object[0]));
        if (!Objects.equals(claim, claim2) || !ClaimSettings229.authorized(object, claim2)) {
            Season1Features.msg(object, "\u00a7cDeze claim is gewijzigd of je staat er niet meer in. Open /claim settings opnieuw.");
            return false;
        }
        String string = ClaimSettings229.FLAGS.get((int)n).key;
        String string2 = ClaimSettings229.setting(claim2, string);
        Object object2 = ClaimSettings229.yaml();
        Object object3 = Season1Features.invoke(object2, "get", string2);
        boolean bl = !ClaimSettings229.enabled(claim2, string);
        Object[] objectArray = new Object[2];
        objectArray[0] = string2;
        objectArray[1] = string.equals("mobs") || string.equals("explosions") ? !bl : bl;
        Season1Features.invoke(object2, "set", objectArray);
        try {
            DuelRecovery216.write(object2, file);
        }
        catch (Throwable throwable) {
            Season1Features.invoke(object2, "set", string2, object3);
            throw throwable;
        }
        ClaimSettings229.internal("rebuildRegionCache", new Object[0]);
        Season1Features.msg(object, "\u00a7bClaim \u00a78\u00bb \u00a7f" + ClaimSettings229.FLAGS.get((int)n).title + ": " + (bl ? "\u00a7aAAN" : "\u00a7cUIT"));
        return true;
    }

    static void open(Object object) throws Throwable {
        int n;
        if (!Season1Features.isPlayer(object)) {
            Season1Features.msg(object, "\u00a7cGebruik dit command in Minecraft.");
            return;
        }
        if (ClaimSettings229.busy(object)) {
            Season1Features.msg(object, "\u00a7cVerlaat eerst je duel.");
            return;
        }
        Claim claim = ClaimSettings229.at(Season1Features.invoke(object, "getLocation", new Object[0]));
        if (claim == null) {
            Season1Features.msg(object, "\u00a7eGa eerst in je eigen claim staan en gebruik /claim settings.");
            return;
        }
        if (!ClaimSettings229.authorized(object, claim)) {
            Season1Features.msg(object, "\u00a7cAlleen de eigenaar of een beheerder mag deze claiminstellingen wijzigen.");
            return;
        }
        Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "createInventory", null, 54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fClaiminstellingen");
        for (n = 0; n < 54; ++n) {
            Season1Features.invoke(object2, "setItem", n, DuelMenu216.item("GRAY_STAINED_GLASS_PANE", " ", new String[0]));
        }
        Season1Features.invoke(object2, "setItem", 4, DuelMenu216.item("GRASS_BLOCK", "\u00a7b\u00a7lCLAIMINSTELLINGEN", "\u00a77Groen = toegestaan; rood = geblokkeerd.", "\u00a77Instellingen gelden alleen voor deze claim.", "\u00a77Andere serverbeveiligingen blijven gelden."));
        for (n = 0; n < FLAGS.size(); ++n) {
            Flag flag = FLAGS.get(n);
            boolean bl = ClaimSettings229.enabled(claim, flag.key);
            Season1Features.invoke(object2, "setItem", SLOTS[n], DuelMenu216.item(flag.icon, (bl ? "\u00a7a" : "\u00a7c") + flag.title + " \u00a78\u00bb " + (bl ? "\u00a7aAAN" : "\u00a7cUIT"), "\u00a77" + flag.detail, "\u00a7eKlik om " + (bl ? "uit" : "aan") + " te zetten.", "\u00a77Wordt direct opgeslagen."));
        }
        Season1Features.invoke(object2, "setItem", 49, DuelMenu216.item("BARRIER", "\u00a7cSluiten", new String[0]));
        Season1Features.invoke(object, "openInventory", object2);
        menus.put(Season1Features.uuid(object), new Menu(object2, claim));
    }

    static boolean ours(Object object) throws Throwable {
        Menu menu = menus.get(Season1Features.uuid(Season1Features.invoke(object, "getWhoClicked", new Object[0])));
        return menu != null && menu.inventory == Season1Features.invoke(Season1Features.invoke(object, "getView", new Object[0]), "getTopInventory", new Object[0]);
    }

    static void click(Object object) throws Throwable {
        int n;
        if (!ClaimSettings229.ours(object)) {
            return;
        }
        Season1Features.invoke(object, "setCancelled", true);
        if (!"LEFT".equals(String.valueOf(Season1Features.invoke(object, "getClick", new Object[0])))) {
            return;
        }
        Object object2 = Season1Features.invoke(object, "getWhoClicked", new Object[0]);
        Menu menu = menus.get(Season1Features.uuid(object2));
        int n2 = ((Number)Season1Features.invoke(object, "getRawSlot", new Object[0])).intValue();
        int n3 = -1;
        for (n = 0; n < SLOTS.length; ++n) {
            if (SLOTS[n] != n2) continue;
            n3 = n;
        }
        n = n3;
        final int nSlot = n;
        if (n2 != 49 && nSlot < 0) {
            return;
        }
        Season1Features.schedule(1L, () -> {
            try {
                if (!Season1Features.invokeBoolean(object2, "isOnline", new Object[0]) || menus.get(Season1Features.uuid(object2)) != menu) {
                    return;
                }
                if (n2 == 49) {
                    Season1Features.invoke(object2, "closeInventory", new Object[0]);
                    return;
                }
                if (ClaimSettings229.toggle(object2, menu.claim, nSlot)) {
                    ClaimSettings229.open(object2);
                } else {
                    Season1Features.invoke(object2, "closeInventory", new Object[0]);
                }
            }
            catch (Throwable throwable) {
                Season1Features.log("Claiminstelling opslaan: " + String.valueOf(throwable));
                Season1Features.msg(object2, "\u00a7cOpslaan mislukt. Je wijziging is niet bevestigd; laat staff de console controleren.");
            }
        });
    }

    static {
        menus = new HashMap<UUID, Menu>();
        FLAGS = List.of(new Flag("mobs", "Mobspawning", "ZOMBIE_HEAD", "Natuurlijke mobs, spawners en spawn-eieren; custom pluginspawns uitgezonderd."), new Flag("explosions", "TNT- en explosieschade", "TNT", "Blokschade door TNT, creepers en andere explosies."), new Flag("pvp", "PvP", "DIAMOND_SWORD", "Gevechten tussen spelers in deze claim."), new Flag("mob-damage", "Mobschade aan spelers", "IRON_SWORD", "Aanvallen en projectielen van mobs."), new Flag("fire-spread", "Vuurverspreiding", "FLINT_AND_STEEL", "Nieuwe brand door verspreiding, lava en bliksem."), new Flag("fire-burn", "Blokken verbranden", "CAMPFIRE", "Bestaande brand mag blokken vernietigen."), new Flag("mob-grief", "Blokken wijzigen door mobs", "ENDERMAN_SPAWN_EGG", "Bijvoorbeeld endermans, schapen en ravagers."), new Flag("trample", "Gewassen vertrappen", "WHEAT", "Spelers en mobs mogen landbouwgrond vertrappen."));
        SLOTS = new int[]{10, 12, 14, 16, 28, 30, 32, 34};
        internals = new HashMap<String, Method>();
    }

    record Claim(String key, UUID owner) {
    }

    record Flag(String key, String title, String icon, String detail) {
    }

    record Menu(Object inventory, Claim claim) {
    }
}

