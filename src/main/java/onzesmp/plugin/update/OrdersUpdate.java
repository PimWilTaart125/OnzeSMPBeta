/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import onzesmp.plugin.update.OrderState;
import onzesmp.util.Reflect;

public final class OrdersUpdate {
    private static OrdersUpdate active;
    private final Object plugin;
    private final Object economy;
    private final Path file;
    private final Path pending;
    private final Logger log;
    private OrderState state;
    private boolean blocked;
    private final Map<UUID, Menu> menus = new HashMap<UUID, Menu>();
    private final Map<UUID, Long> cooldown = new HashMap<UUID, Long>();

    private OrdersUpdate(Object object) throws IOException {
        this.plugin = object;
        this.economy = Reflect.field(object, "economyManager");
        this.log = (Logger)Reflect.call(object, "getLogger", new Object[0]);
        Path path = ((File)Reflect.call(object, "getDataFolder", new Object[0])).toPath().resolve("orders");
        this.file = path.resolve("orders.properties");
        this.pending = path.resolve("pending.properties");
        this.state = Files.exists(this.file, new LinkOption[0]) ? OrderState.parse(Files.readAllBytes(this.file)) : new OrderState();
        this.blocked = Files.exists(this.pending, new LinkOption[0]);
        if (this.blocked) {
            this.log.severe("Orders geblokkeerd: onafgeronde transactie. Bewaar orders/pending.properties voor handmatige controle.");
        }
    }

    public static synchronized void install(Object object) {
        if (active != null && OrdersUpdate.active.plugin == object) {
            return;
        }
        try {
            OrdersUpdate ordersUpdate = new OrdersUpdate(object);
            ordersUpdate.register();
            active = ordersUpdate;
            ordersUpdate.log.info("Orders-update geladen. Creator-shop: alleen content-makers. Bouw 1.13.92-orders-preview.");
        }
        catch (Exception exception) {
            ((Logger)Reflect.call(object, "getLogger", new Object[0])).log(Level.SEVERE, "Orders-update kon niet starten; bestaande plugin blijft actief.", exception);
        }
    }

    private void register() {
        Object object2 = Reflect.call(this.plugin, "getCommand", "orders");
        if (object2 == null) {
            throw new IllegalStateException("orders ontbreekt in plugin.yml");
        }
        Object object3 = Reflect.proxy("org.bukkit.command.CommandExecutor", (object, method, objectArray) -> {
            if (method.getName().equals("onCommand")) {
                this.execute(objectArray[0], (String[])objectArray[3]);
                return true;
            }
            return null;
        });
        Reflect.call(object2, "setExecutor", object3);
        Reflect.call(object2, "setTabCompleter", Reflect.proxy("org.bukkit.command.TabCompleter", (object, method, objectArray) -> {
            if (!Reflect.type("org.bukkit.entity.Player").isInstance(objectArray[0]) || !((Boolean)Reflect.call(objectArray[0], "hasPermission", "onzesmp.player")).booleanValue()) {
                return List.of();
            }
            String[] stringArray = (String[])objectArray[3];
            if (stringArray.length == 1) {
                return List.of("create", "deliver", "collect", "cancel", "mine", "list", "cashout", "help").stream().filter(string -> string.startsWith(stringArray[0].toLowerCase(Locale.ROOT))).toList();
            }
            if (stringArray.length == 2 && List.of("deliver", "collect", "cancel").contains(stringArray[0].toLowerCase(Locale.ROOT))) {
                UUID uUID = (UUID)Reflect.call(objectArray[0], "getUniqueId", new Object[0]);
                return this.state.orders.values().stream().filter(order -> stringArray[0].equalsIgnoreCase("deliver") ? !order.owner().equals(uUID) && order.remaining() > 0 : order.owner().equals(uUID)).map(order -> Long.toString(order.id())).filter(string -> string.startsWith(stringArray[1])).toList();
            }
            return List.of();
        }));
        this.listen("org.bukkit.event.inventory.InventoryClickEvent", this::click);
        this.listen("org.bukkit.event.inventory.InventoryDragEvent", object -> {
            if (this.menuForView(Reflect.call(object, "getView", new Object[0])) != null) {
                Reflect.call(object, "setCancelled", true);
            }
        });
        this.listen("org.bukkit.event.inventory.InventoryCloseEvent", object -> {
            Object closer = Reflect.call(object, "getPlayer", new Object[0]);
            UUID uUID = this.id(closer);
            Menu menu = this.menus.get(uUID);
            if (menu != null && menu.inventory.equals(Reflect.call(Reflect.call(object, "getView", new Object[0]), "getTopInventory", new Object[0]))) {
                this.menus.remove(uUID);
            }
        });
        this.listen("org.bukkit.event.player.PlayerQuitEvent", object -> {
            UUID uUID = this.id(Reflect.call(object, "getPlayer", new Object[0]));
            this.menus.remove(uUID);
            this.cooldown.remove(uUID);
        });
        this.listen("org.bukkit.event.server.PluginDisableEvent", object -> {
            if (Reflect.call(object, "getPlugin", new Object[0]) == this.plugin) {
                for (UUID uUID : new ArrayList<UUID>(this.menus.keySet())) {
                    Object online = Reflect.bukkit("getPlayer", uUID);
                    if (online == null) continue;
                    Reflect.call(online, "closeInventory", new Object[0]);
                }
                this.menus.clear();
                this.cooldown.clear();
                if (active == this) {
                    active = null;
                }
            }
        });
    }

