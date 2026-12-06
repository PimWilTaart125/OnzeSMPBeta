/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.GenericDeclaration;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.update.Theme196;

public final class PetSystem169 {
    private static final String GUI_TITLE = "\u00a78OnzeSMP \u00a7b\u2022 \u00a7fPets";
    private static final String PREFIX = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private static final Set<String> TYPES = Set.of("WOLF", "CAT", "FOX", "PARROT", "ALLAY");
    private static final Map<Integer, String> GUI_SLOTS = Map.of(10, "WOLF", 11, "CAT", 12, "FOX", 13, "PARROT", 14, "ALLAY");
    private static final Map<UUID, Object> ACTIVE = new ConcurrentHashMap<UUID, Object>();
    private static final Map<UUID, String> SELECTED = new ConcurrentHashMap<UUID, String>();
    private static Object plugin;
    private static ClassLoader cl;
    private static File dataFile;
    private static volatile boolean initialized;

    private PetSystem169() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        try {
            plugin = object;
            cl = object.getClass().getClassLoader();
            Object object2 = PetSystem169.call(plugin, "getDataFolder", new Object[0]);
            dataFile = new File((File)object2, "pets.properties");
            PetSystem169.loadSelections();
            PetSystem169.registerCommand();
            PetSystem169.registerEvent("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", PetSystem169::onInventoryClick);
            PetSystem169.registerEvent("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", PetSystem169::onInventoryDrag);
            PetSystem169.registerEvent("org.bukkit.event.entity.EntityDamageEvent", "HIGHEST", PetSystem169::onEntityDamage);
            PetSystem169.registerEvent("org.bukkit.event.entity.EntityDamageByEntityEvent", "HIGHEST", PetSystem169::onEntityDamageByEntity);
            PetSystem169.scheduleRepeating(PetSystem169::tickPets, 20L, 5L);
            initialized = true;
            PetSystem169.log("Pet systeem geladen: /pets");
        }
        catch (Throwable throwable) {
            PetSystem169.warn("Pets konden niet worden gestart: " + PetSystem169.rootMessage(throwable));
        }
    }

    private static void registerCommand() throws Exception {
        Object object2 = PetSystem169.call(plugin, "getCommand", "pets");
        if (object2 == null) {
            PetSystem169.warn("/pets ontbreekt in plugin.yml.");
            return;
        }
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, cl);
        Object object3 = Proxy.newProxyInstance(cl, new Class[]{clazz}, (object, method, objectArray) -> {
            if (!"onCommand".equals(method.getName())) {
                return PetSystem169.defaultValue(method.getReturnType());
            }
            try {
                return PetSystem169.handleCommand(objectArray[0], (String[])objectArray[3]);
            }
            catch (Throwable throwable) {
                PetSystem169.warn("/pets fout: " + PetSystem169.rootMessage(throwable));
                PetSystem169.send(objectArray[0], "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cEr ging iets mis met je pet.");
                return true;
            }
        });
        PetSystem169.call(object2, "setExecutor", object3);
    }

    private static boolean handleCommand(Object object, String[] stringArray) throws Exception {
        Class<?> clazz = Class.forName("org.bukkit.entity.Player", true, cl);
        if (!clazz.isInstance(object)) {
            PetSystem169.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cAlleen spelers kunnen /pets gebruiken.");
            return true;
        }
        if (!PetSystem169.bool(PetSystem169.call(object, "hasPermission", "onzesmp.player"))) {
            PetSystem169.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe hebt hier geen permissie voor.");
            return true;
        }
        if (stringArray == null || stringArray.length == 0) {
            PetSystem169.openGui(object);
            return true;
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("remove") || string.equals("verwijder") || string.equals("off") || string.equals("uit")) {
            UUID uUID = (UUID)PetSystem169.call(object, "getUniqueId", new Object[0]);
            SELECTED.remove(uUID);
            PetSystem169.removePet(uUID);
            PetSystem169.saveSelections();
            PetSystem169.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fJe pet is \u00a7cverwijderd\u00a7f.");
            return true;
        }
        String string2 = PetSystem169.normalizeType(string);
        if (string2 == null) {
            PetSystem169.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7b/pets\u00a7f of \u00a7b/pets <wolf|kat|vos|papegaai|allay|remove>\u00a7f.");
            return true;
        }
        PetSystem169.selectPet(object, string2, true);
        return true;
    }

    private static String normalizeType(String string) {
        return switch (string) {
            case "wolf", "hond" -> "WOLF";
            case "cat", "kat" -> "CAT";
            case "fox", "vos" -> "FOX";
            case "parrot", "papegaai" -> "PARROT";
            case "allay" -> "ALLAY";
            default -> null;
        };
    }

    private static void openGui(Object object) throws Exception {
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, cl);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.InventoryHolder", true, cl);
        Method method = clazz.getMethod("createInventory", clazz2, Integer.TYPE, String.class);
        Object object2 = method.invoke(null, null, 27, GUI_TITLE);
        PetSystem169.setGuiItem(object2, 10, "BONE", "\u00a7bWolf", List.of("\u00a77Volgt je overal.", "\u00a7eKlik om te kiezen"));
        PetSystem169.setGuiItem(object2, 11, "COD", "\u00a7bKat", List.of("\u00a77Een rustige cosmetic pet.", "\u00a7eKlik om te kiezen"));
        PetSystem169.setGuiItem(object2, 12, "SWEET_BERRIES", "\u00a7bVos", List.of("\u00a77Snel en klein.", "\u00a7eKlik om te kiezen"));
        PetSystem169.setGuiItem(object2, 13, "FEATHER", "\u00a7bPapegaai", List.of("\u00a77Vliegt achter je aan.", "\u00a7eKlik om te kiezen"));
        PetSystem169.setGuiItem(object2, 14, "AMETHYST_SHARD", "\u00a7bAllay", List.of("\u00a77Een zwevende companion.", "\u00a7eKlik om te kiezen"));
        PetSystem169.setGuiItem(object2, 16, "BARRIER", "\u00a7cPet verwijderen", List.of("\u00a77Verwijder je actieve pet."));
        PetSystem169.call(object, "openInventory", object2);
    }

    private static void setGuiItem(Object object, int n, String string, String string2, List<String> list) throws Exception {
        Class<?> clazz = Class.forName("org.bukkit.Material", true, cl);
        Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), string);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, cl);
        Object obj = clazz2.getConstructor(clazz).newInstance(enum_);
        Object object2 = PetSystem169.call(obj, "getItemMeta", new Object[0]);
        PetSystem169.call(object2, "setDisplayName", string2);
        PetSystem169.call(object2, "setLore", list);
        PetSystem169.call(obj, "setItemMeta", object2);
        PetSystem169.call(object, "setItem", n, obj);
    }

    private static void onInventoryClick(Object object) throws Exception {
        String string = PetSystem169.inventoryTitle(object);
        if (!GUI_TITLE.equals(string)) {
            return;
        }
        PetSystem169.call(object, "setCancelled", true);
        Object object2 = PetSystem169.call(object, "getWhoClicked", new Object[0]);
        int n = ((Number)PetSystem169.call(object, "getRawSlot", new Object[0])).intValue();
        if (n == 16) {
            UUID uUID = (UUID)PetSystem169.call(object2, "getUniqueId", new Object[0]);
            SELECTED.remove(uUID);
            PetSystem169.removePet(uUID);
            PetSystem169.saveSelections();
            PetSystem169.call(object2, "closeInventory", new Object[0]);
            PetSystem169.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fJe pet is \u00a7cverwijderd\u00a7f.");
            return;
        }
        String string2 = GUI_SLOTS.get(n);
        if (string2 != null) {
            PetSystem169.call(object2, "closeInventory", new Object[0]);
            PetSystem169.selectPet(object2, string2, true);
        }
    }

    private static void onInventoryDrag(Object object) throws Exception {
        String string = PetSystem169.inventoryTitle(object);
        if (GUI_TITLE.equals(string)) {
            PetSystem169.call(object, "setCancelled", true);
        }
    }

    private static String inventoryTitle(Object object) throws Exception {
        Object object2 = PetSystem169.call(object, "getView", new Object[0]);
        if (object2 == null) {
            return "";
        }
        Class<?> clazz = Class.forName("org.bukkit.inventory.InventoryView", true, cl);
        Method method = clazz.getMethod("getTitle", new Class[0]);
        return String.valueOf(method.invoke(object2, new Object[0]));
    }

    private static void onEntityDamage(Object object) throws Exception {
        Object object2 = PetSystem169.call(object, "getEntity", new Object[0]);
        if (object2 == null) {
            return;
        }
        UUID uUID = (UUID)PetSystem169.call(object2, "getUniqueId", new Object[0]);
        for (Object object3 : ACTIVE.values()) {
            if (object3 == null) continue;
            try {
                UUID uUID2 = (UUID)PetSystem169.call(object3, "getUniqueId", new Object[0]);
                if (!uUID.equals(uUID2)) continue;
                PetSystem169.call(object, "setCancelled", true);
                PetSystem169.safeCall(object3, "setFireTicks", 0);
                return;
            }
            catch (Throwable throwable) {
            }
        }
    }

    private static void onEntityDamageByEntity(Object object) throws Exception {
        Object object2 = PetSystem169.safeCallResult(object, "getDamager", new Object[0]);
        if (PetSystem169.isActivePet(object2)) {
            PetSystem169.call(object, "setCancelled", true);
            return;
        }
        Object object3 = PetSystem169.safeCallResult(object2, "getShooter", new Object[0]);
        if (PetSystem169.isActivePet(object3)) {
            PetSystem169.call(object, "setCancelled", true);
        }
    }

    private static boolean isActivePet(Object object) {
        if (object == null) {
            return false;
        }
        Object object2 = PetSystem169.safeCallResult(object, "getUniqueId", new Object[0]);
        if (!(object2 instanceof UUID)) {
            return false;
        }
        UUID uUID = (UUID)object2;
        for (Object object3 : ACTIVE.values()) {
            Object object4;
            if (object3 == null || !uUID.equals(object4 = PetSystem169.safeCallResult(object3, "getUniqueId", new Object[0]))) continue;
            return true;
        }
        return false;
    }

    private static void selectPet(Object object, String string, boolean bl) throws Exception {
        if (!TYPES.contains(string)) {
            return;
        }
        UUID uUID = (UUID)PetSystem169.call(object, "getUniqueId", new Object[0]);
        SELECTED.put(uUID, string);
        PetSystem169.saveSelections();
        PetSystem169.spawnPet(object, string, bl);
    }

    private static void spawnPet(Object object, String string, boolean bl) throws Exception {
        UUID uUID = (UUID)PetSystem169.call(object, "getUniqueId", new Object[0]);
        PetSystem169.removePet(uUID);
        Object object2 = PetSystem169.call(object, "getLocation", new Object[0]);
        Object object3 = PetSystem169.call(object2, "getWorld", new Object[0]);
        Class<?> clazz = Class.forName("org.bukkit.entity.EntityType", true, cl);
        Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), string);
        Object object4 = PetSystem169.call(object3, "spawnEntity", object2, enum_);
        if (object4 == null) {
            if (bl) {
                PetSystem169.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe pet kon hier niet gespawned worden.");
            }
            return;
        }
        String string2 = String.valueOf(PetSystem169.call(object, "getName", new Object[0]));
        PetSystem169.safeCall(object4, "setCustomName", "\u00a7b" + string2 + "\u00a77's Pet");
        PetSystem169.safeCall(object4, "setCustomNameVisible", true);
        PetSystem169.safeCall(object4, "setInvulnerable", true);
        PetSystem169.safeCall(object4, "setPersistent", false);
        PetSystem169.safeCall(object4, "setSilent", false);
        PetSystem169.safeCall(object4, "setCollidable", false);
        PetSystem169.safeCall(object4, "setRemoveWhenFarAway", false);
        PetSystem169.safeCall(object4, "setCanPickupItems", false);
        PetSystem169.safeCall(object4, "setAI", true);
        PetSystem169.safeCall(object4, "setAdult", new Object[0]);
        PetSystem169.safeCall(object4, "setTamed", true);
        PetSystem169.safeCall(object4, "setOwner", object);
        PetSystem169.safeCall(object4, "setSitting", false);
        PetSystem169.safeCall(object4, "addScoreboardTag", "onzesmp_pet");
        PetSystem169.safeCall(object4, "setGravity", !string.equals("ALLAY") && !string.equals("PARROT"));
        ACTIVE.put(uUID, object4);
        if (bl) {
            PetSystem169.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fJe hebt \u00a7b" + PetSystem169.pretty(string) + " \u00a7fgekozen. Hij volgt je nu!");
        }
    }

    private static void tickPets() {
        try {
            Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, cl);
            Method method = clazz.getMethod("getPlayer", UUID.class);
            for (Map.Entry<UUID, String> entry : new ArrayList<Map.Entry<UUID, String>>(SELECTED.entrySet())) {
                double d;
                double d2;
                UUID uUID = entry.getKey();
                Object object = method.invoke(null, uUID);
                if (object == null || !PetSystem169.bool(PetSystem169.safeCallResult(object, "isOnline", new Object[0]))) {
                    PetSystem169.removePet(uUID);
                    continue;
                }
                Object object2 = ACTIVE.get(uUID);
                if (object2 == null || !PetSystem169.bool(PetSystem169.safeCallResult(object2, "isValid", new Object[0])) || PetSystem169.bool(PetSystem169.safeCallResult(object2, "isDead", new Object[0]))) {
                    try {
                        PetSystem169.spawnPet(object, entry.getValue(), false);
                    }
                    catch (Throwable throwable) {}
                    continue;
                }
                PetSystem169.safeCall(object2, "setFireTicks", 0);
                PetSystem169.safeCall(object2, "setFallDistance", Float.valueOf(0.0f));
                Object object3 = PetSystem169.call(object, "getLocation", new Object[0]);
                Object object4 = PetSystem169.call(object2, "getLocation", new Object[0]);
                Object object5 = PetSystem169.call(object3, "getWorld", new Object[0]);
                Object object6 = PetSystem169.call(object4, "getWorld", new Object[0]);
                if (!Objects.equals(object5, object6)) {
                    PetSystem169.call(object2, "teleport", object3);
                    continue;
                }
                double d3 = PetSystem169.num(PetSystem169.call(object3, "getX", new Object[0])) - PetSystem169.num(PetSystem169.call(object4, "getX", new Object[0]));
                double d4 = d3 * d3 + (d2 = PetSystem169.num(PetSystem169.call(object3, "getY", new Object[0])) - PetSystem169.num(PetSystem169.call(object4, "getY", new Object[0]))) * d2 + (d = PetSystem169.num(PetSystem169.call(object3, "getZ", new Object[0])) - PetSystem169.num(PetSystem169.call(object4, "getZ", new Object[0]))) * d;
                if (d4 > 400.0 || Math.abs(d2) > 12.0) {
                    PetSystem169.call(object2, "teleport", object3);
                    continue;
                }
                if (d4 > 4.0) {
                    Object object7;
                    boolean bl = false;
                    Object object8 = PetSystem169.safeCallResult(object2, "getPathfinder", new Object[0]);
                    if (object8 != null) {
                        object7 = PetSystem169.safeCallResult(object8, "moveTo", object3, 1.15);
                        boolean bl2 = bl = !(object7 instanceof Boolean) || Boolean.TRUE.equals(object7);
                    }
                    if (bl) continue;
                    object7 = Class.forName("org.bukkit.util.Vector", true, cl);
                    double d5 = Math.sqrt(d3 * d3 + d * d);
                    double d6 = d5 > 1.0E-4 ? 0.22 / d5 : 0.0;
                    double d7 = Math.max(-0.12, Math.min(0.2, d2 * 0.12));
                    Object t = ((Class)object7).getConstructor(Double.TYPE, Double.TYPE, Double.TYPE).newInstance(d3 * d6, d7, d * d6);
                    PetSystem169.call(object2, "setVelocity", t);
                    continue;
                }
                Object object9 = PetSystem169.safeCallResult(object2, "getPathfinder", new Object[0]);
                if (object9 == null) continue;
                PetSystem169.safeCall(object9, "stopPathfinding", new Object[0]);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void removePet(UUID uUID) {
        Object object = ACTIVE.remove(uUID);
        if (object != null) {
            PetSystem169.safeCall(object, "remove", new Object[0]);
        }
    }

    private static void loadSelections() {
        if (dataFile == null || !dataFile.isFile()) {
            return;
        }
        Properties properties = new Properties();
        try (FileInputStream fileInputStream = new FileInputStream(dataFile);){
            properties.load(fileInputStream);
            for (String string : properties.stringPropertyNames()) {
                try {
                    UUID uUID = UUID.fromString(string);
                    String string2 = properties.getProperty(string, "").toUpperCase(Locale.ROOT);
                    if (!TYPES.contains(string2)) continue;
                    SELECTED.put(uUID, string2);
                }
                catch (IllegalArgumentException illegalArgumentException) {}
            }
        }
        catch (IOException iOException) {
            PetSystem169.warn("pets.properties kon niet worden gelezen: " + iOException.getMessage());
        }
    }

    private static synchronized void saveSelections() {
        if (dataFile == null) {
            return;
        }
        try {
            File file = dataFile.getParentFile();
            if (file != null) {
                file.mkdirs();
            }
            Properties properties = new Properties();
            for (Map.Entry<UUID, String> entry : SELECTED.entrySet()) {
                properties.setProperty(entry.getKey().toString(), entry.getValue());
            }
            try (FileOutputStream fileOutputStream = new FileOutputStream(dataFile);){
                properties.store(fileOutputStream, "OnzeSMP cosmetic pets");
            }
        }
        catch (IOException iOException) {
            PetSystem169.warn("pets.properties kon niet worden opgeslagen: " + iOException.getMessage());
        }
    }

    private static void registerEvent(String string, String string2, EventHandler eventHandler) throws Exception {
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, cl);
        Object object2 = clazz.getMethod("getPluginManager", new Class[0]).invoke(null, new Object[0]);
        Class<?> clazz2 = Class.forName("org.bukkit.event.Listener", true, cl);
        Class<?> clazz3 = Class.forName("org.bukkit.plugin.EventExecutor", true, cl);
        Class<?> clazz4 = Class.forName(string, true, cl);
        Class<?> clazz5 = Class.forName("org.bukkit.event.EventPriority", true, cl);
        Class<?> clazz6 = Class.forName("org.bukkit.plugin.Plugin", true, cl);
        Enum enum_ = Enum.valueOf(clazz5.asSubclass(Enum.class), string2);
        Object object3 = Proxy.newProxyInstance(cl, new Class[]{clazz2}, (object, method, objectArray) -> PetSystem169.defaultValue(method.getReturnType()));
        Object object4 = Proxy.newProxyInstance(cl, new Class[]{clazz3}, (object, method, objectArray) -> {
            if ("execute".equals(method.getName()) && objectArray != null && objectArray.length >= 2) {
                try {
                    eventHandler.handle(objectArray[1]);
                }
                catch (Throwable throwable) {
                    PetSystem169.warn("Pet event fout: " + PetSystem169.rootMessage(throwable));
                }
            }
            return null;
        });
        Method method2 = object2.getClass().getMethod("registerEvent", Class.class, clazz2, clazz5, clazz3, clazz6, Boolean.TYPE);
        method2.invoke(object2, clazz4, object3, enum_, object4, plugin, false);
    }

    private static void scheduleRepeating(Runnable runnable, long l, long l2) throws Exception {
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, cl);
        Object object = clazz.getMethod("getScheduler", new Class[0]).invoke(null, new Object[0]);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.Plugin", true, cl);
        Method method = object.getClass().getMethod("runTaskTimer", clazz2, Runnable.class, Long.TYPE, Long.TYPE);
        method.invoke(object, plugin, runnable, l, l2);
    }

    private static String pretty(String string) {
        return switch (string) {
            case "WOLF" -> "Wolf";
            case "CAT" -> "Kat";
            case "FOX" -> "Vos";
            case "PARROT" -> "Papegaai";
            case "ALLAY" -> "Allay";
            default -> string;
        };
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            PetSystem169.call(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void log(String string) {
        try {
            PetSystem169.call(PetSystem169.call(plugin, "getLogger", new Object[0]), "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void warn(String string) {
        try {
            PetSystem169.call(PetSystem169.call(plugin, "getLogger", new Object[0]), "warning", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static double num(Object object) {
        double d;
        if (object instanceof Number) {
            Number number = (Number)object;
            d = number.doubleValue();
        } else {
            d = 0.0;
        }
        return d;
    }

    private static boolean bool(Object object) {
        return Boolean.TRUE.equals(object);
    }

    private static Object defaultValue(Class<?> clazz) {
        if (clazz == Boolean.TYPE) {
            return false;
        }
        if (clazz == Byte.TYPE) {
            return (byte)0;
        }
        if (clazz == Short.TYPE) {
            return (short)0;
        }
        if (clazz == Integer.TYPE) {
            return 0;
        }
        if (clazz == Long.TYPE) {
            return 0L;
        }
        if (clazz == Float.TYPE) {
            return Float.valueOf(0.0f);
        }
        if (clazz == Double.TYPE) {
            return 0.0;
        }
        if (clazz == Character.TYPE) {
            return Character.valueOf('\u0000');
        }
        return null;
    }

    private static Object safeCallResult(Object object, String string, Object ... objectArray) {
        try {
            return PetSystem169.call(object, string, objectArray);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static void safeCall(Object object, String string, Object ... objectArray) {
        try {
            PetSystem169.call(object, string, objectArray);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object call(Object object, String string, Object ... objectArray) throws Exception {
        if (object == null) {
            throw new NullPointerException("target");
        }
        Method method = PetSystem169.findPublicApiMethod(object.getClass(), string, objectArray, new HashSet());
        if (method == null) {
            for (Method method2 : object.getClass().getMethods()) {
                if (!PetSystem169.matches(method2, string, objectArray)) continue;
                if (Modifier.isPublic(method2.getDeclaringClass().getModifiers())) {
                    method = method2;
                    break;
                }
                if (method != null) continue;
                method = method2;
            }
        }
        if (method == null) {
            throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
        }
        try {
            if (!method.canAccess(object)) {
                method.trySetAccessible();
            }
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            Throwable throwable = invocationTargetException.getCause();
            if (throwable instanceof Exception) {
                Exception exception = (Exception)throwable;
                throw exception;
            }
            if (throwable instanceof Error) {
                Error error = (Error)throwable;
                throw error;
            }
            throw invocationTargetException;
        }
    }

    private static Method findPublicApiMethod(Class<?> clazz, String string, Object[] objectArray, Set<Class<?>> set) {
        if (clazz == null || !set.add(clazz)) {
            return null;
        }
        if (Modifier.isPublic(clazz.getModifiers())) {
            for (Method genericDeclaration : clazz.getMethods()) {
                if (!PetSystem169.matches((Method)genericDeclaration, string, objectArray) || !Modifier.isPublic(((Method)genericDeclaration).getDeclaringClass().getModifiers())) continue;
                return genericDeclaration;
            }
        }
        for (Class<?> genericDeclaration : clazz.getInterfaces()) {
            Method method = PetSystem169.findPublicApiMethod(genericDeclaration, string, objectArray, set);
            if (method == null) continue;
            return method;
        }
        return PetSystem169.findPublicApiMethod(clazz.getSuperclass(), string, objectArray, set);
    }

    private static boolean matches(Method method, String string, Object[] objectArray) {
        if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length) {
            return false;
        }
        Class<?>[] classArray = method.getParameterTypes();
        for (int i = 0; i < classArray.length; ++i) {
            if (PetSystem169.compatible(classArray[i], objectArray[i])) continue;
            return false;
        }
        return true;
    }

    private static boolean compatible(Class<?> clazz, Object object) {
        if (object == null) {
            return !clazz.isPrimitive();
        }
        if (clazz.isInstance(object)) {
            return true;
        }
        if (!clazz.isPrimitive()) {
            return false;
        }
        return clazz == Boolean.TYPE && object instanceof Boolean || clazz == Byte.TYPE && object instanceof Byte || clazz == Short.TYPE && object instanceof Short || clazz == Integer.TYPE && object instanceof Integer || clazz == Long.TYPE && object instanceof Long || clazz == Float.TYPE && object instanceof Float || clazz == Double.TYPE && object instanceof Double || clazz == Character.TYPE && object instanceof Character;
    }

    private static String rootMessage(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        String string = throwable2.getMessage();
        return throwable2.getClass().getSimpleName() + (String)(string == null ? "" : ": " + string);
    }

    private static interface EventHandler {
        public void handle(Object var1) throws Exception;
    }
}

