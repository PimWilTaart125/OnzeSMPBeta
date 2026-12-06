/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Set;
import onzesmp.plugin.update.ClaimSettings229;
import onzesmp.feature.rewards.Season1Features;

final class ClaimRules229 {
    ClaimRules229() {
    }

    static void install() throws Throwable {
        Season1Features.event("org.bukkit.event.entity.EntityDamageByEntityEvent", "HIGHEST", true, ClaimRules229::damage);
        Season1Features.event("org.bukkit.event.entity.PotionSplashEvent", "HIGHEST", true, ClaimRules229::splash);
        Season1Features.event("org.bukkit.event.entity.AreaEffectCloudApplyEvent", "HIGHEST", true, ClaimRules229::cloud);
        Season1Features.event("org.bukkit.event.block.BlockIgniteEvent", "HIGHEST", true, ClaimRules229::ignite);
        Season1Features.event("org.bukkit.event.block.BlockSpreadEvent", "HIGHEST", true, object -> {
            if ("FIRE".equals(ClaimRules229.type(Season1Features.invoke(object, "getSource", new Object[0])))) {
                ClaimRules229.block(object, "fire-spread");
            }
        });
        Season1Features.event("org.bukkit.event.block.BlockBurnEvent", "HIGHEST", true, object -> ClaimRules229.block(object, "fire-burn"));
        Season1Features.event("org.bukkit.event.entity.EntityChangeBlockEvent", "HIGHEST", true, ClaimRules229::change);
        Season1Features.event("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", true, object -> {
            Object object2;
            if ("PHYSICAL".equals(String.valueOf(Season1Features.invoke(object, "getAction", new Object[0]))) && (object2 = Season1Features.invoke(object, "getClickedBlock", new Object[0])) != null && ClaimRules229.type(object2).equals("FARMLAND") && ClaimSettings229.denied(Season1Features.invoke(object2, "getLocation", new Object[0]), "trample")) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.entity.EntityInteractEvent", "HIGHEST", true, object -> {
            if (ClaimRules229.type(Season1Features.invoke(object, "getBlock", new Object[0])).equals("FARMLAND")) {
                ClaimRules229.block(object, "trample");
            }
        });
    }

    static String type(Object object) throws Throwable {
        return String.valueOf(Season1Features.invoke(object, "getType", new Object[0]));
    }

    static void block(Object object, String string) throws Throwable {
        if (ClaimSettings229.denied(Season1Features.invoke(Season1Features.invoke(object, "getBlock", new Object[0]), "getLocation", new Object[0]), string)) {
            Season1Features.invoke(object, "setCancelled", true);
        }
    }

    static void ignite(Object object) throws Throwable {
        if (Set.of("SPREAD", "LAVA", "LIGHTNING", "FIREBALL", "EXPLOSION").contains(String.valueOf(Season1Features.invoke(object, "getCause", new Object[0])))) {
            ClaimRules229.block(object, "fire-spread");
        }
    }

    static void change(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
        Object object3 = Season1Features.invoke(object, "getBlock", new Object[0]);
        if (ClaimRules229.type(object3).equals("FARMLAND") && "DIRT".equals(String.valueOf(Season1Features.invoke(object, "getTo", new Object[0])))) {
            ClaimRules229.block(object, "trample");
        }
        if (Class.forName("org.bukkit.entity.Mob").isInstance(object2)) {
            ClaimRules229.block(object, "mob-grief");
        }
    }

    static Object attacker(Object object) throws Throwable {
        if (Class.forName("org.bukkit.entity.Projectile").isInstance(object)) {
            return Season1Features.invoke(object, "getShooter", new Object[0]);
        }
        if (Class.forName("org.bukkit.entity.TNTPrimed").isInstance(object)) {
            return Season1Features.invoke(object, "getSource", new Object[0]);
        }
        return object;
    }

    static boolean protectedTarget(Object object, Object object2) throws Throwable {
        if (object == null || !Season1Features.isPlayer(object2)) {
            return false;
        }
        if (Season1Features.isPlayer(object)) {
            if (Season1Features.uuid(object).equals(Season1Features.uuid(object2))) {
                return false;
            }
            return ClaimSettings229.denied(Season1Features.invoke(object2, "getLocation", new Object[0]), "pvp") || ClaimSettings229.denied(Season1Features.invoke(object, "getLocation", new Object[0]), "pvp");
        }
        return Class.forName("org.bukkit.entity.Mob").isInstance(object) && ClaimSettings229.denied(Season1Features.invoke(object2, "getLocation", new Object[0]), "mob-damage");
    }

    static void damage(Object object) throws Throwable {
        if (ClaimRules229.protectedTarget(ClaimRules229.attacker(Season1Features.invoke(object, "getDamager", new Object[0])), Season1Features.invoke(object, "getEntity", new Object[0]))) {
            Season1Features.invoke(object, "setCancelled", true);
        }
    }

    static boolean harmful(Collection<?> collection) throws Throwable {
        for (Object obj : collection) {
            if (!"HARMFUL".equals(String.valueOf(Season1Features.invoke(Season1Features.invoke(obj, "getType", new Object[0]), "getEffectCategory", new Object[0])))) continue;
            return true;
        }
        return false;
    }

    static void splash(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPotion", new Object[0]);
        if (!ClaimRules229.harmful((Collection)Season1Features.invoke(object2, "getEffects", new Object[0]))) {
            return;
        }
        Object object3 = Season1Features.invoke(object2, "getShooter", new Object[0]);
        for (Object e : (Collection)Season1Features.invoke(object, "getAffectedEntities", new Object[0])) {
            if (!ClaimRules229.protectedTarget(object3, e)) continue;
            Season1Features.invoke(object, "setIntensity", e, 0.0);
        }
    }

    static void cloud(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
        Object object3 = Season1Features.invoke(object2, "getBasePotionType", new Object[0]);
        ArrayList arrayList = new ArrayList((Collection)Season1Features.invoke(object2, "getCustomEffects", new Object[0]));
        if (object3 != null) {
            arrayList.addAll((Collection)Season1Features.invoke(object3, "getPotionEffects", new Object[0]));
        }
        if (!ClaimRules229.harmful(arrayList)) {
            return;
        }
        Object object4 = Season1Features.invoke(object2, "getSource", new Object[0]);
        Iterator iterator = ((Collection)Season1Features.invoke(object, "getAffectedEntities", new Object[0])).iterator();
        while (iterator.hasNext()) {
            if (!ClaimRules229.protectedTarget(object4, iterator.next())) continue;
            iterator.remove();
        }
    }
}

