/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.configuration.ConfigurationSection
 */
package onzesmp.plugin.utils;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public final class LocationUtil {
    private LocationUtil() {
    }

    public static void save(ConfigurationSection configurationSection, Location location) {
        configurationSection.set("world", (Object)location.getWorld().getName());
        configurationSection.set("x", (Object)location.getX());
        configurationSection.set("y", (Object)location.getY());
        configurationSection.set("z", (Object)location.getZ());
        configurationSection.set("yaw", (Object)Float.valueOf(location.getYaw()));
        configurationSection.set("pitch", (Object)Float.valueOf(location.getPitch()));
    }

    public static Location load(ConfigurationSection configurationSection) {
        if (configurationSection == null) {
            return null;
        }
        String string = configurationSection.getString("world");
        if (string == null) {
            return null;
        }
        World world = Bukkit.getWorld((String)string);
        if (world == null) {
            return null;
        }
        return new Location(world, configurationSection.getDouble("x"), configurationSection.getDouble("y"), configurationSection.getDouble("z"), (float)configurationSection.getDouble("yaw"), (float)configurationSection.getDouble("pitch"));
    }
}

