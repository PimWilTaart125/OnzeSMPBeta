/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.expansion.PlaceholderExpansion
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 */
package onzesmp.plugin.extra;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import onzesmp.plugin.extra.AutoKeyAll164;
import onzesmp.plugin.extra.PlaceholderCore;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

public final class OnzeSMPPlaceholderExpansion
extends PlaceholderExpansion {
    private final Object plugin;

    public OnzeSMPPlaceholderExpansion(Object object) {
        this.plugin = object;
    }

    public static void tryRegister(Object object) {
        try {
            if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
                OnzeSMPPlaceholderExpansion.log(object, "PlaceholderAPI niet gevonden; OnzeSMP placeholders worden overgeslagen.");
                return;
            }
            OnzeSMPPlaceholderExpansion onzeSMPPlaceholderExpansion = new OnzeSMPPlaceholderExpansion(object);
            if (onzeSMPPlaceholderExpansion.register()) {
                OnzeSMPPlaceholderExpansion.log(object, "PlaceholderAPI gekoppeld: OnzeSMP expansion met " + PlaceholderCore.identifiers().length + " placeholders.");
            } else {
                OnzeSMPPlaceholderExpansion.log(object, "PlaceholderAPI kon de OnzeSMP expansion niet registreren.");
            }
        }
        catch (Throwable throwable) {
            OnzeSMPPlaceholderExpansion.log(object, "PlaceholderAPI registratie fout: " + throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage()));
        }
    }

    public String getIdentifier() {
        return "onzesmp";
    }

    public String getAuthor() {
        return "Deazlim";
    }

    public String getVersion() {
        return "1.13.47";
    }

    public boolean persist() {
        return true;
    }

    public String onRequest(OfflinePlayer offlinePlayer, String string) {
        return AutoKeyAll164.resolve(this.plugin, offlinePlayer, string);
    }

    private static void log(Object object, String string) {
        try {
            object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]).getClass().getMethod("info", String.class).invoke(object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]), string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

