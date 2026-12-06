/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.managers.SpawnManager;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;

public final class PlayerListener
implements Listener {
    private final OnzeSMP plugin;
    private final SpawnManager spawn;
    private final JailManager jail;
    private final BackManager back;
    private final PlayerDataManager playerData;

    public PlayerListener(OnzeSMP onzeSMP, SpawnManager spawnManager, JailManager jailManager, BackManager backManager, PlayerDataManager playerDataManager) {
        this.plugin = onzeSMP;
        this.spawn = spawnManager;
        this.jail = jailManager;
        this.back = backManager;
        this.playerData = playerDataManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        Location location;
        this.playerData.handleJoin(playerJoinEvent.getPlayer());
        if (this.jail.isJailed(playerJoinEvent.getPlayer().getUniqueId())) {
            this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.jail.enforce(playerJoinEvent.getPlayer()));
            return;
        }
        if (this.plugin.getConfig().getBoolean("spawn.join-at-spawn", true) && this.spawn.isSpawnJoinEnabled(playerJoinEvent.getPlayer()) && (location = this.spawn.getSpawn()) != null) {
            this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> playerJoinEvent.getPlayer().teleport(location));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        this.playerData.handleQuit(playerQuitEvent.getPlayer());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent playerRespawnEvent) {
        Location location;
        if (this.jail.isJailed(playerRespawnEvent.getPlayer().getUniqueId())) {
            Location location2 = this.jail.getSpawn();
            if (location2 != null) {
                playerRespawnEvent.setRespawnLocation(location2);
            }
            return;
        }
        if (this.plugin.getConfig().getBoolean("spawn.respawn-at-spawn", true) && (location = this.spawn.getSpawn()) != null) {
            playerRespawnEvent.setRespawnLocation(location);
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent playerDeathEvent) {
        this.back.remember(playerDeathEvent.getEntity(), playerDeathEvent.getEntity().getLocation());
        this.playerData.recordDeath(playerDeathEvent.getEntity());
    }
}

