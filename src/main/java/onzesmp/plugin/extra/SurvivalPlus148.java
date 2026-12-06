/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import onzesmp.plugin.extra.BadgeTags154;
import onzesmp.feature.bounty.FeaturePatch230;
import onzesmp.plugin.update.Theme196;

public final class SurvivalPlus148 {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f";
    private static Object plugin;
    private static File tagFile;
    private static final Properties DATA;
    private static final Set<String> AFK;
    private static final Set<String> LAYING;
    private static final List<Object> KEEP;
    private static final LinkedHashMap<String, Tag> TAGS;
    private static volatile boolean initialized;
    private static final String[][] COMPRESS;

    private SurvivalPlus148() {
    }

    public static synchronized void preInit(Object object) {
        if (object == null) {
            return;
        }
        plugin = object;
        try {
            Object object2 = SurvivalPlus148.call0(object, "getConfig");
            boolean bl = false;
            bl |= SurvivalPlus148.migrateBool(object2, "world-pregen.auto-start", true, false);
            bl |= SurvivalPlus148.migrateLong(object2, "performance.dynamic-distance.adjust-seconds", 5L, 10L);
            bl |= SurvivalPlus148.migrateLong(object2, "performance.entity-culling.interval-ticks", 10L, 40L);
            bl |= SurvivalPlus148.migrateLong(object2, "player-data.autosave-seconds", 120L, 300L);
            bl |= SurvivalPlus148.migrateLong(object2, "world-pregen.max-in-flight", 8L, 4L);
            bl |= SurvivalPlus148.migrateLong(object2, "world-pregen.scan-existing-per-tick", 200L, 50L);
            bl |= SurvivalPlus148.migrateDouble(object2, "world-pregen.pause-below-tps", 18.0, 19.0);
            Object object3 = SurvivalPlus148.callCompatible(object2, "getStringList", "vote.links");
            if (!(object3 instanceof List) || ((List)object3).isEmpty()) {
                ArrayList<String> arrayList = new ArrayList<String>();
                arrayList.add("https://minecraft-mp.com/server/361571/vote/");
                arrayList.add("https://minecraft-mp.com/server-s361571");
                SurvivalPlus148.callCompatible(object2, "set", "vote.links", arrayList);
                bl = true;
            }
            if (bl) {
                SurvivalPlus148.call0(object, "saveConfig");
            }
        }
        catch (Throwable throwable) {
            SurvivalPlus148.log("Performance pre-init kon niet volledig worden toegepast: " + SurvivalPlus148.root(throwable), true);
        }
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        SurvivalPlus148.buildTags();
        try {
            File file = (File)SurvivalPlus148.call0(object, "getDataFolder");
            if (!file.exists()) {
                file.mkdirs();
            }
            tagFile = new File(file, "tags.properties");
            SurvivalPlus148.loadData();
        }
        catch (Throwable throwable) {
            SurvivalPlus148.log("Tags data laden mislukt: " + SurvivalPlus148.root(throwable), true);
        }
        try {
            SurvivalPlus148.hookCommands();
        }
        catch (Throwable throwable) {
            SurvivalPlus148.log("QoL commands laden mislukt: " + SurvivalPlus148.root(throwable), true);
        }
        SurvivalPlus148.log("Survival+ 1.13.18 geladen: 120 tags + Tag GUI, vote/rank/TPS/lay en 15 QoL commands.", false);
    }

    public static String decorateName(String string, Object object) {
        try {
            if (string == null || object == null) {
                return string;
            }
            String string2 = DATA.getProperty("tag." + SurvivalPlus148.uuid(object), "newbie");
            Tag tag = TAGS.get(string2);
            if (tag != null && SurvivalPlus148.unlocked(tag, object)) {
                return BadgeTags154.render(tag, string);
            }
            tag = TAGS.get("newbie");
            if (tag != null) {
                return BadgeTags154.render(tag, string);
            }
            return string;
        }
        catch (Throwable throwable) {
            return string;
        }
    }

    private static void hookCommands() throws Throwable {
        SurvivalPlus148.hook("vote", SurvivalPlus148::cmdVote);
        SurvivalPlus148.hook("lay", SurvivalPlus148::cmdLay);
        SurvivalPlus148.hook("tps", SurvivalPlus148::cmdTps);
        SurvivalPlus148.hook("rank", SurvivalPlus148::cmdRank);
        SurvivalPlus148.hook("tags", SurvivalPlus148::cmdTags);
        SurvivalPlus148.hook("afk", SurvivalPlus148::cmdAfk);
        SurvivalPlus148.hook("hat", SurvivalPlus148::cmdHat);
        SurvivalPlus148.hook("condense", SurvivalPlus148::cmdCondense);
        SurvivalPlus148.hook("uncondense", SurvivalPlus148::cmdUncondense);
        SurvivalPlus148.hook("nethercoords", SurvivalPlus148::cmdNetherCoords);
        SurvivalPlus148.hook("distance", SurvivalPlus148::cmdDistance);
        SurvivalPlus148.hook("online", SurvivalPlus148::cmdOnline);
        SurvivalPlus148.hook("weatherinfo", SurvivalPlus148::cmdWeather);
        SurvivalPlus148.hook("moonphase", SurvivalPlus148::cmdMoon);
        SurvivalPlus148.hook("compass", SurvivalPlus148::cmdCompass);
        SurvivalPlus148.hook("health", SurvivalPlus148::cmdHealth);
        SurvivalPlus148.hook("hunger", SurvivalPlus148::cmdHunger);
        SurvivalPlus148.hook("level", SurvivalPlus148::cmdLevel);
        SurvivalPlus148.hook("mobkills", SurvivalPlus148::cmdMobKills);
        SurvivalPlus148.hook("jumps", SurvivalPlus148::cmdJumps);
    }

