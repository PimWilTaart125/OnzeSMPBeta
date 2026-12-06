/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 */
package onzesmp.plugin.extra;

import onzesmp.plugin.extra.HomeWarpHolder142;
import onzesmp.plugin.extra.HomeWarpPolish142;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class HomeWarpListener142
implements Listener {
    private static boolean ours(Inventory inventory) {
        if (inventory == null) {
            return false;
        }
        InventoryHolder inventoryHolder = inventory.getHolder();
        return inventoryHolder instanceof HomeWarpHolder142;
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void cancelEarly(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent != null && inventoryClickEvent.getView() != null && HomeWarpListener142.ours(inventoryClickEvent.getView().getTopInventory())) {
            inventoryClickEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void handle(InventoryClickEvent inventoryClickEvent) {
        if (inventoryClickEvent == null || inventoryClickEvent.getView() == null || !HomeWarpListener142.ours(inventoryClickEvent.getView().getTopInventory())) {
            return;
        }
        inventoryClickEvent.setCancelled(true);
        HumanEntity humanEntity = inventoryClickEvent.getWhoClicked();
        if (humanEntity != null) {
            HomeWarpPolish142.onClickDirect(humanEntity, inventoryClickEvent.getRawSlot(), inventoryClickEvent.getClick().name());
        }
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void drag1(InventoryDragEvent inventoryDragEvent) {
        if (inventoryDragEvent != null && inventoryDragEvent.getView() != null && HomeWarpListener142.ours(inventoryDragEvent.getView().getTopInventory())) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void drag2(InventoryDragEvent inventoryDragEvent) {
        if (inventoryDragEvent != null && inventoryDragEvent.getView() != null && HomeWarpListener142.ours(inventoryDragEvent.getView().getTopInventory())) {
            inventoryDragEvent.setCancelled(true);
        }
    }
}

