package onzesmp.feature.settings;

import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.*;
import java.util.logging.*;
import onzesmp.plugin.update.SafeTools195;
import onzesmp.util.Reflect;

public final class Community196 {
    static final String RELEASE = "onzesmp.plugin.extra.ReleaseSystems160";
    static Community196 active;
    Object plugin, players, claims, social;
    Logger log;
    Path file;
    final Properties prefs = new Properties();
    final Map<UUID, Object> menus = new HashMap<>();
    final Map<UUID, Long> itemTimes = new HashMap<>();
    final Set<UUID> nightOwned = new HashSet<>();

    public static void install(Object p) {
        if (active != null) return;
        Community196 s = new Community196();
        s.plugin = p;
        s.log = (Logger) Reflect.call(p, "getLogger");
        try {
            s.start();
            active = s;
        } catch (Exception e) {
            s.log.log(Level.SEVERE, "Community update 196 kon niet starten", e);
        }
    }

    void start() throws Exception {
        players = Reflect.field(plugin, "playerDataManager");
        claims = Reflect.field(plugin, "claimManager");
        social = Reflect.call(Reflect.call(plugin, "getCommand", "msgtoggle"), "getExecutor");
        file = ((File) Reflect.call(plugin, "getDataFolder")).toPath().resolve("community196.properties");
        if (Files.exists(file))
            try (var in = Files.newInputStream(file)) {
                prefs.load(in);
            }
        command("settings", p -> open(p));
        command("item", p -> share(p));
        listen("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", this::click);
        listen("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", this::dragSell);
        listen(
                "org.bukkit.event.inventory.InventoryCloseEvent",
                "MONITOR",
                e -> menus.remove(
                        id(Reflect.call(e, "getPlayer")), Reflect.call(Reflect.call(e, "getView"), "getTopInventory")));
        listen("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", e -> {
            Object p = Reflect.call(e, "getPlayer");
            removeNight(p);
            menus.remove(id(p));
            itemTimes.remove(id(p));
        });
        listen("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", e -> {
            Object p = Reflect.call(e, "getPlayer");
            if (!preference(p, "scoreboard", true))
                Reflect.call(
                        Reflect.bukkit("getScheduler"),
                        "runTaskLater",
                        plugin,
                        (Runnable) () -> {
                            if ((Boolean) Reflect.call(p, "isOnline")) scoreboard(p, false);
                        },
                        40L);
        });
        listen("org.bukkit.event.server.PluginDisableEvent", "MONITOR", e -> {
            if (Reflect.call(e, "getPlugin") == plugin) {
                for (Object p : (Collection<?>) Reflect.bukkit("getOnlinePlayers")) removeNight(p);
                active = null;
            }
        });
        Reflect.call(
                Reflect.bukkit("getScheduler"),
                "runTaskTimer",
                plugin,
                (Runnable) () -> {
                    for (Object p : (Collection<?>) Reflect.bukkit("getOnlinePlayers"))
                        try {
                            night(p);
                        } catch (RuntimeException e) {
                            log.log(Level.WARNING, "Night vision", e);
                        }
                },
                20L,
                200L);
        initPrices();
        log.info("Community196: item, settings, shift-sell en rustige W-events geladen.");
    }

    void command(String name, Consumer<Object> fn) {
        Object c = Reflect.call(plugin, "getCommand", name);
        Reflect.call(c, "setExecutor", Reflect.proxy("org.bukkit.command.CommandExecutor", (p, m, a) -> {
            Object sender = a[0];
            if (!Reflect.type("org.bukkit.entity.Player").isInstance(sender)) return true;
            if (!(Boolean) Reflect.call(sender, "hasPermission", "onzesmp.player")) {
                say(sender, "§cGeen toegang.");
                return true;
            }
            try {
                fn.accept(sender);
            } catch (RuntimeException e) {
                log.log(Level.WARNING, name, e);
                say(sender, "§cDeze actie kon niet worden afgerond. Meld dit bij staff.");
            }
            return true;
        }));
        Reflect.call(c, "setTabCompleter", Reflect.proxy("org.bukkit.command.TabCompleter", (p, m, a) -> List.of()));
    }

    static UUID id(Object p) {
        return (UUID) Reflect.call(p, "getUniqueId");
    }

