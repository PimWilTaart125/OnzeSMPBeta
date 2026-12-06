/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Season1Features;

final class DuelCombat227 {
    static final Map<Duels216.Match, Map<Object, Object>> webs = new IdentityHashMap<Duels216.Match, Map<Object, Object>>();

    DuelCombat227() {
    }

    static void install() {
        Season1Features.schedule(1L, () -> {
            try {
                Season1Features.event("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", false, DuelCombat227::interact);
                Season1Features.event("org.bukkit.event.block.BlockCanBuildEvent", "HIGHEST", false, DuelCombat227::canBuild);
                Season1Features.event("org.bukkit.event.block.BlockPlaceEvent", "HIGHEST", false, DuelCombat227::place);
                Season1Features.event("org.bukkit.event.block.BlockBreakEvent", "HIGHEST", false, DuelCombat227::breakWeb);
                Season1Features.event("org.bukkit.event.player.PlayerItemConsumeEvent", "HIGHEST", false, DuelCombat227::consume);
                Season1Features.event("org.bukkit.event.entity.PotionSplashEvent", "HIGHEST", false, DuelCombat227::splash);
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelcombat installeren mislukt: " + String.valueOf(throwable));
            }
        });
    }

    static boolean live(Duels216.Match match, Object object) throws Throwable {
        return match != null && match.live && !match.done && !match.pendingRound && Duels216.in(match, Season1Features.invoke(object, "getLocation", new Object[0]));
    }

    static String type(Object object) throws Throwable {
        return object == null ? "AIR" : String.valueOf(Season1Features.invoke(object, "getType", new Object[0]));
    }

    static void interact(Object object) throws Throwable {
        Object object2;
        Object object3 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        if (!Duels216.active(object3)) {
            return;
        }
        Duels216.Match match = Duels216.matches.get(Season1Features.uuid(object3));
        if (!DuelCombat227.live(match, object3)) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        Object object4 = Class.forName("org.bukkit.event.Event$Result").getField("DENY").get(null);
        Season1Features.invoke(object, "setUseInteractedBlock", object4);
        String string = DuelCombat227.type(Season1Features.invoke(object, "getItem", new Object[0]));
        if (string.equals("COBWEB") && "RIGHT_CLICK_BLOCK".equals(String.valueOf(Season1Features.invoke(object, "getAction", new Object[0]))) && (object2 = Season1Features.invoke(object, "getClickedBlock", new Object[0])) != null && !Season1Features.invokeBoolean(Season1Features.invoke(object2, "getType", new Object[0]), "isInteractable", new Object[0])) {
            Season1Features.invoke(object, "setUseInteractedBlock", Class.forName("org.bukkit.event.Event$Result").getField("ALLOW").get(null));
        }
        if (Set.of("COBWEB", "POTION", "SPLASH_POTION", "ENDER_PEARL").contains(string)) {
            object2 = Class.forName("org.bukkit.event.Event$Result").getField("ALLOW").get(null);
            Season1Features.invoke(object, "setUseItemInHand", object2);
            return;
        }
        if (Set.of("CHORUS_FRUIT", "END_CRYSTAL", "FIREWORK_ROCKET", "PAPER", "EXPERIENCE_BOTTLE", "BUCKET", "WATER_BUCKET", "LAVA_BUCKET", "FLINT_AND_STEEL", "FIRE_CHARGE", "LINGERING_POTION").contains(string)) {
            Season1Features.invoke(object, "setCancelled", true);
        }
    }

    static void canBuild(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        if (object2 == null) {
            return;
        }
        Duels216.Match match = Duels216.matches.get(Season1Features.uuid(object2));
        if (match == null) {
            return;
        }
        Object object3 = Season1Features.invoke(object, "getBlock", new Object[0]);
        Object object4 = Season1Features.invoke(object3, "getLocation", new Object[0]);
        boolean bl = DuelCombat227.live(match, object2) && Duels216.in(match, object4) && "COBWEB".equals(String.valueOf(Season1Features.invoke(object, "getMaterial", new Object[0]))) && Set.of("AIR", "CAVE_AIR", "VOID_AIR").contains(DuelCombat227.type(object3));
        Season1Features.invoke(object, "setBuildable", bl);
    }

    static void place(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        Object object3 = Season1Features.invoke(object, "getBlock", new Object[0]);
        Object object4 = Season1Features.invoke(object3, "getLocation", new Object[0]);
        Duels216.Match match2 = Duels216.matches.get(Season1Features.uuid(object2));
        if (!Duels216.active(object2) && !Duels216.reserved(object4)) {
            return;
        }
        if (!(DuelCombat227.live(match2, object2) && Duels216.in(match2, object4) && DuelCombat227.type(object3).equals("COBWEB"))) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        Object object5 = Season1Features.invoke(object, "getBlockReplacedState", new Object[0]);
        if (!Set.of("AIR", "CAVE_AIR", "VOID_AIR").contains(DuelCombat227.type(object5))) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        Map map = webs.computeIfAbsent(match2, match -> new HashMap());
        if (map.size() >= 256 && !map.containsKey(object4)) {
            Season1Features.invoke(object, "setCancelled", true);
            Season1Features.msg(object2, "\u00a7eEr staan te veel duelcobwebs. Breek er eerst een paar.");
            return;
        }
        map.putIfAbsent(object4, object5);
        Season1Features.invoke(object, "setBuild", true);
        Season1Features.invoke(object, "setCancelled", false);
    }

