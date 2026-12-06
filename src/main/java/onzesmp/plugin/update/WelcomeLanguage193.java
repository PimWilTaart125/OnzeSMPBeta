/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.util.Locale;
import java.util.Map;
import onzesmp.util.Reflect;

public final class WelcomeLanguage193 {
    private WelcomeLanguage193() {
    }

    public static void beforeJoin(Object object, Object object2) {
        Object object3 = Reflect.call(object2, "getUniqueId", new Object[0]);
        Object object4 = Reflect.field(object, "data");
        Object object5 = Reflect.call(object4, "get", new Object[0]);
        Reflect.call(object5, "set", "rewarded." + String.valueOf(object3), null);
        Reflect.call(object4, "save", new Object[0]);
        ((Map)Reflect.field(object, "targets")).remove(object3);
    }

    public static String normalizeChoice(String string) {
        String string2;
        if (string == null) {
            return null;
        }
        return switch (string2 = string.trim().toLowerCase(Locale.ROOT)) {
            case "1" -> "nl";
            case "2" -> "en";
            case "3" -> "es";
            case "4", "du" -> "de";
            default -> string2;
        };
    }

    public static void prompt(Object object, Object object2) {
        String[] stringArray;
        if (!((Boolean)Reflect.call(object2, "isOnline", new Object[0])).booleanValue()) {
            return;
        }
        Object object3 = Reflect.call(object2, "getUniqueId", new Object[0]);
        boolean bl = Boolean.TRUE.equals(((Map)Reflect.field(object, "pendingFirstJoin")).get(object3));
        String string = bl ? "\u00a7b\u00a7lWelkom \u00a7f" + String.valueOf(Reflect.call(object2, "getName", new Object[0])) : "\u00a7b\u00a7lKies je taal";
        Reflect.call(object2, "sendTitle", string, "\u00a7f1 NL  \u00a78\u2022  \u00a7f2 EN  \u00a78\u2022  \u00a7f3 ES  \u00a78\u2022  \u00a7f4 DE", 10, 200, 20);
        for (String string2 : stringArray = new String[]{"\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fWelkom / Welcome / Bienvenido / Willkommen", "\u00a77Typ het nummer van een taal die je begrijpt in de chat.", "\u00a77Type the number of a language you understand in chat.", "\u00a77Escribe en el chat el n\u00famero de un idioma que entiendas.", "\u00a77Schreibe die Nummer einer Sprache, die du verstehst, in den Chat.", "\u00a7a1 \u00a78\u2014 \u00a7fNederlands (NL)", "\u00a7b2 \u00a78\u2014 \u00a7fEnglish (EN)", "\u00a7e3 \u00a78\u2014 \u00a7fEspa\u00f1ol (ES)", "\u00a764 \u00a78\u2014 \u00a7fDeutsch (DE / DU)", "\u00a77/language nl \u00a78| \u00a77/language en \u00a78| \u00a77/language es \u00a78| \u00a77/language de"}) {
            Reflect.call(object2, "sendMessage", string2);
        }
    }
}

