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

import onzesmp.plugin.managers.JailAddonManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class JailMeCommand
implements CommandExecutor {
    private final JailManager jail;
    private final JailAddonManager addon;

    public JailMeCommand(JailManager jailManager, JailAddonManager jailAddonManager) {
        this.jail = jailManager;
        this.addon = jailAddonManager;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers kunnen /jailme gebruiken."));
            return true;
        }
        Player player = (Player)commandSender;
        if (this.jail.isJailed(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je zit al in jail."));
            return true;
        }
        if (!this.jail.isSetupComplete()) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("De jail is nog niet volledig ingesteld."));
            return true;
        }
        String string2 = "Jail testen via /jailme";
        this.addon.rememberReturnLocation(player);
        this.addon.recordReason(player.getUniqueId(), string2);
        if (!this.jail.jail(player, 180L, string2, player.getName())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Jail kon niet worden gestart."));
            return true;
        }
        MessageUtil.broadcast("\u00a7bOnzeSMP Jail \u00a78\u00bb \u00a7f" + player.getName() + " heeft /jailme gedaan, dus nu gaat die ook 3 minuten in jail XD");
        return true;
    }
}

