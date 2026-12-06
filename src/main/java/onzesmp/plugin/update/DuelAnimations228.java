/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import onzesmp.plugin.update.DuelExpansion217;
import onzesmp.plugin.update.DuelMenu216;
import onzesmp.plugin.update.DuelPresentation224;
import onzesmp.plugin.update.DuelRecovery216;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Season1Features;

final class DuelAnimations228 {
    static final int[] WINS = new int[]{1, 5, 10, 20, 35, 50, 75, 100, 150, 250};
    static final String[] KILLS = new String[]{"TNT-knal", "Totemtriomf", "Vuurspiraal", "IJskroon", "Bliksemring", "Enderwervel", "Zielenvuur", "Sterrenregen", "Hartenregen", "Kampioensnova"};
    static final String[] DEATHS = new String[]{"Rookexplosie", "Totemafscheid", "Aswolk", "IJzige stilte", "Kortsluiting", "Enderbreuk", "Zielenreis", "Vallende ster", "Gebroken hart", "Laatste nova"};
    static final String[] ICONS = new String[]{"TNT", "TOTEM_OF_UNDYING", "BLAZE_POWDER", "SNOWBALL", "LIGHTNING_ROD", "ENDER_PEARL", "SOUL_LANTERN", "NETHER_STAR", "RED_DYE", "BEACON"};
    static final String[] PARTICLES = new String[]{"EXPLOSION", "TOTEM_OF_UNDYING", "FLAME", "SNOWFLAKE", "ELECTRIC_SPARK", "REVERSE_PORTAL", "SOUL_FIRE_FLAME", "END_ROD", "HEART", "FIREWORK"};
    static final String[] SOUNDS = new String[]{"entity.generic.explode", "item.totem.use", "item.firecharge.use", "block.glass.break", "entity.lightning_bolt.impact", "entity.enderman.teleport", "block.soul_sand.break", "block.amethyst_block.chime", "entity.allay.hurt", "entity.firework_rocket.blast"};

    DuelAnimations228() {
    }

    static long wins(Object object) throws Throwable {
        return Duels216.num("players." + String.valueOf(Season1Features.uuid(object)) + ".wins");
    }

    static String path(Object object, boolean bl) throws Throwable {
        return "players." + String.valueOf(Season1Features.uuid(object)) + ".animations." + (bl ? "death" : "kill");
    }

    static int selected(Object object, boolean bl) throws Throwable {
        long l = DuelAnimations228.wins(object);
        Object object2 = Season1Features.invoke(Duels216.stats, "get", DuelAnimations228.path(object, bl));
        int n = object2 instanceof Number ? ((Number)object2).intValue() : (l >= 1L ? 1 : 0);
        return n >= 1 && n <= WINS.length && l >= (long)WINS[n - 1] ? n : 0;
    }

    static boolean choose(Object object, boolean bl, int n) throws Throwable {
        if (Duels216.active(object) || DuelExpansion217.spectators.containsKey(Season1Features.uuid(object))) {
            return false;
        }
        if (n < 0 || n > WINS.length || n > 0 && DuelAnimations228.wins(object) < (long)WINS[n - 1]) {
            Season1Features.msg(object, "\u00a7cDeze animatie is nog vergrendeld.");
            return false;
        }
        String string = DuelAnimations228.path(object, bl);
        Object object2 = Season1Features.invoke(Duels216.stats, "get", string);
        Season1Features.invoke(Duels216.stats, "set", string, n);
        try {
            DuelRecovery216.write(Duels216.stats, Duels216.statsPath);
        }
        catch (Throwable throwable) {
            Season1Features.invoke(Duels216.stats, "set", string, object2);
            throw throwable;
        }
        Season1Features.msg(object, "\u00a7d" + (bl ? "Death" : "Kill") + "animatie: \u00a7f" + (n == 0 ? "Uit" : (bl ? DEATHS : KILLS)[n - 1]));
        return true;
    }

