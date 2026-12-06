/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerChangedWorldEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerTeleportEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.SpawnProtectManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class SpawnEnvironmentListener
implements Listener {
    private final OnzeSMP plugin;
    private final SpawnProtectManager m;
    private BukkitTask task;

    public SpawnEnvironmentListener(OnzeSMP onzeSMP, SpawnProtectManager spawnProtectManager) {
        this.plugin = onzeSMP;
        this.m = spawnProtectManager;
        this.task = Bukkit.getScheduler().runTaskTimer((Plugin)onzeSMP, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                spawnProtectManager.applyEnvironment(player, player.getLocation());
            }
        }, 20L, 40L);
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent playerTeleportEvent) {
        if (playerTeleportEvent.getTo() != null) {
            this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.m.applyEnvironment(playerTeleportEvent.getPlayer(), playerTeleportEvent.getPlayer().getLocation()));
        }
    }

    @EventHandler
    public void onWorld(PlayerChangedWorldEvent playerChangedWorldEvent) {
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.m.applyEnvironment(playerChangedWorldEvent.getPlayer(), playerChangedWorldEvent.getPlayer().getLocation()));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.m.applyEnvironment(playerJoinEvent.getPlayer(), playerJoinEvent.getPlayer().getLocation()));
    }
}

