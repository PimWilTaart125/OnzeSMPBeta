/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Villager
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.feature.bounty.FeaturePatch230;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExtraFeatures
implements Listener,
CommandExecutor,
TabCompleter {
    private final JavaPlugin plugin;
    private final ClaimManager claimManager;
    private final JailManager jailManager;
    private final DataFile spawnProtectData;
    private final DataFile spawnData;
    private final DataFile protData;
    private Location spawnPos1;
    private Location spawnPos2;
    private Location serverSpawn;
    private final Map<UUID, Selection> claimSelections = new HashMap<UUID, Selection>();
    private final Map<UUID, Selection> spawnSelections = new HashMap<UUID, Selection>();
    private final Map<UUID, Selection> jailSelections = new HashMap<UUID, Selection>();
    private final Map<UUID, Selection> protSelections = new HashMap<UUID, Selection>();
    private final Map<UUID, Long> exitMessageCooldown = new HashMap<UUID, Long>();
    private final Map<UUID, Long> rtpCooldown = new HashMap<UUID, Long>();
    private final File npcFile;
    private final Map<String, NpcRecord> npcs = new LinkedHashMap<String, NpcRecord>();
    private final Map<UUID, String> selectedNpc = new HashMap<UUID, String>();

    public ExtraFeatures(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.claimManager = this.getManager("claimManager", ClaimManager.class);
        this.jailManager = this.getManager("jailManager", JailManager.class);
        this.spawnProtectData = new DataFile(javaPlugin, "spawnprotect.yml");
        this.spawnData = new DataFile(javaPlugin, "spawn.yml");
        this.protData = new DataFile(javaPlugin, "protections.yml");
        this.npcFile = new File(javaPlugin.getDataFolder(), "npcs.properties");
        this.ensureDefaults();
        this.loadNpcs();
    }

    public void start() {
        this.refreshRegions();
        Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::refreshRegions, 40L, 40L);
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, this::spawnAllNpcs, 20L);
    }

    private <T> T getManager(String string, Class<T> clazz) {
        try {
            Field field = this.plugin.getClass().getDeclaredField(string);
            field.setAccessible(true);
            Object object = field.get(this.plugin);
            return clazz.isInstance(object) ? (T)clazz.cast(object) : null;
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Kon manager '" + string + "' niet koppelen: " + throwable.getClass().getSimpleName());
            return null;
        }
    }

    private void ensureDefaults() {
        FileConfiguration fileConfiguration = this.plugin.getConfig();
        this.putDefault(fileConfiguration, "region-visuals.enabled", true);
        this.putDefault(fileConfiguration, "region-visuals.duration-seconds", 20);
        this.putDefault(fileConfiguration, "spawn-protect.prevent-exit", true);
        this.putDefault(fileConfiguration, "rtp.enabled", true);
        this.putDefault(fileConfiguration, "rtp.default-world", "world");
        if (!fileConfiguration.contains("rtp.allowed-worlds")) {
            fileConfiguration.set("rtp.allowed-worlds", List.of("world"));
        }
        this.putDefault(fileConfiguration, "rtp.min-radius", 500);
        this.putDefault(fileConfiguration, "rtp.max-radius", 5000);
        this.putDefault(fileConfiguration, "rtp.cooldown-seconds", 300);
        this.putDefault(fileConfiguration, "rtp.max-attempts", 40);
        this.plugin.saveConfig();
    }

    private void putDefault(FileConfiguration fileConfiguration, String string, Object object) {
        if (!fileConfiguration.contains(string)) {
            fileConfiguration.set(string, object);
        }
    }

    private void msg(CommandSender commandSender, String string) {
        MessageUtil.send(commandSender, MessageUtil.normal(string));
    }

    private void ok(CommandSender commandSender, String string) {
        MessageUtil.send(commandSender, MessageUtil.success(string));
    }

    private void err(CommandSender commandSender, String string) {
        MessageUtil.send(commandSender, MessageUtil.error(string));
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=false)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
        Player player = playerCommandPreprocessEvent.getPlayer();
        String string = playerCommandPreprocessEvent.getMessage();
        if (string == null || string.isBlank()) {
            return;
        }
        String string2 = string.startsWith("/") ? string.substring(1) : string;
        String[] stringArray = string2.trim().split("\\s+");
        if (stringArray.length == 0) {
            return;
        }
        String string3 = stringArray[0].toLowerCase(Locale.ROOT);
        UUID uUID2 = player.getUniqueId();
        if (string3.equals("claim")) {
            if (stringArray.length == 1) {
                this.claimSelections.put(uUID2, new Selection());
            } else if (stringArray.length >= 2 && stringArray[1].equalsIgnoreCase("cancel")) {
                this.claimSelections.remove(uUID2);
            }
            return;
        }
        if (string3.equals("setspawnprot") || string3.equals("spawnprot") && stringArray.length >= 2 && stringArray[1].equalsIgnoreCase("setup")) {
            if (string3.equals("setspawnprot") && stringArray.length >= 2 && stringArray[1].equalsIgnoreCase("delete")) {
                this.spawnSelections.remove(uUID2);
                Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, this::refreshRegions, 2L);
                return;
            }
            Selection selection = this.spawnSelections.computeIfAbsent(uUID2, uUID -> new Selection());
            if (stringArray.length == 1 || string3.equals("spawnprot")) {
                return;
            }
            if (stringArray.length >= 3 && stringArray[1].equalsIgnoreCase("hoek")) {
                if (stringArray[2].equals("1") && selection.lastBreak != null) {
                    selection.corner1 = selection.lastBreak.clone();
                }
                if (stringArray[2].equals("2") && selection.lastBreak != null) {
                    selection.corner2 = selection.lastBreak.clone();
                    Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                        this.refreshRegions();
                        if (selection.corner1 != null && selection.corner2 != null && this.spawnPos1 != null && this.spawnPos2 != null) {
                            this.showCornerMarkers(player, this.spawnPos1, this.spawnPos2, "SpawnProtect");
                            this.spawnSelections.remove(uUID2);
                        }
                    }, 2L);
                }
            }
            return;
        }
        if (string3.equals("jail")) {
            Selection selection = this.jailSelections.computeIfAbsent(uUID2, uUID -> new Selection());
            if (stringArray.length >= 2 && stringArray[1].equalsIgnoreCase("setup")) {
                return;
            }
            if (stringArray.length >= 3 && stringArray[1].equalsIgnoreCase("hoek")) {
                if (stringArray[2].equals("1") && selection.lastBreak != null) {
                    selection.corner1 = selection.lastBreak.clone();
                }
                if (stringArray[2].equals("2") && selection.lastBreak != null) {
                    selection.corner2 = selection.lastBreak.clone();
                    Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                        if (this.jailManager != null && this.jailManager.getPos1() != null && this.jailManager.getPos2() != null) {
                            this.showCornerMarkers(player, this.jailManager.getPos1(), this.jailManager.getPos2(), "Jail");
                            this.jailSelections.remove(uUID2);
                        }
                    }, 2L);
                }
            }
            return;
        }
        if (string3.equals("prot")) {
            if (stringArray.length >= 3 && stringArray[1].equalsIgnoreCase("create")) {
                Selection selection = new Selection();
                selection.name = stringArray[2].toLowerCase(Locale.ROOT);
                this.protSelections.put(uUID2, selection);
                return;
            }
            Selection selection = this.protSelections.get(uUID2);
            if (selection != null && stringArray.length >= 3 && stringArray[1].equalsIgnoreCase("hoek")) {
                if (stringArray[2].equals("1") && selection.lastBreak != null) {
                    selection.corner1 = selection.lastBreak.clone();
                }
                if (stringArray[2].equals("2") && selection.lastBreak != null) {
                    selection.corner2 = selection.lastBreak.clone();
                    Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                        this.protData.reload();
                        ConfigurationSection configurationSection = this.protData.get().getConfigurationSection("protections." + selection.name + ".pos1");
                        ConfigurationSection configurationSection2 = this.protData.get().getConfigurationSection("protections." + selection.name + ".pos2");
                        Location location = LocationUtil.load(configurationSection);
                        Location location2 = LocationUtil.load(configurationSection2);
                        if (location != null && location2 != null) {
                            this.showCornerMarkers(player, location, location2, "Protectie " + selection.name);
                            this.protSelections.remove(uUID2);
                        }
                    }, 2L);
                }
            }
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=false)
    public void onSelectorBreak(BlockBreakEvent blockBreakEvent) {
        UUID uUID = blockBreakEvent.getPlayer().getUniqueId();
        Location location = blockBreakEvent.getBlock().getLocation().clone();
        Selection selection = this.spawnSelections.get(uUID);
        if (selection != null) {
            selection.lastBreak = location;
        }
        if ((selection = this.jailSelections.get(uUID)) != null) {
            selection.lastBreak = location;
        }
        if ((selection = this.protSelections.get(uUID)) != null) {
            selection.lastBreak = location;
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=false)
    public void onClaimSelect(PlayerInteractEvent playerInteractEvent) {
        if (playerInteractEvent.getHand() != null && playerInteractEvent.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = playerInteractEvent.getPlayer();
        Selection selection = this.claimSelections.get(player.getUniqueId());
        Block block = playerInteractEvent.getClickedBlock();
        if (selection == null || block == null) {
            return;
        }
        if (playerInteractEvent.getAction() == Action.RIGHT_CLICK_BLOCK) {
            selection.corner1 = block.getLocation().clone();
        } else if (playerInteractEvent.getAction() == Action.LEFT_CLICK_BLOCK && selection.corner1 != null) {
            selection.corner2 = block.getLocation().clone();
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                if (this.claimManager == null || selection.corner1 == null || selection.corner2 == null) {
                    return;
                }
                UUID uUID = this.claimManager.owner(selection.corner1);
                UUID uUID2 = this.claimManager.owner(selection.corner2);
                if (player.getUniqueId().equals(uUID) && player.getUniqueId().equals(uUID2)) {
                    this.showCornerMarkers(player, selection.corner1, selection.corner2, "Claim");
                    this.claimSelections.remove(player.getUniqueId());
                }
            }, 2L);
        }
    }

    private void showCornerMarkers(Player player, Location location, Location location2, String string) {
        if (!this.plugin.getConfig().getBoolean("region-visuals.enabled", true)) {
            return;
        }
        if (location == null || location2 == null || location.getWorld() == null || location2.getWorld() == null || !location.getWorld().equals((Object)location2.getWorld())) {
            return;
        }
        World world = location.getWorld();
        int n = Math.min(location.getBlockX(), location2.getBlockX());
        int n2 = Math.max(location.getBlockX(), location2.getBlockX());
        int n3 = Math.min(location.getBlockZ(), location2.getBlockZ());
        int n4 = Math.max(location.getBlockZ(), location2.getBlockZ());
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        ArrayList<Location> arrayList = new ArrayList<Location>();
        this.addCornerL(arrayList, linkedHashSet, world, n, n3, 1, 1);
        this.addCornerL(arrayList, linkedHashSet, world, n2, n3, -1, 1);
        this.addCornerL(arrayList, linkedHashSet, world, n, n4, 1, -1);
        this.addCornerL(arrayList, linkedHashSet, world, n2, n4, -1, -1);
        for (Location location3 : arrayList) {
            player.sendBlockChange(location3, Material.GOLD_BLOCK.createBlockData());
        }
        this.ok((CommandSender)player, string + " is gemarkeerd met tijdelijke gouden hoekblokken. Deze blokken zijn alleen voor jou zichtbaar.");
        long l = (long)Math.max(5, this.plugin.getConfig().getInt("region-visuals.duration-seconds", 20)) * 20L;
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            for (Location location4 : arrayList) {
                if (location4.getWorld() == null || !player.getWorld().equals((Object)location4.getWorld())) continue;
                player.sendBlockChange(location4, location4.getBlock().getBlockData());
            }
        }, l);
    }

    private void addCornerL(List<Location> list, Set<String> set, World world, int n, int n2, int n3, int n4) {
        this.addFake(list, set, world, n, n2);
        this.addFake(list, set, world, n + n3, n2);
        this.addFake(list, set, world, n, n2 + n4);
    }

    private void addFake(List<Location> list, Set<String> set, World world, int n, int n2) {
        String string = n + ":" + n2;
        if (!set.add(string)) {
            return;
        }
        Block block = world.getHighestBlockAt(n, n2);
        list.add(new Location(world, (double)n, (double)(block.getY() + 1), (double)n2));
    }

    private void refreshRegions() {
        try {
            this.spawnProtectData.reload();
            this.spawnData.reload();
            this.spawnPos1 = LocationUtil.load(this.spawnProtectData.get().getConfigurationSection("region.pos1"));
            this.spawnPos2 = LocationUtil.load(this.spawnProtectData.get().getConfigurationSection("region.pos2"));
            this.serverSpawn = LocationUtil.load(this.spawnData.get().getConfigurationSection("spawn"));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onSpawnExit(PlayerMoveEvent playerMoveEvent) {
        Location location;
        if (!this.plugin.getConfig().getBoolean("spawn-protect.prevent-exit", true)) {
            return;
        }
        if (this.spawnPos1 == null || this.spawnPos2 == null || playerMoveEvent.getTo() == null) {
            return;
        }
        Player player = playerMoveEvent.getPlayer();
        if (player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.spawnprot.exit.bypass") || player.hasPermission("onzesmp.spawnprot.bypass")) {
            return;
        }
        Location location2 = playerMoveEvent.getFrom();
        if (this.sameBlock(location2, location = playerMoveEvent.getTo())) {
            return;
        }
        if (this.insideSpawn(location2) && !this.insideSpawn(location)) {
            Location location3 = this.serverSpawn;
            if (location3 == null || !this.insideSpawn(location3)) {
                location3 = this.centerSpawn();
            }
            if (location3 != null) {
                playerMoveEvent.setCancelled(true);
                player.teleport(location3);
                long l = System.currentTimeMillis();
                if (l - this.exitMessageCooldown.getOrDefault(player.getUniqueId(), 0L) > 1500L) {
                    this.exitMessageCooldown.put(player.getUniqueId(), l);
                    this.err((CommandSender)player, "Hey " + player.getName() + "! Je kunt niet uit de spawn ontsnappen, sorry. Gebruik bijvoorbeeld /rtp om de survivalwereld in te gaan.");
                }
            }
        }
    }

    public boolean insideSpawn(Location location) {
        if (location == null || this.spawnPos1 == null || this.spawnPos2 == null || location.getWorld() == null) {
            return false;
        }
        if (this.spawnPos1.getWorld() == null || !location.getWorld().equals((Object)this.spawnPos1.getWorld())) {
            return false;
        }
        int n = Math.min(this.spawnPos1.getBlockX(), this.spawnPos2.getBlockX());
        int n2 = Math.max(this.spawnPos1.getBlockX(), this.spawnPos2.getBlockX());
        int n3 = Math.min(this.spawnPos1.getBlockY(), this.spawnPos2.getBlockY());
        int n4 = Math.max(this.spawnPos1.getBlockY(), this.spawnPos2.getBlockY());
        int n5 = Math.min(this.spawnPos1.getBlockZ(), this.spawnPos2.getBlockZ());
        int n6 = Math.max(this.spawnPos1.getBlockZ(), this.spawnPos2.getBlockZ());
        return location.getBlockX() >= n && location.getBlockX() <= n2 && location.getBlockY() >= n3 && location.getBlockY() <= n4 && location.getBlockZ() >= n5 && location.getBlockZ() <= n6;
    }

    private Location centerSpawn() {
        if (this.spawnPos1 == null || this.spawnPos2 == null || this.spawnPos1.getWorld() == null) {
            return null;
        }
        World world = this.spawnPos1.getWorld();
        int n = (this.spawnPos1.getBlockX() + this.spawnPos2.getBlockX()) / 2;
        int n2 = (this.spawnPos1.getBlockZ() + this.spawnPos2.getBlockZ()) / 2;
        int n3 = world.getHighestBlockAt(n, n2).getY() + 1;
        return new Location(world, (double)n + 0.5, (double)n3, (double)n2 + 0.5);
    }

    private boolean sameBlock(Location location, Location location2) {
        return location != null && location2 != null && location.getWorld() != null && location2.getWorld() != null && location.getWorld().equals((Object)location2.getWorld()) && location.getBlockX() == location2.getBlockX() && location.getBlockY() == location2.getBlockY() && location.getBlockZ() == location2.getBlockZ();
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("rtp")) {
            return this.handleRtp(commandSender, stringArray);
        }
        if (string2.equals("npc")) {
            return this.handleNpc(commandSender, stringArray);
        }
        return true;
    }

    private boolean handleRtp(CommandSender commandSender, String[] stringArray) {
        Object object;
        String string;
        if (!(commandSender instanceof Player)) {
            this.err(commandSender, "Alleen spelers kunnen /rtp gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        if (!this.plugin.getConfig().getBoolean("rtp.enabled", true)) {
            this.err((CommandSender)player, "RTP staat momenteel uit.");
            return true;
        }
        if (this.jailManager != null && this.jailManager.isJailed(player.getUniqueId())) {
            this.err((CommandSender)player, "Je kunt /rtp niet gebruiken terwijl je in jail zit.");
            return true;
        }
        long l = (long)Math.max(0, this.plugin.getConfig().getInt("rtp.cooldown-seconds", 300)) * 1000L;
        long l2 = System.currentTimeMillis();
        long l3 = this.rtpCooldown.getOrDefault(player.getUniqueId(), 0L);
        if (!player.hasPermission("onzesmp.rtp.bypasscooldown") && l2 - l3 < l) {
            long l4 = Math.max(1L, (l - (l2 - l3) + 999L) / 1000L);
            this.err((CommandSender)player, "Wacht nog " + l4 + " seconden voordat je opnieuw /rtp gebruikt.");
            return true;
        }
        List list = this.plugin.getConfig().getStringList("rtp.allowed-worlds");
        if (list.isEmpty()) {
            this.err((CommandSender)player, "Er zijn geen RTP-werelden ingesteld in config.yml.");
            return true;
        }
        String string2 = string = stringArray.length > 0 ? stringArray[0] : player.getWorld().getName();
        if (!this.containsIgnoreCase(list, string)) {
            object = this.plugin.getConfig().getString("rtp.default-world", (String)list.get(0));
            if (stringArray.length == 0 && this.containsIgnoreCase(list, (String)object)) {
                string = (String)object;
            } else {
                this.err((CommandSender)player, "RTP is niet toegestaan in wereld '" + string + "'. Toegestaan: " + String.join((CharSequence)", ", list));
                return true;
            }
        }
        if ((object = Bukkit.getWorld((String)string)) == null) {
            this.err((CommandSender)player, "Wereld '" + string + "' bestaat niet of is niet geladen.");
            return true;
        }
        int n = Math.max(0, this.plugin.getConfig().getInt("rtp.min-radius", 500));
        int n2 = Math.max(n + 1, this.plugin.getConfig().getInt("rtp.max-radius", 5000));
        int n3 = Math.max(5, this.plugin.getConfig().getInt("rtp.max-attempts", 40));
        Location location = null;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        for (int i = 0; i < n3; ++i) {
            double d = threadLocalRandom.nextDouble(0.0, Math.PI * 2);
            int n4 = threadLocalRandom.nextInt(n, n2 + 1);
            int n5 = (int)Math.round(Math.cos(d) * (double)n4);
            int n6 = (int)Math.round(Math.sin(d) * (double)n4);
            Block block = ((World)object).getHighestBlockAt(n5, n6);
            int n7 = block.getY() + 1;
            Location location2 = new Location((World)object, (double)n5 + 0.5, (double)n7, (double)n6 + 0.5);
            if (!this.safeGround(block) || !this.isAirLike(((World)object).getBlockAt(n5, n7, n6).getType()) || !this.isAirLike(((World)object).getBlockAt(n5, n7 + 1, n6).getType()) || this.insideSpawn(location2) || this.claimManager != null && this.claimManager.exists(location2) || this.jailManager != null && this.jailManager.isInside(location2)) continue;
            location = location2;
            break;
        }
        if (location == null) {
            this.err((CommandSender)player, "Ik kon geen veilige RTP-locatie vinden. Probeer het zo nog een keer.");
            return true;
        }
        player.teleport(location);
        this.rtpCooldown.put(player.getUniqueId(), l2);
        this.ok((CommandSender)player, "Je bent willekeurig geteleporteerd naar \u00a7e" + ((World)object).getName() + " \u00a77(X " + location.getBlockX() + ", Z " + location.getBlockZ() + ").");
        return true;
    }

    private boolean safeGround(Block block) {
        Material material = block.getType();
        if (!material.isSolid()) {
            return false;
        }
        String string = material.name();
        return !string.equals("BEDROCK") && !string.equals("CACTUS") && !string.equals("MAGMA_BLOCK") && !string.contains("CAMPFIRE") && !string.contains("FIRE") && !string.equals("POWDER_SNOW");
    }

    private boolean isAirLike(Material material) {
        return material.name().endsWith("AIR");
    }

    private boolean containsIgnoreCase(Collection<String> collection, String string) {
        for (String string2 : collection) {
            if (!string2.equalsIgnoreCase(string)) continue;
            return true;
        }
        return false;
    }

    private boolean npcAdmin(CommandSender commandSender) {
        return commandSender.hasPermission("onzesmp.admin") || commandSender.hasPermission("onzesmp.npc.admin");
    }

    private boolean handleNpc(CommandSender commandSender, String[] stringArray) {
        if (!this.npcAdmin(commandSender)) {
            this.err(commandSender, "Je hebt geen toestemming voor NPC-beheer.");
            return true;
        }
        if (!(commandSender instanceof Player)) {
            this.err(commandSender, "Gebruik NPC-beheer in-game.");
            return true;
        }
        Player player = (Player)commandSender;
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("help")) {
            this.npcHelp(player);
            return true;
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("create")) {
            if (stringArray.length < 2) {
                this.err((CommandSender)player, "Gebruik /npc create <naam>.");
                return true;
            }
            String string2 = this.nextNpcId();
            String string3 = this.join(stringArray, 1);
            NpcRecord npcRecord2 = NpcRecord.fromLocation(string2, string3, player.getLocation());
            this.npcs.put(string2, npcRecord2);
            this.saveNpcs();
            Entity entity = this.spawnNpc(npcRecord2);
            if (entity == null) {
                this.err((CommandSender)player, "NPC kon niet worden gespawned.");
                return true;
            }
            this.selectedNpc.put(player.getUniqueId(), string2);
            this.ok((CommandSender)player, "NPC \u00a7e" + string3 + "\u00a7f gemaakt met ID \u00a7b" + string2 + "\u00a7f en direct geselecteerd.");
            this.msg((CommandSender)player, "Gebruik \u00a7e/npc command <command> \u00a7fof \u00a7e/npc console <command>\u00a7f om een klikactie in te stellen.");
            return true;
        }
        if (string.equals("select")) {
            NpcRecord npcRecord3 = stringArray.length >= 2 ? this.findNpc(stringArray[1]) : this.nearestNpc(player, 6.0);
            if (npcRecord3 == null) {
                this.err((CommandSender)player, "Geen NPC gevonden. Kijk dichterbij of gebruik /npc select <id|naam>.");
                return true;
            }
            this.selectedNpc.put(player.getUniqueId(), npcRecord3.id);
            this.ok((CommandSender)player, "NPC \u00a7e" + npcRecord3.name + " \u00a77(" + npcRecord3.id + ") \u00a7fis geselecteerd.");
            return true;
        }
        if (string.equals("list")) {
            if (this.npcs.isEmpty()) {
                this.msg((CommandSender)player, "Er zijn nog geen OnzeSMP NPC's.");
                return true;
            }
            this.msg((CommandSender)player, "\u00a7d\u00a7lNPC's \u00a78\u00bb \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", this.npcs.values().stream().map(npcRecord -> npcRecord.id + "=" + npcRecord.name).toList()));
            return true;
        }
        NpcRecord npcRecord4 = this.selected(player);
        if (npcRecord4 == null) {
            this.err((CommandSender)player, "Selecteer eerst een NPC met /npc select.");
            return true;
        }
        switch (string) {
            case "name": {
                if (stringArray.length < 2) {
                    this.err((CommandSender)player, "Gebruik /npc name <nieuwe naam>.");
                    return true;
                }
                npcRecord4.name = this.join(stringArray, 1);
                this.updateEntity(npcRecord4);
                this.saveNpcs();
                this.ok((CommandSender)player, "NPC-naam veranderd naar \u00a7e" + npcRecord4.name + "\u00a7f.");
                break;
            }
            case "command": {
                if (stringArray.length < 2) {
                    this.err((CommandSender)player, "Gebruik /npc command <command>.");
                    return true;
                }
                npcRecord4.mode = "player";
                npcRecord4.command = this.stripSlash(this.join(stringArray, 1));
                this.saveNpcs();
                this.ok((CommandSender)player, "NPC voert bij rechtsklik als speler uit: \u00a7e/" + npcRecord4.command);
                break;
            }
            case "console": {
                if (stringArray.length < 2) {
                    this.err((CommandSender)player, "Gebruik /npc console <command>.");
                    return true;
                }
                npcRecord4.mode = "console";
                npcRecord4.command = this.stripSlash(this.join(stringArray, 1));
                this.saveNpcs();
                this.ok((CommandSender)player, "NPC voert bij rechtsklik via console uit: \u00a7e" + npcRecord4.command + "\u00a7f. Gebruik %player% voor de spelernaam.");
                break;
            }
            case "clearcommand": {
                npcRecord4.command = "";
                this.saveNpcs();
                this.ok((CommandSender)player, "NPC-command verwijderd.");
                break;
            }
            case "tp": {
                npcRecord4.setLocation(player.getLocation());
                Entity entity = this.findNpcEntity(npcRecord4);
                if (entity != null) {
                    entity.teleport(player.getLocation());
                } else {
                    this.spawnNpc(npcRecord4);
                }
                this.saveNpcs();
                this.ok((CommandSender)player, "NPC is naar jouw locatie verplaatst.");
                break;
            }
            case "remove": 
            case "delete": {
                Entity entity = this.findNpcEntity(npcRecord4);
                if (entity != null) {
                    entity.remove();
                }
                this.npcs.remove(npcRecord4.id);
                this.selectedNpc.remove(player.getUniqueId());
                this.saveNpcs();
                this.ok((CommandSender)player, "NPC \u00a7e" + npcRecord4.name + "\u00a7f verwijderd.");
                break;
            }
            case "info": {
                this.msg((CommandSender)player, "\u00a7dNPC \u00a78\u00bb \u00a7fID: \u00a7b" + npcRecord4.id + " \u00a78| \u00a7fNaam: \u00a7e" + npcRecord4.name + " \u00a78| \u00a7fMode: \u00a7a" + npcRecord4.mode + " \u00a78| \u00a7fCommand: \u00a77" + (npcRecord4.command.isBlank() ? "geen" : npcRecord4.command));
                break;
            }
            default: {
                this.npcHelp(player);
            }
        }
        return true;
    }

    private void npcHelp(Player player) {
        this.msg((CommandSender)player, "\u00a7d\u00a7lNPC beheer \u00a78\u00bb \u00a7f/npc create <naam>, /npc select [id|naam], /npc name <naam>, /npc command <cmd>, /npc console <cmd>, /npc clearcommand, /npc tp, /npc info, /npc list, /npc remove");
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onNpcClick(PlayerInteractEntityEvent playerInteractEntityEvent) {
        if (playerInteractEntityEvent.getHand() != null && playerInteractEntityEvent.getHand() != EquipmentSlot.HAND) {
            return;
        }
        String string = this.npcId(playerInteractEntityEvent.getRightClicked());
        if (string == null) {
            return;
        }
        playerInteractEntityEvent.setCancelled(true);
        NpcRecord npcRecord = this.npcs.get(string);
        if (npcRecord == null || npcRecord.command == null || npcRecord.command.isBlank()) {
            this.msg((CommandSender)playerInteractEntityEvent.getPlayer(), "Deze NPC heeft nog geen actie.");
            return;
        }
        String string2 = npcRecord.command.replace("%player%", playerInteractEntityEvent.getPlayer().getName());
        if (npcRecord.mode.equalsIgnoreCase("console")) {
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)string2);
        } else {
            Bukkit.dispatchCommand((CommandSender)playerInteractEntityEvent.getPlayer(), (String)string2);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onNpcDamage(EntityDamageEvent entityDamageEvent) {
        if (this.npcId(entityDamageEvent.getEntity()) != null) {
            entityDamageEvent.setCancelled(true);
        }
    }

    private String npcId(Entity entity) {
        if (entity == null) {
            return null;
        }
        for (String string : entity.getScoreboardTags()) {
            if (!string.startsWith("onzesmp_npc:")) continue;
            return string.substring("onzesmp_npc:".length());
        }
        return null;
    }

    private NpcRecord selected(Player player) {
        String string = this.selectedNpc.get(player.getUniqueId());
        return string == null ? null : this.npcs.get(string);
    }

    private NpcRecord nearestNpc(Player player, double d) {
        NpcRecord npcRecord = null;
        double d2 = d * d;
        for (Entity entity : player.getWorld().getNearbyEntities(player.getLocation(), d, d, d)) {
            double d3;
            String string = this.npcId(entity);
            if (string == null || !((d3 = entity.getLocation().distanceSquared(player.getLocation())) <= d2)) continue;
            d2 = d3;
            npcRecord = this.npcs.get(string);
        }
        return npcRecord;
    }

    private NpcRecord findNpc(String string) {
        NpcRecord npcRecord = this.npcs.get(string.toLowerCase(Locale.ROOT));
        if (npcRecord != null) {
            return npcRecord;
        }
        for (NpcRecord npcRecord2 : this.npcs.values()) {
            if (!npcRecord2.name.equalsIgnoreCase(string)) continue;
            return npcRecord2;
        }
        return null;
    }

    private String nextNpcId() {
        int n = 1;
        while (this.npcs.containsKey("npc-" + n)) {
            ++n;
        }
        return "npc-" + n;
    }

    private void spawnAllNpcs() {
        for (NpcRecord npcRecord : this.npcs.values()) {
            if (this.findNpcEntity(npcRecord) != null) continue;
            this.spawnNpc(npcRecord);
        }
    }

    private Entity spawnNpc(NpcRecord npcRecord) {
        World world = Bukkit.getWorld((String)npcRecord.world);
        if (world == null) {
            return null;
        }
        Location location = npcRecord.location(world);
        Entity entity = this.findNpcEntity(npcRecord);
        if (entity != null) {
            return entity;
        }
        Entity entity2 = world.spawnEntity(location, EntityType.VILLAGER);
        if (!(entity2 instanceof Villager)) {
            entity2.remove();
            return null;
        }
        Villager villager = (Villager)entity2;
        villager.setAI(false);
        villager.setInvulnerable(true);
        villager.setSilent(true);
        villager.setPersistent(true);
        villager.setCollidable(false);
        villager.addScoreboardTag("onzesmp_npc:" + npcRecord.id);
        villager.setCustomName(this.color(npcRecord.name));
        villager.setCustomNameVisible(true);
        return villager;
    }

    private Entity findNpcEntityOriginal230(NpcRecord npcRecord) {
        World world = Bukkit.getWorld((String)npcRecord.world);
        if (world == null) {
            return null;
        }
        Location location = npcRecord.location(world);
        for (Entity entity : world.getNearbyEntities(location, 4.0, 4.0, 4.0)) {
            if (!entity.getScoreboardTags().contains("onzesmp_npc:" + npcRecord.id)) continue;
            return entity;
        }
        return null;
    }

    private void updateEntity(NpcRecord npcRecord) {
        Entity entity = this.findNpcEntity(npcRecord);
        if (entity != null) {
            entity.setCustomName(this.color(npcRecord.name));
            entity.setCustomNameVisible(true);
        }
    }

    private String color(String string) {
        return string.replace('&', '\u00a7');
    }

    private String stripSlash(String string) {
        return string.startsWith("/") ? string.substring(1) : string;
    }

    private String join(String[] stringArray, int n) {
        return String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, n, stringArray.length));
    }

    private void loadNpcs() {
        Object object;
        Object object2;
        this.npcs.clear();
        if (!this.npcFile.exists()) {
            return;
        }
        Properties properties = new Properties();
        try {
            object2 = new InputStreamReader((InputStream)new FileInputStream(this.npcFile), StandardCharsets.UTF_8);
            try {
                properties.load((Reader)object2);
            }
            finally {
                ((Reader)object2).close();
            }
        }
        catch (IOException iOException) {
            this.plugin.getLogger().warning("Kon npcs.properties niet lezen: " + iOException.getMessage());
            return;
        }
        object2 = new TreeSet();
        for (String string : properties.stringPropertyNames()) {
            if (!string.startsWith("npc.") || ((String[])(object = string.split("\\."))).length < 3) continue;
            ((TreeSet)object2).add(((String[])object)[1]);
        }
        Iterator<String> iterator = ((TreeSet)object2).iterator();
        while (iterator.hasNext()) {
            String string;
            string = iterator.next();
            object = "npc." + string + ".";
            try {
                NpcRecord npcRecord = new NpcRecord();
                npcRecord.id = properties.getProperty((String)object + "id", string);
                npcRecord.name = properties.getProperty((String)object + "name", npcRecord.id);
                npcRecord.world = properties.getProperty((String)object + "world", "world");
                npcRecord.x = Double.parseDouble(properties.getProperty((String)object + "x", "0"));
                npcRecord.y = Double.parseDouble(properties.getProperty((String)object + "y", "64"));
                npcRecord.z = Double.parseDouble(properties.getProperty((String)object + "z", "0"));
                npcRecord.yaw = Float.parseFloat(properties.getProperty((String)object + "yaw", "0"));
                npcRecord.pitch = Float.parseFloat(properties.getProperty((String)object + "pitch", "0"));
                npcRecord.mode = properties.getProperty((String)object + "mode", "player");
                npcRecord.command = properties.getProperty((String)object + "command", "");
                this.npcs.put(npcRecord.id.toLowerCase(Locale.ROOT), npcRecord);
            }
            catch (Exception exception) {}
        }
    }

    private void saveNpcs() {
        this.plugin.getDataFolder().mkdirs();
        Properties properties = new Properties();
        for (NpcRecord npcRecord : this.npcs.values()) {
            String string = npcRecord.id.toLowerCase(Locale.ROOT);
            String string2 = "npc." + string + ".";
            properties.setProperty(string2 + "id", string);
            properties.setProperty(string2 + "name", npcRecord.name);
            properties.setProperty(string2 + "world", npcRecord.world);
            properties.setProperty(string2 + "x", Double.toString(npcRecord.x));
            properties.setProperty(string2 + "y", Double.toString(npcRecord.y));
            properties.setProperty(string2 + "z", Double.toString(npcRecord.z));
            properties.setProperty(string2 + "yaw", Float.toString(npcRecord.yaw));
            properties.setProperty(string2 + "pitch", Float.toString(npcRecord.pitch));
            properties.setProperty(string2 + "mode", npcRecord.mode);
            properties.setProperty(string2 + "command", npcRecord.command == null ? "" : npcRecord.command);
        }
        try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter((OutputStream)new FileOutputStream(this.npcFile), StandardCharsets.UTF_8);){
            properties.store(outputStreamWriter, "OnzeSMP NPCs");
        }
        catch (IOException iOException) {
            this.plugin.getLogger().warning("Kon npcs.properties niet opslaan: " + iOException.getMessage());
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("rtp") && stringArray.length == 1) {
            return this.filter(this.plugin.getConfig().getStringList("rtp.allowed-worlds"), stringArray[0]);
        }
        if (string2.equals("npc")) {
            if (stringArray.length == 1) {
                return this.filter(List.of("create", "select", "name", "command", "console", "clearcommand", "tp", "info", "list", "remove", "help"), stringArray[0]);
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("select")) {
                return this.filter(new ArrayList<String>(this.npcs.keySet()), stringArray[1]);
            }
        }
        return List.of();
    }

    private List<String> filter(Collection<String> collection, String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : collection) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private Entity findNpcEntity(NpcRecord npcRecord) {
        return (Entity)FeaturePatch230.findNpcEntity(this, npcRecord);
    }

    private static final class Selection {
        Location lastBreak;
        Location corner1;
        Location corner2;
        String name;

        private Selection() {
        }
    }

    private static final class NpcRecord {
        String id;
        String name;
        String world;
        String mode = "player";
        String command = "";
        double x;
        double y;
        double z;
        float yaw;
        float pitch;

        private NpcRecord() {
        }

        static NpcRecord fromLocation(String string, String string2, Location location) {
            NpcRecord npcRecord = new NpcRecord();
            npcRecord.id = string;
            npcRecord.name = string2;
            npcRecord.setLocation(location);
            return npcRecord;
        }

        void setLocation(Location location) {
            this.world = location.getWorld().getName();
            this.x = location.getX();
            this.y = location.getY();
            this.z = location.getZ();
            this.yaw = location.getYaw();
            this.pitch = location.getPitch();
        }

        Location location(World world) {
            return new Location(world, this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }
}

