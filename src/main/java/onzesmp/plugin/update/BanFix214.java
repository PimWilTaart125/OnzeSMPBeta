/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import onzesmp.feature.rewards.Season1Features;

public final class BanFix214 {
    static Object plugin;
    static Object manager;
    static Object data;
    static Object config;
    static Object oldBan;
    static Object banCommand;
    static final Map<UUID, Long> pending;
    static final Pattern PART;
    static final long MAX_SECONDS = 315360000L;

    public static void install(Object object2) throws Throwable {
        plugin = object2;
        Object object3 = Season1Features.invoke(object2, "getCommand", "tempban");
        manager = Season1Features.field(Season1Features.invoke(object3, "getExecutor", new Object[0]), "moderation");
        if (manager == null) {
            throw new IllegalStateException("Bestaande ModerationManager ontbreekt");
        }
        data = Season1Features.field(manager, "data");
        config = Season1Features.invoke(data, "get", new Object[0]);
        banCommand = Season1Features.invoke(object2, "getCommand", "ban");
        oldBan = Season1Features.invoke(banCommand, "getExecutor", new Object[0]);
        Season1Features.registerCommand("tempban", BanFix214::tempban);
        Season1Features.registerCommand("ban", BanFix214::ban);
        BanFix214.loadPending();
        BanFix214.sweep();
        Season1Features.event("org.bukkit.event.player.PlayerLoginEvent", "LOWEST", false, object -> {
            Object player = Season1Features.invoke(object, "getPlayer", new Object[0]);
            UUID uUID = Season1Features.uuid(player);
            if (Season1Features.invokeBoolean(manager, "isBanned", uUID)) {
                Object kickResult = Class.forName("org.bukkit.event.player.PlayerLoginEvent$Result").getField("KICK_BANNED").get(null);
                Season1Features.invoke(object, "disallow", kickResult, String.valueOf(Season1Features.invoke(manager, "banMessage", uUID)));
            }
        });
        Object object4 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        Season1Features.invoke(object4, "runTaskTimer", object2, (Runnable)() -> {
            try {
                BanFix214.sweep();
            }
            catch (Throwable throwable) {
                Season1Features.log("Tempban-verloopcontrole mislukt: " + String.valueOf(throwable));
            }
        }, 20L, 20L);
    }

    static long duration(String string) {
        if (string == null || string.length() > 64) {
            return -1L;
        }
        Matcher matcher = PART.matcher(string);
        int n = 0;
        long l = 0L;
        try {
            while (matcher.find()) {
                if (matcher.start() != n) {
                    return -1L;
                }
                long l2 = Long.parseLong(matcher.group(1));
                long l3 = switch (matcher.group(2).toLowerCase(Locale.ROOT)) {
                    case "s" -> 1L;
                    case "m" -> 60L;
                    case "h" -> 3600L;
                    case "d" -> 86400L;
                    default -> 604800L;
                };
                l = Math.addExact(l, Math.multiplyExact(l2, l3));
                n = matcher.end();
            }
        }
        catch (ArithmeticException | NumberFormatException runtimeException) {
            return -1L;
        }
        return n == string.length() && l > 0L && l <= 315360000L ? l : -1L;
    }

    static boolean looksLikeTime(String string) {
        return string != null && !string.isEmpty() && (Character.isDigit(string.charAt(0)) || string.charAt(0) == '-' || string.charAt(0) == '+');
    }

    static boolean ban(Object object, String[] stringArray) throws Throwable {
        if (!Season1Features.perm(object, "onzesmp.moderation.ban") && !Season1Features.perm(object, "onzesmp.moderation")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming.");
            return true;
        }
        if (stringArray.length >= 2 && BanFix214.looksLikeTime(stringArray[1])) {
            Season1Features.msg(object, "\u00a7c/ban is permanent. Er is geen ban uitgevoerd.");
            Season1Features.msg(object, "\u00a7bGebruik /tempban <speler> <tijd> [reden], bijvoorbeeld /tempban " + stringArray[0] + " 1h.");
            return true;
        }
        return Season1Features.invokeBoolean(oldBan, "onCommand", object, banCommand, "ban", stringArray);
    }

