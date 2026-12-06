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

import onzesmp.plugin.managers.ChatManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ChatCommands
implements CommandExecutor {
    private final ChatManager chat;

    public ChatCommands(ChatManager chatManager) {
        this.chat = chatManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen dit gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        switch (command.getName().toLowerCase()) {
            case "global": {
                this.chat.setGlobal(player);
                break;
            }
            case "near": {
                this.chat.setNear(player);
                break;
            }
            case "staffchat": {
                this.chat.toggleStaff(player);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }
}

