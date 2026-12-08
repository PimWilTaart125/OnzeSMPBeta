package onzesmp.feature.rewards;

import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import onzesmp.plugin.update.BanFix214;
import onzesmp.plugin.update.BannedMods215;
import onzesmp.plugin.update.Duels216;
import onzesmp.plugin.update.GuiGuard211;
import onzesmp.plugin.update.KeyGive208;
import onzesmp.plugin.update.RtpWorld209;

public final class Season1Features {
    private static final Set<UUID> STAFFMODE = ConcurrentHashMap.newKeySet();

    public static boolean inStaffMode(UUID id) {
        return STAFFMODE.contains(id);
    }

    private static final Set<UUID> MAINTAINER = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, SavedInv> EVENT_INV = new ConcurrentHashMap<>();
    private static final Map<UUID, int[]> QUESTS = new ConcurrentHashMap<>();
    private static final Map<String, Loc[]> DUELS = new ConcurrentHashMap<>();
    private static final Map<UUID, String> DUEL_QUEUE = new ConcurrentHashMap<>();
    public static final Map<UUID, String> DUEL_EDITOR = new ConcurrentHashMap<>();
    public static final Map<String, DuelMapData> DUEL_MAPS = new ConcurrentHashMap<>();
    public static final Map<String, SavedInv> DUEL_KITS = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> EVENT_SELECT = new ConcurrentHashMap<>();
    private static final Map<UUID, Object> EVENT_C1 = new ConcurrentHashMap<>();
    private static final Map<UUID, Object> EVENT_C2 = new ConcurrentHashMap<>();
    private static boolean maintenance = false;
    private static int badTpsAlerts = 0;
    private static boolean tpsBad = false;
    private static Object plugin;
    public static final Properties REWARDS = new Properties();
    private static Path rewardsFile;

    public static void install(Object p) {
        plugin = p;
        try {
            registerCommand("mobkill", (sender, args) -> mobkill(sender));
            registerCommand("staffmode", (sender, args) -> staffmode(sender));
            registerCommand("maintance", (sender, args) -> maintenance(sender));
            registerCommand("createspawn", (sender, args) -> createSpawn(sender, args));
            registerCommand("setduel", (sender, args) -> setDuel(sender, args));
            registerCommand("duelmap", (sender, args) -> duelMap(sender, args));
            registerCommand("duel", (sender, args) -> duel(sender, args));
            registerCommand("quests", (sender, args) -> quests(sender));
            registerCommand("quest", (sender, args) -> quests(sender));
            registerCommand("seizoen1", (sender, args) -> seasonHub(sender));
            registerCommand("dagelijks", (sender, args) -> dailyReward(sender));
            registerCommand("eventprot", (sender, args) -> eventProt(sender));
            loadRewards();
            registerOnzesmpWrapper();
            registerEvents();
            startTasks();
            Opening203.install(p);
            KeyGive208.install(p);
            RtpWorld209.install(p);
            BannedMods215.install(p);
            BanFix214.install(p);
            GuiGuard211.install(p);
            Duels216.install(p);
            log("OnzeSMP Seizoen 1 features geladen.");
        } catch (Throwable t) {
            log("Seizoen 1 features konden niet volledig laden: " + t);
        }
    }

    public static void loadRewards() {
        try {
            Object folder = invoke(plugin, "getDataFolder");
            Path dir = ((File) folder).toPath();
            Files.createDirectories(dir);
            rewardsFile = dir.resolve("seizoen1-beloningen.properties");
            if (Files.isRegularFile(rewardsFile))
                try (InputStream in = Files.newInputStream(rewardsFile)) {
                    REWARDS.load(in);
                }
        } catch (Throwable t) {
            log("Dagelijkse beloningen konden niet worden geladen: " + t.getMessage());
        }
    }

    public static synchronized void saveRewards() {
        if (rewardsFile == null) return;
        try (OutputStream out = Files.newOutputStream(rewardsFile)) {
            REWARDS.store(out, "OnzeSMP Seizoen 1 dagelijkse beloningen");
        } catch (Throwable t) {
            log("Dagelijkse beloningen konden niet worden opgeslagen: " + t.getMessage());
        }
    }

