/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import onzesmp.plugin.update.DuelAnimations228;
import onzesmp.plugin.update.DuelExpansion217;
import onzesmp.plugin.update.DuelPresentation224;
import onzesmp.plugin.update.DuelSetup226;
import onzesmp.plugin.update.DuelStore203;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Opening203;
import onzesmp.feature.rewards.Season1Features;

final class DuelMenu216 {
    static final Map<UUID, Menu> menus = new HashMap<UUID, Menu>();
    static final int[] LIST_SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34};

    DuelMenu216() {
    }

    static void install(Object pluginObj) throws Throwable {
        Season1Features.event("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", false, DuelMenu216::click);
        Season1Features.event("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", false, object -> {
            if (DuelMenu216.ours(object)) {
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
        Season1Features.event("org.bukkit.event.block.BlockBreakEvent", "MONITOR", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            Object[] objectArray = DuelStore203.corners.get(Season1Features.uuid(object2));
            if (Season1Features.perm(object2, "onzesmp.admin") && objectArray != null && objectArray[1] != null && !DuelStore203.selecting.contains(Season1Features.uuid(object2)) && Season1Features.invoke(Season1Features.invoke(object, "getBlock", new Object[0]), "getLocation", new Object[0]).equals(objectArray[1])) {
                Season1Features.schedule(1L, () -> {
                    try {
                        DuelMenu216.editor(object2);
                    }
                    catch (Throwable throwable) {
                        Season1Features.log("Duelsetup: " + String.valueOf(throwable));
                    }
                });
            }
        });
        Season1Features.schedule(1L, () -> {
            try {
                Season1Features.registerCommand("duel", DuelSetup226::command);
                Object object3 = Season1Features.invoke(pluginObj, "getCommand", "duel");
                Class<?> clazz = Class.forName("org.bukkit.command.TabCompleter");
                Season1Features.invoke(object3, "setTabCompleter", Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
                    if (!method.getName().equals("onTabComplete")) {
                        return Season1Features.proxyObject(object, method, objectArray);
                    }
                    String[] stringArray = (String[])objectArray[3];
                    ArrayList<String> arrayList = new ArrayList<String>();
                    if (!Season1Features.perm(objectArray[0], "onzesmp.player") && !Season1Features.perm(objectArray[0], "onzesmp.admin")) {
                        return arrayList;
                    }
                    if (stringArray.length == 1) {
                        arrayList.addAll(List.of("help", "accept", "deny", "leave", "stats", "rematch", "spectate", "animaties"));
                        if (Season1Features.perm(objectArray[0], "onzesmp.admin")) {
                            arrayList.addAll(List.of("setup", "map", "kit", "setprot", "setmap", "setspawn", "setkit", "allowkit", "settime", "edit", "info", "stop"));
                        }
                        for (Object object2 : Opening203.online()) {
                            if (!Season1Features.isPlayer(objectArray[0]) || !Season1Features.invokeBoolean(objectArray[0], "canSee", object2)) continue;
                            arrayList.add(Season1Features.name(object2));
                        }
                    }
                    if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("setup") && Season1Features.perm(objectArray[0], "onzesmp.admin")) {
                        for (Object object2 : DuelStore203.keys("maps")) {
                            arrayList.add(object2.toString());
                        }
                    }
                    if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("spectate")) {
                        arrayList.add("stop");
                        for (Duels216.Match match : new HashSet<Duels216.Match>(Duels216.matches.values())) {
                            for (Object object3b : List.of(match.a, match.b)) {
                                if (!Season1Features.invokeBoolean(objectArray[0], "canSee", object3b)) continue;
                                arrayList.add(Season1Features.name(object3b));
                            }
                        }
                    }
                    if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("map") && Season1Features.perm(objectArray[0], "onzesmp.admin")) {
                        arrayList.addAll(List.of("create", "tool", "setspawn1", "setspawn2", "save", "info", "list", "enable", "disable", "pregenerate"));
                    }
                    String iterator = stringArray.length == 0 ? "" : stringArray[stringArray.length - 1].toLowerCase(Locale.ROOT);
                    return arrayList.stream().filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith((String)((Object)iterator))).distinct().sorted().toList();
                }));
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelsetup kon niet starten: " + String.valueOf(throwable));
            }
        });
    }

    static boolean ours(Object object) throws Throwable {
        Menu menu = menus.get(Season1Features.uuid(Season1Features.invoke(object, "getWhoClicked", new Object[0])));
        return menu != null && menu.inventory == Season1Features.invoke(Season1Features.invoke(object, "getView", new Object[0]), "getTopInventory", new Object[0]);
    }

    static Object item(String string, String string2, String ... stringArray) throws Throwable {
        Object object = Class.forName("org.bukkit.Material").getField(string).get(null);
        Object obj = Class.forName("org.bukkit.inventory.ItemStack").getConstructor(Class.forName("org.bukkit.Material")).newInstance(object);
        Object object2 = Season1Features.invoke(obj, "getItemMeta", new Object[0]);
        Season1Features.invoke(object2, "setDisplayName", string2);
        Season1Features.invoke(object2, "setLore", Arrays.asList(stringArray));
        Season1Features.invoke(obj, "setItemMeta", object2);
        return obj;
    }

    static void button(Object object, int n, String string, String string2, String ... stringArray) throws Throwable {
        Season1Features.invoke(object, "setItem", n, DuelMenu216.item(string, string2, stringArray));
    }

    static Object base(String string) throws Throwable {
        Object object = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "createInventory", null, 54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f" + string);
        for (int i = 0; i < 54; ++i) {
            DuelMenu216.button(object, i, i < 9 || i >= 45 ? "LIGHT_BLUE_STAINED_GLASS_PANE" : "GRAY_STAINED_GLASS_PANE", " ", new String[0]);
        }
        return object;
    }

    static void show(Object object, Object object2, boolean bl, Map<Integer, Action> map) throws Throwable {
        Season1Features.invoke(object, "openInventory", object2);
        menus.put(Season1Features.uuid(object), new Menu(object2, bl, Map.copyOf(map)));
    }

    static void add(Object object, Map<Integer, Action> map, int n, String string, String string2, Action action, String ... stringArray) throws Throwable {
        DuelMenu216.button(object, n, string, string2, stringArray);
        if (action != null) {
            map.put(n, action);
        }
    }

    static void editor(Object object) throws Throwable {
        DuelSetup226.editor(object);
    }

    static void open(Object object) throws Throwable {
        Duels216.Choice choice = Duels216.choice(object);
        Object object2 = DuelMenu216.base("Duels");
        HashMap<Integer, Action> hashMap = new HashMap<Integer, Action>();
        Object object3 = Duels216.player(choice.target);
        DuelMenu216.button(object2, 4, "DIAMOND_SWORD", "\u00a7b\u00a7lKLAAR VOOR EEN DUEL?", "\u00a77Kies een map, kit en tegenstander.", "\u00a77Controleer je keuzes en verstuur de uitnodiging.", "\u00a77Je eigen uitrusting wordt vooraf bewaard.");
        DuelMenu216.add(object2, hashMap, 19, "GRASS_BLOCK", "\u00a7b1. Map \u00a78\u00bb \u00a7f" + Objects.toString(choice.map, "Nog niet beschikbaar"), () -> DuelMenu216.select(object, "maps", 0), "\u00a77Klik om alle speelbare maps te bekijken.");
        DuelMenu216.add(object2, hashMap, 21, "DIAMOND_CHESTPLATE", "\u00a7b2. Kit \u00a78\u00bb \u00a7f" + Objects.toString(choice.kit, "Kies eerst een map"), () -> DuelMenu216.select(object, "kits", 0), "\u00a77Kies uit de kits van deze map.", "\u00a77Hotbar, armor en offhand worden overgenomen.");
        DuelMenu216.add(object2, hashMap, 23, "CLOCK", "\u00a7b3. Tijd \u00a78\u00bb \u00a7f" + choice.minutes + " minuten", () -> {
            if (choice.map != null) {
                ++choice.minutes;
                if (choice.minutes > Duels216.integer("maps." + choice.map + ".max", 10)) {
                    choice.minutes = Duels216.integer("maps." + choice.map + ".min", 1);
                }
            }
            DuelMenu216.open(object);
        }, "\u00a77Linksklik: volgende rondetijd.", "\u00a77Dit is de tijd per ronde.", "\u00a77Tijd op? Die ronde eindigt gelijk.");
        DuelMenu216.add(object2, hashMap, 25, "PAPER", "\u00a7b4. Best-of \u00a78\u00bb \u00a7f" + choice.rounds, () -> {
            choice.rounds = DuelMenu216.next(List.of(Integer.valueOf(1), Integer.valueOf(3), Integer.valueOf(5), Integer.valueOf(7)), choice.rounds);
            DuelMenu216.open(object);
        }, "\u00a77Linksklik: 1, 3, 5 of 7 rondes.", "\u00a77Voor de overwinning: " + (choice.rounds / 2 + 1) + " rondezeges.", "\u00a77Gelijke rondes tellen mee voor de rondelimiet.");
        DuelMenu216.add(object2, hashMap, 29, "PLAYER_HEAD", "\u00a7b5. Tegenstander \u00a78\u00bb \u00a7f" + (object3 == null ? "Kiezen" : Season1Features.name(object3)), () -> DuelMenu216.select(object, "players", 0), "\u00a77Klik om beschikbare spelers te bekijken.", "\u00a77Of gebruik /duel <speler>.");
        DuelMenu216.add(object2, hashMap, 31, choice.map == null || object3 == null ? "GRAY_CONCRETE" : "LIME_CONCRETE", "\u00a7a\u00a7lUITNODIGING VERSTUREN", () -> Duels216.invite(object, choice), "\u00a77Map: \u00a7f" + choice.map, "\u00a77Kit: \u00a7f" + choice.kit, "\u00a77Tijd: \u00a7f" + choice.minutes + " min \u00a78| \u00a77Best-of: \u00a7f" + choice.rounds, "\u00a77De ander heeft 60 seconden om te reageren.");
        Duels216.Invite invite = Duels216.invites.get(Season1Features.uuid(object));
        String string = invite == null ? "\u00a77Geen openstaande uitnodiging." : "\u00a77Map: " + invite.map() + " | Kit: " + invite.kit();
        DuelMenu216.add(object2, hashMap, 38, "EMERALD", "\u00a7aUitnodiging accepteren", () -> {
            Season1Features.invoke(object, "closeInventory", new Object[0]);
            Duels216.accept(object);
        }, new String[]{string, invite == null ? "\u00a77Wacht tot iemand je uitdaagt." : "\u00a77Best-of " + invite.rounds() + " | " + invite.minutes() + " minuten per ronde."});
        DuelMenu216.add(object2, hashMap, 39, "RED_DYE", "\u00a7cUitnodiging weigeren", () -> {
            Duels216.command(object, new String[]{"deny"});
            DuelMenu216.open(object);
        }, string);
        DuelMenu216.add(object2, hashMap, 40, "COMPASS", "\u00a7bRematch", () -> Duels216.command(object, new String[]{"rematch"}), "\u00a77Daag je vorige tegenstander opnieuw uit.", "\u00a77Gebruikt de hierboven gekozen instellingen.");
        DuelMenu216.add(object2, hashMap, 41, "SPYGLASS", "\u00a7bActieve duels bekijken", () -> DuelMenu216.select(object, "spectate", 0), "\u00a77Kies een wedstrijd om naar te kijken.", "\u00a77Terugkeren: /duel spectate stop");
        DuelMenu216.add(object2, hashMap, 42, "FIREWORK_STAR", "\u00a7dKill- en deathanimaties", () -> DuelAnimations228.menu(object, false), "\u00a77Speel 10 animaties vrij met dueloverwinningen.", "\u00a77Kies afzonderlijk je kill- en deatheffect.");
        DuelMenu216.add(object2, hashMap, 45, "BOOK", "\u00a7bHoe werken duels?", () -> DuelSetup226.help(object), "\u00a77Klik voor uitleg over elke stap.");
        if (Season1Features.perm(object, "onzesmp.admin")) {
            DuelMenu216.add(object2, hashMap, 49, "COMPARATOR", "\u00a7b\u00a7lMAPS EN KITS INSTELLEN", () -> DuelMenu216.editor(object), "\u00a77Klik voor de begeleide setup.", "\u00a77Groene checklist = gereed, rood = ontbreekt.");
        }
        DuelMenu216.add(object2, hashMap, 53, "BARRIER", "\u00a7cSluiten", () -> Season1Features.invoke(object, "closeInventory", new Object[0]), new String[0]);
        DuelMenu216.show(object, object2, false, hashMap);
    }

    static void select(Object object, String string, int n) throws Throwable {
        Duels216.Choice choice = Duels216.choice(object);
        ArrayList<String> arrayList = new ArrayList<String>();
        HashMap<String, UUID> hashMap = new HashMap<String, UUID>();
        if (string.equals("maps")) {
            arrayList.addAll(Duels216.maps());
        }
        if (string.equals("kits") && choice.map != null) {
            arrayList.addAll(Duels216.kits(choice.map));
        }
        if (string.equals("players") || string.equals("spectate")) {
            for (Object object2 : Opening203.online()) {
                if (Season1Features.uuid(object).equals(Season1Features.uuid(object2)) || !Season1Features.invokeBoolean(object, "canSee", object2) || !(string.equals("players") ? Duels216.available(object2) : Duels216.matches.containsKey(Season1Features.uuid(object2)))) continue;
                arrayList.add(Season1Features.name(object2));
                hashMap.put(Season1Features.name(object2), Season1Features.uuid(object2));
            }
        }
        Collections.sort(arrayList);
        int n2 = Math.max(0, (arrayList.size() - 1) / LIST_SLOTS.length);
        int n3 = Math.max(0, Math.min(n2, n));
        Object object3 = string;
        int n4 = -1;
        switch (((String)object3).hashCode()) {
            case 3344023: {
                if (!((String)object3).equals("maps")) break;
                n4 = 0;
                break;
            }
            case 3292253: {
                if (!((String)object3).equals("kits")) break;
                n4 = 1;
                break;
            }
            case -493567566: {
                if (!((String)object3).equals("players")) break;
                n4 = 2;
            }
        }
        Object object4 = DuelMenu216.base(switch (n4) {
            case 0 -> "Kies een map";
            case 1 -> "Kies een kit";
            case 2 -> "Kies een speler";
            default -> "Kies een duel";
        });
        object3 = new HashMap();
        for (n4 = 0; n4 < LIST_SLOTS.length && n3 * LIST_SLOTS.length + n4 < arrayList.size(); ++n4) {
            String string2 = (String)arrayList.get(n3 * LIST_SLOTS.length + n4);
            DuelMenu216.add(object4, (Map<Integer, Action>)object3, LIST_SLOTS[n4], string.equals("maps") ? "GRASS_BLOCK" : (string.equals("kits") ? "DIAMOND_SWORD" : "PLAYER_HEAD"), "\u00a7b" + string2, () -> {
                switch (string) {
                    case "maps": {
                        choice.map = string2;
                        choice.kit = null;
                        break;
                    }
                    case "kits": {
                        choice.kit = string2;
                        break;
                    }
                    case "players": {
                        choice.target = (UUID)hashMap.get(string2);
                        break;
                    }
                    case "spectate": {
                        Season1Features.invoke(object, "closeInventory", new Object[0]);
                        DuelExpansion217.spectate(object, new String[]{"spectate", string2});
                        return;
                    }
                }
                DuelMenu216.open(object);
            }, "\u00a77Klik om te kiezen.");
        }
        if (arrayList.isEmpty()) {
            DuelMenu216.button(object4, 22, "BARRIER", "\u00a7eNog geen keuzes beschikbaar", string.equals("maps") ? "\u00a77Staff: open /duel setup en voltooi de checklist." : "\u00a77Controleer je map of probeer het later opnieuw.");
        }
        DuelMenu216.add(object4, (Map<Integer, Action>)object3, 45, "ARROW", "\u00a7bTerug", () -> DuelMenu216.open(object), new String[0]);
        if (n3 > 0) {
            DuelMenu216.add(object4, (Map<Integer, Action>)object3, 48, "ARROW", "\u00a7bVorige pagina", () -> DuelMenu216.select(object, string, n3 - 1), new String[0]);
        }
        DuelMenu216.button(object4, 49, "PAPER", "\u00a7fPagina " + (n3 + 1) + " / " + (n2 + 1), new String[0]);
        if (n3 < n2) {
            DuelMenu216.add(object4, (Map<Integer, Action>)object3, 50, "ARROW", "\u00a7bVolgende pagina", () -> DuelMenu216.select(object, string, n3 + 1), new String[0]);
        }
        DuelMenu216.show(object, object4, false, (Map<Integer, Action>)object3);
    }

    static <T> T next(List<T> list, T t) {
        if (list.isEmpty()) {
            return null;
        }
        return list.get((list.indexOf(t) + 1) % list.size());
    }

    static void click(Object object) throws Throwable {
        if (!DuelMenu216.ours(object)) {
            return;
        }
        Season1Features.invoke(object, "setCancelled", true);
        if (!"LEFT".equals(String.valueOf(Season1Features.invoke(object, "getClick", new Object[0])))) {
            return;
        }
        Object object2 = Season1Features.invoke(object, "getWhoClicked", new Object[0]);
        Menu menu = menus.get(Season1Features.uuid(object2));
        int n = ((Number)Season1Features.invoke(object, "getRawSlot", new Object[0])).intValue();
        Action action = menu.actions.get(n);
        if (action == null) {
            return;
        }
        Season1Features.schedule(1L, () -> {
            try {
                if (!Season1Features.invokeBoolean(object2, "isOnline", new Object[0]) || menus.get(Season1Features.uuid(object2)) != menu || Duels216.active(object2)) {
                    return;
                }
                if (menu.editor && !Season1Features.perm(object2, "onzesmp.admin")) {
                    return;
                }
                DuelPresentation224.sound(object2, "minecraft:ui.button.click", 0.25f, 1.3f);
                action.run();
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelmenu: " + String.valueOf(throwable));
                Season1Features.msg(object2, "\u00a7cDeze actie kon niet worden opgeslagen. Laat staff de console controleren.");
            }
        });
    }

    record Menu(Object inventory, boolean editor, Map<Integer, Action> actions) {
    }

    static interface Action {
        public void run() throws Throwable;
    }
}

