/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import onzesmp.plugin.update.Theme196;

public final class LeaderboardSystem162 {
    private static final String PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77";
    private static final String TAG_PREFIX = "onzesmp_leaderbord:";
    private static final Map<Integer, Object> DISPLAYS = new ConcurrentHashMap<Integer, Object>();
    private static final DecimalFormat MONEY;
    private static Object plugin;
    private static Object economy;
    private static Object playerData;
    private static File dataFile;
    private static final Properties DATA;
    private static volatile boolean initialized;

    private LeaderboardSystem162() {
    }

    public static synchronized void shutdown() {
        for (Integer n : new ArrayList<Integer>(DISPLAYS.keySet())) {
            LeaderboardSystem162.removeDisplayOnly(n);
        }
        DISPLAYS.clear();
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            economy = LeaderboardSystem162.fieldValue(object, "economyManager");
            playerData = LeaderboardSystem162.fieldValue(object, "playerDataManager");
            File file = (File)LeaderboardSystem162.call0(object, "getDataFolder");
            if (!file.exists()) {
                file.mkdirs();
            }
            dataFile = new File(file, "leaderboards.properties");
            LeaderboardSystem162.load();
            LeaderboardSystem162.hookCommand();
            LeaderboardSystem162.schedule(LeaderboardSystem162::restoreAll, 40L);
            LeaderboardSystem162.scheduleRepeating(LeaderboardSystem162::refreshAllSafe, 1200L, 1200L);
            LeaderboardSystem162.log("Nederlandse leaderboards geladen (" + LeaderboardSystem162.boardIds().size() + ").", false);
        }
        catch (Throwable throwable) {
            LeaderboardSystem162.log("Leaderboards konden niet laden: " + LeaderboardSystem162.root(throwable), true);
        }
    }

    private static void hookCommand() throws Throwable {
        Object object2 = LeaderboardSystem162.call(plugin, "getCommand", "leaderbordcreate");
        if (object2 == null) {
            LeaderboardSystem162.log("Command /leaderbordcreate ontbreekt in plugin.yml.", true);
            return;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, (object, method, objectArray) -> {
            String string = method.getName();
            if ("onCommand".equals(string)) {
                Object object2b = objectArray[0];
                String[] stringArray = objectArray[3] instanceof String[] ? (String[])objectArray[3] : new String[]{};
                return LeaderboardSystem162.handle(object2b, stringArray);
            }
            if ("onTabComplete".equals(string)) {
                String[] stringArray = objectArray[3] instanceof String[] ? (String[])objectArray[3] : new String[]{};
                return LeaderboardSystem162.tab(stringArray);
            }
            if ("toString".equals(string)) {
                return "OnzeSMP-LeaderboardCommand";
            }
            if ("hashCode".equals(string)) {
                return System.identityHashCode(object);
            }
            if ("equals".equals(string)) {
                return object == objectArray[0];
            }
            return LeaderboardSystem162.defaultValue(method.getReturnType());
        });
        LeaderboardSystem162.call(object2, "setExecutor", object3);
        LeaderboardSystem162.call(object2, "setTabCompleter", object3);
    }

    private static boolean handle(Object object, String[] stringArray) {
        try {
            if (!LeaderboardSystem162.isPlayer(object)) {
                LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Dit command kan alleen in-game worden gebruikt.");
                return true;
            }
            boolean bl = LeaderboardSystem162.bool(LeaderboardSystem162.call0(object, "isOp"));
            boolean bl2 = LeaderboardSystem162.bool(LeaderboardSystem162.call(object, "hasPermission", "onzesmp.admin"));
            if (!bl && !bl2) {
                LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe hebt hier geen toestemming voor.");
                return true;
            }
            if (stringArray.length == 0) {
                LeaderboardSystem162.help(object);
                return true;
            }
            String string = LeaderboardSystem162.normalize(stringArray[0]);
            if (string.equals("lijst") || string.equals("list")) {
                LeaderboardSystem162.listBoards(object);
                return true;
            }
            if (string.equals("vernieuw") || string.equals("refresh")) {
                LeaderboardSystem162.refreshAllSafe();
                LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aAlle leaderboards zijn vernieuwd.");
                return true;
            }
            if (string.equals("verwijderalles") || string.equals("deleteall")) {
                for (int n : new ArrayList<Integer>(LeaderboardSystem162.boardIds())) {
                    LeaderboardSystem162.removeBoard(n);
                }
                LeaderboardSystem162.save();
                LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aAlle leaderboards zijn verwijderd.");
                return true;
            }
            if (string.equals("verwijder") || string.equals("delete")) {
                int n;
                if (stringArray.length < 2) {
                    LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cGebruik: /leaderbordcreate verwijder <id>");
                    return true;
                }
                try {
                    n = Integer.parseInt(stringArray[1]);
                }
                catch (NumberFormatException numberFormatException) {
                    LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDat is geen geldig leaderboard-ID.");
                    return true;
                }
                if (!LeaderboardSystem162.hasBoard(n)) {
                    LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cLeaderboard #" + n + " bestaat niet.");
                    return true;
                }
                LeaderboardSystem162.removeBoard(n);
                LeaderboardSystem162.save();
                LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aLeaderboard #" + n + " is verwijderd.");
                return true;
            }
            String string2 = LeaderboardSystem162.canonicalType(string);
            if (string2 == null) {
                LeaderboardSystem162.help(object);
                return true;
            }
            Object object2 = LeaderboardSystem162.call0(object, "getLocation");
            Object object3 = LeaderboardSystem162.call0(object2, "clone");
            LeaderboardSystem162.call(object3, "add", 0.0, 2.6, 0.0);
            Object object4 = LeaderboardSystem162.call0(object3, "getWorld");
            if (object4 == null) {
                LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDe wereld kon niet worden gevonden.");
                return true;
            }
            int n = LeaderboardSystem162.nextId();
            DATA.setProperty("board." + n + ".type", string2);
            DATA.setProperty("board." + n + ".world", String.valueOf(LeaderboardSystem162.call0(object4, "getName")));
            DATA.setProperty("board." + n + ".x", String.valueOf(LeaderboardSystem162.num(LeaderboardSystem162.call0(object3, "getX"))));
            DATA.setProperty("board." + n + ".y", String.valueOf(LeaderboardSystem162.num(LeaderboardSystem162.call0(object3, "getY"))));
            DATA.setProperty("board." + n + ".z", String.valueOf(LeaderboardSystem162.num(LeaderboardSystem162.call0(object3, "getZ"))));
            LeaderboardSystem162.save();
            LeaderboardSystem162.spawnOrReplace(n);
            LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aLeaderboard \u00a7f#" + n + " \u00a7ais gemaakt: \u00a7f" + LeaderboardSystem162.displayType(string2) + "\u00a7a.");
            LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a77Hij vernieuwt automatisch iedere 60 seconden.");
            return true;
        }
        catch (Throwable throwable) {
            LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cEr ging iets mis bij het leaderboard.");
            LeaderboardSystem162.log("Leaderboard command error: " + LeaderboardSystem162.root(throwable), true);
            return true;
        }
    }

    private static List<String> tab(String[] stringArray) {
        if (stringArray.length <= 1) {
            String string = stringArray.length == 0 ? "" : LeaderboardSystem162.normalize(stringArray[0]);
            List<String> list = Arrays.asList("kills", "geld", "playtime", "deaths", "gems", "lijst", "verwijder", "verwijderalles", "vernieuw");
            ArrayList<String> arrayList = new ArrayList<String>();
            for (String string2 : list) {
                if (!string2.startsWith(string)) continue;
                arrayList.add(string2);
            }
            return arrayList;
        }
        if (stringArray.length == 2 && (LeaderboardSystem162.normalize(stringArray[0]).equals("verwijder") || LeaderboardSystem162.normalize(stringArray[0]).equals("delete"))) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (int n : LeaderboardSystem162.boardIds()) {
                arrayList.add(String.valueOf(n));
            }
            return arrayList;
        }
        return Collections.emptyList();
    }

    private static void help(Object object) {
        LeaderboardSystem162.send(object, "\u00a78\u00a7m--------------------------------");
        LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f\u00a7lLeaderboard Beheer");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate kills \u00a78- \u00a7fVerslagen spelers");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate geld \u00a78- \u00a7fRijkste spelers");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate playtime \u00a78- \u00a7fMeeste speeltijd");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate deaths \u00a78- \u00a7fMeeste sterfgevallen");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate gems \u00a78- \u00a7fMeeste Gems");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate lijst \u00a78- \u00a7fBekijk gemaakte leaderboards");
        LeaderboardSystem162.send(object, "\u00a77/leaderbordcreate verwijder <id> \u00a78- \u00a7fVerwijder \u00e9\u00e9n leaderboard");
        LeaderboardSystem162.send(object, "\u00a78\u00a7m--------------------------------");
    }

    private static void listBoards(Object object) {
        List<Integer> list = LeaderboardSystem162.boardIds();
        if (list.isEmpty()) {
            LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Er zijn nog geen leaderboards gemaakt.");
            return;
        }
        LeaderboardSystem162.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fLeaderboards");
        for (int n : list) {
            String string = DATA.getProperty("board." + n + ".type", "onbekend");
            String string2 = DATA.getProperty("board." + n + ".world", "?");
            int n2 = (int)LeaderboardSystem162.dbl(DATA.getProperty("board." + n + ".x"), 0.0);
            int n3 = (int)LeaderboardSystem162.dbl(DATA.getProperty("board." + n + ".y"), 0.0);
            int n4 = (int)LeaderboardSystem162.dbl(DATA.getProperty("board." + n + ".z"), 0.0);
            LeaderboardSystem162.send(object, "\u00a78#" + n + " \u00a7b" + LeaderboardSystem162.displayType(string) + " \u00a78\u2022 \u00a77" + string2 + " \u00a7f" + n2 + ", " + n3 + ", " + n4);
        }
    }

    private static void restoreAll() {
        try {
            for (int n : LeaderboardSystem162.boardIds()) {
                LeaderboardSystem162.spawnOrReplace(n);
            }
        }
        catch (Throwable throwable) {
            LeaderboardSystem162.log("Leaderboards herstellen mislukt: " + LeaderboardSystem162.root(throwable), true);
        }
    }

    private static void refreshAllSafe() {
        for (int n : LeaderboardSystem162.boardIds()) {
            try {
                Object object = DISPLAYS.get(n);
                if (object == null || !LeaderboardSystem162.bool(LeaderboardSystem162.call0(object, "isValid"))) {
                    LeaderboardSystem162.spawnOrReplace(n);
                    continue;
                }
                LeaderboardSystem162.updateDisplay(n, object);
            }
            catch (Throwable throwable) {
                LeaderboardSystem162.log("Leaderboard #" + n + " vernieuwen mislukt: " + LeaderboardSystem162.root(throwable), true);
            }
        }
    }

    private static void spawnOrReplace(int n) throws Throwable {
        Class<?> clazz;
        Object obj;
        LeaderboardSystem162.removeDisplayOnly(n);
        String string = DATA.getProperty("board." + n + ".type");
        String string2 = DATA.getProperty("board." + n + ".world");
        if (string == null || string2 == null) {
            return;
        }
        Class<?> clazz2 = Class.forName("org.bukkit.Bukkit", true, plugin.getClass().getClassLoader());
        Object object = LeaderboardSystem162.staticCall(clazz2, "getWorld", string2);
        if (object == null) {
            return;
        }
        Class<?> clazz3 = LeaderboardSystem162.cls("org.bukkit.Location");
        Constructor<?> constructor = clazz3.getConstructor(LeaderboardSystem162.cls("org.bukkit.World"), Double.TYPE, Double.TYPE, Double.TYPE);
        Object obj2 = constructor.newInstance(object, LeaderboardSystem162.dbl(DATA.getProperty("board." + n + ".x"), 0.0), LeaderboardSystem162.dbl(DATA.getProperty("board." + n + ".y"), 0.0), LeaderboardSystem162.dbl(DATA.getProperty("board." + n + ".z"), 0.0));
        Object object2 = LeaderboardSystem162.call(object, "spawnEntity", obj2, obj = Enum.valueOf((Class)(clazz = LeaderboardSystem162.cls("org.bukkit.entity.EntityType")), "TEXT_DISPLAY"));
        if (object2 == null) {
            return;
        }
        try {
            LeaderboardSystem162.call(object2, "addScoreboardTag", TAG_PREFIX + n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            LeaderboardSystem162.call(object2, "setPersistent", false);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            LeaderboardSystem162.call(object2, "setShadowed", true);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            LeaderboardSystem162.call(object2, "setSeeThrough", false);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            LeaderboardSystem162.call(object2, "setLineWidth", 360);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            Class<?> clazz4 = LeaderboardSystem162.cls("org.bukkit.entity.Display$Billboard");
            Object obj3 = Enum.valueOf((Class)clazz4, "CENTER");
            LeaderboardSystem162.call(object2, "setBillboard", obj3);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        DISPLAYS.put(n, object2);
        DATA.setProperty("board." + n + ".entity", String.valueOf(LeaderboardSystem162.call0(object2, "getUniqueId")));
        LeaderboardSystem162.save();
        LeaderboardSystem162.updateDisplay(n, object2);
    }

    private static void updateDisplay(int n, Object object) throws Throwable {
        String string = DATA.getProperty("board." + n + ".type", "geld");
        List<Row> list = LeaderboardSystem162.top(string, 10);
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("\u00a7b\u00a7l\u2726 ONZESMP \u2726\n");
        stringBuilder.append("\u00a7f\u00a7l").append(LeaderboardSystem162.titleFor(string)).append("\n");
        stringBuilder.append("\u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\n");
        if (list.isEmpty()) {
            stringBuilder.append("\u00a77Nog geen gegevens");
        } else {
            for (int i = 0; i < list.size(); ++i) {
                Row row = list.get(i);
                String string2 = i == 0 ? "\u00a76\u00a7l1." : (i == 1 ? "\u00a77\u00a7l2." : (i == 2 ? "\u00a7c\u00a7l3." : "\u00a78" + (i + 1) + "."));
                stringBuilder.append(string2).append(" \u00a7f").append(row.name).append(" \u00a78\u00bb \u00a7b").append(LeaderboardSystem162.formatValue(string, row.value));
                if (i + 1 >= list.size()) continue;
                stringBuilder.append('\n');
            }
        }
        LeaderboardSystem162.setDisplayText(object, stringBuilder.toString());
    }

    private static List<Row> top(String string, int n) throws Throwable {
        Object object = LeaderboardSystem162.staticCall(LeaderboardSystem162.cls("org.bukkit.Bukkit"), "getOfflinePlayers", new Object[0]);
        int n2 = object == null ? 0 : Array.getLength(object);
        ArrayList<Row> arrayList = new ArrayList<Row>();
        for (int i = 0; i < n2; ++i) {
            Object object2;
            String string2;
            Object object3 = Array.get(object, i);
            if (object3 == null || (string2 = String.valueOf(LeaderboardSystem162.call0(object3, "getName"))) == null || string2.equals("null") || string2.isBlank() || !((object2 = LeaderboardSystem162.call0(object3, "getUniqueId")) instanceof UUID)) continue;
            UUID uUID = (UUID)object2;
            double d = switch (string) {
                case "geld" -> LeaderboardSystem162.number(LeaderboardSystem162.call(economy, "getMoney", object3));
                case "gems" -> LeaderboardSystem162.number(LeaderboardSystem162.call(economy, "getGems", object3));
                case "playtime" -> LeaderboardSystem162.number(LeaderboardSystem162.call(playerData, "getPlaytimeSeconds", uUID));
                case "kills" -> LeaderboardSystem162.vanillaStat(uUID, "minecraft:player_kills");
                case "deaths" -> LeaderboardSystem162.vanillaStat(uUID, "minecraft:deaths");
                default -> 0.0;
            };
            if (!(d > 0.0)) continue;
            arrayList.add(new Row(string2, d));
        }
        arrayList.sort((row, row2) -> {
            int n3 = Double.compare(row2.value, row.value);
            return n3 != 0 ? n3 : row.name.compareToIgnoreCase(row2.name);
        });
        return arrayList.size() > n ? new ArrayList<Row>(arrayList.subList(0, n)) : arrayList;
    }

    private static long vanillaStat(UUID uUID, String string) {
        try {
            Object object = LeaderboardSystem162.staticCall(LeaderboardSystem162.cls("org.bukkit.Bukkit"), "getWorlds", new Object[0]);
            if (!(object instanceof List) || ((List)object).isEmpty()) {
                return 0L;
            }
            Object e = ((List)object).get(0);
            File file = (File)LeaderboardSystem162.call0(e, "getWorldFolder");
            File file2 = new File(new File(file, "stats"), String.valueOf(uUID) + ".json");
            if (!file2.isFile()) {
                return 0L;
            }
            String string2 = Files.readString(file2.toPath(), StandardCharsets.UTF_8);
            Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(string) + "\\\"\\s*:\\s*(\\d+)");
            Matcher matcher = pattern.matcher(string2);
            return matcher.find() ? Long.parseLong(matcher.group(1)) : 0L;
        }
        catch (Throwable throwable) {
            return 0L;
        }
    }

    private static void setDisplayText(Object object, String string) throws Throwable {
        try {
            LeaderboardSystem162.call(object, "setText", string);
            return;
        }
        catch (Throwable throwable) {
            Class<?> clazz = LeaderboardSystem162.cls("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer");
            Object object2 = LeaderboardSystem162.staticCall(clazz, "legacySection", new Object[0]);
            Object object3 = LeaderboardSystem162.call(object2, "deserialize", string);
            LeaderboardSystem162.call(object, "text", object3);
            return;
        }
    }

    private static String formatValue(String string, double d) {
        switch (string) {
            case "geld": {
                return "\u20ac" + MONEY.format(d);
            }
            case "playtime": {
                return LeaderboardSystem162.duration((long)d);
            }
            case "gems": {
                return String.format(Locale.GERMANY, "%,d", (long)d) + " Gems";
            }
        }
        return String.format(Locale.GERMANY, "%,d", (long)d);
    }

    private static String duration(long l) {
        long l2 = l / 86400L;
        long l3 = (l %= 86400L) / 3600L;
        long l4 = (l %= 3600L) / 60L;
        if (l2 > 0L) {
            return l2 + "d " + l3 + "u";
        }
        if (l3 > 0L) {
            return l3 + "u " + l4 + "m";
        }
        return l4 + "m";
    }

    private static String titleFor(String string) {
        switch (string) {
            case "kills": {
                return "TOP 10 VERSLAGEN SPELERS";
            }
            case "geld": {
                return "TOP 10 GELD";
            }
            case "playtime": {
                return "TOP 10 SPEELTIJD";
            }
            case "deaths": {
                return "TOP 10 STERFGEVALLEN";
            }
            case "gems": {
                return "TOP 10 GEMS";
            }
        }
        return "TOP 10";
    }

    private static String displayType(String string) {
        switch (string) {
            case "kills": {
                return "Verslagen spelers";
            }
            case "geld": {
                return "Geld";
            }
            case "playtime": {
                return "Speeltijd";
            }
            case "deaths": {
                return "Sterfgevallen";
            }
            case "gems": {
                return "Gems";
            }
        }
        return string;
    }

    private static String canonicalType(String string) {
        switch (string) {
            case "kills": 
            case "kill": {
                return "kills";
            }
            case "geld": 
            case "money": {
                return "geld";
            }
            case "playtime": 
            case "speeltijd": {
                return "playtime";
            }
            case "deaths": 
            case "death": 
            case "sterfgevallen": {
                return "deaths";
            }
            case "gems": 
            case "gem": {
                return "gems";
            }
        }
        return null;
    }

    private static void removeBoard(int n) {
        LeaderboardSystem162.removeDisplayOnly(n);
        String string = "board." + n + ".";
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object object : DATA.keySet()) {
            if (!String.valueOf(object).startsWith(string)) continue;
            arrayList.add(String.valueOf(object));
        }
        for (String string2 : arrayList) {
            DATA.remove(string2);
        }
    }

    private static void removeDisplayOnly(int n) {
        String string;
        Object object = DISPLAYS.remove(n);
        if (object != null) {
            try {
                LeaderboardSystem162.call0(object, "remove");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        if ((string = DATA.getProperty("board." + n + ".entity")) != null) {
            try {
                Object object2 = LeaderboardSystem162.staticCall(LeaderboardSystem162.cls("org.bukkit.Bukkit"), "getEntity", UUID.fromString(string));
                if (object2 != null) {
                    LeaderboardSystem162.call0(object2, "remove");
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    private static boolean hasBoard(int n) {
        return DATA.getProperty("board." + n + ".type") != null;
    }

    private static int nextId() {
        int n = 0;
        for (int n2 : LeaderboardSystem162.boardIds()) {
            if (n2 <= n) continue;
            n = n2;
        }
        return n + 1;
    }

    private static List<Integer> boardIds() {
        TreeSet<Integer> treeSet = new TreeSet<Integer>();
        for (Object object : DATA.keySet()) {
            String string = String.valueOf(object);
            if (!string.startsWith("board.") || !string.endsWith(".type")) continue;
            String string2 = string.substring(6, string.length() - 5);
            try {
                treeSet.add(Integer.parseInt(string2));
            }
            catch (NumberFormatException numberFormatException) {}
        }
        return new ArrayList<Integer>(treeSet);
    }

    private static synchronized void load() throws IOException {
        DATA.clear();
        if (dataFile.isFile()) {
            try (FileInputStream fileInputStream = new FileInputStream(dataFile);){
                DATA.load(fileInputStream);
            }
        }
    }

    private static synchronized void save() {
        if (dataFile == null) {
            return;
        }
        try (FileOutputStream fileOutputStream = new FileOutputStream(dataFile);){
            DATA.store(fileOutputStream, "OnzeSMP Nederlandse Leaderboards");
        }
        catch (IOException iOException) {
            LeaderboardSystem162.log("leaderboards.properties opslaan mislukt: " + iOException.getMessage(), true);
        }
    }

    private static void schedule(Runnable runnable, long l) throws Throwable {
        Object object = LeaderboardSystem162.staticCall(LeaderboardSystem162.cls("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        LeaderboardSystem162.call(object, "runTaskLater", plugin, runnable, l);
    }

    private static void scheduleRepeating(Runnable runnable, long l, long l2) throws Throwable {
        Object object = LeaderboardSystem162.staticCall(LeaderboardSystem162.cls("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        LeaderboardSystem162.call(object, "runTaskTimer", plugin, runnable, l, l2);
    }

    private static boolean isPlayer(Object object) {
        try {
            return LeaderboardSystem162.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        if (object == null) {
            return;
        }
        try {
            LeaderboardSystem162.call(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object fieldValue(Object object, String string) throws Throwable {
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

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object call0(Object object, String string) throws Throwable {
        return LeaderboardSystem162.call(object, string, new Object[0]);
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Throwable {
        if (object == null) {
            throw new NullPointerException("target " + string);
        }
        Method method = LeaderboardSystem162.findCompatible(object.getClass(), string, objectArray);
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object staticCall(Class<?> clazz, String string, Object ... objectArray) throws Throwable {
        Method method = LeaderboardSystem162.findCompatible(clazz, string, objectArray);
        try {
            return method.invoke(null, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Method findCompatible(Class<?> clazz, String string, Object ... objectArray) throws NoSuchMethodException {
        Object object = clazz.getMethods();
        int n = ((Method[])object).length;
        for (int i = 0; i < n; ++i) {
            Method method = ((Method[])object)[i];
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !LeaderboardSystem162.compatible(method.getParameterTypes(), objectArray)) continue;
            return method;
        }
        for (object = clazz; object != null; object = ((Class)object).getSuperclass()) {
            for (Method method : ((Class)object).getDeclaredMethods()) {
                if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !LeaderboardSystem162.compatible(method.getParameterTypes(), objectArray)) continue;
                method.setAccessible(true);
                return method;
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string + "/" + objectArray.length);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            Class<?> clazz2;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz2 = LeaderboardSystem162.wrap(classArray[i])).isAssignableFrom(clazz = LeaderboardSystem162.wrap(objectArray[i].getClass())) && (!Number.class.isAssignableFrom(clazz2) || !Number.class.isAssignableFrom(clazz)))) continue;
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
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static boolean bool(Object object) {
        return object instanceof Boolean && (Boolean)object != false;
    }

    private static double number(Object object) {
        return object instanceof Number ? ((Number)object).doubleValue() : 0.0;
    }

    private static double num(Object object) {
        return LeaderboardSystem162.number(object);
    }

    private static double dbl(String string, double d) {
        try {
            return Double.parseDouble(string);
        }
        catch (Exception exception) {
            return d;
        }
    }

    private static String normalize(String string) {
        return string == null ? "" : string.toLowerCase(Locale.ROOT).trim();
    }

    private static Object defaultValue(Class<?> clazz) {
        if (clazz == Void.TYPE) {
            return null;
        }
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

    private static void log(String string, boolean bl) {
        try {
            Object object = LeaderboardSystem162.call0(plugin, "getLogger");
            LeaderboardSystem162.call(object, bl ? "warning" : "info", "Leaderboards: " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + (String)(throwable.getMessage() == null ? "" : ": " + throwable.getMessage());
    }

    static {
        DATA = new Properties();
        DecimalFormatSymbols decimalFormatSymbols = new DecimalFormatSymbols(new Locale("nl", "NL"));
        MONEY = new DecimalFormat("#,##0.##", decimalFormatSymbols);
    }

    private static final class Row {
        final String name;
        final double value;

        Row(String string, double d) {
            this.name = string;
            this.value = d;
        }
    }
}

