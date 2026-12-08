/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  java.lang.MatchException
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.block.Block
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityShootBowEvent
 *  org.bukkit.event.entity.EntityTargetLivingEntityEvent
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.persistence.PersistentDataType
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.projectiles.ProjectileSource
 *  org.bukkit.util.Vector
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.extra.ChoiceCrateSystem148;
import onzesmp.plugin.extra.CrateManager$CrateType;
import onzesmp.plugin.update.Mining199;
import onzesmp.plugin.update.SafeTools195;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public final class CrateManager
implements Listener,
CommandExecutor,
TabCompleter {
    private static final String P = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0");
    private final JavaPlugin plugin;
    private final File dataFile;
    private final Map<BlockPos, CrateManager$CrateType> crates = new HashMap<BlockPos, CrateManager$CrateType>();
    private final NamespacedKey keyTypeTag;
    private final NamespacedKey endItemTag;
    private final NamespacedKey voucherTag;
    private final Random random = new Random();
    private final Map<UUID, Long> dashCooldown = new HashMap<UUID, Long>();
    private final Map<UUID, Long> bowCooldown = new HashMap<UUID, Long>();
    private final Map<UUID, Long> voidCooldown = new HashMap<UUID, Long>();
    private final Map<UUID, Long> armorTick = new HashMap<UUID, Long>();
    private final Set<UUID> endBowProjectiles = new HashSet<UUID>();
    private final Set<UUID> teleportProjectiles = new HashSet<UUID>();
    private final Set<BlockPos> internalBreaks = new HashSet<BlockPos>();

    public CrateManager(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.dataFile = new File(javaPlugin.getDataFolder(), "crates.properties");
        this.keyTypeTag = new NamespacedKey((Plugin)javaPlugin, "crate_key");
        this.endItemTag = new NamespacedKey((Plugin)javaPlugin, "end_item");
        this.voucherTag = new NamespacedKey((Plugin)javaPlugin, "crate_voucher");
        this.load();
        this.plugin.getConfig().set("crates.end-items.sword.dash-distance", (Object)8.0);
        this.plugin.getConfig().set("crates.end-items.pickaxe.double-ore-chance", (Object)0.1);
        this.plugin.saveConfig();
    }

    public void reload() {
        this.load();
        this.plugin.getConfig().set("crates.end-items.sword.dash-distance", (Object)8.0);
        this.plugin.getConfig().set("crates.end-items.pickaxe.double-ore-chance", (Object)0.1);
        this.plugin.saveConfig();
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2;
        String string3 = string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        if (string2.equals("keyall")) {
            return this.handleKeyAllCommand(commandSender, stringArray);
        }
        if (stringArray.length == 0) {
            if (commandSender instanceof Player) {
                Player player = (Player)commandSender;
                this.showPlayerOverview(player);
            } else {
                this.showHelp(commandSender);
            }
            return true;
        }
        String string4 = stringArray[0].toLowerCase(Locale.ROOT);
        if (string4.equals("preview") || string4.equals("rewards")) {
            if (stringArray.length < 2) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/" + string + " preview <common|rare|epic|end>\u00a7f.");
                return true;
            }
            CrateManager$CrateType crateManager$CrateType = CrateManager$CrateType.parse(stringArray[1]);
            if (crateManager$CrateType == null) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cOnbekende crate.");
                return true;
            }
            this.showPreview(commandSender, crateManager$CrateType);
            return true;
        }
        if (string4.equals("keys")) {
            if (!(commandSender instanceof Player)) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fAlleen spelers hebben keys.");
                return true;
            }
            Player player = (Player)commandSender;
            this.showKeys(player);
            return true;
        }
        if (!commandSender.hasPermission("onzesmp.crates.admin") && !commandSender.hasPermission("onzesmp.admin")) {
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe hebt geen toegang tot crate-beheer.");
            return true;
        }
        switch (string4) {
            case "set": {
                if (!(commandSender instanceof Player)) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fAlleen in-game.");
                    return true;
                }
                Player player = (Player)commandSender;
                if (stringArray.length < 2) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate set <common|rare|epic|end>\u00a7f.");
                    return true;
                }
                CrateManager$CrateType crateManager$CrateType = CrateManager$CrateType.parse(stringArray[1]);
                if (crateManager$CrateType == null) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cOnbekende crate.");
                    return true;
                }
                Block block = player.getTargetBlockExact(7);
                if (block == null || this.isAir(block.getType())) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fKijk naar het block dat de crate moet worden.");
                    return true;
                }
                this.crates.put(BlockPos.of(block), crateManager$CrateType);
                this.save();
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7f" + crateManager$CrateType.coloredName() + " \u00a7fis gekoppeld aan \u00a7d" + block.getX() + ", " + block.getY() + ", " + block.getZ() + "\u00a7f.");
                player.playSound(player.getLocation(), "block.amethyst_block.chime", 0.8f, 1.15f);
                return true;
            }
            case "remove": 
            case "delete": {
                if (!(commandSender instanceof Player)) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fAlleen in-game.");
                    return true;
                }
                Player player = (Player)commandSender;
                Block block = player.getTargetBlockExact(7);
                if (block == null) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fKijk naar een crate-block.");
                    return true;
                }
                CrateManager$CrateType crateManager$CrateType = this.crates.remove(BlockPos.of(block));
                if (crateManager$CrateType == null) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDat block is geen OnzeSMP crate.");
                } else {
                    this.save();
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7f" + crateManager$CrateType.coloredName() + " \u00a7fverwijderd.");
                }
                return true;
            }
            case "info": {
                if (!(commandSender instanceof Player)) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fAlleen in-game.");
                    return true;
                }
                Player player = (Player)commandSender;
                Block block = player.getTargetBlockExact(7);
                if (block == null) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fKijk naar een block.");
                    return true;
                }
                CrateManager$CrateType crateManager$CrateType = this.crates.get(BlockPos.of(block));
                Theme196.send(commandSender, P + (String)(crateManager$CrateType == null ? "Dit is geen geregistreerde crate." : "Dit is een " + crateManager$CrateType.coloredName() + "\u00a7f."));
                return true;
            }
            case "list": 
            case "locations": {
                Theme196.send(commandSender, "\u00a78\u00a7m---------------- \u00a7d\u00a7lOnzeSMP Crates \u00a78\u00a7m----------------");
                if (this.crates.isEmpty()) {
                    Theme196.send(commandSender, "\u00a77Nog geen crate-locaties ingesteld.");
                }
                this.crates.entrySet().stream().sorted(Comparator.comparing(entry -> ((BlockPos)entry.getKey()).toString())).forEach(entry -> Theme196.send(commandSender, "\u00a78\u2022 " + ((CrateManager$CrateType)((Object)((Object)entry.getValue()))).coloredName() + " \u00a77- \u00a7f" + String.valueOf(entry.getKey())));
                return true;
            }
            case "key": 
            case "keysadmin": {
                return this.handleKeyCommand(commandSender, stringArray);
            }
            case "reload": {
                this.reload();
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7fcrates.properties opnieuw geladen. \u00a77(" + this.crates.size() + " locaties)");
                return true;
            }
            case "giveenditem": {
                if (stringArray.length < 3) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate giveenditem <speler> <sword|pickaxe|axe|shovel|hoe|bow|helmet|chestplate|leggings|boots>\u00a7f.");
                    return true;
                }
                Player player = this.plugin.getServer().getPlayer(stringArray[1]);
                if (player == null) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cSpeler niet online.");
                    return true;
                }
                ItemStack itemStack = this.createEndItem(stringArray[2]);
                if (itemStack == null) {
                    Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cOnbekend End-item.");
                    return true;
                }
                this.giveItem(player, itemStack);
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7fEnd-item gegeven aan \u00a7d" + player.getName() + "\u00a7f.");
                return true;
            }
        }
        this.showHelp(commandSender);
        return true;
    }

    private boolean handleKeyAllCommand(CommandSender commandSender, String[] stringArray) {
        int n;
        if (!commandSender.hasPermission("onzesmp.crates.admin") && !commandSender.hasPermission("onzesmp.admin")) {
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe hebt geen toegang tot /keyall.");
            return true;
        }
        int n2 = 0;
        if (stringArray.length > 0 && stringArray[0].equalsIgnoreCase("key")) {
            n2 = 1;
        }
        if (stringArray.length <= n2) {
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/keyall <common|rare|epic|end> [aantal]\u00a7f.");
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a77Ook geldig: \u00a7d/keyall key <type> [aantal]\u00a77.");
            return true;
        }
        CrateManager$CrateType crateManager$CrateType = CrateManager$CrateType.parse(stringArray[n2]);
        int n3 = n = stringArray.length > n2 + 1 ? this.parseAmount(stringArray[n2 + 1]) : 1;
        if (crateManager$CrateType == null || n <= 0) {
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cOnbekende key of ongeldig aantal. \u00a77Gebruik common, rare, epic of end.");
            return true;
        }
        int n4 = 0;
        for (Player player : this.plugin.getServer().getOnlinePlayers()) {
            this.giveKey(player, crateManager$CrateType, n);
            ++n4;
        }
        Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7fKeyAll: \u00a7d" + n + "x \u00a7f" + crateManager$CrateType.coloredName() + " Key \u00a7fgegeven aan \u00a7d" + n4 + " \u00a7fonline speler(s).");
        String string = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7aIedere online speler kreeg \u00a7d" + n + "x \u00a7f" + crateManager$CrateType.coloredName() + " Key\u00a7a!";
        this.plugin.getServer();
        MessageUtil.broadcast(string);
        return true;
    }

    private boolean handleKeyCommand(CommandSender commandSender, String[] stringArray) {
        if (stringArray.length < 2) {
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate key give <speler> <type> [aantal]\u00a7f of \u00a7d/crate key giveall <type> [aantal]\u00a7f.");
            return true;
        }
        String string = stringArray[1].toLowerCase(Locale.ROOT);
        if (string.equals("giveall")) {
            int n;
            if (stringArray.length < 3) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate key giveall <type> [aantal]\u00a7f.");
                return true;
            }
            CrateManager$CrateType crateManager$CrateType = CrateManager$CrateType.parse(stringArray[2]);
            int n2 = n = stringArray.length >= 4 ? this.parseAmount(stringArray[3]) : 1;
            if (crateManager$CrateType == null || n <= 0) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cType/aantal klopt niet.");
                return true;
            }
            for (Player player : this.plugin.getServer().getOnlinePlayers()) {
                this.giveKey(player, crateManager$CrateType, n);
            }
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7fIedere online speler kreeg \u00a7d" + n + "x \u00a7f" + crateManager$CrateType.coloredName() + " Key\u00a7f.");
            return true;
        }
        if (string.equals("give") || string.equals("take")) {
            int n;
            if (stringArray.length < 4) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate key " + string + " <speler> <type> [aantal]\u00a7f.");
                return true;
            }
            Player player = this.plugin.getServer().getPlayer(stringArray[2]);
            CrateManager$CrateType crateManager$CrateType = CrateManager$CrateType.parse(stringArray[3]);
            int n3 = n = stringArray.length >= 5 ? this.parseAmount(stringArray[4]) : 1;
            if (player == null) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cSpeler niet online.");
                return true;
            }
            if (crateManager$CrateType == null || n <= 0) {
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cType/aantal klopt niet.");
                return true;
            }
            if (string.equals("give")) {
                this.giveKey(player, crateManager$CrateType, n);
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7d" + n + "x \u00a7f" + crateManager$CrateType.coloredName() + " Key \u00a7fgegeven aan \u00a7d" + player.getName() + "\u00a7f.");
            } else {
                int n4 = this.removeKeys(player, crateManager$CrateType, n);
                Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7a\u2713 \u00a7f" + n4 + " key(s) verwijderd van \u00a7d" + player.getName() + "\u00a7f.");
            }
            return true;
        }
        Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate key give|giveall|take ...\u00a7f");
        return true;
    }

    private int parseAmount(String string) {
        try {
            return Math.max(1, Math.min(64, Integer.parseInt(string)));
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    private void showHelp(CommandSender commandSender) {
        Theme196.send(commandSender, "\u00a78\u00a7m---------------- \u00a7d\u00a7lOnzeSMP Crates \u00a78\u00a7m----------------");
        Theme196.send(commandSender, "\u00a7d/crates \u00a78- \u00a7fBekijk je keys");
        Theme196.send(commandSender, "\u00a7d/crate preview <type> \u00a78- \u00a7fBekijk beloningen");
        if (commandSender.hasPermission("onzesmp.crates.admin") || commandSender.hasPermission("onzesmp.admin")) {
            Theme196.send(commandSender, "\u00a7d/crate set <type> \u00a78- \u00a7fKoppel het block waar je naar kijkt");
            Theme196.send(commandSender, "\u00a7d/crate remove \u00a78- \u00a7fVerwijder die crate-locatie");
            Theme196.send(commandSender, "\u00a7d/crate key give <speler> <type> [aantal]");
            Theme196.send(commandSender, "\u00a7d/crate key giveall <type> [aantal]");
            Theme196.send(commandSender, "\u00a7d/crate list \u00a78- \u00a7fAlle crate-locaties");
            Theme196.send(commandSender, "\u00a7d/crate reload \u00a78- \u00a7fHerlaad crates.properties");
        }
    }

    private void showPlayerOverview(Player player) {
        Theme196.send(player, "\u00a78\u00a7m---------------- \u00a7d\u00a7lOnzeSMP Crates \u00a78\u00a7m----------------");
        Theme196.send(player, "\u00a77Rechtsklik een crate met de juiste key om hem te openen.");
        for (CrateManager$CrateType crateManager$CrateType : CrateManager$CrateType.values()) {
            Theme196.send(player, "\u00a78\u2022 " + crateManager$CrateType.coloredName() + " \u00a77Key: \u00a7f" + this.countKeys(player, crateManager$CrateType) + " \u00a78\u2502 \u00a77/crate preview " + crateManager$CrateType.id);
        }
    }

    private void showKeys(Player player) {
        this.showPlayerOverview(player);
    }

    private void showPreview(CommandSender commandSender, CrateManager$CrateType crateManager$CrateType) {
        Theme196.send(commandSender, "\u00a78\u00a7m-------------- " + crateManager$CrateType.coloredName() + " \u00a78\u00a7m--------------");
        switch (crateManager$CrateType.ordinal()) {
            case 0: {
                this.line(commandSender, "16 Golden Carrots", 30);
                this.line(commandSender, "48 Iron", 25);
                this.line(commandSender, "Iron Boots", 20);
                this.line(commandSender, "Iron Helmet", 15);
                this.line(commandSender, "Iron Sword", 10);
                break;
            }
            case 1: {
                this.line(commandSender, "32 Golden Carrots", 25);
                this.line(commandSender, "64 Iron", 25);
                this.line(commandSender, "64 Hout", 20);
                this.line(commandSender, "24 Gold", 15);
                this.line(commandSender, "4 Diamonds", 10);
                this.line(commandSender, "Diamond Axe", 5);
                break;
            }
            case 2: {
                this.line(commandSender, "3 Golden Apples", 25);
                this.line(commandSender, "32 Gold", 20);
                this.line(commandSender, "Diamond Leggings", 20);
                this.line(commandSender, "24 Emeralds", 15);
                this.line(commandSender, "12 Diamonds", 10);
                this.line(commandSender, "Diamond Helmet", 7);
                this.line(commandSender, "Diamond Sword", 3);
                break;
            }
            case 3: {
                this.line(commandSender, "Exclusieve normale beloning", 35);
                this.line(commandSender, "End Tool", 25);
                this.line(commandSender, "End Armor", 20);
                this.line(commandSender, "Speciale End-beloning", 15);
                this.line(commandSender, "Elytra", 5);
                Theme196.send(commandSender, "\u00a77End-items hebben unieke abilities. Gebruik \u00a7d/crate preview end \u00a77om deze kansen opnieuw te zien.");
            }
        }
    }

    private void line(CommandSender commandSender, String string, int n) {
        Theme196.send(commandSender, "\u00a7a\u2713 \u00a7f" + string + " \u00a78- \u00a7d" + n + "% kans");
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onInteract(PlayerInteractEvent playerInteractEvent) {
        Object object;
        if (ChoiceCrateSystem148.interceptNormal(playerInteractEvent)) {
            return;
        }
        if (playerInteractEvent.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Player player = playerInteractEvent.getPlayer();
        Block block = playerInteractEvent.getClickedBlock();
        if (block != null && playerInteractEvent.getAction().name().equals("sword") && (object = this.crates.get(BlockPos.of(block))) != null) {
            playerInteractEvent.setCancelled(true);
            if (!this.consumeKey(player, (CrateManager$CrateType)((Object)object))) {
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fJe hebt een " + ((CrateManager$CrateType)((Object)object)).coloredName() + " Key \u00a7fnodig. \u00a77(/crates)");
                player.playSound(player.getLocation(), "entity.villager.no", 0.65f, 1.0f);
                return;
            }
            player.playSound(player.getLocation(), "block.chest.open", 0.9f, 1.1f);
            player.sendTitle(((CrateManager$CrateType)((Object)object)).titleColor + "\u00a7l" + ((CrateManager$CrateType)((Object)object)).displayName, "\u00a77Je crate wordt geopend...", 5, 25, 8);
            final Object crateType = object;
            this.plugin.getServer().getScheduler().runTaskLater((Plugin)this.plugin, () -> this.lambda$onInteract$2(player, (CrateManager$CrateType)((Object)crateType)), 18L);
            return;
        }
        object = player.getInventory().getItemInMainHand();
        String string = this.getEndItemId((ItemStack)object);
        if (string == null) {
            return;
        }
        if (string.equals("sword") && playerInteractEvent.getAction().name().startsWith("RIGHT_CLICK")) {
            long l = System.currentTimeMillis();
            long l2 = this.dashCooldown.getOrDefault(player.getUniqueId(), 0L);
            if (l2 > l) {
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a77End Dash cooldown: \u00a7d" + (l2 - l + 999L) / 1000L + "s\u00a77.");
                return;
            }
            playerInteractEvent.setCancelled(true);
            double d = this.plugin.getConfig().getDouble("crates.end-items.sword.dash-distance", 6.0);
            this.dashCooldown.put(player.getUniqueId(), l + this.plugin.getConfig().getLong("crates.end-items.sword.dash-cooldown-seconds", 8L) * 1000L);
            this.dash(player, Math.max(2.0, Math.min(10.0, d)));
            return;
        }
        if (string.equals("hoe") && block != null && playerInteractEvent.getAction().name().equals("RIGHT_CLICK_BLOCK")) {
            playerInteractEvent.setCancelled(true);
            this.tillFiveByFive(player, block);
        }
    }

    private void openCrate(Player player, CrateManager$CrateType crateManager$CrateType) {
        if (!player.isOnline()) {
            return;
        }
        Reward reward = this.roll(crateManager$CrateType, player);
        if (reward == null) {
            this.giveKey(player, crateManager$CrateType, 1);
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cEr ging iets mis bij de crate. Je key is teruggegeven.");
            return;
        }
        reward.grant();
        player.playSound(player.getLocation(), "entity.player.levelup", 0.85f, 1.25f);
        player.sendTitle("\u00a7a\u00a7lGEWONNEN!", reward.title, 5, 35, 10);
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\ud83c\udf81 Je won \u00a7f" + reward.title + "\u00a7f uit een " + crateManager$CrateType.coloredName() + "\u00a7f!");
        if (crateManager$CrateType == CrateManager$CrateType.END && reward.special) {
            String string = "\u00a7d\u00a7lOnzeSMP \u00a78\u00bb \u00a7f\u2728 \u00a7d" + player.getName() + " \u00a7fheeft \u00a7f" + reward.title + " \u00a7fuit een \u00a75\u00a7lEnd Crate \u00a7fgewonnen!";
            for (Player player2 : this.plugin.getServer().getOnlinePlayers()) {
                Theme196.send(player2, string);
            }
        }
    }

    private Reward roll(CrateManager$CrateType crateManager$CrateType, Player player) {
        double d = this.random.nextDouble() * 100.0;
        return switch (crateManager$CrateType.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (d < 30.0) {
                    yield this.itemReward(player, "\u00a7f16 Golden Carrots", this.item("GOLDEN_CARROT", 16), false);
                }
                if (d < 55.0) {
                    yield this.itemReward(player, "\u00a7f48 Iron", this.item("IRON_INGOT", 48), false);
                }
                if (d < 75.0) {
                    yield this.itemReward(player, "\u00a7fIron Boots", this.item("IRON_BOOTS", 1), false);
                }
                if (d < 90.0) {
                    yield this.itemReward(player, "\u00a7fIron Helmet", this.item("IRON_HELMET", 1), false);
                }
                yield this.itemReward(player, "\u00a7fIron Sword", this.item("IRON_SWORD", 1), false);
            }
            case 1 -> {
                if (d < 25.0) {
                    yield this.itemReward(player, "\u00a7b32 Golden Carrots", this.item("GOLDEN_CARROT", 32), false);
                }
                if (d < 50.0) {
                    yield this.itemReward(player, "\u00a7b64 Iron", this.item("IRON_INGOT", 64), false);
                }
                if (d < 70.0) {
                    yield this.itemReward(player, "\u00a7b64 Hout", this.item("OAK_LOG", 64), false);
                }
                if (d < 85.0) {
                    yield this.itemReward(player, "\u00a7b24 Gold", this.item("GOLD_INGOT", 24), false);
                }
                if (d < 95.0) {
                    yield this.itemReward(player, "\u00a7b4 Diamonds", this.item("DIAMOND", 4), false);
                }
                yield this.itemReward(player, "\u00a7bDiamond Axe", this.item("DIAMOND_AXE", 1), false);
            }
            case 2 -> {
                if (d < 25.0) {
                    yield this.itemReward(player, "\u00a7d3 Golden Apples", this.item("GOLDEN_APPLE", 3), false);
                }
                if (d < 45.0) {
                    yield this.itemReward(player, "\u00a7d32 Gold", this.item("GOLD_INGOT", 32), false);
                }
                if (d < 65.0) {
                    yield this.itemReward(player, "\u00a7dDiamond Leggings", this.item("DIAMOND_LEGGINGS", 1), false);
                }
                if (d < 80.0) {
                    yield this.itemReward(player, "\u00a7d24 Emeralds", this.item("EMERALD", 24), false);
                }
                if (d < 90.0) {
                    yield this.itemReward(player, "\u00a7d12 Diamonds", this.item("DIAMOND", 12), false);
                }
                if (d < 97.0) {
                    yield this.itemReward(player, "\u00a7dDiamond Helmet", this.item("DIAMOND_HELMET", 1), false);
                }
                yield this.itemReward(player, "\u00a7dDiamond Sword", this.item("DIAMOND_SWORD", 1), false);
            }
            case 3 -> this.rollEnd(player, d);
        };
    }

    private Reward rollEnd(Player player, double d) {
        if (d < 35.0) {
            return this.randomEndNormal(player);
        }
        if (d < 60.0) {
            return this.randomEndTool(player);
        }
        if (d < 80.0) {
            return this.randomEndArmor(player);
        }
        if (d < 95.0) {
            return this.randomEndSpecial(player);
        }
        return this.itemReward(player, "\u00a75\u00a7lElytra", this.item("ELYTRA", 1), true);
    }

    private Reward randomEndNormal(Player player) {
        int n = this.random.nextInt(13);
        return switch (n) {
            case 0 -> {
                double var3_3 = 250000.0;
                double var5_5 = 5000000.0;
                double var7_6 = Math.floor(var3_3 + this.random.nextDouble() * (var5_5 - var3_3 + 1.0));
                yield new Reward("\u00a76$" + MONEY.format(var7_6), false, () -> this.depositMoney(player, var7_6));
            }
            case 1 -> {
                long var3_4 = 25 + this.random.nextInt(226);
                yield new Reward("\u00a7b" + var3_4 + " Gems", false, () -> this.addGems(player, var3_4));
            }
            case 2 -> this.itemReward(player, "\u00a7516 Ender Pearls", this.item("ENDER_PEARL", 16), false);
            case 3 -> this.itemReward(player, "\u00a768 Golden Apples", this.item("GOLDEN_APPLE", 8), false);
            case 4 -> this.itemReward(player, "\u00a76\u00a7lEnchanted Golden Apple", this.item("ENCHANTED_GOLDEN_APPLE", 1), true);
            case 5 -> this.itemReward(player, "\u00a75\u00a7lElytra", this.item("ELYTRA", 1), true);
            case 6 -> this.itemReward(player, "\u00a7dShulker Box", this.item("SHULKER_BOX", 1), false);
            case 7 -> this.itemReward(player, "\u00a7eTotem of Undying", this.item("TOTEM_OF_UNDYING", 1), false);
            case 8 -> this.itemReward(player, "\u00a784 Netherite Ingots", this.item("NETHERITE_INGOT", 4), false);
            case 9 -> this.itemReward(player, "\u00a7bBeacon", this.item("BEACON", 1), true);
            case 10 -> this.itemReward(player, "\u00a75Dragon Egg Voucher", this.voucher("dragon_egg", "\u00a75\u00a7lDragon Egg Voucher", "\u00a77Wissel dit in bij staff / de store."), true);
            case 11 -> new Reward("\u00a7d3 Random Crate Keys", false, () -> {
                for (int i = 0; i < 3; ++i) {
                    this.giveKey(player, CrateManager$CrateType.values()[this.random.nextInt(3)], 1);
                }
            });
            default -> this.itemReward(player, "\u00a7b64 XP Bottles", this.item("EXPERIENCE_BOTTLE", 64), false);
        };
    }

    private Reward randomEndTool(Player player) {
        String[] stringArray = new String[]{"sword", "pickaxe", "axe", "shovel", "hoe", "bow"};
        String string = stringArray[this.random.nextInt(stringArray.length)];
        ItemStack itemStack = this.createEndItem(string);
        return this.itemReward(player, this.displayName(itemStack), itemStack, true);
    }

    private Reward randomEndArmor(Player player) {
        String[] stringArray = new String[]{"helmet", "chestplate", "leggings", "boots"};
        String string = stringArray[this.random.nextInt(stringArray.length)];
        ItemStack itemStack = this.createEndItem(string);
        return this.itemReward(player, this.displayName(itemStack), itemStack, true);
    }

    private Reward randomEndSpecial(Player player) {
        int n = this.random.nextInt(10);
        return switch (n) {
            case 0 -> new Reward("\u00a75\u00a7lComplete End Armor Set", true, () -> {
                this.giveItem(player, this.createEndItem("helmet"));
                this.giveItem(player, this.createEndItem("chestplate"));
                this.giveItem(player, this.createEndItem("leggings"));
                this.giveItem(player, this.createEndItem("boots"));
            });
            case 1 -> this.itemReward(player, "\u00a7b\u00a7lFly Voucher", this.voucher("fly", "\u00a7b\u00a7lFly Voucher", "\u00a77Exclusieve OnzeSMP voucher."), true);
            case 2 -> this.itemReward(player, "\u00a7a\u00a7lExtra Home Voucher", this.voucher("extra_home", "\u00a7a\u00a7lExtra Home Voucher", "\u00a77Exclusieve OnzeSMP voucher."), true);
            case 3 -> this.itemReward(player, "\u00a76\u00a7lRank Voucher", this.voucher("rank", "\u00a76\u00a7lRank Voucher", "\u00a77Exclusieve OnzeSMP voucher."), true);
            case 4 -> this.itemReward(player, "\u00a7d\u00a7lExclusieve Pet", this.voucher("pet", "\u00a7d\u00a7lExclusieve End Pet", "\u00a77Cosmetische voucher."), true);
            case 5 -> this.itemReward(player, "\u00a75\u00a7lEnd Wings", this.voucher("wings", "\u00a75\u00a7lEnd Wings", "\u00a77Cosmetische voucher."), true);
            case 6 -> this.itemReward(player, "\u00a75\u00a7lEnd Trail", this.voucher("trail", "\u00a75\u00a7lEnd Trail", "\u00a77Cosmetische voucher."), true);
            case 7 -> this.itemReward(player, "\u00a7d\u00a7lEnd Particle Effect", this.voucher("particle", "\u00a7d\u00a7lEnd Particle Effect", "\u00a77Cosmetische voucher."), true);
            case 8 -> this.itemReward(player, "\u00a75\u00a7lExclusieve End Titel", this.voucher("title", "\u00a75\u00a7lExclusieve End Titel", "\u00a77Exclusieve titel-voucher."), true);
            default -> this.itemReward(player, "\u00a75\u00a7lExclusieve End Prefix", this.voucher("prefix", "\u00a75\u00a7lExclusieve End Prefix", "\u00a77Exclusieve prefix-voucher."), true);
        };
    }

    private Reward itemReward(Player player, String string, ItemStack itemStack, boolean bl) {
        return new Reward(string, bl, () -> this.giveItem(player, itemStack));
    }

    public void giveKey(Player player, CrateManager$CrateType crateManager$CrateType, int n) {
        int n2;
        for (int i = n; i > 0; i -= n2) {
            n2 = Math.min(64, i);
            this.giveItem(player, this.createKey(crateManager$CrateType, n2));
        }
    }

    private ItemStack createKey(CrateManager$CrateType crateManager$CrateType, int n) {
        ItemStack itemStack = this.item("TRIPWIRE_HOOK", n);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(crateManager$CrateType.titleColor + "\u00a7l" + crateManager$CrateType.displayName + " Key");
            itemMeta.setLore(Arrays.asList("\u00a77OnzeSMP Crate Key", "", "\u00a7fGebruik bij: " + crateManager$CrateType.coloredName(), "\u00a78Niet te craften"));
            itemMeta.getPersistentDataContainer().set(this.keyTypeTag, PersistentDataType.STRING, (String)crateManager$CrateType.id);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    private boolean consumeKey(Player player, CrateManager$CrateType crateManager$CrateType) {
        PlayerInventory playerInventory = player.getInventory();
        ItemStack[] itemStackArray = playerInventory.getContents();
        for (int i = 0; i < itemStackArray.length; ++i) {
            ItemStack itemStack = itemStackArray[i];
            if (!this.isKey(itemStack, crateManager$CrateType)) continue;
            if (itemStack.getAmount() <= 1) {
                playerInventory.setItem(i, null);
            } else {
                itemStack.setAmount(itemStack.getAmount() - 1);
            }
            return true;
        }
        return false;
    }

    private int removeKeys(Player player, CrateManager$CrateType crateManager$CrateType, int n) {
        int n2 = n;
        int n3 = 0;
        PlayerInventory playerInventory = player.getInventory();
        ItemStack[] itemStackArray = playerInventory.getContents();
        for (int i = 0; i < itemStackArray.length && n2 > 0; ++i) {
            ItemStack itemStack = itemStackArray[i];
            if (!this.isKey(itemStack, crateManager$CrateType)) continue;
            int n4 = Math.min(n2, itemStack.getAmount());
            n3 += n4;
            n2 -= n4;
            if (itemStack.getAmount() == n4) {
                playerInventory.setItem(i, null);
                continue;
            }
            itemStack.setAmount(itemStack.getAmount() - n4);
        }
        return n3;
    }

    private int countKeys(Player player, CrateManager$CrateType crateManager$CrateType) {
        int n = 0;
        for (ItemStack itemStack : player.getInventory().getContents()) {
            if (!this.isKey(itemStack, crateManager$CrateType)) continue;
            n += itemStack.getAmount();
        }
        return n;
    }

    private boolean isKey(ItemStack itemStack, CrateManager$CrateType crateManager$CrateType) {
        if (itemStack == null || this.isAir(itemStack.getType())) {
            return false;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return false;
        }
        String string = (String)itemMeta.getPersistentDataContainer().get(this.keyTypeTag, PersistentDataType.STRING);
        return crateManager$CrateType.id.equalsIgnoreCase(string == null ? "" : string);
    }

    private ItemStack createEndItem(String string) {
        String string2;
        Material material;
        if (string == null) {
            return null;
        }
        String string3 = string.toLowerCase(Locale.ROOT).replace("end_", "").replace("-", "_");
        ArrayList<String> arrayList = new ArrayList<String>();
        switch (string3) {
            case "sword": {
                material = this.mat("NETHERITE_SWORD");
                string2 = "\u00a75\u00a7lEnd Sword";
                arrayList.add("\u00a77Rechtsklik: \u00a7dEnd Dash");
                arrayList.add("\u00a77Extra schade tegen End-mobs");
                arrayList.add("\u00a77Kans op een Ender Pearl bij een kill");
                break;
            }
            case "pickaxe": {
                material = this.mat("NETHERITE_PICKAXE");
                string2 = "\u00a75\u00a7lEnd Pickaxe";
                arrayList.add("\u00a77Normaal minen: \u00a7b3x3 \u00a77(zonder shift)");
                arrayList.add("\u00a77Kans op dubbele ores");
                break;
            }
            case "axe": {
                material = this.mat("NETHERITE_AXE");
                string2 = "\u00a75\u00a7lEnd Axe";
                arrayList.add("\u00a77Hakt een hele boom om");
                arrayList.add("\u00a77Extra schade tegen mobs");
                break;
            }
            case "shovel": {
                material = this.mat("NETHERITE_SHOVEL");
                string2 = "\u00a75\u00a7lEnd Shovel";
                arrayList.add("\u00a77Normaal graven: \u00a7b3x3 \u00a77(zonder shift)");
                arrayList.add("\u00a77Perfect voor zand en grind");
                break;
            }
            case "hoe": {
                material = this.mat("NETHERITE_HOE");
                string2 = "\u00a75\u00a7lEnd Hoe";
                arrayList.add("\u00a77Rechtsklik: \u00a7d5x5 farmland");
                arrayList.add("\u00a77Kans op dubbele crops");
                break;
            }
            case "bow": {
                material = this.mat("BOW");
                string2 = "\u00a75\u00a7lEnd Bow";
                arrayList.add("\u00a77Teleportpijlen met cooldown");
                arrayList.add("\u00a77Extra pijlschade");
                break;
            }
            case "helmet": {
                material = this.mat("NETHERITE_HELMET");
                string2 = "\u00a75\u00a7lEnd Helmet";
                arrayList.add("\u00a77Night Vision");
                arrayList.add("\u00a77Endermen worden niet boos op je");
                break;
            }
            case "chestplate": 
            case "chest": {
                string3 = "chestplate";
                material = this.mat("NETHERITE_CHESTPLATE");
                string2 = "\u00a75\u00a7lEnd Chestplate";
                arrayList.add("\u00a77Resistance I");
                arrayList.add("\u00a77Redt je uit de Void met cooldown");
                break;
            }
            case "leggings": 
            case "legs": {
                string3 = "leggings";
                material = this.mat("NETHERITE_LEGGINGS");
                string2 = "\u00a75\u00a7lEnd Leggings";
                arrayList.add("\u00a77Speed I");
                arrayList.add("\u00a77Vermindert valschade");
                break;
            }
            case "boots": {
                material = this.mat("NETHERITE_BOOTS");
                string2 = "\u00a75\u00a7lEnd Boots";
                arrayList.add("\u00a77Jump Boost I");
                arrayList.add("\u00a77Slow Falling bij hoge vallen");
                break;
            }
            default: {
                return null;
            }
        }
        ItemStack string4 = new ItemStack(material, 1);
        ItemMeta itemMeta = string4.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(string2);
            arrayList.add(0, "\u00a78OnzeSMP End Item");
            arrayList.add("");
            arrayList.add("\u00a75Volledige set: \u00a7d+10% damage \u00a78\u2022 \u00a7d+15% speed \u00a78\u2022 \u00a7d5% dodge");
            itemMeta.setLore(arrayList);
            itemMeta.setUnbreakable(true);
            itemMeta.getPersistentDataContainer().set(this.endItemTag, PersistentDataType.STRING, (String)string3);
            string4.setItemMeta(itemMeta);
        }
        if (string3.equals("sword")) {
            this.enchant(string4, Enchantment.SHARPNESS, 7);
            this.enchant(string4, Enchantment.UNBREAKING, 5);
        }
        if (string3.equals("pickaxe")) {
            this.enchant(string4, Enchantment.EFFICIENCY, 7);
            this.enchant(string4, Enchantment.FORTUNE, 4);
        }
        if (string3.equals("axe")) {
            this.enchant(string4, Enchantment.EFFICIENCY, 6);
            this.enchant(string4, Enchantment.SHARPNESS, 6);
        }
        if (string3.equals("shovel") || string3.equals("hoe")) {
            this.enchant(string4, Enchantment.EFFICIENCY, 6);
        }
        if (string3.equals("bow")) {
            this.enchant(string4, Enchantment.POWER, 6);
            this.enchant(string4, Enchantment.UNBREAKING, 5);
        }
        if (string3.equals("helmet") || string3.equals("chestplate") || string3.equals("leggings") || string3.equals("boots")) {
            this.enchant(string4, Enchantment.PROTECTION, 5);
        }
        if (string3.equals("boots")) {
            this.enchant(string4, Enchantment.FEATHER_FALLING, 5);
        }
        return string4;
    }

    private ItemStack voucher(String string, String string2, String string3) {
        ItemStack fromCatalog = onzesmp.feature.vouchers.VoucherSystem.create(string);
        if (fromCatalog != null) {
            return fromCatalog;
        }
        ItemStack itemStack = this.item("PAPER", 1);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(string2);
            itemMeta.setLore(Arrays.asList("\u00a78OnzeSMP End Crate", "", string3, "\u00a77Voucher-ID: \u00a7f" + string));
            itemMeta.getPersistentDataContainer().set(this.voucherTag, PersistentDataType.STRING, (String)string);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    private String getEndItemId(ItemStack itemStack) {
        if (itemStack == null || this.isAir(itemStack.getType())) {
            return null;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        return itemMeta == null ? null : (String)itemMeta.getPersistentDataContainer().get(this.endItemTag, PersistentDataType.STRING);
    }

    private boolean wearing(Player player, String string) {
        PlayerInventory playerInventory = player.getInventory();
        ItemStack itemStack = switch (string) {
            case "helmet" -> playerInventory.getHelmet();
            case "chestplate" -> playerInventory.getChestplate();
            case "leggings" -> playerInventory.getLeggings();
            case "boots" -> playerInventory.getBoots();
            default -> null;
        };
        return string.equals(this.getEndItemId(itemStack));
    }

    private boolean fullSet(Player player) {
        return this.wearing(player, "helmet") && this.wearing(player, "chestplate") && this.wearing(player, "leggings") && this.wearing(player, "boots");
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onDamage(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        Player player;
        Object object = entityDamageByEntityEvent.getEntity();
        if (object instanceof Player && this.fullSet(player = (Player)object) && this.random.nextDouble() < 0.05) {
            entityDamageByEntityEvent.setCancelled(true);
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7d\u2726 End Armor dodge! \u00a77De aanval miste.");
            player.playSound(player.getLocation(), "entity.enderman.teleport", 0.55f, 1.5f);
            return;
        }
        object = entityDamageByEntityEvent.getDamager();
        if (object instanceof Player) {
            double d;
            LivingEntity livingEntity;
            Entity entity;
            double d2;
            player = (Player)object;
            object = this.getEndItemId(player.getInventory().getItemInMainHand());
            double d3 = d2 = this.fullSet(player) ? 1.1 : 1.0;
            if ("sword".equals(object) && this.isEndMob(entityDamageByEntityEvent.getEntity())) {
                d2 *= 1.25;
            }
            if ("axe".equals(object) && entityDamageByEntityEvent.getEntity() instanceof LivingEntity) {
                d2 *= 1.15;
            }
            if (d2 != 1.0) {
                entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * d2);
            }
            if ("sword".equals(object) && (entity = entityDamageByEntityEvent.getEntity()) instanceof LivingEntity && this.isEndMob((Entity)(livingEntity = (LivingEntity)entity)) && (d = livingEntity.getHealth() - entityDamageByEntityEvent.getFinalDamage()) <= 0.0 && this.random.nextDouble() < this.plugin.getConfig().getDouble("crates.end-items.sword.pearl-drop-chance", 0.15)) {
                this.giveItem(player, this.item("ENDER_PEARL", 1));
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a75\u2726 \u00a7fJe End Sword vond een \u00a7dEnder Pearl\u00a7f.");
            }
        }
        if ((object = entityDamageByEntityEvent.getDamager()) instanceof Projectile && this.endBowProjectiles.contains(((Projectile)(object)).getUniqueId())) {
            entityDamageByEntityEvent.setDamage(entityDamageByEntityEvent.getDamage() * 1.2);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onGenericDamage(EntityDamageEvent entityDamageEvent) {
        Entity entity = entityDamageEvent.getEntity();
        if (!(entity instanceof Player)) {
            return;
        }
        Player player = (Player)entity;
        if (entityDamageEvent.getCause().name().equals("VOID") && this.wearing(player, "chestplate")) {
            long l = System.currentTimeMillis();
            long l2 = this.voidCooldown.getOrDefault(player.getUniqueId(), 0L);
            if (l2 <= l) {
                entityDamageEvent.setCancelled(true);
                this.voidCooldown.put(player.getUniqueId(), l + this.plugin.getConfig().getLong("crates.end-items.chestplate.void-save-cooldown-seconds", 300L) * 1000L);
                player.teleport(player.getWorld().getSpawnLocation());
                player.setFallDistance(0.0f);
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a75\u2726 \u00a7fJe End Chestplate heeft je uit de Void gered!");
                player.playSound(player.getLocation(), "entity.enderman.teleport", 1.0f, 0.8f);
                return;
            }
        }
        if (entityDamageEvent.getCause().name().equals("FALL") && this.wearing(player, "leggings")) {
            entityDamageEvent.setDamage(entityDamageEvent.getDamage() * 0.5);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onTarget(EntityTargetLivingEntityEvent entityTargetLivingEntityEvent) {
        Player player;
        LivingEntity livingEntity;
        if (entityTargetLivingEntityEvent.getEntity().getType().name().equals("ENDERMAN") && (livingEntity = entityTargetLivingEntityEvent.getTarget()) instanceof Player && this.wearing(player = (Player)livingEntity, "helmet")) {
            entityTargetLivingEntityEvent.setCancelled(true);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onShoot(EntityShootBowEvent entityShootBowEvent) {
        LivingEntity livingEntity = entityShootBowEvent.getEntity();
        if (!(livingEntity instanceof Player)) {
            return;
        }
        Player player = (Player)livingEntity;
        ItemStack bowItem = entityShootBowEvent.getBow();
        if (!"bow".equals(this.getEndItemId((ItemStack)bowItem))) {
            return;
        }
        Entity entity = entityShootBowEvent.getProjectile();
        if (!(entity instanceof Projectile)) {
            return;
        }
        Projectile projectile = (Projectile)entity;
        this.endBowProjectiles.add(projectile.getUniqueId());
        long l = System.currentTimeMillis();
        long l2 = this.bowCooldown.getOrDefault(player.getUniqueId(), 0L);
        if (l2 <= l) {
            this.teleportProjectiles.add(projectile.getUniqueId());
            this.bowCooldown.put(player.getUniqueId(), l + this.plugin.getConfig().getLong("crates.end-items.bow.teleport-cooldown-seconds", 10L) * 1000L);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onProjectileHit(ProjectileHitEvent projectileHitEvent) {
        Player player;
        Projectile projectile = projectileHitEvent.getEntity();
        UUID uUID = projectile.getUniqueId();
        boolean bl = this.teleportProjectiles.remove(uUID);
        this.endBowProjectiles.remove(uUID);
        if (!bl) {
            return;
        }
        ProjectileSource projectileSource = projectile.getShooter();
        if (!(projectileSource instanceof Player) || !(player = (Player)projectileSource).isOnline()) {
            return;
        }
        Location location = null;
        if (projectileHitEvent.getHitEntity() != null) {
            location = projectileHitEvent.getHitEntity().getLocation().clone().add(0.0, 0.25, 0.0);
        } else if (projectileHitEvent.getHitBlock() != null) {
            location = projectileHitEvent.getHitBlock().getLocation().clone().add(0.5, 1.1, 0.5);
        }
        if (location != null && this.safeForPlayer(location)) {
            player.teleport(location);
            player.playSound(location, "entity.enderman.teleport", 0.8f, 1.2f);
        }
    }

    /*
     * Enabled aggressive block sorting
     */
    public void onBreakOriginal199(BlockBreakEvent blockBreakEvent) {
        Player player = blockBreakEvent.getPlayer();
        Block block = blockBreakEvent.getBlock();
        BlockPos blockPos = BlockPos.of(block);
        if (this.crates.containsKey(blockPos)) {
            blockBreakEvent.setCancelled(true);
            if (!player.hasPermission("onzesmp.crates.admin") && !player.hasPermission("onzesmp.admin")) {
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe kunt een OnzeSMP crate niet breken.");
                return;
            }
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/crate remove \u00a7fvoordat je dit crate-block breekt.");
            return;
        }
        if (this.internalBreaks.remove(blockPos)) {
            return;
        }
        String string = this.getEndItemId(player.getInventory().getItemInMainHand());
        if (string == null) {
            return;
        }
        String string2 = block.getType().name();
        if (string.equals("pickaxe")) {
            if (this.isOre(string2) && this.random.nextDouble() < this.plugin.getConfig().getDouble("crates.end-items.pickaxe.double-ore-chance", 0.2)) {
                for (ItemStack itemStack : block.getDrops(player.getInventory().getItemInMainHand())) {
                    this.giveItem(player, itemStack.clone());
                }
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a75\u2726 \u00a7fDouble ore!");
            }
            this.breakPlane(player, block, true);
            return;
        }
        if (string.equals("shovel")) {
            this.breakPlane(player, block, false);
            return;
        }
        if (string.equals("axe") && this.isLog(string2)) {
            this.fellTree(player, block);
            return;
        }
        if (!string.equals("hoe")) return;
        if (!this.isCrop(string2)) return;
        if (!(this.random.nextDouble() < this.plugin.getConfig().getDouble("crates.end-items.hoe.double-crop-chance", 0.25))) return;
        Iterator iterator = block.getDrops(player.getInventory().getItemInMainHand()).iterator();
        while (true) {
            if (!iterator.hasNext()) {
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a75\u2726 \u00a7fDouble crops!");
                return;
            }
            ItemStack itemStack = (ItemStack)iterator.next();
            this.giveItem(player, itemStack.clone());
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onMove(PlayerMoveEvent playerMoveEvent) {
        Player player = playerMoveEvent.getPlayer();
        long l = System.currentTimeMillis();
        if (this.armorTick.getOrDefault(player.getUniqueId(), 0L) > l) {
            return;
        }
        this.armorTick.put(player.getUniqueId(), l + 1000L);
        if (this.wearing(player, "helmet")) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, 80, 0, true, false, false));
        }
        if (this.wearing(player, "chestplate")) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 60, 0, true, false, false));
        }
        if (this.wearing(player, "leggings")) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 60, 0, true, false, false));
        }
        if (this.wearing(player, "boots")) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 60, 0, true, false, false));
            if (player.getFallDistance() > 5.0f && player.getVelocity().getY() < -0.15) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 50, 0, true, false, false));
            }
        }
        if (this.fullSet(player)) {
            if (Math.abs(player.getWalkSpeed() - 0.23f) > 0.005f) {
                player.setWalkSpeed(0.23f);
            }
        } else if (Math.abs(player.getWalkSpeed() - 0.23f) < 0.005f) {
            player.setWalkSpeed(0.2f);
        }
    }

    private void dash(Player player, double d) {
        Location location;
        Location location2 = player.getLocation().clone();
        Vector vector = location2.getDirection().normalize();
        Location location3 = location2.clone();
        for (double d2 = 0.75; d2 <= d && this.safeForPlayer(location = location2.clone().add(vector.clone().multiply(d2))); d2 += 0.5) {
            location3 = location;
        }
        if (location3.distanceSquared(location2) < 0.5) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cGeen veilige plek voor End Dash.");
            return;
        }
        player.teleport(location3);
        player.setFallDistance(0.0f);
        player.playSound(location3, "entity.enderman.teleport", 0.9f, 1.15f);
    }

    private boolean safeForPlayer(Location location) {
        if (location.getWorld() == null) {
            return false;
        }
        Block block = location.getWorld().getBlockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ());
        Block block2 = location.getWorld().getBlockAt(location.getBlockX(), location.getBlockY() + 1, location.getBlockZ());
        return block.isPassable() && block2.isPassable();
    }

    private void breakPlane(Player player, Block block, boolean bl) {
        Mining199.plane(this, player, block, bl);
    }

    private void fellTree(Player player, Block block) {
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        ArrayDeque<Block> arrayDeque = new ArrayDeque<Block>();
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>();
        arrayDeque.add(block);
        int n = 0;
        while (!arrayDeque.isEmpty() && n < 128) {
            Block block2 = (Block)arrayDeque.removeFirst();
            BlockPos blockPos = BlockPos.of(block2);
            if (!hashSet.add(blockPos) || !this.isLog(block2.getType().name())) continue;
            if (!blockPos.equals(BlockPos.of(block))) {
                this.internalBreaks.add(blockPos);
                block2.breakNaturally(itemStack);
                ++n;
            }
            for (int i = -1; i <= 1; ++i) {
                for (int j = -1; j <= 1; ++j) {
                    for (int k = 0; k <= 2; ++k) {
                        Block block3;
                        if (i == 0 && j == 0 && k == 0 || hashSet.contains(BlockPos.of(block3 = block2.getRelative(i, k, j))) || !this.isLog(block3.getType().name())) continue;
                        arrayDeque.addLast(block3);
                    }
                }
            }
        }
    }

    private void tillFiveByFive(Player player, Block block) {
        SafeTools195.till(player, block);
    }

    private boolean isEndMob(Entity entity) {
        String string = entity.getType().name();
        if (string.equals("ENDER_DRAGON") || string.equals("ENDERMAN") || string.equals("ENDERMITE") || string.equals("SHULKER")) {
            return true;
        }
        return entity.getWorld() != null && entity.getWorld().getEnvironment().name().equals("THE_END") && entity instanceof LivingEntity && !(entity instanceof Player);
    }

    private boolean isOre(String string) {
        return string.endsWith("_ORE") || string.equals("ANCIENT_DEBRIS");
    }

    private boolean isLog(String string) {
        return string.endsWith("_LOG") || string.endsWith("_WOOD") || string.startsWith("STRIPPED_") && (string.endsWith("_LOG") || string.endsWith("_WOOD"));
    }

    private boolean isCrop(String string) {
        return string.equals("WHEAT") || string.equals("CARROTS") || string.equals("POTATOES") || string.equals("BEETROOTS") || string.equals("NETHER_WART") || string.equals("COCOA");
    }

    private boolean isPickaxeBlock(String string) {
        return this.isOre(string) || string.contains("STONE") || string.contains("DEEPSLATE") || string.contains("TUFF") || string.contains("ORE") || string.contains("BRICK") || string.contains("CONCRETE") || string.contains("TERRACOTTA") || string.contains("NETHERRACK") || string.contains("BASALT") || string.contains("BLACKSTONE") || string.contains("PRISMARINE") || string.contains("OBSIDIAN");
    }

    private boolean isShovelBlock(String string) {
        return string.contains("DIRT") || string.contains("SAND") || string.contains("GRAVEL") || string.contains("CLAY") || string.contains("SNOW") || string.equals("GRASS_BLOCK") || string.equals("SOUL_SAND") || string.equals("SOUL_SOIL") || string.equals("MUD") || string.equals("MYCELIUM") || string.equals("PODZOL");
    }

    private synchronized void load() {
        this.crates.clear();
        if (!this.dataFile.exists()) {
            return;
        }
        Properties properties = new Properties();
        try (InputStreamReader inputStreamReader = new InputStreamReader((InputStream)new FileInputStream(this.dataFile), StandardCharsets.UTF_8);){
            properties.load(inputStreamReader);
            for (String string : properties.stringPropertyNames()) {
                BlockPos blockPos = BlockPos.parse(string);
                CrateManager$CrateType crateManager$CrateType = CrateManager$CrateType.parse(properties.getProperty(string));
                if (blockPos == null || crateManager$CrateType == null) continue;
                this.crates.put(blockPos, crateManager$CrateType);
            }
        }
        catch (Exception exception) {
            this.plugin.getLogger().warning("Crates konden niet volledig laden: " + exception.getMessage());
        }
    }

    private synchronized void save() {
        try {
            if (!this.plugin.getDataFolder().exists()) {
                this.plugin.getDataFolder().mkdirs();
            }
            Properties properties = new Properties();
            for (Map.Entry<BlockPos, CrateManager$CrateType> entry : this.crates.entrySet()) {
                properties.setProperty(entry.getKey().serialize(), entry.getValue().id);
            }
            try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter((OutputStream)new FileOutputStream(this.dataFile), StandardCharsets.UTF_8);){
                properties.store(outputStreamWriter, "OnzeSMP physical crates");
            }
        }
        catch (Exception exception) {
            this.plugin.getLogger().warning("Crates konden niet opslaan: " + exception.getMessage());
        }
    }

    private ItemStack item(String string, int n) {
        Material material = this.mat(string);
        return new ItemStack(material == null ? this.mat("STONE") : material, n);
    }

    private Material mat(String string) {
        Material material = Material.matchMaterial((String)string);
        if (material == null) {
            material = Material.matchMaterial((String)"STONE");
        }
        return material;
    }

    private boolean isAir(Material material) {
        return material == null || material.isAir();
    }

    private void enchant(ItemStack itemStack, Enchantment enchantment, int n) {
        if (itemStack != null && enchantment != null) {
            itemStack.addUnsafeEnchantment(enchantment, n);
        }
    }

    private String displayName(ItemStack itemStack) {
        if (itemStack == null) {
            return "\u00a75End Item";
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        return itemMeta != null && itemMeta.hasDisplayName() ? itemMeta.getDisplayName() : "\u00a75End Item";
    }

    private void giveItem(Player player, ItemStack itemStack) {
        if (itemStack == null) {
            return;
        }
        HashMap hashMap = player.getInventory().addItem(new ItemStack[]{itemStack});
        for (ItemStack itemStack2 : (Collection<ItemStack>)hashMap.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), itemStack2);
        }
    }

    private void depositMoney(Player player, double d) {
        Object object = this.economyManager();
        if (object == null) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cEconomyManager niet beschikbaar. Meld dit bij staff.");
            return;
        }
        try {
            Method method = object.getClass().getMethod("deposit", OfflinePlayer.class, Double.TYPE);
            method.invoke(object, player, d);
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Crate money reward mislukt: " + throwable.getMessage());
        }
    }

    private void addGems(Player player, long l) {
        Object object = this.economyManager();
        if (object == null) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cEconomyManager niet beschikbaar. Meld dit bij staff.");
            return;
        }
        try {
            Method method = object.getClass().getMethod("addGems", OfflinePlayer.class, Long.TYPE);
            method.invoke(object, player, l);
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Crate gems reward mislukt: " + throwable.getMessage());
        }
    }

    private Object economyManager() {
        try {
            Field field = this.plugin.getClass().getDeclaredField("economyManager");
            field.setAccessible(true);
            return field.get(this.plugin);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (string != null && string.equalsIgnoreCase("keyall")) {
            if (!commandSender.hasPermission("onzesmp.crates.admin") && !commandSender.hasPermission("onzesmp.admin")) {
                return Collections.emptyList();
            }
            if (stringArray.length == 1) {
                return this.prefix(Arrays.asList("common", "rare", "epic", "end", "key"), stringArray[0]);
            }
            if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("key")) {
                return this.prefix(Arrays.asList("common", "rare", "epic", "end"), stringArray[1]);
            }
            if (stringArray.length == 2 && !stringArray[0].equalsIgnoreCase("key") || stringArray.length == 3 && stringArray[0].equalsIgnoreCase("key")) {
                return this.prefix(Arrays.asList("1", "2", "3", "5", "10", "16", "32", "64"), stringArray[stringArray.length - 1]);
            }
            return Collections.emptyList();
        }
        if (stringArray.length == 1) {
            ArrayList<String> arrayList = new ArrayList<String>(Arrays.asList("preview", "keys"));
            if (commandSender.hasPermission("onzesmp.crates.admin") || commandSender.hasPermission("onzesmp.admin")) {
                arrayList.addAll(Arrays.asList("set", "remove", "info", "list", "key", "reload", "giveenditem"));
            }
            return this.prefix(arrayList, stringArray[0]);
        }
        if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("preview") || stringArray[0].equalsIgnoreCase("set"))) {
            return this.prefix(Arrays.asList("common", "rare", "epic", "end"), stringArray[1]);
        }
        if (stringArray.length == 2 && stringArray[0].equalsIgnoreCase("key")) {
            return this.prefix(Arrays.asList("give", "giveall", "take"), stringArray[1]);
        }
        if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("key") && !stringArray[1].equalsIgnoreCase("giveall")) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Player player : this.plugin.getServer().getOnlinePlayers()) {
                arrayList.add(player.getName());
            }
            return this.prefix(arrayList, stringArray[2]);
        }
        if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("key") && stringArray[1].equalsIgnoreCase("giveall")) {
            return this.prefix(Arrays.asList("common", "rare", "epic", "end"), stringArray[2]);
        }
        if (stringArray.length == 4 && stringArray[0].equalsIgnoreCase("key") && !stringArray[1].equalsIgnoreCase("giveall")) {
            return this.prefix(Arrays.asList("common", "rare", "epic", "end"), stringArray[3]);
        }
        if (stringArray.length == 3 && stringArray[0].equalsIgnoreCase("giveenditem")) {
            return this.prefix(Arrays.asList("sword", "pickaxe", "axe", "shovel", "hoe", "bow", "helmet", "chestplate", "leggings", "boots"), stringArray[2]);
        }
        return Collections.emptyList();
    }

    private List<String> prefix(List<String> list, String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private /* synthetic */ void lambda$onInteract$2(Player player, CrateManager$CrateType crateManager$CrateType) {
        this.openCrate(player, crateManager$CrateType);
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onBreak(BlockBreakEvent blockBreakEvent) {
        Mining199.onBreak(this, blockBreakEvent);
    }

    private record BlockPos(String world, int x, int y, int z) {
        static BlockPos of(Block block) {
            return new BlockPos(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }

        String serialize() {
            return this.world + ";" + this.x + ";" + this.y + ";" + this.z;
        }

        static BlockPos parse(String string) {
            try {
                String[] stringArray = string.split(";");
                if (stringArray.length != 4) {
                    return null;
                }
                return new BlockPos(stringArray[0], Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3]));
            }
            catch (Exception exception) {
                return null;
            }
        }

        @Override
        public String toString() {
            return this.world + " \u00a78@ \u00a7f" + this.x + ", " + this.y + ", " + this.z;
        }
    }

    private record Reward(String title, boolean special, Runnable action) {
        void grant() {
            this.action.run();
        }
    }
}

