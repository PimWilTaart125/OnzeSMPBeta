/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockExplodeEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent$SpawnReason
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 */
package onzesmp.plugin.listeners;

import onzesmp.plugin.managers.ProtManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public final class ProtListener
implements Listener {
    private final ProtManager prot;

    public ProtListener(ProtManager protManager) {
        this.prot = protManager;
    }

    private boolean deny(Player player, Location location) {
        return this.prot.at(location) != null && !this.prot.canAdmin(player);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        if (this.prot.isSelecting(blockBreakEvent.getPlayer()) && this.prot.canAdmin(blockBreakEvent.getPlayer())) {
            blockBreakEvent.setCancelled(true);
            this.prot.capture(blockBreakEvent.getPlayer(), blockBreakEvent.getBlock().getLocation());
            return;
        }
        if (this.deny(blockBreakEvent.getPlayer(), blockBreakEvent.getBlock().getLocation())) {
            blockBreakEvent.setCancelled(true);
            MessageUtil.send((CommandSender)blockBreakEvent.getPlayer(), MessageUtil.error("Dit gebied is beschermd."));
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
        if (playerInteractEvent.getClickedBlock() != null && this.deny(playerInteractEvent.getPlayer(), playerInteractEvent.getClickedBlock().getLocation())) {
            playerInteractEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onSpawn(CreatureSpawnEvent creatureSpawnEvent) {
        if (creatureSpawnEvent.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return;
        }
        if (this.prot.at(creatureSpawnEvent.getLocation()) != null) {
            creatureSpawnEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent entityExplodeEvent) {
        entityExplodeEvent.blockList().removeIf(block -> this.prot.at(block.getLocation()) != null);
    }

    @EventHandler
    public void onBlockExplode(BlockExplodeEvent blockExplodeEvent) {
        blockExplodeEvent.blockList().removeIf(block -> this.prot.at(block.getLocation()) != null);
    }
}

