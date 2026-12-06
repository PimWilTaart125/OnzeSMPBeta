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

import onzesmp.plugin.managers.WelcomeManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class WelcomeCommand
implements CommandExecutor {
    private final WelcomeManager m;

    public WelcomeCommand(WelcomeManager welcomeManager) {
        this.m = welcomeManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            this.m.welcomeLatest(player);
        } else {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers."));
        }
        return true;
    }
}

