/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.extra;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class WorldPregenManager
implements CommandExecutor,
TabCompleter {
    private final JavaPlugin plugin;
    private final Map<String, WorldTask> tasks = new LinkedHashMap<String, WorldTask>();
    private final AtomicInteger globalInFlight = new AtomicInteger();
    private BukkitTask ticker;
    private boolean running;
    private boolean paused;
    private boolean enabled;
    private boolean autoStart;
    private boolean allWorlds;
    private boolean manualStopped;
    private int radiusBlocks;
    private int chunksPerTick;
    private int maxInFlight;
    private int scanExistingPerTick;
    private double minTps;
    private int rescanTicks;

    public WorldPregenManager(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.loadSettings();
    }

    public void start() {
        if (this.ticker == null) {
            this.ticker = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::tick, 1L, 1L);
        }
        if (this.enabled && this.autoStart) {
            int n = Math.max(1, this.plugin.getConfig().getInt("world-pregen.start-delay-seconds", 20));
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                if (!this.running) {
                    this.startAll(this.radiusBlocks);
                    this.plugin.getLogger().info("World pregeneration gestart voor alle geladen werelden vanaf hun world-spawn (radius " + this.radiusBlocks + " blocks).");
                }
            }, (long)n * 20L);
        }
    }

    private void loadSettings() {
        FileConfiguration fileConfiguration = this.plugin.getConfig();
        this.enabled = fileConfiguration.getBoolean("world-pregen.enabled", true);
        this.autoStart = fileConfiguration.getBoolean("world-pregen.auto-start", true);
        this.allWorlds = fileConfiguration.getBoolean("world-pregen.all-worlds", true);
        this.radiusBlocks = WorldPregenManager.clamp(fileConfiguration.getInt("world-pregen.radius-blocks", 1500), 128, 50000);
        this.chunksPerTick = WorldPregenManager.clamp(fileConfiguration.getInt("world-pregen.chunks-per-tick", 1), 1, 16);
        this.maxInFlight = WorldPregenManager.clamp(fileConfiguration.getInt("world-pregen.max-in-flight", 8), 1, 64);
        this.scanExistingPerTick = WorldPregenManager.clamp(fileConfiguration.getInt("world-pregen.scan-existing-per-tick", 200), 10, 5000);
        this.minTps = Math.max(10.0, Math.min(20.0, fileConfiguration.getDouble("world-pregen.pause-below-tps", 18.0)));
    }

    public void startAll(int n) {
        this.loadSettings();
        this.radiusBlocks = WorldPregenManager.clamp(n, 128, 50000);
        this.tasks.clear();
        this.manualStopped = false;
        this.addConfiguredWorlds(this.radiusBlocks);
        this.paused = false;
        this.running = !this.tasks.isEmpty();
    }

    public void startSingle(World world, int n) {
        this.loadSettings();
        this.tasks.clear();
        this.manualStopped = false;
        if (world != null && !this.isExcluded(world.getName())) {
            this.tasks.put(world.getName().toLowerCase(Locale.ROOT), new WorldTask(world, WorldPregenManager.clamp(n, 128, 50000)));
        }
        this.paused = false;
        this.running = !this.tasks.isEmpty();
    }

    public void stop() {
        this.running = false;
        this.paused = false;
        this.manualStopped = true;
        this.tasks.clear();
    }

    private void addConfiguredWorlds(int n) {
        List<String> list = this.plugin.getConfig().getStringList("world-pregen.include-worlds");
        HashSet<String> hashSet = new HashSet<String>();
        for (String string : list) {
            hashSet.add(string.toLowerCase(Locale.ROOT));
        }
        for (World world : Bukkit.getWorlds()) {
            String string2 = world.getName().toLowerCase(Locale.ROOT);
            if (this.isExcluded(world.getName()) || !this.allWorlds && !hashSet.contains(string2)) continue;
            this.tasks.computeIfAbsent(string2, string3 -> WorldPregenManager.lambda$addConfiguredWorlds$1x(world, n, string3));
        }
    }

    private boolean isExcluded(String string) {
        for (String string2 : this.plugin.getConfig().getStringList("world-pregen.exclude-worlds")) {
            if (!string2.equalsIgnoreCase(string)) continue;
            return true;
        }
        return false;
    }

    private void tick() {
        if (++this.rescanTicks >= 200) {
            this.rescanTicks = 0;
            if (this.enabled && this.autoStart && !this.manualStopped) {
                int n = this.tasks.size();
                this.addConfiguredWorlds(this.radiusBlocks);
                if (this.tasks.size() > n) {
                    this.running = true;
                }
            }
        }
        if (!this.running || this.paused || this.tasks.isEmpty()) {
            return;
        }
        try {
            double[] dArray = Bukkit.getTPS();
            if (dArray != null && dArray.length > 0 && dArray[0] < this.minTps) {
                return;
            }
        }
        catch (Throwable throwable2) {
            // empty catch block
        }
        int n = this.chunksPerTick;
        int n2 = this.scanExistingPerTick;
        for (WorldTask object : this.tasks.values()) {
            if (object.complete) continue;
            while (n2 > 0) {
                boolean bl;
                if (object.exhausted) {
                    if (object.inFlight.get() != 0) break;
                    object.complete = true;
                    break;
                }
                if (this.globalInFlight.get() >= this.maxInFlight && n > 0) break;
                Coord coord = object.next();
                if (coord == null) {
                    object.exhausted = true;
                    if (object.inFlight.get() != 0) break;
                    object.complete = true;
                    break;
                }
                --n2;
                try {
                    bl = object.world.isChunkGenerated(coord.x, coord.z);
                }
                catch (Throwable throwable3) {
                    bl = false;
                }
                if (bl) {
                    object.done.incrementAndGet();
                    continue;
                }
                if (n <= 0 || this.globalInFlight.get() >= this.maxInFlight) {
                    object.rewindOne();
                    break;
                }
                --n;
                object.inFlight.incrementAndGet();
                this.globalInFlight.incrementAndGet();
                try {
                    CompletableFuture completableFuture = object.world.getChunkAtAsync(coord.x, coord.z, true, false);
                    completableFuture.whenComplete((chunk, throwable) -> {
                        object.inFlight.decrementAndGet();
                        this.globalInFlight.decrementAndGet();
                        object.done.incrementAndGet();
                        if (throwable != null) {
                            object.failed.incrementAndGet();
                        }
                        if (object.exhausted && object.inFlight.get() == 0) {
                            object.complete = true;
                        }
                    });
                }
                catch (Throwable throwable4) {
                    object.inFlight.decrementAndGet();
                    this.globalInFlight.decrementAndGet();
                    object.done.incrementAndGet();
                    object.failed.incrementAndGet();
                }
                if (n > 0) continue;
                break;
            }
            if (n > 0 && n2 > 0) continue;
            break;
        }
        boolean bl = false;
        for (WorldTask worldTask : this.tasks.values()) {
            if (worldTask.complete) continue;
            bl = true;
            break;
        }
        if (!bl && this.globalInFlight.get() == 0) {
            this.running = false;
            this.plugin.getLogger().info("World pregeneration is klaar voor alle geselecteerde werelden.");
        }
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("status")) {
            this.sendStatus(commandSender);
            return true;
        }
        switch (string2 = stringArray[0].toLowerCase(Locale.ROOT)) {
            case "start": {
                int n = stringArray.length >= 2 ? this.parseRadius(stringArray[1], this.radiusBlocks) : this.radiusBlocks;
                this.startAll(n);
                MessageUtil.send(commandSender, MessageUtil.success("Pregeneration gestart voor alle werelden vanaf hun spawn. Radius: " + n + " blocks."));
                return true;
            }
            case "world": {
                if (stringArray.length < 2) {
                    MessageUtil.send(commandSender, MessageUtil.error("Gebruik: /pregen world <wereld> [radius]"));
                    return true;
                }
                World world = Bukkit.getWorld((String)stringArray[1]);
                if (world == null) {
                    MessageUtil.send(commandSender, MessageUtil.error("Wereld niet gevonden: " + stringArray[1]));
                    return true;
                }
                int n = stringArray.length >= 3 ? this.parseRadius(stringArray[2], this.radiusBlocks) : this.radiusBlocks;
                this.startSingle(world, n);
                MessageUtil.send(commandSender, MessageUtil.success("Pregeneration gestart voor " + world.getName() + " vanaf de world-spawn. Radius: " + n + " blocks."));
                return true;
            }
            case "pause": {
                this.paused = true;
                MessageUtil.send(commandSender, MessageUtil.success("Pregeneration gepauzeerd."));
                return true;
            }
            case "resume": {
                if (!this.tasks.isEmpty()) {
                    this.running = true;
                }
                this.paused = false;
                MessageUtil.send(commandSender, MessageUtil.success("Pregeneration hervat."));
                return true;
            }
            case "stop": {
                this.stop();
                MessageUtil.send(commandSender, MessageUtil.success("Pregeneration gestopt. Reeds gegenereerde chunks blijven gewoon bestaan."));
                return true;
            }
        }
        MessageUtil.send(commandSender, MessageUtil.normal("Gebruik: /pregen <status|start [radius]|world <wereld> [radius]|pause|resume|stop>"));
        return true;
    }

    private void sendStatus(CommandSender commandSender) {
        String string = this.paused ? "GEPAUZEERD" : (this.running ? "ACTIEF" : "KLAAR/INACTIEF");
        MessageUtil.send(commandSender, MessageUtil.normal("World Pregen \u00bb " + string + " | Async wachtrij: " + this.globalInFlight.get()));
        if (this.tasks.isEmpty()) {
            MessageUtil.send(commandSender, MessageUtil.normal("Nog geen pregeneration-taak gestart."));
            return;
        }
        for (WorldTask worldTask : this.tasks.values()) {
            double d;
            long l = Math.min(worldTask.total, worldTask.done.get());
            double d2 = d = worldTask.total <= 0L ? 100.0 : (double)l * 100.0 / (double)worldTask.total;
            String string2 = worldTask.complete ? "klaar" : (worldTask.exhausted ? "afronden" : "bezig");
            MessageUtil.send(commandSender, MessageUtil.normal(String.format(Locale.US, "%s: %.1f%% (%d/%d chunks), fouten: %d, %s", worldTask.world.getName(), d, l, worldTask.total, worldTask.failed.get(), string2)));
        }
    }

    private int parseRadius(String string, int n) {
        try {
            return WorldPregenManager.clamp(Integer.parseInt(string), 128, 50000);
        }
        catch (NumberFormatException numberFormatException) {
            return n;
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        ArrayList<String> arrayList;
        block3: {
            block2: {
                arrayList = new ArrayList<String>();
                if (stringArray.length != 1) break block2;
                for (String string2 : List.of("status", "start", "world", "pause", "resume", "stop")) {
                    if (!string2.startsWith(stringArray[0].toLowerCase(Locale.ROOT))) continue;
                    arrayList.add(string2);
                }
                break block3;
            }
            if (stringArray.length != 2 || !stringArray[0].equalsIgnoreCase("world")) break block3;
            String string3 = stringArray[1].toLowerCase(Locale.ROOT);
            for (World world : Bukkit.getWorlds()) {
                if (!world.getName().toLowerCase(Locale.ROOT).startsWith(string3)) continue;
                arrayList.add(world.getName());
            }
        }
        return arrayList;
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private static /* synthetic */ WorldTask lambda$addConfiguredWorlds$1x(World world, int n, String string) {
        return new WorldTask(world, n);
    }

    private static final class WorldTask {
        final World world;
        final int centerX;
        final int centerZ;
        final int radiusChunks;
        final int width;
        final long total;
        final AtomicLong done = new AtomicLong();
        final AtomicLong failed = new AtomicLong();
        final AtomicInteger inFlight = new AtomicInteger();
        long cursor;
        boolean exhausted;
        volatile boolean complete;

        WorldTask(World world, int n) {
            this.world = world;
            Location location = world.getSpawnLocation();
            this.centerX = location.getBlockX() >> 4;
            this.centerZ = location.getBlockZ() >> 4;
            this.radiusChunks = Math.max(1, (int)Math.ceil((double)n / 16.0));
            this.width = this.radiusChunks * 2 + 1;
            this.total = (long)this.width * (long)this.width;
        }

        Coord next() {
            if (this.cursor >= this.total) {
                return null;
            }
            long l = this.cursor++;
            int n = (int)(l % (long)this.width) - this.radiusChunks;
            int n2 = (int)(l / (long)this.width) - this.radiusChunks;
            return new Coord(this.centerX + n, this.centerZ + n2);
        }

        void rewindOne() {
            if (this.cursor > 0L) {
                --this.cursor;
            }
        }
    }

    private static final class Coord {
        final int x;
        final int z;

        Coord(int n, int n2) {
            this.x = n;
            this.z = n2;
        }
    }
}

