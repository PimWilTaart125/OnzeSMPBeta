/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.data.BlockData
 *  org.bukkit.block.data.FaceAttachable$AttachedFace
 *  org.bukkit.block.data.type.Switch
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.permissions.PermissionAttachment
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.hooks.LuckPermsHook;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.type.Switch;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class JailManager {
    private final OnzeSMP plugin;
    private final LuckPermsHook luckPerms;
    private final DataFile data;
    private final Set<UUID> setupPlayers = new HashSet<UUID>();
    private final Set<UUID> buttonMode = new HashSet<UUID>();
    private final Map<UUID, Location> lastSetupBlock = new HashMap<UUID, Location>();
    private final Map<UUID, Location> setupPos1 = new HashMap<UUID, Location>();
    private final Map<UUID, ButtonType> expectedButtons = new HashMap<UUID, ButtonType>();
    private final Map<UUID, Long> lastMoveAt = new HashMap<UUID, Long>();
    private final Map<UUID, Long> blackWoolSince = new HashMap<UUID, Long>();
    private final Map<UUID, Long> escapeCooldown = new HashMap<UUID, Long>();
    private final Map<String, FloorState> floorStates = new HashMap<String, FloorState>();
    private final Map<UUID, List<PermissionAttachment>> voiceAttachments = new HashMap<UUID, List<PermissionAttachment>>();
    private BukkitTask timerTask;
    private BukkitTask afkTask;
    private BukkitTask buttonTask;
    private BukkitTask floorTask;

    public JailManager(OnzeSMP onzeSMP, LuckPermsHook luckPermsHook) {
        this.plugin = onzeSMP;
        this.luckPerms = luckPermsHook;
        this.data = new DataFile(onzeSMP, "jail.yml");
        this.startTasks();
    }

    public boolean canAdmin(Player player) {
        if (player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.jail") || player.hasPermission("onzesmp.jail.setup")) {
            return true;
        }
        return this.luckPerms != null && this.luckPerms.isInAnyGroup(player, this.plugin.getConfig().getStringList("admin-access.luckperms-groups"));
    }

    public void giveSetupTool(Player player) {
        this.beginSetup(player);
    }

    public void beginSetup(Player player) {
        this.setupPlayers.add(player.getUniqueId());
        this.buttonMode.remove(player.getUniqueId());
        this.lastSetupBlock.remove(player.getUniqueId());
        this.setupPos1.remove(player.getUniqueId());
        player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.DIAMOND_PICKAXE)});
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Jail setup gestart. Break 1 block met de pickaxe en doe daarna /jail hoek 1."));
    }

    public boolean isSetupTool(Player player) {
        return this.setupPlayers.contains(player.getUniqueId()) && player.getInventory().getItemInMainHand().getType() == Material.DIAMOND_PICKAXE;
    }

    public boolean isInSetup(Player player) {
        return this.setupPlayers.contains(player.getUniqueId());
    }

    public void captureSetupBlock(Player player, Location location) {
        if (!this.setupPlayers.contains(player.getUniqueId())) {
            return;
        }
        this.lastSetupBlock.put(player.getUniqueId(), location.getBlock().getLocation());
        if (this.buttonMode.contains(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jail("Block geselecteerd voor een knop. Gebruik nu /jail gold, /jail diamond, /jail emerald, /jail lapis, /jail netherite of /jail ancientdebris."));
        } else if (!this.setupPos1.containsKey(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jail("Block geselecteerd. Doe nu /jail hoek 1."));
        } else {
            MessageUtil.send((CommandSender)player, MessageUtil.jail("Tegenovergesteld block geselecteerd. Doe nu /jail hoek 2."));
        }
    }

    public void confirmCorner(Player player, int n) {
        if (!this.setupPlayers.contains(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Start eerst met /jail setup."));
            return;
        }
        Location location = this.lastSetupBlock.get(player.getUniqueId());
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Break eerst een block met de jail-pickaxe."));
            return;
        }
        if (n == 1) {
            this.setupPos1.put(player.getUniqueId(), location);
            this.lastSetupBlock.remove(player.getUniqueId());
            MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Hoek 1 opgeslagen. Ga naar de tegenovergestelde hoek, break een block en doe /jail hoek 2."));
            return;
        }
        if (n != 2) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Gebruik /jail hoek 1 of /jail hoek 2."));
            return;
        }
        Location location2 = this.setupPos1.get(player.getUniqueId());
        if (location2 == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Stel eerst hoek 1 in."));
            return;
        }
        if (!location2.getWorld().equals((Object)location.getWorld())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Beide hoeken moeten in dezelfde wereld staan."));
            return;
        }
        ConfigurationSection configurationSection = this.data.get().isConfigurationSection("setup") ? this.data.get().getConfigurationSection("setup") : this.data.get().createSection("setup");
        LocationUtil.save(configurationSection.createSection("pos1"), location2);
        LocationUtil.save(configurationSection.createSection("pos2"), location);
        configurationSection.set("spawn", null);
        configurationSection.set("floor-y", null);
        configurationSection.set("floor-built", (Object)false);
        configurationSection.set("finished", (Object)false);
        this.data.get().set("buttons", null);
        this.data.save();
        this.setupPos1.remove(player.getUniqueId());
        this.lastSetupBlock.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Jail gebied gemaakt. Gebruik /jail vloer om de stone/cobble/slab/black-wool vloer te maken."));
        MessageUtil.send((CommandSender)player, MessageUtil.jail("Daarna: /jail knoppen, break een muurblock en kies bijvoorbeeld /jail gold."));
    }

    public void enterButtonMode(Player player) {
        if (this.getPos1() == null || this.getPos2() == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Maak eerst hoek 1 en hoek 2."));
            return;
        }
        this.setupPlayers.add(player.getUniqueId());
        this.buttonMode.add(player.getUniqueId());
        this.lastSetupBlock.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Knoppenstand actief. Break 1 muurblock en doe daarna /jail gold, /jail diamond, /jail emerald, /jail lapis, /jail netherite, /jail ancientdebris, /jail redstone of /jail iron."));
    }

    public void setButtonFromSelection(Player player, ButtonType buttonType) {
        if (!this.buttonMode.contains(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Gebruik eerst /jail knoppen."));
            return;
        }
        Location location = this.lastSetupBlock.get(player.getUniqueId());
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Break eerst het block waar de knop moet komen."));
            return;
        }
        Block block = location.getBlock();
        block.setType(buttonType.blockMaterial(), false);
        Block block2 = this.placeWallButton(player, block);
        String string = "buttons." + buttonType.name().toLowerCase(Locale.ROOT);
        LocationUtil.save(this.data.get().createSection(string + ".base"), block.getLocation());
        LocationUtil.save(this.data.get().createSection(string + ".button"), block2.getLocation());
        this.data.save();
        this.lastSetupBlock.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess(buttonType.name().replace('_', ' ') + " knop opgeslagen. Break nog een block voor een volgende knop, of gebruik /jail klaar als je klaar bent."));
    }

    public void setButton(Player player, ButtonType buttonType) {
        this.setButtonFromSelection(player, buttonType);
    }

    private Block placeWallButton(Player player, Block block) {
        Block block2;
        double d = player.getLocation().getX() - ((double)block.getX() + 0.5);
        double d2 = player.getLocation().getZ() - ((double)block.getZ() + 0.5);
        BlockFace blockFace2 = Math.abs(d) >= Math.abs(d2) ? (d >= 0.0 ? BlockFace.EAST : BlockFace.WEST) : (d2 >= 0.0 ? BlockFace.SOUTH : BlockFace.NORTH);
        ArrayList<BlockFace> arrayList = new ArrayList<BlockFace>();
        arrayList.add(blockFace2);
        for (BlockFace blockFace3 : List.of(BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST)) {
            if (arrayList.contains(blockFace3)) continue;
            arrayList.add(blockFace3);
        }
        for (BlockFace blockFace3 : arrayList) {
            block2 = block.getRelative(blockFace3);
            if (block2.getType() != Material.AIR) continue;
            block2.setType(Material.STONE_BUTTON, false);
            BlockData blockData = block2.getBlockData();
            if (blockData instanceof Switch) {
                Switch switch_ = (Switch)blockData;
                switch_.setAttachedFace(FaceAttachable.AttachedFace.WALL);
                switch_.setFacing(blockFace3);
                block2.setBlockData((BlockData)switch_, false);
            }
            return block2;
        }
        Block block3 = block.getRelative(BlockFace.UP);
        block3.setType(Material.STONE_BUTTON, false);
        BlockData blockData2 = block3.getBlockData();
        if (blockData2 instanceof Switch) {
            Switch switch_2 = (Switch)blockData2;
            switch_2.setAttachedFace(FaceAttachable.AttachedFace.FLOOR);
            switch_2.setFacing(BlockFace.NORTH);
            block3.setBlockData((BlockData)switch_2, false);
        }
        return block3;
    }

    public ButtonType buttonAt(Location location) {
        for (ButtonType buttonType : ButtonType.values()) {
            String string = "buttons." + buttonType.name().toLowerCase(Locale.ROOT);
            Location location2 = LocationUtil.load(this.data.get().getConfigurationSection(string + ".base"));
            Location location3 = LocationUtil.load(this.data.get().getConfigurationSection(string + ".button"));
            if (!this.sameBlock(location2, location) && !this.sameBlock(location3, location)) continue;
            return buttonType;
        }
        return null;
    }

    public void buildFloor(Player player) {
        Location location = this.getPos1();
        Location location2 = this.getPos2();
        if (location == null || location2 == null || !location.getWorld().equals((Object)location2.getWorld())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Maak eerst de jail met hoek 1 en hoek 2."));
            return;
        }
        int n = Math.min(location.getBlockY(), location2.getBlockY());
        for (int i = Math.min(location.getBlockX(), location2.getBlockX()); i <= Math.max(location.getBlockX(), location2.getBlockX()); ++i) {
            for (int j = Math.min(location.getBlockZ(), location2.getBlockZ()); j <= Math.max(location.getBlockZ(), location2.getBlockZ()); ++j) {
                location.getWorld().getBlockAt(i, n, j).setType(Material.STONE, false);
                location.getWorld().getBlockAt(i, n - 1, j).setType(Material.BLACK_WOOL, false);
            }
        }
        this.data.get().set("setup.floor-y", (Object)n);
        this.data.get().set("setup.floor-built", (Object)true);
        this.data.save();
        this.floorStates.clear();
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Jailvloer gemaakt: STONE boven BLACK_WOOL. De vloer kan nu afbrokkelen en zichzelf herstellen."));
    }

    public void finishSetup(Player player) {
        if (this.getPos1() == null || this.getPos2() == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("De jail heeft nog geen hoek 1 en hoek 2."));
            return;
        }
        if (!this.data.get().getBoolean("setup.floor-built", false)) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Gebruik eerst /jail vloer."));
            return;
        }
        if (this.availableButtons().isEmpty()) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Maak eerst minimaal 1 jailknop via /jail knoppen."));
            return;
        }
        this.data.get().set("setup.finished", (Object)true);
        this.data.save();
        this.setupPlayers.remove(player.getUniqueId());
        this.buttonMode.remove(player.getUniqueId());
        this.lastSetupBlock.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Jail is gemaakt en opgeslagen."));
        if (this.getSpawn() == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jail("Ga nu op de plek staan waar jailed spelers moeten spawnen en doe /jail setspawn."));
        } else {
            MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Jail spawn bestaat al. De jail is klaar voor gebruik."));
        }
    }

    public void setJailSpawnAtPlayer(Player player) {
        Location location = this.getPos1();
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Maak eerst de jail-regio."));
            return;
        }
        if (!location.getWorld().equals((Object)player.getWorld())) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("De jail spawn moet in dezelfde wereld staan als de jail."));
            return;
        }
        Location location2 = player.getLocation().clone();
        LocationUtil.save(this.data.get().createSection("setup.spawn"), location2);
        this.data.save();
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Jail spawn opgeslagen. Jailed spelers worden hier geplaatst."));
    }

    public boolean jail(Player player, long l, String string, String string2) {
        if (!this.isSetupComplete()) {
            return false;
        }
        UUID uUID = player.getUniqueId();
        long l2 = System.currentTimeMillis() + l * 1000L;
        String string3 = "players." + String.valueOf(uUID);
        this.data.get().set(string3 + ".until", (Object)l2);
        this.data.get().set(string3 + ".name", (Object)player.getName());
        this.data.get().set(string3 + ".reason", (Object)(string == null || string.isBlank() ? "Geen reden opgegeven" : string));
        this.data.get().set(string3 + ".staff", (Object)(string2 == null ? "Console" : string2));
        this.data.get().set(string3 + ".original-gamemode", (Object)player.getGameMode().name());
        this.data.save();
        this.applyLuckPermsJailGroup(player.getName(), true);
        this.applyRestrictions(player);
        this.lastMoveAt.put(uUID, System.currentTimeMillis());
        Location location = this.getSpawn();
        if (location != null) {
            player.teleport(location);
        }
        MessageUtil.send((CommandSender)player, MessageUtil.jailError("Hey " + player.getName() + ", jij bent in jail gezet door " + string2 + ". Reden: " + string + ". Tijd: " + JailManager.formatDuration(l) + "."));
        return true;
    }

    public boolean jail(Player player, long l) {
        return this.jail(player, l, "Geen reden opgegeven", "OnzeSMP AntiCheat");
    }

    public boolean unjail(UUID uUID) {
        if (!this.data.get().contains("players." + String.valueOf(uUID))) {
            return false;
        }
        String string = "players." + String.valueOf(uUID);
        String string2 = this.data.get().getString(string + ".name", uUID.toString());
        String string3 = this.data.get().getString(string + ".original-gamemode", "SURVIVAL");
        this.data.get().set(string, null);
        this.data.save();
        this.applyLuckPermsJailGroup(string2, false);
        this.expectedButtons.remove(uUID);
        this.lastMoveAt.remove(uUID);
        this.blackWoolSince.remove(uUID);
        this.escapeCooldown.remove(uUID);
        Player player = Bukkit.getPlayer((UUID)uUID);
        if (player != null) {
            this.removeVoiceRestrictions(player);
            try {
                player.setGameMode(GameMode.valueOf((String)string3));
            }
            catch (IllegalArgumentException illegalArgumentException) {
                player.setGameMode(GameMode.SURVIVAL);
            }
            MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Je jailstraf is be\u00ebindigd."));
        }
        return true;
    }

    public boolean isJailed(UUID uUID) {
        long l = this.data.get().getLong("players." + String.valueOf(uUID) + ".until", 0L);
        if (l <= 0L) {
            return false;
        }
        if (l <= System.currentTimeMillis()) {
            this.unjail(uUID);
            return false;
        }
        return true;
    }

    public long remainingSeconds(UUID uUID) {
        if (!this.isJailed(uUID)) {
            return 0L;
        }
        return Math.max(0L, (this.data.get().getLong("players." + String.valueOf(uUID) + ".until") - System.currentTimeMillis() + 999L) / 1000L);
    }

    public void addTime(UUID uUID, long l) {
        if (!this.isJailed(uUID)) {
            return;
        }
        this.data.get().set("players." + String.valueOf(uUID) + ".until", (Object)(this.data.get().getLong("players." + String.valueOf(uUID) + ".until") + l * 1000L));
        this.data.save();
    }

    public void reduceTime(UUID uUID, long l) {
        if (!this.isJailed(uUID)) {
            return;
        }
        long l2 = this.data.get().getLong("players." + String.valueOf(uUID) + ".until");
        long l3 = l2 - l * 1000L;
        if (l3 <= System.currentTimeMillis()) {
            this.unjail(uUID);
        } else {
            this.data.get().set("players." + String.valueOf(uUID) + ".until", (Object)l3);
            this.data.save();
        }
    }

    public void handleButton(Player player, ButtonType buttonType, Location location) {
        UUID uUID = player.getUniqueId();
        if (!this.isJailed(uUID)) {
            return;
        }
        if (this.isStandingOnBlackWool(player)) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je kunt geen knop gebruiken terwijl je op BLACK_WOOL staat."));
            return;
        }
        double d = this.plugin.getConfig().getDouble("jail.button-max-distance", 4.0);
        if (!player.getWorld().equals((Object)location.getWorld()) || player.getLocation().distanceSquared(location) > d * d) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je staat te ver van de knop af."));
            return;
        }
        ButtonType buttonType2 = this.expectedButtons.get(uUID);
        if (buttonType2 == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jail("Er is nu geen knopopdracht. Wacht op de volgende opdracht."));
            return;
        }
        if (buttonType2 == buttonType) {
            this.expectedButtons.remove(uUID);
            long l = this.plugin.getConfig().getLong("jail.correct-button-reduce-seconds", 60L);
            this.reduceTime(uUID, l);
            MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Correcte " + buttonType.name().replace('_', ' ') + " knop! -" + JailManager.formatDuration(l) + " jailtijd."));
        } else {
            long l = this.plugin.getConfig().getLong("jail.wrong-button-extra-seconds", 60L);
            this.addTime(uUID, l);
            player.damage(1.0);
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Verkeerde knop. +" + JailManager.formatDuration(l) + " straf."));
        }
    }

    public void markMoved(Player player, Location location, Location location2) {
        double d;
        double d2;
        if (!this.isJailed(player.getUniqueId()) || location2 == null) {
            return;
        }
        double d3 = location2.getX() - location.getX();
        if (d3 * d3 + (d2 = location2.getY() - location.getY()) * d2 + (d = location2.getZ() - location.getZ()) * d > 0.01) {
            this.lastMoveAt.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    public void handleEscape(Player player) {
        long l;
        UUID uUID = player.getUniqueId();
        if (!this.isJailed(uUID)) {
            return;
        }
        long l2 = System.currentTimeMillis();
        if (l2 - (l = this.escapeCooldown.getOrDefault(uUID, 0L).longValue()) < 2000L) {
            return;
        }
        this.escapeCooldown.put(uUID, l2);
        long l3 = this.plugin.getConfig().getLong("jail.escape-extra-seconds", 300L);
        this.addTime(uUID, l3);
        player.damage(1.0);
        MessageUtil.send((CommandSender)player, MessageUtil.jailError("Hey, jij hebt geprobeerd te ontsnappen. +" + JailManager.formatDuration(l3) + " jailtijd."));
    }

    public void enforce(Player player) {
        if (!this.isJailed(player.getUniqueId())) {
            return;
        }
        this.applyRestrictions(player);
        this.lastMoveAt.put(player.getUniqueId(), System.currentTimeMillis());
        Location location = this.getSpawn();
        if (location != null) {
            player.teleport(location);
        }
        MessageUtil.send((CommandSender)player, MessageUtil.jail("Je zit nog " + JailManager.formatDuration(this.remainingSeconds(player.getUniqueId())) + " in jail. Spawnjoin wordt genegeerd zolang je jailed bent."));
    }

    private void applyRestrictions(Player player) {
        player.setGameMode(GameMode.ADVENTURE);
        player.setAllowFlight(false);
        player.setFlying(false);
        this.removeVoiceRestrictions(player);
        ArrayList<PermissionAttachment> arrayList = new ArrayList<PermissionAttachment>();
        arrayList.add(player.addAttachment((Plugin)this.plugin, "voicechat.speak", false));
        arrayList.add(player.addAttachment((Plugin)this.plugin, "voicechat.listen", false));
        arrayList.add(player.addAttachment((Plugin)this.plugin, "voicechat.groups", false));
        this.voiceAttachments.put(player.getUniqueId(), arrayList);
    }

    private void removeVoiceRestrictions(Player player) {
        List<PermissionAttachment> list = this.voiceAttachments.remove(player.getUniqueId());
        if (list == null) {
            return;
        }
        for (PermissionAttachment permissionAttachment : list) {
            try {
                player.removeAttachment(permissionAttachment);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
    }

    private void applyLuckPermsJailGroup(String string, boolean bl) {
        if (string == null || string.isBlank()) {
            return;
        }
        String string2 = this.plugin.getConfig().getString("jail.luckperms-group", "jail");
        if (string2 == null || string2.isBlank() || Bukkit.getPluginManager().getPlugin("LuckPerms") == null) {
            return;
        }
        String string3 = bl ? "add" : "remove";
        Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)("lp user " + string + " parent " + string3 + " " + string2));
    }

    public boolean isInside(Location location) {
        Location location2 = this.getPos1();
        Location location3 = this.getPos2();
        if (location2 == null || location3 == null || location == null || location.getWorld() == null || !location.getWorld().equals((Object)location2.getWorld())) {
            return false;
        }
        return location.getX() >= Math.min(location2.getX(), location3.getX()) && location.getX() <= Math.max(location2.getX(), location3.getX()) + 1.0 && location.getY() >= Math.min(location2.getY(), location3.getY()) && location.getY() <= Math.max(location2.getY(), location3.getY()) + 3.0 && location.getZ() >= Math.min(location2.getZ(), location3.getZ()) && location.getZ() <= Math.max(location2.getZ(), location3.getZ()) + 1.0;
    }

    public Location getPos1() {
        return LocationUtil.load(this.data.get().getConfigurationSection("setup.pos1"));
    }

    public Location getPos2() {
        return LocationUtil.load(this.data.get().getConfigurationSection("setup.pos2"));
    }

    public Location getSpawn() {
        return LocationUtil.load(this.data.get().getConfigurationSection("setup.spawn"));
    }

    public boolean isSetupComplete() {
        return this.getPos1() != null && this.getPos2() != null && this.getSpawn() != null && this.data.get().getBoolean("setup.finished", false) && this.data.get().getBoolean("setup.floor-built", false) && !this.availableButtons().isEmpty();
    }

    public OfflinePlayer findStoredPlayer(String string) {
        ConfigurationSection configurationSection = this.data.get().getConfigurationSection("players");
        if (configurationSection != null) {
            for (String string2 : configurationSection.getKeys(false)) {
                if (!string.equalsIgnoreCase(configurationSection.getString(string2 + ".name"))) continue;
                try {
                    return Bukkit.getOfflinePlayer((UUID)UUID.fromString(string2));
                }
                catch (IllegalArgumentException illegalArgumentException) {
                }
            }
        }
        return null;
    }

    private void startTasks() {
        this.timerTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            ConfigurationSection configurationSection = this.data.get().getConfigurationSection("players");
            if (configurationSection == null) {
                return;
            }
            for (String string : new HashSet<String>(configurationSection.getKeys(false))) {
                try {
                    Player player;
                    UUID uUID = UUID.fromString(string);
                    if (!this.isJailed(uUID) || (player = Bukkit.getPlayer((UUID)uUID)) == null) continue;
                    if (!this.isInside(player.getLocation())) {
                        this.handleEscape(player);
                        Location location = this.getSpawn();
                        if (location != null) {
                            player.teleport(location);
                        }
                    }
                    this.checkBlackWool(player);
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }, 20L, 20L);
        this.afkTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::checkAfk, 20L, 20L);
        long l = Math.max(20L, this.plugin.getConfig().getLong("jail.button-interval-seconds", 60L) * 20L);
        this.buttonTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::assignButtons, l, l);
        this.floorTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::updateFloor, 10L, 10L);
    }

    private void checkAfk() {
        long l = System.currentTimeMillis();
        long l2 = this.plugin.getConfig().getLong("jail.afk-seconds", 15L) * 1000L;
        long l3 = this.plugin.getConfig().getLong("jail.afk-extra-seconds", 60L);
        for (Player player : Bukkit.getOnlinePlayers()) {
            long l4;
            UUID uUID = player.getUniqueId();
            if (!this.isJailed(uUID) || l - (l4 = this.lastMoveAt.getOrDefault(uUID, l).longValue()) < l2) continue;
            this.lastMoveAt.put(uUID, l);
            this.addTime(uUID, l3);
            player.damage(1.0);
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je mag niet AFK zijn. +" + JailManager.formatDuration(l3) + " straf."));
        }
    }

    private void assignButtons() {
        List<ButtonType> list = this.availableButtons();
        if (list.isEmpty()) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uUID = player.getUniqueId();
            if (!this.isJailed(uUID) || this.expectedButtons.containsKey(uUID)) continue;
            ButtonType buttonType = list.get(ThreadLocalRandom.current().nextInt(list.size()));
            this.expectedButtons.put(uUID, buttonType);
            MessageUtil.jail("Druk de " + buttonType.name().replace('_', ' ') + " knop om 1 minuut van je straf af te halen. Sta dichtbij en niet op BLACK_WOOL.");
        }
    }

    private List<ButtonType> availableButtons() {
        ArrayList<ButtonType> arrayList = new ArrayList<ButtonType>();
        for (ButtonType buttonType : ButtonType.values()) {
            String string = "buttons." + buttonType.name().toLowerCase(Locale.ROOT) + ".base";
            if (LocationUtil.load(this.data.get().getConfigurationSection(string)) == null) continue;
            arrayList.add(buttonType);
        }
        return arrayList;
    }

    private void checkBlackWool(Player player) {
        long l;
        long l2;
        UUID uUID2 = player.getUniqueId();
        if (!this.isStandingOnBlackWool(player)) {
            this.blackWoolSince.remove(uUID2);
            return;
        }
        long l3 = System.currentTimeMillis();
        if (l3 - (l2 = this.blackWoolSince.computeIfAbsent(uUID2, uUID -> l3).longValue()) >= (l = this.plugin.getConfig().getLong("jail.black-wool-seconds", 10L) * 1000L)) {
            long l4 = this.plugin.getConfig().getLong("jail.black-wool-extra-seconds", 60L);
            this.addTime(uUID2, l4);
            player.damage(1.0);
            this.blackWoolSince.put(uUID2, l3);
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Hey, jij bent te lang op BLACK_WOOL blijven staan. +" + JailManager.formatDuration(l4) + " straf."));
        }
    }

    public boolean isStandingOnBlackWool(Player player) {
        Material material = player.getLocation().clone().subtract(0.0, 0.2, 0.0).getBlock().getType();
        return material == Material.BLACK_WOOL;
    }

    private void updateFloor() {
        FloorState object;
        String string2;
        Location location = this.getPos1();
        Location location2 = this.getPos2();
        if (location == null || location2 == null || !this.data.get().getBoolean("setup.floor-built", false)) {
            return;
        }
        int n = this.data.get().getInt("setup.floor-y", Math.min(location.getBlockY(), location2.getBlockY()));
        long l = System.currentTimeMillis();
        long l2 = this.plugin.getConfig().getLong("jail.floor-step-seconds", 3L) * 1000L;
        long l3 = this.plugin.getConfig().getLong("jail.floor-recover-seconds", 3L) * 1000L;
        HashSet<String> hashSet = new HashSet<String>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!this.isJailed(player.getUniqueId()) || !player.getWorld().equals((Object)location.getWorld())) continue;
            int n2 = player.getLocation().getBlockX();
            int n3 = player.getLocation().getBlockZ();
            if (n2 < Math.min(location.getBlockX(), location2.getBlockX()) || n2 > Math.max(location.getBlockX(), location2.getBlockX()) || n3 < Math.min(location.getBlockZ(), location2.getBlockZ()) || n3 > Math.max(location.getBlockZ(), location2.getBlockZ())) continue;
            string2 = this.floorKey(location.getWorld().getName(), n2, n, n3);
            hashSet.add(string2);
            object = this.floorStates.computeIfAbsent(string2, string -> new FloorState(l));
            object.lastOccupied = l;
            if (l - object.lastChanged < l2) continue;
            Block block = location.getWorld().getBlockAt(n2, n, n3);
            Material material = block.getType();
            if (material == Material.STONE) {
                block.setType(Material.COBBLESTONE, false);
            } else if (material == Material.COBBLESTONE) {
                block.setType(Material.COBBLESTONE_SLAB, false);
            } else if (material == Material.COBBLESTONE_SLAB) {
                block.setType(Material.AIR, false);
            }
            object.lastChanged = l;
        }
        for (int i = Math.min(location.getBlockX(), location2.getBlockX()); i <= Math.max(location.getBlockX(), location2.getBlockX()); ++i) {
            for (int j = Math.min(location.getBlockZ(), location2.getBlockZ()); j <= Math.max(location.getBlockZ(), location2.getBlockZ()); ++j) {
                String string3 = this.floorKey(location.getWorld().getName(), i, n, j);
                FloorState floorState = this.floorStates.computeIfAbsent(string3, string -> new FloorState(l));
                if (hashSet.contains(string3) || l - floorState.lastOccupied < l3 || l - floorState.lastChanged < l3) continue;
                Block block = location.getWorld().getBlockAt(i, n, j);
                Material material = block.getType();
                if (material == Material.AIR) {
                    block.setType(Material.COBBLESTONE_SLAB, false);
                } else if (material == Material.COBBLESTONE_SLAB) {
                    block.setType(Material.COBBLESTONE, false);
                } else if (material == Material.COBBLESTONE) {
                    block.setType(Material.STONE, false);
                }
                floorState.lastChanged = l;
            }
        }
    }

    private String floorKey(String string, int n, int n2, int n3) {
        return string + ":" + n + ":" + n2 + ":" + n3;
    }

    private boolean sameBlock(Location location, Location location2) {
        return location != null && location2 != null && location.getWorld() != null && location.getWorld().equals((Object)location2.getWorld()) && location.getBlockX() == location2.getBlockX() && location.getBlockY() == location2.getBlockY() && location.getBlockZ() == location2.getBlockZ();
    }

    public static ButtonType parseButtonType(String string) {
        String string2 = string.toUpperCase(Locale.ROOT).replace('-', '_');
        if (string2.equals("ANCIENTDEBRIS")) {
            string2 = "ANCIENT_DEBRIS";
        }
        return ButtonType.valueOf(string2);
    }

    public static long parseDuration(String string) {
        if (string == null || string.length() < 2) {
            return -1L;
        }
        try {
            long l = Long.parseLong(string.substring(0, string.length() - 1));
            if (l <= 0L) {
                return -1L;
            }
            return switch (Character.toLowerCase(string.charAt(string.length() - 1))) {
                case 's' -> l;
                case 'm' -> l * 60L;
                case 'h' -> l * 3600L;
                case 'd' -> l * 86400L;
                default -> -1L;
            };
        }
        catch (NumberFormatException numberFormatException) {
            return -1L;
        }
    }

    public static String formatDuration(long l) {
        long l2 = l / 86400L;
        long l3 = (l %= 86400L) / 3600L;
        long l4 = (l %= 3600L) / 60L;
        long l5 = l % 60L;
        StringBuilder stringBuilder = new StringBuilder();
        if (l2 > 0L) {
            stringBuilder.append(l2).append("d ");
        }
        if (l3 > 0L) {
            stringBuilder.append(l3).append("h ");
        }
        if (l4 > 0L) {
            stringBuilder.append(l4).append("m ");
        }
        if (l5 > 0L || stringBuilder.isEmpty()) {
            stringBuilder.append(l5).append("s");
        }
        return stringBuilder.toString().trim();
    }

    public void reloadTasks() {
        this.cancelTasks();
        this.startTasks();
    }

    private void cancelTasks() {
        if (this.timerTask != null) {
            this.timerTask.cancel();
        }
        if (this.afkTask != null) {
            this.afkTask.cancel();
        }
        if (this.buttonTask != null) {
            this.buttonTask.cancel();
        }
        if (this.floorTask != null) {
            this.floorTask.cancel();
        }
        this.timerTask = null;
        this.afkTask = null;
        this.buttonTask = null;
        this.floorTask = null;
    }

    public void shutdown() {
        this.cancelTasks();
        for (UUID uUID : new HashSet<UUID>(this.voiceAttachments.keySet())) {
            Player player = Bukkit.getPlayer((UUID)uUID);
            if (player == null) continue;
            this.removeVoiceRestrictions(player);
        }
    }

    public static enum ButtonType {
        GOLD(Material.GOLD_BLOCK),
        LAPIS(Material.LAPIS_BLOCK),
        DIAMOND(Material.DIAMOND_BLOCK),
        EMERALD(Material.EMERALD_BLOCK),
        NETHERITE(Material.NETHERITE_BLOCK),
        ANCIENT_DEBRIS(Material.ANCIENT_DEBRIS),
        REDSTONE(Material.REDSTONE_BLOCK),
        IRON(Material.IRON_BLOCK);

        private final Material blockMaterial;

        private ButtonType(Material material) {
            this.blockMaterial = material;
        }

        public Material blockMaterial() {
            return this.blockMaterial;
        }
    }

    private static final class FloorState {
        long lastOccupied;
        long lastChanged;

        FloorState(long l) {
            this.lastOccupied = l;
            this.lastChanged = l;
        }
    }
}

