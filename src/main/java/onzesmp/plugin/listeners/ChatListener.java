/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 */
package onzesmp.plugin.listeners;

import java.util.HashSet;
import onzesmp.plugin.extra.ReleaseExpansion163;
import onzesmp.plugin.managers.ChatManager;
import onzesmp.plugin.managers.ChatMinigameManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

public final class ChatListener
implements Listener {
    private final ChatManager chat;
    private final JailManager jail;
    private final ChatMinigameManager games;
    private final LanguageManager languages;

    public ChatListener(ChatManager chatManager, JailManager jailManager, ChatMinigameManager chatMinigameManager, LanguageManager languageManager) {
        this.chat = chatManager;
        this.jail = jailManager;
        this.games = chatMinigameManager;
        this.languages = languageManager;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        String string;
        if (ReleaseExpansion163.interceptChat(asyncPlayerChatEvent)) {
            return;
        }
        Player player3 = asyncPlayerChatEvent.getPlayer();
        if (this.jail.isJailed(player3.getUniqueId())) {
            asyncPlayerChatEvent.setCancelled(true);
            MessageUtil.send((CommandSender)player3, MessageUtil.jailError("Je kunt niet chatten terwijl je in jail zit."));
            return;
        }
        if (this.games.handleAnswer(player3, asyncPlayerChatEvent.getMessage())) {
            asyncPlayerChatEvent.setCancelled(true);
            return;
        }
        HashSet<Player> hashSet = new HashSet<Player>(asyncPlayerChatEvent.getRecipients());
        hashSet.removeIf(player -> this.jail.isJailed(player.getUniqueId()));
        ChatManager.Mode mode = this.chat.getMode(player3);
        switch (mode) {
            case GLOBAL: {
                string = "GLOBAL";
                break;
            }
            case NEAR: {
                string = "NEAR";
                double d = this.chat.nearRadius() * this.chat.nearRadius();
                hashSet.removeIf(player2 -> !player2.getWorld().equals((Object)player3.getWorld()) || player2.getLocation().distanceSquared(player3.getLocation()) > d);
                break;
            }
            case STAFF: {
                string = "STAFF";
                hashSet.removeIf(player -> !this.chat.canUseStaffChat((Player)player));
                break;
            }
            default: {
                string = "GLOBAL";
            }
        }
        if (mode == ChatManager.Mode.GLOBAL) {
            asyncPlayerChatEvent.getRecipients().clear();
            asyncPlayerChatEvent.setCancelled(false);
        } else {
            asyncPlayerChatEvent.setCancelled(true);
        }
        for (Player player4 : hashSet) {
            this.languages.sendPlayerChat(player4, player3, string, asyncPlayerChatEvent.getMessage());
        }
    }
}

