/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package onzesmp.plugin.managers;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.PlayerDataManager;
import org.bukkit.entity.Player;

public final class AntiCheatManager {
    private final OnzeSMP plugin;

    public AntiCheatManager(OnzeSMP onzeSMP, JailManager jailManager, PlayerDataManager playerDataManager) {
        this.plugin = onzeSMP;
    }

    public OnzeSMP plugin() {
        return this.plugin;
    }

    public boolean enabled() {
        return false;
    }

    public boolean shouldCheck(Player player) {
        return false;
    }

    public boolean isExempt(Player player) {
        return true;
    }

    public void exempt(Player player, long l) {
    }

    public void clear(Player player) {
    }

    public double flag(Player player, CheckType checkType, double d, String string) {
        return 0.0;
    }

    public boolean shouldSetback(Player player, CheckType checkType) {
        return false;
    }

    public double getViolation(UUID uUID, CheckType checkType) {
        return 0.0;
    }

    public double totalViolation(UUID uUID) {
        return 0.0;
    }

    public int totalFlags(UUID uUID) {
        return 0;
    }

    public Map<CheckType, Double> snapshot(UUID uUID) {
        return Collections.emptyMap();
    }

    public void reset(UUID uUID) {
    }

    public int confidencePercent(UUID uUID) {
        return 0;
    }

    public String suspectedChecks(UUID uUID) {
        return "Geen";
    }

    public String formatSummary(UUID uUID) {
        return "AntiCheat verwijderd";
    }

    public boolean toggleAlerts(Player player) {
        return false;
    }

    public boolean alertsEnabled(Player player) {
        return false;
    }

    public boolean startLook(Player player, Player player2) {
        return false;
    }

    public boolean stopLook(Player player) {
        return false;
    }

    public void handleQuit(Player player) {
    }

    public void reload() {
    }

    public void shutdown() {
    }

    public static enum CheckType {
        SPEED("Speed"),
        FLY("Fly"),
        STEP("Step"),
        REACH("Reach"),
        CPS("CPS"),
        FAST_PLACE("Fast Place"),
        FAST_BREAK("Fast Break"),
        KILLAURA("KillAura"),
        AIM_ASSIST("Aim Assist"),
        MULTI_AURA("Multi Aura"),
        INVALID_MOVEMENT("Invalid Movement"),
        HIGH_JUMP("High Jump"),
        GLIDE("Glide"),
        JESUS("Jesus"),
        SPIDER("Spider"),
        PHASE("Phase"),
        SCAFFOLD("Scaffold"),
        BOAT_FLY("Boat Fly"),
        VEHICLE_SPEED("Vehicle Speed"),
        TIMER("Timer"),
        BLINK("Blink"),
        NO_FALL("No Fall"),
        NO_SLOW("No Slow"),
        ANTI_KNOCKBACK("Anti Knockback"),
        NUKER("Nuker"),
        CLIENT_COMMAND("Client Command");

        private final String display;

        private CheckType(String string2) {
            this.display = string2;
        }

        public String display() {
            return this.display;
        }
    }
}

