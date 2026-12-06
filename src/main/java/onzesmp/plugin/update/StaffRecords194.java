/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import onzesmp.plugin.update.AuditStore194;
import onzesmp.util.Reflect;

public final class StaffRecords194 {
    private static StaffRecords194 active;
    private final Object plugin;
    private final Logger logger;
    private final AuditStore194 store;
    private final ThreadPoolExecutor io = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<Runnable>(8192), runnable -> {
        Thread thread = new Thread(runnable, "OnzeSMP-stafflogs");
        thread.setDaemon(true);
        return thread;
    });
    private final Set<Object> queries = ConcurrentHashMap.newKeySet();
    private volatile boolean closed;
    private boolean recordScheduled;
    private long lastQueueWarning;

    private StaffRecords194(Object object) throws IOException {
        this.plugin = object;
        this.logger = (Logger)Reflect.call(object, "getLogger", new Object[0]);
        this.store = new AuditStore194(((File)Reflect.call(object, "getDataFolder", new Object[0])).toPath().resolve("stafflogs"));
    }

    public static synchronized void install(Object object) {
        if (active != null && !StaffRecords194.active.closed) {
            return;
        }
        try {
            StaffRecords194 staffRecords194 = new StaffRecords194(object);
            staffRecords194.register();
            active = staffRecords194;
            staffRecords194.logger.info("Stafflogs en spelersrecord actief (1.13.94).");
        }
        catch (Exception exception) {
            ((Logger)Reflect.call(object, "getLogger", new Object[0])).log(Level.SEVERE, "Stafflogs/record niet gestart", exception);
        }
    }

    private void register() {
        this.bind("stafflogs", (object, stringArray) -> this.query(object, (String[])stringArray));
        this.bind("playerrecord", (object, stringArray) -> {
            if (!this.permission(object, "onzesmp.player")) {
                return;
            }
            this.submit(() -> {
                int n = this.store.peak;
                this.main(() -> Reflect.say(object, "Hoogste aantal gelijktijdige spelers: \u00a7b" + n));
            });
        });
        this.listen("org.bukkit.event.player.PlayerCommandPreprocessEvent", object -> this.log(Reflect.call(object, "getPlayer", new Object[0]), "COMMAND", (StaffRecords194.cancelled(object) ? "GEANNULEERD " : "INGEDIEND ") + AuditStore194.command((String)Reflect.call(object, "getMessage", new Object[0]))));
        this.listen("org.bukkit.event.player.PlayerGameModeChangeEvent", object -> {
            Object object2 = Reflect.call(object, "getPlayer", new Object[0]);
            this.log(object2, "GAMEMODE", (StaffRecords194.cancelled(object) ? "GEANNULEERD " : "WIJZIGING ") + String.valueOf(Reflect.call(object2, "getGameMode", new Object[0])) + " -> " + String.valueOf(Reflect.call(object, "getNewGameMode", new Object[0])) + " | oorzaak=" + String.valueOf(Reflect.call(object, "getCause", new Object[0])));
        });
        this.listen("org.bukkit.event.player.PlayerJoinEvent", object -> {
            Object object2 = Reflect.call(object, "getPlayer", new Object[0]);
            this.log(object2, "JOIN", String.valueOf(Reflect.call(object2, "hasPlayedBefore", new Object[0])) + " eerder gespeeld | " + StaffRecords194.location(Reflect.call(object2, "getLocation", new Object[0])));
            this.scheduleRecord();
        });
        this.listen("org.bukkit.event.player.PlayerQuitEvent", object -> this.log(Reflect.call(object, "getPlayer", new Object[0]), "QUIT", "Server verlaten"));
        this.listen("org.bukkit.event.player.PlayerKickEvent", object -> this.log(Reflect.call(object, "getPlayer", new Object[0]), "KICK", StaffRecords194.cancelled(object) ? "Geannuleerd" : "Kick-event"));
        this.listen("org.bukkit.event.player.PlayerTeleportEvent", object -> {
            if (!StaffRecords194.cancelled(object)) {
                this.log(Reflect.call(object, "getPlayer", new Object[0]), "TELEPORT", StaffRecords194.location(Reflect.call(object, "getFrom", new Object[0])) + " -> " + StaffRecords194.location(Reflect.call(object, "getTo", new Object[0])) + " | " + String.valueOf(Reflect.call(object, "getCause", new Object[0])));
            }
        });
        this.listen("org.bukkit.event.entity.PlayerDeathEvent", object -> {
            Object object2 = Reflect.call(object, "getEntity", new Object[0]);
            Object object3 = Reflect.call(object2, "getKiller", new Object[0]);
            this.log(object2, "DEATH", StaffRecords194.location(Reflect.call(object2, "getLocation", new Object[0])) + " | killer=" + String.valueOf(object3 == null ? "geen speler" : Reflect.call(object3, "getName", new Object[0])));
        });
        this.listen("org.bukkit.event.inventory.InventoryCreativeEvent", object -> {
            if (!StaffRecords194.cancelled(object)) {
                Object object2 = Reflect.call(object, "getCursor", new Object[0]);
                this.log(Reflect.call(object, "getWhoClicked", new Object[0]), "CREATIVE-INVENTORY", "slot=" + String.valueOf(Reflect.call(object, "getSlot", new Object[0])) + " item=" + String.valueOf(object2 == null ? "AIR" : Reflect.call(object2, "getType", new Object[0])) + " aantal=" + String.valueOf(object2 == null ? Integer.valueOf(0) : Reflect.call(object2, "getAmount", new Object[0])));
            }
        });
        this.listen("org.bukkit.event.server.PluginDisableEvent", object -> {
            if (Reflect.call(object, "getPlugin", new Object[0]) == this.plugin) {
                this.close();
            }
        });
        for (Object e : (Collection)Reflect.bukkit("getOnlinePlayers", new Object[0])) {
            this.log(e, "LOGGER-START", "Logging gestart terwijl speler online was");
        }
        this.scheduleRecord();
    }

    private void close() {
        this.closed = true;
        this.queries.clear();
        this.io.shutdown();
        try {
            if (!this.io.awaitTermination(3L, TimeUnit.SECONDS)) {
                this.logger.warning("Stafflogs wordt nog weggeschreven tijdens afsluiten.");
            }
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private void bind(String string, BiConsumer<Object, String[]> biConsumer) {
        Object object2 = Reflect.call(this.plugin, "getCommand", string);
        if (object2 == null) {
            throw new IllegalStateException(string + " ontbreekt");
        }
        Reflect.call(object2, "setExecutor", Reflect.proxy("org.bukkit.command.CommandExecutor", (object, method, objectArray) -> {
            try {
                biConsumer.accept(objectArray[0], (String[])objectArray[3]);
            }
            catch (RuntimeException runtimeException) {
                Reflect.say(objectArray[0], "\u00a7cActie mislukt; controleer de console.");
                this.logger.log(Level.WARNING, string, runtimeException);
            }
            return true;
        }));
        Reflect.call(object2, "setTabCompleter", Reflect.proxy("org.bukkit.command.TabCompleter", (object, method, objectArray) -> List.of()));
    }

    private boolean permission(Object object, String string) {
        if (((Boolean)Reflect.call(object, "hasPermission", string)).booleanValue()) {
            return true;
        }
        Reflect.say(object, "\u00a7cGeen toegang.");
        return false;
    }

    private boolean submit(Runnable runnable) {
        if (this.closed) {
            return false;
        }
        try {
            this.io.execute(() -> {
                try {
                    runnable.run();
                }
                catch (Exception exception) {
                    this.logger.log(Level.SEVERE, "Stafflogs/opslagactie mislukt", exception);
                }
            });
            return true;
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            long l = System.currentTimeMillis();
            if (l - this.lastQueueWarning > 10000L) {
                this.lastQueueWarning = l;
                this.logger.severe("Stafflogs-wachtrij vol: logregels kunnen ontbreken.");
            }
            return false;
        }
    }

    private void main(Runnable runnable) {
        block3: {
            if (this.closed) {
                return;
            }
            try {
                Reflect.call(Reflect.bukkit("getScheduler", new Object[0]), "runTask", this.plugin, (Runnable)() -> {
                    if (!this.closed) {
                        runnable.run();
                    }
                });
            }
            catch (RuntimeException runtimeException) {
                if (this.closed) break block3;
                this.logger.log(Level.WARNING, "Stafflogs callback", runtimeException);
            }
        }
    }

    private void log(Object object, String string, String string2) {
        UUID uUID = (UUID)Reflect.call(object, "getUniqueId", new Object[0]);
        String string3 = (String)Reflect.call(object, "getName", new Object[0]);
        this.submit(() -> {
            try {
                this.store.append(uUID, string3, string, string2);
            }
            catch (IOException iOException) {
                throw new UncheckedIOException(iOException);
            }
        });
    }

    private static boolean cancelled(Object object) {
        return (Boolean)Reflect.call(object, "isCancelled", new Object[0]);
    }

    private static String location(Object object) {
        if (object == null) {
            return "onbekend";
        }
        Object object2 = Reflect.call(object, "getWorld", new Object[0]);
        return String.valueOf(object2 == null ? "?" : Reflect.call(object2, "getName", new Object[0])) + ":" + String.valueOf(Reflect.call(object, "getBlockX", new Object[0])) + "," + String.valueOf(Reflect.call(object, "getBlockY", new Object[0])) + "," + String.valueOf(Reflect.call(object, "getBlockZ", new Object[0]));
    }

    private void scheduleRecord() {
        if (this.recordScheduled) {
            return;
        }
        this.recordScheduled = true;
        this.main(() -> {
            this.recordScheduled = false;
            int n = ((Collection)Reflect.bukkit("getOnlinePlayers", new Object[0])).size();
            this.submit(() -> {
                try {
                    if (this.store.record(n)) {
                        this.main(() -> Reflect.bukkit("broadcastMessage", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aWe hebben het spelersrecord van \u00a7e\u00a7l" + n + " \u00a7aspelers gehaald!! \u00a7b\u00a7lINVITE JE VRIENDEN!!!"));
                    }
                }
                catch (IOException iOException) {
                    throw new UncheckedIOException(iOException);
                }
            });
        });
    }

    private void query(Object object, String[] stringArray) {
        int n;
        if (!this.permission(object, "onzesmp.stafflogs")) {
            return;
        }
        if (stringArray.length < 1 || stringArray.length > 2) {
            Reflect.say(object, "\u00a7f/stafflogs <speler|uuid> [pagina]");
            return;
        }
        try {
            int n2 = n = stringArray.length == 2 ? Integer.parseInt(stringArray[1]) : 1;
            if (n < 1 || n > 1000) {
                throw new NumberFormatException();
            }
        }
        catch (NumberFormatException numberFormatException) {
            Reflect.say(object, "\u00a7cGebruik pagina 1 t/m 1000.");
            return;
        }
        if (!this.queries.add(object)) {
            Reflect.say(object, "De vorige zoekopdracht wordt nog geladen.");
            return;
        }
        String string = stringArray[0];
        if (!this.submit(() -> {
            Object object2;
            List<String> list;
            Object object3;
            try {
                object3 = this.store.resolve(string);
                if (object3 == null) {
                    list = List.of("Geen logs gevonden. Logging begint vanaf deze update.");
                    object2 = AuditStore194.clean(string);
                } else {
                    list = this.store.page((UUID)object3, n);
                    object2 = this.store.names.getProperty(((UUID)object3).toString()) + " (" + String.valueOf(object3) + ")";
                }
            }
            catch (Exception exception) {
                this.logger.log(Level.WARNING, "Logs lezen", exception);
                list = List.of("Logs konden niet worden gelezen.");
                object2 = "Fout";
            }
            final List<String> logLines = list;
            String string2 = (String)object2;
            this.main(() -> this.lambda$query$22x(object, string2, n, logLines));
        })) {
            this.queries.remove(object);
            Reflect.say(object, "\u00a7cLogging is bezig of gestopt; probeer later opnieuw.");
        }
    }

    private void listen(String string, Consumer<Object> consumer) {
        Object object2 = Reflect.proxy("org.bukkit.event.Listener", (object, method, objectArray) -> null);
        Class<?> clazz = Reflect.type(string);
        Object object3 = Reflect.proxy("org.bukkit.plugin.EventExecutor", (object, method, objectArray) -> {
            try {
                if (clazz.isInstance(objectArray[1])) {
                    consumer.accept(objectArray[1]);
                }
            }
            catch (RuntimeException runtimeException) {
                this.logger.log(Level.WARNING, "Stafflogs event " + string, runtimeException);
            }
            return null;
        });
        Object object4 = Reflect.call(Reflect.type("org.bukkit.event.EventPriority"), "valueOf", "MONITOR");
        Reflect.call(Reflect.bukkit("getPluginManager", new Object[0]), "registerEvent", Reflect.type(string), object2, object4, object3, this.plugin, false);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private /* synthetic */ void lambda$query$22x(Object object, String string, int n, List list) {
        try {
            if (!this.permission(object, "onzesmp.stafflogs")) {
                return;
            }
            Reflect.say(object, "\u00a7bLogs: " + string + " \u00a77| pagina " + n + " | tijden UTC");
            if (list.isEmpty()) {
                Reflect.say(object, "Geen verdere logregels.");
            }
            for (String string2 : (List<String>)list) {
                Reflect.say(object, "\u00a7f" + string2);
            }
        }
        finally {
            this.queries.remove(object);
        }
    }
}

