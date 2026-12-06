/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.luckperms.api.LuckPerms
 *  net.luckperms.api.model.user.User
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.RegisteredServiceProvider
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.hooks;

import java.util.List;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class LuckPermsHook {
    private final JavaPlugin plugin;
    private LuckPerms api;

    public LuckPermsHook(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.hook();
    }

    public void hook() {
        this.api = null;
        try {
            if (Bukkit.getPluginManager().getPlugin("LuckPerms") == null) {
                return;
            }
            RegisteredServiceProvider registeredServiceProvider = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
            if (registeredServiceProvider != null) {
                this.api = (LuckPerms)registeredServiceProvider.getProvider();
                this.plugin.getLogger().info("LuckPerms integratie actief.");
            } else {
                this.plugin.getLogger().warning("LuckPerms is geladen, maar de API-provider is nog niet beschikbaar. LuckPerms-groepchecks vallen terug op default.");
            }
        }
        catch (Throwable throwable) {
            this.api = null;
            this.plugin.getLogger().warning("LuckPerms integratie kon niet worden geladen: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    public boolean isAvailable() {
        return this.api != null;
    }

    public String getPrimaryGroup(Player player) {
        if (this.api == null) {
            return "default";
        }
        User user = this.api.getUserManager().getUser(player.getUniqueId());
        return user == null ? "default" : user.getPrimaryGroup().toLowerCase();
    }

    public boolean isInAnyGroup(Player player, List<String> list) {
        if (this.api == null) {
            return false;
        }
        String string = this.getPrimaryGroup(player);
        return list.stream().map(String::toLowerCase).anyMatch(string::equals);
    }
}

