/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import onzesmp.plugin.extra.PlaceholderCore;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SmpCommands
implements CommandExecutor,
TabCompleter {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f";
    private final JavaPlugin plugin;

    public SmpCommands(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        switch (string2 = command.getName().toLowerCase(Locale.ROOT)) {
            case "stats": {
                this.stats(commandSender, stringArray);
                break;
            }
            case "ping": {
                this.ping(commandSender, stringArray);
                break;
            }
            case "seen": {
                this.seen(commandSender, stringArray);
                break;
            }
            case "coords": {
                this.coords(commandSender);
                break;
            }
            case "serverinfo": {
                this.serverInfo(commandSender);
                break;
            }
            case "rules": {
                this.rules(commandSender);
                break;
            }
            default: {
                Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fOnbekend SMP-command.");
            }
        }
        return true;
    }

    private void stats(CommandSender commandSender, String[] stringArray) {
        OfflinePlayer offlinePlayer;
        if (stringArray.length > 0) {
            offlinePlayer = Bukkit.getOfflinePlayer((String)stringArray[0]);
        } else if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            offlinePlayer = player;
        } else {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7b/stats <speler>\u00a7f.");
            return;
        }
        if (!offlinePlayer.hasPlayedBefore() && !offlinePlayer.isOnline()) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDie speler is niet gevonden.");
            return;
        }
        String string = offlinePlayer.getName() == null ? "Onbekend" : offlinePlayer.getName();
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
        Theme196.send(commandSender, "\u00a7b\u00a7lONZESMP STATS \u00a78\u2022 \u00a7f" + string);
        Theme196.send(commandSender, "\u00a77Rank: \u00a7f" + this.ph(offlinePlayer, "rank"));
        Theme196.send(commandSender, "\u00a77Geld: \u00a7a\u20ac" + this.ph(offlinePlayer, "money") + " \u00a78\u2022 \u00a77Gems: \u00a7d\u2666 " + this.ph(offlinePlayer, "gems"));
        Theme196.send(commandSender, "\u00a77Playtime: \u00a7b" + this.ph(offlinePlayer, "playtime"));
        Theme196.send(commandSender, "\u00a77Kills: \u00a76" + this.ph(offlinePlayer, "kills") + " \u00a78\u2022 \u00a77Deaths: \u00a7c" + this.ph(offlinePlayer, "deaths") + " \u00a78\u2022 \u00a77K/D: \u00a7e" + this.ph(offlinePlayer, "kd"));
        Theme196.send(commandSender, "\u00a77Claims: \u00a7f" + this.ph(offlinePlayer, "claims") + " \u00a78\u2022 \u00a77Vrije claimblocks: \u00a7f" + this.ph(offlinePlayer, "claimblocks"));
        if (offlinePlayer.isOnline()) {
            Theme196.send(commandSender, "\u00a77Ping: \u00a7f" + this.ph(offlinePlayer, "ping") + "ms");
        }
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
    }

    private void ping(CommandSender commandSender, String[] stringArray) {
        Player player;
        if (stringArray.length > 0) {
            player = Bukkit.getPlayerExact((String)stringArray[0]);
        } else if (commandSender instanceof Player) {
            Player player2;
            player = player2 = (Player)commandSender;
        } else {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7b/ping <speler>\u00a7f.");
            return;
        }
        if (player == null) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDie speler is niet online.");
            return;
        }
        int n = player.getPing();
        String string = n < 70 ? "\u00a7aGoed" : (n < 150 ? "\u00a7ePrima" : "\u00a7cHoog");
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7b" + player.getName() + "\u00a7f heeft \u00a7e" + n + "ms \u00a78(\u00a7f" + string + "\u00a78)\u00a7f.");
    }

    private void seen(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length == 0) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7b/seen <speler>\u00a7f.");
            return;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)stringArray[0]);
        if (!offlinePlayer.hasPlayedBefore() && !offlinePlayer.isOnline()) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDie speler is niet gevonden.");
            return;
        }
        String string = offlinePlayer.getName() == null ? stringArray[0] : offlinePlayer.getName();
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7b" + string + "\u00a7f: " + (offlinePlayer.isOnline() ? "\u00a7aNU ONLINE" : "\u00a77offline"));
        Theme196.send(commandSender, "\u00a77Eerste join: \u00a7f" + this.ph(offlinePlayer, "first_join"));
        Theme196.send(commandSender, "\u00a77Laatst gezien: \u00a7f" + this.ph(offlinePlayer, "last_seen"));
    }

    private void coords(CommandSender commandSender) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fAlleen spelers hebben coordinates.");
            return;
        }
        Player player = (Player)commandSender;
        Location location = player.getLocation();
        String string = location.getWorld() == null ? "unknown" : location.getWorld().getName();
        Theme196.send(commandSender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Je locatie: \u00a7b" + string + " \u00a78\u2022 \u00a7fX \u00a7e" + location.getBlockX() + " \u00a7fY \u00a7e" + location.getBlockY() + " \u00a7fZ \u00a7e" + location.getBlockZ());
    }

    private void serverInfo(CommandSender commandSender) {
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
        Theme196.send(commandSender, "\u00a7b\u00a7lONZESMP \u00a7f\u2022 Survival + Economy");
        Theme196.send(commandSender, "\u00a77Online: \u00a7a" + Bukkit.getOnlinePlayers().size() + "\u00a77/\u00a7f" + Bukkit.getMaxPlayers());
        Theme196.send(commandSender, "\u00a77Handige commands: \u00a7b/rtp \u00a78\u2022 \u00a7b/warps \u00a78\u2022 \u00a7b/homes \u00a78\u2022 \u00a7b/claim \u00a78\u2022 \u00a7b/stats \u00a78\u2022 \u00a7b/shop");
        Theme196.send(commandSender, "\u00a77Regels: \u00a7b/rules");
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
    }

    private void rules(CommandSender commandSender) {
        List<String> list = this.plugin.getConfig().getStringList("smp.rules");
        if (list == null || list.isEmpty()) {
            list = List.of("Geen cheats, x-ray of exploits.", "Geen griefen of stelen.", "Geen spam of ernstige beledigingen.", "Respecteer staff en andere spelers.");
        }
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
        Theme196.send(commandSender, "\u00a7b\u00a7lONZESMP REGELS");
        int n = 1;
        for (String string : list) {
            Theme196.send(commandSender, "\u00a78" + n++ + ". \u00a7f" + this.color(string));
        }
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
    }

    private String ph(OfflinePlayer offlinePlayer, String string) {
        String string2 = PlaceholderCore.resolve(this.plugin, offlinePlayer, string);
        return string2 == null ? "-" : string2;
    }

    private String color(String string) {
        return string == null ? "" : string.replace('&', '\u00a7');
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string3 = command.getName().toLowerCase(Locale.ROOT);
        if ((string3.equals("stats") || string3.equals("ping") || string3.equals("seen")) && stringArray.length == 1) {
            String string4 = stringArray[0].toLowerCase(Locale.ROOT);
            ArrayList<String> arrayList = new ArrayList<String>();
            Bukkit.getOnlinePlayers().stream().map(CommandSender::getName).filter(string2 -> string2.toLowerCase(Locale.ROOT).startsWith(string4)).sorted(Comparator.naturalOrder()).forEach(arrayList::add);
            return arrayList;
        }
        return List.of();
    }
}

