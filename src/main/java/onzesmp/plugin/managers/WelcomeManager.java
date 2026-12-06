/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.EconomyManager;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.update.WelcomeLanguage193;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class WelcomeManager {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f";
    private final OnzeSMP plugin;
    private final EconomyManager economy;
    private final DataFile data;
    private final LinkedHashMap<UUID, JoinTarget> targets = new LinkedHashMap();

    public WelcomeManager(OnzeSMP onzeSMP, EconomyManager economyManager) {
        this.plugin = onzeSMP;
        this.economy = economyManager;
        this.data = new DataFile(onzeSMP, "welcome.yml");
    }

    public void joined(Player player, boolean bl) {
        WelcomeLanguage193.beforeJoin(this, player);
        long l = System.currentTimeMillis() + this.plugin.getConfig().getLong("welcome.window-seconds", 90L) * 1000L;
        this.targets.put(player.getUniqueId(), new JoinTarget(player.getUniqueId(), player.getName(), bl, l));
        this.cleanup();
        if (bl) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u00a7l\u2726 DIT IS JE EERSTE KEER! \u00a7fWelkom \u00a7b" + player.getName() + "\u00a7f op OnzeSMP.");
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Begin met \u00a7b/kit\u00a77, \u00a7b/rtp\u00a77, \u00a7b/warps \u00a77en lees \u00a7b/rules\u00a77.");
        } else {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7b\u00a7l\u21a9 WELKOM TERUG! \u00a7f" + player.getName() + "\u00a77, je hebt hier al eerder gespeeld.");
        }
        for (Player player2 : Bukkit.getOnlinePlayers()) {
            if (player2.getUniqueId().equals(player.getUniqueId())) continue;
            if (bl) {
                Theme196.send(player2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7d\u00a7l\u2726 NIEUWE SPELER \u2726 \u00a7f" + player.getName() + " \u00a77speelt voor het \u00a7a\u00a7lALLEREERST\u00a77 op OnzeSMP!");
                Theme196.send(player2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Typ \u00a7b/welkom \u00a77of \u00a7bwelkom \u00a77in de chat om de nieuwe speler te verwelkomen.");
                continue;
            }
            Theme196.send(player2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7b\u00a7l\u21a9 WELKOM TERUG \u00a7f" + player.getName() + " \u00a77is weer online \u00a78(\u00a77geen nieuwe speler\u00a78)\u00a77.");
        }
    }

    public boolean handleChat(Player player, String string) {
        String string2;
        String string3 = string2 = string == null ? "" : string.trim().toLowerCase(Locale.ROOT);
        if (!(string2.equals("welkom") || string2.equals("welcome") || string2.equals("wb"))) {
            return false;
        }
        return this.welcomeLatest(player);
    }

    public boolean welcomeLatest(Player player) {
        this.cleanup();
        ArrayList<JoinTarget> arrayList = new ArrayList<JoinTarget>(this.targets.values());
        Collections.reverse(arrayList);
        for (JoinTarget joinTarget : arrayList) {
            if (joinTarget.uuid.equals(player.getUniqueId()) || System.currentTimeMillis() > joinTarget.expires || Bukkit.getPlayer((UUID)joinTarget.uuid) == null) continue;
            return this.reward(player, joinTarget);
        }
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7cEr is nu niemand om te verwelkomen.");
        return false;
    }

    private boolean reward(Player player, JoinTarget joinTarget) {
        String string = "rewarded." + String.valueOf(joinTarget.uuid) + "." + String.valueOf(player.getUniqueId());
        if (this.data.get().getBoolean(string, false)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a77Je hebt \u00a7f" + joinTarget.name + " \u00a77deze joinsessie al verwelkomd. Je krijgt \u00e9\u00e9n beloning per joinsessie.");
            return true;
        }
        Player player2 = Bukkit.getPlayer((UUID)joinTarget.uuid);
        if (player2 == null) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDie speler is alweer offline.");
            return false;
        }
        double d = joinTarget.firstTime ? this.plugin.getConfig().getDouble("welcome.new-player.money", 100.0) : this.plugin.getConfig().getDouble("welcome.returning-player.money", 10.0);
        long l = joinTarget.firstTime ? this.plugin.getConfig().getLong("welcome.new-player.gems", 10L) : this.plugin.getConfig().getLong("welcome.returning-player.gems", 5L);
        this.economy.deposit((OfflinePlayer)player, d);
        this.economy.addGems((OfflinePlayer)player, l);
        this.data.get().set(string, (Object)true);
        this.data.save();
        if (joinTarget.firstTime) {
            Theme196.send(player2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7a" + player.getName() + " \u00a7fheeft jou als \u00a7dnieuwe speler \u00a7fverwelkomd! \u2764");
        } else {
            Theme196.send(player2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7b" + player.getName() + " \u00a7fzei welkom terug! \u2764");
        }
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u00a7aWelkom gegeven aan \u00a7f" + joinTarget.name + "\u00a7a. Reward: \u00a7f\u20ac" + this.economy.formatMoney(d) + " \u00a7aen \u00a7d" + l + " Gems\u00a7a.");
        return true;
    }

    private void cleanup() {
        long l = System.currentTimeMillis();
        this.targets.entrySet().removeIf(entry -> ((JoinTarget)entry.getValue()).expires < l);
    }

    private record JoinTarget(UUID uuid, String name, boolean firstTime, long expires) {
    }
}

