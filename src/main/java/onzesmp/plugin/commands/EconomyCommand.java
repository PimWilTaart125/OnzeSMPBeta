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
import onzesmp.plugin.managers.EconomyManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class EconomyCommand
implements CommandExecutor,
TabCompleter {
    private final EconomyManager economy;

    public EconomyCommand(EconomyManager economyManager) {
        this.economy = economyManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        return switch (command.getName().toLowerCase(Locale.ROOT)) {
            case "money" -> this.handleMoney(commandSender, stringArray);
            case "pay" -> this.handlePay(commandSender, stringArray);
            case "gems" -> this.handleGems(commandSender, stringArray);
            default -> false;
        };
    }

    private boolean handleMoney(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length == 0) {
            if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Console: gebruik /money give|take|set <speler> <bedrag>."));
                return true;
            }
            Player player = (Player)commandSender;
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Saldo: \u00a7a" + this.economy.formatMoney(this.economy.getMoney((OfflinePlayer)player))));
            return true;
        }
        if (stringArray.length == 1 && this.isAdmin(commandSender)) {
            OfflinePlayer offlinePlayer = this.economy.resolve(stringArray[0]);
            if (offlinePlayer == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Speler niet gevonden."));
                return true;
            }
            MessageUtil.send(commandSender, MessageUtil.normal((offlinePlayer.getName() == null ? stringArray[0] : offlinePlayer.getName()) + " heeft \u00a7a" + this.economy.formatMoney(this.economy.getMoney(offlinePlayer)) + "\u00a77."));
            return true;
        }
        if (stringArray.length == 3 && this.isAdmin(commandSender)) {
            double d;
            String string;
            OfflinePlayer offlinePlayer = this.economy.resolve(stringArray[1]);
            if (offlinePlayer == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Speler niet gevonden."));
                return true;
            }
            Double d2 = EconomyCommand.parseMoney(stringArray[2]);
            if (d2 == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Ongeldig bedrag."));
                return true;
            }
            switch (string = stringArray[0].toLowerCase(Locale.ROOT)) {
                case "give": 
                case "add": {
                    d = this.economy.deposit(offlinePlayer, d2);
                    break;
                }
                case "set": {
                    d = this.economy.setMoney(offlinePlayer, d2);
                    break;
                }
                case "take": 
                case "remove": {
                    if (!this.economy.withdraw(offlinePlayer, d2)) {
                        MessageUtil.send(commandSender, MessageUtil.error("Die speler heeft niet genoeg geld."));
                        return true;
                    }
                    d = this.economy.getMoney(offlinePlayer);
                    break;
                }
                default: {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /money give|take|set <speler> <bedrag>."));
                    return true;
                }
            }
            String string2 = offlinePlayer.getName() == null ? stringArray[1] : offlinePlayer.getName();
            MessageUtil.send(commandSender, MessageUtil.success(string2 + " heeft nu " + this.economy.formatMoney(d) + "."));
            this.notifyOnline(offlinePlayer, "Je saldo is aangepast. Nieuw saldo: \u00a7a" + this.economy.formatMoney(d));
            return true;
        }
        MessageUtil.send(commandSender, this.isAdmin(commandSender) ? MessageUtil.error("Gebruik /money, /money <speler> of /money give|take|set <speler> <bedrag>.") : MessageUtil.error("Gebruik /money."));
        return true;
    }

    private boolean handlePay(CommandSender commandSender, String[] stringArray) {
        String string;
        String string2;
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen /pay gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        boolean bl = false;
        int n = 0;
        if (stringArray.length == 3) {
            string2 = stringArray[0].toLowerCase(Locale.ROOT);
            if (string2.equals("gems") || string2.equals("gem")) {
                bl = true;
            } else if (string2.equals("cash") || string2.equals("money") || string2.equals("geld")) {
                bl = false;
            } else {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /pay <speler> <bedrag>, /pay gems <speler> <aantal> of /pay cash <speler> <bedrag>."));
                return true;
            }
            n = 1;
        } else if (stringArray.length != 2) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /pay <speler> <bedrag>, /pay gems <speler> <aantal> of /pay cash <speler> <bedrag>."));
            return true;
        }
        string2 = stringArray[n];
        String string3 = stringArray[n + 1];
        OfflinePlayer offlinePlayer = this.economy.resolve(string2);
        if (offlinePlayer == null || offlinePlayer.getUniqueId().equals(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Ongeldige speler."));
            return true;
        }
        String string4 = string = offlinePlayer.getName() == null ? string2 : offlinePlayer.getName();
        if (bl) {
            Long l = EconomyCommand.parseGems(string3);
            if (l == null || l <= 0L) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Ongeldig aantal Gems."));
                return true;
            }
            if (!this.economy.transferGems((OfflinePlayer)player, offlinePlayer, l)) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt niet genoeg Gems."));
                return true;
            }
            MessageUtil.send((CommandSender)player, MessageUtil.success("Je hebt \u00a7d" + this.economy.formatGems(l) + " \u00a7abetaald aan " + string + "."));
            this.notifyOnline(offlinePlayer, player.getName() + " heeft je \u00a7d" + this.economy.formatGems(l) + "\u00a77 betaald.");
            return true;
        }
        Double d = EconomyCommand.parseMoney(string3);
        if (d == null || d <= 0.0) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Ongeldig bedrag."));
            return true;
        }
        if (!this.economy.transfer((OfflinePlayer)player, offlinePlayer, d)) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt niet genoeg geld."));
            return true;
        }
        MessageUtil.send((CommandSender)player, MessageUtil.success("Je hebt " + this.economy.formatMoney(d) + " betaald aan " + string + "."));
        this.notifyOnline(offlinePlayer, player.getName() + " heeft je \u00a7a" + this.economy.formatMoney(d) + "\u00a77 betaald.");
        return true;
    }

    private boolean handleGems(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length == 0) {
            if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Console: gebruik /gems give|take|set <speler> <aantal>."));
                return true;
            }
            Player player = (Player)commandSender;
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Gems: \u00a7d" + this.economy.formatGems(this.economy.getGems((OfflinePlayer)player))));
            return true;
        }
        if (stringArray.length == 1 && this.isAdmin(commandSender)) {
            OfflinePlayer offlinePlayer = this.economy.resolve(stringArray[0]);
            if (offlinePlayer == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Speler niet gevonden."));
                return true;
            }
            MessageUtil.send(commandSender, MessageUtil.normal((offlinePlayer.getName() == null ? stringArray[0] : offlinePlayer.getName()) + " heeft \u00a7d" + this.economy.formatGems(this.economy.getGems(offlinePlayer)) + "\u00a77."));
            return true;
        }
        if (stringArray.length == 3 && this.isAdmin(commandSender)) {
            long l;
            String string;
            OfflinePlayer offlinePlayer = this.economy.resolve(stringArray[1]);
            if (offlinePlayer == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Speler niet gevonden."));
                return true;
            }
            Long l2 = EconomyCommand.parseGems(stringArray[2]);
            if (l2 == null) {
                MessageUtil.send(commandSender, MessageUtil.error("Ongeldig aantal Gems."));
                return true;
            }
            switch (string = stringArray[0].toLowerCase(Locale.ROOT)) {
                case "give": 
                case "add": {
                    l = this.economy.addGems(offlinePlayer, l2);
                    break;
                }
                case "set": {
                    l = this.economy.setGems(offlinePlayer, l2);
                    break;
                }
                case "take": 
                case "remove": {
                    if (!this.economy.takeGems(offlinePlayer, l2)) {
                        MessageUtil.send(commandSender, MessageUtil.error("Die speler heeft niet genoeg Gems."));
                        return true;
                    }
                    l = this.economy.getGems(offlinePlayer);
                    break;
                }
                default: {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /gems give|take|set <speler> <aantal>."));
                    return true;
                }
            }
            String string2 = offlinePlayer.getName() == null ? stringArray[1] : offlinePlayer.getName();
            MessageUtil.send(commandSender, MessageUtil.success(string2 + " heeft nu " + this.economy.formatGems(l) + "."));
            this.notifyOnline(offlinePlayer, "Je Gems zijn aangepast. Nieuw saldo: \u00a7d" + this.economy.formatGems(l));
            return true;
        }
        MessageUtil.send(commandSender, this.isAdmin(commandSender) ? MessageUtil.error("Gebruik /gems, /gems <speler> of /gems give|take|set <speler> <aantal>.") : MessageUtil.error("Gebruik /gems."));
        return true;
    }

    private boolean isAdmin(CommandSender commandSender) {
        return !(commandSender instanceof Player) || commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.economy.admin");
    }

    private void notifyOnline(OfflinePlayer offlinePlayer, String string) {
        Player player = Bukkit.getPlayer((UUID)offlinePlayer.getUniqueId());
        if (player != null) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal(string));
        }
    }

    private static Double parseMoney(String string) {
        try {
            double d = Double.parseDouble(string.replace(',', '.'));
            if (!Double.isFinite(d) || d < 0.0 || d > 1.0E12) {
                return null;
            }
            return (double)Math.round(d * 100.0) / 100.0;
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    private static Long parseGems(String string) {
        try {
            long l = Long.parseLong(string);
            return l < 0L ? null : Long.valueOf(l);
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("pay")) {
            if (stringArray.length == 1) {
                ArrayList<String> arrayList = new ArrayList<String>(EconomyCommand.match(stringArray[0], List.of("gems", "cash")));
                arrayList.addAll(EconomyCommand.playerNames(stringArray[0]));
                return arrayList;
            }
            if (stringArray.length == 2 && EconomyCommand.isCurrency(stringArray[0])) {
                return EconomyCommand.playerNames(stringArray[1]);
            }
            if (stringArray.length == 3 && EconomyCommand.isCurrency(stringArray[0])) {
                return EconomyCommand.match(stringArray[2], List.of("1", "5", "10", "25", "50", "100"));
            }
            return List.of();
        }
        if ((string2.equals("money") || string2.equals("gems")) && this.isAdmin(commandSender)) {
            if (stringArray.length == 1) {
                return EconomyCommand.match(stringArray[0], List.of("give", "take", "set"));
            }
            if (stringArray.length == 2 && List.of("give", "take", "set", "add", "remove").contains(stringArray[0].toLowerCase(Locale.ROOT))) {
                return EconomyCommand.playerNames(stringArray[1]);
            }
        }
        return List.of();
    }

    private static List<String> playerNames(String string) {
        String string3 = string.toLowerCase(Locale.ROOT);
        return Bukkit.getOnlinePlayers().stream().map(OfflinePlayer::getName).filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith(string3)).sorted().toList();
    }

    private static boolean isCurrency(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        return string2.equals("gems") || string2.equals("gem") || string2.equals("cash") || string2.equals("money") || string2.equals("geld");
    }

    private static List<String> match(String string, List<String> list) {
        String string2 = string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }
}

