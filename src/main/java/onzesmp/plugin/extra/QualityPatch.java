/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import onzesmp.plugin.update.Theme196;

public final class QualityPatch {
    private static volatile boolean initialized;
    private static Object commandProxy;

    private QualityPatch() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        try {
            QualityPatch.migrateChatDefaults(object);
        }
        catch (Throwable throwable) {
            QualityPatch.log(object, "Chat instellingen konden niet automatisch worden gemigreerd: " + QualityPatch.shortErr(throwable), true);
        }
        try {
            QualityPatch.wrapSmpCommand(object);
        }
        catch (Throwable throwable) {
            QualityPatch.log(object, "SMP commandmenu kon niet worden geladen: " + QualityPatch.shortErr(throwable), true);
        }
        QualityPatch.log(object, "Command & chat polish geladen.", false);
    }

    private static void migrateChatDefaults(Object object) throws Exception {
        Object object2 = object.getClass().getMethod("getConfig", new Class[0]).invoke(object, new Object[0]);
        boolean bl = false;
        bl |= QualityPatch.migrateLong(object2, "chat-safe.min-delay-ms", 900L, 500L);
        bl |= QualityPatch.migrateInt(object2, "chat-safe.max-messages-per-window", 6, 8);
        bl |= QualityPatch.migrateLong(object2, "chat-safe.duplicate-window-ms", 30000L, 8000L);
        bl |= QualityPatch.migrateInt(object2, "chat-safe.caps-min-letters", 6, 8);
        bl |= QualityPatch.migrateDouble(object2, "chat-safe.max-caps-ratio", 0.7, 0.8);
        bl |= QualityPatch.migrateInt(object2, "chat-safe.max-repeated-character", 6, 7);
        bl |= QualityPatch.migrateInt(object2, "chat-safe.max-repeated-word", 4, 5);
        bl |= QualityPatch.migrateInt(object2, "chat-safe.temp-block-after-violations", 3, 4);
        QualityPatch.set(object2, "quality-patch.chat-v2", Boolean.TRUE);
        object.getClass().getMethod("saveConfig", new Class[0]).invoke(object, new Object[0]);
        if (bl |= QualityPatch.migrateInt(object2, "chat-safe.temp-block-seconds", 10, 5)) {
            QualityPatch.log(object, "Chat Safe is minder agressief ingesteld om normale chat minder snel te blokkeren.", false);
        }
    }

    private static boolean migrateLong(Object object, String string, long l, long l2) throws Exception {
        long l3 = ((Number)object.getClass().getMethod("getLong", String.class, Long.TYPE).invoke(object, string, l)).longValue();
        if (l3 != l) {
            return false;
        }
        QualityPatch.set(object, string, l2);
        return true;
    }

    private static boolean migrateInt(Object object, String string, int n, int n2) throws Exception {
        int n3 = ((Number)object.getClass().getMethod("getInt", String.class, Integer.TYPE).invoke(object, string, n)).intValue();
        if (n3 != n) {
            return false;
        }
        QualityPatch.set(object, string, n2);
        return true;
    }

    private static boolean migrateDouble(Object object, String string, double d, double d2) throws Exception {
        Class[] classArray = new Class[]{String.class, Double.TYPE};
        Object[] objectArray = new Object[]{string, d};
        double d3 = ((Number)object.getClass().getMethod("getDouble", classArray).invoke(object, objectArray)).doubleValue();
        if (Math.abs(d3 - d) > 1.0E-6) {
            return false;
        }
        QualityPatch.set(object, string, d2);
        return true;
    }

    private static boolean getBoolean(Object object, String string, boolean bl) throws Exception {
        return (Boolean)object.getClass().getMethod("getBoolean", String.class, Boolean.TYPE).invoke(object, string, bl);
    }

    private static void set(Object object, String string, Object object2) throws Exception {
        object.getClass().getMethod("set", String.class, Object.class).invoke(object, string, object2);
    }

    private static void wrapSmpCommand(Object object) throws Exception {
        Method method2 = object.getClass().getMethod("getCommand", String.class);
        Object object2 = method2.invoke(object, "onzesmp");
        if (object2 == null) {
            return;
        }
        ClassLoader classLoader = object.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = object2.getClass().getMethod("getExecutor", new Class[0]).invoke(object2, new Object[0]);
        Object object5 = object2.getClass().getMethod("getTabCompleter", new Class[0]).invoke(object2, new Object[0]);
        InvocationHandler invocationHandler = (object4, method, objectArray) -> {
            String string = method.getName();
            if (method.getDeclaringClass() == Object.class) {
                return switch (string) {
                    case "toString" -> "OnzeSMP Quality Command Proxy";
                    case "hashCode" -> System.identityHashCode(object4);
                    case "equals" -> object4 == objectArray[0];
                    default -> null;
                };
            }
            if ("onCommand".equals(string)) {
                Object object5b = objectArray[0];
                String[] stringArray = objectArray[3] instanceof String[] ? (String[])objectArray[3] : new String[]{};
                return QualityPatch.handleSmp(object, object5b, stringArray, object3, method, objectArray);
            }
            if ("onTabComplete".equals(string)) {
                Object object6 = objectArray[0];
                String[] stringArray = objectArray[3] instanceof String[] ? (String[])objectArray[3] : new String[]{};
                return QualityPatch.completeSmp(object6, stringArray, object5, method, objectArray);
            }
            return null;
        };
        commandProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, invocationHandler);
        object2.getClass().getMethod("setExecutor", clazz).invoke(object2, commandProxy);
        object2.getClass().getMethod("setTabCompleter", clazz2).invoke(object2, commandProxy);
    }

    private static Object handleSmp(Object object, Object object2, String[] stringArray, Object object3, Method method, Object[] objectArray) throws Throwable {
        String string;
        if (stringArray.length == 0 || QualityPatch.is(stringArray[0], "help", "commands", "menu")) {
            QualityPatch.sendHelp(object2);
            return Boolean.TRUE;
        }
        String string2 = stringArray[0].toLowerCase(Locale.ROOT);
        if (string2.equals("chat")) {
            if (stringArray.length == 1) {
                if (QualityPatch.hasPermission(object2, "onzesmp.staffchat")) {
                    QualityPatch.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fChat: \u00a7b/global \u00a78\u2022 \u00a7e/near \u00a78\u2022 \u00a7d/staffchat");
                    QualityPatch.send(object2, "\u00a77Shortcuts: \u00a7b/g \u00a78\u2022 \u00a7e/local \u00a78\u2022 \u00a7d/sc");
                } else {
                    QualityPatch.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fChat: \u00a7b/global \u00a78\u2022 \u00a7e/near");
                    QualityPatch.send(object2, "\u00a77Shortcuts: \u00a7b/g \u00a78\u2022 \u00a7e/local");
                }
                return Boolean.TRUE;
            }
            String string3 = stringArray[1].toLowerCase(Locale.ROOT);
            if (string3.equals("global") || string3.equals("g")) {
                return QualityPatch.dispatch(object2, "global");
            }
            if (string3.equals("near") || string3.equals("local") || string3.equals("l")) {
                return QualityPatch.dispatch(object2, "near");
            }
            if (string3.equals("staff") || string3.equals("staffchat") || string3.equals("sc")) {
                return QualityPatch.dispatch(object2, "staffchat");
            }
            QualityPatch.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOnbekende chatmodus. \u00a77Gebruik global, near of staff.");
            return Boolean.TRUE;
        }
        if (string2.equals("discord")) {
            String string4 = QualityPatch.configString(object, "moderation.discord", "Niet ingesteld");
            QualityPatch.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fDiscord: \u00a7b" + string4);
            return Boolean.TRUE;
        }
        CharSequence charSequence = string2;
        int n = -1;
        switch (((String)charSequence).hashCode()) {
            case 109757599: {
                if (!((String)charSequence).equals("stats")) break;
                n = 0;
                break;
            }
            case -309425751: {
                if (!((String)charSequence).equals("profile")) break;
                n = 1;
                break;
            }
            case -309425961: {
                if (!((String)charSequence).equals("profiel")) break;
                n = 2;
                break;
            }
            case 3441010: {
                if (!((String)charSequence).equals("ping")) break;
                n = 3;
                break;
            }
            case 3526267: {
                if (!((String)charSequence).equals("seen")) break;
                n = 4;
                break;
            }
            case -1354750946: {
                if (!((String)charSequence).equals("coords")) break;
                n = 5;
                break;
            }
            case 1871919611: {
                if (!((String)charSequence).equals("coordinates")) break;
                n = 6;
                break;
            }
            case 108873975: {
                if (!((String)charSequence).equals("rules")) break;
                n = 7;
                break;
            }
            case -934799464: {
                if (!((String)charSequence).equals("regels")) break;
                n = 8;
                break;
            }
            case -1825293711: {
                if (!((String)charSequence).equals("serverinfo")) break;
                n = 9;
                break;
            }
            case 3237038: {
                if (!((String)charSequence).equals("info")) break;
                n = 10;
                break;
            }
            case 99460980: {
                if (!((String)charSequence).equals("homes")) break;
                n = 11;
                break;
            }
            case 3208415: {
                if (!((String)charSequence).equals("home")) break;
                n = 12;
                break;
            }
            case 112901867: {
                if (!((String)charSequence).equals("warps")) break;
                n = 13;
                break;
            }
            case 3641992: {
                if (!((String)charSequence).equals("warp")) break;
                n = 14;
                break;
            }
            case 109638523: {
                if (!((String)charSequence).equals("spawn")) break;
                n = 15;
                break;
            }
            case 3015911: {
                if (!((String)charSequence).equals("back")) break;
                n = 16;
                break;
            }
            case 113262: {
                if (!((String)charSequence).equals("rtp")) break;
                n = 17;
                break;
            }
            case 3169028: {
                if (!((String)charSequence).equals("gems")) break;
                n = 18;
                break;
            }
            case 1879712769: {
                if (!((String)charSequence).equals("playtime")) break;
                n = 19;
                break;
            }
            case 94921667: {
                if (!((String)charSequence).equals("crate")) break;
                n = 20;
                break;
            }
            case -1352395504: {
                if (!((String)charSequence).equals("crates")) break;
                n = 21;
                break;
            }
            case -1357946953: {
                if (!((String)charSequence).equals("claims")) break;
                n = 22;
                break;
            }
            case 94742588: {
                if (!((String)charSequence).equals("claim")) break;
                n = 23;
                break;
            }
            case 106198: {
                if (!((String)charSequence).equals("kit")) break;
                n = 24;
                break;
            }
            case 115045: {
                if (!((String)charSequence).equals("tpa")) break;
                n = 25;
                break;
            }
            case 110760: {
                if (!((String)charSequence).equals("pay")) break;
                n = 26;
            }
        }
        String string5;
        switch (n) {
            case 0: 
            case 1: 
            case 2: {
                string = "stats";
                break;
            }
            case 3: {
                string = "ping";
                break;
            }
            case 4: {
                string = "seen";
                break;
            }
            case 5: 
            case 6: {
                string = "coords";
                break;
            }
            case 7: 
            case 8: {
                string = "rules";
                break;
            }
            case 9: 
            case 10: {
                string = "serverinfo";
                break;
            }
            case 11: {
                string = "homes";
                break;
            }
            case 12: {
                string = "home";
                break;
            }
            case 13: {
                string = "warps";
                break;
            }
            case 14: {
                string = "warp";
                break;
            }
            case 15: {
                string = "spawn";
                break;
            }
            case 16: {
                string = "back";
                break;
            }
            case 17: {
                string = "rtp";
                break;
            }
            case 18: {
                string = "gems";
                break;
            }
            case 19: {
                string = "playtime";
                break;
            }
            case 20: 
            case 21: {
                string = "crate";
                break;
            }
            case 22: {
                string = "claims";
                break;
            }
            case 23: {
                string = "claim";
                break;
            }
            case 24: {
                string = "kit";
                break;
            }
            case 25: {
                string = "tpa";
                break;
            }
            case 26: {
                string = "pay";
                break;
            }
            default: {
                string = null;
            }
        }
        if (string != null) {
            charSequence = new StringBuilder(string);
            for (n = 1; n < stringArray.length; ++n) {
                ((StringBuilder)charSequence).append(' ').append(stringArray[n]);
            }
            return QualityPatch.dispatch(object2, ((StringBuilder)charSequence).toString());
        }
        if (object3 != null) {
            try {
                return method.invoke(object3, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
        QualityPatch.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOnbekend subcommand. \u00a77Gebruik \u00a7b/smp help\u00a77.");
        return Boolean.TRUE;
    }

    private static Object completeSmp(Object object, String[] stringArray, Object object2, Method method, Object[] objectArray) throws Throwable {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        if (stringArray.length <= 1) {
            linkedHashSet.addAll(List.of("help", "stats", "ping", "seen", "coords", "rules", "serverinfo", "discord", "chat", "spawn", "rtp", "homes", "warps", "gems", "playtime", "crate", "claims", "kit", "tpa", "pay"));
            if (QualityPatch.hasPermission(object, "onzesmp.admin")) {
                linkedHashSet.addAll(List.of("reload", "spawnprot", "jail", "unjail", "jailtime", "anticheat", "performance"));
            }
            QualityPatch.addOldCompletions(linkedHashSet, object2, method, objectArray);
            String string = stringArray.length == 0 ? "" : stringArray[0];
            return QualityPatch.filter(linkedHashSet, string);
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("chat")) {
            LinkedHashSet<String> linkedHashSet2 = new LinkedHashSet<String>(List.of("global", "near"));
            if (QualityPatch.hasPermission(object, "onzesmp.staffchat")) {
                linkedHashSet2.add("staff");
            }
            return QualityPatch.filter(linkedHashSet2, stringArray[1]);
        }
        QualityPatch.addOldCompletions(linkedHashSet, object2, method, objectArray);
        return new ArrayList<String>(linkedHashSet);
    }

    private static void addOldCompletions(Set<String> set, Object object, Method method, Object[] objectArray) throws Throwable {
        if (object == null) {
            return;
        }
        try {
            Object object2 = method.invoke(object, objectArray);
            if (object2 instanceof Collection) {
                Collection collection = (Collection)object2;
                for (Object e : collection) {
                    if (e == null) continue;
                    set.add(String.valueOf(e));
                }
            }
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static List<String> filter(Set<String> set, String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : set) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static void sendHelp(Object object) {
        QualityPatch.send(object, "\u00a78\u00a7m--------------------------------");
        QualityPatch.send(object, "\u00a7b\u00a7lOnzeSMP \u00a7fCommand Menu");
        QualityPatch.send(object, "\u00a77Survival \u00a78\u00bb \u00a7b/spawn \u00a78\u2022 \u00a7b/rtp \u00a78\u2022 \u00a7b/homes \u00a78\u2022 \u00a7b/warps");
        QualityPatch.send(object, "\u00a77Speler   \u00a78\u00bb \u00a7b/stats \u00a78\u2022 \u00a7b/playtime \u00a78\u2022 \u00a7b/gems \u00a78\u2022 \u00a7b/claims");
        QualityPatch.send(object, "\u00a77Sociaal  \u00a78\u00bb \u00a7b/tpa <speler> \u00a78\u2022 \u00a7b/pay <speler> <bedrag>");
        if (QualityPatch.hasPermission(object, "onzesmp.staffchat")) {
            QualityPatch.send(object, "\u00a77Chat     \u00a78\u00bb \u00a7b/global \u00a78\u2022 \u00a7e/near \u00a78\u2022 \u00a7d/staffchat");
        } else {
            QualityPatch.send(object, "\u00a77Chat     \u00a78\u00bb \u00a7b/global \u00a78\u2022 \u00a7e/near");
        }
        QualityPatch.send(object, "\u00a77Server   \u00a78\u00bb \u00a7b/rules \u00a78\u2022 \u00a7b/serverinfo \u00a78\u2022 \u00a7b/smp discord");
        QualityPatch.send(object, "\u00a77Tip: \u00a7fJe kunt ook \u00a7b/smp stats\u00a7f, \u00a7b/smp chat near\u00a7f, enz. gebruiken.");
        if (QualityPatch.hasPermission(object, "onzesmp.admin")) {
            QualityPatch.send(object, "\u00a7cAdmin    \u00a78\u00bb \u00a7f/smp reload \u00a78\u2022 \u00a7f/smp spawnprot \u00a78\u2022 \u00a7f/smp jail \u00a78\u2022 \u00a7f/smp anticheat");
        }
        QualityPatch.send(object, "\u00a78\u00a7m--------------------------------");
    }

    private static boolean dispatch(Object object, String string) {
        try {
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.command.CommandSender", true, classLoader);
            clazz.getMethod("dispatchCommand", clazz2, String.class).invoke(null, object, string);
            return true;
        }
        catch (Throwable throwable) {
            QualityPatch.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cDat command kon niet worden uitgevoerd.");
            return true;
        }
    }

    private static boolean hasPermission(Object object, String string) {
        try {
            Object object2 = object.getClass().getMethod("hasPermission", String.class).invoke(object, string);
            return Boolean.TRUE.equals(object2);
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
            object.getClass().getMethod("sendMessage", String.class).invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String configString(Object object, String string, String string2) {
        try {
            Object object2 = object.getClass().getMethod("getConfig", new Class[0]).invoke(object, new Object[0]);
            Object object3 = object2.getClass().getMethod("getString", String.class, String.class).invoke(object2, string, string2);
            return object3 == null ? string2 : String.valueOf(object3);
        }
        catch (Throwable throwable) {
            return string2;
        }
    }

    private static boolean is(String string, String ... stringArray) {
        if (string == null) {
            return false;
        }
        for (String string2 : stringArray) {
            if (!string.equalsIgnoreCase(string2)) continue;
            return true;
        }
        return false;
    }

    private static void log(Object object, String string, boolean bl) {
        try {
            Object object2 = object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]);
            object2.getClass().getMethod(bl ? "warning" : "info", String.class).invoke(object2, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String shortErr(Throwable throwable) {
        if (throwable == null) {
            return "onbekende fout";
        }
        Throwable throwable2 = throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null ? ((InvocationTargetException)throwable).getCause() : throwable;
        String string = throwable2.getMessage();
        return throwable2.getClass().getSimpleName() + (String)(string == null || string.isBlank() ? "" : ": " + string);
    }
}

