/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class SitManager {
    private final OnzeSMP plugin;
    private final Map<UUID, ArmorStand> seats = new HashMap<UUID, ArmorStand>();
    private final Map<UUID, Location> safeExitLocations = new HashMap<UUID, Location>();
    private BukkitTask cleanupTask;

    public SitManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.cleanupTask = Bukkit.getScheduler().runTaskTimer((Plugin)onzeSMP, this::cleanup, 20L, 20L);
    }

    public void toggle(Player player) {
        if (this.isSitting(player)) {
            this.stand(player, true);
        } else {
            this.sit(player);
        }
    }

    public boolean sit(Player player) {
        if (this.isSitting(player) || player.isInsideVehicle()) {
            return false;
        }
        Location location = player.getLocation().clone();
        double d = this.plugin.getConfig().getDouble("sit.seat-offset-y", -0.35);
        Location location2 = location.clone().add(0.0, d, 0.0);
        Entity entity = player.getWorld().spawnEntity(location2, EntityType.ARMOR_STAND);
        if (!(entity instanceof ArmorStand)) {
            entity.remove();
            return false;
        }
        ArmorStand armorStand = (ArmorStand)entity;
        armorStand.setVisible(false);
        armorStand.setGravity(false);
        armorStand.setMarker(true);
        armorStand.setSmall(true);
        armorStand.setInvulnerable(true);
        if (!armorStand.addPassenger((Entity)player)) {
            armorStand.remove();
            return false;
        }
        this.seats.put(player.getUniqueId(), armorStand);
        this.safeExitLocations.put(player.getUniqueId(), location);
        MessageUtil.send((CommandSender)player, MessageUtil.success("Je zit nu. Gebruik /sit opnieuw om op te staan."));
        return true;
    }

    public void stand(Player player, boolean bl) {
        ArmorStand armorStand = this.seats.remove(player.getUniqueId());
        Location location = this.safeExitLocations.remove(player.getUniqueId());
        if (armorStand != null) {
            armorStand.removePassenger((Entity)player);
            armorStand.remove();
        }
        if (location != null) {
            Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> player.teleport(location));
        }
        if (bl) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Je bent opgestaan."));
        }
    }

    public boolean isSitting(Player player) {
        return this.seats.containsKey(player.getUniqueId());
    }

    private void cleanup() {
        Iterator<Map.Entry<UUID, ArmorStand>> iterator = this.seats.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ArmorStand> entry = iterator.next();
            Player player = Bukkit.getPlayer((UUID)entry.getKey());
            ArmorStand armorStand = entry.getValue();
            if (player != null && player.isOnline() && player.isInsideVehicle()) continue;
            if (armorStand != null) {
                armorStand.remove();
            }
            this.safeExitLocations.remove(entry.getKey());
            iterator.remove();
        }
    }

    public void shutdown() {
        if (this.cleanupTask != null) {
            this.cleanupTask.cancel();
        }
        for (ArmorStand armorStand : this.seats.values()) {
            if (armorStand == null) continue;
            armorStand.remove();
        }
        this.seats.clear();
        this.safeExitLocations.clear();
    }
}

