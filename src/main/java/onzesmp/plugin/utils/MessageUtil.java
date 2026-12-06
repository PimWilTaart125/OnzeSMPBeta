/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.utils;

import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class MessageUtil {
    private static final String AQUA = "\u00a7b";
    private static final String DARK_GRAY = "\u00a78";
    private static final String WHITE = "\u00a7f";
    private static final String GREEN = "\u00a7a";
    private static final String RED = "\u00a7c";
    private static final String GOLD = "\u00a76";
    private static volatile LanguageManager languageManager;

    private MessageUtil() {
    }

    public static void setLanguageManager(LanguageManager languageManager) {
        MessageUtil.languageManager = languageManager;
    }

    public static String prefix() {
        return "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f";
    }

    public static String normal(String string) {
        return MessageUtil.prefix() + WHITE + string;
    }

    public static String success(String string) {
        return MessageUtil.prefix() + "\u00a7a\u2714 \u00a7f" + string;
    }

    public static String error(String string) {
        return MessageUtil.prefix() + "\u00a7c\u2716 \u00a7f" + string;
    }

    public static String jail(String string) {
        return "\u00a7b\u00a7lOnzeSMP \u00a76Jail \u00a78\u00bb \u00a7f" + string;
    }

    public static String jailSuccess(String string) {
        return "\u00a7b\u00a7lOnzeSMP \u00a76Jail \u00a78\u00bb \u00a7a\u2714 \u00a7f" + string;
    }

    public static String jailError(String string) {
        return "\u00a7b\u00a7lOnzeSMP \u00a76Jail \u00a78\u00bb \u00a7c\u2716 \u00a7f" + string;
    }

    public static String white(String string) {
        return WHITE + string;
    }

    /*
     * Enabled aggressive block sorting
     */
    public static void send(CommandSender commandSender, String string) {
        LanguageManager languageManager = MessageUtil.languageManager;
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            if (languageManager != null) {
                languageManager.sendPluginMessage(player, string);
                return;
            }
        }
        Theme196.send(commandSender, string);
    }

    public static void broadcast(String string) {
        LanguageManager languageManager = MessageUtil.languageManager;
        if (languageManager != null) {
            languageManager.broadcastPluginMessage(string);
        } else {
            Bukkit.broadcastMessage((String)string);
        }
    }
}

