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
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class ClickMessageUtil {
    private ClickMessageUtil() {
    }

    public static void sendYesNo(Player player, String string, String string2, String string3) {
        Object object;
        LanguageManager languageManager = LanguageManager.getActive();
        if (languageManager != null) {
            languageManager.sendPluginMessage(player, string + "  Kies JA of NEE hieronder. Als de knoppen niet zichtbaar zijn: " + string2 + " / " + string3 + ".");
        } else {
            MessageUtil.send((CommandSender)player, MessageUtil.normal(string + "  Kies JA of NEE: " + string2 + " / " + string3 + "."));
        }
        String string4 = "JA";
        String string5 = "NEE";
        if (languageManager != null) {
            object = String.valueOf((Object)languageManager.getLanguage(player));
            if ("EN".equalsIgnoreCase((String)object)) {
                string4 = "YES";
                string5 = "NO";
            } else if ("DE".equalsIgnoreCase((String)object)) {
                string4 = "JA";
                string5 = "NEIN";
            } else if ("ES".equalsIgnoreCase((String)object)) {
                string4 = "SI";
                string5 = "NO";
            }
        }
        object = "{\"text\":\"\",\"extra\":[{\"text\":\"[" + ClickMessageUtil.escape(string4) + "]\",\"color\":\"green\",\"bold\":true,\"clickEvent\":{\"action\":\"run_command\",\"value\":\"" + ClickMessageUtil.escape(string2) + "\"},\"hoverEvent\":{\"action\":\"show_text\",\"contents\":\"Klik om JA te kiezen\"}},{\"text\":\"     \",\"color\":\"gray\"},{\"text\":\"[" + ClickMessageUtil.escape(string5) + "]\",\"color\":\"red\",\"bold\":true,\"clickEvent\":{\"action\":\"run_command\",\"value\":\"" + ClickMessageUtil.escape(string3) + "\"},\"hoverEvent\":{\"action\":\"show_text\",\"contents\":\"Klik om NEE te kiezen\"}}]}";
        try {
            boolean bl = Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)("minecraft:tellraw " + player.getName() + " " + (String)object));
            if (!bl) {
                Theme196.send(player, "\u00a7a[JA] \u00a77" + string2 + "   \u00a7c[NEE] \u00a77" + string3);
            }
        }
        catch (Throwable throwable) {
            Theme196.send(player, "\u00a7a[JA] \u00a77" + string2 + "   \u00a7c[NEE] \u00a77" + string3);
        }
    }

    private static String escape(String string) {
        if (string == null) {
            return "";
        }
        return string.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

