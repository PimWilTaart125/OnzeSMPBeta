package onzesmp.feature.gemshop;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Placeable GemShop spawners backed by the existing independent Gem/drop prices. */
public final class PlaceableGemSpawnerSystem {
    private static final String RELEASE = "onzesmp.plugin.extra.ReleaseSystems160";
    private static final String TEAM_SYSTEM = "onzesmp.plugin.extra.ReleaseExpansion163";
    private static final String PREFIX = "placed.";
    private static final String AUTO_CHEST_PREFIX = "autosell.";
    private static final String SELL_HOPPER_PREFIX = "sellhopper.";
    private static final String AUTO_EARNINGS_PREFIX = "autosell.earnings.";
    private static final String AUTO_EARNINGS_NAME_PREFIX = "autosell.earning-name.";
    private static final String REDSTONE_CHUNK_PREFIX = "chunk.";
    private static final int MAX_STACK = 64;
    private static final int MAX_SPAWNER_STACK = 1000;
    /** Crate keys sold in /gemshop: type, Gem price, colour, crate display name. */
    private static final String[][] CRATE_KEY_OFFERS = {
        {"common", "75", "§7", "✦ Common Crate ✦"},
        {"rare", "150", "§9§l", "✧ Rare Crate ✧"},
        {"epic", "250", "§d§l", "✦✦ Epic Crate ✦✦"},
        {"end", "750", "§5§l", "✦✦✦ END CRATE ✦✦✦"}
    };

    private static final int[] CRATE_KEY_SLOTS = {37, 39, 41, 43};
    private static final int MAX_ALWAYS_LOADED_REDSTONE_CHUNKS = 100;
    private static final int MAX_ALWAYS_LOADED_SPAWNER_CHUNKS = 100;
    /** Placeable chunk loader sold in /gemshop. */
    private static final String CHUNK_OWNER_PREFIX = "owner.";

    private static final String CHUNK_BLOCK_PREFIX = "block.";
    private static final int MAX_CHUNKLOADERS_PER_PLAYER = 8;
    private static final long CHUNKLOADER_PRICE = 1000L;
    private static final String CHUNKLOADER_MIGRATION_KEY = "chunkloaders.migrated";
    private static final int DISPENSE_BOOST_FACTOR = 5;
    private static final int MAX_DISPENSE_BOOSTS_PER_TICK = 40;
    private static final int MAX_PENDING_DISPENSE_DEVICES = 256;
    private static final int MAX_PENDING_BOOSTS_PER_DEVICE = DISPENSE_BOOST_FACTOR - 1;
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.##");
    private static final Random RANDOM = new Random();
    private static final Object DATA_LOCK = new Object();
    private static PlaceableGemSpawnerSystem active;

    private final Object plugin;
    private final Logger logger;
    private final Path dataFile;
    private final Path dataBackupFile;
    private final Path sellChestFolder;
    private final Path sellChestFile;
    private final Path redstoneChunkFolder;
    private final Path redstoneChunkFile;
    private final Path rewardFile;
    private final Properties data = new Properties();
    private final Properties sellChestData = new Properties();
    private final Properties redstoneChunkData = new Properties();
    private final Properties rewardData = new Properties();
    private final Object rewardLock = new Object();
    private final Map<String, Long> lastChatAt = new HashMap<>();
    private final Map<String, String> lastChatMessage = new HashMap<>();
    private final Set<String> locations = new LinkedHashSet<>();
    private final List<String> locationIndex = new ArrayList<>();
    private final Set<String> autoChestLocations = new LinkedHashSet<>();
    private final List<String> autoChestIndex = new ArrayList<>();
    private final Set<String> sellHopperLocations = new LinkedHashSet<>();
    private final List<String> sellHopperIndex = new ArrayList<>();
    private final Set<String> autoChestTicketChunks = new LinkedHashSet<>();
    private final Set<String> redstoneChunkTickets = new LinkedHashSet<>();
    private final Set<String> spawnerChunkTickets = new LinkedHashSet<>();
    private final LinkedHashMap<String, PendingDispense> pendingDispenses = new LinkedHashMap<>();
    private final Set<String> currentlyBoostingDispensers = new HashSet<>();
    private final Map<String, Map<String, Long>> itemCache = new HashMap<>();
    private final Map<String, RedstoneSelection> redstoneSelections = new HashMap<>();
    private final Map<Object, MenuSession> menus = new IdentityHashMap<>();
    private final List<Object> commandExecutors = new ArrayList<>();
    private Object typeKey;
    private Object autoChestItemKey;
    private Object sellHopperItemKey;
    private Object redstoneSelectionItemKey;
    private Object chunkLoaderItemKey;
    private Object stringType;
    private Field teamDataField;
    private Method saveTeamsMethod;
    private boolean dirty;
    private boolean sellChestDirty;
    private long lastSave;
    private long lastSaveAttempt;
    private long lastSellChestSave;
    private long lastSellChestSaveAttempt;
    private int cursor;
    private int autoChestCursor;
    private int sellHopperCursor;
    private boolean locationIndexDirty;
    private boolean autoChestIndexDirty;
    private boolean sellHopperIndexDirty;

    private PlaceableGemSpawnerSystem(Object plugin) {
        this.plugin = plugin;
        this.logger = (Logger) call(plugin, "getLogger");
        File folder = (File) call(plugin, "getDataFolder");
        this.dataFile = folder.toPath().resolve("gemshop-spawners.properties");
        this.dataBackupFile = folder.toPath().resolve("gemshop-spawners.properties.bak");
        this.sellChestFolder = folder.toPath().resolve("sellchests");
        this.sellChestFile = sellChestFolder.resolve("players.properties");
        this.redstoneChunkFolder = folder.toPath().resolve("redstone-farms");
        this.redstoneChunkFile = redstoneChunkFolder.resolve("chunks.properties");
        this.rewardFile = folder.toPath().resolve("gem-rewards.properties");
    }

    public static synchronized void init(Object plugin) {
        if (active != null) return;
        PlaceableGemSpawnerSystem system = new PlaceableGemSpawnerSystem(plugin);
        try {
            system.start();
            active = system;
        } catch (Throwable error) {
            system.logger.log(Level.SEVERE, "GemShop plaatsbare spawners konden niet starten", root(error));
        }
    }

    /** Called by the GemShop command bridge. */
    public static void openShop(Object player) {
        PlaceableGemSpawnerSystem system = active;
        if (system == null) {
            send(player, "§cDe spawnerwinkel is tijdelijk niet beschikbaar.");
            return;
        }
        system.openShopGui(player);
    }

    /** Prevent custom GemShop spawners from being consumed by the ordinary /sell GUI. */
    public static boolean isSpawnerItem(Object item) {
        PlaceableGemSpawnerSystem system = active;
        return system != null
                && (system.itemType(item) != null || system.isAutoSellChestItem(item) || system.isSellHopperItem(item));
    }

    private void registerCommand(String name) {
        Object command = call(plugin, "getCommand", name);
        if (command == null) throw new IllegalStateException("Command ontbreekt in plugin.yml: " + name);
        Class<?> executorType = type("org.bukkit.command.CommandExecutor");
        Object executor = Proxy.newProxyInstance(
                executorType.getClassLoader(), new Class<?>[] {executorType}, (proxy, method, args) -> {
                    if (method.getName().equals("onCommand") && args != null && args.length == 4) {
                        Object[] rawArgs = (Object[]) args[3];
                        String[] commandArgs = new String[rawArgs.length];
                        for (int i = 0; i < rawArgs.length; i++) commandArgs[i] = String.valueOf(rawArgs[i]);
                        return handleAutoSellCommand(String.valueOf(args[2]), args[0], commandArgs);
                    }
                    return proxyObjectMethod(proxy, method, args);
                });
        commandExecutors.add(executor);
        call(command, "setExecutor", executor);
    }

    private boolean handleAutoSellCommand(String label, Object sender, String[] args) {
        if ("autosellnotify".equalsIgnoreCase(label)) return handleAutoSellNotifyCommand(sender, args);
        if ("redstonechunk".equalsIgnoreCase(label)) return handleRedstoneChunkCommand(sender, args);
        if ("redstoneonline".equalsIgnoreCase(label)) return handleRedstoneOnlineCommand(sender, args);
        if ("sellhoppers".equalsIgnoreCase(label)) return handleSellHoppersCommand(sender, args);
        boolean sellHopperTrustCommand = "autosellhoppers".equalsIgnoreCase(label);
        boolean trustCommand = "autosellchest".equalsIgnoreCase(label) || sellHopperTrustCommand;
        if (!trustCommand) {
            if (args.length >= 1 && "money".equalsIgnoreCase(args[0])) {
                if (args.length > 2) {
                    send(sender, "§7Gebruik: §f/sellchest money [speler]");
                    return true;
                }
                if (!hasPermission(sender, "onzesmp.sellchest.admin") && !hasPermission(sender, "onzesmp.admin")) {
                    send(sender, "§cAlleen staff kan Auto Sell Chest- en Sell Hopper-opbrengsten bekijken.");
                    return true;
                }
                showAutoSellMoney(sender, args.length == 2 ? args[1] : null);
                return true;
            }
            if ((args.length < 2 || args.length > 3) || !"give".equalsIgnoreCase(args[0])) {
                send(sender, "§7Gebruik: §f/sellchest give <speler> [aantal] §8| §f/sellchest money [speler]");
                return true;
            }
            if (!hasPermission(sender, "onzesmp.sellchest.admin") && !hasPermission(sender, "onzesmp.admin")) {
                send(sender, "§cAlleen staff kan Auto Sell Chests uitdelen.");
                return true;
            }
            Object target = call(type("org.bukkit.Bukkit"), "getPlayerExact", args[1]);
            if (target == null) {
                send(sender, "§cDie speler is niet online.");
                return true;
            }
            int amount = 1;
            if (args.length >= 3) {
                try {
                    amount = Integer.parseInt(args[2]);
                    if (amount < 1 || amount > MAX_STACK) throw new NumberFormatException();
                } catch (NumberFormatException error) {
                    send(sender, "§cAantal moet een getal tussen 1 en 64 zijn.");
                    return true;
                }
            }
            Object chestItem = autoSellChestItem(
                    amount,
                    "§6§lAuto Sell Chest",
                    List.of(
                            "§7Staff-uitgifte",
                            "§7Verkoopt automatisch items uit deze chest.",
                            "§7Trust: §f/autosellchest trust <speler> §8(meerdere)",
                            "§7Teambank: §f/autosellchest team"));
            Map<?, ?> leftovers = addItem(call(target, "getInventory"), chestItem);
            dropLeftovers(target, leftovers);
            send(sender, "§aJe gaf " + amount + " Auto Sell Chest(s) aan §f" + args[1] + "§a.");
            send(target, "§aJe hebt " + amount + " Auto Sell Chest(s) ontvangen!");
            return true;
        }

        if (!type("org.bukkit.entity.Player").isInstance(sender)) {
            send(sender, "§cDit command kan alleen door een speler worden gebruikt.");
            return true;
        }
        String trustUsage =
                sellHopperTrustCommand ? "/autosellhoppers trust <speler>" : "/autosellchest trust <speler>";
        String untrustUsage =
                sellHopperTrustCommand ? "/autosellhoppers untrust [speler]" : "/autosellchest untrust [speler]";
        String teamUsage = sellHopperTrustCommand ? "/autosellhoppers team" : "/autosellchest team";
        String targetLabel = sellHopperTrustCommand ? "Sell Hopper" : "Auto Sell Chest";
        String action = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if ("team".equals(action) || "noteam".equals(action)) {
            return handleAutoSellTeamCommand(sellHopperTrustCommand, sender, args, targetLabel, teamUsage);
        }
        if (!"trust".equals(action) && !"untrust".equals(action)) {
            send(sender, "§7Kijk naar je " + targetLabel + " en gebruik §f" + trustUsage + "§7.");
            send(sender, "§7Gebruik §f" + untrustUsage + "§7 om een speler te verwijderen.");
            send(sender, "§7Laat alle opbrengst naar de teambank gaan met §f" + teamUsage + "§7.");
            return true;
        }
        Object block = call(sender, "getTargetBlockExact", 5);
        String expectedMaterial = sellHopperTrustCommand ? "HOPPER" : "CHEST";
        if (block == null || !expectedMaterial.equals(String.valueOf(call(block, "getType")))) {
            send(sender, "§cKijk binnen 5 blokken naar een " + targetLabel + ".");
            return true;
        }
        String targetKey = sellHopperTrustCommand
                ? sellHopperKey(call(block, "getLocation"))
                : autoChestKey(call(block, "getLocation"));
        if (!sellChestData.containsKey(targetKey + ".owner")) {
            send(sender, "§cDit is geen geregistreerde " + targetLabel + ".");
            return true;
        }
        boolean canManage =
                sellHopperTrustCommand ? canManageSellHopper(sender, targetKey) : canManageAutoChest(sender, targetKey);
        if (!canManage) {
            send(sender, "§cAlleen de eigenaar of staff kan de trust instellen.");
            return true;
        }
        String oldTrust = sellChestData.getProperty(targetKey + ".trust");
        List<String> trusted = trustedIds(targetKey);
        if ("untrust".equals(action)) {
            if (args.length > 2) {
                send(sender, "§7Gebruik: §f" + untrustUsage);
                return true;
            }
            List<String> remaining = new ArrayList<>(trusted);
            String removedName = null;
            if (args.length == 2) {
                Object offline = findPlayerOrOffline(args[1]);
                String removeId = uuid(offline);
                if (removeId == null || !containsIgnoreCase(remaining, removeId)) {
                    send(sender, "§cDie speler is niet trusted op deze " + targetLabel + ".");
                    return true;
                }
                remaining.removeIf(id -> id.equalsIgnoreCase(removeId));
                Object name = call(offline, "getName");
                removedName = name == null ? args[1] : String.valueOf(name);
            } else {
                remaining.clear();
            }
            if (remaining.size() == trusted.size()) {
                send(sender, "§7Er zijn geen trusted spelers op deze " + targetLabel + ".");
                return true;
            }
            setTrustedIds(targetKey, remaining);
            sellChestDirty = true;
            if (!saveSellChestData()) {
                restoreTrust(targetKey, oldTrust);
                send(sender, "§cTrust kon niet worden opgeslagen.");
                return true;
            }
            if (remaining.isEmpty()) send(sender, "§aTrust verwijderd. De volledige verkoopopbrengst gaat naar jou.");
            else if (removedName != null)
                send(
                        sender,
                        "§a§f" + removedName + " §ais niet langer trusted. Nog §f" + remaining.size()
                                + "§a trusted speler(s).");
            else send(sender, "§aTrust verwijderd. Nog §f" + remaining.size() + "§a trusted speler(s).");
            return true;
        }
        if (args.length != 2) {
            send(sender, "§7Gebruik: §f" + trustUsage);
            return true;
        }
        Object offline = findPlayerOrOffline(args[1]);
        String trustId = uuid(offline);
        if (trustId == null) {
            send(sender, "§cDie speler kon niet worden gevonden.");
            return true;
        }
        if (trustId.equalsIgnoreCase(sellChestData.getProperty(targetKey + ".owner", ""))) {
            send(sender, "§cDe eigenaar kan niet als trusted speler worden toegevoegd.");
            return true;
        }
        if (trustId.equalsIgnoreCase(uuid(sender))) {
            send(sender, "§cJe kunt jezelf niet trusten.");
            return true;
        }
        if (containsIgnoreCase(trusted, trustId)) {
            send(sender, "§eDie speler is al trusted op deze " + targetLabel + ".");
            return true;
        }
        trusted.add(trustId);
        setTrustedIds(targetKey, trusted);
        sellChestDirty = true;
        if (!saveSellChestData()) {
            restoreTrust(targetKey, oldTrust);
            send(sender, "§cTrust kon niet worden opgeslagen.");
        } else {
            String name = call(offline, "getName") == null ? args[1] : String.valueOf(call(offline, "getName"));
            send(
                    sender,
                    "§a§f" + name + " §ais trusted. De opbrengst wordt gelijk verdeeld over de eigenaar en alle §f"
                            + trusted.size() + "§a trusted speler(s).");
        }
        return true;
    }

    private boolean handleAutoSellTeamCommand(
            boolean sellHopper, Object sender, String[] args, String targetLabel, String teamUsage) {
        boolean disable = "noteam".equalsIgnoreCase(args[0])
                || (args.length >= 2 && ("off".equalsIgnoreCase(args[1]) || "uit".equalsIgnoreCase(args[1])));
        if ((!disable && args.length > 1) || (disable && args.length > 2)) {
            send(sender, "§7Gebruik: §f" + teamUsage + " §7of §f" + teamUsage + " off");
            return true;
        }
        Object block = call(sender, "getTargetBlockExact", 5);
        String expectedMaterial = sellHopper ? "HOPPER" : "CHEST";
        if (block == null || !expectedMaterial.equals(String.valueOf(call(block, "getType")))) {
            send(sender, "§cKijk binnen 5 blokken naar een " + targetLabel + ".");
            return true;
        }
        String targetKey =
                sellHopper ? sellHopperKey(call(block, "getLocation")) : autoChestKey(call(block, "getLocation"));
        String ownerId = sellChestData.getProperty(targetKey + ".owner");
        if (ownerId == null) {
            send(sender, "§cDit is geen geregistreerde " + targetLabel + ".");
            return true;
        }
        boolean canManage = sellHopper ? canManageSellHopper(sender, targetKey) : canManageAutoChest(sender, targetKey);
        if (!canManage) {
            send(sender, "§cAlleen de eigenaar of staff kan de teambank instellen.");
            return true;
        }
        String oldMode = sellChestData.getProperty(targetKey + ".team");
        if (disable) {
            if (oldMode == null) {
                send(sender, "§7De teambank-modus staat al uit voor deze " + targetLabel + ".");
                return true;
            }
            sellChestData.remove(targetKey + ".team");
            sellChestDirty = true;
            if (!saveSellChestData()) {
                sellChestData.setProperty(targetKey + ".team", oldMode);
                sellChestDirty = true;
                send(sender, "§cTeambank-modus kon niet worden uitgeschakeld.");
            } else send(sender, "§aTeambank-modus uit. De opbrengst gaat weer naar jou en je trusted spelers.");
            return true;
        }
        String teamId = teamIdForPlayer(ownerId);
        if (teamId == null) {
            send(sender, "§cDe eigenaar van deze " + targetLabel + " zit niet in een team.");
            return true;
        }
        sellChestData.setProperty(targetKey + ".team", "true");
        sellChestDirty = true;
        if (!saveSellChestData()) {
            if (oldMode == null) sellChestData.remove(targetKey + ".team");
            else sellChestData.setProperty(targetKey + ".team", oldMode);
            sellChestDirty = true;
            send(sender, "§cTeambank-modus kon niet worden opgeslagen.");
        } else {
            send(
                    sender,
                    "§aTeambank-modus aan: alle opbrengst van deze " + targetLabel + " gaat naar de bank van team §f"
                            + teamDisplayName(teamId) + "§a.");
            send(sender, "§7Uitzetten: §f" + teamUsage + " off§7.");
        }
        return true;
    }

    private boolean handleSellHoppersCommand(Object sender, String[] args) {
        if (args.length < 2 || args.length > 3 || !"give".equalsIgnoreCase(args[0])) {
            send(sender, "§7Gebruik: §f/sellhoppers give <speler> [aantal]");
            return true;
        }
        if (!hasPermission(sender, "onzesmp.sellchest.admin") && !hasPermission(sender, "onzesmp.admin")) {
            send(sender, "§cAlleen staff kan Sell Hoppers uitdelen.");
            return true;
        }
        Object target = call(type("org.bukkit.Bukkit"), "getPlayerExact", args[1]);
        if (target == null) {
            send(sender, "§cDie speler is niet online.");
            return true;
        }
        int amount = 1;
        if (args.length == 3) {
            try {
                amount = Integer.parseInt(args[2]);
                if (amount < 1 || amount > MAX_STACK) throw new NumberFormatException();
            } catch (NumberFormatException error) {
                send(sender, "§cAantal moet een getal tussen 1 en 64 zijn.");
                return true;
            }
        }
        Map<?, ?> leftovers = addItem(
                call(target, "getInventory"),
                sellHopperItem(
                        amount,
                        "§b§lSell Hopper",
                        List.of(
                                "§7Staff-uitgifte",
                                "§7Verkoopt items automatisch voor de Shop-prijs.",
                                "§7Opbrengst gaat naar de plaatser, ook offline.",
                                "§7Trust: §f/autosellhoppers trust <speler> §8(meerdere)",
                                "§7Teambank: §f/autosellhoppers team")));
        dropLeftovers(target, leftovers);
        send(sender, "§aJe gaf " + amount + " Sell Hopper(s) aan §f" + args[1] + "§a.");
        send(target, "§aJe hebt " + amount + " Sell Hopper(s) ontvangen!");
        return true;
    }

    private boolean handleRedstoneOnlineCommand(Object sender, String[] args) {
        if (!hasPermission(sender, "onzesmp.redstone.admin") && !hasPermission(sender, "onzesmp.admin")) {
            send(sender, "§cAlleen staff kan redstonefarms permanent laden.");
            return true;
        }
        if (!type("org.bukkit.entity.Player").isInstance(sender)) {
            send(sender, "§cDit command kan alleen door een speler worden gebruikt.");
            return true;
        }
        if (args.length != 0) {
            send(sender, "§7Gebruik: §f/redstoneonline");
            return true;
        }
        Object tool = redstoneSelectionTool();
        Map<?, ?> leftovers = addItem(call(sender, "getInventory"), tool);
        dropLeftovers(sender, leftovers);
        send(
                sender,
                "§aJe hebt de Redstone Farm Selector. Linksklik op twee blokken als hoeken; alle chunks ertussen blijven geladen.");
        send(
                sender,
                "§7Maximum: §f" + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS
                        + "§7 chunks totaal. Selecteer dezelfde twee hoeken opnieuw om ontbrekende chunks vast te zetten.");
        return true;
    }

