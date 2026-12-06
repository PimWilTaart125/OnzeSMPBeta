/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.invoke.CallSite;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import onzesmp.plugin.extra.SafeInvoke162;
import onzesmp.plugin.extra.SmartSpawnerBridge174;
import onzesmp.plugin.update.Theme196;

public final class ReleaseExpansion163 {
    private static final List<Object> KEEP = new ArrayList<Object>();
    private static final Map<String, Long> COMBAT = new ConcurrentHashMap<String, Long>();
    private static final Map<String, Long> NOTICE = new ConcurrentHashMap<String, Long>();
    private static final Set<String> TEAM_CHAT = ConcurrentHashMap.newKeySet();
    private static final Set<String> SPAWNER_BUY_LOCK = ConcurrentHashMap.newKeySet();
    private static final Object IO_LOCK = new Object();
    private static Object plugin;
    private static Object oldEventExecutor;
    private static Object oldEventCompleter;
    private static Properties event;
    private static Properties pvp;
    private static Properties teams;
    private static File eventFile;
    private static File pvpFile;
    private static File teamsFile;
    private static volatile boolean initialized;
    private static final List<String> EVENT_SUBS;
    private static final List<String> TEAM_SUBS;

    private ReleaseExpansion163() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            ReleaseExpansion163.loadFiles();
            ReleaseExpansion163.wrapEventCommand();
            ReleaseExpansion163.hookCommand("pvp", ReleaseExpansion163::cmdPvp, ReleaseExpansion163::tabPvp);
            ReleaseExpansion163.hookCommand("team", ReleaseExpansion163::cmdTeam, ReleaseExpansion163::tabTeam);
            ReleaseExpansion163.registerProtectionEvents();
            ReleaseExpansion163.info("Event/PvP/Team uitbreiding 1.13.43 geladen.");
        }
        catch (Throwable throwable) {
            ReleaseExpansion163.error("ReleaseExpansion163 kon niet volledig laden", throwable);
        }
    }

    public static void buySilkSpawnerPurchase(Object object) {
        SmartSpawnerBridge174.buy(object);
    }

    private static long spawnerGemPrice(String string) throws Throwable {
        Class<?> clazz = ReleaseExpansion163.cls("onzesmp.plugin.extra.ReleaseSystems160");
        Method method = clazz.getDeclaredMethod("def", String.class);
        method.setAccessible(true);
        Object object = method.invoke(null, string);
        Field field = object.getClass().getDeclaredField("gemPrice");
        field.setAccessible(true);
        return ((Number)field.get(object)).longValue();
    }

    private static String silkMob(String string) {
        return switch (ReleaseExpansion163.norm(string)) {
            case "zombie" -> "zombie";
            case "spider" -> "spider";
            case "creeper" -> "creeper";
            case "iron_golem" -> "iron_golem";
            case "breeze" -> "breeze";
            case "skeleton" -> "skeleton";
            default -> null;
        };
    }

    private static void wrapEventCommand() throws Throwable {
        Object object2 = ReleaseExpansion163.call(plugin, "getCommand", "event");
        if (object2 == null) {
            throw new IllegalStateException("/event ontbreekt in plugin.yml");
        }
        oldEventExecutor = ReleaseExpansion163.call(object2, "getExecutor", new Object[0]);
        try {
            oldEventCompleter = ReleaseExpansion163.call(object2, "getTabCompleter", new Object[0]);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        ReleaseExpansion163.setExecutor(object2, (object, stringArray) -> ReleaseExpansion163.cmdEvent(object, stringArray));
        ReleaseExpansion163.setCompleter(object2, ReleaseExpansion163::tabEvent);
    }

    private static void hookCommand(String string, Cmd cmd, Tabs tabs) throws Throwable {
        Object object = ReleaseExpansion163.call(plugin, "getCommand", string);
        if (object == null) {
            throw new IllegalStateException("/" + string + " ontbreekt in plugin.yml");
        }
        ReleaseExpansion163.setExecutor(object, cmd);
        if (tabs != null) {
            ReleaseExpansion163.setCompleter(object, tabs);
        }
    }

    private static void setExecutor(Object object2, Cmd cmd) throws Throwable {
        Class<?> clazz = ReleaseExpansion163.cls("org.bukkit.command.CommandExecutor");
        Object object3 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getName().equals("onCommand")) {
                try {
                    return cmd.run(objectArray[0], (String[])objectArray[3]);
                }
                catch (Throwable throwable) {
                    ReleaseExpansion163.error("Commandfout", ReleaseExpansion163.unwrap(throwable));
                    ReleaseExpansion163.send(objectArray[0], "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cEr ging iets mis. Bekijk de console.");
                    return true;
                }
            }
            return ReleaseExpansion163.objectMethod(object, method, objectArray);
        });
        KEEP.add(object3);
        ReleaseExpansion163.call(object2, "setExecutor", object3);
    }

    private static void setCompleter(Object object2, Tabs tabs) throws Throwable {
        Class<?> clazz = ReleaseExpansion163.cls("org.bukkit.command.TabCompleter");
        Object object3 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getName().equals("onTabComplete")) {
                try {
                    return tabs.run(objectArray[0], (String[])objectArray[3]);
                }
                catch (Throwable throwable) {
                    return Collections.emptyList();
                }
            }
            return ReleaseExpansion163.objectMethod(object, method, objectArray);
        });
        KEEP.add(object3);
        ReleaseExpansion163.call(object2, "setTabCompleter", object3);
    }

    private static boolean cmdEvent(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length == 0) {
            return ReleaseExpansion163.delegateEvent(object, stringArray);
        }
        String string = ReleaseExpansion163.norm(stringArray[0]);
        if (string.equals("join")) {
            if (!ReleaseExpansion163.bool(event, "event.open", true)) {
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cHet event is momenteel gesloten voor nieuwe deelnemers.");
                return true;
            }
            return ReleaseExpansion163.delegateEvent(object, stringArray);
        }
        if (Set.of("leave", "status", "setspawn", "start", "stop").contains(string)) {
            return ReleaseExpansion163.delegateEvent(object, stringArray);
        }
        if (string.equals("help") || string.equals("menu")) {
            ReleaseExpansion163.eventHelp(object);
            return true;
        }
        if (!ReleaseExpansion163.eventAdmin(object)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe hebt geen toestemming voor eventbeheer.");
            return true;
        }
        switch (string) {
            case "countdown": {
                ReleaseExpansion163.eventCountdown(object, stringArray);
                break;
            }
            case "prot": 
            case "setprot": {
                ReleaseExpansion163.eventProt(object, stringArray);
                break;
            }
            case "pos1": {
                ReleaseExpansion163.setEventPos(object, 1);
                break;
            }
            case "pos2": {
                ReleaseExpansion163.setEventPos(object, 2);
                break;
            }
            case "pvp": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "pvp", "PvP");
                break;
            }
            case "build": {
                boolean bl = ReleaseExpansion163.readOnOff(object, stringArray, "build");
                if (stringArray.length < 2) break;
                ReleaseExpansion163.setFlag("build", bl);
                ReleaseExpansion163.setFlag("break", bl);
                ReleaseExpansion163.setFlag("place", bl);
                ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7eEvent Build \u00a77staat nu " + ReleaseExpansion163.onOff(bl) + "\u00a77.");
                break;
            }
            case "break": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "break", "Blokken breken");
                break;
            }
            case "place": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "place", "Blokken plaatsen");
                break;
            }
            case "interact": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "interact", "Interactie");
                break;
            }
            case "damage": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "damage", "Schade");
                break;
            }
            case "mobdamage": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "mobdamage", "Mob-schade");
                break;
            }
            case "mobs": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "mobs", "Mob spawning");
                break;
            }
            case "explosions": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "explosions", "Explosies");
                break;
            }
            case "fire": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "fire", "Vuur");
                break;
            }
            case "hunger": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "hunger", "Honger");
                break;
            }
            case "falldamage": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "falldamage", "Valschade");
                break;
            }
            case "projectiles": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "projectiles", "Projectielen");
                break;
            }
            case "pearls": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "pearls", "Ender Pearls");
                break;
            }
            case "chorus": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "chorus", "Chorus Fruit");
                break;
            }
            case "drop": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "drop", "Items droppen");
                break;
            }
            case "pickup": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "pickup", "Items oppakken");
                break;
            }
            case "buckets": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "buckets", "Buckets");
                break;
            }
            case "doors": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "doors", "Deuren");
                break;
            }
            case "containers": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "containers", "Containers");
                break;
            }
            case "commands": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "commands", "Commands");
                break;
            }
            case "chat": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "chat", "Chat");
                break;
            }
            case "keepinventory": {
                ReleaseExpansion163.setFlagCommand(object, stringArray, "keepinventory", "Keep Inventory");
                break;
            }
            case "weather": {
                ReleaseExpansion163.eventWeather(object, stringArray);
                break;
            }
            case "time": {
                ReleaseExpansion163.eventTime(object, stringArray);
                break;
            }
            case "heal": {
                ReleaseExpansion163.eventHealFeed(object, stringArray, true);
                break;
            }
            case "feed": {
                ReleaseExpansion163.eventHealFeed(object, stringArray, false);
                break;
            }
            case "cleareffects": {
                ReleaseExpansion163.eventClearEffects(object, stringArray);
                break;
            }
            case "gamemode": {
                ReleaseExpansion163.eventGamemode(object, stringArray);
                break;
            }
            case "tpall": {
                ReleaseExpansion163.eventTpAll(object);
                break;
            }
            case "kick": {
                ReleaseExpansion163.eventKick(object, stringArray);
                break;
            }
            case "open": {
                event.setProperty("event.open", "true");
                ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
                ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aHet event is geopend.");
                break;
            }
            case "close": {
                event.setProperty("event.open", "false");
                ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
                ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cHet event is gesloten voor nieuwe deelnemers.");
                break;
            }
            case "announce": {
                ReleaseExpansion163.eventAnnounce(object, stringArray, false);
                break;
            }
            case "title": {
                ReleaseExpansion163.eventAnnounce(object, stringArray, true);
                break;
            }
            case "sound": {
                ReleaseExpansion163.eventSound(object, stringArray);
                break;
            }
            case "rewardmoney": {
                ReleaseExpansion163.eventReward(object, stringArray, true);
                break;
            }
            case "rewardgems": {
                ReleaseExpansion163.eventReward(object, stringArray, false);
                break;
            }
            case "players": 
            case "list": {
                ReleaseExpansion163.listEventPlayers(object);
                break;
            }
            case "flags": {
                ReleaseExpansion163.eventFlags(object);
                break;
            }
            case "resetflags": {
                ReleaseExpansion163.defaultsEventFlags(true);
                ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEvent-flags zijn gereset.");
                break;
            }
            case "save": {
                ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEventinstellingen opgeslagen.");
                break;
            }
            case "reload": {
                event = ReleaseExpansion163.load(eventFile);
                ReleaseExpansion163.defaultsEventFlags(false);
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEventinstellingen herladen.");
                break;
            }
            case "center": {
                ReleaseExpansion163.eventCenter(object);
                break;
            }
            case "size": {
                ReleaseExpansion163.eventSize(object);
                break;
            }
            default: {
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOnbekend event-subcommand. Gebruik \u00a7f/event help\u00a7c.");
            }
        }
        return true;
    }

    private static boolean delegateEvent(Object object, String[] stringArray) throws Throwable {
        if (oldEventExecutor == null) {
            return true;
        }
        Object object2 = ReleaseExpansion163.call(plugin, "getCommand", "event");
        Method method = ReleaseExpansion163.findCompatible(oldEventExecutor.getClass(), "onCommand", object, object2, "event", stringArray);
        method.setAccessible(true);
        Object object3 = method.invoke(oldEventExecutor, object, object2, "event", stringArray);
        return !(object3 instanceof Boolean) || (Boolean)object3 != false;
    }

    private static void eventHelp(Object object) {
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fEvent Commands \u00a77(50+ tools)");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7fjoin, leave, status, start, stop, setspawn, countdown");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7fprot, pos1, pos2, pvp, build, break, place, interact");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7fdamage, mobdamage, mobs, explosions, fire, hunger, falldamage");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7fprojectiles, pearls, chorus, drop, pickup, buckets, doors, containers");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7fcommands, chat, keepinventory, weather, time, heal, feed, cleareffects");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7fgamemode, tpall, kick, open, close, announce, title, sound");
        ReleaseExpansion163.send(object, "\u00a77/event \u00a7frewardmoney, rewardgems, players, flags, resetflags, save, reload, center, size");
    }

    private static void eventCountdown(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event countdown <seconden> [bericht]");
            return;
        }
        int n = ReleaseExpansion163.clampInt(stringArray[1], 1, 300, -1);
        if (n < 0) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldig aantal seconden.");
            return;
        }
        String string = stringArray.length > 2 ? ReleaseExpansion163.join(stringArray, 2) : "EVENT START";
        for (int i = 0; i <= n; ++i) {
            int n2 = n - i;
            String string2 = string;
            ReleaseExpansion163.schedule(() -> {
                if (n2 > 0) {
                    ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7e" + string2 + " \u00a77start over \u00a7f" + n2 + "\u00a77 seconden.");
                    for (Object obj : ReleaseExpansion163.online()) {
                        ReleaseExpansion163.title(obj, "\u00a7b" + n2, "\u00a7f" + string2, 0, 20, 5);
                    }
                } else {
                    ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a" + string2 + "!");
                    for (Object obj : ReleaseExpansion163.online()) {
                        ReleaseExpansion163.title(obj, "\u00a7a\u00a7lSTART!", "\u00a7f" + string2, 0, 30, 10);
                    }
                }
            }, (long)i * 20L);
        }
    }

    private static void eventProt(Object object, String[] stringArray) throws Throwable {
        Object object2;
        if (!ReleaseExpansion163.isPlayer(object)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAlleen spelers kunnen EventProtect instellen.");
            return;
        }
        if (stringArray.length >= 2) {
            object2 = ReleaseExpansion163.norm(stringArray[1]);
            if (((String)object2).equals("delete") || ((String)object2).equals("remove")) {
                ReleaseExpansion163.clearRegion();
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEventProtect verwijderd.");
                return;
            }
            if (((String)object2).equals("info")) {
                ReleaseExpansion163.eventSize(object);
                return;
            }
            if (((String)object2).equals("pos1")) {
                ReleaseExpansion163.setEventPos(object, 1);
                return;
            }
            if (((String)object2).equals("pos2")) {
                ReleaseExpansion163.setEventPos(object, 2);
                return;
            }
        }
        object2 = ReleaseExpansion163.item("GOLDEN_AXE", "\u00a7b\u00a7lOnzeSMP EventProtect", List.of("\u00a77Linksklik: hoek 1", "\u00a77Rechtsklik: hoek 2", "", "\u00a7eAlleen voor eventbeheer"));
        Object object3 = ReleaseExpansion163.call(object, "getInventory", new Object[0]);
        ReleaseExpansion163.call(object3, "addItem", ReleaseExpansion163.itemStackArray(object2));
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEventProtect-bijl gekregen. \u00a77Selecteer hoek 1 en 2.");
    }

    private static void setEventPos(Object object, int n) throws Throwable {
        if (!ReleaseExpansion163.isPlayer(object)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAlleen spelers.");
            return;
        }
        Object object2 = ReleaseExpansion163.call(object, "getLocation", new Object[0]);
        ReleaseExpansion163.savePos(n, object2);
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEvent hoek " + n + " ingesteld op \u00a7f" + ReleaseExpansion163.locText(object2) + "\u00a7a.");
    }

    private static boolean readOnOff(Object object, String[] stringArray, String string) {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77" + string + " staat " + ReleaseExpansion163.onOff(ReleaseExpansion163.flag(string)) + "\u00a77. Gebruik \u00a7fon/off\u00a77.");
            return ReleaseExpansion163.flag(string);
        }
        String string2 = ReleaseExpansion163.norm(stringArray[1]);
        if (!(string2.equals("on") || string2.equals("off") || string2.equals("aan") || string2.equals("uit"))) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cGebruik on/off.");
            return ReleaseExpansion163.flag(string);
        }
        return string2.equals("on") || string2.equals("aan");
    }

    private static void setFlagCommand(Object object, String[] stringArray, String string, String string2) {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77" + string2 + " staat " + ReleaseExpansion163.onOff(ReleaseExpansion163.flag(string)) + "\u00a77.");
            return;
        }
        boolean bl = ReleaseExpansion163.readOnOff(object, stringArray, string);
        ReleaseExpansion163.setFlag(string, bl);
        ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7eEvent " + string2 + " \u00a77staat nu " + ReleaseExpansion163.onOff(bl) + "\u00a77.");
    }

    private static void eventWeather(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event weather <clear|rain|thunder>");
            return;
        }
        Object object2 = ReleaseExpansion163.eventWorld();
        if (object2 == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cEventwereld niet gevonden.");
            return;
        }
        String string = ReleaseExpansion163.norm(stringArray[1]);
        ReleaseExpansion163.call(object2, "setStorm", !string.equals("clear"));
        ReleaseExpansion163.call(object2, "setThundering", string.equals("thunder"));
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEventweer aangepast naar \u00a7f" + string + "\u00a7a.");
    }

    private static void eventTime(Object object, String[] stringArray) throws Throwable {
        long l;
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event time <day|noon|night|midnight>");
            return;
        }
        switch (ReleaseExpansion163.norm(stringArray[1])) {
            case "day": {
                l = 1000L;
                break;
            }
            case "noon": {
                l = 6000L;
                break;
            }
            case "night": {
                l = 13000L;
                break;
            }
            case "midnight": {
                l = 18000L;
                break;
            }
            default: {
                l = -1L;
            }
        }
        if (l < 0L) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldige tijd.");
            return;
        }
        Object object2 = ReleaseExpansion163.eventWorld();
        if (object2 != null) {
            ReleaseExpansion163.call(object2, "setTime", l);
        }
    }

    private static void eventHealFeed(Object object, String[] stringArray, boolean bl) throws Throwable {
        Collection<?> collection = ReleaseExpansion163.eventParticipants();
        for (Object obj : collection) {
            if (bl) {
                ReleaseExpansion163.call(obj, "setHealth", ((Number)ReleaseExpansion163.call(obj, "getMaxHealth", new Object[0])).doubleValue());
                continue;
            }
            ReleaseExpansion163.call(obj, "setFoodLevel", 20);
            ReleaseExpansion163.call(obj, "setSaturation", Float.valueOf(20.0f));
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a" + (bl ? "Heal" : "Food") + " toegepast op \u00a7f" + collection.size() + "\u00a7a eventspelers.");
    }

    private static void eventClearEffects(Object object, String[] stringArray) throws Throwable {
        for (Object obj : ReleaseExpansion163.eventParticipants()) {
            Collection collection = (Collection)ReleaseExpansion163.call(obj, "getActivePotionEffects", new Object[0]);
            for (Object e : new ArrayList(collection)) {
                Object object2 = ReleaseExpansion163.call(e, "getType", new Object[0]);
                ReleaseExpansion163.call(obj, "removePotionEffect", object2);
            }
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aPotion effects van eventspelers verwijderd.");
    }

    private static void eventGamemode(Object object, String[] stringArray) throws Throwable {
        String string;
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event gamemode <survival|adventure>");
            return;
        }
        String string2 = ReleaseExpansion163.norm(stringArray[1]);
        string = string2.equals("adventure") ? "ADVENTURE" : (string2.equals("survival") ? "SURVIVAL" : null);
        if (string == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAlleen survival/adventure.");
            return;
        }
        Object object2 = ReleaseExpansion163.enumVal("org.bukkit.GameMode", string);
        for (Object obj : ReleaseExpansion163.eventParticipants()) {
            ReleaseExpansion163.call(obj, "setGameMode", object2);
        }
    }

    private static void eventTpAll(Object object) throws Throwable {
        Object object2 = ReleaseExpansion163.eventSpawn();
        if (object2 == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cEventspawn ontbreekt.");
            return;
        }
        for (Object obj : ReleaseExpansion163.eventParticipants()) {
            ReleaseExpansion163.call(obj, "teleport", object2);
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aEventspelers geteleporteerd.");
    }

    private static void eventKick(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event kick <speler>");
            return;
        }
        Object object2 = ReleaseExpansion163.playerExact(stringArray[1]);
        if (object2 == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSpeler niet online.");
            return;
        }
        Object object3 = ReleaseExpansion163.field(plugin, "eventManager");
        ReleaseExpansion163.call(object3, "leave", object2);
        ReleaseExpansion163.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe bent uit het event verwijderd.");
    }

    private static void eventAnnounce(Object object, String[] stringArray, boolean bl) throws Throwable {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cGeef een bericht op.");
            return;
        }
        String string = ReleaseExpansion163.join(stringArray, 1);
        if (bl) {
            for (Object obj : ReleaseExpansion163.online()) {
                ReleaseExpansion163.title(obj, "\u00a7b\u00a7lEVENT", "\u00a7f" + string, 5, 50, 10);
            }
        } else {
            ReleaseExpansion163.broadcast("\u00a7b\u00a7lEVENT \u00a78\u00bb \u00a7f" + string);
        }
    }

    private static void eventSound(Object object, String[] stringArray) {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event sound <sound>");
            return;
        }
        for (Object obj : ReleaseExpansion163.online()) {
            ReleaseExpansion163.play(obj, stringArray[1].toLowerCase(Locale.ROOT), 1.0f, 1.0f);
        }
    }

    private static void eventReward(Object object, String[] stringArray, boolean bl) throws Throwable {
        double d;
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/event " + (bl ? "rewardmoney" : "rewardgems") + " <aantal>");
            return;
        }
        try {
            d = Double.parseDouble(stringArray[1]);
        }
        catch (Exception exception) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldig bedrag.");
            return;
        }
        if (d <= 0.0 || d > 1.0E8) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldig bedrag.");
            return;
        }
        Object object2 = ReleaseExpansion163.field(plugin, "economyManager");
        int n = 0;
        for (Object obj : ReleaseExpansion163.eventParticipants()) {
            if (bl) {
                ReleaseExpansion163.call(object2, "deposit", obj, d);
            } else {
                ReleaseExpansion163.call(object2, "addGems", obj, (long)d);
            }
            ++n;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aReward gegeven aan \u00a7f" + n + "\u00a7a eventspelers.");
    }

    private static void listEventPlayers(Object object) throws Throwable {
        Collection<?> collection = ReleaseExpansion163.eventParticipants();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fEventspelers (\u00a7b" + collection.size() + "\u00a7f): \u00a77" + String.valueOf(collection.stream().map(ReleaseExpansion163::name).toList()));
    }

    private static void eventFlags(Object object) {
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fEvent flags: \u00a77pvp=" + ReleaseExpansion163.flag("pvp") + ", build=" + ReleaseExpansion163.flag("build") + ", break=" + ReleaseExpansion163.flag("break") + ", place=" + ReleaseExpansion163.flag("place") + ", interact=" + ReleaseExpansion163.flag("interact") + ", mobs=" + ReleaseExpansion163.flag("mobs") + ", explosions=" + ReleaseExpansion163.flag("explosions") + ", fire=" + ReleaseExpansion163.flag("fire") + ", hunger=" + ReleaseExpansion163.flag("hunger") + ", keepinv=" + ReleaseExpansion163.flag("keepinventory"));
    }

    private static void eventCenter(Object object) throws Throwable {
        if (!ReleaseExpansion163.regionReady()) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cEventProtect is nog niet compleet.");
            return;
        }
        double d = (ReleaseExpansion163.dprop("p1.x") + ReleaseExpansion163.dprop("p2.x")) / 2.0;
        double d2 = (ReleaseExpansion163.dprop("p1.y") + ReleaseExpansion163.dprop("p2.y")) / 2.0;
        double d3 = (ReleaseExpansion163.dprop("p1.z") + ReleaseExpansion163.dprop("p2.z")) / 2.0;
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Midden: \u00a7f" + ReleaseExpansion163.fmt(d) + ", " + ReleaseExpansion163.fmt(d2) + ", " + ReleaseExpansion163.fmt(d3));
    }

    private static void eventSize(Object object) {
        if (!ReleaseExpansion163.regionReady()) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cEventProtect is nog niet compleet.");
            return;
        }
        int n = (int)Math.abs(ReleaseExpansion163.dprop("p1.x") - ReleaseExpansion163.dprop("p2.x")) + 1;
        int n2 = (int)Math.abs(ReleaseExpansion163.dprop("p1.y") - ReleaseExpansion163.dprop("p2.y")) + 1;
        int n3 = (int)Math.abs(ReleaseExpansion163.dprop("p1.z") - ReleaseExpansion163.dprop("p2.z")) + 1;
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77EventProtect: \u00a7f" + n + " x " + n2 + " x " + n3 + " \u00a77in \u00a7f" + event.getProperty("world", "?") + "\u00a77.");
    }

    private static boolean cmdPvp(Object object, String[] stringArray) {
        boolean bl;
        String string;
        if (!ReleaseExpansion163.isPlayer(object)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAlleen spelers kunnen /pvp gebruiken.");
            return true;
        }
        if (!ReleaseExpansion163.hasPerm(object, "onzesmp.player")) {
            return true;
        }
        String string2 = ReleaseExpansion163.uuid(object);
        boolean bl2 = ReleaseExpansion163.pvpEnabled(string2);
        string = stringArray.length == 0 ? "toggle" : ReleaseExpansion163.norm(stringArray[0]);
        if (string.equals("status")) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Jouw PvP staat " + ReleaseExpansion163.onOff(bl2) + "\u00a77.");
            return true;
        }
        switch (string) {
            case "on": 
            case "aan": {
                bl = true;
                break;
            }
            case "off": 
            case "uit": {
                bl = false;
                break;
            }
            case "toggle": {
                if (!bl2) {
                    bl = true;
                    break;
                }
                bl = false;
                break;
            }
            default: {
                bl = bl2;
            }
        }
        if (!(string.equals("on") || string.equals("aan") || string.equals("off") || string.equals("uit") || string.equals("toggle"))) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/pvp <on|off|status>");
            return true;
        }
        if (!bl) {
            long l = COMBAT.getOrDefault(string2, 0L) + 15000L;
            if (System.currentTimeMillis() < l) {
                long l2 = (l - System.currentTimeMillis() + 999L) / 1000L;
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe zit nog in combat. Wacht \u00a7f" + l2 + "s\u00a7c.");
                return true;
            }
        }
        pvp.setProperty(string2, Boolean.toString(bl));
        ReleaseExpansion163.save(pvp, pvpFile, "OnzeSMP PvP instellingen");
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77PvP staat nu " + ReleaseExpansion163.onOff(bl) + "\u00a77. \u00a78(Beide spelers moeten PvP aan hebben.)");
        return true;
    }

    private static List<String> tabPvp(Object object, String[] stringArray) {
        return stringArray.length == 1 ? ReleaseExpansion163.match(stringArray[0], List.of("on", "off", "status", "toggle")) : List.of();
    }

    private static boolean cmdTeam(Object object, String[] stringArray) throws Throwable {
        String string;
        if (!ReleaseExpansion163.isPlayer(object)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAlleen spelers kunnen teams gebruiken.");
            return true;
        }
        if (!ReleaseExpansion163.hasPerm(object, "onzesmp.player")) {
            return true;
        }
        if (stringArray.length == 0 || ReleaseExpansion163.norm(stringArray[0]).equals("help")) {
            ReleaseExpansion163.teamHelp(object);
            return true;
        }
        switch (string = (switch (string = ReleaseExpansion163.norm(stringArray[0])) {
            case "bank" -> "balance";
            case "ff" -> "friendlyfire";
            case "public" -> "open";
            case "private" -> "close";
            case "setdesc" -> "description";
            case "setmotd" -> "motd";
            case "setcolor" -> "color";
            case "settag", "prefix" -> "tag";
            case "invites" -> "requests";
            default -> string;
        })) {
            case "create": {
                ReleaseExpansion163.teamCreate(object, stringArray);
                break;
            }
            case "disband": {
                ReleaseExpansion163.teamDisband(object, false);
                break;
            }
            case "invite": {
                ReleaseExpansion163.teamInvite(object, stringArray);
                break;
            }
            case "accept": {
                ReleaseExpansion163.teamAccept(object, stringArray);
                break;
            }
            case "deny": {
                ReleaseExpansion163.teamDeny(object);
                break;
            }
            case "leave": {
                ReleaseExpansion163.teamLeave(object);
                break;
            }
            case "kick": {
                ReleaseExpansion163.teamKick(object, stringArray);
                break;
            }
            case "promote": {
                ReleaseExpansion163.teamRole(object, stringArray, true);
                break;
            }
            case "demote": {
                ReleaseExpansion163.teamRole(object, stringArray, false);
                break;
            }
            case "transfer": {
                ReleaseExpansion163.teamTransfer(object, stringArray);
                break;
            }
            case "rename": {
                ReleaseExpansion163.teamRename(object, stringArray);
                break;
            }
            case "info": {
                ReleaseExpansion163.teamInfo(object, stringArray);
                break;
            }
            case "list": {
                ReleaseExpansion163.teamList(object);
                break;
            }
            case "members": {
                ReleaseExpansion163.teamMembers(object, false);
                break;
            }
            case "online": {
                ReleaseExpansion163.teamMembers(object, true);
                break;
            }
            case "sethome": {
                ReleaseExpansion163.teamSetHome(object);
                break;
            }
            case "home": {
                ReleaseExpansion163.teamHome(object);
                break;
            }
            case "delhome": {
                ReleaseExpansion163.teamDelHome(object);
                break;
            }
            case "chat": {
                ReleaseExpansion163.teamChatCommand(object, stringArray);
                break;
            }
            case "chaton": {
                TEAM_CHAT.add(ReleaseExpansion163.uuid(object));
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aTeamchat staat aan. Typ gewoon in chat. Gebruik /team chatoff om uit te zetten.");
                break;
            }
            case "chatoff": {
                TEAM_CHAT.remove(ReleaseExpansion163.uuid(object));
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teamchat staat uit.");
                break;
            }
            case "friendlyfire": {
                ReleaseExpansion163.teamBoolSetting(object, stringArray, "friendlyfire", "Friendly Fire");
                break;
            }
            case "open": {
                ReleaseExpansion163.teamSetOpen(object, true);
                break;
            }
            case "close": {
                ReleaseExpansion163.teamSetOpen(object, false);
                break;
            }
            case "join": {
                ReleaseExpansion163.teamJoinOpen(object, stringArray);
                break;
            }
            case "requests": {
                ReleaseExpansion163.teamRequests(object);
                break;
            }
            case "description": {
                ReleaseExpansion163.teamTextSetting(object, stringArray, "description", "Beschrijving");
                break;
            }
            case "motd": {
                ReleaseExpansion163.teamTextSetting(object, stringArray, "motd", "MOTD");
                break;
            }
            case "color": {
                ReleaseExpansion163.teamColor(object, stringArray);
                break;
            }
            case "tag": {
                ReleaseExpansion163.teamTag(object, stringArray);
                break;
            }
            case "balance": {
                ReleaseExpansion163.teamBalance(object);
                break;
            }
            case "deposit": {
                ReleaseExpansion163.teamDeposit(object, stringArray);
                break;
            }
            case "withdraw": {
                ReleaseExpansion163.teamWithdraw(object, stringArray);
                break;
            }
            case "pay": {
                ReleaseExpansion163.teamPay(object, stringArray);
                break;
            }
            case "top": {
                ReleaseExpansion163.teamTop(object, stringArray);
                break;
            }
            case "stats": {
                ReleaseExpansion163.teamStats(object);
                break;
            }
            case "ally": {
                ReleaseExpansion163.teamAlly(object, stringArray, true);
                break;
            }
            case "unally": 
            case "neutral": {
                ReleaseExpansion163.teamAlly(object, stringArray, false);
                break;
            }
            case "allies": {
                ReleaseExpansion163.teamAllies(object);
                break;
            }
            case "coords": {
                ReleaseExpansion163.teamCoords(object);
                break;
            }
            case "ping": {
                ReleaseExpansion163.teamPing(object, stringArray);
                break;
            }
            case "leader": {
                ReleaseExpansion163.teamLeader(object);
                break;
            }
            case "settings": {
                ReleaseExpansion163.teamSettings(object);
                break;
            }
            case "inviteclear": {
                ReleaseExpansion163.teamInviteClear(object);
                break;
            }
            case "membercount": {
                String string2 = ReleaseExpansion163.requireTeam(object);
                if (string2 == null) break;
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teamleden: \u00a7f" + ReleaseExpansion163.members(string2).size() + "\u00a77.");
                break;
            }
            case "admininfo": {
                if (ReleaseExpansion163.hasPerm(object, "onzesmp.admin")) {
                    ReleaseExpansion163.teamAdminInfo(object, stringArray);
                    break;
                }
                ReleaseExpansion163.noPerm(object);
                break;
            }
            case "forcedisband": {
                if (ReleaseExpansion163.hasPerm(object, "onzesmp.admin")) {
                    ReleaseExpansion163.teamForceDisband(object, stringArray);
                    break;
                }
                ReleaseExpansion163.noPerm(object);
                break;
            }
            default: {
                ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOnbekend team-subcommand. Gebruik \u00a7f/team help\u00a7c.");
            }
        }
        return true;
    }

    private static void teamHelp(Object object) {
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fTeam Commands \u00a77(50+ tools)");
        ReleaseExpansion163.send(object, "\u00a77/team \u00a7fcreate, disband, invite, accept, deny, leave, kick, promote, demote, transfer, rename");
        ReleaseExpansion163.send(object, "\u00a77/team \u00a7finfo, list, members, online, sethome, home, delhome, chat, chaton, chatoff");
        ReleaseExpansion163.send(object, "\u00a77/team \u00a7ffriendlyfire, open, close, join, requests, description, motd, color, tag");
        ReleaseExpansion163.send(object, "\u00a77/team \u00a7fbalance, deposit, withdraw, pay, top, stats, ally, unally, allies, neutral");
        ReleaseExpansion163.send(object, "\u00a77/team \u00a7fcoords, ping, leader, settings, inviteclear, membercount");
    }

    private static void teamCreate(Object object, String[] stringArray) {
        if (ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object)) != null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe zit al in een team.");
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/team create <naam>");
            return;
        }
        String string = stringArray[1];
        if (!string.matches("[A-Za-z0-9_]{3,16}")) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cNaam: 3-16 tekens, alleen letters/cijfers/_");
            return;
        }
        String string2 = ReleaseExpansion163.norm(string);
        if (teams.containsKey("team." + string2 + ".name")) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDie teamnaam bestaat al.");
            return;
        }
        String string3 = ReleaseExpansion163.uuid(object);
        teams.setProperty("team." + string2 + ".name", string);
        teams.setProperty("team." + string2 + ".owner", string3);
        teams.setProperty("team." + string2 + ".members", string3);
        teams.setProperty("team." + string2 + ".mods", "");
        teams.setProperty("team." + string2 + ".friendlyfire", "false");
        teams.setProperty("team." + string2 + ".open", "false");
        teams.setProperty("team." + string2 + ".balance", "0");
        teams.setProperty("player." + string3 + ".team", string2);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aTeam \u00a7f" + string + " \u00a7aaangemaakt.");
    }

    private static void teamDisband(Object object, boolean bl) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!bl && !ReleaseExpansion163.isOwner(object, string)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cAlleen de teamleider kan het team verwijderen.");
            return;
        }
        ReleaseExpansion163.disband(string);
        ReleaseExpansion163.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Team \u00a7f" + ReleaseExpansion163.teamName(string) + " \u00a77is verwijderd.");
    }

    private static void teamInvite(Object object, String[] stringArray) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/team invite <speler>");
            return;
        }
        Object object2 = ReleaseExpansion163.playerExact(stringArray[1]);
        if (object2 == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cSpeler niet online.");
            return;
        }
        if (ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object2)) != null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDeze speler zit al in een team.");
            return;
        }
        if (ReleaseExpansion163.members(string).size() >= ReleaseExpansion163.teamMax()) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe team zit vol.");
            return;
        }
        teams.setProperty("invite." + ReleaseExpansion163.uuid(object2) + ".team", string);
        teams.setProperty("invite." + ReleaseExpansion163.uuid(object2) + ".expires", Long.toString(System.currentTimeMillis() + 120000L));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + ReleaseExpansion163.name(object) + " \u00a77nodigt je uit voor \u00a7b" + ReleaseExpansion163.teamName(string) + "\u00a77. Gebruik \u00a7f/team accept\u00a77.");
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aUitnodiging verstuurd.");
    }

    private static void teamAccept(Object object, String[] stringArray) {
        if (ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object)) != null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe zit al in een team.");
            return;
        }
        String string = "invite." + ReleaseExpansion163.uuid(object);
        String string2 = teams.getProperty(string + ".team");
        long l = ReleaseExpansion163.parseLong(teams.getProperty(string + ".expires"), 0L);
        if (string2 == null || System.currentTimeMillis() > l || !ReleaseExpansion163.teamExists(string2)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe hebt geen geldige uitnodiging.");
            ReleaseExpansion163.clearInvite(ReleaseExpansion163.uuid(object));
            return;
        }
        if (ReleaseExpansion163.members(string2).size() >= ReleaseExpansion163.teamMax()) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDat team zit vol.");
            return;
        }
        ReleaseExpansion163.addMember(string2, ReleaseExpansion163.uuid(object));
        ReleaseExpansion163.clearInvite(ReleaseExpansion163.uuid(object));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.teamBroadcast(string2, "\u00a7b\u00a7lTEAM \u00a78\u00bb \u00a7f" + ReleaseExpansion163.name(object) + " \u00a7ais het team gejoined!");
    }

    private static void teamDeny(Object object) {
        ReleaseExpansion163.clearInvite(ReleaseExpansion163.uuid(object));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teamuitnodiging geweigerd.");
    }

    private static void teamLeave(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (ReleaseExpansion163.isOwner(object, string)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDe leider moet eerst /team transfer gebruiken of /team disband.");
            return;
        }
        ReleaseExpansion163.removeMember(string, ReleaseExpansion163.uuid(object));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Je hebt \u00a7f" + ReleaseExpansion163.teamName(string) + " \u00a77verlaten.");
    }

    private static void teamKick(Object object, String[] stringArray) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            return;
        }
        Object object2 = ReleaseExpansion163.playerOrOffline(stringArray[1]);
        if (object2 == null) {
            return;
        }
        String string2 = ReleaseExpansion163.uuid(object2);
        if (!ReleaseExpansion163.members(string).contains(string2) || string2.equals(ReleaseExpansion163.owner(string))) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDie speler kun je niet kicken.");
            return;
        }
        ReleaseExpansion163.removeMember(string, string2);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aSpeler uit het team verwijderd.");
        Object object3 = ReleaseExpansion163.playerExact(stringArray[1]);
        if (object3 != null) {
            ReleaseExpansion163.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe bent uit team \u00a7f" + ReleaseExpansion163.teamName(string) + " \u00a7cgezet.");
        }
    }

    private static void teamRole(Object object, String[] stringArray, boolean bl) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.isOwner(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            return;
        }
        Object object2 = ReleaseExpansion163.playerOrOffline(stringArray[1]);
        if (object2 == null) {
            return;
        }
        String string2 = ReleaseExpansion163.uuid(object2);
        if (!ReleaseExpansion163.members(string).contains(string2) || string2.equals(ReleaseExpansion163.owner(string))) {
            return;
        }
        Set<String> set = ReleaseExpansion163.mods(string);
        if (bl) {
            set.add(string2);
        } else {
            set.remove(string2);
        }
        ReleaseExpansion163.setSet("team." + string + ".mods", set);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aRol bijgewerkt.");
    }

    private static void teamTransfer(Object object, String[] stringArray) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.isOwner(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            return;
        }
        Object object2 = ReleaseExpansion163.playerOrOffline(stringArray[1]);
        if (object2 == null) {
            return;
        }
        String string2 = ReleaseExpansion163.uuid(object2);
        if (!ReleaseExpansion163.members(string).contains(string2)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDie speler zit niet in je team.");
            return;
        }
        teams.setProperty("team." + string + ".owner", string2);
        Set<String> set = ReleaseExpansion163.mods(string);
        set.remove(string2);
        set.add(ReleaseExpansion163.uuid(object));
        ReleaseExpansion163.setSet("team." + string + ".mods", set);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.teamBroadcast(string, "\u00a7b\u00a7lTEAM \u00a78\u00bb \u00a7f" + ReleaseExpansion163.name(object2) + " \u00a77is de nieuwe teamleider.");
    }

    private static void teamRename(Object object, String[] stringArray) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.isOwner(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2 || !stringArray[1].matches("[A-Za-z0-9_]{3,16}")) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldige naam.");
            return;
        }
        teams.setProperty("team." + string + ".name", stringArray[1]);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aTeamnaam aangepast.");
    }

    private static void teamInfo(Object object, String[] stringArray) {
        String string;
        String string2 = string = stringArray.length >= 2 ? ReleaseExpansion163.norm(stringArray[1]) : ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object));
        if (string == null || !ReleaseExpansion163.teamExists(string)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTeam niet gevonden.");
            return;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + ReleaseExpansion163.teamName(string) + " \u00a78| \u00a77Leden: \u00a7f" + ReleaseExpansion163.members(string).size() + "\u00a77/\u00a7f" + ReleaseExpansion163.teamMax() + " \u00a78| \u00a77Open: \u00a7f" + ReleaseExpansion163.teamOpen(string) + " \u00a78| \u00a77FF: \u00a7f" + ReleaseExpansion163.teamFF(string) + " \u00a78| \u00a77Bank: \u00a7a\u20ac" + ReleaseExpansion163.fmt(ReleaseExpansion163.teamBalance(string)));
        ReleaseExpansion163.send(object, "\u00a77Beschrijving: \u00a7f" + teams.getProperty("team." + string + ".description", "Geen beschrijving"));
    }

    private static void teamList(Object object) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : ReleaseExpansion163.teamIds()) {
            arrayList.add(ReleaseExpansion163.teamName(string) + "(" + ReleaseExpansion163.members(string).size() + ")");
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teams: \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", arrayList));
    }

    private static void teamMembers(Object object, boolean bl) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string2 : ReleaseExpansion163.members(string)) {
            Object object2 = ReleaseExpansion163.playerByUuid(string2);
            if (bl && object2 == null) continue;
            arrayList.add(object2 != null ? ReleaseExpansion163.name(object2) : ReleaseExpansion163.offlineName(string2));
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77" + (bl ? "Online " : "") + "leden: \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", arrayList));
    }

    private static void teamSetHome(Object object) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        Object object2 = ReleaseExpansion163.call(object, "getLocation", new Object[0]);
        teams.setProperty("team." + string + ".home.world", ReleaseExpansion163.worldName(object2));
        teams.setProperty("team." + string + ".home.x", String.valueOf(ReleaseExpansion163.num(ReleaseExpansion163.call(object2, "getX", new Object[0]))));
        teams.setProperty("team." + string + ".home.y", String.valueOf(ReleaseExpansion163.num(ReleaseExpansion163.call(object2, "getY", new Object[0]))));
        teams.setProperty("team." + string + ".home.z", String.valueOf(ReleaseExpansion163.num(ReleaseExpansion163.call(object2, "getZ", new Object[0]))));
        teams.setProperty("team." + string + ".home.yaw", String.valueOf(ReleaseExpansion163.num(ReleaseExpansion163.call(object2, "getYaw", new Object[0]))));
        teams.setProperty("team." + string + ".home.pitch", String.valueOf(ReleaseExpansion163.num(ReleaseExpansion163.call(object2, "getPitch", new Object[0]))));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aTeamhome ingesteld.");
    }

    private static void teamHome(Object object) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        Object object2 = ReleaseExpansion163.teamHomeLoc(string);
        if (object2 == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTeamhome is niet ingesteld.");
            return;
        }
        ReleaseExpansion163.call(object, "teleport", object2);
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aGeteleporteerd naar teamhome.");
    }

    private static void teamDelHome(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        for (String string2 : List.of("world", "x", "y", "z", "yaw", "pitch")) {
            teams.remove("team." + string + ".home." + string2);
        }
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aTeamhome verwijderd.");
    }

    private static void teamChatCommand(Object object, String[] stringArray) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/team chat <bericht>");
            return;
        }
        ReleaseExpansion163.sendTeamChat(object, ReleaseExpansion163.join(stringArray, 1));
    }

    private static void teamBoolSetting(Object object, String[] stringArray, String string, String string2) {
        String string3 = ReleaseExpansion163.requireTeam(object);
        if (string3 == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string3)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77" + string2 + ": \u00a7f" + teams.getProperty("team." + string3 + "." + string, "false"));
            return;
        }
        boolean bl = Set.of("on", "aan", "true").contains(ReleaseExpansion163.norm(stringArray[1]));
        teams.setProperty("team." + string3 + "." + string, Boolean.toString(bl));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.teamBroadcast(string3, "\u00a7b\u00a7lTEAM \u00a78\u00bb \u00a77" + string2 + " staat nu " + ReleaseExpansion163.onOff(bl) + "\u00a77.");
    }

    private static void teamSetOpen(Object object, boolean bl) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        teams.setProperty("team." + string + ".open", Boolean.toString(bl));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.teamBroadcast(string, "\u00a7b\u00a7lTEAM \u00a78\u00bb \u00a77Team is nu \u00a7f" + (bl ? "open" : "gesloten") + "\u00a77.");
    }

    private static void teamJoinOpen(Object object, String[] stringArray) {
        if (ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object)) != null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe zit al in een team.");
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/team join <team>");
            return;
        }
        String string = ReleaseExpansion163.findTeam(stringArray[1]);
        if (string == null || !ReleaseExpansion163.teamOpen(string)) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDit team is niet open.");
            return;
        }
        if (ReleaseExpansion163.members(string).size() >= ReleaseExpansion163.teamMax()) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTeam zit vol.");
            return;
        }
        ReleaseExpansion163.addMember(string, ReleaseExpansion163.uuid(object));
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.teamBroadcast(string, "\u00a7b\u00a7lTEAM \u00a78\u00bb \u00a7f" + ReleaseExpansion163.name(object) + " \u00a7ais het team gejoined.");
    }

    private static void teamRequests(Object object) {
        String string = "invite." + ReleaseExpansion163.uuid(object);
        String string2 = teams.getProperty(string + ".team");
        long l = ReleaseExpansion163.parseLong(teams.getProperty(string + ".expires"), 0L);
        if (string2 == null || System.currentTimeMillis() > l) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Geen actieve uitnodigingen.");
            return;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Uitnodiging voor \u00a7f" + ReleaseExpansion163.teamName(string2) + "\u00a77. Gebruik \u00a7f/team accept\u00a77.");
    }

    private static void teamTextSetting(Object object, String[] stringArray, String string, String string2) {
        String string3 = ReleaseExpansion163.requireTeam(object);
        if (string3 == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string3)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77" + string2 + ": \u00a7f" + teams.getProperty("team." + string3 + "." + string, "-"));
            return;
        }
        String string4 = ReleaseExpansion163.join(stringArray, 1);
        if (string4.length() > 120) {
            string4 = string4.substring(0, 120);
        }
        teams.setProperty("team." + string3 + "." + string, string4);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a" + string2 + " aangepast.");
    }

    private static void teamColor(Object object, String[] stringArray) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik kleurcode 0-9/a-f.");
            return;
        }
        String string2 = ReleaseExpansion163.norm(stringArray[1]).replace("&", "");
        if (!string2.matches("[0-9a-f]")) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldige kleur.");
            return;
        }
        teams.setProperty("team." + string + ".color", string2);
        ReleaseExpansion163.saveTeams();
    }

    private static void teamTag(Object object, String[] stringArray) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teamtag: \u00a7f" + teams.getProperty("team." + string + ".tag", "-"));
            return;
        }
        String string2 = stringArray[1].toUpperCase(Locale.ROOT);
        if (!string2.matches("[A-Z0-9]{2,6}")) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTag moet 2-6 letters/cijfers zijn.");
            return;
        }
        teams.setProperty("team." + string + ".tag", string2);
        ReleaseExpansion163.saveTeams();
    }

    private static void teamBalance(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string != null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teambank: \u00a7a\u20ac" + ReleaseExpansion163.fmt(ReleaseExpansion163.teamBalance(string)));
        }
    }

    private static void teamDeposit(Object object, String[] stringArray) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        double d = ReleaseExpansion163.amountArg(object, stringArray);
        if (d <= 0.0) {
            return;
        }
        Object object2 = ReleaseExpansion163.field(plugin, "economyManager");
        Object object3 = ReleaseExpansion163.call(object2, "withdraw", object, d);
        if (!(object3 instanceof Boolean) || !((Boolean)object3).booleanValue()) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe hebt niet genoeg geld.");
            return;
        }
        ReleaseExpansion163.setTeamBalance(string, ReleaseExpansion163.teamBalance(string) + d);
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u20ac" + ReleaseExpansion163.fmt(d) + " gestort in de teambank.");
    }

    private static void teamWithdraw(Object object, String[] stringArray) throws Throwable {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        double d = ReleaseExpansion163.amountArg(object, stringArray);
        if (d <= 0.0) {
            return;
        }
        double d2 = ReleaseExpansion163.teamBalance(string);
        if (d2 < d) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTe weinig in de teambank.");
            return;
        }
        ReleaseExpansion163.setTeamBalance(string, d2 - d);
        try {
            ReleaseExpansion163.call(ReleaseExpansion163.field(plugin, "economyManager"), "deposit", object, d);
        }
        catch (Throwable throwable) {
            ReleaseExpansion163.setTeamBalance(string, d2);
            throw throwable;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u20ac" + ReleaseExpansion163.fmt(d) + " opgenomen.");
    }

    private static void teamPay(Object object, String[] stringArray) throws Throwable {
        double d;
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 3) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik: \u00a7f/team pay <speler> <bedrag>");
            return;
        }
        try {
            d = Double.parseDouble(stringArray[2]);
        }
        catch (Exception exception) {
            return;
        }
        if (d <= 0.0 || ReleaseExpansion163.teamBalance(string) < d) {
            return;
        }
        Object object2 = ReleaseExpansion163.playerOrOffline(stringArray[1]);
        if (object2 == null) {
            return;
        }
        double d2 = ReleaseExpansion163.teamBalance(string);
        ReleaseExpansion163.setTeamBalance(string, d2 - d);
        try {
            ReleaseExpansion163.call(ReleaseExpansion163.field(plugin, "economyManager"), "deposit", object2, d);
        }
        catch (Throwable throwable) {
            ReleaseExpansion163.setTeamBalance(string, d2);
            throw throwable;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u20ac" + ReleaseExpansion163.fmt(d) + " betaald aan \u00a7f" + ReleaseExpansion163.name(object2) + "\u00a7a.");
    }

    private static void teamTop(Object object, String[] stringArray) {
        String string = stringArray.length >= 2 ? ReleaseExpansion163.norm(stringArray[1]) : "members";
        ArrayList<String> arrayList = new ArrayList<String>(ReleaseExpansion163.teamIds());
        arrayList.sort((string2, string3) -> string.equals("balance") ? Double.compare(ReleaseExpansion163.teamBalance(string3), ReleaseExpansion163.teamBalance(string2)) : Integer.compare(ReleaseExpansion163.members(string3).size(), ReleaseExpansion163.members(string2).size()));
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fTeam Top \u00a77(" + string + ")");
        for (int i = 0; i < Math.min(10, arrayList.size()); ++i) {
            String string4 = (String)arrayList.get(i);
            ReleaseExpansion163.send(object, "\u00a77" + (i + 1) + ". \u00a7f" + ReleaseExpansion163.teamName(string4) + " \u00a78- \u00a7b" + (string.equals("balance") ? "\u20ac" + ReleaseExpansion163.fmt(ReleaseExpansion163.teamBalance(string4)) : ReleaseExpansion163.members(string4).size() + " leden"));
        }
    }

    private static void teamStats(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Leden: \u00a7f" + ReleaseExpansion163.members(string).size() + " \u00a78| \u00a77Mods: \u00a7f" + ReleaseExpansion163.mods(string).size() + " \u00a78| \u00a77Allies: \u00a7f" + ReleaseExpansion163.allies(string).size() + " \u00a78| \u00a77Bank: \u00a7a\u20ac" + ReleaseExpansion163.fmt(ReleaseExpansion163.teamBalance(string)));
    }

    private static void teamAlly(Object object, String[] stringArray, boolean bl) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        if (stringArray.length < 2) {
            return;
        }
        String string2 = ReleaseExpansion163.findTeam(stringArray[1]);
        if (string2 == null || string2.equals(string)) {
            return;
        }
        Set<String> set = ReleaseExpansion163.allies(string);
        if (bl) {
            set.add(string2);
        } else {
            set.remove(string2);
        }
        ReleaseExpansion163.setSet("team." + string + ".allies", set);
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aAlliantie bijgewerkt.");
    }

    private static void teamAllies(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        List<String> list = ReleaseExpansion163.allies(string).stream().filter(ReleaseExpansion163::teamExists).map(ReleaseExpansion163::teamName).toList();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Allies: \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", list));
    }

    private static void teamCoords(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        String string2 = teams.getProperty("team." + string + ".home.world");
        if (string2 == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cGeen teamhome.");
            return;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teamhome: \u00a7f" + string2 + " \u00a77X\u00a7f" + teams.getProperty("team." + string + ".home.x") + " \u00a77Y\u00a7f" + teams.getProperty("team." + string + ".home.y") + " \u00a77Z\u00a7f" + teams.getProperty("team." + string + ".home.z"));
    }

    private static void teamPing(Object object, String[] stringArray) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        Object object2 = stringArray.length > 1 ? ReleaseExpansion163.join(stringArray, 1) : "Team ping van " + ReleaseExpansion163.name(object);
        ReleaseExpansion163.teamBroadcast(string, "\u00a7b\u00a7lTEAM PING \u00a78\u00bb \u00a7f" + (String)object2);
        for (String string2 : ReleaseExpansion163.members(string)) {
            Object object3 = ReleaseExpansion163.playerByUuid(string2);
            if (object3 == null) continue;
            ReleaseExpansion163.play(object3, "block.note_block.pling", 0.8f, 1.6f);
        }
    }

    private static void teamLeader(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teamleider: \u00a7f" + ReleaseExpansion163.offlineName(ReleaseExpansion163.owner(string)));
    }

    private static void teamSettings(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Open: \u00a7f" + ReleaseExpansion163.teamOpen(string) + " \u00a78| \u00a77Friendly Fire: \u00a7f" + ReleaseExpansion163.teamFF(string) + " \u00a78| \u00a77Kleur: \u00a7f&" + teams.getProperty("team." + string + ".color", "b") + " \u00a78| \u00a77Tag: \u00a7f" + teams.getProperty("team." + string + ".tag", "-"));
    }

    private static void teamInviteClear(Object object) {
        String string = ReleaseExpansion163.requireTeam(object);
        if (string == null) {
            return;
        }
        if (!ReleaseExpansion163.canManage(object, string)) {
            ReleaseExpansion163.noPerm(object);
            return;
        }
        for (String string2 : new ArrayList<String>(teams.stringPropertyNames())) {
            if (!string2.startsWith("invite.") || !string2.endsWith(".team") || !string.equals(teams.getProperty(string2))) continue;
            String string3 = string2.substring(0, string2.length() - 5);
            teams.remove(string2);
            teams.remove(string3 + "expires");
        }
        ReleaseExpansion163.saveTeams();
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aUitnodigingen gewist.");
    }

    private static void teamAdminInfo(Object object, String[] stringArray) {
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Teams opgeslagen: \u00a7f" + ReleaseExpansion163.teamIds().size() + " \u00a78| \u00a77Spelers gekoppeld: \u00a7f" + teams.stringPropertyNames().stream().filter(string -> string.startsWith("player.") && string.endsWith(".team")).count());
    }

    private static void teamForceDisband(Object object, String[] stringArray) {
        if (stringArray.length < 2) {
            return;
        }
        String string = ReleaseExpansion163.findTeam(stringArray[1]);
        if (string == null) {
            return;
        }
        ReleaseExpansion163.disband(string);
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aTeam geforceerd verwijderd.");
    }

    public static boolean interceptChat(Object object) {
        try {
            if (ReleaseExpansion163.interceptTeamChat(object)) {
                return true;
            }
            Object object2 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
            if (ReleaseExpansion163.isPlayer(object2) && ReleaseExpansion163.inside(ReleaseExpansion163.call(object2, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("chat") && !ReleaseExpansion163.eventAdmin(object2)) {
                ReleaseExpansion163.call(object, "setCancelled", true);
                ReleaseExpansion163.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cChat is uitgeschakeld in dit event.");
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return false;
    }

    public static boolean interceptTeamChat(Object object) {
        try {
            Object object2 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
            if (!ReleaseExpansion163.isPlayer(object2) || !TEAM_CHAT.contains(ReleaseExpansion163.uuid(object2))) {
                return false;
            }
            String string = ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object2));
            if (string == null) {
                TEAM_CHAT.remove(ReleaseExpansion163.uuid(object2));
                return false;
            }
            String string2 = String.valueOf(ReleaseExpansion163.call(object, "getMessage", new Object[0]));
            ReleaseExpansion163.call(object, "setCancelled", true);
            ReleaseExpansion163.sendTeamChat(object2, string2);
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void sendTeamChat(Object object, String string) {
        String string2 = ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object));
        if (string2 == null) {
            return;
        }
        String string3 = "\u00a78[\u00a7bTEAM\u00a78] \u00a77\u2022 \u00a7f" + ReleaseExpansion163.name(object) + " \u00a78\u00bb \u00a7f" + string;
        for (String string4 : ReleaseExpansion163.members(string2)) {
            Object object2 = ReleaseExpansion163.playerByUuid(string4);
            if (object2 == null) continue;
            ReleaseExpansion163.send(object2, string3);
        }
    }

    private static void registerProtectionEvents() {
        String[] stringArray;
        for (String string : stringArray = new String[]{"org.bukkit.event.player.PlayerInteractEvent", "org.bukkit.event.block.BlockBreakEvent", "org.bukkit.event.block.BlockPlaceEvent", "org.bukkit.event.entity.EntityDamageByEntityEvent", "org.bukkit.event.entity.EntityDamageEvent", "org.bukkit.event.entity.CreatureSpawnEvent", "org.bukkit.event.entity.EntityExplodeEvent", "org.bukkit.event.block.BlockExplodeEvent", "org.bukkit.event.block.BlockIgniteEvent", "org.bukkit.event.block.BlockBurnEvent", "org.bukkit.event.entity.FoodLevelChangeEvent", "org.bukkit.event.entity.ProjectileLaunchEvent", "org.bukkit.event.player.PlayerTeleportEvent", "org.bukkit.event.player.PlayerDropItemEvent", "org.bukkit.event.entity.EntityPickupItemEvent", "org.bukkit.event.player.PlayerBucketEmptyEvent", "org.bukkit.event.player.PlayerBucketFillEvent", "org.bukkit.event.player.PlayerCommandPreprocessEvent", "org.bukkit.event.entity.PlayerDeathEvent"}) {
            try {
                ReleaseExpansion163.registerEvent(string, object -> ReleaseExpansion163.handleProtection(string, object), string.endsWith("AsyncPlayerChatEvent") ? "LOWEST" : "HIGHEST", false);
            }
            catch (Throwable throwable) {
                ReleaseExpansion163.error("Eventlistener " + string, throwable);
            }
        }
    }

    private static void handleProtection(String string, Object object) {
        block40: {
            try {
                Object object2;
                if (string.endsWith("PlayerInteractEvent")) {
                    ReleaseExpansion163.handleWand(object);
                    Object object3 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
                    Object object4 = ReleaseExpansion163.call(object, "getClickedBlock", new Object[0]);
                    if (object4 != null && ReleaseExpansion163.inside(ReleaseExpansion163.call(object4, "getLocation", new Object[0])) && !ReleaseExpansion163.eventAdmin(object3)) {
                        boolean bl;
                        String string2 = String.valueOf(ReleaseExpansion163.call(object4, "getType", new Object[0]));
                        boolean bl2 = string2.contains("DOOR") || string2.contains("TRAPDOOR") || string2.contains("FENCE_GATE");
                        boolean bl3 = bl = string2.contains("CHEST") || string2.contains("BARREL") || string2.contains("SHULKER_BOX") || string2.contains("FURNACE") || string2.contains("HOPPER") || string2.contains("DISPENSER") || string2.contains("DROPPER") || string2.contains("CRAFTER") || string2.contains("LECTERN");
                        if (!ReleaseExpansion163.flag("interact") || bl2 && !ReleaseExpansion163.flag("doors") || bl && !ReleaseExpansion163.flag("containers")) {
                            ReleaseExpansion163.cancel(object);
                        }
                    }
                    return;
                }
                if (string.endsWith("BlockBreakEvent")) {
                    Object object5 = ReleaseExpansion163.call(object, "getBlock", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object5, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("build") && !ReleaseExpansion163.flag("break") && !ReleaseExpansion163.eventAdmin(ReleaseExpansion163.call(object, "getPlayer", new Object[0]))) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("BlockPlaceEvent")) {
                    Object object6 = ReleaseExpansion163.call(object, "getBlock", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object6, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("build") && !ReleaseExpansion163.flag("place") && !ReleaseExpansion163.eventAdmin(ReleaseExpansion163.call(object, "getPlayer", new Object[0]))) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("EntityDamageByEntityEvent") && ReleaseExpansion163.cls("org.bukkit.event.entity.EntityDamageByEntityEvent").isInstance(object)) {
                    Object object7 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    Object object8 = ReleaseExpansion163.call(object, "getDamager", new Object[0]);
                    if (object7 != null && ReleaseExpansion163.inside(ReleaseExpansion163.call(object7, "getLocation", new Object[0])) && !ReleaseExpansion163.isPlayer(ReleaseExpansion163.resolveAttacker(object8)) && !ReleaseExpansion163.flag("mobdamage")) {
                        ReleaseExpansion163.cancel(object);
                        return;
                    }
                    ReleaseExpansion163.handlePvpDamage(object);
                    return;
                }
                if (string.endsWith("EntityDamageEvent")) {
                    Object object9 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    Object object10 = ReleaseExpansion163.call(object9, "getLocation", new Object[0]);
                    if (ReleaseExpansion163.inside(object10)) {
                        String string3 = String.valueOf(ReleaseExpansion163.call(object, "getCause", new Object[0]));
                        if (!ReleaseExpansion163.flag("damage") || string3.equals("FALL") && !ReleaseExpansion163.flag("falldamage")) {
                            ReleaseExpansion163.cancel(object);
                        }
                    }
                    return;
                }
                if (string.endsWith("CreatureSpawnEvent")) {
                    Object object11 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object11, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("mobs")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("EntityExplodeEvent")) {
                    Object object12 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    if (object12 != null && ReleaseExpansion163.inside(ReleaseExpansion163.call(object12, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("explosions")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("BlockExplodeEvent")) {
                    Object object13 = ReleaseExpansion163.call(object, "getBlock", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object13, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("explosions")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("BlockIgniteEvent") || string.endsWith("BlockBurnEvent")) {
                    Object object14 = ReleaseExpansion163.call(object, "getBlock", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object14, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("fire")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("FoodLevelChangeEvent")) {
                    Object object15 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    if (ReleaseExpansion163.isPlayer(object15) && ReleaseExpansion163.inside(ReleaseExpansion163.call(object15, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("hunger")) {
                        ReleaseExpansion163.cancel(object);
                        ReleaseExpansion163.call(object, "setFoodLevel", 20);
                    }
                    return;
                }
                if (string.endsWith("ProjectileLaunchEvent")) {
                    Object object16 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object16, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("projectiles")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("PlayerTeleportEvent")) {
                    Object object17 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
                    Object object18 = ReleaseExpansion163.call(object, "getFrom", new Object[0]);
                    if (!ReleaseExpansion163.inside(object18)) {
                        return;
                    }
                    String string4 = String.valueOf(ReleaseExpansion163.call(object, "getCause", new Object[0]));
                    if (string4.equals("ENDER_PEARL") && !ReleaseExpansion163.flag("pearls")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    if (string4.equals("CHORUS_FRUIT") && !ReleaseExpansion163.flag("chorus")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("PlayerDropItemEvent")) {
                    Object object19 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object19, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("drop")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("EntityPickupItemEvent")) {
                    Object object20 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
                    if (ReleaseExpansion163.isPlayer(object20) && ReleaseExpansion163.inside(ReleaseExpansion163.call(object20, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("pickup")) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("PlayerBucketEmptyEvent") || string.endsWith("PlayerBucketFillEvent")) {
                    Object object21 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
                    Object object22 = ReleaseExpansion163.call(object, "getBlockClicked", new Object[0]);
                    if (object22 != null && ReleaseExpansion163.inside(ReleaseExpansion163.call(object22, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("buckets") && !ReleaseExpansion163.eventAdmin(object21)) {
                        ReleaseExpansion163.cancel(object);
                    }
                    return;
                }
                if (string.endsWith("PlayerCommandPreprocessEvent")) {
                    String string5;
                    Object object23 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
                    if (ReleaseExpansion163.inside(ReleaseExpansion163.call(object23, "getLocation", new Object[0])) && !ReleaseExpansion163.flag("commands") && !ReleaseExpansion163.eventAdmin(object23) && !(string5 = String.valueOf(ReleaseExpansion163.call(object, "getMessage", new Object[0])).toLowerCase(Locale.ROOT)).startsWith("/event leave")) {
                        ReleaseExpansion163.cancel(object);
                        ReleaseExpansion163.send(object23, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cCommands zijn uitgeschakeld in dit event.");
                    }
                    return;
                }
                if (!string.endsWith("PlayerDeathEvent") || !ReleaseExpansion163.inside(ReleaseExpansion163.call(object2 = ReleaseExpansion163.call(object, "getEntity", new Object[0]), "getLocation", new Object[0])) || !ReleaseExpansion163.flag("keepinventory")) break block40;
                ReleaseExpansion163.call(object, "setKeepInventory", true);
                ReleaseExpansion163.call(object, "setKeepLevel", true);
                try {
                    ((Collection)ReleaseExpansion163.call(object, "getDrops", new Object[0])).clear();
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                ReleaseExpansion163.call(object, "setDroppedExp", 0);
            }
            catch (Throwable throwable) {
                ReleaseExpansion163.error("Event protect fout: " + string, ReleaseExpansion163.unwrap(throwable));
            }
        }
    }

    private static void handleWand(Object object) throws Throwable {
        Object object2 = ReleaseExpansion163.call(object, "getPlayer", new Object[0]);
        if (!ReleaseExpansion163.eventAdmin(object2)) {
            return;
        }
        Object object3 = ReleaseExpansion163.call(object, "getItem", new Object[0]);
        if (object3 == null) {
            return;
        }
        Object object4 = ReleaseExpansion163.call(object3, "getItemMeta", new Object[0]);
        if (object4 == null) {
            return;
        }
        String string = String.valueOf(ReleaseExpansion163.call(object4, "getDisplayName", new Object[0]));
        if (!ReleaseExpansion163.strip(string).contains("OnzeSMP EventProtect")) {
            return;
        }
        Object object5 = ReleaseExpansion163.call(object, "getClickedBlock", new Object[0]);
        if (object5 == null) {
            return;
        }
        String string2 = String.valueOf(ReleaseExpansion163.call(object, "getAction", new Object[0]));
        if (string2.startsWith("LEFT_CLICK")) {
            ReleaseExpansion163.savePos(1, ReleaseExpansion163.call(object5, "getLocation", new Object[0]));
            ReleaseExpansion163.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aHoek 1 ingesteld.");
            ReleaseExpansion163.cancel(object);
        } else if (string2.startsWith("RIGHT_CLICK")) {
            ReleaseExpansion163.savePos(2, ReleaseExpansion163.call(object5, "getLocation", new Object[0]));
            ReleaseExpansion163.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aHoek 2 ingesteld.");
            ReleaseExpansion163.cancel(object);
        }
    }

    private static void handlePvpDamage(Object object) throws Throwable {
        boolean bl;
        Object object2 = ReleaseExpansion163.call(object, "getEntity", new Object[0]);
        if (!ReleaseExpansion163.isPlayer(object2)) {
            return;
        }
        Object object3 = ReleaseExpansion163.resolveAttacker(ReleaseExpansion163.call(object, "getDamager", new Object[0]));
        if (!ReleaseExpansion163.isPlayer(object3)) {
            return;
        }
        boolean bl2 = bl = ReleaseExpansion163.inside(ReleaseExpansion163.call(object2, "getLocation", new Object[0])) || ReleaseExpansion163.inside(ReleaseExpansion163.call(object3, "getLocation", new Object[0]));
        if (bl) {
            if (!ReleaseExpansion163.flag("pvp")) {
                ReleaseExpansion163.cancel(object);
                ReleaseExpansion163.notice(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cPvP staat uit in dit event.");
            }
            return;
        }
        String string = ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object3));
        String string2 = ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object2));
        if (string != null && string.equals(string2) && !ReleaseExpansion163.teamFF(string)) {
            ReleaseExpansion163.cancel(object);
            ReleaseExpansion163.notice(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cFriendly Fire staat uit voor je team.");
            return;
        }
        if (!ReleaseExpansion163.pvpEnabled(ReleaseExpansion163.uuid(object3)) || !ReleaseExpansion163.pvpEnabled(ReleaseExpansion163.uuid(object2))) {
            ReleaseExpansion163.cancel(object);
            ReleaseExpansion163.notice(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJij en je tegenstander moeten allebei \u00a7f/pvp on \u00a7chebben.");
            return;
        }
        long l = System.currentTimeMillis();
        COMBAT.put(ReleaseExpansion163.uuid(object3), l);
        COMBAT.put(ReleaseExpansion163.uuid(object2), l);
    }

    private static void loadFiles() throws Throwable {
        File file = (File)ReleaseExpansion163.call(plugin, "getDataFolder", new Object[0]);
        if (!file.exists()) {
            file.mkdirs();
        }
        eventFile = new File(file, "event-protection.properties");
        pvpFile = new File(file, "pvp-settings.properties");
        teamsFile = new File(file, "teams.properties");
        event = ReleaseExpansion163.load(eventFile);
        pvp = ReleaseExpansion163.load(pvpFile);
        teams = ReleaseExpansion163.load(teamsFile);
        ReleaseExpansion163.defaultsEventFlags(false);
        ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
        if (!teams.containsKey("settings.max-members")) {
            teams.setProperty("settings.max-members", "10");
            ReleaseExpansion163.saveTeams();
        }
    }

    private static void defaultsEventFlags(boolean bl) {
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        linkedHashMap.put("pvp", "false");
        linkedHashMap.put("build", "false");
        linkedHashMap.put("break", "false");
        linkedHashMap.put("place", "false");
        linkedHashMap.put("interact", "true");
        linkedHashMap.put("damage", "true");
        linkedHashMap.put("mobdamage", "true");
        linkedHashMap.put("mobs", "true");
        linkedHashMap.put("explosions", "false");
        linkedHashMap.put("fire", "false");
        linkedHashMap.put("hunger", "true");
        linkedHashMap.put("falldamage", "true");
        linkedHashMap.put("projectiles", "true");
        linkedHashMap.put("pearls", "false");
        linkedHashMap.put("chorus", "false");
        linkedHashMap.put("drop", "true");
        linkedHashMap.put("pickup", "true");
        linkedHashMap.put("buckets", "false");
        linkedHashMap.put("doors", "true");
        linkedHashMap.put("containers", "true");
        linkedHashMap.put("commands", "true");
        linkedHashMap.put("chat", "true");
        linkedHashMap.put("keepinventory", "true");
        linkedHashMap.put("event.open", "true");
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            if (!bl && (event.containsKey("flag." + (String)entry.getKey()) || ((String)entry.getKey()).startsWith("event."))) continue;
            event.setProperty((String)(((String)entry.getKey()).startsWith("event.") ? (String)entry.getKey() : "flag." + (String)entry.getKey()), (String)entry.getValue());
        }
    }

    private static void savePos(int n, Object object) throws Throwable {
        event.setProperty("world", ReleaseExpansion163.worldName(object));
        event.setProperty("p" + n + ".x", String.valueOf(((Number)ReleaseExpansion163.call(object, "getBlockX", new Object[0])).intValue()));
        event.setProperty("p" + n + ".y", String.valueOf(((Number)ReleaseExpansion163.call(object, "getBlockY", new Object[0])).intValue()));
        event.setProperty("p" + n + ".z", String.valueOf(((Number)ReleaseExpansion163.call(object, "getBlockZ", new Object[0])).intValue()));
        ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
    }

    private static void clearRegion() {
        for (String string : new ArrayList<String>(event.stringPropertyNames())) {
            if (!string.equals("world") && !string.startsWith("p1.") && !string.startsWith("p2.")) continue;
            event.remove(string);
        }
        ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
    }

    private static boolean regionReady() {
        return event.getProperty("world") != null && event.getProperty("p1.x") != null && event.getProperty("p2.x") != null;
    }

    private static boolean inside(Object object) throws Throwable {
        if (object == null || !ReleaseExpansion163.regionReady()) {
            return false;
        }
        String string = ReleaseExpansion163.worldName(object);
        if (!event.getProperty("world").equals(string)) {
            return false;
        }
        double d = ReleaseExpansion163.num(ReleaseExpansion163.call(object, "getX", new Object[0]));
        double d2 = ReleaseExpansion163.num(ReleaseExpansion163.call(object, "getY", new Object[0]));
        double d3 = ReleaseExpansion163.num(ReleaseExpansion163.call(object, "getZ", new Object[0]));
        return ReleaseExpansion163.between(d, ReleaseExpansion163.dprop("p1.x"), ReleaseExpansion163.dprop("p2.x")) && ReleaseExpansion163.between(d2, ReleaseExpansion163.dprop("p1.y"), ReleaseExpansion163.dprop("p2.y")) && ReleaseExpansion163.between(d3, ReleaseExpansion163.dprop("p1.z"), ReleaseExpansion163.dprop("p2.z"));
    }

    private static boolean between(double d, double d2, double d3) {
        return d >= Math.min(d2, d3) && d <= Math.max(d2, d3) + 1.0;
    }

    private static double dprop(String string) {
        try {
            return Double.parseDouble(event.getProperty(string, "0"));
        }
        catch (Exception exception) {
            return 0.0;
        }
    }

    private static boolean flag(String string) {
        return ReleaseExpansion163.bool(event, "flag." + string, false);
    }

    private static void setFlag(String string, boolean bl) {
        event.setProperty("flag." + string, Boolean.toString(bl));
        ReleaseExpansion163.save(event, eventFile, "OnzeSMP Event Protect");
    }

    private static boolean pvpEnabled(String string) {
        return Boolean.parseBoolean(pvp.getProperty(string, "false"));
    }

    private static Object eventWorld() throws Throwable {
        String string = event.getProperty("world");
        return string == null ? null : ReleaseExpansion163.call(ReleaseExpansion163.server(), "getWorld", string);
    }

    private static Object eventSpawn() throws Throwable {
        Object object = ReleaseExpansion163.field(plugin, "eventManager");
        return ReleaseExpansion163.call(object, "getSpawn", new Object[0]);
    }

    private static Collection<?> eventParticipants() throws Throwable {
        Object object = ReleaseExpansion163.field(plugin, "eventManager");
        ArrayList arrayList = new ArrayList();
        for (Object obj : ReleaseExpansion163.online()) {
            Object object2 = ReleaseExpansion163.call(object, "isParticipant", UUID.fromString(ReleaseExpansion163.uuid(obj)));
            if (!(object2 instanceof Boolean) || !((Boolean)object2).booleanValue()) continue;
            arrayList.add(obj);
        }
        return arrayList;
    }

    private static int teamMax() {
        return (int)Math.max(2L, Math.min(100L, ReleaseExpansion163.parseLong(teams.getProperty("settings.max-members"), 10L)));
    }

    private static String teamOf(String string) {
        String string2 = teams.getProperty("player." + string + ".team");
        return string2 != null && ReleaseExpansion163.teamExists(string2) ? string2 : null;
    }

    private static boolean teamExists(String string) {
        return string != null && teams.getProperty("team." + string + ".name") != null;
    }

    private static String teamName(String string) {
        return teams.getProperty("team." + string + ".name", string);
    }

    private static String owner(String string) {
        return teams.getProperty("team." + string + ".owner", "");
    }

    private static Set<String> members(String string) {
        return ReleaseExpansion163.getSet("team." + string + ".members");
    }

    private static Set<String> mods(String string) {
        return ReleaseExpansion163.getSet("team." + string + ".mods");
    }

    private static Set<String> allies(String string) {
        return ReleaseExpansion163.getSet("team." + string + ".allies");
    }

    private static boolean teamFF(String string) {
        return Boolean.parseBoolean(teams.getProperty("team." + string + ".friendlyfire", "false"));
    }

    private static boolean teamOpen(String string) {
        return Boolean.parseBoolean(teams.getProperty("team." + string + ".open", "false"));
    }

    private static boolean isOwner(Object object, String string) {
        return ReleaseExpansion163.uuid(object).equals(ReleaseExpansion163.owner(string));
    }

    private static boolean canManage(Object object, String string) {
        return ReleaseExpansion163.isOwner(object, string) || ReleaseExpansion163.mods(string).contains(ReleaseExpansion163.uuid(object)) || ReleaseExpansion163.hasPerm(object, "onzesmp.admin");
    }

    private static String requireTeam(Object object) {
        String string = ReleaseExpansion163.teamOf(ReleaseExpansion163.uuid(object));
        if (string == null) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe zit niet in een team.");
        }
        return string;
    }

    private static void addMember(String string, String string2) {
        Set<String> set = ReleaseExpansion163.members(string);
        set.add(string2);
        ReleaseExpansion163.setSet("team." + string + ".members", set);
        teams.setProperty("player." + string2 + ".team", string);
    }

    private static void removeMember(String string, String string2) {
        Set<String> set = ReleaseExpansion163.members(string);
        set.remove(string2);
        ReleaseExpansion163.setSet("team." + string + ".members", set);
        Set<String> set2 = ReleaseExpansion163.mods(string);
        set2.remove(string2);
        ReleaseExpansion163.setSet("team." + string + ".mods", set2);
        teams.remove("player." + string2 + ".team");
        TEAM_CHAT.remove(string2);
    }

    private static void disband(String string) {
        for (String string2 : ReleaseExpansion163.members(string)) {
            teams.remove("player." + string2 + ".team");
            TEAM_CHAT.remove(string2);
        }
        for (String string2 : new ArrayList<String>(teams.stringPropertyNames())) {
            if (!string2.startsWith("team." + string + ".")) continue;
            teams.remove(string2);
        }
        ReleaseExpansion163.saveTeams();
    }

    private static void clearInvite(String string) {
        teams.remove("invite." + string + ".team");
        teams.remove("invite." + string + ".expires");
    }

    private static Set<String> teamIds() {
        TreeSet<String> treeSet = new TreeSet<String>();
        for (String string : teams.stringPropertyNames()) {
            if (!string.startsWith("team.") || !string.endsWith(".name")) continue;
            String string2 = string.substring(5, string.length() - 5);
            treeSet.add(string2);
        }
        return treeSet;
    }

    private static String findTeam(String string) {
        String string2 = ReleaseExpansion163.norm(string);
        if (ReleaseExpansion163.teamExists(string2)) {
            return string2;
        }
        for (String string3 : ReleaseExpansion163.teamIds()) {
            if (!ReleaseExpansion163.teamName(string3).equalsIgnoreCase(string)) continue;
            return string3;
        }
        return null;
    }

    private static Set<String> getSet(String string) {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        String string2 = teams.getProperty(string, "");
        for (String string3 : string2.split(",")) {
            if (string3.isBlank()) continue;
            linkedHashSet.add(string3);
        }
        return linkedHashSet;
    }

    private static void setSet(String string, Collection<String> collection) {
        teams.setProperty(string, String.join((CharSequence)",", collection));
    }

    private static double teamBalance(String string) {
        try {
            return Double.parseDouble(teams.getProperty("team." + string + ".balance", "0"));
        }
        catch (Exception exception) {
            return 0.0;
        }
    }

    private static void setTeamBalance(String string, double d) {
        teams.setProperty("team." + string + ".balance", String.valueOf(Math.max(0.0, d)));
        ReleaseExpansion163.saveTeams();
    }

    private static double amountArg(Object object, String[] stringArray) {
        if (stringArray.length < 2) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cGeef een bedrag op.");
            return -1.0;
        }
        try {
            double d = Double.parseDouble(stringArray[1]);
            return d > 0.0 && Double.isFinite(d) ? d : -1.0;
        }
        catch (Exception exception) {
            ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOngeldig bedrag.");
            return -1.0;
        }
    }

    private static void saveTeams() {
        ReleaseExpansion163.save(teams, teamsFile, "OnzeSMP Teams");
    }

    private static void teamBroadcast(String string, String string2) {
        for (String string3 : ReleaseExpansion163.members(string)) {
            Object object = ReleaseExpansion163.playerByUuid(string3);
            if (object == null) continue;
            ReleaseExpansion163.send(object, string2);
        }
    }

    private static Object teamHomeLoc(String string) throws Throwable {
        String string2 = teams.getProperty("team." + string + ".home.world");
        if (string2 == null) {
            return null;
        }
        Object object = ReleaseExpansion163.call(ReleaseExpansion163.server(), "getWorld", string2);
        if (object == null) {
            return null;
        }
        Class<?> clazz = ReleaseExpansion163.cls("org.bukkit.Location");
        Constructor<?> constructor = clazz.getConstructor(ReleaseExpansion163.cls("org.bukkit.World"), Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE);
        return constructor.newInstance(object, Double.parseDouble(teams.getProperty("team." + string + ".home.x")), Double.parseDouble(teams.getProperty("team." + string + ".home.y")), Double.parseDouble(teams.getProperty("team." + string + ".home.z")), Float.valueOf(Float.parseFloat(teams.getProperty("team." + string + ".home.yaw", "0"))), Float.valueOf(Float.parseFloat(teams.getProperty("team." + string + ".home.pitch", "0"))));
    }

    private static List<String> tabEvent(Object object, String[] stringArray) {
        if (stringArray.length == 1) {
            return ReleaseExpansion163.match(stringArray[0], EVENT_SUBS);
        }
        if (stringArray.length == 2 && Set.of("pvp", "build", "break", "place", "interact", "damage", "mobdamage", "mobs", "explosions", "fire", "hunger", "falldamage", "projectiles", "pearls", "chorus", "drop", "pickup", "buckets", "doors", "containers", "commands", "chat", "keepinventory").contains(ReleaseExpansion163.norm(stringArray[0]))) {
            return ReleaseExpansion163.match(stringArray[1], List.of("on", "off"));
        }
        return List.of();
    }

    private static List<String> tabTeam(Object object, String[] stringArray) {
        if (stringArray.length == 1) {
            return ReleaseExpansion163.match(stringArray[0], TEAM_SUBS);
        }
        if (stringArray.length == 2 && Set.of("friendlyfire", "ff").contains(ReleaseExpansion163.norm(stringArray[0]))) {
            return ReleaseExpansion163.match(stringArray[1], List.of("on", "off"));
        }
        if (stringArray.length == 2 && Set.of("invite", "kick", "promote", "demote", "transfer", "pay").contains(ReleaseExpansion163.norm(stringArray[0]))) {
            return ReleaseExpansion163.match(stringArray[1], ReleaseExpansion163.onlineNames());
        }
        if (stringArray.length == 2 && Set.of("join", "ally", "unally", "neutral", "info", "forcedisband").contains(ReleaseExpansion163.norm(stringArray[0]))) {
            return ReleaseExpansion163.match(stringArray[1], ReleaseExpansion163.teamIds());
        }
        return List.of();
    }

    private static void registerEvent(String string, Consumer<Object> consumer, String string2, boolean bl) throws Throwable {
        Class<?> clazz = ReleaseExpansion163.cls(string);
        Class<?> clazz2 = ReleaseExpansion163.cls("org.bukkit.event.Listener");
        Class<?> clazz3 = ReleaseExpansion163.cls("org.bukkit.plugin.EventExecutor");
        Class<?> clazz4 = ReleaseExpansion163.cls("org.bukkit.event.EventPriority");
        Class<?> clazz5 = ReleaseExpansion163.cls("org.bukkit.plugin.Plugin");
        Object object2 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz2}, (object, method, objectArray) -> ReleaseExpansion163.objectMethod(object, method, objectArray));
        Object object3 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz3}, (object, method, objectArray) -> {
            if (method.getName().equals("execute")) {
                consumer.accept(objectArray[1]);
                return null;
            }
            return ReleaseExpansion163.objectMethod(object, method, objectArray);
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = ReleaseExpansion163.call(ReleaseExpansion163.server(), "getPluginManager", new Object[0]);
        Object obj = Enum.valueOf((Class)clazz4, string2);
        Method method2 = object4.getClass().getMethod("registerEvent", Class.class, clazz2, clazz4, clazz3, clazz5, Boolean.TYPE);
        method2.invoke(object4, clazz, object2, obj, object3, plugin, bl);
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray) {
        return switch (method.getName()) {
            case "toString" -> "OnzeSMPProxy:" + System.identityHashCode(object);
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == objectArray[0];
            default -> ReleaseExpansion163.defaultValue(method.getReturnType());
        };
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Throwable {
        return SafeInvoke162.invoke(object, string, objectArray);
    }

    private static Object server() throws Throwable {
        return ReleaseExpansion163.call(plugin, "getServer", new Object[0]);
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object enumVal(String string, String string2) throws Throwable {
        return Enum.valueOf((Class)ReleaseExpansion163.cls(string), string2);
    }

    private static Method findCompatible(Class<?> clazz, String string, Object ... objectArray) throws NoSuchMethodException {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || !ReleaseExpansion163.compatible(method.getParameterTypes(), objectArray)) continue;
            return method;
        }
        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.getName().equals(string) || !ReleaseExpansion163.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return method;
        }
        throw new NoSuchMethodException(string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !ReleaseExpansion163.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass()))) continue;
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

    private static Object field(Object object, String string) throws Throwable {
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
        return null;
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        Object obj = Enum.valueOf((Class)ReleaseExpansion163.cls("org.bukkit.Material"), string);
        Class<?> clazz = ReleaseExpansion163.cls("org.bukkit.inventory.ItemStack");
        Object obj2 = clazz.getConstructor(ReleaseExpansion163.cls("org.bukkit.Material")).newInstance(obj);
        Object object = ReleaseExpansion163.call(obj2, "getItemMeta", new Object[0]);
        if (object != null) {
            ReleaseExpansion163.call(object, "setDisplayName", string2);
            ReleaseExpansion163.call(object, "setLore", list);
            ReleaseExpansion163.call(obj2, "setItemMeta", object);
        }
        return obj2;
    }

    private static Object itemStackArray(Object object) throws Throwable {
        Class<?> clazz = ReleaseExpansion163.cls("org.bukkit.inventory.ItemStack");
        Object object2 = Array.newInstance(clazz, 1);
        Array.set(object2, 0, object);
        return object2;
    }

    private static boolean isPlayer(Object object) {
        try {
            return object != null && ReleaseExpansion163.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Exception exception) {
            return false;
        }
    }

    private static boolean eventAdmin(Object object) {
        return ReleaseExpansion163.hasPerm(object, "onzesmp.event.admin") || ReleaseExpansion163.hasPerm(object, "onzesmp.admin") || ReleaseExpansion163.isOp(object);
    }

    private static boolean isOp(Object object) {
        try {
            return Boolean.TRUE.equals(ReleaseExpansion163.call(object, "isOp", new Object[0]));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return Boolean.TRUE.equals(ReleaseExpansion163.call(object, "hasPermission", string));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void cancel(Object object) {
        try {
            ReleaseExpansion163.call(object, "setCancelled", true);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object resolveAttacker(Object object) throws Throwable {
        if (ReleaseExpansion163.isPlayer(object)) {
            return object;
        }
        try {
            Object object2 = ReleaseExpansion163.call(object, "getShooter", new Object[0]);
            return ReleaseExpansion163.isPlayer(object2) ? object2 : null;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            ReleaseExpansion163.call(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void broadcast(String string) {
        for (Object obj : ReleaseExpansion163.online()) {
            ReleaseExpansion163.send(obj, string);
        }
        try {
            Object object = ReleaseExpansion163.call(plugin, "getLogger", new Object[0]);
            ReleaseExpansion163.call(object, "info", ReleaseExpansion163.strip(string));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = ReleaseExpansion163.call(object, "getLocation", new Object[0]);
            Object obj = Enum.valueOf((Class)ReleaseExpansion163.cls("org.bukkit.Sound"), string.toUpperCase(Locale.ROOT).replace('.', '_'));
            ReleaseExpansion163.call(object, "playSound", object2, obj, Float.valueOf(f), Float.valueOf(f2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void title(Object object, String string, String string2, int n, int n2, int n3) {
        try {
            ReleaseExpansion163.call(object, "sendTitle", string, string2, n, n2, n3);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void schedule(Runnable runnable, long l) {
        try {
            Object object = ReleaseExpansion163.call(ReleaseExpansion163.server(), "getScheduler", new Object[0]);
            ReleaseExpansion163.call(object, "runTaskLater", plugin, runnable, l);
        }
        catch (Throwable throwable) {
            ReleaseExpansion163.error("scheduler", throwable);
        }
    }

    private static Collection<?> online() {
        try {
            return (Collection)ReleaseExpansion163.call(ReleaseExpansion163.server(), "getOnlinePlayers", new Object[0]);
        }
        catch (Throwable throwable) {
            return List.of();
        }
    }

    private static List<String> onlineNames() {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object obj : ReleaseExpansion163.online()) {
            arrayList.add(ReleaseExpansion163.name(obj));
        }
        return arrayList;
    }

    private static Object playerExact(String string) {
        try {
            return ReleaseExpansion163.call(ReleaseExpansion163.server(), "getPlayerExact", string);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object playerOrOffline(String string) {
        try {
            Object object = ReleaseExpansion163.playerExact(string);
            return object != null ? object : ReleaseExpansion163.call(ReleaseExpansion163.server(), "getOfflinePlayer", string);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object playerByUuid(String string) {
        try {
            return ReleaseExpansion163.call(ReleaseExpansion163.server(), "getPlayer", UUID.fromString(string));
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static String offlineName(String string) {
        Object object = ReleaseExpansion163.playerByUuid(string);
        if (object != null) {
            return ReleaseExpansion163.name(object);
        }
        try {
            Object object2 = ReleaseExpansion163.call(ReleaseExpansion163.server(), "getOfflinePlayer", UUID.fromString(string));
            Object object3 = ReleaseExpansion163.call(object2, "getName", new Object[0]);
            return object3 == null ? string.substring(0, 8) : String.valueOf(object3);
        }
        catch (Throwable throwable) {
            return string.length() > 8 ? string.substring(0, 8) : string;
        }
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(ReleaseExpansion163.call(object, "getUniqueId", new Object[0]));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String name(Object object) {
        try {
            Object object2 = ReleaseExpansion163.call(object, "getName", new Object[0]);
            return object2 == null ? "Onbekend" : String.valueOf(object2);
        }
        catch (Throwable throwable) {
            return "Onbekend";
        }
    }

    private static String worldName(Object object) throws Throwable {
        Object object2 = ReleaseExpansion163.call(object, "getWorld", new Object[0]);
        return object2 == null ? "" : String.valueOf(ReleaseExpansion163.call(object2, "getName", new Object[0]));
    }

    private static String locText(Object object) throws Throwable {
        return ReleaseExpansion163.worldName(object) + " " + String.valueOf(ReleaseExpansion163.call(object, "getBlockX", new Object[0])) + " " + String.valueOf(ReleaseExpansion163.call(object, "getBlockY", new Object[0])) + " " + String.valueOf(ReleaseExpansion163.call(object, "getBlockZ", new Object[0]));
    }

    private static double num(Object object) {
        return object instanceof Number ? ((Number)object).doubleValue() : 0.0;
    }

    private static String join(String[] stringArray, int n) {
        return String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, n, stringArray.length));
    }

    private static String norm(String string) {
        return string == null ? "" : string.trim().toLowerCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
    }

    private static String pretty(String string) {
        String[] stringArray = ReleaseExpansion163.norm(string).split("_");
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : stringArray) {
            if (string2.isEmpty()) continue;
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string2.charAt(0))).append(string2.substring(1));
        }
        return stringBuilder.toString();
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("(?i)\u00a7[0-9A-FK-ORX]", "").replaceAll("(?i)&[0-9A-FK-ORX]", "");
    }

    private static String onOff(boolean bl) {
        return bl ? "\u00a7aAAN" : "\u00a7cUIT";
    }

    private static String fmt(double d) {
        return String.format(Locale.US, "%,.2f", d).replace(",", "_").replace(".", ",").replace("_", ".");
    }

    private static int clampInt(String string, int n, int n2, int n3) {
        try {
            return Math.max(n, Math.min(n2, Integer.parseInt(string)));
        }
        catch (Exception exception) {
            return n3;
        }
    }

    private static long parseLong(String string, long l) {
        try {
            return Long.parseLong(string);
        }
        catch (Exception exception) {
            return l;
        }
    }

    private static boolean bool(Properties properties, String string, boolean bl) {
        return Boolean.parseBoolean(properties.getProperty(string, Boolean.toString(bl)));
    }

    private static Properties load(File file) {
        Properties properties = new Properties();
        if (file.exists()) {
            try (FileInputStream fileInputStream = new FileInputStream(file);){
                properties.load(new InputStreamReader((InputStream)fileInputStream, StandardCharsets.UTF_8));
            }
            catch (Exception exception) {
                ReleaseExpansion163.error("Kon " + file.getName() + " niet lezen", exception);
            }
        }
        return properties;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void save(Properties properties, File file, String string) {
        Object object = IO_LOCK;
        synchronized (object) {
            try {
                File file2 = file.getParentFile();
                if (file2 != null && !file2.exists()) {
                    file2.mkdirs();
                }
                try (FileOutputStream fileOutputStream = new FileOutputStream(file);){
                    properties.store(new OutputStreamWriter((OutputStream)fileOutputStream, StandardCharsets.UTF_8), string);
                }
            }
            catch (Exception exception) {
                ReleaseExpansion163.error("Kon " + file.getName() + " niet opslaan", exception);
            }
        }
    }

    private static List<String> match(String string, Collection<String> collection) {
        String string2 = ReleaseExpansion163.norm(string);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : collection) {
            if (!ReleaseExpansion163.norm(string3).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static void notice(Object object, String string) {
        String string2 = ReleaseExpansion163.uuid(object);
        long l = System.currentTimeMillis();
        if (l - NOTICE.getOrDefault(string2, 0L) > 1200L) {
            NOTICE.put(string2, l);
            ReleaseExpansion163.send(object, string);
        }
    }

    private static void noPerm(Object object) {
        ReleaseExpansion163.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe hebt hiervoor geen toestemming.");
    }

    private static Object defaultValue(Class<?> clazz) {
        if (clazz == Void.TYPE) {
            return null;
        }
        if (!clazz.isPrimitive()) {
            return null;
        }
        if (clazz == Boolean.TYPE) {
            return false;
        }
        if (clazz == Character.TYPE) {
            return Character.valueOf('\u0000');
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
        return null;
    }

    private static Throwable unwrap(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        return throwable;
    }

    private static void info(String string) {
        try {
            Object object = ReleaseExpansion163.call(plugin, "getLogger", new Object[0]);
            ReleaseExpansion163.call(object, "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void error(String string, Throwable throwable) {
        try {
            Object object = ReleaseExpansion163.call(plugin, "getLogger", new Object[0]);
            ReleaseExpansion163.call(object, "severe", string + (String)(throwable == null ? "" : " -> " + String.valueOf(throwable)));
        }
        catch (Throwable throwable2) {
            System.err.println(string + (String)(throwable == null ? "" : " -> " + String.valueOf(throwable)));
        }
    }

    static {
        event = new Properties();
        pvp = new Properties();
        teams = new Properties();
        EVENT_SUBS = List.of("help", "menu", "join", "leave", "status", "setspawn", "start", "stop", "countdown", "prot", "pos1", "pos2", "setprot", "pvp", "build", "break", "place", "interact", "damage", "mobdamage", "mobs", "explosions", "fire", "hunger", "falldamage", "projectiles", "pearls", "chorus", "drop", "pickup", "buckets", "doors", "containers", "commands", "chat", "keepinventory", "weather", "time", "heal", "feed", "cleareffects", "gamemode", "tpall", "kick", "open", "close", "announce", "title", "sound", "rewardmoney", "rewardgems", "players", "list", "flags", "resetflags", "save", "reload", "center", "size");
        TEAM_SUBS = List.of("help", "create", "disband", "invite", "accept", "deny", "leave", "kick", "promote", "demote", "transfer", "rename", "info", "list", "members", "online", "sethome", "home", "delhome", "chat", "chaton", "chatoff", "friendlyfire", "open", "close", "join", "requests", "description", "motd", "color", "tag", "prefix", "balance", "deposit", "withdraw", "pay", "top", "stats", "ally", "unally", "allies", "neutral", "coords", "ping", "leader", "settings", "inviteclear", "invites", "membercount", "bank", "ff", "public", "private", "setdesc", "setmotd", "setcolor", "settag", "admininfo", "forcedisband");
    }

    private static interface Cmd {
        public boolean run(Object var1, String[] var2) throws Throwable;
    }

    private static interface Tabs {
        public List<String> run(Object var1, String[] var2) throws Throwable;
    }
}

