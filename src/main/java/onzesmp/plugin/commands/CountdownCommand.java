/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 */
package onzesmp.plugin.commands;

import onzesmp.plugin.managers.CountdownManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public final class CountdownCommand
implements CommandExecutor {
    private final CountdownManager countdown;

    public CountdownCommand(CountdownManager countdownManager) {
        this.countdown = countdownManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        int n;
        if (!commandSender.hasPermission("onzesmp.countdown")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("cancel")) {
            if (!this.countdown.isRunning()) {
                MessageUtil.send(commandSender, MessageUtil.error("Er loopt geen countdown."));
            } else {
                this.countdown.cancel();
                MessageUtil.send(commandSender, MessageUtil.success("Countdown gestopt."));
            }
            return true;
        }
        if (stringArray.length < 2) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /countdown <seconden> <bericht> of /countdown cancel."));
            return true;
        }
        try {
            n = Integer.parseInt(stringArray[0]);
        }
        catch (NumberFormatException numberFormatException) {
            n = -1;
        }
        if (n < 1 || n > 3600) {
            MessageUtil.send(commandSender, MessageUtil.error("Countdown moet tussen 1 en 3600 seconden zijn."));
            return true;
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 1; i < stringArray.length; ++i) {
            if (i > 1) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(stringArray[i]);
        }
        if (!this.countdown.start(n, stringBuilder.toString(), null)) {
            MessageUtil.send(commandSender, MessageUtil.error("Er loopt al een countdown."));
        } else {
            MessageUtil.send(commandSender, MessageUtil.success("Countdown gestart."));
        }
        return true;
    }
}

