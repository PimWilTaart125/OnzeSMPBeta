/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.util.Locale;
import java.util.Random;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.EconomyManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class ChatMinigameManager {
    private final OnzeSMP plugin;
    private final EconomyManager economy;
    private final Random random = new Random();
    private BukkitTask nextTask;
    private BukkitTask timeoutTask;
    private Question active;
    private boolean shuttingDown;

    public ChatMinigameManager(OnzeSMP onzeSMP, EconomyManager economyManager) {
        this.plugin = onzeSMP;
        this.economy = economyManager;
        this.scheduleNext();
    }

    public synchronized boolean startNow() {
        if (!this.enabled() || this.active != null) {
            return false;
        }
        ChatMinigameManager.cancelTask(this.nextTask);
        this.nextTask = null;
        this.active = this.generateQuestion();
        MessageUtil.broadcast("\u00a7bOnzeSMP Chat Event \u00a78\u00bb \u00a7f" + this.active.prompt);
        MessageUtil.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fChat Event \u00a78\u2022 \u00a7aMakkelijke vraag! \u00a77Typ alleen het antwoord. \u00a7eDe eerste juiste speler wint \u20ac10 - \u20ac1000!");
        long l = this.plugin.getConfig().getLong("chat-minigames.answer-time-seconds", 30L);
        this.timeoutTask = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, this::timeout, Math.max(1L, l) * 20L);
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean handleAnswer(Player player, String string) {
        double d;
        double d2;
        ChatMinigameManager chatMinigameManager = this;
        synchronized (chatMinigameManager) {
            Question question = this.active;
            if (question == null || string == null || !question.answer.equalsIgnoreCase(string.trim())) {
                return false;
            }
            d2 = Math.max(0.0, (double)(System.nanoTime() - question.startedNanos) / 1.0E9);
            double d3 = this.plugin.getConfig().getDouble("chat-minigames.max-reward", 1000.0);
            double d4 = this.plugin.getConfig().getDouble("chat-minigames.min-reward", 10.0);
            double d5 = Math.max(2.0, this.plugin.getConfig().getDouble("chat-minigames.answer-time-seconds", 30.0));
            double d6 = Math.max(0.0, Math.min(1.0, (d2 - 1.0) / Math.max(1.0, d5 - 1.0)));
            d = (double)Math.round((d3 - (d3 - d4) * d6) * 100.0) / 100.0;
            d = Math.max(d4, Math.min(d3, d));
            this.active = null;
            ChatMinigameManager.cancelTask(this.timeoutTask);
            this.timeoutTask = null;
        }
        double d7 = d;
        double d8 = d2;
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> {
            this.economy.deposit((OfflinePlayer)player, d7);
            MessageUtil.broadcast("\u00a7bOnzeSMP Chat Event \u00a78\u00bb \u00a7a" + player.getName() + " \u00a7fwas als eerste goed in \u00a7e" + String.format(Locale.US, "%.2f", d8) + "s\u00a7f en wint \u00a7a" + this.economy.formatMoney(d7) + "\u00a7f!");
            this.scheduleNext();
        });
        return true;
    }

    public synchronized boolean stopCurrent() {
        if (this.active == null) {
            return false;
        }
        this.active = null;
        ChatMinigameManager.cancelTask(this.timeoutTask);
        this.timeoutTask = null;
        this.scheduleNext();
        return true;
    }

    public synchronized String status() {
        return this.active == null ? "Geen actieve chatgame. Volgende wordt automatisch gepland." : "Actief: " + this.active.prompt;
    }

    public synchronized void reload() {
        ChatMinigameManager.cancelTask(this.nextTask);
        ChatMinigameManager.cancelTask(this.timeoutTask);
        this.timeoutTask = null;
        this.nextTask = null;
        this.active = null;
        this.shuttingDown = false;
        this.scheduleNext();
    }

    public synchronized void shutdown() {
        this.shuttingDown = true;
        ChatMinigameManager.cancelTask(this.nextTask);
        ChatMinigameManager.cancelTask(this.timeoutTask);
        this.timeoutTask = null;
        this.nextTask = null;
        this.active = null;
    }

    private synchronized void timeout() {
        if (this.active == null) {
            return;
        }
        Question question = this.active;
        this.active = null;
        this.timeoutTask = null;
        MessageUtil.broadcast("\u00a7bOnzeSMP Chat Event \u00a78\u00bb \u00a7cTijd voorbij! \u00a77Het goede antwoord was \u00a7f" + question.answer + "\u00a77.");
        this.scheduleNext();
    }

    private synchronized void scheduleNext() {
        if (this.shuttingDown || !this.enabled()) {
            return;
        }
        ChatMinigameManager.cancelTask(this.nextTask);
        int n = Math.max(1, this.plugin.getConfig().getInt("chat-minigames.min-delay-minutes", 5));
        int n2 = Math.max(n, this.plugin.getConfig().getInt("chat-minigames.max-delay-minutes", 10));
        int n3 = n + this.random.nextInt(n2 - n + 1);
        this.nextTask = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, this::startNow, (long)n3 * 60L * 20L);
    }

    private Question generateQuestion() {
        int n = this.random.nextInt(4);
        String string;
        String string2 = switch (n) {
            case 0 -> {
                int var4_2 = 1 + this.random.nextInt(15);
                int var5_10 = 5 + this.random.nextInt(10);
                string = "Reken uit: " + var4_2 + " + " + var5_10 + " = ?";
                yield String.valueOf(var4_2 + var5_10);
            }
            case 1 -> {
                int var4_3 = 10 + this.random.nextInt(21);
                int var5_11 = 1 + this.random.nextInt(10);
                string = "Reken uit: " + var4_3 + " - " + var5_11 + " = ?";
                yield String.valueOf(var4_3 - var5_11);
            }
            case 2 -> {
                int var4_4 = 2 + this.random.nextInt(5);
                int var5_12 = 2 + this.random.nextInt(5);
                string = "Reken uit: " + var4_4 + " \u00d7 " + var5_12 + " = ?";
                yield String.valueOf(var4_4 * var5_12);
            }
            case 3 -> {
                int var4_5 = 2 + this.random.nextInt(5);
                int var5_13 = 2 + this.random.nextInt(5);
                int var6_17 = var4_5 * var5_13;
                string = "Reken uit: " + var6_17 + " \u00f7 " + var4_5 + " = ?";
                yield String.valueOf(var5_13);
            }
            case 4 -> {
                int var4_6 = 1 + this.random.nextInt(5);
                int var5_14 = this.random.nextInt(32);
                string = var4_6 + " volledige stacks + " + var5_14 + " items. Hoeveel items zijn dat?";
                yield String.valueOf(var4_6 * 64 + var5_14);
            }
            case 5 -> {
                int var4_7 = 2 + this.random.nextInt(14);
                string = "Minecraft-logica: " + var4_7 + " logs worden allemaal planks. Hoeveel planks krijg je?";
                yield String.valueOf(var4_7 * 4);
            }
            case 6 -> {
                int var4_8 = 2 + this.random.nextInt(11);
                string = "Minecraft-logica: " + var4_8 + " iron blocks. Hoeveel iron ingots zijn dat?";
                yield String.valueOf(var4_8 * 9);
            }
            default -> {
                int var4_9 = 1 + this.random.nextInt(5);
                string = "Minecraft-logica: " + var4_9 + " gewone chests. Hoeveel inventory-slots samen?";
                yield String.valueOf(var4_9 * 27);
            }
        };
        return new Question(string, string2, System.nanoTime());
    }

    private boolean enabled() {
        return this.plugin.getConfig().getBoolean("chat-minigames.enabled", true);
    }

    private static void cancelTask(BukkitTask bukkitTask) {
        if (bukkitTask != null) {
            bukkitTask.cancel();
        }
    }

    private record Question(String prompt, String answer, long startedNanos) {
    }
}

