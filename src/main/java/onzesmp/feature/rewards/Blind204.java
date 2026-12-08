package onzesmp.feature.rewards;

import static onzesmp.feature.rewards.Season1Features.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Single wall-clock deadline shared by all players, including reconnects. */
public final class Blind204 {
    static final String[] TYPES = {"BLINDNESS", "DARKNESS"};
    static final int DURATION = 200, AMPLIFIER = 1;
    static final long INFINITE = -1L;
    static final Properties state = new Properties();
    static Path file;
    static Object plugin;
    static long end;
    static String text = "OnzeSMP";
    static boolean ready;
    static final Set<UUID> warned = new HashSet<>();

    public static void install(Object p) throws Throwable {
        plugin = p;
        file = ((File) invoke(p, "getDataFolder")).toPath().resolve("blind204.properties");
        if (Files.exists(file))
            try (InputStream in = Files.newInputStream(file)) {
                state.load(in);
            }
        end = Long.parseLong(state.getProperty("end", "0"));
        text = state.getProperty("text", text);
        ready = true;
        registerCommand("blind", Blind204::command);
        registerCommand("unblind", (s, a) -> {
            if (!perm(s, "onzesmp.admin")) {
                msg(s, "§cGeen toestemming.");
                return true;
            }
            if (a.length != 1 || !a[0].equalsIgnoreCase("all")) {
                msg(s, "§e/unblind all");
                return true;
            }
            finish(false);
            msg(s, "§bDe blind-countdown is gestopt.");
            return true;
        });
        event("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", false, e -> {
            Object player = invoke(e, "getPlayer");
            refresh(player);
            schedule(1, () -> {
                try {
                    if (invokeBoolean(player, "isOnline")) refresh(player);
                } catch (Throwable t) {
                    report(player, t);
                }
            });
        });
        event("org.bukkit.event.player.PlayerRespawnEvent", "MONITOR", false, e -> {
            Object player = invoke(e, "getPlayer");
            schedule(1, () -> {
                try {
                    if (invokeBoolean(player, "isOnline")) refresh(player);
                } catch (Throwable t) {
                    report(player, t);
                }
            });
        });
        event("org.bukkit.event.entity.EntityPotionEffectEvent", "HIGHEST", false, e -> {
            if (!active() || !isPlayer(invoke(e, "getEntity"))) return;
            Object old = invoke(e, "getOldEffect");
            if (old == null || invoke(e, "getNewEffect") != null) return;
            if (!"MILK".equals(String.valueOf(invoke(e, "getCause")))) return;
            for (String name : TYPES) if (type(name).equals(invoke(old, "getType"))) invoke(e, "setCancelled", true);
        });
        event("org.bukkit.event.server.PluginDisableEvent", "MONITOR", false, e -> {
            if (invoke(e, "getPlugin") != plugin) return;
            // Persisted deadline remains for a server restart. Remove online effects now.
            for (Object player : Opening203.online())
                try {
                    cleanup(player);
                } catch (Throwable t) {
                    report(player, t);
                }
            ready = false;
        });
        Object scheduler = invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler");
        invoke(scheduler, "runTaskTimer", p, (Runnable) Blind204::tick, 1L, 20L);
        tick();
    }

    public static boolean active() {
        return ready && (end == INFINITE || end > System.currentTimeMillis());
    }

    static long seconds(long deadline, long now) {
        return Math.max(0L, (deadline - now + 999L) / 1000L);
    }

    static long remaining(long now) {
        return end == INFINITE ? INFINITE : seconds(end, now);
    }

    static String display(long seconds) {
        return seconds == INFINITE
                ? "INF"
                : String.format(Locale.ROOT, "%02d:%02d:%02d", seconds / 3600, (seconds % 3600) / 60, seconds % 60);
    }

    static List<String> pages(String label) {
        if (label.equals("OnzeSMP Seizoen 1 begint over")) return List.of("OnzeSMP");
        List<String> result = new ArrayList<>();
        String current = "";
        for (String word : label.trim().split("\\s+")) {
            if (!current.isEmpty() && (current + " " + word).codePointCount(0, (current + " " + word).length()) <= 12) {
                current += " " + word;
                continue;
            }
            if (!current.isEmpty()) {
                result.add(current);
                current = "";
            }
            while (word.codePointCount(0, word.length()) > 12) {
                int at = word.offsetByCodePoints(0, 12);
                result.add(word.substring(0, at));
                word = word.substring(at);
            }
            current = word;
        }
        if (!current.isEmpty()) result.add(current);
        return result.isEmpty() ? List.of("OnzeSMP") : result;
    }

