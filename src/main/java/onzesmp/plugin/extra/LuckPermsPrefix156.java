/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.GenericDeclaration;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Locale;
import java.util.UUID;

public final class LuckPermsPrefix156 {
    private LuckPermsPrefix156() {
    }

    public static String apply(String string, Object object) {
        if (string == null) {
            return "";
        }
        if (object == null) {
            return string;
        }
        try {
            String string2 = LuckPermsPrefix156.getPrefix(object);
            if (string2 == null || string2.isBlank()) {
                string2 = LuckPermsPrefix156.fallbackPrefix(LuckPermsPrefix156.rank(object));
            }
            if (string2 == null || string2.isBlank()) {
                return string;
            }
            if ((string2 = LuckPermsPrefix156.stripTrailingFormatting(string2)).isBlank()) {
                return string;
            }
            return LuckPermsPrefix156.colorize(string2) + " \u00a7r" + string;
        }
        catch (Throwable throwable) {
            return string;
        }
    }

    public static String applyChat(String string, Object object) {
        String string2 = LuckPermsPrefix156.apply(string, object);
        String string3 = LuckPermsPrefix156.chatColor(LuckPermsPrefix156.rank(object));
        return string2 + " \u00a78\u00bb " + string3;
    }


    /** Zet de LuckPerms-suffix direct achter de naam (vóór de » van de chatformatter). */
    public static String applySuffix(String string, Object object) {
        if (string == null || object == null) {
            return string;
        }
        try {
            String suffix = LuckPermsPrefix156.getSuffix(object);
            if (suffix == null || suffix.isBlank()) {
                return string;
            }
            return string + " \u00a7r" + LuckPermsPrefix156.colorize(suffix);
        } catch (Throwable throwable) {
            return string;
        }
    }

    private static String getSuffix(Object object) throws Throwable {
        Object user = LuckPermsPrefix156.getUser(object);
        if (user == null) {
            return null;
        }
        ClassLoader classLoader = LuckPermsPrefix156.class.getClassLoader();
        Class<?> userClass = Class.forName("net.luckperms.api.model.user.User", true, classLoader);
        Object cached = userClass.getMethod("getCachedData").invoke(user);
        if (cached == null) {
            return null;
        }
        Class<?> managerClass = Class.forName("net.luckperms.api.cacheddata.CachedDataManager", true, classLoader);
        Object meta = managerClass.getMethod("getMetaData").invoke(cached);
        if (meta == null) {
            return null;
        }
        Class<?> metaClass = Class.forName("net.luckperms.api.cacheddata.CachedMetaData", true, classLoader);
        Object suffix = metaClass.getMethod("getSuffix").invoke(meta);
        return suffix == null ? null : String.valueOf(suffix);
    }

    public static int homeLimit(Object object, String string) {
        String string2 = LuckPermsPrefix156.rank(object);
        if (string2 == null || string2.isBlank()) {
            string2 = LuckPermsPrefix156.normalizeRank(string);
        }
        return switch (string2) {
            case "taksi" -> 3;
            case "gold" -> 5;
            case "vipplus" -> 7;
            case "hero" -> 10;
            case "legend" -> 15;
            case "goat" -> 20;
            default -> 0;
        };
    }

    private static String fallbackPrefix(String string) {
        if (string == null) {
            return "";
        }
        return switch (string) {
            case "taksi" -> "&8[&#FFD400&l\u25c6 TAKSI&8]";
            case "gold" -> "&8[&#FFD700&l\u2605 GOLD&8]";
            case "vipplus" -> "&8[&#B45CFF&l\u2726 VIP+&8]";
            case "hero" -> "&8[&#FF8A24&l\u26a1 HERO&8]";
            case "legend" -> "&8[&#FF3B3B&l\u265b LEGEND&8]";
            case "goat" -> "&8[&#C026FF&l\u265a GOAT&8]";
            default -> "";
        };
    }

