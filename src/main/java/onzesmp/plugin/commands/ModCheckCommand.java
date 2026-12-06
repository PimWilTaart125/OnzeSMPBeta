/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import onzesmp.plugin.managers.ModCheckerManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class ModCheckCommand
implements CommandExecutor,
TabCompleter {
    private final ModCheckerManager checker;

    public ModCheckCommand(ModCheckerManager modCheckerManager) {
        this.checker = modCheckerManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender.hasPermission("onzesmp.mods.admin") || commandSender.hasPermission("onzesmp.modchecker.admin") || commandSender.hasPermission("onzesmp.admin"))) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length != 1) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /mods <speler>."));
            return true;
        }
        Player player = Bukkit.getPlayer((String)stringArray[0]);
        if (player == null || !player.isOnline()) {
            MessageUtil.send(commandSender, MessageUtil.error("Speler is niet online."));
            return true;
        }
        ModCheckerManager.ScanResult scanResult = this.checker.scan(player, false);
        MessageUtil.send(commandSender, MessageUtil.normal("Mods \u00bb " + player.getName()));
        MessageUtil.send(commandSender, MessageUtil.normal("Client brand: " + scanResult.brand));
        MessageUtil.send(commandSender, MessageUtil.normal("Server-zichtbare hints: " + (scanResult.reportedMods.isEmpty() ? "geen" : String.join((CharSequence)", ", scanResult.reportedMods))));
        MessageUtil.send(commandSender, MessageUtil.normal("Plugin channels (" + scanResult.channels.size() + "): " + (scanResult.channels.isEmpty() ? "geen" : String.join((CharSequence)", ", scanResult.channels))));
        MessageUtil.send(commandSender, MessageUtil.normal("Banned-mod matches in zichtbare info: " + (scanResult.matchedMods.isEmpty() ? "geen" : String.join((CharSequence)", ", scanResult.matchedMods))));
        MessageUtil.send(commandSender, MessageUtil.normal("Let op: Paper kan zonder client-mod niet de volledige lokale mods-map van een speler uitlezen."));
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length != 1) {
            return List.of();
        }
        String string2 = stringArray[0].toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getName().toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(player.getName());
        }
        return arrayList;
    }
}