    static String title(long now) {
        List<String> list = pages(text);
        long fallback = end == INFINITE ? now : end - 60000L;
        long start;
        try {
            start = Long.parseLong(state.getProperty("start", Long.toString(fallback)));
        } catch (NumberFormatException ex) {
            start = fallback;
        }
        return list.get((int) ((Math.max(0, now - start) / 3000) % list.size()));
    }

    static Object type(String name) throws Throwable {
        return Class.forName("org.bukkit.potion.PotionEffectType")
                .getField(name)
                .get(null);
    }

    static boolean command(Object s, String[] a) throws Throwable {
        if (!perm(s, "onzesmp.admin")) {
            msg(s, "§cGeen toestemming.");
            return true;
        }
        if (!ready) {
            msg(s, "§cDe blind-countdown is niet beschikbaar.");
            return true;
        }
        if (a.length == 1 && a[0].equalsIgnoreCase("status")) {
            msg(
                    s,
                    active()
                            ? "§bResterend: §f" + display(remaining(System.currentTimeMillis()))
                                    + (end == INFINITE ? " §7(tot /unblind all)" : "")
                            : "§7Er is geen blind-countdown actief.");
            for (Object p : Opening203.online()) {
                StringBuilder row = new StringBuilder("§f" + name(p) + ": ");
                for (String n : TYPES)
                    row.append(n).append(invoke(p, "getPotionEffect", type(n)) == null ? " §cUIT §f" : " §aAAN §f");
                msg(s, row.toString());
            }
            msg(s, "§7AAN bevestigt het servereffect, niet de clientweergave.");
            return true;
        }
        if (a.length < 1 || !a[0].equalsIgnoreCase("all")) {
            msg(s, "§e/blind all [seconden|inf] [tekst] §7of §e/unblind all");
            return true;
        }
        if (active()) {
            msg(s, "§eEr loopt al een countdown. Gebruik /unblind all om die eerst te stoppen.");
            return true;
        }
        boolean infinite = a.length >= 2
                && (a[1].equalsIgnoreCase("inf")
                        || a[1].equalsIgnoreCase("infinite")
                        || a[1].equalsIgnoreCase("oneindig"));
        long duration = 60L;
        if (a.length >= 2 && !infinite)
            try {
                duration = Long.parseLong(a[1]);
            } catch (NumberFormatException ex) {
                duration = 0L;
            }
        if (!infinite && duration < 1L) {
            msg(s, "§cGebruik minimaal 1 seconde, of gebruik 'inf' voor oneindig.");
            return true;
        }
        String label = a.length > 2 ? String.join(" ", Arrays.copyOfRange(a, 2, a.length)) : "OnzeSMP";
        if (label.length() > 64 || label.chars().anyMatch(c -> Character.isISOControl(c) || c == '§')) {
            msg(s, "§cGebruik maximaal 64 tekens zonder opmaak- of controletekens.");
            return true;
        }
        if (end != 0) finish(false);
        long now = System.currentTimeMillis();
        if (!infinite && duration > (Long.MAX_VALUE - now) / 1000L) {
            msg(s, "§cDie duur is te groot voor de serverklok.");
            return true;
        }
        long deadline = infinite ? INFINITE : now + duration * 1000L;
        Properties previous = new Properties();
        previous.putAll(state);
        state.setProperty("end", Long.toString(deadline));
        state.setProperty("text", label);
        state.setProperty("start", Long.toString(now));
        try {
            save();
        } catch (IOException ex) {
            state.clear();
            state.putAll(previous);
            throw ex;
        }
        end = deadline;
        text = label;
        warned.clear();
        Opening203.countdownGeneration++;
        tick();
        msg(
                s,
                infinite
                        ? "§bBlind-countdown gestart voor iedereen: §fINF§b. Gebruik §f/unblind all §bom hem te stoppen."
                        : "§bBlind-countdown gestart voor iedereen: §f" + display(duration)
                                + "§b. Nieuwe joiners doen automatisch mee.");
        return true;
    }

    static void save() throws IOException {
        Opening203.atomic(file, state);
    }

