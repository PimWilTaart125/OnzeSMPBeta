/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package onzesmp.plugin.managers;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.hooks.LuckPermsHook;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class ProtManager {
    private final OnzeSMP plugin;
    private final LuckPermsHook luckPerms;
    private final DataFile data;
    private final Map<UUID, String> setupName = new HashMap<UUID, String>();
    private final Map<UUID, Location> lastBroken = new HashMap<UUID, Location>();
    private final Map<UUID, Location> pos1 = new HashMap<UUID, Location>();

    public ProtManager(OnzeSMP onzeSMP, LuckPermsHook luckPermsHook) {
        this.plugin = onzeSMP;
        this.luckPerms = luckPermsHook;
        this.data = new DataFile(onzeSMP, "protections.yml");
    }

    public boolean canAdmin(Player player) {
        return player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.prot.admin") || this.luckPerms != null && this.luckPerms.isInAnyGroup(player, this.plugin.getConfig().getStringList("admin-access.luckperms-groups"));
    }

    public void begin(Player player, String string) {
        String string2 = ProtManager.cleanName(string);
        if (string2 == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik een naam met letters, cijfers, _ of -."));
            return;
        }
        this.setupName.put(player.getUniqueId(), string2);
        this.lastBroken.remove(player.getUniqueId());
        this.pos1.remove(player.getUniqueId());
        player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.IRON_PICKAXE)});
        MessageUtil.send((CommandSender)player, MessageUtil.success("Protectie '" + string2 + "' setup gestart. Break een block en doe /prot hoek 1."));
    }

    public boolean isSelecting(Player player) {
        return this.setupName.containsKey(player.getUniqueId()) && player.getInventory().getItemInMainHand().getType() == Material.IRON_PICKAXE;
    }

    public void capture(Player player, Location location) {
        if (this.isSelecting(player)) {
            this.lastBroken.put(player.getUniqueId(), location.getBlock().getLocation());
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Block geselecteerd. Gebruik nu /prot hoek 1 of /prot hoek 2."));
        }
    }

    public void confirm(Player player, int n) {
        UUID uUID = player.getUniqueId();
        Location location = this.lastBroken.get(uUID);
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Break eerst een block met de selector."));
            return;
        }
        if (n == 1) {
            this.pos1.put(uUID, location);
            MessageUtil.send((CommandSender)player, MessageUtil.success("Hoek 1 opgeslagen. Ga naar de tegenovergestelde hoek, break een block en doe /prot hoek 2."));
            return;
        }
        Location location2 = this.pos1.get(uUID);
        if (location2 == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Stel eerst hoek 1 in."));
            return;
        }
        if (!location2.getWorld().equals((Object)location.getWorld())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Beide hoeken moeten in dezelfde wereld staan."));
            return;
        }
        String string = this.setupName.get(uUID);
        if (string == null) {
            return;
        }
        this.data.get().set("protections." + string, null);
        LocationUtil.save(this.data.get().createSection("protections." + string + ".pos1"), location2);
        LocationUtil.save(this.data.get().createSection("protections." + string + ".pos2"), location);
        this.data.save();
        this.setupName.remove(uUID);
        this.lastBroken.remove(uUID);
        this.pos1.remove(uUID);
        MessageUtil.send((CommandSender)player, MessageUtil.success("Protectie '" + string + "' gemaakt. Deze beschermt van bedrock tot build limit."));
    }

    public boolean delete(String string) {
        String string2 = ProtManager.cleanName(string);
        if (string2 == null || !this.data.get().contains("protections." + string2)) {
            return false;
        }
        this.data.get().set("protections." + string2, null);
        this.data.save();
        return true;
    }

    public Set<String> names() {
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("protections");
        return configurationSection == null ? Set.of() : new TreeSet(configurationSection.getKeys(false));
    }

    public String at(Location location) {
        for (String string : this.names()) {
            if (!this.contains(string, location)) continue;
            return string;
        }
        return null;
    }

    public boolean contains(String string, Location location) {
        Location location2 = LocationUtil.load(this.data.get().getConfigurationSection("protections." + string + ".pos1"));
        Location location3 = LocationUtil.load(this.data.get().getConfigurationSection("protections." + string + ".pos2"));
        if (location2 == null || location3 == null || location == null || location.getWorld() == null || !location.getWorld().equals((Object)location2.getWorld())) {
            return false;
        }
        return location.getX() >= Math.min(location2.getX(), location3.getX()) && location.getX() < Math.max(location2.getX(), location3.getX()) + 1.0 && location.getZ() >= Math.min(location2.getZ(), location3.getZ()) && location.getZ() < Math.max(location2.getZ(), location3.getZ()) + 1.0;
    }

    public boolean overlapsChunk(World world, int n, int n2) {
        int n3 = n << 4;
        int n4 = n3 + 15;
        int n5 = n2 << 4;
        int n6 = n5 + 15;
        for (String string : this.names()) {
            Location location = LocationUtil.load(this.data.get().getConfigurationSection("protections." + string + ".pos1"));
            Location location2 = LocationUtil.load(this.data.get().getConfigurationSection("protections." + string + ".pos2"));
            if (location == null || location2 == null || !location.getWorld().equals((Object)world)) continue;
            int n7 = Math.min(location.getBlockX(), location2.getBlockX());
            int n8 = Math.max(location.getBlockX(), location2.getBlockX());
            int n9 = Math.min(location.getBlockZ(), location2.getBlockZ());
            int n10 = Math.max(location.getBlockZ(), location2.getBlockZ());
            if (n4 < n7 || n3 > n8 || n6 < n9 || n5 > n10) continue;
            return true;
        }
        return false;
    }

    private static String cleanName(String string) {
        if (string == null) {
            return null;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        return string2.matches("[a-z0-9_-]{1,32}") ? string2 : null;
    }
}

