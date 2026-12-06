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

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import onzesmp.plugin.managers.SpawnProtectManager;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class SpawnProtectCommand
implements CommandExecutor,
TabCompleter {
    private final SpawnProtectManager m;

    public SpawnProtectCommand(SpawnProtectManager spawnProtectManager) {
        this.m = spawnProtectManager;
    }

    private boolean allowed(CommandSender commandSender) {
        Player player;
        return commandSender.isOp() || commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.spawnprot.admin") || commandSender instanceof Player && this.m.canAdmin(player = (Player)commandSender);
    }

    private boolean delete() {
        try {
            Field field = SpawnProtectManager.class.getDeclaredField("data");
            field.setAccessible(true);
            DataFile dataFile = (DataFile)field.get(this.m);
            dataFile.get().set("region", null);
            dataFile.get().set("environment", null);
            dataFile.save();
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.resetPlayerTime();
                player.resetPlayerWeather();
            }
            return true;
        }
        catch (Exception exception) {
            return false;
        }
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (!this.allowed(commandSender)) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (string2.equals("setspawnprot")) {
            if (!(commandSender instanceof Player)) {
                MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen SpawnProtect instellen."));
                return true;
            }
            Player player = (Player)commandSender;
            if (stringArray.length == 0) {
                this.m.beginSetup(player);
                return true;
            }
            if (stringArray.length == 1 && (stringArray[0].equalsIgnoreCase("delete") || stringArray[0].equalsIgnoreCase("verwijder"))) {
                MessageUtil.send((CommandSender)player, this.delete() ? MessageUtil.success("SpawnProtect is verwijderd.") : MessageUtil.error("SpawnProtect kon niet worden verwijderd."));
                return true;
            }
            if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("cancel")) {
                this.m.cancelSetup(player);
                return true;
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("hoek")) {
                try {
                    int n = Integer.parseInt(stringArray[1]);
                    if (n != 1 && n != 2) {
                        throw new Exception();
                    }
                    this.m.confirmCorner(player, n);
                }
                catch (Exception exception) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /setspawnprot hoek 1 of /setspawnprot hoek 2."));
                }
                return true;
            }
            if (stringArray.length == 1 && (stringArray[0].equalsIgnoreCase("ja") || stringArray[0].equalsIgnoreCase("nee"))) {
                this.m.answerWizard(player, stringArray[0].equalsIgnoreCase("ja"));
                return true;
            }
            MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /setspawnprot, /setspawnprot hoek <1|2>, /setspawnprot ja|nee of /setspawnprot delete."));
            return true;
        }
        if (string2.equals("spawnprot")) {
            if (stringArray.length == 0) {
                MessageUtil.send(commandSender, MessageUtil.normal("Gebruik /spawnprot <setup|list|flag|delete>."));
                return true;
            }
            String string3 = stringArray[0].toLowerCase(Locale.ROOT);
            if (string3.equals("delete") || string3.equals("verwijder")) {
                MessageUtil.send(commandSender, this.delete() ? MessageUtil.success("SpawnProtect is verwijderd.") : MessageUtil.error("SpawnProtect kon niet worden verwijderd."));
                return true;
            }
            if (string3.equals("setup")) {
                if (commandSender instanceof Player) {
                    Player player = (Player)commandSender;
                    this.m.beginSetup(player);
                }
                return true;
            }
            if (string3.equals("list")) {
                MessageUtil.send(commandSender, MessageUtil.normal(this.m.describe()));
                return true;
            }
            if (string3.equals("flag")) {
                boolean bl;
                if (stringArray.length < 3) {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /spawnprot flag <flag> <allow|deny|toggle>."));
                    return true;
                }
                String string4 = stringArray[1].toLowerCase(Locale.ROOT);
                if (!this.m.flags().contains(string4)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Onbekende flag."));
                    return true;
                }
                String string5 = stringArray[2].toLowerCase(Locale.ROOT);
                if (string5.equals("allow") || string5.equals("on") || string5.equals("true")) {
                    bl = true;
                } else if (string5.equals("deny") || string5.equals("off") || string5.equals("false")) {
                    bl = false;
                } else if (string5.equals("toggle")) {
                    bl = !this.m.allowed(string4);
                } else {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik allow, deny of toggle."));
                    return true;
                }
                this.m.setAllowed(string4, bl);
                MessageUtil.send(commandSender, MessageUtil.success("SpawnProtect " + string4 + " = " + (bl ? "TOEGESTAAN" : "GEBLOKKEERD")));
                return true;
            }
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (command.getName().equalsIgnoreCase("setspawnprot")) {
            if (stringArray.length == 1) {
                return List.of("hoek", "ja", "nee", "delete", "cancel");
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("hoek")) {
                return List.of("1", "2");
            }
        } else {
            if (stringArray.length == 1) {
                return List.of("setup", "list", "flag", "delete");
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("flag")) {
                return this.m.flags();
            }
            if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("flag")) {
                return List.of("allow", "deny", "toggle");
            }
        }
        return List.of();
    }
}

