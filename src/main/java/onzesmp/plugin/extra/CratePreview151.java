/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import onzesmp.plugin.extra.ChoiceCrateSystem148;
import onzesmp.plugin.update.Theme196;

public final class CratePreview151 {
    private CratePreview151() {
    }

    public static String normalize(String string) {
        String string2;
        if (string == null) {
            return null;
        }
        return switch (string2 = string.toLowerCase(Locale.ROOT).replace("_crate", "").replace("crate", "").trim()) {
            case "daily", "common", "rare", "epic", "weekly", "end" -> string2;
            default -> null;
        };
    }

    public static String[] previewPool(String string) {
        try {
            String string2 = CratePreview151.normalize(string);
            if (string2 == null) {
                return new String[0];
            }
            List<?> list = CratePreview151.pool(string2);
            String[] stringArray = new String[list.size()];
            for (int i = 0; i < list.size(); ++i) {
                stringArray[i] = CratePreview151.fieldString(list.get(i), "display");
            }
            return stringArray;
        }
        catch (Throwable throwable) {
            return new String[]{"Preview tijdelijk niet beschikbaar"};
        }
    }

    public static void open(Object object, String string, Object object2) throws Throwable {
        Object object3;
        int n;
        int n2;
        String string2 = CratePreview151.normalize(string);
        if (string2 == null) {
            CratePreview151.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cOnbekende crate. \u00a77Gebruik daily, common, rare, epic, weekly of end.");
            return;
        }
        List<?> list = CratePreview151.pool(string2);
        Object object4 = CratePreview151.callChoice("createInventory", new Class[]{Integer.TYPE, String.class}, 54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f" + CratePreview151.crateName(string2) + " Preview");
        Object object5 = string2;
        int n3 = -1;
        switch (((String)object5).hashCode()) {
            case 95346201: {
                if (!((String)object5).equals("daily")) break;
                n3 = 0;
                break;
            }
            case -1354814997: {
                if (!((String)object5).equals("common")) break;
                n3 = 1;
                break;
            }
            case 3493026: {
                if (!((String)object5).equals("rare")) break;
                n3 = 2;
                break;
            }
            case 3119877: {
                if (!((String)object5).equals("epic")) break;
                n3 = 3;
                break;
            }
            case -791707519: {
                if (!((String)object5).equals("weekly")) break;
                n3 = 4;
                break;
            }
            case 100571: {
                if (!((String)object5).equals("end")) break;
                n3 = 5;
            }
        }
        String string3 = switch (n3) {
            case 0 -> "LIGHT_BLUE_STAINED_GLASS_PANE";
            case 1 -> "GRAY_STAINED_GLASS_PANE";
            case 2 -> "BLUE_STAINED_GLASS_PANE";
            case 3 -> "PURPLE_STAINED_GLASS_PANE";
            case 4 -> "YELLOW_STAINED_GLASS_PANE";
            case 5 -> "MAGENTA_STAINED_GLASS_PANE";
            default -> "LIGHT_BLUE_STAINED_GLASS_PANE";
        };
        object5 = CratePreview151.callChoice("item", new Class[]{String.class, String.class, List.class}, string3, "\u00a7r", List.of());
        for (n3 = 0; n3 < 54; ++n3) {
            n2 = n3 / 9;
            n = n3 % 9;
            if (n2 != 0 && n2 != 5 && n != 0 && n != 8) continue;
            CratePreview151.setItem(object4, n3, object5);
        }
        int[] nArray = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        n2 = Math.min(nArray.length, list.size());
        for (n = 0; n < n2; ++n) {
            object3 = list.get(n);
            String string4 = CratePreview151.fieldString(object3, "display");
            String string5 = CratePreview151.fieldString(object3, "icon");
            int n4 = Math.max(1, CratePreview151.fieldInt(object3, "amount"));
            if (string5 == null || string5.isBlank()) {
                string5 = "CHEST";
            }
            Object object6 = CratePreview151.callChoice("itemAmount", new Class[]{String.class, Integer.TYPE, String.class, List.class}, string5, Math.min(64, n4), "\u00a7f\u00a7l" + string4, List.of("\u00a77Mogelijke reward uit deze crate.", "", "\u00a7bPreview \u00a78\u2022 \u00a77geen key wordt gebruikt"));
            CratePreview151.setItem(object4, nArray[n], object6);
        }
        String string6 = switch (string2) {
            case "daily" -> "CLOCK";
            case "weekly" -> "NETHER_STAR";
            case "end" -> "ENDER_EYE";
            default -> "CHEST";
        };
        object3 = CratePreview151.callChoice("item", new Class[]{String.class, String.class, List.class}, string6, "\u00a7b\u00a7l" + CratePreview151.crateName(string2), List.of("\u00a77Dit zijn alle mogelijke rewards.", "\u00a77Open de fysieke crate met \u00a7fRIGHT-CLICK\u00a77.", "", "\u00a7aJe verbruikt hier geen key."));
        CratePreview151.setItem(object4, 49, object3);
        CratePreview151.callChoice("openInventory", new Class[]{Object.class, Object.class}, object, object4);
        try {
            CratePreview151.callChoice("play", new Class[]{Object.class, String.class, Float.TYPE, Float.TYPE}, object, "ui.button.click", Float.valueOf(0.7f), Float.valueOf(1.2f));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static List<?> pool(String string) throws Throwable {
        Method method = ChoiceCrateSystem148.class.getDeclaredMethod("pool", String.class);
        method.setAccessible(true);
        try {
            return (List)method.invoke(null, string);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object callChoice(String string, Class<?>[] classArray, Object ... objectArray) throws Throwable {
        Method method = ChoiceCrateSystem148.class.getDeclaredMethod(string, classArray);
        method.setAccessible(true);
        try {
            return method.invoke(null, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        Method method = ChoiceCrateSystem148.class.getDeclaredMethod("setItem", Object.class, Integer.TYPE, Object.class);
        method.setAccessible(true);
        try {
            method.invoke(null, object, n, object2);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static String fieldString(Object object, String string) throws Exception {
        Field field = object.getClass().getDeclaredField(string);
        field.setAccessible(true);
        Object object2 = field.get(object);
        return object2 == null ? "" : String.valueOf(object2);
    }

    private static int fieldInt(Object object, String string) throws Exception {
        Field field = object.getClass().getDeclaredField(string);
        field.setAccessible(true);
        return field.getInt(object);
    }

    private static String crateName(String string) {
        return switch (string) {
            case "daily" -> "Daily Crate";
            case "common" -> "Common Crate";
            case "rare" -> "Rare Crate";
            case "epic" -> "Epic Crate";
            case "weekly" -> "Weekly Crate";
            case "end" -> "End Crate";
            default -> "Crate";
        };
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            object.getClass().getMethod("sendMessage", String.class).invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

