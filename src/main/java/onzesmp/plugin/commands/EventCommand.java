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
import onzesmp.plugin.managers.EventManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class EventCommand
implements CommandExecutor,
TabCompleter {
    private final EventManager events;
    private final JailManager jail;

    public EventCommand(EventManager eventManager, JailManager jailManager) {
        this.events = eventManager;
        this.jail = jailManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        if (stringArray.length == 0) {
            this.status(commandSender);
            return true;
        }
        switch (string2 = stringArray[0].toLowerCase(Locale.ROOT)) {
            case "join": {
                if (!(commandSender instanceof Player)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen deelnemen."));
                    return true;
                }
                Player player = (Player)commandSender;
                if (this.jail.isJailed(player.getUniqueId())) {
                    MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je kunt niet deelnemen aan events terwijl je jailed bent."));
                    return true;
                }
                if (this.events.join(player)) break;
                MessageUtil.send((CommandSender)player, MessageUtil.error("Er is momenteel geen event."));
                break;
            }
            case "leave": {
                if (!(commandSender instanceof Player)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen een event verlaten."));
                    return true;
                }
                Player player = (Player)commandSender;
                if (this.events.leave(player)) break;
                MessageUtil.send((CommandSender)player, MessageUtil.error("Je doet niet mee aan een event."));
                break;
            }
            case "status": {
                this.status(commandSender);
                break;
            }
            case "setspawn": {
                if (!commandSender.hasPermission("onzesmp.event.admin")) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return true;
                }
                if (commandSender instanceof Player) {
                    Player player = (Player)commandSender;
                    this.events.setSpawn(player);
                    break;
                }
                MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen de event spawn instellen."));
                break;
            }
            case "start": {
                if (!commandSender.hasPermission("onzesmp.event.admin")) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return true;
                }
                if (stringArray.length < 2) {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik /event start <naam> [countdown-seconden]."));
                    return true;
                }
                int n = 10;
                if (stringArray.length >= 3) {
                    try {
                        n = Integer.parseInt(stringArray[2]);
                    }
                    catch (NumberFormatException numberFormatException) {
                        n = -1;
                    }
                }
                if (n < 1 || n > 300) {
                    MessageUtil.send(commandSender, MessageUtil.error("Event countdown moet tussen 1 en 300 seconden zijn."));
                    return true;
                }
                if (this.events.getSpawn() == null) {
                    MessageUtil.send(commandSender, MessageUtil.error("Stel eerst /event setspawn in."));
                    return true;
                }
                if (!this.events.start(stringArray[1], n)) {
                    MessageUtil.send(commandSender, MessageUtil.error("Er draait al een event of countdown."));
                    break;
                }
                MessageUtil.send(commandSender, MessageUtil.success("Event " + stringArray[1] + " geopend."));
                break;
            }
            case "stop": {
                if (!commandSender.hasPermission("onzesmp.event.admin")) {
                    MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
                    return true;
                }
                if (this.events.stop()) break;
                MessageUtil.send(commandSender, MessageUtil.error("Er draait geen event."));
                break;
            }
            default: {
                MessageUtil.send(commandSender, MessageUtil.error("Gebruik /event <join|leave|status|setspawn|start|stop>."));
            }
        }
        return true;
    }

    private void status(CommandSender commandSender) {
        if (!this.events.isActive()) {
            MessageUtil.send(commandSender, MessageUtil.normal("Er draait momenteel geen event."));
            return;
        }
        MessageUtil.send(commandSender, MessageUtil.normal("Event: \u00a7f" + this.events.getActiveName() + "\u00a77 | status: " + (this.events.isLive() ? "LIVE" : "COUNTDOWN") + " | deelnemers: " + this.events.participantCount()));
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1) {
            ArrayList<String> arrayList = new ArrayList<String>(List.of("join", "leave", "status"));
            if (commandSender.hasPermission("onzesmp.event.admin")) {
                arrayList.addAll(List.of("setspawn", "start", "stop"));
            }
            String string3 = stringArray[0].toLowerCase(Locale.ROOT);
            arrayList.removeIf(string2 -> !string2.startsWith(string3));
            return arrayList;
        }
        return List.of();
    }
}

