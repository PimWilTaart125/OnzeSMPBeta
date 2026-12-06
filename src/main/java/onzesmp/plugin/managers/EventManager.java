/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.CountdownManager;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class EventManager {
    private final OnzeSMP plugin;
    private final CountdownManager countdown;
    private final DataFile data;
    private final Set<UUID> participants = new HashSet<UUID>();
    private final Map<UUID, Location> returnLocations = new HashMap<UUID, Location>();
    private String activeName;
    private boolean live;

    public EventManager(OnzeSMP onzeSMP, CountdownManager countdownManager) {
        this.plugin = onzeSMP;
        this.countdown = countdownManager;
        this.data = new DataFile(onzeSMP, "events.yml");
    }

    public void setSpawn(Player player) {
        this.data.get().set("spawn", null);
        LocationUtil.save(this.data.get().createSection("spawn"), player.getLocation());
        this.data.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Event spawn ingesteld."));
    }

    public Location getSpawn() {
        return LocationUtil.load(this.data.get().getConfigurationSection("spawn"));
    }

    public boolean start(String string, int n) {
        if (this.activeName != null || this.countdown.isRunning() || this.getSpawn() == null) {
            return false;
        }
        this.activeName = string;
        this.live = false;
        MessageUtil.broadcast(MessageUtil.normal("Event \u00a7f" + string + "\u00a77 is geopend! Gebruik \u00a7f/event join\u00a77."));
        return this.countdown.start(n, "Event " + string, () -> {
            this.live = true;
            Location location = this.getSpawn();
            for (UUID uUID : new HashSet<UUID>(this.participants)) {
                Player player = Bukkit.getPlayer((UUID)uUID);
                if (player == null || location == null) continue;
                player.teleport(location);
            }
            MessageUtil.broadcast(MessageUtil.success("Event " + string + " is gestart met " + this.participants.size() + " deelnemer(s)."));
        });
    }

    public boolean join(Player player) {
        if (this.activeName == null) {
            return false;
        }
        if (this.participants.add(player.getUniqueId())) {
            Location location;
            this.returnLocations.put(player.getUniqueId(), player.getLocation().clone());
            MessageUtil.send((CommandSender)player, MessageUtil.success("Je doet mee aan event " + this.activeName + "."));
            if (this.live && (location = this.getSpawn()) != null) {
                player.teleport(location);
            }
        } else {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Je doet al mee aan dit event."));
        }
        return true;
    }

    public boolean leave(Player player) {
        if (!this.participants.remove(player.getUniqueId())) {
            return false;
        }
        Location location = this.returnLocations.remove(player.getUniqueId());
        if (location != null && location.getWorld() != null) {
            player.teleport(location);
        }
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Je hebt het event verlaten."));
        return true;
    }

    public boolean stop() {
        if (this.activeName == null && !this.countdown.isRunning()) {
            return false;
        }
        String string = this.activeName == null ? "event" : this.activeName;
        this.countdown.cancel();
        for (UUID uUID : new HashSet<UUID>(this.participants)) {
            Player player = Bukkit.getPlayer((UUID)uUID);
            Location location = this.returnLocations.get(uUID);
            if (player == null || location == null || location.getWorld() == null) continue;
            player.teleport(location);
        }
        this.participants.clear();
        this.returnLocations.clear();
        this.activeName = null;
        this.live = false;
        MessageUtil.broadcast(MessageUtil.normal("Event " + string + " is gestopt."));
        return true;
    }

    public void handleQuit(Player player) {
        this.participants.remove(player.getUniqueId());
        this.returnLocations.remove(player.getUniqueId());
    }

    public boolean isActive() {
        return this.activeName != null;
    }

    public boolean isLive() {
        return this.live;
    }

    public String getActiveName() {
        return this.activeName;
    }

    public int participantCount() {
        return this.participants.size();
    }

    public boolean isParticipant(UUID uUID) {
        return this.participants.contains(uUID);
    }

    public void shutdown() {
        this.stopSilently();
    }

    private void stopSilently() {
        this.countdown.cancel();
        for (UUID uUID : new HashSet<UUID>(this.participants)) {
            Player player = Bukkit.getPlayer((UUID)uUID);
            Location location = this.returnLocations.get(uUID);
            if (player == null || location == null || location.getWorld() == null) continue;
            player.teleport(location);
        }
        this.participants.clear();
        this.returnLocations.clear();
        this.activeName = null;
        this.live = false;
    }
}