    static boolean tempban(Object object, String[] stringArray) throws Throwable {
        String string;
        if (!Season1Features.perm(object, "onzesmp.moderation")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming. Nodig: onzesmp.moderation.");
            return true;
        }
        if (stringArray.length < 2) {
            Season1Features.msg(object, "\u00a7b/tempban <speler> <tijd> [reden] \u00a77\u2014 30m, 2h, 7d, 1w of 1h30m.");
            return true;
        }
        long l = BanFix214.duration(stringArray[1]);
        if (l < 1L) {
            Season1Features.msg(object, "\u00a7cOngeldige tijd. Gebruik s/m/h/d/w, bijvoorbeeld 30m of 1h30m. Maximaal 3650 dagen.");
            return true;
        }
        Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getPlayerExact", stringArray[0]);
        if (object2 == null) {
            object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOfflinePlayerIfCached", stringArray[0]);
        }
        if (object2 == null || !stringArray[0].equalsIgnoreCase(String.valueOf(Season1Features.invoke(object2, "getName", new Object[0])))) {
            Season1Features.msg(object, "\u00a7cSpeler niet gevonden. Gebruik de volledige naam van een speler die eerder op deze server is geweest.");
            return true;
        }
        String string2 = string = stringArray.length > 2 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 2, stringArray.length)) : "Geen reden opgegeven";
        if (string.length() > 512 || string.chars().anyMatch(Character::isISOControl)) {
            Season1Features.msg(object, "\u00a7cDe reden mag maximaal 512 tekens bevatten, zonder controletekens.");
            return true;
        }
        UUID uUID = Season1Features.uuid(object2);
        Season1Features.invoke(manager, "ban", object2, l, string, Season1Features.name(object));
        long l2 = BanFix214.deadline(uUID);
        if (l2 <= 0L) {
            throw new IllegalStateException("Tijdelijke ban heeft geen eindtijd");
        }
        pending.put(uUID, l2);
        Season1Features.msg(object, "\u00a7a" + Season1Features.name(object2) + " is tijdelijk geband voor " + stringArray[1] + ". De ban vervalt automatisch.");
        Season1Features.log("[Tempban] " + Season1Features.name(object) + " -> " + Season1Features.name(object2) + ", " + l + " seconden.");
        return true;
    }

    static String root(UUID uUID) {
        return "players." + String.valueOf(uUID) + ".ban";
    }

    static long deadline(UUID uUID) throws Throwable {
        if (!Season1Features.invokeBoolean(config, "getBoolean", BanFix214.root(uUID) + ".active", false)) {
            return 0L;
        }
        return ((Number)Season1Features.invoke(config, "getLong", BanFix214.root(uUID) + ".until", 0L)).longValue();
    }

    static void loadPending() throws Throwable {
        pending.clear();
        Object object = Season1Features.invoke(config, "getConfigurationSection", "players");
        if (object == null) {
            return;
        }
        for (Object e : (Set)Season1Features.invoke(object, "getKeys", false)) {
            try {
                UUID uUID = UUID.fromString(String.valueOf(e));
                long l = BanFix214.deadline(uUID);
                if (l <= 0L) continue;
                pending.put(uUID, l);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
    }

    static void sweep() throws Throwable {
        long l = System.currentTimeMillis();
        for (UUID uUID : new ArrayList<UUID>(pending.keySet())) {
            if (pending.get(uUID) > l) continue;
            long l2 = BanFix214.deadline(uUID);
            if (l2 > l) {
                pending.put(uUID, l2);
                continue;
            }
            if (l2 > 0L) {
                Season1Features.invoke(manager, "isBanned", uUID);
            }
            pending.remove(uUID);
        }
    }

    static {
        pending = new HashMap<UUID, Long>();
        PART = Pattern.compile("([0-9]+)([smhdw])", 2);
    }
}

