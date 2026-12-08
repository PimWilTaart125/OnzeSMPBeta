package onzesmp.feature.rewards;

import static onzesmp.feature.rewards.Season1Features.*;

import java.io.*;
import java.lang.reflect.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import onzesmp.plugin.update.DuelStore203;

/** Opening controls; no inventory replacement, permanent global freeze flag. */
public final class Opening203 {
    static Object plugin;
    static Path file;
    static final Properties state = new Properties();
    public static boolean ready, freezeAll, adminTeleport;
    static Object oldFreeze, oldUnfreeze;
    static int countdownGeneration;
    static boolean dirty;

    public static void install(Object p) throws Throwable {
        plugin = p;
        file = ((File) invoke(p, "getDataFolder")).toPath().resolve("opening203.properties");
        if (Files.exists(file))
            try (InputStream in = Files.newInputStream(file)) {
                state.load(in);
            }
        freezeAll = Boolean.parseBoolean(state.getProperty("freeze-all", "false"));
        ready = true;
        Object scheduler = invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler");
        invoke(
                scheduler,
                "runTaskTimer",
                p,
                (Runnable) () -> {
                    if (dirty)
                        try {
                            save();
                            dirty = false;
                        } catch (IOException ex) {
                            log("Questvoortgang opslaan mislukt: " + ex);
                        }
                },
                100L,
                100L);
        oldFreeze = invoke(invoke(p, "getCommand", "freeze"), "getExecutor");
        oldUnfreeze = invoke(invoke(p, "getCommand", "unfreeze"), "getExecutor");
        registerCommand("freeze", (s, a) -> freezeCommand(s, a, true));
        registerCommand("unfreeze", (s, a) -> freezeCommand(s, a, false));
        registerCommand("seizoen", Opening203::season);
        registerCommand("spawnall", (s, a) -> spawnAll(s));
        registerCommand("dagelijks", Opening203::daily);
        // Retain the existing dailybonus/streak system; its aliases stay separate.
        event("org.bukkit.event.player.PlayerMoveEvent", "HIGHEST", false, Opening203::move);
        event("org.bukkit.event.player.PlayerTeleportEvent", "HIGHEST", false, e -> {
            if (frozen(invoke(e, "getPlayer")) && !adminTeleport) invoke(e, "setCancelled", true);
        });
        event("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", false, e -> {
            Object player = invoke(e, "getPlayer");
            if (freezeAll) {
                invoke(player, "leaveVehicle");
                msg(
                        player,
                        "§bDe opening wordt voorbereid. Je bent tijdelijk bevroren; rondkijken en chatten kan wel.");
            }
        });
        event("org.bukkit.event.player.PlayerCommandPreprocessEvent", "HIGHEST", false, e -> {
            Object player = invoke(e, "getPlayer");
            if (frozen(player) && !perm(player, "onzesmp.admin")) {
                invoke(e, "setCancelled", true);
                msg(player, "§bWacht op de opening. Commands zijn tijdelijk geblokkeerd.");
            }
        });
        for (String name : List.of("BlockBreakEvent", "BlockPlaceEvent"))
            event("org.bukkit.event.block." + name, "HIGHEST", false, e -> {
                if (frozen(invoke(e, "getPlayer"))) invoke(e, "setCancelled", true);
            });
        for (String name : List.of(
                "PlayerInteractEvent", "PlayerInteractEntityEvent", "PlayerDropItemEvent", "PlayerSwapHandItemsEvent"))
            event("org.bukkit.event.player." + name, "HIGHEST", false, e -> {
                if (frozen(invoke(e, "getPlayer"))) invoke(e, "setCancelled", true);
            });
        for (String name : List.of("InventoryClickEvent", "InventoryDragEvent"))
            event("org.bukkit.event.inventory." + name, "HIGHEST", false, e -> {
                if (frozen(invoke(e, "getWhoClicked"))) invoke(e, "setCancelled", true);
            });
        event("org.bukkit.event.entity.EntityPickupItemEvent", "HIGHEST", false, e -> {
            if (frozen(invoke(e, "getEntity"))) invoke(e, "setCancelled", true);
        });
        event("org.bukkit.event.entity.EntityDamageEvent", "HIGHEST", false, e -> {
            if (frozen(invoke(e, "getEntity"))) invoke(e, "setCancelled", true);
            if (Class.forName("org.bukkit.event.entity.EntityDamageByEntityEvent")
                    .isInstance(e)) {
                Object attacker = invoke(e, "getDamager");
                if (Class.forName("org.bukkit.entity.Projectile").isInstance(attacker))
                    attacker = invoke(attacker, "getShooter");
                if (attacker != null && frozen(attacker)) invoke(e, "setCancelled", true);
            }
        });
        event("org.bukkit.event.entity.FoodLevelChangeEvent", "HIGHEST", false, e -> {
            if (frozen(invoke(e, "getEntity"))) invoke(e, "setCancelled", true);
        });
        event("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", false, e -> {
            if (dirty) {
                save();
                dirty = false;
            }
        });
        event("org.bukkit.event.server.PluginDisableEvent", "MONITOR", false, e -> {
            if (invoke(e, "getPlugin") == plugin) {
                if (dirty) save();
                countdownGeneration++;
                freezeAll = false;
                ready = false;
            }
        });
        Blind204.install(p);
        DuelStore203.install(p);
    }

