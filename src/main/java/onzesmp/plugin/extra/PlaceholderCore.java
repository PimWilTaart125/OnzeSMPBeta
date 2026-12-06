/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.Statistic
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;

public final class PlaceholderCore {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm").withZone(ZoneId.systemDefault());
    private static final DecimalFormat KD;

    private PlaceholderCore() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static String resolve(Object object, OfflinePlayer offlinePlayer, String string) {
        String string2;
        if (string == null) {
            return null;
        }
        switch (string2 = string.trim().toLowerCase(Locale.ROOT)) {
            case "online": {
                return String.valueOf(Bukkit.getOnlinePlayers().size());
            }
            case "max_players": {
                return String.valueOf(Bukkit.getMaxPlayers());
            }
            case "server_name": {
                return "OnzeSMP";
            }
            case "server_version": {
                return PlaceholderCore.safe(Bukkit.getVersion(), "Unknown");
            }
        }
        if (offlinePlayer == null) {
            return PlaceholderCore.defaultFor(string2);
        }
        try {
            switch (string2) {
                case "name": {
                    return PlaceholderCore.safe(offlinePlayer.getName(), "Unknown");
                }
                case "uuid": {
                    return String.valueOf(offlinePlayer.getUniqueId());
                }
                case "money": 
                case "balance": {
                    Object object2 = PlaceholderCore.field(object, "economyManager");
                    double d = PlaceholderCore.number(PlaceholderCore.invoke(object2, "getMoney", new Class[]{OfflinePlayer.class}, offlinePlayer)).doubleValue();
                    Object object3 = PlaceholderCore.invoke(object2, "formatMoney", new Class[]{Double.TYPE}, d);
                    return object3 != null ? String.valueOf(object3) : String.format(Locale.US, "%.2f", d);
                }
                case "money_raw": {
                    Object object4 = PlaceholderCore.field(object, "economyManager");
                    double d = PlaceholderCore.number(PlaceholderCore.invoke(object4, "getMoney", new Class[]{OfflinePlayer.class}, offlinePlayer)).doubleValue();
                    return String.format(Locale.US, "%.2f", d);
                }
                case "gems": {
                    Object object5 = PlaceholderCore.field(object, "economyManager");
                    long l = PlaceholderCore.number(PlaceholderCore.invoke(object5, "getGems", new Class[]{OfflinePlayer.class}, offlinePlayer)).longValue();
                    Object object6 = PlaceholderCore.invoke(object5, "formatGems", new Class[]{Long.TYPE}, l);
                    return object6 != null ? String.valueOf(object6) : String.valueOf(l);
                }
                case "gems_raw": {
                    Object object7 = PlaceholderCore.field(object, "economyManager");
                    return String.valueOf(PlaceholderCore.number(PlaceholderCore.invoke(object7, "getGems", new Class[]{OfflinePlayer.class}, offlinePlayer)).longValue());
                }
                case "playtime": {
                    long l = PlaceholderCore.playtimeSeconds(object, offlinePlayer.getUniqueId());
                    Object object8 = PlaceholderCore.field(object, "playerDataManager");
                    if (object8 != null) {
                        try {
                            Method method = object8.getClass().getMethod("formatDuration", Long.TYPE);
                            return String.valueOf(method.invoke(null, l));
                        }
                        catch (Throwable throwable) {
                            // empty catch block
                        }
                    }
                    return PlaceholderCore.formatDuration(l);
                }
                case "playtime_seconds": {
                    return String.valueOf(PlaceholderCore.playtimeSeconds(object, offlinePlayer.getUniqueId()));
                }
                case "deaths": {
                    return String.valueOf(PlaceholderCore.stat(offlinePlayer, Statistic.DEATHS));
                }
                case "kills": {
                    return String.valueOf(PlaceholderCore.stat(offlinePlayer, Statistic.PLAYER_KILLS));
                }
                case "kd": {
                    int n = PlaceholderCore.stat(offlinePlayer, Statistic.DEATHS);
                    int n2 = PlaceholderCore.stat(offlinePlayer, Statistic.PLAYER_KILLS);
                    double d = n == 0 ? (double)n2 : (double)n2 / (double)n;
                    DecimalFormat decimalFormat = KD;
                    synchronized (decimalFormat) {
                        return KD.format(d);
                    }
                }
                case "rank": {
                    return PlaceholderCore.rank(offlinePlayer);
                }
                case "claims": {
                    Object object9 = PlaceholderCore.field(object, "claimManager");
                    return String.valueOf(PlaceholderCore.number(PlaceholderCore.invoke(object9, "count", new Class[]{UUID.class}, offlinePlayer.getUniqueId())).intValue());
                }
                case "claimblocks": 
                case "claimblocks_available": {
                    Object object10 = PlaceholderCore.field(object, "claimManager");
                    return String.valueOf(PlaceholderCore.number(PlaceholderCore.invoke(object10, "getAvailableBlocks", new Class[]{UUID.class}, offlinePlayer.getUniqueId())).longValue());
                }
                case "claimblocks_used": {
                    Object object11 = PlaceholderCore.field(object, "claimManager");
                    return String.valueOf(PlaceholderCore.number(PlaceholderCore.invoke(object11, "getUsedBlocks", new Class[]{UUID.class}, offlinePlayer.getUniqueId())).longValue());
                }
                case "__removed_anticheat_flags": {
                    Object object12 = PlaceholderCore.field(object, "playerDataManager");
                    return String.valueOf(PlaceholderCore.number(PlaceholderCore.invoke(object12, "getTotalFlags", new Class[]{UUID.class}, offlinePlayer.getUniqueId())).longValue());
                }
                case "chatmode": {
                    Object object13 = PlaceholderCore.field(object, "playerDataManager");
                    Object object14 = PlaceholderCore.invoke(object13, "getChatMode", new Class[]{UUID.class}, offlinePlayer.getUniqueId());
                    return object14 == null ? "global" : String.valueOf(object14).toLowerCase(Locale.ROOT);
                }
                case "tpa_enabled": {
                    Object object15 = PlaceholderCore.field(object, "playerDataManager");
                    Object object16 = PlaceholderCore.invoke(object15, "isTpaEnabled", new Class[]{UUID.class}, offlinePlayer.getUniqueId());
                    return String.valueOf(object16 instanceof Boolean ? object16 : Boolean.TRUE);
                }
                case "spawnjoin_enabled": {
                    Object object17 = PlaceholderCore.field(object, "playerDataManager");
                    Object object18 = PlaceholderCore.invoke(object17, "isSpawnJoinEnabled", new Class[]{UUID.class}, offlinePlayer.getUniqueId());
                    return String.valueOf(object18 instanceof Boolean ? object18 : Boolean.TRUE);
                }
                case "ping": {
                    Player player = offlinePlayer.getPlayer();
                    return player == null ? "0" : String.valueOf(player.getPing());
                }
                case "world": {
                    Player player = offlinePlayer.getPlayer();
                    return player == null || player.getLocation().getWorld() == null ? "Offline" : player.getLocation().getWorld().getName();
                }
                case "x": {
                    return PlaceholderCore.coordinate(offlinePlayer, 0);
                }
                case "y": {
                    return PlaceholderCore.coordinate(offlinePlayer, 1);
                }
                case "z": {
                    return PlaceholderCore.coordinate(offlinePlayer, 2);
                }
                case "first_join": {
                    return PlaceholderCore.time(offlinePlayer.getFirstPlayed());
                }
                case "last_seen": {
                    return offlinePlayer.isOnline() ? "Online" : PlaceholderCore.time(offlinePlayer.getLastPlayed());
                }
                case "is_new": {
                    return String.valueOf(!offlinePlayer.hasPlayedBefore());
                }
                case "is_online": {
                    return String.valueOf(offlinePlayer.isOnline());
                }
            }
            return null;
        }
        catch (Throwable throwable) {
            return PlaceholderCore.defaultFor(string2);
        }
    }

