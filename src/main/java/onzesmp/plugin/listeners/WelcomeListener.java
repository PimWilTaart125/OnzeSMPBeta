/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.WelcomeManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

public final class WelcomeListener
implements Listener {
    private final OnzeSMP plugin;
    private final WelcomeManager m;

    public WelcomeListener(OnzeSMP onzeSMP, WelcomeManager welcomeManager) {
        this.plugin = onzeSMP;
        this.m = welcomeManager;
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        boolean bl = !playerJoinEvent.getPlayer().hasPlayedBefore();
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.m.joined(playerJoinEvent.getPlayer(), bl));
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        this.m.handleChat(asyncPlayerChatEvent.getPlayer(), asyncPlayerChatEvent.getMessage());
    }
}

