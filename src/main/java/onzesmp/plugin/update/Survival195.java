/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import onzesmp.util.Reflect;
import onzesmp.plugin.update.SafeTools195;

public final class Survival195 {
    private static Survival195 active;
    private Object plugin;
    private Object economy;
    private Object key;
    private Logger logger;
    private Path dataFile;
    private Path pending;
    private final Properties tagSeen = new Properties();
    private final Map<UUID, Set<UUID>> votes = new HashMap<UUID, Set<UUID>>();
    private final Map<UUID, Long> nights = new HashMap<UUID, Long>();
    private final Map<UUID, Object> shops = new HashMap<UUID, Object>();
    private final Map<UUID, Long> cooldown = new HashMap<UUID, Long>();
    private int tagCursor;
    private long lastSaleNanos;
    private boolean moneyBlocked;

    public static synchronized void install(Object object) {
        if (active != null) {
            return;
        }
        Survival195 survival195 = new Survival195();
        survival195.plugin = object;
        survival195.economy = Reflect.field(object, "economyManager");
        survival195.logger = (Logger)Reflect.call(object, "getLogger", new Object[0]);
        try {
            survival195.start();
            active = survival195;
        }
        catch (Exception exception) {
            survival195.logger.log(Level.SEVERE, "Survival 1.13.95 kon niet volledig starten", exception);
        }
    }

    private void start() throws IOException {
        Object object2;
        Path path = ((File)Reflect.call(this.plugin, "getDataFolder", new Object[0])).toPath().resolve("survival195");
        Files.createDirectories(path, new FileAttribute[0]);
        this.dataFile = path.resolve("tag-announcements.properties");
        this.pending = path.resolve("sellwand-pending.txt");
        this.moneyBlocked = Files.exists(this.pending, new LinkOption[0]);
        if (Files.exists(this.dataFile, new LinkOption[0])) {
            object2 = Files.newInputStream(this.dataFile, new OpenOption[0]);
            try {
                this.tagSeen.load((InputStream)object2);
            }
            finally {
                if (object2 != null) {
                    ((InputStream)object2).close();
                }
            }
        }
        this.key = SafeTools195.construct("org.bukkit.NamespacedKey", "onzesmpbeta", "sellwand195");
        object2 = Reflect.call(this.plugin, "getCommand", "voteday");
        Reflect.call(object2, "setExecutor", Reflect.proxy("org.bukkit.command.CommandExecutor", (object, method, objectArray) -> {
            this.vote(objectArray[0]);
            return true;
        }));
        Reflect.call(object2, "setTabCompleter", Reflect.proxy("org.bukkit.command.TabCompleter", (object, method, objectArray) -> List.of()));
        this.listen("org.bukkit.event.entity.CreatureSpawnEvent", "HIGHEST", object -> {
            if (Reflect.call(object, "getEntityType", new Object[0]).toString().equals("PHANTOM")) {
                Reflect.call(object, "setCancelled", true);
            }
        });
        this.listen("org.bukkit.event.world.WorldLoadEvent", "NORMAL", object -> this.noPhantoms(Reflect.call(object, "getWorld", new Object[0])));
        for (Object e : (List)Reflect.bukkit("getWorlds", new Object[0])) {
            this.noPhantoms(e);
        }
        this.listen("org.bukkit.event.inventory.InventoryOpenEvent", "HIGHEST", this::openShop);
        this.listen("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", this::shopClick);
        this.listen("org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", object -> {
            Object player = Reflect.call(object, "getPlayer", new Object[0]);
            Object top = Reflect.call(Reflect.call(object, "getView", new Object[0]), "getTopInventory", new Object[0]);
            this.shops.remove(Survival195.id(player), top);
        });
        this.listen("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", this::wandClick);
        this.listen("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", object -> {
            UUID uUID = Survival195.id(Reflect.call(object, "getPlayer", new Object[0]));
            this.shops.remove(uUID);
            this.cooldown.remove(uUID);
            for (Set<UUID> set : this.votes.values()) {
                set.remove(uUID);
            }
        });
        this.listen("org.bukkit.event.server.PluginDisableEvent", "MONITOR", object -> {
            if (Reflect.call(object, "getPlugin", new Object[0]) == this.plugin) {
                this.shops.clear();
                this.votes.clear();
                this.cooldown.clear();
                active = null;
            }
        });
        Reflect.call(Reflect.bukkit("getScheduler", new Object[0]), "runTaskTimer", this.plugin, (Runnable)this::tick, 20L, 10L);
        this.logger.info("Sellwands (100 gems), voteday, phantomblokkade en tagmeldingen actief.");
    }