    private static void hook(String string, Cmd cmd) throws Throwable {
        Object object2 = SurvivalPlus148.getCommand(string);
        if (object2 == null) {
            SurvivalPlus148.log("Command /" + string + " ontbreekt in plugin.yml.", true);
            return;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = SurvivalPlus148.cls("org.bukkit.command.CommandExecutor");
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getName().equals("onCommand")) {
                Object object2b = objectArray[0];
                String[] stringArray = objectArray[3] instanceof String[] ? (String[])objectArray[3] : new String[]{};
                try {
                    cmd.run(object2b, stringArray);
                }
                catch (Throwable throwable) {
                    SurvivalPlus148.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cEr ging iets mis: \u00a77" + SurvivalPlus148.root(throwable));
                    SurvivalPlus148.log("/" + string + " fout: " + SurvivalPlus148.root(throwable), true);
                }
                return true;
            }
            if (method.getName().equals("toString")) {
                return "OnzeSMP-" + string + "-Executor";
            }
            return null;
        });
        KEEP.add(object3);
        SurvivalPlus148.callExact(object2, "setExecutor", new Class[]{clazz}, new Object[]{object3});
    }

    private static void cmdVote(Object object, String[] stringArray) throws Throwable {
        SurvivalPlus148.send(object, "\u00a78\u00a7m--------------------------------");
        SurvivalPlus148.send(object, "\u00a7b\u00a7lONZESMP \u00a7f\u00a7lVOTE");
        SurvivalPlus148.send(object, "\u00a77Stem op OnzeSMP en help de server groeien!");
        Object object2 = SurvivalPlus148.call0(plugin, "getConfig");
        Object object3 = SurvivalPlus148.callCompatible(object2, "getStringList", "vote.links");
        int n = 1;
        if (object3 instanceof List) {
            for (Object e : (List)object3) {
                String string = String.valueOf(e);
                if (string.isBlank()) continue;
                SurvivalPlus148.send(object, "\u00a7b" + n++ + ". \u00a7f" + string);
            }
        }
        SurvivalPlus148.send(object, "\u00a77Tip: links zijn aanpasbaar in \u00a7fconfig.yml \u00a77onder \u00a7fvote.links\u00a77.");
        SurvivalPlus148.send(object, "\u00a78\u00a7m--------------------------------");
    }

    private static void cmdLay(Object object, String[] stringArray) throws Throwable {
        boolean bl;
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        String string = SurvivalPlus148.uuid(object);
        boolean bl2 = bl = !LAYING.contains(string);
        if (bl) {
            LAYING.add(string);
        } else {
            LAYING.remove(string);
        }
        try {
            SurvivalPlus148.callCompatible(object, "setSwimming", bl);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        SurvivalPlus148.send(object, P + (bl ? "\u00a7bJe ligt nu. \u00a77Gebruik \u00a7f/lay \u00a77om op te staan." : "\u00a7aJe staat weer op."));
    }

    private static void cmdTps(Object object, String[] stringArray) throws Throwable {
        Class<?> clazz = SurvivalPlus148.cls("org.bukkit.Bukkit");
        double[] dArray = null;
        try {
            dArray = (double[])SurvivalPlus148.staticCall(clazz, "getTPS", new Object[0]);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        double d = -1.0;
        try {
            Object object2 = SurvivalPlus148.staticCall(clazz, "getAverageTickTime", new Object[0]);
            if (object2 instanceof Number) {
                d = ((Number)object2).doubleValue();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (dArray == null || dArray.length < 3) {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cTPS is niet beschikbaar op deze serverbuild.");
            return;
        }
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7bTPS \u00a78\u2022 \u00a7f1m " + SurvivalPlus148.tpsColor(dArray[0]) + SurvivalPlus148.fmt(dArray[0]) + " \u00a78| \u00a7f5m " + SurvivalPlus148.tpsColor(dArray[1]) + SurvivalPlus148.fmt(dArray[1]) + " \u00a78| \u00a7f15m " + SurvivalPlus148.tpsColor(dArray[2]) + SurvivalPlus148.fmt(dArray[2]) + (String)(d >= 0.0 ? " \u00a78| \u00a7fMSPT \u00a7b" + SurvivalPlus148.fmt(d) : ""));
    }

    private static void cmdRank(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        String string = SurvivalPlus148.lpGroup(object);
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fJouw LuckPerms rank is \u00a7b\u00a7l" + SurvivalPlus148.pretty(string) + "\u00a7f.");
    }

    private static void cmdTags(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        if (stringArray.length >= 1 && stringArray[0].equalsIgnoreCase("off")) {
            DATA.remove("tag." + SurvivalPlus148.uuid(object));
            SurvivalPlus148.saveAsync();
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fChat tag \u00a7cuitgeschakeld\u00a7f.");
            return;
        }
        if (stringArray.length >= 2 && stringArray[0].equalsIgnoreCase("set")) {
            Tag tag = TAGS.get(stringArray[1].toLowerCase(Locale.ROOT));
            if (tag == null) {
                SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cOnbekende tag. \u00a77Gebruik \u00a7f/tags\u00a77.");
                return;
            }
            if (!SurvivalPlus148.unlocked(tag, object)) {
                SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cDeze tag is nog locked. \u00a77" + tag.requirement);
                return;
            }
            DATA.setProperty("tag." + SurvivalPlus148.uuid(object), tag.id);
            SurvivalPlus148.saveAsync();
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fTag ingesteld op " + tag.color + "[" + tag.label + "]\u00a7f.");
            return;
        }
        if (stringArray.length >= 2 && stringArray[0].equalsIgnoreCase("info")) {
            Tag tag = TAGS.get(stringArray[1].toLowerCase(Locale.ROOT));
            if (tag == null) {
                SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cOnbekende tag.");
                return;
            }
            SurvivalPlus148.send(object, P + tag.color + "[" + tag.label + "] \u00a78\u2022 " + (SurvivalPlus148.unlocked(tag, object) ? "\u00a7aUNLOCKED" : "\u00a7cLOCKED"));
            SurvivalPlus148.send(object, "\u00a77Hoe: \u00a7f" + tag.requirement);
            return;
        }
        int n = 1;
        if (stringArray.length >= 1) {
            try {
                n = Math.max(1, Integer.parseInt(stringArray[stringArray.length - 1]));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        ArrayList<Tag> arrayList = new ArrayList<Tag>(TAGS.values());
        int n2 = (arrayList.size() + 9) / 10;
        n = Math.min(n, n2);
        SurvivalPlus148.send(object, "\u00a78\u00a7m--------------------------------");
        SurvivalPlus148.send(object, "\u00a7b\u00a7lONZESMP TAGS \u00a78\u2022 \u00a7fPagina " + n + "/" + n2);
        for (int i = (n - 1) * 10; i < Math.min(arrayList.size(), n * 10); ++i) {
            Tag tag = (Tag)arrayList.get(i);
            boolean bl = SurvivalPlus148.unlocked(tag, object);
            SurvivalPlus148.send(object, (bl ? "\u00a7a\u2714 " : "\u00a7c\u2716 ") + tag.color + "[" + tag.label + "] \u00a78\u2022 \u00a77/tags set \u00a7f" + tag.id);
        }
        SurvivalPlus148.send(object, "\u00a77Gebruik \u00a7f/tags info <id> \u00a77voor de unlock-eis.");
        SurvivalPlus148.send(object, "\u00a77Gebruik \u00a7f/tags off \u00a77om je tag uit te zetten.");
        SurvivalPlus148.send(object, "\u00a78\u00a7m--------------------------------");
    }

    private static void cmdAfk(Object object, String[] stringArray) throws Throwable {
        boolean bl;
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        String string = SurvivalPlus148.uuid(object);
        boolean bl2 = bl = !AFK.contains(string);
        if (bl) {
            AFK.add(string);
        } else {
            AFK.remove(string);
        }
        SurvivalPlus148.broadcast(P + (bl ? "\u00a7e" + SurvivalPlus148.name(object) + " \u00a77is nu AFK." : "\u00a7a" + SurvivalPlus148.name(object) + " \u00a77is niet meer AFK."));
    }

    private static void cmdHat(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getInventory");
        Object object3 = SurvivalPlus148.call0(object2, "getItemInMainHand");
        if (SurvivalPlus148.isAir(object3)) {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cJe moet een item in je hand hebben.");
            return;
        }
        Object object4 = SurvivalPlus148.call0(object2, "getHelmet");
        SurvivalPlus148.callCompatible(object2, "setHelmet", object3);
        SurvivalPlus148.callCompatible(object2, "setItemInMainHand", object4);
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7bHat geplaatst. \ud83c\udfa9");
    }

    private static void cmdCondense(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getInventory");
        int n = 0;
        for (String[] stringArray2 : COMPRESS) {
            int n2 = SurvivalPlus148.count(object2, stringArray2[0]);
            int n3 = n2 / 9;
            if (n3 <= 0) continue;
            SurvivalPlus148.take(object2, stringArray2[0], n3 * 9);
            SurvivalPlus148.give(object, stringArray2[1], n3);
            n += n3;
        }
        SurvivalPlus148.send(object, P + (String)(n > 0 ? "\u00a7aGecondenseerd naar \u00a7f" + n + " \u00a7ablocks." : "\u00a77Niets om te condenseren."));
    }

    private static void cmdUncondense(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getInventory");
        int n = 0;
        for (String[] stringArray2 : COMPRESS) {
            int n2 = SurvivalPlus148.count(object2, stringArray2[1]);
            if (n2 <= 0) continue;
            SurvivalPlus148.take(object2, stringArray2[1], n2);
            SurvivalPlus148.give(object, stringArray2[0], n2 * 9);
            n += n2 * 9;
        }
        SurvivalPlus148.send(object, P + (String)(n > 0 ? "\u00a7aUitgepakt naar \u00a7f" + n + " \u00a7aitems." : "\u00a77Geen blocks om uit te pakken."));
    }

    private static void cmdNetherCoords(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getLocation");
        Object object3 = SurvivalPlus148.call0(object2, "getWorld");
        String string = String.valueOf(SurvivalPlus148.call0(object3, "getEnvironment"));
        double d = SurvivalPlus148.num(SurvivalPlus148.call0(object2, "getX"));
        double d2 = SurvivalPlus148.num(SurvivalPlus148.call0(object2, "getZ"));
        if (string.equalsIgnoreCase("NETHER")) {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fOverworld coords: \u00a7bX " + Math.round(d * 8.0) + " \u00a77Z \u00a7b" + Math.round(d2 * 8.0));
        } else {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fNether coords: \u00a7cX " + Math.round(d / 8.0) + " \u00a77Z \u00a7c" + Math.round(d2 / 8.0));
        }
    }

    private static void cmdDistance(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        if (stringArray.length < 1) {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fGebruik \u00a7f/distance <speler>\u00a77.");
            return;
        }
        Object object2 = SurvivalPlus148.findPlayer(stringArray[0]);
        if (object2 == null) {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cSpeler niet online.");
            return;
        }
        Object object3 = SurvivalPlus148.call0(object, "getLocation");
        Object object4 = SurvivalPlus148.call0(object2, "getLocation");
        if (SurvivalPlus148.call0(object3, "getWorld") != SurvivalPlus148.call0(object4, "getWorld")) {
            SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a77Die speler zit in een andere wereld.");
            return;
        }
        double d = SurvivalPlus148.num(SurvivalPlus148.callCompatible(object3, "distance", object4));
        SurvivalPlus148.send(object, P + SurvivalPlus148.name(object2) + " is \u00a7b" + Math.round(d) + " blocks \u00a7fvan je vandaan.");
    }

    private static void cmdOnline(Object object, String[] stringArray) throws Throwable {
        Collection<?> collection = SurvivalPlus148.online();
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object obj : collection) {
            arrayList.add(SurvivalPlus148.name(obj));
        }
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fOnline \u00a7b" + collection.size() + "\u00a7f: \u00a77" + String.join((CharSequence)"\u00a78, \u00a7f", arrayList));
    }

    private static void cmdWeather(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getWorld");
        boolean bl = SurvivalPlus148.bool(SurvivalPlus148.call0(object2, "hasStorm"));
        boolean bl2 = SurvivalPlus148.bool(SurvivalPlus148.call0(object2, "isThundering"));
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fWeer: " + (bl2 ? "\u00a75Onweer \u26c8" : (bl ? "\u00a79Regen \u2614" : "\u00a7eHelder \u2600")));
    }

    private static void cmdMoon(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getWorld");
        long l = ((Number)SurvivalPlus148.call0(object2, "getFullTime")).longValue();
        int n = (int)(l / 24000L % 8L);
        String[] stringArray2 = new String[]{"Volle maan", "Afnemende maan", "Halve maan", "Afnemende sikkel", "Nieuwe maan", "Wassende sikkel", "Halve maan", "Wassende maan"};
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fMaanfase: \u00a7b" + stringArray2[Math.floorMod(n, 8)]);
    }

    private static void cmdCompass(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        Object object2 = SurvivalPlus148.call0(object, "getLocation");
        float f = ((Number)SurvivalPlus148.call0(object2, "getYaw")).floatValue();
        String string = SurvivalPlus148.direction(f);
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fJe kijkt naar \u00a7b" + string + " \u00a78\u2022 \u00a7fX \u00a7b" + Math.round(SurvivalPlus148.num(SurvivalPlus148.call0(object2, "getX"))) + " \u00a7fZ \u00a7b" + Math.round(SurvivalPlus148.num(SurvivalPlus148.call0(object2, "getZ"))));
    }

    private static void cmdHealth(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        double d = SurvivalPlus148.num(SurvivalPlus148.call0(object, "getHealth"));
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fHealth: \u00a7c\u2764 \u00a7f" + SurvivalPlus148.fmt(d) + "\u00a77/20");
    }

    private static void cmdHunger(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        int n = ((Number)SurvivalPlus148.call0(object, "getFoodLevel")).intValue();
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fHunger: \u00a76" + n + "\u00a77/20");
    }

    private static void cmdLevel(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        int n = ((Number)SurvivalPlus148.call0(object, "getLevel")).intValue();
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fXP level: \u00a7a" + n);
    }

    private static void cmdMobKills(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fMob kills: \u00a7c" + SurvivalPlus148.stat(object, "MOB_KILLS"));
    }

    private static void cmdJumps(Object object, String[] stringArray) throws Throwable {
        if (!SurvivalPlus148.requirePlayer(object)) {
            return;
        }
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fJumps: \u00a7b" + SurvivalPlus148.stat(object, "JUMP"));
    }

    private static void buildTags() {
        if (!TAGS.isEmpty()) {
            return;
        }
        SurvivalPlus148.add("newbie", "Newbie", "\u00a77", "Altijd beschikbaar", "always", 0L);
        SurvivalPlus148.add("survivor", "Survivor", "\u00a7a", "1 uur playtime", "play", 3600L);
        SurvivalPlus148.add("regular", "Regular", "\u00a7b", "5 uur playtime", "play", 18000L);
        SurvivalPlus148.add("veteran", "Veteran", "\u00a76", "24 uur playtime", "play", 86400L);
        SurvivalPlus148.add("nolifer", "No-Lifer", "\u00a7d", "100 uur playtime", "play", 360000L);
        SurvivalPlus148.add("og", "OG", "\u00a75", "250 uur playtime", "play", 900000L);
        SurvivalPlus148.add("killer", "Killer", "\u00a7c", "5 player kills", "pkills", 5L);
        SurvivalPlus148.add("slayer", "Slayer", "\u00a74", "25 player kills", "pkills", 25L);
        SurvivalPlus148.add("reaper", "Reaper", "\u00a74\u00a7l", "100 player kills", "pkills", 100L);
        SurvivalPlus148.add("mobhunter", "Mob Hunter", "\u00a72", "100 mob kills", "mkills", 100L);
        SurvivalPlus148.add("monsterslayer", "Monster Slayer", "\u00a72\u00a7l", "1.000 mob kills", "mkills", 1000L);
        SurvivalPlus148.add("raider", "Raider", "\u00a7c", "1 raid winnen", "raids", 1L);
        SurvivalPlus148.add("raidboss", "Raid Boss", "\u00a74", "10 raids winnen", "raids", 10L);
        SurvivalPlus148.add("fisher", "Fisher", "\u00a73", "50 vissen vangen", "fish", 50L);
        SurvivalPlus148.add("masterfisher", "Master Fisher", "\u00a7b", "500 vissen vangen", "fish", 500L);
        SurvivalPlus148.add("breeder", "Breeder", "\u00a7a", "50 dieren fokken", "breed", 50L);
        SurvivalPlus148.add("rancher", "Rancher", "\u00a72", "500 dieren fokken", "breed", 500L);
        SurvivalPlus148.add("jumper", "Jumper", "\u00a7e", "5.000 keer springen", "jump", 5000L);
        SurvivalPlus148.add("parkour", "Parkour", "\u00a76", "25.000 keer springen", "jump", 25000L);
        SurvivalPlus148.add("walker", "Walker", "\u00a77", "50 km lopen", "walk", 5000000L);
        SurvivalPlus148.add("explorer", "Explorer", "\u00a7b", "250 km lopen", "walk", 25000000L);
        SurvivalPlus148.add("runner", "Runner", "\u00a7e", "100 km sprinten", "sprint", 10000000L);
        SurvivalPlus148.add("speedster", "Speedster", "\u00a76", "500 km sprinten", "sprint", 50000000L);
        SurvivalPlus148.add("swimmer", "Swimmer", "\u00a73", "10 km zwemmen", "swim", 1000000L);
        SurvivalPlus148.add("trader", "Trader", "\u00a7a", "50 villager trades", "trade", 50L);
        SurvivalPlus148.add("merchant", "Merchant", "\u00a72", "500 villager trades", "trade", 500L);
        SurvivalPlus148.add("rich", "Rich", "\u00a7a", "\u20ac10.000 bezitten", "money", 10000L);
        SurvivalPlus148.add("wealthy", "Wealthy", "\u00a72", "\u20ac100.000 bezitten", "money", 100000L);
        SurvivalPlus148.add("millionaire", "Millionaire", "\u00a76\u00a7l", "\u20ac1.000.000 bezitten", "money", 1000000L);
        SurvivalPlus148.add("gemcollector", "Gem Collector", "\u00a7d", "100 gems bezitten", "gems", 100L);
        SurvivalPlus148.add("gemhoarder", "Gem Hoarder", "\u00a75", "1.000 gems bezitten", "gems", 1000L);
        SurvivalPlus148.add("landowner", "Land Owner", "\u00a7a", "1 claim bezitten", "claims", 1L);
        SurvivalPlus148.add("landlord", "Landlord", "\u00a72", "3 claims bezitten", "claims", 3L);
        SurvivalPlus148.add("tycoon", "Tycoon", "\u00a76", "5 claims bezitten", "claims", 5L);
        SurvivalPlus148.add("chatter", "Chatter", "\u00a7b", "500 chatberichten", "messages", 500L);
        SurvivalPlus148.add("social", "Social", "\u00a7d", "2.000 chatberichten", "messages", 2000L);
        SurvivalPlus148.add("creator", "Content Creator", "\u00a7d\u00a7l", "LuckPerms Content Maker/Creator group", "group:content", 0L);
        SurvivalPlus148.add("staff", "Staff", "\u00a7c", "OnzeSMP staff permission", "perm:onzesmp.staff", 0L);
        SurvivalPlus148.add("developer", "Developer", "\u00a7a\u00a7l", "LuckPerms developer/dev group", "group:developer", 0L);
        SurvivalPlus148.add("owner", "Owner", "\u00a74\u00a7l", "LuckPerms owner group", "group:owner", 0L);
    }

    private static void add(String string, String string2, String string3, String string4, String string5, long l) {
        TAGS.put(string, new Tag(string, string2, string3, string4, string5, l));
    }

    private static boolean unlockedOriginal230(Tag tag, Object object) {
        int n = BadgeTags154.specialUnlock(tag, object);
        if (n != -1) {
            return n != 0;
        }
        try {
            switch (tag.type) {
                case "always": {
                    return true;
                }
                case "play": {
                    return SurvivalPlus148.playtime(object) >= tag.value;
                }
                case "pkills": {
                    return SurvivalPlus148.stat(object, "PLAYER_KILLS") >= tag.value;
                }
                case "mkills": {
                    return SurvivalPlus148.stat(object, "MOB_KILLS") >= tag.value;
                }
                case "raids": {
                    return SurvivalPlus148.stat(object, "RAID_WIN") >= tag.value;
                }
                case "fish": {
                    return SurvivalPlus148.stat(object, "FISH_CAUGHT") >= tag.value;
                }
                case "breed": {
                    return SurvivalPlus148.stat(object, "ANIMALS_BRED") >= tag.value;
                }
                case "jump": {
                    return SurvivalPlus148.stat(object, "JUMP") >= tag.value;
                }
                case "walk": {
                    return SurvivalPlus148.stat(object, "WALK_ONE_CM") >= tag.value;
                }
                case "sprint": {
                    return SurvivalPlus148.stat(object, "SPRINT_ONE_CM") >= tag.value;
                }
                case "swim": {
                    return SurvivalPlus148.stat(object, "SWIM_ONE_CM") >= tag.value;
                }
                case "trade": {
                    return SurvivalPlus148.stat(object, "TRADED_WITH_VILLAGER") >= tag.value;
                }
                case "money": {
                    return SurvivalPlus148.money(object) >= (double)tag.value;
                }
                case "gems": {
                    return SurvivalPlus148.gems(object) >= tag.value;
                }
                case "claims": {
                    return (long)SurvivalPlus148.claims(object) >= tag.value;
                }
                case "messages": {
                    return SurvivalPlus148.messages(object) >= tag.value;
                }
            }
            if (tag.type.startsWith("perm:")) {
                return SurvivalPlus148.hasPerm(object, tag.type.substring(5));
            }
            if (tag.type.equals("group:owner")) {
                return SurvivalPlus148.lpGroup(object).equals("owner");
            }
            if (tag.type.equals("group:developer")) {
                String string = SurvivalPlus148.lpGroup(object);
                return string.equals("developer") || string.equals("dev");
            }
            if (tag.type.equals("group:content")) {
                String string = SurvivalPlus148.lpGroup(object);
                return string.equals("content-maker") || string.equals("content-makers") || string.equals("content-creator") || string.equals("content-creators");
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return false;
    }

    private static long playtime(Object object) throws Throwable {
        Object object2 = SurvivalPlus148.field(plugin, "playerDataManager");
        Object object3 = SurvivalPlus148.callCompatible(object2, "getPlaytimeSeconds", UUID.fromString(SurvivalPlus148.uuid(object)));
        return ((Number)object3).longValue();
    }

    private static double money(Object object) throws Throwable {
        Object object2 = SurvivalPlus148.field(plugin, "economyManager");
        Object object3 = SurvivalPlus148.callCompatible(object2, "getMoney", object);
        return SurvivalPlus148.num(object3);
    }

    private static long gems(Object object) throws Throwable {
        Object object2 = SurvivalPlus148.field(plugin, "economyManager");
        Object object3 = SurvivalPlus148.callCompatible(object2, "getGems", object);
        return ((Number)object3).longValue();
    }

    private static int claims(Object object) throws Throwable {
        Object object2 = SurvivalPlus148.field(plugin, "claimManager");
        Object object3 = SurvivalPlus148.callCompatible(object2, "count", UUID.fromString(SurvivalPlus148.uuid(object)));
        return ((Number)object3).intValue();
    }

    private static long messages(Object object) throws Throwable {
        Object object2 = SurvivalPlus148.field(plugin, "claimManager");
        Object object3 = SurvivalPlus148.callCompatible(object2, "getMessageCount", UUID.fromString(SurvivalPlus148.uuid(object)));
        return ((Number)object3).longValue();
    }

    private static long stat(Object object, String string) {
        try {
            Class<?> clazz = SurvivalPlus148.cls("org.bukkit.Statistic");
            Object obj = Enum.valueOf((Class)clazz, string);
            Object object2 = SurvivalPlus148.callExact(object, "getStatistic", new Class[]{clazz}, new Object[]{obj});
            return ((Number)object2).longValue();
        }
        catch (Throwable throwable) {
            return 0L;
        }
    }

    private static String lpGroup(Object object) {
        try {
            Class<?> clazz = SurvivalPlus148.cls("org.bukkit.Bukkit");
            Object object2 = SurvivalPlus148.staticCall(clazz, "getServicesManager", new Object[0]);
            Class<?> clazz2 = SurvivalPlus148.cls("net.luckperms.api.LuckPerms");
            Object object3 = SurvivalPlus148.callCompatible(object2, "getRegistration", clazz2);
            if (object3 == null) {
                return "default";
            }
            Object object4 = SurvivalPlus148.call0(object3, "getProvider");
            Object object5 = SurvivalPlus148.call0(object4, "getUserManager");
            Object object6 = SurvivalPlus148.callCompatible(object5, "getUser", UUID.fromString(SurvivalPlus148.uuid(object)));
            if (object6 == null) {
                return "default";
            }
            return String.valueOf(SurvivalPlus148.call0(object6, "getPrimaryGroup")).toLowerCase(Locale.ROOT);
        }
        catch (Throwable throwable) {
            return "default";
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void loadData() {
        Properties properties = DATA;
        synchronized (properties) {
            if (tagFile != null && tagFile.isFile()) {
                try (FileInputStream fileInputStream = new FileInputStream(tagFile);){
                    DATA.load(fileInputStream);
                }
                catch (IOException iOException) {
                    // empty catch block
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void saveAsync() {
        if (tagFile == null) {
            return;
        }
        Properties properties = new Properties();
        Properties properties2 = DATA;
        synchronized (properties2) {
            properties.putAll((Map<?, ?>)DATA);
        }
        CompletableFuture.runAsync(() -> {
            try (FileOutputStream fileOutputStream = new FileOutputStream(tagFile);){
                properties.store(fileOutputStream, "OnzeSMP chat tags");
            }
            catch (IOException iOException) {
                // empty catch block
            }
        });
    }

    private static boolean migrateBool(Object object, String string, boolean bl, boolean bl2) throws Throwable {
        Object object2 = SurvivalPlus148.callCompatible(object, "getBoolean", string, bl);
        if (object2 instanceof Boolean && (Boolean)object2 == bl) {
            SurvivalPlus148.callCompatible(object, "set", string, bl2);
            return true;
        }
        return false;
    }

    private static boolean migrateLong(Object object, String string, long l, long l2) throws Throwable {
        Object object2 = SurvivalPlus148.callCompatible(object, "getLong", string, l);
        if (object2 instanceof Number && ((Number)object2).longValue() == l) {
            SurvivalPlus148.callCompatible(object, "set", string, l2);
            return true;
        }
        return false;
    }

    private static boolean migrateDouble(Object object, String string, double d, double d2) throws Throwable {
        Object object2 = SurvivalPlus148.callCompatible(object, "getDouble", string, d);
        if (object2 instanceof Number && Math.abs(((Number)object2).doubleValue() - d) < 1.0E-4) {
            SurvivalPlus148.callCompatible(object, "set", string, d2);
            return true;
        }
        return false;
    }

    private static boolean requirePlayer(Object object) {
        if (SurvivalPlus148.isPlayer(object)) {
            return true;
        }
        SurvivalPlus148.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7cAlleen spelers kunnen dit gebruiken.");
        return false;
    }

    private static boolean isPlayer(Object object) {
        try {
            return SurvivalPlus148.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return SurvivalPlus148.bool(SurvivalPlus148.callCompatible(object, "hasPermission", string));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(SurvivalPlus148.call0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return "unknown";
        }
    }

    private static String name(Object object) {
        try {
            return String.valueOf(SurvivalPlus148.call0(object, "getName"));
        }
        catch (Throwable throwable) {
            return "?";
        }
    }

    private static Object getCommand(String string) throws Throwable {
        return SurvivalPlus148.callCompatible(plugin, "getCommand", string);
    }

    private static Object findPlayer(String string) throws Throwable {
        Class<?> clazz = SurvivalPlus148.cls("org.bukkit.Bukkit");
        return SurvivalPlus148.staticCall(clazz, "getPlayer", string);
    }

    private static Collection<?> online() throws Throwable {
        Class<?> clazz = SurvivalPlus148.cls("org.bukkit.Bukkit");
        return (Collection)SurvivalPlus148.staticCall(clazz, "getOnlinePlayers", new Object[0]);
    }

    private static void broadcast(String string) {
        try {
            for (Object obj : SurvivalPlus148.online()) {
                SurvivalPlus148.send(obj, string);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            SurvivalPlus148.callCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean isAir(Object object) {
        if (object == null) {
            return true;
        }
        try {
            String string = String.valueOf(SurvivalPlus148.call0(SurvivalPlus148.call0(object, "getType"), "name"));
            return string.equals("AIR");
        }
        catch (Throwable throwable) {
            return true;
        }
    }

    private static int count(Object object, String string) throws Throwable {
        int n = 0;
        Object object2 = SurvivalPlus148.call0(object, "getContents");
        int n2 = Array.getLength(object2);
        for (int i = 0; i < n2; ++i) {
            Object object3 = Array.get(object2, i);
            if (object3 == null || !string.equals(String.valueOf(SurvivalPlus148.call0(SurvivalPlus148.call0(object3, "getType"), "name")))) continue;
            n += ((Number)SurvivalPlus148.call0(object3, "getAmount")).intValue();
        }
        return n;
    }

    private static void take(Object object, String string, int n) throws Throwable {
        Object object2 = SurvivalPlus148.call0(object, "getContents");
        int n2 = Array.getLength(object2);
        for (int i = 0; i < n2 && n > 0; ++i) {
            Object object3 = Array.get(object2, i);
            if (object3 == null || !string.equals(String.valueOf(SurvivalPlus148.call0(SurvivalPlus148.call0(object3, "getType"), "name")))) continue;
            int n3 = ((Number)SurvivalPlus148.call0(object3, "getAmount")).intValue();
            int n4 = Math.min(n3, n);
            n -= n4;
            if ((n3 -= n4) <= 0) {
                SurvivalPlus148.callCompatible(object, "setItem", i, null);
                continue;
            }
            SurvivalPlus148.callCompatible(object3, "setAmount", n3);
        }
    }

    private static void give(Object object, String string, int n) throws Throwable {
        Object object2 = SurvivalPlus148.call0(object, "getInventory");
        while (n > 0) {
            Map map;
            int n2 = Math.min(64, n);
            Object object3 = SurvivalPlus148.itemStack(string, n2);
            Object object4 = Array.newInstance(SurvivalPlus148.cls("org.bukkit.inventory.ItemStack"), 1);
            Array.set(object4, 0, object3);
            Object object5 = SurvivalPlus148.callCompatible(object2, "addItem", object4);
            if (object5 instanceof Map && !(map = (Map)object5).isEmpty()) {
                Object object6 = SurvivalPlus148.call0(object, "getWorld");
                Object object7 = SurvivalPlus148.call0(object, "getLocation");
                for (Object v : map.values()) {
                    try {
                        SurvivalPlus148.callCompatible(object6, "dropItemNaturally", object7, v);
                    }
                    catch (Throwable throwable) {}
                }
            }
            n -= n2;
        }
    }

    private static Object itemStack(String string, int n) throws Throwable {
        Class<?> clazz = SurvivalPlus148.cls("org.bukkit.Material");
        Object obj = Enum.valueOf((Class)clazz, string);
        Class<?> clazz2 = SurvivalPlus148.cls("org.bukkit.inventory.ItemStack");
        try {
            return clazz2.getConstructor(clazz, Integer.TYPE).newInstance(obj, n);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            Object obj2 = clazz2.getConstructor(clazz).newInstance(obj);
            SurvivalPlus148.callCompatible(obj2, "setAmount", n);
            return obj2;
        }
    }

    private static String direction(float f) {
        if ((f = (f % 360.0f + 360.0f) % 360.0f) >= 315.0f || f < 45.0f) {
            return "Zuid";
        }
        if (f < 135.0f) {
            return "West";
        }
        if (f < 225.0f) {
            return "Noord";
        }
        return "Oost";
    }

    private static String tpsColor(double d) {
        return d >= 19.5 ? "\u00a7a" : (d >= 18.0 ? "\u00a7e" : "\u00a7c");
    }

    private static String fmt(double d) {
        return String.format(Locale.US, "%.2f", d);
    }

    private static double num(Object object) {
        return object instanceof Number ? ((Number)object).doubleValue() : 0.0;
    }

    private static boolean bool(Object object) {
        return object instanceof Boolean && (Boolean)object != false;
    }

    private static String pretty(String string) {
        if (string == null || string.isBlank()) {
            return "Member";
        }
        string = string.replace('_', ' ').replace('-', ' ');
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.split(" ")) {
            if (string2.isEmpty()) continue;
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string2.charAt(0))).append(string2.substring(1));
        }
        return stringBuilder.toString();
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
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

    private static Object call0(Object object, String string) throws Throwable {
        return SurvivalPlus148.callExact(object, string, new Class[0], new Object[0]);
    }

    private static Object callExact(Object object, String string, Class<?>[] classArray, Object[] objectArray) throws Throwable {
        Method method = object.getClass().getMethod(string, classArray);
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        if (object == null) {
            throw new NullPointerException(string + " target");
        }
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !SurvivalPlus148.compatible(method.getParameterTypes(), objectArray)) continue;
            try {
                return method.invoke(object, objectArray);
            }
            catch (IllegalArgumentException illegalArgumentException) {
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
        throw new NoSuchMethodException(object.getClass().getName() + "." + string);
    }

    private static Object staticCall(Class<?> clazz, String string, Object ... objectArray) throws Throwable {
        for (Method method : clazz.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals(string) || method.getParameterCount() != objectArray.length || !SurvivalPlus148.compatible(method.getParameterTypes(), objectArray)) continue;
            try {
                return method.invoke(null, objectArray);
            }
            catch (IllegalArgumentException illegalArgumentException) {
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = SurvivalPlus148.wrap(classArray[i])).isInstance(objectArray[i]))) continue;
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

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        String string = throwable.getMessage();
        return throwable.getClass().getSimpleName() + (String)(string == null ? "" : ": " + string);
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = SurvivalPlus148.call0(plugin, "getLogger");
            SurvivalPlus148.callCompatible(object, bl ? "warning" : "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        DATA = new Properties();
        AFK = ConcurrentHashMap.newKeySet();
        LAYING = ConcurrentHashMap.newKeySet();
        KEEP = new CopyOnWriteArrayList<Object>();
        TAGS = new LinkedHashMap();
        COMPRESS = new String[][]{{"COAL", "COAL_BLOCK"}, {"IRON_INGOT", "IRON_BLOCK"}, {"GOLD_INGOT", "GOLD_BLOCK"}, {"COPPER_INGOT", "COPPER_BLOCK"}, {"REDSTONE", "REDSTONE_BLOCK"}, {"LAPIS_LAZULI", "LAPIS_BLOCK"}, {"DIAMOND", "DIAMOND_BLOCK"}, {"EMERALD", "EMERALD_BLOCK"}, {"NETHERITE_INGOT", "NETHERITE_BLOCK"}};
    }

    private static boolean unlocked(Tag tag, Object object) {
        return FeaturePatch230.isUnlockedOrOriginal(tag, object);
    }

    private record Tag(String id, String label, String color, String requirement, String type, long value) {
    }

    private static interface Cmd {
        public void run(Object var1, String[] var2) throws Throwable;
    }
}

