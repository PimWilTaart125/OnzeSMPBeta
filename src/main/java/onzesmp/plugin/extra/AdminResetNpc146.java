/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;
import onzesmp.plugin.update.Theme196;

public final class AdminResetNpc146 {
    private static Object plugin;
    private static Object oldNpcExecutor;
    private static Object oldNpcTab;
    private static final List<Object> KEEP;
    private static final Set<String> PENDING_INV;
    private static File pendingFile;

    private AdminResetNpc146() {
    }

    public static synchronized void init(Object object) {
        if (plugin != null || object == null) {
            return;
        }
        plugin = object;
        try {
            File file = (File)AdminResetNpc146.invoke0(plugin, "getDataFolder");
            if (file != null) {
                file.mkdirs();
                pendingFile = new File(file, "pending-inventory-wipe.txt");
                AdminResetNpc146.loadPending();
            }
        }
        catch (Throwable throwable) {
            AdminResetNpc146.log("Kon pending inventory-wipes niet laden: " + AdminResetNpc146.root(throwable), true);
        }
        try {
            AdminResetNpc146.hookClearPlayerData();
        }
        catch (Throwable throwable) {
            AdminResetNpc146.log("/clearplayerdata hook mislukt: " + AdminResetNpc146.root(throwable), true);
        }
        try {
            AdminResetNpc146.wrapNpc();
        }
        catch (Throwable throwable) {
            AdminResetNpc146.log("NPC removeall hook mislukt: " + AdminResetNpc146.root(throwable), true);
        }
        try {
            AdminResetNpc146.registerJoinEvent();
        }
        catch (Throwable throwable) {
            AdminResetNpc146.log("Inventory-wipe join listener mislukt: " + AdminResetNpc146.root(throwable), true);
        }
        try {
            AdminResetNpc146.cleanupOrphanNpcEntities();
        }
        catch (Throwable throwable) {
            AdminResetNpc146.log("NPC orphan cleanup mislukt: " + AdminResetNpc146.root(throwable), true);
        }
        AdminResetNpc146.log("Admin data reset, NPC cleanup en pending inventory wipe geladen.", false);
    }

    private static void hookClearPlayerData() throws Throwable {
        Object object2 = AdminResetNpc146.getCommand("clearplayerdata");
        if (object2 == null) {
            return;
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> {
            if (!method.getName().equals("onCommand")) {
                return AdminResetNpc146.defaultValue(method.getReturnType());
            }
            Object object2b = objectArray[0];
            String[] stringArray = (String[])objectArray[3];
            if (stringArray.length != 1 || !"all".equalsIgnoreCase(stringArray[0])) {
                AdminResetNpc146.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fGebruik \u00a7e/clearplayerdata all\u00a7f.");
                return true;
            }
            try {
                AdminResetNpc146.clearAllPlayerData(object2b);
            }
            catch (Throwable throwable) {
                AdminResetNpc146.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7cPlayerdata reset mislukt: \u00a77" + AdminResetNpc146.root(throwable));
                AdminResetNpc146.log("/clearplayerdata all fout: " + AdminResetNpc146.root(throwable), true);
            }
            return true;
        });
        KEEP.add(object3);
        AdminResetNpc146.invokeTyped(object2, "setExecutor", clazz, object3);
    }

