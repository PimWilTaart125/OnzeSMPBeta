package onzesmp.feature.bounty;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import onzesmp.feature.sellconfirm.SellGuard230;

public final class FeaturePatch230 {
    private static volatile boolean initialized;

    private FeaturePatch230() {}

    public static synchronized void install(Object plugin) {
        if (initialized) return;
        initialized = true;
        installTags(plugin);
        try {
            Bounty230.install(plugin);
        } catch (Throwable error) {
            log(plugin, "Bounty kon niet worden gestart", error);
        }
        try {
            SellGuard230.install(plugin);
        } catch (Throwable error) {
            log(plugin, "Sell-beveiliging kon niet worden gestart", error);
        }
        try {
            Object logger = call(plugin, "getLogger");
            call(
                    logger,
                    "info",
                    "Patch 230 geladen: resourcepack-Hamster/Binky-tags in chat, staff tag give, bounty, sell-confirmatie en NPC-deduplicatie.");
        } catch (Throwable ignored) {
        }
    }

    private static void installTags(Object plugin) {
        try {
            ensureTags();
            hookTagsCommand(plugin);
        } catch (Throwable error) {
            log(plugin, "Tag-uitbreiding kon niet worden gestart", error);
        }
    }

    @SuppressWarnings("unchecked")
    private static void ensureTags() throws Exception {
        Class<?> owner = Class.forName("onzesmp.plugin.extra.SurvivalPlus148");
        Field field = owner.getDeclaredField("TAGS");
        field.setAccessible(true);
        Map<String, Object> tags = (Map<String, Object>) field.get(null);
        Class<?> tagClass = Class.forName("onzesmp.plugin.extra.SurvivalPlus148$Tag");
        Constructor<?> ctor = tagClass.getDeclaredConstructor(
                String.class, String.class, String.class, String.class, String.class, long.class);
        ctor.setAccessible(true);
        tags.putIfAbsent(
                "hamster", ctor.newInstance("hamster", "Hamster", "\u00a7d", "Door staff gegeven", "staff", 0L));
        tags.putIfAbsent("binky", ctor.newInstance("binky", "Binky", "\u00a79", "Door staff gegeven", "staff", 0L));
    }

