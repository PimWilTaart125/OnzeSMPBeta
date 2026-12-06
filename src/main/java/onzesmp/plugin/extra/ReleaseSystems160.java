/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.invoke.CallSite;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import onzesmp.plugin.extra.ReleaseExpansion163;
import onzesmp.plugin.extra.ReleaseFix162;
import onzesmp.plugin.extra.SafeInvoke162;
import onzesmp.feature.settings.Community196;
import onzesmp.feature.gemshop.PlaceableGemSpawnerSystem;
import onzesmp.feature.sellconfirm.SellGuard230;
import onzesmp.plugin.update.Theme196;

public final class ReleaseSystems160 {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77";
    private static final String GEM_TITLE = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fGems Shop";
    private static final String SPAWNER_TITLE = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fVirtual Spawners";
    private static final String SPAWNER_DETAIL = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fSpawner: ";
    private static final String SPAWNER_SELL = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fSpawner Sell: ";
    private static final String SELL_TITLE = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fSell";
    private static final DecimalFormat MONEY = new DecimalFormat("#,##0.##");
    private static final List<Object> KEEP = new CopyOnWriteArrayList<Object>();
    private static final Map<String, GemSession> GEM_SESSIONS = new ConcurrentHashMap<String, GemSession>();
    private static final Map<String, SellSession> SELL_SESSIONS = new ConcurrentHashMap<String, SellSession>();
    private static final Map<String, Object> LAST_CRATE_LOC = new ConcurrentHashMap<String, Object>();
    private static final Set<String> TX_LOCK = ConcurrentHashMap.newKeySet();
    private static final Object DATA_LOCK = new Object();
    private static final Random RNG = new Random();
    private static Object plugin;
    private static Object economy;
    private static File spawnerDataFile;
    private static File spawnerCfgFile;
    private static File sellCfgFile;
    private static File wCfgFile;
    private static Properties spawnerData;
    private static Properties spawnerCfg;
    private static Properties sellCfg;
    private static Properties wCfg;
    private static volatile WEvent activeW;
    private static volatile long lastWStarted;
    private static volatile boolean initialized;

