/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.listeners;

import java.util.Locale;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.managers.WelcomeManager;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

public final class LanguageListener
implements Listener {
    private final OnzeSMP plugin;
    private final LanguageManager languages;
    private final WelcomeManager welcome;

    public LanguageListener(OnzeSMP onzeSMP, LanguageManager languageManager, WelcomeManager welcomeManager) {
        this.plugin = onzeSMP;
        this.languages = languageManager;
        this.welcome = welcomeManager;
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        boolean bl;
        Player player = playerJoinEvent.getPlayer();
        boolean bl2 = bl = !player.hasPlayedBefore();
        if (!this.languages.hasLanguage(player)) {
            this.languages.beginSelection(player, bl);
            this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> this.languages.prompt(player), 5L);
            return;
        }
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.welcome.joined(player, bl));
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onLanguageChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        Player player = asyncPlayerChatEvent.getPlayer();
        if (!this.languages.isPending(player)) {
            return;
        }
        asyncPlayerChatEvent.setCancelled(true);
        String string = asyncPlayerChatEvent.getMessage() == null ? "" : asyncPlayerChatEvent.getMessage().trim();
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> {
            if (!this.languages.select(player, string)) {
                this.languages.prompt(player);
            }
        });
    }

    @EventHandler(priority=EventPriority.NORMAL, ignoreCancelled=true)
    public void onWelcomeChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        if (!this.languages.isPending(asyncPlayerChatEvent.getPlayer())) {
            Player player = asyncPlayerChatEvent.getPlayer();
            String string = asyncPlayerChatEvent.getMessage();
            this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.welcome.handleChat(player, string));
        }
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
        String string;
        if (!this.languages.isPending(playerCommandPreprocessEvent.getPlayer())) {
            return;
        }
        String string2 = string = playerCommandPreprocessEvent.getMessage() == null ? "" : playerCommandPreprocessEvent.getMessage().trim().toLowerCase(Locale.ROOT);
        if (string.startsWith("/language") || string.startsWith("/taal") || string.startsWith("/lang") || string.startsWith("/sprache") || string.startsWith("/idioma")) {
            return;
        }
        playerCommandPreprocessEvent.setCancelled(true);
        this.languages.prompt(playerCommandPreprocessEvent.getPlayer());
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        if (!this.languages.isPending(playerMoveEvent.getPlayer()) || playerMoveEvent.getTo() == null) {
            return;
        }
        Location location = playerMoveEvent.getFrom();
        Location location2 = playerMoveEvent.getTo();
        if (location.getX() != location2.getX() || location.getY() != location2.getY() || location.getZ() != location2.getZ()) {
            playerMoveEvent.setTo(location);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        if (this.languages.isPending(blockBreakEvent.getPlayer())) {
            blockBreakEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onPlace(BlockPlaceEvent blockPlaceEvent) {
        if (this.languages.isPending(blockPlaceEvent.getPlayer())) {
            blockPlaceEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        if (this.languages.isPending(playerInteractEvent.getPlayer())) {
            playerInteractEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onDrop(PlayerDropItemEvent playerDropItemEvent) {
        if (this.languages.isPending(playerDropItemEvent.getPlayer())) {
            playerDropItemEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onDamage(EntityDamageEvent entityDamageEvent) {
        Player player;
        Entity entity = entityDamageEvent.getEntity();
        if (entity instanceof Player && this.languages.isPending(player = (Player)entity)) {
            entityDamageEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        this.languages.clearPending(playerQuitEvent.getPlayer());
    }
}

