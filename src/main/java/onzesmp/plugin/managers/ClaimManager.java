/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.World
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.ClaimUpgrade169;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.managers.ProtManager;
import onzesmp.plugin.managers.SpawnProtectManager;
import onzesmp.feature.rewards.Season1Features;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class ClaimManager {
    private final OnzeSMP plugin;
    private final DataFile data;
    private final SpawnProtectManager spawn;
    private final JailManager jail;
    private final ProtManager prot;
    private final PlayerDataManager playerData;
    private BukkitTask playtimeRewardTask;
    private final Set<UUID> selecting = new HashSet<UUID>();
    private final Map<UUID, Location> corner1 = new HashMap<UUID, Location>();
    private final Map<UUID, Long> recentSelectorUse = new HashMap<UUID, Long>();
    private final Map<String, RegionClaim> regions = new HashMap<String, RegionClaim>();
    private final Map<String, List<String>> regionIndex = new HashMap<String, List<String>>();

    public ClaimManager(OnzeSMP onzeSMP, SpawnProtectManager spawnProtectManager, JailManager jailManager, ProtManager protManager, PlayerDataManager playerDataManager) {
        this.plugin = onzeSMP;
        this.spawn = spawnProtectManager;
        this.jail = jailManager;
        this.prot = protManager;
        this.playerData = playerDataManager;
        this.data = new DataFile(onzeSMP, "claims.yml");
        this.rebuildRegionCache();
        this.startPlaytimeRewardNotifier();
        ClaimUpgrade169.init((Object)onzeSMP, this);
    }

    public void beginSelection(Player player) {
        UUID uUID = player.getUniqueId();
        this.selecting.add(uUID);
        this.corner1.remove(uUID);
        this.recentSelectorUse.put(uUID, System.currentTimeMillis() + 1500L);
        ItemStack itemStack = new ItemStack(Material.GOLDEN_SHOVEL);
        try {
            ItemMeta itemMeta = itemStack.getItemMeta();
            if (itemMeta != null) {
                itemMeta.setDisplayName("\u00a76OnzeSMP Claim Schep");
                itemStack.setItemMeta(itemMeta);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        player.getInventory().addItem(new ItemStack[]{itemStack});
        MessageUtil.send((CommandSender)player, MessageUtil.success("Claim maken gestart!"));
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Linksklik op een blok voor hoek 1. Rechtsklik daarna op een blok voor hoek 2."));
        MessageUtil.send((CommandSender)player, MessageUtil.normal("De claim wordt automatisch berekend tussen beide co\u00f6rdinaten en beschermt van bedrock tot de build limit."));
    }

    public void cancelSelection(Player player) {
        this.selecting.remove(player.getUniqueId());
        this.corner1.remove(player.getUniqueId());
        this.recentSelectorUse.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Claim-selectie geannuleerd."));
    }

    public boolean isSelecting(Player player) {
        return player != null && this.selecting.contains(player.getUniqueId());
    }

    public boolean hasSelectorInHand(Player player) {
        return player != null && player.getInventory().getItemInMainHand() != null && player.getInventory().getItemInMainHand().getType() == Material.GOLDEN_SHOVEL;
    }

    public boolean shouldCancelSelectorBreak(Player player) {
        if (!this.hasSelectorInHand(player)) {
            return false;
        }
        if (this.isSelecting(player)) {
            return true;
        }
        Long l = this.recentSelectorUse.get(player.getUniqueId());
        return l != null && l >= System.currentTimeMillis();
    }

    public void selectCorner(Player player, int n, Location location) {
        if (!this.isSelecting(player) || location == null || location.getWorld() == null) {
            return;
        }
        this.recentSelectorUse.put(player.getUniqueId(), System.currentTimeMillis() + 1500L);
        if (n == 1) {
            this.corner1.put(player.getUniqueId(), location.getBlock().getLocation());
            MessageUtil.send((CommandSender)player, MessageUtil.success("Hoek 1 opgeslagen op X " + location.getBlockX() + ", Z " + location.getBlockZ() + "."));
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Rechtsklik nu op het tegenoverliggende blok voor hoek 2."));
            return;
        }
        Location location2 = this.corner1.get(player.getUniqueId());
        if (location2 == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Kies eerst hoek 1 met een linksklik."));
            return;
        }
        if (!location2.getWorld().equals((Object)location.getWorld())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Beide hoeken moeten in dezelfde wereld staan."));
            return;
        }
        String string = this.createRegion(player, location2, location.getBlock().getLocation());
        if (string != null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error(string));
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Je hoek 1 blijft opgeslagen. Kies een andere hoek 2 met rechtsklik, of gebruik /claim cancel."));
            return;
        }
        int n2 = Math.min(location2.getBlockX(), location.getBlockX());
        int n3 = Math.max(location2.getBlockX(), location.getBlockX());
        int n4 = Math.min(location2.getBlockZ(), location.getBlockZ());
        int n5 = Math.max(location2.getBlockZ(), location.getBlockZ());
        long l = (long)n3 - (long)n2 + 1L;
        long l2 = (long)n5 - (long)n4 + 1L;
        long l3 = l * l2;
        this.selecting.remove(player.getUniqueId());
        this.corner1.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.success("Claim gemaakt!"));
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Hoek 1: X " + location2.getBlockX() + ", Z " + location2.getBlockZ() + " | Hoek 2: X " + location.getBlockX() + ", Z " + location.getBlockZ()));
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Gebied: " + l + " x " + l2 + " = " + l3 + " blokken. Volledige hoogte is beschermd."));
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Gebruik /trust <speler> in je claim om iemand toegang te geven."));
    }

    private String createRegion(Player player, Location location, Location location2) {
        long l;
        int n = Math.min(location.getBlockX(), location2.getBlockX());
        int n2 = Math.max(location.getBlockX(), location2.getBlockX());
        int n3 = Math.min(location.getBlockZ(), location2.getBlockZ());
        int n4 = Math.max(location.getBlockZ(), location2.getBlockZ());
        long l2 = (long)n2 - (long)n + 1L;
        long l3 = (long)n4 - (long)n3 + 1L;
        long l4 = l2 * l3;
        long l5 = this.plugin.getConfig().getLong("claims.max-area-blocks", 16384L);
        if (l5 > 0L && l4 > l5 && !player.hasPermission("onzesmp.claim.unlimited") && !player.hasPermission("onzesmp.admin")) {
            return "Deze claim is te groot. Maximum is " + l5 + " blokken.";
        }
        if (!player.hasPermission("onzesmp.claim.unlimited") && !player.hasPermission("onzesmp.admin") && l4 > (l = this.getAvailableBlocks(player.getUniqueId()))) {
            long l6 = l4 - l;
            return "Sorry " + player.getName() + ", maar jij hebt maar " + l + " Claim Blocks en je komt " + l6 + " Claim Blocks tekort \ud83d\ude2d Misschien kan je een ticket maken en vragen voor meer Claim Blocks. Doe /discord";
        }
        int n5 = this.plugin.getConfig().getInt("claims.max-per-player", 5);
        n5 = Season1Features.maxClaims(player);
        if (n5 >= 0 && this.count(player.getUniqueId()) >= n5 && !player.hasPermission("onzesmp.claim.unlimited") && !player.hasPermission("onzesmp.admin")) {
            return "Je hebt je claimlimiet bereikt (" + n5 + ").";
        }
        World world = location.getWorld();
        if (this.overlapsReserved(world, n, n2, n3, n4)) {
            return "Dit gebied overlapt SpawnProtect, Jail of een /prot gebied.";
        }
        if (this.overlapsAnyClaim(world, n, n2, n3, n4)) {
            return "Dit gebied overlapt al een andere claim.";
        }
        String string = UUID.randomUUID().toString();
        String string2 = "regions." + string;
        this.data.get().set(string2 + ".world", (Object)world.getUID().toString());
        this.data.get().set(string2 + ".world-name", (Object)world.getName());
        this.data.get().set(string2 + ".min-x", (Object)n);
        this.data.get().set(string2 + ".max-x", (Object)n2);
        this.data.get().set(string2 + ".min-z", (Object)n3);
        this.data.get().set(string2 + ".max-z", (Object)n4);
        this.data.get().set(string2 + ".owner", (Object)player.getUniqueId().toString());
        this.data.get().set(string2 + ".owner-name", (Object)player.getName());
        this.data.get().set(string2 + ".trusted", new ArrayList());
        this.data.get().set(string2 + ".protect-explosions", (Object)true);
        this.data.get().set(string2 + ".protect-mobs", (Object)true);
        this.data.save();
        this.rebuildRegionCache();
        return null;
    }

    public boolean exists(Location location) {
        return this.findRegion(location) != null || this.legacyExists(location);
    }

    public UUID owner(Location location) {
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            return regionClaim.owner;
        }
        String string = this.data.get().getString(this.legacyKey(location) + ".owner");
        try {
            return string == null ? null : UUID.fromString(string);
        }
        catch (Exception exception) {
            return null;
        }
    }

    public String ownerName(Location location) {
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            return regionClaim.ownerName;
        }
        return this.data.get().getString(this.legacyKey(location) + ".owner-name", "onbekend");
    }

    public boolean isOwner(Player player, Location location) {
        UUID uUID = this.owner(location);
        return uUID != null && uUID.equals(player.getUniqueId());
    }

    public boolean trustedLegacy169(Player player, Location location) {
        if (this.isOwner(player, location) || player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.claim.bypass")) {
            return true;
        }
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            return regionClaim.trusted.contains(player.getUniqueId());
        }
        return this.data.get().getStringList(this.legacyKey(location) + ".trusted").contains(player.getUniqueId().toString());
    }

    public boolean explosionsProtected(Location location) {
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            return regionClaim.protectExplosions;
        }
        return this.data.get().getBoolean(this.legacyKey(location) + ".protect-explosions", true);
    }

    public boolean mobsProtected(Location location) {
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            return regionClaim.protectMobs;
        }
        return this.data.get().getBoolean(this.legacyKey(location) + ".protect-mobs", true);
    }

    public boolean unclaimLegacy169(Player player) {
        Location location = player.getLocation();
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            if (!(regionClaim.owner.equals(player.getUniqueId()) || player.hasPermission("onzesmp.admin") || player.isOp())) {
                return false;
            }
            this.data.get().set("regions." + regionClaim.id, null);
            this.data.save();
            this.rebuildRegionCache();
            return true;
        }
        if (!this.legacyExists(location)) {
            return false;
        }
        if (!(this.isOwner(player, location) || player.hasPermission("onzesmp.admin") || player.isOp())) {
            return false;
        }
        this.data.get().set(this.legacyKey(location), null);
        this.data.save();
        return true;
    }

    public boolean trust(Player player, String string, boolean bl) {
        Location location = player.getLocation();
        if (!this.exists(location) || !this.isOwner(player, location)) {
            return false;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)string);
        if (offlinePlayer == null || offlinePlayer.getUniqueId().equals(player.getUniqueId())) {
            return false;
        }
        RegionClaim regionClaim = this.findRegion(location);
        String string2 = regionClaim != null ? "regions." + regionClaim.id + ".trusted" : this.legacyKey(location) + ".trusted";
        ArrayList<String> arrayList = new ArrayList<String>(this.data.get().getStringList(string2));
        String string3 = offlinePlayer.getUniqueId().toString();
        if (bl) {
            if (!arrayList.contains(string3)) {
                arrayList.add(string3);
            }
        } else {
            arrayList.remove(string3);
        }
        this.data.get().set(string2, arrayList);
        this.data.save();
        if (regionClaim != null) {
            this.rebuildRegionCache();
        }
        return true;
    }

    public boolean setOption(Player player, String string, boolean bl) {
        Object object;
        Location location = player.getLocation();
        if (!this.exists(location) || !this.isOwner(player, location)) {
            return false;
        }
        RegionClaim regionClaim = this.findRegion(location);
        Object object2 = object = regionClaim != null ? "regions." + regionClaim.id : this.legacyKey(location);
        if (string.equals("mobs")) {
            this.data.get().set((String)object + ".protect-mobs", (Object)bl);
        } else if (string.equals("explosions")) {
            this.data.get().set((String)object + ".protect-explosions", (Object)bl);
        } else {
            return false;
        }
        this.data.save();
        if (regionClaim != null) {
            this.rebuildRegionCache();
        }
        return true;
    }

    public int count(UUID uUID) {
        int n = 0;
        for (RegionClaim object : this.regions.values()) {
            if (!uUID.equals(object.owner)) continue;
            ++n;
        }
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("claims");
        if (configurationSection != null) {
            for (String string : configurationSection.getKeys(false)) {
                ConfigurationSection configurationSection2 = configurationSection.getConfigurationSection(string);
                if (configurationSection2 == null) continue;
                for (String string2 : configurationSection2.getKeys(false)) {
                    if (!uUID.toString().equals(configurationSection2.getString(string2 + ".owner"))) continue;
                    ++n;
                }
            }
        }
        return n;
    }

    public String info(Location location) {
        RegionClaim regionClaim = this.findRegion(location);
        if (regionClaim != null) {
            long l = (long)regionClaim.maxX - (long)regionClaim.minX + 1L;
            long l2 = (long)regionClaim.maxZ - (long)regionClaim.minZ + 1L;
            return "Claim owner: " + regionClaim.ownerName + " | Gebied: " + l + "x" + l2 + " | Explosies beschermd: " + regionClaim.protectExplosions + " | Mob spawning beschermd: " + regionClaim.protectMobs;
        }
        if (this.legacyExists(location)) {
            return "Claim owner: " + this.ownerName(location) + " | Legacy chunk-claim | Explosies beschermd: " + this.explosionsProtected(location) + " | Mob spawning beschermd: " + this.mobsProtected(location);
        }
        return null;
    }

    public long getBaseBlocks() {
        return Math.max(0L, this.plugin.getConfig().getLong("claims.claim-blocks.start", 1000L));
    }

    public long getPlaytimeEarned(UUID uUID) {
        long l = Math.max(60L, this.plugin.getConfig().getLong("claims.claim-blocks.playtime-interval-seconds", 1800L));
        long l2 = Math.max(0L, this.plugin.getConfig().getLong("claims.claim-blocks.playtime-reward", 100L));
        long l3 = Math.max(0L, this.playerData.getPlaytimeSeconds(uUID));
        return l3 / l * l2;
    }

    public long getMessageCount(UUID uUID) {
        return Math.max(0L, this.data.get().getLong("player-stats." + String.valueOf(uUID) + ".messages", 0L));
    }

    public long getMessageEarned(UUID uUID) {
        long l = Math.max(1L, this.plugin.getConfig().getLong("claims.claim-blocks.message-interval", 100L));
        long l2 = Math.max(0L, this.plugin.getConfig().getLong("claims.claim-blocks.message-reward", 100L));
        return this.getMessageCount(uUID) / l * l2;
    }

    public long getBonusBlocks(UUID uUID) {
        return this.data.get().getLong("player-stats." + String.valueOf(uUID) + ".bonus-blocks", 0L);
    }

    public long getTotalEarnedBlocks(UUID uUID) {
        long l = this.getBaseBlocks() + this.getPlaytimeEarned(uUID) + this.getMessageEarned(uUID) + this.getBonusBlocks(uUID);
        return Math.max(0L, l);
    }

    public long getUsedBlocks(UUID uUID) {
        long l = 0L;
        for (RegionClaim object : this.regions.values()) {
            if (!uUID.equals(object.owner)) continue;
            long string = (long)object.maxX - (long)object.minX + 1L;
            long l2 = (long)object.maxZ - (long)object.minZ + 1L;
            l += Math.max(0L, string * l2);
        }
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("claims");
        if (configurationSection != null) {
            for (String string : configurationSection.getKeys(false)) {
                ConfigurationSection configurationSection2 = configurationSection.getConfigurationSection(string);
                if (configurationSection2 == null) continue;
                for (String string2 : configurationSection2.getKeys(false)) {
                    if (!uUID.toString().equals(configurationSection2.getString(string2 + ".owner"))) continue;
                    l += 256L;
                }
            }
        }
        return l;
    }

    public long getAvailableBlocks(UUID uUID) {
        return Math.max(0L, this.getTotalEarnedBlocks(uUID) - this.getUsedBlocks(uUID));
    }

    public long getBlocksUntilNextPlayReward(UUID uUID) {
        long l = Math.max(60L, this.plugin.getConfig().getLong("claims.claim-blocks.playtime-interval-seconds", 1800L));
        long l2 = Math.max(0L, this.playerData.getPlaytimeSeconds(uUID));
        long l3 = l2 % l;
        return l3 == 0L ? l : l - l3;
    }

    public long getMessagesUntilNextReward(UUID uUID) {
        long l = Math.max(1L, this.plugin.getConfig().getLong("claims.claim-blocks.message-interval", 100L));
        long l2 = this.getMessageCount(uUID) % l;
        return l2 == 0L ? l : l - l2;
    }

    public void recordChatMessage(Player player) {
        if (player == null) {
            return;
        }
        UUID uUID = player.getUniqueId();
        String string = "player-stats." + String.valueOf(uUID) + ".messages";
        long l = Math.max(0L, this.data.get().getLong(string, 0L));
        long l2 = l + 1L;
        this.data.get().set(string, (Object)l2);
        this.data.save();
        long l3 = Math.max(1L, this.plugin.getConfig().getLong("claims.claim-blocks.message-interval", 100L));
        if (l2 % l3 == 0L) {
            long l4 = Math.max(0L, this.plugin.getConfig().getLong("claims.claim-blocks.message-reward", 100L));
            MessageUtil.send((CommandSender)player, MessageUtil.success("Je hebt " + l4 + " extra Claim Blocks verdiend door " + l3 + " chatberichten te sturen! Je hebt nu " + this.getAvailableBlocks(uUID) + " Claim Blocks beschikbaar."));
        }
    }

    public void addBonusBlocks(UUID uUID, long l) {
        String string = "player-stats." + String.valueOf(uUID) + ".bonus-blocks";
        long l2 = this.data.get().getLong(string, 0L);
        this.data.get().set(string, (Object)(l2 + l));
        this.data.save();
    }

    public void setAvailableBlocks(UUID uUID, long l) {
        long l2 = this.getBaseBlocks() + this.getPlaytimeEarned(uUID) + this.getMessageEarned(uUID);
        long l3 = this.getUsedBlocks(uUID);
        long l4 = Math.max(0L, l) + l3 - l2;
        this.data.get().set("player-stats." + String.valueOf(uUID) + ".bonus-blocks", (Object)l4);
        this.data.save();
    }

    private void startPlaytimeRewardNotifier() {
        this.playtimeRewardTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            long l = Math.max(60L, this.plugin.getConfig().getLong("claims.claim-blocks.playtime-interval-seconds", 1800L));
            long l2 = Math.max(0L, this.plugin.getConfig().getLong("claims.claim-blocks.playtime-reward", 100L));
            for (Player player : Bukkit.getOnlinePlayers()) {
                UUID uUID = player.getUniqueId();
                long l3 = Math.max(0L, this.playerData.getPlaytimeSeconds(uUID)) / l;
                String string = "player-stats." + String.valueOf(uUID) + ".last-notified-play-tier";
                long l4 = this.data.get().getLong(string, -1L);
                if (l4 < 0L) {
                    this.data.get().set(string, (Object)l3);
                    continue;
                }
                if (l3 <= l4) continue;
                long l5 = l3 - l4;
                this.data.get().set(string, (Object)l3);
                MessageUtil.send((CommandSender)player, MessageUtil.success("Je hebt " + l5 * l2 + " extra Claim Blocks verdiend door te spelen! Je hebt nu " + this.getAvailableBlocks(uUID) + " Claim Blocks beschikbaar."));
            }
            this.data.save();
        }, 600L, 1200L);
    }

    public void shutdown() {
        if (this.playtimeRewardTask != null) {
            this.playtimeRewardTask.cancel();
        }
        this.data.save();
    }

    private boolean overlapsAnyClaim(World world, int n, int n2, int n3, int n4) {
        String string = world.getUID().toString();
        for (RegionClaim regionClaim : this.regions.values()) {
            if (!regionClaim.worldId.equals(string) || !this.rectOverlap(n, n2, n3, n4, regionClaim.minX, regionClaim.maxX, regionClaim.minZ, regionClaim.maxZ)) continue;
            return true;
        }
        int n5 = n >> 4;
        int n6 = n2 >> 4;
        int n7 = n3 >> 4;
        int n8 = n4 >> 4;
        for (int i = n5; i <= n6; ++i) {
            for (int j = n7; j <= n8; ++j) {
                int n9;
                int n10;
                int n11;
                int n12;
                String string2 = this.legacyKey(world, i, j);
                if (!this.data.get().contains(string2) || !this.rectOverlap(n, n2, n3, n4, n12 = i << 4, n11 = n12 + 15, n10 = j << 4, n9 = n10 + 15)) continue;
                return true;
            }
        }
        return false;
    }

    private boolean overlapsReserved(World world, int n, int n2, int n3, int n4) {
        Location location;
        Location location2 = this.jail.getPos1();
        if (this.locationRectOverlap(world, n, n2, n3, n4, location2, location = this.jail.getPos2())) {
            return true;
        }
        Location[] locationArray = this.spawnBounds();
        if (locationArray != null && this.locationRectOverlap(world, n, n2, n3, n4, locationArray[0], locationArray[1])) {
            return true;
        }
        for (String string : this.prot.names()) {
            for (int i = n; i <= n2; ++i) {
                for (int j = n3; j <= n4; ++j) {
                    if (!this.prot.contains(string, new Location(world, (double)i, 0.0, (double)j))) continue;
                    return true;
                }
            }
        }
        return false;
    }

    private boolean locationRectOverlap(World world, int n, int n2, int n3, int n4, Location location, Location location2) {
        if (location == null || location2 == null || location.getWorld() == null || !location.getWorld().equals((Object)world)) {
            return false;
        }
        int n5 = Math.min(location.getBlockX(), location2.getBlockX());
        int n6 = Math.max(location.getBlockX(), location2.getBlockX());
        int n7 = Math.min(location.getBlockZ(), location2.getBlockZ());
        int n8 = Math.max(location.getBlockZ(), location2.getBlockZ());
        return this.rectOverlap(n, n2, n3, n4, n5, n6, n7, n8);
    }

    private boolean rectOverlap(int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8) {
        return n2 >= n5 && n <= n6 && n4 >= n7 && n3 <= n8;
    }

    private String legacyKey(World world, int n, int n2) {
        return "claims." + String.valueOf(world.getUID()) + "." + n + "_" + n2;
    }

    private String legacyKey(Location location) {
        return this.legacyKey(location.getWorld(), location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }

    private boolean legacyExists(Location location) {
        return location != null && location.getWorld() != null && this.data.get().contains(this.legacyKey(location));
    }

    private void rebuildRegionCache() {
        this.regions.clear();
        this.regionIndex.clear();
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("regions");
        if (configurationSection == null) {
            return;
        }
        for (String string2 : configurationSection.getKeys(false)) {
            String string3 = "regions." + string2;
            String string4 = this.data.get().getString(string3 + ".world");
            String string5 = this.data.get().getString(string3 + ".owner");
            if (string4 == null || string5 == null) continue;
            try {
                UUID uUID = UUID.fromString(string5);
                RegionClaim regionClaim = new RegionClaim(string2, string4, this.data.get().getInt(string3 + ".min-x", 0), this.data.get().getInt(string3 + ".max-x", 0), this.data.get().getInt(string3 + ".min-z", 0), this.data.get().getInt(string3 + ".max-z", 0), uUID, this.data.get().getString(string3 + ".owner-name", "onbekend"), this.toUuidSet(this.data.get().getStringList(string3 + ".trusted")), this.data.get().getBoolean(string3 + ".protect-explosions", true), this.data.get().getBoolean(string3 + ".protect-mobs", true));
                this.regions.put(string2, regionClaim);
                int n = regionClaim.minX >> 4;
                int n2 = regionClaim.maxX >> 4;
                int n3 = regionClaim.minZ >> 4;
                int n4 = regionClaim.maxZ >> 4;
                for (int i = n; i <= n2; ++i) {
                    for (int j = n3; j <= n4; ++j) {
                        this.regionIndex.computeIfAbsent(this.indexKey(string4, i, j), string -> new ArrayList()).add(string2);
                    }
                }
            }
            catch (Exception exception) {
            }
        }
    }

    private RegionClaim findRegion(Location location) {
        if (location == null || location.getWorld() == null) {
            return null;
        }
        String string = location.getWorld().getUID().toString();
        List<String> list = this.regionIndex.get(this.indexKey(string, location.getBlockX() >> 4, location.getBlockZ() >> 4));
        if (list == null) {
            return null;
        }
        int n = location.getBlockX();
        int n2 = location.getBlockZ();
        for (String string2 : list) {
            RegionClaim regionClaim = this.regions.get(string2);
            if (regionClaim == null || n < regionClaim.minX || n > regionClaim.maxX || n2 < regionClaim.minZ || n2 > regionClaim.maxZ) continue;
            return regionClaim;
        }
        return null;
    }

    private String indexKey(String string, int n, int n2) {
        return string + ":" + n + ":" + n2;
    }

    private Set<UUID> toUuidSet(List<String> list) {
        HashSet<UUID> hashSet = new HashSet<UUID>();
        for (String string : list) {
            try {
                hashSet.add(UUID.fromString(string));
            }
            catch (Exception exception) {}
        }
        return hashSet;
    }

    private Location[] spawnBounds() {
        try {
            Field field = SpawnProtectManager.class.getDeclaredField("data");
            field.setAccessible(true);
            Object object = field.get(this.spawn);
            Method method = object.getClass().getMethod("get", new Class[0]);
            Object object2 = method.invoke(object, new Object[0]);
            Method method2 = object2.getClass().getMethod("getConfigurationSection", String.class);
            Object object3 = method2.invoke(object2, "region.pos1");
            Object object4 = method2.invoke(object2, "region.pos2");
            if (object3 == null || object4 == null) {
                return null;
            }
            return new Location[]{LocationUtil.load((ConfigurationSection)object3), LocationUtil.load((ConfigurationSection)object4)};
        }
        catch (Exception exception) {
            return null;
        }
    }

    public boolean trusted(Player player, Location location) {
        return ClaimUpgrade169.trusted(this, player, location);
    }

    public boolean unclaim(Player player) {
        return ClaimUpgrade169.unclaim(this, player);
    }

    private static final class RegionClaim {
        final String id;
        final String worldId;
        final String ownerName;
        final int minX;
        final int maxX;
        final int minZ;
        final int maxZ;
        final UUID owner;
        final Set<UUID> trusted;
        final boolean protectExplosions;
        final boolean protectMobs;

        RegionClaim(String string, String string2, int n, int n2, int n3, int n4, UUID uUID, String string3, Set<UUID> set, boolean bl, boolean bl2) {
            this.id = string;
            this.worldId = string2;
            this.minX = n;
            this.maxX = n2;
            this.minZ = n3;
            this.maxZ = n4;
            this.owner = uUID;
            this.ownerName = string3;
            this.trusted = set;
            this.protectExplosions = bl;
            this.protectMobs = bl2;
        }
    }
}

