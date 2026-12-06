/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.List;
import java.util.Locale;
import onzesmp.plugin.update.DuelStore203;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Opening203;
import onzesmp.feature.rewards.Season1Features;

final class DuelPresentation224 {
    DuelPresentation224() {
    }

    static boolean enabled() {
        try {
            return !Boolean.FALSE.equals(DuelStore203.get("presentation.sounds"));
        }
        catch (Throwable throwable) {
            return true;
        }
    }

    static void screen(Object object, String string, String string2, int n) {
        try {
            Season1Features.invoke(object, "sendTitle", string, string2, 3, n, 6);
        }
        catch (Throwable throwable) {
            Season1Features.log("Dueltitel: " + String.valueOf(throwable));
        }
    }

    static void sound(Object object, String string, float f, float f2) {
        try {
            if (DuelPresentation224.enabled() && Season1Features.invokeBoolean(object, "isOnline", new Object[0])) {
                Season1Features.invoke(object, "playSound", Season1Features.invoke(object, "getLocation", new Object[0]), string, Float.valueOf(f), Float.valueOf(f2));
            }
        }
        catch (Throwable throwable) {
            Season1Features.log("Duelgeluid: " + String.valueOf(throwable));
        }
    }

    static void bar(Object object, String string) {
        try {
            Season1Features.invoke(object, "sendActionBar", string);
        }
        catch (Throwable throwable) {
            Season1Features.log("Duelinformatie: " + String.valueOf(throwable));
        }
    }

    static String score(Duels216.Match match, Object object) throws Throwable {
        boolean bl = Season1Features.uuid(object).equals(match.aid);
        return "\u00a7bJij " + (bl ? match.aw : match.bw) + " \u00a78: \u00a7f" + (bl ? match.bw : match.aw) + " " + Season1Features.name(match.other(Season1Features.uuid(object)));
    }

