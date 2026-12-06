/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 */
package onzesmp.plugin.extra;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public final class HomeWarpHolder142
implements InventoryHolder {
    private Inventory inventory;
    private final String mode;

    public HomeWarpHolder142(String string) {
        this.mode = string;
    }

    public String mode() {
        return this.mode;
    }

    public void bind(Inventory inventory) {
        this.inventory = inventory;
    }

    public Inventory getInventory() {
        return this.inventory;
    }
}

