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
import java.util.Set;
import onzesmp.plugin.commands.JailDeleteSupport;
import onzesmp.plugin.managers.JailAddonManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class JailCommandsV2
implements CommandExecutor,
TabCompleter {
    private static final Set<String> BUTTON_NAMES = Set.of("gold", "lapis", "diamond", "emerald", "netherite", "ancientdebris", "redstone", "iron");
    private final JailManager jail;
    private final JailAddonManager addon;

    public JailCommandsV2(JailManager jailManager, JailAddonManager jailAddonManager) {
        this.jail = jailManager;
        this.addon = jailAddonManager;
    }

    private boolean admin(CommandSender commandSender) {
        return commandSender.isOp() || commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.jail");
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        Player player;
        if (JailDeleteSupport.handle(this.jail, this.addon, commandSender, command.getName(), stringArray)) {
            return true;
        }
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("jailtime")) {
            Player player2;
            if (stringArray.length == 0) {
                if (!(commandSender instanceof Player)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /jailtime <speler>."));
                    return true;
                }
                Player player3 = (Player)commandSender;
                player2 = player3;
            } else {
                if (!this.admin(commandSender)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Je kunt alleen je eigen jailtijd bekijken."));
                    return true;
                }
                Player player4 = Bukkit.getPlayer((String)stringArray[0]);
                player2 = player4 != null ? player4 : (Player)this.jail.findStoredPlayer(stringArray[0]);
            }
            if (player2 == null || !this.jail.isJailed(player2.getUniqueId()) && !this.addon.isAwaitingSorry(player2.getUniqueId()) && !this.addon.isFinalChallenge(player2.getUniqueId())) {
                MessageUtil.send(commandSender, MessageUtil.jail("Deze speler zit niet in jail."));
            } else if (this.addon.isAwaitingSorry(player2.getUniqueId())) {
                MessageUtil.send(commandSender, MessageUtil.jail("Resterende jailtijd: \u00a7e0s\u00a7f. De laatste knop is goed. Typ nu \u00a7b/sorry\u00a7f."));
            } else if (this.addon.isFinalChallenge(player2.getUniqueId())) {
                MessageUtil.send(commandSender, MessageUtil.jail("Resterende jailtijd: \u00a7e0s\u00a7f. Er moet nog \u00e9\u00e9n laatste knopopdracht worden voltooid, daarna \u00a7b/sorry\u00a7f."));
            } else {
                MessageUtil.send(commandSender, MessageUtil.jail("Resterende jailtijd: \u00a7e" + JailManager.formatDuration(this.addon.displayRemaining(player2.getUniqueId())) + "\u00a7f."));
            }
            return true;
        }
        if (string2.equals("unjail")) {
            Player player5;
            if (!this.admin(commandSender)) {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                return true;
            }
            if (stringArray.length != 1) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /unjail <speler>."));
                return true;
            }
            Player player6 = Bukkit.getPlayer((String)stringArray[0]);
            player5 = player6 != null ? player6 : (Player)this.jail.findStoredPlayer(stringArray[0]);
            if (player5 == null || !this.addon.releaseAndReturn(player5.getUniqueId())) {
                MessageUtil.send(commandSender, MessageUtil.jailError("Die speler zit niet in jail."));
            } else {
                MessageUtil.send(commandSender, MessageUtil.jailSuccess((player5.getName() == null ? stringArray[0] : player5.getName()) + " is uit jail gehaald en teruggezet."));
            }
            return true;
        }
        if (!string2.equals("jail")) {
            return true;
        }
        if (stringArray.length == 0) {
            MessageUtil.send(commandSender, MessageUtil.jail("Jail setup: /jail setup | hoek 1/2 | vloer | knoppen | <type> | klaar | setspawn | delete"));
            MessageUtil.send(commandSender, MessageUtil.normal("Een speler jailen? Gebruik /jailplayer <speler> <tijd> <reden>."));
            return true;
        }
        String string3 = stringArray[0].toLowerCase(Locale.ROOT);
        if (!this.isSetupKeyword(string3)) {
            if (!this.admin(commandSender)) {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            } else {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /jailplayer <speler> <tijd> <reden> om een speler te jailen."));
            }
            return true;
        }
        if (!(commandSender instanceof Player) || !this.jail.canAdmin(player = (Player)commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming voor jail setup."));
            return true;
        }
        switch (string3) {
            case "setup": {
                this.jail.beginSetup(player);
                break;
            }
            case "hoek": {
                if (stringArray.length != 2) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /jail hoek 1 of /jail hoek 2."));
                    return true;
                }
                try {
                    int n = Integer.parseInt(stringArray[1]);
                    if (n != 1 && n != 2) {
                        throw new NumberFormatException();
                    }
                    this.jail.confirmCorner(player, n);
                }
                catch (NumberFormatException numberFormatException) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /jail hoek 1 of /jail hoek 2."));
                }
                break;
            }
            case "knoppen": {
                this.jail.enterButtonMode(player);
                break;
            }
            case "vloer": {
                this.jail.buildFloor(player);
                break;
            }
            case "klaar": {
                this.jail.finishSetup(player);
                break;
            }
            case "setspawn": {
                this.jail.setJailSpawnAtPlayer(player);
                break;
            }
            default: {
                JailManager.ButtonType buttonType = this.safeButtonType(string3);
                if (buttonType != null) {
                    this.jail.setButtonFromSelection(player, buttonType);
                    break;
                }
                MessageUtil.send((CommandSender)player, MessageUtil.error("Onbekend jail setup-onderdeel."));
            }
        }
        return true;
    }

    private boolean isSetupKeyword(String string) {
        return string.equals("setup") || string.equals("hoek") || string.equals("knoppen") || string.equals("vloer") || string.equals("klaar") || string.equals("setspawn") || BUTTON_NAMES.contains(string);
    }

    private JailManager.ButtonType safeButtonType(String string) {
        if (!BUTTON_NAMES.contains(string.toLowerCase(Locale.ROOT))) {
            return null;
        }
        try {
            return JailManager.parseButtonType(string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return null;
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (command.getName().equalsIgnoreCase("jail")) {
            if (stringArray.length == 1) {
                return this.match(stringArray[0], List.of("setup", "hoek", "knoppen", "vloer", "gold", "lapis", "diamond", "emerald", "netherite", "ancientdebris", "redstone", "iron", "klaar", "setspawn"));
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("hoek")) {
                return this.match(stringArray[1], List.of("1", "2"));
            }
        }
        return List.of();
    }

    private List<String> match(String string, List<String> list) {
        String string2 = string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }
}

