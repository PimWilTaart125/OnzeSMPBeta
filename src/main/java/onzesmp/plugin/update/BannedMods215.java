/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import onzesmp.feature.rewards.Season1Features;

public final class BannedMods215 {
    static final List<String> ADDITIONS = List.of("auto-mace-swap", "consumable-optimizer", "killaura", "multiaura", "aimassist", "aimbot", "triggerbot", "autoclicker", "autototem", "autoarmor", "reachhack", "hitboxhack", "xray", "freecam", "flyhack", "speedhack", "nofall", "scaffold", "antiknockback", "autocrystal", "autoanchor", "baritone", "miningbot", "farmingbot");
    static final String MARKER = "mods.migrations.banned-mods-215";

    static String normalize(String string) {
        return string.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "");
    }

    static List<String> merge(List<String> list) {
        ArrayList<String> arrayList = new ArrayList<String>(list);
        HashSet<String> hashSet = new HashSet<String>();
        for (String string : list) {
            hashSet.add(BannedMods215.normalize(string));
        }
        for (String string : ADDITIONS) {
            if (!hashSet.add(BannedMods215.normalize(string))) continue;
            arrayList.add(string);
        }
        return arrayList;
    }

    public static void install(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getConfig", new Object[0]);
        if (Season1Features.invokeBoolean(object2, "getBoolean", MARKER, false)) {
            return;
        }
        for (String string : List.of("mods.banned-mods", "mod-checker.banned-mods")) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Object e : (List)Season1Features.invoke(object2, "getStringList", string)) {
                arrayList.add(String.valueOf(e));
            }
            Season1Features.invoke(object2, "set", string, BannedMods215.merge(arrayList));
        }
        Season1Features.invoke(object2, "set", MARKER, true);
        Season1Features.invoke(object, "saveConfig", new Object[0]);
        Season1Features.log("Verboden-modslijsten bijgewerkt. Detectie blijft beperkt tot gerapporteerde clientgegevens.");
    }
}

