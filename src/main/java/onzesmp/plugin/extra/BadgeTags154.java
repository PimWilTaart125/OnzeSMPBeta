/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import onzesmp.plugin.extra.ResourcePackBadges157;
import onzesmp.plugin.extra.StaffTagPermission155;

public final class BadgeTags154 {
    private static volatile boolean initialized;
    private static final String S = "\u00a7";

    private BadgeTags154() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        try {
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.SurvivalPlus148", true, classLoader);
            Field field = clazz.getDeclaredField("TAGS");
            field.setAccessible(true);
            LinkedHashMap linkedHashMap = (LinkedHashMap)field.get(null);
            if (linkedHashMap == null) {
                return;
            }
            Class<?> clazz2 = Class.forName("onzesmp.plugin.extra.SurvivalPlus148$Tag", true, classLoader);
            Constructor<?> constructor = clazz2.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            Method method = clazz2.getMethod("id", new Class[0]);
            Method method2 = clazz2.getMethod("label", new Class[0]);
            Method method3 = clazz2.getMethod("color", new Class[0]);
            Method method4 = clazz2.getMethod("requirement", new Class[0]);
            Method method5 = clazz2.getMethod("type", new Class[0]);
            Method method6 = clazz2.getMethod("value", new Class[0]);
            LinkedHashMap linkedHashMap2 = new LinkedHashMap(linkedHashMap);
            LinkedHashMap<String, Object> linkedHashMap3 = new LinkedHashMap<String, Object>();
            BadgeTags154.putRank(linkedHashMap3, constructor, "owner", "\u265b EIGENAAR", "\u00a7c\u00a7l", "Alleen OP of onzesmp.admin", "owner");
            BadgeTags154.putRank(linkedHashMap3, constructor, "developer", "\u2699 DEV", "\u00a7b\u00a7l", "Alleen OP of onzesmp.admin", "dev");
            BadgeTags154.putRank(linkedHashMap3, constructor, "hoofd_admin", "\u2605 HOOFD ADMIN", "\u00a74\u00a7l", "Alleen OP of onzesmp.admin", "hoofd_admin");
            BadgeTags154.putRank(linkedHashMap3, constructor, "admin", "\u25c6 ADMIN", "\u00a7c\u00a7l", "Alleen OP of onzesmp.admin", "admin");
            BadgeTags154.putRank(linkedHashMap3, constructor, "trial_admin", "\u25c7 TRIAL ADMIN", "\u00a76\u00a7l", "Alleen OP of onzesmp.admin", "trial_admin");
            BadgeTags154.putRank(linkedHashMap3, constructor, "hoofd_mod", "\u2694 HOOFD MOD", "\u00a79\u00a7l", "Alleen OP of onzesmp.admin", "hoofd_mod");
            BadgeTags154.putRank(linkedHashMap3, constructor, "mod", "\u26e8 MOD", "\u00a73\u00a7l", "Alleen OP of onzesmp.admin", "mod");
            BadgeTags154.putRank(linkedHashMap3, constructor, "helper", "\u271a HELPER", "\u00a7a\u00a7l", "Alleen OP of onzesmp.admin", "helper");
            BadgeTags154.putRank(linkedHashMap3, constructor, "trial_helper", "\u273f TRIAL HELPER", "\u00a72\u00a7l", "Alleen OP of onzesmp.admin", "trial_helper");
            Object v = linkedHashMap2.remove("creator");
            if (v != null) {
                linkedHashMap3.put("creator", BadgeTags154.recreate(constructor, v, method, method2, method3, method4, method5, method6, "\u25b6 CONTENT CREATOR", "\u00a7d\u00a7l"));
            }
            linkedHashMap2.remove("owner");
            linkedHashMap2.remove("developer");
            linkedHashMap2.remove("staff");
            for (Object object2 : linkedHashMap2.entrySet()) {
                Map.Entry entry = (Map.Entry)object2;
                Object v2 = entry.getValue();
                String string = String.valueOf(method.invoke(v2, new Object[0]));
                String string2 = String.valueOf(method2.invoke(v2, new Object[0]));
                String string3 = String.valueOf(method3.invoke(v2, new Object[0]));
                String string4 = String.valueOf(method5.invoke(v2, new Object[0]));
                String string5 = BadgeTags154.iconFor(string, string2, string4);
                String string6 = string5 + " " + string2.toUpperCase(Locale.ROOT);
                linkedHashMap3.put((String)entry.getKey(), BadgeTags154.recreate(constructor, v2, method, method2, method3, method4, method5, method6, string6, BadgeTags154.ensureBold(string3)));
            }
            linkedHashMap.clear();
            linkedHashMap.putAll(linkedHashMap3);
            try {
                Field field2 = clazz.getDeclaredField("DATA");
                field2.setAccessible(true);
                Properties properties = (Properties)field2.get(null);
                if (properties != null) {
                    for (String string : properties.stringPropertyNames()) {
                        if (!string.startsWith("tag.") || !"staff".equalsIgnoreCase(properties.getProperty(string))) continue;
                        properties.setProperty(string, "newbie");
                    }
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            BadgeTags154.log(object, "Badge tags geladen: " + linkedHashMap.size() + " tags met Nederlandse staff-ranks.");
        }
        catch (Throwable throwable) {
            BadgeTags154.log(object, "Badge tags konden niet laden: " + BadgeTags154.root(throwable));
        }
    }

    private static Object recreate(Constructor<?> constructor, Object object, Method method, Method method2, Method method3, Method method4, Method method5, Method method6, String string, String string2) throws Exception {
        return constructor.newInstance(String.valueOf(method.invoke(object, new Object[0])), string, string2, String.valueOf(method4.invoke(object, new Object[0])), String.valueOf(method5.invoke(object, new Object[0])), ((Number)method6.invoke(object, new Object[0])).longValue());
    }

    private static void putRank(LinkedHashMap<String, Object> linkedHashMap, Constructor<?> constructor, String string, String string2, String string3, String string4, String string5) throws Exception {
        linkedHashMap.put(string, constructor.newInstance(string, string2, string3, string4, "rank:" + string5, 0L));
    }

    private static String ensureBold(String string) {
        if (string == null || string.isBlank()) {
            string = "\u00a77";
        }
        return string.contains("\u00a7l") ? string : string + "\u00a7l";
    }

    private static String iconFor(String string, String string2, String string3) {
        String string4 = (string + " " + string2).toLowerCase(Locale.ROOT);
        if ("newbie".equals(string)) {
            return "\u273f";
        }
        if (string3 == null) {
            return "\u2726";
        }
        if (string3.equals("play")) {
            return "\u231a";
        }
        if (string3.equals("pkills")) {
            return "\u2694";
        }
        if (string3.equals("mkills")) {
            return "\u2620";
        }
        if (string3.equals("raids")) {
            return "\u2691";
        }
        if (string3.equals("fish") || string3.equals("swim")) {
            return "\u224b";
        }
        if (string3.equals("breed")) {
            return "\u2665";
        }
        if (string3.equals("jump")) {
            return "\u2191";
        }
        if (string3.equals("walk")) {
            return "\u279c";
        }
        if (string3.equals("sprint")) {
            return "\u26a1";
        }
        if (string3.equals("trade")) {
            return "\u25c6";
        }
        if (string3.equals("money")) {
            return "$";
        }
        if (string3.equals("gems")) {
            return "\u2666";
        }
        if (string3.equals("claims")) {
            return "\u2302";
        }
        if (string3.equals("messages")) {
            return "\u2709";
        }
        if (string3.startsWith("group:") || string3.startsWith("perm:")) {
            return "\u2605";
        }
        if (string4.contains("killer") || string4.contains("slayer") || string4.contains("reaper")) {
            return "\u2694";
        }
        if (string4.contains("rich") || string4.contains("million") || string4.contains("wealth")) {
            return "$";
        }
        return "\u2726";
    }

    public static int specialUnlock(Object object, Object object2) {
        return StaffTagPermission155.specialUnlock(object, object2);
    }

    private static String primaryGroup(Object object) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.SurvivalPlus148", true, object.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("lpGroup", Object.class);
            method.setAccessible(true);
            Object object2 = method.invoke(null, object);
            return BadgeTags154.normalize(String.valueOf(object2));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String normalize(String string) {
        if (string == null) {
            return "";
        }
        string = string.toLowerCase(Locale.ROOT).trim().replace('_', '-').replace(' ', '-');
        while (string.contains("--")) {
            string = string.replace("--", "-");
        }
        if (string.startsWith("onzesmp-")) {
            string = string.substring("onzesmp-".length());
        }
        return string;
    }

    private static boolean matches(String string, String string2) {
        string2 = BadgeTags154.normalize(string2);
        return switch (string) {
            case "owner" -> BadgeTags154.one(string2, "owner", "eigenaar");
            case "dev" -> BadgeTags154.one(string2, "dev", "developer");
            case "hoofd_admin" -> BadgeTags154.one(string2, "hoofd-admin", "hoofdadmin", "head-admin", "headadmin", "hooft-admin", "hooftadmin");
            case "admin" -> BadgeTags154.one(string2, "admin");
            case "trial_admin" -> BadgeTags154.one(string2, "trial-admin", "trialadmin", "trail-admin", "trailadmin");
            case "hoofd_mod" -> BadgeTags154.one(string2, "hoofd-mod", "hoofdmod", "head-mod", "headmod", "hooft-mod", "hooftmod", "hoofd-moderator");
            case "mod" -> BadgeTags154.one(string2, "mod", "moderator");
            case "helper" -> BadgeTags154.one(string2, "helper");
            case "trial_helper" -> BadgeTags154.one(string2, "trial-helper", "trialhelper", "trail-helper", "trailhelper");
            default -> false;
        };
    }

    private static boolean one(String string, String ... stringArray) {
        for (String string2 : stringArray) {
            if (!string2.equals(string)) continue;
            return true;
        }
        return false;
    }

    public static String render(Object object, String string) {
        return ResourcePackBadges157.render(object, string);
    }

    private static void log(Object object, String string) {
        try {
            Object object2 = object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]);
            object2.getClass().getMethod("info", String.class).invoke(object2, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }
}

