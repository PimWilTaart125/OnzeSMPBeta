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
import java.util.Iterator;
import java.util.Locale;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.AntiCheatManager;
import onzesmp.plugin.managers.ChatMinigameManager;
import onzesmp.plugin.managers.EconomyManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.PerformanceManager;
import onzesmp.plugin.managers.SpawnProtectManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class MainCommand
implements CommandExecutor,
TabCompleter {
    private final OnzeSMP plugin;
    private final SpawnProtectManager spawnProtect;
    private final JailManager jail;
    private final AntiCheatManager antiCheat;
    private final PerformanceManager performance;
    private final EconomyManager economy;
    private final ChatMinigameManager chatGames;

    public MainCommand(OnzeSMP onzeSMP, SpawnProtectManager spawnProtectManager, JailManager jailManager, AntiCheatManager antiCheatManager, PerformanceManager performanceManager, EconomyManager economyManager, ChatMinigameManager chatMinigameManager) {
        this.plugin = onzeSMP;
        this.spawnProtect = spawnProtectManager;
        this.jail = jailManager;
        this.antiCheat = antiCheatManager;
        this.performance = performanceManager;
        this.economy = economyManager;
        this.chatGames = chatMinigameManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("help")) {
            this.sendHelp(commandSender);
            return true;
        }
        switch (stringArray[0].toLowerCase(Locale.ROOT)) {
            case "reload": {
                if (!commandSender.hasPermission("onzesmp.admin")) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return true;
                }
                this.plugin.reloadConfig();
                this.jail.reloadTasks();
                this.antiCheat.reload();
                this.performance.reload();
                this.economy.reload();
                this.chatGames.reload();
                MessageUtil.send(commandSender, MessageUtil.success("Configuratie, jail timers, economy, chat events en performance instellingen herladen."));
                break;
            }
            case "spawnprot": {
                this.handleSpawnProt(commandSender, stringArray);
                break;
            }
            case "jail": {
                this.handleJail(commandSender, stringArray);
                break;
            }
            case "unjail": {
                this.handleUnjail(commandSender, stringArray);
                break;
            }
            case "jailtime": {
                this.handleJailTime(commandSender, stringArray);
                break;
            }
            case "jailknop": {
                this.handleJailButton(commandSender, stringArray);
                break;
            }
            case "\u0000": {
                this.handleAntiCheat(commandSender, stringArray);
                break;
            }
            case "performance": 
            case "perf": {
                this.handlePerformance(commandSender, stringArray);
                break;
            }
            default: {
                MessageUtil.send(commandSender, MessageUtil.error("Onbekend subcommand. Gebruik /onzesmp help."));
            }
        }
        return true;
    }

    private void handleSpawnProt(CommandSender commandSender, String[] stringArray) {
        Object object;
        if (commandSender instanceof Player && !this.spawnProtect.canAdmin((Player)(object = (Player)commandSender))) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (!(commandSender instanceof Player) && !commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (stringArray.length < 2) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp spawnprot <setup|list|flag>."));
            return;
        }
        if (stringArray[1].equalsIgnoreCase("setup")) {
            if (commandSender instanceof Player) {
                object = (Player)commandSender;
                this.spawnProtect.giveTool((Player)object);
            } else {
                MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen de selector gebruiken."));
            }
        } else if (stringArray[1].equalsIgnoreCase("list")) {
            MessageUtil.send(commandSender, MessageUtil.normal(this.spawnProtect.describe()));
            Iterator iterator = this.spawnProtect.flags().iterator();
            while (iterator.hasNext()) {
                String string = (String)iterator.next();
                MessageUtil.send(commandSender, MessageUtil.normal(string + ": " + (this.spawnProtect.allowed(string) ? "\u00a7atoegestaan" : "\u00a7cgeblokkeerd")));
            }
        } else if (stringArray[1].equalsIgnoreCase("flag")) {
            boolean bl;
            if (stringArray.length < 4) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp spawnprot flag <flag> <allow|deny|toggle>."));
                return;
            }
            object = stringArray[2].toLowerCase(Locale.ROOT);
            if (!this.spawnProtect.flags().contains(object)) {
                MessageUtil.send(commandSender, MessageUtil.error("Onbekende SpawnProtect flag."));
                return;
            }
            String string = stringArray[3].toLowerCase(Locale.ROOT);
            if (string.equals("allow") || string.equals("on") || string.equals("true")) {
                bl = true;
            } else if (string.equals("deny") || string.equals("off") || string.equals("false")) {
                bl = false;
            } else if (string.equals("toggle")) {
                bl = !this.spawnProtect.allowed((String)object);
            } else {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik allow, deny of toggle."));
                return;
            }
            this.spawnProtect.setAllowed((String)object, bl);
            MessageUtil.send(commandSender, MessageUtil.success("SpawnProtect flag " + (String)object + " staat nu op " + (bl ? "TOEGESTAAN" : "GEBLOKKEERD") + "."));
        } else {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp spawnprot <setup|list|flag>."));
        }
    }

    private void handleJail(CommandSender commandSender, String[] stringArray) {
        String string;
        String string2;
        Player player;
        if (stringArray.length >= 2 && stringArray[1].equalsIgnoreCase("setup")) {
            Player player2;
            if (commandSender instanceof Player && this.jail.canAdmin(player2 = (Player)commandSender)) {
                this.jail.giveSetupTool(player2);
            } else if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen de selector gebruiken."));
            } else {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            }
            return;
        }
        if (commandSender instanceof Player && !this.jail.canAdmin(player = (Player)commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (!(commandSender instanceof Player) && !commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (stringArray.length < 3) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp jail <speler> <tijd> [reden]."));
            return;
        }
        player = Bukkit.getPlayerExact((String)stringArray[1]);
        if (player == null) {
            player = Bukkit.getPlayer((String)stringArray[1]);
        }
        if (player == null) {
            MessageUtil.send(commandSender, MessageUtil.error("Die speler is niet online."));
            return;
        }
        long l = JailManager.parseDuration(stringArray[2]);
        if (l <= 0L) {
            MessageUtil.send(commandSender, MessageUtil.error("Ongeldige tijd. Gebruik bijvoorbeeld 30s, 5m, 2h of 1d."));
            return;
        }
        String string3 = string2 = stringArray.length >= 4 ? String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 3, stringArray.length)) : "Geen reden opgegeven";
        if (commandSender instanceof Player) {
            Player player3 = (Player)commandSender;
            string = player3.getName();
        } else {
            string = "Console";
        }
        if (!this.jail.jail(player, l, string2, string)) {
            MessageUtil.send(commandSender, MessageUtil.jailError("Jail setup is nog niet compleet."));
            return;
        }
        MessageUtil.send(commandSender, MessageUtil.jailSuccess(player.getName() + " is jailed voor " + JailManager.formatDuration(l) + ". Reden: " + string2));
    }

    private void handleUnjail(CommandSender commandSender, String[] stringArray) {
        Player player;
        if (commandSender instanceof Player && !this.jail.canAdmin(player = (Player)commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (!(commandSender instanceof Player) && !commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (stringArray.length != 2) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp unjail <speler>."));
            return;
        }
        player = (Player)this.resolveJailedPlayer(stringArray[1]);
        if (player == null || !this.jail.unjail(player.getUniqueId())) {
            MessageUtil.send(commandSender, MessageUtil.jailError("Die speler is niet jailed."));
        } else {
            MessageUtil.send(commandSender, MessageUtil.jailSuccess((player.getName() == null ? stringArray[1] : player.getName()) + " is geunjaild."));
        }
    }

    private void handleJailTime(CommandSender commandSender, String[] stringArray) {
        Player player;
        if (stringArray.length == 1) {
            if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp jailtime <speler>."));
                return;
            }
            Player player2 = (Player)commandSender;
            player = player2;
        } else {
            Player player3;
            if (commandSender instanceof Player && !this.jail.canAdmin(player3 = (Player)commandSender)) {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                return;
            }
            if (!(commandSender instanceof Player) && !commandSender.hasPermission("onzesmp.admin")) {
                MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                return;
            }
            player = (Player)this.resolveJailedPlayer(stringArray[1]);
        }
        if (player == null || !this.jail.isJailed(player.getUniqueId())) {
            MessageUtil.send(commandSender, MessageUtil.jail("Deze speler zit niet in jail."));
            return;
        }
        MessageUtil.send(commandSender, MessageUtil.jail("Resterende jailtijd: " + JailManager.formatDuration(this.jail.remainingSeconds(player.getUniqueId())) + "."));
    }

    private OfflinePlayer resolveJailedPlayer(String string) {
        Player player = Bukkit.getPlayerExact((String)string);
        if (player != null) {
            return player;
        }
        return this.jail.findStoredPlayer(string);
    }

    private void handleJailButton(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen dit instellen."));
            return;
        }
        Player player = (Player)commandSender;
        if (!this.jail.canAdmin(player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (stringArray.length != 2) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp jailknop <gold|lapis|diamond|emerald|netherite|ancientdebris|redstone|iron>."));
            return;
        }
        try {
            this.jail.setButton(player, JailManager.parseButtonType(stringArray[1]));
        }
        catch (IllegalArgumentException illegalArgumentException) {
            MessageUtil.send(commandSender, MessageUtil.error("Ongeldig knoptype."));
        }
    }

    private void handleAntiCheat(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.anticheat.admin") || commandSender.hasPermission("onzesmp.anticheat.alerts"))) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (stringArray.length < 2) {
            MessageUtil.send(commandSender, MessageUtil.normal("AntiCheat: " + (this.antiCheat.enabled() ? "ingeschakeld" : "uitgeschakeld") + ". Gebruik status, alerts of reset."));
            return;
        }
        switch (stringArray[1].toLowerCase(Locale.ROOT)) {
            case "alerts": {
                if (!(commandSender instanceof Player)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen alerts togglen."));
                    return;
                }
                Player player = (Player)commandSender;
                boolean bl = this.antiCheat.toggleAlerts(player);
                MessageUtil.send(commandSender, bl ? MessageUtil.success("AntiCheat alerts ingeschakeld.") : MessageUtil.normal("AntiCheat alerts uitgeschakeld."));
                break;
            }
            case "status": {
                Player player;
                if (!commandSender.hasPermission("onzesmp.admin") && !commandSender.hasPermission("onzesmp.anticheat.admin")) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return;
                }
                if (stringArray.length >= 3) {
                    player = Bukkit.getPlayer((String)stringArray[2]);
                } else if (commandSender instanceof Player) {
                    Player player2;
                    player = player2 = (Player)commandSender;
                } else {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp anticheat status <speler>."));
                    return;
                }
                if (player == null) {
                    MessageUtil.send(commandSender, MessageUtil.error("Speler niet online."));
                    return;
                }
                MessageUtil.send(commandSender, MessageUtil.normal("AntiCheat status van " + player.getName() + ": " + this.antiCheat.formatSummary(player.getUniqueId())));
                break;
            }
            case "reset": {
                if (!commandSender.hasPermission("onzesmp.admin") && !commandSender.hasPermission("onzesmp.anticheat.admin")) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return;
                }
                if (stringArray.length < 3) {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp anticheat reset <speler>."));
                    return;
                }
                Player player = Bukkit.getPlayer((String)stringArray[2]);
                if (player == null) {
                    MessageUtil.send(commandSender, MessageUtil.error("Speler niet online."));
                    return;
                }
                this.antiCheat.reset(player.getUniqueId());
                MessageUtil.send(commandSender, MessageUtil.success("AntiCheat violations van " + player.getName() + " gereset."));
                break;
            }
            default: {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp anticheat <status|alerts|reset>."));
            }
        }
    }

    private void handlePerformance(CommandSender commandSender, String[] stringArray) {
        if (!commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return;
        }
        if (stringArray.length < 2 || stringArray[1].equalsIgnoreCase("status")) {
            MessageUtil.send(commandSender, MessageUtil.normal("Performance: " + (this.performance.enabled() ? "ingeschakeld" : "uitgeschakeld") + " | " + this.performance.status()));
            return;
        }
        if (stringArray[1].equalsIgnoreCase("reload")) {
            this.plugin.reloadConfig();
            this.performance.reload();
            MessageUtil.send(commandSender, MessageUtil.success("Performance instellingen herladen."));
            return;
        }
        MessageUtil.send(commandSender, MessageUtil.error("Gebruik /onzesmp performance <status|reload>."));
    }

    private void sendHelp(CommandSender commandSender) {
        MessageUtil.send(commandSender, MessageUtil.normal("OnzeSMP commands: /tpa, /home, /spawn, /back, /warp, /global, /near, /sit, /playtime, /event, /money, /pay, /gems"));
        if (commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.jail") || commandSender.hasPermission("onzesmp.spawnprot.admin")) {
            MessageUtil.send(commandSender, MessageUtil.normal("Admin: /staffchat, /ann, /jail, /unjail, /setspawnprot, /spawnprot, /event start/stop, /countdown, /chatgame, /money give|take|set, /gems give|take|set, /onzesmp reload"));
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1) {
            return this.match(stringArray[0], List.of("help", "reload", "spawnprot", "jail", "unjail", "jailtime", "jailknop", "help", "performance"));
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("spawnprot")) {
            return this.match(stringArray[1], List.of("setup", "list", "flag"));
        }
        if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("spawnprot") && stringArray[1].equalsIgnoreCase("flag")) {
            return this.match(stringArray[2], this.spawnProtect.flags());
        }
        if (stringArray.length == 4 && stringArray[0].equalsIgnoreCase("spawnprot") && stringArray[1].equalsIgnoreCase("flag")) {
            return this.match(stringArray[3], List.of("allow", "deny", "toggle"));
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("jail")) {
            ArrayList<String> arrayList = new ArrayList<String>();
            arrayList.add("setup");
            Bukkit.getOnlinePlayers().forEach(player -> arrayList.add(player.getName()));
            return this.match(stringArray[1], arrayList);
        }
        if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("jail") && !stringArray[1].equalsIgnoreCase("setup")) {
            return this.match(stringArray[2], List.of("30s", "5m", "10m", "2h", "1d"));
        }
        if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("unjail") || stringArray[0].equalsIgnoreCase("jailtime"))) {
            return this.match(stringArray[1], Bukkit.getOnlinePlayers().stream().map(OfflinePlayer::getName).toList());
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("jailknop")) {
            return this.match(stringArray[1], Arrays.asList("gold", "lapis", "diamond", "emerald", "netherite", "ancientdebris", "redstone", "iron"));
        }
        if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("help") || stringArray[0].equalsIgnoreCase("help"))) {
            return this.match(stringArray[1], List.of("status", "alerts", "reset"));
        }
        if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("performance") || stringArray[0].equalsIgnoreCase("perf"))) {
            return this.match(stringArray[1], List.of("status", "reload"));
        }
        if (stringArray.length == 3 && (stringArray[0].equalsIgnoreCase("help") || stringArray[0].equalsIgnoreCase("help")) && (stringArray[1].equalsIgnoreCase("status") || stringArray[1].equalsIgnoreCase("reset"))) {
            return this.match(stringArray[2], Bukkit.getOnlinePlayers().stream().map(OfflinePlayer::getName).toList());
        }
        return List.of();
    }

    private List<String> match(String string, List<String> list) {
        String string3 = string.toLowerCase(Locale.ROOT);
        return list.stream().filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith(string3)).sorted().toList();
    }
}

