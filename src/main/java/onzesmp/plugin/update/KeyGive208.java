/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import onzesmp.feature.rewards.Opening203;
import onzesmp.feature.rewards.Season1Features;

public final class KeyGive208 {
    static Object plugin;
    static final List<String> TYPES;

    public static void install(Object object2) throws Throwable {
        plugin = object2;
        Season1Features.registerCommand("key", KeyGive208::command);
        Object object3 = Season1Features.invoke(object2, "getCommand", "key");
        Class<?> clazz = Class.forName("org.bukkit.command.TabCompleter");
        Object object4 = Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
            if (!method.getName().equals("onTabComplete")) {
                return Season1Features.proxyObject(object, method, objectArray);
            }
            Object sender = objectArray[0];
            String[] stringArray = (String[])objectArray[3];
            if (!KeyGive208.allowed(sender)) {
                return List.of();
            }
            ArrayList<String> arrayList = new ArrayList<String>();
            if (stringArray.length == 1) {
                arrayList.add("give");
            } else if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("give")) {
                for (Object e : Season1Features.elements(Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers", new Object[0]))) {
                    if (Season1Features.isPlayer(sender) && !Season1Features.invokeBoolean(sender, "canSee", e)) continue;
                    arrayList.add(Season1Features.name(e));
                }
            } else if (stringArray.length == 3) {
                arrayList.addAll(TYPES);
            } else if (stringArray.length == 4) {
                arrayList.addAll(List.of("1", "5", "10", "32", "64"));
            }
            String string = stringArray.length == 0 ? "" : stringArray[stringArray.length - 1].toLowerCase(Locale.ROOT);
            return arrayList.stream().filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith(string)).sorted().toList();
        });
        Season1Features.invoke(object3, "setTabCompleter", object4);
    }

    static boolean allowed(Object object) {
        return Season1Features.perm(object, "onzesmp.crates.admin");
    }

    static int amount(String string) {
        try {
            int n = Integer.parseInt(string);
            return n >= 1 && n <= 64 ? n : -1;
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    static String[] forward(String string, String string2, int n) {
        return new String[]{"key", "give", string, string2, Integer.toString(n)};
    }

    static boolean command(Object object, String[] stringArray) throws Throwable {
        int n;
        if (!KeyGive208.allowed(object)) {
            Season1Features.msg(object, "\u00a7cGeen toestemming. Nodig: onzesmp.crates.admin.");
            return true;
        }
        if (stringArray.length < 3 || stringArray.length > 4 || !stringArray[0].equalsIgnoreCase("give")) {
            Season1Features.msg(object, "\u00a7bGebruik: /key give <speler> <key> [aantal]");
            Season1Features.msg(object, "\u00a77Keys: common, rare, epic, end, daily, weekly. Aantal: 1-64.");
            return true;
        }
        String string = stringArray[2].toLowerCase(Locale.ROOT);
        if (!TYPES.contains(string)) {
            Season1Features.msg(object, "\u00a7cOnbekende key. Kies: " + String.join((CharSequence)", ", TYPES));
            return true;
        }
        int n2 = n = stringArray.length == 4 ? KeyGive208.amount(stringArray[3]) : 1;
        if (n < 1) {
            Season1Features.msg(object, "\u00a7cGebruik een heel aantal van 1 tot 64.");
            return true;
        }
        Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getPlayerExact", stringArray[1]);
        if (object2 == null) {
            Season1Features.msg(object, "\u00a7cSpeler niet online. Gebruik de volledige spelersnaam.");
            return true;
        }
        Object object3 = Season1Features.invoke(plugin, "getCommand", "crate");
        if (object3 == null) {
            Season1Features.msg(object, "\u00a7cHet bestaande cratesysteem is niet beschikbaar.");
            return true;
        }
        boolean bl = Season1Features.invokeBoolean(object3, "execute", object, "crate", KeyGive208.forward(Season1Features.name(object2), string, n));
        if (!bl) {
            Season1Features.msg(object, "\u00a7cHet cratesysteem heeft het verzoek niet afgehandeld.");
        }
        return true;
    }

    static {
        TYPES = List.of("common", "rare", "epic", "end", "daily", "weekly");
    }
}

