/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 */
package onzesmp.plugin.commands;

import java.util.List;
import java.util.Locale;
import onzesmp.plugin.managers.ChatMinigameManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class ChatGameCommand
implements CommandExecutor,
TabCompleter {
    private final ChatMinigameManager games;

    public ChatGameCommand(ChatMinigameManager chatMinigameManager) {
        this.games = chatMinigameManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!commandSender.hasPermission("onzesmp.chatgame.admin") && !commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("status")) {
            MessageUtil.send(commandSender, MessageUtil.normal("Chat Event status: " + this.games.status() + "."));
            return true;
        }
        switch (stringArray[0].toLowerCase(Locale.ROOT)) {
            case "start": {
                MessageUtil.send(commandSender, this.games.startNow() ? MessageUtil.success("Chat Event direct gestart.") : MessageUtil.error("Er draait al een Chat Event of het systeem staat uit."));
                break;
            }
            case "stop": {
                MessageUtil.send(commandSender, this.games.stopCurrent() ? MessageUtil.success("Chat Event/planning gestopt.") : MessageUtil.normal("Er was niets actief."));
                break;
            }
            default: {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /chatgame <start|stop|status>."));
            }
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length != 1) {
            return List.of();
        }
        String string3 = stringArray[0].toLowerCase(Locale.ROOT);
        return List.of("start", "stop", "status").stream().filter(string2 -> string2.startsWith(string3)).toList();
    }
}

