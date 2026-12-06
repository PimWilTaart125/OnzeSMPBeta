/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.Locale;
import java.util.Set;
import onzesmp.util.Reflect;

public final class Permissions197 {
    private static final ThreadLocal<String> context = new ThreadLocal();

    private Permissions197() {
    }

    public static String node(String string) {
        return switch (string.toLowerCase(Locale.ROOT)) {
            case "mute", "unmute", "kick", "ban", "unban" -> "onzesmp.moderation." + string;
            case "fly" -> "onzesmp.staff.fly";
            case "gm", "gms", "gmc", "gma", "gmsp" -> "onzesmp.staff.gamemode";
            default -> null;
        };
    }

    public static int targetIndex(String string) {
        return string.equals("gm") ? 1 : 0;
    }

    public static boolean check(Object object, String string) {
        String string2 = context.get();
        if (string2 != null && Set.of("onzesmp.admin", "onzesmp.staff", "onzesmp.moderation").contains(string)) {
            return (Boolean)Reflect.call(object, "hasPermission", string2);
        }
        return (Boolean)Reflect.call(object, "hasPermission", string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean execute(Object object, Object object2, Object object3, String string, String[] stringArray) {
        String string2 = Reflect.call(object3, "getName", new Object[0]).toString().toLowerCase(Locale.ROOT);
        String string3 = Permissions197.node(string2);
        String string4 = context.get();
        try {
            int n;
            if (string3 != null) {
                if (!((Boolean)Reflect.call(object2, "hasPermission", string3)).booleanValue()) {
                    Permissions197.deny(object2, string3);
                    boolean bl = true;
                    return bl;
                }
                if ((string2.equals("fly") || string3.equals("onzesmp.staff.gamemode")) && stringArray.length > (n = Permissions197.targetIndex(string2)) && !stringArray[n].equalsIgnoreCase(Reflect.call(object2, "getName", new Object[0]).toString()) && !((Boolean)Reflect.call(object2, "hasPermission", string3 + ".others")).booleanValue()) {
                    Permissions197.deny(object2, string3 + ".others");
                    boolean bl = true;
                    return bl;
                }
                context.set(string3);
            } else {
                context.remove();
            }
            n = ((Boolean)Reflect.call(object, "onCommandOriginal197", object2, object3, string, stringArray)).booleanValue() ? 1 : 0;
            return n != 0;
        }
        finally {
            if (string4 == null) {
                context.remove();
            } else {
                context.set(string4);
            }
        }
    }

    private static void deny(Object object, String string) {
        Reflect.call(object, "sendMessage", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe rang heeft geen toegang tot deze actie. \u00a77(" + string + ")");
    }
}