    private static UUID id(Object object) {
        return (UUID)Reflect.call(object, "getUniqueId", new Object[0]);
    }

    private static UUID worldId(Object object) {
        return (UUID)Reflect.call(object, "getUID", new Object[0]);
    }

    private static boolean permitted(Object object) {
        return (Boolean)Reflect.call(object, "hasPermission", "onzesmp.player");
    }

    public static int required(int n) {
        return Math.max(1, (n + 1) / 2);
    }

    private void noPhantoms(Object object) {
        Object object2 = Reflect.field(Reflect.type("org.bukkit.GameRule"), "DO_INSOMNIA");
        Reflect.call(object, "setGameRule", object2, false);
    }

    private void vote(Object object) {
        if (!Reflect.type("org.bukkit.entity.Player").isInstance(object)) {
            return;
        }
        if (!Survival195.permitted(object)) {
            Reflect.say(object, "\u00a7cGeen toegang.");
            return;
        }
        Object object2 = Reflect.call(object, "getWorld", new Object[0]);
        if (!Reflect.call(object2, "getEnvironment", new Object[0]).toString().equals("NORMAL")) {
            Reflect.say(object, "Stem in een normale wereld met een dag-nachtcyclus.");
            return;
        }
        long l = ((Number)Reflect.call(object2, "getTime", new Object[0])).longValue();
        UUID uUID2 = Survival195.worldId(object2);
        if (l < 12300L || l >= 23850L) {
            this.votes.remove(uUID2);
            Reflect.say(object, "Het is nu niet nacht.");
            return;
        }
        long l2 = ((Number)Reflect.call(object2, "getFullTime", new Object[0])).longValue() / 24000L;
        if (!Objects.equals(this.nights.put(uUID2, l2), l2)) {
            this.votes.remove(uUID2);
        }
        Set set = this.votes.computeIfAbsent(uUID2, uUID -> new HashSet());
        this.cleanVotes(object2, set);
        if (!set.add(Survival195.id(object))) {
            Reflect.say(object, "Je hebt deze nacht al gestemd.");
            return;
        }
        int n = Survival195.required(((Collection)Reflect.bukkit("getOnlinePlayers", new Object[0])).size());
        Reflect.bukkit("broadcastMessage", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + String.valueOf(Reflect.call(object, "getName", new Object[0])) + " \u00a77stemt voor dag in \u00a7f" + String.valueOf(Reflect.call(object2, "getName", new Object[0])) + " \u00a77(\u00a7b" + set.size() + "/" + n + "\u00a77). \u00a7f/voteday");
        this.finish(object2, set);
    }

    private void cleanVotes(Object object, Set<UUID> set) {
        HashSet<UUID> hashSet = new HashSet<UUID>();
        for (Object e : (List)Reflect.call(object, "getPlayers", new Object[0])) {
            hashSet.add(Survival195.id(e));
        }
        set.retainAll(hashSet);
    }