    static void breakWeb(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        Object object3 = Season1Features.invoke(object, "getBlock", new Object[0]);
        Object object4 = Season1Features.invoke(object3, "getLocation", new Object[0]);
        Duels216.Match match = Duels216.matches.get(Season1Features.uuid(object2));
        if (!Duels216.active(object2) && !Duels216.reserved(object4)) {
            return;
        }
        if (!(DuelCombat227.live(match, object2) && Duels216.in(match, object4) && DuelCombat227.type(object3).equals("COBWEB") && webs.getOrDefault(match, Map.of()).containsKey(object4))) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        Season1Features.invoke(object, "setDropItems", false);
        Season1Features.invoke(object, "setExpToDrop", 0);
        Season1Features.invoke(object, "setCancelled", false);
        Season1Features.schedule(1L, () -> {
            try {
                Map<Object, Object> map;
                if (!DuelCombat227.type(object3).equals("COBWEB") && (map = webs.get(match)) != null) {
                    map.remove(object4);
                }
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelcobweb breken: " + String.valueOf(throwable));
            }
        });
    }

    static void clearWebs(Duels216.Match match) {
        Map<Object, Object> map = webs.remove(match);
        if (map == null) {
            return;
        }
        for (Object object : map.values()) {
            try {
                Object object2 = Season1Features.invoke(object, "getBlock", new Object[0]);
                if (!DuelCombat227.type(object2).equals("COBWEB") || Season1Features.invokeBoolean(object, "update", true, false)) continue;
                throw new IllegalStateException("BlockState update geweigerd");
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelcobweb opruimen mislukt: " + String.valueOf(throwable));
            }
        }
    }

    static void consume(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        if (!Duels216.active(object2)) {
            return;
        }
        Duels216.Match match = Duels216.matches.get(Season1Features.uuid(object2));
        if (!DuelCombat227.live(match, object2)) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        if (DuelCombat227.type(Season1Features.invoke(object, "getItem", new Object[0])).equals("POTION")) {
            Season1Features.invoke(object, "setCancelled", false);
        }
    }

    static void splash(Object object) throws Throwable {
        Duels216.Match match;
        Object object2 = Season1Features.invoke(object, "getPotion", new Object[0]);
        Object object3 = Season1Features.invoke(object2, "getShooter", new Object[0]);
        Duels216.Match match2 = match = object3 != null && Season1Features.isPlayer(object3) ? Duels216.matches.get(Season1Features.uuid(object3)) : null;
        if (match != null) {
            if (DuelCombat227.live(match, object3)) {
                Season1Features.invoke(object, "setCancelled", false);
            } else {
                Season1Features.invoke(object, "setCancelled", true);
            }
        }
        for (Object e : new ArrayList((Collection)Season1Features.invoke(object, "getAffectedEntities", new Object[0]))) {
            Duels216.Match match3;
            Duels216.Match match4 = match3 = Season1Features.isPlayer(e) ? Duels216.matches.get(Season1Features.uuid(e)) : null;
            if (match != null) {
                if (match3 == match && DuelCombat227.live(match, object3) && Duels216.in(match, Season1Features.invoke(e, "getLocation", new Object[0]))) continue;
                Season1Features.invoke(object, "setIntensity", e, 0.0);
                continue;
            }
            if (match3 == null) continue;
            Season1Features.invoke(object, "setIntensity", e, 0.0);
        }
    }

    static void buffs(Object object) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.potion.PotionEffectType");
        Class<?> clazz2 = Class.forName("org.bukkit.potion.PotionEffect");
        for (String string : List.of("STRENGTH", "SPEED", "FIRE_RESISTANCE")) {
            Object object2 = clazz.getField(string).get(null);
            Season1Features.invoke(object, "removePotionEffect", object2);
            Object obj = clazz2.getConstructor(clazz, Integer.TYPE, Integer.TYPE, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE).newInstance(object2, 9600, string.equals("FIRE_RESISTANCE") ? 0 : 1, false, true, true);
            if (Season1Features.invokeBoolean(object, "addPotionEffect", obj)) continue;
            throw new IllegalStateException("Duel-effect geweigerd: " + string);
        }
        Season1Features.msg(object, "\u00a7bDuel-effecten \u00a78\u00bb \u00a7fStrength II \u00a78\u2022 \u00a7fSpeed II \u00a78\u2022 \u00a7fFire Resistance \u00a77(8:00)");
    }
}

