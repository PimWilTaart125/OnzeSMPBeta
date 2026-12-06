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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class WarpManager {
    private final DataFile data;
    private final BackManager backManager;

    public WarpManager(JavaPlugin javaPlugin, BackManager backManager) {
        this.data = new DataFile(javaPlugin, "warps.yml");
        this.backManager = backManager;
    }

    private String key(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    public void setWarp(Player player, String string) {
        String string2 = this.key(string);
        if (!string2.matches("[a-z0-9_-]{1,24}")) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Ongeldige warpnaam."));
            return;
        }
        ConfigurationSection configurationSection = this.data.get().createSection("warps." + string2);
        LocationUtil.save(configurationSection, player.getLocation());
        this.data.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Warp '" + string2 + "' is opgeslagen."));
    }

    public void deleteWarp(Player player, String string) {
        String string2 = "warps." + this.key(string);
        if (!this.data.get().contains(string2)) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Die warp bestaat niet."));
            return;
        }
        this.data.get().set(string2, null);
        this.data.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Warp is verwijderd."));
    }

    public boolean teleport(Player player, String string) {
        Location location = LocationUtil.load(this.data.get().getConfigurationSection("warps." + this.key(string)));
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Die warp bestaat niet of de wereld is niet geladen."));
            return false;
        }
        this.backManager.remember(player);
        player.teleport(location);
        MessageUtil.send((CommandSender)player, MessageUtil.success("Geteleporteerd naar warp '" + this.key(string) + "'."));
        return true;
    }

    public List<String> getWarps() {
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("warps");
        if (configurationSection == null) {
            return Collections.emptyList();
        }
        ArrayList<String> arrayList = new ArrayList<String>(configurationSection.getKeys(false));
        Collections.sort(arrayList);
        return arrayList;
    }
}

