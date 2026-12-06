/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.managers;

import java.util.Locale;
import onzesmp.plugin.hooks.LuckPermsHook;
import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ChatManager {
    private final JavaPlugin plugin;
    private final LuckPermsHook luckPerms;
    private final PlayerDataManager playerData;

    public ChatManager(JavaPlugin javaPlugin, LuckPermsHook luckPermsHook, PlayerDataManager playerDataManager) {
        this.plugin = javaPlugin;
        this.luckPerms = luckPermsHook;
        this.playerData = playerDataManager;
    }

    public Mode getMode(Player player) {
        String string = this.playerData.getChatMode(player.getUniqueId());
        try {
            Mode mode = Mode.valueOf(string.toUpperCase(Locale.ROOT));
            if (mode == Mode.STAFF && !this.canUseStaffChat(player)) {
                this.playerData.setChatMode(player.getUniqueId(), Mode.GLOBAL.name());
                return Mode.GLOBAL;
            }
            return mode;
        }
        catch (IllegalArgumentException illegalArgumentException) {
            this.playerData.setChatMode(player.getUniqueId(), Mode.GLOBAL.name());
            return Mode.GLOBAL;
        }
    }

    public void setGlobal(Player player) {
        this.playerData.setChatMode(player.getUniqueId(), Mode.GLOBAL.name());
        MessageUtil.send((CommandSender)player, MessageUtil.success("Chatmodus \u00a78\u2022 \u00a7b\u00a7lGLOBAL \u00a78| \u00a7fIedereen op de server ziet je berichten."));
    }

    public void setNear(Player player) {
        this.playerData.setChatMode(player.getUniqueId(), Mode.NEAR.name());
        MessageUtil.send((CommandSender)player, MessageUtil.success("Chatmodus \u00a78\u2022 \u00a7e\u00a7lNEAR \u00a78| \u00a7fAlleen spelers dichtbij zien je berichten."));
    }

    public void toggleStaff(Player player) {
        if (!this.canUseStaffChat(player)) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt geen toestemming voor staffchat."));
            return;
        }
        if (this.getMode(player) == Mode.STAFF) {
            this.playerData.setChatMode(player.getUniqueId(), Mode.GLOBAL.name());
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Staffchat \u00a7cUIT \u00a78\u2022 \u00a7b\u00a7lGLOBAL \u00a7fis weer actief."));
        } else {
            this.playerData.setChatMode(player.getUniqueId(), Mode.STAFF.name());
            MessageUtil.send((CommandSender)player, MessageUtil.success("Chatmodus \u00a78\u2022 \u00a7d\u00a7lSTAFF \u00a78| \u00a7fAlleen staff ziet je berichten."));
        }
    }

    public boolean canUseStaffChat(Player player) {
        return player.isOp() || player.hasPermission("onzesmp.staffchat") || this.luckPerms.isInAnyGroup(player, this.plugin.getConfig().getStringList("staff-chat.groups"));
    }

    public double nearRadius() {
        return this.plugin.getConfig().getDouble("near-chat.radius", 100.0);
    }

    public static enum Mode {
        GLOBAL,
        NEAR,
        STAFF;

    }
}

