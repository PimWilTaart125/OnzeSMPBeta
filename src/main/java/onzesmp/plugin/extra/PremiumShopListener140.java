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

import onzesmp.plugin.extra.PremiumShop135;
import onzesmp.plugin.extra.PremiumShopHolder140;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class PremiumShopListener140
implements Listener {
    private static boolean isShop(InventoryClickEvent inventoryClickEvent) {
        return inventoryClickEvent != null && inventoryClickEvent.getView() != null && PremiumShopListener140.isShopInventory(inventoryClickEvent.getView().getTopInventory());
    }

    private static boolean isShop(InventoryDragEvent inventoryDragEvent) {
        return inventoryDragEvent != null && inventoryDragEvent.getView() != null && PremiumShopListener140.isShopInventory(inventoryDragEvent.getView().getTopInventory());
    }

    private static boolean isShopInventory(Inventory inventory) {
        if (inventory == null) {
            return false;
        }
        InventoryHolder inventoryHolder = inventory.getHolder();
        return inventoryHolder instanceof PremiumShopHolder140;
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void cancelClickEarly(InventoryClickEvent inventoryClickEvent) {
        if (PremiumShopListener140.isShop(inventoryClickEvent)) {
            inventoryClickEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void handleClickFinal(InventoryClickEvent inventoryClickEvent) {
        if (!PremiumShopListener140.isShop(inventoryClickEvent)) {
            return;
        }
        inventoryClickEvent.setCancelled(true);
        HumanEntity humanEntity = inventoryClickEvent.getWhoClicked();
        if (humanEntity == null) {
            return;
        }
        PremiumShop135.onClickDirect(humanEntity, inventoryClickEvent.getRawSlot(), inventoryClickEvent.getClick().name());
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void cancelDragEarly(InventoryDragEvent inventoryDragEvent) {
        if (PremiumShopListener140.isShop(inventoryDragEvent)) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void cancelDragFinal(InventoryDragEvent inventoryDragEvent) {
        if (!PremiumShopListener140.isShop(inventoryDragEvent)) {
            return;
        }
        inventoryDragEvent.setCancelled(true);
    }
}