    private static void hookTagsCommand(Object plugin) throws Exception {
        Object command = call(plugin, "getCommand", "tags");
        if (command == null) throw new IllegalStateException("Command 'tags' ontbreekt.");
        Object oldExecutor = call(command, "getExecutor");
        Class<?> executorType = Class.forName("org.bukkit.command.CommandExecutor");
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, args);
            if (!method.getName().equals("onCommand") || args == null || args.length != 4) return null;
            String[] commandArgs = (String[]) args[3];
            if (commandArgs != null && commandArgs.length > 0 && commandArgs[0].equalsIgnoreCase("give")) {
                return giveTag(plugin, args[0], commandArgs);
            }
            return oldExecutor == null ? Boolean.TRUE : call(oldExecutor, "onCommand", args);
        };
        Object executor = Proxy.newProxyInstance(executorType.getClassLoader(), new Class<?>[] {executorType}, handler);
        call(command, "setExecutor", executor);
    }

    private static boolean giveTag(Object plugin, Object sender, String[] args) throws Exception {
        if (!Boolean.TRUE.equals(call(sender, "hasPermission", "onzesmp.tags.admin"))) {
            message(sender, "\u00a7cAlleen staff mag tags uitdelen.");
            return true;
        }
        if (args.length != 3) {
            message(sender, "\u00a7eGebruik: /tag give <speler> <hamster|binky>");
            return true;
        }
        try {
            String tagId = args[2].toLowerCase(Locale.ROOT);
            if (!tagId.equals("hamster") && !tagId.equals("binky")) {
                message(sender, "\u00a7cOnbekende tag. Kies Hamster of Binky.");
                return true;
            }
            Object offline = staticCall("org.bukkit.Bukkit", "getOfflinePlayer", args[1]);
            UUID uuid = (UUID) call(offline, "getUniqueId");
            if (uuid == null) {
                message(sender, "\u00a7cSpeler niet gevonden.");
                return true;
            }
            Properties data = (Properties) staticField("onzesmp.plugin.extra.SurvivalPlus148", "DATA");
            data.setProperty("stafftag." + uuid + "." + tagId, "true");
            data.setProperty("tag." + uuid, tagId);
            invokeStatic("onzesmp.plugin.extra.SurvivalPlus148", "saveAsync");
            String name = String.valueOf(call(offline, "getName"));
            if (name.equals("null") || name.isBlank()) name = args[1];
            message(
                    sender,
                    "\u00a7aTag " + (tagId.equals("hamster") ? "\u00a7dHamster" : "\u00a79Binky")
                            + " \u00a7ais gegeven aan " + name + ".");
            Object online = staticCall("org.bukkit.Bukkit", "getPlayer", uuid);
            if (online != null)
                message(
                        online,
                        "\u00a7aStaff heeft je de tag " + (tagId.equals("hamster") ? "\u00a7dHamster" : "\u00a79Binky")
                                + " \u00a7agegeven.");
        } catch (Throwable error) {
            log(plugin, "Uitdelen van een tag is mislukt", error);
            message(sender, "\u00a7cDe tag kon niet worden uitgedeeld. Bekijk de serverlog.");
        }
        return true;
    }

    public static boolean hasGrantedTag(Object tag, Object player) {
        try {
            String tagId = String.valueOf(call(tag, "id"));
            String uuid = String.valueOf(call(call(player, "getUniqueId"), "toString"));
            Properties data = (Properties) staticField("onzesmp.plugin.extra.SurvivalPlus148", "DATA");
            return Boolean.parseBoolean(data.getProperty("stafftag." + uuid + "." + tagId, "false"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isUnlockedOrOriginal(Object tag, Object player) {
        if (hasGrantedTag(tag, player)) return true;
        try {
            Class<?> owner = Class.forName("onzesmp.plugin.extra.SurvivalPlus148");
            for (Method method : owner.getDeclaredMethods()) {
                if (!method.getName().equals("unlockedOriginal230") || method.getParameterCount() != 2) continue;
                method.setAccessible(true);
                return (Boolean) method.invoke(null, tag, player);
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Map the two staff tags to their custom resource-pack glyphs, leaving all
     * existing badge mappings intact. */
    public static String resourcePackGlyph(String tagId) {
        if (tagId == null) return null;
        if (tagId.equalsIgnoreCase("hamster")) return new String(Character.toChars(0xE191));
        if (tagId.equalsIgnoreCase("binky")) return new String(Character.toChars(0xE192));
        try {
            Class<?> owner = Class.forName("onzesmp.plugin.extra.ResourcePackBadges157");
            Method original = owner.getDeclaredMethod("glyphOriginal232", String.class);
            original.setAccessible(true);
            return (String) original.invoke(null, tagId);
        } catch (Throwable error) {
            return null;
        }
    }

    public static Object findNpcEntity(Object manager, Object record) {
        try {
            String id = String.valueOf(readField(record, "id"));
            String worldName = String.valueOf(readField(record, "world"));
            Object targetWorld = staticCall("org.bukkit.Bukkit", "getWorld", worldName);
            if (targetWorld == null) return null;
            Object target = call(record, "location", targetWorld);
            int chunkX = ((Number) call(target, "getBlockX")).intValue() >> 4;
            int chunkZ = ((Number) call(target, "getBlockZ")).intValue() >> 4;
            Object targetChunk = call(targetWorld, "getChunkAt", chunkX, chunkZ);

            String scoreboardTag = "onzesmp_npc:" + id;
            ArrayList<Object> matches = new ArrayList<>();
            Object keep = null;
            double bestDistance = Double.POSITIVE_INFINITY;
            Object chunkEntities = call(targetChunk, "getEntities");
            for (Object entity : (Object[]) chunkEntities) addNpcMatch(matches, entity, scoreboardTag);
            Object nearby = call(targetWorld, "getNearbyEntities", target, 4.0, 4.0, 4.0);
            for (Object entity : (Iterable<?>) nearby) addNpcMatch(matches, entity, scoreboardTag);
            for (Object entity : matches) {
                Object loc = call(entity, "getLocation");
                double dx = ((Number) call(loc, "getX")).doubleValue() - ((Number) call(target, "getX")).doubleValue();
                double dy = ((Number) call(loc, "getY")).doubleValue() - ((Number) call(target, "getY")).doubleValue();
                double dz = ((Number) call(loc, "getZ")).doubleValue() - ((Number) call(target, "getZ")).doubleValue();
                double distance = dx * dx + dy * dy + dz * dz;
                if (distance <= 16.0 && distance < bestDistance) {
                    keep = entity;
                    bestDistance = distance;
                }
            }
            int removed = 0;
            for (Object entity : matches) {
                if (entity == keep) continue;
                call(entity, "remove");
                removed++;
            }
            if (removed > 0) {
                Object plugin = readField(manager, "plugin");
                Object logger = call(plugin, "getLogger");
                call(logger, "warning", "NPC " + id + ": " + removed + " dubbele/verplaatste entities verwijderd.");
            }
            return keep;
        } catch (Throwable error) {
            log(
                    readFieldQuietly(manager, "plugin"),
                    "NPC-deduplicatie is mislukt; originele zoekmethode wordt gebruikt",
                    error);
            return invokeOriginalNpcSearch(manager, record);
        }
    }

    private static void addNpcMatch(List<Object> matches, Object entity, String scoreboardTag) throws Exception {
        Object entityTags = call(entity, "getScoreboardTags");
        if (entityTags instanceof Set<?> && ((Set<?>) entityTags).contains(scoreboardTag) && !matches.contains(entity))
            matches.add(entity);
    }

    private static Object invokeOriginalNpcSearch(Object manager, Object record) {
        try {
            for (Method method : manager.getClass().getDeclaredMethods()) {
                if (!method.getName().equals("findNpcEntityOriginal230") || method.getParameterCount() != 1) continue;
                method.setAccessible(true);
                return method.invoke(manager, record);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object readFieldQuietly(Object object, String name) {
        try {
            return readField(object, name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void message(Object recipient, String text) {
        if (recipient != null)
            try {
                call(recipient, "sendMessage", text);
            } catch (Throwable ignored) {
            }
    }

    private static void log(Object plugin, String message, Throwable error) {
        if (plugin == null) return;
        try {
            Object logger = call(plugin, "getLogger");
            call(logger, "log", Level.WARNING, message + ": " + root(error));
        } catch (Throwable ignored) {
        }
    }

    private static String root(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        return cause.getClass().getSimpleName() + (cause.getMessage() == null ? "" : ": " + cause.getMessage());
    }

    private static Object staticField(String className, String name) throws Exception {
        Field field = Class.forName(className).getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    private static Object readField(Object object, String name) throws Exception {
        for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(object);
            } catch (NoSuchFieldException ignored) {
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object staticCall(String className, String name, Object... args) throws Exception {
        return invokeCompatible(Class.forName(className), null, name, args);
    }

    private static Object invokeStatic(String className, String name, Object... args) throws Exception {
        Class<?> owner = Class.forName(className);
        for (Method method : owner.getDeclaredMethods()) {
            if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
            method.setAccessible(true);
            return method.invoke(null, args);
        }
        throw new NoSuchMethodException(className + "." + name);
    }

    private static Object call(Object target, String name, Object... args) throws Exception {
        if (target == null) throw new NullPointerException("Target for " + name + " is null");
        return invokeCompatible(target.getClass(), target, name, args);
    }

    private static Object invokeCompatible(Class<?> type, Object target, String name, Object[] args) throws Exception {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (!method.getName().equals(name) || method.getParameterCount() != args.length) continue;
                if (!compatible(method.getParameterTypes(), args)) continue;
                method.setAccessible(true);
                return method.invoke(target, args);
            }
        }
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name)
                    && method.getParameterCount() == args.length
                    && compatible(method.getParameterTypes(), args)) return method.invoke(target, args);
        }
        throw new NoSuchMethodException(type.getName() + "." + name);
    }

    private static boolean compatible(Class<?>[] types, Object[] args) {
        for (int i = 0; i < types.length; i++) {
            if (args[i] == null) {
                if (types[i].isPrimitive()) return false;
            } else if (!wrap(types[i]).isAssignableFrom(args[i].getClass())) return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> type) {
        if (!type.isPrimitive()) return type;
        if (type == boolean.class) return Boolean.class;
        if (type == byte.class) return Byte.class;
        if (type == short.class) return Short.class;
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == float.class) return Float.class;
        if (type == double.class) return Double.class;
        if (type == char.class) return Character.class;
        return type;
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "toString" -> "OnzeSMP command proxy";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == (args == null ? null : args[0]);
            default -> null;
        };
    }
}
