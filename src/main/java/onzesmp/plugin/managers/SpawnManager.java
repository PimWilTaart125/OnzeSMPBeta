/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.managers;

import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SpawnManager {
    private final DataFile data;
    private final BackManager backManager;
    private final PlayerDataManager playerData;

    public SpawnManager(JavaPlugin javaPlugin, BackManager backManager, PlayerDataManager playerDataManager) {
        this.data = new DataFile(javaPlugin, "spawn.yml");
        this.backManager = backManager;
        this.playerData = playerDataManager;
    }

    public void setSpawn(Player player) {
        ConfigurationSection configurationSection = this.data.get().createSection("spawn");
        LocationUtil.save(configurationSection, player.getLocation());
        this.data.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Server spawn is ingesteld."));
    }

    public Location getSpawn() {
        return LocationUtil.load(this.data.get().getConfigurationSection("spawn"));
    }

    public boolean teleport(Player player, boolean bl) {
        Location location = this.getSpawn();
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("De server spawn is nog niet ingesteld."));
            return false;
        }
        if (bl) {
            this.backManager.remember(player);
        }
        player.teleport(location);
        MessageUtil.send((CommandSender)player, MessageUtil.success("Je bent naar spawn geteleporteerd."));
        return true;
    }

    public boolean toggleSpawnJoin(Player player) {
        boolean bl = !this.playerData.isSpawnJoinEnabled(player.getUniqueId());
        this.playerData.setSpawnJoinEnabled(player.getUniqueId(), bl);
        MessageUtil.send((CommandSender)player, bl ? MessageUtil.success("Spawn bij join staat aan.") : MessageUtil.normal("Spawn bij join staat uit."));
        return bl;
    }

    public boolean isSpawnJoinEnabled(Player player) {
        return this.playerData.isSpawnJoinEnabled(player.getUniqueId());
    }
}

