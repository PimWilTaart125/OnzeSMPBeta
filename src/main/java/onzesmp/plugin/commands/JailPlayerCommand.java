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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import onzesmp.plugin.managers.JailAddonManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class JailPlayerCommand
implements CommandExecutor,
TabCompleter {
    private final JailManager jail;
    private final JailAddonManager addon;

    public JailPlayerCommand(JailManager jailManager, JailAddonManager jailAddonManager) {
        this.jail = jailManager;
        this.addon = jailAddonManager;
    }

    private boolean admin(CommandSender commandSender) {
        return commandSender.isOp() || commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.jail");
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!this.admin(commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length < 3) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /jailplayer <speler> <tijd> <reden>. Voorbeeld: /jailplayer Steve 10m Griefing"));
            return true;
        }
        Player player = Bukkit.getPlayer((String)stringArray[0]);
        if (player == null) {
            MessageUtil.send(commandSender, MessageUtil.error("Die speler is niet online."));
            return true;
        }
        if (this.jail.isJailed(player.getUniqueId())) {
            MessageUtil.send(commandSender, MessageUtil.jailError(player.getName() + " zit al in jail."));
            return true;
        }
        long l = JailManager.parseDuration(stringArray[1]);
        if (l <= 0L) {
            MessageUtil.send(commandSender, MessageUtil.error("Ongeldige tijd. Gebruik bijvoorbeeld 30s, 5m, 2h of 1d."));
            return true;
        }
        String string2 = String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 2, stringArray.length));
        String string3 = commandSender.getName();
        this.addon.rememberReturnLocation(player);
        this.addon.recordReason(player.getUniqueId(), string2);
        if (!this.jail.jail(player, l, string2, string3)) {
            MessageUtil.send(commandSender, MessageUtil.jailError("Jail setup is nog niet compleet."));
            return true;
        }
        MessageUtil.send(commandSender, MessageUtil.jailSuccess(player.getName() + " is jailed voor " + JailManager.formatDuration(l) + ". Reden: " + string2));
        MessageUtil.broadcast("\u00a7bOnzeSMP Jail \u00a78\u00bb \u00a7f" + player.getName() + " is in jail gezet voor \u00a7e" + string2 + " \u00a7fdoor \u00a7c" + string3 + " \u00a7fvoor \u00a7e" + JailManager.formatDuration(l) + "\u00a7f.");
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!this.admin(commandSender)) {
            return List.of();
        }
        if (stringArray.length == 1) {
            String string2 = stringArray[0].toLowerCase(Locale.ROOT);
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.getName().toLowerCase(Locale.ROOT).startsWith(string2)) continue;
                arrayList.add(player.getName());
            }
            return arrayList;
        }
        if (stringArray.length == 2) {
            return List.of("30s", "5m", "10m", "30m", "1h", "2h", "1d");
        }
        return List.of();
    }
}

