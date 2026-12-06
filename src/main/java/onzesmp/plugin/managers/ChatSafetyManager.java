/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.managers;

import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class ChatSafetyManager {
    private final OnzeSMP plugin;
    private final Map<UUID, Long> lastMessageAt = new ConcurrentHashMap<UUID, Long>();
    private final Map<UUID, String> lastNormalized = new ConcurrentHashMap<UUID, String>();
    private final Map<UUID, Long> lastNormalizedAt = new ConcurrentHashMap<UUID, Long>();
    private final Map<UUID, Deque<Long>> recentMessages = new ConcurrentHashMap<UUID, Deque<Long>>();
    private final Map<UUID, Deque<Long>> violations = new ConcurrentHashMap<UUID, Deque<Long>>();
    private final Map<UUID, Long> blockedUntil = new ConcurrentHashMap<UUID, Long>();

    public ChatSafetyManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
    }

    public boolean enabled() {
        return this.plugin.getConfig().getBoolean("chat-safe.enabled", true);
    }

    public CheckResult check(Player player, String string) {
        int n;
        int n2;
        if (!this.enabled() || player == null || player.isOp() || player.hasPermission("onzesmp.chatsafe.bypass") || player.hasPermission("onzesmp.admin")) {
            return CheckResult.allow();
        }
        String string2 = string == null ? "" : string.trim();
        UUID uUID2 = player.getUniqueId();
        long l = System.currentTimeMillis();
        long l2 = this.blockedUntil.getOrDefault(uUID2, 0L);
        if (l2 > l) {
            return CheckResult.block("Je chat is tijdelijk geblokkeerd. Wacht nog " + Math.max(1L, (l2 - l + 999L) / 1000L) + " seconden.");
        }
        int n3 = Math.max(20, this.plugin.getConfig().getInt("chat-safe.max-length", 200));
        if (string2.length() > n3) {
            return this.violate(player, "Je bericht is te lang. Maximum is " + n3 + " tekens.", l);
        }
        long l3 = Math.max(0L, this.plugin.getConfig().getLong("chat-safe.min-delay-ms", 900L));
        long l4 = this.lastMessageAt.getOrDefault(uUID2, 0L);
        if (l4 > 0L && l - l4 < l3) {
            return this.violate(player, "Je stuurt te snel achter elkaar. Wacht heel even.", l);
        }
        Deque deque = this.recentMessages.computeIfAbsent(uUID2, uUID -> new ConcurrentLinkedDeque());
        long l5 = Math.max(1000L, this.plugin.getConfig().getLong("chat-safe.burst-window-ms", 10000L));
        while (!deque.isEmpty() && l - (Long)deque.peekFirst() > l5) {
            deque.pollFirst();
        }
        int n4 = Math.max(2, this.plugin.getConfig().getInt("chat-safe.max-messages-per-window", 6));
        if (deque.size() >= n4) {
            return this.violate(player, "Je stuurt te veel berichten kort achter elkaar. Wacht een paar seconden.", l);
        }
        String string3 = this.normalize(string2);
        long l6 = Math.max(1000L, this.plugin.getConfig().getLong("chat-safe.duplicate-window-ms", 30000L));
        if (!string3.isEmpty() && string3.equals(this.lastNormalized.get(uUID2)) && l - this.lastNormalizedAt.getOrDefault(uUID2, 0L) <= l6) {
            return this.violate(player, "Dat bericht lijkt op je vorige bericht. Wacht even of verander de tekst.", l);
        }
        int n5 = Math.max(1, this.plugin.getConfig().getInt("chat-safe.caps-min-letters", 6));
        double d = this.plugin.getConfig().getDouble("chat-safe.max-caps-ratio", 0.7);
        int n6 = 0;
        int n7 = 0;
        for (n2 = 0; n2 < string2.length(); ++n2) {
            n = string2.charAt(n2);
            if (!Character.isLetter((char)n)) continue;
            ++n6;
            if (!Character.isUpperCase((char)n)) continue;
            ++n7;
        }
        if (n6 >= n5 && n6 > 0 && (double)n7 / (double)n6 > d) {
            return this.violate(player, "Gebruik iets minder hoofdletters in je bericht.", l);
        }
        n2 = Math.max(3, this.plugin.getConfig().getInt("chat-safe.max-repeated-character", 6));
        if (this.hasRepeatedCharacter(string2, n2 + 1)) {
            return this.violate(player, "Gebruik minder van hetzelfde teken achter elkaar.", l);
        }
        n = Math.max(2, this.plugin.getConfig().getInt("chat-safe.max-repeated-word", 4));
        if (this.hasRepeatedWord(string2, n + 1)) {
            return this.violate(player, "Herhaal hetzelfde woord niet zo vaak in \u00e9\u00e9n bericht.", l);
        }
        this.lastMessageAt.put(uUID2, l);
        this.lastNormalized.put(uUID2, string3);
        this.lastNormalizedAt.put(uUID2, l);
        deque.addLast(l);
        return CheckResult.allow();
    }

    private CheckResult violate(Player player, String string, long l) {
        UUID uUID2 = player.getUniqueId();
        Deque deque = this.violations.computeIfAbsent(uUID2, uUID -> new ConcurrentLinkedDeque());
        long l2 = Math.max(5000L, this.plugin.getConfig().getLong("chat-safe.violation-window-ms", 60000L));
        while (!deque.isEmpty() && l - (Long)deque.peekFirst() > l2) {
            deque.pollFirst();
        }
        deque.addLast(l);
        int n = Math.max(2, this.plugin.getConfig().getInt("chat-safe.temp-block-after-violations", 3));
        if (deque.size() >= n) {
            long l3 = Math.max(3L, this.plugin.getConfig().getLong("chat-safe.temp-block-seconds", 10L));
            this.blockedUntil.put(uUID2, l + l3 * 1000L);
            deque.clear();
            this.notifyStaff(player, "Chat Safe heeft " + player.getName() + " tijdelijk " + l3 + "s geblokkeerd wegens spam/caps/herhaling.");
            return CheckResult.block(string + " Je chat is nu " + l3 + " seconden tijdelijk geblokkeerd.");
        }
        return CheckResult.block(string);
    }

    private void notifyStaff(Player player, String string) {
        this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> {
            for (Player staff : Bukkit.getOnlinePlayers()) {
                if (!player.isOp() && !player.hasPermission("onzesmp.staffchat") && !player.hasPermission("onzesmp.chatsafe.alerts") && !player.hasPermission("onzesmp.admin")) continue;
                MessageUtil.send((CommandSender)player, MessageUtil.normal("Chat Safe \u00bb " + string));
            }
        });
    }

    private String normalize(String string) {
        return string.toLowerCase(Locale.ROOT).replaceAll("\u00a7[0-9a-fk-or]", "").replaceAll("[^a-z0-9]+", " ").trim().replaceAll("\\s+", " ");
    }

    private boolean hasRepeatedCharacter(String string, int n) {
        int n2 = 1;
        char c = '\u0000';
        for (int i = 0; i < string.length(); ++i) {
            char c2 = Character.toLowerCase(string.charAt(i));
            if (Character.isWhitespace(c2)) {
                n2 = 1;
                c = c2;
                continue;
            }
            if (c2 == c) {
                if (++n2 >= n) {
                    return true;
                }
            } else {
                n2 = 1;
            }
            c = c2;
        }
        return false;
    }

    private boolean hasRepeatedWord(String string, int n) {
        String[] stringArray = this.normalize(string).split(" ");
        String string2 = "";
        int n2 = 0;
        for (String string3 : stringArray) {
            if (string3.isEmpty()) continue;
            if (string3.equals(string2)) {
                ++n2;
            } else {
                string2 = string3;
                n2 = 1;
            }
            if (n2 < n) continue;
            return true;
        }
        return false;
    }

    public String status() {
        return "enabled=" + this.enabled() + ", minDelay=" + this.plugin.getConfig().getLong("chat-safe.min-delay-ms", 900L) + "ms, burst=" + this.plugin.getConfig().getInt("chat-safe.max-messages-per-window", 6) + "/" + this.plugin.getConfig().getLong("chat-safe.burst-window-ms", 10000L) + "ms, caps=" + (int)(this.plugin.getConfig().getDouble("chat-safe.max-caps-ratio", 0.7) * 100.0) + "%";
    }

    public static final class CheckResult {
        public final boolean allowed;
        public final String reason;

        private CheckResult(boolean bl, String string) {
            this.allowed = bl;
            this.reason = string;
        }

        public static CheckResult allow() {
            return new CheckResult(true, null);
        }

        public static CheckResult block(String string) {
            return new CheckResult(false, string);
        }
    }
}

