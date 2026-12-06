/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.staff;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.update.Permissions197;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffTools
implements CommandExecutor,
TabCompleter,
Listener {
    private final JavaPlugin plugin;
    private final Set<UUID> frozen = new HashSet<UUID>();
    private final Set<UUID> vanished = new HashSet<UUID>();
    private final Set<UUID> staffMode = new HashSet<UUID>();
    private final Map<UUID, Boolean> previousAllowFlight = new HashMap<UUID, Boolean>();
    private final Map<UUID, Boolean> previousFlying = new HashMap<UUID, Boolean>();
    private final Set<UUID> previousVanish = new HashSet<UUID>();

    public StaffTools(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
    }

    private void msg(CommandSender commandSender, String string) {
        String string2 = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + string;
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            LanguageManager languageManager = LanguageManager.getActive();
            if (languageManager != null) {
                languageManager.sendPluginMessage(player, string2);
            } else {
                Theme196.send(player, string2);
            }
        } else {
            Theme196.send(commandSender, string2);
        }
    }

    private void ok(CommandSender commandSender, String string) {
        this.msg(commandSender, "\u00a7a\u2714 \u00a7f" + string);
    }

    private void err(CommandSender commandSender, String string) {
        this.msg(commandSender, "\u00a7c\u2716 \u00a7f" + string);
    }

    private boolean allowed(CommandSender commandSender, String string) {
        return Permissions197.check(commandSender, "onzesmp.admin") || Permissions197.check(commandSender, "onzesmp.staff") || Permissions197.check(commandSender, string);
    }

    private Player target(CommandSender commandSender, String[] stringArray, int n) {
        if (stringArray.length <= n) {
            this.err(commandSender, "Je moet een speler opgeven.");
            return null;
        }
        Player player = Bukkit.getPlayerExact((String)stringArray[n]);
        if (player == null) {
            this.err(commandSender, "Die speler is niet online.");
        }
        return player;
    }

    public boolean onCommandOriginal197(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (!this.allowed(commandSender, "onzesmp.staff." + string2)) {
            this.err(commandSender, "Je hebt hier geen toestemming voor.");
            return true;
        }
        switch (string2) {
            case "staff": 
            case "stafftools": {
                this.msg(commandSender, "\u00a7d\u00a7lStaff Tools \u00a78\u2022 \u00a7f/invsee, /endersee, /freeze, /unfreeze, /vanish, /staffmode, /heal, /feed, /fly, /stafftp, /tphere, /whois, /stafflist, /punish");
                return true;
            }
            case "invsee": {
                if (!(commandSender instanceof Player)) {
                    this.err(commandSender, "Alleen spelers kunnen /invsee gebruiken.");
                    return true;
                }
                Player player = (Player)commandSender;
                Player player2 = this.target(commandSender, stringArray, 0);
                if (player2 == null) {
                    return true;
                }
                player.openInventory((Inventory)player2.getInventory());
                this.ok(commandSender, "Je bekijkt nu de inventory van \u00a7e" + player2.getName() + "\u00a7f. Wijzigingen zijn live.");
                return true;
            }
            case "endersee": {
                if (!(commandSender instanceof Player)) {
                    this.err(commandSender, "Alleen spelers kunnen /endersee gebruiken.");
                    return true;
                }
                Player player = (Player)commandSender;
                Player player3 = this.target(commandSender, stringArray, 0);
                if (player3 == null) {
                    return true;
                }
                player.openInventory(player3.getEnderChest());
                this.ok(commandSender, "Je bekijkt nu de Ender Chest van \u00a7e" + player3.getName() + "\u00a7f.");
                return true;
            }
            case "freeze": {
                Player player = this.target(commandSender, stringArray, 0);
                if (player == null) {
                    return true;
                }
                this.frozen.add(player.getUniqueId());
                this.ok(commandSender, player.getName() + " is bevroren.");
                this.msg((CommandSender)player, "\u00a7cJe bent bevroren door staff. Blijf staan totdat staff klaar is.");
                return true;
            }
            case "unfreeze": {
                Player player = this.target(commandSender, stringArray, 0);
                if (player == null) {
                    return true;
                }
                this.frozen.remove(player.getUniqueId());
                this.ok(commandSender, player.getName() + " is niet meer bevroren.");
                this.msg((CommandSender)player, "\u00a7aJe bent niet meer bevroren.");
                return true;
            }
            case "vanish": {
                Player player;
                if (stringArray.length > 0) {
                    player = this.target(commandSender, stringArray, 0);
                } else if (commandSender instanceof Player) {
                    Player player4;
                    player = player4 = (Player)commandSender;
                } else {
                    this.err(commandSender, "Gebruik /vanish <speler> vanuit console.");
                    return true;
                }
                if (player == null) {
                    return true;
                }
                this.toggleVanish(player);
                this.ok(commandSender, player.getName() + (this.vanished.contains(player.getUniqueId()) ? " is nu onzichtbaar voor normale spelers." : " is weer zichtbaar."));
                if (commandSender != player) {
                    this.msg((CommandSender)player, this.vanished.contains(player.getUniqueId()) ? "\u00a7dVanish staat aan." : "\u00a7aVanish staat uit.");
                }
                return true;
            }
            case "staffmode": {
                if (!(commandSender instanceof Player)) {
                    this.err(commandSender, "Alleen spelers kunnen Staff Mode gebruiken.");
                    return true;
                }
                Player player = (Player)commandSender;
                UUID uUID = player.getUniqueId();
                if (this.staffMode.add(uUID)) {
                    this.previousAllowFlight.put(uUID, player.getAllowFlight());
                    this.previousFlying.put(uUID, player.isFlying());
                    if (this.vanished.contains(uUID)) {
                        this.previousVanish.add(uUID);
                    } else {
                        this.previousVanish.remove(uUID);
                    }
                    player.setAllowFlight(true);
                    player.setFlying(true);
                    if (!this.vanished.contains(uUID)) {
                        this.toggleVanish(player);
                    }
                    this.ok((CommandSender)player, "Staff Mode \u00a7aAAN\u00a7f: fly + vanish geactiveerd.");
                } else {
                    this.staffMode.remove(uUID);
                    if (!this.previousVanish.contains(uUID) && this.vanished.contains(uUID)) {
                        this.toggleVanish(player);
                    }
                    boolean bl = this.previousAllowFlight.getOrDefault(uUID, false);
                    boolean bl2 = this.previousFlying.getOrDefault(uUID, false);
                    player.setAllowFlight(bl);
                    if (bl) {
                        player.setFlying(bl2);
                    } else {
                        player.setFlying(false);
                    }
                    this.previousAllowFlight.remove(uUID);
                    this.previousFlying.remove(uUID);
                    this.previousVanish.remove(uUID);
                    this.ok((CommandSender)player, "Staff Mode \u00a7cUIT\u00a7f. Je vorige flight-status is hersteld.");
                }
                return true;
            }
            case "heal": {
                Player player5 = stringArray.length > 0 ? this.target(commandSender, stringArray, 0) : (commandSender instanceof Player ? (Player)commandSender : null);
                if (player5 == null) {
                    if (!(commandSender instanceof Player)) {
                        this.err(commandSender, "Gebruik /heal <speler>.");
                    }
                    return true;
                }
                player5.setHealth(20.0);
                this.ok(commandSender, player5.getName() + " is volledig geheald.");
                if (commandSender != player5) {
                    this.ok((CommandSender)player5, "Je bent geheald door staff.");
                }
                return true;
            }
            case "feed": {
                Player player7 = stringArray.length > 0 ? this.target(commandSender, stringArray, 0) : (commandSender instanceof Player ? (Player)commandSender : null);
                if (player7 == null) {
                    if (!(commandSender instanceof Player)) {
                        this.err(commandSender, "Gebruik /feed <speler>.");
                    }
                    return true;
                }
                player7.setFoodLevel(20);
                player7.setSaturation(20.0f);
                this.ok(commandSender, player7.getName() + " heeft weer volle hunger.");
                if (commandSender != player7) {
                    this.ok((CommandSender)player7, "Je hunger is gevuld door staff.");
                }
                return true;
            }
            case "fly": {
                Player player9 = stringArray.length > 0 ? this.target(commandSender, stringArray, 0) : (commandSender instanceof Player ? (Player)commandSender : null);
                if (player9 == null) {
                    if (!(commandSender instanceof Player)) {
                        this.err(commandSender, "Gebruik /fly <speler>.");
                    }
                    return true;
                }
                boolean bl = !player9.getAllowFlight();
                player9.setAllowFlight(bl);
                if (!bl) {
                    player9.setFlying(false);
                }
                this.ok(commandSender, "Fly voor " + player9.getName() + " staat " + (bl ? "\u00a7aAAN" : "\u00a7cUIT") + "\u00a7f.");
                return true;
            }
            case "stafftp": {
                if (!(commandSender instanceof Player)) {
                    this.err(commandSender, "Alleen spelers kunnen /stafftp gebruiken.");
                    return true;
                }
                Player player = (Player)commandSender;
                Player player11 = this.target(commandSender, stringArray, 0);
                if (player11 == null) {
                    return true;
                }
                player.teleport(player11.getLocation());
                this.ok((CommandSender)player, "Geteleporteerd naar " + player11.getName() + ".");
                return true;
            }
            case "tphere": {
                if (!(commandSender instanceof Player)) {
                    this.err(commandSender, "Alleen spelers kunnen /tphere gebruiken.");
                    return true;
                }
                Player player = (Player)commandSender;
                Player player12 = this.target(commandSender, stringArray, 0);
                if (player12 == null) {
                    return true;
                }
                player12.teleport(player.getLocation());
                this.ok((CommandSender)player, player12.getName() + " is naar jou geteleporteerd.");
                this.msg((CommandSender)player12, "\u00a7eJe bent door staff geteleporteerd.");
                return true;
            }
            case "whois": {
                Player player = this.target(commandSender, stringArray, 0);
                if (player == null) {
                    return true;
                }
                Location location = player.getLocation();
                String string3 = location.getWorld() == null ? "onbekend" : location.getWorld().getName();
                this.msg(commandSender, "\u00a7d\u00a7lWhois: \u00a7f" + player.getName() + " \u00a78| \u00a7fUUID: \u00a77" + String.valueOf(player.getUniqueId()) + " \u00a78| \u00a7fGamemode: \u00a7e" + String.valueOf(player.getGameMode()) + " \u00a78| \u00a7fHP: \u00a7c" + Math.round(player.getHealth()) + "/20 \u00a78| \u00a7fFood: \u00a76" + player.getFoodLevel() + "/20 \u00a78| \u00a7fLocatie: \u00a7b" + string3 + " " + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ());
                return true;
            }
            case "stafflist": {
                ArrayList<String> arrayList = new ArrayList<String>();
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!Permissions197.check(player, "onzesmp.staff") && !Permissions197.check(player, "onzesmp.admin") && !Permissions197.check(player, "onzesmp.staffchat")) continue;
                    arrayList.add(player.getName());
                }
                this.msg(commandSender, "Online staff (\u00a7e" + arrayList.size() + "\u00a7f): " + (String)(arrayList.isEmpty() ? "\u00a77niemand" : "\u00a7d" + String.join((CharSequence)"\u00a7f, \u00a7d", arrayList)));
                return true;
            }
            case "punish": {
                if (stringArray.length < 1) {
                    this.err(commandSender, "Gebruik /punish <speler>.");
                    return true;
                }
                String string4 = stringArray[0];
                this.msg(commandSender, "\u00a7c\u00a7lPunish \u00a78\u2022 \u00a7f" + string4);
                this.msg(commandSender, "\u00a7eWarn: \u00a7f/warn " + string4 + " <reden>");
                this.msg(commandSender, "\u00a76Mute: \u00a7f/mute " + string4 + " 10m <reden>");
                this.msg(commandSender, "\u00a7cKick: \u00a7f/kick " + string4 + " <reden>");
                this.msg(commandSender, "\u00a7bJail: \u00a7f/jailplayer " + string4 + " 10m <reden>");
                this.msg(commandSender, "\u00a74Tempban: \u00a7f/tempban " + string4 + " 1d <reden>");
                this.msg(commandSender, "\u00a74\u00a7lPermban: \u00a7f/permban " + string4 + " <reden>");
                return true;
            }
        }
        return true;
    }

    private void toggleVanish(Player player) {
        UUID uUID = player.getUniqueId();
        if (this.vanished.remove(uUID)) {
            for (Player player2 : Bukkit.getOnlinePlayers()) {
                player2.showPlayer((Plugin)this.plugin, player);
            }
        } else {
            this.vanished.add(uUID);
            for (Player player3 : Bukkit.getOnlinePlayers()) {
                if (player3 == player || Permissions197.check(player3, "onzesmp.staff.see") || Permissions197.check(player3, "onzesmp.admin")) continue;
                player3.hidePlayer((Plugin)this.plugin, player);
            }
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        if (!this.frozen.contains(playerMoveEvent.getPlayer().getUniqueId()) || playerMoveEvent.getTo() == null) {
            return;
        }
        Location location = playerMoveEvent.getFrom();
        Location location2 = playerMoveEvent.getTo();
        if (location.getX() != location2.getX() || location.getY() != location2.getY() || location.getZ() != location2.getZ()) {
            playerMoveEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        Player player = playerJoinEvent.getPlayer();
        for (Player player2 : Bukkit.getOnlinePlayers()) {
            if (!this.vanished.contains(player2.getUniqueId()) || player2 == player || Permissions197.check(player, "onzesmp.staff.see") || Permissions197.check(player, "onzesmp.admin")) continue;
            player.hidePlayer((Plugin)this.plugin, player2);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        UUID uUID = playerQuitEvent.getPlayer().getUniqueId();
        this.frozen.remove(uUID);
        this.vanished.remove(uUID);
        this.staffMode.remove(uUID);
        this.previousAllowFlight.remove(uUID);
        this.previousFlying.remove(uUID);
        this.previousVanish.remove(uUID);
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (stringArray.length == 1 && Set.of("invsee", "endersee", "freeze", "unfreeze", "vanish", "heal", "feed", "fly", "stafftp", "tphere", "whois", "punish").contains(string2)) {
            String string3 = stringArray[0].toLowerCase(Locale.ROOT);
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.getName().toLowerCase(Locale.ROOT).startsWith(string3)) continue;
                arrayList.add(player.getName());
            }
            return arrayList;
        }
        return Collections.emptyList();
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        return Permissions197.execute(this, commandSender, command, string, stringArray);
    }
}

