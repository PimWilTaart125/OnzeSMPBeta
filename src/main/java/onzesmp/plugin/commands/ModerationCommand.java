/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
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
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.ModerationManager;
import onzesmp.plugin.update.Permissions197;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class ModerationCommand
implements CommandExecutor,
TabCompleter {
    private final ModerationManager moderation;

    public ModerationCommand(ModerationManager moderationManager) {
        this.moderation = moderationManager;
    }

    private boolean ok(CommandSender commandSender) {
        return commandSender.isOp() || Permissions197.check(commandSender, "onzesmp.admin") || Permissions197.check(commandSender, "onzesmp.moderation");
    }

    public boolean onCommandOriginal197(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!this.ok(commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Je hebt geen toestemming voor moderatiecommands."));
            return true;
        }
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("kick")) {
            if (stringArray.length < 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/kick <speler> [reden]"));
                return true;
            }
            Player player = Bukkit.getPlayer((String)stringArray[0]);
            if (player == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Die speler is niet online."));
                return true;
            }
            String string3 = stringArray.length > 1 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 1, stringArray.length)) : "Geen reden opgegeven";
            String string4 = commandSender.getName();
            MessageUtil.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + player.getName() + " \u00a7fis gekickt door \u00a7c" + string4 + "\u00a7f. \u00a77Reden: \u00a7e" + string3);
            player.kickPlayer(this.moderation.kickMessage(player.getUniqueId(), string3, string4));
            return true;
        }
        if (string2.equals("permban") || string2.equals("ban")) {
            if (stringArray.length < 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/permban <speler> [reden]"));
                return true;
            }
            OfflinePlayer offlinePlayer = this.moderation.resolve(stringArray[0]);
            String string5 = stringArray.length > 1 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 1, stringArray.length)) : "Geen reden opgegeven";
            this.moderation.ban(offlinePlayer, 0L, string5, commandSender.getName());
            MessageUtil.send(commandSender, MessageUtil.success("\u00a7e" + stringArray[0] + " \u00a7fis permanent geband. Reden: \u00a7e" + string5));
            return true;
        }
        if (string2.equals("tempban")) {
            if (stringArray.length < 2) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/tempban <speler> <tijd> [reden]"));
                return true;
            }
            long l = JailManager.parseDuration(stringArray[1]);
            if (l <= 0L) {
                MessageUtil.send(commandSender, MessageUtil.error("Ongeldige tijd. Gebruik bijvoorbeeld \u00a7e30m\u00a7f, \u00a7e2h\u00a7f of \u00a7e7d\u00a7f."));
                return true;
            }
            OfflinePlayer offlinePlayer = this.moderation.resolve(stringArray[0]);
            String string6 = stringArray.length > 2 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 2, stringArray.length)) : "Geen reden opgegeven";
            this.moderation.ban(offlinePlayer, l, string6, commandSender.getName());
            MessageUtil.send(commandSender, MessageUtil.success("\u00a7e" + stringArray[0] + " \u00a7fis tijdelijk geband voor \u00a7e" + JailManager.formatDuration(l) + "\u00a7f. Reden: \u00a7e" + string6));
            return true;
        }
        if (string2.equals("unban")) {
            if (stringArray.length != 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/unban <speler>"));
                return true;
            }
            this.moderation.unban(this.moderation.resolve(stringArray[0]));
            MessageUtil.send(commandSender, MessageUtil.success("\u00a7e" + stringArray[0] + " \u00a7fis ge-unbanned."));
            return true;
        }
        if (string2.equals("warn")) {
            if (stringArray.length < 2) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/warn <speler> <reden>"));
                return true;
            }
            OfflinePlayer offlinePlayer = this.moderation.resolve(stringArray[0]);
            String string7 = String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 1, stringArray.length));
            this.moderation.warn(offlinePlayer, string7, commandSender.getName());
            if (offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null) {
                MessageUtil.send((CommandSender)offlinePlayer.getPlayer(), MessageUtil.error("Je hebt een waarschuwing gekregen van \u00a7c" + commandSender.getName() + "\u00a7f. Reden: \u00a7e" + string7));
            }
            MessageUtil.send(commandSender, MessageUtil.success("\u00a7e" + stringArray[0] + " \u00a7fheeft een waarschuwing gekregen."));
            return true;
        }
        if (string2.equals("warnings")) {
            if (stringArray.length != 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/warnings <speler>"));
                return true;
            }
            List<String> list = this.moderation.warnings(this.moderation.resolve(stringArray[0]));
            MessageUtil.send(commandSender, MessageUtil.normal("\u00a7b\u00a7lWarnings van \u00a7f" + stringArray[0] + " \u00a78(\u00a7e" + list.size() + "\u00a78)"));
            int n = 1;
            for (String string8 : list) {
                String[] stringArray2 = string8.split("\\|", 3);
                MessageUtil.send(commandSender, MessageUtil.normal("\u00a78#" + n++ + " \u00a7fDoor \u00a7c" + (stringArray2.length > 1 ? stringArray2[1] : "?") + " \u00a78\u00bb \u00a7e" + (stringArray2.length > 2 ? stringArray2[2] : string8)));
            }
            return true;
        }
        if (string2.equals("mute")) {
            long l;
            if (stringArray.length < 2) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/mute <speler> <tijd|perm> [reden]"));
                return true;
            }
            long l2 = l = stringArray[1].equalsIgnoreCase("perm") ? 0L : JailManager.parseDuration(stringArray[1]);
            if (l < 0L) {
                MessageUtil.send(commandSender, MessageUtil.error("Ongeldige tijd."));
                return true;
            }
            OfflinePlayer offlinePlayer = this.moderation.resolve(stringArray[0]);
            String string9 = stringArray.length > 2 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 2, stringArray.length)) : "Geen reden opgegeven";
            this.moderation.mute(offlinePlayer, l, string9, commandSender.getName());
            MessageUtil.send(commandSender, MessageUtil.success("\u00a7e" + stringArray[0] + " \u00a7fis gemute" + (String)(l == 0L ? " \u00a7cpermanent" : " voor \u00a7e" + JailManager.formatDuration(l)) + "\u00a7f."));
            if (offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null) {
                MessageUtil.send((CommandSender)offlinePlayer.getPlayer(), MessageUtil.error("Je bent gemute door \u00a7c" + commandSender.getName() + "\u00a7f. Reden: \u00a7e" + string9));
            }
            return true;
        }
        if (string2.equals("unmute")) {
            if (stringArray.length != 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik: \u00a7e/unmute <speler>"));
                return true;
            }
            this.moderation.unmute(this.moderation.resolve(stringArray[0]));
            MessageUtil.send(commandSender, MessageUtil.success("\u00a7e" + stringArray[0] + " \u00a7fis ge-unmute."));
            return true;
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1) {
            String string2 = stringArray[0].toLowerCase(Locale.ROOT);
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.getName().toLowerCase(Locale.ROOT).startsWith(string2)) continue;
                arrayList.add(player.getName());
            }
            return arrayList;
        }
        return List.of();
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        return Permissions197.execute(this, commandSender, command, string, stringArray);
    }
}