    private static void wrapNpc() throws Throwable {
        Object object2 = AdminResetNpc146.getCommand("npc");
        if (object2 == null) {
            return;
        }
        oldNpcExecutor = AdminResetNpc146.invoke0(object2, "getExecutor");
        oldNpcTab = AdminResetNpc146.invoke0(object2, "getTabCompleter");
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, (object, method, objectArray) -> {
            if (method.getName().equals("onCommand")) {
                Object object2b = objectArray[0];
                String[] stringArray = (String[])objectArray[3];
                if (stringArray.length >= 1 && ("removeall".equalsIgnoreCase(stringArray[0]) || "clearall".equalsIgnoreCase(stringArray[0]))) {
                    AdminResetNpc146.removeAllNpcs(object2b);
                    return true;
                }
                return AdminResetNpc146.invokeOld(oldNpcExecutor, "onCommand", objectArray);
            }
            if (method.getName().equals("onTabComplete")) {
                String[] stringArray = (String[])objectArray[3];
                if (stringArray.length == 1) {
                    Object object3b;
                    ArrayList<String> arrayList = new ArrayList<String>();
                    Object object4 = AdminResetNpc146.invokeOld(oldNpcTab, "onTabComplete", objectArray);
                    if (object4 instanceof Collection) {
                        object3b = (Collection)object4;
                        Iterator iterator = ((Collection)object3b).iterator();
                        while (iterator.hasNext()) {
                            Object e = iterator.next();
                            arrayList.add(String.valueOf(e));
                        }
                    }
                    if ("removeall".startsWith((String)(object3b = stringArray[0].toLowerCase(Locale.ROOT))) && !arrayList.contains("removeall")) {
                        arrayList.add("removeall");
                    }
                    return arrayList;
                }
                return AdminResetNpc146.invokeOld(oldNpcTab, "onTabComplete", objectArray);
            }
            return AdminResetNpc146.defaultValue(method.getReturnType());
        });
        KEEP.add(object3);
        AdminResetNpc146.invokeTyped(object2, "setExecutor", clazz, object3);
        AdminResetNpc146.invokeTyped(object2, "setTabCompleter", clazz2, object3);
    }

    private static void removeAllNpcs(Object object) throws Throwable {
        int n = AdminResetNpc146.removeTaggedNpcEntities(null);
        if (oldNpcExecutor != null) {
            Object object2;
            Object object3;
            Object object4;
            Field field = AdminResetNpc146.field(oldNpcExecutor.getClass(), "npcs");
            if (field != null) {
                field.setAccessible(true);
                object4 = field.get(oldNpcExecutor);
                if (object4 instanceof Map) {
                    object3 = (Map)object4;
                    ((Map)object3).clear();
                }
            }
            if ((object4 = AdminResetNpc146.field(oldNpcExecutor.getClass(), "selectedNpc")) != null) {
                ((Field)object4).setAccessible(true);
                object3 = ((Field)object4).get(oldNpcExecutor);
                if (object3 instanceof Map) {
                    object2 = (Map)object3;
                    ((Map)object2).clear();
                }
            }
            if ((object3 = AdminResetNpc146.method(oldNpcExecutor.getClass(), "saveNpcs", 0)) != null) {
                ((Method)object3).setAccessible(true);
                ((Method)object3).invoke(oldNpcExecutor, new Object[0]);
            } else {
                object2 = (File)AdminResetNpc146.invoke0(plugin, "getDataFolder");
                if (object2 != null) {
                    Files.writeString(new File((File)object2, "npcs.properties").toPath(), (CharSequence)"# OnzeSMP NPCs\n", StandardCharsets.UTF_8, new OpenOption[0]);
                }
            }
        }
        AdminResetNpc146.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7aAlle OnzeSMP NPC's zijn permanent verwijderd. \u00a77(" + n + " entities opgeruimd)");
    }

    private static void cleanupOrphanNpcEntities() throws Throwable {
        File file;
        HashSet<String> hashSet = new HashSet<String>();
        File file2 = (File)AdminResetNpc146.invoke0(plugin, "getDataFolder");
        File file3 = file = file2 == null ? null : new File(file2, "npcs.properties");
        if (file != null && file.isFile()) {
            Properties properties = new Properties();
            try (InputStreamReader inputStreamReader = new InputStreamReader((InputStream)new FileInputStream(file), StandardCharsets.UTF_8);){
                properties.load(inputStreamReader);
            }
            for (String string : properties.stringPropertyNames()) {
                String string2;
                if (!string.startsWith("npc.") || !string.endsWith(".id") || (string2 = properties.getProperty(string)) == null || string2.isBlank()) continue;
                hashSet.add(string2.toLowerCase(Locale.ROOT));
            }
        }
        AdminResetNpc146.removeTaggedNpcEntities(hashSet);
    }

    private static int removeTaggedNpcEntities(Set<String> set) throws Throwable {
        int n = 0;
        Object object = AdminResetNpc146.invokeStatic("org.bukkit.Bukkit", "getWorlds", new Object[0]);
        if (!(object instanceof Iterable)) {
            return 0;
        }
        Iterable iterable = (Iterable)object;
        for (Object t : iterable) {
            Object object2 = AdminResetNpc146.invoke0(t, "getEntities");
            if (!(object2 instanceof Iterable)) continue;
            Iterable iterable2 = (Iterable)object2;
            for (Object t2 : iterable2) {
                Object object3 = AdminResetNpc146.invoke0(t2, "getScoreboardTags");
                if (!(object3 instanceof Iterable)) continue;
                Iterable iterable3 = (Iterable)object3;
                String string = null;
                for (Object t3 : iterable3) {
                    String string2 = String.valueOf(t3);
                    if (!string2.startsWith("onzesmp_npc:")) continue;
                    string = string2.substring("onzesmp_npc:".length()).toLowerCase(Locale.ROOT);
                    break;
                }
                if (string == null || set != null && set.contains(string)) continue;
                AdminResetNpc146.invoke0(t2, "remove");
                ++n;
            }
        }
        return n;
    }

    private static void clearAllPlayerData(Object object) throws Throwable {
        Object object222;
        File file = (File)AdminResetNpc146.invoke0(plugin, "getDataFolder");
        if (file == null) {
            throw new IllegalStateException("plugin datafolder ontbreekt");
        }
        file.mkdirs();
        File file2 = new File(file, "Player data");
        File file3 = new File(file, "economy.yml");
        Path path = new File(new File(file, "backups"), "playerdata-reset-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))).toPath();
        Files.createDirectories(path, new FileAttribute[0]);
        if (file3.isFile()) {
            Files.copy(file3.toPath(), path.resolve("economy.yml"), StandardCopyOption.REPLACE_EXISTING);
        }
        if (file2.isDirectory()) {
            AdminResetNpc146.copyTree(file2.toPath(), path.resolve("Player data"));
        }
        Object[] objectArray = AdminResetNpc146.offlinePlayers();
        Collection<?> collection = AdminResetNpc146.onlinePlayers();
        HashSet<String> hashSet = new HashSet<String>();
        for (Object object222b : collection) {
            hashSet.add(AdminResetNpc146.uuid(object222b));
        }
        Object object3 = AdminResetNpc146.pluginField("playerDataManager");
        if (object3 != null) {
            try {
                AdminResetNpc146.invoke0(object3, "saveAllOnline");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        AdminResetNpc146.deleteChildren(file2.toPath());
        if (object3 != null) {
            AdminResetNpc146.clearMapField(object3, "cache");
            AdminResetNpc146.clearMapField(object3, "sessionStartedAt");
        }
        Files.writeString(file3.toPath(), (CharSequence)"accounts: {}\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        object222 = AdminResetNpc146.pluginField("economyManager");
        if (object222 != null) {
            try {
                AdminResetNpc146.invoke0(object222, "reload");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            Method method = AdminResetNpc146.compatible(object222.getClass(), "setMoney", 2);
            Method method2 = AdminResetNpc146.compatible(object222.getClass(), "setGems", 2);
            for (Object object4 : objectArray) {
                if (method != null) {
                    method.setAccessible(true);
                    method.invoke(object222, object4, 0.0);
                }
                if (method2 == null) continue;
                method2.setAccessible(true);
                method2.invoke(object222, object4, 0L);
            }
        }
        PENDING_INV.clear();
        for (Object object5 : objectArray) {
            String string = AdminResetNpc146.uuid(object5);
            if (string == null || string.isBlank() || hashSet.contains(string)) continue;
            PENDING_INV.add(string);
        }
        int n = 0;
        for (Object obj : collection) {
            AdminResetNpc146.clearInventory(obj);
            ++n;
            if (object3 == null) continue;
            try {
                AdminResetNpc146.invokeCompatible(object3, "handleJoin", obj);
            }
            catch (Throwable throwable) {}
        }
        AdminResetNpc146.savePending();
        AdminResetNpc146.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7aALLE playerdata is gereset.");
        AdminResetNpc146.send(object, "\u00a77Money: \u00a7f0 \u00a78\u2022 \u00a77Gems: \u00a7f0 \u00a78\u2022 \u00a77Playtime: \u00a7f0");
        AdminResetNpc146.send(object, "\u00a77Inventories direct gewist: \u00a7f" + n + " \u00a78\u2022 \u00a77offline pending: \u00a7f" + PENDING_INV.size());
        AdminResetNpc146.send(object, "\u00a77Backup: \u00a7f" + String.valueOf(path.toAbsolutePath()));
        AdminResetNpc146.log("/clearplayerdata all uitgevoerd. Offline inventory wipes pending=" + PENDING_INV.size(), true);
    }

    private static void registerJoinEvent() throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz3 = Class.forName("org.bukkit.event.player.PlayerJoinEvent", true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Object obj = Enum.valueOf((Class)clazz4, "NORMAL");
        Object object2 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> AdminResetNpc146.defaultValue(method.getReturnType()));
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length == 2 && clazz3.isInstance(objectArray[1])) {
                Object object2b = AdminResetNpc146.invoke0(objectArray[1], "getPlayer");
                String string = AdminResetNpc146.uuid(object2b);
                Set<String> set = PENDING_INV;
                synchronized (set) {
                    if (string != null && PENDING_INV.remove(string)) {
                        AdminResetNpc146.clearInventory(object2b);
                        AdminResetNpc146.savePending();
                        AdminResetNpc146.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fJe inventory is gereset als onderdeel van de server playerdata reset.");
                    }
                }
            }
            return null;
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = AdminResetNpc146.invoke0(AdminResetNpc146.invoke0(plugin, "getServer"), "getPluginManager");
        Class<?> clazz5 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
        Method method2 = null;
        for (Method method3 : object4.getClass().getMethods()) {
            if (!method3.getName().equals("registerEvent") || method3.getParameterCount() != 6) continue;
            method2 = method3;
            break;
        }
        if (method2 == null) {
            throw new NoSuchMethodException("registerEvent");
        }
        method2.invoke(object4, clazz3, object2, obj, object3, plugin, false);
    }

    private static void clearInventory(Object object) throws Throwable {
        Object object2 = AdminResetNpc146.invoke0(object, "getInventory");
        if (object2 != null) {
            AdminResetNpc146.invoke0(object2, "clear");
            for (String string : List.of("setHelmet", "setChestplate", "setLeggings", "setBoots", "setItemInOffHand")) {
                try {
                    AdminResetNpc146.invokeCompatible(object2, string, new Object[]{null});
                }
                catch (Throwable throwable) {}
            }
        }
        try {
            Object iterator = AdminResetNpc146.invoke0(object, "getEnderChest");
            if (iterator != null) {
                AdminResetNpc146.invoke0(iterator, "clear");
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            AdminResetNpc146.invoke0(object, "updateInventory");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void copyTree(Path path, Path path2) throws IOException {
        if (!Files.exists(path, new LinkOption[0])) {
            return;
        }
        Files.walk(path, new FileVisitOption[0]).forEach(path3 -> {
            try {
                Path path4 = path.relativize((Path)path3);
                Path path5 = path2.resolve(path4);
                if (Files.isDirectory(path3, new LinkOption[0])) {
                    Files.createDirectories(path5, new FileAttribute[0]);
                } else {
                    Files.createDirectories(path5.getParent(), new FileAttribute[0]);
                    Files.copy(path3, path5, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            catch (IOException iOException) {
                throw new UncheckedIOException(iOException);
            }
        });
    }

    private static void deleteChildren(Path path3) throws IOException {
        if (!Files.exists(path3, new LinkOption[0])) {
            Files.createDirectories(path3, new FileAttribute[0]);
            return;
        }
        try (Stream<Path> stream = Files.walk(path3, new FileVisitOption[0]);){
            stream.sorted(Comparator.reverseOrder()).filter(path2 -> !path2.equals(path3)).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                }
                catch (IOException iOException) {
                    throw new UncheckedIOException(iOException);
                }
            });
        }
    }

    private static Object pluginField(String string) throws Throwable {
        Field field = AdminResetNpc146.field(plugin.getClass(), string);
        if (field == null) {
            return null;
        }
        field.setAccessible(true);
        return field.get(plugin);
    }

    private static void clearMapField(Object object, String string) throws Throwable {
        Field field = AdminResetNpc146.field(object.getClass(), string);
        if (field != null) {
            field.setAccessible(true);
            Object object2 = field.get(object);
            if (object2 instanceof Map) {
                Map map = (Map)object2;
                map.clear();
            }
        }
    }

    private static Field field(Class<?> clazz, String string) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                return clazz2.getDeclaredField(string);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        return null;
    }

    private static Method method(Class<?> clazz, String string, int n) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            for (Method method : clazz2.getDeclaredMethods()) {
                if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
                return method;
            }
        }
        return null;
    }

    private static Method compatible(Class<?> clazz, String string, int n) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            return method;
        }
        Method method = AdminResetNpc146.method(clazz, string, n);
        return method;
    }

    private static Object invokeOld(Object object, String string, Object[] objectArray) throws Throwable {
        if (object == null) {
            return string.equals("onCommand") ? Boolean.TRUE : List.of();
        }
        Method method = AdminResetNpc146.method(object.getClass(), string, objectArray.length);
        if (method == null) {
            throw new NoSuchMethodException(string);
        }
        method.setAccessible(true);
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object getCommand(String string) throws Throwable {
        return AdminResetNpc146.invokeCompatible(plugin, "getCommand", string);
    }

    private static Object invoke0(Object object, String string) throws Throwable {
        return AdminResetNpc146.invokeCompatible(object, string, new Object[0]);
    }

    private static Object invokeCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        if (object == null) {
            throw new NullPointerException(string);
        }
        Method[] object2 = object.getClass().getMethods();
        int n = object2.length;
        for (int i = 0; i < n; ++i) {
            Method method = object2[i];
            if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !AdminResetNpc146.fits(method.getParameterTypes(), objectArray)) continue;
            try {
                return method.invoke(object, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            for (Method method : clazz.getDeclaredMethods()) {
                if (!method.getName().equals(string) || method.getParameterCount() != objectArray.length || !AdminResetNpc146.fits(method.getParameterTypes(), objectArray)) continue;
                method.setAccessible(true);
                try {
                    return method.invoke(object, objectArray);
                }
                catch (InvocationTargetException invocationTargetException) {
                    throw invocationTargetException.getCause();
                }
            }
        }
        throw new NoSuchMethodException(string);
    }

    private static void invokeTyped(Object object, String string, Class<?> clazz, Object object2) throws Throwable {
        Method method = object.getClass().getMethod(string, clazz);
        method.invoke(object, object2);
    }

    private static boolean fits(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = AdminResetNpc146.wrap(classArray[i])).isInstance(objectArray[i]))) continue;
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static Object invokeStatic(String string, String string2, Object ... objectArray) throws Throwable {
        Class<?> clazz = Class.forName(string, true, plugin.getClass().getClassLoader());
        for (Method method : clazz.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals(string2) || method.getParameterCount() != objectArray.length || !AdminResetNpc146.fits(method.getParameterTypes(), objectArray)) continue;
            return method.invoke(null, objectArray);
        }
        throw new NoSuchMethodException(string + "." + string2);
    }

    private static Object[] offlinePlayers() throws Throwable {
        Object[] objectArray;
        Object object = AdminResetNpc146.invokeStatic("org.bukkit.Bukkit", "getOfflinePlayers", new Object[0]);
        if (object instanceof Object[]) {
            Object[] objectArray2 = (Object[])object;
            objectArray = objectArray2;
        } else {
            objectArray = new Object[]{};
        }
        return objectArray;
    }

    private static Collection<?> onlinePlayers() throws Throwable {
        Collection collection;
        Object object = AdminResetNpc146.invokeStatic("org.bukkit.Bukkit", "getOnlinePlayers", new Object[0]);
        if (object instanceof Collection) {
            Collection collection2 = (Collection)object;
            collection = collection2;
        } else {
            collection = List.of();
        }
        return collection;
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(AdminResetNpc146.invoke0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            AdminResetNpc146.invokeCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = AdminResetNpc146.invoke0(plugin, "getLogger");
            AdminResetNpc146.invokeCompatible(object, bl ? "warning" : "info", "[OnzeSMP 1.13.16] " + string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object defaultValue(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return null;
        }
        if (clazz == Boolean.TYPE) {
            return false;
        }
        if (clazz == Character.TYPE) {
            return Character.valueOf('\u0000');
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
        return null;
    }

    private static String root(Throwable throwable) {
        Object object;
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)(object = (InvocationTargetException)throwable)).getCause() != null) {
            throwable = ((InvocationTargetException)object).getCause();
        }
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        object = throwable.getMessage();
        return throwable.getClass().getSimpleName() + (String)(object == null ? "" : ": " + (String)object);
    }

    private static void loadPending() throws IOException {
        PENDING_INV.clear();
        if (pendingFile != null && pendingFile.isFile()) {
            for (String string : Files.readAllLines(pendingFile.toPath(), StandardCharsets.UTF_8)) {
                if ((string = string.trim()).isEmpty() || string.startsWith("#")) continue;
                PENDING_INV.add(string);
            }
        }
    }

    private static void savePending() {
        if (pendingFile == null) {
            return;
        }
        try {
            pendingFile.getParentFile().mkdirs();
            ArrayList<String> arrayList = new ArrayList<String>();
            arrayList.add("# UUIDs whose inventory + ender chest must be wiped on next join");
            arrayList.addAll(PENDING_INV);
            Files.write(pendingFile.toPath(), arrayList, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        }
        catch (IOException iOException) {
            AdminResetNpc146.log("pending inventory file opslaan mislukt: " + iOException.getMessage(), true);
        }
    }

    static {
        KEEP = new ArrayList<Object>();
        PENDING_INV = new LinkedHashSet<String>();
    }
}

