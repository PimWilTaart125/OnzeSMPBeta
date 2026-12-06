/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.commands;

import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.SitManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SitCommand
implements CommandExecutor {
    private final SitManager sit;
    private final JailManager jail;

    public SitCommand(SitManager sitManager, JailManager jailManager) {
        this.sit = sitManager;
        this.jail = jailManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen zitten."));
            return true;
        }
        Player player = (Player)commandSender;
        if (this.jail.isJailed(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je kunt /sit niet gebruiken in jail."));
            return true;
        }
        this.sit.toggle(player);
        return true;
    }
}

