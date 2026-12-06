/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.extra.WEventChatSafeBypass;
import onzesmp.plugin.managers.ChatSafetyManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public final class ChatSafetyListener
implements Listener {
    private final ChatSafetyManager safety;

    public ChatSafetyListener(ChatSafetyManager chatSafetyManager) {
        this.safety = chatSafetyManager;
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=true)
    public void onChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        if (WEventChatSafeBypass.shouldBypass(asyncPlayerChatEvent)) {
            return;
        }
        ChatSafetyManager.CheckResult checkResult = this.safety.check(asyncPlayerChatEvent.getPlayer(), asyncPlayerChatEvent.getMessage());
        if (checkResult.allowed) {
            return;
        }
        asyncPlayerChatEvent.setCancelled(true);
        MessageUtil.send((CommandSender)asyncPlayerChatEvent.getPlayer(), MessageUtil.error("Chat Safe \u00bb " + checkResult.reason));
    }
}

