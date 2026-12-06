/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  net.milkbowl.vault.economy.EconomyResponse
 *  net.milkbowl.vault.economy.EconomyResponse$ResponseType
 *  org.bukkit.OfflinePlayer
 */
package onzesmp.plugin.hooks;

import java.util.List;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import onzesmp.plugin.managers.EconomyManager;
import org.bukkit.OfflinePlayer;

public final class VaultEconomyProvider
implements Economy {
    private final EconomyManager economy;

    public VaultEconomyProvider(EconomyManager economyManager) {
        this.economy = economyManager;
    }

    public boolean isEnabled() {
        return true;
    }

    public String getName() {
        return "OnzeSMPBeta Economy";
    }

    public boolean hasBankSupport() {
        return false;
    }

    public int fractionalDigits() {
        return 2;
    }

    public String format(double d) {
        return this.economy.formatMoney(d);
    }

    public String currencyNamePlural() {
        return "euro";
    }

    public String currencyNameSingular() {
        return "euro";
    }

    public boolean hasAccount(String string) {
        OfflinePlayer offlinePlayer = this.economy.resolve(string);
        return offlinePlayer != null;
    }

    public boolean hasAccount(OfflinePlayer offlinePlayer) {
        return offlinePlayer != null;
    }

    public boolean hasAccount(String string, String string2) {
        return this.hasAccount(string);
    }

    public boolean hasAccount(OfflinePlayer offlinePlayer, String string) {
        return this.hasAccount(offlinePlayer);
    }

    public double getBalance(String string) {
        OfflinePlayer offlinePlayer = this.economy.resolve(string);
        return offlinePlayer == null ? 0.0 : this.economy.getMoney(offlinePlayer);
    }

    public double getBalance(OfflinePlayer offlinePlayer) {
        return offlinePlayer == null ? 0.0 : this.economy.getMoney(offlinePlayer);
    }

    public double getBalance(String string, String string2) {
        return this.getBalance(string);
    }

    public double getBalance(OfflinePlayer offlinePlayer, String string) {
        return this.getBalance(offlinePlayer);
    }

    public boolean has(String string, double d) {
        return d >= 0.0 && this.getBalance(string) + 1.0E-6 >= d;
    }

    public boolean has(OfflinePlayer offlinePlayer, double d) {
        return d >= 0.0 && this.getBalance(offlinePlayer) + 1.0E-6 >= d;
    }

    public boolean has(String string, String string2, double d) {
        return this.has(string, d);
    }

    public boolean has(OfflinePlayer offlinePlayer, String string, double d) {
        return this.has(offlinePlayer, d);
    }

    public EconomyResponse withdrawPlayer(String string, double d) {
        OfflinePlayer offlinePlayer = this.economy.resolve(string);
        return this.withdraw(offlinePlayer, d);
    }

    public EconomyResponse withdrawPlayer(OfflinePlayer offlinePlayer, double d) {
        return this.withdraw(offlinePlayer, d);
    }

    public EconomyResponse withdrawPlayer(String string, String string2, double d) {
        return this.withdrawPlayer(string, d);
    }

    public EconomyResponse withdrawPlayer(OfflinePlayer offlinePlayer, String string, double d) {
        return this.withdrawPlayer(offlinePlayer, d);
    }

    public EconomyResponse depositPlayer(String string, double d) {
        OfflinePlayer offlinePlayer = this.economy.resolve(string);
        return this.deposit(offlinePlayer, d);
    }

    public EconomyResponse depositPlayer(OfflinePlayer offlinePlayer, double d) {
        return this.deposit(offlinePlayer, d);
    }

    public EconomyResponse depositPlayer(String string, String string2, double d) {
        return this.depositPlayer(string, d);
    }

    public EconomyResponse depositPlayer(OfflinePlayer offlinePlayer, String string, double d) {
        return this.depositPlayer(offlinePlayer, d);
    }

    public EconomyResponse createBank(String string, String string2) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse createBank(String string, OfflinePlayer offlinePlayer) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse deleteBank(String string) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse bankBalance(String string) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse bankHas(String string, double d) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse bankWithdraw(String string, double d) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse bankDeposit(String string, double d) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse isBankOwner(String string, String string2) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse isBankOwner(String string, OfflinePlayer offlinePlayer) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse isBankMember(String string, String string2) {
        return VaultEconomyProvider.notImplemented();
    }

    public EconomyResponse isBankMember(String string, OfflinePlayer offlinePlayer) {
        return VaultEconomyProvider.notImplemented();
    }

    public List<String> getBanks() {
        return List.of();
    }

    public boolean createPlayerAccount(String string) {
        OfflinePlayer offlinePlayer = this.economy.resolve(string);
        return this.createPlayerAccount(offlinePlayer);
    }

    public boolean createPlayerAccount(OfflinePlayer offlinePlayer) {
        if (offlinePlayer == null) {
            return false;
        }
        this.economy.ensureAccount(offlinePlayer);
        return true;
    }

    public boolean createPlayerAccount(String string, String string2) {
        return this.createPlayerAccount(string);
    }

    public boolean createPlayerAccount(OfflinePlayer offlinePlayer, String string) {
        return this.createPlayerAccount(offlinePlayer);
    }

    private EconomyResponse withdraw(OfflinePlayer offlinePlayer, double d) {
        if (offlinePlayer == null) {
            return VaultEconomyProvider.fail(d, 0.0, "Speler niet gevonden.");
        }
        if (d < 0.0 || !Double.isFinite(d)) {
            return VaultEconomyProvider.fail(d, this.economy.getMoney(offlinePlayer), "Ongeldig bedrag.");
        }
        if (!this.economy.withdraw(offlinePlayer, d)) {
            return VaultEconomyProvider.fail(d, this.economy.getMoney(offlinePlayer), "Onvoldoende saldo.");
        }
        return VaultEconomyProvider.ok(d, this.economy.getMoney(offlinePlayer));
    }

    private EconomyResponse deposit(OfflinePlayer offlinePlayer, double d) {
        if (offlinePlayer == null) {
            return VaultEconomyProvider.fail(d, 0.0, "Speler niet gevonden.");
        }
        if (d < 0.0 || !Double.isFinite(d)) {
            return VaultEconomyProvider.fail(d, this.economy.getMoney(offlinePlayer), "Ongeldig bedrag.");
        }
        return VaultEconomyProvider.ok(d, this.economy.deposit(offlinePlayer, d));
    }

    private static EconomyResponse ok(double d, double d2) {
        return new EconomyResponse(d, d2, EconomyResponse.ResponseType.SUCCESS, null);
    }

    private static EconomyResponse fail(double d, double d2, String string) {
        return new EconomyResponse(d, d2, EconomyResponse.ResponseType.FAILURE, string);
    }

    private static EconomyResponse notImplemented() {
        return new EconomyResponse(0.0, 0.0, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Banken worden niet ondersteund.");
    }
}