    private void finish(Object object, Set<UUID> set) {
        int n = Survival195.required(((Collection)Reflect.bukkit("getOnlinePlayers", new Object[0])).size());
        if (set.size() < n) {
            return;
        }
        Reflect.call(object, "setTime", 1000L);
        this.votes.remove(Survival195.worldId(object));
        Reflect.bukkit("broadcastMessage", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aDe helft heeft gestemd! Het is nu dag in \u00a7f" + String.valueOf(Reflect.call(object, "getName", new Object[0])) + "\u00a7a.");
    }

    private void tick() {
        try {
            for (UUID uUID : new ArrayList<UUID>(this.votes.keySet())) {
                Object object = Reflect.bukkit("getWorld", uUID);
                if (object == null) {
                    this.votes.remove(uUID);
                    continue;
                }
                long l = ((Number)Reflect.call(object, "getTime", new Object[0])).longValue();
                long l2 = ((Number)Reflect.call(object, "getFullTime", new Object[0])).longValue() / 24000L;
                if (l < 12300L || l >= 23850L || !Objects.equals(this.nights.get(uUID), l2)) {
                    this.votes.remove(uUID);
                    continue;
                }
                Set<UUID> set = this.votes.get(uUID);
                this.cleanVotes(object, set);
                this.finish(object, set);
            }
            ArrayList arrayList = new ArrayList((Collection)Reflect.bukkit("getOnlinePlayers", new Object[0]));
            if (!arrayList.isEmpty()) {
                this.scanTags(arrayList.get(Math.floorMod(this.tagCursor++, arrayList.size())));
            }
        }
        catch (RuntimeException runtimeException) {
            this.logger.log(Level.WARNING, "Survival-update tick", runtimeException);
        }
    }

    private void scanTags(Object object) {
        Map map = (Map)Reflect.field(Reflect.type("onzesmp.plugin.extra.SurvivalPlus148"), "TAGS");
        if (map.isEmpty()) {
            return;
        }
        String string = String.valueOf(Survival195.id(object)) + ".";
        boolean bl = !this.tagSeen.containsKey(string + "initialized");
        ArrayList<String> arrayList = new ArrayList<String>();
        boolean bl2 = bl;
        for (Object v : map.values()) {
            boolean bl3 = (Boolean)SafeTools195.privateCall("onzesmp.plugin.extra.SurvivalPlus148", "unlocked", v, object);
            String string2 = String.valueOf(Reflect.field(v, "id"));
            if (!bl3 || this.tagSeen.containsKey(string + string2)) continue;
            this.tagSeen.setProperty(string + string2, "true");
            bl2 = true;
            if (bl) continue;
            arrayList.add(String.valueOf(Reflect.field(v, "color")) + String.valueOf(Reflect.field(v, "label")));
        }
        if (bl2) {
            this.tagSeen.setProperty(string + "initialized", "true");
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                this.tagSeen.store(byteArrayOutputStream, "Announced tag unlocks");
                Survival195.write(this.dataFile, byteArrayOutputStream.toByteArray());
            }
            catch (IOException iOException) {
                throw new UncheckedIOException(iOException);
            }
        }
        if (!arrayList.isEmpty()) {
            Reflect.bukkit("broadcastMessage", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + String.valueOf(Reflect.call(object, "getName", new Object[0])) + " \u00a7aheeft een tag vrijgespeeld: \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", arrayList) + "\u00a7a!");
        }
    }

    private Object wand(boolean bl) {
        Object object = SafeTools195.stack("BLAZE_ROD", 1);
        Object object2 = Reflect.call(object, "getItemMeta", new Object[0]);
        Reflect.call(object2, "setDisplayName", "\u00a7b\u00a7lSellwand");
        Reflect.call(object2, "setLore", List.of(bl ? "\u00a7dPrijs: 100 Gems" : "\u00a77Onbeperkt bruikbaar", "\u00a77Rechtsklik op een toegestane kist of barrel.", "\u00a77Verkoopt standaarditems tegen /sell-prijzen."));
        Object object3 = Reflect.call(object2, "getPersistentDataContainer", new Object[0]);
        Object object4 = Reflect.field(Reflect.type("org.bukkit.persistence.PersistentDataType"), "STRING");
        Reflect.call(object3, "set", this.key, object4, bl ? "offer" : "owned");
        Reflect.call(object, "setItemMeta", object2);
        return object;
    }

    private boolean marked(Object object, String string) {
        if (SafeTools195.empty(object) || !((Boolean)Reflect.call(object, "hasItemMeta", new Object[0])).booleanValue()) {
            return false;
        }
        Object object2 = Reflect.call(Reflect.call(object, "getItemMeta", new Object[0]), "getPersistentDataContainer", new Object[0]);
        return string.equals(Reflect.call(object2, "get", this.key, Reflect.field(Reflect.type("org.bukkit.persistence.PersistentDataType"), "STRING")));
    }

    private void openShop(Object object) {
        if (((Boolean)Reflect.call(object, "isCancelled", new Object[0])).booleanValue()) {
            return;
        }
        Object object2 = Reflect.call(object, "getView", new Object[0]);
        String string = Reflect.call(object2, "getTitle", new Object[0]).toString().replaceAll("\u00a7.", "").toLowerCase(Locale.ROOT);
        if (!string.contains("onzesmp") || !string.contains("spawner shop")) {
            return;
        }
        Object object3 = Reflect.call(object2, "getTopInventory", new Object[0]);
        if (((Number)Reflect.call(object3, "getSize", new Object[0])).intValue() < 54) {
            return;
        }
        Reflect.call(object3, "setItem", 46, this.wand(true));
        this.shops.put(Survival195.id(Reflect.call(object, "getPlayer", new Object[0])), object3);
    }

    private void shopClick(Object object) {
        Object object2 = Reflect.call(object, "getWhoClicked", new Object[0]);
        Object object3 = Reflect.call(Reflect.call(object, "getView", new Object[0]), "getTopInventory", new Object[0]);
        if (!Objects.equals(this.shops.get(Survival195.id(object2)), object3) || ((Number)Reflect.call(object, "getRawSlot", new Object[0])).intValue() != 46) {
            return;
        }
        Reflect.call(object, "setCancelled", true);
        if (!Reflect.call(object, "getClick", new Object[0]).toString().equals("LEFT")) {
            return;
        }
        Reflect.call(Reflect.bukkit("getScheduler", new Object[0]), "runTask", this.plugin, (Runnable)() -> {
            try {
                if (!(((Boolean)Reflect.call(object2, "isOnline", new Object[0])).booleanValue() && Survival195.permitted(object2) && this.ready(object2))) {
                    return;
                }
                Object inv = Reflect.call(object2, "getInventory", new Object[0]);
                if (SafeTools195.emptySlots(inv) < 1) {
                    Reflect.say(object2, "\u00a7cMaak eerst een inventoryvak vrij.");
                    return;
                }
                long l = ((Number)Reflect.call(this.economy, "getGems", object2)).longValue();
                if (l < 100L) {
                    Reflect.say(object2, "\u00a7cJe hebt 100 gems nodig.");
                    return;
                }
                this.transaction("BUY SELLWAND " + String.valueOf(Survival195.id(object2)) + " gemsBefore=" + l, () -> {
                    if (!((Boolean)Reflect.call(this.economy, "takeGems", object2, 100L)).booleanValue()) {
                        throw new IllegalStateException("Gems afschrijving geweigerd");
                    }
                    Map map = (Map)Reflect.call(inv, "addItem", SafeTools195.itemArray(this.wand(false)));
                    if (!map.isEmpty()) {
                        throw new IllegalStateException("Inventory veranderde");
                    }
                    this.flushMoney();
                    Reflect.call(object2, "saveData", new Object[0]);
                });
                Reflect.say(object2, "\u00a7aSellwand gekocht voor \u00a7d100 Gems\u00a7a.");
            }
            catch (Exception exception) {
                this.logger.log(Level.SEVERE, "Sellwand kopen", exception);
                Reflect.say(object2, "\u00a7cAankoop gestopt. Staff kan de console controleren.");
            }
        });
    }

    private boolean ready(Object object) {
        if (this.moneyBlocked) {
            Reflect.say(object, "\u00a7cSellwands tijdelijk geblokkeerd na een opslagfout. Vraag staff om controle.");
            return false;
        }
        long l = System.nanoTime();
        Long l2 = this.cooldown.put(Survival195.id(object), l);
        return l2 == null || l - l2 > 2000000000L;
    }

    private void wandClick(Object object) {
        if (!Reflect.call(object, "getAction", new Object[0]).toString().equals("RIGHT_CLICK_BLOCK") || !String.valueOf(Reflect.call(object, "getHand", new Object[0])).equals("HAND")) {
            return;
        }
        Object object2 = Reflect.call(object, "getPlayer", new Object[0]);
        if (!this.marked(Reflect.call(object, "getItem", new Object[0]), "owned")) {
            return;
        }
        boolean bl = (Boolean)Reflect.call(object, "isCancelled", new Object[0]) != false || Reflect.call(object, "useInteractedBlock", new Object[0]).toString().equals("DENY");
        Reflect.call(object, "setCancelled", true);
        if (bl || !Survival195.permitted(object2) || !this.ready(object2)) {
            return;
        }
        if (this.lastSaleNanos != 0L && System.nanoTime() - this.lastSaleNanos < 5000000000L) {
            Reflect.say(object2, "\u00a7eWacht enkele seconden; er is net een Sellwand-verkoop opgeslagen.");
            return;
        }
        Object object3 = Reflect.call(object, "getClickedBlock", new Object[0]);
        String string = Reflect.call(object3, "getType", new Object[0]).toString();
        if (!Set.of("CHEST", "TRAPPED_CHEST", "BARREL").contains(string)) {
            Reflect.say(object2, "Gebruik de Sellwand op een kist of barrel.");
            return;
        }
        try {
            Object object4;
            if (!SafeTools195.canModify(object2, object3)) {
                Reflect.say(object2, "\u00a7cJe mag hier geen Sellwand gebruiken.");
                return;
            }
            Object object5 = Reflect.call(Reflect.call(object3, "getState", new Object[0]), "getInventory", new Object[0]);
            Object object6 = Reflect.call(object5, "getHolder", new Object[0]);
            if (Reflect.type("org.bukkit.block.DoubleChest").isInstance(object6)) {
                for (String string2 : List.of("getLeftSide", "getRightSide")) {
                    object4 = Reflect.call(object6, string2, new Object[0]);
                    if (SafeTools195.canModify(object2, Reflect.call(Reflect.call(object4, "getLocation", new Object[0]), "getBlock", new Object[0]))) continue;
                    return;
                }
            }
            Object object7 = Reflect.call(object5, "getStorageContents", new Object[0]);
            int n = Array.getLength(object7);
            object4 = Array.newInstance(Reflect.type("org.bukkit.inventory.ItemStack"), n);
            BigDecimal bigDecimal = BigDecimal.ZERO;
            int n2 = 0;
            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < n; ++i) {
                double d;
                String string3;
                Object object8 = Array.get(object7, i);
                Array.set(object4, i, object8);
                if (SafeTools195.empty(object8) || !((Boolean)Reflect.call(object8, "isSimilar", SafeTools195.stack(string3 = Reflect.call(object8, "getType", new Object[0]).toString(), 1))).booleanValue() || !Double.isFinite(d = ((Number)SafeTools195.privateCall("onzesmp.plugin.extra.ReleaseSystems160", "sellPrice", string3)).doubleValue()) || d <= 0.0) continue;
                int n3 = ((Number)Reflect.call(object8, "getAmount", new Object[0])).intValue();
                bigDecimal = bigDecimal.add(BigDecimal.valueOf(d).multiply(BigDecimal.valueOf(n3)));
                n2 += n3;
                stringBuilder.append(string3).append('=').append(n3).append(';');
                Array.set(object4, i, null);
            }
            double d = bigDecimal.setScale(2, RoundingMode.HALF_UP).doubleValue();
            if (n2 == 0 || d <= 0.0) {
                Reflect.say(object2, "Geen verkoopbare standaarditems in deze container.");
                return;
            }
            double d2 = ((Number)Reflect.call(this.economy, "getMoney", object2)).doubleValue();
            if (!Double.isFinite(d2 + d) || d2 + d > 9.0E13) {
                throw new IllegalStateException("Saldo te groot");
            }
            this.lastSaleNanos = System.nanoTime();
            final Object containerContents = object4;
            this.transaction("SELL " + String.valueOf(Survival195.id(object2)) + " amount=" + d + " balanceBefore=" + d2 + " container=" + String.valueOf(Reflect.call(object3, "getLocation", new Object[0])) + " items=" + String.valueOf(stringBuilder), () -> {
                Reflect.call(object5, "setStorageContents", containerContents);
                Reflect.call(Reflect.call(object3, "getWorld", new Object[0]), "save", new Object[0]);
                Reflect.call(this.economy, "deposit", object2, d);
                this.flushMoney();
            });
            Reflect.say(object2, "\u00a7a" + n2 + " items verkocht voor \u00a7f" + String.valueOf(Reflect.call(this.economy, "formatMoney", d)) + "\u00a7a.");
        }
        catch (Exception exception) {
            this.logger.log(Level.SEVERE, "Sellwand verkoop", exception);
            Reflect.say(object2, "\u00a7cVerkoop gestopt; staff kan de console controleren.");
        }
    }

    private void flushMoney() {
        Object object = Reflect.field(this.economy, "data");
        Object object2 = Reflect.call(object, "get", new Object[0]);
        File file = (File)Reflect.field(object, "file");
        Reflect.call(object2, "save", file);
        try (FileChannel fileChannel = FileChannel.open(file.toPath(), StandardOpenOption.WRITE);){
            fileChannel.force(true);
        }
        catch (IOException iOException) {
            throw new UncheckedIOException(iOException);
        }
    }

    private void transaction(String string, Runnable runnable) throws IOException {
        try {
            Survival195.write(this.pending, string.getBytes(StandardCharsets.UTF_8));
            runnable.run();
            Files.delete(this.pending);
        }
        catch (IOException | RuntimeException exception) {
            this.moneyBlocked = true;
            throw exception;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void write(Path path, byte[] byArray) throws IOException {
        Path path2 = Files.createTempFile(path.getParent(), "survival-", ".tmp", new FileAttribute[0]);
        try {
            Files.write(path2, byArray, new OpenOption[0]);
            try (FileChannel fileChannel = FileChannel.open(path2, StandardOpenOption.WRITE);){
                fileChannel.force(true);
            }
            Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        finally {
            Files.deleteIfExists(path2);
        }
    }

    private void listen(String string, String string2, Consumer<Object> consumer) {
        Class<?> clazz = Reflect.type(string);
        Object object2 = Reflect.proxy("org.bukkit.event.Listener", (object, method, objectArray) -> null);
        Object object3 = Reflect.proxy("org.bukkit.plugin.EventExecutor", (object, method, objectArray) -> {
            if (clazz.isInstance(objectArray[1])) {
                try {
                    consumer.accept(objectArray[1]);
                }
                catch (RuntimeException runtimeException) {
                    this.logger.log(Level.WARNING, string, runtimeException);
                }
            }
            return null;
        });
        Reflect.call(Reflect.bukkit("getPluginManager", new Object[0]), "registerEvent", clazz, object2, Reflect.call(Reflect.type("org.bukkit.event.EventPriority"), "valueOf", string2), object3, this.plugin, false);
    }
}

