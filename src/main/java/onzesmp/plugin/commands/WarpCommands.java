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
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.WarpManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class WarpCommands
implements CommandExecutor,
TabCompleter {
    private final WarpManager warps;
    private final JailManager jail;

    public WarpCommands(WarpManager warpManager, JailManager jailManager) {
        this.warps = warpManager;
        this.jail = jailManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen dit gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        switch (string2 = command.getName().toLowerCase()) {
            case "setwarp": {
                if (!player.hasPermission("onzesmp.warp.admin")) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Geen toestemming."));
                    break;
                }
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /setwarp <naam>."));
                    break;
                }
                this.warps.setWarp(player, stringArray[0]);
                break;
            }
            case "delwarp": {
                if (!player.hasPermission("onzesmp.warp.admin")) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Geen toestemming."));
                    break;
                }
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /delwarp <naam>."));
                    break;
                }
                this.warps.deleteWarp(player, stringArray[0]);
                break;
            }
            case "warp": {
                if (this.jail.isJailed(player.getUniqueId())) {
                    MessageUtil.send((CommandSender)player, MessageUtil.jailError("Warps zijn geblokkeerd tijdens jail."));
                    break;
                }
                if (stringArray.length != 1) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /warp <naam>."));
                    break;
                }
                this.warps.teleport(player, stringArray[0]);
                break;
            }
            case "warps": {
                List<String> list = this.warps.getWarps();
                MessageUtil.send((CommandSender)player, list.isEmpty() ? MessageUtil.normal("Er zijn nog geen warps.") : MessageUtil.normal("Warps: " + String.join((CharSequence)", ", list)));
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1 && (command.getName().equalsIgnoreCase("warp") || command.getName().equalsIgnoreCase("delwarp"))) {
            String string3 = stringArray[0].toLowerCase();
            return this.warps.getWarps().stream().filter(string2 -> string2.startsWith(string3)).toList();
        }
        return List.of();
    }
}

