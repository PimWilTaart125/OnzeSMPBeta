/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class ClaimVisualFix
implements Listener {
    private final JavaPlugin plugin;
    private final ClaimManager claims;
    private final Map<UUID, Location> firstCorners = new ConcurrentHashMap<UUID, Location>();

    public ClaimVisualFix(JavaPlugin javaPlugin, ClaimManager claimManager) {
        this.plugin = javaPlugin;
        this.claims = claimManager;
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void onClaimSelection(PlayerInteractEvent playerInteractEvent) {
        Player player = playerInteractEvent.getPlayer();
        if (player == null || this.claims == null || !this.claims.isSelecting(player) || !this.claims.hasSelectorInHand(player)) {
            return;
        }
        if (playerInteractEvent.getHand() != null && playerInteractEvent.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Block block = playerInteractEvent.getClickedBlock();
        if (block == null) {
            return;
        }
        if (playerInteractEvent.getAction() == Action.RIGHT_CLICK_BLOCK) {
            this.firstCorners.put(player.getUniqueId(), block.getLocation().clone());
            return;
        }
        if (playerInteractEvent.getAction() != Action.LEFT_CLICK_BLOCK) {
            return;
        }
        Location location = this.firstCorners.get(player.getUniqueId());
        if (location == null) {
            return;
        }
        Location location2 = block.getLocation().clone();
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            UUID uUID = this.claims.owner(location);
            UUID uUID2 = this.claims.owner(location2);
            UUID uUID3 = player.getUniqueId();
            if (uUID3.equals(uUID) && uUID3.equals(uUID2)) {
                this.showCorners(player, location, location2);
                this.firstCorners.remove(uUID3);
            }
        }, 2L);
    }

    private void showCorners(Player player, Location location, Location location2) {
        if (!this.plugin.getConfig().getBoolean("region-visuals.enabled", true)) {
            return;
        }
        if (location == null || location2 == null || location.getWorld() == null || location2.getWorld() == null || location.getWorld() != location2.getWorld()) {
            return;
        }
        World world = location.getWorld();
        int n = Math.min(location.getBlockX(), location2.getBlockX());
        int n2 = Math.max(location.getBlockX(), location2.getBlockX());
        int n3 = Math.min(location.getBlockZ(), location2.getBlockZ());
        int n4 = Math.max(location.getBlockZ(), location2.getBlockZ());
        ArrayList<Location> arrayList = new ArrayList<Location>();
        HashSet<String> hashSet = new HashSet<String>();
        this.addCornerL(arrayList, hashSet, world, n, n3, 1, 1);
        this.addCornerL(arrayList, hashSet, world, n2, n3, -1, 1);
        this.addCornerL(arrayList, hashSet, world, n, n4, 1, -1);
        this.addCornerL(arrayList, hashSet, world, n2, n4, -1, -1);
        for (Location location3 : arrayList) {
            player.sendBlockChange(location3, Material.GOLD_BLOCK.createBlockData());
        }
        MessageUtil.send((CommandSender)player, MessageUtil.success("De 4 hoeken van je claim zijn tijdelijk gemarkeerd met gouden blokken."));
        long l = (long)Math.max(5, this.plugin.getConfig().getInt("region-visuals.duration-seconds", 20)) * 20L;
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            for (Location loc2 : arrayList) {
                if (loc2.getWorld() != world) continue;
                player.sendBlockChange(loc2, loc2.getBlock().getBlockData());
            }
        }, l);
    }

    private void addCornerL(List<Location> list, Set<String> set, World world, int n, int n2, int n3, int n4) {
        this.add(list, set, world, n, n2);
        this.add(list, set, world, n + n3, n2);
        this.add(list, set, world, n, n2 + n4);
    }

    private void add(List<Location> list, Set<String> set, World world, int n, int n2) {
        String string = n + ":" + n2;
        if (!set.add(string)) {
            return;
        }
        Block block = world.getHighestBlockAt(n, n2);
        list.add(new Location(world, (double)n, (double)(block.getY() + 1), (double)n2));
    }
}

