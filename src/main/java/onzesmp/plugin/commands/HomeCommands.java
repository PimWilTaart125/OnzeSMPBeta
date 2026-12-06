/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.commands;

import java.util.List;
import onzesmp.plugin.managers.HomeManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class HomeCommands
implements CommandExecutor,
TabCompleter {
    private final HomeManager homes;
    private final JailManager jail;

    public HomeCommands(HomeManager homeManager, JailManager jailManager) {
        this.homes = homeManager;
        this.jail = jailManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen dit gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        String string2 = command.getName().toLowerCase();
        if ((string2.equals("home") || string2.equals("sethome")) && this.jail.isJailed(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Homes zijn geblokkeerd tijdens jail."));
            return true;
        }
        switch (string2) {
            case "sethome": {
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /sethome <naam>."));
                    break;
                }
                this.homes.setHome(player, stringArray[0]);
                break;
            }
            case "home": {
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /home <naam>."));
                    break;
                }
                this.homes.teleportHome(player, stringArray[0]);
                break;
            }
            case "delhome": {
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /delhome <naam>."));
                    break;
                }
                this.homes.deleteHome(player, stringArray[0]);
                break;
            }
            case "homes": {
                List<String> list = this.homes.getHomes(player);
                MessageUtil.send((CommandSender)player, list.isEmpty() ? MessageUtil.normal("Je hebt nog geen homes.") : MessageUtil.normal("Homes: " + String.join((CharSequence)", ", list)));
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            if ((command.getName().equalsIgnoreCase("home") || command.getName().equalsIgnoreCase("delhome")) && stringArray.length == 1) {
                String string3 = stringArray[0].toLowerCase();
                return this.homes.getHomes(player).stream().filter(string2 -> string2.startsWith(string3)).toList();
            }
        }
        return List.of();
    }
}

