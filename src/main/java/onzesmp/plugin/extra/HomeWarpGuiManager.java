/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class HomeWarpGuiManager
implements Listener,
CommandExecutor,
TabCompleter {
    private static final String PREFIX = "\u00a7bOnzeSMP \u00a78\u00bb \u00a77";
    private static final int GUI_SIZE = 54;
    private static final int[] CONTENT_SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
    private static final Material[] ICONS = new Material[]{Material.PURPLE_BED, Material.GRASS_BLOCK, Material.CHEST, Material.BOOK, Material.ENDER_PEARL, Material.COMPASS, Material.DIAMOND, Material.EMERALD, Material.AMETHYST_SHARD, Material.NETHER_STAR, Material.CLOCK, Material.OAK_LOG, Material.BRICKS, Material.REDSTONE_BLOCK, Material.DIAMOND_SWORD, Material.IRON_BOOTS, Material.TNT, Material.PAPER};
    private final JavaPlugin plugin;
    private final Map<String, CommandExecutor> oldExecutors = new HashMap<String, CommandExecutor>();
    private final Map<String, TabCompleter> oldCompleters = new HashMap<String, TabCompleter>();
    private final Map<UUID, MenuState> menus = new HashMap<UUID, MenuState>();
    private final Map<UUID, RenameRequest> renameRequests = new HashMap<UUID, RenameRequest>();
    private final Properties meta = new Properties();
    private final File metaFile;
    private Object homeManager;
    private Object warpManager;

    public HomeWarpGuiManager(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.metaFile = new File(javaPlugin.getDataFolder(), "home-warp-gui.properties");
        this.loadMeta();
        this.resolveManagers();
    }

    public void hookCommands() {
        for (String string : new String[]{"home", "homes", "warp", "warps"}) {
            PluginCommand pluginCommand = this.plugin.getCommand(string);
            if (pluginCommand == null) continue;
            CommandExecutor commandExecutor = pluginCommand.getExecutor();
            TabCompleter tabCompleter = pluginCommand.getTabCompleter();
            if (commandExecutor != null && commandExecutor != this) {
                this.oldExecutors.put(string, commandExecutor);
            }
            if (tabCompleter != null && tabCompleter != this) {
                this.oldCompleters.put(string, tabCompleter);
            }
            pluginCommand.setExecutor((CommandExecutor)this);
            pluginCommand.setTabCompleter((TabCompleter)this);
        }
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if (!(commandSender instanceof Player)) {
            return this.delegate(string2, commandSender, command, string, stringArray);
        }
        Player player = (Player)commandSender;
        if (string2.equals("homes") || string2.equals("home") && stringArray.length == 0) {
            this.openHomes(player, 0);
            return true;
        }
        if (string2.equals("warps") || string2.equals("warp") && stringArray.length == 0) {
            this.openWarps(player, 0);
            return true;
        }
        if (string2.equals("warp") && stringArray.length == 1) {
            String string3 = HomeWarpGuiManager.norm(stringArray[0]);
            if (!this.isWarpAdmin(player)) {
                if (this.isWarpBanned(string3, player.getName())) {
                    Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe bent geblokkeerd voor warp \u00a7f" + string3 + "\u00a7c.");
                    return true;
                }
                if (this.isWarpLocked(string3)) {
                    Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7cDeze warp is momenteel vergrendeld.");
                    return true;
                }
            }
        }
        return this.delegate(string2, commandSender, command, string, stringArray);
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        TabCompleter tabCompleter = this.oldCompleters.get(command.getName().toLowerCase(Locale.ROOT));
        return tabCompleter == null ? Collections.emptyList() : tabCompleter.onTabComplete(commandSender, command, string, stringArray);
    }

    private boolean delegate(String string, CommandSender commandSender, Command command, String string2, String[] stringArray) {
        CommandExecutor commandExecutor = this.oldExecutors.get(string);
        return commandExecutor != null && commandExecutor.onCommand(commandSender, command, string2, stringArray);
    }

    private void resolveManagers() {
        PluginCommand pluginCommand;
        try {
            pluginCommand = this.plugin.getCommand("home");
            if (pluginCommand != null && pluginCommand.getExecutor() != null) {
                this.homeManager = HomeWarpGuiManager.readField(pluginCommand.getExecutor(), "homes");
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            pluginCommand = this.plugin.getCommand("warp");
            if (pluginCommand != null && pluginCommand.getExecutor() != null) {
                this.warpManager = HomeWarpGuiManager.readField(pluginCommand.getExecutor(), "warps");
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private List<String> homes(Player player) {
        if (this.homeManager == null) {
            this.resolveManagers();
        }
        try {
            ArrayList arrayList;
            Object object = this.homeManager.getClass().getMethod("getHomes", Player.class).invoke(this.homeManager, player);
            if (object instanceof List) {
                List list = (List)object;
                arrayList = new ArrayList(list);
            } else {
                arrayList = new ArrayList();
            }
            return arrayList;
        }
        catch (Throwable throwable) {
            return Collections.emptyList();
        }
    }

    private List<String> warps() {
        if (this.warpManager == null) {
            this.resolveManagers();
        }
        try {
            ArrayList arrayList;
            Object object = this.warpManager.getClass().getMethod("getWarps", new Class[0]).invoke(this.warpManager, new Object[0]);
            if (object instanceof List) {
                List list = (List)object;
                arrayList = new ArrayList(list);
            } else {
                arrayList = new ArrayList();
            }
            return arrayList;
        }
        catch (Throwable throwable) {
            return Collections.emptyList();
        }
    }

    private int homeLimit(Player player) {
        if (this.homeManager == null) {
            return -1;
        }
        try {
            return (Integer)this.homeManager.getClass().getMethod("getLimit", Player.class).invoke(this.homeManager, player);
        }
        catch (Throwable throwable) {
            return -1;
        }
    }

    private void openHomes(Player player, int n) {
        List<String> list = this.homes(player);
        int n2 = Math.max(1, (list.size() + CONTENT_SLOTS.length - 1) / CONTENT_SLOTS.length);
        n = Math.max(0, Math.min(n, n2 - 1));
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)"\u00a70My Homes");
        this.decorate(inventory);
        int n3 = this.homeLimit(player);
        String string = n3 < 0 ? "\u221e" : String.valueOf(n3);
        inventory.setItem(4, this.item(Material.BOOK, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fMijn Homes", Arrays.asList("\u00a77Homes: \u00a7f" + list.size() + "\u00a78/\u00a7f" + string, "\u00a77Klik op een home om te teleporteren.", "\u00a78Rechtsklik om hem te beheren.")));
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n4 = n * CONTENT_SLOTS.length;
        for (int i = 0; i < CONTENT_SLOTS.length && n4 + i < list.size(); ++i) {
            String string2 = list.get(n4 + i);
            int n5 = CONTENT_SLOTS[i];
            Material material = this.getIcon("home." + String.valueOf(player.getUniqueId()) + "." + HomeWarpGuiManager.norm(string2), Material.PURPLE_BED);
            inventory.setItem(n5, this.item(material, "\u00a7d\u00a7l" + string2, Arrays.asList("\u00a77Klik om naar \u00a7f" + string2 + " \u00a77te gaan.", "\u00a78Rechtsklik voor beheer.")));
            hashMap.put(n5, string2);
        }
        if (list.isEmpty()) {
            inventory.setItem(22, this.item(Material.BARRIER, "\u00a7cGeen homes", Arrays.asList("\u00a77Maak er \u00e9\u00e9n met \u00a7f/sethome <naam>\u00a77.")));
        }
        this.nav(inventory, n, n2);
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(MenuType.HOMES, null, n, hashMap));
    }

    private void openHomeManage(Player player, String string) {
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)("\u00a70Manage - " + HomeWarpGuiManager.safeTitle(string)));
        this.decorateManage(inventory);
        inventory.setItem(13, this.item(Material.ENDER_PEARL, "\u00a7b\u00a7lTeleport", Arrays.asList("\u00a77Klik om naar \u00a7f" + string + " \u00a77te teleporteren.")));
        inventory.setItem(20, this.item(Material.NAME_TAG, "\u00a7b\u00a7lRename", Arrays.asList("\u00a77Klik om \u00a7f" + string + " \u00a77te hernoemen.")));
        inventory.setItem(22, this.item(Material.ITEM_FRAME, "\u00a7b\u00a7lIcon", Arrays.asList("\u00a77Klik om het GUI-icoon te veranderen.")));
        inventory.setItem(24, this.item(Material.BARRIER, "\u00a7c\u00a7lRemove", Arrays.asList("\u00a77Verwijder \u00a7f" + string + "\u00a77.", "\u00a7cDit vraagt eerst om bevestiging.")));
        inventory.setItem(49, this.item(Material.BOOK, "\u00a77Terug", Arrays.asList("\u00a78Terug naar OnzeSMP Homes.")));
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(MenuType.HOME_MANAGE, string, 0, Collections.emptyMap()));
    }

    private void openWarps(Player player, int n) {
        List<String> list = this.warps();
        int n2 = Math.max(1, (list.size() + CONTENT_SLOTS.length - 1) / CONTENT_SLOTS.length);
        n = Math.max(0, Math.min(n, n2 - 1));
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)"\u00a70Server Warps");
        this.decorate(inventory);
        inventory.setItem(4, this.item(Material.COMPASS, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fServer Warps", Arrays.asList("\u00a77Beschikbare warps: \u00a7f" + list.size(), "\u00a77Klik om te teleporteren.", this.isWarpAdmin(player) ? "\u00a78Rechtsklik om een warp te beheren." : "\u00a78")));
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n3 = n * CONTENT_SLOTS.length;
        for (int i = 0; i < CONTENT_SLOTS.length && n3 + i < list.size(); ++i) {
            String string = list.get(n3 + i);
            int n4 = CONTENT_SLOTS[i];
            boolean bl = this.isWarpLocked(string);
            Material material = this.getIcon("warp." + HomeWarpGuiManager.norm(string), Material.ENDER_PEARL);
            ArrayList<String> arrayList = new ArrayList<String>();
            arrayList.add("\u00a77Klik om naar \u00a7f" + string + " \u00a77te teleporteren.");
            if (bl) {
                arrayList.add("\u00a7c\ud83d\udd12 Vergrendeld");
            }
            if (this.isWarpBanned(string, player.getName())) {
                arrayList.add("\u00a7cJe bent geblokkeerd voor deze warp.");
            }
            if (this.isWarpAdmin(player)) {
                arrayList.add("\u00a78Rechtsklik voor beheer.");
            }
            inventory.setItem(n4, this.item(material, (bl ? "\u00a7c\u00a7l" : "\u00a7b\u00a7l") + string, arrayList));
            hashMap.put(n4, string);
        }
        if (list.isEmpty()) {
            inventory.setItem(22, this.item(Material.BARRIER, "\u00a7cGeen warps", Arrays.asList("\u00a77Er zijn nog geen server warps.")));
        }
        this.nav(inventory, n, n2);
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(MenuType.WARPS, null, n, hashMap));
    }

    private void openWarpManage(Player player, String string) {
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)("\u00a70Manage - " + HomeWarpGuiManager.safeTitle(string)));
        this.decorateManage(inventory);
        inventory.setItem(13, this.item(Material.ENDER_PEARL, "\u00a7b\u00a7lTeleport", Arrays.asList("\u00a77Klik om naar \u00a7f" + string + " \u00a77te teleporteren.")));
        inventory.setItem(19, this.item(Material.NAME_TAG, "\u00a7b\u00a7lRename", Arrays.asList("\u00a77Klik om \u00a7f" + string + " \u00a77te hernoemen.")));
        inventory.setItem(20, this.item(Material.ITEM_FRAME, "\u00a7b\u00a7lIcon", Arrays.asList("\u00a77Klik om het warp-icoon te veranderen.")));
        boolean bl = this.isWarpLocked(string);
        inventory.setItem(21, this.item(Material.IRON_DOOR, "\u00a7b\u00a7lToggle Lock", Arrays.asList("\u00a77Lock de warp voor normale spelers.", "\u00a77Momenteel: " + (bl ? "\u00a7cLocked" : "\u00a7aUnlocked"))));
        inventory.setItem(22, this.item(Material.IRON_BARS, "\u00a7c\u00a7lBanned Players", Arrays.asList("\u00a77Klik om geblokkeerde spelers te bekijken.")));
        inventory.setItem(23, this.item(Material.IRON_BOOTS, "\u00a7c\u00a7lBan", Arrays.asList("\u00a77Klik om een online speler van deze warp te blokkeren.")));
        inventory.setItem(25, this.item(Material.BARRIER, "\u00a7c\u00a7lRemove", Arrays.asList("\u00a77Verwijder \u00a7f" + string + "\u00a77.", "\u00a7cOnomkeerbaar na bevestiging.")));
        inventory.setItem(49, this.item(Material.BOOK, "\u00a77Terug", Arrays.asList("\u00a78Terug naar OnzeSMP Warps.")));
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(MenuType.WARP_MANAGE, string, 0, Collections.emptyMap()));
    }

    private void openIconMenu(Player player, boolean bl, String string) {
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)(bl ? "\u00a70Choose Home Icon" : "\u00a70Choose Warp Icon"));
        this.decorate(inventory);
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        for (int i = 0; i < ICONS.length && i < CONTENT_SLOTS.length; ++i) {
            Material material = ICONS[i];
            int n = CONTENT_SLOTS[i];
            inventory.setItem(n, this.item(material, "\u00a7b\u00a7l" + HomeWarpGuiManager.pretty(material.name()), Arrays.asList("\u00a77Klik om dit icoon te gebruiken.")));
            hashMap.put(n, material.name());
        }
        inventory.setItem(49, this.item(Material.BOOK, "\u00a77Terug", Arrays.asList("\u00a78Terug naar beheer.")));
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(bl ? MenuType.HOME_ICON : MenuType.WARP_ICON, string, 0, hashMap));
    }

    private void openConfirm(Player player, boolean bl, String string) {
        Inventory inventory = Bukkit.createInventory(null, (int)27, (String)"\u00a70Confirm Remove");
        for (int i = 0; i < 27; ++i) {
            inventory.setItem(i, this.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        inventory.setItem(11, this.item(Material.LIME_CONCRETE, "\u00a7a\u00a7lJA", Arrays.asList("\u00a77Verwijder \u00a7f" + string + "\u00a77.")));
        inventory.setItem(15, this.item(Material.RED_CONCRETE, "\u00a7c\u00a7lNEE", Arrays.asList("\u00a77Annuleer.")));
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(bl ? MenuType.HOME_CONFIRM : MenuType.WARP_CONFIRM, string, 0, Collections.emptyMap()));
    }

    private void openBannedPlayers(Player player, String string) {
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)"\u00a70Banned Players");
        this.decorate(inventory);
        Set<String> set = this.bannedNames(string);
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n = 0;
        for (String string2 : set) {
            if (n >= CONTENT_SLOTS.length) break;
            int n2 = CONTENT_SLOTS[n++];
            inventory.setItem(n2, this.item(Material.IRON_BARS, "\u00a7c\u00a7l" + string2, Arrays.asList("\u00a77Klik om deze speler te unbannen.")));
            hashMap.put(n2, string2);
        }
        if (set.isEmpty()) {
            inventory.setItem(22, this.item(Material.PAPER, "\u00a7aNiemand geblokkeerd", Arrays.asList("\u00a77Deze warp heeft geen bans.")));
        }
        inventory.setItem(49, this.item(Material.BOOK, "\u00a77Terug", Arrays.asList("\u00a78Terug naar warp beheer.")));
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(MenuType.WARP_BANNED, string, 0, hashMap));
    }

    private void openBanPlayers(Player player, String string) {
        Inventory inventory = Bukkit.createInventory(null, (int)54, (String)"\u00a70Ban Player");
        this.decorate(inventory);
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n = 0;
        for (Player player2 : Bukkit.getOnlinePlayers()) {
            if (n >= CONTENT_SLOTS.length) break;
            int n2 = CONTENT_SLOTS[n++];
            boolean bl = this.isWarpBanned(string, player2.getName());
            inventory.setItem(n2, this.item(Material.NAME_TAG, (bl ? "\u00a7c\u00a7l" : "\u00a7a\u00a7l") + player2.getName(), Arrays.asList(bl ? "\u00a77Klik om te unbannen." : "\u00a77Klik om van deze warp te bannen.")));
            hashMap.put(n2, player2.getName());
        }
        inventory.setItem(49, this.item(Material.BOOK, "\u00a77Terug", Arrays.asList("\u00a78Terug naar warp beheer.")));
        player.openInventory(inventory);
        this.menus.put(player.getUniqueId(), new MenuState(MenuType.WARP_BAN_PICK, string, 0, hashMap));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent inventoryClickEvent) {
        Object object = inventoryClickEvent.getWhoClicked();
        if (!(object instanceof Player)) {
            return;
        }
        Player player = (Player)object;
        if (!HomeWarpGuiManager.isOurTitle(inventoryClickEvent.getView().getTitle())) {
            return;
        }
        inventoryClickEvent.setCancelled(true);
        MenuState menuState = this.menus.get(player.getUniqueId());
        if (menuState == null) {
            return;
        }
        int n = inventoryClickEvent.getRawSlot();
        if (n < 0) {
            return;
        }
        switch (menuState.type.ordinal()) {
            case 0: {
                if (n == 45 && menuState.page > 0) {
                    this.openHomes(player, menuState.page - 1);
                    break;
                }
                if (n == 53) {
                    this.openHomes(player, menuState.page + 1);
                    break;
                }
                if (n == 49) {
                    player.closeInventory();
                    break;
                }
                String string = menuState.slotNames.get(n);
                if (string == null) break;
                if (inventoryClickEvent.isRightClick()) {
                    this.openHomeManage(player, string);
                    break;
                }
                player.closeInventory();
                player.performCommand("home " + string);
                break;
            }
            case 1: {
                if (n == 13) {
                    player.closeInventory();
                    player.performCommand("home " + menuState.target);
                    break;
                }
                if (n == 20) {
                    this.beginRename(player, true, menuState.target);
                    break;
                }
                if (n == 22) {
                    this.openIconMenu(player, true, menuState.target);
                    break;
                }
                if (n == 24) {
                    this.openConfirm(player, true, menuState.target);
                    break;
                }
                if (n != 49) break;
                this.openHomes(player, 0);
                break;
            }
            case 2: {
                if (n == 49) {
                    this.openHomeManage(player, menuState.target);
                    break;
                }
                String string = menuState.slotNames.get(n);
                if (string == null) break;
                this.meta.setProperty("home." + String.valueOf(player.getUniqueId()) + "." + HomeWarpGuiManager.norm(menuState.target) + ".icon", string);
                this.saveMeta();
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77Home icoon aangepast naar \u00a7f" + HomeWarpGuiManager.pretty(string) + "\u00a77.");
                this.openHomeManage(player, menuState.target);
                break;
            }
            case 3: {
                if (n == 11) {
                    this.invokeManager(this.homeManager, "deleteHome", new Class[]{Player.class, String.class}, player, menuState.target);
                    this.removeHomeMeta(player, menuState.target);
                    this.openHomes(player, 0);
                    break;
                }
                if (n != 15) break;
                this.openHomeManage(player, menuState.target);
                break;
            }
            case 4: {
                if (n == 45 && menuState.page > 0) {
                    this.openWarps(player, menuState.page - 1);
                    break;
                }
                if (n == 53) {
                    this.openWarps(player, menuState.page + 1);
                    break;
                }
                if (n == 49) {
                    player.closeInventory();
                    break;
                }
                String string = menuState.slotNames.get(n);
                if (string == null) break;
                if (inventoryClickEvent.isRightClick() && this.isWarpAdmin(player)) {
                    this.openWarpManage(player, string);
                    break;
                }
                player.closeInventory();
                player.performCommand("warp " + string);
                break;
            }
            case 5: {
                if (!this.isWarpAdmin(player)) {
                    player.closeInventory();
                    return;
                }
                if (n == 13) {
                    player.closeInventory();
                    player.performCommand("warp " + menuState.target);
                    break;
                }
                if (n == 19) {
                    this.beginRename(player, false, menuState.target);
                    break;
                }
                if (n == 20) {
                    this.openIconMenu(player, false, menuState.target);
                    break;
                }
                if (n == 21) {
                    this.setWarpLocked(menuState.target, !this.isWarpLocked(menuState.target));
                    Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77Warp lock staat nu " + (this.isWarpLocked(menuState.target) ? "\u00a7cAAN" : "\u00a7aUIT") + "\u00a77.");
                    this.openWarpManage(player, menuState.target);
                    break;
                }
                if (n == 22) {
                    this.openBannedPlayers(player, menuState.target);
                    break;
                }
                if (n == 23) {
                    this.openBanPlayers(player, menuState.target);
                    break;
                }
                if (n == 25) {
                    this.openConfirm(player, false, menuState.target);
                    break;
                }
                if (n != 49) break;
                this.openWarps(player, 0);
                break;
            }
            case 6: {
                if (n == 49) {
                    this.openWarpManage(player, menuState.target);
                    break;
                }
                String string = menuState.slotNames.get(n);
                if (string == null) break;
                this.meta.setProperty("warp." + HomeWarpGuiManager.norm(menuState.target) + ".icon", string);
                this.saveMeta();
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77Warp icoon aangepast naar \u00a7f" + HomeWarpGuiManager.pretty(string) + "\u00a77.");
                this.openWarpManage(player, menuState.target);
                break;
            }
            case 7: {
                if (n == 11 && this.isWarpAdmin(player)) {
                    this.invokeManager(this.warpManager, "deleteWarp", new Class[]{Player.class, String.class}, player, menuState.target);
                    this.removeWarpMeta(menuState.target);
                    this.openWarps(player, 0);
                    break;
                }
                if (n != 15) break;
                this.openWarpManage(player, menuState.target);
                break;
            }
            case 8: {
                if (n == 49) {
                    this.openWarpManage(player, menuState.target);
                    break;
                }
                String string = menuState.slotNames.get(n);
                if (string == null) break;
                this.setWarpBanned(menuState.target, string, false);
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7f" + string + " \u00a77is niet meer geblokkeerd voor deze warp.");
                this.openBannedPlayers(player, menuState.target);
                break;
            }
            case 9: {
                if (n == 49) {
                    this.openWarpManage(player, menuState.target);
                    break;
                }
                String string = menuState.slotNames.get(n);
                if (string == null) break;
                boolean bl = !this.isWarpBanned(menuState.target, string);
                this.setWarpBanned(menuState.target, string, bl);
                Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7f" + string + (bl ? " \u00a7cis geblokkeerd" : " \u00a7ais gedeblokkeerd") + " \u00a77voor deze warp.");
                this.openBanPlayers(player, menuState.target);
            }
        }
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onRenameChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        Player player = asyncPlayerChatEvent.getPlayer();
        RenameRequest renameRequest = this.renameRequests.get(player.getUniqueId());
        if (renameRequest == null) {
            return;
        }
        asyncPlayerChatEvent.setCancelled(true);
        String string = asyncPlayerChatEvent.getMessage().trim();
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.finishRename(player, renameRequest, string));
    }

    private void beginRename(Player player, boolean bl, String string) {
        this.renameRequests.put(player.getUniqueId(), new RenameRequest(bl, string));
        player.closeInventory();
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77Typ de nieuwe naam in chat. Gebruik \u00a7fannuleer \u00a77om te stoppen.");
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77Toegestaan: \u00a7fa-z, 0-9, _, - \u00a77(max 24 tekens).");
    }

    private void finishRename(Player player, RenameRequest renameRequest, String string) {
        boolean bl;
        this.renameRequests.remove(player.getUniqueId());
        if (string.equalsIgnoreCase("annuleer") || string.equalsIgnoreCase("cancel")) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77Hernoemen geannuleerd.");
            if (renameRequest.home) {
                this.openHomeManage(player, renameRequest.oldName);
            } else {
                this.openWarpManage(player, renameRequest.oldName);
            }
            return;
        }
        String string2 = HomeWarpGuiManager.norm(string);
        if (!string2.matches("[a-z0-9_-]{1,24}")) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7cOngeldige naam. Gebruik 1-24 letters, cijfers, _ of -.");
            if (renameRequest.home) {
                this.openHomeManage(player, renameRequest.oldName);
            } else {
                this.openWarpManage(player, renameRequest.oldName);
            }
            return;
        }
        if (renameRequest.home) {
            String string3;
            String string4 = String.valueOf(player.getUniqueId()) + "." + HomeWarpGuiManager.norm(renameRequest.oldName);
            bl = this.renameSection(this.homeManager, "homes", string4, string3 = String.valueOf(player.getUniqueId()) + "." + string2);
            if (bl) {
                this.moveHomeMeta(player, renameRequest.oldName, string2);
            }
        } else {
            if (!this.isWarpAdmin(player)) {
                return;
            }
            bl = this.renameSection(this.warpManager, "data", "warps." + HomeWarpGuiManager.norm(renameRequest.oldName), "warps." + string2);
            if (bl) {
                this.moveWarpMeta(renameRequest.oldName, string2);
            }
        }
        if (!bl) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7cKon niet hernoemen. Bestaat die naam misschien al?");
            if (renameRequest.home) {
                this.openHomeManage(player, renameRequest.oldName);
            } else {
                this.openWarpManage(player, renameRequest.oldName);
            }
            return;
        }
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a77\u00a7aHernoemd naar \u00a7f" + string2 + "\u00a7a.");
        if (renameRequest.home) {
            this.openHomeManage(player, string2);
        } else {
            this.openWarpManage(player, string2);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent inventoryCloseEvent) {
        HumanEntity humanEntity = inventoryCloseEvent.getPlayer();
        if (humanEntity instanceof Player) {
            Player player = (Player)humanEntity;
            if (HomeWarpGuiManager.isOurTitle(inventoryCloseEvent.getView().getTitle())) {
                this.menus.remove(player.getUniqueId());
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        UUID uUID = playerQuitEvent.getPlayer().getUniqueId();
        this.menus.remove(uUID);
        this.renameRequests.remove(uUID);
    }

    public void reload() {
        this.loadMeta();
        this.resolveManagers();
    }

    private void decorate(Inventory inventory) {
        for (int i = 0; i < 54; ++i) {
            inventory.setItem(i, this.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        for (int n : CONTENT_SLOTS) {
            inventory.setItem(n, null);
        }
        int[] nArray = new int[]{1, 2, 6, 7, 9, 17, 36, 44, 46, 47, 51, 52};
        int[] nArray2 = new int[]{3, 5, 18, 26, 27, 35, 48, 50};
        for (int n : nArray) {
            inventory.setItem(n, this.filler(Material.PURPLE_STAINED_GLASS_PANE));
        }
        for (int n : nArray2) {
            inventory.setItem(n, this.filler(Material.LIGHT_BLUE_STAINED_GLASS_PANE));
        }
        inventory.setItem(49, this.item(Material.BARRIER, "\u00a7cSluiten", Collections.singletonList("\u00a77Sluit dit menu.")));
    }

    private void decorateManage(Inventory inventory) {
        int n;
        for (n = 0; n < 54; ++n) {
            inventory.setItem(n, this.filler(Material.GRAY_STAINED_GLASS_PANE));
        }
        for (n = 0; n <= 8; ++n) {
            inventory.setItem(n, this.filler(Material.ENDER_PEARL));
        }
        int[] nArray = new int[]{9, 17, 36, 44, 46, 47, 51, 52};
        int[] nArray2 = new int[]{18, 26, 27, 35, 48, 50};
        for (int n2 : nArray) {
            inventory.setItem(n2, this.filler(Material.PURPLE_STAINED_GLASS_PANE));
        }
        int[] nArray3 = nArray2;
        int n3 = nArray3.length;
        for (int i = 0; i < n3; ++i) {
            int n2;
            n2 = nArray3[i];
            inventory.setItem(n2, this.filler(Material.LIGHT_BLUE_STAINED_GLASS_PANE));
        }
        for (int n4 : nArray3 = new int[]{13, 19, 20, 21, 22, 23, 24, 25, 49}) {
            inventory.setItem(n4, null);
        }
    }

    private void nav(Inventory inventory, int n, int n2) {
        if (n > 0) {
            inventory.setItem(45, this.item(Material.ARROW, "\u00a7bVorige pagina", Collections.singletonList("\u00a77Pagina " + n + "/" + n2)));
        }
        if (n + 1 < n2) {
            inventory.setItem(53, this.item(Material.ARROW, "\u00a7bVolgende pagina", Collections.singletonList("\u00a77Pagina " + (n + 2) + "/" + n2)));
        }
    }

    private ItemStack filler(Material material) {
        return this.item(material, "\u00a78", Collections.emptyList());
    }

    private ItemStack item(Material material, String string, List<String> list) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta != null) {
            itemMeta.setDisplayName(string);
            itemMeta.setLore(list);
            itemStack.setItemMeta(itemMeta);
        }
        return itemStack;
    }

    private Material getIcon(String string, Material material) {
        String string2 = this.meta.getProperty(string + ".icon");
        if (string2 == null) {
            return material;
        }
        Material material2 = Material.matchMaterial((String)string2);
        return material2 == null ? material : material2;
    }

    private boolean isWarpAdmin(Player player) {
        return player.hasPermission("onzesmp.warp.admin") || player.hasPermission("onzesmp.admin");
    }

    private boolean isWarpLocked(String string) {
        return Boolean.parseBoolean(this.meta.getProperty("warp." + HomeWarpGuiManager.norm(string) + ".locked", "false"));
    }

    private void setWarpLocked(String string, boolean bl) {
        this.meta.setProperty("warp." + HomeWarpGuiManager.norm(string) + ".locked", Boolean.toString(bl));
        this.saveMeta();
    }

    private Set<String> bannedNames(String string) {
        String string2 = this.meta.getProperty("warp." + HomeWarpGuiManager.norm(string) + ".banned", "").trim();
        TreeSet<String> treeSet = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        if (!string2.isEmpty()) {
            for (String string3 : string2.split(",")) {
                if (string3.isBlank()) continue;
                treeSet.add(string3.trim());
            }
        }
        return treeSet;
    }

    private boolean isWarpBanned(String string, String string2) {
        for (String string3 : this.bannedNames(string)) {
            if (!string3.equalsIgnoreCase(string2)) continue;
            return true;
        }
        return false;
    }

    private void setWarpBanned(String string, String string3, boolean bl) {
        Set<String> set = this.bannedNames(string);
        set.removeIf(string2 -> string2.equalsIgnoreCase(string3));
        if (bl) {
            set.add(string3);
        }
        this.meta.setProperty("warp." + HomeWarpGuiManager.norm(string) + ".banned", String.join((CharSequence)",", set));
        this.saveMeta();
    }

    private void loadMeta() {
        this.meta.clear();
        if (!this.plugin.getDataFolder().exists()) {
            this.plugin.getDataFolder().mkdirs();
        }
        if (!this.metaFile.exists()) {
            return;
        }
        try (FileInputStream fileInputStream = new FileInputStream(this.metaFile);){
            this.meta.load(fileInputStream);
        }
        catch (Exception exception) {
            this.plugin.getLogger().warning("Home/Warp GUI metadata kon niet laden: " + exception.getMessage());
        }
    }

    private void saveMeta() {
        try (FileOutputStream fileOutputStream = new FileOutputStream(this.metaFile);){
            this.meta.store(fileOutputStream, "OnzeSMP Home/Warp GUI metadata");
        }
        catch (Exception exception) {
            this.plugin.getLogger().warning("Home/Warp GUI metadata kon niet opslaan: " + exception.getMessage());
        }
    }

    private void removeHomeMeta(Player player, String string) {
        String string2 = "home." + String.valueOf(player.getUniqueId()) + "." + HomeWarpGuiManager.norm(string) + ".";
        this.meta.keySet().removeIf(object -> String.valueOf(object).startsWith(string2));
        this.saveMeta();
    }

    private void removeWarpMeta(String string) {
        String string2 = "warp." + HomeWarpGuiManager.norm(string) + ".";
        this.meta.keySet().removeIf(object -> String.valueOf(object).startsWith(string2));
        this.saveMeta();
    }

    private void moveHomeMeta(Player player, String string, String string2) {
        this.moveMetaPrefix("home." + String.valueOf(player.getUniqueId()) + "." + HomeWarpGuiManager.norm(string) + ".", "home." + String.valueOf(player.getUniqueId()) + "." + HomeWarpGuiManager.norm(string2) + ".");
    }

    private void moveWarpMeta(String string, String string2) {
        this.moveMetaPrefix("warp." + HomeWarpGuiManager.norm(string) + ".", "warp." + HomeWarpGuiManager.norm(string2) + ".");
    }

    private void moveMetaPrefix(String string, String string2) {
        LinkedHashMap<Object, String> linkedHashMap = new LinkedHashMap<Object, String>();
        for (String string3 : this.meta.stringPropertyNames()) {
            if (!string3.startsWith(string)) continue;
            linkedHashMap.put(string2 + string3.substring(string.length()), this.meta.getProperty(string3));
        }
        this.meta.keySet().removeIf(object -> String.valueOf(object).startsWith(string));
        linkedHashMap.forEach((k, v) -> this.meta.setProperty((String)k, (String)v));
        this.saveMeta();
    }

    private boolean renameSection(Object object, String string, String string2, String string3) {
        if (object == null) {
            return false;
        }
        try {
            Object object2 = HomeWarpGuiManager.readField(object, string);
            Object object3 = HomeWarpGuiManager.invokeNoArgs(object2, "get");
            Object object4 = HomeWarpGuiManager.invoke(object3, "getConfigurationSection", new Class[]{String.class}, string2);
            if (object4 == null) {
                return false;
            }
            Object object5 = HomeWarpGuiManager.invoke(object3, "getConfigurationSection", new Class[]{String.class}, string3);
            if (object5 != null) {
                return false;
            }
            Map map = (Map)HomeWarpGuiManager.invoke(object4, "getValues", new Class[]{Boolean.TYPE}, true);
            Object object6 = HomeWarpGuiManager.invoke(object3, "createSection", new Class[]{String.class}, string3);
            for (Map.Entry entry : ((Map<?, ?>)map).entrySet()) {
                HomeWarpGuiManager.invoke(object6, "set", new Class[]{String.class, Object.class}, entry.getKey(), entry.getValue());
            }
            HomeWarpGuiManager.invoke(object3, "set", new Class[]{String.class, Object.class}, string2, null);
            HomeWarpGuiManager.invokeNoArgs(object2, "save");
            return true;
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Rename kon niet worden opgeslagen: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
            return false;
        }
    }

    private Object invokeManager(Object object, String string, Class<?>[] classArray, Object ... objectArray) {
        if (object == null) {
            return null;
        }
        try {
            return object.getClass().getMethod(string, classArray).invoke(object, objectArray);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object readField(Object object, String string) throws Exception {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        throw new NoSuchFieldException(string);
    }

    private static Object invokeNoArgs(Object object, String string) throws Exception {
        Method method = object.getClass().getMethod(string, new Class[0]);
        return method.invoke(object, new Object[0]);
    }

    private static Object invoke(Object object, String string, Class<?>[] classArray, Object ... objectArray) throws Exception {
        Method method = object.getClass().getMethod(string, classArray);
        return method.invoke(object, objectArray);
    }

    private static boolean isOurTitle(String string) {
        if (string == null) {
            return false;
        }
        String string2 = string.replace("\u00a70", "");
        return string2.equals("My Homes") || string2.equals("Server Warps") || string2.startsWith("Manage - ") || string2.equals("Choose Home Icon") || string2.equals("Choose Warp Icon") || string2.equals("Confirm Remove") || string2.equals("Banned Players") || string2.equals("Ban Player");
    }

    private static String norm(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    private static String safeTitle(String string) {
        return string.length() > 20 ? string.substring(0, 20) : string;
    }

    private static String pretty(String string) {
        String[] stringArray = string.toLowerCase(Locale.ROOT).split("_");
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : stringArray) {
            if (string2.isEmpty()) continue;
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string2.charAt(0))).append(string2.substring(1));
        }
        return stringBuilder.toString();
    }

    private static final class MenuState {
        final MenuType type;
        final String target;
        final int page;
        final Map<Integer, String> slotNames;

        MenuState(MenuType menuType, String string, int n, Map<Integer, String> map) {
            this.type = menuType;
            this.target = string;
            this.page = n;
            this.slotNames = map;
        }
    }

    private static enum MenuType {
        HOMES,
        HOME_MANAGE,
        HOME_ICON,
        HOME_CONFIRM,
        WARPS,
        WARP_MANAGE,
        WARP_ICON,
        WARP_CONFIRM,
        WARP_BANNED,
        WARP_BAN_PICK;

    }

    private static final class RenameRequest {
        final boolean home;
        final String oldName;

        RenameRequest(boolean bl, String string) {
            this.home = bl;
            this.oldName = string;
        }
    }
}

