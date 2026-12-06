/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.lang.invoke.CallSite;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class ModerationManager {
    private final OnzeSMP plugin;
    private final DataFile data;

    public ModerationManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.data = new DataFile(onzeSMP, "moderation.yml");
    }

    private String root(UUID uUID) {
        return "players." + String.valueOf(uUID);
    }

    public OfflinePlayer resolve(String string) {
        Player player = Bukkit.getPlayer((String)string);
        return player != null ? player : Bukkit.getOfflinePlayer((String)string);
    }

    public void ban(OfflinePlayer offlinePlayer, long l, String string, String string2) {
        String string3 = this.root(offlinePlayer.getUniqueId()) + ".ban";
        this.data.get().set(string3 + ".active", (Object)true);
        this.data.get().set(string3 + ".until", (Object)(l <= 0L ? 0L : System.currentTimeMillis() + l * 1000L));
        this.data.get().set(string3 + ".reason", (Object)this.clean(string, "Geen reden opgegeven"));
        this.data.get().set(string3 + ".staff", (Object)this.clean(string2, "Console"));
        this.data.get().set(this.root(offlinePlayer.getUniqueId()) + ".name", (Object)offlinePlayer.getName());
        this.data.save();
        if (offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null) {
            offlinePlayer.getPlayer().kickPlayer(this.banMessage(offlinePlayer.getUniqueId()));
        }
    }

    public void unban(OfflinePlayer offlinePlayer) {
        this.data.get().set(this.root(offlinePlayer.getUniqueId()) + ".ban", null);
        this.data.save();
    }

    public boolean isBanned(UUID uUID) {
        String string = this.root(uUID) + ".ban";
        if (!this.data.get().getBoolean(string + ".active", false)) {
            return false;
        }
        long l = this.data.get().getLong(string + ".until", 0L);
        if (l > 0L && l <= System.currentTimeMillis()) {
            this.data.get().set(string, null);
            this.data.save();
            return false;
        }
        return true;
    }

    public String banMessage(UUID uUID) {
        LanguageManager languageManager;
        String string = this.root(uUID) + ".ban";
        String string2 = this.clean(this.data.get().getString(string + ".reason", "Geen reden opgegeven"), "Geen reden opgegeven");
        String string3 = this.clean(this.data.get().getString(string + ".staff", "Console"), "Console");
        long l = this.data.get().getLong(string + ".until", 0L);
        boolean bl = l == 0L;
        long l2 = bl ? 0L : Math.max(1L, (l - System.currentTimeMillis() + 999L) / 1000L);
        String string4 = this.plugin.getConfig().getString("moderation.discord", "https://discord.gg/3Q7C9tEP5s");
        if (string4 == null || string4.isBlank()) {
            string4 = "https://discord.gg/3Q7C9tEP5s";
        }
        if ((languageManager = LanguageManager.getActive()) != null) {
            return languageManager.localizeBanScreen(uUID, bl, string3, string2, l2, string4);
        }
        return "\u00a7b\u00a7lOnzeSMP\n\u00a7c\u00a7l" + (bl ? "PERMANENT GEBANNED!" : "TIJDELIJK GEBANNED!") + "\n\n\u00a7fReden: \u00a7e" + string2 + "\n\u00a7b" + string4;
    }

    public String kickMessage(UUID uUID, String string, String string2) {
        LanguageManager languageManager;
        String string3 = this.plugin.getConfig().getString("moderation.discord", "https://discord.gg/3Q7C9tEP5s");
        if (string3 == null || string3.isBlank()) {
            string3 = "https://discord.gg/3Q7C9tEP5s";
        }
        if ((languageManager = LanguageManager.getActive()) != null) {
            return languageManager.localizeKickScreen(uUID, this.clean(string, "Geen reden opgegeven"), this.clean(string2, "Console"), string3);
        }
        return "\u00a7b\u00a7lOnzeSMP\n\u00a76\u00a7lGEKICKT!\n\n\u00a7fReden: \u00a7e" + this.clean(string, "Geen reden opgegeven");
    }

    public void mute(OfflinePlayer offlinePlayer, long l, String string, String string2) {
        String string3 = this.root(offlinePlayer.getUniqueId()) + ".mute";
        this.data.get().set(string3 + ".active", (Object)true);
        this.data.get().set(string3 + ".until", (Object)(l <= 0L ? 0L : System.currentTimeMillis() + l * 1000L));
        this.data.get().set(string3 + ".reason", (Object)this.clean(string, "Geen reden opgegeven"));
        this.data.get().set(string3 + ".staff", (Object)this.clean(string2, "Console"));
        this.data.get().set(this.root(offlinePlayer.getUniqueId()) + ".name", (Object)offlinePlayer.getName());
        this.data.save();
    }

    public void unmute(OfflinePlayer offlinePlayer) {
        this.data.get().set(this.root(offlinePlayer.getUniqueId()) + ".mute", null);
        this.data.save();
    }

    public boolean isMuted(UUID uUID) {
        String string = this.root(uUID) + ".mute";
        if (!this.data.get().getBoolean(string + ".active", false)) {
            return false;
        }
        long l = this.data.get().getLong(string + ".until", 0L);
        if (l > 0L && l <= System.currentTimeMillis()) {
            this.data.get().set(string, null);
            this.data.save();
            return false;
        }
        return true;
    }

    public String muteInfo(UUID uUID) {
        String string = this.root(uUID) + ".mute";
        long l = this.data.get().getLong(string + ".until", 0L);
        String string2 = this.data.get().getString(string + ".reason", "Geen reden");
        return "\u00a7fReden: \u00a7e" + string2 + " \u00a78| \u00a7fDuur: \u00a7c" + (String)(l == 0L ? "permanent" : JailManager.formatDuration(Math.max(1L, (l - System.currentTimeMillis()) / 1000L)) + " resterend");
    }

    public void warn(OfflinePlayer offlinePlayer, String string, String string2) {
        String string3 = this.root(offlinePlayer.getUniqueId()) + ".warnings";
        ArrayList<String> arrayList = new ArrayList<String>(this.data.get().getStringList(string3));
        arrayList.add(System.currentTimeMillis() + "|" + this.clean(string2, "Console") + "|" + this.clean(string, "Geen reden opgegeven"));
        this.data.get().set(string3, (Object)arrayList);
        this.data.get().set(this.root(offlinePlayer.getUniqueId()) + ".name", (Object)offlinePlayer.getName());
        this.data.save();
    }

    public List<String> warnings(OfflinePlayer offlinePlayer) {
        return this.data.get().getStringList(this.root(offlinePlayer.getUniqueId()) + ".warnings");
    }

    private String clean(String string, String string2) {
        return string == null || string.isBlank() ? string2 : string;
    }
}

