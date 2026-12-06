/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class AutoKeyAllWeighted165 {
    private static final double END_CHANCE = 0.005;

    private AutoKeyAllWeighted165() {
    }

    public static String choose(List<String> list) {
        boolean bl = false;
        ArrayList<String> arrayList = new ArrayList<String>(3);
        if (list != null) {
            for (String string : list) {
                String string2;
                if (string == null || (string2 = string.trim().toLowerCase(Locale.ROOT)).isEmpty()) continue;
                if ("end".equals(string2)) {
                    bl = true;
                    continue;
                }
                if (!"common".equals(string2) && !"rare".equals(string2) && !"epic".equals(string2) || arrayList.contains(string2)) continue;
                arrayList.add(string2);
            }
        }
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        if (bl && threadLocalRandom.nextDouble() < 0.005) {
            return "end";
        }
        if (arrayList.isEmpty()) {
            return bl ? "end" : "common";
        }
        return (String)arrayList.get(threadLocalRandom.nextInt(arrayList.size()));
    }
}

