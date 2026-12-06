/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

public final class KitCooldownFix {
    private KitCooldownFix() {
    }

    public static long nowForKit() {
        return System.currentTimeMillis() + 60000L;
    }
}

