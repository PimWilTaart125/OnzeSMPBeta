/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityPickupItemEvent
 *  org.bukkit.event.entity.FoodLevelChangeEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerTeleportEvent
 */
package onzesmp.plugin.listeners;

import java.util.Set;
import onzesmp.plugin.managers.JailAddonManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public final class JailListener
implements Listener {
    private static final Set<String> ALLOWED_COMMANDS = Set.of("jailtime", "sorry", "eten");
    private final JailManager jail;
    private final JailAddonManager addon;

    public JailListener(JailManager jailManager, JailAddonManager jailAddonManager) {
        this.jail = jailManager;
        this.addon = jailAddonManager;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        Player player = blockBreakEvent.getPlayer();
        if (this.jail.isSetupTool(player) && this.jail.canAdmin(player)) {
            blockBreakEvent.setCancelled(true);
            this.jail.captureSetupBlock(player, blockBreakEvent.getBlock().getLocation());
            return;
        }
        if (this.jail.isJailed(player.getUniqueId())) {
            blockBreakEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent blockPlaceEvent) {
        if (this.jail.isJailed(blockPlaceEvent.getPlayer().getUniqueId())) {
            blockPlaceEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        if (playerInteractEvent.getClickedBlock() == null) {
            return;
        }
        Player player = playerInteractEvent.getPlayer();
        if (!this.jail.isJailed(player.getUniqueId())) {
            return;
        }
        playerInteractEvent.setCancelled(true);
        if (playerInteractEvent.getClickedBlock().getType() != Material.STONE_BUTTON) {
            return;
        }
        JailManager.ButtonType buttonType = this.jail.buttonAt(playerInteractEvent.getClickedBlock().getLocation());
        if (buttonType != null) {
            this.addon.handlePhysicalButton(player, buttonType, playerInteractEvent.getClickedBlock().getLocation());
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        Player player = playerMoveEvent.getPlayer();
        if (!this.jail.isJailed(player.getUniqueId()) || playerMoveEvent.getTo() == null) {
            return;
        }
        this.jail.markMoved(player, playerMoveEvent.getFrom(), playerMoveEvent.getTo());
        if (!this.jail.isInside(playerMoveEvent.getTo())) {
            this.jail.handleEscape(player);
            Location location = this.jail.getSpawn();
            if (location != null) {
                playerMoveEvent.setTo(location);
            }
        }
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent playerTeleportEvent) {
        Player player = playerTeleportEvent.getPlayer();
        if (!this.jail.isJailed(player.getUniqueId()) || playerTeleportEvent.getTo() == null) {
            return;
        }
        if (!this.jail.isInside(playerTeleportEvent.getTo())) {
            this.jail.handleEscape(player);
            Location location = this.jail.getSpawn();
            if (location != null) {
                playerTeleportEvent.setTo(location);
            }
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
        if (!this.jail.isJailed(playerCommandPreprocessEvent.getPlayer().getUniqueId())) {
            return;
        }
        String string = playerCommandPreprocessEvent.getMessage().substring(1).trim().split("\\s+")[0].toLowerCase();
        int n = string.indexOf(58);
        if (n >= 0) {
            string = string.substring(n + 1);
        }
        if (ALLOWED_COMMANDS.contains(string)) {
            return;
        }
        playerCommandPreprocessEvent.setCancelled(true);
        MessageUtil.send((CommandSender)playerCommandPreprocessEvent.getPlayer(), MessageUtil.jailError("Je kunt in jail alleen /jailtime, /eten en /sorry gebruiken."));
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent playerDropItemEvent) {
        if (this.jail.isJailed(playerDropItemEvent.getPlayer().getUniqueId())) {
            playerDropItemEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent entityPickupItemEvent) {
        Player player;
        LivingEntity livingEntity = entityPickupItemEvent.getEntity();
        if (livingEntity instanceof Player && this.jail.isJailed((player = (Player)livingEntity).getUniqueId())) {
            entityPickupItemEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        Player player;
        Entity entity = entityDamageByEntityEvent.getDamager();
        if (entity instanceof Player && this.jail.isJailed((player = (Player)entity).getUniqueId())) {
            entityDamageByEntityEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onFood(FoodLevelChangeEvent foodLevelChangeEvent) {
        Player player;
        HumanEntity humanEntity = foodLevelChangeEvent.getEntity();
        if (humanEntity instanceof Player && this.jail.isJailed((player = (Player)humanEntity).getUniqueId())) {
            foodLevelChangeEvent.setCancelled(true);
            player.setFoodLevel(20);
            player.setSaturation(20.0f);
        }
    }
}

