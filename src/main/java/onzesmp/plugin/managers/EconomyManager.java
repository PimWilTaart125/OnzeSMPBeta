/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class EconomyManager {
    private final OnzeSMP plugin;
    private final DataFile data;

    public EconomyManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.data = new DataFile(onzeSMP, "economy.yml");
    }

    public synchronized void ensureAccount(OfflinePlayer offlinePlayer) {
        if (offlinePlayer == null) {
            return;
        }
        String string = "accounts." + String.valueOf(offlinePlayer.getUniqueId());
        boolean bl = false;
        if (!this.data.get().contains(string + ".money")) {
            this.data.get().set(string + ".money", (Object)this.startMoney());
            bl = true;
        }
        if (!this.data.get().contains(string + ".gems")) {
            this.data.get().set(string + ".gems", (Object)this.startGems());
            bl = true;
        }
        String string2 = this.data.get().getString(string + ".name");
        if (offlinePlayer.getName() != null && !offlinePlayer.getName().equals(string2)) {
            this.data.get().set(string + ".name", (Object)offlinePlayer.getName());
            bl = true;
        }
        if (bl) {
            this.data.save();
        }
    }

    public synchronized boolean hasAccount(OfflinePlayer offlinePlayer) {
        if (offlinePlayer == null) {
            return false;
        }
        return this.data.get().contains("accounts." + String.valueOf(offlinePlayer.getUniqueId()));
    }

    public synchronized double getMoney(OfflinePlayer offlinePlayer) {
        if (offlinePlayer == null) {
            return 0.0;
        }
        this.ensureAccount(offlinePlayer);
        return EconomyManager.roundMoney(this.data.get().getDouble("accounts." + String.valueOf(offlinePlayer.getUniqueId()) + ".money", this.startMoney()));
    }

    public synchronized double setMoney(OfflinePlayer offlinePlayer, double d) {
        if (offlinePlayer == null) {
            return 0.0;
        }
        this.ensureAccount(offlinePlayer);
        double d2 = EconomyManager.roundMoney(Math.max(0.0, d));
        this.data.get().set("accounts." + String.valueOf(offlinePlayer.getUniqueId()) + ".money", (Object)d2);
        if (offlinePlayer.getName() != null) {
            this.data.get().set("accounts." + String.valueOf(offlinePlayer.getUniqueId()) + ".name", (Object)offlinePlayer.getName());
        }
        this.data.save();
        return d2;
    }

    public synchronized double deposit(OfflinePlayer offlinePlayer, double d) {
        if (offlinePlayer == null || !Double.isFinite(d) || d < 0.0) {
            return this.getMoney(offlinePlayer);
        }
        return this.setMoney(offlinePlayer, this.getMoney(offlinePlayer) + d);
    }

    public synchronized boolean withdraw(OfflinePlayer offlinePlayer, double d) {
        if (offlinePlayer == null || !Double.isFinite(d) || d < 0.0) {
            return false;
        }
        double d2 = this.getMoney(offlinePlayer);
        if (d2 + 1.0E-6 < d) {
            return false;
        }
        this.setMoney(offlinePlayer, d2 - d);
        return true;
    }

    public synchronized boolean transfer(OfflinePlayer offlinePlayer, OfflinePlayer offlinePlayer2, double d) {
        if (offlinePlayer == null || offlinePlayer2 == null || d <= 0.0 || !Double.isFinite(d)) {
            return false;
        }
        if (offlinePlayer.getUniqueId().equals(offlinePlayer2.getUniqueId())) {
            return false;
        }
        if (!this.withdraw(offlinePlayer, d)) {
            return false;
        }
        this.deposit(offlinePlayer2, d);
        return true;
    }

    public synchronized boolean transferGems(OfflinePlayer offlinePlayer, OfflinePlayer offlinePlayer2, long l) {
        if (offlinePlayer == null || offlinePlayer2 == null || l <= 0L) {
            return false;
        }
        if (offlinePlayer.getUniqueId().equals(offlinePlayer2.getUniqueId())) {
            return false;
        }
        if (!this.takeGems(offlinePlayer, l)) {
            return false;
        }
        this.addGems(offlinePlayer2, l);
        return true;
    }

    public synchronized long getGems(OfflinePlayer offlinePlayer) {
        if (offlinePlayer == null) {
            return 0L;
        }
        this.ensureAccount(offlinePlayer);
        return Math.max(0L, this.data.get().getLong("accounts." + String.valueOf(offlinePlayer.getUniqueId()) + ".gems", this.startGems()));
    }

    public synchronized long setGems(OfflinePlayer offlinePlayer, long l) {
        if (offlinePlayer == null) {
            return 0L;
        }
        this.ensureAccount(offlinePlayer);
        long l2 = Math.max(0L, l);
        this.data.get().set("accounts." + String.valueOf(offlinePlayer.getUniqueId()) + ".gems", (Object)l2);
        if (offlinePlayer.getName() != null) {
            this.data.get().set("accounts." + String.valueOf(offlinePlayer.getUniqueId()) + ".name", (Object)offlinePlayer.getName());
        }
        this.data.save();
        return l2;
    }

    public synchronized long addGems(OfflinePlayer offlinePlayer, long l) {
        long l2;
        if (offlinePlayer == null || l < 0L) {
            return this.getGems(offlinePlayer);
        }
        long l3 = this.getGems(offlinePlayer);
        try {
            l2 = Math.addExact(l3, l);
        }
        catch (ArithmeticException arithmeticException) {
            l2 = Long.MAX_VALUE;
        }
        return this.setGems(offlinePlayer, l2);
    }

    public synchronized boolean takeGems(OfflinePlayer offlinePlayer, long l) {
        if (offlinePlayer == null || l < 0L) {
            return false;
        }
        long l2 = this.getGems(offlinePlayer);
        if (l2 < l) {
            return false;
        }
        this.setGems(offlinePlayer, l2 - l);
        return true;
    }

    public synchronized OfflinePlayer resolve(String string) {
        if (string == null || string.isBlank()) {
            return null;
        }
        Player player = Bukkit.getPlayerExact((String)string);
        if (player != null) {
            return player;
        }
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("accounts");
        if (configurationSection != null) {
            for (String string2 : configurationSection.getKeys(false)) {
                String string3 = configurationSection.getString(string2 + ".name");
                if (string3 == null || !string3.equalsIgnoreCase(string)) continue;
                try {
                    return Bukkit.getOfflinePlayer((UUID)UUID.fromString(string2));
                }
                catch (IllegalArgumentException illegalArgumentException) {
                }
            }
        }
        return Bukkit.getOfflinePlayer((String)string);
    }

    public String formatMoney(double d) {
        String string = this.plugin.getConfig().getString("economy.currency-symbol", "\u20ac");
        DecimalFormatSymbols decimalFormatSymbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("nl-NL"));
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.00", decimalFormatSymbols);
        return string + decimalFormat.format(EconomyManager.roundMoney(d));
    }

    public String formatGems(long l) {
        NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.forLanguageTag("nl-NL"));
        return numberFormat.format(Math.max(0L, l)) + " Gems";
    }

    public void reload() {
        this.data.reload();
    }

    public void shutdown() {
    }

    private double startMoney() {
        return Math.max(0.0, this.plugin.getConfig().getDouble("economy.start-balance", 0.0));
    }

    private long startGems() {
        return Math.max(0L, this.plugin.getConfig().getLong("gems.start-balance", 0L));
    }

    private static double roundMoney(double d) {
        return (double)Math.round(d * 100.0) / 100.0;
    }
}