    static void menu(Object object, boolean bl) throws Throwable {
        if (Duels216.active(object) || DuelExpansion217.spectators.containsKey(Season1Features.uuid(object))) {
            Season1Features.msg(object, "\u00a7eKies je animaties voordat je een duel begint.");
            return;
        }
        Object object2 = DuelMenu216.base(bl ? "Deathanimaties" : "Killanimaties");
        HashMap<Integer, DuelMenu216.Action> hashMap = new HashMap<Integer, DuelMenu216.Action>();
        int n = DuelAnimations228.selected(object, bl);
        long l = DuelAnimations228.wins(object);
        DuelMenu216.button(object2, 4, "DIAMOND_SWORD", "\u00a7d\u00a7lJOUW DUELANIMATIES", "\u00a77Gewonnen duels: \u00a7f" + l, "\u00a77Rondezeges tellen niet als dueloverwinningen.", "\u00a77De eerste animatie wordt automatisch actief bij 1 win.");
        for (int i = 0; i < WINS.length; ++i) {
            int n2 = i + 1;
            boolean bl2 = l >= (long)WINS[i];
            DuelMenu216.add(object2, hashMap, DuelMenu216.LIST_SLOTS[i], bl2 ? ICONS[i] : "GRAY_DYE", (bl2 ? "\u00a7d" : "\u00a78") + n2 + ". " + (bl ? DEATHS : KILLS)[i], () -> {
                if (DuelAnimations228.choose(object, bl, n2)) {
                    DuelAnimations228.menu(object, bl);
                }
            }, new String[]{"\u00a77Nodig: \u00a7f" + WINS[i] + " gewonnen duels", bl2 ? "\u00a7aVrijgespeeld" : "\u00a7cNog " + ((long)WINS[i] - l) + " overwinningen nodig", n == n2 ? "\u00a7aGeselecteerd" : "\u00a77Klik om te selecteren."});
        }
        DuelMenu216.add(object2, hashMap, 40, "BARRIER", "\u00a77Animatie uit", () -> {
            if (DuelAnimations228.choose(object, bl, 0)) {
                DuelAnimations228.menu(object, bl);
            }
        }, new String[0]);
        DuelMenu216.add(object2, hashMap, 45, "ARROW", "\u00a7bTerug naar duels", () -> DuelMenu216.open(object), new String[0]);
        DuelMenu216.add(object2, hashMap, 49, bl ? "DIAMOND_SWORD" : "SKELETON_SKULL", bl ? "\u00a7dKillanimaties kiezen" : "\u00a7dDeathanimaties kiezen", () -> DuelAnimations228.menu(object, !bl), new String[0]);
        DuelMenu216.show(object, object2, false, hashMap);
    }

    static void play(Duels216.Match match, Object object, Object object2) {
        if (object == null || object2 == null) {
            return;
        }
        try {
            DuelAnimations228.animate(match, object, false);
            DuelAnimations228.animate(match, object2, true);
        }
        catch (Throwable throwable) {
            Season1Features.log("Duelanimatie: " + String.valueOf(throwable));
        }
    }

    static void animate(Duels216.Match match, Object object, boolean bl) throws Throwable {
        int n = DuelAnimations228.selected(object, bl);
        if (n == 0) {
            return;
        }
        int n2 = n - 1;
        Object object2 = Season1Features.invoke(Season1Features.invoke(object, "getLocation", new Object[0]), "clone", new Object[0]);
        for (Object object3 : List.of(match.a, match.b)) {
            DuelPresentation224.sound(object3, "minecraft:" + SOUNDS[n2], 0.55f, bl ? 0.7f : 1.2f);
        }
        DuelAnimations228.frame(match, object2, n2, bl, 0);
        for (int i = 1; i <= 5; ++i) {
            int n3 = i;
            Duels216.later(match, i * 6, () -> DuelAnimations228.frame(match, object2, n2, bl, n3));
        }
    }

    static void frame(Duels216.Match match, Object object, int n, boolean bl, int n2) {
        if (match.done) {
            return;
        }
        try {
            String string = bl && n == 0 ? "LARGE_SMOKE" : (bl && n == 2 ? "ASH" : (bl && n == 6 ? "SOUL" : PARTICLES[n]));
            Object object2 = Class.forName("org.bukkit.Particle").getField(string).get(null);
            double d = ((Number)Season1Features.invoke(object, "getX", new Object[0])).doubleValue();
            double d2 = ((Number)Season1Features.invoke(object, "getY", new Object[0])).doubleValue();
            double d3 = ((Number)Season1Features.invoke(object, "getZ", new Object[0])).doubleValue();
            int n3 = n == 0 ? 3 : 12;
            double d4 = bl ? 1.25 - (double)n2 * 0.16 : 0.3 + (double)n2 * 0.2;
            for (Object object3 : List.of(match.a, match.b)) {
                if (!Season1Features.invokeBoolean(object3, "isOnline", new Object[0]) || !Objects.equals(Season1Features.invoke(Season1Features.invoke(object3, "getLocation", new Object[0]), "getWorld", new Object[0]), Season1Features.invoke(object, "getWorld", new Object[0]))) continue;
                for (int i = 0; i < n3; ++i) {
                    double d5 = (double)i * Math.PI * 2.0 / (double)n3 + (double)n2 * 0.45;
                    Season1Features.invoke(object3, "spawnParticle", object2, d + Math.cos(d5) * d4, d2 + (bl ? 1.8 - (double)n2 * 0.25 : 0.35 + (double)n2 * 0.25), d3 + Math.sin(d5) * d4, 1, 0.03, 0.03, 0.03, 0.01);
                }
            }
        }
        catch (Throwable throwable) {
            Season1Features.log("Duelparticle: " + String.valueOf(throwable));
        }
    }
}

