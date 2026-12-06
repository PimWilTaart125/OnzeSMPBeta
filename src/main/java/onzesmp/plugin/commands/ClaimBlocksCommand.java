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
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class ClaimBlocksCommand
implements CommandExecutor,
TabCompleter {
    private final ClaimManager claims;

    public ClaimBlocksCommand(ClaimManager claimManager) {
        this.claims = claimManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        long l;
        if (stringArray.length == 0) {
            if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /claimblocks <speler> vanuit console."));
                return true;
            }
            Player player = (Player)commandSender;
            this.show(commandSender, player.getUniqueId(), player.getName());
            return true;
        }
        if (stringArray.length == 1 && !this.isAdminWord(stringArray[0])) {
            if (!commandSender.hasPermission("onzesmp.claim.admin") && !commandSender.hasPermission("onzesmp.admin")) {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                return true;
            }
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)stringArray[0]);
            this.show(commandSender, offlinePlayer.getUniqueId(), offlinePlayer.getName() == null ? stringArray[0] : offlinePlayer.getName());
            return true;
        }
        if (!commandSender.hasPermission("onzesmp.claim.admin") && !commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length != 3 || !stringArray[0].equalsIgnoreCase("give") && !stringArray[0].equalsIgnoreCase("take") && !stringArray[0].equalsIgnoreCase("set")) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /claimblocks <give|take|set> <speler> <aantal>."));
            return true;
        }
        try {
            l = Long.parseLong(stringArray[2]);
        }
        catch (NumberFormatException numberFormatException) {
            MessageUtil.send(commandSender, MessageUtil.error("Aantal moet een heel getal zijn."));
            return true;
        }
        if (l < 0L) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik een positief aantal."));
            return true;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)stringArray[1]);
        UUID uUID = offlinePlayer.getUniqueId();
        String string2 = stringArray[0].toLowerCase(Locale.ROOT);
        if (string2.equals("give")) {
            this.claims.addBonusBlocks(uUID, l);
        } else if (string2.equals("take")) {
            this.claims.addBonusBlocks(uUID, -l);
        } else {
            this.claims.setAvailableBlocks(uUID, l);
        }
        String string3 = offlinePlayer.getName() == null ? stringArray[1] : offlinePlayer.getName();
        MessageUtil.send(commandSender, MessageUtil.success("Claim Blocks van " + string3 + " aangepast. Beschikbaar: " + this.claims.getAvailableBlocks(uUID) + "."));
        Player player = offlinePlayer.getPlayer();
        if (player != null && player.isOnline()) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Je hebt nu " + this.claims.getAvailableBlocks(uUID) + " Claim Blocks beschikbaar."));
        }
        return true;
    }

    private void show(CommandSender commandSender, UUID uUID, String string) {
        long l = this.claims.getAvailableBlocks(uUID);
        long l2 = this.claims.getUsedBlocks(uUID);
        long l3 = this.claims.getTotalEarnedBlocks(uUID);
        long l4 = this.claims.getPlaytimeEarned(uUID);
        long l5 = this.claims.getMessageEarned(uUID);
        long l6 = this.claims.getBonusBlocks(uUID);
        long l7 = this.claims.getBlocksUntilNextPlayReward(uUID);
        long l8 = this.claims.getMessagesUntilNextReward(uUID);
        long l9 = (l7 + 59L) / 60L;
        MessageUtil.send(commandSender, MessageUtil.normal("Claim Blocks van " + string + ": " + l + " beschikbaar | " + l2 + " gebruikt | " + l3 + " totaal verdiend."));
        MessageUtil.send(commandSender, MessageUtil.normal("Start: " + this.claims.getBaseBlocks() + " | Playtime: +" + l4 + " | Chat: +" + l5 + " | Bonus: " + (l6 >= 0L ? "+" : "") + l6 + "."));
        MessageUtil.send(commandSender, MessageUtil.normal("Volgende +100: over ongeveer " + l9 + " min spelen of nog " + l8 + " chatberichten."));
    }

    private boolean isAdminWord(String string) {
        return string.equalsIgnoreCase("give") || string.equalsIgnoreCase("take") || string.equalsIgnoreCase("set");
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1 && (commandSender.hasPermission("onzesmp.claim.admin") || commandSender.hasPermission("onzesmp.admin"))) {
            return this.starts(List.of("give", "take", "set"), stringArray[0]);
        }
        return List.of();
    }

    private List<String> starts(List<String> list, String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }
}

