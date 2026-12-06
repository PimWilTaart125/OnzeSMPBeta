/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class BackManager {
    private final Map<UUID, Location> previous = new HashMap<UUID, Location>();

    public void remember(Player player) {
        this.previous.put(player.getUniqueId(), player.getLocation().clone());
    }

    public void remember(Player player, Location location) {
        if (location != null) {
            this.previous.put(player.getUniqueId(), location.clone());
        }
    }

    public boolean back(Player player) {
        Location location = this.previous.remove(player.getUniqueId());
        if (location == null || location.getWorld() == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Er is geen vorige locatie beschikbaar."));
            return false;
        }
        player.teleport(location);
        MessageUtil.send((CommandSender)player, MessageUtil.success("Je bent terug geteleporteerd."));
        return true;
    }
}

