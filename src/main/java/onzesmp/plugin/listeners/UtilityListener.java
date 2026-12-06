/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerTeleportEvent
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.managers.EventManager;
import onzesmp.plugin.managers.SitManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public final class UtilityListener
implements Listener {
    private final SitManager sit;
    private final EventManager events;

    public UtilityListener(SitManager sitManager, EventManager eventManager) {
        this.sit = sitManager;
        this.events = eventManager;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        this.sit.stand(playerQuitEvent.getPlayer(), false);
        this.events.handleQuit(playerQuitEvent.getPlayer());
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent playerTeleportEvent) {
        if (this.sit.isSitting(playerTeleportEvent.getPlayer())) {
            this.sit.stand(playerTeleportEvent.getPlayer(), false);
        }
    }
}