    public static boolean seasonHub(Object sender) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers kunnen dit commando gebruiken.");
            return true;
        }
        msg(sender, "§b§lONZESMP §f§lSEIZOEN 1");
        msg(sender, "§7Dagelijkse beloning: §f/dagelijks");
        msg(sender, "§7Opdrachten: §f/quests §8• §7Duels: §f/duel");
        msg(sender, "§7Winkel: §f/shop §8• §7Bestellingen: §f/orders");
        msg(sender, "§7Edelstenenwinkel: §f/gemsshop §8• §7Veilinghuis: §f/ah");
        return true;
    }

    public static boolean dailyReward(Object sender) throws Throwable {
        return Opening203.daily(sender, new String[0]);
    }

    public interface Cmd {
        boolean run(Object sender, String[] args) throws Throwable;
    }

    public static List<Object> elements(Object o) {
        if (o instanceof Collection<?> c) return new ArrayList<>(c);
        List<Object> result = new ArrayList<>();
        for (int i = 0; i < Array.getLength(o); i++) result.add(Array.get(o, i));
        return result;
    }

    public static Object proxyObject(Object o, Method m, Object[] a) {
        return switch (m.getName()) {
            case "hashCode" -> System.identityHashCode(o);
            case "equals" -> o == a[0];
            case "toString" -> "OnzeSMP listener";
            default -> null;
        };
    }

    public static void registerCommand(String name, Cmd fn) throws Throwable {
        Object cmd = invoke(plugin, "getCommand", name);
        if (cmd == null) {
            log("Command ontbreekt in plugin.yml: /" + name);
            return;
        }
        Class<?> exec = Class.forName("org.bukkit.command.CommandExecutor");
        Object proxy = Proxy.newProxyInstance(exec.getClassLoader(), new Class[] {exec}, (o, m, a) -> {
            if (m.getName().equals("onCommand")) {
                try {
                    return fn.run(a[0], (String[]) a[3]);
                } catch (Throwable t) {
                    log("Command /" + name + " mislukt: " + t);
                    msg(a[0], "§cDe actie is niet afgerond. Meld dit bij staff.");
                    return true;
                }
            }
            if (m.getName().equals("toString")) return "OnzeSMPSeason1Command(" + name + ")";
            if (m.getName().equals("hashCode")) return System.identityHashCode(o);
            if (m.getName().equals("equals")) return o == a[0];
            return false;
        });
        invoke(cmd, "setExecutor", proxy);
    }

    public static void registerOnzesmpWrapper() throws Throwable {
        Object cmd = invoke(plugin, "getCommand", "onzesmp");
        if (cmd == null) return;
        Object old = invoke(cmd, "getExecutor");
        Class<?> exec = Class.forName("org.bukkit.command.CommandExecutor");
        Object proxy = Proxy.newProxyInstance(exec.getClassLoader(), new Class[] {exec}, (o, m, a) -> {
            if (!m.getName().equals("onCommand")) return false;
            Object sender = a[0];
            String[] args = (String[]) a[3];
            if (args.length >= 2 && args[0].equalsIgnoreCase("season")) {
                if (!args[1].equals("1")) {
                    msg(sender, "§cOnzeSMP heeft alleen Seizoen 1. §7Seizoen 2 bestaat nog niet.");
                    return true;
                }
                msg(sender, "§6OnzeSMP §8» §fJe speelt op §eSeizoen 1§f.");
                return true;
            }
            return invokeBoolean(old, "onCommand", a);
        });
        invoke(cmd, "setExecutor", proxy);
    }

    public static void registerEvents() throws Throwable {
        event("org.bukkit.event.entity.CreatureSpawnEvent", "HIGHEST", true, (e) -> mobSpawn(e));
        event("org.bukkit.event.player.PlayerCommandPreprocessEvent", "HIGHEST", false, (e) -> commandEvent(e));
        event("org.bukkit.event.player.PlayerLoginEvent", "HIGHEST", false, (e) -> login(e));
        event("org.bukkit.event.server.ServerListPingEvent", "HIGHEST", true, (e) -> ping(e));
        event("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", true, (e) -> join(e));
        event("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", true, (e) -> quit(e));
        event("org.bukkit.event.block.BlockBreakEvent", "LOWEST", false, (e) -> blockBreak(e));
        event("org.bukkit.event.block.BlockBreakEvent", "MONITOR", true, (e) -> questMine(invoke(e, "getPlayer")));
        event("org.bukkit.event.entity.EntityDeathEvent", "MONITOR", true, (e) -> entityDeath(e));
        event("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", true, (e) -> interact(e));
        event("org.bukkit.event.player.AsyncPlayerChatEvent", "HIGHEST", true, (e) -> chat(e));
    }

    public interface Ev {
        void run(Object e) throws Throwable;
    }

    public static void event(String cls, String priority, boolean ignore, Ev handler) throws Throwable {
        Class<?> eventCls = Class.forName(cls),
                listenerCls = Class.forName("org.bukkit.event.Listener"),
                executorCls = Class.forName("org.bukkit.plugin.EventExecutor"),
                pmCls = Class.forName("org.bukkit.plugin.PluginManager");
        Object listener = Proxy.newProxyInstance(
                listenerCls.getClassLoader(), new Class[] {listenerCls}, (o, m, a) -> proxyObject(o, m, a));
        Object executor = Proxy.newProxyInstance(executorCls.getClassLoader(), new Class[] {executorCls}, (o, m, a) -> {
            if (m.getName().equals("execute")) {
                if (eventCls.isInstance(a[1]))
                    try {
                        handler.run(a[1]);
                    } catch (Throwable t) {
                        log("Event " + cls + " mislukt: " + t);
                    }
                return null;
            }
            return proxyObject(o, m, a);
        });
        Object pm = invokeStatic(Class.forName("org.bukkit.Bukkit"), "getPluginManager");
        Object pr = Enum.valueOf((Class) Class.forName("org.bukkit.event.EventPriority"), priority);
        invoke(pm, "registerEvent", eventCls, listener, pr, executor, plugin, ignore);
    }

    public static void startTasks() throws Throwable {
        Object scheduler = invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler");
        Runnable tpsTask = () -> {
            try {
                double currentTps = getTps();
                if (currentTps < 17.0) {
                    if (!tpsBad) {
                        tpsBad = true;
                        badTpsAlerts = 0;
                    }
                    if (badTpsAlerts < 3) {
                        badTpsAlerts++;
                        broadcast("§cALERT TPS HAS DROPPED!! §fPlease Dm §eDeazlim21 §fon Discord §7("
                                + String.format(Locale.US, "%.1f", currentTps) + " TPS, alert " + badTpsAlerts + "/3)");
                    }
                } else {
                    tpsBad = false;
                    badTpsAlerts = 0;
                }
            } catch (Throwable ignored) {
            }
        };
        invoke(scheduler, "runTaskTimer", plugin, tpsTask, 0L, 3600L);
    }

    public static double getTps() throws Throwable {
        Object server = invokeStatic(Class.forName("org.bukkit.Bukkit"), "getServer");
        try {
            Object arr = invoke(server, "getTPS");
            return Array.getDouble(arr, 0);
        } catch (Throwable x) {
            return 20.0;
        }
    }

    public static void mobSpawn(Object e) throws Throwable {
        Object ent = invoke(e, "getEntity");
        String type = String.valueOf(invoke(ent, "getType"));
        if (type.equals("VILLAGER") || type.equals("WANDERING_TRADER")) return;
        Object loc = invoke(ent, "getLocation");
        Object world = invoke(loc, "getWorld");
        int cx = ((Number) invoke(loc, "getBlockX")).intValue() >> 4,
                cz = ((Number) invoke(loc, "getBlockZ")).intValue() >> 4;
        int count = 0;
        Object ents = invoke(world, "getChunkAt", cx, cz);
        Object arr = invoke(ents, "getEntities");
        int n = Array.getLength(arr);
        for (int i = 0; i < n; i++) {
            Object x = Array.get(arr, i);
            String t = String.valueOf(invoke(x, "getType"));
            if (!t.equals("VILLAGER")
                    && !t.equals("WANDERING_TRADER")
                    && !t.equals("PLAYER")
                    && !t.equals("ARMOR_STAND")) count++;
        }
        if (count >= 20) invoke(e, "setCancelled", true);
    }

    public static void capMobs() throws Throwable {
        // Spawn admission enforces the cap; do not delete existing pets/items/entities.
    }

    public static boolean mobkill(Object sender) throws Throwable {
        if (!perm(sender, "onzesmp.admin")) {
            msg(sender, "§cGeen toestemming.");
            return true;
        }
        int count = 0;
        Class<?> mob = Class.forName("org.bukkit.entity.Mob");
        for (Object w : elements(invokeStatic(Class.forName("org.bukkit.Bukkit"), "getWorlds")))
            for (Object x : elements(invoke(w, "getEntities"))) {
                String type = String.valueOf(invoke(x, "getType"));
                if (!mob.isInstance(x) || Set.of("VILLAGER", "WANDERING_TRADER").contains(type)) continue;
                invoke(x, "remove");
                count++;
            }
        msg(sender, "§b" + count + " mobs verwijderd.");
        return true;
    }

    public static boolean staffmode(Object sender) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers.");
            return true;
        }
        if (!perm(sender, "onzesmp.staff.staffmode") && !perm(sender, "onzesmp.admin")) {
            msg(sender, "§cGeen toestemming.");
            return true;
        }
        UUID u = uuid(sender);
        if (STAFFMODE.add(u)) {
            hide(sender);
            broadcast("§7" + name(sender) + " left the game.");
            msg(sender, "§aStaffmode §2AAN§a. Je bent onzichtbaar voor spelers.");
        } else {
            STAFFMODE.remove(u);
            show(sender);
            broadcast("§7" + name(sender) + " joined the game.");
            msg(sender, "§cStaffmode §4UIT§c.");
        }
        return true;
    }

    public static void hide(Object p) throws Throwable {
        for (Object x : elements(invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers")))
            if (!uuid(x).equals(uuid(p))) invoke(x, "hidePlayer", plugin, p);
    }

    public static void show(Object p) throws Throwable {
        for (Object x : elements(invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers")))
            if (!uuid(x).equals(uuid(p))) invoke(x, "showPlayer", plugin, p);
    }

    public static boolean maintenance(Object sender) throws Throwable {
        if (!perm(sender, "onzesmp.admin")) {
            msg(sender, "§cGeen toestemming.");
            return true;
        }
        maintenance = !maintenance;
        msg(
                sender,
                maintenance
                        ? "§eServer maintenance §aAAN§e. Alleen Helper/Dev/Developer/staff kan joinen."
                        : "§aServer maintenance §cUIT§a.");
        broadcast(maintenance ? "§e⚙ SERVER ONDER MAINTENANCE ⚙" : "§a✓ SERVER IS WEER OPEN");
        return true;
    }

    public static void login(Object e) throws Throwable {
        if (!maintenance) return;
        Object p = invoke(e, "getPlayer");
        if (isMaintainer(p)) return;
        Object result =
                Enum.valueOf((Class) Class.forName("org.bukkit.event.player.PlayerLoginEvent$Result"), "KICK_OTHER");
        invoke(e, "disallow", result, "§eOnzeSMP Seizoen 1\n§cServer onder Maintenance\n§7Probeer het later opnieuw.");
    }

    public static boolean isMaintainer(Object p) throws Throwable {
        return perm(p, "onzesmp.maintenance.bypass")
                || perm(p, "onzesmp.admin")
                || perm(p, "onzesmp.staff")
                || perm(p, "onzesmp.staffchat")
                || perm(p, "onzesmp.dev")
                || perm(p, "onzesmp.helper")
                || perm(p, "onzesmp.developer");
    }

    public static void ping(Object e) throws Throwable {
        if (maintenance) invoke(e, "setMotd", "§eOnzeSMP Seizoen 1 §8• §cServer onder Maintenance");
        else invoke(e, "setMotd", "§6OnzeSMP Seizoen 1 §8• §aWelkom! §7RTP • Shop • Orders • GemShop • AH");
    }

    public static void chat(Object e) throws Throwable {
        try {
            Object p = invoke(e, "getPlayer");
            if (STAFFMODE.contains(uuid(p))) {
                invoke(e, "setCancelled", true);
                msg(p, "§7Staffmode: je chat is verborgen voor spelers.");
            }
        } catch (Throwable ignored) {
        }
    }

    public static void commandEvent(Object e) throws Throwable {
        Object p = invoke(e, "getPlayer");
        String base = String.valueOf(invoke(e, "getMessage"))
                .trim()
                .split("\\s+")[0]
                .toLowerCase(Locale.ROOT)
                .replaceFirst("^/", "");
        if (base.contains(":")) base = base.substring(base.indexOf(':') + 1);
        if (STAFFMODE.contains(uuid(p))
                && Set.of("tpa", "tpahere", "tpaccept", "tpdeny").contains(base)) {
            invoke(e, "setCancelled", true);
            msg(p, "§cTPA is uitgeschakeld tijdens staffmode.");
        }
    }

    public static void snapshot(Object p) throws Throwable {
        if (EVENT_INV.containsKey(uuid(p))) return;
        Object inv = invoke(p, "getInventory");
        Object contents = cloneArray(invoke(inv, "getContents"));
        Object armor = cloneArray(invoke(inv, "getArmorContents"));
        Object off = invoke(inv, "getItemInOffHand");
        Object ec = invoke(inv, "getItemInOffHand");
        EVENT_INV.put(uuid(p), new SavedInv(contents, armor, off));
    }

    public static void restoreClear(Object p, boolean clear) {
        try {
            Object em = field(plugin, "eventManager");
            if (em != null && !invokeBoolean(em, "isParticipant", invoke(p, "getUniqueId"))) return;
            Object inv = invoke(p, "getInventory");
            invoke(inv, "clear");
            invoke(inv, "setArmorContents", EVENT_INV.get(uuid(p)).armor);
        } catch (Throwable ignored) {
        }
    }

    public static void restoreIfSaved(Object p) {
        try {
            SavedInv s = EVENT_INV.get(uuid(p));
            if (s == null) return;
            Object inv = invoke(p, "getInventory");
            invoke(inv, "setContents", cloneArray(s.contents));
            invoke(inv, "setArmorContents", cloneArray(s.armor));
            invoke(inv, "setItemInOffHand", cloneItem(s.off));
            EVENT_INV.remove(uuid(p));
        } catch (Throwable t) {
            log("Inventarisherstel niet voltooid: " + t);
        }
    }

    public static Object cloneArray(Object arr) throws Throwable {
        int n = Array.getLength(arr);
        Object out = Array.newInstance(arr.getClass().getComponentType(), n);
        for (int i = 0; i < n; i++) {
            Object x = Array.get(arr, i);
            if (x != null)
                try {
                    x = invoke(x, "clone");
                } catch (Throwable ignored) {
                }
            Array.set(out, i, x);
        }
        return out;
    }

    public static void join(Object e) throws Throwable {
        Object p = invoke(e, "getPlayer");
        for (Object other : elements(invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOnlinePlayers")))
            if (STAFFMODE.contains(uuid(other)) && !uuid(p).equals(uuid(other))) invoke(p, "hidePlayer", plugin, other);
    }

    public static void quit(Object e) throws Throwable {
        Object p = invoke(e, "getPlayer");
        STAFFMODE.remove(uuid(p));
        restoreIfSaved(p);
    }

    public static boolean eventProt(Object sender) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers.");
            return true;
        }
        if (!perm(sender, "onzesmp.event.admin") && !perm(sender, "onzesmp.admin")) {
            msg(sender, "§cGeen toestemming.");
            return true;
        }
        EVENT_SELECT.put(uuid(sender), 1);
        msg(sender, "§bSelecteer hoek 1 en hoek 2 door een blok te breken. Je items blijven behouden.");
        return true;
    }

    public static void blockBreak(Object e) throws Throwable {
        Object p = invoke(e, "getPlayer");
        if (EVENT_SELECT.containsKey(uuid(p))) {
            Object b = invoke(e, "getBlock");
            int s = EVENT_SELECT.get(uuid(p));
            if (s == 1) {
                EVENT_C1.put(uuid(p), invoke(b, "getLocation"));
                EVENT_SELECT.put(uuid(p), 2);
                invoke(e, "setCancelled", true);
                msg(p, "§aHoek 1 opgeslagen. §7Breek nu het tweede block voor hoek 2.");
            } else {
                EVENT_C2.put(uuid(p), invoke(b, "getLocation"));
                EVENT_SELECT.remove(uuid(p));
                invoke(e, "setCancelled", true);
                msg(p, "§aHoek 2 opgeslagen. §7Event protection vierkant ingesteld.");
            }
            return;
        }
    }

    public static void interact(Object e) throws Throwable {
        try {
            Object p = invoke(e, "getPlayer");
            String action = String.valueOf(invoke(e, "getAction"));
            if (action.contains("RIGHT_CLICK")) {
                Object item = invoke(e, "getItem");
                if (item != null && String.valueOf(invoke(item, "getType")).equals("PAPER")) {
                    String meta = String.valueOf(invoke(item, "getItemMeta"));
                    if (meta.contains("END") || meta.contains("end")) {
                        invoke(e, "setCancelled", false);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean inEventProtectedArea(Object block) {
        try {
            Object l = invoke(block, "getLocation");
            for (Object v : EVENT_C1.values()) {
                Object w1 = invoke(v, "getWorld");
                if (w1 == null || !w1.equals(invoke(l, "getWorld"))) continue;
                for (Object v2 : EVENT_C2.values()) {
                    if (v2 == null) continue;
                    int x = ((Number) invoke(l, "getBlockX")).intValue(),
                            z = ((Number) invoke(l, "getBlockZ")).intValue();
                    int x1 = ((Number) invoke(v, "getBlockX")).intValue(),
                            x2 = ((Number) invoke(v2, "getBlockX")).intValue(),
                            z1 = ((Number) invoke(v, "getBlockZ")).intValue(),
                            z2 = ((Number) invoke(v2, "getBlockZ")).intValue();
                    if (x >= Math.min(x1, x2)
                            && x <= Math.max(x1, x2)
                            && z >= Math.min(z1, z2)
                            && z <= Math.max(z1, z2)) return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void questMine(Object p) {
        try {
            Opening203.quest(p, "mine", 25, 1000, 250);
        } catch (Throwable t) {
            log("Miningquest: " + t);
        }
    }

    public static void entityDeath(Object e) throws Throwable {
        Object ent = invoke(e, "getEntity");
        if (!Class.forName("org.bukkit.entity.Mob").isInstance(ent)) return;
        Object killer = invoke(ent, "getKiller");
        if (killer != null) questKill(killer);
    }

    public static void questKill(Object p) {
        try {
            Opening203.quest(p, "mobs", 10, 1500, 250);
        } catch (Throwable t) {
            log("Mobquest: " + t);
        }
    }

    public static boolean quests(Object sender) throws Throwable {
        return Opening203.quests(sender);
    }

    public static void reward(Object p, double money, long claims) throws Throwable {
        Object em = field(plugin, "economyManager"), cm = field(plugin, "claimManager");
        if (em == null || cm == null) throw new IllegalStateException("Beloningsmanagers ontbreken");
        invoke(em, "deposit", p, money);
        invoke(cm, "addBonusBlocks", uuid(p), claims);
    }

    public static boolean duel(Object sender, String[] args) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers kunnen dit commando gebruiken.");
            return true;
        }
        boolean admin = perm(sender, "onzesmp.admin");
        if (args.length == 0) {
            msg(sender, "§b§lONZESMP DUELS §8• §fSeizoen 1");
            msg(sender, "§7Kies een duel via het duelmenu. Maps, kits, tijd en rondes worden per duel ingesteld.");
            msg(sender, "§bBeschikbare maps: §f" + DUEL_MAPS.keySet());
            if (admin) msg(sender, "§7Beheer: §f/duel edit map <naam> §8| §f/duel create kit <naam>");
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("edit")) {
            if (!admin) {
                msg(sender, "§cJe hebt geen toestemming om duelmaps te bewerken.");
                return true;
            }
            if (args.length >= 3 && args[1].equalsIgnoreCase("map")) {
                String n = args[2].toLowerCase(Locale.ROOT);
                DuelMapData d = DUEL_MAPS.computeIfAbsent(n, k -> new DuelMapData(n));
                DUEL_EDITOR.put(uuid(sender), n);
                msg(sender, "§bDuel-editor geopend voor §f" + n + "§b.");
                msg(sender, "§7Gebruik §f/duel setspawn team1 §7en §f/duel setspawn team2§7.");
                msg(sender, "§7Verder: §f/duel settime <min> <max>§7, §f/duel allowkit <kit>§7, §f/duel edit stop§7.");
                return true;
            }
            if (args.length >= 2 && args[1].equalsIgnoreCase("stop")) {
                DUEL_EDITOR.remove(uuid(sender));
                msg(sender, "§aDuel-editor afgesloten.");
                return true;
            }
            msg(sender, "§eGebruik: /duel edit map <naam> of /duel edit stop");
            return true;
        }
        if (sub.equals("setprot")) {
            if (!admin) {
                msg(sender, "§cGeen toestemming.");
                return true;
            }
            msg(
                    sender,
                    "§bDuelgebied-selectie §7• Gebruik de bestaande selectietool en sla daarna op met §f/duel setmap <naam>§7.");
            return true;
        }
        if (sub.equals("setmap")) {
            if (!admin || args.length < 2) {
                msg(sender, "§eGebruik: /duel setmap <naam>");
                return true;
            }
            String n = args[1].toLowerCase(Locale.ROOT);
            if (DUEL_MAPS.containsKey(n)) {
                msg(
                        sender,
                        "§eMap §f" + n + " §ebestaat al. Gebruik §f/duel edit map " + n
                                + "§e om hem bewust te wijzigen.");
                return true;
            }
            DuelMapData d = new DuelMapData(n);
            DUEL_MAPS.put(n, d);
            DUEL_EDITOR.put(uuid(sender), n);
            msg(sender, "§aDuelmap §f" + n + " §aaangemaakt en geselecteerd in de editor.");
            return true;
        }
        if (sub.equals("setspawn")) {
            if (!admin || args.length < 2) {
                msg(sender, "§eGebruik in editor-modus: /duel setspawn <team1|team2>");
                return true;
            }
            String map = DUEL_EDITOR.get(uuid(sender));
            if (map == null) {
                msg(sender, "§cSelecteer eerst een map met /duel edit map <naam>.");
                return true;
            }
            DuelMapData d = DUEL_MAPS.get(map);
            String team = args[1].toLowerCase(Locale.ROOT).replace(" ", "");
            if (team.equals("team1") || team.equals("1")) {
                d.team1 = loc(sender);
                msg(sender, "§aSpawn van Team 1 opgeslagen voor §f" + map + "§a.");
            } else if (team.equals("team2") || team.equals("2")) {
                d.team2 = loc(sender);
                msg(sender, "§aSpawn van Team 2 opgeslagen voor §f" + map + "§a.");
            } else msg(sender, "§cGebruik team1 of team2.");
            return true;
        }
        if (sub.equals("create") && args.length >= 3 && args[1].equalsIgnoreCase("kit")) {
            if (!admin) {
                msg(sender, "§cGeen toestemming.");
                return true;
            }
            String k = args[2].toLowerCase(Locale.ROOT);
            msg(sender, "§bKit-editor §8• §f" + k);
            msg(
                    sender,
                    "§7Stel je inventaris, hotbar, armor en offhand in. Gebruik daarna §f/duel setkit " + k + "§7.");
            return true;
        }
        if (sub.equals("setkit")) {
            if (!admin || args.length < 2) {
                msg(sender, "§eGebruik: /duel setkit <naam>");
                return true;
            }
            String k = args[1].toLowerCase(Locale.ROOT);
            Object inv = invoke(sender, "getInventory");
            SavedInv si = new SavedInv(
                    cloneArray(invoke(inv, "getContents")),
                    cloneArray(invoke(inv, "getArmorContents")),
                    cloneItem(invoke(inv, "getItemInOffHand")));
            if (DUEL_KITS.containsKey(k)) {
                msg(sender, "§eKit §f" + k + " §ebestond al en is bijgewerkt met je huidige uitrusting.");
            } else msg(sender, "§aKit §f" + k + " §ais opgeslagen.");
            DUEL_KITS.put(k, si);
            return true;
        }
        if (sub.equals("allowkit")) {
            if (!admin || args.length < 2) {
                msg(sender, "§eGebruik in editor-modus: /duel allowkit <kit>");
                return true;
            }
            String map = DUEL_EDITOR.get(uuid(sender));
            if (map == null) {
                msg(sender, "§cSelecteer eerst een map.");
                return true;
            }
            String k = args[1].toLowerCase(Locale.ROOT);
            if (!DUEL_KITS.containsKey(k)) {
                msg(sender, "§cDie kit bestaat niet.");
                return true;
            }
            DUEL_MAPS.get(map).kits.add(k);
            msg(sender, "§aKit §f" + k + " §ais toegestaan op §f" + map + "§a.");
            return true;
        }
        if (sub.equals("settime")) {
            if (!admin || args.length < 3) {
                msg(sender, "§eGebruik in editor-modus: /duel settime <minuten-min> <minuten-max>");
                return true;
            }
            String map = DUEL_EDITOR.get(uuid(sender));
            if (map == null) {
                msg(sender, "§cSelecteer eerst een map.");
                return true;
            }
            try {
                int min = Integer.parseInt(args[1]), max = Integer.parseInt(args[2]);
                if (min < 1 || max < min || max > 60) throw new Exception();
                DuelMapData d = DUEL_MAPS.get(map);
                d.minTime = min;
                d.maxTime = max;
                msg(sender, "§aRondetijd ingesteld op §f" + min + "-" + max + " minuten§a.");
            } catch (Exception e) {
                msg(sender, "§cOngeldige tijd. Gebruik 1-60 minuten en zorg dat max >= min.");
            }
            return true;
        }
        if (sub.equals("info")) {
            String map = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : DUEL_EDITOR.get(uuid(sender));
            DuelMapData d = map == null ? null : DUEL_MAPS.get(map);
            if (d == null) {
                msg(sender, "§cMap niet gevonden.");
                return true;
            }
            msg(sender, "§b§lDUELMAP §f" + d.name);
            msg(
                    sender,
                    "§7Team 1: " + (d.team1 == null ? "§cNiet ingesteld" : "§aIngesteld") + " §8| §7Team 2: "
                            + (d.team2 == null ? "§cNiet ingesteld" : "§aIngesteld"));
            msg(sender, "§7Kits: §f" + d.kits + " §8| §7Tijd: §f" + d.minTime + "-" + d.maxTime + " min");
            return true;
        }
        msg(sender, "§eOnbekende dueloptie. Gebruik /duel voor het overzicht.");
        return true;
    }

    public static Object cloneItem(Object item) {
        try {
            return item == null ? null : invoke(item, "clone");
        } catch (Throwable t) {
            return item;
        }
    }

    public static boolean setDuel(Object sender, String[] args) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers.");
            return true;
        }
        if (args.length < 2) {
            msg(sender, "§eGebruik: /setduel <mace|sword|crystal> <hoek1|hoek2>");
            return true;
        }
        String map = args[0].toLowerCase(Locale.ROOT), c = args[1].toLowerCase(Locale.ROOT);
        if (!Set.of("mace", "sword", "crystal").contains(map)
                || !Set.of("hoek1", "hoek2").contains(c)) {
            msg(sender, "§cOngeldige map of hoek.");
            return true;
        }
        Loc[] a = DUELS.computeIfAbsent(map, k -> new Loc[3]);
        Loc l = loc(sender);
        if (c.equals("hoek1")) a[0] = l;
        else a[1] = l;
        msg(sender, "§aDuel " + map + " " + c + " opgeslagen.");
        if (a[0] != null && a[1] != null) msg(sender, "§7Arena klaar. §fRegeneration staat aan.");
        return true;
    }

    public static boolean duelMap(Object sender, String[] args) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers.");
            return true;
        }
        if (args.length < 1) {
            msg(sender, "§eGebruik: /duelmap <mace|sword|crystal>");
            return true;
        }
        String map = args[0].toLowerCase(Locale.ROOT);
        if (!Set.of("mace", "sword", "crystal").contains(map)) {
            msg(sender, "§cGebruik mace, sword of crystal.");
            return true;
        }
        DUEL_QUEUE.put(uuid(sender), map);
        msg(
                sender,
                "§bDuel map §f" + map + " §bgekozen. Gebruik /duelmap " + map
                        + " opnieuw om te teleporteren als de mapspawn is ingesteld.");
        return true;
    }

    public static boolean createSpawn(Object sender, String[] args) throws Throwable {
        if (!isPlayer(sender)) {
            msg(sender, "§cAlleen spelers.");
            return true;
        }
        if (!perm(sender, "onzesmp.admin")) {
            msg(sender, "§cGeen toestemming.");
            return true;
        }
        String theme = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "zomer";
        if (!Set.of("winter", "zomer", "herfst", "lente").contains(theme)) {
            msg(sender, "§eGebruik /createspawn winter|zomer|herfst|lente");
            return true;
        }
        Object center = invoke(sender, "getLocation");
        buildSpawn(center, theme);
        try {
            invoke(plugin, "saveConfig");
        } catch (Throwable ignored) {
        }
        msg(sender, "§aGrote " + theme + " spawn gebouwd! §7RTP • Shop • Orders • GemShop • AH + decoratie.");
        return true;
    }

    public static void buildSpawn(Object center, String theme) throws Throwable {
        Object world = invoke(center, "getWorld");
        int cx = ((Number) invoke(center, "getBlockX")).intValue(),
                cy = ((Number) invoke(center, "getBlockY")).intValue(),
                cz = ((Number) invoke(center, "getBlockZ")).intValue();
        String floor =
                switch (theme) {
                    case "winter" -> "SNOW_BLOCK";
                    case "herfst" -> "BROWN_TERRACOTTA";
                    case "lente" -> "MOSS_BLOCK";
                    default -> "GRASS_BLOCK";
                };
        String path =
                switch (theme) {
                    case "winter" -> "PACKED_ICE";
                    case "herfst" -> "COARSE_DIRT";
                    case "lente" -> "MOSS_BLOCK";
                    default -> "STONE_BRICKS";
                };
        for (int x = -30; x <= 30; x++)
            for (int z = -30; z <= 30; z++) {
                if (x * x + z * z <= 900) setBlock(world, cx + x, cy - 1, cz + z, floor);
                if ((Math.abs(x) <= 2 || Math.abs(z) <= 2) && x * x + z * z < 900)
                    setBlock(world, cx + x, cy, cz + z, path);
            }
        String[][] buildings = {
            {"RTP", "GRASS_BLOCK", "-24", "-14"},
            {"SHOP", "GOLD_BLOCK", "24", "-14"},
            {"ORDERS", "EMERALD_BLOCK", "-24", "14"},
            {"GEMSHOP", "DIAMOND_BLOCK", "0", "20"},
            {"AH", "GOLD_BLOCK", "24", "14"}
        };
        for (String[] b : buildings)
            building(world, cx + Integer.parseInt(b[2]), cy, cz + Integer.parseInt(b[3]), b[0], b[1]);
        for (int x = -8; x <= 8; x++)
            for (int z = -8; z <= 8; z++) {
                if (Math.abs(x) == 8 || Math.abs(z) == 8) continue;
                setBlock(world, cx + x, cy, cz + z, "SEA_LANTERN");
            }
        floatingText(center, "§6§lOnzeSMP §e§lSeizoen 1");
    }

    public static void building(Object w, int x, int y, int z, String name, String block) throws Throwable {
        for (int dx = -5; dx <= 5; dx++)
            for (int dz = -4; dz <= 4; dz++) {
                setBlock(w, x + dx, y, z + dz, block);
                for (int yy = 1; yy <= 4; yy++) {
                    if (Math.abs(dx) == 5 || Math.abs(dz) == 4) setBlock(w, x + dx, y + yy, z + dz, block);
                    else setBlock(w, x + dx, y + yy, z + dz, "AIR");
                }
            }
        setBlock(w, x, y + 1, z - 4, "AIR");
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -2; dz <= 2; dz++)
                if (Math.abs(dx) == 3 || Math.abs(dz) == 2) setBlock(w, x + dx, y + 5, z + dz, block);
    }

    public static void setBlock(Object w, int x, int y, int z, String mat) throws Throwable {
        Object b = invoke(w, "getBlockAt", x, y, z);
        invoke(b, "setType", material(mat));
    }

    public static Object material(String n) throws Throwable {
        return Enum.valueOf((Class) Class.forName("org.bukkit.Material"), n);
    }

    public static Object makeItem(Object mat, int amount, String name) throws Throwable {
        Object item = Class.forName("org.bukkit.inventory.ItemStack")
                .getConstructor(Class.forName("org.bukkit.Material"), int.class)
                .newInstance(mat, amount);
        Object meta = invoke(item, "getItemMeta");
        if (meta != null) {
            invoke(meta, "setDisplayName", name);
            invoke(item, "setItemMeta", meta);
        }
        return item;
    }

    public static void floatingText(Object loc, String text) throws Throwable {
        try {
            Object world = invoke(loc, "getWorld");
            Object ent = invoke(
                    world,
                    "spawnEntity",
                    loc,
                    Enum.valueOf((Class) Class.forName("org.bukkit.entity.EntityType"), "ARMOR_STAND"));
            invoke(ent, "setCustomName", text);
            invoke(ent, "setCustomNameVisible", true);
            invoke(ent, "setInvisible", true);
            invoke(ent, "setGravity", false);
            invoke(ent, "setInvulnerable", true);
        } catch (Throwable ignored) {
        }
    }

    public static int maxClaims(Object player) {
        try {
            if (Boolean.TRUE.equals(invoke(player, "hasPermission", "onzesmp.claim.unlimited"))
                    || Boolean.TRUE.equals(invoke(player, "hasPermission", "onzesmp.admin"))) return 1000000;
            try {
                Object lp = invokeStatic(Class.forName("net.luckperms.api.LuckPermsProvider"), "get");
                Object um = invoke(lp, "getUserManager");
                Object user = invoke(um, "getUser", invoke(player, "getUniqueId"));
                if (user != null) {
                    String g = String.valueOf(invoke(user, "getPrimaryGroup")).toLowerCase(Locale.ROOT);
                    Map<String, Integer> m = Map.of(
                            "goat", 50, "legend", 30, "hero", 20, "vip+", 15, "vipplus", 15, "vip", 10, "gold", 7,
                            "taksi", 4, "default", 1);
                    if (m.containsKey(g)) return m.get(g);
                }
            } catch (Throwable ignored) {
            }
            String[] ranks = {"goat", "legend", "hero", "vip+", "vipplus", "vip", "gold", "taksi", "default"};
            int[] caps = {50, 30, 20, 15, 15, 10, 7, 4, 1};
            for (int i = 0; i < ranks.length; i++) {
                if (Boolean.TRUE.equals(invoke(player, "hasPermission", "onzesmp.rank." + ranks[i]))) return caps[i];
            }
            // LuckPerms rank prefixes often expose these permission nodes in this plugin.
            String[] direct = {"goat", "legend", "hero", "vip+", "vipplus", "vip", "gold", "taksi"};
            int[] vals = {50, 30, 20, 15, 15, 10, 7, 4};
            for (int i = 0; i < direct.length; i++)
                if (Boolean.TRUE.equals(invoke(player, "hasPermission", "onzesmp.claims." + direct[i]))) return vals[i];
        } catch (Throwable ignored) {
        }
        return 1;
    }

    public static boolean perm(Object sender, String p) {
        try {
            return Boolean.TRUE.equals(invoke(sender, "hasPermission", p));
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean isPlayer(Object x) {
        try {
            return Class.forName("org.bukkit.entity.Player").isInstance(x);
        } catch (Throwable e) {
            return false;
        }
    }

    public static UUID uuid(Object p) throws Throwable {
        return (UUID) invoke(p, "getUniqueId");
    }

    public static String name(Object p) throws Throwable {
        return String.valueOf(invoke(p, "getName"));
    }

    public static void msg(Object p, String s) {
        try {
            invoke(p, "sendMessage", s);
        } catch (Throwable ignored) {
        }
    }

    public static void broadcast(String s) {
        try {
            invokeStatic(Class.forName("org.bukkit.Bukkit"), "broadcastMessage", s);
        } catch (Throwable ignored) {
        }
    }

    public static void log(String s) {
        try {
            Object l = invoke(plugin, "getLogger");
            invoke(l, "info", s);
        } catch (Throwable ignored) {
        }
    }

    public static Object field(Object o, String n) throws Throwable {
        Class<?> c = o.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(n);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException x) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    public static Object invoke(Object o, String name, Object... args) throws Throwable {
        if (o == null) throw new NullPointerException(name);
        for (Method m : all(o.getClass()))
            if (m.getName().equals(name) && compatible(m.getParameterTypes(), args)) {
                m.setAccessible(true);
                return m.invoke(o, args);
            }
        throw new NoSuchMethodException(o.getClass() + "." + name + Arrays.toString(args));
    }

    public static Object invokeStatic(Class<?> c, String name, Object... args) throws Throwable {
        for (Method m : all(c))
            if (Modifier.isStatic(m.getModifiers())
                    && m.getName().equals(name)
                    && compatible(m.getParameterTypes(), args)) {
                m.setAccessible(true);
                return m.invoke(null, args);
            }
        throw new NoSuchMethodException(c + "." + name);
    }

    public static boolean invokeBoolean(Object o, String n, Object... args) throws Throwable {
        return Boolean.TRUE.equals(invoke(o, n, args));
    }

    public static List<Method> all(Class<?> c) {
        return Arrays.asList(c.getMethods());
    }

    public static boolean compatible(Class<?>[] p, Object[] a) {
        if (p.length != a.length) return false;
        for (int i = 0; i < p.length; i++) {
            if (a[i] == null) {
                if (p[i].isPrimitive()) return false;
                continue;
            }
            if (p[i].isPrimitive()) {
                Class<?> b = box(p[i]);
                if (!b.isInstance(a[i])) return false;
            } else if (!p[i].isInstance(a[i])) return false;
        }
        return true;
    }

    public static Class<?> box(Class<?> c) {
        if (c == int.class) return Integer.class;
        if (c == long.class) return Long.class;
        if (c == boolean.class) return Boolean.class;
        if (c == double.class) return Double.class;
        if (c == float.class) return Float.class;
        if (c == short.class) return Short.class;
        if (c == byte.class) return Byte.class;
        if (c == char.class) return Character.class;
        return c;
    }

    public static void schedule(long delay, Runnable r) {
        try {
            Object sch = invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler");
            invoke(sch, "runTaskLater", plugin, r, delay);
        } catch (Throwable ignored) {
        }
    }

    public static Loc loc(Object p) throws Throwable {
        Object l = invoke(p, "getLocation");
        return new Loc(
                String.valueOf(invoke(invoke(l, "getWorld"), "getName")),
                ((Number) invoke(l, "getX")).doubleValue(),
                ((Number) invoke(l, "getY")).doubleValue(),
                ((Number) invoke(l, "getZ")).doubleValue());
    }

    public static final class Loc {
        final String w;
        final double x, y, z;

        Loc(String w, double x, double y, double z) {
            this.w = w;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public static final class DuelMapData {
        final String name;
        volatile Loc team1, team2;
        volatile int minTime = 1, maxTime = 10;
        final Set<String> kits = ConcurrentHashMap.newKeySet();

        DuelMapData(String n) {
            name = n;
        }
    }

    public static final class SavedInv {
        final Object contents, armor, off;

        SavedInv(Object c, Object a, Object o) {
            contents = c;
            armor = a;
            off = o;
        }
    }
}