    public static String[] identifiers() {
        return new String[]{"gems", "playtime"};
    }

    private static long playtimeSeconds(Object object, UUID uUID) throws Exception {
        Object object2 = PlaceholderCore.field(object, "playerDataManager");
        return PlaceholderCore.number(PlaceholderCore.invoke(object2, "getPlaytimeSeconds", new Class[]{UUID.class}, uUID)).longValue();
    }

    private static int stat(OfflinePlayer offlinePlayer, Statistic statistic) {
        Player player = offlinePlayer.getPlayer();
        if (player == null) {
            return 0;
        }
        try {
            return player.getStatistic(statistic);
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static String coordinate(OfflinePlayer offlinePlayer, int n) {
        Player player = offlinePlayer.getPlayer();
        if (player == null) {
            return "0";
        }
        Location location = player.getLocation();
        return switch (n) {
            case 0 -> String.valueOf(location.getBlockX());
            case 1 -> String.valueOf(location.getBlockY());
            default -> String.valueOf(location.getBlockZ());
        };
    }

    private static String rank(OfflinePlayer offlinePlayer) {
        try {
            Object object;
            Class<?> clazz = Class.forName("net.luckperms.api.LuckPermsProvider");
            Object object2 = clazz.getMethod("get", new Class[0]).invoke(null, new Object[0]);
            Object object3 = object2.getClass().getMethod("getUserManager", new Class[0]).invoke(object2, new Object[0]);
            Object object4 = object3.getClass().getMethod("getUser", UUID.class).invoke(object3, offlinePlayer.getUniqueId());
            if (object4 != null && (object = object4.getClass().getMethod("getPrimaryGroup", new Class[0]).invoke(object4, new Object[0])) != null) {
                return PlaceholderCore.title(String.valueOf(object));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "Member";
    }

    private static String title(String string) {
        if (string == null || string.isBlank() || string.equalsIgnoreCase("default")) {
            return "Member";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : string.split("[_\\- ]+")) {
            if (string2.isBlank()) continue;
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string2.charAt(0)));
            if (string2.length() <= 1) continue;
            stringBuilder.append(string2.substring(1).toLowerCase(Locale.ROOT));
        }
        return stringBuilder.isEmpty() ? "Member" : stringBuilder.toString();
    }

    private static Object field(Object object, String string) throws Exception {
        if (object == null) {
            return null;
        }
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

    private static Object invoke(Object object, String string, Class<?>[] classArray, Object ... objectArray) throws Exception {
        if (object == null) {
            return null;
        }
        Method method = object.getClass().getMethod(string, classArray);
        method.setAccessible(true);
        return method.invoke(object, objectArray);
    }

    private static Number number(Object object) {
        Number number;
        if (object instanceof Number) {
            Number number2 = (Number)object;
            number = number2;
        } else {
            number = 0;
        }
        return number;
    }

    private static String time(long l) {
        if (l <= 0L) {
            return "Onbekend";
        }
        return DATE.format(Instant.ofEpochMilli(l));
    }

    private static String formatDuration(long l) {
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

    private static String defaultFor(String string) {
        return switch (string) {
            case "money", "balance" -> "0,00";
            case "money_raw" -> "0.00";
            case "gems", "gems_raw", "playtime_seconds", "deaths", "kills", "claims", "claimblocks", "claimblocks_available", "claimblocks_used", "__removed_anticheat_flags", "ping", "x", "y", "z" -> "0";
            case "playtime" -> "0m";
            case "kd" -> "0.00";
            case "rank" -> "Member";
            case "chatmode" -> "global";
            case "tpa_enabled", "spawnjoin_enabled" -> "true";
            case "world" -> "Offline";
            case "first_join", "last_seen" -> "Onbekend";
            case "is_new" -> "true";
            case "is_online" -> "false";
            default -> null;
        };
    }

    private static String safe(String string, String string2) {
        return string == null || string.isBlank() ? string2 : string;
    }

    static {
        DecimalFormatSymbols decimalFormatSymbols = DecimalFormatSymbols.getInstance(Locale.US);
        KD = new DecimalFormat("0.00", decimalFormatSymbols);
    }
}

