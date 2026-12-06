/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockExplodeEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent$SpawnReason
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.extra.ArmorStandFix167;
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public final class ClaimListener
implements Listener {
    private final ClaimManager m;

    public ClaimListener(ClaimManager claimManager) {
        this.m = claimManager;
    }

    private boolean deny(Player player, Location location) {
        return this.m.exists(location) && !this.m.trusted(player, location);
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onSelect(PlayerInteractEvent playerInteractEvent) {
        Player player = playerInteractEvent.getPlayer();
        if (!this.m.isSelecting(player) || !this.m.hasSelectorInHand(player) || playerInteractEvent.getClickedBlock() == null) {
            return;
        }
        Action action = playerInteractEvent.getAction();
        if (action == Action.RIGHT_CLICK_BLOCK) {
            playerInteractEvent.setCancelled(true);
            this.m.selectCorner(player, 2, playerInteractEvent.getClickedBlock().getLocation());
        } else if (action == Action.LEFT_CLICK_BLOCK) {
            playerInteractEvent.setCancelled(true);
            this.m.selectCorner(player, 1, playerInteractEvent.getClickedBlock().getLocation());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        if (this.m.shouldCancelSelectorBreak(blockBreakEvent.getPlayer())) {
            blockBreakEvent.setCancelled(true);
            return;
        }
        if (this.deny(blockBreakEvent.getPlayer(), blockBreakEvent.getBlock().getLocation())) {
            blockBreakEvent.setCancelled(true);
            MessageUtil.send((CommandSender)blockBreakEvent.getPlayer(), MessageUtil.error("Dit gebied is geclaimd door " + this.m.ownerName(blockBreakEvent.getBlock().getLocation()) + "."));
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent blockPlaceEvent) {
        if (this.deny(blockPlaceEvent.getPlayer(), blockPlaceEvent.getBlock().getLocation())) {
            blockPlaceEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        if (this.m.isSelecting(playerInteractEvent.getPlayer()) && this.m.hasSelectorInHand(playerInteractEvent.getPlayer())) {
            return;
        }
        if (playerInteractEvent.getClickedBlock() != null && this.isContainer(playerInteractEvent.getClickedBlock().getType()) && this.deny(playerInteractEvent.getPlayer(), playerInteractEvent.getClickedBlock().getLocation())) {
            playerInteractEvent.setCancelled(true);
            MessageUtil.send((CommandSender)playerInteractEvent.getPlayer(), MessageUtil.error("Je bent niet vertrouwd in deze claim."));
        }
    }

    @EventHandler
    public void onSpawn(CreatureSpawnEvent creatureSpawnEvent) {
        if (creatureSpawnEvent.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return;
        }
        if (this.m.exists(creatureSpawnEvent.getLocation()) && this.m.mobsProtected(creatureSpawnEvent.getLocation())) {
            ArmorStandFix167.cancelSpawn(creatureSpawnEvent, true);
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent entityExplodeEvent) {
        entityExplodeEvent.blockList().removeIf(block -> this.m.exists(block.getLocation()) && this.m.explosionsProtected(block.getLocation()));
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent blockExplodeEvent) {
        blockExplodeEvent.blockList().removeIf(block -> this.m.exists(block.getLocation()) && this.m.explosionsProtected(block.getLocation()));
    }

    private boolean isContainer(Material material) {
        String string = material.name();
        return string.contains("CHEST") || string.contains("SHULKER_BOX") || string.equals("BARREL") || string.contains("FURNACE") || string.equals("HOPPER") || string.equals("DISPENSER") || string.equals("DROPPER") || string.equals("BREWING_STAND");
    }
}

