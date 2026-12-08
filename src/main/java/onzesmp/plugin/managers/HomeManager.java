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
import onzesmp.plugin.extra.ClaimArenaUpgrade170;
import onzesmp.plugin.extra.LuckPermsPrefix156;
import onzesmp.plugin.hooks.LuckPermsHook;
import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class HomeManager {
    private final JavaPlugin plugin;
    private final DataFile homes;
    private final LuckPermsHook luckPerms;
    private final BackManager backManager;

    public HomeManager(JavaPlugin javaPlugin, LuckPermsHook luckPermsHook, BackManager backManager) {
        this.plugin = javaPlugin;
        this.homes = new DataFile(javaPlugin, "homes.yml");
        this.luckPerms = luckPermsHook;
        this.backManager = backManager;
    }

    private String base(Player player) {
        return player.getUniqueId().toString();
    }

    private String key(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    public List<String> getHomes(Player player) {
        ConfigurationSection configurationSection = this.homes.get().getConfigurationSection(this.base(player));
        if (configurationSection == null) {
            return Collections.emptyList();
        }
        ArrayList<String> arrayList = new ArrayList<String>(configurationSection.getKeys(false));
        Collections.sort(arrayList);
        return arrayList;
    }

    public int getLimit(Player player) {
        String string = this.luckPerms.getPrimaryGroup(player);
        String string2 = "home-limits." + string;
        int n = this.plugin.getConfig().contains(string2) ? this.plugin.getConfig().getInt(string2) : this.plugin.getConfig().getInt("home-limits.default", 1);
        int n2 = LuckPermsPrefix156.homeLimit(player, string);
        if (n == -1) {
            return -1;
        }
        if (n2 > 0) {
            n = Math.max(n, n2);
        }
        return n + onzesmp.feature.vouchers.VoucherSystem.homeBonus(player.getUniqueId());
    }

    public boolean setHome(Player player, String string) {
        String string2 = this.key(string);
        if (!string2.matches("[a-z0-9_-]{1,24}")) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik 1-24 letters, cijfers, _ of - voor een home naam."));
            return false;
        }
        boolean bl = this.homes.get().isConfigurationSection(this.base(player) + "." + string2);
        int n = this.getLimit(player);
        if (!bl && n != -1 && ClaimArenaUpgrade170.manualHomeCount(this.getHomes(player)) >= n) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt je maximum van " + n + " homes bereikt."));
            return false;
        }
        ConfigurationSection configurationSection = this.homes.get().createSection(this.base(player) + "." + string2);
        LocationUtil.save(configurationSection, player.getLocation());
        this.homes.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Home '" + string2 + "' is opgeslagen."));
        return true;
    }

    public boolean teleportHome(Player player, String string) {
        ConfigurationSection configurationSection = this.homes.get().getConfigurationSection(this.base(player) + "." + this.key(string));
        Location location = LocationUtil.load(configurationSection);
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Die home bestaat niet of de wereld is niet geladen."));
            return false;
        }
        this.backManager.remember(player);
        player.teleport(location);
        MessageUtil.send((CommandSender)player, MessageUtil.success("Geteleporteerd naar home '" + this.key(string) + "'."));
        return true;
    }

    public boolean deleteHome(Player player, String string) {
        String string2 = this.base(player) + "." + this.key(string);
        if (!this.homes.get().contains(string2)) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Die home bestaat niet."));
            return false;
        }
        this.homes.get().set(string2, null);
        this.homes.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Home '" + this.key(string) + "' is verwijderd."));
        return true;
    }
}

