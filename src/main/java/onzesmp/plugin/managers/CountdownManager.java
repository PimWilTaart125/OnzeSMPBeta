/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Sound
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class CountdownManager {
    private final OnzeSMP plugin;
    private BukkitTask task;
    private int remaining;
    private String message;
    private Runnable completion;

    public CountdownManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
    }

    public boolean start(int n, String string, Runnable runnable) {
        if (n < 1 || this.isRunning()) {
            return false;
        }
        this.remaining = n;
        this.message = string == null || string.isBlank() ? "Countdown" : string;
        this.completion = runnable;
        this.announce();
        this.task = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            --this.remaining;
            if (this.remaining <= 0) {
                this.finish();
                return;
            }
            if (this.remaining <= 5 || this.remaining == 10 || this.remaining == 15 || this.remaining == 30 || this.remaining == 60) {
                this.announce();
            }
        }, 20L, 20L);
        return true;
    }

    private void announce() {
        MessageUtil.broadcast(MessageUtil.normal(this.message + " begint over " + this.remaining + " seconde" + (this.remaining == 1 ? "" : "n") + "."));
        for (Player player : Bukkit.getOnlinePlayers()) {
            LanguageManager.getActive().sendTranslatedTitle(player, "\u00a7b" + this.remaining, "\u00a77" + this.message, 0, 25, 5);
            try {
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, this.remaining <= 3 ? 1.6f : 1.2f);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
    }

    private void finish() {
        BukkitTask bukkitTask = this.task;
        this.task = null;
        this.remaining = 0;
        if (bukkitTask != null) {
            bukkitTask.cancel();
        }
        MessageUtil.broadcast(MessageUtil.success(this.message + " is begonnen!"));
        for (Player player : Bukkit.getOnlinePlayers()) {
            LanguageManager.getActive().sendTranslatedTitle(player, "\u00a7aSTART!", "\u00a77" + this.message, 0, 35, 10);
            try {
                player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.1f);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
        Runnable runnable = this.completion;
        this.completion = null;
        if (runnable != null) {
            runnable.run();
        }
    }

    public void cancel() {
        if (this.task != null) {
            this.task.cancel();
        }
        this.task = null;
        this.remaining = 0;
        this.completion = null;
    }

    public boolean isRunning() {
        return this.task != null;
    }

    public int getRemaining() {
        return this.remaining;
    }

    public String getMessage() {
        return this.message;
    }

    public void shutdown() {
        this.cancel();
    }
}