    private void listen(String string, Consumer<Object> consumer) {
        Object object2 = Reflect.proxy("org.bukkit.event.Listener", (object, method, objectArray) -> null);
        Object object3 = Reflect.proxy("org.bukkit.plugin.EventExecutor", (object, method, objectArray) -> {
            try {
                consumer.accept(objectArray[1]);
            }
            catch (RuntimeException runtimeException) {
                this.log.log(Level.SEVERE, "Orders menu-event mislukt", runtimeException);
            }
            return null;
        });
        Object object4 = Reflect.call(Reflect.type("org.bukkit.event.EventPriority"), "valueOf", "HIGHEST");
        Reflect.call(Reflect.bukkit("getPluginManager", new Object[0]), "registerEvent", Reflect.type(string), object2, object4, object3, this.plugin, false);
    }

    private UUID id(Object object) {
        return (UUID)Reflect.call(object, "getUniqueId", new Object[0]);
    }

    private String price(long l) {
        return "\u20ac" + BigDecimal.valueOf(l, 2).toPlainString().replace('.', ',');
    }

    private void execute(Object object, String[] stringArray) {
        if (!Reflect.type("org.bukkit.entity.Player").isInstance(object)) {
            Reflect.say(object, "Gebruik /orders in-game.");
            return;
        }
        if (!((Boolean)Reflect.call(object, "hasPermission", "onzesmp.player")).booleanValue()) {
            Reflect.say(object, "\u00a7cGeen toegang.");
            return;
        }
        try {
            if (stringArray.length == 0) {
                this.open(object, false, 0);
                return;
            }
            String string = stringArray[0].toLowerCase(Locale.ROOT);
            if (string.equals("help")) {
                this.help(object);
                return;
            }
            if (string.equals("mine") || string.equals("list")) {
                int n = stringArray.length > 1 ? Integer.parseInt(stringArray[1]) - 1 : 0;
                this.open(object, string.equals("mine"), Math.max(0, n));
                return;
            }
            if (this.blocked) {
                throw new IllegalArgumentException("Orders tijdelijk geblokkeerd na een opslagprobleem. Vraag staff om controle.");
            }
            UUID uUID = this.id(object);
            long l = System.nanoTime();
            Long l2 = this.cooldown.get(uUID);
            if (l2 != null && l - l2 < 750000000L) {
                throw new IllegalArgumentException("Wacht even tussen transacties.");
            }
            this.cooldown.put(uUID, l);
            Object object2 = Reflect.call(object, "getInventory", new Object[0]);
            switch (string) {
                case "create": {
                    if (stringArray.length != 3) {
                        throw new IllegalArgumentException("Houd een standaarditem vast: /orders create <aantal> <prijs-per-item>");
                    }
                    Object object3 = Reflect.call(object2, "getItemInMainHand", new Object[0]);
                    Object object4 = Reflect.call(object3, "getType", new Object[0]);
                    if (((Boolean)Reflect.call(object4, "isAir", new Object[0])).booleanValue()) {
                        throw new IllegalArgumentException("Houd eerst het gewenste item vast.");
                    }
                    String string2 = object4.toString();
                    Object object5 = this.stack(string2, 1);
                    if (!((Boolean)Reflect.call(object3, "isSimilar", object5)).booleanValue()) {
                        throw new IllegalArgumentException("Alleen standaarditems zonder naam, enchants of aangepaste data.");
                    }
                    int n = Integer.parseInt(stringArray[1]);
                    long l3 = new BigDecimal(stringArray[2].replace(',', '.')).movePointRight(2).longValueExact();
                    OrderState orderState = this.state.copy();
                    long l4 = orderState.create(uUID, (String)Reflect.call(object, "getName", new Object[0]), string2, n, l3);
                    long l5 = Math.multiplyExact(l3, n);
                    double d = this.money(object);
                    if (!Double.isFinite(d) || d + 1.0E-6 < (double)l5 / 100.0) {
                        throw new IllegalArgumentException("Niet genoeg geld. Nodig: " + this.price(l5));
                    }
                    this.transaction(orderState, "CREATE #" + l4 + " player=" + String.valueOf(uUID) + " debit=" + l5 + " cents balanceBefore=" + d, () -> {
                        if (!((Boolean)Reflect.call(this.economy, "withdraw", object, (double)l5 / 100.0)).booleanValue()) {
                            throw new IllegalStateException("Afschrijving geweigerd");
                        }
                        this.flushEconomy();
                    });
                    Reflect.say(object, "Bestelling \u00a7f#" + l4 + " \u00a77geplaatst. Gereserveerd: \u00a7f" + this.price(l5));
                    break;
                }
                case "deliver": {
                    if (stringArray.length != 3) {
                        throw new IllegalArgumentException("/orders deliver <nummer> <aantal>");
                    }
                    long l6 = Long.parseLong(stringArray[1]);
                    int n = Integer.parseInt(stringArray[2]);
                    OrderState.Order order = this.state.require(l6);
                    OrderState orderState = this.state.copy();
                    orderState.deliver(l6, uUID, n);
                    Object object6 = this.changedContents(object2, order.material(), n, false);
                    this.transaction(orderState, "DELIVER #" + l6 + " player=" + String.valueOf(uUID) + " remove=" + n + " " + order.material(), () -> this.setContents(object, object2, object6));
                    Reflect.say(object, "Geleverd! \u00a7f" + this.price(Math.multiplyExact(order.cents(), n)) + " \u00a77staat klaar. Gebruik \u00a7f/orders cashout\u00a77.");
                    break;
                }
                case "collect": {
                    if (stringArray.length < 2 || stringArray.length > 3) {
                        throw new IllegalArgumentException("/orders collect <nummer> [aantal]");
                    }
                    long l7 = Long.parseLong(stringArray[1]);
                    OrderState.Order order = this.state.require(l7);
                    int n = stringArray.length == 3 ? Integer.parseInt(stringArray[2]) : order.stored();
                    OrderState orderState = this.state.copy();
                    orderState.collect(l7, uUID, n);
                    Object object7 = this.changedContents(object2, order.material(), n, true);
                    this.transaction(orderState, "COLLECT #" + l7 + " player=" + String.valueOf(uUID) + " add=" + n + " " + order.material(), () -> this.setContents(object, object2, object7));
                    Reflect.say(object, "\u00a7f" + n + " \u00a77items opgehaald.");
                    break;
                }
                case "cancel": {
                    if (stringArray.length != 2) {
                        throw new IllegalArgumentException("/orders cancel <nummer>");
                    }
                    long l8 = Long.parseLong(stringArray[1]);
                    OrderState orderState = this.state.copy();
                    orderState.cancel(l8, uUID);
                    this.commit(orderState);
                    Reflect.say(object, "Bestelling gestopt. Restbedrag via \u00a7f/orders cashout\u00a77; geleverde items via \u00a7f/orders collect " + l8 + "\u00a77.");
                    break;
                }
                case "cashout": {
                    long l9 = this.state.balance(uUID);
                    if (l9 == 0L) {
                        throw new IllegalArgumentException("Er staat geen geld klaar.");
                    }
                    double d = this.money(object);
                    double d2 = d + (double)l9 / 100.0;
                    if (!Double.isFinite(d2) || d2 > 9.0E13) {
                        throw new IllegalArgumentException("Saldo te groot om veilig uit te betalen.");
                    }
                    OrderState orderState = this.state.copy();
                    orderState.wallets.remove(uUID);
                    this.transaction(orderState, "CASHOUT player=" + String.valueOf(uUID) + " credit=" + l9 + " cents balanceBefore=" + d, () -> {
                        Reflect.call(this.economy, "deposit", object, (double)l9 / 100.0);
                        this.flushEconomy();
                    });
                    Reflect.say(object, "\u00a7f" + this.price(l9) + " \u00a77toegevoegd aan je OnzeSMP-geld.");
                    break;
                }
                default: {
                    this.help(object);
                    break;
                }
            }
        }
        catch (ArithmeticException | IllegalArgumentException runtimeException) {
            Reflect.say(object, "\u00a7c" + (runtimeException.getMessage() == null ? "Ongeldige invoer." : runtimeException.getMessage()));
        }
        catch (Exception exception) {
            Reflect.say(object, "\u00a7cActie afgebroken. Staff kan de console controleren.");
            this.log.log(Level.SEVERE, "Orders-actie mislukt", exception);
        }
    }

