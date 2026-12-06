/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.InventoryView
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.extra;

import onzesmp.plugin.extra.TagClickFix153;
import onzesmp.plugin.extra.TagGuiHolder151;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.plugin.Plugin;

public final class TagGuiGuard151
implements Listener {
    public static void init(Plugin plugin) {
        Bukkit.getPluginManager().registerEvents((Listener)new TagGuiGuard151(), plugin);
    }

    private static boolean isTagView(InventoryView inventoryView) {
        if (inventoryView != null) {
            return inventoryView.getTopInventory().getHolder() instanceof TagGuiHolder151;
        }
        return false;
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void onClickLow(InventoryClickEvent inventoryClickEvent) {
        if (TagGuiGuard151.isTagView(inventoryClickEvent.getView())) {
            inventoryClickEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onClickHigh(InventoryClickEvent inventoryClickEvent) {
        if (TagGuiGuard151.isTagView(inventoryClickEvent.getView())) {
            inventoryClickEvent.setCancelled(true);
            try {
                TagClickFix153.handle(inventoryClickEvent);
            }
            catch (Throwable throwable) {
                throwable.printStackTrace();
            }
        }
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void onDragLow(InventoryDragEvent inventoryDragEvent) {
        if (TagGuiGuard151.isTagView(inventoryDragEvent.getView())) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onDragHigh(InventoryDragEvent inventoryDragEvent) {
        if (TagGuiGuard151.isTagView(inventoryDragEvent.getView())) {
            inventoryDragEvent.setCancelled(true);
        }
    }
}

