/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.AntiCheatManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class PlayerDataManager {
    private final OnzeSMP plugin;
    private final File directory;
    private final Map<UUID, YamlConfiguration> cache = new ConcurrentHashMap<UUID, YamlConfiguration>();
    private final Map<UUID, Long> sessionStartedAt = new ConcurrentHashMap<UUID, Long>();
    private BukkitTask autosaveTask;

    public PlayerDataManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.directory = new File(onzeSMP.getDataFolder(), "Player data");
        if (!this.directory.exists() && !this.directory.mkdirs()) {
            onzeSMP.getLogger().warning("Kon de map 'Player data' niet aanmaken.");
        }
        this.startAutosave();
    }

    public void handleJoin(Player player) {
        UUID uUID = player.getUniqueId();
        YamlConfiguration yamlConfiguration = this.data(uUID);
        long l = System.currentTimeMillis();
        yamlConfiguration.set("uuid", (Object)uUID.toString());
        yamlConfiguration.set("naam", (Object)player.getName());
        yamlConfiguration.set("first-join", (Object)yamlConfiguration.getString("first-join", Instant.ofEpochMilli(Math.max(0L, player.getFirstPlayed())).toString()));
        yamlConfiguration.set("last-join", (Object)Instant.ofEpochMilli(l).toString());
        yamlConfiguration.set("last-seen", (Object)Instant.ofEpochMilli(l).toString());
        yamlConfiguration.set("online", (Object)true);
        yamlConfiguration.set("ip", null);
        this.sessionStartedAt.put(uUID, l);
        this.updateLastLocation(player, yamlConfiguration);
        this.save(uUID);
    }

    public void handleQuit(Player player) {
        this.savePlayer(player, false);
        this.sessionStartedAt.remove(player.getUniqueId());
    }

    public void recordDeath(Player player) {
        YamlConfiguration yamlConfiguration = this.data(player.getUniqueId());
        yamlConfiguration.set("stats.deaths", (Object)(yamlConfiguration.getLong("stats.deaths", 0L) + 1L));
        this.savePlayer(player, true);
    }

    public void recordAntiCheatFlag(Player player, AntiCheatManager.CheckType checkType, double d, double d2) {
        if (player == null || checkType == null) {
            return;
        }
        YamlConfiguration yamlConfiguration = this.data(player.getUniqueId());
        String string = "anticheat.checks." + checkType.name().toLowerCase();
        yamlConfiguration.set("naam", (Object)player.getName());
        yamlConfiguration.set("anticheat.total-flags", (Object)(yamlConfiguration.getLong("anticheat.total-flags", 0L) + 1L));
        yamlConfiguration.set("anticheat.total-added-vl", (Object)(yamlConfiguration.getDouble("anticheat.total-added-vl", 0.0) + Math.max(0.0, d)));
        yamlConfiguration.set("anticheat.current-total-vl", (Object)Math.max(0.0, d2));
        yamlConfiguration.set("anticheat.last-check", (Object)checkType.display());
        yamlConfiguration.set("anticheat.last-flag", (Object)Instant.now().toString());
        yamlConfiguration.set(string + ".flags", (Object)(yamlConfiguration.getLong(string + ".flags", 0L) + 1L));
        yamlConfiguration.set(string + ".last-flag", (Object)Instant.now().toString());
        this.save(player.getUniqueId());
    }

    public void recordAntiCheatAutoJail(Player player, AntiCheatManager.CheckType checkType) {
        if (player == null) {
            return;
        }
        YamlConfiguration yamlConfiguration = this.data(player.getUniqueId());
        yamlConfiguration.set("anticheat.auto-jails", (Object)(yamlConfiguration.getLong("anticheat.auto-jails", 0L) + 1L));
        yamlConfiguration.set("anticheat.last-auto-jail", (Object)Instant.now().toString());
        if (checkType != null) {
            yamlConfiguration.set("anticheat.last-auto-jail-check", (Object)checkType.display());
        }
        this.save(player.getUniqueId());
    }

    public long getTotalFlags(UUID uUID) {
        return this.data(uUID).getLong("anticheat.total-flags", 0L);
    }

    public long getPlaytimeSeconds(UUID uUID) {
        long l = this.data(uUID).getLong("playtime.seconds", 0L);
        Long l2 = this.sessionStartedAt.get(uUID);
        if (l2 == null) {
            return l;
        }
        return l + Math.max(0L, (System.currentTimeMillis() - l2) / 1000L);
    }

    public boolean isTpaEnabled(UUID uUID) {
        return this.data(uUID).getBoolean("settings.tpa-enabled", true);
    }

    public void setTpaEnabled(UUID uUID, boolean bl) {
        this.data(uUID).set("settings.tpa-enabled", (Object)bl);
        this.save(uUID);
    }

    public boolean isSpawnJoinEnabled(UUID uUID) {
        return this.data(uUID).getBoolean("settings.spawnjoin-enabled", true);
    }

    public void setSpawnJoinEnabled(UUID uUID, boolean bl) {
        this.data(uUID).set("settings.spawnjoin-enabled", (Object)bl);
        this.save(uUID);
    }

    public String getChatMode(UUID uUID) {
        return this.data(uUID).getString("settings.chat-mode", "GLOBAL");
    }

    public void setChatMode(UUID uUID, String string) {
        this.data(uUID).set("settings.chat-mode", (Object)(string == null ? "GLOBAL" : string.toUpperCase()));
        this.save(uUID);
    }

    public void saveAllOnline() {
        for (Player object : Bukkit.getOnlinePlayers()) {
            this.savePlayer(object, true);
        }
        for (UUID uUID : this.cache.keySet()) {
            this.save(uUID);
        }
    }

    public void shutdown() {
        if (this.autosaveTask != null) {
            this.autosaveTask.cancel();
        }
        this.saveAllOnline();
        for (Player player : Bukkit.getOnlinePlayers()) {
            YamlConfiguration yamlConfiguration = this.data(player.getUniqueId());
            yamlConfiguration.set("online", (Object)false);
            yamlConfiguration.set("last-seen", (Object)Instant.now().toString());
            this.save(player.getUniqueId());
        }
        this.sessionStartedAt.clear();
        this.cache.clear();
    }

    private void savePlayer(Player player, boolean bl) {
        UUID uUID = player.getUniqueId();
        YamlConfiguration yamlConfiguration = this.data(uUID);
        long l = System.currentTimeMillis();
        Long l2 = this.sessionStartedAt.get(uUID);
        if (l2 != null) {
            long l3 = Math.max(0L, (l - l2) / 1000L);
            yamlConfiguration.set("playtime.seconds", (Object)(yamlConfiguration.getLong("playtime.seconds", 0L) + l3));
            yamlConfiguration.set("playtime.formatted", (Object)PlayerDataManager.formatDuration(yamlConfiguration.getLong("playtime.seconds", 0L)));
            if (bl) {
                this.sessionStartedAt.put(uUID, l);
            }
        }
        yamlConfiguration.set("uuid", (Object)uUID.toString());
        yamlConfiguration.set("naam", (Object)player.getName());
        yamlConfiguration.set("last-seen", (Object)Instant.ofEpochMilli(l).toString());
        yamlConfiguration.set("online", (Object)(bl && player.isOnline() ? 1 : 0));
        this.updateLastLocation(player, yamlConfiguration);
        this.save(uUID);
    }

    private void updateLastLocation(Player player, YamlConfiguration yamlConfiguration) {
        Location location = player.getLocation();
        if (location.getWorld() == null) {
            return;
        }
        yamlConfiguration.set("last-location.world", (Object)location.getWorld().getName());
        yamlConfiguration.set("last-location.x", (Object)location.getX());
        yamlConfiguration.set("last-location.y", (Object)location.getY());
        yamlConfiguration.set("last-location.z", (Object)location.getZ());
        yamlConfiguration.set("last-location.yaw", (Object)Float.valueOf(location.getYaw()));
        yamlConfiguration.set("last-location.pitch", (Object)Float.valueOf(location.getPitch()));
    }

    private void startAutosave() {
        long l = Math.max(30L, this.plugin.getConfig().getLong("player-data.autosave-seconds", 120L));
        this.autosaveTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::saveAllOnline, l * 20L, l * 20L);
    }

    private YamlConfiguration data(UUID uUID2) {
        return this.cache.computeIfAbsent(uUID2, uUID -> YamlConfiguration.loadConfiguration((File)this.file((UUID)uUID)));
    }

    private File file(UUID uUID) {
        return new File(this.directory, String.valueOf(uUID) + ".yml");
    }

    private void save(UUID uUID) {
        YamlConfiguration yamlConfiguration = this.cache.get(uUID);
        if (yamlConfiguration == null) {
            return;
        }
        try {
            yamlConfiguration.save(this.file(uUID));
        }
        catch (IOException iOException) {
            this.plugin.getLogger().log(Level.SEVERE, "Kon Player data voor " + String.valueOf(uUID) + " niet opslaan.", iOException);
        }
    }

    public static String formatDuration(long l) {
        long l2 = l / 86400L;
        long l3 = l % 86400L / 3600L;
        long l4 = l % 3600L / 60L;
        long l5 = l % 60L;
        return l2 + "d " + l3 + "u " + l4 + "m " + l5 + "s";
    }
}