    private void selectRedstoneCorner(Object player, Object clickedBlock) {
        if (clickedBlock == null) {
            send(player, "§cLinksklik op een blok om een hoek te kiezen.");
            return;
        }
        Object location = call(clickedBlock, "getLocation");
        Object world = call(location, "getWorld");
        String worldName = String.valueOf(call(world, "getName"));
        String playerId = uuid(player);
        RedstoneSelection first = redstoneSelections.get(playerId);
        RedstoneSelection second = new RedstoneSelection(
                worldName,
                ((Number) call(location, "getBlockX")).intValue(),
                ((Number) call(location, "getBlockY")).intValue(),
                ((Number) call(location, "getBlockZ")).intValue());
        if (first == null || !first.worldName.equals(worldName)) {
            redstoneSelections.put(playerId, second);
            if (first != null) send(player, "§eDe wereld is veranderd; deze klik is nu hoek 1.");
            else send(player, "§aHoek 1 gekozen. Linksklik nu op een blok voor hoek 2.");
            return;
        }

        int minChunkX = Math.min(first.x, second.x) >> 4;
        int maxChunkX = Math.max(first.x, second.x) >> 4;
        int minChunkZ = Math.min(first.z, second.z) >> 4;
        int maxChunkZ = Math.max(first.z, second.z) >> 4;
        long areaSize = ((long) maxChunkX - minChunkX + 1L) * ((long) maxChunkZ - minChunkZ + 1L);
        int registered = 0;
        for (String property : redstoneChunkData.stringPropertyNames())
            if (property.startsWith(REDSTONE_CHUNK_PREFIX)) registered++;
        if (areaSize > MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + (long) registered) {
            send(
                    player,
                    "§cDit gebied bevat " + areaSize + " chunks. De serverlimiet is "
                            + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + " chunks totaal; kies een kleiner gebied.");
            return;
        }

        List<String> newIdentities = new ArrayList<>();
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                String identity = redstoneChunkIdentity(worldName, chunkX, chunkZ);
                if (!redstoneChunkData.containsKey(redstoneChunkProperty(identity))) newIdentities.add(identity);
            }
        }
        if (registered + newIdentities.size() > MAX_ALWAYS_LOADED_REDSTONE_CHUNKS) {
            send(
                    player,
                    "§cJe hebt " + registered + " chunks vastgezet en dit gebied voegt " + newIdentities.size()
                            + " nieuwe chunks toe. Maximum: " + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + ".");
            return;
        }

        List<String> acquired = new ArrayList<>();
        for (String identity : newIdentities) {
            if (!acquireRedstoneChunkTicket(identity)) {
                for (String ticket : acquired) releaseIdentityTicket(ticket);
                send(
                        player,
                        "§cChunk " + identity.replace('|', ' ') + " kon niet worden geladen. Er is niets opgeslagen.");
                return;
            }
            acquired.add(identity);
        }
        for (String identity : newIdentities) redstoneChunkData.setProperty(redstoneChunkProperty(identity), identity);
        if (!saveRedstoneChunkData()) {
            for (String identity : newIdentities) redstoneChunkData.remove(redstoneChunkProperty(identity));
            for (String identity : acquired) releaseIdentityTicket(identity);
            send(player, "§cDe chunkselectie kon niet worden opgeslagen; de chunks zijn weer vrijgegeven.");
            return;
        }
        redstoneSelections.remove(playerId);
        int total = registered + newIdentities.size();
        send(
                player,
                "§aRedstonegebied vastgezet: §f" + areaSize + "§a chunks actief; §f" + total + "/"
                        + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + "§a chunks zijn nu geregistreerd.");
        send(player, "§7De selectie is opgeslagen en wordt na een serverrestart opnieuw geladen.");
    }

    private void releaseIdentityTicket(String identity) {
        String[] parts = identity.split("\\|", -1);
        if (parts.length != 3) return;
        try {
            releaseRedstoneChunkTicket(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException ignored) {
        }
    }

    private boolean handleAutoSellNotifyCommand(Object sender, String[] args) {
        if (!type("org.bukkit.entity.Player").isInstance(sender)) {
            send(sender, "§cAlleen spelers kunnen dit gebruiken.");
            return true;
        }
        String id = uuid(sender);
        try {
            Object dataFolder = call(plugin, "getDataFolder");
            Object file = construct(type("java.io.File"), dataFolder, "community196.properties");
            Object props = construct(type("java.util.Properties"));
            boolean current = true;
            if (call(file, "exists").equals(true)) {
                Object fis = construct(type("java.io.FileInputStream"), file);
                try {
                    call(props, "load", fis);
                } finally {
                    call(fis, "close");
                }
                String val = String.valueOf(call(props, "getProperty", id + ".autosellnotify", "true"));
                current = Boolean.parseBoolean(val);
            }
            boolean next = !current;
            call(props, "setProperty", id + ".autosellnotify", String.valueOf(next));
            Object fos = construct(type("java.io.FileOutputStream"), file);
            try {
                call(props, "store", fos, "OnzeSMP personal settings");
            } finally {
                call(fos, "close");
            }
            send(sender, "§aAuto Sell Chest meldingen: " + (next ? "§aAAN" : "§cUIT"));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "autosellnotify toggle", root(error));
            send(sender, "§cKon instelling niet opslaan.");
        }
        return true;
    }

    private boolean handleRedstoneChunkCommand(Object sender, String[] args) {
        if (!hasPermission(sender, "onzesmp.redstone.admin") && !hasPermission(sender, "onzesmp.admin")) {
            send(sender, "§cAlleen staff kan chunks voor redstonefarms beheren.");
            return true;
        }
        if (args.length != 1
                || !("add".equalsIgnoreCase(args[0])
                        || "remove".equalsIgnoreCase(args[0])
                        || "list".equalsIgnoreCase(args[0]))) {
            send(sender, "§7Gebruik: §f/redstonechunk <add|remove|list>");
            return true;
        }
        if ("list".equalsIgnoreCase(args[0])) {
            List<String> identities = new ArrayList<>();
            for (String property : redstoneChunkData.stringPropertyNames())
                if (property.startsWith(REDSTONE_CHUNK_PREFIX)) identities.add(redstoneChunkData.getProperty(property));
            Collections.sort(identities);
            if (identities.isEmpty()) {
                send(sender, "§7Er zijn geen redstonefarm-chunks vastgezet.");
                return true;
            }
            send(
                    sender,
                    "§6§lVastgezette redstonefarm-chunks §8(" + identities.size() + "/"
                            + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + ")");
            for (String identity : identities) send(sender, "§e• §f" + identity.replace('|', ' '));
            return true;
        }
        if (!type("org.bukkit.entity.Player").isInstance(sender)) {
            send(sender, "§cGa in de chunk van de redstonefarm staan om deze toe te voegen of te verwijderen.");
            return true;
        }

        Object location = call(sender, "getLocation");
        Object world = call(location, "getWorld");
        String worldName = String.valueOf(call(world, "getName"));
        int chunkX = ((Number) call(location, "getBlockX")).intValue() >> 4;
        int chunkZ = ((Number) call(location, "getBlockZ")).intValue() >> 4;
        String identity = redstoneChunkIdentity(worldName, chunkX, chunkZ);
        String property = redstoneChunkProperty(identity);
        String ticketKey = chunkKey(world, chunkX, chunkZ);

        if ("add".equalsIgnoreCase(args[0])) {
            if (redstoneChunkData.containsKey(property)) {
                if (acquireRedstoneChunkTicket(identity)) send(sender, "§aDeze chunk staat al vast en blijft geladen.");
                else send(sender, "§cDe chunk kon niet worden geladen.");
                return true;
            }
            int registered = 0;
            for (String key : redstoneChunkData.stringPropertyNames())
                if (key.startsWith(REDSTONE_CHUNK_PREFIX)) registered++;
            if (registered >= MAX_ALWAYS_LOADED_REDSTONE_CHUNKS) {
                send(
                        sender,
                        "§cDe limiet van " + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + " vastgezette chunks is bereikt.");
                return true;
            }
            if (!acquireRedstoneChunkTicket(identity)) {
                send(sender, "§cDe chunk kon niet veilig worden geladen.");
                return true;
            }
            redstoneChunkData.setProperty(property, identity);
            if (!saveRedstoneChunkData()) {
                redstoneChunkData.remove(property);
                releaseRedstoneChunkTicket(worldName, chunkX, chunkZ);
                send(sender, "§cDe chunk kon niet worden opgeslagen.");
                return true;
            }
            send(
                    sender,
                    "§aDeze chunk blijft geladen na logout en serverrestart. §7(" + (registered + 1) + "/"
                            + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + ")");
            return true;
        }

        if (!redstoneChunkData.containsKey(property)) {
            send(sender, "§7Deze chunk staat niet vastgezet.");
            return true;
        }
        String previous = redstoneChunkData.getProperty(property);
        String encoded = chunkEncoded(identity);
        String ownerProperty = CHUNK_OWNER_PREFIX + encoded;
        String blockProperty = CHUNK_BLOCK_PREFIX + encoded;
        String previousOwner = redstoneChunkData.getProperty(ownerProperty);
        String previousBlock = redstoneChunkData.getProperty(blockProperty);
        redstoneChunkData.remove(property);
        redstoneChunkData.remove(ownerProperty);
        redstoneChunkData.remove(blockProperty);
        if (!saveRedstoneChunkData()) {
            redstoneChunkData.setProperty(property, previous);
            if (previousOwner != null) redstoneChunkData.setProperty(ownerProperty, previousOwner);
            if (previousBlock != null) redstoneChunkData.setProperty(blockProperty, previousBlock);
            send(sender, "§cDe chunk kon niet worden opgeslagen; hij blijft vastgezet.");
            return true;
        }
        releaseRedstoneChunkTicket(worldName, chunkX, chunkZ);
        send(sender, "§aDeze chunk is niet meer vastgezet.");
        return true;
    }

    private void loadRedstoneChunkTickets() {
        List<String> properties = new ArrayList<>(redstoneChunkData.stringPropertyNames());
        Collections.sort(properties);
        int loaded = 0;
        for (String property : properties) {
            if (!property.startsWith(REDSTONE_CHUNK_PREFIX)) continue;
            if (loaded >= MAX_ALWAYS_LOADED_REDSTONE_CHUNKS) {
                logger.warning("Meer dan " + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS
                        + " redstonefarm-chunks opgeslagen; overige chunks blijven uit voorzorg unloaded.");
                break;
            }
            String identity = redstoneChunkData.getProperty(property);
            String[] parts = identity == null ? new String[0] : identity.split("\\|", -1);
            if (parts.length != 3) {
                logger.warning("Ongeldige redstonefarm-chunk overgeslagen: " + identity);
                continue;
            }
            try {
                if (acquireRedstoneChunkTicket(identity)) loaded++;
                else
                    logger.warning(
                            "Redstonefarm-world niet beschikbaar; chunk blijft geregistreerd maar is nog niet geladen: "
                                    + identity);
            } catch (Throwable error) {
                logger.log(Level.WARNING, "Redstonefarm-chunk kon niet worden geladen: " + identity, root(error));
            }
        }
        if (loaded > 0)
            logger.info("Redstonefarm-chunks geladen: " + loaded + "/" + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + ".");
    }

    private void loadSpawnerChunkTickets() {
        loadSpawnerChunkTicketsForWorld(null);
    }

    private void onSpawnerWorldLoad(Object event) {
        try {
            Object world = call(event, "getWorld");
            loadSpawnerChunkTicketsForWorld(String.valueOf(call(world, "getName")));
        } catch (Throwable error) {
            logger.log(
                    Level.WARNING,
                    "Spawnerchunks konden niet worden geladen bij het laden van een wereld.",
                    root(error));
        }
    }

    private void loadSpawnerChunkTicketsForWorld(String worldFilter) {
        List<String> spawnerKeys = new ArrayList<>(locations);
        Collections.sort(spawnerKeys);
        int loaded = 0;
        boolean atLimit = false;
        for (String spawnerKey : spawnerKeys) {
            try {
                Object loc = location(spawnerKey);
                if (loc == null) continue;
                Object world = call(loc, "getWorld");
                String worldName = String.valueOf(call(world, "getName"));
                if (worldFilter != null && !worldFilter.equals(worldName)) continue;
                int chunkX = ((Number) call(loc, "getBlockX")).intValue() >> 4;
                int chunkZ = ((Number) call(loc, "getBlockZ")).intValue() >> 4;
                String ticketKey = chunkKey(world, chunkX, chunkZ);
                if (spawnerChunkTickets.contains(ticketKey)) continue;
                if (spawnerChunkTickets.size() >= MAX_ALWAYS_LOADED_SPAWNER_CHUNKS) {
                    atLimit = true;
                    break;
                }
                if (acquireSpawnerChunkTicket(loc)) loaded++;
            } catch (Throwable error) {
                logger.log(Level.WARNING, "Spawnerchunk kon niet worden vastgezet: " + spawnerKey, root(error));
            }
        }
        if (loaded > 0)
            logger.info("Spawnerchunks geladen: " + spawnerChunkTickets.size() + "/" + MAX_ALWAYS_LOADED_SPAWNER_CHUNKS
                    + ".");
        if (atLimit)
            logger.warning("De limiet van " + MAX_ALWAYS_LOADED_SPAWNER_CHUNKS
                    + " geladen spawnerchunks is bereikt; overige chunks laden zodra spelers ze bezoeken.");
    }

    private boolean acquireSpawnerChunkTicket(Object loc) {
        try {
            if (loc == null) return false;
            Object world = call(loc, "getWorld");
            int chunkX = ((Number) call(loc, "getBlockX")).intValue() >> 4;
            int chunkZ = ((Number) call(loc, "getBlockZ")).intValue() >> 4;
            String ticketKey = chunkKey(world, chunkX, chunkZ);
            if (spawnerChunkTickets.contains(ticketKey)) return true;
            if (spawnerChunkTickets.size() >= MAX_ALWAYS_LOADED_SPAWNER_CHUNKS) return false;
            if (!autoChestTicketChunks.contains(ticketKey) && !redstoneChunkTickets.contains(ticketKey)) {
                boolean added = (Boolean) call(world, "addPluginChunkTicket", chunkX, chunkZ, plugin);
                if (!added) return false;
            }
            spawnerChunkTickets.add(ticketKey);
            return true;
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Spawnerchunk ticket kon niet worden toegevoegd.", root(error));
            return false;
        }
    }

    private void releaseAllSpawnerChunkTickets() {
        for (String ticketKey : new ArrayList<>(spawnerChunkTickets))
            try {
                String[] parts = ticketKey.split("\\|", -1);
                if (parts.length != 3) continue;
                if (!autoChestTicketChunks.contains(ticketKey) && !redstoneChunkTickets.contains(ticketKey)) {
                    Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
                    if (world != null)
                        call(
                                world,
                                "removePluginChunkTicket",
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                plugin);
                }
            } catch (Throwable error) {
                logger.log(Level.FINE, "Spawnerchunk tickets opruimen", root(error));
            }
        spawnerChunkTickets.clear();
    }

    private boolean acquireRedstoneChunkTicket(String identity) {
        String[] parts = identity.split("\\|", -1);
        if (parts.length != 3) return false;
        try {
            int chunkX = Integer.parseInt(parts[1]);
            int chunkZ = Integer.parseInt(parts[2]);
            Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
            if (world == null) return false;
            String ticketKey = chunkKey(world, chunkX, chunkZ);
            if (redstoneChunkTickets.contains(ticketKey)) return true;
            boolean added = (Boolean) call(world, "addPluginChunkTicket", chunkX, chunkZ, plugin);
            if (!added && !autoChestTicketChunks.contains(ticketKey) && !spawnerChunkTickets.contains(ticketKey))
                return false;
            redstoneChunkTickets.add(ticketKey);
            return true;
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Redstonefarm chunk ticket kon niet worden toegevoegd: " + identity, root(error));
            return false;
        }
    }

    private void releaseRedstoneChunkTicket(String worldName, int chunkX, int chunkZ) {
        String ticketKey = worldName + "|" + chunkX + "|" + chunkZ;
        if (!redstoneChunkTickets.remove(ticketKey)
                || autoChestTicketChunks.contains(ticketKey)
                || spawnerChunkTickets.contains(ticketKey)) return;
        try {
            Object world = call(type("org.bukkit.Bukkit"), "getWorld", worldName);
            if (world != null) call(world, "removePluginChunkTicket", chunkX, chunkZ, plugin);
        } catch (Throwable error) {
            logger.log(Level.FINE, "Redstonefarm chunk ticket vrijgeven", root(error));
        }
    }

    private void releaseAllRedstoneChunkTickets() {
        for (String ticketKey : new ArrayList<>(redstoneChunkTickets))
            try {
                String[] parts = ticketKey.split("\\|", -1);
                if (parts.length != 3) continue;
                if (!autoChestTicketChunks.contains(ticketKey) && !spawnerChunkTickets.contains(ticketKey)) {
                    Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
                    if (world != null)
                        call(
                                world,
                                "removePluginChunkTicket",
                                Integer.parseInt(parts[1]),
                                Integer.parseInt(parts[2]),
                                plugin);
                }
            } catch (Throwable error) {
                logger.log(Level.FINE, "Redstonefarm chunk tickets opruimen", root(error));
            }
        redstoneChunkTickets.clear();
    }

    private String redstoneChunkIdentity(String worldName, int chunkX, int chunkZ) {
        return worldName + "|" + chunkX + "|" + chunkZ;
    }

    private String chunkEncoded(String identity) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(identity.getBytes(StandardCharsets.UTF_8));
    }

    private String redstoneChunkProperty(String identity) {
        return REDSTONE_CHUNK_PREFIX + chunkEncoded(identity);
    }

    private int countChunkSlots() {
        int count = 0;
        for (String property : redstoneChunkData.stringPropertyNames())
            if (property.startsWith(REDSTONE_CHUNK_PREFIX)) count++;
        return count;
    }

    private int countChunkLoaders(String owner) {
        int count = 0;
        for (String property : redstoneChunkData.stringPropertyNames())
            if (property.startsWith(CHUNK_OWNER_PREFIX) && owner.equals(redstoneChunkData.getProperty(property)))
                count++;
        return count;
    }

    private void migrateChunkloaders() {
        if (redstoneChunkData.containsKey(CHUNKLOADER_MIGRATION_KEY)) return;
        int removed = 0;
        for (String property : new ArrayList<>(redstoneChunkData.stringPropertyNames())) {
            if (property.startsWith(REDSTONE_CHUNK_PREFIX)
                    || property.startsWith(CHUNK_OWNER_PREFIX)
                    || property.startsWith(CHUNK_BLOCK_PREFIX)) {
                redstoneChunkData.remove(property);
                removed++;
            }
        }
        redstoneChunkData.setProperty(CHUNKLOADER_MIGRATION_KEY, "1");
        saveRedstoneChunkData();
        logger.info("Oude redstonechunks gewist voor het chunkloader-systeem: " + removed + " entries.");
    }

    private String chunkLoaderLocation(Object location) {
        return String.valueOf(call(call(location, "getWorld"), "getName")) + "|" + call(location, "getBlockX") + "|"
                + call(location, "getBlockY") + "|" + call(location, "getBlockZ");
    }

    private Object chunkLoaderItem(int amount) {
        Object item = itemStack("LODESTONE", Math.max(1, Math.min(MAX_STACK, amount)));
        Object meta = call(item, "getItemMeta");
        call(meta, "setDisplayName", "§b§lChunk Loader");
        call(
                meta,
                "setLore",
                List.of(
                        "§7Houdt de chunk waarin je hem plaatst altijd geladen.",
                        "§7Werkt ook als je offline bent en na een herstart.",
                        "§7Breek hem om hem terug te krijgen.",
                        "§7Maximaal §f" + MAX_CHUNKLOADERS_PER_PLAYER + " §7per speler.",
                        "",
                        "§b§lOnzeSMP Chunk Loader"));
        Object pdc = call(meta, "getPersistentDataContainer");
        call(pdc, "set", chunkLoaderItemKey, stringType, "true");
        call(item, "setItemMeta", meta);
        return item;
    }

    private boolean isChunkLoaderItem(Object item) {
        if (item == null) return false;
        try {
            Object meta = call(item, "getItemMeta");
            if (meta == null) return false;
            Object pdc = call(meta, "getPersistentDataContainer");
            Object value = call(pdc, "get", chunkLoaderItemKey, stringType);
            return value != null && "true".equals(String.valueOf(value));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean placeChunkLoader(Object player, Object block) {
        try {
            String id = uuid(player);
            if (countChunkLoaders(id) >= MAX_CHUNKLOADERS_PER_PLAYER) {
                send(player, "§cJe hebt al het maximum van " + MAX_CHUNKLOADERS_PER_PLAYER + " chunkloaders.");
                return false;
            }
            Object location = call(block, "getLocation");
            String worldName = String.valueOf(call(call(location, "getWorld"), "getName"));
            int chunkX = ((Number) call(location, "getBlockX")).intValue() >> 4;
            int chunkZ = ((Number) call(location, "getBlockZ")).intValue() >> 4;
            String identity = redstoneChunkIdentity(worldName, chunkX, chunkZ);
            String property = redstoneChunkProperty(identity);
            if (redstoneChunkData.containsKey(property)) {
                send(player, "§cDeze chunk is al permanent geladen (door staff of een andere chunkloader).");
                return false;
            }
            if (countChunkSlots() >= MAX_ALWAYS_LOADED_REDSTONE_CHUNKS) {
                send(
                        player,
                        "§cDe globale limiet van " + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + " geladen chunks is bereikt.");
                return false;
            }
            if (!acquireRedstoneChunkTicket(identity)) {
                send(player, "§cDe chunk kon niet veilig worden geladen.");
                return false;
            }
            String encoded = chunkEncoded(identity);
            String ownerProperty = CHUNK_OWNER_PREFIX + encoded;
            String blockProperty = CHUNK_BLOCK_PREFIX + encoded;
            redstoneChunkData.setProperty(property, identity);
            redstoneChunkData.setProperty(ownerProperty, id);
            redstoneChunkData.setProperty(blockProperty, chunkLoaderLocation(location));
            if (!saveRedstoneChunkData()) {
                redstoneChunkData.remove(property);
                redstoneChunkData.remove(ownerProperty);
                redstoneChunkData.remove(blockProperty);
                releaseRedstoneChunkTicket(worldName, chunkX, chunkZ);
                send(player, "§cDe chunkloader kon niet worden opgeslagen; plaatsing is geannuleerd.");
                return false;
            }
            send(
                    player,
                    "§aChunk Loader geplaatst! Deze chunk blijft nu altijd geladen. §7(" + countChunkLoaders(id) + "/"
                            + MAX_CHUNKLOADERS_PER_PLAYER + ")");
            return true;
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Chunk Loader plaatsen", root(error));
            send(player, "§cDe chunkloader kon niet worden geplaatst.");
            return false;
        }
    }

    private void tickChunkLoaderBeams() {
        if (redstoneChunkData.isEmpty()) return;
        Object particle = null;
        for (String property : new ArrayList<>(redstoneChunkData.stringPropertyNames())) {
            if (!property.startsWith(CHUNK_BLOCK_PREFIX)) continue;
            String value = redstoneChunkData.getProperty(property);
            if (value == null) continue;
            String[] parts = value.split("\\|", -1);
            if (parts.length != 4) continue;
            try {
                Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
                if (world == null) continue;
                int x = Integer.parseInt(parts[1]);
                int y = Integer.parseInt(parts[2]);
                int z = Integer.parseInt(parts[3]);
                if (particle == null) particle = enumValue("org.bukkit.Particle", "END_ROD");
                Object base =
                        construct(type("org.bukkit.Location"), world, (double) x + 0.5, (double) y, (double) z + 0.5);
                call(world, "spawnParticle", particle, base, 2, 0.05, 0.05, 0.05, 0.0);
                for (int i = 1; i <= 10; i += 2) {
                    Object spot = construct(
                            type("org.bukkit.Location"), world, (double) x + 0.5, (double) y + i, (double) z + 0.5);
                    call(world, "spawnParticle", particle, spot, 1, 0.04, 0.04, 0.04, 0.0);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private void showAutoSellMoney(Object sender, String playerName) {
        try {
            if (playerName != null) {
                Object target = findPlayerOrOffline(playerName);
                String id = uuid(target);
                Object nameValue = call(target, "getName");
                String displayName = nameValue == null ? playerName : String.valueOf(nameValue);
                send(
                        sender,
                        "§eAutomatische verkoop totaal voor §f" + displayName + "§e: §a$"
                                + MONEY.format(autoEarnings(id)));
                return;
            }
            Map<String, Double> earnings = new HashMap<>();
            double overall = 0;
            for (String property : sellChestData.stringPropertyNames()) {
                if (!property.startsWith(AUTO_EARNINGS_PREFIX)) continue;
                String id = property.substring(AUTO_EARNINGS_PREFIX.length());
                double amount = parseDouble(sellChestData.getProperty(property), 0);
                if (amount <= 0 || !Double.isFinite(amount)) continue;
                earnings.put(id, amount);
                overall += amount;
            }
            if (earnings.isEmpty()) {
                send(sender, "§7Er zijn nog geen Auto Sell Chest- of Sell Hopper-uitbetalingen geregistreerd.");
                return;
            }
            List<Map.Entry<String, Double>> ranking = new ArrayList<>(earnings.entrySet());
            ranking.sort((first, second) -> Double.compare(second.getValue(), first.getValue()));
            send(sender, "§6§lAutomatische verkoop §8(Auto Sell Chest + Sell Hopper, per speler)");
            int shown = Math.min(20, ranking.size());
            for (int i = 0; i < shown; i++) {
                Map.Entry<String, Double> entry = ranking.get(i);
                String name = sellChestData.getProperty(AUTO_EARNINGS_NAME_PREFIX + entry.getKey());
                if (name == null || name.isBlank()) {
                    Object offline = offlinePlayer(entry.getKey());
                    Object offlineName = offline == null ? null : call(offline, "getName");
                    name = offlineName == null ? entry.getKey() : String.valueOf(offlineName);
                }
                send(sender, "§e#" + (i + 1) + " §f" + name + " §8» §a$" + MONEY.format(entry.getValue()));
            }
            send(
                    sender,
                    "§7Totaal uitbetaald: §a$" + MONEY.format(overall)
                            + (ranking.size() > shown ? " §8(Top 20 van " + ranking.size() + " spelers)" : ""));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Auto Sell Chest money command", root(error));
            send(sender, "§cDe opbrengsten van Auto Sell Chest en Sell Hopper konden niet worden geladen.");
        }
    }

    private Object findPlayerOrOffline(String playerName) {
        Object bukkit = type("org.bukkit.Bukkit");
        Object exact = call(bukkit, "getPlayerExact", playerName);
        if (exact != null) return exact;
        Object onlinePlayers = call(bukkit, "getOnlinePlayers");
        if (onlinePlayers instanceof Iterable<?> players)
            for (Object player : players)
                if (String.valueOf(call(player, "getName")).equalsIgnoreCase(playerName)) return player;
        return call(bukkit, "getOfflinePlayer", playerName);
    }

    private double autoEarnings(String playerId) {
        return parseDouble(sellChestData.getProperty(AUTO_EARNINGS_PREFIX + playerId), 0);
    }

    private double recordAutoEarnings(String playerId, double earned) {
        if (earned <= 0 || !Double.isFinite(earned)) return autoEarnings(playerId);
        double total = autoEarnings(playerId) + earned;
        if (!Double.isFinite(total)) return autoEarnings(playerId);
        sellChestData.setProperty(AUTO_EARNINGS_PREFIX + playerId, Double.toString(total));
        Object recipient = offlinePlayer(playerId);
        if (recipient != null) {
            Object name = call(recipient, "getName");
            if (name != null) sellChestData.setProperty(AUTO_EARNINGS_NAME_PREFIX + playerId, String.valueOf(name));
        }
        sellChestDirty = true;
        return total;
    }

    private List<String> trustedIds(String key) {
        List<String> ids = new ArrayList<>();
        String raw = sellChestData.getProperty(key + ".trust", "");
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (id.isEmpty() || containsIgnoreCase(ids, id)) continue;
            ids.add(id);
        }
        return ids;
    }

    private void setTrustedIds(String key, List<String> ids) {
        if (ids.isEmpty()) sellChestData.remove(key + ".trust");
        else sellChestData.setProperty(key + ".trust", String.join(",", ids));
    }

    private void restoreTrust(String key, String oldTrust) {
        if (oldTrust == null) sellChestData.remove(key + ".trust");
        else sellChestData.setProperty(key + ".trust", oldTrust);
        sellChestDirty = true;
    }

    private static boolean containsIgnoreCase(List<String> ids, String id) {
        for (String known : ids) if (known.equalsIgnoreCase(id)) return true;
        return false;
    }

    /** UUID's van spelers die deze geplaatste spawner mogen openen. */
    private List<String> spawnerTrustedIds(String key) {
        List<String> ids = new ArrayList<>();
        String raw = data.getProperty(key + ".trust", "");
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (id.isEmpty() || containsIgnoreCase(ids, id)) continue;
            ids.add(id);
        }
        return ids;
    }

    private void setSpawnerTrustedIds(String key, List<String> ids) {
        if (ids.isEmpty()) data.remove(key + ".trust");
        else data.setProperty(key + ".trust", String.join(",", ids));
        dirty = true;
    }

    private void restoreSpawnerTrust(String key, String oldTrust) {
        if (oldTrust == null) data.remove(key + ".trust");
        else data.setProperty(key + ".trust", oldTrust);
        dirty = true;
    }

    private boolean isTeamMode(String key) {
        return Boolean.parseBoolean(sellChestData.getProperty(key + ".team", "false"));
    }

    private Properties teamData() {
        try {
            if (teamDataField == null) {
                Field field = type(TEAM_SYSTEM).getDeclaredField("teams");
                field.setAccessible(true);
                teamDataField = field;
            }
            Object value = teamDataField.get(null);
            return value instanceof Properties ? (Properties) value : null;
        } catch (Throwable error) {
            logger.log(Level.FINE, "Teamdata niet beschikbaar", root(error));
            return null;
        }
    }

    private String teamIdForPlayer(String playerId) {
        Properties teams = teamData();
        if (teams == null || playerId == null || playerId.isBlank()) return null;
        String teamId = teams.getProperty("player." + playerId + ".team");
        if (teamId == null || teamId.isBlank()) return null;
        return teams.getProperty("team." + teamId + ".name") == null ? null : teamId;
    }

    private String teamDisplayName(String teamId) {
        Properties teams = teamData();
        String name = teams == null ? null : teams.getProperty("team." + teamId + ".name", teamId);
        return name == null ? teamId : name;
    }

    private boolean addToTeamBank(String teamId, double amount) {
        if (teamId == null || amount <= 0 || !Double.isFinite(amount)) return false;
        Properties teams = teamData();
        if (teams == null || teams.getProperty("team." + teamId + ".name") == null) return false;
        String key = "team." + teamId + ".balance";
        double current = parseDouble(teams.getProperty(key), 0);
        double updated = current + amount;
        if (!Double.isFinite(updated)) return false;
        teams.setProperty(key, Double.toString(updated));
        try {
            if (saveTeamsMethod == null) {
                Method method = type(TEAM_SYSTEM).getDeclaredMethod("saveTeams");
                method.setAccessible(true);
                saveTeamsMethod = method;
            }
            saveTeamsMethod.invoke(null);
            return true;
        } catch (Throwable error) {
            teams.setProperty(key, Double.toString(current));
            logger.log(Level.WARNING, "Teambank kon niet worden opgeslagen", root(error));
            return false;
        }
    }

    /** Divides the proceeds equally over the owner and every trusted player. Returns null when a payout failed. */
    private Map<String, Double> payAutoSaleShares(String ownerId, List<String> trusted, double total) {
        List<String> recipients = new ArrayList<>();
        recipients.add(ownerId);
        for (String trustId : trusted) {
            if (trustId.equalsIgnoreCase(ownerId) || containsIgnoreCase(recipients, trustId)) continue;
            recipients.add(trustId);
        }
        List<String> paidIds = new ArrayList<>();
        List<Double> paidAmounts = new ArrayList<>();
        Map<String, Double> shares = new LinkedHashMap<>();
        double share = total / recipients.size();
        try {
            for (int i = 0; i < recipients.size(); i++) {
                String recipientId = recipients.get(i);
                double amount = i == 0 ? total - share * (recipients.size() - 1) : share;
                Object recipient = offlinePlayer(recipientId);
                if (recipient == null || !deposit(recipient, amount)) {
                    rollbackAutoSalePayout(paidIds, paidAmounts);
                    return null;
                }
                paidIds.add(recipientId);
                paidAmounts.add(amount);
                shares.put(recipientId, amount);
            }
            return shares;
        } catch (Throwable error) {
            rollbackAutoSalePayout(paidIds, paidAmounts);
            logger.log(Level.WARNING, "Auto Sell Chest uitbetaling mislukt", root(error));
            return null;
        }
    }

    private void rollbackAutoSalePayout(List<String> paidIds, List<Double> paidAmounts) {
        for (int i = paidIds.size() - 1; i >= 0; i--) {
            Object player = offlinePlayer(paidIds.get(i));
            if (player == null || !withdrawOffline(player, paidAmounts.get(i)))
                logger.severe("Auto Sell Chest kon een gedeeltelijke uitbetaling niet terugdraaien: " + paidIds.get(i));
        }
    }

    private static double parseDouble(String value, double fallback) {
        try {
            return value == null ? fallback : Double.parseDouble(value);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private void start() throws Exception {
        Files.createDirectories(dataFile.getParent());
        Files.createDirectories(sellChestFolder);
        Files.createDirectories(redstoneChunkFolder);
        loadPropertiesWithBackup(data, dataFile, dataBackupFile, "GemShop spawnerdata");
        if (Files.exists(dataFile) && !Files.exists(dataBackupFile))
            try {
                copyFileAtomically(dataFile, dataBackupFile);
            } catch (IOException error) {
                logger.log(Level.WARNING, "Eerste back-up van GemShop spawnerdata kon niet worden gemaakt.", error);
            }
        if (Files.exists(sellChestFile))
            try (var in = Files.newInputStream(sellChestFile)) {
                sellChestData.load(in);
            }
        if (Files.exists(redstoneChunkFile))
            try (var in = Files.newInputStream(redstoneChunkFile)) {
                redstoneChunkData.load(in);
            }
        List<String> legacySellChestProperties = new ArrayList<>();
        for (String property : data.stringPropertyNames())
            if (property.startsWith(AUTO_CHEST_PREFIX)) {
                legacySellChestProperties.add(property);
                if (!sellChestData.containsKey(property))
                    sellChestData.setProperty(property, data.getProperty(property));
            }
        if (!legacySellChestProperties.isEmpty()) {
            sellChestDirty = true;
            if (saveSellChestData()) {
                for (String property : legacySellChestProperties) data.remove(property);
                dirty = true;
                if (!saveNow())
                    logger.warning(
                            "Oude Auto Sell Chest-data is gekopieerd, maar kon nog niet uit het spawnerbestand worden verwijderd.");
            } else
                logger.warning(
                        "Oude Auto Sell Chest-data blijft in het spawnerbestand staan totdat de nieuwe sellchests-map opgeslagen kan worden.");
        }
        if (Files.exists(rewardFile))
            try (var in = Files.newInputStream(rewardFile)) {
                rewardData.load(in);
            } catch (IOException | IllegalArgumentException error) {
                logger.log(Level.WARNING, "Gem-beloningen konden niet worden geladen; de teller start opnieuw.", error);
                rewardData.clear();
            }
        for (String property : data.stringPropertyNames()) {
            if (property.startsWith(PREFIX) && property.endsWith(".type"))
                locations.add(property.substring(0, property.length() - 5));
        }
        for (String property : sellChestData.stringPropertyNames())
            if (property.startsWith(AUTO_CHEST_PREFIX) && property.endsWith(".owner"))
                autoChestLocations.add(property.substring(0, property.length() - 6));
        for (String property : sellChestData.stringPropertyNames())
            if (property.startsWith(SELL_HOPPER_PREFIX) && property.endsWith(".owner"))
                sellHopperLocations.add(property.substring(0, property.length() - 6));
        rebuildItemCache();
        refreshLocationIndex();
        refreshAutoChestIndex();
        refreshSellHopperIndex();
        ensureSpawnerConfig();
        ensureMobDropSellPrices();
        Class<?> keyType = type("org.bukkit.NamespacedKey");
        this.typeKey = construct(keyType, plugin, "gemshop_spawner_type");
        this.autoChestItemKey = construct(keyType, plugin, "gemshop_autosell_chest");
        this.sellHopperItemKey = construct(keyType, plugin, "gemshop_sell_hopper");
        this.redstoneSelectionItemKey = construct(keyType, plugin, "redstone_farm_selector");
        this.chunkLoaderItemKey = construct(keyType, plugin, "gemshop_chunkloader");
        this.stringType = field(type("org.bukkit.persistence.PersistentDataType"), "STRING");

        registerCommand("autosellchest");
        registerCommand("autosellhoppers");
        registerCommand("sellchest");
        registerCommand("sellhoppers");
        registerCommand("redstonechunk");
        registerCommand("redstoneonline");
        registerCommand("autosellnotify");
        migrateChunkloaders();
        loadRedstoneChunkTickets();
        loadSpawnerChunkTickets();
        if (dirty && !saveNow())
            logger.warning(
                    "Herstelde spawnerdata blijft voorlopig in geheugen staan; de automatische opslag probeert opnieuw.");

        listen("org.bukkit.event.block.BlockPlaceEvent", "HIGHEST", this::onPlace);
        listen("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", this::onInteract);
        listen("org.bukkit.event.world.WorldLoadEvent", "MONITOR", this::onSpawnerWorldLoad);
        listen("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", this::onRedstoneSelectorQuit);
        listen("org.bukkit.event.block.BlockBreakEvent", "HIGHEST", this::onBreak);
        listen("org.bukkit.event.entity.SpawnerSpawnEvent", "HIGHEST", this::onSpawnerSpawn);
        listen("org.bukkit.event.block.BlockDispenseEvent", "MONITOR", this::onBlockDispense);
        listen("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", this::onInventoryClick);
        listen("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", this::onInventoryDrag);
        listen("org.bukkit.event.inventory.InventoryCloseEvent", "MONITOR", this::onInventoryClose);
        listen("org.bukkit.event.inventory.InventoryOpenEvent", "HIGHEST", this::onSellChestOpen);
        listen("org.bukkit.event.inventory.InventoryMoveItemEvent", "HIGHEST", this::onSellChestMove);
        listen("org.bukkit.event.block.BlockExplodeEvent", "HIGHEST", this::onBlockExplode);
        listen("org.bukkit.event.entity.EntityExplodeEvent", "HIGHEST", this::onEntityExplode);
        listen("org.bukkit.event.player.AsyncPlayerChatEvent", "MONITOR", this::onRewardChat);
        listen("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", this::onGemRewardJoin);
        listen("org.bukkit.event.entity.EntityDeathEvent", "MONITOR", this::onMobRewardDeath);
        listenVoteRewards();
        listen("org.bukkit.event.server.PluginDisableEvent", "MONITOR", this::onDisable);

        call(call(type("org.bukkit.Bukkit"), "getScheduler"), "runTaskTimer", plugin, (Runnable) this::tick, 1L, 1L);
        call(
                call(type("org.bukkit.Bukkit"), "getScheduler"),
                "runTaskTimer",
                plugin,
                (Runnable) this::tickChunkLoaderBeams,
                40L,
                20L);
        logger.info("GemShop spawners geladen: plaatsbaar, eigen opslag, hopper, XP en upgrades.");
    }

    private void openShopGui(Object player) {
        try {
            Object inventory = inventory(54, "§b§lGemShop §8• §fSpawners");
            border(inventory, "CYAN_STAINED_GLASS_PANE", "§b");
            set(
                    inventory,
                    4,
                    icon(
                            "AMETHYST_SHARD",
                            1,
                            "§b§lJouw Gems",
                            List.of("§7Saldo: §d" + gems(player), "", "§7Spawner- en upgradeprijzen zijn 50% lager.")));
            String[] types = {"zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton"};
            int[] slots = {10, 12, 14, 28, 30, 32};
            for (int i = 0; i < types.length; i++) {
                Object def = spawnerDef(types[i]);
                long price = gemPurchasePrice(def);
                String name = stringField(def, "name");
                String material = stringField(def, "icon");
                int interval = Math.max(1, numberField(def, "intervalSec").intValue());
                int xp = Math.max(0, numberField(def, "xpPerCycle").intValue());
                long capacity = Math.max(0, numberField(def, "capacity").longValue());
                set(
                        inventory,
                        slots[i],
                        icon(
                                material,
                                1,
                                "§e§l" + name + " Spawner",
                                List.of(
                                        "§7Prijs: §d" + price + " Gems",
                                        "§7Productie: §f" + interval + " sec.",
                                        "§7XP per cyclus: §f" + xp,
                                        "§7Opslag: §f" + capacity + " items",
                                        "",
                                        "§aKlik om een plaatsbare spawner te kopen.")));
            }
            set(
                    inventory,
                    16,
                    autoSellChestItem(
                            1,
                            "§6§lAuto Sell Chest",
                            List.of(
                                    "§7Prijs: §d200 Gems",
                                    "§7Verkoopt automatisch items uit deze chest.",
                                    "§7Opbrengst gaat naar de plaatser, ook offline.",
                                    "§7Trust: §f/autosellchest trust <speler> §8(meerdere)",
                                    "§7Teambank: §f/autosellchest team",
                                    "",
                                    "§aKlik om te kopen.")));
            set(
                    inventory,
                    25,
                    sellHopperItem(
                            1,
                            "§b§lSell Hopper",
                            List.of(
                                    "§7Prijs: §d500 Gems",
                                    "§7Verkoopt automatisch items die in de hopper komen.",
                                    "§7Opbrengst gaat naar de plaatser, ook offline.",
                                    "§7Trust: §f/autosellhoppers trust <speler> §8(meerdere)",
                                    "§7Teambank: §f/autosellhoppers team",
                                    "",
                                    "§aKlik om te kopen.")));
            set(
                    inventory,
                    20,
                    icon(
                            "LODESTONE",
                            1,
                            "§b§lChunk Loader",
                            List.of(
                                    "§7Prijs: §d" + CHUNKLOADER_PRICE + " Gems",
                                    "§7Plaats hem in een chunk om die altijd geladen te houden.",
                                    "§7Werkt ook als je offline bent en na een herstart.",
                                    "§7Maximaal §f" + MAX_CHUNKLOADERS_PER_PLAYER + " §7per speler.",
                                    "",
                                    "§aKlik om te kopen.")));
            for (int i = 0; i < CRATE_KEY_OFFERS.length; i++) {
                String[] offer = CRATE_KEY_OFFERS[i];
                long price = Long.parseLong(offer[1]);
                set(
                        inventory,
                        CRATE_KEY_SLOTS[i],
                        icon(
                                "TRIPWIRE_HOOK",
                                1,
                                offer[2] + "§l" + offer[3] + " Key",
                                List.of(
                                        "§7Prijs: §d" + price + " Gems",
                                        "§7OnzeSMP Crate Key",
                                        "§7Gebruik bij: " + offer[2] + offer[3],
                                        "",
                                        "§aKlik om te kopen.")));
            }
            set(
                    inventory,
                    40,
                    icon(
                            "END_ROD",
                            1,
                            "§b§lCRATE KEYS",
                            List.of(
                                    "§7Koop keys voor de OnzeSMP crates.",
                                    "§7Rechtsklik de bijbehorende crate om te openen.")));
            set(
                    inventory,
                    49,
                    icon(
                            "BOOK",
                            1,
                            "§b§lGems verdienen",
                            List.of(
                                    "§720 chatberichten: §f+200 Gems (max. 5 keer per dag)",
                                    "§7Dagelijkse login: §f+50 Gems",
                                    "§725 monsters verslaan: §f+25 Gems (max. 4 keer per dag)",
                                    "§7Stemmen: §f+50 Gems per geldige stem.",
                                    "",
                                    "§7Rechtsklik opent het spawner-menu.",
                                    "§7Shift-rechtsklik met hetzelfde type stapelt spawners.")));
            call(player, "openInventory", inventory);
            menus.put(inventory, new MenuSession(null, "shop"));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "GemShop spawner menu", root(error));
            send(player, "§cDe spawnerwinkel kon niet worden geopend.");
        }
    }

    private void onPlace(Object event) {
        try {
            if (cancelled(event)) return;
            Object item = call(event, "getItemInHand");
            if (isChunkLoaderItem(item)) {
                Object player = call(event, "getPlayer");
                Object block = call(event, "getBlockPlaced");
                if (!placeChunkLoader(player, block)) cancel(event);
                return;
            }
            if (isSellHopperItem(item)) {
                Object player = call(event, "getPlayer");
                Object block = call(event, "getBlockPlaced");
                String hopperKey = sellHopperKey(call(block, "getLocation"));
                sellChestData.setProperty(hopperKey + ".owner", uuid(player));
                sellHopperLocations.add(hopperKey);
                sellHopperIndexDirty = true;
                sellChestDirty = true;
                if (!saveSellChestData()) {
                    sellChestData.remove(hopperKey + ".owner");
                    sellHopperLocations.remove(hopperKey);
                    sellHopperIndexDirty = true;
                    saveSellChestData();
                    cancel(event);
                    send(player, "§cSell Hopper kon niet worden opgeslagen; plaatsing is geannuleerd.");
                } else send(player, "§aSell Hopper geplaatst! Items worden automatisch verkocht voor de Shop-prijs.");
                return;
            }
            if (isAutoSellChestItem(item)) {
                Object player = call(event, "getPlayer");
                Object block = call(event, "getBlockPlaced");
                String chestKey = autoChestKey(call(block, "getLocation"));
                sellChestData.setProperty(chestKey + ".owner", uuid(player));
                sellChestData.remove(chestKey + ".trust");
                sellChestData.remove(chestKey + ".team");
                autoChestLocations.add(chestKey);
                autoChestIndexDirty = true;
                sellChestDirty = true;
                if (!saveSellChestData()) {
                    removeAutoChestData(chestKey);
                    saveSellChestData();
                    cancel(event);
                    send(player, "§cAuto Sell Chest kon niet worden opgeslagen; plaatsing is geannuleerd.");
                } else send(player, "§aAuto Sell Chest geplaatst! Items worden automatisch verkocht.");
                return;
            }
            String spawnerType = itemType(item);
            if (spawnerType == null) return;
            Object player = call(event, "getPlayer");
            Object block = call(event, "getBlockPlaced");
            Object loc = call(block, "getLocation");
            String key = key(loc);
            data.setProperty(key + ".type", spawnerType);
            data.setProperty(key + ".stack-count", "1");
            data.setProperty(key + ".owner", uuid(player));
            data.setProperty(key + ".enabled", "true");
            data.setProperty(key + ".xp", "0");
            data.setProperty(key + ".capacity-level", "0");
            data.setProperty(key + ".speed-level", "0");
            data.setProperty(key + ".last", Long.toString(System.currentTimeMillis()));
            locations.add(key);
            itemCache.putIfAbsent(key, new HashMap<>());
            locationIndexDirty = true;
            Object state = call(block, "getState");
            setSpawnerEntity(state, spawnerType, true);
            dirty = true;
            if (!saveNow()) {
                removeData(key);
                cancel(event);
                send(player, "§cSpawnerdata kon niet worden opgeslagen; plaatsing is geannuleerd.");
            } else if (!acquireSpawnerChunkTicket(loc)) {
                send(player, "§eSpawner geplaatst, maar de limiet van 100 geladen spawnerchunks is bereikt.");
            }
        } catch (Throwable error) {
            try {
                if (isAutoSellChestItem(call(event, "getItemInHand"))) cancel(event);
            } catch (Throwable ignored) {
            }
            logger.log(Level.WARNING, "Plaatsen GemShop spawner", root(error));
        }
    }

    private void onInteract(Object event) {
        try {
            if (cancelled(event)) return;
            Object hand = call(event, "getHand");
            if (hand != null && !"HAND".equals(String.valueOf(hand))) return;
            String action = String.valueOf(call(event, "getAction"));
            Object player = call(event, "getPlayer");
            if ("LEFT_CLICK_BLOCK".equals(action)
                    && isRedstoneSelectionTool(call(call(player, "getInventory"), "getItemInMainHand"))) {
                cancel(event);
                selectRedstoneCorner(player, call(event, "getClickedBlock"));
                return;
            }
            if (!"RIGHT_CLICK_BLOCK".equals(action)) return;
            Object block = call(event, "getClickedBlock");
            if (block == null || !"SPAWNER".equals(String.valueOf(call(block, "getType")))) return;
            String key = key(call(block, "getLocation"));
            if (!data.containsKey(key + ".type")) return;
            if ((Boolean) call(player, "isSneaking")) {
                Object inventory = call(player, "getInventory");
                Object heldItem = call(inventory, "getItemInMainHand");
                String heldType = itemType(heldItem);
                if (heldType != null) {
                    cancel(event);
                    if (!canManage(player, key)) {
                        send(player, "§cAlleen de eigenaar of staff kan deze spawner stapelen.");
                        return;
                    }
                    String placedType = data.getProperty(key + ".type");
                    if (!heldType.equalsIgnoreCase(placedType)) {
                        send(player, "§cJe kunt alleen hetzelfde soort spawners stapelen.");
                        return;
                    }
                    addSpawnerToStack(player, inventory, heldItem, key, heldType);
                }
                return;
            }
            if (!canOpenSpawner(player, key)) {
                cancel(event);
                send(player, "§cAlleen de eigenaar, trusted spelers of staff kunnen deze spawner openen.");
                return;
            }
            cancel(event);
            openMain(player, key);
        } catch (Throwable error) {
            logger.log(Level.WARNING, "GemShop spawner interactie", root(error));
        }
    }

    private void onRedstoneSelectorQuit(Object event) {
        try {
            redstoneSelections.remove(uuid(call(event, "getPlayer")));
        } catch (Throwable ignored) {
        }
    }

    private void onBreak(Object event) {
        try {
            Object block = call(event, "getBlock");
            Object breakLocation = call(block, "getLocation");
            String worldName = String.valueOf(call(call(breakLocation, "getWorld"), "getName"));
            int chunkX = ((Number) call(breakLocation, "getBlockX")).intValue() >> 4;
            int chunkZ = ((Number) call(breakLocation, "getBlockZ")).intValue() >> 4;
            String chunkIdentity = redstoneChunkIdentity(worldName, chunkX, chunkZ);
            String encoded = chunkEncoded(chunkIdentity);
            String blockProperty = CHUNK_BLOCK_PREFIX + encoded;
            String storedLocation = redstoneChunkData.getProperty(blockProperty);
            if (storedLocation != null && storedLocation.equals(chunkLoaderLocation(breakLocation))) {
                if (cancelled(event)) return;
                String property = redstoneChunkProperty(chunkIdentity);
                String ownerProperty = CHUNK_OWNER_PREFIX + encoded;
                String chunkValue = redstoneChunkData.getProperty(property);
                String owner = redstoneChunkData.getProperty(ownerProperty);
                redstoneChunkData.remove(property);
                redstoneChunkData.remove(ownerProperty);
                redstoneChunkData.remove(blockProperty);
                if (!saveRedstoneChunkData()) {
                    if (chunkValue != null) redstoneChunkData.setProperty(property, chunkValue);
                    if (owner != null) redstoneChunkData.setProperty(ownerProperty, owner);
                    redstoneChunkData.setProperty(blockProperty, storedLocation);
                    send(call(event, "getPlayer"), "§cOpslag mislukt; de Chunk Loader blijft staan.");
                    return;
                }
                cancel(event);
                call(block, "setType", enumValue("org.bukkit.Material", "AIR"));
                releaseRedstoneChunkTicket(worldName, chunkX, chunkZ);
                call(call(block, "getWorld"), "dropItemNaturally", breakLocation, chunkLoaderItem(1));
                send(call(event, "getPlayer"), "§aChunk Loader verwijderd en teruggegeven.");
                return;
            }
            String key = key(breakLocation);
            String chestKey = autoChestKey(breakLocation);
            String hopperKey = sellHopperKey(breakLocation);
            if (sellChestData.containsKey(hopperKey + ".owner")) {
                if (cancelled(event)) return;
                Object player = call(event, "getPlayer");
                if (!canManageSellHopper(player, hopperKey)) {
                    cancel(event);
                    send(player, "§cAlleen de eigenaar of staff kan deze Sell Hopper verwijderen.");
                    return;
                }
                cancel(event);
                processSellHopper(hopperKey);
                Map<String, String> hopperDataSnapshot = snapshotSellHopperData(hopperKey);
                Object inventory = call(call(block, "getState"), "getInventory");
                Object originalContents = call(inventory, "getContents");
                List<Object> remaining = new ArrayList<>();
                for (int i = 0; i < Array.getLength(originalContents); i++) {
                    Object stack = Array.get(originalContents, i);
                    if (stack != null && ((Number) call(stack, "getAmount")).intValue() > 0) {
                        remaining.add(call(stack, "clone"));
                        call(inventory, "setItem", i, null);
                    }
                }
                removeSellHopperData(hopperKey);
                if (!saveSellChestData()) {
                    restoreSellHopperData(hopperKey, hopperDataSnapshot);
                    saveSellChestData();
                    call(inventory, "setContents", originalContents);
                    send(player, "§cOpslag mislukt; de Sell Hopper is behouden.");
                    return;
                }
                Object location = call(block, "getLocation");
                call(block, "setType", enumValue("org.bukkit.Material", "AIR"));
                for (Object stack : remaining) call(call(block, "getWorld"), "dropItemNaturally", location, stack);
                call(
                        call(block, "getWorld"),
                        "dropItemNaturally",
                        location,
                        sellHopperItem(
                                1, "§b§lSell Hopper", List.of("§7Verkoopt items automatisch voor de Shop-prijs.")));
                send(player, "§aSell Hopper verwijderd. Niet-verkoopbare items zijn veilig gedropt.");
                return;
            }
            if (sellChestData.containsKey(chestKey + ".owner")) {
                if (cancelled(event)) return;
                Object player = call(event, "getPlayer");
                if (!canManageAutoChest(player, chestKey)) {
                    cancel(event);
                    send(player, "§cAlleen de eigenaar of staff kan deze Auto Sell Chest verwijderen.");
                    return;
                }
                cancel(event);
                processAutoSellChest(chestKey);
                Object inventory = call(call(block, "getState"), "getBlockInventory");
                Object contents = call(inventory, "getContents");
                Object originalContents = contents;
                List<Object> remaining = new ArrayList<>();
                for (int i = 0; i < Array.getLength(contents); i++) {
                    Object stack = Array.get(contents, i);
                    if (stack != null && ((Number) call(stack, "getAmount")).intValue() > 0) {
                        remaining.add(call(stack, "clone"));
                        call(inventory, "setItem", i, null);
                    }
                }
                Map<String, String> snapshot = snapshotAutoChestData(chestKey);
                removeAutoChestData(chestKey);
                if (!saveSellChestData()) {
                    restoreAutoChestData(chestKey, snapshot);
                    saveSellChestData();
                    call(inventory, "setContents", originalContents);
                    send(player, "§cOpslag mislukt; de Auto Sell Chest is behouden.");
                    return;
                }
                Object location = call(block, "getLocation");
                call(block, "setType", enumValue("org.bukkit.Material", "AIR"));
                for (Object stack : remaining) call(call(block, "getWorld"), "dropItemNaturally", location, stack);
                call(
                        call(block, "getWorld"),
                        "dropItemNaturally",
                        location,
                        autoSellChestItem(
                                1, "§6§lAuto Sell Chest", List.of("§7Verkoopt automatisch items uit deze chest.")));
                releaseUnusedAutoChestChunk(chestKey);
                send(player, "§aAuto Sell Chest verwijderd. Niet-verkoopbare items zijn veilig gedropt.");
                return;
            }
            if (!data.containsKey(key + ".type")) return;
            if (cancelled(event)) return;
            Object player = call(event, "getPlayer");
            if (!canManage(player, key)) {
                cancel(event);
                send(player, "§cAlleen de eigenaar of staff kan deze spawner verwijderen.");
                return;
            }
            cancel(event);
            if (destroySpawner(block, key, call(block, "getLocation"), true))
                send(player, "§aSpawner verwijderd. De opgeslagen items en XP zijn veilig uitgegeven.");
            else
                send(player, "§cOpslag kon niet worden opgeslagen; de spawner is behouden. Probeer het later opnieuw.");
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Verwijderen GemShop spawner", root(error));
        }
    }

    private void onSpawnerSpawn(Object event) {
        try {
            Object block = call(call(event, "getSpawner"), "getBlock");
            String key = key(call(block, "getLocation"));
            if (data.containsKey(key + ".type") && !bool(key + ".enabled", true)) cancel(event);
        } catch (Throwable ignored) {
        }
    }

    private void onBlockExplode(Object event) {
        preserveExplodedSpawners(event);
    }

    private void onEntityExplode(Object event) {
        preserveExplodedSpawners(event);
    }

    private void onRewardChat(Object event) {
        try {
            if (cancelled(event)) return;
            Object player = call(event, "getPlayer");
            String message = String.valueOf(call(event, "getMessage")).trim();
            if (message.length() < 2 || message.startsWith("/")) return;
            String id = uuid(player);
            String normalized = message.toLowerCase(Locale.ROOT);
            boolean reward = false;
            boolean persisted = true;
            synchronized (rewardLock) {
                long now = System.currentTimeMillis();
                if (now - lastChatAt.getOrDefault(id, 0L) < 5000L || normalized.equals(lastChatMessage.get(id))) return;
                lastChatAt.put(id, now);
                lastChatMessage.put(id, normalized);

                String today = rewardDate();
                resetDailyCounter(id, "chat", today);
                int claimed = rewardInt(id + ".chat-claimed", 0);
                if (claimed >= 5) return;
                int count = rewardInt(id + ".chat-count", 0) + 1;
                if (count >= 20) {
                    count -= 20;
                    claimed++;
                    rewardData.setProperty(id + ".chat-claimed", Integer.toString(claimed));
                    reward = true;
                }
                rewardData.setProperty(id + ".chat-count", Integer.toString(count));
                if (count % 5 == 0 || reward) persisted = saveRewardData();
                if (reward && !persisted) reward = false;
            }
            if (reward)
                runOnMain(() ->
                        giveRewardGems(player, 200, "§7Je hebt 20 chatberichten gestuurd! (maximaal 5 keer per dag)"));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Chat-Gem beloning", root(error));
        }
    }

    private void onGemRewardJoin(Object event) {
        try {
            Object player = call(event, "getPlayer");
            deliverPendingVoteGems(player);
            String id = uuid(player);
            synchronized (rewardLock) {
                String today = rewardDate();
                if (today.equals(rewardData.getProperty(id + ".login-date"))) return;
                String previous = rewardData.getProperty(id + ".login-date");
                rewardData.setProperty(id + ".login-date", today);
                if (!saveRewardData()) {
                    if (previous == null) rewardData.remove(id + ".login-date");
                    else rewardData.setProperty(id + ".login-date", previous);
                    return;
                }
            }
            giveRewardGems(player, 50, "§7Dagelijkse inlogbonus!");
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Dagelijkse Gem-inlogbonus", root(error));
        }
    }

    private void onMobRewardDeath(Object event) {
        try {
            Object mob = call(event, "getEntity");
            if (!type("org.bukkit.entity.Monster").isInstance(mob)) return;
            Object player = call(mob, "getKiller");
            if (player == null) return;
            String id = uuid(player);
            boolean reward = false;
            boolean persisted = true;
            synchronized (rewardLock) {
                resetDailyCounter(id, "mob", rewardDate());
                int claimed = rewardInt(id + ".mob-claimed", 0);
                if (claimed >= 4) return;
                int count = rewardInt(id + ".mob-count", 0) + 1;
                if (count >= 25) {
                    count -= 25;
                    claimed++;
                    rewardData.setProperty(id + ".mob-claimed", Integer.toString(claimed));
                    reward = true;
                }
                rewardData.setProperty(id + ".mob-count", Integer.toString(count));
                if (count % 5 == 0 || reward) persisted = saveRewardData();
                if (reward && !persisted) reward = false;
            }
            if (reward) giveRewardGems(player, 25, "§7Beloning voor 25 verslagen monsters! (maximaal 4 keer per dag)");
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Monsterkill-Gem beloning", root(error));
        }
    }

    private void listenVoteRewards() {
        try {
            Class<?> voteEvent = Class.forName(
                    "com.vexsoftware.votifier.model.VotifierEvent",
                    false,
                    plugin.getClass().getClassLoader());
            listen(voteEvent, "com.vexsoftware.votifier.model.VotifierEvent", "MONITOR", this::onVoteReward);
            logger.info("Gem-beloning voor stemmen gekoppeld aan Votifier/NuVotifier.");
        } catch (ClassNotFoundException ignored) {
            logger.info("Votifier niet gevonden; Gem-beloning voor stemmen is niet actief.");
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Vote-Gem beloning kon niet worden gekoppeld", root(error));
        }
    }

    private void onVoteReward(Object event) {
        try {
            Object vote = call(event, "getVote");
            String username = String.valueOf(call(vote, "getUsername")).trim();
            if (!username.matches("[A-Za-z0-9_]{1,16}")) return;
            runOnMain(() -> awardVoteGems(username));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Vote-Gem event verwerken", root(error));
        }
    }

    private void awardVoteGems(String username) {
        try {
            Object player = call(type("org.bukkit.Bukkit"), "getPlayerExact", username);
            if (player != null) {
                giveRewardGems(player, 50, "§7Bedankt voor je stem!");
                return;
            }
            synchronized (rewardLock) {
                String key = "pending-vote." + username.toLowerCase(Locale.ROOT);
                long pending = rewardLong(key, 0);
                long next = pending > Long.MAX_VALUE - 50 ? Long.MAX_VALUE : pending + 50;
                rewardData.setProperty(key, Long.toString(next));
                saveRewardData();
            }
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Vote-Gem beloning uitbetalen", root(error));
        }
    }

    private void deliverPendingVoteGems(Object player) {
        String key = "pending-vote." + String.valueOf(call(player, "getName")).toLowerCase(Locale.ROOT);
        long pending;
        synchronized (rewardLock) {
            pending = rewardLong(key, 0);
            if (pending <= 0) return;
            rewardData.remove(key);
            if (!saveRewardData()) {
                rewardData.setProperty(key, Long.toString(pending));
                return;
            }
        }
        giveRewardGems(player, pending, "§7Je stem-Gems zijn opgehaald!");
    }

    private void giveRewardGems(Object player, long amount, String message) {
        try {
            staticHelper("addGems", player, amount);
            send(player, "§a+" + amount + " Gems §8» " + message);
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Gems uitbetalen mislukt", root(error));
        }
    }

    private void runOnMain(Runnable task) {
        Object scheduler = call(type("org.bukkit.Bukkit"), "getScheduler");
        call(scheduler, "runTask", plugin, task);
    }

    private String rewardDate() {
        return LocalDate.now(ZoneId.of("Europe/Amsterdam")).toString();
    }

    private void resetDailyCounter(String id, String kind, String today) {
        String dateKey = id + "." + kind + "-date";
        if (today.equals(rewardData.getProperty(dateKey))) return;
        rewardData.setProperty(dateKey, today);
        rewardData.setProperty(id + "." + kind + "-count", "0");
        rewardData.setProperty(id + "." + kind + "-claimed", "0");
    }

    private int rewardInt(String key, int fallback) {
        try {
            return Math.max(0, Integer.parseInt(rewardData.getProperty(key, Integer.toString(fallback))));
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private long rewardLong(String key, long fallback) {
        try {
            return Math.max(0, Long.parseLong(rewardData.getProperty(key, Long.toString(fallback))));
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private boolean saveRewardData() {
        synchronized (rewardLock) {
            try {
                Files.createDirectories(rewardFile.getParent());
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                rewardData.store(bytes, "OnzeSMP Gem rewards and daily limits");
                Path temp = Files.createTempFile(rewardFile.getParent(), "gem-rewards-", ".tmp");
                try {
                    Files.write(temp, bytes.toByteArray());
                    try {
                        Files.move(
                                temp, rewardFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                    } catch (AtomicMoveNotSupportedException error) {
                        Files.move(temp, rewardFile, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(temp);
                }
                return true;
            } catch (IOException error) {
                logger.log(Level.SEVERE, "Gem-beloningen konden niet worden opgeslagen", error);
                return false;
            }
        }
    }

    private void preserveExplodedSpawners(Object event) {
        try {
            if (cancelled(event)) return;
            Object blocks = call(event, "blockList");
            if (!(blocks instanceof List<?> list)) return;
            list.removeIf(block -> {
                try {
                    Object location = call(block, "getLocation");
                    String key = key(location);
                    String worldName = String.valueOf(call(call(location, "getWorld"), "getName"));
                    int chunkX = ((Number) call(location, "getBlockX")).intValue() >> 4;
                    int chunkZ = ((Number) call(location, "getBlockZ")).intValue() >> 4;
                    String stored = redstoneChunkData.getProperty(
                            CHUNK_BLOCK_PREFIX + chunkEncoded(redstoneChunkIdentity(worldName, chunkX, chunkZ)));
                    return data.containsKey(key + ".type")
                            || sellChestData.containsKey(autoChestKey(location) + ".owner")
                            || sellChestData.containsKey(sellHopperKey(location) + ".owner")
                            || (stored != null && stored.equals(chunkLoaderLocation(location)));
                } catch (Throwable ignored) {
                    return false;
                }
            });
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Beschermen spawner bij explosie", root(error));
        }
    }

    private void onInventoryClick(Object event) {
        try {
            Object view = call(event, "getView");
            Object top = call(view, "getTopInventory");
            MenuSession session = menus.get(top);
            if (session == null) return;
            cancel(event);
            Object player = call(event, "getWhoClicked");
            if (!type("org.bukkit.entity.Player").isInstance(player)) return;
            if (session.key != null && !canOpenSpawner(player, session.key)) {
                send(player, "§cJe mag deze spawner niet openen.");
                call(player, "closeInventory");
                return;
            }
            if (!"LEFT".equals(String.valueOf(call(event, "getClick")))) return;
            int slot = ((Number) call(event, "getRawSlot")).intValue();
            if (slot < 0 || slot >= ((Number) call(top, "getSize")).intValue()) return;
            if ("shop".equals(session.mode)) {
                if (slot == 16) {
                    buyAutoSellChest(player);
                    openShopGui(player);
                    return;
                }
                if (slot == 25) {
                    buySellHopper(player);
                    openShopGui(player);
                    return;
                }
                if (slot == 20) {
                    buyChunkLoader(player);
                    openShopGui(player);
                    return;
                }
                for (int i = 0; i < CRATE_KEY_OFFERS.length; i++)
                    if (slot == CRATE_KEY_SLOTS[i]) {
                        buyCrateKey(player, CRATE_KEY_OFFERS[i][0]);
                        openShopGui(player);
                        return;
                    }
                String[] types = {"zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton"};
                int[] slots = {10, 12, 14, 28, 30, 32};
                for (int i = 0; i < slots.length; i++)
                    if (slot == slots[i]) {
                        buy(player, types[i]);
                        openShopGui(player);
                        return;
                    }
            } else if ("main".equals(session.mode)) {
                if (slot == 11) openItems(player, session.key);
                else if (slot == 13) toggleMob(player, session.key);
                else if (slot == 15) summonXp(player, session.key);
                else if (slot == 22) openUpgrades(player, session.key);
                else if (slot == 18) openTrustPicker(player, session.key, 0);
                else if (slot == 26) call(player, "closeInventory");
            } else if ("trust".equals(session.mode)) {
                if (slot == 8) {
                    int page = session.page + 1;
                    if (page * 8 >= session.targets.size()) page = 0;
                    openTrustPicker(player, session.key, page);
                } else if (slot < 8 && slot < session.targets.size()) {
                    toggleSpawnerTrust(player, session.key, session.targets.get(slot));
                    openTrustPicker(player, session.key, session.page);
                }
            } else if ("items".equals(session.mode)) {
                if (slot == 45) openMain(player, session.key);
                else if (slot == 47) sellAll(player, session.key);
                else if (slot == 51) giveAll(player, session.key);
                else if (slot == 49) call(player, "closeInventory");
            } else if ("upgrades".equals(session.mode)) {
                if (slot == 11) upgradeCapacity(player, session.key);
                else if (slot == 15) upgradeSpeed(player, session.key);
                else if (slot == 22) openMain(player, session.key);
            }
        } catch (Throwable error) {
            logger.log(Level.WARNING, "GemShop spawner menuactie", root(error));
        }
    }

    private void onInventoryDrag(Object event) {
        try {
            Object p = call(event, "getWhoClicked");
            Object top = call(call(event, "getView"), "getTopInventory");
            if (!menus.containsKey(top)) return;
            cancel(event);
        } catch (Throwable ignored) {
        }
    }

    private void onInventoryClose(Object event) {
        try {
            menus.remove(call(call(event, "getView"), "getTopInventory"));
        } catch (Throwable ignored) {
        }
    }

    private void onSellChestOpen(Object event) {
        try {
            Object inventory = call(event, "getInventory");
            Object location = call(inventory, "getLocation");
            if (location == null) {
                Object holder = call(inventory, "getHolder");
                location = call(holder, "getLocation");
            }
            if (location == null) return;
            String chestKey = autoChestKey(location);
            Object player = call(event, "getPlayer");
            if (sellChestData.containsKey(chestKey + ".owner") && !canManageAutoChest(player, chestKey)) {
                cancel(event);
                send(player, "§cAlleen de eigenaar of staff kan deze Auto Sell Chest openen.");
                return;
            }
            String hopperKey = sellHopperKey(location);
            if (sellChestData.containsKey(hopperKey + ".owner") && !canManageSellHopper(player, hopperKey)) {
                cancel(event);
                send(player, "§cAlleen de eigenaar of staff kan deze Sell Hopper openen.");
            }
        } catch (Throwable ignored) {
        }
    }

    private void onSellChestMove(Object event) {
        try {
            if (cancelled(event)) return;
            Object source = call(event, "getSource");
            if (autoChestKeyForInventory(source) != null || sellHopperKeyForInventory(source) != null) {
                cancel(event);
                return;
            }

            Object destination = call(event, "getDestination");
            String chestKey = autoChestKeyForInventory(destination);
            String hopperKey = sellHopperKeyForInventory(destination);
            if (chestKey == null && hopperKey == null) return;
            Object movedItem = call(event, "getItem");
            if (movedItem == null || isSpecialGemShopItem(movedItem)) return;
            String material = String.valueOf(call(call(movedItem, "getType"), "name"));
            double price = shopPrice(material);
            if (price <= 0 || !Double.isFinite(price)) return;

            cancel(event);
            String targetKey = chestKey != null ? chestKey : hopperKey;
            boolean toChest = chestKey != null;
            call(call(type("org.bukkit.Bukkit"), "getScheduler"), "runTask", plugin, (Runnable) () -> {
                if (toChest) transferHopperStackToAutoChest(source, targetKey, movedItem);
                else transferHopperStackToSellHopper(source, targetKey, movedItem);
            });
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Hopper-input naar Auto Sell Chest herkennen mislukt", root(error));
        }
    }

    private String autoChestKeyForInventory(Object inventory) {
        Object location = null;
        try {
            location = call(inventory, "getLocation");
        } catch (Throwable ignored) {
        }
        String match = registeredAutoChestAt(location);
        if (match != null) return match;

        Object holder = null;
        try {
            holder = call(inventory, "getHolder");
        } catch (Throwable ignored) {
        }
        try {
            match = registeredAutoChestAt(call(holder, "getLocation"));
        } catch (Throwable ignored) {
        }
        if (match != null) return match;
        for (String sideName : List.of("getLeftSide", "getRightSide"))
            try {
                Object side = call(holder, sideName);
                match = registeredAutoChestAt(call(side, "getLocation"));
                if (match != null) return match;
            } catch (Throwable ignored) {
            }
        return null;
    }

    private String registeredAutoChestAt(Object location) {
        if (location == null) return null;
        String key = autoChestKey(location);
        return sellChestData.containsKey(key + ".owner") ? key : null;
    }

    private String sellHopperKeyForInventory(Object inventory) {
        Object location = null;
        try {
            location = call(inventory, "getLocation");
        } catch (Throwable ignored) {
        }
        String match = registeredSellHopperAt(location);
        if (match != null) return match;
        try {
            match = registeredSellHopperAt(call(call(inventory, "getHolder"), "getLocation"));
        } catch (Throwable ignored) {
        }
        return match;
    }

    private String registeredSellHopperAt(Object location) {
        if (location == null) return null;
        String key = sellHopperKey(location);
        return sellChestData.containsKey(key + ".owner") ? key : null;
    }

    private Object autoSellChestInventory(String chestKey) {
        Object location = autoChestLocation(chestKey);
        if (location == null) return null;
        Object world = call(location, "getWorld");
        Object block = call(
                world,
                "getBlockAt",
                call(location, "getBlockX"),
                call(location, "getBlockY"),
                call(location, "getBlockZ"));
        if (!"CHEST".equals(String.valueOf(call(block, "getType")))) return null;
        return call(call(block, "getState"), "getBlockInventory");
    }

    private Object sellHopperInventory(String hopperKey) {
        Object location = sellHopperLocation(hopperKey);
        if (location == null) return null;
        Object world = call(location, "getWorld");
        int x = ((Number) call(location, "getBlockX")).intValue();
        int y = ((Number) call(location, "getBlockY")).intValue();
        int z = ((Number) call(location, "getBlockZ")).intValue();
        if (!(Boolean) call(world, "isChunkLoaded", x >> 4, z >> 4)) return null;
        Object block = call(world, "getBlockAt", x, y, z);
        if (!"HOPPER".equals(String.valueOf(call(block, "getType")))) return null;
        return call(call(block, "getState"), "getInventory");
    }

    private void transferHopperStackToAutoChest(Object source, String chestKey, Object expectedItem) {
        try {
            if (!sellChestData.containsKey(chestKey + ".owner")) return;
            Object destination = autoSellChestInventory(chestKey);
            if (destination == null) return;
            Object contents = call(source, "getContents");
            for (int slot = 0; slot < Array.getLength(contents); slot++) {
                Object stack = Array.get(contents, slot);
                if (stack == null || isSpecialGemShopItem(stack) || !(Boolean) call(stack, "isSimilar", expectedItem))
                    continue;
                int amount = ((Number) call(stack, "getAmount")).intValue();
                if (amount <= 0) continue;
                String material = String.valueOf(call(call(stack, "getType"), "name"));
                double price = shopPrice(material);
                if (price <= 0 || !Double.isFinite(price)) continue;

                Object transfer = call(stack, "clone");
                Map<?, ?> leftovers = addItem(destination, transfer);
                int moved = amount - (int) Math.min(Integer.MAX_VALUE, leftoverAmount(leftovers));
                if (moved <= 0) return;
                int remaining = amount - moved;
                Object remainder = null;
                if (remaining > 0) {
                    remainder = call(stack, "clone");
                    call(remainder, "setAmount", remaining);
                }
                call(source, "setItem", slot, remainder);
                processAutoSellChest(chestKey);
                return;
            }
        } catch (Throwable error) {
            logger.log(
                    Level.WARNING, "Hopper-stack naar Auto Sell Chest verplaatsen mislukt: " + chestKey, root(error));
        }
    }

    private void transferHopperStackToSellHopper(Object source, String hopperKey, Object expectedItem) {
        try {
            if (!sellChestData.containsKey(hopperKey + ".owner")) return;
            Object destination = sellHopperInventory(hopperKey);
            if (destination == null) return;
            Object contents = call(source, "getContents");
            for (int slot = 0; slot < Array.getLength(contents); slot++) {
                Object stack = Array.get(contents, slot);
                if (stack == null || isSpecialGemShopItem(stack) || !(Boolean) call(stack, "isSimilar", expectedItem))
                    continue;
                int amount = ((Number) call(stack, "getAmount")).intValue();
                if (amount <= 0) continue;
                String material = String.valueOf(call(call(stack, "getType"), "name"));
                double price = shopPrice(material);
                if (price <= 0 || !Double.isFinite(price)) continue;

                Map<?, ?> leftovers = addItem(destination, call(stack, "clone"));
                int moved = amount - (int) Math.min(Integer.MAX_VALUE, leftoverAmount(leftovers));
                if (moved <= 0) return;
                int remaining = amount - moved;
                Object remainder = null;
                if (remaining > 0) {
                    remainder = call(stack, "clone");
                    call(remainder, "setAmount", remaining);
                }
                call(source, "setItem", slot, remainder);
                processSellHopper(hopperKey);
                return;
            }
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Hopper-stack naar Sell Hopper verplaatsen mislukt: " + hopperKey, root(error));
        }
    }

    private void onDisable(Object event) {
        try {
            if (call(event, "getPlugin") != plugin) return;
            saveNow();
            saveSellChestData();
            saveRewardData();
            releaseAllAutoChestChunks();
            releaseAllRedstoneChunkTickets();
            releaseAllSpawnerChunkTickets();
            pendingDispenses.clear();
            currentlyBoostingDispensers.clear();
            menus.clear();
            redstoneSelections.clear();
            active = null;
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Opslaan GemShop spawners", root(error));
        }
    }

    private void openMain(Object player, String key) {
        try {
            String mob = pretty(data.getProperty(key + ".type", "zombie"));
            int count = stackCount(key);
            Object inv = inventory(27, "§bSpawner §8• §f" + mob + " §7×" + count);
            border(inv, "BLUE_STAINED_GLASS_PANE", "§9");
            long items = storedTotal(key);
            long xp = longValue(key + ".xp", 0);
            boolean enabled = bool(key + ".enabled", true);
            set(
                    inv,
                    11,
                    icon(
                            "CHEST",
                            1,
                            "§e§lSpawner Items",
                            List.of(
                                    "§7Opgeslagen: §f" + items,
                                    "§7Spawnerstapel: §f" + count,
                                    "§7XP: §f" + xp,
                                    "",
                                    "§aOpen itemopslag.")));
            set(
                    inv,
                    13,
                    icon(
                            enabled ? "SPAWNER" : "BARRIER",
                            1,
                            "§6§lSpawn Mob: " + (enabled ? "§aAAN" : "§cUIT"),
                            List.of(
                                    "§7Dit zet alleen mob-spawns aan of uit.",
                                    "§7Items en XP blijven geproduceerd worden.",
                                    "",
                                    "§aKlik om te wisselen.")));
            set(
                    inv,
                    15,
                    icon(
                            "EXPERIENCE_BOTTLE",
                            1,
                            "§a§lSummon XP",
                            List.of("§7Beschikbaar: §f" + xp + " XP", "", "§aKlik om XP op te halen.")));
            set(
                    inv,
                    22,
                    icon(
                            "ANVIL",
                            1,
                            "§d§lSpawner Upgrades",
                            List.of(
                                    "§7Opslagupgrade: §f" + intValue(key + ".capacity-level", 0),
                                    "§7Snelheidsupgrade: §f" + intValue(key + ".speed-level", 0),
                                    "",
                                    "§aKlik om upgrades te bekijken.")));
            int trustedCount = spawnerTrustedIds(key).size();
            set(
                    inv,
                    18,
                    icon(
                            "PLAYER_HEAD",
                            1,
                            "§b§lTrust Management",
                            List.of(
                                    "§7Beheer wie deze spawner mag openen.",
                                    "§7Trusted spelers: §f" + trustedCount,
                                    "",
                                    "§aKlik om spelers te trusten of te untrusten.")));
            set(inv, 26, icon("BARRIER", 1, "§cSluiten", List.of("§7Menu sluiten.")));
            show(player, inv, new MenuSession(key, "main"));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Spawner hoofdmenu", root(error));
        }
    }

    private void openItems(Object player, String key) {
        try {
            Object inv = inventory(54, "§bSpawner Items §8• §f" + pretty(data.getProperty(key + ".type", "zombie")));
            border(inv, "CYAN_STAINED_GLASS_PANE", "§b");
            List<String> itemKeys = new ArrayList<>();
            String prefix = key + ".item.";
            for (String prop : data.stringPropertyNames())
                if (prop.startsWith(prefix) && longValue(prop, 0) > 0) itemKeys.add(prop);
            Collections.sort(itemKeys);
            int slot = 10;
            for (String prop : itemKeys) {
                if (slot > 43) break;
                String material = prop.substring(prefix.length());
                long amount = longValue(prop, 0);
                double price = shopPrice(material);
                set(
                        inv,
                        slot++,
                        icon(
                                material,
                                (int) Math.min(64, amount),
                                "§e" + pretty(material),
                                List.of(
                                        "§7Opgeslagen: §f" + amount,
                                        "§7Shopprijs: §6$" + MONEY.format(price) + " per stuk",
                                        "§7Waarde: §6$" + MONEY.format(price * amount))));
            }
            set(inv, 45, icon("ARROW", 1, "§7Terug", List.of("§7Terug naar spawner.")));
            set(
                    inv,
                    47,
                    icon(
                            "GOLD_INGOT",
                            1,
                            "§a§lSell All",
                            List.of(
                                    "§7Verkoop alle geprijsde opgeslagen drops.",
                                    "§7Shopprijzen: §6$" + MONEY.format(totalSellValue(key)),
                                    "",
                                    "§aItems zonder geldige prijs blijven opgeslagen.")));
            set(inv, 49, icon("BARRIER", 1, "§cSluiten", List.of("§7Menu sluiten.")));
            set(
                    inv,
                    51,
                    icon(
                            "CHEST_MINECART",
                            1,
                            "§b§lGive All",
                            List.of("§7Geef items aan jezelf.", "§7Wat niet past blijft opgeslagen.")));
            show(player, inv, new MenuSession(key, "items"));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Spawner items menu", root(error));
        }
    }

    private void openUpgrades(Object player, String key) {
        try {
            Object inv = inventory(27, "§dSpawner Upgrades");
            border(inv, "PURPLE_STAINED_GLASS_PANE", "§5");
            int capacityLevel = intValue(key + ".capacity-level", 0);
            int speedLevel = intValue(key + ".speed-level", 0);
            long capacityCost = upgradeCost("upgrades.capacity-base-gems", 500, capacityLevel);
            long speedCost = upgradeCost("upgrades.speed-base-gems", 1000, speedLevel);
            long baseCapacity = numberField(spawnerDef(data.getProperty(key + ".type", "zombie")), "capacity")
                    .longValue();
            int baseInterval = numberField(spawnerDef(data.getProperty(key + ".type", "zombie")), "intervalSec")
                    .intValue();
            set(
                    inv,
                    11,
                    icon(
                            "CHEST",
                            1,
                            "§e§lOpslagruimte +50%",
                            List.of(
                                    "§7Niveau: §f" + capacityLevel + " / 10",
                                    "§7Huidige capaciteit: §f" + capacity(key),
                                    "§7Basis: §f" + baseCapacity,
                                    "§7Prijs: §d" + capacityCost + " Gems",
                                    "",
                                    "§aKlik om te kopen.")));
            set(
                    inv,
                    15,
                    icon(
                            "CLOCK",
                            1,
                            "§b§lSnellere productie",
                            List.of(
                                    "§7Niveau: §f" + speedLevel + " / " + Math.max(0, baseInterval - 1),
                                    "§7Interval: §f" + interval(key) + " sec.",
                                    "§7Prijs: §d" + speedCost + " Gems",
                                    "",
                                    "§aKlik om te kopen.")));
            set(inv, 22, icon("ARROW", 1, "§7Terug", List.of("§7Terug naar spawner.")));
            show(player, inv, new MenuSession(key, "upgrades"));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Spawner upgrades menu", root(error));
        }
    }

    /** 1x9 beheermenu met hoofden van online spelers; klik wisselt trust, slot 8 bladert verder. */
    private void openTrustPicker(Object player, String key, int page) {
        try {
            if (!canManage(player, key)) {
                send(player, "§cAlleen de eigenaar of staff kan de trust instellen.");
                return;
            }
            List<Object> online = new ArrayList<>();
            Object players = call(type("org.bukkit.Bukkit"), "getOnlinePlayers");
            if (players instanceof Iterable<?> iterable)
                for (Object candidate : iterable) if (candidate != null) online.add(candidate);
            online.sort((left, right) ->
                    String.valueOf(call(left, "getName")).compareToIgnoreCase(String.valueOf(call(right, "getName"))));
            List<String> trusted = spawnerTrustedIds(key);
            List<Object> visible = new ArrayList<>();
            int from = page * 8;
            for (int i = from; i < Math.min(from + 8, online.size()); i++) visible.add(online.get(i));
            int pages = Math.max(1, (online.size() + 7) / 8);
            Object inv = inventory(9, "§bSpawner Trust §8• §f" + (page + 1) + "/" + pages);
            for (int i = 0; i < visible.size(); i++) {
                Object target = visible.get(i);
                String name = String.valueOf(call(target, "getName"));
                boolean trustedAlready = containsIgnoreCase(trusted, uuid(target));
                List<String> lore = new ArrayList<>();
                lore.add("§7Speler: §f" + name);
                lore.add("§7Status: " + (trustedAlready ? "§aTrusted" : "§cNiet trusted"));
                lore.add("");
                lore.add(trustedAlready ? "§cKlik om te untrusten." : "§aKlik om te trusten.");
                set(inv, i, playerHead(target, "§e§l" + name, lore));
            }
            if (online.size() > from + 8)
                set(
                        inv,
                        8,
                        icon(
                                "ARROW",
                                1,
                                "§b§lVolgende pagina",
                                List.of(
                                        "§7Nog §f" + (online.size() - from - 8) + " §7spelers.",
                                        "",
                                        "§aKlik voor de volgende pagina.")));
            show(player, inv, new MenuSession(key, "trust", page, visible));
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Spawner trust menu", root(error));
        }
    }

    private void show(Object player, Object inventory, MenuSession session) {
        menus.put(inventory, session);
        call(player, "openInventory", inventory);
    }

    private void buy(Object player, String mob) {
        try {
            Object def = spawnerDef(mob);
            Object item = spawnerItem(mob);
            long price = gemPurchasePrice(def);
            if (gems(player) < price) {
                send(player, "§cJe hebt niet genoeg Gems. Nodig: §d" + price + " Gems.");
                return;
            }
            if (!takeGems(player, price)) {
                send(player, "§cDe aankoop kon niet worden verwerkt.");
                return;
            }
            try {
                Map<?, ?> leftover = addItem(call(player, "getInventory"), item);
                if (!leftover.isEmpty())
                    call(call(player, "getWorld"), "dropItemNaturally", call(player, "getLocation"), item);
            } catch (Throwable deliveryError) {
                refundGems(player, price);
                throw deliveryError;
            }
            send(player, "§aJe kocht een plaatsbare §f" + pretty(mob) + " Spawner §avoor §d" + price + " Gems.");
        } catch (Throwable error) {
            logger.log(Level.WARNING, "GemShop spawner aankoop", root(error));
            send(player, "§cAankoop mislukt; meld dit bij staff.");
        }
    }

    private void buyAutoSellChest(Object player) {
        final long price = 200;
        if (gems(player) < price) {
            send(player, "§cJe hebt niet genoeg Gems. Nodig: §d" + price + " Gems.");
            return;
        }
        if (!takeGems(player, price)) {
            send(player, "§cDe aankoop kon niet worden betaald.");
            return;
        }
        Object chest = autoSellChestItem(
                1,
                "§6§lAuto Sell Chest",
                List.of(
                        "§7GemShop-item",
                        "§7Verkoopt automatisch items uit deze chest.",
                        "§7Trust: §f/autosellchest trust <speler> §8(meerdere)",
                        "§7Teambank: §f/autosellchest team"));
        try {
            Map<?, ?> leftovers = addItem(call(player, "getInventory"), chest);
            if (!leftovers.isEmpty())
                call(call(player, "getWorld"), "dropItemNaturally", call(player, "getLocation"), chest);
            send(player, "§aJe kocht een Auto Sell Chest voor §d200 Gems§a.");
        } catch (Throwable error) {
            refundGems(player, price);
            logger.log(Level.WARNING, "Auto Sell Chest aankopen", root(error));
            send(player, "§cAankoop mislukt; je Gems zijn terugbetaald.");
        }
    }

    private void buySellHopper(Object player) {
        final long price = 500;
        if (gems(player) < price) {
            send(player, "§cJe hebt niet genoeg Gems. Nodig: §d" + price + " Gems.");
            return;
        }
        if (!takeGems(player, price)) {
            send(player, "§cDe aankoop kon niet worden betaald.");
            return;
        }
        try {
            Object hopper = sellHopperItem(
                    1,
                    "§b§lSell Hopper",
                    List.of(
                            "§7GemShop-item",
                            "§7Verkoopt automatisch items die in de hopper komen.",
                            "§7Opbrengst gaat naar de plaatser, ook offline.",
                            "§7Trust: §f/autosellhoppers trust <speler> §8(meerdere)",
                            "§7Teambank: §f/autosellhoppers team"));
            Map<?, ?> leftovers = addItem(call(player, "getInventory"), hopper);
            dropLeftovers(player, leftovers);
            send(player, "§aJe kocht een Sell Hopper voor §d500 Gems§a.");
        } catch (Throwable error) {
            refundGems(player, price);
            logger.log(Level.WARNING, "Sell Hopper aankopen", root(error));
            send(player, "§cAankoop mislukt; je Gems zijn terugbetaald.");
        }
    }

    private void buyChunkLoader(Object player) {
        try {
            String id = uuid(player);
            if (countChunkLoaders(id) >= MAX_CHUNKLOADERS_PER_PLAYER) {
                send(player, "§cJe hebt al het maximum van " + MAX_CHUNKLOADERS_PER_PLAYER + " chunkloaders.");
                return;
            }
            if (countChunkSlots() >= MAX_ALWAYS_LOADED_REDSTONE_CHUNKS) {
                send(
                        player,
                        "§cDe globale limiet van " + MAX_ALWAYS_LOADED_REDSTONE_CHUNKS + " geladen chunks is bereikt.");
                return;
            }
            if (gems(player) < CHUNKLOADER_PRICE) {
                send(player, "§cJe hebt niet genoeg Gems. Nodig: §d" + CHUNKLOADER_PRICE + " Gems.");
                return;
            }
            if (!takeGems(player, CHUNKLOADER_PRICE)) {
                send(player, "§cDe aankoop kon niet worden betaald.");
                return;
            }
            try {
                Map<?, ?> leftovers = addItem(call(player, "getInventory"), chunkLoaderItem(1));
                dropLeftovers(player, leftovers);
                send(
                        player,
                        "§aJe kocht een §bChunk Loader §avoor §d" + CHUNKLOADER_PRICE
                                + " Gems§a. Plaats hem in de chunk die je altijd geladen wilt houden.");
            } catch (Throwable deliveryError) {
                refundGems(player, CHUNKLOADER_PRICE);
                throw deliveryError;
            }
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Chunk Loader aankoop", root(error));
            send(player, "§cAankoop mislukt; meld dit bij staff.");
        }
    }

    private void buyCrateKey(Object player, String type) {
        long price = -1L;
        String color = "§b";
        String crateName = type;
        for (String[] offer : CRATE_KEY_OFFERS) {
            if (!offer[0].equals(type)) continue;
            price = Long.parseLong(offer[1]);
            color = offer[2];
            crateName = offer[3];
            break;
        }
        if (price < 0L) return;
        boolean paid = false;
        try {
            if (gems(player) < price) {
                send(player, "§cJe hebt niet genoeg Gems. Nodig: §d" + price + " Gems.");
                return;
            }
            if (!takeGems(player, price)) {
                send(player, "§cDe aankoop kon niet worden betaald.");
                return;
            }
            paid = true;
            Object manager = field(type("onzesmp.plugin.extra.ExtraBootstrap"), "crateManager");
            if (manager == null) throw new IllegalStateException("CrateManager niet beschikbaar");
            Object crateType = enumValue("onzesmp.plugin.extra.CrateManager$CrateType", type.toUpperCase(Locale.ROOT));
            call(manager, "giveKey", player, crateType, 1);
            send(player, "§aJe kocht een " + color + "§l" + crateName + " Key §avoor §d" + price + " Gems§a.");
        } catch (Throwable error) {
            if (paid) refundGems(player, price);
            logger.log(Level.WARNING, "Crate key aankoop", root(error));
            send(player, "§cAankoop mislukt; je Gems zijn terugbetaald.");
        }
    }

    private Object spawnerItem(String mob) throws Exception {
        return spawnerItem(mob, 1);
    }

    private Object spawnerItem(String mob, int amount) throws Exception {
        Object item = itemStack("SPAWNER", Math.max(1, Math.min(MAX_STACK, amount)));
        Object meta = call(item, "getItemMeta");
        String label = pretty(mob);
        call(meta, "setDisplayName", "§6§l" + label + " Spawner");
        call(meta, "setLore", List.of("§7GemShop plaatsbare spawner", "§7Rechtermuisklik na plaatsen voor beheer."));
        Object pdc = call(meta, "getPersistentDataContainer");
        call(pdc, "set", typeKey, stringType, mob);
        if (type("org.bukkit.inventory.meta.BlockStateMeta").isInstance(meta)) {
            Object state = call(meta, "getBlockState");
            setSpawnerEntity(state, mob, false);
            call(meta, "setBlockState", state);
        }
        call(item, "setItemMeta", meta);
        return item;
    }

    private Object autoSellChestItem(int amount, String title, List<String> lore) {
        Object item = itemStack("CHEST", Math.max(1, Math.min(MAX_STACK, amount)));
        Object meta = call(item, "getItemMeta");
        call(meta, "setDisplayName", title);
        call(meta, "setLore", lore);
        Object pdc = call(meta, "getPersistentDataContainer");
        call(pdc, "set", autoChestItemKey, stringType, "true");
        call(item, "setItemMeta", meta);
        return item;
    }

    private Object sellHopperItem(int amount, String title, List<String> lore) {
        Object item = itemStack("HOPPER", Math.max(1, Math.min(MAX_STACK, amount)));
        Object meta = call(item, "getItemMeta");
        call(meta, "setDisplayName", title);
        call(meta, "setLore", lore);
        Object pdc = call(meta, "getPersistentDataContainer");
        call(pdc, "set", sellHopperItemKey, stringType, "true");
        call(item, "setItemMeta", meta);
        return item;
    }

    private Object redstoneSelectionTool() {
        Object item = itemStack("WOODEN_PICKAXE", 1);
        Object meta = call(item, "getItemMeta");
        call(meta, "setDisplayName", "§c§lRedstone Farm Selector");
        call(
                meta,
                "setLore",
                List.of("§7Linksklik op blok: hoek 1 en hoek 2", "§7Houdt chunks in het gebied geladen."));
        Object pdc = call(meta, "getPersistentDataContainer");
        call(pdc, "set", redstoneSelectionItemKey, stringType, "true");
        call(item, "setItemMeta", meta);
        return item;
    }

    private boolean isRedstoneSelectionTool(Object item) {
        try {
            if (item == null || !"WOODEN_PICKAXE".equals(String.valueOf(call(item, "getType")))) return false;
            Object meta = call(item, "getItemMeta");
            Object pdc = call(meta, "getPersistentDataContainer");
            Object value = call(pdc, "get", redstoneSelectionItemKey, stringType);
            return "true".equalsIgnoreCase(String.valueOf(value));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean isAutoSellChestItem(Object item) {
        try {
            if (item == null || !"CHEST".equals(String.valueOf(call(item, "getType")))) return false;
            Object meta = call(item, "getItemMeta");
            Object pdc = call(meta, "getPersistentDataContainer");
            Object value = call(pdc, "get", autoChestItemKey, stringType);
            return "true".equalsIgnoreCase(String.valueOf(value));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean isSellHopperItem(Object item) {
        try {
            if (item == null || !"HOPPER".equals(String.valueOf(call(item, "getType")))) return false;
            Object meta = call(item, "getItemMeta");
            Object pdc = call(meta, "getPersistentDataContainer");
            Object value = call(pdc, "get", sellHopperItemKey, stringType);
            return "true".equalsIgnoreCase(String.valueOf(value));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private boolean isSpecialGemShopItem(Object item) {
        return isAutoSellChestItem(item) || isSellHopperItem(item) || itemType(item) != null;
    }

    private String itemType(Object item) {
        try {
            if (item == null || !"SPAWNER".equals(String.valueOf(call(item, "getType")))) return null;
            Object meta = call(item, "getItemMeta");
            Object pdc = call(meta, "getPersistentDataContainer");
            Object value = call(pdc, "get", typeKey, stringType);
            return validMob(value == null ? null : String.valueOf(value)) ? norm(String.valueOf(value)) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void addSpawnerToStack(Object player, Object inventory, Object heldItem, String key, String mob) {
        int current = stackCount(key);
        int available = MAX_SPAWNER_STACK - current;
        if (available <= 0) {
            send(player, "§cDeze spawnerstapel zit al op het maximum van " + MAX_SPAWNER_STACK + ".");
            return;
        }
        int heldAmount = ((Number) call(heldItem, "getAmount")).intValue();
        if (heldAmount < 1) return;
        int added = Math.min(heldAmount, available);
        int remainingAmount = heldAmount - added;
        int newCount = current + added;

        String property = key + ".stack-count";
        String previousValue = data.getProperty(property);
        Object remainingItem = null;
        if (remainingAmount > 0) {
            remainingItem = call(heldItem, "clone");
            call(remainingItem, "setAmount", remainingAmount);
        }
        try {
            call(inventory, "setItemInMainHand", remainingItem);
            data.setProperty(property, Integer.toString(newCount));
            dirty = true;
            if (!saveNow()) throw new IllegalStateException("Spawnerstapel kon niet worden opgeslagen.");
        } catch (Throwable error) {
            if (previousValue == null) data.remove(property);
            else data.setProperty(property, previousValue);
            dirty = true;
            try {
                call(inventory, "setItemInMainHand", heldItem);
            } catch (Throwable restoreError) {
                logger.log(Level.SEVERE, "Spawneritem kon niet worden teruggezet na stapelfout", root(restoreError));
            }
            logger.log(Level.WARNING, "Spawner stapelen mislukt", root(error));
            send(player, "§cSpawners stapelen is mislukt; je spawneritem is teruggezet.");
            return;
        }
        send(
                player,
                "§a§f" + added + " §a" + pretty(mob) + " spawner(s) toegevoegd. Deze spawner bevat nu §f" + newCount
                        + "§a spawners.");
        if (remainingAmount > 0)
            send(
                    player,
                    "§eEr passen nog maar " + available + " spawner(s) bij; §f" + remainingAmount
                            + "§e bleven in je hand.");
    }

    private void setSpawnerEntity(Object state, String mob, boolean updateBlock) {
        try {
            if (!type("org.bukkit.block.CreatureSpawner").isInstance(state)) return;
            Object entity = enumValue("org.bukkit.entity.EntityType", norm(mob).toUpperCase(Locale.ROOT));
            call(state, "setSpawnedType", entity);
            if (updateBlock) call(state, "update", true, false);
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Spawner type instellen", root(error));
        }
    }

    private void toggleMob(Object player, String key) {
        boolean enabled = !bool(key + ".enabled", true);
        data.setProperty(key + ".enabled", Boolean.toString(enabled));
        saveSoon();
        send(
                player,
                "§aMob spawns staan nu " + (enabled ? "§aAAN" : "§cUIT") + "§a. Productie van items en XP loopt door.");
        openMain(player, key);
    }

    private void summonXp(Object player, String key) {
        long stored = longValue(key + ".xp", 0);
        if (stored <= 0) {
            send(player, "§7Deze spawner heeft geen opgeslagen XP.");
            return;
        }
        int give = (int) Math.min(Integer.MAX_VALUE, stored);
        data.setProperty(key + ".xp", Long.toString(stored - give));
        if (!saveNow()) {
            data.setProperty(key + ".xp", Long.toString(stored));
            send(player, "§cXP kon niet veilig worden opgehaald.");
            return;
        }
        call(player, "giveExp", give);
        send(player, "§aJe hebt §f" + give + " XP §aopgehaald.");
        openMain(player, key);
    }

    private void giveAll(Object player, String key) {
        Object inv = call(player, "getInventory");
        int givenTypes = 0;
        Map<String, Long> delivered = new HashMap<>();
        for (String prop : itemProperties(key)) {
            long amount = longValue(prop, 0);
            if (amount <= 0) continue;
            String mat = prop.substring((key + ".item.").length());
            try {
                Object stack = itemStack(mat, (int) Math.min(Integer.MAX_VALUE, amount));
                Map<?, ?> left = addItem(inv, stack);
                long remaining = leftoverAmount(left);
                long inserted = amount - remaining;
                if (inserted > 0) {
                    setCount(key, mat, amount - inserted);
                    delivered.put(mat, inserted);
                    givenTypes++;
                }
            } catch (Throwable error) {
                logger.log(Level.WARNING, "Give All " + mat, root(error));
            }
        }
        if (!delivered.isEmpty() && !saveNow()) {
            boolean rolledBack = true;
            for (Map.Entry<String, Long> entry : delivered.entrySet()) {
                try {
                    Map<?, ?> leftover = removeItem(
                            inv, itemStack(entry.getKey(), (int) Math.min(Integer.MAX_VALUE, entry.getValue())));
                    long removed = entry.getValue() - leftoverAmount(leftover);
                    setCount(key, entry.getKey(), longValue(key + ".item." + entry.getKey(), 0) + removed);
                    if (removed != entry.getValue()) rolledBack = false;
                } catch (Throwable error) {
                    rolledBack = false;
                    logger.log(Level.SEVERE, "Give All rollback failed", root(error));
                }
            }
            if (!saveNow()) rolledBack = false;
            send(
                    player,
                    rolledBack
                            ? "§cOpslag mislukte; de uitgifte is teruggedraaid."
                            : "§cOpslagfout bij Give All. Neem contact op met staff.");
            openItems(player, key);
            return;
        }
        send(
                player,
                givenTypes == 0
                        ? "§7Je inventaris is vol of er zijn geen items opgeslagen."
                        : "§aItems zijn aan je inventaris gegeven; wat niet paste blijft in de spawner.");
        openItems(player, key);
    }

    private void sellAll(Object player, String key) {
        Map<String, Long> take = new HashMap<>();
        double total = 0;
        for (String prop : itemProperties(key)) {
            long amount = longValue(prop, 0);
            if (amount <= 0) continue;
            String mat = prop.substring((key + ".item.").length());
            double price = shopPrice(mat);
            if (price <= 0 || !Double.isFinite(price)) continue;
            take.put(mat, amount);
            total += price * amount;
        }
        if (take.isEmpty() || total <= 0 || !Double.isFinite(total)) {
            send(player, "§7Er zijn geen opgeslagen items met een geldige Shop-verkoopprijs.");
            openItems(player, key);
            return;
        }
        synchronized (DATA_LOCK) {
            for (Map.Entry<String, Long> entry : take.entrySet()) setCount(key, entry.getKey(), 0);
            if (!saveNow()) {
                for (Map.Entry<String, Long> entry : take.entrySet()) setCount(key, entry.getKey(), entry.getValue());
                send(player, "§cOpslag kon niet veilig worden bijgewerkt. Verkoop geannuleerd.");
                return;
            }
            boolean paid;
            try {
                paid = deposit(player, total);
            } catch (Throwable paymentError) {
                paid = false;
                logger.log(Level.WARNING, "Spawner Sell All payment failed", root(paymentError));
            }
            if (!paid) {
                for (Map.Entry<String, Long> entry : take.entrySet()) setCount(key, entry.getKey(), entry.getValue());
                if (!saveNow())
                    logger.severe("Spawner Sell All failed to restore saved items. Automatic save will retry.");
                send(player, "§cDe betaling via de economie mislukte; je items zijn teruggezet.");
                openItems(player, key);
                return;
            }
        }
        send(player, "§aVerkocht voor §6$" + MONEY.format(total) + "§a tegen de ingestelde Shop-prijzen.");
        openItems(player, key);
    }

    private void upgradeCapacity(Object player, String key) {
        int level = intValue(key + ".capacity-level", 0);
        if (level >= 10) {
            send(player, "§7De opslagupgrade heeft het maximum bereikt.");
            return;
        }
        purchaseUpgrade(player, key, "capacity", level, "upgrades.capacity-base-gems", 500);
    }

    private void upgradeSpeed(Object player, String key) {
        int level = intValue(key + ".speed-level", 0);
        int base = Math.max(
                1,
                numberField(spawnerDef(data.getProperty(key + ".type", "zombie")), "intervalSec")
                        .intValue());
        if (level >= base - 1) {
            send(player, "§7De productie is al op het snelste niveau.");
            return;
        }
        purchaseUpgrade(player, key, "speed", level, "upgrades.speed-base-gems", 1000);
    }

    private void purchaseUpgrade(Object player, String key, String kind, int level, String config, long fallback) {
        long price = upgradeCost(config, fallback, level);
        if (gems(player) < price) {
            send(player, "§cJe hebt niet genoeg Gems. Nodig: §d" + price + " Gems.");
            return;
        }
        if (!takeGems(player, price)) {
            send(player, "§cDe upgrade kon niet worden betaald.");
            return;
        }
        data.setProperty(key + "." + kind + "-level", Integer.toString(level + 1));
        dirty = true;
        if (!saveNow()) {
            data.setProperty(key + "." + kind + "-level", Integer.toString(level));
            refundGems(player, price);
            dirty = true;
            send(player, "§cOpslag mislukte; de upgrade is geannuleerd en Gems zijn teruggezet.");
            return;
        }
        send(player, "§aUpgrade gekocht voor §d" + price + " Gems.");
        openUpgrades(player, key);
    }

    private void tick() {
        try {
            tickAcceleratedDispensers();
            if (autoChestIndexDirty) refreshAutoChestIndex();
            int chestCount = autoChestIndex.size();
            int chestBatch = Math.min(4, chestCount);
            for (int i = 0; i < chestBatch; i++) {
                if (autoChestCursor >= chestCount) autoChestCursor = 0;
                String chestKey = autoChestIndex.get(autoChestCursor++);
                try {
                    processAutoSellChest(chestKey);
                } catch (Throwable error) {
                    logger.log(Level.WARNING, "Auto Sell Chest tick", root(error));
                }
            }
            if (autoChestIndexDirty) refreshAutoChestIndex();
            if (sellHopperIndexDirty) refreshSellHopperIndex();
            int hopperCount = sellHopperIndex.size();
            int hopperBatch = Math.min(8, hopperCount);
            for (int i = 0; i < hopperBatch; i++) {
                if (sellHopperCursor >= hopperCount) sellHopperCursor = 0;
                String hopperKey = sellHopperIndex.get(sellHopperCursor++);
                try {
                    processSellHopper(hopperKey);
                } catch (Throwable error) {
                    logger.log(Level.WARNING, "Sell Hopper tick", root(error));
                }
            }
            if (sellHopperIndexDirty) refreshSellHopperIndex();
            if (locationIndexDirty) refreshLocationIndex();
            int count = locationIndex.size();
            if (count == 0) {
                flushIfDue();
                return;
            }
            int batch = Math.min(24, count);
            long now = System.currentTimeMillis();
            for (int i = 0; i < batch; i++) {
                if (cursor >= count) cursor = 0;
                String key = locationIndex.get(cursor++);
                try {
                    updateSpawner(key, now);
                } catch (Throwable error) {
                    logger.log(Level.WARNING, "Spawner tick", root(error));
                }
            }
            if (locationIndexDirty) refreshLocationIndex();
            flushIfDue();
        } catch (Throwable error) {
            logger.log(Level.WARNING, "GemShop spawner tick", root(error));
        }
    }

    private void updateSpawner(String key, long now) throws Exception {
        String typeName = data.getProperty(key + ".type");
        if (!validMob(typeName)) return;
        Object loc = location(key);
        if (loc == null) return;
        Object world = call(loc, "getWorld");
        int x = ((Number) call(loc, "getBlockX")).intValue();
        int y = ((Number) call(loc, "getBlockY")).intValue();
        int z = ((Number) call(loc, "getBlockZ")).intValue();
        if (!(Boolean) call(world, "isChunkLoaded", x >> 4, z >> 4)) return;
        Object block = call(world, "getBlockAt", x, y, z);
        if (!"SPAWNER".equals(String.valueOf(call(block, "getType")))) {
            destroySpawner(block, key, loc, false);
            return;
        }

        transferToHopper(block, key);
        long last = longValue(key + ".last", now);
        int interval = interval(key);
        long cycleMs = interval * 1000L;
        if (now - last < cycleMs) return;
        data.setProperty(key + ".last", Long.toString(now));
        produce(key, typeName);
        saveSoon();
    }

    private void produce(String key, String mob) {
        Object def = spawnerDef(mob);
        long cap = capacity(key);
        long stored = storedTotal(key);
        Object drops = field(def, "drops");
        if (drops instanceof Iterable<?> list)
            for (int unit = 0; unit < stackCount(key) && stored < cap; unit++) {
                for (Object drop : list) {
                    if (stored >= cap) break;
                    String material = String.valueOf(field(drop, "material"));
                    int amount = ((Number) field(drop, "amount")).intValue();
                    double chance = ((Number) field(drop, "chance")).doubleValue();
                    if (RANDOM.nextDouble() >= chance || amount <= 0) continue;
                    long add = Math.min(amount, cap - stored);
                    setCount(key, material, longValue(key + ".item." + material, 0) + add);
                    stored += add;
                }
            }
        long xpCapPerSpawner = Math.max(0, Math.min(1_000_000, configLong(norm(mob) + ".xp-capacity", 100_000)));
        long xpCap = xpCapPerSpawner * stackCount(key);
        long xp = longValue(key + ".xp", 0);
        long xpPerCycle = Math.max(0, numberField(def, "xpPerCycle").longValue());
        int count = stackCount(key);
        if (xpPerCycle > 0 && xpPerCycle > Long.MAX_VALUE / count) xpPerCycle = Long.MAX_VALUE;
        else xpPerCycle *= count;
        long nextXp = xpPerCycle > Long.MAX_VALUE - xp ? Long.MAX_VALUE : xp + xpPerCycle;
        data.setProperty(key + ".xp", Long.toString(Math.min(xpCap, nextXp)));
    }

    private void transferToHopper(Object block, String key) {
        try {
            Object below = call(block, "getRelative", 0, -1, 0);
            if (!"HOPPER".equals(String.valueOf(call(below, "getType")))) return;
            Object state = call(below, "getState");
            Object inventory = call(state, "getInventory");
            boolean changed = false;
            for (String prop : itemProperties(key)) {
                long amount = longValue(prop, 0);
                if (amount <= 0) continue;
                String material = prop.substring((key + ".item.").length());
                Object stack = itemStack(material, (int) Math.min(Integer.MAX_VALUE, amount));
                Map<?, ?> leftovers = addItem(inventory, stack);
                long remaining = leftoverAmount(leftovers);
                long inserted = amount - remaining;
                if (inserted > 0) {
                    setCount(key, material, amount - inserted);
                    changed = true;
                }
            }
            if (changed) saveSoon();
        } catch (Throwable error) {
            logger.log(Level.FINE, "Spawner hopper transfer", root(error));
        }
    }

    private boolean destroySpawner(Object block, String key, Object loc, boolean setAir) {
        Map<String, String> snapshot = new HashMap<>();
        String prefix = key + ".";
        for (String property : data.stringPropertyNames())
            if (property.startsWith(prefix))
                snapshot.put(property.substring(prefix.length()), data.getProperty(property));
        String mob = snapshot.getOrDefault("type", "zombie");
        int stackCount = (int) Math.max(1, Math.min(MAX_SPAWNER_STACK, parseLong(snapshot.get("stack-count"), 1)));
        long xp = parseLong(snapshot.get("xp"), 0);
        Map<String, Long> stacks = new HashMap<>();
        for (Map.Entry<String, String> entry : snapshot.entrySet())
            if (entry.getKey().startsWith("item.")) {
                long count = parseLong(entry.getValue(), 0);
                if (count > 0) stacks.put(entry.getKey().substring("item.".length()), count);
            }
        removeData(key);
        if (!saveNow()) {
            for (Map.Entry<String, String> entry : snapshot.entrySet())
                data.setProperty(prefix + entry.getKey(), entry.getValue());
            locations.add(key);
            rebuildItemCache(key);
            locationIndexDirty = true;
            dirty = true;
            return false;
        }
        releaseSpawnerChunkTicketIfUnused(key, loc);
        try {
            ejectSnapshot(loc, mob, stacks, xp, stackCount);
        } catch (Throwable error) {
            logger.log(
                    Level.SEVERE,
                    "Spawner data was saved for removal, but some drops could not be created at " + key,
                    root(error));
        }
        if (setAir)
            try {
                call(block, "setType", enumValue("org.bukkit.Material", "AIR"));
            } catch (Throwable error) {
                logger.log(Level.WARNING, "Spawner block could not be cleared", root(error));
            }
        return true;
    }

    private void ejectSnapshot(Object loc, String mob, Map<String, Long> stacks, long xp, int spawnerCount)
            throws Exception {
        Object world = call(loc, "getWorld");
        while (spawnerCount > 0) {
            int amount = Math.min(MAX_STACK, spawnerCount);
            call(world, "dropItemNaturally", loc, spawnerItem(mob, amount));
            spawnerCount -= amount;
        }
        for (Map.Entry<String, Long> entry : stacks.entrySet()) {
            long amount = entry.getValue();
            String material = entry.getKey();
            while (amount > 0) {
                int stackAmount = (int) Math.min(64, amount);
                call(world, "dropItemNaturally", loc, itemStack(material, stackAmount));
                amount -= stackAmount;
            }
        }
        while (xp > 0) {
            int orbValue = (int) Math.min(10000, xp);
            Object orb = call(world, "spawn", loc, type("org.bukkit.entity.ExperienceOrb"));
            call(orb, "setExperience", orbValue);
            xp -= orbValue;
        }
    }

    private void removeData(String key) {
        for (String prop : new ArrayList<>(data.stringPropertyNames()))
            if (prop.equals(key + ".type") || prop.startsWith(key + ".")) data.remove(prop);
        locations.remove(key);
        itemCache.remove(key);
        locationIndexDirty = true;
        dirty = true;
    }

    private boolean canManage(Object player, String key) {
        if (hasPermission(player, "onzesmp.spawners.admin") || hasPermission(player, "onzesmp.admin")) return true;
        return uuid(player).equalsIgnoreCase(data.getProperty(key + ".owner", ""));
    }

    private boolean canOpenSpawner(Object player, String key) {
        return canManage(player, key) || containsIgnoreCase(spawnerTrustedIds(key), uuid(player));
    }

    private void toggleSpawnerTrust(Object sender, String key, Object target) {
        if (containsIgnoreCase(spawnerTrustedIds(key), uuid(target))) untrustSpawnerPlayer(sender, key, target);
        else trustSpawnerPlayer(sender, key, target);
    }

    private void trustSpawnerPlayer(Object sender, String key, Object target) {
        if (!canManage(sender, key)) {
            send(sender, "§cAlleen de eigenaar of staff kan de trust instellen.");
            return;
        }
        String id = uuid(target);
        String name = String.valueOf(call(target, "getName"));
        if (id == null || id.isEmpty()) {
            send(sender, "§cDie speler kon niet worden gevonden.");
            return;
        }
        if (id.equalsIgnoreCase(data.getProperty(key + ".owner", ""))) {
            send(sender, "§cDe eigenaar kan niet als trusted speler worden toegevoegd.");
            return;
        }
        if (id.equalsIgnoreCase(uuid(sender))) {
            send(sender, "§cJe kunt jezelf niet trusten.");
            return;
        }
        List<String> trusted = spawnerTrustedIds(key);
        if (containsIgnoreCase(trusted, id)) {
            send(sender, "§eDie speler is al trusted op deze spawner.");
            return;
        }
        trusted.add(id);
        String oldTrust = data.getProperty(key + ".trust");
        setSpawnerTrustedIds(key, trusted);
        if (!saveNow()) {
            restoreSpawnerTrust(key, oldTrust);
            send(sender, "§cTrust kon niet worden opgeslagen.");
            return;
        }
        send(sender, "§a§f" + name + " §ais trusted. Nog §f" + trusted.size() + "§a trusted speler(s).");
    }

    private void untrustSpawnerPlayer(Object sender, String key, Object target) {
        if (!canManage(sender, key)) {
            send(sender, "§cAlleen de eigenaar of staff kan de trust instellen.");
            return;
        }
        String id = uuid(target);
        String name = String.valueOf(call(target, "getName"));
        List<String> trusted = spawnerTrustedIds(key);
        if (id == null || !containsIgnoreCase(trusted, id)) {
            send(sender, "§cDie speler is niet trusted op deze spawner.");
            return;
        }
        trusted.removeIf(known -> known.equalsIgnoreCase(id));
        String oldTrust = data.getProperty(key + ".trust");
        setSpawnerTrustedIds(key, trusted);
        if (!saveNow()) {
            restoreSpawnerTrust(key, oldTrust);
            send(sender, "§cTrust kon niet worden opgeslagen.");
            return;
        }
        send(sender, "§a§f" + name + " §ais niet langer trusted. Nog §f" + trusted.size() + "§a trusted speler(s).");
    }

    private boolean canManageAutoChest(Object player, String key) {
        if (hasPermission(player, "onzesmp.sellchest.admin") || hasPermission(player, "onzesmp.admin")) return true;
        return uuid(player).equalsIgnoreCase(sellChestData.getProperty(key + ".owner", ""));
    }

    private boolean canManageSellHopper(Object player, String key) {
        if (hasPermission(player, "onzesmp.sellchest.admin") || hasPermission(player, "onzesmp.admin")) return true;
        return uuid(player).equalsIgnoreCase(sellChestData.getProperty(key + ".owner", ""));
    }

    private void onBlockDispense(Object event) {
        try {
            if (cancelled(event)) return;
            Object block = call(event, "getBlock");
            String material = String.valueOf(call(block, "getType"));
            if (!"DISPENSER".equals(material) && !"DROPPER".equals(material)) return;
            Object blockLocation = call(block, "getLocation");
            String id = key(blockLocation);
            if (currentlyBoostingDispensers.contains(id)) return;

            PendingDispense pending = pendingDispenses.get(id);
            if (pending == null) {
                if (pendingDispenses.size() >= MAX_PENDING_DISPENSE_DEVICES) return;
                Object world = call(blockLocation, "getWorld");
                pending = new PendingDispense(
                        String.valueOf(call(world, "getName")),
                        ((Number) call(blockLocation, "getBlockX")).intValue(),
                        ((Number) call(blockLocation, "getBlockY")).intValue(),
                        ((Number) call(blockLocation, "getBlockZ")).intValue(),
                        material,
                        MAX_PENDING_BOOSTS_PER_DEVICE);
                pendingDispenses.put(id, pending);
            } else {
                // Keep at most one activation's four extra actions queued per device.
                pending.remaining = MAX_PENDING_BOOSTS_PER_DEVICE;
            }
        } catch (Throwable error) {
            logger.log(Level.FINE, "Redstone dispenser boost kon niet worden ingepland", root(error));
        }
    }

    private void tickAcceleratedDispensers() {
        int budget = MAX_DISPENSE_BOOSTS_PER_TICK;
        while (budget > 0 && !pendingDispenses.isEmpty()) {
            Map.Entry<String, PendingDispense> entry =
                    pendingDispenses.entrySet().iterator().next();
            String id = entry.getKey();
            PendingDispense pending = entry.getValue();
            pendingDispenses.remove(id);
            try {
                Object world = call(type("org.bukkit.Bukkit"), "getWorld", pending.worldName);
                if (world != null && (Boolean) call(world, "isChunkLoaded", pending.x >> 4, pending.z >> 4)) {
                    Object block = call(world, "getBlockAt", pending.x, pending.y, pending.z);
                    if (pending.material.equals(String.valueOf(call(block, "getType")))) {
                        currentlyBoostingDispensers.add(id);
                        try {
                            Object state = call(block, "getState");
                            call(state, "DISPENSER".equals(pending.material) ? "dispense" : "drop");
                        } finally {
                            currentlyBoostingDispensers.remove(id);
                        }
                    }
                }
            } catch (Throwable error) {
                currentlyBoostingDispensers.remove(id);
                logger.log(Level.FINE, "Versnelde dispenser/dropper-actie mislukt", root(error));
            }
            pending.remaining--;
            if (pending.remaining > 0) pendingDispenses.put(id, pending);
            budget--;
        }
    }

    private boolean hasPermission(Object p, String perm) {
        try {
            return (Boolean) call(p, "hasPermission", perm);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private String key(Object location) {
        try {
            String raw = call(call(location, "getWorld"), "getName") + "|" + call(location, "getBlockX") + "|"
                    + call(location, "getBlockY") + "|" + call(location, "getBlockZ");
            return PREFIX
                    + Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable error) {
            throw new IllegalStateException(error);
        }
    }

    private String autoChestKey(Object location) {
        try {
            String raw = call(call(location, "getWorld"), "getName") + "|" + call(location, "getBlockX") + "|"
                    + call(location, "getBlockY") + "|" + call(location, "getBlockZ");
            return AUTO_CHEST_PREFIX
                    + Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable error) {
            throw new IllegalStateException(error);
        }
    }

    private String sellHopperKey(Object location) {
        try {
            String raw = call(call(location, "getWorld"), "getName") + "|" + call(location, "getBlockX") + "|"
                    + call(location, "getBlockY") + "|" + call(location, "getBlockZ");
            return SELL_HOPPER_PREFIX
                    + Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        } catch (Throwable error) {
            throw new IllegalStateException(error);
        }
    }

    private void removeAutoChestData(String chestKey) {
        String prefix = chestKey + ".";
        for (String property : new ArrayList<>(sellChestData.stringPropertyNames()))
            if (property.equals(chestKey + ".owner") || property.startsWith(prefix)) sellChestData.remove(property);
        autoChestLocations.remove(chestKey);
        autoChestIndexDirty = true;
        sellChestDirty = true;
    }

    private Map<String, String> snapshotAutoChestData(String chestKey) {
        Map<String, String> snapshot = new HashMap<>();
        String prefix = chestKey + ".";
        for (String property : sellChestData.stringPropertyNames())
            if (property.equals(chestKey + ".owner") || property.startsWith(prefix))
                snapshot.put(property, sellChestData.getProperty(property));
        return snapshot;
    }

    private void restoreAutoChestData(String chestKey, Map<String, String> snapshot) {
        for (Map.Entry<String, String> entry : snapshot.entrySet())
            sellChestData.setProperty(entry.getKey(), entry.getValue());
        autoChestLocations.add(chestKey);
        autoChestIndexDirty = true;
        sellChestDirty = true;
    }

    private void removeSellHopperData(String hopperKey) {
        String prefix = hopperKey + ".";
        for (String property : new ArrayList<>(sellChestData.stringPropertyNames()))
            if (property.equals(hopperKey + ".owner") || property.startsWith(prefix)) sellChestData.remove(property);
        sellHopperLocations.remove(hopperKey);
        sellHopperIndexDirty = true;
        sellChestDirty = true;
    }

    private Map<String, String> snapshotSellHopperData(String hopperKey) {
        Map<String, String> snapshot = new HashMap<>();
        String prefix = hopperKey + ".";
        for (String property : sellChestData.stringPropertyNames())
            if (property.equals(hopperKey + ".owner") || property.startsWith(prefix))
                snapshot.put(property, sellChestData.getProperty(property));
        return snapshot;
    }

    private void restoreSellHopperData(String hopperKey, Map<String, String> snapshot) {
        for (Map.Entry<String, String> entry : snapshot.entrySet())
            sellChestData.setProperty(entry.getKey(), entry.getValue());
        sellHopperLocations.add(hopperKey);
        sellHopperIndexDirty = true;
        sellChestDirty = true;
    }

    private Object location(String key) throws Exception {
        String encoded = key.substring(PREFIX.length());
        String[] parts = new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8).split("\\|", -1);
        if (parts.length != 4) return null;
        Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
        if (world == null) return null;
        return construct(
                type("org.bukkit.Location"),
                world,
                (double) Integer.parseInt(parts[1]),
                (double) Integer.parseInt(parts[2]),
                (double) Integer.parseInt(parts[3]));
    }

    private String uuid(Object player) {
        return String.valueOf(call(call(player, "getUniqueId"), "toString"));
    }

    private List<String> itemProperties(String key) {
        List<String> found = new ArrayList<>();
        Map<String, Long> stored = itemCache.getOrDefault(key, Map.of());
        for (Map.Entry<String, Long> entry : stored.entrySet())
            if (entry.getValue() > 0) found.add(key + ".item." + entry.getKey());
        return found;
    }

    private long storedTotal(String key) {
        long total = 0;
        for (long n : itemCache.getOrDefault(key, Map.of()).values()) {
            if (Long.MAX_VALUE - total < n) return Long.MAX_VALUE;
            total += n;
        }
        return total;
    }

    private void setCount(String key, String material, long amount) {
        String prop = key + ".item." + material.toUpperCase(Locale.ROOT);
        String normalized = material.toUpperCase(Locale.ROOT);
        Map<String, Long> stored = itemCache.computeIfAbsent(key, ignored -> new HashMap<>());
        if (amount <= 0) {
            data.remove(prop);
            stored.remove(normalized);
            if (stored.isEmpty()) itemCache.remove(key);
        } else {
            data.setProperty(prop, Long.toString(amount));
            stored.put(normalized, amount);
        }
        dirty = true;
    }

    private void rebuildItemCache() {
        itemCache.clear();
        for (String key : locations) rebuildItemCache(key);
    }

    private void rebuildItemCache(String key) {
        Map<String, Long> stored = new HashMap<>();
        String prefix = key + ".item.";
        for (String property : data.stringPropertyNames())
            if (property.startsWith(prefix)) {
                long amount = parseLong(data.getProperty(property), 0);
                if (amount > 0) stored.put(property.substring(prefix.length()).toUpperCase(Locale.ROOT), amount);
            }
        if (stored.isEmpty()) itemCache.remove(key);
        else itemCache.put(key, stored);
    }

    private long capacity(String key) {
        try {
            long base = Math.max(
                    1,
                    numberField(spawnerDef(data.getProperty(key + ".type", "zombie")), "capacity")
                            .longValue());
            int level = Math.max(0, Math.min(10, intValue(key + ".capacity-level", 0)));
            long increase = Math.multiplyExact(base / 2, level);
            return Math.multiplyExact(Math.addExact(base, increase), stackCount(key));
        } catch (Throwable ignored) {
            return 10000;
        }
    }

    private int stackCount(String key) {
        long count = longValue(key + ".stack-count", 1);
        return (int) Math.max(1, Math.min((long) MAX_SPAWNER_STACK, count));
    }

    private int interval(String key) {
        try {
            int base = Math.max(
                    1,
                    numberField(spawnerDef(data.getProperty(key + ".type", "zombie")), "intervalSec")
                            .intValue());
            int level = Math.max(0, intValue(key + ".speed-level", 0));
            return Math.max(1, base - level);
        } catch (Throwable ignored) {
            return 10;
        }
    }

    private long upgradeCost(String key, long fallback, int level) {
        long base;
        try {
            Properties config = (Properties) field(type(RELEASE), "spawnerCfg");
            base = Math.max(1, Long.parseLong(config.getProperty(key, Long.toString(fallback))));
        } catch (Throwable ignored) {
            base = fallback;
        }
        long multiplier = Math.max(1, level + 1);
        long price;
        try {
            price = Math.multiplyExact(base, multiplier);
        } catch (ArithmeticException ignored) {
            price = Long.MAX_VALUE;
        }
        return Math.max(1, price / 2 + price % 2);
    }

    private void ensureSpawnerConfig() throws Exception {
        Properties config = (Properties) field(type(RELEASE), "spawnerCfg");
        boolean changed = false;
        Map<String, String> defaults = new HashMap<>();
        defaults.put("upgrades.capacity-base-gems", "500");
        defaults.put("upgrades.speed-base-gems", "1000");
        for (String mob : List.of("zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton"))
            defaults.put(mob + ".xp-capacity", "100000");
        for (Map.Entry<String, String> entry : defaults.entrySet())
            if (!config.containsKey(entry.getKey())) {
                config.setProperty(entry.getKey(), entry.getValue());
                changed = true;
            }
        if (changed)
            staticHelper(
                    "saveProps",
                    field(type(RELEASE), "spawnerCfgFile"),
                    config,
                    "OnzeSMP spawner settings; Gem prices and drop sell prices are separate");
    }

    private void ensureMobDropSellPrices() {
        String[][] prices = {
            {"ROTTEN_FLESH", "35", "45", "56"},
            {"STRING", "70", "90", "112"},
            {"SPIDER_EYE", "95", "120", "152"},
            {"GUNPOWDER", "110", "140", "176"},
            {"IRON_INGOT", "100", "125", "160"},
            {"POPPY", "30", "40", "48"},
            {"BREEZE_ROD", "180", "225", "288"},
            {"WIND_CHARGE", "100", "125", "160"},
            {"BONE", "95", "120", "152"},
            {"ARROW", "80", "100", "128"}
        };
        try {
            Properties sellPrices = (Properties) field(type(RELEASE), "sellCfg");
            boolean changed = false;
            for (String[] price : prices) {
                String current = sellPrices.getProperty(price[0]);
                if (current == null
                        || current.trim().equals(price[1])
                        || current.trim().equals(price[2])
                        || current.trim().equals(price[3])) {
                    if (!price[3].equals(current)) {
                        sellPrices.setProperty(price[0], price[3]);
                        changed = true;
                    }
                }
            }
            if (changed)
                staticHelper(
                        "saveProps",
                        field(type(RELEASE), "sellCfgFile"),
                        sellPrices,
                        "OnzeSMP sell prices; mob drops increased by 60 percent");
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Mob drop verkoopprijzen konden niet worden bijgewerkt", root(error));
        }
    }

    private long configLong(String key, long fallback) {
        try {
            Properties config = (Properties) field(type(RELEASE), "spawnerCfg");
            return Long.parseLong(config.getProperty(key, Long.toString(fallback)));
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private void refundGems(Object player, long amount) {
        try {
            staticHelper("addGems", player, amount);
        } catch (Throwable error) {
            logger.log(Level.SEVERE, "Gem refund failed", root(error));
        }
    }

    private void refreshLocationIndex() {
        locationIndex.clear();
        locationIndex.addAll(locations);
        if (cursor >= locationIndex.size()) cursor = 0;
        locationIndexDirty = false;
    }

    private void refreshAutoChestIndex() {
        autoChestIndex.clear();
        autoChestIndex.addAll(autoChestLocations);
        if (autoChestCursor >= autoChestIndex.size()) autoChestCursor = 0;
        autoChestIndexDirty = false;
    }

    private void refreshSellHopperIndex() {
        sellHopperIndex.clear();
        sellHopperIndex.addAll(sellHopperLocations);
        if (sellHopperCursor >= sellHopperIndex.size()) sellHopperCursor = 0;
        sellHopperIndexDirty = false;
    }

    private void processSellHopper(String hopperKey) {
        try {
            String ownerId = sellChestData.getProperty(hopperKey + ".owner", "");
            if (ownerId.isBlank()) return;
            Object loc = sellHopperLocation(hopperKey);
            if (loc == null) return;
            Object world = call(loc, "getWorld");
            int x = ((Number) call(loc, "getBlockX")).intValue();
            int y = ((Number) call(loc, "getBlockY")).intValue();
            int z = ((Number) call(loc, "getBlockZ")).intValue();
            if (!(Boolean) call(world, "isChunkLoaded", x >> 4, z >> 4)) return;
            Object block = call(world, "getBlockAt", x, y, z);
            if (!"HOPPER".equals(String.valueOf(call(block, "getType")))) {
                removeSellHopperData(hopperKey);
                saveSellChestSoon();
                return;
            }
            Object inventory = call(call(block, "getState"), "getInventory");
            Object contents = call(inventory, "getContents");
            Map<Integer, Object> saleStacks = new LinkedHashMap<>();
            double total = 0;
            long itemCount = 0;
            for (int slot = 0; slot < Array.getLength(contents); slot++) {
                Object stack = Array.get(contents, slot);
                if (stack == null || isSpecialGemShopItem(stack)) continue;
                int amount = ((Number) call(stack, "getAmount")).intValue();
                if (amount <= 0) continue;
                String material = String.valueOf(call(call(stack, "getType"), "name"));
                double price = shopPrice(material);
                if (price <= 0 || !Double.isFinite(price)) continue;
                total += price * amount;
                itemCount += amount;
                saleStacks.put(slot, call(stack, "clone"));
            }
            if (saleStacks.isEmpty() || total <= 0 || !Double.isFinite(total)) return;
            String teamId = isTeamMode(hopperKey) ? teamIdForPlayer(ownerId) : null;
            Map<String, Double> shares = null;
            if (teamId != null) {
                if (!addToTeamBank(teamId, total)) return;
            } else {
                shares = payAutoSaleShares(ownerId, trustedIds(hopperKey), total);
                if (shares == null) return;
            }
            for (Map.Entry<Integer, Object> sale : saleStacks.entrySet())
                removeAutoSellStackAmount(inventory, sale.getKey(), sale.getValue());
            saveSellChestSoon();
            if (teamId != null) {
                notifyAutoSell(
                        teamMemberIds(teamId),
                        "§bSell Hopper: §f" + itemCount + " items verkocht §8| §b+$" + MONEY.format(total)
                                + " naar teambank §7(" + teamDisplayName(teamId) + ")");
            } else
                for (Map.Entry<String, Double> share : shares.entrySet()) {
                    double earnings = recordAutoEarnings(share.getKey(), share.getValue());
                    Object online = call(type("org.bukkit.Bukkit"), "getPlayer", UUID.fromString(share.getKey()));
                    if (online != null && shouldNotifyAutoSell(online))
                        actionBar(
                                online,
                                "§bSell Hopper: §f" + itemCount + " items verkocht §8| §a+$"
                                        + MONEY.format(share.getValue()) + " §7| totaal: §f$" + MONEY.format(earnings));
                }
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Items verkopen uit Sell Hopper " + hopperKey, root(error));
        }
    }

    private void processAutoSellChest(String chestKey) {
        try {
            Object loc = autoChestLocation(chestKey);
            if (loc == null) return;
            Object world = call(loc, "getWorld");
            int x = ((Number) call(loc, "getBlockX")).intValue();
            int y = ((Number) call(loc, "getBlockY")).intValue();
            int z = ((Number) call(loc, "getBlockZ")).intValue();
            String ticketKey = chunkKey(world, x >> 4, z >> 4);
            if (!autoChestTicketChunks.contains(ticketKey)) {
                boolean added = (Boolean) call(world, "addPluginChunkTicket", x >> 4, z >> 4, plugin);
                if (!added && !(Boolean) call(world, "isChunkLoaded", x >> 4, z >> 4)) return;
                autoChestTicketChunks.add(ticketKey);
            }
            if (!(Boolean) call(world, "isChunkLoaded", x >> 4, z >> 4)) return;
            Object block = call(world, "getBlockAt", x, y, z);
            if (!"CHEST".equals(String.valueOf(call(block, "getType")))) return;
            Object inventory = call(call(block, "getState"), "getBlockInventory");
            Object contents = call(inventory, "getContents");
            Map<Integer, Object> saleStacks = new LinkedHashMap<>();
            double total = 0;
            long itemCount = 0;
            for (int slot = 0; slot < Array.getLength(contents); slot++) {
                Object stack = Array.get(contents, slot);
                if (stack == null || isAutoSellChestItem(stack)) continue;
                int amount = ((Number) call(stack, "getAmount")).intValue();
                if (amount <= 0) continue;
                String material = String.valueOf(call(call(stack, "getType"), "name"));
                double price = shopPrice(material);
                if (price <= 0 || Double.isNaN(price) || Double.isInfinite(price)) continue;
                total += price * amount;
                itemCount += amount;
                saleStacks.put(slot, call(stack, "clone"));
            }
            if (saleStacks.isEmpty() || total <= 0 || Double.isNaN(total) || Double.isInfinite(total)) return;

            String ownerId = sellChestData.getProperty(chestKey + ".owner", "");
            String teamId = isTeamMode(chestKey) ? teamIdForPlayer(ownerId) : null;
            Map<String, Double> shares = null;
            if (teamId != null) {
                if (!addToTeamBank(teamId, total)) return;
            } else {
                shares = payAutoSaleShares(ownerId, trustedIds(chestKey), total);
                if (shares == null) return;
            }
            for (Map.Entry<Integer, Object> sale : saleStacks.entrySet())
                removeAutoSellStackAmount(inventory, sale.getKey(), sale.getValue());
            saveSellChestSoon();
            if (teamId != null) {
                notifyAutoSell(
                        teamMemberIds(teamId),
                        "§aAuto Sell Chest: §f" + itemCount + " items verkocht §8| §b+$" + MONEY.format(total)
                                + " naar teambank §7(" + teamDisplayName(teamId) + ")");
            } else
                for (Map.Entry<String, Double> share : shares.entrySet()) {
                    double earnings = recordAutoEarnings(share.getKey(), share.getValue());
                    Object online = call(type("org.bukkit.Bukkit"), "getPlayer", UUID.fromString(share.getKey()));
                    if (online != null && shouldNotifyAutoSell(online))
                        actionBar(
                                online,
                                "§aAuto Sell Chest: §f" + itemCount + " items verkocht §8| §a+$"
                                        + MONEY.format(share.getValue()) + " §7| totaal: §f$" + MONEY.format(earnings));
                }
        } catch (Throwable error) {
            logger.log(Level.WARNING, "Items verkopen uit Auto Sell Chest " + chestKey, root(error));
        }
    }

    private void removeAutoSellStackAmount(Object inventory, int slot, Object soldStack) {
        Object current = call(inventory, "getItem", slot);
        if (current == null || !(Boolean) call(current, "isSimilar", soldStack)) return;
        int currentAmount = ((Number) call(current, "getAmount")).intValue();
        int soldAmount = ((Number) call(soldStack, "getAmount")).intValue();
        int remaining = currentAmount - soldAmount;
        Object remainder = null;
        if (remaining > 0) {
            remainder = call(current, "clone");
            call(remainder, "setAmount", remaining);
        }
        call(inventory, "setItem", slot, remainder);
    }

    private boolean shouldNotifyAutoSell(Object player) {
        try {
            String id = uuid(player);
            Object dataFolder = call(plugin, "getDataFolder");
            Object file = construct(type("java.io.File"), dataFolder, "community196.properties");
            Object props = construct(type("java.util.Properties"));
            Object fis = construct(type("java.io.FileInputStream"), file);
            try {
                call(props, "load", fis);
            } finally {
                call(fis, "close");
            }
            String val = String.valueOf(call(props, "getProperty", id + ".autosellnotify", "true"));
            return Boolean.parseBoolean(val);
        } catch (Throwable ignored) {
            return true;
        }
    }

    private List<String> teamMemberIds(String teamId) {
        List<String> ids = new ArrayList<>();
        if (teamId == null) return ids;
        Properties teams = teamData();
        if (teams == null) return ids;
        String raw = teams.getProperty("team." + teamId + ".members", "");
        for (String part : raw.split(",")) {
            String id = part.trim();
            if (id.isEmpty() || containsIgnoreCase(ids, id)) continue;
            ids.add(id);
        }
        return ids;
    }

    private void notifyAutoSell(List<String> ids, String message) {
        for (String id : ids)
            try {
                Object online = call(type("org.bukkit.Bukkit"), "getPlayer", UUID.fromString(id));
                if (online != null && shouldNotifyAutoSell(online)) actionBar(online, message);
            } catch (Throwable ignored) {
            }
    }

    private Object offlinePlayer(String id) {
        try {
            return call(type("org.bukkit.Bukkit"), "getOfflinePlayer", UUID.fromString(id));
        } catch (Throwable error) {
            return null;
        }
    }

    private boolean withdrawOffline(Object player, double amount) {
        try {
            return Boolean.TRUE.equals(call(field(type(RELEASE), "economy"), "withdraw", player, amount));
        } catch (Throwable error) {
            logger.log(Level.SEVERE, "Terugdraaien van Auto Sell Chest-uitbetaling mislukte", root(error));
            return false;
        }
    }

    private Object autoChestLocation(String chestKey) {
        try {
            String encoded = chestKey.substring(AUTO_CHEST_PREFIX.length());
            String[] parts =
                    new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8).split("\\|", -1);
            if (parts.length != 4) return null;
            Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
            if (world == null) return null;
            return construct(
                    type("org.bukkit.Location"),
                    world,
                    (double) Integer.parseInt(parts[1]),
                    (double) Integer.parseInt(parts[2]),
                    (double) Integer.parseInt(parts[3]));
        } catch (Throwable error) {
            return null;
        }
    }

    private Object sellHopperLocation(String hopperKey) {
        try {
            String encoded = hopperKey.substring(SELL_HOPPER_PREFIX.length());
            String[] parts =
                    new String(Base64.getUrlDecoder().decode(encoded), StandardCharsets.UTF_8).split("\\|", -1);
            if (parts.length != 4) return null;
            Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
            if (world == null) return null;
            return construct(
                    type("org.bukkit.Location"),
                    world,
                    (double) Integer.parseInt(parts[1]),
                    (double) Integer.parseInt(parts[2]),
                    (double) Integer.parseInt(parts[3]));
        } catch (Throwable error) {
            return null;
        }
    }

    private String chunkKey(Object world, int chunkX, int chunkZ) {
        return String.valueOf(call(world, "getName")) + "|" + chunkX + "|" + chunkZ;
    }

    private void releaseSpawnerChunkTicketIfUnused(String removedSpawnerKey, Object removedLoc) {
        try {
            if (removedLoc == null) return;
            Object world = call(removedLoc, "getWorld");
            int chunkX = ((Number) call(removedLoc, "getBlockX")).intValue() >> 4;
            int chunkZ = ((Number) call(removedLoc, "getBlockZ")).intValue() >> 4;
            String ticketKey = chunkKey(world, chunkX, chunkZ);
            for (String otherKey : locations) {
                if (otherKey.equals(removedSpawnerKey)) continue;
                Object otherLoc = location(otherKey);
                if (otherLoc == null) continue;
                Object otherWorld = call(otherLoc, "getWorld");
                int otherX = ((Number) call(otherLoc, "getBlockX")).intValue() >> 4;
                int otherZ = ((Number) call(otherLoc, "getBlockZ")).intValue() >> 4;
                if (ticketKey.equals(chunkKey(otherWorld, otherX, otherZ))) return;
            }
            if (spawnerChunkTickets.remove(ticketKey)
                    && !redstoneChunkTickets.contains(ticketKey)
                    && !autoChestTicketChunks.contains(ticketKey))
                call(world, "removePluginChunkTicket", chunkX, chunkZ, plugin);
        } catch (Throwable error) {
            logger.log(Level.FINE, "Spawnerchunk ticket vrijgeven", root(error));
        }
    }

    private void releaseUnusedAutoChestChunk(String removedChestKey) {
        try {
            Object removedLoc = autoChestLocation(removedChestKey);
            if (removedLoc == null) return;
            Object world = call(removedLoc, "getWorld");
            int chunkX = ((Number) call(removedLoc, "getBlockX")).intValue() >> 4;
            int chunkZ = ((Number) call(removedLoc, "getBlockZ")).intValue() >> 4;
            String ticketKey = chunkKey(world, chunkX, chunkZ);
            for (String otherKey : autoChestLocations) {
                Object otherLoc = autoChestLocation(otherKey);
                if (otherLoc == null
                        || !String.valueOf(call(call(otherLoc, "getWorld"), "getName"))
                                .equals(String.valueOf(call(world, "getName")))) continue;
                int otherX = ((Number) call(otherLoc, "getBlockX")).intValue() >> 4;
                int otherZ = ((Number) call(otherLoc, "getBlockZ")).intValue() >> 4;
                if (otherX == chunkX && otherZ == chunkZ) return;
            }
            if (autoChestTicketChunks.remove(ticketKey)
                    && !redstoneChunkTickets.contains(ticketKey)
                    && !spawnerChunkTickets.contains(ticketKey))
                call(world, "removePluginChunkTicket", chunkX, chunkZ, plugin);
        } catch (Throwable error) {
            logger.log(Level.FINE, "Auto Sell Chest chunk ticket vrijgeven", root(error));
        }
    }

    private void releaseAllAutoChestChunks() {
        for (String ticketKey : new ArrayList<>(autoChestTicketChunks))
            try {
                String[] parts = ticketKey.split("\\|", -1);
                if (parts.length != 3) continue;
                Object world = call(type("org.bukkit.Bukkit"), "getWorld", parts[0]);
                if (world != null
                        && !redstoneChunkTickets.contains(ticketKey)
                        && !spawnerChunkTickets.contains(ticketKey))
                    call(
                            world,
                            "removePluginChunkTicket",
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2]),
                            plugin);
            } catch (Throwable error) {
                logger.log(Level.FINE, "Auto Sell Chest chunk ticket opruimen", root(error));
            }
        autoChestTicketChunks.clear();
    }

    private double totalSellValue(String key) {
        double total = 0;
        for (String prop : itemProperties(key)) {
            String material = prop.substring((key + ".item.").length());
            total += shopPrice(material) * longValue(prop, 0);
        }
        return total;
    }

    private double shopPrice(String material) {
        try {
            Method method = type(RELEASE).getDeclaredMethod("sellPrice", String.class);
            method.setAccessible(true);
            return Math.max(0, ((Number) method.invoke(null, material)).doubleValue());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private Object spawnerDef(String mob) {
        try {
            Method method = type(RELEASE).getDeclaredMethod("def", String.class);
            method.setAccessible(true);
            return method.invoke(null, norm(mob));
        } catch (Throwable error) {
            throw new IllegalStateException("Spawnerconfig ontbreekt voor " + mob, root(error));
        }
    }

    private long gemPurchasePrice(Object def) {
        long configured = Math.max(1, numberField(def, "gemPrice").longValue());
        return Math.max(1, configured / 2 + configured % 2);
    }

    private long gems(Object player) {
        return ((Number) staticHelper("getGems", player)).longValue();
    }

    private boolean takeGems(Object player, long amount) {
        return Boolean.TRUE.equals(staticHelper("takeGems", player, amount));
    }

    private boolean deposit(Object player, double amount) {
        return Boolean.TRUE.equals(staticHelper("deposit", player, amount));
    }

    private Object staticHelper(String methodName, Object... args) {
        try {
            Class<?> owner = type(RELEASE);
            for (Method method : owner.getDeclaredMethods())
                if (method.getName().equals(methodName) && compatible(method.getParameterTypes(), args)) {
                    method.setAccessible(true);
                    return method.invoke(null, args);
                }
            throw new NoSuchMethodException(methodName);
        } catch (Throwable error) {
            throw new IllegalStateException(methodName, root(error));
        }
    }

    private void flushIfDue() {
        long now = System.currentTimeMillis();
        if (dirty && now - lastSave >= 5000 && now - lastSaveAttempt >= 5000) saveNow();
        if (sellChestDirty && now - lastSellChestSave >= 5000 && now - lastSellChestSaveAttempt >= 5000)
            saveSellChestData();
    }

    private void saveSoon() {
        dirty = true;
        flushIfDue();
    }

    private void saveSellChestSoon() {
        sellChestDirty = true;
        flushIfDue();
    }

    private void loadPropertiesWithBackup(Properties target, Path primary, Path backup, String label)
            throws IOException {
        target.clear();
        boolean exists = Files.exists(primary);
        boolean empty = exists && Files.size(primary) == 0L;
        if (exists && !empty) {
            try (InputStream input = Files.newInputStream(primary)) {
                target.load(input);
                return;
            } catch (IOException | IllegalArgumentException primaryError) {
                target.clear();
                if (!Files.exists(backup)) {
                    throw new IOException(
                            label + " is ongeldig; er is geen back-up om gegevensverlies te voorkomen.", primaryError);
                }
                try (InputStream input = Files.newInputStream(backup)) {
                    target.load(input);
                } catch (IOException | IllegalArgumentException backupError) {
                    primaryError.addSuppressed(backupError);
                    throw new IOException(
                            label + " en de back-up zijn ongeldig; gegevens zijn niet overschreven.", primaryError);
                }
                logger.log(
                        Level.WARNING,
                        label + " kon niet worden gelezen; de laatste geldige back-up wordt gebruikt.",
                        primaryError);
                dirty = true;
                restorePropertiesBackup(backup, primary, label);
                return;
            }
        }

        if (Files.exists(backup)) {
            try (InputStream input = Files.newInputStream(backup)) {
                target.load(input);
            } catch (IOException | IllegalArgumentException backupError) {
                throw new IOException(label + " ontbreekt of is leeg en de back-up is ongeldig.", backupError);
            }
            logger.warning(label + " ontbreekt of is leeg; de laatste geldige back-up wordt gebruikt.");
            dirty = true;
            restorePropertiesBackup(backup, primary, label);
        }
    }

    private void restorePropertiesBackup(Path backup, Path primary, String label) {
        try {
            copyFileAtomically(backup, primary);
        } catch (IOException error) {
            logger.log(
                    Level.WARNING,
                    label + " is in geheugen hersteld, maar de back-up kon niet naar het bestand worden teruggezet.",
                    error);
        }
    }

    private static void copyFileAtomically(Path source, Path target) throws IOException {
        Path temporary =
                Files.createTempFile(target.getParent(), target.getFileName().toString() + "-", ".tmp");
        try {
            Files.copy(source, temporary, StandardCopyOption.REPLACE_EXISTING);
            replaceFileAtomically(temporary, target);
            temporary = null;
        } finally {
            if (temporary != null) Files.deleteIfExists(temporary);
        }
    }

    private static void replaceFileAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException error) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private boolean saveNow() {
        synchronized (DATA_LOCK) {
            Path temp = null;
            try {
                lastSaveAttempt = System.currentTimeMillis();
                Files.createDirectories(dataFile.getParent());
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                data.store(
                        bytes,
                        "OnzeSMP placeable GemShop spawners; prices use virtual-spawners-config and sell-prices.properties");
                temp = Files.createTempFile(dataFile.getParent(), "gemshop-spawners-", ".tmp");
                Files.write(temp, bytes.toByteArray());
                replaceFileAtomically(temp, dataFile);
                temp = null;
                try {
                    copyFileAtomically(dataFile, dataBackupFile);
                } catch (IOException backupError) {
                    logger.log(
                            Level.WARNING,
                            "Spawnerdata is opgeslagen, maar de back-up kon niet worden bijgewerkt.",
                            backupError);
                }
                dirty = false;
                lastSave = System.currentTimeMillis();
                lastSaveAttempt = lastSave;
                return true;
            } catch (IOException error) {
                logger.log(Level.SEVERE, "GemShop spawner data kon niet worden opgeslagen", error);
                return false;
            } finally {
                if (temp != null)
                    try {
                        Files.deleteIfExists(temp);
                    } catch (IOException error) {
                        logger.log(Level.FINE, "Tijdelijk spawnerbestand opruimen", error);
                    }
            }
        }
    }

    private boolean saveSellChestData() {
        synchronized (DATA_LOCK) {
            try {
                lastSellChestSaveAttempt = System.currentTimeMillis();
                Files.createDirectories(sellChestFolder);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                sellChestData.store(bytes, "OnzeSMP Auto Sell Chest owners, trusted players and player earnings");
                Path temp = Files.createTempFile(sellChestFolder, "sellchests-", ".tmp");
                try {
                    Files.write(temp, bytes.toByteArray());
                    try {
                        Files.move(
                                temp,
                                sellChestFile,
                                StandardCopyOption.ATOMIC_MOVE,
                                StandardCopyOption.REPLACE_EXISTING);
                    } catch (AtomicMoveNotSupportedException error) {
                        Files.move(temp, sellChestFile, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(temp);
                }
                sellChestDirty = false;
                lastSellChestSave = System.currentTimeMillis();
                lastSellChestSaveAttempt = lastSellChestSave;
                return true;
            } catch (IOException error) {
                logger.log(Level.SEVERE, "Auto Sell Chest-data kon niet worden opgeslagen", error);
                return false;
            }
        }
    }

    private boolean saveRedstoneChunkData() {
        synchronized (DATA_LOCK) {
            try {
                Files.createDirectories(redstoneChunkFolder);
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                redstoneChunkData.store(
                        bytes, "Chunks kept loaded for registered OnzeSMP redstone farms; maximum 50 chunks");
                Path temp = Files.createTempFile(redstoneChunkFolder, "redstone-chunks-", ".tmp");
                try {
                    Files.write(temp, bytes.toByteArray());
                    try {
                        Files.move(
                                temp,
                                redstoneChunkFile,
                                StandardCopyOption.ATOMIC_MOVE,
                                StandardCopyOption.REPLACE_EXISTING);
                    } catch (AtomicMoveNotSupportedException error) {
                        Files.move(temp, redstoneChunkFile, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(temp);
                }
                return true;
            } catch (IOException error) {
                logger.log(Level.SEVERE, "Redstonefarm-chunks konden niet worden opgeslagen", error);
                return false;
            }
        }
    }

    private Object inventory(int size, String title) {
        return call(type("org.bukkit.Bukkit"), "createInventory", null, size, title);
    }

    private Object icon(String material, int amount, String title, List<String> lore) {
        Object item = itemStack(material, Math.max(1, amount));
        Object meta = call(item, "getItemMeta");
        call(meta, "setDisplayName", title);
        call(meta, "setLore", lore);
        call(item, "setItemMeta", meta);
        return item;
    }

    private Object itemStack(String material, int amount) {
        Object type = enumValue("org.bukkit.Material", material.toUpperCase(Locale.ROOT));
        return construct(type("org.bukkit.inventory.ItemStack"), type, Math.max(1, amount));
    }

    private Object playerHead(Object player, String title, List<String> lore) {
        Object item = icon("PLAYER_HEAD", 1, title, lore);
        try {
            Object meta = call(item, "getItemMeta");
            Method setOwning = null;
            for (Method method : meta.getClass().getMethods())
                if (method.getName().equals("setOwningPlayer") && method.getParameterCount() == 1) {
                    setOwning = method;
                    break;
                }
            if (setOwning != null) {
                setOwning.setAccessible(true);
                setOwning.invoke(meta, player);
            } else call(meta, "setOwner", String.valueOf(call(player, "getName")));
            call(item, "setItemMeta", meta);
        } catch (Throwable ignored) {
        }
        return item;
    }

    private void border(Object inv, String material, String title) {
        Object pane = icon(material, 1, title, List.of());
        int size = ((Number) call(inv, "getSize")).intValue();
        int rows = size / 9;
        for (int s = 0; s < size; s++)
            if (s < 9 || s >= size - 9 || s % 9 == 0 || s % 9 == 8) set(inv, s, call(pane, "clone"));
    }

    private void set(Object inv, int slot, Object item) {
        call(inv, "setItem", slot, item);
    }

    private Map<?, ?> addItem(Object inventory, Object item) {
        Object array = Array.newInstance(type("org.bukkit.inventory.ItemStack"), 1);
        Array.set(array, 0, item);
        Object result = call(inventory, "addItem", (Object) array);
        return result instanceof Map<?, ?> map ? map : Map.of();
    }

    private Map<?, ?> removeItem(Object inventory, Object item) {
        Object array = Array.newInstance(type("org.bukkit.inventory.ItemStack"), 1);
        Array.set(array, 0, item);
        Object result = call(inventory, "removeItem", (Object) array);
        return result instanceof Map<?, ?> map ? map : Map.of();
    }

    private long leftoverAmount(Map<?, ?> leftover) {
        long amount = 0;
        for (Object value : leftover.values())
            try {
                amount += ((Number) call(value, "getAmount")).longValue();
            } catch (Throwable ignored) {
            }
        return amount;
    }

    private void dropLeftovers(Object player, Map<?, ?> leftovers) {
        if (leftovers == null || leftovers.isEmpty()) return;
        Object world = call(player, "getWorld");
        Object location = call(player, "getLocation");
        for (Object stack : leftovers.values()) call(world, "dropItemNaturally", location, stack);
    }

    private void listen(String eventName, String priority, Consumer<Object> handler) throws Exception {
        listen(type(eventName), eventName, priority, handler);
    }

    private void listen(Class<?> eventType, String eventName, String priority, Consumer<Object> handler)
            throws Exception {
        Object listener = Proxy.newProxyInstance(
                type("org.bukkit.event.Listener").getClassLoader(),
                new Class<?>[] {type("org.bukkit.event.Listener")},
                (proxy, method, args) -> proxyObjectMethod(proxy, method, args));
        Object executor = Proxy.newProxyInstance(
                type("org.bukkit.plugin.EventExecutor").getClassLoader(),
                new Class<?>[] {type("org.bukkit.plugin.EventExecutor")},
                (proxy, method, args) -> {
                    if (method.getName().equals("execute")
                            && args != null
                            && args.length >= 2
                            && eventType.isInstance(args[1])) {
                        try {
                            handler.accept(args[1]);
                        } catch (Throwable error) {
                            logger.log(Level.WARNING, eventName, root(error));
                        }
                        return null;
                    }
                    return proxyObjectMethod(proxy, method, args);
                });
        Object pm = call(type("org.bukkit.Bukkit"), "getPluginManager");
        Object eventPriority = enumValue("org.bukkit.event.EventPriority", priority);
        call(pm, "registerEvent", eventType, listener, eventPriority, executor, plugin, false);
    }

    private static Object call(Object target, String name, Object... args) {
        if (target == null) throw new IllegalStateException("null receiver for " + name);
        Class<?> owner = target instanceof Class<?> cls ? cls : target.getClass();
        for (Class<?> cls = owner; cls != null; cls = cls.getSuperclass())
            for (Method method : cls.getDeclaredMethods()) {
                if (!method.getName().equals(name) || !compatible(method.getParameterTypes(), args)) continue;
                try {
                    method.setAccessible(true);
                    return method.invoke(target instanceof Class<?> ? null : target, args);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException(name, root(error));
                }
            }
        for (Method method : owner.getMethods())
            if (method.getName().equals(name) && compatible(method.getParameterTypes(), args)) {
                try {
                    return method.invoke(target instanceof Class<?> ? null : target, args);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException(name, root(error));
                }
            }
        throw new IllegalStateException("Missing method " + owner.getName() + "." + name + "/" + args.length);
    }

    private static Object construct(Class<?> type, Object... args) {
        for (Constructor<?> constructor : type.getDeclaredConstructors())
            if (compatible(constructor.getParameterTypes(), args))
                try {
                    constructor.setAccessible(true);
                    return constructor.newInstance(args);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException(type.getName(), root(error));
                }
        throw new IllegalStateException("No compatible constructor " + type.getName());
    }

    private static Object field(Object target, String name) {
        Class<?> owner = target instanceof Class<?> cls ? cls : target.getClass();
        for (Class<?> cls = owner; cls != null; cls = cls.getSuperclass())
            try {
                Field field = cls.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target instanceof Class<?> ? null : target);
            } catch (NoSuchFieldException ignored) {
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException(name, root(error));
            }
        throw new IllegalStateException("Missing field " + owner.getName() + "." + name);
    }

    private static Class<?> type(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException(name, error);
        }
    }

    private static Object enumValue(String className, String value) {
        return call(type(className), "valueOf", value);
    }

    private static boolean compatible(Class<?>[] params, Object[] args) {
        if (params.length != args.length) return false;
        for (int i = 0; i < params.length; i++) {
            if (args[i] == null) {
                if (params[i].isPrimitive()) return false;
                continue;
            }
            Class<?> expected = wrap(params[i]);
            if (!expected.isAssignableFrom(args[i].getClass())) return false;
        }
        return true;
    }

    private static Object proxyObjectMethod(Object proxy, Method method, Object[] args) {
        return switch (method.getName()) {
            case "toString" -> "OnzeSMP GemSpawner listener";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == (args == null || args.length == 0 ? null : args[0]);
            default -> null;
        };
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

    private static boolean cancelled(Object event) {
        try {
            return (Boolean) call(event, "isCancelled");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void cancel(Object event) {
        call(event, "setCancelled", true);
    }

    private static void send(Object player, String message) {
        call(player, "sendMessage", "§b§lOnzeSMP §8» " + message);
    }

    private static void actionBar(Object player, String message) {
        try {
            Object spigot = call(player, "spigot");
            Object actionBar = enumValue("net.md_5.bungee.api.ChatMessageType", "ACTION_BAR");
            Object components = call(type("net.md_5.bungee.api.chat.TextComponent"), "fromLegacyText", message);
            call(spigot, "sendMessage", actionBar, components);
        } catch (Throwable legacyError) {
            try {
                call(player, "sendActionBar", message);
            } catch (Throwable ignored) {
            }
        }
    }

    private static String norm(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean validMob(String value) {
        return Set.of("zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton")
                .contains(norm(value));
    }

    private static String pretty(String value) {
        String[] parts = norm(value).split("_");
        StringBuilder out = new StringBuilder();
        for (String p : parts) {
            if (out.length() > 0) out.append(' ');
            if (!p.isEmpty()) out.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        }
        return out.toString();
    }

    private static Number numberField(Object target, String name) {
        return (Number) field(target, name);
    }

    private static String stringField(Object target, String name) {
        return String.valueOf(field(target, name));
    }

    private int intValue(String key, int fallback) {
        return (int) longValue(key, fallback);
    }

    private long longValue(String key, long fallback) {
        try {
            return Long.parseLong(data.getProperty(key, Long.toString(fallback)));
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static long parseLong(String value, long fallback) {
        try {
            return value == null ? fallback : Long.parseLong(value);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private boolean bool(String key, boolean fallback) {
        return Boolean.parseBoolean(data.getProperty(key, Boolean.toString(fallback)));
    }

    private static Throwable root(Throwable error) {
        while (error.getCause() != null && error.getCause() != error) error = error.getCause();
        return error;
    }

    private static final class PendingDispense {
        final String worldName;
        final int x;
        final int y;
        final int z;
        final String material;
        int remaining;

        PendingDispense(String worldName, int x, int y, int z, String material, int remaining) {
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
            this.material = material;
            this.remaining = remaining;
        }
    }

    private static final class RedstoneSelection {
        final String worldName;
        final int x;
        final int y;
        final int z;

        RedstoneSelection(String worldName, int x, int y, int z) {
            this.worldName = worldName;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private record MenuSession(String key, String mode, int page, List<Object> targets) {
        MenuSession(String key, String mode) {
            this(key, mode, 0, List.of());
        }
    }
}
