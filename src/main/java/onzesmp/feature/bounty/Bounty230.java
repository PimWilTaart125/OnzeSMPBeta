package onzesmp.feature.bounty;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class Bounty230 {
    private static final Properties BOUNTIES = new Properties();
    private static final Map<String, Object> GUI_SESSIONS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> GUI_PAGES = new ConcurrentHashMap<>();
    private static volatile Object plugin;
    private static volatile Path dataFile;
    private static volatile boolean initialized;

    private Bounty230() {}

    public static synchronized void install(Object owner) throws Exception {
        if (initialized) return;
        plugin = owner;
        Object folder = call(owner, "getDataFolder");
        dataFile = ((java.io.File) folder).toPath().resolve("bounties.properties");
        if (Files.isRegularFile(dataFile)) {
            try (InputStream input = Files.newInputStream(dataFile)) {
                BOUNTIES.load(input);
            }
        }
        Object command = call(owner, "getCommand", "bounty");
        if (command == null) throw new IllegalStateException("Command 'bounty' ontbreekt in plugin.yml.");
        Class<?> executorType = Class.forName("org.bukkit.command.CommandExecutor");
        Object executor = Proxy.newProxyInstance(
                executorType.getClassLoader(), new Class<?>[] {executorType}, (proxy, method, args) -> {
                    if (method.getName().equals("onCommand") && args != null && args.length == 4) {
                        try {
                            return execute(args[0], (String[]) args[3]);
                        } catch (Throwable error) {
                            log("/bounty is mislukt", error);
                            send(args[0], "§cBounty is niet verwerkt. Bekijk de serverlog.");
                            return true;
                        }
                    }
                    return null;
                });
        call(command, "setExecutor", executor);
        Class<?> completerType = Class.forName("org.bukkit.command.TabCompleter");
        Object completer = Proxy.newProxyInstance(
                completerType.getClassLoader(), new Class<?>[] {completerType}, (proxy, method, args) -> {
                    if (!method.getName().equals("onTabComplete") || args == null || args.length != 4) return null;
                    String[] words = (String[]) args[3];
                    if (words.length == 1) {
                        ArrayList<String> values = new ArrayList<>();
                        values.add("list");
                        for (Object player : onlinePlayers()) values.add(String.valueOf(call(player, "getName")));
                        return filter(values, words[0]);
                    }
                    return List.of();
                });
        call(command, "setTabCompleter", completer);
        listen("org.bukkit.event.entity.PlayerDeathEvent", "MONITOR", Bounty230::onDeath);
        listen("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", Bounty230::onGuiClick);
        listen("org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", Bounty230::onGuiClose);
        listen("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", Bounty230::onQuit);
        initialized = true;
        call(
                call(owner, "getLogger"),
                "info",
                "Bounty geladen: /bounty opent het overzicht; /bounty <speler> <bedrag> plaatst een bounty.");
    }

    private static boolean execute(Object sender, String[] args) throws Exception {
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            if (isPlayer(sender)) openBountyGui(sender, 0);
            else showBounties(sender);
            return true;
        }
        if (args.length != 2) {
            send(sender, "§eGebruik: /bounty <speler> <bedrag> of /bounty list");
            return true;
        }
        if (!isPlayer(sender)) {
            send(sender, "§cAlleen spelers kunnen een bounty plaatsen.");
            return true;
        }
        Object target = staticCall("org.bukkit.Bukkit", "getPlayerExact", args[0]);
        if (target == null) {
            send(sender, "§cDeze speler is niet online.");
            return true;
        }
        UUID senderId = (UUID) call(sender, "getUniqueId");
        UUID targetId = (UUID) call(target, "getUniqueId");
        if (senderId.equals(targetId)) {
            send(sender, "§cJe kunt geen bounty op jezelf plaatsen.");
            return true;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[1].replace(',', '.'));
        } catch (NumberFormatException error) {
            send(sender, "§cVul een geldig bedrag in.");
            return true;
        }
        if (!Double.isFinite(amount) || amount < 1.0 || amount > 1_000_000_000.0) {
            send(sender, "§cHet bedrag moet minimaal 1 en maximaal 1.000.000.000 zijn.");
            return true;
        }
        Object economy = economy();
        if (economy == null) {
            send(sender, "§cDe economie is niet beschikbaar. Controleer of Vault en een economieplugin actief zijn.");
            return true;
        }
        double balance = balance(economy, sender);
        if (balance + 1.0e-8 < amount) {
            send(sender, "§cJe hebt niet genoeg geld voor deze bounty.");
            return true;
        }
        if (!transaction(economy, "withdrawPlayer", sender, amount)) {
            send(sender, "§cHet bedrag kon niet van je saldo worden afgeschreven.");
            return true;
        }
        String key = targetId.toString();
        Properties before = copy(BOUNTIES);
        String amountKey = key + ".amount";
        String nameKey = key + ".name";
        double total = Double.parseDouble(BOUNTIES.getProperty(amountKey, "0")) + amount;
        BOUNTIES.setProperty(amountKey, Double.toString(total));
        BOUNTIES.setProperty(nameKey, String.valueOf(call(target, "getName")));
        try {
            save();
        } catch (IOException error) {
            restore(before);
            try {
                transaction(economy, "depositPlayer", sender, amount);
            } catch (Throwable ignored) {
            }
            throw error;
        }
        send(
                sender,
                "§aJe hebt een bounty van §e" + money(economy, amount) + " §ageplaatst op §f" + call(target, "getName")
                        + ".");
        broadcast("§6§lBOUNTY §e" + call(sender, "getName") + " §7heeft een bounty van §a" + money(economy, amount)
                + " §7op §f" + call(target, "getName") + " §7gezet. Totaal: §a" + money(economy, total) + "§7.");
        return true;
    }

    private static synchronized void onDeath(Object event) {
        try {
            Object victim = call(event, "getEntity");
            Object killer = call(victim, "getKiller");
            if (killer == null) return;
            UUID victimId = (UUID) call(victim, "getUniqueId");
            UUID killerId = (UUID) call(killer, "getUniqueId");
            if (victimId.equals(killerId)) return;
            String id = victimId.toString();
            String amountKey = id + ".amount";
            double amount = Double.parseDouble(BOUNTIES.getProperty(amountKey, "0"));
            if (!(amount > 0) || !Double.isFinite(amount)) return;
            Object economy = economy();
            if (economy == null) return;
            Properties before = copy(BOUNTIES);
            BOUNTIES.remove(amountKey);
            BOUNTIES.remove(id + ".name");
            try {
                save();
            } catch (IOException error) {
                restore(before);
                throw error;
            }
            if (!transaction(economy, "depositPlayer", killer, amount)) {
                restore(before);
                save();
                return;
            }
            String victimName = String.valueOf(call(victim, "getName"));
            String killerName = String.valueOf(call(killer, "getName"));
            broadcast("§6§lBOUNTY §e" + killerName + " §7heeft §f" + victimName + " §7verslagen en ontvangt §a"
                    + money(economy, amount) + "§7!");
        } catch (Throwable error) {
            log("Uitbetalen van een bounty is mislukt", error);
        }
    }

    private static void showBounties(Object sender) throws Exception {
        List<Map.Entry<String, Double>> entries = bountyEntries();
        if (entries.isEmpty()) {
            send(sender, "§7Er staan momenteel geen bounties open.");
            return;
        }
        entries.sort(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()));
        Object economy = economy();
        send(sender, "§6§lOpenstaande bounties:");
        int shown = Math.min(10, entries.size());
        for (int i = 0; i < shown; i++) {
            Map.Entry<String, Double> entry = entries.get(i);
            String name = BOUNTIES.getProperty(entry.getKey() + ".name", entry.getKey());
            send(sender, "§e" + (i + 1) + ". §f" + name + " §7— §a" + money(economy, entry.getValue()));
        }
        if (entries.size() > shown) send(sender, "§7En nog " + (entries.size() - shown) + " andere.");
    }

    private static List<Map.Entry<String, Double>> bountyEntries() {
        ArrayList<Map.Entry<String, Double>> entries = new ArrayList<>();
        for (String key : BOUNTIES.stringPropertyNames()) {
            if (!key.endsWith(".amount")) continue;
            try {
                double amount = Double.parseDouble(BOUNTIES.getProperty(key));
                if (amount > 0 && Double.isFinite(amount))
                    entries.add(Map.entry(key.substring(0, key.length() - 7), amount));
            } catch (NumberFormatException ignored) {
            }
        }
        entries.sort(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()));
        return entries;
    }

    private static void openBountyGui(Object player, int requestedPage) throws Exception {
        List<Map.Entry<String, Double>> entries = bountyEntries();
        int pageCount = Math.max(1, (entries.size() + 44) / 45);
        int page = Math.max(0, Math.min(requestedPage, pageCount - 1));
        String id = String.valueOf(call(call(player, "getUniqueId"), "toString"));
        Object inventory = staticCall(
                "org.bukkit.Bukkit",
                "createInventory",
                null,
                54,
                "§6§lBounties §8(" + (page + 1) + "/" + pageCount + ")");

        for (int slot = 45; slot < 54; slot++) {
            call(inventory, "setItem", slot, icon("GRAY_STAINED_GLASS_PANE", " ", List.of(), null));
        }
        call(
                inventory,
                "setItem",
                45,
                icon(
                        page > 0 ? "ARROW" : "GRAY_DYE",
                        "§eVorige pagina",
                        List.of("§7Pagina " + Math.max(1, page)),
                        null));
        call(inventory, "setItem", 49, icon("BARRIER", "§cSluiten", List.of("§7Klik om dit menu te sluiten."), null));
        call(
                inventory,
                "setItem",
                53,
                icon(
                        page + 1 < pageCount ? "ARROW" : "GRAY_DYE",
                        "§eVolgende pagina",
                        List.of("§7Pagina " + Math.min(pageCount, page + 2)),
                        null));

        int start = page * 45;
        int end = Math.min(entries.size(), start + 45);
        Object economy = economy();
        for (int index = start; index < end; index++) {
            Map.Entry<String, Double> entry = entries.get(index);
            String name = BOUNTIES.getProperty(entry.getKey() + ".name", entry.getKey());
            List<String> lore = List.of(
                    "§7Beloning: §a" + money(economy, entry.getValue()),
                    "§8Klik voor het commando om bij te dragen.",
                    "§7/bounty " + name + " <bedrag>");
            call(inventory, "setItem", index - start, icon("PLAYER_HEAD", "§e" + name, lore, name));
        }
        if (entries.isEmpty()) {
            call(
                    inventory,
                    "setItem",
                    22,
                    icon(
                            "PAPER",
                            "§7Geen openstaande bounties",
                            List.of("§7Gebruik /bounty <speler> <bedrag> om er een te plaatsen."),
                            null));
        }

        call(player, "openInventory", inventory);
        GUI_SESSIONS.put(id, inventory);
        GUI_PAGES.put(id, page);
    }

    private static Object icon(String materialName, String title, List<String> lore, String skullOwner)
            throws Exception {
        Class<?> materialType = Class.forName("org.bukkit.Material");
        Object material = staticCall("org.bukkit.Material", "matchMaterial", materialName);
        if (material == null) material = staticCall("org.bukkit.Material", "matchMaterial", "BOOK");
        Class<?> stackType = Class.forName("org.bukkit.inventory.ItemStack");
        Object stack = stackType.getConstructor(materialType, int.class).newInstance(material, 1);
        Object meta = call(stack, "getItemMeta");
        call(meta, "setDisplayName", title);
        call(meta, "setLore", lore);
        if (skullOwner != null) {
            try {
                call(meta, "setOwner", skullOwner);
            } catch (NoSuchMethodException ignored) {
            }
        }
        call(stack, "setItemMeta", meta);
        return stack;
    }

    private static void onGuiClick(Object event) {
        try {
            Object player = call(event, "getWhoClicked");
            if (!isPlayer(player)) return;
            String id = String.valueOf(call(call(player, "getUniqueId"), "toString"));
            Object top = call(call(event, "getView"), "getTopInventory");
            if (GUI_SESSIONS.get(id) != top) return;
            call(event, "setCancelled", true);
            int raw = ((Number) call(event, "getRawSlot")).intValue();
            if (raw == 49) {
                call(player, "closeInventory");
            } else if (raw == 45) {
                int page = GUI_PAGES.getOrDefault(id, 0);
                if (page > 0) openBountyGui(player, page - 1);
            } else if (raw == 53) {
                int page = GUI_PAGES.getOrDefault(id, 0);
                if ((page + 1) * 45 < bountyEntries().size()) openBountyGui(player, page + 1);
            } else if (raw >= 0 && raw < 45) {
                int index = GUI_PAGES.getOrDefault(id, 0) * 45 + raw;
                List<Map.Entry<String, Double>> entries = bountyEntries();
                if (index < entries.size()) {
                    String target = BOUNTIES.getProperty(
                            entries.get(index).getKey() + ".name",
                            entries.get(index).getKey());
                    send(player, "§7Wil je bijdragen? Gebruik §e/bounty " + target + " <bedrag>§7.");
                }
            }
        } catch (Throwable error) {
            log("Klik in bounty-GUI kon niet worden verwerkt", error);
        }
    }

    private static void onGuiClose(Object event) {
        try {
            Object player = call(event, "getPlayer");
            String id = String.valueOf(call(call(player, "getUniqueId"), "toString"));
            Object closed = call(call(event, "getView"), "getTopInventory");
            if (GUI_SESSIONS.remove(id, closed)) GUI_PAGES.remove(id);
        } catch (Throwable ignored) {
        }
    }

    private static void onQuit(Object event) {
        try {
            String id = String.valueOf(call(call(call(event, "getPlayer"), "getUniqueId"), "toString"));
            GUI_SESSIONS.remove(id);
            GUI_PAGES.remove(id);
        } catch (Throwable ignored) {
        }
    }

    private static Object economy() throws Exception {
        Class<?> economyType;
        try {
            economyType = Class.forName("net.milkbowl.vault.economy.Economy");
        } catch (ClassNotFoundException ignored) {
            return null;
        }
        Object services = staticCall("org.bukkit.Bukkit", "getServicesManager");
        Object registration = call(services, "getRegistration", economyType);
        return registration == null ? null : call(registration, "getProvider");
    }

    private static double balance(Object economy, Object player) throws Exception {
        Object value = invokeCompatible(economy, "getBalance", player);
        return ((Number) value).doubleValue();
    }

    private static boolean transaction(Object economy, String method, Object player, double amount) throws Exception {
        Object response = invokeCompatible(economy, method, player, amount);
        if (response instanceof Boolean bool) return bool;
        try {
            return Boolean.TRUE.equals(call(response, "transactionSuccess"));
        } catch (NoSuchMethodException ignored) {
            return response != null;
        }
    }

    private static String money(Object economy, double amount) {
        if (economy != null)
            try {
                return String.valueOf(call(economy, "format", amount));
            } catch (Throwable ignored) {
            }
        return String.format(Locale.US, "%.2f", amount);
    }

    private static void save() throws IOException {
        Path parent = dataFile.getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, "bounties-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temp)) {
                BOUNTIES.store(output, "OnzeSMP PvP bounties");
            }
            try {
                Files.move(temp, dataFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, dataFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static Properties copy(Properties source) {
        Properties copy = new Properties();
        copy.putAll(source);
        return copy;
    }

    private static void restore(Properties snapshot) {
        BOUNTIES.clear();
        BOUNTIES.putAll(snapshot);
    }

    private static boolean isPlayer(Object sender) {
        try {
            return Class.forName("org.bukkit.entity.Player").isInstance(sender);
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    private static Collection<?> onlinePlayers() {
        try {
            return (Collection<?>) staticCall("org.bukkit.Bukkit", "getOnlinePlayers");
        } catch (Throwable ignored) {
            return List.of();
        }
    }

    private static List<String> filter(List<String> options, String prefix) {
        String normalized = prefix.toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(normalized))
                .distinct()
                .toList();
    }

    private static void listen(String eventName, String priorityName, java.util.function.Consumer<Object> handler)
            throws Exception {
        Class<?> eventType = Class.forName(eventName);
        Class<?> listenerType = Class.forName("org.bukkit.event.Listener");
        Class<?> executorType = Class.forName("org.bukkit.plugin.EventExecutor");
        Object listener = Proxy.newProxyInstance(
                listenerType.getClassLoader(), new Class<?>[] {listenerType}, (p, m, a) -> switch (m.getName()) {
                    case "equals" -> a != null && a.length > 0 && p == a[0];
                    case "hashCode" -> System.identityHashCode(p);
                    case "toString" -> "OnzeSMPBountyListener";
                    default -> null;
                });
        Object executor = Proxy.newProxyInstance(
                executorType.getClassLoader(), new Class<?>[] {executorType}, (p, m, a) -> switch (m.getName()) {
                    case "execute" -> {
                        if (a != null && a.length == 2 && eventType.isInstance(a[1])) {
                            try {
                                handler.accept(a[1]);
                            } catch (Throwable error) {
                                log("Eventverwerking voor " + eventName + " is mislukt", error);
                            }
                        }
                        yield null;
                    }
                    case "equals" -> a != null && a.length > 0 && p == a[0];
                    case "hashCode" -> System.identityHashCode(p);
                    case "toString" -> "OnzeSMPBountyExecutor";
                    default -> null;
                });
        Class<?> priorityType = Class.forName("org.bukkit.event.EventPriority");
        @SuppressWarnings({"unchecked", "rawtypes"})
        Object priority = Enum.valueOf((Class<? extends Enum>) priorityType, priorityName);
        Object manager = staticCall("org.bukkit.Bukkit", "getPluginManager");
        call(manager, "registerEvent", eventType, listener, priority, executor, plugin, false);
    }

    private static Object staticCall(String className, String name, Object... args) throws Exception {
        return invokeCompatible(Class.forName(className), null, name, args);
    }

    private static Object call(Object target, String name, Object... args) throws Exception {
        if (target == null) throw new NullPointerException("Target for " + name + " is null");
        return invokeCompatible(target.getClass(), target, name, args);
    }

    private static Object invokeCompatible(Object target, String name, Object... args) throws Exception {
        return invokeCompatible(target.getClass(), target, name, args);
    }

    private static Object invokeCompatible(Class<?> type, Object target, String name, Object[] args) throws Exception {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (!method.getName().equals(name)
                        || method.getParameterCount() != args.length
                        || !compatible(method.getParameterTypes(), args)) continue;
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
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == double.class) return Double.class;
        if (type == float.class) return Float.class;
        if (type == short.class) return Short.class;
        if (type == byte.class) return Byte.class;
        if (type == char.class) return Character.class;
        return type;
    }

    private static void send(Object recipient, String text) {
        try {
            call(recipient, "sendMessage", "§6§lBounty §8| " + text);
        } catch (Throwable ignored) {
        }
    }

    private static void broadcast(String text) {
        try {
            staticCall("org.bukkit.Bukkit", "broadcastMessage", text);
        } catch (Throwable ignored) {
        }
    }

    private static void log(String message, Throwable error) {
        try {
            call(call(plugin, "getLogger"), "log", Level.WARNING, message + ": " + root(error));
        } catch (Throwable ignored) {
        }
    }

    private static String root(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        return cause.getClass().getSimpleName() + (cause.getMessage() == null ? "" : ": " + cause.getMessage());
    }
}
