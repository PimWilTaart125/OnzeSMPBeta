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
import java.util.Set;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class JailCommands
implements CommandExecutor,
TabCompleter {
    private final JailManager jail;

    public JailCommands(JailManager jailManager) {
        this.jail = jailManager;
    }

    private boolean admin(CommandSender commandSender) {
        Player player;
        return !(commandSender instanceof Player) || this.jail.canAdmin(player = (Player)commandSender);
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        String string3;
        Object object;
        String string4 = command.getName().toLowerCase(Locale.ROOT);
        if (string4.equals("jailtime")) {
            Player player;
            if (stringArray.length == 0) {
                if (!(commandSender instanceof Player)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /jailtime <speler>."));
                    return true;
                }
                Player player2 = (Player)commandSender;
                player = player2;
            } else {
                if (!this.admin(commandSender)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return true;
                }
                Player player3 = Bukkit.getPlayer((String)stringArray[0]);
                player = player3 != null ? player3 : (Player)this.jail.findStoredPlayer(stringArray[0]);
            }
            if (player == null || !this.jail.isJailed(player.getUniqueId())) {
                MessageUtil.send(commandSender, MessageUtil.jail("Deze speler zit niet in jail."));
            } else {
                MessageUtil.send(commandSender, MessageUtil.jail("Resterende jailtijd: " + JailManager.formatDuration(this.jail.remainingSeconds(player.getUniqueId())) + "."));
            }
            return true;
        }
        if (!this.admin(commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming. Je hebt OP, onzesmp.admin of een toegestane LuckPerms-groep nodig."));
            return true;
        }
        if (string4.equals("unjail")) {
            Player player;
            if (stringArray.length != 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /unjail <speler>."));
                return true;
            }
            Player player4 = Bukkit.getPlayer((String)stringArray[0]);
            player = player4 != null ? player4 : (Player)this.jail.findStoredPlayer(stringArray[0]);
            if (player == null || !this.jail.unjail(player.getUniqueId())) {
                MessageUtil.send(commandSender, MessageUtil.jailError("Die speler is niet jailed."));
            } else {
                MessageUtil.send(commandSender, MessageUtil.jailSuccess((player.getName() == null ? stringArray[0] : player.getName()) + " is geunjaild."));
            }
            return true;
        }
        if (!string4.equals("jail")) {
            return true;
        }
        if (commandSender instanceof Player) {
            object = (Player)commandSender;
        } else if (stringArray.length > 0 && this.isSetupSubcommand(stringArray[0])) {
            MessageUtil.send(commandSender, MessageUtil.error("Jail setup moet in-game worden gedaan."));
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("setup")) {
            this.jail.beginSetup((Player)commandSender);
            return true;
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("hoek")) {
            try {
                this.jail.confirmCorner((Player)commandSender, Integer.parseInt(stringArray[1]));
            }
            catch (NumberFormatException numberFormatException) {
                MessageUtil.send(commandSender, MessageUtil.jailError("Gebruik /jail hoek 1 of /jail hoek 2."));
            }
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("knoppen")) {
            this.jail.enterButtonMode((Player)commandSender);
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("vloer")) {
            this.jail.buildFloor((Player)commandSender);
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("klaar")) {
            this.jail.finishSetup((Player)commandSender);
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("setspawn")) {
            this.jail.setJailSpawnAtPlayer((Player)commandSender);
            return true;
        }
        if (stringArray.length == 1) {
            try {
                object = JailManager.parseButtonType(stringArray[0]);
                this.jail.setButtonFromSelection((Player)commandSender, (JailManager.ButtonType)((Object)object));
                return true;
            }
            catch (IllegalArgumentException illegalArgumentException) {
                // empty catch block
            }
        }
        if (stringArray.length < 2) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /jail <speler> <tijd> <reden> of /jail setup."));
            return true;
        }
        object = Bukkit.getPlayerExact((String)stringArray[0]);
        if (object == null) {
            object = Bukkit.getPlayer((String)stringArray[0]);
        }
        if (object == null) {
            MessageUtil.send(commandSender, MessageUtil.error("Die speler is niet online."));
            return true;
        }
        long l = JailManager.parseDuration(stringArray[1]);
        if (l <= 0L) {
            MessageUtil.send(commandSender, MessageUtil.error("Ongeldige tijd. Voorbeeld: 30s, 5m, 2h of 1d."));
            return true;
        }
        String string5 = string3 = stringArray.length >= 3 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 2, stringArray.length)) : "Geen reden opgegeven";
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            string2 = player.getName();
        } else {
            string2 = "Console";
        }
        if (!this.jail.jail((Player)object, l, string3, string2)) {
            MessageUtil.send(commandSender, MessageUtil.jailError("Jail setup is nog niet compleet. Gebruik /jail setup, /jail vloer, /jail knoppen, /jail klaar en /jail setspawn."));
        } else {
            MessageUtil.send(commandSender, MessageUtil.jailSuccess(((Player)object).getName() + " is jailed voor " + JailManager.formatDuration(l) + ". Reden: " + string3));
        }
        return true;
    }

    private boolean isSetupSubcommand(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        return Set.of("setup", "hoek", "knoppen", "vloer", "klaar", "setspawn", "gold", "lapis", "diamond", "emerald", "netherite", "ancientdebris", "ancient_debris", "redstone", "iron").contains(string2);
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (command.getName().equalsIgnoreCase("unjail") || command.getName().equalsIgnoreCase("jailtime")) {
            if (stringArray.length == 1) {
                return this.match(stringArray[0], Bukkit.getOnlinePlayers().stream().map(OfflinePlayer::getName).toList());
            }
            return List.of();
        }
        if (stringArray.length == 1) {
            ArrayList<String> arrayList = new ArrayList<String>(List.of("setup", "hoek", "knoppen", "vloer", "klaar", "setspawn", "gold", "lapis", "diamond", "emerald", "netherite", "ancientdebris", "redstone", "iron"));
            Bukkit.getOnlinePlayers().forEach(player -> arrayList.add(player.getName()));
            return this.match(stringArray[0], arrayList);
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("hoek")) {
            return this.match(stringArray[1], List.of("1", "2"));
        }
        if (stringArray.length == 2 && Bukkit.getPlayer((String)stringArray[0]) != null) {
            return this.match(stringArray[1], List.of("30s", "5m", "10m", "30m", "1h", "1d"));
        }
        return List.of();
    }

    private List<String> match(String string, List<String> list) {
        String string3 = string.toLowerCase(Locale.ROOT);
        return list.stream().filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith(string3)).sorted().toList();
    }
}

