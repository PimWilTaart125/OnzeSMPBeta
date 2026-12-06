/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class ClaimCommand
implements CommandExecutor,
TabCompleter {
    private final ClaimManager m;

    public ClaimCommand(ClaimManager claimManager) {
        this.m = claimManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers."));
            return true;
        }
        Player player = (Player)commandSender;
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("claim")) {
            if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("cancel")) {
                this.m.cancelSelection(player);
                return true;
            }
            if (stringArray.length > 0) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /claim of /claim cancel."));
                return true;
            }
            this.m.beginSelection(player);
            return true;
        }
        if (string2.equals("unclaim")) {
            MessageUtil.send((CommandSender)player, this.m.unclaim(player) ? MessageUtil.success("Claim verwijderd.") : MessageUtil.error("Je staat niet in je eigen claim."));
            return true;
        }
        if (string2.equals("trust") || string2.equals("untrust")) {
            if (stringArray.length != 1) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /" + string2 + " <speler>."));
                return true;
            }
            boolean bl = this.m.trust(player, stringArray[0], string2.equals("trust"));
            MessageUtil.send((CommandSender)player, bl ? MessageUtil.success(stringArray[0] + (string2.equals("trust") ? " is vertrouwd in deze claim." : " is niet meer vertrouwd in deze claim.")) : MessageUtil.error("Je moet in je eigen claim staan."));
            return true;
        }
        if (string2.equals("claims")) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Je hebt " + this.m.count(player.getUniqueId()) + " claim(s)."));
            return true;
        }
        if (string2.equals("claiminfo")) {
            String string3 = this.m.info(player.getLocation());
            MessageUtil.send((CommandSender)player, string3 == null ? MessageUtil.normal("Je staat niet in een claim.") : MessageUtil.normal(string3));
            return true;
        }
        if (string2.equals("claimsettings")) {
            boolean bl;
            if (stringArray.length != 2) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /claimsettings <mobs|explosions> <protect|allow>."));
                return true;
            }
            boolean bl2 = stringArray[1].equalsIgnoreCase("protect") || stringArray[1].equalsIgnoreCase("deny") || stringArray[1].equalsIgnoreCase("aan");
            boolean bl3 = bl = stringArray[1].equalsIgnoreCase("allow") || stringArray[1].equalsIgnoreCase("uit");
            if (!bl2 && !bl) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik protect of allow."));
                return true;
            }
            MessageUtil.send((CommandSender)player, this.m.setOption(player, stringArray[0].toLowerCase(Locale.ROOT), bl2) ? MessageUtil.success("Claim-instelling aangepast.") : MessageUtil.error("Je moet in je eigen claim staan."));
            return true;
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("claim") && stringArray.length == 1) {
            return this.starts(List.of("cancel"), stringArray[0]);
        }
        if (string2.equals("claimsettings")) {
            if (stringArray.length == 1) {
                return this.starts(List.of("mobs", "explosions"), stringArray[0]);
            }
            if (stringArray.length == 2) {
                return this.starts(List.of("protect", "allow"), stringArray[1]);
            }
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

