/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.World$Environment
 *  org.bukkit.block.Block
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Hanging
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.hanging.HangingBreakByEntityEvent
 *  org.bukkit.event.hanging.HangingPlaceEvent
 *  org.bukkit.event.player.PlayerBucketEmptyEvent
 *  org.bukkit.event.player.PlayerBucketFillEvent
 *  org.bukkit.event.player.PlayerChangedWorldEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerPortalEvent
 *  org.bukkit.event.player.PlayerTeleportEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 *  org.bukkit.projectiles.ProjectileSource
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;

public final class ClaimWorldUpgrade165
implements Listener,
CommandExecutor,
TabCompleter {
    private static final String END_PATH = "world-locks.end";
    private static final String NETHER_PATH = "world-locks.nether";
    private static final long NOTICE_COOLDOWN_MS = 1200L;
    private static volatile boolean initialized;
    private static JavaPlugin plugin;
    private static ClaimManager claims;
    private static ClaimWorldUpgrade165 instance;
    private final Map<UUID, Long> noticeCooldown = new HashMap<UUID, Long>();

    private ClaimWorldUpgrade165() {
    }

    public static synchronized void init(Object object) {
        if (initialized) {
            return;
        }
        if (!(object instanceof JavaPlugin)) {
            return;
        }
        JavaPlugin javaPlugin = (JavaPlugin)object;
        ClaimManager claimManager = ClaimWorldUpgrade165.findClaimManager(object);
        if (claimManager == null) {
            javaPlugin.getLogger().severe("Claim/WorldLock upgrade kon ClaimManager niet vinden; uitbreiding niet geladen.");
            return;
        }
        plugin = javaPlugin;
        claims = claimManager;
        instance = new ClaimWorldUpgrade165();
        javaPlugin.getServer().getPluginManager().registerEvents((Listener)instance, (Plugin)javaPlugin);
        instance.bind("endlock");
        instance.bind("netherlock");
        initialized = true;
        if (ClaimWorldUpgrade165.isLocked(World.Environment.THE_END)) {
            instance.evacuate(World.Environment.THE_END);
        }
        if (ClaimWorldUpgrade165.isLocked(World.Environment.NETHER)) {
            instance.evacuate(World.Environment.NETHER);
        }
        javaPlugin.getLogger().info("Claim trust upgrade + End/Nether locks actief.");
    }

    private static ClaimManager findClaimManager(Object object) {
        try {
            Field field = object.getClass().getField("claimManager");
            field.setAccessible(true);
            Object object2 = field.get(object);
            return object2 instanceof ClaimManager ? (ClaimManager)object2 : null;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private void bind(String string) {
        PluginCommand pluginCommand = plugin.getCommand(string);
        if (pluginCommand == null) {
            plugin.getLogger().severe("Command /" + string + " ontbreekt in plugin.yml.");
            return;
        }
        pluginCommand.setExecutor((CommandExecutor)this);
        pluginCommand.setTabCompleter((TabCompleter)this);
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        int n;
        boolean bl;
        String string2;
        World.Environment environment;
        if (!commandSender.hasPermission("onzesmp.admin")) {
            MessageUtil.send(commandSender, MessageUtil.error("Je hebt geen permissie voor deze command."));
            return true;
        }
        String string3 = command.getName().toLowerCase(Locale.ROOT);
        if (string3.equals("endlock")) {
            environment = World.Environment.THE_END;
            string2 = "End";
        } else if (string3.equals("netherlock")) {
            environment = World.Environment.NETHER;
            string2 = "Nether";
        } else {
            return false;
        }
        boolean bl2 = ClaimWorldUpgrade165.isLocked(environment);
        if (stringArray.length > 1) {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /" + string3 + " [on|off|status]."));
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("status")) {
            MessageUtil.send(commandSender, MessageUtil.normal(string2 + " lock staat " + (bl2 ? "AAN" : "UIT") + "."));
            return true;
        }
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("toggle")) {
            bl = !bl2;
        } else if (ClaimWorldUpgrade165.isOn(stringArray[0])) {
            bl = true;
        } else if (ClaimWorldUpgrade165.isOff(stringArray[0])) {
            bl = false;
        } else {
            MessageUtil.send(commandSender, MessageUtil.error("Gebruik /" + string3 + " [on|off|status]."));
            return true;
        }
        ClaimWorldUpgrade165.setLocked(environment, bl);
        int n2 = n = bl ? this.evacuate(environment) : 0;
        if (bl) {
            MessageUtil.send(commandSender, MessageUtil.success(string2 + " is GELockt. " + n + " speler(s) naar spawn gestuurd."));
        } else {
            MessageUtil.send(commandSender, MessageUtil.success(string2 + " is weer OPEN."));
        }
        return true;
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length != 1) {
            return Collections.emptyList();
        }
        String string2 = stringArray[0].toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : new String[]{"on", "off", "status"}) {
            if (!string3.startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static boolean isOn(String string) {
        return string.equalsIgnoreCase("on") || string.equalsIgnoreCase("aan") || string.equalsIgnoreCase("lock");
    }

    private static boolean isOff(String string) {
        return string.equalsIgnoreCase("off") || string.equalsIgnoreCase("uit") || string.equalsIgnoreCase("unlock");
    }

    private static String path(World.Environment environment) {
        return environment == World.Environment.THE_END ? END_PATH : NETHER_PATH;
    }

    private static boolean isLocked(World.Environment environment) {
        if (plugin == null) {
            return false;
        }
        if (environment != World.Environment.THE_END && environment != World.Environment.NETHER) {
            return false;
        }
        return plugin.getConfig().getBoolean(ClaimWorldUpgrade165.path(environment), false);
    }

    private static void setLocked(World.Environment environment, boolean bl) {
        plugin.getConfig().set(ClaimWorldUpgrade165.path(environment), (Object)bl);
        plugin.saveConfig();
    }

    private int evacuate(World.Environment environment) {
        int n = 0;
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getWorld() == null || player.getWorld().getEnvironment() != environment || !this.sendToSpawn(player, ClaimWorldUpgrade165.worldLabel(environment) + " is momenteel gesloten.")) continue;
            ++n;
        }
        return n;
    }

    private static String worldLabel(World.Environment environment) {
        return environment == World.Environment.THE_END ? "De End" : "De Nether";
    }

    private boolean sendToSpawn(Player player, String string) {
        Location location = ClaimWorldUpgrade165.configuredSpawn();
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error(string + " Server spawn kon niet worden gevonden."));
            return false;
        }
        boolean bl = player.teleport(location);
        if (bl) {
            MessageUtil.send((CommandSender)player, MessageUtil.error(string + " Je bent naar spawn gestuurd."));
        }
        return bl;
    }

    private static Location configuredSpawn() {
        try {
            File file = new File(plugin.getDataFolder(), "spawn.yml");
            YamlConfiguration yamlConfiguration = YamlConfiguration.loadConfiguration((File)file);
            ConfigurationSection configurationSection = yamlConfiguration.getConfigurationSection("spawn");
            Location location = LocationUtil.load(configurationSection);
            if (location != null && location.getWorld() != null && location.getWorld().getEnvironment() == World.Environment.NORMAL) {
                return location;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        for (World world : Bukkit.getWorlds()) {
            if (world == null || world.getEnvironment() != World.Environment.NORMAL) continue;
            return world.getSpawnLocation();
        }
        return null;
    }

    private static World.Environment targetEnvironment(Location location) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        return location.getWorld().getEnvironment();
    }

    private boolean blockLockedDestination(Player player, Location location) {
        World.Environment environment = ClaimWorldUpgrade165.targetEnvironment(location);
        if (environment == null || !ClaimWorldUpgrade165.isLocked(environment)) {
            return false;
        }
        this.notice(player, ClaimWorldUpgrade165.worldLabel(environment) + " is momenteel gesloten.");
        return true;
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onPortal(PlayerPortalEvent playerPortalEvent) {
        if (this.blockLockedDestination(playerPortalEvent.getPlayer(), playerPortalEvent.getTo())) {
            playerPortalEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onTeleport(PlayerTeleportEvent playerTeleportEvent) {
        if (this.blockLockedDestination(playerTeleportEvent.getPlayer(), playerTeleportEvent.getTo())) {
            playerTeleportEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onWorldChange(PlayerChangedWorldEvent playerChangedWorldEvent) {
        Player player = playerChangedWorldEvent.getPlayer();
        World world = player.getWorld();
        if (world != null && ClaimWorldUpgrade165.isLocked(world.getEnvironment())) {
            this.sendToSpawn(player, ClaimWorldUpgrade165.worldLabel(world.getEnvironment()) + " is momenteel gesloten.");
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        Player player = playerJoinEvent.getPlayer();
        World world = player.getWorld();
        if (world != null && ClaimWorldUpgrade165.isLocked(world.getEnvironment())) {
            this.sendToSpawn(player, ClaimWorldUpgrade165.worldLabel(world.getEnvironment()) + " is momenteel gesloten.");
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onSetHome(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        Block block = playerInteractEvent.getClickedBlock();
        if (block != null && ClaimWorldUpgrade165.denied(playerInteractEvent.getPlayer(), block.getLocation())) {
            playerInteractEvent.setCancelled(true);
            this.claimDenied(playerInteractEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onInteractEntity(PlayerInteractEntityEvent playerInteractEntityEvent) {
        Entity entity = playerInteractEntityEvent.getRightClicked();
        if (entity != null && ClaimWorldUpgrade165.denied(playerInteractEntityEvent.getPlayer(), entity.getLocation())) {
            playerInteractEntityEvent.setCancelled(true);
            this.claimDenied(playerInteractEntityEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onBucketEmpty(PlayerBucketEmptyEvent playerBucketEmptyEvent) {
        Block block = playerBucketEmptyEvent.getBlockClicked();
        if (block == null) {
            return;
        }
        Block block2 = block.getRelative(playerBucketEmptyEvent.getBlockFace());
        if (block2 != null && ClaimWorldUpgrade165.denied(playerBucketEmptyEvent.getPlayer(), block2.getLocation())) {
            playerBucketEmptyEvent.setCancelled(true);
            this.claimDenied(playerBucketEmptyEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onBucketFill(PlayerBucketFillEvent playerBucketFillEvent) {
        Block block = playerBucketFillEvent.getBlockClicked();
        if (block != null && ClaimWorldUpgrade165.denied(playerBucketFillEvent.getPlayer(), block.getLocation())) {
            playerBucketFillEvent.setCancelled(true);
            this.claimDenied(playerBucketFillEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onEntityDamage(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        Entity entity = entityDamageByEntityEvent.getEntity();
        if (entity instanceof Player) {
            return;
        }
        Player player = ClaimWorldUpgrade165.playerDamager(entityDamageByEntityEvent.getDamager());
        if (player != null && entity != null && ClaimWorldUpgrade165.denied(player, entity.getLocation())) {
            entityDamageByEntityEvent.setCancelled(true);
            this.claimDenied(player);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onHangingPlace(HangingPlaceEvent hangingPlaceEvent) {
        Player player = hangingPlaceEvent.getPlayer();
        Hanging hanging = hangingPlaceEvent.getEntity();
        if (player != null && hanging != null && ClaimWorldUpgrade165.denied(player, hanging.getLocation())) {
            hangingPlaceEvent.setCancelled(true);
            this.claimDenied(player);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onHangingBreak(HangingBreakByEntityEvent hangingBreakByEntityEvent) {
        Player player = ClaimWorldUpgrade165.playerDamager(hangingBreakByEntityEvent.getRemover());
        Hanging hanging = hangingBreakByEntityEvent.getEntity();
        if (player != null && hanging != null && ClaimWorldUpgrade165.denied(player, hanging.getLocation())) {
            hangingBreakByEntityEvent.setCancelled(true);
            this.claimDenied(player);
        }
    }

    private static Player playerDamager(Entity entity) {
        ProjectileSource projectileSource;
        if (entity instanceof Player) {
            return (Player)entity;
        }
        if (entity instanceof Projectile && (projectileSource = ((Projectile)entity).getShooter()) instanceof Player) {
            return (Player)projectileSource;
        }
        return null;
    }

    private static boolean denied(Player player, Location location) {
        return location != null && claims.exists(location) && !claims.trusted(player, location);
    }

    private void claimDenied(Player player) {
        this.notice(player, "Je bent niet vertrouwd in deze claim.");
    }

    private void notice(Player player, String string) {
        long l = System.currentTimeMillis();
        UUID uUID = player.getUniqueId();
        Long l2 = this.noticeCooldown.get(uUID);
        if (l2 != null && l - l2 < 1200L) {
            return;
        }
        this.noticeCooldown.put(uUID, l);
        MessageUtil.send((CommandSender)player, MessageUtil.error(string));
    }

    private static String playerName(Player player) {
        try {
            Method method = player.getClass().getMethod("getName", new Class[0]);
            Object object = method.invoke(player, new Object[0]);
            return object == null ? "speler" : String.valueOf(object);
        }
        catch (Throwable throwable) {
            return "speler";
        }
    }
}

