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

import java.util.ArrayList;
import java.util.List;
import onzesmp.plugin.managers.ProtManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class ProtCommand
implements CommandExecutor,
TabCompleter {
    private final ProtManager prot;

    public ProtCommand(ProtManager protManager) {
        this.prot = protManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen /prot setup gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        if (!this.prot.canAdmin(player)) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length == 0) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Gebruik /prot create <naam>, /prot hoek <1|2>, /prot delete <naam> of /prot list."));
            return true;
        }
        if (stringArray[0].equalsIgnoreCase("create") && stringArray.length == 2) {
            this.prot.begin(player, stringArray[1]);
            return true;
        }
        if (stringArray[0].equalsIgnoreCase("hoek") && stringArray.length == 2) {
            try {
                int n = Integer.parseInt(stringArray[1]);
                if (n != 1 && n != 2) {
                    throw new Exception();
                }
                this.prot.confirm(player, n);
            }
            catch (Exception exception) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /prot hoek 1 of /prot hoek 2."));
            }
            return true;
        }
        if (stringArray[0].equalsIgnoreCase("delete") && stringArray.length == 2) {
            MessageUtil.send((CommandSender)player, this.prot.delete(stringArray[1]) ? MessageUtil.success("Protectie verwijderd.") : MessageUtil.error("Protectie niet gevonden."));
            return true;
        }
        if (stringArray[0].equalsIgnoreCase("list")) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Protecties: " + (this.prot.names().isEmpty() ? "geen" : String.join((CharSequence)", ", this.prot.names()))));
            return true;
        }
        MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /prot create <naam>, /prot hoek <1|2>, /prot delete <naam> of /prot list."));
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1) {
            return List.of("create", "hoek", "delete", "list");
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("hoek")) {
            return List.of("1", "2");
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("delete")) {
            return new ArrayList<String>(this.prot.names());
        }
        return List.of();
    }
}

