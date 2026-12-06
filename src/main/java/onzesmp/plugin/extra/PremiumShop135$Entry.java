/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

final class PremiumShop135$Entry {
    final String material;
    final double buy;
    final double sell;

    PremiumShop135$Entry(String string, double d, double d2) {
        this.material = string;
        this.buy = PremiumShop135$Entry.saneBuy(d);
        this.sell = PremiumShop135$Entry.saneSell(this.buy, d2);
    }

    private static double saneBuy(double d) {
        if (!Double.isFinite(d) || d < 0.0) {
            return 0.0;
        }
        return (double)Math.round(d * 100.0) / 100.0;
    }

    private static double saneSell(double d, double d2) {
        if (!Double.isFinite(d2) || d2 <= 0.0) {
            return 0.0;
        }
        double d3 = (double)Math.round(d2 * 100.0) / 100.0;
        if (d <= 0.0) {
            return d3;
        }
        double d4 = Math.floor(d * 0.35 * 100.0) / 100.0;
        return Math.min(d3, d4);
    }
}