    static void intro(Duels216.Match match) {
        for (Object object : List.of(match.a, match.b)) {
            try {
                DuelPresentation224.screen(object, "\u00a7b\u00a7lDUEL", "\u00a7f" + Season1Features.name(match.a) + " \u00a78vs \u00a7f" + Season1Features.name(match.b), 28);
                DuelPresentation224.sound(object, "minecraft:block.beacon.activate", 0.5f, 1.2f);
                DuelPresentation224.sound(object, "minecraft:block.amethyst_block.chime", 0.55f, 0.8f);
                Season1Features.msg(object, "\u00a78\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501 \u00a7b\u00a7lDUEL \u00a78\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
                Season1Features.msg(object, "\u00a7f" + Season1Features.name(match.a) + " \u00a78vs \u00a7f" + Season1Features.name(match.b));
                Season1Features.msg(object, "\u00a77Map: \u00a7b" + match.map + " \u00a78| \u00a77Kit: \u00a7b" + match.kit);
                Season1Features.msg(object, "\u00a77Rondetijd: \u00a7f" + match.minutes + " min \u00a78| \u00a77Best-of: \u00a7f" + match.rounds + " \u00a78| \u00a77Doel: \u00a7f" + (match.rounds / 2 + 1) + " zeges");
                Season1Features.msg(object, "\u00a77Je uitrusting is bewaard. Wacht op \u00a7b\u00a7lVECHT!\u00a77.");
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelintro: " + String.valueOf(throwable));
            }
        }
        try {
            for (Object object : Opening203.online()) {
                if (!Season1Features.invokeBoolean(object, "canSee", match.a) || !Season1Features.invokeBoolean(object, "canSee", match.b) || Season1Features.uuid(object).equals(match.aid) || Season1Features.uuid(object).equals(match.bid)) continue;
                Season1Features.msg(object, "\u00a7b\u00a7lDUEL \u00a78\u00bb \u00a7f" + Season1Features.name(match.a) + " \u00a77tegen \u00a7f" + Season1Features.name(match.b) + " \u00a78\u2022 \u00a7b" + match.map + "\n\u00a77Kijk mee: \u00a7b/duel spectate " + Season1Features.name(match.a));
            }
        }
        catch (Throwable throwable) {
            Season1Features.log("Duelmelding: " + String.valueOf(throwable));
        }
    }

    static void countdown(Duels216.Match match, int n) {
        for (Object object : List.of(match.a, match.b)) {
            try {
                boolean bl = match.aw == match.rounds / 2 || match.bw == match.rounds / 2;
                DuelPresentation224.screen(object, (n == 1 ? "\u00a76" : "\u00a7b") + "\u00a7l" + n, "\u00a7fRonde " + (match.played + 1) + " \u00a78\u2022 " + (bl && match.rounds > 1 ? "\u00a76Matchpoint" : "\u00a77Maak je klaar"), 22);
                DuelPresentation224.bar(object, DuelPresentation224.score(match, object) + " \u00a78\u2502 \u00a77Start over \u00a7f" + n + "s");
                DuelPresentation224.sound(object, "minecraft:block.note_block.hat", 0.3f, 1.0f);
                DuelPresentation224.sound(object, "minecraft:block.note_block.pling", 0.7f, 0.8f + (float)(3 - n) * 0.3f);
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelcountdown: " + String.valueOf(throwable));
            }
        }
    }

    static void fight(Duels216.Match match) {
        for (Object object : List.of(match.a, match.b)) {
            DuelPresentation224.screen(object, "\u00a7b\u00a7lVECHT!", "\u00a7fRonde " + (match.played + 1) + " is begonnen", 26);
            DuelPresentation224.sound(object, "minecraft:item.trident.return", 0.75f, 1.25f);
            DuelPresentation224.sound(object, "minecraft:entity.player.attack.sweep", 0.7f, 0.8f);
            DuelPresentation224.sound(object, "minecraft:block.note_block.chime", 0.65f, 1.6f);
        }
    }

    static void roundResult(Duels216.Match match, Object object) {
        for (Object object2 : List.of(match.a, match.b)) {
            try {
                String string;
                boolean bl;
                boolean bl2 = bl = object != null && Season1Features.uuid(object).equals(Season1Features.uuid(object2));
                DuelPresentation224.screen(object2, object == null ? "\u00a7e\u00a7lGELIJKSPEL" : (bl ? "\u00a7b\u00a7lRONDE GEWONNEN" : "\u00a7c\u00a7lJE BENT GEDOOD"), (String)(object != null && !bl ? "\u00a77Door \u00a7f" + Season1Features.name(object) : DuelPresentation224.score(match, object2)), 100);
                String string2 = string = Duels216.completed(match.aw, match.bw, match.played, match.rounds) ? "Het eindresultaat verschijnt over 5 seconden." : "Volgende ronde over 5 seconden; daarna 3, 2, 1.";
                Season1Features.msg(object2, (String)(object == null ? "\u00a7eDe rondetijd is verstreken. Niemand krijgt een rondepunt." : (bl ? "\u00a7bJe wint ronde " + match.played + "!" : "\u00a77" + Season1Features.name(object) + " wint ronde " + match.played + ". \u00a7bJe bent nu spectator.")));
                Season1Features.msg(object2, "\u00a77" + string);
                if (object != null) {
                    DuelPresentation224.sound(object2, "minecraft:entity.player.death", 0.7f, bl ? 1.05f : 0.9f);
                    if (bl) {
                        DuelPresentation224.sound(object2, "minecraft:entity.experience_orb.pickup", 0.9f, 1.25f);
                        DuelPresentation224.sound(object2, "minecraft:block.note_block.chime", 0.85f, 1.6f);
                        continue;
                    }
                    DuelPresentation224.sound(object2, "minecraft:block.note_block.bass", 0.7f, 0.7f);
                    continue;
                }
                DuelPresentation224.sound(object2, "minecraft:block.note_block.bass", 0.5f, 0.8f);
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelronde: " + String.valueOf(throwable));
            }
        }
    }

    static void pause(Duels216.Match match, int n) {
        for (Object object : List.of(match.a, match.b)) {
            try {
                if ("SPECTATOR".equals(String.valueOf(Season1Features.invoke(object, "getGameMode", new Object[0])))) {
                    DuelPresentation224.screen(object, "\u00a7c\u00a7lJE BENT GEDOOD", "\u00a77Door \u00a7f" + Season1Features.name(match.other(Season1Features.uuid(object))) + " \u00a78\u2022 \u00a7b" + n + "s spectator", 22);
                }
                DuelPresentation224.bar(object, DuelPresentation224.score(match, object) + " \u00a78\u2502 \u00a77" + (Duels216.completed(match.aw, match.bw, match.played, match.rounds) ? "Uitslag" : "Nieuwe ronde") + " over \u00a7b" + n + "s");
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelpauze: " + String.valueOf(throwable));
            }
        }
    }

    static void finish(Duels216.Match match, Object object) {
        for (Object object2 : List.of(match.a, match.b)) {
            try {
                boolean bl;
                boolean bl2 = bl = object != null && Season1Features.uuid(object).equals(Season1Features.uuid(object2));
                DuelPresentation224.screen(object2, object == null ? "\u00a7e\u00a7lGELIJKSPEL" : (bl ? "\u00a7b\u00a7lDUEL GEWONNEN" : "\u00a77\u00a7lDUEL VERLOREN"), DuelPresentation224.score(match, object2), 75);
                DuelPresentation224.sound(object2, bl ? "minecraft:ui.toast.challenge_complete" : "minecraft:block.beacon.deactivate", bl ? 0.65f : 0.45f, bl ? 1.2f : 0.9f);
                if (bl) {
                    DuelPresentation224.sound(object2, "minecraft:block.amethyst_block.chime", 0.7f, 1.5f);
                }
                Season1Features.msg(object2, "\u00a78\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501 \u00a7b\u00a7lEINDRESULTAAT \u00a78\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501");
                Season1Features.msg(object2, DuelPresentation224.score(match, object2));
                Season1Features.msg(object2, "\u00a77Nog een duel? \u00a7b/duel rematch \u00a78| \u00a77Statistieken: \u00a7b/duel stats");
                DuelPresentation224.bar(object2, "");
            }
            catch (Throwable throwable) {
                Season1Features.log("Dueleindscherm: " + String.valueOf(throwable));
            }
        }
    }

    static void hud(Duels216.Match match, long l) {
        long l2 = Math.max(0L, (match.deadline - l + 999L) / 1000L);
        String string = String.format(Locale.ROOT, "%02d:%02d", l2 / 60L, l2 % 60L);
        for (Object object : List.of(match.a, match.b)) {
            try {
                DuelPresentation224.bar(object, DuelPresentation224.score(match, object) + " \u00a78\u2502 \u00a77Ronde \u00a7f" + (match.played + 1) + "/" + match.rounds + " \u00a78\u2502 " + (l2 <= 10L ? "\u00a7c" : "\u00a7f") + string);
                if (l2 == match.lastHudSeconds || l2 != 30L && (l2 > 10L || l2 <= 0L)) continue;
                DuelPresentation224.sound(object, "minecraft:block.note_block.hat", l2 <= 3L ? 0.6f : 0.35f, l2 <= 3L ? 1.7f : 1.2f);
                if (l2 != 30L && l2 != 10L) continue;
                Season1Features.msg(object, "\u00a7eNog " + l2 + " seconden in deze ronde!");
            }
            catch (Throwable throwable) {
                Season1Features.log("Duel HUD: " + String.valueOf(throwable));
            }
        }
        match.lastHudSeconds = l2;
    }
}

