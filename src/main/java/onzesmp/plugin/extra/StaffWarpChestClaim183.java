/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.block.BlockPlaceEvent
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class StaffWarpChestClaim183
implements CommandExecutor,
TabCompleter,
Listener {
    private static final String P = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private final JavaPlugin plugin;
    private final File dataFile;
    private final Map<String, Region> regions = new LinkedHashMap<String, Region>();
    private final Map<UUID, Location> pos1 = new HashMap<UUID, Location>();
    private final Map<UUID, Location> pos2 = new HashMap<UUID, Location>();
    private Object warpManager;
    private Object claimManager;

    private StaffWarpChestClaim183(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.dataFile = new File(javaPlugin.getDataFolder(), "staff-chest-claims.properties");
        this.warpManager = StaffWarpChestClaim183.resolveWarpManager(javaPlugin);
        this.claimManager = StaffWarpChestClaim183.fieldDeep(javaPlugin, "claimManager");
        this.load();
    }

    public static void init(JavaPlugin javaPlugin) {
        try {
            StaffWarpChestClaim183 staffWarpChestClaim183 = new StaffWarpChestClaim183(javaPlugin);
            staffWarpChestClaim183.hook("staffwarp");
            staffWarpChestClaim183.hook("staffclaim");
            javaPlugin.getServer().getPluginManager().registerEvents((Listener)staffWarpChestClaim183, (Plugin)javaPlugin);
            javaPlugin.getLogger().info("StaffWarpChestClaim183 geladen: staffwarps + " + staffWarpChestClaim183.regions.size() + " chest-only staffclaims.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("StaffWarpChestClaim183 kon niet laden: " + StaffWarpChestClaim183.root(throwable));
        }
    }

    private void hook(String string) {
        PluginCommand pluginCommand = this.plugin.getCommand(string);
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)this);
            pluginCommand.setTabCompleter((TabCompleter)this);
        }
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        try {
            if (command.getName().equalsIgnoreCase("staffwarp")) {
                return this.staffWarp(commandSender, stringArray);
            }
            if (command.getName().equalsIgnoreCase("staffclaim")) {
                return this.staffClaim(commandSender, stringArray);
            }
        }
        catch (Throwable throwable) {
            this.send(commandSender, "\u00a7cCommand fout: \u00a77" + StaffWarpChestClaim183.root(throwable));
            this.plugin.getLogger().warning("Staff warp/claim command fout: " + StaffWarpChestClaim183.root(throwable));
            return true;
        }
        return false;
    }

    private boolean staffWarp(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender.hasPermission("onzesmp.staff.managewarps") || commandSender.hasPermission("onzesmp.admin") || commandSender.isOp())) {
            return this.noPerm(commandSender);
        }
        if (!(commandSender instanceof Player)) {
            return this.usage(commandSender, "/staffwarp <set|delete|tp|list> [naam]");
        }
        Player player = (Player)commandSender;
        if (this.warpManager == null) {
            this.warpManager = StaffWarpChestClaim183.resolveWarpManager(this.plugin);
        }
        if (this.warpManager == null) {
            this.send(commandSender, "\u00a7cWarpManager niet gevonden.");
            return true;
        }
        if (stringArray.length == 0) {
            return this.usage(commandSender, "/staffwarp <set|delete|tp|list> [naam]");
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("set") || string.equals("create") || string.equals("maak")) {
            if (stringArray.length < 2) {
                return this.usage(commandSender, "/staffwarp set <naam>");
            }
            StaffWarpChestClaim183.call(this.warpManager, "setWarp", player, stringArray[1]);
            this.send(commandSender, "\u00a77Deze warp is nu voor spelers bereikbaar met \u00a7b/warp " + StaffWarpChestClaim183.safe(stringArray[1]) + "\u00a77.");
            return true;
        }
        if (string.equals("delete") || string.equals("remove") || string.equals("verwijder")) {
            if (stringArray.length < 2) {
                return this.usage(commandSender, "/staffwarp delete <naam>");
            }
            StaffWarpChestClaim183.call(this.warpManager, "deleteWarp", player, stringArray[1]);
            return true;
        }
        if (string.equals("tp") || string.equals("teleport")) {
            if (stringArray.length < 2) {
                return this.usage(commandSender, "/staffwarp tp <naam>");
            }
            StaffWarpChestClaim183.call(this.warpManager, "teleport", player, stringArray[1]);
            return true;
        }
        if (string.equals("list") || string.equals("lijst")) {
            Object object = StaffWarpChestClaim183.call(this.warpManager, "getWarps", new Object[0]);
            this.send(commandSender, "\u00a7bStaff/Server warps: \u00a7f" + (object instanceof Collection ? String.join((CharSequence)"\u00a77, \u00a7f", StaffWarpChestClaim183.toStrings((Collection)object)) : "geen"));
            return true;
        }
        StaffWarpChestClaim183.call(this.warpManager, "teleport", player, stringArray[0]);
        return true;
    }

    private boolean staffClaim(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender.hasPermission("onzesmp.staff.manageclaims") || commandSender.hasPermission("onzesmp.admin") || commandSender.isOp())) {
            return this.noPerm(commandSender);
        }
        if (!(commandSender instanceof Player)) {
            return this.usage(commandSender, "/staffclaim <pos1|pos2|create|delete|list|info> [naam]");
        }
        Player player = (Player)commandSender;
        if (stringArray.length == 0) {
            return this.claimHelp(commandSender);
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("pos1") || string.equals("1")) {
            this.pos1.put(player.getUniqueId(), player.getLocation());
            this.send(commandSender, "\u00a7aPositie 1 gezet \u00a77op \u00a7f" + StaffWarpChestClaim183.shortLoc(player.getLocation()) + "\u00a77.");
            return true;
        }
        if (string.equals("pos2") || string.equals("2")) {
            this.pos2.put(player.getUniqueId(), player.getLocation());
            this.send(commandSender, "\u00a7aPositie 2 gezet \u00a77op \u00a7f" + StaffWarpChestClaim183.shortLoc(player.getLocation()) + "\u00a77.");
            return true;
        }
        if (string.equals("create") || string.equals("set") || string.equals("maak")) {
            if (stringArray.length < 2) {
                return this.usage(commandSender, "/staffclaim create <naam>");
            }
            String string2 = StaffWarpChestClaim183.key(stringArray[1]);
            if (!string2.matches("[a-z0-9_-]{1,24}")) {
                this.send(commandSender, "\u00a7cNaam mag alleen a-z, 0-9, _ en - bevatten (max 24).");
                return true;
            }
            Location location = this.pos1.get(player.getUniqueId());
            Location location2 = this.pos2.get(player.getUniqueId());
            if (location == null || location2 == null) {
                this.send(commandSender, "\u00a7cZet eerst \u00a7f/staffclaim pos1 \u00a7cen \u00a7f/staffclaim pos2\u00a7c.");
                return true;
            }
            if (location.getWorld() == null || location2.getWorld() == null || !location.getWorld().getUID().equals(location2.getWorld().getUID())) {
                this.send(commandSender, "\u00a7cBeide posities moeten in dezelfde wereld staan.");
                return true;
            }
            World world = location.getWorld();
            int n = Math.min(location.getBlockX(), location2.getBlockX());
            int n2 = Math.max(location.getBlockX(), location2.getBlockX());
            int n3 = Math.min(location.getBlockZ(), location2.getBlockZ());
            int n4 = Math.max(location.getBlockZ(), location2.getBlockZ());
            int n5 = world.getMinHeight();
            int n6 = world.getMaxHeight() - 1;
            Region region = new Region(string2, world.getUID(), world.getName(), n, n2, n5, n6, n3, n4);
            for (Region region2 : this.regions.values()) {
                if (!region2.overlaps(region)) continue;
                this.send(commandSender, "\u00a7cDit overlapt staffclaim \u00a7f" + region2.name + "\u00a7c.");
                return true;
            }
            if (this.overlapsNormalOrReserved(world, n, n2, n3, n4)) {
                this.send(commandSender, "\u00a7cDit gebied overlapt een normale claim, SpawnProtect, jail of ander gereserveerd gebied.");
                return true;
            }
            this.regions.put(string2, region);
            this.save();
            this.send(commandSender, "\u00a7aChest-only staffclaim \u00a7f" + string2 + " \u00a7aaangemaakt. \u00a77Spelers kunnen hier alleen chests openen.");
            return true;
        }
        if (string.equals("delete") || string.equals("remove") || string.equals("verwijder")) {
            if (stringArray.length < 2) {
                return this.usage(commandSender, "/staffclaim delete <naam>");
            }
            Region region = this.regions.remove(StaffWarpChestClaim183.key(stringArray[1]));
            if (region == null) {
                this.send(commandSender, "\u00a7cStaffclaim niet gevonden.");
                return true;
            }
            this.save();
            this.send(commandSender, "\u00a7aStaffclaim \u00a7f" + region.name + " \u00a7averwijderd.");
            return true;
        }
        if (string.equals("list") || string.equals("lijst")) {
            if (this.regions.isEmpty()) {
                this.send(commandSender, "\u00a77Er zijn nog geen chest-only staffclaims.");
            } else {
                this.send(commandSender, "\u00a7bChest-only staffclaims: \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", this.regions.keySet()));
            }
            return true;
        }
        if (string.equals("info")) {
            Region region = this.at(player.getLocation());
            if (region == null) {
                this.send(commandSender, "\u00a77Je staat niet in een chest-only staffclaim.");
                return true;
            }
            this.send(commandSender, "\u00a7b" + region.name + " \u00a78\u2022 \u00a77wereld \u00a7f" + region.worldName + " \u00a78\u2022 \u00a77X \u00a7f" + region.minX + ".." + region.maxX + " \u00a78\u2022 \u00a77Z \u00a7f" + region.minZ + ".." + region.maxZ);
            return true;
        }
        return this.claimHelp(commandSender);
    }

    private boolean claimHelp(CommandSender commandSender) {
        this.send(commandSender, "\u00a7bStaff Chest Claim commands:");
        this.send(commandSender, "\u00a7f/staffclaim pos1 \u00a78- \u00a77zet hoek 1 op je locatie");
        this.send(commandSender, "\u00a7f/staffclaim pos2 \u00a78- \u00a77zet hoek 2 op je locatie");
        this.send(commandSender, "\u00a7f/staffclaim create <naam> \u00a78- \u00a77maak chest-only claim");
        this.send(commandSender, "\u00a7f/staffclaim delete <naam> \u00a78- \u00a77verwijder claim");
        this.send(commandSender, "\u00a7f/staffclaim list \u00a78- \u00a77toon claims");
        this.send(commandSender, "\u00a7f/staffclaim info \u00a78- \u00a77info van huidige claim");
        return true;
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        if (this.protectedFor(blockBreakEvent.getPlayer(), blockBreakEvent.getBlock().getLocation())) {
            blockBreakEvent.setCancelled(true);
            this.blocked(blockBreakEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onPlace(BlockPlaceEvent blockPlaceEvent) {
        if (this.protectedFor(blockPlaceEvent.getPlayer(), blockPlaceEvent.getBlock().getLocation())) {
            blockPlaceEvent.setCancelled(true);
            this.blocked(blockPlaceEvent.getPlayer());
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        Block block = playerInteractEvent.getClickedBlock();
        if (block == null || !this.protectedFor(playerInteractEvent.getPlayer(), block.getLocation())) {
            return;
        }
        if (playerInteractEvent.getAction() == Action.RIGHT_CLICK_BLOCK && this.isAllowedChest(block)) {
            return;
        }
        playerInteractEvent.setCancelled(true);
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onEntityInteract(PlayerInteractEntityEvent playerInteractEntityEvent) {
        if (this.protectedFor(playerInteractEntityEvent.getPlayer(), playerInteractEntityEvent.getRightClicked().getLocation())) {
            playerInteractEntityEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onEntityDamage(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        Region region = this.at(entityDamageByEntityEvent.getEntity().getLocation());
        if (region == null) {
            return;
        }
        Player player = this.playerAttacker(entityDamageByEntityEvent.getDamager());
        if (player != null && !this.bypass(player)) {
            entityDamageByEntityEvent.setCancelled(true);
        }
    }

    private Player playerAttacker(Entity entity) {
        if (entity instanceof Player) {
            return (Player)entity;
        }
        try {
            Object object = StaffWarpChestClaim183.call(entity, "getShooter", new Object[0]);
            return object instanceof Player ? (Player)object : null;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private boolean protectedFor(Player player, Location location) {
        return this.at(location) != null && !this.bypass(player);
    }

    private boolean bypass(Player player) {
        return player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.staffclaim.bypass");
    }

    private boolean isAllowedChest(Block block) {
        String string = block.getType().name();
        return string.equals("CHEST") || string.equals("TRAPPED_CHEST");
    }

    private void blocked(Player player) {
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cIn dit staffgebied kun je alleen chests openen.");
    }

    private Region at(Location location) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        UUID uUID = location.getWorld().getUID();
        int n = location.getBlockX();
        int n2 = location.getBlockY();
        int n3 = location.getBlockZ();
        for (Region region : this.regions.values()) {
            if (!region.contains(uUID, n, n2, n3)) continue;
            return region;
        }
        return null;
    }

    private boolean overlapsNormalOrReserved(World world, int n, int n2, int n3, int n4) {
        if (this.claimManager == null) {
            this.claimManager = StaffWarpChestClaim183.fieldDeep(this.plugin, "claimManager");
        }
        if (this.claimManager == null) {
            return false;
        }
        try {
            Object object;
            Method method = StaffWarpChestClaim183.findDeclared(this.claimManager.getClass(), "overlapsAnyClaim", World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            if (method != null) {
                method.setAccessible(true);
                object = method.invoke(this.claimManager, world, n, n2, n3, n4);
                if (Boolean.TRUE.equals(object)) {
                    return true;
                }
            }
            if ((object = StaffWarpChestClaim183.findDeclared(this.claimManager.getClass(), "overlapsReserved", World.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE)) != null) {
                ((Method)object).setAccessible(true);
                Object object2 = ((Method)object).invoke(this.claimManager, world, n, n2, n3, n4);
                if (Boolean.TRUE.equals(object2)) {
                    return true;
                }
            }
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Staffclaim overlap-check fout: " + StaffWarpChestClaim183.root(throwable));
        }
        return false;
    }

    private void load() {
        this.regions.clear();
        if (!this.dataFile.isFile()) {
            return;
        }
        Properties properties = new Properties();
        try (FileInputStream fileInputStream = new FileInputStream(this.dataFile);){
            properties.load(fileInputStream);
        }
        catch (IOException iOException) {
            this.plugin.getLogger().warning("Kon staffclaims niet laden: " + iOException.getMessage());
            return;
        }
        for (String string : properties.stringPropertyNames()) {
            if (!string.startsWith("claim.")) continue;
            String string2 = string.substring(6);
            String[] stringArray = properties.getProperty(string, "").split(",", -1);
            try {
                if (stringArray.length < 9) continue;
                Region region = new Region(string2, UUID.fromString(stringArray[0]), stringArray[1], Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3]), Integer.parseInt(stringArray[4]), Integer.parseInt(stringArray[5]), Integer.parseInt(stringArray[6]), Integer.parseInt(stringArray[7]));
                this.regions.put(string2, region);
            }
            catch (Exception exception) {
                this.plugin.getLogger().warning("Ongeldige staffclaim " + string2 + " overgeslagen.");
            }
        }
    }

    private void save() {
        Properties properties = new Properties();
        for (Region object : this.regions.values()) {
            properties.setProperty("claim." + object.name, String.valueOf(object.worldId) + "," + object.worldName + "," + object.minX + "," + object.maxX + "," + object.minY + "," + object.maxY + "," + object.minZ + "," + object.maxZ + ",1");
        }
        File file = this.dataFile.getParentFile();
        if (file != null) {
            file.mkdirs();
        }
        try (FileOutputStream iOException = new FileOutputStream(this.dataFile);){
            properties.store(iOException, "OnzeSMP chest-only staffclaims");
        }
        catch (IOException iOException2) {
            this.plugin.getLogger().warning("Kon staffclaims niet opslaan: " + iOException2.getMessage());
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender.hasPermission("onzesmp.staff.managewarps") || commandSender.hasPermission("onzesmp.staff.manageclaims") || commandSender.hasPermission("onzesmp.admin") || commandSender.isOp())) {
            return Collections.emptyList();
        }
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (string2.equals("staffwarp")) {
            if (stringArray.length == 1) {
                return StaffWarpChestClaim183.match(stringArray[0], Arrays.asList("set", "delete", "tp", "list"));
            }
            if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("delete") || stringArray[0].equalsIgnoreCase("tp"))) {
                return StaffWarpChestClaim183.match(stringArray[1], this.warps());
            }
        }
        if (string2.equals("staffclaim")) {
            if (stringArray.length == 1) {
                return StaffWarpChestClaim183.match(stringArray[0], Arrays.asList("pos1", "pos2", "create", "delete", "list", "info"));
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("delete")) {
                return StaffWarpChestClaim183.match(stringArray[1], new ArrayList<String>(this.regions.keySet()));
            }
        }
        return Collections.emptyList();
    }

    private List<String> warps() {
        if (this.warpManager == null) {
            this.warpManager = StaffWarpChestClaim183.resolveWarpManager(this.plugin);
        }
        Object object = this.warpManager == null ? null : StaffWarpChestClaim183.call(this.warpManager, "getWarps", new Object[0]);
        return object instanceof Collection ? StaffWarpChestClaim183.toStrings((Collection)object) : Collections.emptyList();
    }

    private static List<String> toStrings(Collection<?> collection) {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object obj : collection) {
            arrayList.add(String.valueOf(obj));
        }
        return arrayList;
    }

    private static List<String> match(String string, Collection<String> collection) {
        String string2 = string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : collection) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private boolean noPerm(CommandSender commandSender) {
        this.send(commandSender, "\u00a7cJe hebt hier geen staff permission voor.");
        return true;
    }

    private boolean usage(CommandSender commandSender, String string) {
        this.send(commandSender, "\u00a77Gebruik: \u00a7b" + string);
        return true;
    }

    private void send(CommandSender commandSender, String string) {
        Theme196.send(commandSender, P + string);
    }

    private static String key(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    private static String safe(String string) {
        return string.replace('\u00a7', '?');
    }

    private static String shortLoc(Location location) {
        return location.getWorld().getName() + " " + location.getBlockX() + " " + location.getBlockY() + " " + location.getBlockZ();
    }

    private static Object resolveWarpManager(JavaPlugin javaPlugin) {
        Object object = StaffWarpChestClaim183.fieldDeep(javaPlugin, "warpManager");
        if (object != null) {
            return object;
        }
        try {
            CommandExecutor commandExecutor;
            PluginCommand pluginCommand = javaPlugin.getCommand("warp");
            if (pluginCommand != null && (commandExecutor = pluginCommand.getExecutor()) != null) {
                Object object2 = StaffWarpChestClaim183.fieldDeep(commandExecutor, "warps");
                if (object2 == null) {
                    object2 = StaffWarpChestClaim183.fieldDeep(commandExecutor, "warpManager");
                }
                if (object2 != null) {
                    return object2;
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static Object fieldDeep(Object object, String string) {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (Throwable throwable) {
                continue;
            }
        }
        return null;
    }

    private static Method findDeclared(Class<?> clazz, String string, Class<?> ... classArray) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                return clazz2.getDeclaredMethod(string, classArray);
            }
            catch (Throwable throwable) {
                continue;
            }
        }
        return null;
    }

    private static Object call(Object object, String string, Object ... objectArray) {
        if (object == null) {
            return null;
        }
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) continue;
            try {
                return method.invoke(object, objectArray);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return null;
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static final class Region {
        final String name;
        final UUID worldId;
        final String worldName;
        final int minX;
        final int maxX;
        final int minY;
        final int maxY;
        final int minZ;
        final int maxZ;

        Region(String string, UUID uUID, String string2, int n, int n2, int n3, int n4, int n5, int n6) {
            this.name = string;
            this.worldId = uUID;
            this.worldName = string2;
            this.minX = n;
            this.maxX = n2;
            this.minY = n3;
            this.maxY = n4;
            this.minZ = n5;
            this.maxZ = n6;
        }

        boolean contains(UUID uUID, int n, int n2, int n3) {
            return this.worldId.equals(uUID) && n >= this.minX && n <= this.maxX && n2 >= this.minY && n2 <= this.maxY && n3 >= this.minZ && n3 <= this.maxZ;
        }

        boolean overlaps(Region region) {
            return this.worldId.equals(region.worldId) && this.minX <= region.maxX && this.maxX >= region.minX && this.minZ <= region.maxZ && this.maxZ >= region.minZ;
        }
    }
}

