/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  org.bukkit.Bukkit
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.ServicePriority
 */
package onzesmp.plugin.hooks;

import net.milkbowl.vault.economy.Economy;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.hooks.VaultEconomyProvider;
import onzesmp.plugin.managers.EconomyManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;

public final class VaultHook {
    private VaultHook() {
    }

    public static boolean register(OnzeSMP onzeSMP, EconomyManager economyManager) {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        Bukkit.getServicesManager().register(Economy.class, new VaultEconomyProvider(economyManager), onzeSMP, ServicePriority.Highest);
        onzeSMP.getLogger().info("OnzeSMPBeta Economy is als Vault economy provider geregistreerd.");
        return true;
    }
}

