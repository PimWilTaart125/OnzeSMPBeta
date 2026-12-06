/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.commands;

import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.SpawnManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SpawnCommands
implements CommandExecutor {
    private final SpawnManager spawn;
    private final BackManager back;
    private final JailManager jail;

    public SpawnCommands(SpawnManager spawnManager, BackManager backManager, JailManager jailManager) {
        this.spawn = spawnManager;
        this.back = backManager;
        this.jail = jailManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen dit gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        switch (command.getName().toLowerCase()) {
            case "setspawn": {
                if (!player.hasPermission("onzesmp.setspawn")) {
                    MessageUtil.send((CommandSender)player, MessageUtil.error("Geen toestemming."));
                    return true;
                }
                this.spawn.setSpawn(player);
                break;
            }
            case "spawn": {
                if (this.jail.isJailed(player.getUniqueId())) {
                    MessageUtil.send((CommandSender)player, MessageUtil.jailError("/spawn is geblokkeerd tijdens jail."));
                    return true;
                }
                this.spawn.teleport(player, true);
                break;
            }
            case "spawnjoin": {
                this.spawn.toggleSpawnJoin(player);
                break;
            }
            case "back": {
                if (this.jail.isJailed(player.getUniqueId())) {
                    MessageUtil.send((CommandSender)player, MessageUtil.jailError("/back is geblokkeerd tijdens jail."));
                    return true;
                }
                this.back.back(player);
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }
}

