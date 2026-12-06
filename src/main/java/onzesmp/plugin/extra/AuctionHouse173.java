/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class AuctionHouse173
implements Listener,
CommandExecutor,
TabCompleter {
    private static final String PREFIX = "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77";
    private static final String TITLE_PREFIX = "\u00a70OnzeSMP Auction House";
    private static final String CONFIRM_TITLE = "\u00a70AH \u2022 Koop bevestigen";
    private static final long EXPIRE_MS = 172800000L;
    private static final int ITEMS_PER_PAGE = 45;
    private static final int DEFAULT_MAX_LISTINGS = 10;
    private static final int STAFF_MAX_LISTINGS = 50;
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.00");
    private static AuctionHouse173 instance;
    private final JavaPlugin plugin;
    private final File dataFile;
    private final Map<Long, Listing> listings = new LinkedHashMap<Long, Listing>();
    private final AtomicLong nextId = new AtomicLong(1L);
    private final Map<UUID, Integer> openPages = new HashMap<UUID, Integer>();
    private final Map<UUID, Map<Integer, Long>> slotMaps = new HashMap<UUID, Map<Integer, Long>>();
    private final Map<UUID, Long> pendingBuys = new HashMap<UUID, Long>();
    private Object economyManager;
    private Method ecoGetMoney;
    private Method ecoWithdraw;
    private Method ecoDeposit;

    private AuctionHouse173(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.dataFile = new File(javaPlugin.getDataFolder(), "auction-house.yml");
    }

    public static void init(Object object) {
        AuctionHouse173 auctionHouse173;
        if (instance != null) {
            return;
        }
        if (!(object instanceof JavaPlugin)) {
            return;
        }
        JavaPlugin javaPlugin = (JavaPlugin)object;
        instance = auctionHouse173 = new AuctionHouse173(javaPlugin);
        try {
            auctionHouse173.hookEconomy(object);
            auctionHouse173.load();
            PluginCommand pluginCommand = javaPlugin.getCommand("ah");
            if (pluginCommand == null) {
                javaPlugin.getLogger().warning("Auction House kon /ah niet registreren: command ontbreekt in plugin.yml.");
                return;
            }
            pluginCommand.setExecutor((CommandExecutor)auctionHouse173);
            pluginCommand.setTabCompleter((TabCompleter)auctionHouse173);
            javaPlugin.getServer().getPluginManager().registerEvents((Listener)auctionHouse173, (Plugin)javaPlugin);
            javaPlugin.getLogger().info("Auction House geladen: /ah, /ah sell <prijs> [aantal]. Alle items/blokken kunnen worden aangeboden.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("Auction House kon niet laden: " + throwable.getClass().getSimpleName() + ": " + AuctionHouse173.safeMessage(throwable));
        }
    }

    private void hookEconomy(Object object) throws Exception {
        Field field = null;
        Class<?> clazz = object.getClass();
        while (clazz != null && field == null) {
            try {
                field = clazz.getDeclaredField("economyManager");
            }
            catch (NoSuchFieldException noSuchFieldException) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new IllegalStateException("EconomyManager niet gevonden");
        }
        field.setAccessible(true);
        this.economyManager = field.get(object);
        if (this.economyManager == null) {
            throw new IllegalStateException("EconomyManager is nog niet geladen");
        }
        Class<?> clazz2 = this.economyManager.getClass();
        this.ecoGetMoney = clazz2.getMethod("getMoney", OfflinePlayer.class);
        this.ecoWithdraw = clazz2.getMethod("withdraw", OfflinePlayer.class, Double.TYPE);
        this.ecoDeposit = clazz2.getMethod("deposit", OfflinePlayer.class, Double.TYPE);
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77Dit command kan alleen door een speler worden gebruikt.");
            return true;
        }
        Player player = (Player)commandSender;
        if (!player.hasPermission("onzesmp.player")) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cJe hebt hier geen permission voor.");
            return true;
        }
        try {
            if (stringArray.length == 0) {
                this.openMain(player, 0);
                return true;
            }
            String string2 = stringArray[0].toLowerCase(Locale.ROOT);
            if (string2.equals("sell") || string2.equals("verkoop")) {
                this.handleSell(player, stringArray);
                return true;
            }
            if (string2.equals("mine") || string2.equals("mijn")) {
                this.openMine(player);
                return true;
            }
            if (string2.equals("page") || string2.equals("pagina")) {
                int n = 0;
                if (stringArray.length >= 2) {
                    try {
                        n = Math.max(0, Integer.parseInt(stringArray[1]) - 1);
                    }
                    catch (NumberFormatException numberFormatException) {
                        // empty catch block
                    }
                }
                this.openMain(player, n);
                return true;
            }
            if (string2.equals("help")) {
                this.sendHelp(player);
                return true;
            }
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cOnbekend. Gebruik \u00a7b/ah help\u00a7c.");
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Auction House command fout: " + throwable.getClass().getSimpleName() + ": " + AuctionHouse173.safeMessage(throwable));
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cEr ging iets mis. Probeer het opnieuw.");
        }
        return true;
    }

    private void sendHelp(Player player) {
        Theme196.send(player, "\u00a78\u00a7m--------------------------------");
        Theme196.send(player, "\u00a7b\u00a7lONZESMP AUCTION HOUSE");
        Theme196.send(player, "\u00a7f/ah \u00a77- Open de Auction House");
        Theme196.send(player, "\u00a7f/ah sell <prijs> [aantal] \u00a77- Verkoop wat je vasthoudt");
        Theme196.send(player, "\u00a7f/ah mine \u00a77- Bekijk/beheer je eigen listings");
        Theme196.send(player, "\u00a77Je kunt \u00a7aalle normale items en blokken\u00a77 aanbieden.");
        Theme196.send(player, "\u00a77Listings verlopen na \u00a7e48 uur\u00a77.");
        Theme196.send(player, "\u00a78\u00a7m--------------------------------");
    }

    private void handleSell(Player player, String[] stringArray) throws Exception {
        double d;
        if (stringArray.length < 2) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77Gebruik: \u00a7b/ah sell <prijs> [aantal]");
            return;
        }
        try {
            d = Double.parseDouble(stringArray[1].replace(',', '.'));
        }
        catch (NumberFormatException numberFormatException) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cDat is geen geldig bedrag.");
            return;
        }
        if (!Double.isFinite(d) || d < 1.0 || d > 1.0E9) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cPrijs moet tussen \u20ac1 en \u20ac1.000.000.000 liggen.");
            return;
        }
        PlayerInventory playerInventory = player.getInventory();
        ItemStack itemStack = playerInventory.getItemInMainHand();
        if (itemStack == null || itemStack.getType() == Material.AIR || itemStack.getAmount() <= 0) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cHoud het item/blok dat je wilt verkopen in je hand.");
            return;
        }
        int n = itemStack.getAmount();
        if (stringArray.length >= 3) {
            try {
                n = Integer.parseInt(stringArray[2]);
            }
            catch (NumberFormatException numberFormatException) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cOngeldig aantal.");
                return;
            }
        }
        if (n < 1 || n > itemStack.getAmount()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cJe hebt niet zoveel van dit item in je hand.");
            return;
        }
        int n2 = player.hasPermission("onzesmp.admin") ? 50 : 10;
        int n3 = 0;
        for (Listing listing : this.listings.values()) {
            if (!listing.seller.equals(player.getUniqueId())) continue;
            ++n3;
        }
        if (n3 >= n2) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cJe hebt je maximum van " + n2 + " listings bereikt. Gebruik \u00a7b/ah mine\u00a7c.");
            return;
        }
        ItemStack itemStack2 = itemStack.clone();
        itemStack2.setAmount(n);
        int n4 = itemStack.getAmount();
        if (n == n4) {
            playerInventory.setItemInMainHand(null);
        } else {
            itemStack.setAmount(n4 - n);
            playerInventory.setItemInMainHand(itemStack);
        }
        long l = this.nextId.getAndIncrement();
        Listing listing = new Listing(l, player.getUniqueId(), player.getName(), d, System.currentTimeMillis(), itemStack2);
        this.listings.put(l, listing);
        try {
            this.save();
        }
        catch (Throwable throwable) {
            this.listings.remove(l);
            this.restoreItem(player, itemStack2);
            throw throwable;
        }
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7aTe koop gezet: \u00a7f" + AuctionHouse173.displayName(itemStack2) + " \u00a77x" + n + " \u00a78\u2022 \u00a7a\u20ac" + AuctionHouse173.money(d));
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a77Listing ID: \u00a7f#" + l + " \u00a78\u2022 \u00a77Verloopt over 48 uur.");
    }

    private void openMain(Player player, int n) {
        int n2;
        List<Listing> list = this.activeListings();
        int n3 = Math.max(1, (list.size() + 45 - 1) / 45);
        int n4 = Math.max(0, Math.min(n, n3 - 1));
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)("\u00a70OnzeSMP Auction House \u00a78\u2022 \u00a7b" + (n4 + 1) + "/" + n3));
        HashMap<Integer, Long> hashMap = new HashMap<Integer, Long>();
        int n5 = n4 * 45;
        for (int i = 0; i < 45 && (n2 = n5 + i) < list.size(); ++i) {
            Listing listing = list.get(n2);
            inventory.setItem(i, this.listingIcon(listing, player));
            hashMap.put(i, listing.id);
        }
        inventory.setItem(45, AuctionHouse173.button(Material.ARROW, "\u00a7b\u00a7lVorige pagina", Arrays.asList("\u00a77Klik voor pagina " + Math.max(1, n4))));
        inventory.setItem(48, AuctionHouse173.button(Material.CLOCK, "\u00a7e\u00a7lAuction info", Arrays.asList("\u00a77Listings: \u00a7f" + list.size(), "\u00a77Verloopt na: \u00a7f48 uur", "\u00a77/ah sell <prijs> [aantal]")));
        inventory.setItem(49, AuctionHouse173.button(Material.CHEST, "\u00a7b\u00a7lMijn listings", Arrays.asList("\u00a77Bekijk of haal je eigen", "\u00a77items terug.")));
        inventory.setItem(50, AuctionHouse173.button(Material.COMPASS, "\u00a7a\u00a7lVernieuwen", Arrays.asList("\u00a77Klik om de markt te refreshen.")));
        inventory.setItem(53, AuctionHouse173.button(Material.ARROW, "\u00a7b\u00a7lVolgende pagina", Arrays.asList("\u00a77Klik voor pagina " + Math.min(n3, n4 + 2))));
        this.openPages.put(player.getUniqueId(), n4);
        this.slotMaps.put(player.getUniqueId(), hashMap);
        player.openInventory(inventory);
    }

    private void openMine(Player player) {
        ArrayList<Listing> arrayList = new ArrayList<Listing>();
        for (Listing object2 : this.listings.values()) {
            if (!object2.seller.equals(player.getUniqueId())) continue;
            arrayList.add(object2);
        }
        arrayList.sort(Comparator.comparingLong((Listing listing) -> listing.created).reversed());
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)"\u00a70OnzeSMP Auction House \u00a78\u2022 \u00a7dMijn listings");
        HashMap<Integer, Long> hashMap = new HashMap<Integer, Long>();
        int n = 0;
        for (Listing listing2 : arrayList) {
            if (n >= 45) break;
            ItemStack itemStack = this.listingIcon(listing2, player);
            ItemMeta itemMeta = itemStack.getItemMeta();
            if (itemMeta != null) {
                List<String> arrayList2 = itemMeta.getLore();
                if (arrayList2 == null) {
                    arrayList2 = new ArrayList<String>();
                }
                arrayList2.add("");
                arrayList2.add(this.isExpired(listing2) ? "\u00a7e\u00a7lVERLOPEN \u00a77\u2022 klik om terug te halen" : "\u00a7cRechtsklik \u00a77om listing te annuleren");
                itemMeta.setLore(arrayList2);
                itemStack.setItemMeta(itemMeta);
            }
            inventory.setItem(n, itemStack);
            hashMap.put(n, listing2.id);
            ++n;
        }
        inventory.setItem(49, AuctionHouse173.button(Material.ARROW, "\u00a7b\u00a7lTerug naar markt", Collections.singletonList("\u00a77Klik om terug te gaan.")));
        this.slotMaps.put(player.getUniqueId(), hashMap);
        player.openInventory(inventory);
    }

    private ItemStack listingIcon(Listing listing, Player player) {
        ItemStack itemStack = listing.item.clone();
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            List<String> arrayList = itemMeta.getLore();
            arrayList = arrayList == null ? new ArrayList<String>() : new ArrayList<String>(arrayList);
            arrayList.add("");
            arrayList.add("\u00a78\u00a7m--------------------");
            arrayList.add("\u00a77Verkoper: \u00a7b" + listing.sellerName);
            arrayList.add("\u00a77Prijs: \u00a7a\u20ac" + AuctionHouse173.money(listing.price));
            arrayList.add("\u00a77Aantal: \u00a7f" + listing.item.getAmount());
            if (this.isExpired(listing)) {
                arrayList.add("\u00a7eStatus: \u00a76VERLOPEN");
            } else {
                arrayList.add("\u00a77Resterend: \u00a7f" + this.timeLeft(listing));
            }
            if (listing.seller.equals(player.getUniqueId())) {
                arrayList.add("\u00a7cRechtsklik \u00a77om terug te halen");
            } else if (!this.isExpired(listing)) {
                arrayList.add("\u00a7aLinksklik \u00a77om te kopen");
            }
            arrayList.add("\u00a78ID: #" + listing.id);
            itemMeta.setLore(arrayList);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {
        String string = inventoryClickEvent.getView().getTitle();
        if (string == null || !string.startsWith(TITLE_PREFIX) && !string.equals(CONFIRM_TITLE)) {
            return;
        }
        inventoryClickEvent.setCancelled(true);
        if (!(inventoryClickEvent.getWhoClicked() instanceof Player)) {
            return;
        }
        Player player = (Player)inventoryClickEvent.getWhoClicked();
        int n = inventoryClickEvent.getRawSlot();
        try {
            Long l;
            if (string.equals(CONFIRM_TITLE)) {
                Long l2;
                if (n == 11) {
                    this.pendingBuys.remove(player.getUniqueId());
                    this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
                } else if (n == 15 && (l2 = this.pendingBuys.remove(player.getUniqueId())) != null) {
                    this.purchase(player, l2);
                }
                return;
            }
            boolean bl = string.contains("Mijn listings");
            if (bl && n == 49) {
                this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
                return;
            }
            if (!bl) {
                if (n == 45) {
                    this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0) - 1);
                    return;
                }
                if (n == 49) {
                    this.openMine(player);
                    return;
                }
                if (n == 50) {
                    this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
                    return;
                }
                if (n == 53) {
                    this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0) + 1);
                    return;
                }
            }
            if ((l = (Long)Optional.ofNullable(this.slotMaps.get(player.getUniqueId())).map(map -> (Long)map.get(n)).orElse(null)) == null) {
                return;
            }
            Listing listing = this.listings.get(l);
            if (listing == null) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cDeze listing bestaat niet meer.");
                this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
                return;
            }
            if (listing.seller.equals(player.getUniqueId())) {
                if (bl || inventoryClickEvent.isRightClick() || this.isExpired(listing)) {
                    this.cancelOwn(player, listing);
                } else {
                    Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a77Dit is jouw eigen listing. \u00a7cRechtsklik \u00a77om hem terug te halen.");
                }
                return;
            }
            if (this.isExpired(listing)) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cDeze listing is verlopen.");
                this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
                return;
            }
            this.openConfirm(player, listing);
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Auction House GUI fout: " + throwable.getClass().getSimpleName() + ": " + AuctionHouse173.safeMessage(throwable));
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cEr ging iets mis bij deze listing.");
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent inventoryDragEvent) {
        String string = inventoryDragEvent.getView().getTitle();
        if (string != null && (string.startsWith(TITLE_PREFIX) || string.equals(CONFIRM_TITLE))) {
            inventoryDragEvent.setCancelled(true);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        UUID uUID = playerQuitEvent.getPlayer().getUniqueId();
        this.openPages.remove(uUID);
        this.slotMaps.remove(uUID);
        this.pendingBuys.remove(uUID);
    }

    private void openConfirm(Player player, Listing listing) {
        Inventory inventory = Bukkit.createInventory(null, (int)27, (String)CONFIRM_TITLE);
        inventory.setItem(11, AuctionHouse173.button(Material.RED_CONCRETE, "\u00a7c\u00a7lANNULEREN", Collections.singletonList("\u00a77Klik om terug te gaan.")));
        inventory.setItem(13, this.listingIcon(listing, player));
        inventory.setItem(15, AuctionHouse173.button(Material.LIME_CONCRETE, "\u00a7a\u00a7lKOPEN VOOR \u20ac" + AuctionHouse173.money(listing.price), Arrays.asList("\u00a77Verkoper: \u00a7f" + listing.sellerName, "\u00a77Klik om te bevestigen.")));
        this.pendingBuys.put(player.getUniqueId(), listing.id);
        player.openInventory(inventory);
    }

    private void purchase(Player player, long l) throws Exception {
        HashMap hashMap;
        Listing listing = this.listings.get(l);
        if (listing == null || this.isExpired(listing)) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cDeze listing is niet meer beschikbaar.");
            this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
            return;
        }
        if (listing.seller.equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cJe kunt je eigen listing niet kopen.");
            return;
        }
        if (!AuctionHouse173.canFit(player.getInventory(), listing.item)) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cJe inventory heeft niet genoeg ruimte.");
            return;
        }
        Object[] objectArray = new Object[]{player};
        double d = ((Number)this.ecoGetMoney.invoke(this.economyManager, objectArray)).doubleValue();
        if (d + 1.0E-5 < listing.price) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cJe hebt niet genoeg geld. Nodig: \u00a7f\u20ac" + AuctionHouse173.money(listing.price));
            this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
            return;
        }
        boolean bl = (Boolean)this.ecoWithdraw.invoke(this.economyManager, player, listing.price);
        if (!bl) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cBetaling kon niet worden uitgevoerd.");
            return;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((UUID)listing.seller);
        boolean bl2 = false;
        try {
            this.ecoDeposit.invoke(this.economyManager, offlinePlayer, listing.price);
            bl2 = true;
            this.listings.remove(l);
            this.save();
            hashMap = player.getInventory().addItem(new ItemStack[]{listing.item.clone()});
            if (hashMap != null && !hashMap.isEmpty()) {
                throw new IllegalStateException("Inventory wijzigde tijdens aankoop");
            }
        }
        catch (Throwable throwable) {
            this.listings.put(l, listing);
            if (bl2) {
                try {
                    this.ecoWithdraw.invoke(this.economyManager, offlinePlayer, listing.price);
                }
                catch (Throwable throwable2) {
                    // empty catch block
                }
            }
            try {
                this.ecoDeposit.invoke(this.economyManager, player, listing.price);
            }
            catch (Throwable throwable3) {
                // empty catch block
            }
            try {
                this.save();
            }
            catch (Throwable throwable4) {
                // empty catch block
            }
            throw throwable;
        }
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7aGekocht: \u00a7f" + AuctionHouse173.displayName(listing.item) + " \u00a77x" + listing.item.getAmount() + " \u00a78voor \u00a7a\u20ac" + AuctionHouse173.money(listing.price));
        Player player2 = offlinePlayer.getPlayer();
        if (player2 != null && player2.isOnline()) {
            Theme196.send(player2, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7aVerkocht! \u00a7f" + AuctionHouse173.displayName(listing.item) + " \u00a77x" + listing.item.getAmount() + " \u00a78\u2022 \u00a7a+\u20ac" + AuctionHouse173.money(listing.price));
        }
        this.openMain(player, this.openPages.getOrDefault(player.getUniqueId(), 0));
    }

    private void cancelOwn(Player player, Listing listing) throws Exception {
        if (!listing.seller.equals(player.getUniqueId())) {
            return;
        }
        if (!AuctionHouse173.canFit(player.getInventory(), listing.item)) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7cMaak eerst ruimte in je inventory.");
            return;
        }
        this.listings.remove(listing.id);
        try {
            this.save();
            HashMap hashMap = player.getInventory().addItem(new ItemStack[]{listing.item.clone()});
            if (hashMap != null && !hashMap.isEmpty()) {
                throw new IllegalStateException("Inventory vol");
            }
        }
        catch (Throwable throwable) {
            this.listings.put(listing.id, listing);
            try {
                this.save();
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
            throw throwable;
        }
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a77\u00a7aListing teruggehaald: \u00a7f" + AuctionHouse173.displayName(listing.item) + " \u00a77x" + listing.item.getAmount());
        this.openMine(player);
    }

    private List<Listing> activeListings() {
        ArrayList<Listing> arrayList = new ArrayList<Listing>();
        for (Listing listing2 : this.listings.values()) {
            if (this.isExpired(listing2)) continue;
            arrayList.add(listing2);
        }
        arrayList.sort(Comparator.comparingLong((Listing listing) -> listing.created).reversed());
        return arrayList;
    }

    private boolean isExpired(Listing listing) {
        return System.currentTimeMillis() - listing.created >= 172800000L;
    }

    private String timeLeft(Listing listing) {
        long l = Math.max(0L, 172800000L - (System.currentTimeMillis() - listing.created));
        long l2 = l / 3600000L;
        long l3 = l % 3600000L / 60000L;
        return l2 + "u " + l3 + "m";
    }

    private static boolean canFit(PlayerInventory playerInventory, ItemStack itemStack) {
        int n = itemStack.getAmount();
        int n2 = Math.max(1, itemStack.getMaxStackSize());
        ItemStack[] itemStackArray = playerInventory.getStorageContents();
        if (itemStackArray == null) {
            return true;
        }
        for (ItemStack itemStack2 : itemStackArray) {
            if (itemStack2 == null || itemStack2.getType() == Material.AIR) {
                n -= n2;
            } else if (itemStack2.isSimilar(itemStack)) {
                n -= Math.max(0, Math.min(n2, itemStack2.getMaxStackSize()) - itemStack2.getAmount());
            }
            if (n > 0) continue;
            return true;
        }
        return n <= 0;
    }

    private void restoreItem(Player player, ItemStack itemStack) {
        try {
            player.getInventory().addItem(new ItemStack[]{itemStack.clone()});
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static ItemStack button(Material material, String string, List<String> list) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(string);
            itemMeta.setLore(list);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    private static String displayName(ItemStack itemStack) {
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null && itemMeta.hasDisplayName()) {
            return AuctionHouse173.strip(itemMeta.getDisplayName());
        }
        String string = itemStack.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        StringBuilder stringBuilder = new StringBuilder(string.length());
        boolean bl = true;
        for (char c : string.toCharArray()) {
            if (bl && Character.isLetter(c)) {
                stringBuilder.append(Character.toUpperCase(c));
                bl = false;
                continue;
            }
            stringBuilder.append(c);
            if (c != ' ') continue;
            bl = true;
        }
        return stringBuilder.toString();
    }

    private static String strip(String string) {
        if (string == null) {
            return "Item";
        }
        return string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String money(double d) {
        DecimalFormat decimalFormat = MONEY;
        synchronized (decimalFormat) {
            return MONEY.format(d);
        }
    }

    private void load() {
        this.listings.clear();
        long l = 0L;
        if (!this.dataFile.exists()) {
            return;
        }
        YamlConfiguration yamlConfiguration = YamlConfiguration.loadConfiguration((File)this.dataFile);
        List<String> list = yamlConfiguration.getStringList("ids");
        for (String string : list) {
            try {
                long l2 = Long.parseLong(string);
                String string2 = "listings." + l2 + ".";
                UUID uUID = UUID.fromString(yamlConfiguration.getString(string2 + "seller"));
                String string3 = yamlConfiguration.getString(string2 + "seller-name");
                if (string3 == null) {
                    string3 = "Onbekend";
                }
                double d = yamlConfiguration.getDouble(string2 + "price");
                long l3 = yamlConfiguration.getLong(string2 + "created");
                ItemStack itemStack = yamlConfiguration.getItemStack(string2 + "item");
                if (itemStack == null || itemStack.getType() == Material.AIR || d <= 0.0) continue;
                this.listings.put(l2, new Listing(l2, uUID, string3, d, l3, itemStack));
                l = Math.max(l, l2);
            }
            catch (Throwable throwable) {}
        }
        this.nextId.set(Math.max(1L, l + 1L));
    }

    private synchronized void save() throws Exception {
        if (!this.plugin.getDataFolder().exists() && !this.plugin.getDataFolder().mkdirs()) {
            throw new IllegalStateException("Plugin datamap kon niet worden gemaakt");
        }
        YamlConfiguration yamlConfiguration = new YamlConfiguration();
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Listing listing : this.listings.values()) {
            arrayList.add(Long.toString(listing.id));
            String string = "listings." + listing.id + ".";
            yamlConfiguration.set(string + "seller", (Object)listing.seller.toString());
            yamlConfiguration.set(string + "seller-name", (Object)listing.sellerName);
            yamlConfiguration.set(string + "price", (Object)listing.price);
            yamlConfiguration.set(string + "created", (Object)listing.created);
            yamlConfiguration.set(string + "item", (Object)listing.item);
        }
        yamlConfiguration.set("ids", arrayList);
        yamlConfiguration.save(this.dataFile);
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (stringArray.length == 1) {
            return AuctionHouse173.prefix(Arrays.asList("sell", "mine", "page", "help"), stringArray[0]);
        }
        if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("sell") || stringArray[0].equalsIgnoreCase("verkoop"))) {
            return AuctionHouse173.prefix(Arrays.asList("100", "500", "1000", "5000"), stringArray[1]);
        }
        return Collections.emptyList();
    }

    private static List<String> prefix(List<String> list, String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.toLowerCase(Locale.ROOT).startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static String safeMessage(Throwable throwable) {
        String string = throwable.getMessage();
        return string == null ? "geen details" : string;
    }

    private static final class Listing {
        final long id;
        final UUID seller;
        final String sellerName;
        final double price;
        final long created;
        final ItemStack item;

        Listing(long l, UUID uUID, String string, double d, long l2, ItemStack itemStack) {
            this.id = l;
            this.seller = uUID;
            this.sellerName = string;
            this.price = d;
            this.created = l2;
            this.item = itemStack.clone();
        }
    }
}