    private static String chatColor(String string) {
        if (string == null) {
            return "\u00a7f";
        }
        return switch (string) {
            case "taksi" -> "\u00a7e";
            case "gold" -> "\u00a76";
            case "vipplus" -> "\u00a7d";
            case "hero" -> LuckPermsPrefix156.hexLegacy("FF8A24");
            case "legend" -> LuckPermsPrefix156.hexLegacy("FF3B3B");
            case "goat" -> LuckPermsPrefix156.hexLegacy("C026FF");
            default -> "\u00a7f";
        };
    }

    private static String hexLegacy(String string) {
        StringBuilder stringBuilder = new StringBuilder("\u00a7x");
        for (char c : string.toCharArray()) {
            stringBuilder.append('\u00a7').append(c);
        }
        return stringBuilder.toString();
    }

    private static String rank(Object object) {
        block17: {
            GenericDeclaration genericDeclaration;
            Object object2;
            Object object3;
            if (object == null) {
                return "";
            }
            String[] stringArray = new String[]{"goat", "legend", "hero", "vipplus", "gold", "taksi"};
            try {
                object3 = LuckPermsPrefix156.class.getClassLoader();
                object2 = Class.forName("org.bukkit.entity.Player", true, (ClassLoader)object3);
                genericDeclaration = ((Class)object2).getMethod("hasPermission", String.class);
                for (String stringArray2 : stringArray) {
                    Object object4;
                    Object object5 = object4 = stringArray2.equals("vipplus") ? "vipplus" : stringArray2;
                    if (Boolean.TRUE.equals(((Method)genericDeclaration).invoke(object, "onzesmp.rank." + (String)object4))) {
                        return stringArray2;
                    }
                    if (Boolean.TRUE.equals(((Method)genericDeclaration).invoke(object, "group." + (String)object4))) {
                        return stringArray2;
                    }
                    if (!stringArray2.equals("vipplus") || !Boolean.TRUE.equals(((Method)genericDeclaration).invoke(object, "group.vip"))) continue;
                    return stringArray2;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                Object object6;
                object3 = LuckPermsPrefix156.getUser(object);
                if (object3 == null) break block17;
                try {
                    object2 = LuckPermsPrefix156.class.getClassLoader();
                    genericDeclaration = Class.forName("net.luckperms.api.model.user.User", true, (ClassLoader)object2);
                    object6 = ((Class)genericDeclaration).getMethod("getNodes", new Class[0]);
                    Object object7 = ((Method)object6).invoke(object3, new Object[0]);
                    if (object7 instanceof Collection) {
                        Collection collection = (Collection)object7;
                        for (String string : stringArray) {
                            for (Object e : collection) {
                                if (e == null) continue;
                                try {
                                    Class<?> throwable = Class.forName("net.luckperms.api.node.Node", true, (ClassLoader)object2);
                                    Object object8 = throwable.getMethod("getKey", new Class[0]).invoke(e, new Object[0]);
                                    String string2 = object8 == null ? "" : String.valueOf(object8).toLowerCase(Locale.ROOT);
                                    if (!LuckPermsPrefix156.matchesGroupKey(string2, string)) continue;
                                    return string;
                                }
                                catch (Throwable throwable) {
                                }
                            }
                        }
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                try {
                    object2 = LuckPermsPrefix156.class.getClassLoader();
                    genericDeclaration = Class.forName("net.luckperms.api.model.user.User", true, (ClassLoader)object2);
                    object6 = ((Class)genericDeclaration).getMethod("getPrimaryGroup", new Class[0]).invoke(object3, new Object[0]);
                    String string = object6 == null ? "" : String.valueOf(object6).toLowerCase(Locale.ROOT);
                    return LuckPermsPrefix156.normalizeRank(string);
                }
                catch (Throwable throwable) {
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return "";
    }

    private static boolean matchesGroupKey(String string, String string2) {
        if (string2.equals("vipplus")) {
            return string.equals("group.vipplus") || string.equals("group.vip+") || string.equals("group.vip");
        }
        return string.equals("group." + string2);
    }

    private static String normalizeRank(String string) {
        if (string == null) {
            return "";
        }
        if ((string = string.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "")).equals("vip+") || string.equals("vipplus") || string.equals("vip")) {
            return "vipplus";
        }
        if (string.equals("taksi") || string.equals("gold") || string.equals("hero") || string.equals("legend") || string.equals("goat")) {
            return string;
        }
        return "";
    }

    private static Object getUser(Object object) throws Throwable {
        ClassLoader classLoader = LuckPermsPrefix156.class.getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.entity.Player", true, classLoader);
        UUID uUID = (UUID)clazz.getMethod("getUniqueId", new Class[0]).invoke(object, new Object[0]);
        Class<?> clazz2 = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Object object2 = clazz2.getMethod("getServicesManager", new Class[0]).invoke(null, new Object[0]);
        if (object2 == null) {
            return null;
        }
        Class<?> clazz3 = Class.forName("org.bukkit.plugin.ServicesManager", true, classLoader);
        Class<?> clazz4 = Class.forName("net.luckperms.api.LuckPerms", true, classLoader);
        Object object3 = clazz3.getMethod("getRegistration", Class.class).invoke(object2, clazz4);
        if (object3 == null) {
            return null;
        }
        Class<?> clazz5 = Class.forName("org.bukkit.plugin.RegisteredServiceProvider", true, classLoader);
        Object object4 = clazz5.getMethod("getProvider", new Class[0]).invoke(object3, new Object[0]);
        if (object4 == null) {
            return null;
        }
        Object object5 = clazz4.getMethod("getUserManager", new Class[0]).invoke(object4, new Object[0]);
        if (object5 == null) {
            return null;
        }
        Class<?> clazz6 = Class.forName("net.luckperms.api.model.user.UserManager", true, classLoader);
        return clazz6.getMethod("getUser", UUID.class).invoke(object5, uUID);
    }

    private static String getPrefix(Object object) throws Throwable {
        Object object2 = LuckPermsPrefix156.getUser(object);
        if (object2 == null) {
            return "";
        }
        ClassLoader classLoader = LuckPermsPrefix156.class.getClassLoader();
        Class<?> clazz = Class.forName("net.luckperms.api.model.user.User", true, classLoader);
        Object object3 = clazz.getMethod("getCachedData", new Class[0]).invoke(object2, new Object[0]);
        if (object3 == null) {
            return "";
        }
        Class<?> clazz2 = Class.forName("net.luckperms.api.cacheddata.CachedDataManager", true, classLoader);
        Object object4 = clazz2.getMethod("getMetaData", new Class[0]).invoke(object3, new Object[0]);
        if (object4 == null) {
            return "";
        }
        Class<?> clazz3 = Class.forName("net.luckperms.api.cacheddata.CachedMetaData", true, classLoader);
        Object object5 = clazz3.getMethod("getPrefix", new Class[0]).invoke(object4, new Object[0]);
        return object5 == null ? "" : String.valueOf(object5);
    }

    private static String stripTrailingFormatting(String string) {
        boolean bl;
        String string2 = string == null ? "" : string;
        do {
            String string3;
            bl = !(string3 = string2.replaceFirst("(?i)(?:\\s|&[0-9A-FK-OR]|\u00a7[0-9A-FK-OR])+$", "")).equals(string2);
            string2 = string3;
        } while (bl);
        return string2.trim();
    }

    private static String colorize(String string) {
        if (string == null || string.isEmpty()) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder(string.length() + 16);
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '&' && i + 1 < string.length()) {
                String string2;
                if (string.charAt(i + 1) == '#' && i + 7 < string.length() && LuckPermsPrefix156.isHex(string2 = string.substring(i + 2, i + 8))) {
                    stringBuilder.append('\u00a7').append('x');
                    for (int j = 0; j < 6; ++j) {
                        stringBuilder.append('\u00a7').append(string2.charAt(j));
                    }
                    i += 7;
                    continue;
                }
                char c2 = Character.toLowerCase(string.charAt(i + 1));
                if ("0123456789abcdefklmnor".indexOf(c2) >= 0) {
                    stringBuilder.append('\u00a7').append(c2);
                    ++i;
                    continue;
                }
            }
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    private static boolean isHex(String string) {
        if (string == null || string.length() != 6) {
            return false;
        }
        for (int i = 0; i < 6; ++i) {
            char c = Character.toLowerCase(string.charAt(i));
            if (c >= '0' && c <= '9' || c >= 'a' && c <= 'f') continue;
            return false;
        }
        return true;
    }
}

