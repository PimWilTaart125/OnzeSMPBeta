/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.commands;

import java.util.List;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.TpaManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class TpaCommands
implements CommandExecutor,
TabCompleter {
    private final TpaManager tpa;
    private final JailManager jail;

    public TpaCommands(TpaManager tpaManager, JailManager jailManager) {
        this.tpa = tpaManager;
        this.jail = jailManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen dit gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        String string2 = command.getName().toLowerCase();
        if (this.jail.isJailed(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Teleportcommands zijn geblokkeerd tijdens jail."));
            return true;
        }
        switch (string2) {
            case "tpa": {
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /tpa <speler>."));
                    return true;
                }
                Player player2 = Bukkit.getPlayerExact((String)stringArray[0]);
                if (player2 == null) {
                    player2 = Bukkit.getPlayer((String)stringArray[0]);
                }
                if (player2 == null) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Die speler is niet online."));
                    return true;
                }
                this.tpa.request(player, player2);
                break;
            }
            case "tpaccept": {
                this.tpa.accept(player);
                break;
            }
            case "tpdeny": {
                this.tpa.deny(player);
                break;
            }
            case "tptoggle": {
                this.tpa.toggle(player);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (command.getName().equalsIgnoreCase("tpa") && stringArray.length == 1) {
            String string3 = stringArray[0].toLowerCase();
            return Bukkit.getOnlinePlayers().stream().map(OfflinePlayer::getName).filter(string2 -> string2.toLowerCase().startsWith(string3)).sorted().toList();
        }
        return List.of();
    }
}