    private double money(Object object) {
        return ((Number)Reflect.call(this.economy, "getMoney", object)).doubleValue();
    }

    private void flushEconomy() {
        Object object = Reflect.field(this.economy, "data");
        Object object2 = Reflect.call(object, "get", new Object[0]);
        File file = new File((File)Reflect.call(this.plugin, "getDataFolder", new Object[0]), "economy.yml");
        Reflect.call(object2, "save", file);
        try (FileChannel fileChannel = FileChannel.open(file.toPath(), StandardOpenOption.WRITE);){
            fileChannel.force(true);
        }
        catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }

    private void setContents(Object object, Object object2, Object object3) {
        Reflect.call(object2, "setStorageContents", object3);
        Reflect.call(object, "saveData", new Object[0]);
    }

    private void commit(OrderState orderState) throws IOException {
        try {
            OrderState.write(this.file, orderState.bytes());
            this.state = orderState;
        }
        catch (IOException iOException) {
            this.blocked = true;
            throw iOException;
        }
    }

    private void transaction(OrderState orderState, String string, Runnable runnable) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("operation", string);
        properties.setProperty("before", Base64.getEncoder().encodeToString(this.state.bytes()));
        properties.setProperty("after", Base64.getEncoder().encodeToString(orderState.bytes()));
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        properties.store(byteArrayOutputStream, "DO NOT DELETE WITHOUT RECONCILING EXTERNAL STATE");
        try {
            OrderState.write(this.pending, byteArrayOutputStream.toByteArray());
            runnable.run();
            this.commit(orderState);
            Files.delete(this.pending);
            OrderState.syncDirectory(this.pending.getParent());
        }
        catch (IOException | RuntimeException exception) {
            this.blocked = true;
            this.log.severe("Orders geblokkeerd; onafgeronde transactie: " + string);
            throw exception;
        }
    }

    private Object stack(String string, int n) {
        try {
            return Reflect.type("org.bukkit.inventory.ItemStack").getConstructor(Reflect.type("org.bukkit.Material"), Integer.TYPE).newInstance(Reflect.call(Reflect.type("org.bukkit.Material"), "valueOf", string), n);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException(reflectiveOperationException);
        }
    }

    private Object changedContents(Object object, String string, int n, boolean bl) {
        int n2;
        if (n < 1 || n > 4096) {
            throw new IllegalArgumentException("Ongeldig aantal.");
        }
        Object object2 = Reflect.call(object, "getStorageContents", new Object[0]);
        int n3 = Array.getLength(object2);
        Object object3 = Array.newInstance(Reflect.type("org.bukkit.inventory.ItemStack"), n3);
        Object object4 = this.stack(string, 1);
        int n4 = ((Number)Reflect.call(object4, "getMaxStackSize", new Object[0])).intValue();
        n4 = Math.min(n4, ((Number)Reflect.call(object, "getMaxStackSize", new Object[0])).intValue());
        for (n2 = 0; n2 < n3; ++n2) {
            Object object5 = Array.get(object2, n2);
            if (object5 == null) continue;
            Array.set(object3, n2, Reflect.call(object5, "clone", new Object[0]));
        }
        n2 = n;
        for (int i = 0; i < n3 && n2 > 0; ++i) {
            int n5;
            int n6;
            Object object6 = Array.get(object3, i);
            if (object6 == null || ((Boolean)Reflect.call(Reflect.call(object6, "getType", new Object[0]), "isAir", new Object[0])).booleanValue()) {
                if (!bl) continue;
                n6 = Math.min(n4, n2);
                Array.set(object3, i, this.stack(string, n6));
                n2 -= n6;
                continue;
            }
            if (!((Boolean)Reflect.call(object6, "isSimilar", object4)).booleanValue()) continue;
            n6 = ((Number)Reflect.call(object6, "getAmount", new Object[0])).intValue();
            int n7 = Math.min(n2, bl ? Math.max(0, n4 - n6) : n6);
            int n8 = n5 = bl ? n6 + n7 : n6 - n7;
            if (n5 == 0) {
                Array.set(object3, i, null);
            } else {
                Reflect.call(object6, "setAmount", n5);
            }
            n2 -= n7;
        }
        if (n2 != 0) {
            throw new IllegalArgumentException(bl ? "Niet genoeg inventoryruimte. Haal een kleiner aantal op." : "Je hebt niet genoeg standaarditems van dit type.");
        }
        return object3;
    }

    private Object icon(String string, String string2, String ... stringArray) {
        Object object = this.stack(string, 1);
        Object object2 = Reflect.call(object, "getItemMeta", new Object[0]);
        Reflect.call(object2, "setDisplayName", string2);
        Reflect.call(object2, "setLore", Arrays.asList(stringArray));
        Reflect.call(object, "setItemMeta", object2);
        return object;
    }

    private void open(Object object2, boolean bl, int n) {
        Object object3;
        UUID uUID = this.id(object2);
        List<OrderState.Order> list = this.state.orders.values().stream().filter(order -> bl ? order.owner().equals(uUID) : order.remaining() > 0).toList();
        int n2 = Math.min(Math.max(0, n), Math.max(0, (list.size() - 1) / 45));
        Object[] objectArray = new Object[1];
        Object object4 = Reflect.proxy("org.bukkit.inventory.InventoryHolder", (object, method, objectArray2) -> objectArray[0]);
        objectArray[0] = object3 = Reflect.bukkit("createInventory", object4, 54, "\u00a7bOnzeSMP \u00a78| " + (bl ? "Mijn orders" : "Orders") + " \u00a78(" + (n2 + 1) + ")");
        ArrayList<Long> arrayList = new ArrayList<Long>();
        for (int i = n2 * 45; i < Math.min(list.size(), (n2 + 1) * 45); ++i) {
            OrderState.Order order2 = list.get(i);
            arrayList.add(order2.id());
            Reflect.call(object3, "setItem", i - n2 * 45, this.icon(order2.material(), "\u00a7b#" + order2.id() + " \u00a7f" + order2.material(), "\u00a77Speler: " + order2.name(), "\u00a77Nog nodig: " + order2.remaining(), "\u00a77Op te halen: " + order2.stored(), "\u00a77Prijs per item: " + this.price(order2.cents()), "\u00a7eKlik voor de commands."));
        }
        Reflect.call(object3, "setItem", 45, this.icon("ARROW", "\u00a7bVorige pagina", new String[0]));
        Reflect.call(object3, "setItem", 48, this.icon("CHEST", bl ? "\u00a7bAlle orders" : "\u00a7bMijn orders", new String[0]));
        Reflect.call(object3, "setItem", 49, this.icon("BOOK", "\u00a7bUitleg", "\u00a77/orders create <aantal> <prijs-per-item>", "\u00a77Houd het gewenste standaarditem vast."));
        Reflect.call(object3, "setItem", 50, this.icon("GOLD_INGOT", "\u00a7bTegoed: " + this.price(this.state.balance(uUID)), "\u00a77/orders cashout"));
        Reflect.call(object3, "setItem", 53, this.icon("ARROW", "\u00a7bVolgende pagina", new String[0]));
        Reflect.call(object2, "openInventory", object3);
        this.menus.put(uUID, new Menu(object3, bl, n2, arrayList));
    }

    private Menu menuForView(Object object) {
        Object object2 = Reflect.call(object, "getTopInventory", new Object[0]);
        Object object3 = Reflect.call(object, "getPlayer", new Object[0]);
        Menu menu = this.menus.get(this.id(object3));
        return menu != null && menu.inventory.equals(object2) ? menu : null;
    }

    private void click(Object object) {
        Object object2 = Reflect.call(object, "getView", new Object[0]);
        Menu menu = this.menuForView(object2);
        if (menu == null) {
            return;
        }
        Reflect.call(object, "setCancelled", true);
        Object object3 = Reflect.call(object, "getWhoClicked", new Object[0]);
        int n = ((Number)Reflect.call(object, "getRawSlot", new Object[0])).intValue();
        if (n < 0 || n >= 54) {
            return;
        }
        if (n < menu.ids.size()) {
            long l = menu.ids.get(n);
            OrderState.Order order = this.state.orders.get(l);
            if (order == null) {
                Reflect.say(object3, "Deze order is inmiddels afgerond.");
                return;
            }
            if (order.owner().equals(this.id(object3))) {
                Reflect.say(object3, "\u00a7f/orders collect " + l + " [aantal] \u00a77of \u00a7f/orders cancel " + l);
            } else {
                Reflect.say(object3, "Leveren: \u00a7f/orders deliver " + l + " <aantal> \u00a77(max. " + order.remaining() + ").");
            }
        } else if (n == 49) {
            this.help(object3);
        } else if (n == 50) {
            Reflect.say(object3, "Tegoed: \u00a7f" + this.price(this.state.balance(this.id(object3))) + " \u00a77\u2014 \u00a7f/orders cashout");
        } else if (n == 45 || n == 48 || n == 53) {
            Runnable runnable = () -> {
                if (((Boolean)Reflect.call(object3, "isOnline", new Object[0])).booleanValue()) {
                    this.open(object3, n == 48 ? !menu.mine : menu.mine, n == 45 ? menu.page - 1 : (n == 53 ? menu.page + 1 : 0));
                }
            };
            Reflect.call(Reflect.bukkit("getScheduler", new Object[0]), "runTask", this.plugin, runnable);
        }
    }

    private void help(Object object) {
        Reflect.say(object, "\u00a7f/orders \u00a77\u2014 bekijk bestellingen; \u00a7f/orders mine \u00a77\u2014 jouw orders.");
        Reflect.say(object, "\u00a7f/orders create <aantal> <prijs-per-item> \u00a77\u2014 houd een standaarditem vast. Geld wordt gereserveerd.");
        Reflect.say(object, "\u00a7f/orders deliver <nummer> <aantal> \u00a77\u2014 lever standaarditems uit je inventory.");
        Reflect.say(object, "\u00a7f/orders collect <nummer> [aantal] \u00a77\u2014 haal ontvangen items op.");
        Reflect.say(object, "\u00a7f/orders cancel <nummer> \u00a77\u2014 stop de order; restbedrag gaat naar je tegoed.");
        Reflect.say(object, "\u00a7f/orders cashout \u00a77\u2014 zet je Orders-tegoed op je OnzeSMP-saldo.");
    }

    private record Menu(Object inventory, boolean mine, int page, List<Long> ids) {
    }
}