    static void say(Object p, String s) {
        Reflect.call(p, "sendMessage", "§b§lOnzeSMP §8» §a" + s);
    }

    boolean preference(Object p, String key, boolean def) {
        return Boolean.parseBoolean(prefs.getProperty(id(p) + "." + key, String.valueOf(def)));
    }

    void set(Object p, String key, boolean value) {
        String k = id(p) + "." + key;
        Object old = prefs.setProperty(k, String.valueOf(value));
        try {
            save();
        } catch (RuntimeException e) {
            if (old == null) prefs.remove(k);
            else prefs.put(k, old);
            throw e;
        }
    }

    void save() {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            prefs.store(out, "OnzeSMP personal settings");
            Path tmp = Files.createTempFile(file.getParent(), "settings-", ".tmp");
            try {
                Files.write(tmp, out.toByteArray());
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static boolean hereEnabled(Object p) {
        return active == null || active.preference(p, "tpahere", true);
    }

    public static boolean autoSellNotify(Object p) {
        return active == null || active.preference(p, "autosellnotify", true);
    }

    static Object privateInvoke(Object obj, String method, Object... args) {
        Class<?> c = obj instanceof Class<?> cls ? cls : obj.getClass();
        for (Method m : c.getDeclaredMethods())
            if (m.getName().equals(method) && m.getParameterCount() == args.length)
                try {
                    m.setAccessible(true);
                    return m.invoke(obj instanceof Class<?> ? null : obj, args);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(method, e);
                }
        throw new IllegalStateException(method);
    }

    void open(Object p) {
        Object inv = Reflect.bukkit("createInventory", null, 27, "§b§lOnzeSMP §8• §aInstellingen");
        for (int i = 0; i < 27; i++) Reflect.call(inv, "setItem", i, icon("LIGHT_BLUE_STAINED_GLASS_PANE", " ", ""));
        boolean tpa = (Boolean) Reflect.call(players, "isTpaEnabled", id(p));
        boolean msg = !((Set<?>) Reflect.field(social, "pmOff")).contains(id(p));
        Object loc = Reflect.call(p, "getLocation");
        boolean own = (Boolean) Reflect.call(claims, "isOwner", p, loc),
                mobs = own && !(Boolean) Reflect.call(claims, "mobsProtected", loc);
        put(inv, 10, "ENDER_PEARL", "TPA ontvangen", tpa, "Anderen vragen om naar jou te komen.");
        put(
                inv,
                11,
                "ENDER_EYE",
                "TPAHere ontvangen",
                preference(p, "tpahere", true),
                "Anderen vragen jou naar hen te komen.");
        put(inv, 12, "WRITABLE_BOOK", "Privéberichten", msg, "Gelijk aan je /msgtoggle-instelling.");
        put(
                inv,
                14,
                "ZOMBIE_HEAD",
                "Mobs in jouw claim",
                mobs,
                own ? "Wijzigt de claim waar je nu staat." : "Ga in je eigen claim staan om dit te wijzigen.");
        put(
                inv,
                15,
                "GOLDEN_CARROT",
                "Night vision",
                preference(p, "nightvision", false),
                "Persoonlijk nachtzicht aan of uit.");
        put(inv, 13, "PAINTING", "Scoreboard", preference(p, "scoreboard", true), "Persoonlijk scoreboard aan of uit.");
        put(
                inv,
                16,
                "BELL",
                "Auto Sell meldingen",
                preference(p, "autosellnotify", true),
                "Meldingen tonen als je Auto Sell Chest iets verkoopt.");
        Reflect.call(inv, "setItem", 22, icon("BARRIER", "§bSluiten", "§aKlik om terug te gaan."));
        Reflect.call(p, "openInventory", inv);
        menus.put(id(p), inv);
    }

    static Object icon(String material, String title, String lore) {
        Object i = SafeTools195.stack(material, 1), m = Reflect.call(i, "getItemMeta");
        Reflect.call(m, "setDisplayName", title);
        Reflect.call(m, "setLore", List.of(lore));
        Reflect.call(i, "setItemMeta", m);
        return i;
    }

    void put(Object inv, int slot, String material, String name, boolean enabled, String hint) {
        Object i = icon(material, "§b" + name + " §8• " + (enabled ? "§aAAN" : "§7UIT"), "§a" + hint);
        Reflect.call(inv, "setItem", slot, i);
    }

    boolean isMenu(Object p, Object view) {
        return Reflect.call(view, "getTopInventory") == menus.get(id(p));
    }

    void click(Object e) {
        Object p = Reflect.call(e, "getWhoClicked");
        if (!isMenu(p, Reflect.call(e, "getView"))) return;
        Reflect.call(e, "setCancelled", true);
        if (!Reflect.call(e, "getClick").toString().equals("LEFT")) return;
        int slot = ((Number) Reflect.call(e, "getRawSlot")).intValue();
        Object loc = Reflect.call(p, "getLocation");
        if (slot == 10)
            Reflect.call(players, "setTpaEnabled", id(p), !(Boolean) Reflect.call(players, "isTpaEnabled", id(p)));
        else if (slot == 11) set(p, "tpahere", !preference(p, "tpahere", true));
        else if (slot == 12) privateInvoke(social, "msgToggle", p);
        else if (slot == 14) {
            if (!(Boolean) Reflect.call(claims, "isOwner", p, loc)) {
                say(p, "§cGa eerst in je eigen claim staan.");
                return;
            }
            boolean protectedNow = (Boolean) Reflect.call(claims, "mobsProtected", loc);
            if (!(Boolean) Reflect.call(claims, "setOption", p, "mobs", !protectedNow))
                say(p, "§cClaiminstelling kon niet worden gewijzigd.");
        } else if (slot == 13) {
            boolean on = !preference(p, "scoreboard", true);
            set(p, "scoreboard", on);
            scoreboard(p, on);
        } else if (slot == 16) {
            set(p, "autosellnotify", !preference(p, "autosellnotify", true));
        } else if (slot == 15) {
            boolean on = !preference(p, "nightvision", false);
            set(p, "nightvision", on);
            if (on) night(p);
            else removeNight(p);
        } else if (slot == 22) {
            later(() -> Reflect.call(p, "closeInventory"));
            return;
        } else return;
        later(() -> {
            if ((Boolean) Reflect.call(p, "isOnline") && isMenu(p, Reflect.call(p, "getOpenInventory"))) open(p);
        });
    }

    void later(Runnable r) {
        Reflect.call(Reflect.bukkit("getScheduler"), "runTask", plugin, r);
    }

    Object nightType() {
        return Reflect.field(Reflect.type("org.bukkit.potion.PotionEffectType"), "NIGHT_VISION");
    }

    boolean ours(Object effect) {
        return effect != null
                && ((Number) Reflect.call(effect, "getAmplifier")).intValue() == 0
                && ((Number) Reflect.call(effect, "getDuration")).intValue() <= 1200
                && (Boolean) Reflect.call(effect, "isAmbient")
                && !(Boolean) Reflect.call(effect, "hasParticles")
                && !(Boolean) Reflect.call(effect, "hasIcon");
    }

    void night(Object p) {
        if (!preference(p, "nightvision", false) || !(Boolean) Reflect.call(p, "hasPermission", "onzesmp.player")) {
            removeNight(p);
            return;
        }
        Object type = nightType(), current = Reflect.call(p, "getPotionEffect", type);
        if (current != null && !(nightOwned.contains(id(p)) && ours(current))) return;
        Object effect = SafeTools195.construct("org.bukkit.potion.PotionEffect", type, 1200, 0, true, false, false);
        if ((Boolean) Reflect.call(p, "addPotionEffect", effect)) nightOwned.add(id(p));
    }

    void removeNight(Object p) {
        if (nightOwned.remove(id(p)) && ours(Reflect.call(p, "getPotionEffect", nightType())))
            Reflect.call(p, "removePotionEffect", nightType());
    }

    void scoreboard(Object p, boolean show) {
        try {
            Reflect.bukkit(
                    "dispatchCommand",
                    Reflect.bukkit("getConsoleSender"),
                    "simplescore toggle " + Reflect.call(p, "getName") + (show ? " on" : " off"));
        } catch (Throwable t) {
            log.log(Level.WARNING, "Scoreboard toggle", t);
        }
    }

    void share(Object p) {
        Object item = Reflect.call(Reflect.call(p, "getInventory"), "getItemInMainHand");
        if (SafeTools195.empty(item)) {
            say(p, "§cHoud eerst een item vast.");
            return;
        }
        long now = System.currentTimeMillis();
        if (now - itemTimes.getOrDefault(id(p), 0L) < 30000) {
            say(p, "Wacht 30 seconden tussen /item-berichten.");
            return;
        }
        Object serializer = Reflect.call(
                Reflect.type("net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer"), "legacySection");
        Object text = Reflect.call(
                serializer,
                "deserialize",
                "§b§lOnzeSMP §8» §a" + Reflect.call(p, "getName") + " §atoont §b" + Reflect.call(item, "getAmount")
                        + "x ");
        Object label = Reflect.call(item, "displayName");
        Object hover = Reflect.call(item, "asHoverEvent", UnaryOperator.identity());
        label = Reflect.call(label, "hoverEvent", hover);
        text = Reflect.call(text, "append", label);
        for (Object receiver : (Collection<?>) Reflect.bukkit("getOnlinePlayers"))
            if ((Boolean) Reflect.call(receiver, "canSee", p)) Reflect.call(receiver, "sendMessage", text);
        itemTimes.put(id(p), now);
    }

    void initPrices() {
        Properties prices = (Properties) Reflect.field(Reflect.type(RELEASE), "sellCfg");
        Object vals = Reflect.call(Reflect.type("org.bukkit.Material"), "values");
        for (int i = 0; i < Array.getLength(vals); i++) {
            Object mat = Array.get(vals, i);
            if (mat.toString().startsWith("LEGACY_")) continue;
            if ((Boolean) Reflect.call(mat, "isItem") && !(Boolean) Reflect.call(mat, "isAir")) {
                String k = mat.toString();
                double n;
                try {
                    n = Double.parseDouble(prices.getProperty(k, "0"));
                } catch (NumberFormatException e) {
                    n = 0;
                }
                if (!Double.isFinite(n) || n <= 0) prices.setProperty(k, "0.01");
            }
        }
        File target = (File) Reflect.field(Reflect.type(RELEASE), "sellCfgFile");
        try (var out = new FileOutputStream(target)) {
            prices.store(out, "All item materials; new/default prices 0.01; existing positive prices retained");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static boolean saleable(Object item) {
        if (SafeTools195.empty(item)) return false;
        Object meta = Reflect.call(item, "getItemMeta");
        if (meta == null) return true;
        if (Reflect.type("org.bukkit.inventory.meta.BlockStateMeta").isInstance(meta)) {
            Object state = Reflect.call(meta, "getBlockState");
            if (Reflect.type("org.bukkit.inventory.InventoryHolder").isInstance(state)) {
                Object contents = Reflect.call(Reflect.call(state, "getInventory"), "getContents");
                for (int i = 0; i < Array.getLength(contents); i++)
                    if (!SafeTools195.empty(Array.get(contents, i))) return false;
            }
        }
        if (Reflect.type("org.bukkit.inventory.meta.BundleMeta").isInstance(meta)
                && (Boolean) Reflect.call(meta, "hasItems")) return false;
        return true;
    }

    public static void sellClick(Object e) {
        Object p = Reflect.call(e, "getWhoClicked"),
                view = Reflect.call(e, "getView"),
                top = Reflect.call(view, "getTopInventory");
        Map<?, ?> sessions = (Map<?, ?>) Reflect.field(Reflect.type(RELEASE), "SELL_SESSIONS");
        Object session = sessions.get(id(p).toString());
        if (session == null || Reflect.field(session, "inv") != top) {
            SafeTools195.privateCall(RELEASE, "onClickOriginal196", e);
            return;
        }
        String click = String.valueOf(Reflect.call(e, "getClick"));
        int raw = ((Number) Reflect.call(e, "getRawSlot")).intValue();
        int topSize = ((Number) Reflect.call(top, "getSize")).intValue();
        if (!click.equals("SHIFT_RIGHT") && !click.equals("RIGHT")) {
            SafeTools195.privateCall(RELEASE, "onClickOriginal196", e);
            return;
        }
        if (raw < topSize) {
            SafeTools195.privateCall(RELEASE, "onClickOriginal196", e);
            return;
        }
        if (Boolean.TRUE.equals(Reflect.field(session, "processing"))) return;
        Object bottom = Reflect.call(view, "getBottomInventory");
        Object clicked = Reflect.call(e, "getClickedInventory");
        if (clicked != bottom) return;
        Object stack = Reflect.call(bottom, "getItem", raw - topSize);
        if (SafeTools195.empty(stack) || !saleable(stack)) return;
        int empty = -1;
        for (int slot = 0; slot < Math.min(45, topSize); slot++)
            if (SafeTools195.empty(Reflect.call(top, "getItem", slot))) {
                empty = slot;
                break;
            }
        if (empty < 0) {
            say(p, "§cDe verkoopvakken zijn vol.");
            return;
        }
        Reflect.call(e, "setCancelled", true);
        Object copy = Reflect.call(stack, "clone");
        Reflect.call(bottom, "setItem", raw - topSize, (Object) null);
        Reflect.call(top, "setItem", empty, copy);
        SafeTools195.privateCall(RELEASE, "refreshSell", p);
    }

    void dragSell(Object e) {
        Object p = Reflect.call(e, "getWhoClicked");
        if (!Reflect.type("org.bukkit.entity.Player").isInstance(p)) return;
        Object view = Reflect.call(e, "getView"), top = Reflect.call(view, "getTopInventory");
        Map<?, ?> sessions = (Map<?, ?>) Reflect.field(Reflect.type(RELEASE), "SELL_SESSIONS");
        Object session = sessions.get(id(p).toString());
        if (session == null || Reflect.field(session, "inv") != top) return;
        String drag = String.valueOf(Reflect.call(e, "getType"));
        if (!drag.equals("SINGLE")) return;
        int topSize = ((Number) Reflect.call(top, "getSize")).intValue();
        Object bottom = Reflect.call(view, "getBottomInventory");
        Iterable<?> raws = (Iterable<?>) Reflect.call(e, "getRawSlots");
        List<Integer> sourceSlots = new ArrayList<>();
        for (Object rawObj : raws) {
            int raw = ((Number) rawObj).intValue();
            if (raw >= topSize && raw < topSize + 36) {
                Object stack = Reflect.call(bottom, "getItem", raw - topSize);
                if (!SafeTools195.empty(stack) && saleable(stack)) sourceSlots.add(raw - topSize);
            }
        }
        if (sourceSlots.isEmpty()) return;
        Reflect.call(e, "setCancelled", true);
        for (int source : sourceSlots) {
            Object stack = Reflect.call(bottom, "getItem", source);
            if (SafeTools195.empty(stack) || !saleable(stack)) continue;
            int empty = -1;
            for (int slot = 0; slot < Math.min(45, topSize); slot++)
                if (SafeTools195.empty(Reflect.call(top, "getItem", slot))) {
                    empty = slot;
                    break;
                }
            if (empty < 0) {
                say(p, "§cDe verkoopvakken zijn vol.");
                break;
            }
            Object copy = Reflect.call(stack, "clone");
            Reflect.call(bottom, "setItem", source, (Object) null);
            Reflect.call(top, "setItem", empty, copy);
        }
        SafeTools195.privateCall(RELEASE, "refreshSell", p);
    }

    public static void wStart(Object p, String a, String b) {
        long last = ((Number) Reflect.field(Reflect.type(RELEASE), "lastWStarted")).longValue();
        if (System.currentTimeMillis() - last < 900000) return;
        SafeTools195.privateCall(RELEASE, "startWEventOriginal196", p, a, b);
    }

    void listen(String name, String priority, Consumer<Object> fn) {
        Class<?> type = Reflect.type(name);
        Object listener = Reflect.proxy("org.bukkit.event.Listener", (p, m, a) -> null),
                executor =
                        Reflect.proxy("org.bukkit.plugin.EventExecutor", (p, m, a) -> {
                            if (type.isInstance(a[1]))
                                try {
                                    fn.accept(a[1]);
                                } catch (RuntimeException e) {
                                    log.log(Level.WARNING, name, e);
                                }
                            return null;
                        });
        Reflect.call(
                Reflect.bukkit("getPluginManager"),
                "registerEvent",
                type,
                listener,
                Reflect.call(Reflect.type("org.bukkit.event.EventPriority"), "valueOf", priority),
                executor,
                plugin,
                false);
    }
}
