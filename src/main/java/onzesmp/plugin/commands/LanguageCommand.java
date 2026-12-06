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
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class LanguageCommand
implements CommandExecutor,
TabCompleter {
    private final LanguageManager languages;

    public LanguageCommand(LanguageManager languageManager) {
        this.languages = languageManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "Dit command kan alleen door een speler worden gebruikt.");
            return true;
        }
        Player player = (Player)commandSender;
        if (stringArray.length == 0) {
            this.languages.prompt(player);
            return true;
        }
        if (!this.languages.select(player, stringArray[0])) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Ongeldige taal. Kies: nl, en, de of es."));
            this.languages.prompt(player);
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        return stringArray.length == 1 ? List.of("nl", "en", "de", "es") : List.of();
    }
}