    public static List<Object> online() throws Throwable {
        return elements(invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers"));
    }

    public static boolean frozen(Object p) {
        return freezeAll && isPlayer(p);
    }

    static void move(Object e) throws Throwable {
        Object p = invoke(e, "getPlayer");
        if (!frozen(p)) return;
        // Teleports are handled separately to allow /spawnall.
        if (Class.forName("org.bukkit.event.player.PlayerTeleportEvent").isInstance(e)) return;
        Object from = invoke(e, "getFrom"), to = invoke(e, "getTo");
        if (to == null) return;
        boolean changed = !Objects.equals(invoke(from, "getWorld"), invoke(to, "getWorld"));
        for (String axis : List.of("getX", "getY", "getZ"))
            changed |= !Objects.equals(invoke(from, axis), invoke(to, axis));
        if (changed) {
            Object stop = invoke(from, "clone");
            invoke(stop, "setYaw", invoke(to, "getYaw"));
            invoke(stop, "setPitch", invoke(to, "getPitch"));
            invoke(e, "setTo", stop);
        }
    }

    static boolean freezeCommand(Object s, String[] a, boolean enabled) throws Throwable {
        if (a.length == 1 && a[0].equalsIgnoreCase("all")) {
            if (!perm(s, "onzesmp.admin")) {
                msg(s, "§cAlleen beheerders mogen iedereen bevriezen.");
                return true;
            }
            if (!ready) {
                msg(s, "§cOpslag is niet beschikbaar.");
                return true;
            }
            boolean previous = freezeAll;
            state.setProperty("freeze-all", Boolean.toString(enabled));
            try {
                save();
            } catch (IOException ex) {
                state.setProperty("freeze-all", Boolean.toString(previous));
                throw ex;
            }
            freezeAll = enabled;
            if (enabled)
                for (Object p : online()) {
                    invoke(p, "leaveVehicle");
                    invoke(p, "closeInventory");
                }
            broadcast(
                    enabled
                            ? "§bOnzeSMP §8» §fIedereen is bevroren voor de opening, ook nieuwe spelers."
                            : "§bOnzeSMP §8» §aIedereen mag weer bewegen!");
            return true;
        }
        Object cmd = invoke(plugin, "getCommand", enabled ? "freeze" : "unfreeze");
        return invokeBoolean(
                enabled ? oldFreeze : oldUnfreeze, "onCommand", s, cmd, enabled ? "freeze" : "unfreeze", a);
    }

    static boolean season(Object s, String[] a) throws Throwable {
        if (!perm(s, "onzesmp.admin")) {
            msg(s, "§cGeen toestemming.");
            return true;
        }
        if (Blind204.active()) {
            msg(s, "§eDe blind-countdown loopt. Gebruik eerst /unblind all als je die wilt onderbreken.");
            return true;
        }
        if (a.length == 2 && a[0].equalsIgnoreCase("start") && a[1].equals("1")) {
            countdownGeneration++;
            announce();
            msg(s, "§7Freeze blijft ongewijzigd. Gebruik /unfreeze all om te openen.");
            return true;
        }
        if (a.length == 2 && a[0].equalsIgnoreCase("aftellen")) {
            int seconds;
            try {
                seconds = Integer.parseInt(a[1]);
            } catch (NumberFormatException ex) {
                seconds = 0;
            }
            if (seconds < 1 || seconds > 60) {
                msg(s, "§cKies 1 tot 60 seconden.");
                return true;
            }
            int generation = ++countdownGeneration;
            tick(seconds, generation);
            return true;
        }
        if (a.length == 1 && a[0].equalsIgnoreCase("stop")) {
            countdownGeneration++;
            msg(s, "§bAftelling gestopt. Freeze blijft ongewijzigd.");
            return true;
        }
        msg(s, "§b/seizoen start 1 §7| §b/seizoen aftellen <1-60> §7| §b/seizoen stop");
        return true;
    }

    static void tick(int left, int generation) {
        if (generation != countdownGeneration) return;
        try {
            if (left == 0) {
                announce();
                return;
            }
            for (Object p : online()) invoke(p, "sendTitle", "§b§l" + left, "§fOnzeSMP Seizoen 1 begint zo!", 0, 25, 0);
            schedule(20, () -> tick(left - 1, generation));
        } catch (Throwable t) {
            countdownGeneration++;
            log("Aftelling gestopt: " + t);
        }
    }

    static void announce() throws Throwable {
        for (Object p : online()) {
            invoke(p, "sendTitle", "§b§lWelkom bij OnzeSMP", "§f§lSeizoen 1!", 10, 100, 20);
            invoke(p, "playSound", invoke(p, "getLocation"), "ui.toast.challenge_complete", 0.7f, 1.0f);
        }
        broadcast("§b§lWelkom bij OnzeSMP Seizoen 1!");
    }

    static boolean spawnAll(Object s) throws Throwable {
        if (!perm(s, "onzesmp.admin")) {
            msg(s, "§cGeen toestemming.");
            return true;
        }
        Object executor = invoke(invoke(plugin, "getCommand", "spawn"), "getExecutor");
        Object manager = field(executor, "spawn");
        Object spawn = manager == null ? null : invoke(manager, "getSpawn");
        if (spawn == null) {
            msg(s, "§cGeen spawn ingesteld. Gebruik eerst /setspawn.");
            return true;
        }
        if (invoke(spawn, "getWorld") == null) {
            msg(s, "§cDe spawnwereld is niet geladen.");
            return true;
        }
        int ok = 0, failed = 0;
        adminTeleport = true;
        try {
            for (Object p : online()) {
                try {
                    invoke(p, "leaveVehicle");
                    if (invokeBoolean(p, "teleport", spawn)) {
                        invoke(p, "setFallDistance", 0f);
                        ok++;
                    } else failed++;
                } catch (Throwable t) {
                    failed++;
                    log("Spawnall voor " + name(p) + ": " + t);
                }
            }
        } finally {
            adminTeleport = false;
        }
        msg(s, "§bNaar spawn: §f" + ok + "§b spelers. Mislukt/geblokkeerd: §f" + failed + "§b.");
        return true;
    }

    static void save() throws IOException {
        atomic(file, state);
    }

    static String questKey(Object p, String type) throws Throwable {
        return "quest." + uuid(p) + "." + type;
    }

    static long day() {
        return Math.floorDiv(System.currentTimeMillis(), 86_400_000L);
    }

    static void quest(Object p, String type, int target, double money, long claims) throws Throwable {
        if (!ready || frozen(p) || !String.valueOf(invoke(p, "getGameMode")).equals("SURVIVAL")) return;
        String key = questKey(p, type);
        if (state.containsKey(key + ".pending")) return;
        if (!Long.toString(day()).equals(state.getProperty(key + ".day"))) {
            state.setProperty(key + ".day", Long.toString(day()));
            state.setProperty(key + ".count", "0");
            state.remove(key + ".done");
        }
        if (state.containsKey(key + ".done")) return;
        int count = Math.min(target, Integer.parseInt(state.getProperty(key + ".count", "0")) + 1);
        state.setProperty(key + ".count", Integer.toString(count));
        dirty = true;
        if (count < target) return;
        state.setProperty(key + ".pending", Long.toString(day()));
        try {
            save();
        } catch (IOException ex) {
            state.remove(key + ".pending");
            throw ex;
        }
        try {
            reward(p, money, claims);
            state.setProperty(key + ".done", "true");
            state.remove(key + ".pending");
            try {
                save();
            } catch (IOException ex) {
                state.setProperty(key + ".pending", Long.toString(day()));
                throw ex;
            }
            msg(p, "§bDagopdracht voltooid! §a€" + (int) money + " en " + claims + " claimblokken.");
        } catch (Throwable t) {
            state.setProperty(key + ".pending", Long.toString(day()));
            log("Questuitbetaling controleren: " + key + " " + t);
            msg(p, "§cDe questbeloning moet door staff gecontroleerd worden.");
        }
    }

    static boolean quests(Object p) throws Throwable {
        if (!isPlayer(p)) {
            msg(p, "§cAlleen spelers.");
            return true;
        }
        msg(p, "§bDagopdrachten §7— reset om 00:00 UTC");
        for (String type : List.of("mine", "mobs")) {
            String key = questKey(p, type);
            String count = Long.toString(day()).equals(state.getProperty(key + ".day"))
                    ? state.getProperty(key + ".count", "0")
                    : "0";
            msg(
                    p,
                    "§f"
                            + (type.equals("mine")
                                    ? "Blokken breken: " + count + "/25"
                                    : "Mobs verslaan: " + count + "/10"));
        }
        return true;
    }

    static void atomic(Path path, Properties values) throws IOException {
        Files.createDirectories(path.getParent());
        Path temp = Files.createTempFile(path.getParent(), "onzesmp-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                values.store(out, "OnzeSMP opening en beloningsjournal");
            }
            try (FileChannel channel = FileChannel.open(temp, StandardOpenOption.WRITE)) {
                channel.force(true);
            }
            Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    static boolean daily(Object p, String[] args) throws Throwable {
        if (!isPlayer(p)) {
            msg(p, "§cAlleen spelers.");
            return true;
        }
        if (!ready) {
            msg(p, "§cBeloningen zijn tijdelijk niet beschikbaar.");
            return true;
        }
        String id = uuid(p).toString(), pending = "daily." + id + ".pending", key = "daily." + id + ".last";
        if (state.containsKey(pending)) {
            msg(p, "§cEen eerdere uitbetaling moet door staff gecontroleerd worden. Er wordt niet opnieuw uitbetaald.");
            return true;
        }
        long now = System.currentTimeMillis();
        long last = Long.parseLong(state.getProperty(key, REWARDS.getProperty(id, "0")));
        long wait = 86_400_000L - (now - last);
        if (wait > 0) {
            msg(p, "§bJe beloning is over " + ((wait + 59999) / 60000) + " minuten beschikbaar.");
            return true;
        }
        if (field(plugin, "economyManager") == null || field(plugin, "claimManager") == null) {
            msg(p, "§cBeloningssystemen zijn niet beschikbaar.");
            return true;
        }
        state.setProperty(pending, Long.toString(now));
        try {
            save();
        } catch (IOException ex) {
            state.remove(pending);
            throw ex;
        }
        try {
            reward(p, 1000, 100);
            state.setProperty(key, Long.toString(now));
            state.remove(pending);
            try {
                save();
            } catch (IOException ex) {
                state.setProperty(pending, Long.toString(now));
                throw ex;
            }
            msg(p, "§bDagelijkse beloning §8» §a€1.000 en 100 claimblokken ontvangen!");
        } catch (Throwable t) {
            state.setProperty(pending, Long.toString(now));
            log("BELONING CONTROLEREN uuid=" + id + " tijd=" + now + " bedrag=1000 claimblokken=100 oorzaak=" + t);
            msg(p, "§cUitbetaling/opslag niet volledig bevestigd. Vraag staff om controle; claim niet opnieuw.");
        }
        return true;
    }
}
