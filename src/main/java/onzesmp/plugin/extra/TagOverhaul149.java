/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.extra.TagGuiHolder151;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class TagOverhaul149 {
    private static final String PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f";
    private static Object plugin;
    private static Object oldExecutor;
    private static Object oldTab;
    private static final List<Object> KEEP;
    private static final Map<String, GuiState> STATES;
    private static volatile boolean initialized;
    private static final int[] CONTENT_SLOTS;

    private TagOverhaul149() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            TagOverhaul149.extendTags();
        }
        catch (Throwable throwable) {
            TagOverhaul149.log("Kon extra tags niet laden: " + TagOverhaul149.root(throwable), true);
        }
        try {
            TagOverhaul149.hookTagsCommand();
        }
        catch (Throwable throwable) {
            TagOverhaul149.log("Kon /tags GUI niet koppelen: " + TagOverhaul149.root(throwable), true);
        }
        try {
            TagOverhaul149.registerEvents();
        }
        catch (Throwable throwable) {
            TagOverhaul149.log("Kon tag GUI events niet registreren: " + TagOverhaul149.root(throwable), true);
        }
        try {
            TagOverhaul149.ensureOnlineDefaults();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        TagOverhaul149.log("Tag Overhaul geladen: 120 basis-tags + GUI + Newbie default.", false);
    }

    private static void extendTags() throws Throwable {
        Object[][] objectArrayArray;
        Class<?> clazz = TagOverhaul149.spClass();
        Field field = clazz.getDeclaredField("TAGS");
        field.setAccessible(true);
        Map map = (Map)field.get(null);
        Method method = clazz.getDeclaredMethod("add", String.class, String.class, String.class, String.class, String.class, Long.TYPE);
        method.setAccessible(true);
        for (Object[] objectArray : objectArrayArray = new Object[][]{{"apprentice", "Apprentice", "\u00a7a", "30 minuten playtime", "play", 1800L}, {"settler", "Settler", "\u00a72", "2 uur playtime", "play", 7200L}, {"resident", "Resident", "\u00a7b", "10 uur playtime", "play", 36000L}, {"dedicated", "Dedicated", "\u00a73", "50 uur playtime", "play", 180000L}, {"addicted", "Addicted", "\u00a7d", "150 uur playtime", "play", 540000L}, {"ancient", "Ancient", "\u00a76", "500 uur playtime", "play", 1800000L}, {"immortal", "Immortal", "\u00a75\u00a7l", "1.000 uur playtime", "play", 3600000L}, {"timeless", "Timeless", "\u00a7b\u00a7l", "2.000 uur playtime", "play", 0x6DDD00L}, {"duelist", "Duelist", "\u00a77", "1 player kill", "pkills", 1L}, {"fighter", "Fighter", "\u00a7c", "10 player kills", "pkills", 10L}, {"gladiator", "Gladiator", "\u00a76", "50 player kills", "pkills", 50L}, {"warlord", "Warlord", "\u00a74", "200 player kills", "pkills", 200L}, {"champion", "Champion", "\u00a7e\u00a7l", "500 player kills", "pkills", 500L}, {"conqueror", "Conqueror", "\u00a74\u00a7l", "1.000 player kills", "pkills", 1000L}, {"pestcontrol", "Pest Control", "\u00a77", "25 mob kills", "mkills", 25L}, {"beastslayer", "Beast Slayer", "\u00a7a", "250 mob kills", "mkills", 250L}, {"exterminator", "Exterminator", "\u00a72", "500 mob kills", "mkills", 500L}, {"doomslayer", "Doom Slayer", "\u00a7c", "2.500 mob kills", "mkills", 2500L}, {"apocalypse", "Apocalypse", "\u00a74\u00a7l", "10.000 mob kills", "mkills", 10000L}, {"extinction", "Extinction", "\u00a75\u00a7l", "25.000 mob kills", "mkills", 25000L}, {"defender", "Village Defender", "\u00a7a", "3 raids winnen", "raids", 3L}, {"raidhunter", "Raid Hunter", "\u00a72", "5 raids winnen", "raids", 5L}, {"hero", "Hero of Raids", "\u00a7e", "25 raids winnen", "raids", 25L}, {"villagelegend", "Village Legend", "\u00a76\u00a7l", "50 raids winnen", "raids", 50L}, {"pillagerbane", "Pillager Bane", "\u00a74\u00a7l", "100 raids winnen", "raids", 100L}, {"angler", "Angler", "\u00a7b", "10 vissen vangen", "fish", 10L}, {"trawler", "Trawler", "\u00a73", "100 vissen vangen", "fish", 100L}, {"deepsea", "Deep Sea", "\u00a79", "250 vissen vangen", "fish", 250L}, {"seaking", "Sea King", "\u00a7b\u00a7l", "1.000 vissen vangen", "fish", 1000L}, {"poseidon", "Poseidon", "\u00a73\u00a7l", "5.000 vissen vangen", "fish", 5000L}, {"animallover", "Animal Lover", "\u00a7a", "10 dieren fokken", "breed", 10L}, {"caretaker", "Caretaker", "\u00a72", "100 dieren fokken", "breed", 100L}, {"zookeeper", "Zookeeper", "\u00a7e", "1.000 dieren fokken", "breed", 1000L}, {"noah", "Noah", "\u00a76", "2.500 dieren fokken", "breed", 2500L}, {"arkkeeper", "Ark Keeper", "\u00a76\u00a7l", "5.000 dieren fokken", "breed", 5000L}, {"bunny", "Bunny", "\u00a7f", "500 keer springen", "jump", 500L}, {"acrobat", "Acrobat", "\u00a7a", "10.000 keer springen", "jump", 10000L}, {"kangaroo", "Kangaroo", "\u00a7e", "50.000 keer springen", "jump", 50000L}, {"skyhopper", "Sky Hopper", "\u00a7b", "100.000 keer springen", "jump", 100000L}, {"gravitydenier", "Gravity Denier", "\u00a7d\u00a7l", "250.000 keer springen", "jump", 250000L}, {"wanderer", "Wanderer", "\u00a77", "10 km lopen", "walk", 1000000L}, {"traveler", "Traveler", "\u00a7a", "25 km lopen", "walk", 2500000L}, {"adventurer", "Adventurer", "\u00a72", "100 km lopen", "walk", 10000000L}, {"nomad", "Nomad", "\u00a76", "500 km lopen", "walk", 50000000L}, {"globetrotter", "Globe Trotter", "\u00a7b", "1.000 km lopen", "walk", 100000000L}, {"roadlegend", "Road Legend", "\u00a7e\u00a7l", "2.500 km lopen", "walk", 250000000L}, {"jogger", "Jogger", "\u00a77", "25 km sprinten", "sprint", 2500000L}, {"sprinter", "Sprinter", "\u00a7a", "50 km sprinten", "sprint", 5000000L}, {"marathoner", "Marathoner", "\u00a76", "250 km sprinten", "sprint", 25000000L}, {"sonic", "Sonic", "\u00a7b\u00a7l", "1.000 km sprinten", "sprint", 100000000L}, {"lightning", "Lightning", "\u00a7e\u00a7l", "2.500 km sprinten", "sprint", 250000000L}, {"paddler", "Paddler", "\u00a77", "1 km zwemmen", "swim", 100000L}, {"diver", "Diver", "\u00a7b", "5 km zwemmen", "swim", 500000L}, {"dolphin", "Dolphin", "\u00a73", "25 km zwemmen", "swim", 2500000L}, {"aquanaut", "Aquanaut", "\u00a79", "100 km zwemmen", "swim", 10000000L}, {"oceanmaster", "Ocean Master", "\u00a7b\u00a7l", "500 km zwemmen", "swim", 50000000L}, {"customer", "Customer", "\u00a77", "10 villager trades", "trade", 10L}, {"businessman", "Businessman", "\u00a7a", "100 villager trades", "trade", 100L}, {"entrepreneur", "Entrepreneur", "\u00a72", "250 villager trades", "trade", 250L}, {"marketking", "Market King", "\u00a76", "1.000 villager trades", "trade", 1000L}, {"magnate", "Magnate", "\u00a76\u00a7l", "5.000 villager trades", "trade", 5000L}, {"funded", "Funded", "\u00a77", "\u20ac1.000 bezitten", "money", 1000L}, {"comfortable", "Comfortable", "\u00a7a", "\u20ac25.000 bezitten", "money", 25000L}, {"baller", "Baller", "\u00a7e", "\u20ac50.000 bezitten", "money", 50000L}, {"mogul", "Mogul", "\u00a76", "\u20ac250.000 bezitten", "money", 250000L}, {"multimillionaire", "Multi-Millionaire", "\u00a76\u00a7l", "\u20ac5.000.000 bezitten", "money", 5000000L}, {"cashking", "Cash King", "\u00a7e\u00a7l", "\u20ac25.000.000 bezitten", "money", 25000000L}, {"billionaire", "Billionaire", "\u00a7a\u00a7l", "\u20ac100.000.000 bezitten", "money", 100000000L}, {"spark", "Spark", "\u00a77", "10 gems bezitten", "gems", 10L}, {"gemrich", "Gem Rich", "\u00a7d", "500 gems bezitten", "gems", 500L}, {"jeweler", "Jeweler", "\u00a75", "2.500 gems bezitten", "gems", 2500L}, {"gemlord", "Gem Lord", "\u00a7d\u00a7l", "10.000 gems bezitten", "gems", 10000L}, {"crystalking", "Crystal King", "\u00a75\u00a7l", "50.000 gems bezitten", "gems", 50000L}, {"baron", "Baron", "\u00a7a", "10 claims bezitten", "claims", 10L}, {"empire", "Empire", "\u00a72", "20 claims bezitten", "claims", 20L}, {"kingdom", "Kingdom", "\u00a76", "50 claims bezitten", "claims", 50L}, {"worldowner", "World Owner", "\u00a76\u00a7l", "100 claims bezitten", "claims", 100L}, {"hello", "Hello!", "\u00a77", "10 chatberichten", "messages", 10L}, {"talkative", "Talkative", "\u00a7b", "100 chatberichten", "messages", 100L}, {"broadcaster", "Broadcaster", "\u00a7d\u00a7l", "10.000 chatberichten", "messages", 10000L}}) {
            String string = (String)objectArray[0];
            if (map.containsKey(string)) continue;
            method.invoke(null, objectArray[0], objectArray[1], objectArray[2], objectArray[3], objectArray[4], ((Number)objectArray[5]).longValue());
        }
    }

    private static void hookTagsCommand() throws Throwable {
        Object object2 = TagOverhaul149.getCommand("tags");
        if (object2 == null) {
            return;
        }
        oldExecutor = TagOverhaul149.call0(object2, "getExecutor");
        try {
            oldTab = TagOverhaul149.call0(object2, "getTabCompleter");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, (object, method, objectArray) -> {
            String string = method.getName();
            if (string.equals("onCommand")) {
                Object object2b = objectArray[0];
                String[] stringArray = (String[])objectArray[3];
                if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("gui")) {
                    if (!TagOverhaul149.isPlayer(object2b)) {
                        TagOverhaul149.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7cAlleen spelers kunnen de Tag GUI openen.");
                        return true;
                    }
                    TagOverhaul149.openGui(object2b, 0);
                    return true;
                }
                if (stringArray[0].equalsIgnoreCase("off") || stringArray[0].equalsIgnoreCase("unequip")) {
                    if (!TagOverhaul149.isPlayer(object2b)) {
                        return true;
                    }
                    TagOverhaul149.setCurrent(object2b, "newbie");
                    TagOverhaul149.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fJe tag is teruggezet naar \u00a77[Newbie]\u00a7f.");
                    return true;
                }
                if (oldExecutor != null) {
                    return TagOverhaul149.callCompatible(oldExecutor, "onCommand", objectArray);
                }
                return true;
            }
            if (string.equals("onTabComplete")) {
                String[] stringArray = (String[])objectArray[3];
                if (stringArray.length == 1) {
                    ArrayList<String> arrayList = new ArrayList<String>(Arrays.asList("gui", "set", "info", "off"));
                    String string3 = stringArray[0].toLowerCase(Locale.ROOT);
                    arrayList.removeIf(string2 -> !string2.startsWith(string3));
                    return arrayList;
                }
                if (oldTab != null) {
                    return TagOverhaul149.callCompatible(oldTab, "onTabComplete", objectArray);
                }
                return Collections.emptyList();
            }
            if (string.equals("toString")) {
                return "OnzeSMPTagCommand";
            }
            return null;
        });
        KEEP.add(object3);
        Class<?> clazz3 = object2.getClass();
        TagOverhaul149.callExact(object2, "setExecutor", new Class[]{clazz}, new Object[]{object3});
        TagOverhaul149.callExact(object2, "setTabCompleter", new Class[]{clazz2}, new Object[]{object3});
    }

    private static void registerEvents() throws Throwable {
    }

    private static void onJoin(Object object) throws Throwable {
        String string;
        Object object2 = TagOverhaul149.call0(object, "getPlayer");
        if (object2 == null) {
            return;
        }
        Properties properties = TagOverhaul149.data();
        if (!properties.containsKey(string = "tag." + TagOverhaul149.uuid(object2)) || properties.getProperty(string, "").isBlank()) {
            properties.setProperty(string, "newbie");
            TagOverhaul149.saveData();
        }
    }

    private static void ensureOnlineDefaults() throws Throwable {
        Class<?> clazz = TagOverhaul149.cls("org.bukkit.Bukkit");
        Object object = TagOverhaul149.staticCall(clazz, "getOnlinePlayers", new Object[0]);
        if (object instanceof Collection) {
            Collection collection = (Collection)object;
            boolean bl = false;
            Properties properties = TagOverhaul149.data();
            for (Object e : collection) {
                String string = "tag." + TagOverhaul149.uuid(e);
                if (properties.containsKey(string) && !properties.getProperty(string, "").isBlank()) continue;
                properties.setProperty(string, "newbie");
                bl = true;
            }
            if (bl) {
                TagOverhaul149.saveData();
            }
        }
    }

    public static void onClick(Object object) throws Throwable {
        Object object2 = TagOverhaul149.call0(object, "getView");
        if (object2 == null || !TagOverhaul149.isTagTitle(String.valueOf(TagOverhaul149.call0(object2, "getTitle")))) {
            return;
        }
        TagOverhaul149.callCompatible(object, "setCancelled", true);
        Object object3 = TagOverhaul149.call0(object, "getWhoClicked");
        if (!TagOverhaul149.isPlayer(object3)) {
            return;
        }
        int n = ((Number)TagOverhaul149.call0(object, "getRawSlot")).intValue();
        GuiState guiState = STATES.get(TagOverhaul149.uuid(object3));
        if (guiState == null) {
            return;
        }
        if (n == 45 && guiState.page > 0) {
            TagOverhaul149.later(() -> TagOverhaul149.safeOpen(object3, guiState.page - 1));
            return;
        }
        if (n == 53 && guiState.page + 1 < guiState.pages) {
            TagOverhaul149.later(() -> TagOverhaul149.safeOpen(object3, guiState.page + 1));
            return;
        }
        if (n == 49) {
            TagOverhaul149.setCurrent(object3, "newbie");
            TagOverhaul149.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Tag \u00a78\u2022 \u00a77[Newbie] \u00a7fis nu actief.");
            TagOverhaul149.later(() -> TagOverhaul149.safeOpen(object3, guiState.page));
            return;
        }
        String string = guiState.slots.get(n);
        if (string == null) {
            return;
        }
        Object object4 = TagOverhaul149.tags().get(string);
        if (object4 == null) {
            return;
        }
        if (!TagOverhaul149.unlocked(object4, object3)) {
            TagOverhaul149.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTag locked \u00a78\u2022 \u00a77" + TagOverhaul149.tagRequirement(object4));
            return;
        }
        String string2 = TagOverhaul149.current(object3);
        if (string.equals(string2) && !string.equals("newbie")) {
            TagOverhaul149.setCurrent(object3, "newbie");
            TagOverhaul149.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Tag \u00a78\u2022 \u00a77[Newbie] \u00a7fis nu actief.");
        } else {
            TagOverhaul149.setCurrent(object3, string);
            TagOverhaul149.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Tag \u00a78\u2022 " + TagOverhaul149.tagColor(object4) + "[" + TagOverhaul149.tagLabel(object4) + "] \u00a7fis nu actief.");
        }
        TagOverhaul149.later(() -> TagOverhaul149.safeOpen(object3, guiState.page));
    }

    private static void onDrag(Object object) throws Throwable {
        Object object2 = TagOverhaul149.call0(object, "getView");
        if (object2 != null && TagOverhaul149.isTagTitle(String.valueOf(TagOverhaul149.call0(object2, "getTitle")))) {
            TagOverhaul149.callCompatible(object, "setCancelled", true);
        }
    }

    private static boolean isTagTitle(String string) {
        String string2 = TagOverhaul149.strip(string);
        return string2.contains("OnzeSMP") && string2.contains("Tags");
    }

    private static void safeOpen(Object object, int n) {
        try {
            TagOverhaul149.openGui(object, n);
        }
        catch (Throwable throwable) {
            TagOverhaul149.log("Kon Tag GUI niet openen: " + TagOverhaul149.root(throwable), true);
        }
    }

    private static void openGui(Object object, int n) throws Throwable {
        ArrayList<Object> arrayList = new ArrayList<Object>(TagOverhaul149.tags().values());
        int n2 = CONTENT_SLOTS.length;
        int n3 = Math.max(1, (arrayList.size() + n2 - 1) / n2);
        int n4 = Math.max(0, Math.min(n, n3 - 1));
        String string = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fTags \u00a77(" + (n4 + 1) + "/" + n3 + ")";
        Object object2 = TagOverhaul149.createInventory(54, string);
        Object object3 = TagOverhaul149.item("LIGHT_BLUE_STAINED_GLASS_PANE", "\u00a7b", Collections.emptyList());
        Object object4 = TagOverhaul149.item("CYAN_STAINED_GLASS_PANE", "\u00a73", Collections.emptyList());
        for (int string3 : new int[]{0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 46, 47, 48, 50, 51, 52}) {
            TagOverhaul149.setItem(object2, string3, string3 % 2 == 0 ? object3 : object4);
        }
        String string2 = TagOverhaul149.current(object);
        Object object5 = TagOverhaul149.tags().get(string2);
        String string3 = object5 == null ? "Newbie" : TagOverhaul149.tagLabel(object5);
        String string4 = object5 == null ? "\u00a77" : TagOverhaul149.tagColor(object5);
        TagOverhaul149.setItem(object2, 4, TagOverhaul149.item("NETHER_STAR", "\u00a7b\u00a7lOnzeSMP \u00a7fTags", Arrays.asList("\u00a77Kies een tag die voor je naam komt.", "", "\u00a77Actief: " + string4 + "[" + string3 + "]", "\u00a77Unlocked: \u00a7f" + TagOverhaul149.unlockedCount(arrayList, object) + "\u00a78/\u00a7f" + arrayList.size(), "\u00a77Pagina: \u00a7f" + (n4 + 1) + "\u00a78/\u00a7f" + n3)));
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n5 = n4 * n2;
        for (int i = 0; i < n2 && n5 + i < arrayList.size(); ++i) {
            Object e = arrayList.get(n5 + i);
            int n6 = CONTENT_SLOTS[i];
            String string5 = TagOverhaul149.tagId(e);
            String string6 = TagOverhaul149.tagLabel(e);
            String string7 = TagOverhaul149.tagColor(e);
            String string8 = TagOverhaul149.tagRequirement(e);
            boolean bl = TagOverhaul149.unlocked(e, object);
            boolean bl2 = string5.equals(string2);
            String string9 = bl2 ? "LIME_DYE" : (bl ? TagOverhaul149.iconFor(TagOverhaul149.tagType(e)) : "GRAY_DYE");
            ArrayList<String> arrayList2 = new ArrayList<String>();
            if (bl2) {
                arrayList2.add("\u00a7a\u2714 ACTIEF");
                arrayList2.add(string5.equals("newbie") ? "\u00a77Dit is je standaard tag." : "\u00a77Klik om te unequippen.");
            } else if (bl) {
                arrayList2.add("\u00a7a\u2714 UNLOCKED");
                arrayList2.add("\u00a7e\u279c Klik om te equippen");
            } else {
                arrayList2.add("\u00a7c\u2716 LOCKED");
                arrayList2.add("\u00a77" + string8);
            }
            arrayList2.add("");
            arrayList2.add("\u00a78ID: " + string5);
            TagOverhaul149.setItem(object2, n6, TagOverhaul149.item(string9, string7 + "\u00a7l[" + string6 + "]", arrayList2));
            hashMap.put(n6, string5);
        }
        if (n4 > 0) {
            TagOverhaul149.setItem(object2, 45, TagOverhaul149.item("ARROW", "\u00a7b\u00a7l\u2190 Vorige pagina", List.of("\u00a77Pagina " + n4)));
        } else {
            TagOverhaul149.setItem(object2, 45, TagOverhaul149.item("GRAY_STAINED_GLASS_PANE", "\u00a78Geen vorige pagina", Collections.emptyList()));
        }
        TagOverhaul149.setItem(object2, 49, TagOverhaul149.item("NAME_TAG", "\u00a77\u00a7lReset naar Newbie", Arrays.asList("\u00a77Unequip je huidige tag.", "\u00a7e\u279c Klik om \u00a77[Newbie] \u00a7ete gebruiken")));
        if (n4 + 1 < n3) {
            TagOverhaul149.setItem(object2, 53, TagOverhaul149.item("ARROW", "\u00a7b\u00a7lVolgende pagina \u2192", List.of("\u00a77Pagina " + (n4 + 2))));
        } else {
            TagOverhaul149.setItem(object2, 53, TagOverhaul149.item("GRAY_STAINED_GLASS_PANE", "\u00a78Geen volgende pagina", Collections.emptyList()));
        }
        STATES.put(TagOverhaul149.uuid(object), new GuiState(n4, n3, hashMap));
        TagOverhaul149.callCompatible(object, "openInventory", object2);
        TagOverhaul149.play(object, "ui.button.click", 0.7f, 1.25f);
    }

    private static int unlockedCount(List<Object> list, Object object) {
        int n = 0;
        for (Object object2 : list) {
            try {
                if (!TagOverhaul149.unlocked(object2, object)) continue;
                ++n;
            }
            catch (Throwable throwable) {}
        }
        return n;
    }

    private static String iconFor(String string) {
        if (string == null) {
            return "NAME_TAG";
        }
        if (string.equals("play")) {
            return "CLOCK";
        }
        if (string.equals("pkills")) {
            return "IRON_SWORD";
        }
        if (string.equals("mkills")) {
            return "SKELETON_SKULL";
        }
        if (string.equals("raids")) {
            return "OMINOUS_BOTTLE";
        }
        if (string.equals("fish")) {
            return "FISHING_ROD";
        }
        if (string.equals("breed")) {
            return "WHEAT";
        }
        if (string.equals("jump")) {
            return "RABBIT_FOOT";
        }
        if (string.equals("walk")) {
            return "LEATHER_BOOTS";
        }
        if (string.equals("sprint")) {
            return "SUGAR";
        }
        if (string.equals("swim")) {
            return "HEART_OF_THE_SEA";
        }
        if (string.equals("trade")) {
            return "EMERALD";
        }
        if (string.equals("money")) {
            return "GOLD_INGOT";
        }
        if (string.equals("gems")) {
            return "AMETHYST_SHARD";
        }
        if (string.equals("claims")) {
            return "GOLDEN_SHOVEL";
        }
        if (string.equals("messages")) {
            return "PAPER";
        }
        if (string.startsWith("group:") || string.startsWith("perm:")) {
            return "NETHER_STAR";
        }
        return "NAME_TAG";
    }

    private static Map<String, Object> tags() throws Throwable {
        Field field = TagOverhaul149.spClass().getDeclaredField("TAGS");
        field.setAccessible(true);
        Map map = (Map)field.get(null);
        return map;
    }

    private static Properties data() throws Throwable {
        Field field = TagOverhaul149.spClass().getDeclaredField("DATA");
        field.setAccessible(true);
        return (Properties)field.get(null);
    }

    private static boolean unlocked(Object object, Object object2) throws Throwable {
        Method method = TagOverhaul149.spClass().getDeclaredMethod("unlocked", object.getClass(), Object.class);
        method.setAccessible(true);
        return (Boolean)method.invoke(null, object, object2);
    }

    private static void saveData() {
        try {
            Method method = TagOverhaul149.spClass().getDeclaredMethod("saveAsync", new Class[0]);
            method.setAccessible(true);
            method.invoke(null, new Object[0]);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String current(Object object) throws Throwable {
        return TagOverhaul149.data().getProperty("tag." + TagOverhaul149.uuid(object), "newbie");
    }

    private static void setCurrent(Object object, String string) throws Throwable {
        TagOverhaul149.data().setProperty("tag." + TagOverhaul149.uuid(object), string);
        TagOverhaul149.saveData();
    }

    private static String tagId(Object object) throws Throwable {
        return String.valueOf(TagOverhaul149.call0(object, "id"));
    }

    private static String tagLabel(Object object) throws Throwable {
        return String.valueOf(TagOverhaul149.call0(object, "label"));
    }

    private static String tagColor(Object object) throws Throwable {
        return String.valueOf(TagOverhaul149.call0(object, "color"));
    }

    private static String tagRequirement(Object object) throws Throwable {
        return String.valueOf(TagOverhaul149.call0(object, "requirement"));
    }

    private static String tagType(Object object) throws Throwable {
        return String.valueOf(TagOverhaul149.call0(object, "type"));
    }

    private static Class<?> spClass() throws ClassNotFoundException {
        return Class.forName("onzesmp.plugin.extra.SurvivalPlus148", true, plugin.getClass().getClassLoader());
    }

    private static Object createInventory(int n, String string) throws Throwable {
        TagGuiHolder151 tagGuiHolder151 = new TagGuiHolder151();
        Inventory inventory = Bukkit.createInventory((InventoryHolder)tagGuiHolder151, (int)n, (String)string);
        tagGuiHolder151.setInventory(inventory);
        return inventory;
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        Class<?> clazz = TagOverhaul149.cls("org.bukkit.Material");
        Object obj = Enum.valueOf((Class)clazz, string);
        Class<?> clazz2 = TagOverhaul149.cls("org.bukkit.inventory.ItemStack");
        Object obj2 = clazz2.getConstructor(clazz).newInstance(obj);
        Object object = TagOverhaul149.call0(obj2, "getItemMeta");
        if (object != null) {
            Class<?> clazz3 = TagOverhaul149.cls("org.bukkit.inventory.meta.ItemMeta");
            clazz3.getMethod("setDisplayName", String.class).invoke(object, string2);
            try {
                clazz3.getMethod("setLore", List.class).invoke(object, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            clazz2.getMethod("setItemMeta", clazz3).invoke(obj2, object);
        }
        return obj2;
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        TagOverhaul149.callCompatible(object, "setItem", n, object2);
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = TagOverhaul149.call0(object, "getLocation");
            TagOverhaul149.callCompatible(object, "playSound", object2, string, Float.valueOf(f), Float.valueOf(f2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void later(Runnable runnable) {
        try {
            Object object = TagOverhaul149.call0(TagOverhaul149.call0(plugin, "getServer"), "getScheduler");
            Class<?> clazz = TagOverhaul149.cls("org.bukkit.plugin.Plugin");
            Method method = object.getClass().getMethod("runTask", clazz, Runnable.class);
            method.invoke(object, plugin, runnable);
        }
        catch (Throwable throwable) {
            runnable.run();
        }
    }

    private static Object getCommand(String string) throws Throwable {
        return TagOverhaul149.callCompatible(plugin, "getCommand", string);
    }

    private static boolean isPlayer(Object object) {
        try {
            return TagOverhaul149.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String uuid(Object object) throws Throwable {
        return String.valueOf(TagOverhaul149.call0(object, "getUniqueId"));
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            TagOverhaul149.callCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object call0(Object object, String string) throws Throwable {
        Method method = object.getClass().getMethod(string, new Class[0]);
        return TagOverhaul149.unwrap(method, object, new Object[0]);
    }

    private static Object callExact(Object object, String string, Class<?>[] classArray, Object[] objectArray) throws Throwable {
        Method method = object.getClass().getMethod(string, classArray);
        return TagOverhaul149.unwrap(method, object, objectArray);
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        IllegalArgumentException illegalArgumentException = null;
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !TagOverhaul149.compatible(method.getParameterTypes(), objectArray)) continue;
            try {
                return TagOverhaul149.unwrap(method, object, objectArray);
            }
            catch (IllegalArgumentException illegalArgumentException2) {
                illegalArgumentException = illegalArgumentException2;
            }
        }
        if (illegalArgumentException != null) {
            throw illegalArgumentException;
        }
        throw new NoSuchMethodException(object.getClass().getName() + "." + string);
    }

    private static Object staticCall(Class<?> clazz, String string, Object ... objectArray) throws Throwable {
        IllegalArgumentException illegalArgumentException = null;
        for (Method method : clazz.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals(string) || method.getParameterCount() != objectArray.length || !TagOverhaul149.compatible(method.getParameterTypes(), objectArray)) continue;
            try {
                return TagOverhaul149.unwrap(method, null, objectArray);
            }
            catch (IllegalArgumentException illegalArgumentException2) {
                illegalArgumentException = illegalArgumentException2;
            }
        }
        if (illegalArgumentException != null) {
            throw illegalArgumentException;
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !TagOverhaul149.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass()))) continue;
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

    private static Object unwrap(Method method, Object object, Object[] objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = TagOverhaul149.call0(plugin, "getLogger");
            TagOverhaul149.callCompatible(object, bl ? "warning" : "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static /* synthetic */ Object lambda$registerEvents$3(Object object, Method method, Object[] objectArray) throws Throwable {
        if (!method.getName().equals("execute") || objectArray == null || objectArray.length < 2) {
            return null;
        }
        Object object2 = objectArray[1];
        String string = object2.getClass().getSimpleName();
        try {
            if (string.equals("InventoryClickEvent")) {
                TagOverhaul149.onClick(object2);
            } else if (string.equals("InventoryDragEvent")) {
                TagOverhaul149.onDrag(object2);
            } else if (string.equals("PlayerJoinEvent")) {
                TagOverhaul149.onJoin(object2);
            }
        }
        catch (Throwable throwable) {
            TagOverhaul149.log("Tag event fout: " + TagOverhaul149.root(throwable), true);
        }
        return null;
    }

    private static /* synthetic */ Object lambda$registerEvents$2(Object object, Method method, Object[] objectArray) throws Throwable {
        return null;
    }

    static {
        KEEP = new ArrayList<Object>();
        STATES = new ConcurrentHashMap<String, GuiState>();
        CONTENT_SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
    }

    private record GuiState(int page, int pages, Map<Integer, String> slots) {
    }
}