    static void tick() {
        if (!ready) return;
        try {
            if (end != 0 && !active()) {
                finish(true);
                return;
            }
            for (Object player : Opening203.online())
                try {
                    refresh(player);
                } catch (Throwable t) {
                    report(player, t);
                }
        } catch (Throwable t) {
            log("Blind-countdown: " + t);
        }
    }

    static void refresh(Object player) throws Throwable {
        if (!active()) {
            cleanup(player);
            return;
        }
        String id = uuid(player).toString();
        List<String> apply = new ArrayList<>();
        List<String> newlyOwned = new ArrayList<>();
        for (String name : TYPES) {
            Object existing = invoke(player, "getPotionEffect", type(name));
            String key = "owned." + id + "." + name;
            // Leave pre-existing and externally replaced effects untouched.
            if (existing == null || (state.containsKey(key) && ours(existing))) {
                apply.add(name);
                if (!state.containsKey(key)) {
                    state.setProperty(key, "true");
                    newlyOwned.add(key);
                }
            }
        }
        if (!newlyOwned.isEmpty())
            try {
                save();
            } catch (IOException ex) {
                for (String key : newlyOwned) state.remove(key);
                throw ex;
            }
        for (String name : apply) {
            Object before = invoke(player, "getPotionEffect", type(name));
            if (before != null && ours(before) && ((Number) invoke(before, "getDuration")).intValue() > 100) continue;
            Object effect = Class.forName("org.bukkit.potion.PotionEffect")
                    .getConstructor(
                            Class.forName("org.bukkit.potion.PotionEffectType"),
                            int.class,
                            int.class,
                            boolean.class,
                            boolean.class,
                            boolean.class)
                    .newInstance(type(name), DURATION, AMPLIFIER, true, false, false);
            if (!invokeBoolean(player, "addPotionEffect", effect)) {
                Object current = invoke(player, "getPotionEffect", type(name));
                if (current == null || !ours(current))
                    throw new IllegalStateException("Effect " + name + " werd geweigerd");
            }
        }
        long remaining = remaining(System.currentTimeMillis());
        invoke(player, "sendTitle", "§b" + title(System.currentTimeMillis()), "§f§l" + display(remaining), 0, 30, 0);
    }

    static boolean ours(Object effect) throws Throwable {
        int duration = ((Number) invoke(effect, "getDuration")).intValue();
        return ((Number) invoke(effect, "getAmplifier")).intValue() == AMPLIFIER
                && duration >= 0
                && duration <= DURATION
                && invokeBoolean(effect, "isAmbient")
                && !invokeBoolean(effect, "hasParticles")
                && !invokeBoolean(effect, "hasIcon");
    }

    static void cleanup(Object player) throws Throwable {
        String id = uuid(player).toString();
        List<String> removed = new ArrayList<>();
        for (String name : TYPES) {
            String key = "owned." + id + "." + name;
            if (!state.containsKey(key)) continue;
            Object current = invoke(player, "getPotionEffect", type(name));
            if (current != null && ours(current)) {
                invoke(player, "removePotionEffect", type(name));
                Object after = invoke(player, "getPotionEffect", type(name));
                if (after != null && ours(after))
                    throw new IllegalStateException("Een andere plugin blokkeert het verwijderen van " + name);
            }
            state.remove(key);
            removed.add(key);
        }
        if (!removed.isEmpty()) {
            try {
                save();
            } catch (IOException ex) {
                for (String key : removed) state.setProperty(key, "true");
                throw ex;
            }
            invoke(player, "resetTitle");
        }
    }

    static void finish(boolean natural) throws Throwable {
        // Stop in memory even if disk storage fails: players must be able to see.
        end = 0;
        state.setProperty("end", "0");
        IOException error = null;
        try {
            save();
        } catch (IOException ex) {
            error = ex;
        }
        for (Object player : Opening203.online()) {
            try {
                cleanup(player);
                invoke(player, "resetTitle");
                if (natural) {
                    invoke(player, "sendTitle", "§bOnzeSMP", "§fWelkom bij Seizoen 1!", 10, 80, 20);
                    invoke(player, "playSound", invoke(player, "getLocation"), "ui.toast.challenge_complete", 0.7f, 1f);
                }
            } catch (Throwable t) {
                report(player, t);
            }
        }
        if (error != null) throw error;
    }

    static void report(Object p, Throwable t) {
        try {
            if (warned.add(uuid(p))) log("Blind-effect bij " + name(p) + ": " + t);
        } catch (Throwable ignored) {
            log("Blind-effect: " + t);
        }
    }
}
