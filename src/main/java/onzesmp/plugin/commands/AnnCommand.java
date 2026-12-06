/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Sound
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.commands;

import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class AnnCommand
implements CommandExecutor {
    private final JavaPlugin plugin;

    public AnnCommand(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        Sound sound;
        if (!commandSender.hasPermission("onzesmp.ann")) {
            MessageUtil.send(commandSender, MessageUtil.error("Geen toestemming."));
            return true;
        }
        if (stringArray.length == 0) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /ann <bericht>."));
            return true;
        }
        String string2 = String.join((CharSequence)" ", stringArray);
        MessageUtil.broadcast(MessageUtil.prefix() + "\u00a7f" + string2);
        try {
            sound = Sound.valueOf((String)this.plugin.getConfig().getString("announcement.sound", "ENTITY_PLAYER_LEVELUP"));
        }
        catch (Exception exception) {
            sound = Sound.ENTITY_PLAYER_LEVELUP;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            LanguageManager.getActive().sendTranslatedTitle(player, "\u00a7bOnzeSMP", "\u00a7f" + string2, 10, 60, 10);
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
        return true;
    }
}

