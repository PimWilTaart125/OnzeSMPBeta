/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarFlag
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.boss.BossBar
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public final class ClaimArenaUpgrade170
implements Listener {
    private static final String PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r";
    private static final String AFK_WAND_NAME = "\u00a7b\u00a7lOnzeSMP AFK Arena Selectie";
    private static volatile boolean initialized;
    private static volatile Plugin plugin;
    private static volatile Object claimManager;
    private static final Set<UUID> afkSelecting;
    private static final Map<UUID, Location> afkCorner1;
    private static final Map<UUID, Integer> claimCountBefore;
    private static final Map<UUID, Integer> afkSeconds;
    private static final Map<UUID, BossBar> afkBars;
    private static volatile Method addGemsMethod;
    private static volatile Arena arena;
    private static final Set<String> COSMETIC_IDS;
    private static final Map<UUID, Set<String>> cosmeticUnlocked;
    private static final Map<UUID, Set<String>> cosmeticEnabled;
    private static volatile Object voucherKey;
    private static volatile Object pdcStringType;

    private ClaimArenaUpgrade170() {
    }

    public static synchronized void init(Object object, Object object2) {
        claimManager = object2;
        if (initialized || !(object instanceof Plugin)) {
            return;
        }
        Plugin plugin = (Plugin)object;
        ClaimArenaUpgrade170.plugin = plugin;
        initialized = true;
        arena = ClaimArenaUpgrade170.loadArena();
        ClaimArenaUpgrade170.loadCosmetics();
        Bukkit.getPluginManager().registerEvents((Listener)new ClaimArenaUpgrade170(), plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, ClaimArenaUpgrade170::tickAfkRewards, 20L, 20L);
        Bukkit.getScheduler().runTaskTimer(plugin, ClaimArenaUpgrade170::tickCosmetics, 10L, 10L);
    }

    @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=false)
    public void onCommand(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
        String string = playerCommandPreprocessEvent.getMessage();
        if (string == null) {
            return;
        }
        String string2 = string.trim();
        String string3 = string2.toLowerCase(Locale.ROOT);
        if (string3.equals("/afk") || string3.startsWith("/afk ") || string3.equals("/awaymode") || string3.startsWith("/awaymode ")) {
            playerCommandPreprocessEvent.setCancelled(true);
            ClaimArenaUpgrade170.teleportPlayerToAfk(playerCommandPreprocessEvent.getPlayer());
            return;
        }
        if (string3.equals("/afkarena") || string3.startsWith("/afkarena ") || string3.equals("/afkarena") || string3.startsWith("/afkarena ")) {
            playerCommandPreprocessEvent.setCancelled(true);
            this.handleAfkCommand(playerCommandPreprocessEvent.getPlayer(), string2);
            return;
        }
        if (string3.equals("/claimadmin") || string3.startsWith("/claimadmin ") || string3.equals("/claimsadmin") || string3.startsWith("/claimsadmin ")) {
            playerCommandPreprocessEvent.setCancelled(true);
            this.handleClaimAdmin(playerCommandPreprocessEvent.getPlayer(), string2);
            return;
        }
        if (string3.equals("/cosmetics") || string3.startsWith("/cosmetics ") || string3.equals("/cosmetic") || string3.startsWith("/cosmetic ")) {
            playerCommandPreprocessEvent.setCancelled(true);
            this.handleCosmeticsCommand(playerCommandPreprocessEvent.getPlayer(), string2);
        }
    }

    private static boolean isStaff(Player player) {
        return player != null && (player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.claim.admin"));
    }

    private void handleAfkCommand(Player player, String string) {
        String string2;
        if (!ClaimArenaUpgrade170.isStaff(player)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cGeen permissie.");
            return;
        }
        String[] stringArray = string.substring(1).trim().split("\\s+");
        switch (string2 = stringArray.length >= 2 ? stringArray[1].toLowerCase(Locale.ROOT) : "help") {
            case "setup": 
            case "set": 
            case "create": {
                afkSelecting.add(player.getUniqueId());
                afkCorner1.remove(player.getUniqueId());
                this.giveAfkWand(player);
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aAFK Arena setup gestart.");
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Linksklik met de AFK-bijl op \u00a7fhoek 1\u00a77.");
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Rechtsklik daarna op \u00a7fhoek 2\u00a77. Het gebied wordt automatisch water met een huisje.");
                break;
            }
            case "cancel": {
                afkSelecting.remove(player.getUniqueId());
                afkCorner1.remove(player.getUniqueId());
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7eAFK Arena selectie geannuleerd.");
                break;
            }
            case "tp": 
            case "teleport": {
                ClaimArenaUpgrade170.teleportPlayerToAfk(player);
                break;
            }
            case "status": {
                Arena arena = ClaimArenaUpgrade170.arena;
                if (arena == null) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7eAFK Arena: niet ingesteld.");
                    break;
                }
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aAFK Arena actief \u00a78| \u00a77X: \u00a7f" + arena.minX + ".." + arena.maxX + " \u00a78| \u00a77Z: \u00a7f" + arena.minZ + ".." + arena.maxZ + " \u00a78| \u00a77Water Y: \u00a7f" + arena.waterY);
                break;
            }
            default: {
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/afkarena setup \u00a77- kies 2 hoeken en bouw de arena");
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/afkarena tp \u00a77- teleporteer naar de arena");
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/afkarena status \u00a77- bekijk de arena");
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/afkarena cancel \u00a77- stop de selectie");
            }
        }
    }

    private void giveAfkWand(Player player) {
        ItemStack itemStack = new ItemStack(Material.GOLDEN_AXE);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(AFK_WAND_NAME);
            itemStack.setItemMeta(itemMeta);
        }
        player.getInventory().addItem(new ItemStack[]{itemStack});
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onAfkSelect(PlayerInteractEvent playerInteractEvent) {
        Player player = playerInteractEvent.getPlayer();
        if (player == null || playerInteractEvent.getHand() != EquipmentSlot.HAND || !afkSelecting.contains(player.getUniqueId())) {
            return;
        }
        Block block = playerInteractEvent.getClickedBlock();
        if (block == null || !this.isAfkWand(player.getInventory().getItemInMainHand())) {
            return;
        }
        Action action = playerInteractEvent.getAction();
        if (action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        playerInteractEvent.setCancelled(true);
        Location location = block.getLocation();
        if (action == Action.LEFT_CLICK_BLOCK) {
            afkCorner1.put(player.getUniqueId(), location);
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aHoek 1 ingesteld \u00a77(" + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ() + ").");
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Rechtsklik nu op de tegenoverliggende hoek.");
            return;
        }
        Location location2 = afkCorner1.get(player.getUniqueId());
        if (location2 == null) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cKies eerst hoek 1 met linksklik.");
            return;
        }
        if (location2.getWorld() == null || location.getWorld() == null || !location2.getWorld().getUID().equals(location.getWorld().getUID())) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cBeide hoeken moeten in dezelfde wereld staan.");
            return;
        }
        int n = Math.min(location2.getBlockX(), location.getBlockX());
        int n2 = Math.max(location2.getBlockX(), location.getBlockX());
        int n3 = Math.min(location2.getBlockZ(), location.getBlockZ());
        int n4 = Math.max(location2.getBlockZ(), location.getBlockZ());
        int n5 = n2 - n + 1;
        int n6 = n4 - n3 + 1;
        long l = (long)n5 * (long)n6;
        if (n5 < 5 || n6 < 5) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cDe AFK Arena moet minimaal 5x5 blokken zijn.");
            return;
        }
        if (n5 > 120 || n6 > 120 || l > 10000L) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cDe AFK Arena is te groot. Maximaal 120x120 en 10.000 blokken oppervlakte.");
            return;
        }
        int n7 = Math.max(location2.getBlockY(), location.getBlockY());
        this.buildArena(location.getWorld(), n, n2, n3, n4, n7);
        arena = new Arena(location.getWorld().getUID().toString(), n, n2, n3, n4, n7);
        ClaimArenaUpgrade170.saveArena(arena);
        afkSelecting.remove(player.getUniqueId());
        afkCorner1.remove(player.getUniqueId());
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aAFK Arena gemaakt! \u00a77" + n5 + "x" + n6 + " blokken met water en een AFK-huisje.");
    }

    private boolean isAfkWand(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() != Material.GOLDEN_AXE) {
            return false;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        return itemMeta != null && itemMeta.hasDisplayName() && AFK_WAND_NAME.equals(itemMeta.getDisplayName());
    }

    private void buildArena(World world, int n, int n2, int n3, int n4, int n5) {
        int n6;
        for (n6 = n; n6 <= n2; ++n6) {
            for (int i = n3; i <= n4; ++i) {
                world.getBlockAt(n6, n5, i).setType(Material.WATER, false);
                for (int j = n5 + 1; j <= n5 + 4; ++j) {
                    world.getBlockAt(n6, j, i).setType(Material.AIR, false);
                }
            }
        }
        for (n6 = n; n6 <= n2; ++n6) {
            world.getBlockAt(n6, n5, n3).setType(Material.STONE_BRICKS, false);
            world.getBlockAt(n6, n5, n4).setType(Material.STONE_BRICKS, false);
        }
        for (n6 = n3; n6 <= n4; ++n6) {
            world.getBlockAt(n, n5, n6).setType(Material.STONE_BRICKS, false);
            world.getBlockAt(n2, n5, n6).setType(Material.STONE_BRICKS, false);
        }
        this.buildHouse(world, n, n2, n3, n4, n5);
    }

    private void buildHouse(World world, int n, int n2, int n3, int n4, int n5) {
        int n6;
        int n7;
        int n8;
        int n9 = n2 - n + 1;
        int n10 = n4 - n3 + 1;
        int n11 = n9 >= 7 && n10 >= 7 ? 5 : 3;
        int n12 = n + 1;
        int n13 = n3 + 1;
        int n14 = Math.min(n2 - 1, n12 + n11 - 1);
        int n15 = Math.min(n4 - 1, n13 + n11 - 1);
        int n16 = n5 + 1;
        int n17 = n16 + 4;
        for (n8 = n12; n8 <= n14; ++n8) {
            for (n7 = n13; n7 <= n15; ++n7) {
                world.getBlockAt(n8, n16, n7).setType(Material.OAK_PLANKS, false);
                for (n6 = n16 + 1; n6 < n17; ++n6) {
                    world.getBlockAt(n8, n6, n7).setType(Material.AIR, false);
                }
                world.getBlockAt(n8, n17, n7).setType(Material.OAK_PLANKS, false);
            }
        }
        for (n8 = n16 + 1; n8 < n17; ++n8) {
            for (n7 = n12; n7 <= n14; ++n7) {
                world.getBlockAt(n7, n8, n13).setType(Material.OAK_PLANKS, false);
                world.getBlockAt(n7, n8, n15).setType(Material.OAK_PLANKS, false);
            }
            for (n7 = n13; n7 <= n15; ++n7) {
                world.getBlockAt(n12, n8, n7).setType(Material.OAK_PLANKS, false);
                world.getBlockAt(n14, n8, n7).setType(Material.OAK_PLANKS, false);
            }
        }
        for (n8 = n16 + 1; n8 < n17; ++n8) {
            world.getBlockAt(n12, n8, n13).setType(Material.OAK_LOG, false);
            world.getBlockAt(n14, n8, n13).setType(Material.OAK_LOG, false);
            world.getBlockAt(n12, n8, n15).setType(Material.OAK_LOG, false);
            world.getBlockAt(n14, n8, n15).setType(Material.OAK_LOG, false);
        }
        n8 = (n12 + n14) / 2;
        world.getBlockAt(n8, n16 + 1, n13).setType(Material.AIR, false);
        world.getBlockAt(n8, n16 + 2, n13).setType(Material.AIR, false);
        if (n14 - n12 >= 4) {
            world.getBlockAt(n12, n16 + 2, (n13 + n15) / 2).setType(Material.GLASS_PANE, false);
            world.getBlockAt(n14, n16 + 2, (n13 + n15) / 2).setType(Material.GLASS_PANE, false);
        }
        n7 = (n12 + n14) / 2;
        n6 = (n13 + n15) / 2;
        world.getBlockAt(n7, n16 + 1, n6).setType(Material.LANTERN, false);
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onCosmeticVoucher(PlayerInteractEvent playerInteractEvent) {
        if (playerInteractEvent.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = playerInteractEvent.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = playerInteractEvent.getPlayer();
        if (player == null) {
            return;
        }
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        String string = ClaimArenaUpgrade170.voucherId(itemStack);
        if (string == null) {
            return;
        }
        if (!COSMETIC_IDS.contains(string = string.toLowerCase(Locale.ROOT))) {
            return;
        }
        playerInteractEvent.setCancelled(true);
        UUID uUID2 = player.getUniqueId();
        cosmeticUnlocked.computeIfAbsent(uUID2, uUID -> ConcurrentHashMap.newKeySet()).add(string);
        cosmeticEnabled.computeIfAbsent(uUID2, uUID -> ConcurrentHashMap.newKeySet()).add(string);
        ClaimArenaUpgrade170.consumeMainHand(player, itemStack);
        ClaimArenaUpgrade170.saveCosmetics();
        String string2 = ClaimArenaUpgrade170.cosmeticName(string);
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7a" + string2 + " ontgrendeld en aangezet!");
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Gebruik \u00a7f/cosmetics " + string + " \u00a77om hem aan/uit te zetten.");
    }

    private void handleCosmeticsCommand(Player player, String string) {
        if (player == null) {
            return;
        }
        String[] stringArray = string.substring(1).trim().split("\\s+");
        if (stringArray.length < 2) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7dEnd Crate Cosmetics");
            for (String string2 : List.of("wings", "trail", "particle", "pet")) {
                boolean bl = ClaimArenaUpgrade170.hasCosmetic(player.getUniqueId(), string2);
                boolean bl2 = ClaimArenaUpgrade170.isCosmeticEnabled(player.getUniqueId(), string2);
                String string3 = !bl ? "\u00a7cLOCKED" : (bl2 ? "\u00a7aAAN" : "\u00a7eUIT");
                Theme196.send(player, "\u00a78\u2022 \u00a7f" + ClaimArenaUpgrade170.cosmeticName(string2) + " \u00a78- " + string3);
            }
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Gebruik \u00a7f/cosmetics <wings|trail|particle|pet|off>\u00a77.");
            return;
        }
        String string4 = stringArray[1].toLowerCase(Locale.ROOT);
        if (string4.equals("off") || string4.equals("uit")) {
            cosmeticEnabled.remove(player.getUniqueId());
            ClaimArenaUpgrade170.saveCosmetics();
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7eAlle End cosmetics staan uit.");
            return;
        }
        if (!COSMETIC_IDS.contains(string4)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cOnbekende cosmetic. Gebruik wings, trail, particle, pet of off.");
            return;
        }
        if (!ClaimArenaUpgrade170.hasCosmetic(player.getUniqueId(), string4)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cJe hebt " + ClaimArenaUpgrade170.cosmeticName(string4) + " nog niet ontgrendeld. Win hem uit de End Crate.");
            return;
        }
        Set set = cosmeticEnabled.computeIfAbsent(player.getUniqueId(), uUID -> ConcurrentHashMap.newKeySet());
        if (set.remove(string4)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7e" + ClaimArenaUpgrade170.cosmeticName(string4) + " staat nu UIT.");
        } else {
            set.add(string4);
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7a" + ClaimArenaUpgrade170.cosmeticName(string4) + " staat nu AAN.");
        }
        ClaimArenaUpgrade170.saveCosmetics();
    }

    private static boolean hasCosmetic(UUID uUID, String string) {
        Set<String> set = cosmeticUnlocked.get(uUID);
        return set != null && set.contains(string);
    }

    private static boolean isCosmeticEnabled(UUID uUID, String string) {
        Set<String> set = cosmeticEnabled.get(uUID);
        return set != null && set.contains(string);
    }

    private static String cosmeticName(String string) {
        return switch (string) {
            case "wings" -> "End Wings";
            case "trail" -> "End Trail";
            case "particle" -> "End Particle Effect";
            case "pet" -> "Exclusieve End Pet";
            default -> string;
        };
    }

    private static String voucherId(ItemStack itemStack) {
        if (itemStack == null || plugin == null) {
            return null;
        }
        try {
            AnnotatedElement annotatedElement;
            Class<?> clazz;
            Constructor<?> constructor;
            Class<?> clazz2;
            Class<?> clazz4;
            Object object3;
            ItemMeta itemMeta = itemStack.getItemMeta();
            if (itemMeta == null) {
                return null;
            }
            Object object = voucherKey;
            Object object2 = pdcStringType;
            if (object == null || object2 == null) {
                clazz2 = Class.forName("org.bukkit.NamespacedKey");
                constructor = clazz2.getConstructor(Class.forName("org.bukkit.plugin.Plugin"), String.class);
                object = constructor.newInstance(plugin, "crate_voucher");
                clazz = Class.forName("org.bukkit.persistence.PersistentDataType");
                annotatedElement = clazz.getField("STRING");
                object2 = ((Field)annotatedElement).get(null);
                voucherKey = object;
                pdcStringType = object2;
            }
            if ((object3 = (clazz2 = Class.forName("org.bukkit.inventory.meta.ItemMeta")).getMethod("getPersistentDataContainer", new Class[0]).invoke(itemMeta, new Object[0])) == null) {
                return null;
            }
            clazz = Class.forName("org.bukkit.NamespacedKey");
            clazz4 = Class.forName("org.bukkit.persistence.PersistentDataType");
            Class<?> clazz3 = Class.forName("org.bukkit.persistence.PersistentDataContainer");
            Method method = clazz3.getMethod("get", new Class[]{clazz, clazz4});
            Object object5 = method.invoke(object3, object, object2);
            if (object5 != null) {
                return String.valueOf(object5);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static void consumeMainHand(Player player, ItemStack itemStack) {
        if (player == null || itemStack == null) {
            return;
        }
        try {
            Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack");
            Method method = clazz.getMethod("getAmount", new Class[0]);
            Method method2 = clazz.getMethod("setAmount", Integer.TYPE);
            int n = ((Number)method.invoke(itemStack, new Object[0])).intValue();
            if (n > 1) {
                method2.invoke(itemStack, n - 1);
                return;
            }
            PlayerInventory playerInventory = player.getInventory();
            Class<?> clazz2 = Class.forName("org.bukkit.inventory.PlayerInventory");
            try {
                Method method3 = clazz2.getMethod("setItemInMainHand", clazz);
                method3.invoke(playerInventory, new Object[]{null});
                return;
            }
            catch (NoSuchMethodException noSuchMethodException) {
                method2.invoke(itemStack, 0);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void tickCosmetics() {
        block6: {
            try {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    Location location;
                    UUID uUID;
                    Set<String> set;
                    if (player == null || (set = cosmeticEnabled.get(uUID = player.getUniqueId())) == null || set.isEmpty() || (location = player.getLocation()) == null || location.getWorld() == null) continue;
                    if (set.contains("trail")) {
                        ClaimArenaUpgrade170.spawnParticle(location.getWorld(), "PORTAL", location.getX(), location.getY() + 0.15, location.getZ(), 4, 0.18, 0.08, 0.18, 0.01);
                    }
                    if (set.contains("particle")) {
                        ClaimArenaUpgrade170.spawnParticle(location.getWorld(), "DRAGON_BREATH", location.getX(), location.getY() + 1.0, location.getZ(), 3, 0.45, 0.65, 0.45, 0.005);
                    }
                    if (set.contains("pet")) {
                        double d = (double)(System.currentTimeMillis() % 10000L) / 10000.0 * Math.PI * 2.0;
                        double d2 = location.getX() + Math.cos(d) * 0.9;
                        double d3 = location.getZ() + Math.sin(d) * 0.9;
                        ClaimArenaUpgrade170.spawnParticle(location.getWorld(), "END_ROD", d2, location.getY() + 1.45, d3, 1, 0.02, 0.02, 0.02, 0.0);
                        ClaimArenaUpgrade170.spawnParticle(location.getWorld(), "PORTAL", d2, location.getY() + 1.45, d3, 2, 0.08, 0.08, 0.08, 0.0);
                    }
                    if (!set.contains("wings")) continue;
                    ClaimArenaUpgrade170.renderWings(player, location);
                }
            }
            catch (Throwable throwable) {
                Plugin plugin = ClaimArenaUpgrade170.plugin;
                if (plugin == null) break block6;
                plugin.getLogger().warning("End cosmetic tick fout: " + throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage()));
            }
        }
    }

    private static void renderWings(Player player, Location location) {
        double d = Math.toRadians(location.getYaw());
        double d2 = Math.cos(d);
        double d3 = Math.sin(d);
        double d4 = Math.sin(d);
        double d5 = -Math.cos(d);
        double[][] dArrayArray = new double[][]{{0.3, 1.75, 0.2}, {0.55, 1.62, 0.24}, {0.78, 1.43, 0.28}, {0.98, 1.18, 0.34}, {0.7, 1.16, 0.38}, {0.48, 1.25, 0.34}, {0.28, 1.4, 0.28}};
        for (int n : new int[]{-1, 1}) {
            for (double[] dArray : dArrayArray) {
                double d6 = location.getX() + d2 * dArray[0] * (double)n + d4 * dArray[2];
                double d7 = location.getZ() + d3 * dArray[0] * (double)n + d5 * dArray[2];
                ClaimArenaUpgrade170.spawnParticle(location.getWorld(), "END_ROD", d6, location.getY() + dArray[1], d7, 1, 0.015, 0.015, 0.015, 0.0);
            }
        }
    }

    private static void spawnParticle(World world, String string, double d, double d2, double d3, int n, double d4, double d5, double d6, double d7) {
        if (world == null) {
            return;
        }
        try {
            Class<?> clazz = Class.forName("org.bukkit.Particle");
            Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), string);
            Location location = new Location(world, d, d2, d3);
            Class<?> clazz2 = Class.forName("org.bukkit.World");
            for (Method method : clazz2.getMethods()) {
                if (!method.getName().equals("spawnParticle")) continue;
                Class<?>[] classArray = method.getParameterTypes();
                try {
                    if (classArray.length == 7 && classArray[0].isAssignableFrom(clazz) && classArray[1].getName().equals("org.bukkit.Location")) {
                        method.invoke(world, enum_, location, n, d4, d5, d6, d7);
                        return;
                    }
                    if (classArray.length == 8 && classArray[0].isAssignableFrom(clazz) && classArray[1] == Double.TYPE) {
                        method.invoke(world, enum_, d, d2, d3, n, d4, d5, d6);
                        return;
                    }
                    if (classArray.length != 9 || !classArray[0].isAssignableFrom(clazz) || classArray[1] != Double.TYPE) continue;
                    method.invoke(world, enum_, d, d2, d3, n, d4, d5, d6, d7);
                    return;
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static File cosmeticsFile() {
        Plugin plugin = ClaimArenaUpgrade170.plugin;
        if (plugin == null) {
            return null;
        }
        File file = plugin.getDataFolder();
        if (!file.exists()) {
            file.mkdirs();
        }
        return new File(file, "end-cosmetics.properties");
    }

    private static void loadCosmetics() {
        block12: {
            cosmeticUnlocked.clear();
            cosmeticEnabled.clear();
            File file = ClaimArenaUpgrade170.cosmeticsFile();
            if (file == null || !file.isFile()) {
                return;
            }
            Properties properties = new Properties();
            try (FileInputStream fileInputStream = new FileInputStream(file);){
                properties.load(fileInputStream);
                for (String string : properties.stringPropertyNames()) {
                    UUID uUID2;
                    int n = string.indexOf(46);
                    if (n <= 0) continue;
                    try {
                        uUID2 = UUID.fromString(string.substring(0, n));
                    }
                    catch (Exception exception) {
                        continue;
                    }
                    String string2 = string.substring(n + 1);
                    Set set = string2.equals("unlocked") ? cosmeticUnlocked.computeIfAbsent(uUID2, uUID -> ConcurrentHashMap.newKeySet()) : (string2.equals("enabled") ? cosmeticEnabled.computeIfAbsent(uUID2, uUID -> ConcurrentHashMap.newKeySet()) : null);
                    if (set == null) continue;
                    for (String string3 : properties.getProperty(string, "").split(",")) {
                        if (!COSMETIC_IDS.contains(string3 = string3.trim().toLowerCase(Locale.ROOT))) continue;
                        set.add(string3);
                    }
                }
            }
            catch (Throwable throwable) {
                if (plugin == null) break block12;
                plugin.getLogger().warning("End cosmetics konden niet worden geladen: " + throwable.getClass().getSimpleName());
            }
        }
    }

    private static synchronized void saveCosmetics() {
        block10: {
            File file = ClaimArenaUpgrade170.cosmeticsFile();
            if (file == null) {
                return;
            }
            Properties properties = new Properties();
            for (Map.Entry<UUID, Set<String>> entry : cosmeticUnlocked.entrySet()) {
                properties.setProperty(String.valueOf(entry.getKey()) + ".unlocked", String.join((CharSequence)",", new TreeSet(entry.getValue())));
            }
            for (Map.Entry<UUID, Set<String>> entry : cosmeticEnabled.entrySet()) {
                properties.setProperty(String.valueOf(entry.getKey()) + ".enabled", String.join((CharSequence)",", new TreeSet(entry.getValue())));
            }
            try (FileOutputStream fileOutputStream = new FileOutputStream(file);){
                properties.store(fileOutputStream, "OnzeSMP End Crate Cosmetics");
            }
            catch (Throwable throwable) {
                if (plugin == null) break block10;
                plugin.getLogger().warning("End cosmetics konden niet worden opgeslagen: " + throwable.getClass().getSimpleName());
            }
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=false)
    public void onClaimSelection(PlayerInteractEvent playerInteractEvent) {
        if (playerInteractEvent.getHand() != EquipmentSlot.HAND || playerInteractEvent.getClickedBlock() == null || claimManager == null) {
            return;
        }
        Player player = playerInteractEvent.getPlayer();
        try {
            Method method = claimManager.getClass().getMethod("hasSelectorInHand", Player.class);
            if (!Boolean.TRUE.equals(method.invoke(claimManager, player))) {
                return;
            }
            Method method2 = claimManager.getClass().getMethod("count", UUID.class);
            int n = ((Number)method2.invoke(claimManager, player.getUniqueId())).intValue();
            if (playerInteractEvent.getAction() == Action.LEFT_CLICK_BLOCK) {
                claimCountBefore.put(player.getUniqueId(), n);
                return;
            }
            if (playerInteractEvent.getAction() != Action.RIGHT_CLICK_BLOCK) {
                return;
            }
            Integer n2 = claimCountBefore.get(player.getUniqueId());
            if (n2 != null && n > n2) {
                ClaimInfo claimInfo = ClaimArenaUpgrade170.findClaimAt(playerInteractEvent.getClickedBlock().getLocation(), player.getUniqueId());
                Location location = claimInfo != null ? ClaimArenaUpgrade170.safeCenter(claimInfo) : player.getLocation();
                this.createAutomaticHome(player, location);
            }
            claimCountBefore.put(player.getUniqueId(), n);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private void createAutomaticHome(Player player, Location location) {
        try {
            Object object3;
            PluginCommand pluginCommand = Bukkit.getPluginCommand((String)"sethome");
            if (pluginCommand == null || pluginCommand.getExecutor() == null) {
                return;
            }
            CommandExecutor commandExecutor = pluginCommand.getExecutor();
            Field field = commandExecutor.getClass().getDeclaredField("homes");
            field.setAccessible(true);
            Object object2 = field.get(commandExecutor);
            if (object2 == null) {
                return;
            }
            List list = (List)object2.getClass().getMethod("getHomes", Player.class).invoke(object2, player);
            HashSet<String> hashSet = new HashSet<String>();
            if (list != null) {
                for (Object object6 : list) {
                    hashSet.add(((String)object6).toLowerCase(Locale.ROOT));
                }
            }
            int n = 1;
            while (hashSet.contains("claim" + n)) {
                ++n;
            }
            object3 = "claim" + n;
            Method method = object2.getClass().getDeclaredMethod("base", Player.class);
            method.setAccessible(true);
            String string = String.valueOf(method.invoke(object2, player)) + "." + (String)object3;
            Field field2 = object2.getClass().getDeclaredField("homes");
            field2.setAccessible(true);
            Object object4 = field2.get(object2);
            Object object5 = object4.getClass().getMethod("get", new Class[0]).invoke(object4, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.configuration.ConfigurationSection");
            Object object6 = clazz.getMethod("createSection", String.class).invoke(object5, string);
            Method method2 = clazz.getMethod("set", String.class, Object.class);
            method2.invoke(object6, "world", location.getWorld().getName());
            method2.invoke(object6, "x", location.getX());
            method2.invoke(object6, "y", location.getY());
            method2.invoke(object6, "z", location.getZ());
            method2.invoke(object6, "yaw", Float.valueOf(location.getYaw()));
            method2.invoke(object6, "pitch", Float.valueOf(location.getPitch()));
            object4.getClass().getMethod("save", new Class[0]).invoke(object4, new Object[0]);
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aAutomatisch home \u00a7f" + (String)object3 + " \u00a7aaangemaakt voor je nieuwe claim.");
        }
        catch (Throwable throwable) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7eJe claim is gemaakt, maar de automatische claim-home kon niet worden opgeslagen.");
        }
    }

    private void handleClaimAdmin(Player player, String string) {
        if (!ClaimArenaUpgrade170.isStaff(player)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cGeen permissie.");
            return;
        }
        String[] stringArray = string.substring(1).trim().split("\\s+");
        if (stringArray.length < 2) {
            this.claimAdminHelp(player);
            return;
        }
        String string2 = stringArray[1].toLowerCase(Locale.ROOT);
        try {
            if (string2.equals("list")) {
                String string3 = stringArray.length >= 3 ? stringArray[2] : null;
                List<ClaimInfo> list = ClaimArenaUpgrade170.claims(string3);
                if (list.isEmpty()) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7eGeen claims gevonden" + (String)(string3 == null ? "." : " voor \u00a7f" + string3 + "\u00a7e."));
                    return;
                }
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7bClaims" + (String)(string3 == null ? "" : " van \u00a7f" + string3) + "\u00a78: \u00a77" + list.size());
                int n = 0;
                for (int i = 0; i < list.size() && n < 20; ++i, ++n) {
                    ClaimInfo claimInfo = list.get(i);
                    Theme196.send(player, "\u00a78#\u00a7f" + (i + 1) + " \u00a7b" + claimInfo.ownerName + " \u00a78| \u00a77" + claimInfo.minX + "," + claimInfo.minZ + " \u2192 " + claimInfo.maxX + "," + claimInfo.maxZ);
                }
                if (list.size() > 20) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Alleen de eerste 20 claims worden getoond.");
                }
                return;
            }
            if (string2.equals("tp") || string2.equals("teleport")) {
                int n;
                if (stringArray.length < 3) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cGebruik /claimadmin tp <speler> [nummer].");
                    return;
                }
                List<ClaimInfo> list = ClaimArenaUpgrade170.claims(stringArray[2]);
                ClaimInfo claimInfo = this.getIndexed(list, n = stringArray.length >= 4 ? this.parseIndex(stringArray[3]) : 1);
                if (claimInfo == null) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cDie claim bestaat niet. Gebruik /claimadmin list " + stringArray[2] + ".");
                    return;
                }
                Location location = ClaimArenaUpgrade170.safeCenter(claimInfo);
                if (location == null) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cDe wereld van deze claim is niet geladen.");
                    return;
                }
                player.teleport(location);
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aGeteleporteerd naar claim \u00a7f#" + n + " \u00a7avan \u00a7f" + claimInfo.ownerName + "\u00a7a.");
                return;
            }
            if (string2.equals("delete") || string2.equals("remove")) {
                int n;
                if (stringArray.length < 3) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cGebruik /claimadmin delete <speler> [nummer].");
                    return;
                }
                List<ClaimInfo> list = ClaimArenaUpgrade170.claims(stringArray[2]);
                ClaimInfo claimInfo = this.getIndexed(list, n = stringArray.length >= 4 ? this.parseIndex(stringArray[3]) : 1);
                if (claimInfo == null) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cDie claim bestaat niet. Gebruik /claimadmin list " + stringArray[2] + ".");
                    return;
                }
                if (ClaimArenaUpgrade170.deleteClaim(claimInfo)) {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aClaim \u00a7f#" + n + " \u00a7avan \u00a7f" + claimInfo.ownerName + " \u00a7ais verwijderd.");
                } else {
                    Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cClaim verwijderen is mislukt.");
                }
                return;
            }
        }
        catch (Throwable throwable) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cClaimbeheer fout: " + throwable.getClass().getSimpleName());
            return;
        }
        this.claimAdminHelp(player);
    }

    private void claimAdminHelp(Player player) {
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/claimadmin list [speler] \u00a77- bekijk claims");
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/claimadmin tp <speler> [nummer] \u00a77- teleport naar claim");
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7f/claimadmin delete <speler> [nummer] \u00a77- verwijder claim");
    }

    private int parseIndex(String string) {
        try {
            return Math.max(1, Integer.parseInt(string));
        }
        catch (Exception exception) {
            return 1;
        }
    }

    private ClaimInfo getIndexed(List<ClaimInfo> list, int n) {
        if (list == null || n < 1 || n > list.size()) {
            return null;
        }
        return list.get(n - 1);
    }

    private static List<ClaimInfo> claims(String string) throws Exception {
        Object object = claimManager;
        if (object == null) {
            return List.of();
        }
        Field field = object.getClass().getDeclaredField("regions");
        field.setAccessible(true);
        Object object2 = field.get(object);
        if (!(object2 instanceof Map)) {
            return List.of();
        }
        Map map = (Map)object2;
        ArrayList<ClaimInfo> arrayList = new ArrayList<ClaimInfo>();
        for (Object v : map.values()) {
            ClaimInfo claimInfo2;
            if (v == null || (claimInfo2 = ClaimArenaUpgrade170.readRegion(v)) == null || string != null && !claimInfo2.ownerName.equalsIgnoreCase(string)) continue;
            arrayList.add(claimInfo2);
        }
        arrayList.sort(Comparator.comparing((ClaimInfo claimInfo) -> claimInfo.ownerName.toLowerCase(Locale.ROOT)).thenComparing(claimInfo -> claimInfo.id));
        return arrayList;
    }

    private static ClaimInfo findClaimAt(Location location, UUID uUID) throws Exception {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        String string = location.getWorld().getUID().toString();
        int n = location.getBlockX();
        int n2 = location.getBlockZ();
        for (ClaimInfo claimInfo : ClaimArenaUpgrade170.claims(null)) {
            if (uUID != null && !uUID.equals(claimInfo.owner) || !string.equals(claimInfo.worldId) || n < claimInfo.minX || n > claimInfo.maxX || n2 < claimInfo.minZ || n2 > claimInfo.maxZ) continue;
            return claimInfo;
        }
        return null;
    }

    private static ClaimInfo readRegion(Object object) {
        try {
            Class<?> clazz = object.getClass();
            String string = String.valueOf(ClaimArenaUpgrade170.field(clazz, "id").get(object));
            String string2 = String.valueOf(ClaimArenaUpgrade170.field(clazz, "worldId").get(object));
            String string3 = String.valueOf(ClaimArenaUpgrade170.field(clazz, "ownerName").get(object));
            UUID uUID = (UUID)ClaimArenaUpgrade170.field(clazz, "owner").get(object);
            int n = ((Number)ClaimArenaUpgrade170.field(clazz, "minX").get(object)).intValue();
            int n2 = ((Number)ClaimArenaUpgrade170.field(clazz, "maxX").get(object)).intValue();
            int n3 = ((Number)ClaimArenaUpgrade170.field(clazz, "minZ").get(object)).intValue();
            int n4 = ((Number)ClaimArenaUpgrade170.field(clazz, "maxZ").get(object)).intValue();
            return new ClaimInfo(string, string2, uUID, string3, n, n2, n3, n4);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Field field(Class<?> clazz, String string) throws Exception {
        Field field = clazz.getDeclaredField(string);
        field.setAccessible(true);
        return field;
    }

    private static boolean deleteClaim(ClaimInfo claimInfo) {
        try {
            Object object = claimManager;
            Field field = object.getClass().getDeclaredField("data");
            field.setAccessible(true);
            Object object2 = field.get(object);
            Object object3 = object2.getClass().getMethod("get", new Class[0]).invoke(object2, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.configuration.ConfigurationSection");
            clazz.getMethod("set", String.class, Object.class).invoke(object3, "regions." + claimInfo.id, null);
            object2.getClass().getMethod("save", new Class[0]).invoke(object2, new Object[0]);
            Method method = object.getClass().getDeclaredMethod("rebuildRegionCache", new Class[0]);
            method.setAccessible(true);
            method.invoke(object, new Object[0]);
            return true;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static Location safeCenter(ClaimInfo claimInfo) {
        if (claimInfo == null) {
            return null;
        }
        World world = ClaimArenaUpgrade170.world(claimInfo.worldId);
        if (world == null) {
            return null;
        }
        int n = (claimInfo.minX + claimInfo.maxX) / 2;
        int n2 = (claimInfo.minZ + claimInfo.maxZ) / 2;
        int n3 = world.getHighestBlockYAt(n, n2) + 1;
        return new Location(world, (double)n + 0.5, (double)n3, (double)n2 + 0.5);
    }

    private static void teleportPlayerToAfk(Player player) {
        if (player == null) {
            return;
        }
        if (!ClaimArenaUpgrade170.isStaff(player) && !player.hasPermission("onzesmp.player")) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cGeen permissie.");
            return;
        }
        Arena arena = ClaimArenaUpgrade170.arena;
        if (arena == null) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cEr is nog geen AFK Arena ingesteld. Vraag staff om \u00a7f/afkarena setup \u00a7cte gebruiken.");
            return;
        }
        World world = ClaimArenaUpgrade170.world(arena.worldId);
        if (world == null) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cDe wereld van de AFK Arena is niet geladen.");
            return;
        }
        int n = (arena.minX + arena.maxX) / 2;
        int n2 = (arena.minZ + arena.maxZ) / 2;
        int n3 = Math.max(arena.waterY + 2, world.getHighestBlockYAt(n, n2) + 1);
        if (!player.teleport(new Location(world, (double)n + 0.5, (double)n3, (double)n2 + 0.5))) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cTeleporteren naar de AFK Arena is mislukt.");
            return;
        }
        afkSeconds.put(player.getUniqueId(), 0);
        BossBar bossBar = ClaimArenaUpgrade170.ensureAfkBar(player);
        ClaimArenaUpgrade170.updateAfkBar(bossBar, 300);
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7aJe bent naar de AFK Arena geteleporteerd.");
        Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a77Blijf in de arena. Over \u00a7f5:00 \u00a77krijg je \u00a7d+15 Gems\u00a77.");
    }

    private static void tickAfkRewards() {
        block9: {
            try {
                Arena arena = ClaimArenaUpgrade170.arena;
                if (arena == null) {
                    ClaimArenaUpgrade170.clearAllAfkTimers();
                    return;
                }
                HashSet<UUID> hashSet = new HashSet<UUID>();
                for (Player object : Bukkit.getOnlinePlayers()) {
                    if (object == null) continue;
                    UUID uUID = object.getUniqueId();
                    if (!ClaimArenaUpgrade170.isInsideArena(object.getLocation(), arena)) {
                        ClaimArenaUpgrade170.clearAfkTimer(uUID);
                        continue;
                    }
                    hashSet.add(uUID);
                    int n = afkSeconds.getOrDefault(uUID, 0) + 1;
                    if (n >= 300) {
                        if (ClaimArenaUpgrade170.addOneGem(object)) {
                            Theme196.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7d+15 Gems \u00a77voor 5 minuten in de AFK Arena!");
                        } else {
                            Theme196.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7r\u00a7cJe AFK Gems konden niet worden toegevoegd. Meld dit bij staff.");
                        }
                        n = 0;
                    }
                    afkSeconds.put(uUID, n);
                    BossBar bossBar = ClaimArenaUpgrade170.ensureAfkBar(object);
                    ClaimArenaUpgrade170.updateAfkBar(bossBar, 300 - n);
                }
                for (UUID uUID : new HashSet<UUID>(afkSeconds.keySet())) {
                    if (hashSet.contains(uUID)) continue;
                    ClaimArenaUpgrade170.clearAfkTimer(uUID);
                }
            }
            catch (Throwable throwable) {
                Plugin plugin = ClaimArenaUpgrade170.plugin;
                if (plugin == null) break block9;
                plugin.getLogger().warning("AFK Gem timer fout: " + throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage()));
            }
        }
    }

    private static boolean isInsideArena(Location location, Arena arena) {
        if (location == null || arena == null || location.getWorld() == null) {
            return false;
        }
        if (!location.getWorld().getUID().toString().equals(arena.worldId)) {
            return false;
        }
        int n = location.getBlockX();
        int n2 = location.getBlockZ();
        return n >= arena.minX && n <= arena.maxX && n2 >= arena.minZ && n2 <= arena.maxZ;
    }

    private static BossBar ensureAfkBar(Player player) {
        return afkBars.computeIfAbsent(player.getUniqueId(), uUID -> {
            BossBar bossBar = Bukkit.createBossBar((String)"\u00a7dAFK Gems \u00a78\u2022 \u00a7fVolgende: \u00a7b5:00", (BarColor)BarColor.PURPLE, (BarStyle)BarStyle.SOLID, (BarFlag[])new BarFlag[0]);
            bossBar.addPlayer(player);
            bossBar.setVisible(true);
            return bossBar;
        });
    }

    private static void updateAfkBar(BossBar bossBar, int n) {
        if (bossBar == null) {
            return;
        }
        int n2 = Math.max(0, Math.min(300, n));
        int n3 = n2 / 60;
        int n4 = n2 % 60;
        bossBar.setTitle(String.format(Locale.ROOT, "\u00a7dAFK Gems \u00a78\u2022 \u00a7fVolgende: \u00a7b%d:%02d", n3, n4));
        bossBar.setProgress(Math.max(0.0, Math.min(1.0, (double)n2 / 300.0)));
        bossBar.setVisible(true);
    }

    private static void clearAfkTimer(UUID uUID) {
        if (uUID == null) {
            return;
        }
        afkSeconds.remove(uUID);
        BossBar bossBar = afkBars.remove(uUID);
        if (bossBar != null) {
            bossBar.removeAll();
        }
    }

    private static void clearAllAfkTimers() {
        afkSeconds.clear();
        for (BossBar bossBar : afkBars.values()) {
            if (bossBar == null) continue;
            bossBar.removeAll();
        }
        afkBars.clear();
    }

    private static boolean addOneGem(Player player) {
        try {
            Object object;
            Method method = addGemsMethod;
            if (method == null) {
                object = Class.forName("onzesmp.plugin.extra.ReleaseSystems160", true, ClaimArenaUpgrade170.class.getClassLoader());
                method = ((Class)object).getDeclaredMethod("addGems", Object.class, Long.TYPE);
                method.setAccessible(true);
                addGemsMethod = method;
            }
            object = method.invoke(null, player, 50L);
            return object instanceof Number;
        }
        catch (Throwable throwable) {
            Plugin plugin = ClaimArenaUpgrade170.plugin;
            if (plugin != null) {
                plugin.getLogger().warning("AFK Gem toevoegen mislukt voor " + player.getName() + ": " + throwable.getClass().getSimpleName());
            }
            return false;
        }
    }

    public static int manualHomeCount(List<?> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int n = 0;
        for (Object obj : list) {
            String string;
            if (obj == null || (string = String.valueOf(obj).toLowerCase(Locale.ROOT)).matches("claim\\d+")) continue;
            ++n;
        }
        return n;
    }

    private static World world(String string) {
        try {
            return Bukkit.getWorld((UUID)UUID.fromString(string));
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static File arenaFile() {
        Plugin plugin = ClaimArenaUpgrade170.plugin;
        if (plugin == null) {
            return null;
        }
        File file = plugin.getDataFolder();
        if (!file.exists()) {
            file.mkdirs();
        }
        return new File(file, "afk-arena.properties");
    }

    private static void saveArena(Arena arena) {
        File file = ClaimArenaUpgrade170.arenaFile();
        if (file == null || arena == null) {
            return;
        }
        Properties properties = new Properties();
        properties.setProperty("world", arena.worldId);
        properties.setProperty("minX", Integer.toString(arena.minX));
        properties.setProperty("maxX", Integer.toString(arena.maxX));
        properties.setProperty("minZ", Integer.toString(arena.minZ));
        properties.setProperty("maxZ", Integer.toString(arena.maxZ));
        properties.setProperty("waterY", Integer.toString(arena.waterY));
        try (FileOutputStream fileOutputStream = new FileOutputStream(file);){
            properties.store(fileOutputStream, "OnzeSMP AFK Arena");
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    private static Arena loadArena() {
        Arena arena;
        File file = ClaimArenaUpgrade170.arenaFile();
        if (file == null || !file.isFile()) {
            return null;
        }
        Properties properties = new Properties();
        FileInputStream fileInputStream;
        try {
            fileInputStream = new FileInputStream(file);
        }
        catch (FileNotFoundException fileNotFoundException) {
            return null;
        }
        try {
            properties.load(fileInputStream);
            arena = new Arena(properties.getProperty("world"), Integer.parseInt(properties.getProperty("minX")), Integer.parseInt(properties.getProperty("maxX")), Integer.parseInt(properties.getProperty("minZ")), Integer.parseInt(properties.getProperty("maxZ")), Integer.parseInt(properties.getProperty("waterY")));
        }
        catch (Throwable throwable) {
            try {
                try {
                    ((InputStream)fileInputStream).close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (Exception exception) {
                return null;
            }
        }
        try {
            fileInputStream.close();
        }
        catch (IOException iOException) {
            // empty catch block
        }
        return arena;
    }

    static {
        afkSelecting = ConcurrentHashMap.newKeySet();
        afkCorner1 = new ConcurrentHashMap<UUID, Location>();
        claimCountBefore = new ConcurrentHashMap<UUID, Integer>();
        afkSeconds = new ConcurrentHashMap<UUID, Integer>();
        afkBars = new ConcurrentHashMap<UUID, BossBar>();
        COSMETIC_IDS = Set.of("wings", "trail", "particle", "pet");
        cosmeticUnlocked = new ConcurrentHashMap<UUID, Set<String>>();
        cosmeticEnabled = new ConcurrentHashMap<UUID, Set<String>>();
    }

    private record Arena(String worldId, int minX, int maxX, int minZ, int maxZ, int waterY) {
    }

    private record ClaimInfo(String id, String worldId, UUID owner, String ownerName, int minX, int maxX, int minZ, int maxZ) {
    }
}

