/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.managers.ModerationManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public final class ModerationListener
implements Listener {
    private final ModerationManager moderation;

    public ModerationListener(ModerationManager moderationManager) {
        this.moderation = moderationManager;
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        if (this.moderation.isBanned(playerJoinEvent.getPlayer().getUniqueId())) {
            playerJoinEvent.getPlayer().kickPlayer(this.moderation.banMessage(playerJoinEvent.getPlayer().getUniqueId()));
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        if (this.moderation.isMuted(asyncPlayerChatEvent.getPlayer().getUniqueId())) {
            asyncPlayerChatEvent.setCancelled(true);
            MessageUtil.send((CommandSender)asyncPlayerChatEvent.getPlayer(), MessageUtil.error("Je bent gemute. " + this.moderation.muteInfo(asyncPlayerChatEvent.getPlayer().getUniqueId())));
        }
    }
}

