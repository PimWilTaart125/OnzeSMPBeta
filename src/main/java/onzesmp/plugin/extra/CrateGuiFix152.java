/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CrateGuiFix152 {
    private static final String S = "\u00a7";

    private CrateGuiFix152() {
    }

    public static Object make(String string, int n, String string2, List<String> list) throws Throwable {
        Object object;
        String string3 = CrateGuiFix152.endIdFromDisplay(string2);
        Object object2 = object = string3 == null ? null : CrateGuiFix152.createEndItem(string3);
        if (object == null) {
            object = CrateGuiFix152.createVanilla(string, n);
        }
        if (object == null) {
            return null;
        }
        if (string3 == null) {
            CrateGuiFix152.setAmount(object, CrateGuiFix152.clampAmount(n));
        }
        CrateGuiFix152.applyMeta(object, string, n, string2, list, string3 != null);
        return object;
    }

    private static int clampAmount(int n) {
        return Math.max(1, Math.min(64, n));
    }

    private static Object createVanilla(String string, int n) throws Throwable {
        ClassLoader classLoader = CrateGuiFix152.class.getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), string);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        try {
            return clazz2.getConstructor(clazz, Integer.TYPE).newInstance(enum_, CrateGuiFix152.clampAmount(n));
        }
        catch (NoSuchMethodException noSuchMethodException) {
            Object obj = clazz2.getConstructor(clazz).newInstance(enum_);
            CrateGuiFix152.setAmount(obj, CrateGuiFix152.clampAmount(n));
            return obj;
        }
    }

    private static void setAmount(Object object, int n) {
        try {
            Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack", true, CrateGuiFix152.class.getClassLoader());
            clazz.getMethod("setAmount", Integer.TYPE).invoke(object, n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object createEndItem(String string) {
        try {
            ClassLoader classLoader = CrateGuiFix152.class.getClassLoader();
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ExtraBootstrap", true, classLoader);
            Field field = clazz.getDeclaredField("crateManager");
            field.setAccessible(true);
            Object object = field.get(null);
            if (object == null) {
                return null;
            }
            Method method = object.getClass().getDeclaredMethod("createEndItem", String.class);
            method.setAccessible(true);
            return method.invoke(object, string);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static void applyMeta(Object object, String string, int n, String string2, List<String> list, boolean bl) {
        try {
            ClassLoader classLoader = CrateGuiFix152.class.getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, classLoader);
            Object object2 = clazz.getMethod("getItemMeta", new Class[0]).invoke(object, new Object[0]);
            if (object2 == null) {
                return;
            }
            Method method = clazz2.getMethod("setDisplayName", String.class);
            Method method2 = clazz2.getMethod("getDisplayName", new Class[0]);
            Method method3 = clazz2.getMethod("getLore", new Class[0]);
            Method method4 = clazz2.getMethod("setLore", List.class);
            String string3 = null;
            try {
                string3 = String.valueOf(method2.invoke(object2, new Object[0]));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            boolean bl2 = CrateGuiFix152.containsIgnoreColor(list, "GESELECTEERD");
            Object object3 = bl && string3 != null && !string3.isBlank() ? (bl2 ? "\u00a7a\u2714 " + string3 : string3) : (string2 == null || string2.isBlank() ? CrateGuiFix152.pretty(string) : string2);
            method.invoke(object2, object3);
            ArrayList<String> arrayList = new ArrayList<String>();
            if (bl) {
                try {
                    Object object4 = method3.invoke(object2, new Object[0]);
                    if (object4 instanceof List) {
                        List list2 = (List)object4;
                        for (Object e : list2) {
                            if (e == null) continue;
                            arrayList.add(String.valueOf(e));
                        }
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                if (!arrayList.isEmpty() && list != null && !list.isEmpty()) {
                    arrayList.add("");
                }
            } else if (CrateGuiFix152.isReward(string2)) {
                arrayList.add("\u00a78OnzeSMP Crate Reward");
                arrayList.add("");
                arrayList.add("\u00a77Type: \u00a7f" + CrateGuiFix152.category(string, string2));
                if (n > 1) {
                    arrayList.add("\u00a77Aantal: \u00a7fx" + n);
                }
                if (CrateGuiFix152.looksMoney(string2)) {
                    arrayList.add("\u00a77Waarde: \u00a7a" + CrateGuiFix152.stripColors(string2));
                }
                if (CrateGuiFix152.looksGems(string2)) {
                    arrayList.add("\u00a77Gems: \u00a7d" + CrateGuiFix152.stripColors(string2));
                }
                CrateGuiFix152.addUsefulDescription(arrayList, string);
                if (list != null && !list.isEmpty()) {
                    arrayList.add("");
                }
            }
            if (list != null) {
                arrayList.addAll(list);
            }
            method4.invoke(object2, arrayList);
            clazz.getMethod("setItemMeta", clazz2).invoke(object, object2);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean isReward(String string) {
        String string2 = CrateGuiFix152.stripColors(string).toLowerCase(Locale.ROOT);
        if (string2.isBlank()) {
            return false;
        }
        return !string2.contains("confirm") && !string2.contains("sluiten") && !string2.contains("select 1 reward") && !string2.contains("key wordt") && !string2.contains("preview") && !string2.equals("terug") && !string2.contains("volgende pagina") && !string2.contains("vorige pagina");
    }

    private static boolean containsIgnoreColor(List<String> list, String string) {
        if (list == null) {
            return false;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        for (String string3 : list) {
            if (!CrateGuiFix152.stripColors(string3).toLowerCase(Locale.ROOT).contains(string2)) continue;
            return true;
        }
        return false;
    }

    private static boolean looksMoney(String string) {
        String string2 = CrateGuiFix152.stripColors(string);
        return string2.contains("\u20ac") || string2.startsWith("$");
    }

    private static boolean looksGems(String string) {
        return CrateGuiFix152.stripColors(string).toLowerCase(Locale.ROOT).contains("gem");
    }

    private static String category(String string, String string2) {
        String string3;
        String string4 = string3 = string == null ? "" : string.toUpperCase(Locale.ROOT);
        if (CrateGuiFix152.looksMoney(string2)) {
            return "Geld";
        }
        if (CrateGuiFix152.looksGems(string2)) {
            return "Gems";
        }
        if (string3.endsWith("_SWORD") || string3.equals("BOW") || string3.equals("CROSSBOW") || string3.equals("TRIDENT")) {
            return "Wapen";
        }
        if (string3.endsWith("_PICKAXE") || string3.endsWith("_AXE") || string3.endsWith("_SHOVEL") || string3.endsWith("_HOE")) {
            return "Tool";
        }
        if (string3.endsWith("_HELMET") || string3.endsWith("_CHESTPLATE") || string3.endsWith("_LEGGINGS") || string3.endsWith("_BOOTS")) {
            return "Armor";
        }
        if (string3.contains("DIAMOND") || string3.contains("EMERALD") || string3.contains("INGOT") || string3.contains("SCRAP") || string3.equals("REDSTONE")) {
            return "Resource";
        }
        if (string3.contains("APPLE") || string3.contains("BEEF") || string3.contains("STEAK") || string3.contains("BREAD") || string3.contains("CARROT") || string3.contains("POTATO")) {
            return "Food";
        }
        if (string3.contains("LOG") || string3.contains("STONE") || string3.contains("BRICK") || string3.contains("CONCRETE") || string3.contains("GLASS")) {
            return "Building";
        }
        if (string3.contains("TOTEM") || string3.contains("SHULKER") || string3.contains("EXPERIENCE") || string3.contains("ENDER")) {
            return "Special / Utility";
        }
        return "Survival Reward";
    }

    private static void addUsefulDescription(List<String> list, String string) {
        if (string == null) {
            return;
        }
        String string2 = string.toUpperCase(Locale.ROOT);
        if (string2.endsWith("_PICKAXE")) {
            list.add("\u00a77Gebruik: \u00a7fMining");
        } else if (string2.endsWith("_SWORD")) {
            list.add("\u00a77Gebruik: \u00a7fCombat");
        } else if (string2.endsWith("_AXE")) {
            list.add("\u00a77Gebruik: \u00a7fHout / Combat");
        } else if (string2.endsWith("_HELMET") || string2.endsWith("_CHESTPLATE") || string2.endsWith("_LEGGINGS") || string2.endsWith("_BOOTS")) {
            list.add("\u00a77Gear: \u00a7f" + CrateGuiFix152.pretty(string));
        } else if (string2.equals("TOTEM_OF_UNDYING")) {
            list.add("\u00a77Special: \u00a7fRedt je van de dood");
        } else if (string2.equals("EXPERIENCE_BOTTLE")) {
            list.add("\u00a77Gebruik: \u00a7fXP verzamelen");
        }
    }

    private static String endIdFromDisplay(String string) {
        String string2 = CrateGuiFix152.stripColors(string).toLowerCase(Locale.ROOT);
        if (string2.contains("end pickaxe")) {
            return "pickaxe";
        }
        if (string2.contains("end sword")) {
            return "sword";
        }
        if (string2.contains("end axe")) {
            return "axe";
        }
        if (string2.contains("end shovel")) {
            return "shovel";
        }
        if (string2.contains("end hoe")) {
            return "hoe";
        }
        if (string2.contains("end bow")) {
            return "bow";
        }
        if (string2.contains("end helmet")) {
            return "helmet";
        }
        if (string2.contains("end chestplate")) {
            return "chestplate";
        }
        if (string2.contains("end leggings")) {
            return "leggings";
        }
        if (string2.contains("end boots")) {
            return "boots";
        }
        return null;
    }

    private static String stripColors(String string) {
        if (string == null) {
            return "";
        }
        StringBuilder stringBuilder = new StringBuilder(string.length());
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c == '\u00a7' && i + 1 < string.length()) {
                ++i;
                continue;
            }
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    private static String pretty(String string) {
        if (string == null || string.isBlank()) {
            return "Reward";
        }
        String[] stringArray = string.toLowerCase(Locale.ROOT).split("_");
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
}

