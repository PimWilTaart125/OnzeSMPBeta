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
import onzesmp.plugin.managers.ChatSafetyManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class ChatSafetyCommand
implements CommandExecutor,
TabCompleter {
    private final ChatSafetyManager safety;

    public ChatSafetyCommand(ChatSafetyManager chatSafetyManager) {
        this.safety = chatSafetyManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!commandSender.hasPermission("onzesmp.chatsafe.admin") && !commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("status")) {
            MessageUtil.send(commandSender, MessageUtil.normal("Chat Safe: " + this.safety.status()));
            return true;
        }
        MessageUtil.send(commandSender, MessageUtil.error("Gebruik /chatsafe status. Config aanpassen kan in config.yml + /onzesmp reload."));
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1 && "status".startsWith(stringArray[0].toLowerCase(Locale.ROOT))) {
            return List.of("status");
        }
        return List.of();
    }
}