    private ReleaseSystems160() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            economy = ReleaseSystems160.findFieldValue(plugin, "economyManager");
            ReleaseSystems160.loadFiles();
            ReleaseSystems160.hookCommand("gemsshop", ReleaseSystems160::cmdGemsShop);
            ReleaseSystems160.hookCommand("spawners", ReleaseSystems160::cmdSpawners);
            ReleaseSystems160.hookCommand("sell", ReleaseSystems160::cmdSell);
            ReleaseSystems160.registerEvent("org.bukkit.event.inventory.InventoryClickEvent", ReleaseSystems160::onClick);
            ReleaseSystems160.registerEvent("org.bukkit.event.inventory.InventoryDragEvent", ReleaseSystems160::onDrag);
            ReleaseSystems160.registerEvent("org.bukkit.event.inventory.InventoryCloseEvent", ReleaseSystems160::onClose);
            ReleaseSystems160.registerEvent("org.bukkit.event.player.PlayerQuitEvent", ReleaseSystems160::onQuit);
            ReleaseSystems160.registerEvent("org.bukkit.event.player.AsyncPlayerChatEvent", ReleaseSystems160::onChat);
            ReleaseSystems160.log("Release systems geladen: Gems Shop, Virtual Spawners, Sell en W Events.", false);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Release systems konden niet volledig laden: " + ReleaseSystems160.root(throwable), true);
        }
    }

    public static void captureCrateInteraction(Object object) {
        try {
            Object object2 = ReleaseSystems160.call0(object, "getPlayer");
            Object object3 = ReleaseSystems160.call0(object, "getClickedBlock");
            if (object2 == null || object3 == null) {
                return;
            }
            LAST_CRATE_LOC.put(ReleaseSystems160.uuid(object2), ReleaseSystems160.call0(object3, "getLocation"));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void cratePulse(Object object, String string, int n) {
        ReleaseFix162.beamPulse(object, string, n);
        if (object == null) {
            return;
        }
        try {
            Object object2 = LAST_CRATE_LOC.get(ReleaseSystems160.uuid(object));
            if (object2 == null) {
                object2 = ReleaseSystems160.call0(object, "getLocation");
            }
            int n2 = ReleaseSystems160.tier(string);
            int n3 = Math.min(3 + n2 * 2 + Math.max(0, n - 18), 26);
            String[] stringArray = new String[]{"END_ROD", "ELECTRIC_SPARK", "WITCH", "SOUL_FIRE_FLAME", "HAPPY_VILLAGER", "PORTAL"};
            String string2 = stringArray[Math.floorMod(n + n2, stringArray.length)];
            int n4 = Math.min(4 + n2, 8);
            for (int i = 1; i <= n4; ++i) {
                Object object3 = ReleaseSystems160.cloneLocation(object2);
                ReleaseSystems160.addLocation(object3, 0.5, 0.25 + (double)i * 0.45, 0.5);
                ReleaseSystems160.spawnParticle(object3, string2, Math.max(1, n3 / n4));
            }
            if (n >= 24) {
                ReleaseSystems160.spawnParticle(object2, "FIREWORK", 2 + n2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public static void onCrateWin(Object object, String string, String string2) {
        ReleaseFix162.beamFinal(object, string);
        if (object == null) {
            return;
        }
        try {
            String string3 = ReleaseSystems160.norm(string);
            String string4 = ReleaseSystems160.strip(string2 == null ? "Reward" : string2);
            Object object2 = LAST_CRATE_LOC.get(ReleaseSystems160.uuid(object));
            int n = ReleaseSystems160.tier(string3);
            if (object2 != null) {
                for (String string5 : new String[]{"END_ROD", "ELECTRIC_SPARK", "FIREWORK", "TOTEM_OF_UNDYING"}) {
                    ReleaseSystems160.spawnParticle(object2, string5, 5 + n * 3);
                }
            }
            ReleaseSystems160.play(object, "ui.toast.challenge_complete", 1.0f, 1.15f + (float)n * 0.04f);
            if (ReleaseSystems160.isGoodReward(string3, string4)) {
                ReleaseSystems160.startWEvent(object, string3, string4);
            }
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Crate finale/W Event fout: " + ReleaseSystems160.root(throwable), true);
        }
    }

    private static boolean isGoodReward(String string, String string2) {
        String string3 = string2.toLowerCase(Locale.ROOT);
        if (string.equals("epic") || string.equals("end") || string.equals("weekly")) {
            return true;
        }
        return string3.contains("netherite") || string3.contains("totem") || string3.contains("end ") || string3.contains("enchanted golden") || string3.contains("diamond chest") || string3.contains("diamond sword");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void startWEventOriginal196(Object object, String string, String string2) {
        Object object2 = DATA_LOCK;
        synchronized (object2) {
            long l = System.currentTimeMillis();
            int n = ReleaseSystems160.intProp(wCfg, "event.cooldown-seconds", 90);
            if (activeW != null && l < ReleaseSystems160.activeW.endsAt) {
                return;
            }
            if (l - lastWStarted < (long)n * 1000L) {
                return;
            }
            int n2 = ReleaseSystems160.intProp(wCfg, "event.duration-seconds", 25);
            activeW = new WEvent(l + (long)n2 * 1000L, ReleaseSystems160.uuid(object), ReleaseSystems160.name(object), new ConcurrentHashMap<String, Integer>());
            lastWStarted = l;
        }
        object2 = ReleaseSystems160.name(object);
        ReleaseSystems160.broadcast("\u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        ReleaseSystems160.broadcast("\u00a76\u00a7l\u263b \u00a7f" + (String)object2 + " \u00a76\u00a7l\u263b");
        ReleaseSystems160.broadcast("\u00a7e" + (String)object2 + " \u00a77heeft \u00a7f" + string2 + " \u00a77gewonnen uit de \u00a7f" + ReleaseSystems160.pretty(string) + " Crate\u00a77!");
        ReleaseSystems160.broadcast("\u00a76\u00a7lW EVENT GESTART");
        ReleaseSystems160.broadcast(ReleaseSystems160.rainbow("IEDEREEN ZEG W"));
        ReleaseSystems160.broadcast("\u00a77Je mag maximaal \u00a7f" + ReleaseSystems160.intProp(wCfg, "event.max-w-per-player", 3) + "x W \u00a77zeggen. Elke W = \u00a7a\u20ac" + MONEY.format(ReleaseSystems160.doubleProp(wCfg, "event.money-per-w", 100.0)) + " \u00a77+ \u00a7d" + ReleaseSystems160.longProp(wCfg, "event.gems-per-w", 1L) + " Gem\u00a77.");
        ReleaseSystems160.broadcast("\u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        for (Object obj : ReleaseSystems160.onlinePlayers()) {
            ReleaseSystems160.sendTitle(obj, "\u00a76\u00a7lW EVENT GESTART", ReleaseSystems160.rainbow("IEDEREEN ZEG W"), 8, 45, 12);
            ReleaseSystems160.play(obj, "entity.player.levelup", 0.8f, 1.25f);
        }
        ReleaseSystems160.schedule(() -> {
            WEvent wEvent = activeW;
            if (wEvent != null && System.currentTimeMillis() >= wEvent.endsAt) {
                activeW = null;
                ReleaseSystems160.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7eW Event afgelopen! \u00a77Bedankt voor de W's.");
            }
        }, (long)ReleaseSystems160.intProp(wCfg, "event.duration-seconds", 25) * 20L);
    }

    private static void onChat(Object object) {
        try {
            String string = String.valueOf(ReleaseSystems160.call0(object, "getMessage"));
            if (!string.equals("W") && !string.equals("w")) {
                return;
            }
            WEvent wEvent = activeW;
            if (wEvent == null || System.currentTimeMillis() > wEvent.endsAt) {
                return;
            }
            Object object2 = ReleaseSystems160.call0(object, "getPlayer");
            if (object2 == null || !ReleaseSystems160.hasPerm(object2, "onzesmp.player")) {
                return;
            }
            ReleaseSystems160.schedule(() -> ReleaseSystems160.rewardW(object2), 1L);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void rewardW(Object object) {
        WEvent wEvent = activeW;
        if (wEvent == null || System.currentTimeMillis() > wEvent.endsAt) {
            return;
        }
        String string = ReleaseSystems160.uuid(object);
        int n = ReleaseSystems160.intProp(wCfg, "event.max-w-per-player", 3);
        int n2 = wEvent.counts.getOrDefault(string, 0);
        if (n2 >= n) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a77Je hebt je \u00a7f" + n + " W's \u00a77voor dit event al gebruikt.");
            return;
        }
        Object object2 = DATA_LOCK;
        synchronized (object2) {
            wEvent = activeW;
            if (wEvent == null) {
                return;
            }
            n2 = wEvent.counts.getOrDefault(string, 0);
            if (n2 >= n) {
                return;
            }
            wEvent.counts.put(string, n2 + 1);
        }
        double d = ReleaseSystems160.doubleProp(wCfg, "event.money-per-w", 100.0);
        long l = ReleaseSystems160.longProp(wCfg, "event.gems-per-w", 1L);
        if (!ReleaseSystems160.deposit(object, d)) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cW-reward kon niet worden uitbetaald. Meld dit bij staff.");
            return;
        }
        ReleaseSystems160.addGems(object, l);
        ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7a+ \u20ac" + MONEY.format(d) + " \u00a78\u2022 \u00a7d+ " + l + " Gem \u00a78(\u00a7f" + (n2 + 1) + "\u00a77/\u00a7f" + n + "\u00a78)");
        ReleaseSystems160.play(object, "entity.experience_orb.pickup", 0.55f, 1.5f);
    }

    private static boolean cmdGemsShop(Object object, String[] stringArray) {
        if (!ReleaseSystems160.isPlayer(object)) {
            return true;
        }
        if (!ReleaseSystems160.hasPerm(object, "onzesmp.player")) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cGeen toegang.");
            return true;
        }
        try {
            ReleaseSystems160.openGemsShop(object);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cGems Shop kon niet openen.");
            ReleaseSystems160.log(ReleaseSystems160.root(throwable), true);
        }
        return true;
    }

    private static void openGemsShop(Object object) throws Throwable {
        PlaceableGemSpawnerSystem.openShop(object);
    }

    private static void buySpawners(Object object) {
        ReleaseExpansion163.buySilkSpawnerPurchase(object);
    }

    private static boolean cmdSpawners(Object object, String[] stringArray) {
        if (!ReleaseSystems160.isPlayer(object)) {
            return true;
        }
        if (!ReleaseSystems160.hasPerm(object, "onzesmp.player")) {
            return true;
        }
        try {
            ReleaseSystems160.openSpawners(object);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cSpawner GUI kon niet openen.");
            ReleaseSystems160.log(ReleaseSystems160.root(throwable), true);
        }
        return true;
    }

    private static void openSpawners(Object object) throws Throwable {
        ReleaseSystems160.updateAll(object);
        Object object2 = ReleaseSystems160.createInventory(54, SPAWNER_TITLE);
        ReleaseSystems160.fillBorder(object2, "BLUE_STAINED_GLASS_PANE", "\u00a79");
        String string = ReleaseSystems160.uuid(object);
        String[] stringArray = new String[]{"zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton"};
        int[] nArray = new int[]{10, 12, 14, 16, 28, 30};
        for (int i = 0; i < stringArray.length; ++i) {
            SpawnerDef spawnerDef = ReleaseSystems160.def(stringArray[i]);
            long l = ReleaseSystems160.dataLong(string + "." + stringArray[i] + ".count", 0L);
            long l2 = ReleaseSystems160.dataLong(string + "." + stringArray[i] + ".xp", 0L);
            long l3 = ReleaseSystems160.totalDrops(string, stringArray[i]);
            ReleaseSystems160.setItem(object2, nArray[i], ReleaseSystems160.item(spawnerDef.icon, "\u00a7b\u00a7l" + spawnerDef.name + " \u00a78x\u00a7f" + l, Arrays.asList("\u00a77Virtual spawners: \u00a7f" + l, "\u00a77Opgeslagen drops: \u00a7f" + l3, "\u00a77Opgeslagen XP: \u00a7e" + l2, "\u00a77Snelheid: \u00a7f1 batch / " + spawnerDef.intervalSec + "s", "\u00a77Capaciteit: \u00a7f" + spawnerDef.capacity * Math.max(1L, l), "", l > 0L ? "\u00a7eKlik om te beheren" : "\u00a78Koop via /gemsshop")));
        }
        ReleaseSystems160.setItem(object2, 49, ReleaseSystems160.item("AMETHYST_SHARD", "\u00a7d\u00a7lGems Shop", Arrays.asList("\u00a77Je hebt \u00a7f" + ReleaseSystems160.getGems(object) + " Gems\u00a77.", "\u00a7eKlik om /gemsshop te openen")));
        ReleaseSystems160.openInventory(object, object2);
    }

    private static void openSpawnerDetail(Object object, String string) throws Throwable {
        ReleaseSystems160.updateType(object, string);
        SpawnerDef spawnerDef = ReleaseSystems160.def(string);
        String string2 = ReleaseSystems160.uuid(object);
        long l = ReleaseSystems160.dataLong(string2 + "." + string + ".count", 0L);
        if (l <= 0L) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe bezit geen " + spawnerDef.name + " Spawners.");
            return;
        }
        Object object2 = ReleaseSystems160.createInventory(54, SPAWNER_DETAIL + ReleaseSystems160.pretty(string));
        ReleaseSystems160.fillBorder(object2, "CYAN_STAINED_GLASS_PANE", "\u00a7b");
        long l2 = ReleaseSystems160.dataLong(string2 + "." + string + ".xp", 0L);
        ReleaseSystems160.setItem(object2, 4, ReleaseSystems160.item(spawnerDef.icon, "\u00a7b\u00a7l" + spawnerDef.name + " Spawner", Arrays.asList("\u00a77Aantal: \u00a7f" + l, "\u00a77Snelheid: \u00a7f1 batch / " + spawnerDef.intervalSec + "s", "\u00a77Opslag: \u00a7f" + spawnerDef.capacity * l)));
        int n = 19;
        for (DropDef dropDef : spawnerDef.drops) {
            long l3 = ReleaseSystems160.dataLong(string2 + "." + string + ".drop." + dropDef.material, 0L);
            double d = ReleaseSystems160.sellPrice(dropDef.material);
            ReleaseSystems160.setItem(object2, n, ReleaseSystems160.item(dropDef.material, "\u00a7f\u00a7l" + ReleaseSystems160.pretty(dropDef.material), Arrays.asList("\u00a77Opgeslagen: \u00a7f" + l3, "\u00a77Sell/stuk: \u00a7a\u20ac" + MONEY.format(d), "\u00a77Totale waarde: \u00a7a\u20ac" + MONEY.format((double)l3 * d), "", "\u00a7eKlik voor Sell GUI")));
            n += 2;
        }
        ReleaseSystems160.setItem(object2, 40, ReleaseSystems160.item("EXPERIENCE_BOTTLE", "\u00a7e\u00a7lXP Ophalen", Arrays.asList("\u00a77Opgeslagen XP: \u00a7e" + l2, "", "\u00a7aKlik om alle XP op te halen")));
        ReleaseSystems160.setItem(object2, 42, ReleaseSystems160.item("GOLD_INGOT", "\u00a7a\u00a7lSELL ALL DROPS", Arrays.asList("\u00a77Totale waarde: \u00a7a\u20ac" + MONEY.format(ReleaseSystems160.spawnerSellValue(string2, string)), "", "\u00a7aKlik om alles te verkopen")));
        ReleaseSystems160.setItem(object2, 45, ReleaseSystems160.item("ARROW", "\u00a77Terug", Collections.singletonList("\u00a77Terug naar je spawners")));
        ReleaseSystems160.openInventory(object, object2);
    }

    private static void openSpawnerSell(Object object, String string, String string2) throws Throwable {
        ReleaseSystems160.updateType(object, string);
        String string3 = ReleaseSystems160.uuid(object);
        long l = ReleaseSystems160.dataLong(string3 + "." + string + ".drop." + string2, 0L);
        double d = ReleaseSystems160.sellPrice(string2);
        Object object2 = ReleaseSystems160.createInventory(27, SPAWNER_SELL + string + ":" + string2);
        ReleaseSystems160.fillBorder(object2, "GRAY_STAINED_GLASS_PANE", "\u00a78");
        ReleaseSystems160.setItem(object2, 4, ReleaseSystems160.item(string2, "\u00a7f\u00a7l" + ReleaseSystems160.pretty(string2), Arrays.asList("\u00a77Opgeslagen: \u00a7f" + l, "\u00a77Prijs/stuk: \u00a7a\u20ac" + MONEY.format(d))));
        int[] nArray = new int[]{1, 5, 10, 32, 64};
        int[] nArray2 = new int[]{10, 11, 12, 14, 15};
        for (int i = 0; i < nArray.length; ++i) {
            ReleaseSystems160.setItem(object2, nArray2[i], ReleaseSystems160.item("LIME_CONCRETE", "\u00a7a\u00a7lVERKOOP " + nArray[i], Collections.singletonList("\u00a77Waarde: \u00a7a\u20ac" + MONEY.format((double)Math.min(l, (long)nArray[i]) * d))));
        }
        ReleaseSystems160.setItem(object2, 16, ReleaseSystems160.item("EMERALD_BLOCK", "\u00a7a\u00a7lSELL ALL", Arrays.asList("\u00a77Verkoop alle \u00a7f" + l, "\u00a77Waarde: \u00a7a\u20ac" + MONEY.format((double)l * d))));
        ReleaseSystems160.setItem(object2, 22, ReleaseSystems160.item("ARROW", "\u00a77Terug", Collections.singletonList("\u00a77Terug naar spawner")));
        ReleaseSystems160.openInventory(object, object2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void collectXp(Object object, String string) {
        String string2 = ReleaseSystems160.uuid(object);
        if (!TX_LOCK.add("xp:" + string2 + ":" + string)) {
            return;
        }
        try {
            long l;
            ReleaseSystems160.updateType(object, string);
            Object object2 = DATA_LOCK;
            synchronized (object2) {
                block11: {
                    l = ReleaseSystems160.dataLong(string2 + "." + string + ".xp", 0L);
                    if (l > 0L) break block11;
                    ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a77Geen XP opgeslagen.");
                    return;
                }
                spawnerData.setProperty(string2 + "." + string + ".xp", "0");
                ReleaseSystems160.saveSpawnerData();
            }
            ReleaseSystems160.callCompatible(object, "giveExp", (int)Math.min(Integer.MAX_VALUE, l));
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aJe hebt \u00a7e" + l + " XP \u00a7aopgehaald.");
            ReleaseSystems160.play(object, "entity.experience_orb.pickup", 0.9f, 1.2f);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("XP ophalen: " + ReleaseSystems160.root(throwable), true);
        }
        finally {
            TX_LOCK.remove("xp:" + string2 + ":" + string);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void sellSpawnerDrop(Object object, String string, String string2, long l) {
        String string3 = ReleaseSystems160.uuid(object);
        String string4 = "sd:" + string3 + ":" + string + ":" + string2;
        if (!TX_LOCK.add(string4)) {
            return;
        }
        try {
            double d;
            long l2;
            ReleaseSystems160.updateType(object, string);
            Object object2 = DATA_LOCK;
            synchronized (object2) {
                long l3;
                block16: {
                    l3 = ReleaseSystems160.dataLong(string3 + "." + string + ".drop." + string2, 0L);
                    long l4 = l2 = l < 0L ? l3 : Math.min(l3, l);
                    if (l2 > 0L) break block16;
                    ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a77Niets om te verkopen.");
                    return;
                }
                d = (double)l2 * ReleaseSystems160.sellPrice(string2);
                spawnerData.setProperty(string3 + "." + string + ".drop." + string2, Long.toString(l3 - l2));
                ReleaseSystems160.saveSpawnerData();
            }
            if (!ReleaseSystems160.deposit(object, d)) {
                object2 = DATA_LOCK;
                synchronized (object2) {
                    String string5 = string3 + "." + string + ".drop." + string2;
                    spawnerData.setProperty(string5, Long.toString(ReleaseSystems160.dataLong(string5, 0L) + l2));
                    ReleaseSystems160.saveSpawnerData();
                }
                ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cVerkoop geannuleerd: economy kon niet worden bijgewerkt.");
                return;
            }
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aVerkocht \u00a7f" + l2 + "x " + ReleaseSystems160.pretty(string2) + " \u00a7avoor \u20ac" + MONEY.format(d) + "\u00a7a.");
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Spawner sell: " + ReleaseSystems160.root(throwable), true);
        }
        finally {
            TX_LOCK.remove(string4);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void sellAllSpawnerDrops(Object object, String string) {
        String string2 = ReleaseSystems160.uuid(object);
        String string3 = "sall:" + string2 + ":" + string;
        if (!TX_LOCK.add(string3)) {
            return;
        }
        LinkedHashMap<CallSite, Long> linkedHashMap = new LinkedHashMap<CallSite, Long>();
        try {
            ReleaseSystems160.updateType(object, string);
            SpawnerDef spawnerDef = ReleaseSystems160.def(string);
            double d = 0.0;
            long l = 0L;
            Object object2 = DATA_LOCK;
            synchronized (object2) {
                block24: {
                    for (DropDef object3 : spawnerDef.drops) {
                        String string4 = string2 + "." + string + ".drop." + object3.material;
                        long l2 = ReleaseSystems160.dataLong(string4, 0L);
                        if (l2 <= 0L) continue;
                        linkedHashMap.put((CallSite)((Object)string4), l2);
                        d += (double)l2 * ReleaseSystems160.sellPrice(object3.material);
                        l += l2;
                        spawnerData.setProperty(string4, "0");
                    }
                    if (l != 0L) break block24;
                    ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a77Geen drops om te verkopen.");
                    return;
                }
                ReleaseSystems160.saveSpawnerData();
            }
            if (!ReleaseSystems160.deposit(object, d)) {
                object2 = DATA_LOCK;
                synchronized (object2) {
                    for (Map.Entry entry : linkedHashMap.entrySet()) {
                        spawnerData.setProperty((String)entry.getKey(), Long.toString(ReleaseSystems160.dataLong((String)entry.getKey(), 0L) + (Long)entry.getValue()));
                    }
                    ReleaseSystems160.saveSpawnerData();
                }
                ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cSELL ALL geannuleerd: economy kon niet worden bijgewerkt. Drops zijn hersteld.");
                return;
            }
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aSELL ALL: \u00a7f" + l + " items \u00a77\u2192 \u00a7a\u20ac" + MONEY.format(d));
        }
        catch (Throwable throwable) {
            try {
                Object object4 = DATA_LOCK;
                synchronized (object4) {
                    for (Map.Entry entry : linkedHashMap.entrySet()) {
                        if (ReleaseSystems160.dataLong((String)entry.getKey(), 0L) != 0L) continue;
                        spawnerData.setProperty((String)entry.getKey(), Long.toString((Long)entry.getValue()));
                    }
                    ReleaseSystems160.saveSpawnerData();
                }
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
            ReleaseSystems160.log("Spawner sell-all: " + ReleaseSystems160.root(throwable), true);
        }
        finally {
            TX_LOCK.remove(string3);
        }
    }

    private static void updateAll(Object object) {
        for (String string : new String[]{"zombie", "spider", "creeper", "iron_golem", "breeze", "skeleton"}) {
            ReleaseSystems160.updateType(object, string);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void updateType(Object object, String string) {
        try {
            String string2 = ReleaseSystems160.uuid(object);
            SpawnerDef spawnerDef = ReleaseSystems160.def(string);
            long l = ReleaseSystems160.dataLong(string2 + "." + string + ".count", 0L);
            if (l <= 0L) {
                return;
            }
            Object object2 = DATA_LOCK;
            synchronized (object2) {
                long l2 = System.currentTimeMillis();
                long l3 = ReleaseSystems160.dataLong(string2 + "." + string + ".last", l2);
                long l4 = (long)spawnerDef.intervalSec * 1000L;
                long l5 = (l2 - l3) / l4;
                if (l5 <= 0L) {
                    return;
                }
                long l6 = spawnerDef.capacity * l;
                long l7 = ReleaseSystems160.totalDrops(string2, string);
                long l8 = Math.max(0L, l6 - l7);
                if (l8 > 0L) {
                    for (DropDef dropDef : spawnerDef.drops) {
                        if (l8 <= 0L) break;
                        double d = (double)l5 * (double)l * (double)dropDef.amount * dropDef.chance;
                        long l9 = (long)Math.floor(d);
                        if (RNG.nextDouble() < d - (double)l9) {
                            ++l9;
                        }
                        l9 = Math.min(l9, l8);
                        String string3 = string2 + "." + string + ".drop." + dropDef.material;
                        spawnerData.setProperty(string3, Long.toString(ReleaseSystems160.dataLong(string3, 0L) + l9));
                        l8 -= l9;
                    }
                }
                String string4 = string2 + "." + string + ".xp";
                long l10 = ReleaseSystems160.dataLong(string4, 0L);
                long l11 = Math.max(1000L, spawnerDef.capacity * l * 4L);
                l10 = Math.min(l11, l10 + l5 * l * (long)spawnerDef.xpPerCycle);
                spawnerData.setProperty(string4, Long.toString(l10));
                spawnerData.setProperty(string2 + "." + string + ".last", Long.toString(l3 + l5 * l4));
                ReleaseSystems160.saveSpawnerData();
            }
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Spawner productie: " + ReleaseSystems160.root(throwable), true);
        }
    }

    private static boolean cmdSell(Object object, String[] stringArray) {
        if (!ReleaseSystems160.isPlayer(object)) {
            return true;
        }
        if (!ReleaseSystems160.hasPerm(object, "onzesmp.player")) {
            return true;
        }
        try {
            ReleaseSystems160.openSell(object);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cSell GUI kon niet openen.");
            ReleaseSystems160.log(ReleaseSystems160.root(throwable), true);
        }
        return true;
    }

    private static void openSell(Object object) throws Throwable {
        String string = ReleaseSystems160.uuid(object);
        if (SELL_SESSIONS.containsKey(string)) {
            ReleaseSystems160.returnSell(object);
        }
        Object object2 = ReleaseSystems160.createInventory(54, SELL_TITLE);
        ReleaseSystems160.fillControlRow(object2);
        SELL_SESSIONS.put(string, new SellSession(object2, false));
        ReleaseSystems160.setSellInfo(object2, 0.0);
        ReleaseSystems160.openInventory(object, object2);
    }

    private static void fillControlRow(Object object) throws Throwable {
        for (int i = 45; i < 54; ++i) {
            ReleaseSystems160.setItem(object, i, ReleaseSystems160.item("GRAY_STAINED_GLASS_PANE", "\u00a78", Collections.emptyList()));
        }
        ReleaseSystems160.setItem(object, 45, ReleaseSystems160.item("ARROW", "\u00a77Verkoop bij sluiten", Collections.singletonList("\u00a77Verkoopbare items worden verkocht")));
        ReleaseSystems160.setItem(object, 49, ReleaseSystems160.item("GOLD_INGOT", "\u00a7a\u00a7lVERKOOP ALLES", Arrays.asList("\u00a77Totale waarde: \u00a7a\u20ac0", "", "\u00a7aKlik om te verkopen")));
        ReleaseSystems160.setItem(object, 53, ReleaseSystems160.item("BOOK", "\u00a7b\u00a7lHoe werkt /sell?", Arrays.asList("\u00a7bShift-rechtsklik: verplaats je hele stack.", "\u00a7aOok custom/enchanted items: materiaalprijs!", "\u00a77Verkoop bij sluiten zonder verkopen geeft alles terug.")));
    }

    private static void setSellInfo(Object object, double d) throws Throwable {
        ReleaseSystems160.setItem(object, 49, ReleaseSystems160.item("GOLD_INGOT", "\u00a7a\u00a7lVERKOOP ALLES", Arrays.asList("\u00a77Totale waarde: \u00a7a\u20ac" + MONEY.format(d), "", "\u00a7aKlik om server-side te verkopen")));
    }

    private static double recalcSell(Object object) throws Throwable {
        double d = 0.0;
        for (int i = 0; i < 45; ++i) {
            double d2;
            Object object2 = ReleaseSystems160.getItem(object, i);
            if (ReleaseSystems160.isEmpty(object2)) continue;
            String string = ReleaseSystems160.materialName(object2);
            double d3 = d2 = ReleaseSystems160.isSafeSellStack(object2) ? ReleaseSystems160.sellPrice(string) : 0.0;
            if (!(d2 > 0.0)) continue;
            d += d2 * (double)ReleaseSystems160.amount(object2);
        }
        return d;
    }

    private static void refreshSell(Object object) {
        try {
            SellSession sellSession = SELL_SESSIONS.get(ReleaseSystems160.uuid(object));
            if (sellSession == null || sellSession.processing) {
                return;
            }
            ReleaseSystems160.setSellInfo(sellSession.inv, ReleaseSystems160.recalcSell(sellSession.inv));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void confirmSellOriginal230(Object object) {
        String string = ReleaseSystems160.uuid(object);
        SellSession sellSession = SELL_SESSIONS.get(string);
        if (sellSession == null || sellSession.processing || !TX_LOCK.add("sell:" + string)) {
            return;
        }
        sellSession.processing = true;
        try {
            int n;
            ArrayList<Object> arrayList = new ArrayList<Object>();
            ArrayList<Object> arrayList2 = new ArrayList<Object>();
            double d = 0.0;
            long l = 0L;
            for (n = 0; n < 45; ++n) {
                Object object2 = ReleaseSystems160.getItem(sellSession.inv, n);
                if (ReleaseSystems160.isEmpty(object2)) continue;
                String string2 = ReleaseSystems160.materialName(object2);
                double d2 = ReleaseSystems160.isSafeSellStack(object2) ? ReleaseSystems160.sellPrice(string2) : 0.0;
                int n2 = ReleaseSystems160.amount(object2);
                if (d2 > 0.0) {
                    d += d2 * (double)n2;
                    l += (long)n2;
                    arrayList2.add(ReleaseSystems160.cloneItem(object2));
                    continue;
                }
                arrayList.add(ReleaseSystems160.cloneItem(object2));
            }
            if (l <= 0L) {
                sellSession.processing = false;
                ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a77Er staan geen verkoopbare items in de GUI.");
                return;
            }
            for (n = 0; n < 45; ++n) {
                ReleaseSystems160.setItem(sellSession.inv, n, null);
            }
            for (Object object2 : arrayList) {
                ReleaseSystems160.returnItem(object, object2);
            }
            if (!ReleaseSystems160.deposit(object, d)) {
                for (Object object2 : arrayList2) {
                    ReleaseSystems160.returnItem(object, object2);
                }
                ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cVerkoop geannuleerd: economy kon niet worden bijgewerkt. Alle items zijn teruggegeven.");
                SELL_SESSIONS.remove(string);
                ReleaseSystems160.closeInventory(object);
                return;
            }
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aVerkocht \u00a7f" + l + " items \u00a7avoor \u00a7f\u20ac" + MONEY.format(d) + "\u00a7a.");
            ReleaseSystems160.play(object, "entity.player.levelup", 0.7f, 1.3f);
            SELL_SESSIONS.remove(string);
            ReleaseSystems160.closeInventory(object);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("/sell transactie: " + ReleaseSystems160.root(throwable), true);
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cSell-transactie gestopt door een fout. Controleer je inventory.");
        }
        finally {
            TX_LOCK.remove("sell:" + string);
            if (sellSession != null) {
                sellSession.processing = false;
            }
        }
    }

    private static void returnSell(Object object) {
        String string = ReleaseSystems160.uuid(object);
        SellSession sellSession = SELL_SESSIONS.remove(string);
        if (sellSession == null || sellSession.processing) {
            return;
        }
        try {
            for (int i = 0; i < 45; ++i) {
                Object object2 = ReleaseSystems160.getItem(sellSession.inv, i);
                if (ReleaseSystems160.isEmpty(object2)) continue;
                ReleaseSystems160.setItem(sellSession.inv, i, null);
                ReleaseSystems160.returnItem(object, object2);
            }
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Sell teruggeven: " + ReleaseSystems160.root(throwable), true);
        }
    }

    private static void onClickOriginal196(Object object) {
        try {
            Object object2 = ReleaseSystems160.call0(object, "getView");
            if (object2 == null) {
                return;
            }
            String string = ReleaseSystems160.strip(String.valueOf(ReleaseSystems160.call0(object2, "getTitle")));
            Object object3 = ReleaseSystems160.call0(object, "getWhoClicked");
            if (!ReleaseSystems160.isPlayer(object3)) {
                return;
            }
            int n = ((Number)ReleaseSystems160.call0(object, "getRawSlot")).intValue();
            String string2 = String.valueOf(ReleaseSystems160.call0(object, "getClick"));
            if (string.equals(ReleaseSystems160.strip(GEM_TITLE))) {
                ReleaseSystems160.cancel(object);
                if (n < 0) {
                    return;
                }
                ReleaseSystems160.handleGemClick(object3, n);
                return;
            }
            if (string.equals(ReleaseSystems160.strip(SPAWNER_TITLE))) {
                ReleaseSystems160.cancel(object);
                if (n < 0) {
                    return;
                }
                ReleaseSystems160.handleSpawnerMainClick(object3, n);
                return;
            }
            if (string.startsWith(ReleaseSystems160.strip(SPAWNER_DETAIL))) {
                ReleaseSystems160.cancel(object);
                if (n < 0) {
                    return;
                }
                String string3 = ReleaseSystems160.unpretty(string.substring(ReleaseSystems160.strip(SPAWNER_DETAIL).length()));
                ReleaseSystems160.handleSpawnerDetailClick(object3, string3, n);
                return;
            }
            if (string.startsWith(ReleaseSystems160.strip(SPAWNER_SELL))) {
                ReleaseSystems160.cancel(object);
                if (n < 0) {
                    return;
                }
                String string4 = string.substring(ReleaseSystems160.strip(SPAWNER_SELL).length());
                int n2 = string4.indexOf(58);
                if (n2 > 0) {
                    String string5 = string4.substring(0, n2);
                    String string6 = string4.substring(n2 + 1);
                    ReleaseSystems160.handleSpawnerSellClick(object3, string5, string6, n);
                }
                return;
            }
            if (string.equals(ReleaseSystems160.strip(SELL_TITLE))) {
                if (string2.contains("SHIFT") || string2.equals("NUMBER_KEY") || string2.equals("SWAP_OFFHAND") || string2.equals("DOUBLE_CLICK") || string2.contains("DROP")) {
                    ReleaseSystems160.cancel(object);
                    return;
                }
                if (n >= 45 && n < 54) {
                    ReleaseSystems160.cancel(object);
                    if (n == 49) {
                        ReleaseSystems160.confirmSell(object3);
                    } else if (n == 45) {
                        ReleaseSystems160.closeInventory(object3);
                    }
                    return;
                }
                ReleaseSystems160.schedule(() -> ReleaseSystems160.refreshSell(object3), 1L);
            }
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("GUI click: " + ReleaseSystems160.root(throwable), true);
        }
    }

    private static void onDrag(Object object) {
        try {
            Object object2 = ReleaseSystems160.call0(object, "getView");
            String string = ReleaseSystems160.strip(String.valueOf(ReleaseSystems160.call0(object2, "getTitle")));
            if (string.equals(ReleaseSystems160.strip(SELL_TITLE))) {
                Object object3;
                Object object4 = ReleaseSystems160.call0(object, "getRawSlots");
                boolean bl = false;
                if (object4 instanceof Iterable) {
                    object3 = (Iterable)object4;
                    Iterator iterator = ((Iterable)object3).iterator();
                    while (iterator.hasNext()) {
                        Object t = iterator.next();
                        if (((Number)t).intValue() < 45) continue;
                        bl = true;
                        break;
                    }
                }
                if (bl) {
                    ReleaseSystems160.cancel(object);
                } else {
                    Object viewer = ReleaseSystems160.call0(object, "getWhoClicked");
                    ReleaseSystems160.schedule(() -> ReleaseSystems160.refreshSell(viewer), 1L);
                }
                return;
            }
            if (string.equals(ReleaseSystems160.strip(GEM_TITLE)) || string.equals(ReleaseSystems160.strip(SPAWNER_TITLE)) || string.startsWith(ReleaseSystems160.strip(SPAWNER_DETAIL)) || string.startsWith(ReleaseSystems160.strip(SPAWNER_SELL))) {
                ReleaseSystems160.cancel(object);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void onCloseOriginal230(Object object) {
        try {
            Object object2 = ReleaseSystems160.call0(object, "getPlayer");
            Object object3 = ReleaseSystems160.call0(object, "getView");
            String string = ReleaseSystems160.strip(String.valueOf(ReleaseSystems160.call0(object3, "getTitle")));
            if (string.equals(ReleaseSystems160.strip(SELL_TITLE))) {
                ReleaseSystems160.returnSell(object2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void onQuit(Object object) {
        try {
            ReleaseSystems160.returnSell(ReleaseSystems160.call0(object, "getPlayer"));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void handleGemClick(Object object, int n) throws Throwable {
        GemSession gemSession = GEM_SESSIONS.computeIfAbsent(ReleaseSystems160.uuid(object), string -> new GemSession("zombie", 1));
        Map<Integer, String> map = Map.of(10, "zombie", 12, "spider", 14, "creeper", 16, "iron_golem", 28, "breeze", 30, "skeleton");
        if (map.containsKey(n)) {
            gemSession.type = map.get(n);
            ReleaseSystems160.openGemsShop(object);
            return;
        }
        Map<Integer, Integer> map2 = Map.of(37, 1, 38, 5, 40, 10, 42, 32, 43, 64);
        if (map2.containsKey(n)) {
            gemSession.qty = map2.get(n);
            ReleaseSystems160.openGemsShop(object);
            return;
        }
        if (n == 49) {
            ReleaseSystems160.buySpawners(object);
        }
    }

    private static void handleSpawnerMainClick(Object object, int n) throws Throwable {
        Map<Integer, String> map = Map.of(10, "zombie", 12, "spider", 14, "creeper", 16, "iron_golem", 28, "breeze", 30, "skeleton");
        if (map.containsKey(n)) {
            ReleaseSystems160.openSpawnerDetail(object, map.get(n));
        } else if (n == 49) {
            ReleaseSystems160.openGemsShop(object);
        }
    }

    private static void handleSpawnerDetailClick(Object object, String string, int n) throws Throwable {
        SpawnerDef spawnerDef = ReleaseSystems160.def(string);
        if (n == 45) {
            ReleaseSystems160.openSpawners(object);
            return;
        }
        if (n == 40) {
            ReleaseSystems160.collectXp(object, string);
            ReleaseSystems160.openSpawnerDetail(object, string);
            return;
        }
        if (n == 42) {
            ReleaseSystems160.sellAllSpawnerDrops(object, string);
            ReleaseSystems160.openSpawnerDetail(object, string);
            return;
        }
        int n2 = 19;
        for (DropDef dropDef : spawnerDef.drops) {
            if (n == n2) {
                ReleaseSystems160.openSpawnerSell(object, string, dropDef.material);
                return;
            }
            n2 += 2;
        }
    }

    private static void handleSpawnerSellClick(Object object, String string, String string2, int n) throws Throwable {
        if (n == 22) {
            ReleaseSystems160.openSpawnerDetail(object, string);
            return;
        }
        Map<Integer, Long> map = Map.of(10, 1L, 11, 5L, 12, 10L, 14, 32L, 15, 64L, 16, -1L);
        if (map.containsKey(n)) {
            ReleaseSystems160.sellSpawnerDrop(object, string, string2, map.get(n));
            ReleaseSystems160.openSpawnerSell(object, string, string2);
        }
    }

    private static void loadFiles() throws Throwable {
        File file = (File)ReleaseSystems160.call0(plugin, "getDataFolder");
        if (!file.exists()) {
            file.mkdirs();
        }
        spawnerDataFile = new File(file, "virtual-spawners.properties");
        spawnerCfgFile = new File(file, "virtual-spawners-config.properties");
        sellCfgFile = new File(file, "sell-prices.properties");
        wCfgFile = new File(file, "w-event.properties");
        spawnerData = ReleaseSystems160.loadProps(spawnerDataFile);
        spawnerCfg = ReleaseSystems160.loadProps(spawnerCfgFile);
        sellCfg = ReleaseSystems160.loadProps(sellCfgFile);
        wCfg = ReleaseSystems160.loadProps(wCfgFile);
        ReleaseSystems160.defaultsSpawnerCfg();
        ReleaseSystems160.defaultsSellCfg();
        ReleaseSystems160.defaultsWCfg();
        ReleaseSystems160.saveProps(spawnerCfgFile, spawnerCfg, "OnzeSMP Virtual Spawners configuration");
        ReleaseSystems160.saveProps(sellCfgFile, sellCfg, "OnzeSMP sell prices (money per item)");
        ReleaseSystems160.saveProps(wCfgFile, wCfg, "OnzeSMP W Event configuration");
    }

    private static void defaultsSpawnerCfg() {
        ReleaseSystems160.setDef(spawnerCfg, "zombie.price-gems", "450");
        ReleaseSystems160.setDef(spawnerCfg, "zombie.interval-seconds", "12");
        ReleaseSystems160.setDef(spawnerCfg, "zombie.xp-per-cycle", "3");
        ReleaseSystems160.setDef(spawnerCfg, "zombie.capacity", "12000");
        ReleaseSystems160.setDef(spawnerCfg, "zombie.drops", "ROTTEN_FLESH:2:1.0");
        ReleaseSystems160.setDef(spawnerCfg, "spider.price-gems", "650");
        ReleaseSystems160.setDef(spawnerCfg, "spider.interval-seconds", "11");
        ReleaseSystems160.setDef(spawnerCfg, "spider.xp-per-cycle", "4");
        ReleaseSystems160.setDef(spawnerCfg, "spider.capacity", "14000");
        ReleaseSystems160.setDef(spawnerCfg, "spider.drops", "STRING:2:1.0,SPIDER_EYE:1:0.28");
        ReleaseSystems160.setDef(spawnerCfg, "creeper.price-gems", "1000");
        ReleaseSystems160.setDef(spawnerCfg, "creeper.interval-seconds", "10");
        ReleaseSystems160.setDef(spawnerCfg, "creeper.xp-per-cycle", "5");
        ReleaseSystems160.setDef(spawnerCfg, "creeper.capacity", "16000");
        ReleaseSystems160.setDef(spawnerCfg, "creeper.drops", "GUNPOWDER:2:1.0");
        ReleaseSystems160.setDef(spawnerCfg, "iron_golem.price-gems", "1800");
        ReleaseSystems160.setDef(spawnerCfg, "iron_golem.interval-seconds", "10");
        ReleaseSystems160.setDef(spawnerCfg, "iron_golem.xp-per-cycle", "6");
        ReleaseSystems160.setDef(spawnerCfg, "iron_golem.capacity", "18000");
        ReleaseSystems160.setDef(spawnerCfg, "iron_golem.drops", "IRON_INGOT:3:1.0,POPPY:1:0.35");
        ReleaseSystems160.setDef(spawnerCfg, "breeze.price-gems", "2400");
        ReleaseSystems160.setDef(spawnerCfg, "breeze.interval-seconds", "9");
        ReleaseSystems160.setDef(spawnerCfg, "breeze.xp-per-cycle", "7");
        ReleaseSystems160.setDef(spawnerCfg, "breeze.capacity", "20000");
        ReleaseSystems160.setDef(spawnerCfg, "breeze.drops", "BREEZE_ROD:1:0.75,WIND_CHARGE:2:0.45");
        ReleaseSystems160.setDef(spawnerCfg, "skeleton.price-gems", "3200");
        ReleaseSystems160.setDef(spawnerCfg, "skeleton.interval-seconds", "7");
        ReleaseSystems160.setDef(spawnerCfg, "skeleton.xp-per-cycle", "10");
        ReleaseSystems160.setDef(spawnerCfg, "skeleton.capacity", "26000");
        ReleaseSystems160.setDef(spawnerCfg, "skeleton.drops", "BONE:4:1.0,ARROW:4:1.0");
    }

    private static void defaultsSellCfg() {
        LinkedHashMap<String, String> linkedHashMap = new LinkedHashMap<String, String>();
        linkedHashMap.put("ROTTEN_FLESH", "35");
        linkedHashMap.put("STRING", "70");
        linkedHashMap.put("SPIDER_EYE", "95");
        linkedHashMap.put("GUNPOWDER", "110");
        linkedHashMap.put("IRON_INGOT", "100");
        linkedHashMap.put("POPPY", "30");
        linkedHashMap.put("BREEZE_ROD", "180");
        linkedHashMap.put("WIND_CHARGE", "100");
        linkedHashMap.put("BONE", "95");
        linkedHashMap.put("ARROW", "80");
        linkedHashMap.put("SUGAR_CANE", "100");
        linkedHashMap.put("BAMBOO", "60");
        linkedHashMap.put("CACTUS", "90");
        linkedHashMap.put("KELP", "50");
        linkedHashMap.put("WHEAT", "80");
        linkedHashMap.put("CARROT", "70");
        linkedHashMap.put("POTATO", "70");
        linkedHashMap.put("BEETROOT", "60");
        linkedHashMap.put("PUMPKIN", "120");
        linkedHashMap.put("MELON", "110");
        linkedHashMap.put("MELON_SLICE", "15");
        linkedHashMap.put("COCOA_BEANS", "90");
        linkedHashMap.put("SWEET_BERRIES", "60");
        linkedHashMap.put("GLOW_BERRIES", "80");
        linkedHashMap.put("NETHER_WART", "150");
        linkedHashMap.put("BONE_MEAL", "50");
        linkedHashMap.put("HONEYCOMB", "120");
        linkedHashMap.put("HONEY_BOTTLE", "100");
        linkedHashMap.put("COAL", "45");
        linkedHashMap.put("COPPER_INGOT", "55");
        linkedHashMap.put("GOLD_INGOT", "180");
        linkedHashMap.put("REDSTONE", "50");
        linkedHashMap.put("LAPIS_LAZULI", "65");
        linkedHashMap.put("QUARTZ", "80");
        linkedHashMap.put("EMERALD", "900");
        linkedHashMap.put("DIAMOND", "1500");
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            ReleaseSystems160.setDef(sellCfg, (String)entry.getKey(), (String)entry.getValue());
        }
    }

    private static void defaultsWCfg() {
        ReleaseSystems160.setDef(wCfg, "event.max-w-per-player", "3");
        ReleaseSystems160.setDef(wCfg, "event.money-per-w", "100");
        ReleaseSystems160.setDef(wCfg, "event.gems-per-w", "1");
        ReleaseSystems160.setDef(wCfg, "event.duration-seconds", "25");
        ReleaseSystems160.setDef(wCfg, "event.cooldown-seconds", "90");
    }

    private static SpawnerDef def(String string) {
        String string2 = switch (string = ReleaseSystems160.norm(string)) {
            case "iron_golem" -> "Iron Golem";
            case "breeze" -> "Breeze";
            case "skeleton" -> "Skeleton";
            case "creeper" -> "Creeper";
            case "spider" -> "Spider";
            default -> "Zombie";
        };
        String string3 = switch (string) {
            case "iron_golem" -> "IRON_BLOCK";
            case "breeze" -> "BREEZE_ROD";
            case "skeleton" -> "BONE";
            case "creeper" -> "GUNPOWDER";
            case "spider" -> "SPIDER_EYE";
            default -> "ROTTEN_FLESH";
        };
        long l = ReleaseSystems160.longProp(spawnerCfg, string + ".price-gems", 500L);
        int n = ReleaseSystems160.intProp(spawnerCfg, string + ".interval-seconds", 10);
        int n2 = ReleaseSystems160.intProp(spawnerCfg, string + ".xp-per-cycle", 3);
        long l2 = ReleaseSystems160.longProp(spawnerCfg, string + ".capacity", 10000L);
        ArrayList<DropDef> arrayList = new ArrayList<DropDef>();
        String string4 = spawnerCfg.getProperty(string + ".drops", "");
        for (String string5 : string4.split(",")) {
            String[] stringArray = string5.trim().split(":");
            if (stringArray.length < 3) continue;
            try {
                arrayList.add(new DropDef(stringArray[0].toUpperCase(Locale.ROOT), Integer.parseInt(stringArray[1]), Double.parseDouble(stringArray[2])));
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        if (arrayList.isEmpty()) {
            arrayList.add(new DropDef("ROTTEN_FLESH", 1, 1.0));
        }
        return new SpawnerDef(string, string2, string3, l, n, n2, l2, arrayList);
    }

    private static long totalDrops(String string, String string2) {
        long l = 0L;
        for (DropDef dropDef : ReleaseSystems160.def((String)string2).drops) {
            l += ReleaseSystems160.dataLong(string + "." + string2 + ".drop." + dropDef.material, 0L);
        }
        return l;
    }

    private static double spawnerSellValue(String string, String string2) {
        double d = 0.0;
        for (DropDef dropDef : ReleaseSystems160.def((String)string2).drops) {
            d += (double)ReleaseSystems160.dataLong(string + "." + string2 + ".drop." + dropDef.material, 0L) * ReleaseSystems160.sellPrice(dropDef.material);
        }
        return d;
    }

    private static double sellPrice(String string) {
        return ReleaseSystems160.doubleProp(sellCfg, string.toUpperCase(Locale.ROOT), 0.0);
    }

    private static long dataLong(String string, long l) {
        try {
            return Long.parseLong(spawnerData.getProperty(string, Long.toString(l)));
        }
        catch (Exception exception) {
            return l;
        }
    }

    private static void saveSpawnerData() {
        try {
            ReleaseSystems160.saveProps(spawnerDataFile, spawnerData, "OnzeSMP virtual spawner player data");
        }
        catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private static void hookCommand(String string, Cmd cmd) throws Throwable {
        Object object2 = ReleaseSystems160.callCompatible(plugin, "getCommand", string);
        if (object2 == null) {
            throw new IllegalStateException("Command missing in plugin.yml: " + string);
        }
        Class<?> clazz = ReleaseSystems160.cls("org.bukkit.command.CommandExecutor");
        Object object3 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getName().equals("onCommand")) {
                Object object2b = objectArray[0];
                String[] stringArray = (String[])objectArray[3];
                try {
                    return cmd.run(object2b, stringArray);
                }
                catch (Throwable throwable) {
                    ReleaseSystems160.log(string + ": " + ReleaseSystems160.root(throwable), true);
                    return true;
                }
            }
            return ReleaseSystems160.defaultValue(method.getReturnType());
        });
        KEEP.add(object3);
        ReleaseSystems160.callCompatible(object2, "setExecutor", object3);
    }

    private static void registerEvent(String string, Consumer<Object> consumer) throws Throwable {
        Class<?> clazz = ReleaseSystems160.cls(string);
        Class<?> clazz2 = ReleaseSystems160.cls("org.bukkit.event.Listener");
        Class<?> clazz3 = ReleaseSystems160.cls("org.bukkit.plugin.EventExecutor");
        Class<?> clazz4 = ReleaseSystems160.cls("org.bukkit.event.EventPriority");
        Class<?> clazz5 = ReleaseSystems160.cls("org.bukkit.plugin.Plugin");
        Object object2 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz2}, (object, method, objectArray) -> ReleaseSystems160.defaultValue(method.getReturnType()));
        Object object3 = Proxy.newProxyInstance(plugin.getClass().getClassLoader(), new Class[]{clazz3}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                try {
                    consumer.accept(objectArray[1]);
                }
                catch (Throwable throwable) {
                    ReleaseSystems160.log(string + ": " + ReleaseSystems160.root(throwable), true);
                }
                return null;
            }
            return ReleaseSystems160.defaultValue(method.getReturnType());
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = ReleaseSystems160.call0(plugin, "getServer");
        Object object5 = ReleaseSystems160.call0(object4, "getPluginManager");
        Object obj = Enum.valueOf((Class)clazz4, "NORMAL");
        Method method2 = object5.getClass().getMethod("registerEvent", Class.class, clazz2, clazz4, clazz3, clazz5, Boolean.TYPE);
        method2.invoke(object5, clazz, object2, obj, object3, plugin, false);
    }

    private static Object findFieldValue(Object object, String string) throws Throwable {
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
        return null;
    }

    private static Object clsEnum(String string, String string2) throws Throwable {
        return Enum.valueOf((Class)ReleaseSystems160.cls(string), string2);
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object call0(Object object, String string) throws Throwable {
        return ReleaseSystems160.callCompatible(object, string, new Object[0]);
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        return SafeInvoke162.invoke(object, string, objectArray);
    }

    private static Method findCompatible(Class<?> clazz, String string, Object ... objectArray) throws NoSuchMethodException {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || !ReleaseSystems160.compatible(method.getParameterTypes(), objectArray)) continue;
            return method;
        }
        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.getName().equals(string) || !ReleaseSystems160.compatible(method.getParameterTypes(), objectArray)) continue;
            method.setAccessible(true);
            return method;
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = ReleaseSystems160.wrap(classArray[i])).isAssignableFrom(objectArray[i].getClass()))) continue;
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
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
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static Object createInventory(int n, String string) throws Throwable {
        Class<?> clazz = ReleaseSystems160.cls("org.bukkit.Bukkit");
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals("createInventory") || method.getParameterCount() != 3 || method.getParameterTypes()[1] != Integer.TYPE || method.getParameterTypes()[2] != String.class) continue;
            return method.invoke(null, null, n, string);
        }
        throw new NoSuchMethodException("Bukkit.createInventory");
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        Object object = ReleaseSystems160.itemStack(string, 1);
        Object object2 = ReleaseSystems160.call0(object, "getItemMeta");
        if (object2 != null) {
            Class<?> clazz = ReleaseSystems160.cls("org.bukkit.inventory.meta.ItemMeta");
            try {
                clazz.getMethod("setDisplayName", String.class).invoke(object2, string2);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                clazz.getMethod("setLore", List.class).invoke(object2, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            ReleaseSystems160.callCompatible(object, "setItemMeta", object2);
        }
        return object;
    }

    private static Object itemStack(String string, int n) throws Throwable {
        Class<?> clazz = ReleaseSystems160.cls("org.bukkit.Material");
        Object obj = Enum.valueOf((Class)clazz, string);
        Class<?> clazz2 = ReleaseSystems160.cls("org.bukkit.inventory.ItemStack");
        return clazz2.getConstructor(clazz, Integer.TYPE).newInstance(obj, n);
    }

    private static Object cloneItem(Object object) throws Throwable {
        return ReleaseSystems160.call0(object, "clone");
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        ReleaseSystems160.callCompatible(object, "setItem", n, object2);
    }

    private static Object getItem(Object object, int n) throws Throwable {
        return ReleaseSystems160.callCompatible(object, "getItem", n);
    }

    private static void openInventory(Object object, Object object2) throws Throwable {
        ReleaseSystems160.callCompatible(object, "openInventory", object2);
    }

    private static void closeInventory(Object object) {
        try {
            ReleaseSystems160.call0(object, "closeInventory");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void fillBorder(Object object, String string, String string2) throws Throwable {
        for (int i = 0; i < 54; ++i) {
            int n = i / 9;
            int n2 = i % 9;
            if (n != 0 && n != 5 && n2 != 0 && n2 != 8) continue;
            ReleaseSystems160.setItem(object, i, ReleaseSystems160.item(string, string2, Collections.emptyList()));
        }
    }

    private static boolean isEmpty(Object object) {
        if (object == null) {
            return true;
        }
        try {
            return ReleaseSystems160.materialName(object).equals("AIR") || ReleaseSystems160.amount(object) <= 0;
        }
        catch (Throwable throwable) {
            return true;
        }
    }

    private static boolean isSafeSellStack(Object object) {
        return Community196.saleable(object);
    }

    private static int amount(Object object) throws Throwable {
        return ((Number)ReleaseSystems160.call0(object, "getAmount")).intValue();
    }

    private static String materialName(Object object) throws Throwable {
        return String.valueOf(ReleaseSystems160.call0(ReleaseSystems160.call0(object, "getType"), "name"));
    }

    private static void cancel(Object object) {
        try {
            ReleaseSystems160.callCompatible(object, "setCancelled", true);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void returnItem(Object object, Object object2) throws Throwable {
        Map map;
        if (object2 == null) {
            return;
        }
        Object object3 = ReleaseSystems160.call0(object, "getInventory");
        Class<?> clazz = ReleaseSystems160.cls("org.bukkit.inventory.ItemStack");
        Object object4 = Array.newInstance(clazz, 1);
        Array.set(object4, 0, object2);
        Object object5 = ReleaseSystems160.callCompatible(object3, "addItem", object4);
        if (object5 instanceof Map && !(map = (Map)object5).isEmpty()) {
            Object object6 = ReleaseSystems160.call0(object, "getWorld");
            Object object7 = ReleaseSystems160.call0(object, "getLocation");
            for (Object v : map.values()) {
                ReleaseSystems160.callCompatible(object6, "dropItemNaturally", object7, v);
            }
            ReleaseSystems160.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7eJe inventory was vol; overgebleven items zijn veilig bij je gedropt.");
        }
    }

    private static Object cloneLocation(Object object) throws Throwable {
        return ReleaseSystems160.call0(object, "clone");
    }

    private static void addLocation(Object object, double d, double d2, double d3) throws Throwable {
        ReleaseSystems160.callCompatible(object, "add", d, d2, d3);
    }

    private static void spawnParticle(Object object, String string, int n) {
        try {
            Object object2 = ReleaseSystems160.call0(object, "getWorld");
            Object object3 = ReleaseSystems160.clsEnum("org.bukkit.Particle", string);
            double d = ((Number)ReleaseSystems160.call0(object, "getX")).doubleValue();
            double d2 = ((Number)ReleaseSystems160.call0(object, "getY")).doubleValue();
            double d3 = ((Number)ReleaseSystems160.call0(object, "getZ")).doubleValue();
            for (Method method : object2.getClass().getMethods()) {
                Class<?>[] classArray;
                if (!method.getName().equals("spawnParticle") || (classArray = method.getParameterTypes()).length != 5 || classArray[1] != Double.TYPE || classArray[2] != Double.TYPE || classArray[3] != Double.TYPE || classArray[4] != Integer.TYPE) continue;
                method.invoke(object2, object3, d, d2, d3, n);
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean deposit(Object object, double d) {
        if (economy == null || d <= 0.0) {
            return false;
        }
        try {
            Number number;
            Object object2 = ReleaseSystems160.callCompatible(economy, "deposit", object, d);
            return !(object2 instanceof Number) || (number = (Number)object2).doubleValue() >= 0.0;
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Economy deposit: " + ReleaseSystems160.root(throwable), true);
            return false;
        }
    }

    private static long getGems(Object object) {
        if (economy == null) {
            return 0L;
        }
        try {
            return ((Number)ReleaseSystems160.callCompatible(economy, "getGems", object)).longValue();
        }
        catch (Throwable throwable) {
            return 0L;
        }
    }

    private static long addGems(Object object, long l) {
        if (economy == null) {
            return 0L;
        }
        try {
            return ((Number)ReleaseSystems160.callCompatible(economy, "addGems", object, l)).longValue();
        }
        catch (Throwable throwable) {
            return 0L;
        }
    }

    private static boolean takeGems(Object object, long l) {
        if (economy == null) {
            return false;
        }
        try {
            return (Boolean)ReleaseSystems160.callCompatible(economy, "takeGems", object, l);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean isPlayer(Object object) {
        if (object == null) {
            return false;
        }
        try {
            return ReleaseSystems160.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Exception exception) {
            return false;
        }
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return (Boolean)ReleaseSystems160.callCompatible(object, "hasPermission", string);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(ReleaseSystems160.call0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String name(Object object) {
        try {
            return String.valueOf(ReleaseSystems160.call0(object, "getName"));
        }
        catch (Throwable throwable) {
            return "Player";
        }
    }

    private static Collection<?> onlinePlayers() {
        try {
            Collection<Object> collection;
            Object object = ReleaseSystems160.call0(plugin, "getServer");
            Object object2 = ReleaseSystems160.call0(object, "getOnlinePlayers");
            if (object2 instanceof Collection) {
                Collection collection2 = (Collection)object2;
                collection = collection2;
            } else {
                collection = Collections.emptyList();
            }
            return collection;
        }
        catch (Throwable throwable) {
            return Collections.emptyList();
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            ReleaseSystems160.callCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void broadcast(String string) {
        try {
            Object object = ReleaseSystems160.call0(plugin, "getServer");
            ReleaseSystems160.callCompatible(object, "broadcastMessage", string);
        }
        catch (Throwable throwable) {
            for (Object obj : ReleaseSystems160.onlinePlayers()) {
                ReleaseSystems160.send(obj, string);
            }
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = ReleaseSystems160.call0(object, "getLocation");
            ReleaseSystems160.callCompatible(object, "playSound", object2, string, Float.valueOf(f), Float.valueOf(f2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void sendTitle(Object object, String string, String string2, int n, int n2, int n3) {
    }

    private static void schedule(Runnable runnable, long l) {
        try {
            Object object = ReleaseSystems160.call0(plugin, "getServer");
            Object object2 = ReleaseSystems160.call0(object, "getScheduler");
            ReleaseSystems160.callCompatible(object2, "runTaskLater", plugin, runnable, l);
        }
        catch (Throwable throwable) {
            ReleaseSystems160.log("Scheduler: " + ReleaseSystems160.root(throwable), true);
        }
    }

    private static Properties loadProps(File file) throws IOException {
        Properties properties = new Properties();
        if (file.isFile()) {
            try (FileInputStream fileInputStream = new FileInputStream(file);){
                properties.load(fileInputStream);
            }
        }
        return properties;
    }

    private static void saveProps(File file, Properties properties, String string) throws IOException {
        File file2 = file.getParentFile();
        if (file2 != null) {
            file2.mkdirs();
        }
        Path path = Paths.get(file.getAbsolutePath() + ".tmp", new String[0]);
        try (OutputStream outputStream = Files.newOutputStream(path, new OpenOption[0]);){
            properties.store(outputStream, string);
        }
        try {
            Files.move(path, file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void setDef(Properties properties, String string, String string2) {
        if (!properties.containsKey(string)) {
            properties.setProperty(string, string2);
        }
    }

    private static int intProp(Properties properties, String string, int n) {
        try {
            return Integer.parseInt(properties.getProperty(string, Integer.toString(n)));
        }
        catch (Exception exception) {
            return n;
        }
    }

    private static long longProp(Properties properties, String string, long l) {
        try {
            return Long.parseLong(properties.getProperty(string, Long.toString(l)));
        }
        catch (Exception exception) {
            return l;
        }
    }

    private static double doubleProp(Properties properties, String string, double d) {
        try {
            return Double.parseDouble(properties.getProperty(string, Double.toString(d)));
        }
        catch (Exception exception) {
            return d;
        }
    }

    private static String norm(String string) {
        return string == null ? "" : string.toLowerCase(Locale.ROOT).replace(' ', '_').replace('-', '_');
    }

    private static String pretty(String string) {
        String string2 = ReleaseSystems160.norm(string);
        StringBuilder stringBuilder = new StringBuilder();
        for (String string3 : string2.split("_")) {
            if (string3.isEmpty()) continue;
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string3.charAt(0))).append(string3.substring(1));
        }
        return stringBuilder.toString();
    }

    private static String unpretty(String string) {
        return ReleaseSystems160.norm(string.trim());
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("(?i)\u00a7[0-9A-FK-ORX]", "");
    }

    private static String rainbow(String string) {
        String[] stringArray = new String[]{"\u00a7c", "\u00a76", "\u00a7e", "\u00a7a", "\u00a7b", "\u00a79", "\u00a7d"};
        StringBuilder stringBuilder = new StringBuilder();
        int n = 0;
        for (char c : string.toCharArray()) {
            if (c == ' ') {
                stringBuilder.append(' ');
                continue;
            }
            stringBuilder.append(stringArray[n++ % stringArray.length]).append('\u00a7').append('l').append(c);
        }
        return stringBuilder.toString();
    }

    private static int tier(String string) {
        return switch (ReleaseSystems160.norm(string)) {
            case "daily", "common" -> 1;
            case "rare" -> 2;
            case "weekly", "epic" -> 3;
            case "end" -> 4;
            default -> 1;
        };
    }

    private static Object defaultValue(Class<?> clazz) {
        if (clazz == Void.TYPE) {
            return null;
        }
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

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = ReleaseSystems160.call0(plugin, "getLogger");
            ReleaseSystems160.callCompatible(object, bl ? "warning" : "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static /* synthetic */ GemSession lambda$openGemsShop$2(String string) {
        return new GemSession("zombie", 1);
    }

    private static void onClick(Object object) {
        Community196.sellClick(object);
    }

    private static void startWEvent(Object object, String string, String string2) {
        Community196.wStart(object, string, string2);
    }

    private static void confirmSell(Object object) {
        SellGuard230.confirmSell(object);
    }

    private static void onClose(Object object) {
        SellGuard230.onClose(object);
    }

    private static interface Cmd {
        public boolean run(Object var1, String[] var2);
    }

    private static final class WEvent {
        final long endsAt;
        final String winnerId;
        final String winnerName;
        final Map<String, Integer> counts;

        WEvent(long l, String string, String string2, Map<String, Integer> map) {
            this.endsAt = l;
            this.winnerId = string;
            this.winnerName = string2;
            this.counts = map;
        }
    }

    private static final class GemSession {
        volatile String type;
        volatile int qty;

        GemSession(String string, int n) {
            this.type = string;
            this.qty = n;
        }
    }

    private record SpawnerDef(String id, String name, String icon, long gemPrice, int intervalSec, int xpPerCycle, long capacity, List<DropDef> drops) {
    }

    private record DropDef(String material, int amount, double chance) {
    }

    private static final class SellSession {
        final Object inv;
        volatile boolean processing;

        SellSession(Object object, boolean bl) {
            this.inv = object;
            this.processing = bl;
        }
    }
}

