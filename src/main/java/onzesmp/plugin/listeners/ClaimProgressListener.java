/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.ClaimManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.plugin.Plugin;

public final class ClaimProgressListener
implements Listener {
    private final OnzeSMP plugin;
    private final ClaimManager claims;

    public ClaimProgressListener(OnzeSMP onzeSMP, ClaimManager claimManager) {
        this.plugin = onzeSMP;
        this.claims = claimManager;
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        Player player = asyncPlayerChatEvent.getPlayer();
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.claims.recordChatMessage(player));
    }
}

