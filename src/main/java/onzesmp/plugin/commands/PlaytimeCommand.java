/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.commands;

import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class PlaytimeCommand
implements CommandExecutor {
    private final PlayerDataManager data;

    public PlaytimeCommand(PlayerDataManager playerDataManager) {
        this.data = playerDataManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        Player player;
        if (stringArray.length == 0) {
            if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /playtime <speler>."));
                return true;
            }
            Player player2 = (Player)commandSender;
            player = player2;
        } else {
            if (!commandSender.hasPermission("onzesmp.playtime.others")) {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming om playtime van anderen te bekijken."));
                return true;
            }
            player = Bukkit.getPlayer((String)stringArray[0]);
            if (player == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Die speler is niet online."));
                return true;
            }
        }
        long l = this.data.getPlaytimeSeconds(player.getUniqueId());
        MessageUtil.send(commandSender, MessageUtil.normal("Playtime van \u00a7f" + player.getName() + "\u00a77: \u00a7b" + PlayerDataManager.formatDuration(l) + "\u00a77."));
        return true;
    }
}

