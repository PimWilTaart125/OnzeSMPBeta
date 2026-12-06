/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.EntityType
 *  org.bukkit.event.entity.CreatureSpawnEvent
 */
package onzesmp.plugin.extra;

import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;

public final class ArmorStandFix167 {
    private ArmorStandFix167() {
    }

    public static void cancelSpawn(CreatureSpawnEvent creatureSpawnEvent, boolean bl) {
        if (creatureSpawnEvent == null) {
            return;
        }
        if (bl && creatureSpawnEvent.getEntity() != null && creatureSpawnEvent.getEntity().getType() == EntityType.ARMOR_STAND) {
            return;
        }
        creatureSpawnEvent.setCancelled(bl);
    }
}

