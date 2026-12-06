/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.util.Locale;

enum CrateManager$CrateType {
    COMMON("common", "\u2726 Common Crate \u2726", "\u00a77"),
    RARE("rare", "\u2727 Rare Crate \u2727", "\u00a79\u00a7l"),
    EPIC("epic", "\u2726\u2726 Epic Crate \u2726\u2726", "\u00a7d\u00a7l"),
    END("end", "\u2726\u2726\u2726 END CRATE \u2726\u2726\u2726", "\u00a75\u00a7l");

    final String id;
    final String displayName;
    final String titleColor;

    private CrateManager$CrateType(String string2, String string3, String string4) {
        this.id = string2;
        this.displayName = string3;
        this.titleColor = string4;
    }

    String coloredName() {
        return this.titleColor + this.displayName;
    }

    static CrateManager$CrateType parse(String string) {
        if (string == null) {
            return null;
        }
        String string2 = string.toLowerCase(Locale.ROOT).replace("_crate", "").replace("crate", "").trim();
        for (CrateManager$CrateType crateManager$CrateType : CrateManager$CrateType.values()) {
            if (!crateManager$CrateType.id.equals(string2)) continue;
            return crateManager$CrateType;
        }
        return null;
    }
}

