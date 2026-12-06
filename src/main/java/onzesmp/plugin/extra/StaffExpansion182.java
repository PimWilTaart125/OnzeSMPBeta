/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import onzesmp.plugin.update.Permissions197;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffExpansion182
implements CommandExecutor,
TabCompleter {
    private static final String P = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");
    private static final Set<String> STAFF_COMMANDS = new LinkedHashSet<String>(Arrays.asList("staffhelp", "userinfo", "playeruuid", "playerping", "playerworld", "playercoords", "playerhealth", "playerfood", "playergamemode", "playerbalance", "playergems", "playerplaytime", "playerfirstjoin", "playerlastseen", "playeronline", "playerop", "gm", "gms", "gmc", "gma", "gmsp", "staffteleport", "bring", "tppos", "tpworld", "tpall", "tpallhere", "healplayer", "healall", "feedplayer", "feedall", "sethealth", "setfood", "setlevel", "addlevel", "clearxp", "extinguish", "god", "flyspeed", "walkspeed", "clearinv", "clearender", "repairhand", "repairall", "iteminfo", "clearchat", "staffbroadcast", "day", "night", "noon", "midnight", "sun", "rain", "thunder", "settime", "setweather", "worldinfo", "serverinfo", "memory", "entitiesinfo", "chunksinfo", "worldplayers", "spectate", "unspectate", "staffsearch", "jailinfo"));
    private static final Set<String> ADMIN_COMMANDS = new HashSet<String>(Arrays.asList("tpall", "tpallhere", "healall", "feedall", "clearchat", "staffbroadcast", "day", "night", "noon", "midnight", "sun", "rain", "thunder", "settime", "setweather"));
    private final JavaPlugin plugin;
    private Object economy;
    private CommandExecutor oldMoney;
    private TabCompleter oldMoneyTab;
    private CommandExecutor oldGems;
    private TabCompleter oldGemsTab;

    private StaffExpansion182(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.economy = StaffExpansion182.field(javaPlugin, "economyManager");
    }

    public static void init(JavaPlugin javaPlugin) {
        try {
            StaffExpansion182 staffExpansion182 = new StaffExpansion182(javaPlugin);
            staffExpansion182.hookEconomy();
            for (String string : STAFF_COMMANDS) {
                staffExpansion182.hook(string);
            }
            staffExpansion182.hook("baltop");
            javaPlugin.getLogger().info("StaffExpansion182 geladen: " + STAFF_COMMANDS.size() + " staffcommands + /baltop + balance/gems player lookup.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("StaffExpansion182 kon niet laden: " + StaffExpansion182.root(throwable));
        }
    }

    private void hookEconomy() {
        PluginCommand pluginCommand;
        PluginCommand pluginCommand2 = this.plugin.getCommand("money");
        if (pluginCommand2 != null) {
            this.oldMoney = pluginCommand2.getExecutor();
            this.oldMoneyTab = pluginCommand2.getTabCompleter();
            pluginCommand2.setExecutor((CommandExecutor)this);
            pluginCommand2.setTabCompleter((TabCompleter)this);
        }
        if ((pluginCommand = this.plugin.getCommand("gems")) != null) {
            this.oldGems = pluginCommand.getExecutor();
            this.oldGemsTab = pluginCommand.getTabCompleter();
            pluginCommand.setExecutor((CommandExecutor)this);
            pluginCommand.setTabCompleter((TabCompleter)this);
        }
    }

    private void hook(String string) {
        PluginCommand pluginCommand = this.plugin.getCommand(string);
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)this);
            pluginCommand.setTabCompleter((TabCompleter)this);
        }
    }

    public boolean onCommandOriginal197(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        try {
            if (string2.equals("money")) {
                return this.money(commandSender, command, string, stringArray);
            }
            if (string2.equals("gems")) {
                return this.gems(commandSender, command, string, stringArray);
            }
            if (string2.equals("baltop")) {
                return this.baltop(commandSender, stringArray);
            }
            if (!STAFF_COMMANDS.contains(string2)) {
                return false;
            }
            if (!this.staff(commandSender)) {
                return this.deny(commandSender);
            }
            if (ADMIN_COMMANDS.contains(string2) && !this.admin(commandSender)) {
                return this.denyAdmin(commandSender);
            }
            return this.staffCommand(commandSender, string2, stringArray);
        }
        catch (Throwable throwable) {
            this.send(commandSender, "\u00a7cCommand fout: \u00a77" + StaffExpansion182.root(throwable));
            this.plugin.getLogger().warning("Staff command /" + string2 + " fout: " + StaffExpansion182.root(throwable));
            return true;
        }
    }

    private boolean money(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (this.economy == null) {
            this.economy = StaffExpansion182.field(this.plugin, "economyManager");
        }
        if (stringArray.length == 1 && !this.isEcoAdminWord(stringArray[0])) {
            Object object = this.offline(stringArray[0]);
            if (object == null || !this.known(object)) {
                this.send(commandSender, "\u00a7cSpeler niet gevonden.");
                return true;
            }
            double d = StaffExpansion182.dbl(StaffExpansion182.call(this.economy, "getMoney", object));
            this.send(commandSender, "\u00a7b" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " \u00a77heeft \u00a7a\u20ac" + MONEY.format(d) + "\u00a77.");
            return true;
        }
        if (this.oldMoney != null && this.oldMoney != this) {
            return this.oldMoney.onCommand(commandSender, command, string, stringArray);
        }
        this.send(commandSender, "Gebruik: \u00a7b/balance [speler]\u00a77 of \u00a7b/baltop");
        return true;
    }

    private boolean gems(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (this.economy == null) {
            this.economy = StaffExpansion182.field(this.plugin, "economyManager");
        }
        if (stringArray.length == 1 && !this.isEcoAdminWord(stringArray[0])) {
            Object object = this.offline(stringArray[0]);
            if (object == null || !this.known(object)) {
                this.send(commandSender, "\u00a7cSpeler niet gevonden.");
                return true;
            }
            long l = StaffExpansion182.lng(StaffExpansion182.call(this.economy, "getGems", object));
            this.send(commandSender, "\u00a7b" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " \u00a77heeft \u00a7d" + l + " Gems\u00a77.");
            return true;
        }
        if (this.oldGems != null && this.oldGems != this) {
            return this.oldGems.onCommand(commandSender, command, string, stringArray);
        }
        this.send(commandSender, "Gebruik: \u00a7b/gems [speler]");
        return true;
    }

    private boolean baltop(CommandSender commandSender, String[] stringArray) {
        int n;
        Object object;
        if (this.economy == null) {
            this.economy = StaffExpansion182.field(this.plugin, "economyManager");
        }
        int n2 = 1;
        if (stringArray.length > 0) {
            try {
                n2 = Math.max(1, Integer.parseInt(stringArray[0]));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        int n3 = (object = StaffExpansion182.callStatic("org.bukkit.Bukkit", "getOfflinePlayers", new Object[0])) == null ? 0 : Array.getLength(object);
        ArrayList<Bal> arrayList = new ArrayList<Bal>();
        for (n = 0; n < n3; ++n) {
            String string;
            Object object2 = Array.get(object, n);
            if (!StaffExpansion182.bool(StaffExpansion182.call(this.economy, "hasAccount", object2)) || (string = StaffExpansion182.str(StaffExpansion182.call(object2, "getName", new Object[0]))) == null || string.equals("null") || string.isBlank()) continue;
            arrayList.add(new Bal(string, StaffExpansion182.dbl(StaffExpansion182.call(this.economy, "getMoney", object2))));
        }
        arrayList.sort((bal, bal2) -> Double.compare(bal2.money, bal.money));
        n = 10;
        int n4 = Math.max(1, (arrayList.size() + n - 1) / n);
        n2 = Math.min(n2, n4);
        this.send(commandSender, "\u00a78\u00a7m----------\u00a7r \u00a7b\u00a7lBALTOP \u00a77(" + n2 + "/" + n4 + ") \u00a78\u00a7m----------");
        int n5 = (n2 - 1) * n;
        int n6 = Math.min(arrayList.size(), n5 + n);
        if (n5 >= n6) {
            this.send(commandSender, "\u00a77Nog geen spelers met een balance.");
        }
        for (int i = n5; i < n6; ++i) {
            Bal bal3 = (Bal)arrayList.get(i);
            this.send(commandSender, "\u00a7b#" + (i + 1) + " \u00a7f" + bal3.name + " \u00a78- \u00a7a\u20ac" + MONEY.format(bal3.money));
        }
        return true;
    }

    private boolean staffCommand(CommandSender commandSender, String string, String[] stringArray) {
        switch (string) {
            case "staffhelp": {
                return this.staffHelp(commandSender, stringArray);
            }
            case "userinfo": {
                return this.userInfo(commandSender, stringArray);
            }
            case "playeruuid": {
                return this.oneInfo(commandSender, stringArray, "UUID", object -> StaffExpansion182.str(StaffExpansion182.call(object, "getUniqueId", new Object[0])));
            }
            case "playerping": {
                return this.onlineInfo(commandSender, stringArray, "Ping", object -> StaffExpansion182.str(StaffExpansion182.call(object, "getPing", new Object[0])) + "ms");
            }
            case "playerworld": {
                return this.onlineInfo(commandSender, stringArray, "Wereld", object -> this.worldName(object));
            }
            case "playercoords": {
                return this.onlineInfo(commandSender, stringArray, "Locatie", this::coords);
            }
            case "playerhealth": {
                return this.onlineInfo(commandSender, stringArray, "Health", object -> MONEY.format(StaffExpansion182.dbl(StaffExpansion182.call(object, "getHealth", new Object[0]))) + " HP");
            }
            case "playerfood": {
                return this.onlineInfo(commandSender, stringArray, "Food", object -> StaffExpansion182.str(StaffExpansion182.call(object, "getFoodLevel", new Object[0])) + "/20");
            }
            case "playergamemode": {
                return this.onlineInfo(commandSender, stringArray, "Gamemode", object -> StaffExpansion182.str(StaffExpansion182.call(object, "getGameMode", new Object[0])));
            }
            case "playerbalance": {
                return this.oneInfo(commandSender, stringArray, "Balance", object -> "\u20ac" + MONEY.format(StaffExpansion182.dbl(StaffExpansion182.call(this.economy, "getMoney", object))));
            }
            case "playergems": {
                return this.oneInfo(commandSender, stringArray, "Gems", object -> StaffExpansion182.str(StaffExpansion182.call(this.economy, "getGems", object)));
            }
            case "playerplaytime": {
                return this.onlineInfo(commandSender, stringArray, "Playtime", this::playtime);
            }
            case "playerfirstjoin": {
                return this.oneInfo(commandSender, stringArray, "Eerste join", object -> this.date(StaffExpansion182.lng(StaffExpansion182.call(object, "getFirstPlayed", new Object[0]))));
            }
            case "playerlastseen": {
                return this.oneInfo(commandSender, stringArray, "Laatst gezien", object -> this.date(StaffExpansion182.lng(StaffExpansion182.call(object, "getLastPlayed", new Object[0]))));
            }
            case "playeronline": {
                return this.oneInfo(commandSender, stringArray, "Online", object -> StaffExpansion182.bool(StaffExpansion182.call(object, "isOnline", new Object[0])) ? "Ja" : "Nee");
            }
            case "playerop": {
                return this.oneInfo(commandSender, stringArray, "OP", object -> StaffExpansion182.bool(StaffExpansion182.call(object, "isOp", new Object[0])) ? "Ja" : "Nee");
            }
            case "gm": {
                return this.gamemode(commandSender, stringArray);
            }
            case "gms": {
                return this.simpleGamemode(commandSender, stringArray, "SURVIVAL");
            }
            case "gmc": {
                return this.simpleGamemode(commandSender, stringArray, "CREATIVE");
            }
            case "gma": {
                return this.simpleGamemode(commandSender, stringArray, "ADVENTURE");
            }
            case "gmsp": {
                return this.simpleGamemode(commandSender, stringArray, "SPECTATOR");
            }
            case "staffteleport": {
                return this.teleportTo(commandSender, stringArray);
            }
            case "bring": {
                return this.bring(commandSender, stringArray);
            }
            case "tppos": {
                return this.tppos(commandSender, stringArray);
            }
            case "tpworld": {
                return this.tpworld(commandSender, stringArray);
            }
            case "tpall": {
                return this.tpall(commandSender, stringArray, false);
            }
            case "tpallhere": {
                return this.tpall(commandSender, stringArray, true);
            }
            case "healplayer": {
                return this.targetAction(commandSender, stringArray, "geheald", object -> this.setHealthMax(object));
            }
            case "healall": {
                return this.allAction(commandSender, "geheald", object -> this.setHealthMax(object));
            }
            case "feedplayer": {
                return this.targetAction(commandSender, stringArray, "gevoed", object -> {
                    StaffExpansion182.call(object, "setFoodLevel", 20);
                    StaffExpansion182.call(object, "setSaturation", Float.valueOf(20.0f));
                });
            }
            case "feedall": {
                return this.allAction(commandSender, "gevoed", object -> {
                    StaffExpansion182.call(object, "setFoodLevel", 20);
                    StaffExpansion182.call(object, "setSaturation", Float.valueOf(20.0f));
                });
            }
            case "sethealth": {
                return this.setHealth(commandSender, stringArray);
            }
            case "setfood": {
                return this.setFood(commandSender, stringArray);
            }
            case "setlevel": {
                return this.setLevel(commandSender, stringArray, false);
            }
            case "addlevel": {
                return this.setLevel(commandSender, stringArray, true);
            }
            case "clearxp": {
                return this.targetActionOptionalSelf(commandSender, stringArray, "XP geleegd", object -> {
                    StaffExpansion182.call(object, "setExp", Float.valueOf(0.0f));
                    StaffExpansion182.call(object, "setLevel", 0);
                    StaffExpansion182.call(object, "setTotalExperience", 0);
                });
            }
            case "extinguish": {
                return this.targetActionOptionalSelf(commandSender, stringArray, "geblust", object -> StaffExpansion182.call(object, "setFireTicks", 0));
            }
            case "god": {
                return this.god(commandSender, stringArray);
            }
            case "flyspeed": {
                return this.speed(commandSender, stringArray, true);
            }
            case "walkspeed": {
                return this.speed(commandSender, stringArray, false);
            }
            case "clearinv": {
                return this.inventoryClear(commandSender, stringArray, false);
            }
            case "clearender": {
                return this.inventoryClear(commandSender, stringArray, true);
            }
            case "repairhand": {
                return this.repair(commandSender, stringArray, false);
            }
            case "repairall": {
                return this.repair(commandSender, stringArray, true);
            }
            case "iteminfo": {
                return this.itemInfo(commandSender, stringArray);
            }
            case "clearchat": {
                return this.clearChat(commandSender);
            }
            case "staffbroadcast": {
                return this.staffBroadcast(commandSender, stringArray);
            }
            case "day": {
                return this.timePreset(commandSender, 1000L, "dag");
            }
            case "night": {
                return this.timePreset(commandSender, 13000L, "nacht");
            }
            case "noon": {
                return this.timePreset(commandSender, 6000L, "middag");
            }
            case "midnight": {
                return this.timePreset(commandSender, 18000L, "middernacht");
            }
            case "sun": {
                return this.weather(commandSender, "CLEAR");
            }
            case "rain": {
                return this.weather(commandSender, "RAIN");
            }
            case "thunder": {
                return this.weather(commandSender, "THUNDER");
            }
            case "settime": {
                return this.setTime(commandSender, stringArray);
            }
            case "setweather": {
                return this.setWeather(commandSender, stringArray);
            }
            case "worldinfo": {
                return this.worldInfo(commandSender);
            }
            case "serverinfo": {
                return this.serverInfo(commandSender);
            }
            case "memory": {
                return this.memory(commandSender);
            }
            case "entitiesinfo": {
                return this.worldCount(commandSender, "getEntities", "entities");
            }
            case "chunksinfo": {
                return this.worldCount(commandSender, "getLoadedChunks", "chunks");
            }
            case "worldplayers": {
                return this.worldPlayers(commandSender);
            }
            case "spectate": {
                return this.spectate(commandSender, stringArray);
            }
            case "unspectate": {
                return this.unspectate(commandSender);
            }
            case "staffsearch": {
                return this.staffSearch(commandSender, stringArray);
            }
            case "jailinfo": {
                return this.jailInfo(commandSender, stringArray);
            }
        }
        return true;
    }

    private boolean staffHelp(CommandSender commandSender, String[] stringArray) {
        ArrayList<String> arrayList = new ArrayList<String>(STAFF_COMMANDS);
        int n = 1;
        if (stringArray.length > 0) {
            try {
                n = Math.max(1, Integer.parseInt(stringArray[0]));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        int n2 = 12;
        int n3 = (arrayList.size() + n2 - 1) / n2;
        n = Math.min(n, n3);
        this.send(commandSender, "\u00a78\u00a7m-------\u00a7r \u00a7b\u00a7lSTAFF COMMANDS \u00a77(" + n + "/" + n3 + ") \u00a78\u00a7m-------");
        for (int i = (n - 1) * n2; i < Math.min(arrayList.size(), n * n2); ++i) {
            this.send(commandSender, "\u00a7b/" + (String)arrayList.get(i));
        }
        return true;
    }

    private boolean userInfo(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/userinfo <speler>");
        }
        Object object = this.offline(stringArray[0]);
        if (object == null || !this.known(object)) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        Object object2 = this.online(stringArray[0]);
        String string = StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0]));
        this.send(commandSender, "\u00a78\u00a7m--------\u00a7r \u00a7b\u00a7lUSER INFO \u00a78\u00a7m--------");
        this.send(commandSender, "\u00a77Naam: \u00a7f" + string);
        this.send(commandSender, "\u00a77UUID: \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object, "getUniqueId", new Object[0])));
        this.send(commandSender, "\u00a77Online: \u00a7f" + (object2 != null ? "Ja" : "Nee"));
        this.send(commandSender, "\u00a77Rank: \u00a7f" + this.primaryGroup(object));
        this.send(commandSender, "\u00a77Balance: \u00a7a\u20ac" + MONEY.format(StaffExpansion182.dbl(StaffExpansion182.call(this.economy, "getMoney", object))));
        this.send(commandSender, "\u00a77Gems: \u00a7d" + StaffExpansion182.lng(StaffExpansion182.call(this.economy, "getGems", object)));
        this.send(commandSender, "\u00a77Eerste join: \u00a7f" + this.date(StaffExpansion182.lng(StaffExpansion182.call(object, "getFirstPlayed", new Object[0]))));
        this.send(commandSender, "\u00a77Laatst gezien: \u00a7f" + this.date(StaffExpansion182.lng(StaffExpansion182.call(object, "getLastPlayed", new Object[0]))));
        if (object2 != null) {
            this.send(commandSender, "\u00a77Wereld: \u00a7f" + this.worldName(object2));
            this.send(commandSender, "\u00a77Locatie: \u00a7f" + this.coords(object2));
            this.send(commandSender, "\u00a77Ping: \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object2, "getPing", new Object[0])) + "ms");
            this.send(commandSender, "\u00a77Gamemode: \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object2, "getGameMode", new Object[0])));
            this.send(commandSender, "\u00a77Health/Food: \u00a7f" + MONEY.format(StaffExpansion182.dbl(StaffExpansion182.call(object2, "getHealth", new Object[0]))) + " HP \u00a78/ \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object2, "getFoodLevel", new Object[0])));
            this.send(commandSender, "\u00a77Playtime: \u00a7f" + this.playtime(object2));
        }
        return true;
    }

    private boolean oneInfo(CommandSender commandSender, String[] stringArray, String string, Info info) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/" + string.toLowerCase(Locale.ROOT) + " <speler>");
        }
        Object object = this.offline(stringArray[0]);
        if (object == null || !this.known(object)) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        this.send(commandSender, "\u00a7b" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " \u00a78\u00bb \u00a77" + string + ": \u00a7f" + info.get(object));
        return true;
    }

    private boolean onlineInfo(CommandSender commandSender, String[] stringArray, String string, Info info) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "<speler>");
        }
        Object object = this.online(stringArray[0]);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler is niet online.");
            return true;
        }
        this.send(commandSender, "\u00a7b" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " \u00a78\u00bb \u00a77" + string + ": \u00a7f" + info.get(object));
        return true;
    }

    private boolean targetAction(CommandSender commandSender, String[] stringArray, String string, Action action) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "<speler>");
        }
        Object object = this.online(stringArray[0]);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler is niet online.");
            return true;
        }
        action.run(object);
        this.send(commandSender, "\u00a7a" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " is " + string + ".");
        return true;
    }

    private boolean targetActionOptionalSelf(CommandSender commandSender, String[] stringArray, String string, Action action) {
        Object object;
        Object object2 = object = stringArray.length > 0 ? this.online(stringArray[0]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        action.run(object);
        this.send(commandSender, "\u00a7a" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " is " + string + ".");
        return true;
    }

    private boolean allAction(CommandSender commandSender, String string, Action action) {
        for (Object object : this.onlinePlayers()) {
            action.run(object);
        }
        this.send(commandSender, "\u00a7aAlle online spelers zijn " + string + ".");
        return true;
    }

    private boolean gamemode(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/gm <survival|creative|adventure|spectator> [speler]");
        }
        String string = this.mode(stringArray[0]);
        if (string == null) {
            this.send(commandSender, "\u00a7cOngeldige gamemode.");
            return true;
        }
        Object object = stringArray.length > 1 ? this.online(stringArray[1]) : this.asPlayer(commandSender);
        return this.applyGamemode(commandSender, object, string);
    }

    private boolean simpleGamemode(CommandSender commandSender, String[] stringArray, String string) {
        Object object = stringArray.length > 0 ? this.online(stringArray[0]) : this.asPlayer(commandSender);
        return this.applyGamemode(commandSender, object, string);
    }

    private boolean applyGamemode(CommandSender commandSender, Object object, String string) {
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        Object object2 = StaffExpansion182.enumVal("org.bukkit.GameMode", string);
        StaffExpansion182.call(object, "setGameMode", object2);
        this.send(commandSender, "\u00a7a" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " -> " + string + ".");
        return true;
    }

    private String mode(String string) {
        if ((string = string.toLowerCase(Locale.ROOT)).equals("0") || string.startsWith("surv")) {
            return "SURVIVAL";
        }
        if (string.equals("1") || string.startsWith("crea")) {
            return "CREATIVE";
        }
        if (string.equals("2") || string.startsWith("adv")) {
            return "ADVENTURE";
        }
        if (string.equals("3") || string.startsWith("spec")) {
            return "SPECTATOR";
        }
        return null;
    }

    private boolean teleportTo(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/staffteleport <speler>");
        }
        Object object = this.asPlayer(commandSender);
        Object object2 = this.online(stringArray[0]);
        if (object == null || object2 == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden of console kan dit niet.");
            return true;
        }
        StaffExpansion182.call(object, "teleport", StaffExpansion182.call(object2, "getLocation", new Object[0]));
        this.send(commandSender, "\u00a7aGeteleporteerd naar " + StaffExpansion182.str(StaffExpansion182.call(object2, "getName", new Object[0])) + ".");
        return true;
    }

    private boolean bring(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/bring <speler>");
        }
        Object object = this.asPlayer(commandSender);
        Object object2 = this.online(stringArray[0]);
        if (object == null || object2 == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden of console kan dit niet.");
            return true;
        }
        StaffExpansion182.call(object2, "teleport", StaffExpansion182.call(object, "getLocation", new Object[0]));
        this.send(commandSender, "\u00a7a" + StaffExpansion182.str(StaffExpansion182.call(object2, "getName", new Object[0])) + " naar jou geteleporteerd.");
        return true;
    }

    private boolean tppos(CommandSender commandSender, String[] stringArray) {
        Object object;
        if (stringArray.length < 3) {
            return this.usage(commandSender, "/tppos <x> <y> <z> [speler]");
        }
        Object object2 = object = stringArray.length > 3 ? this.online(stringArray[3]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        try {
            double d = Double.parseDouble(stringArray[0]);
            double d2 = Double.parseDouble(stringArray[1]);
            double d3 = Double.parseDouble(stringArray[2]);
            Object object3 = StaffExpansion182.call(object, "getLocation", new Object[0]);
            StaffExpansion182.call(object3, "setX", d);
            StaffExpansion182.call(object3, "setY", d2);
            StaffExpansion182.call(object3, "setZ", d3);
            StaffExpansion182.call(object, "teleport", object3);
            this.send(commandSender, "\u00a7aGeteleporteerd naar " + d + ", " + d2 + ", " + d3 + ".");
        }
        catch (Exception exception) {
            this.send(commandSender, "\u00a7cGebruik geldige coordinaten.");
        }
        return true;
    }

    private boolean tpworld(CommandSender commandSender, String[] stringArray) {
        Object object;
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/tpworld <wereld> [speler]");
        }
        Object object2 = StaffExpansion182.callStatic("org.bukkit.Bukkit", "getWorld", stringArray[0]);
        Object object3 = object = stringArray.length > 1 ? this.online(stringArray[1]) : this.asPlayer(commandSender);
        if (object2 == null || object == null) {
            this.send(commandSender, "\u00a7cWereld of speler niet gevonden.");
            return true;
        }
        StaffExpansion182.call(object, "teleport", StaffExpansion182.call(object2, "getSpawnLocation", new Object[0]));
        this.send(commandSender, "\u00a7aGeteleporteerd naar wereld " + stringArray[0] + ".");
        return true;
    }

    private boolean tpall(CommandSender commandSender, String[] stringArray, boolean bl) {
        Object object;
        if (bl) {
            object = this.asPlayer(commandSender);
            if (object == null) {
                this.send(commandSender, "\u00a7cAlleen een speler kan /tpallhere gebruiken.");
                return true;
            }
        } else {
            if (stringArray.length < 1) {
                return this.usage(commandSender, "/tpall <speler>");
            }
            object = this.online(stringArray[0]);
            if (object == null) {
                this.send(commandSender, "\u00a7cSpeler niet online.");
                return true;
            }
        }
        Object object2 = StaffExpansion182.call(object, "getLocation", new Object[0]);
        for (Object object3 : this.onlinePlayers()) {
            if (object3 == object) continue;
            StaffExpansion182.call(object3, "teleport", object2);
        }
        this.send(commandSender, "\u00a7aAlle online spelers geteleporteerd.");
        return true;
    }

    private boolean setHealth(CommandSender commandSender, String[] stringArray) {
        Object object;
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/sethealth <1-20> [speler]");
        }
        Object object2 = object = stringArray.length > 1 ? this.online(stringArray[1]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        try {
            double d = Double.parseDouble(stringArray[0]);
            double d2 = this.maxHealth(object);
            d = Math.max(0.1, Math.min(d2, d));
            StaffExpansion182.call(object, "setHealth", d);
            this.send(commandSender, "\u00a7aHealth gezet op " + d + ".");
        }
        catch (Exception exception) {
            this.send(commandSender, "\u00a7cOngeldig getal.");
        }
        return true;
    }

    private boolean setFood(CommandSender commandSender, String[] stringArray) {
        Object object;
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/setfood <0-20> [speler]");
        }
        Object object2 = object = stringArray.length > 1 ? this.online(stringArray[1]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        try {
            int n = Math.max(0, Math.min(20, Integer.parseInt(stringArray[0])));
            StaffExpansion182.call(object, "setFoodLevel", n);
            this.send(commandSender, "\u00a7aFood gezet op " + n + ".");
        }
        catch (Exception exception) {
            this.send(commandSender, "\u00a7cOngeldig getal.");
        }
        return true;
    }

    private boolean setLevel(CommandSender commandSender, String[] stringArray, boolean bl) {
        Object object;
        if (stringArray.length < 1) {
            return this.usage(commandSender, (bl ? "/addlevel" : "/setlevel") + " <aantal> [speler]");
        }
        Object object2 = object = stringArray.length > 1 ? this.online(stringArray[1]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        try {
            int n = Integer.parseInt(stringArray[0]);
            if (bl) {
                n = ((Number)StaffExpansion182.call(object, "getLevel", new Object[0])).intValue() + n;
            }
            n = Math.max(0, n);
            StaffExpansion182.call(object, "setLevel", n);
            this.send(commandSender, "\u00a7aLevel gezet op " + n + ".");
        }
        catch (Exception exception) {
            this.send(commandSender, "\u00a7cOngeldig getal.");
        }
        return true;
    }

    private boolean god(CommandSender commandSender, String[] stringArray) {
        Object object;
        Object object2 = object = stringArray.length > 0 ? this.online(stringArray[0]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        boolean bl = !StaffExpansion182.bool(StaffExpansion182.call(object, "isInvulnerable", new Object[0]));
        StaffExpansion182.call(object, "setInvulnerable", bl);
        this.send(commandSender, "\u00a7aGodmode voor " + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + ": " + (bl ? "AAN" : "UIT"));
        return true;
    }

    private boolean speed(CommandSender commandSender, String[] stringArray, boolean bl) {
        Object object;
        if (stringArray.length < 1) {
            return this.usage(commandSender, (bl ? "/flyspeed" : "/walkspeed") + " <1-10> [speler]");
        }
        Object object2 = object = stringArray.length > 1 ? this.online(stringArray[1]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        try {
            int n = Math.max(1, Math.min(10, Integer.parseInt(stringArray[0])));
            float f = (float)n / 10.0f;
            StaffExpansion182.call(object, bl ? "setFlySpeed" : "setWalkSpeed", Float.valueOf(f));
            this.send(commandSender, "\u00a7aSpeed gezet op " + n + "/10.");
        }
        catch (Exception exception) {
            this.send(commandSender, "\u00a7cGebruik 1 t/m 10.");
        }
        return true;
    }

    private boolean inventoryClear(CommandSender commandSender, String[] stringArray, boolean bl) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, (bl ? "/clearender" : "/clearinv") + " <speler>");
        }
        Object object = this.online(stringArray[0]);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet online.");
            return true;
        }
        Object object2 = StaffExpansion182.call(object, bl ? "getEnderChest" : "getInventory", new Object[0]);
        StaffExpansion182.call(object2, "clear", new Object[0]);
        this.send(commandSender, "\u00a7a" + (bl ? "Ender Chest" : "Inventory") + " van " + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " geleegd.");
        return true;
    }

    private boolean repair(CommandSender commandSender, String[] stringArray, boolean bl) {
        Object object;
        Object object2 = object = stringArray.length > 0 ? this.online(stringArray[0]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        Object object3 = StaffExpansion182.call(object, "getInventory", new Object[0]);
        if (bl) {
            Object object4 = StaffExpansion182.call(object3, "getContents", new Object[0]);
            int n = object4 == null ? 0 : Array.getLength(object4);
            for (int i = 0; i < n; ++i) {
                this.repairItem(Array.get(object4, i));
            }
        } else {
            this.repairItem(StaffExpansion182.call(object3, "getItemInMainHand", new Object[0]));
        }
        this.send(commandSender, "\u00a7aItem(s) gerepareerd.");
        return true;
    }

    private void repairItem(Object object) {
        if (object == null) {
            return;
        }
        Object object2 = StaffExpansion182.call(object, "getItemMeta", new Object[0]);
        if (object2 == null) {
            return;
        }
        try {
            Class<?> clazz = Class.forName("org.bukkit.inventory.meta.Damageable");
            if (clazz.isInstance(object2)) {
                StaffExpansion182.call(object2, "setDamage", 0);
                StaffExpansion182.call(object, "setItemMeta", object2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private boolean itemInfo(CommandSender commandSender, String[] stringArray) {
        Object object;
        Object object2 = object = stringArray.length > 0 ? this.online(stringArray[0]) : this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        Object object3 = StaffExpansion182.call(StaffExpansion182.call(object, "getInventory", new Object[0]), "getItemInMainHand", new Object[0]);
        this.send(commandSender, "\u00a77Item: \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object3, "getType", new Object[0])) + " \u00a78x\u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object3, "getAmount", new Object[0])));
        return true;
    }

    private boolean clearChat(CommandSender commandSender) {
        for (int i = 0; i < 60; ++i) {
            this.broadcast(" ");
        }
        this.broadcast("\u00a7bOnzeSMP \u00a78\u00bb \u00a77Chat is geleegd door staff.");
        return true;
    }

    private boolean staffBroadcast(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length == 0) {
            return this.usage(commandSender, "/staffbroadcast <bericht>");
        }
        this.broadcast("\u00a78[\u00a7b\u00a7lSTAFF\u00a78] \u00a7f" + String.join((CharSequence)" ", stringArray));
        return true;
    }

    private boolean timePreset(CommandSender commandSender, long l, String string) {
        Object object = this.senderWorld(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cAlleen in-game of gebruik /settime vanuit een wereld.");
            return true;
        }
        StaffExpansion182.call(object, "setTime", l);
        this.send(commandSender, "\u00a7aTijd gezet naar " + string + ".");
        return true;
    }

    private boolean weather(CommandSender commandSender, String string) {
        Object object = this.senderWorld(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cAlleen in-game.");
            return true;
        }
        if (string.equals("CLEAR")) {
            StaffExpansion182.call(object, "setStorm", false);
            StaffExpansion182.call(object, "setThundering", false);
        } else if (string.equals("RAIN")) {
            StaffExpansion182.call(object, "setStorm", true);
            StaffExpansion182.call(object, "setThundering", false);
        } else {
            StaffExpansion182.call(object, "setStorm", true);
            StaffExpansion182.call(object, "setThundering", true);
        }
        this.send(commandSender, "\u00a7aWeer: " + string + ".");
        return true;
    }

    private boolean setTime(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/settime <0-24000>");
        }
        try {
            return this.timePreset(commandSender, Long.parseLong(stringArray[0]), stringArray[0]);
        }
        catch (Exception exception) {
            this.send(commandSender, "\u00a7cOngeldige tijd.");
            return true;
        }
    }

    private boolean setWeather(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/setweather <clear|rain|thunder>");
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.startsWith("c")) {
            return this.weather(commandSender, "CLEAR");
        }
        if (string.startsWith("r")) {
            return this.weather(commandSender, "RAIN");
        }
        if (string.startsWith("t")) {
            return this.weather(commandSender, "THUNDER");
        }
        this.send(commandSender, "\u00a7cGebruik clear, rain of thunder.");
        return true;
    }

    private boolean worldInfo(CommandSender commandSender) {
        Object object = this.senderWorld(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cAlleen in-game.");
            return true;
        }
        this.send(commandSender, "\u00a7bWereld: \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " \u00a78| \u00a77Tijd: \u00a7f" + StaffExpansion182.str(StaffExpansion182.call(object, "getTime", new Object[0])) + " \u00a78| \u00a77Players: \u00a7f" + StaffExpansion182.collectionSize(StaffExpansion182.call(object, "getPlayers", new Object[0])) + " \u00a78| \u00a77Entities: \u00a7f" + StaffExpansion182.collectionSize(StaffExpansion182.call(object, "getEntities", new Object[0])));
        return true;
    }

    private boolean serverInfo(CommandSender commandSender) {
        this.send(commandSender, "\u00a7bServer: \u00a7f" + StaffExpansion182.str(StaffExpansion182.callStatic("org.bukkit.Bukkit", "getName", new Object[0])) + " \u00a78| \u00a77Versie: \u00a7f" + StaffExpansion182.str(StaffExpansion182.callStatic("org.bukkit.Bukkit", "getVersion", new Object[0])) + " \u00a78| \u00a77Online: \u00a7f" + this.onlinePlayers().size() + "/" + StaffExpansion182.str(StaffExpansion182.callStatic("org.bukkit.Bukkit", "getMaxPlayers", new Object[0])));
        return true;
    }

    private boolean memory(CommandSender commandSender) {
        Runtime runtime = Runtime.getRuntime();
        long l = (runtime.totalMemory() - runtime.freeMemory()) / 1024L / 1024L;
        long l2 = runtime.maxMemory() / 1024L / 1024L;
        long l3 = (runtime.maxMemory() - (runtime.totalMemory() - runtime.freeMemory())) / 1024L / 1024L;
        this.send(commandSender, "\u00a7bRAM \u00a78\u00bb \u00a77Used: \u00a7f" + l + "MB \u00a78| \u00a77Vrij: \u00a7f" + l3 + "MB \u00a78| \u00a77Max: \u00a7f" + l2 + "MB");
        return true;
    }

    private boolean worldCount(CommandSender commandSender, String string, String string2) {
        Object object = this.senderWorld(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cAlleen in-game.");
            return true;
        }
        Object object2 = StaffExpansion182.call(object, string, new Object[0]);
        int n = object2 == null ? 0 : (object2.getClass().isArray() ? Array.getLength(object2) : StaffExpansion182.collectionSize(object2));
        this.send(commandSender, "\u00a7b" + string2 + ": \u00a7f" + n);
        return true;
    }

    private boolean worldPlayers(CommandSender commandSender) {
        Object object = this.senderWorld(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cAlleen in-game.");
            return true;
        }
        Object object2 = StaffExpansion182.call(object, "getPlayers", new Object[0]);
        ArrayList<String> arrayList = new ArrayList<String>();
        if (object2 instanceof Collection) {
            for (Object e : (Collection)object2) {
                arrayList.add(StaffExpansion182.str(StaffExpansion182.call(e, "getName", new Object[0])));
            }
        }
        this.send(commandSender, "\u00a7bSpelers in " + StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0])) + " (\u00a7f" + arrayList.size() + "\u00a7b): \u00a7f" + String.join((CharSequence)", ", arrayList));
        return true;
    }

    private boolean spectate(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/spectate <speler>");
        }
        Object object = this.asPlayer(commandSender);
        Object object2 = this.online(stringArray[0]);
        if (object == null || object2 == null) {
            this.send(commandSender, "\u00a7cSpeler niet gevonden of console kan dit niet.");
            return true;
        }
        StaffExpansion182.call(object, "setGameMode", StaffExpansion182.enumVal("org.bukkit.GameMode", "SPECTATOR"));
        StaffExpansion182.call(object, "setSpectatorTarget", object2);
        this.send(commandSender, "\u00a7aJe spectatet " + StaffExpansion182.str(StaffExpansion182.call(object2, "getName", new Object[0])) + ".");
        return true;
    }

    private boolean unspectate(CommandSender commandSender) {
        Object object = this.asPlayer(commandSender);
        if (object == null) {
            this.send(commandSender, "\u00a7cAlleen in-game.");
            return true;
        }
        StaffExpansion182.call(object, "setSpectatorTarget", new Object[]{null});
        StaffExpansion182.call(object, "setGameMode", StaffExpansion182.enumVal("org.bukkit.GameMode", "SURVIVAL"));
        this.send(commandSender, "\u00a7aSpectate gestopt.");
        return true;
    }

    private boolean staffSearch(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/staffsearch <naam>");
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object object : this.onlinePlayers()) {
            String string2 = StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0]));
            if (!string2.toLowerCase(Locale.ROOT).contains(string)) continue;
            arrayList.add(string2);
        }
        this.send(commandSender, "\u00a7bMatches: \u00a7f" + (arrayList.isEmpty() ? "geen" : String.join((CharSequence)", ", arrayList)));
        return true;
    }

    private boolean jailInfo(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 1) {
            return this.usage(commandSender, "/jailinfo <speler>");
        }
        return this.dispatch(commandSender, "jailtime " + stringArray[0]);
    }

    private void setHealthMax(Object object) {
        StaffExpansion182.call(object, "setHealth", this.maxHealth(object));
    }

    private double maxHealth(Object object) {
        Object object2 = StaffExpansion182.call(object, "getMaxHealth", new Object[0]);
        return object2 instanceof Number ? ((Number)object2).doubleValue() : 20.0;
    }

    private Object senderWorld(CommandSender commandSender) {
        Object object = this.asPlayer(commandSender);
        return object == null ? null : StaffExpansion182.call(object, "getWorld", new Object[0]);
    }

    private String coords(Object object) {
        Object object2 = StaffExpansion182.call(object, "getLocation", new Object[0]);
        return StaffExpansion182.str(StaffExpansion182.call(object2, "getBlockX", new Object[0])) + ", " + StaffExpansion182.str(StaffExpansion182.call(object2, "getBlockY", new Object[0])) + ", " + StaffExpansion182.str(StaffExpansion182.call(object2, "getBlockZ", new Object[0]));
    }

    private String worldName(Object object) {
        Object object2 = StaffExpansion182.call(object, "getWorld", new Object[0]);
        return object2 == null ? "?" : StaffExpansion182.str(StaffExpansion182.call(object2, "getName", new Object[0]));
    }

    private String playtime(Object object) {
        try {
            Object object2 = StaffExpansion182.enumVal("org.bukkit.Statistic", "PLAY_ONE_MINUTE");
            long l = StaffExpansion182.lng(StaffExpansion182.call(object, "getStatistic", object2));
            long l2 = l / 20L;
            long l3 = l2 / 3600L;
            long l4 = l2 % 3600L / 60L;
            return l3 + "u " + l4 + "m";
        }
        catch (Throwable throwable) {
            return "Onbekend";
        }
    }

    private String date(long l) {
        if (l <= 0L) {
            return "Nooit";
        }
        return new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date(l));
    }

    private String primaryGroup(Object object) {
        try {
            Object object2 = StaffExpansion182.call(object, "getUniqueId", new Object[0]);
            Class<?> clazz = Class.forName("net.luckperms.api.LuckPermsProvider");
            Object object3 = clazz.getMethod("get", new Class[0]).invoke(null, new Object[0]);
            Object object4 = StaffExpansion182.call(object3, "getUserManager", new Object[0]);
            Object object5 = StaffExpansion182.call(object4, "getUser", object2);
            return object5 == null ? "Onbekend" : StaffExpansion182.str(StaffExpansion182.call(object5, "getPrimaryGroup", new Object[0]));
        }
        catch (Throwable throwable) {
            return "Onbekend";
        }
    }

    private boolean known(Object object) {
        return StaffExpansion182.bool(StaffExpansion182.call(object, "hasPlayedBefore", new Object[0])) || StaffExpansion182.bool(StaffExpansion182.call(object, "isOnline", new Object[0]));
    }

    private Object online(String string) {
        Object object = StaffExpansion182.callStatic("org.bukkit.Bukkit", "getPlayerExact", string);
        if (object == null) {
            object = StaffExpansion182.callStatic("org.bukkit.Bukkit", "getPlayer", string);
        }
        return object;
    }

    private Object offline(String string) {
        Object object = this.online(string);
        if (object != null) {
            return object;
        }
        return StaffExpansion182.callStatic("org.bukkit.Bukkit", "getOfflinePlayer", string);
    }

    private List<Object> onlinePlayers() {
        Object object = StaffExpansion182.callStatic("org.bukkit.Bukkit", "getOnlinePlayers", new Object[0]);
        if (object instanceof Collection) {
            return new ArrayList<Object>((Collection)object);
        }
        return Collections.emptyList();
    }

    private Object asPlayer(Object object) {
        try {
            return Class.forName("org.bukkit.entity.Player").isInstance(object) ? object : null;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private boolean staff(CommandSender commandSender) {
        return Permissions197.check(commandSender, "onzesmp.staff") || Permissions197.check(commandSender, "onzesmp.admin") || commandSender.isOp();
    }

    private boolean admin(CommandSender commandSender) {
        return Permissions197.check(commandSender, "onzesmp.admin") || commandSender.isOp();
    }

    private boolean deny(CommandSender commandSender) {
        this.send(commandSender, "\u00a7cJe hebt geen staff permission.");
        return true;
    }

    private boolean denyAdmin(CommandSender commandSender) {
        this.send(commandSender, "\u00a7cDit command is alleen voor admins.");
        return true;
    }

    private boolean usage(CommandSender commandSender, String string) {
        this.send(commandSender, "\u00a77Gebruik: \u00a7b" + string);
        return true;
    }

    private boolean dispatch(CommandSender commandSender, String string) {
        Object object = StaffExpansion182.callStatic("org.bukkit.Bukkit", "dispatchCommand", commandSender, string);
        return !(object instanceof Boolean) || (Boolean)object != false;
    }

    private void send(Object object, String string) {
        StaffExpansion182.call(object, "sendMessage", P + string);
    }

    private void broadcast(String string) {
        StaffExpansion182.callStatic("org.bukkit.Bukkit", "broadcastMessage", string);
    }

    private boolean isEcoAdminWord(String string) {
        return string.equalsIgnoreCase("give") || string.equalsIgnoreCase("take") || string.equalsIgnoreCase("set");
    }

    private static int collectionSize(Object object) {
        return object instanceof Collection ? ((Collection)object).size() : 0;
    }

    private static String str(Object object) {
        return String.valueOf(object);
    }

    private static boolean bool(Object object) {
        return object instanceof Boolean && (Boolean)object != false;
    }

    private static long lng(Object object) {
        return object instanceof Number ? ((Number)object).longValue() : 0L;
    }

    private static double dbl(Object object) {
        return object instanceof Number ? ((Number)object).doubleValue() : 0.0;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("money") && stringArray.length == 1) {
            List<String> list = this.players(stringArray[0]);
            list.addAll(StaffExpansion182.match(stringArray[0], Arrays.asList("give", "take", "set")));
            return list;
        }
        if (string2.equals("gems") && stringArray.length == 1) {
            List<String> list = this.players(stringArray[0]);
            list.addAll(StaffExpansion182.match(stringArray[0], Arrays.asList("give", "take", "set")));
            return list;
        }
        if (string2.equals("baltop")) {
            return Collections.emptyList();
        }
        if (stringArray.length == 1) {
            if (Arrays.asList("userinfo", "playeruuid", "playerping", "playerworld", "playercoords", "playerhealth", "playerfood", "playergamemode", "playerbalance", "playergems", "playerplaytime", "playerfirstjoin", "playerlastseen", "playeronline", "playerop", "staffteleport", "bring", "healplayer", "feedplayer", "clearinv", "clearender", "spectate", "staffsearch", "jailinfo").contains(string2)) {
                return this.players(stringArray[0]);
            }
            if (Arrays.asList("gms", "gmc", "gma", "gmsp", "clearxp", "extinguish", "god", "repairhand", "repairall", "iteminfo").contains(string2)) {
                return this.players(stringArray[0]);
            }
            if (string2.equals("gm")) {
                return StaffExpansion182.match(stringArray[0], Arrays.asList("survival", "creative", "adventure", "spectator"));
            }
            if (string2.equals("setweather")) {
                return StaffExpansion182.match(stringArray[0], Arrays.asList("clear", "rain", "thunder"));
            }
        }
        return Collections.emptyList();
    }

    private List<String> players(String string) {
        ArrayList<String> arrayList = new ArrayList<String>();
        String string2 = string.toLowerCase(Locale.ROOT);
        for (Object object : this.onlinePlayers()) {
            String string3 = StaffExpansion182.str(StaffExpansion182.call(object, "getName", new Object[0]));
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static List<String> match(String string, List<String> list) {
        ArrayList<String> arrayList = new ArrayList<String>();
        String string2 = string.toLowerCase(Locale.ROOT);
        for (String string3 : list) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static Object field(Object object, String string) {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (Throwable throwable) {
                continue;
            }
        }
        return null;
    }

    private static Object enumVal(String string, String string2) {
        try {
            Class<?> clazz = Class.forName(string);
            return Enum.valueOf((Class)clazz, string2);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object callStatic(String string, String string2, Object ... objectArray) {
        try {
            return StaffExpansion182.invoke(Class.forName(string), null, string2, objectArray);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object call(Object object, String string, Object ... objectArray) {
        if (object == null) {
            return null;
        }
        try {
            return StaffExpansion182.invoke(object.getClass(), object, string, objectArray);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object invoke(Class<?> clazz, Object object, String string, Object ... objectArray) throws Throwable {
        if (objectArray != null && objectArray.length == 1 && objectArray[0] instanceof Object[] && ((Object[])objectArray[0]).length == 1 && ((Object[])objectArray[0])[0] == null) {
            objectArray = (Object[])objectArray[0];
        }
        Object object2 = clazz.getMethods();
        int n = ((Method[])object2).length;
        for (int i = 0; i < n; ++i) {
            Method method = ((Method[])object2)[i];
            if (!method.getName().equals(string) || !StaffExpansion182.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return method.invoke(object, objectArray);
        }
        for (object2 = clazz; object2 != null; object2 = ((Class)object2).getSuperclass()) {
            for (Method method : ((Class)object2).getDeclaredMethods()) {
                if (!method.getName().equals(string) || !StaffExpansion182.compatible(method.getParameterTypes(), objectArray)) continue;
                method.setAccessible(true);
                return method.invoke(object, objectArray);
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (objectArray == null) {
            objectArray = new Object[]{};
        }
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = StaffExpansion182.wrap(classArray[i])).isAssignableFrom(objectArray[i].getClass()))) continue;
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static String root(Throwable throwable) {
        while (throwable.getCause() != null) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        return Permissions197.execute(this, commandSender, command, string, stringArray);
    }

    private static final class Bal {
        final String name;
        final double money;

        Bal(String string, double d) {
            this.name = string;
            this.money = d;
        }
    }

    private static interface Info {
        public String get(Object var1);
    }

    private static interface Action {
        public void run(Object var1);
    }
}

