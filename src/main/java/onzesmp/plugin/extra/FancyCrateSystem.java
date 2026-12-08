/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.extra.ChoiceCrateSystem148;
import onzesmp.plugin.extra.CratePreview151;
import onzesmp.plugin.extra.ReleaseFix162;
import onzesmp.plugin.extra.ReleaseSystems160;
import onzesmp.plugin.update.Theme196;

public final class FancyCrateSystem {
    private static final String P = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private static final String ROLL_MARK = "CRATE ROLL";
    private static final String MENU_MARK = "OnzeSMP Crates";
    private static final String PREVIEW_MARK = "Crate Preview";
    private static Object plugin;
    private static Object commandProxy;
    private static Object keyAllProxy;
    private static Object tabProxy;
    private static final List<Object> listenerKeepAlive;
    private static final List<Object> executorKeepAlive;
    private static final Set<String> activeRolls;
    private static volatile List<CrateLoc> crateLocs;
    private static final Random RNG;
    private static boolean registered;

    private FancyCrateSystem() {
    }

    public static synchronized void register(Object object) {
        if (registered) {
            return;
        }
        registered = true;
        plugin = object;
        try {
            FancyCrateSystem.registerEvents();
            FancyCrateSystem.scheduleLater(FancyCrateSystem::hookCommands, 5L);
            FancyCrateSystem.scheduleLater(FancyCrateSystem::hookCommands, 60L);
            FancyCrateSystem.scheduleRepeating(() -> {
                try {
                    FancyCrateSystem.refreshCrateLocations();
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                try {
                    FancyCrateSystem.beautifyAllOnlineKeys();
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }, 20L, 100L);
            FancyCrateSystem.scheduleRepeating(() -> {
                try {
                    FancyCrateSystem.animateCrates();
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }, 20L, 20L);
            FancyCrateSystem.log("Fancy Crates geladen: animated GUI, crate particles en werkende /keyall.");
        }
        catch (Throwable throwable) {
            FancyCrateSystem.log("Fancy Crates kon niet laden: " + FancyCrateSystem.shortErr(throwable));
        }
    }

    private static void hookCommands() {
        try {
            Object object3;
            Object object4 = FancyCrateSystem.manager();
            if (object4 == null) {
                FancyCrateSystem.log("Fancy Crates: CrateManager nog niet beschikbaar; nieuwe poging volgt.");
                FancyCrateSystem.scheduleLater(FancyCrateSystem::hookCommands, 20L);
                return;
            }
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
            commandProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object2, method, objectArray) -> {
                if ("onCommand".equals(method.getName()) && objectArray != null && objectArray.length >= 4) {
                    return FancyCrateSystem.handleCrateCommand(object4, objectArray[0], objectArray[1], String.valueOf(objectArray[2]), (String[])objectArray[3]);
                }
                return FancyCrateSystem.defaultValue(method.getReturnType());
            });
            keyAllProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object2, method, objectArray) -> {
                if ("onCommand".equals(method.getName()) && objectArray != null && objectArray.length >= 4) {
                    return FancyCrateSystem.handleKeyAll(object4, objectArray[0], (String[])objectArray[3]);
                }
                return FancyCrateSystem.defaultValue(method.getReturnType());
            });
            tabProxy = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
                if (!"onTabComplete".equals(method.getName()) || objectArray == null || objectArray.length < 4) {
                    return List.of();
                }
                String string = String.valueOf(objectArray[2]).toLowerCase(Locale.ROOT);
                String[] stringArray = (String[])objectArray[3];
                if (string.equals("keyall")) {
                    if (stringArray.length <= 1) {
                        return FancyCrateSystem.filter(List.of("common", "rare", "epic", "end"), stringArray.length == 0 ? "" : stringArray[0]);
                    }
                    if (stringArray.length == 2) {
                        return FancyCrateSystem.filter(List.of("1", "2", "3", "5", "10"), stringArray[1]);
                    }
                    return List.of();
                }
                if (stringArray.length <= 1) {
                    return FancyCrateSystem.filter(List.of("keys", "preview", "common", "rare", "epic", "end", "set", "remove", "key", "list", "reload"), stringArray.length == 0 ? "" : stringArray[0]);
                }
                if (stringArray.length == 2 && (stringArray[0].equalsIgnoreCase("preview") || stringArray[0].equalsIgnoreCase("set"))) {
                    return FancyCrateSystem.filter(List.of("common", "rare", "epic", "end"), stringArray[1]);
                }
                return List.of();
            });
            executorKeepAlive.add(commandProxy);
            executorKeepAlive.add(keyAllProxy);
            executorKeepAlive.add(tabProxy);
            Object object5 = plugin.getClass().getMethod("getCommand", String.class).invoke(plugin, "crate");
            if (object5 != null) {
                object5.getClass().getMethod("setExecutor", clazz).invoke(object5, commandProxy);
                object5.getClass().getMethod("setTabCompleter", clazz2).invoke(object5, tabProxy);
            }
            if ((object3 = plugin.getClass().getMethod("getCommand", String.class).invoke(plugin, "keyall")) != null) {
                object3.getClass().getMethod("setExecutor", clazz).invoke(object3, keyAllProxy);
                object3.getClass().getMethod("setTabCompleter", clazz2).invoke(object3, tabProxy);
            }
            FancyCrateSystem.refreshCrateLocations();
            FancyCrateSystem.beautifyAllOnlineKeys();
            FancyCrateSystem.log("Fancy Crates heeft /crate en /keyall overgenomen.");
        }
        catch (Throwable throwable) {
            FancyCrateSystem.log("Fancy Crates command hook fout: " + FancyCrateSystem.shortErr(throwable));
        }
    }

    private static boolean handleCrateCommand(Object object, Object object2, Object object3, String string, String[] stringArray) {
        try {
            if (!FancyCrateSystem.isPlayer(object2)) {
                return FancyCrateSystem.delegate(object, object2, object3, string, stringArray);
            }
            Object object4 = object2;
            if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("keys")) {
                FancyCrateSystem.openOverview(object4, object);
                return true;
            }
            String string2 = FancyCrateSystem.normalize(stringArray[0]);
            if (string2 != null) {
                FancyCrateSystem.openPreview(object4, string2, object);
                return true;
            }
            if (stringArray[0].equalsIgnoreCase("preview") && stringArray.length >= 2) {
                String string3 = FancyCrateSystem.normalize(stringArray[1]);
                if (string3 == null) {
                    FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cOnbekende crate. \u00a77Gebruik common, rare, epic of end.");
                    return true;
                }
                FancyCrateSystem.openPreview(object4, string3, object);
                return true;
            }
            return FancyCrateSystem.delegate(object, object2, object3, string, stringArray);
        }
        catch (Throwable throwable) {
            FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cCrate GUI fout: " + throwable.getClass().getSimpleName());
            FancyCrateSystem.log("/crate fout: " + FancyCrateSystem.shortErr(throwable));
            return true;
        }
    }

    private static boolean handleKeyAll(Object object, Object object2, String[] stringArray) {
        try {
            Object object32;
            int n;
            if (!FancyCrateSystem.hasAdmin(object2)) {
                FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe hebt geen toegang tot /keyall.");
                return true;
            }
            ArrayList<String> arrayList = new ArrayList<String>(Arrays.asList(stringArray));
            if (!arrayList.isEmpty() && arrayList.get(0).equalsIgnoreCase("key")) {
                arrayList.remove(0);
            }
            if (arrayList.isEmpty()) {
                FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fGebruik \u00a7d/keyall <common|rare|epic|end> [aantal]\u00a7f.");
                return true;
            }
            String string = FancyCrateSystem.normalize(arrayList.get(0));
            int n2 = n = arrayList.size() >= 2 ? FancyCrateSystem.parseAmount(arrayList.get(1)) : 1;
            if (string == null || n < 1 || n > 64) {
                FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cOngeldig type/aantal. \u00a77Maximaal 64 keys per keyall.");
                return true;
            }
            Object object4 = FancyCrateSystem.crateType(string);
            if (object4 == null) {
                FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cCrate type kon niet worden geladen.");
                return true;
            }
            Collection<?> collection = FancyCrateSystem.onlinePlayers();
            Method method = FancyCrateSystem.findMethod(object.getClass(), "giveKey", 3);
            if (method == null) {
                throw new NoSuchMethodException("giveKey");
            }
            method.setAccessible(true);
            int n3 = 0;
            for (Object object33 : collection) {
                method.invoke(object, object33, object4, n);
                FancyCrateSystem.beautifyKeys(object33, object);
                FancyCrateSystem.sendTitle(object33, FancyCrateSystem.tierTitle(string), "\u00a7fJe kreeg \u00a7e" + n + "x \u00a7fcrate key!", 5, 35, 10);
                FancyCrateSystem.play(object33, FancyCrateSystem.keyAllSound(string), 0.8f, string.equals("end") ? 0.75f : 1.2f);
                ++n3;
            }
            String string2 = FancyCrateSystem.nameOf(object2);
            String string3 = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a76\u00a7l\u2726 KEYALL \u2726 \u00a7f" + (String)string2 + " gaf \u00a7e" + n + "x " + FancyCrateSystem.tierName(string) + " Key \u00a7faan \u00a7e" + n3 + " \u00a7fspeler(s)!";
            FancyCrateSystem.broadcast(string3);
            return true;
        }
        catch (Throwable throwable) {
            FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7c/keyall ging mis: " + throwable.getClass().getSimpleName());
            FancyCrateSystem.log("/keyall fout: " + FancyCrateSystem.shortErr(throwable));
            return true;
        }
    }

    private static void registerEvents() throws Exception {
        FancyCrateSystem.registerEvent("org.bukkit.event.player.PlayerInteractEvent", FancyCrateSystem::onInteract);
        FancyCrateSystem.registerEvent("org.bukkit.event.inventory.InventoryClickEvent", FancyCrateSystem::onInventoryClick);
        FancyCrateSystem.registerEvent("org.bukkit.event.inventory.InventoryDragEvent", FancyCrateSystem::onInventoryDrag);
        FancyCrateSystem.registerEvent("org.bukkit.event.player.PlayerJoinEvent", FancyCrateSystem::onJoin);
        FancyCrateSystem.registerEvent("org.bukkit.event.player.PlayerQuitEvent", FancyCrateSystem::onQuit);
    }

    private static void registerEvent(String string, EventHandler eventHandler) throws Exception {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.EventExecutor", true, classLoader);
        Class<?> clazz3 = Class.forName(string, true, classLoader);
        Class<?> clazz4 = Class.forName("org.bukkit.event.EventPriority", true, classLoader);
        Class<?> clazz5 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
        Object object2 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> FancyCrateSystem.defaultValue(method.getReturnType()));
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
            if ("execute".equals(method.getName()) && objectArray != null && objectArray.length >= 2) {
                try {
                    eventHandler.handle(objectArray[1]);
                }
                catch (Throwable throwable) {
                    FancyCrateSystem.log("Fancy Crate event fout: " + FancyCrateSystem.shortErr(throwable));
                }
            }
            return null;
        });
        listenerKeepAlive.add(object2);
        executorKeepAlive.add(object3);
        Object object4 = plugin.getClass().getMethod("getServer", new Class[0]).invoke(plugin, new Object[0]);
        Object object5 = object4.getClass().getMethod("getPluginManager", new Class[0]).invoke(object4, new Object[0]);
        Object object6 = FancyCrateSystem.enumConstant(clazz4, "HIGHEST");
        Method method2 = object5.getClass().getMethod("registerEvent", Class.class, clazz, clazz4, clazz2, clazz5, Boolean.TYPE);
        method2.invoke(object5, clazz3, object2, object6, object3, plugin, false);
    }

    private static void onInteract(Object object) throws Throwable {
        ReleaseSystems160.captureCrateInteraction(object);
        if (ChoiceCrateSystem148.interceptNormal(object)) {
            return;
        }
        Object object2 = object.getClass().getMethod("getAction", new Class[0]).invoke(object, new Object[0]);
        if (!"RIGHT_CLICK_BLOCK".equals(String.valueOf(object2))) {
            return;
        }
        Object object3 = object.getClass().getMethod("getClickedBlock", new Class[0]).invoke(object, new Object[0]);
        if (object3 == null) {
            return;
        }
        String string = FancyCrateSystem.typeAt(object3);
        if (string == null) {
            return;
        }
        Object object4 = object.getClass().getMethod("getPlayer", new Class[0]).invoke(object, new Object[0]);
        object.getClass().getMethod("setCancelled", Boolean.TYPE).invoke(object, true);

        // Shift-click bulk open: als speler sneakt (shift ingedrukt) en meerdere keys heeft
        boolean sneaking = false;
        try {
            sneaking = Boolean.TRUE.equals(object4.getClass().getMethod("isSneaking", new Class[0]).invoke(object4, new Object[0]));
        } catch (Throwable ignored) {}

        if (sneaking) {
            Object object5 = FancyCrateSystem.manager();
            if (object5 != null) {
                Object object6 = FancyCrateSystem.crateType(string);
                Method countMethod = FancyCrateSystem.findMethod(object5.getClass(), "countKeys", 2);
                Method removeMethod = FancyCrateSystem.findMethod(object5.getClass(), "removeKeys", 3);
                Method rollMethod = FancyCrateSystem.findMethod(object5.getClass(), "roll", 2);
                if (countMethod != null && removeMethod != null && rollMethod != null) {
                    countMethod.setAccessible(true);
                    removeMethod.setAccessible(true);
                    rollMethod.setAccessible(true);
                    int keyCount = ((Number) countMethod.invoke(object5, object4, object6)).intValue();
                    if (keyCount > 1) {
                        // Check of er genoeg vrije slots zijn (inclusief slots die door key-consumptie vrijkomen)
                        int freeSlots = FancyCrateSystem.countFreeSlots(object4, object5, object6, keyCount);
                        if (freeSlots < keyCount) {
                            FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7cJe inventory heeft niet genoeg ruimte voor " + keyCount + " keys \u00a77(" + freeSlots + " vrije slots). Maak eerst ruimte.");
                            FancyCrateSystem.play(object4, "entity.villager.no", 0.7f, 1.0f);
                            return;
                        }
                        // Consumeer alle keys, rol alle rewards, en stuur één samenvatting
                        int removed = ((Number) removeMethod.invoke(object5, object4, object6, keyCount)).intValue();
                        java.util.List<String> won = new ArrayList<String>();
                        int specials = 0;
                        for (int i = 0; i < removed; i++) {
                            Object reward = rollMethod.invoke(object5, object6, object4);
                            if (reward == null) {
                                continue;
                            }
                            FancyCrateSystem.rewardGrant(reward);
                            String title = FancyCrateSystem.rewardTitle(reward);
                            won.add(title);
                            // Tel special rewards voor een groeps-broadcast
                            try {
                                Field specialField = reward.getClass().getDeclaredField("special");
                                specialField.setAccessible(true);
                                if (Boolean.TRUE.equals(specialField.get(reward))) specials++;
                            } catch (Throwable ignored) {}
                        }
                        // Eén samenvattend bericht
                        StringBuilder msg = new StringBuilder("\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u2728 \u00a7a" + removed + "x " + FancyCrateSystem.tierName(string) + " \u00a7fgeopend: ");
                        for (int i = 0; i < won.size(); i++) {
                            if (i > 0) msg.append("\u00a78, ");
                            msg.append("\u00a77").append(won.get(i));
                        }
                        FancyCrateSystem.send(object4, msg.toString());
                        FancyCrateSystem.sendTitle(object4, "\u00a7a\u00a7l" + removed + "x GEWONNEN!", "\u00a7f" + FancyCrateSystem.tierName(string), 5, 40, 10);
                        FancyCrateSystem.play(object4, "entity.player.levelup", 0.8f, 1.2f);
                        if (specials > 0 && FancyCrateSystem.strip(FancyCrateSystem.tierName(string)).toLowerCase().contains("end")) {
                            FancyCrateSystem.broadcast("\u00a7d\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + FancyCrateSystem.nameOf(object4) + " \u00a7fheeft " + specials + "x speciale reward uit een \u00a75\u00a7lEnd Crate \u00a7fgewonnen!");
                        }
                        return;
                    }
                }
            }
        }

        String string2 = FancyCrateSystem.uuidOf(object4);
        if (!activeRolls.add(string2)) {
            FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7eJe crate is al aan het rollen! \u00a77Even geduld.");
            return;
        }
        Object object5 = FancyCrateSystem.manager();
        if (object5 == null) {
            activeRolls.remove(string2);
            FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cCrateManager is niet beschikbaar.");
            return;
        }
        Object object6 = FancyCrateSystem.crateType(string);
        Method method = FancyCrateSystem.findMethod(object5.getClass(), "consumeKey", 2);
        Method method2 = FancyCrateSystem.findMethod(object5.getClass(), "roll", 2);
        if (method == null || method2 == null) {
            activeRolls.remove(string2);
            throw new NoSuchMethodException("consumeKey/roll");
        }
        method.setAccessible(true);
        method2.setAccessible(true);
        boolean bl = Boolean.TRUE.equals(method.invoke(object5, object4, object6));
        if (!bl) {
            activeRolls.remove(string2);
            FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cJe hebt geen " + FancyCrateSystem.tierName(string) + " Key\u00a7c.");
            FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a77Je hebt de juiste key nodig om deze crate te rollen.");
            FancyCrateSystem.play(object4, "entity.villager.no", 0.7f, 1.0f);
            return;
        }
        FancyCrateSystem.beautifyKeys(object4, object5);
        Object object7 = method2.invoke(object5, object6, object4);
        if (object7 == null) {
            Method method3 = FancyCrateSystem.findMethod(object5.getClass(), "giveKey", 3);
            if (method3 != null) {
                method3.setAccessible(true);
                method3.invoke(object5, object4, object6, 1);
            }
            activeRolls.remove(string2);
            FancyCrateSystem.send(object4, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDe roll kon niet starten. Je key is teruggegeven.");
            return;
        }
        Object object8 = FancyCrateSystem.createInventory(27, FancyCrateSystem.rollTitle(string));
        FancyCrateSystem.buildRollFrame(object8, string);
        FancyCrateSystem.openInventory(object4, object8);
        FancyCrateSystem.sendTitle(object4, FancyCrateSystem.tierTitle(string), "\u00a7fDe roulette draait... \u00a77Veel succes!", 5, 35, 10);
        FancyCrateSystem.play(object4, FancyCrateSystem.openSound(string), 0.9f, string.equals("end") ? 0.8f : 1.1f);
        FancyCrateSystem.particlesAtBlock(object3, string, true);
        FancyCrateSystem.runRollStep(object4, object5, object6, string, object7, object8, 0);
    }

    private static void runRollStep(Object object, Object object2, Object object3, String string, Object object4, Object object5, int n) {
        ReleaseSystems160.cratePulse(object, string, n);
        try {
            if (n >= 28) {
                String string2 = FancyCrateSystem.rewardTitle(object4);
                FancyCrateSystem.renderFinal(object5, string, string2);
                FancyCrateSystem.play(object, "entity.player.levelup", 1.0f, 1.25f);
                FancyCrateSystem.sendTitle(object, "\u00a7a\u00a7lGEWONNEN!", string2, 5, 45, 12);
                FancyCrateSystem.rewardGrant(object4);
                String string3 = FancyCrateSystem.strip(string2);
                String string4 = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7e\u00a7l" + FancyCrateSystem.nameOf(object) + " \u00a7fheeft in " + FancyCrateSystem.tierName(string) + " \u00a7feen \u00a76\u00a7l" + string3 + " \u00a7f\u00a7lGewonnen!!!";
                FancyCrateSystem.broadcast(string4);
                FancyCrateSystem.celebratePlayer(object, string);
                ReleaseSystems160.onCrateWin(object, string, string3);
                activeRolls.remove(FancyCrateSystem.uuidOf(object));
                return;
            }
            FancyCrateSystem.renderReel(object5, string, n);
            float f = Math.min(1.85f, 0.75f + (float)n * 0.04f);
            FancyCrateSystem.play(object, "block.note_block.hat", 0.45f, f);
            long l = n < 12 ? 2L : (n < 20 ? 3L : (n < 24 ? 4L : 6L));
            FancyCrateSystem.scheduleLater(() -> FancyCrateSystem.runRollStep(object, object2, object3, string, object4, object5, n + 1), l);
        }
        catch (Throwable throwable) {
            activeRolls.remove(FancyCrateSystem.uuidOf(object));
            try {
                Method method = FancyCrateSystem.findMethod(object2.getClass(), "giveKey", 3);
                if (method != null) {
                    method.setAccessible(true);
                    method.invoke(object2, object, object3, 1);
                }
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
            FancyCrateSystem.send(object, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cDe crate-animatie liep vast. Je key is teruggegeven.");
            FancyCrateSystem.log("Crate roll fout: " + FancyCrateSystem.shortErr(throwable));
        }
    }

    private static void onInventoryClick(Object object) throws Throwable {
        ReleaseFix162.handleFancyClick(object);
    }

    private static void onInventoryDrag(Object object) throws Throwable {
        ReleaseFix162.handleFancyDrag(object);
    }

    private static void onJoin(Object object) throws Throwable {
        Object object2 = object.getClass().getMethod("getPlayer", new Class[0]).invoke(object, new Object[0]);
        FancyCrateSystem.scheduleLater(() -> {
            try {
                FancyCrateSystem.beautifyKeys(object2, FancyCrateSystem.manager());
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }, 20L);
    }

    private static void onQuit(Object object) throws Throwable {
        Object object2 = object.getClass().getMethod("getPlayer", new Class[0]).invoke(object, new Object[0]);
        activeRolls.remove(FancyCrateSystem.uuidOf(object2));
    }

    private static void openOverview(Object object, Object object2) throws Throwable {
        Object object3 = FancyCrateSystem.createInventory(27, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fCrate Center");
        FancyCrateSystem.fill(object3, "PURPLE_STAINED_GLASS_PANE", "\u00a7r", 0, 1, 2, 3, 4, 5, 6, 7, 8, 18, 19, 20, 21, 22, 23, 24, 25, 26);
        FancyCrateSystem.setItem(object3, 10, FancyCrateSystem.menuCrateItem("common", FancyCrateSystem.countKeys(object2, object, "common")));
        FancyCrateSystem.setItem(object3, 12, FancyCrateSystem.menuCrateItem("rare", FancyCrateSystem.countKeys(object2, object, "rare")));
        FancyCrateSystem.setItem(object3, 14, FancyCrateSystem.menuCrateItem("epic", FancyCrateSystem.countKeys(object2, object, "epic")));
        FancyCrateSystem.setItem(object3, 16, FancyCrateSystem.menuCrateItem("end", FancyCrateSystem.countKeys(object2, object, "end")));
        FancyCrateSystem.setItem(object3, 4, FancyCrateSystem.item("NETHER_STAR", "\u00a76\u00a7l\u2605 CRATE CENTER \u2605", List.of("\u00a77Klik op een crate om de rewards", "\u00a77te bekijken.", "", "\u00a7aRight-click \u00a77op een fysieke crate", "\u00a77met de juiste key om te rollen!")));
        FancyCrateSystem.openInventory(object, object3);
        FancyCrateSystem.play(object, "block.ender_chest.open", 0.6f, 1.2f);
    }

    private static void openPreview(Object object, String string, Object object2) throws Throwable {
        CratePreview151.open(object, string, object2);
    }

    private static Object menuCrateItem(String string, int n) throws Throwable {
        String string2 = switch (string) {
            case "rare" -> "LAPIS_LAZULI";
            case "epic" -> "AMETHYST_SHARD";
            case "end" -> "DRAGON_EGG";
            default -> "CHEST";
        };
        return FancyCrateSystem.item(string2, FancyCrateSystem.tierTitle(string), List.of("\u00a77Keys: \u00a7e" + n, "", "\u00a7fKlik om de mogelijke", "\u00a7frewards te bekijken.", "", "\u00a77Hoe beter de crate, hoe beter de rewards."));
    }

    private static void buildRollFrame(Object object, String string) throws Throwable {
        String string2 = FancyCrateSystem.pane(string);
        FancyCrateSystem.fill(object, string2, "\u00a7r", 0, 1, 2, 3, 5, 6, 7, 8, 18, 19, 20, 21, 23, 24, 25, 26);
        FancyCrateSystem.setItem(object, 4, FancyCrateSystem.item("SPECTRAL_ARROW", "\u00a7e\u00a7l\u2605 WINNAAR \u2605", List.of("\u00a77De reward in het \u00a7emidden \u00a77is de winnaar.")));
        FancyCrateSystem.setItem(object, 22, FancyCrateSystem.item("SPECTRAL_ARROW", "\u00a7e\u00a7l\u2605 WINNAAR \u2605", List.of("\u00a77De reward in het \u00a7emidden \u00a77is de winnaar.")));
        for (int i = 9; i <= 17; ++i) {
            FancyCrateSystem.setItem(object, i, FancyCrateSystem.rewardIcon(FancyCrateSystem.randomPreview(string), string, i == 13));
        }
    }

    private static void renderReel(Object object, String string, int n) throws Throwable {
        for (int i = 9; i <= 17; ++i) {
            String string2 = FancyCrateSystem.randomPreview(string);
            FancyCrateSystem.setItem(object, i, FancyCrateSystem.rewardIcon(string2, string, i == 13));
        }
    }

    private static void renderFinal(Object object, String string, String string2) throws Throwable {
        for (int i = 9; i <= 17; ++i) {
            if (i == 13) {
                FancyCrateSystem.setItem(object, i, FancyCrateSystem.rewardIcon(string2, string, true));
                continue;
            }
            FancyCrateSystem.setItem(object, i, FancyCrateSystem.item(FancyCrateSystem.pane(string), "\u00a7r", List.of()));
        }
        FancyCrateSystem.setItem(object, 4, FancyCrateSystem.item("NETHER_STAR", "\u00a7a\u00a7l\u2605 JOUW REWARD \u2605", List.of()));
        FancyCrateSystem.setItem(object, 22, FancyCrateSystem.item("NETHER_STAR", "\u00a7a\u00a7l\u2605 JOUW REWARD \u2605", List.of()));
    }

    private static Object rewardIcon(String string, String string2, boolean bl) throws Throwable {
        String string3 = FancyCrateSystem.strip(string);
        ArrayList<String> arrayList = new ArrayList<String>();
        arrayList.add(bl ? "\u00a7e\u00a7l\u2605 HUIDIGE WINNAAR \u2605" : "\u00a78Roulette reward");
        if (bl) {
            arrayList.add("\u00a7eStopt hij hier? Dan win jij deze reward!");
        }
        return FancyCrateSystem.item(FancyCrateSystem.iconFor(string3), FancyCrateSystem.color(string2) + (bl ? "\u00a7l" : "") + string3, arrayList);
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Object object = clazz.getMethod("matchMaterial", String.class).invoke(null, string);
        if (object == null) {
            object = clazz.getMethod("matchMaterial", String.class).invoke(null, "PAPER");
        }
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        Object obj = clazz2.getConstructor(clazz, Integer.TYPE).newInstance(object, 1);
        Object object2 = clazz2.getMethod("getItemMeta", new Class[0]).invoke(obj, new Object[0]);
        if (object2 != null) {
            try {
                object2.getClass().getMethod("setDisplayName", String.class).invoke(object2, string2);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                object2.getClass().getMethod("setLore", List.class).invoke(object2, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                object2.getClass().getMethod("setEnchantmentGlintOverride", Boolean.class).invoke(object2, Boolean.TRUE);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                Class<?> clazz3 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, classLoader);
                clazz2.getMethod("setItemMeta", clazz3).invoke(obj, object2);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return obj;
    }

    private static Object createInventory(int n, String string) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.InventoryHolder", true, classLoader);
        return clazz.getMethod("createInventory", clazz2, Integer.TYPE, String.class).invoke(null, null, n, string);
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack", true, plugin.getClass().getClassLoader());
        object.getClass().getMethod("setItem", Integer.TYPE, clazz).invoke(object, n, object2);
    }

    private static void fill(Object object, String string, String string2, int ... nArray) throws Throwable {
        Object object2 = FancyCrateSystem.item(string, string2, List.of());
        for (int n : nArray) {
            FancyCrateSystem.setItem(object, n, object2);
        }
    }

    private static void openInventory(Object object, Object object2) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.inventory.Inventory", true, plugin.getClass().getClassLoader());
        object.getClass().getMethod("openInventory", clazz).invoke(object, object2);
    }

    private static void beautifyAllOnlineKeys() {
        Object object = FancyCrateSystem.manager();
        if (object == null) {
            return;
        }
        for (Object obj : FancyCrateSystem.onlinePlayers()) {
            try {
                FancyCrateSystem.beautifyKeys(obj, object);
            }
            catch (Throwable throwable) {}
        }
    }

    private static void beautifyKeys(Object object, Object object2) throws Throwable {
        if (object2 == null || object == null) {
            return;
        }
        Object object3 = object.getClass().getMethod("getInventory", new Class[0]).invoke(object, new Object[0]);
        Object object4 = object3.getClass().getMethod("getContents", new Class[0]).invoke(object3, new Object[0]);
        Object[] objectArray = (Object[])object4;
        Method method = FancyCrateSystem.findMethod(object2.getClass(), "isKey", 2);
        if (method == null) {
            return;
        }
        method.setAccessible(true);
        block18: for (Object object5 : objectArray) {
            if (object5 == null) continue;
            for (String string : List.of("common", "rare", "epic", "end")) {
                Object object6 = FancyCrateSystem.crateType(string);
                if (!Boolean.TRUE.equals(method.invoke(object2, object5, object6))) continue;
                Object object7 = object5.getClass().getMethod("getItemMeta", new Class[0]).invoke(object5, new Object[0]);
                if (object7 == null) continue block18;
                String string2 = switch (string) {
                    case "rare" -> "\u00a7b\u00a7l\u2727\u2727 RARE CRATE KEY \u2727\u2727";
                    case "epic" -> "\u00a7d\u00a7l\u2726\u2726 EPIC CRATE KEY \u2726\u2726";
                    case "end" -> "\u00a75\u00a7l\u2726\u00a7d\u2726\u00a76\u2726 END CRATE KEY \u00a76\u2726\u00a7d\u2726\u00a75\u2726";
                    default -> "\u00a76\u00a7l\u2726 COMMON CRATE KEY \u2726";
                };
                try {
                    object7.getClass().getMethod("setDisplayName", String.class).invoke(object7, string2);
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                try {
                    object7.getClass().getMethod("setLore", List.class).invoke(object7, List.of("\u00a77OnzeSMP " + FancyCrateSystem.strip(FancyCrateSystem.tierName(string)) + " Key", "", "\u00a7e\u27a4 RIGHT-CLICK \u00a7fop de crate", "\u00a7f  om de roulette te starten!", "", "\u00a78Niet craftbaar \u2022 OnzeSMP"));
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                try {
                    object7.getClass().getMethod("setEnchantmentGlintOverride", Boolean.class).invoke(object7, Boolean.TRUE);
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                try {
                    Object object8 = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, plugin.getClass().getClassLoader());
                    object5.getClass().getMethod("setItemMeta", new Class[]{(Class<?>)object8}).invoke(object5, object7);
                    continue block18;
                }
                catch (Throwable throwable) {
                    // empty catch block
                    continue block18;
                }
            }
        }
    }

    private static int countKeys(Object object, Object object2, String string) {
        try {
            Method method = FancyCrateSystem.findMethod(object.getClass(), "countKeys", 2);
            if (method == null) {
                return 0;
            }
            method.setAccessible(true);
            return ((Number)method.invoke(object, object2, FancyCrateSystem.crateType(string))).intValue();
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    // Telt vrije inventory-slots, inclusief slots die vrijkomen als de keys worden geconsumeerd.
    private static int countFreeSlots(Object player, Object manager, Object crateType, int keysToRemove) {
        try {
            Object inventory = player.getClass().getMethod("getInventory").invoke(player);
            Object[] contents = (Object[])inventory.getClass().getMethod("getStorageContents").invoke(inventory);
            Method isKey = FancyCrateSystem.findMethod(manager.getClass(), "isKey", 2);
            if (isKey != null) isKey.setAccessible(true);
            int free = 0;
            int remaining = keysToRemove;
            for (Object stack : contents) {
                if (stack == null) {
                    free++;
                    continue;
                }
                String material = String.valueOf(stack.getClass().getMethod("getType").invoke(stack));
                if ("AIR".equals(material)) {
                    free++;
                    continue;
                }
                if (remaining > 0 && isKey != null && Boolean.TRUE.equals(isKey.invoke(manager, stack, crateType))) {
                    int amount = ((Number)stack.getClass().getMethod("getAmount").invoke(stack)).intValue();
                    if (amount <= remaining) {
                        remaining -= amount;
                        free++;
                    }
                }
            }
            return free;
        } catch (Throwable throwable) {
            // Bij twijfel: geen blokkade, items droppen anders gewoon op de grond.
            return Integer.MAX_VALUE;
        }
    }

    private static void refreshCrateLocations() {
        try {
            File file = (File)plugin.getClass().getMethod("getDataFolder", new Class[0]).invoke(plugin, new Object[0]);
            File file2 = new File(file, "crates.properties");
            if (!file2.isFile()) {
                crateLocs = List.of();
                return;
            }
            Properties properties = new Properties();
            try (InputStreamReader object = new InputStreamReader((InputStream)new FileInputStream(file2), StandardCharsets.UTF_8);){
                properties.load((Reader)object);
            }
            ArrayList object9 = new ArrayList();
            for (String string : properties.stringPropertyNames()) {
                String string2;
                String[] stringArray = string.split(";");
                if (stringArray.length != 4 || (string2 = FancyCrateSystem.normalize(properties.getProperty(string))) == null) continue;
                try {
                    ((ArrayList)object9).add(new CrateLoc(stringArray[0], Integer.parseInt(stringArray[1]), Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3]), string2));
                }
                catch (NumberFormatException numberFormatException) {}
            }
            crateLocs = List.copyOf(object9);
        }
        catch (Throwable throwable) {
            FancyCrateSystem.log("Crate locaties refresh fout: " + FancyCrateSystem.shortErr(throwable));
        }
    }

    private static String typeAt(Object object) {
        try {
            Object object2 = object.getClass().getMethod("getWorld", new Class[0]).invoke(object, new Object[0]);
            String string = String.valueOf(object2.getClass().getMethod("getName", new Class[0]).invoke(object2, new Object[0]));
            int n = ((Number)object.getClass().getMethod("getX", new Class[0]).invoke(object, new Object[0])).intValue();
            int n2 = ((Number)object.getClass().getMethod("getY", new Class[0]).invoke(object, new Object[0])).intValue();
            int n3 = ((Number)object.getClass().getMethod("getZ", new Class[0]).invoke(object, new Object[0])).intValue();
            for (CrateLoc crateLoc : crateLocs) {
                if (!crateLoc.world.equals(string) || crateLoc.x != n || crateLoc.y != n2 || crateLoc.z != n3) continue;
                return crateLoc.type;
            }
            FancyCrateSystem.refreshCrateLocations();
            for (CrateLoc crateLoc : crateLocs) {
                if (!crateLoc.world.equals(string) || crateLoc.x != n || crateLoc.y != n2 || crateLoc.z != n3) continue;
                return crateLoc.type;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return null;
    }

    private static void animateCrates() {
        for (CrateLoc crateLoc : crateLocs) {
            try {
                Object object;
                Object object2 = plugin.getClass().getMethod("getServer", new Class[0]).invoke(plugin, new Object[0]);
                Object object3 = object2.getClass().getMethod("getWorld", String.class).invoke(object2, crateLoc.world);
                if (object3 == null) continue;
                try {
                    Boolean bl;
                    object = object3.getClass().getMethod("isChunkLoaded", Integer.TYPE, Integer.TYPE).invoke(object3, crateLoc.x >> 4, crateLoc.z >> 4);
                    if (object instanceof Boolean && !(bl = (Boolean)object).booleanValue()) {
                        continue;
                    }
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
                object = object3.getClass().getMethod("getBlockAt", Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(object3, crateLoc.x, crateLoc.y, crateLoc.z);
                FancyCrateSystem.particlesAtBlock(object, crateLoc.type, false);
            }
            catch (Throwable throwable) {}
        }
    }

    private static void particlesAtBlock(Object object, String stringArray, boolean bl) {
        try {
            String[] stringArray2;
            String[] stringArray3;
            int n;
            Object object2 = object.getClass().getMethod("getWorld", new Class[0]).invoke(object, new Object[0]);
            Object object3 = object.getClass().getMethod("getLocation", new Class[0]).invoke(object, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.Location", true, plugin.getClass().getClassLoader());
            clazz.getMethod("add", Double.TYPE, Double.TYPE, Double.TYPE).invoke(object3, 0.5, 1.15, 0.5);
            if (bl) {
                n = 28;
            } else {
                switch (stringArray) {
                    case "end": {
                        n = 6;
                        break;
                    }
                    case "epic": {
                        n = 4;
                        break;
                    }
                    case "rare": {
                        n = 3;
                        break;
                    }
                    default: {
                        n = 2;
                    }
                }
            }
            int n2 = n;
            switch (stringArray) {
                case "rare": {
                    String[] stringArray4 = new String[2];
                    stringArray4[0] = "SOUL_FIRE_FLAME";
                    stringArray3 = stringArray4;
                    stringArray4[1] = "ENCHANT";
                    break;
                }
                case "epic": {
                    String[] stringArray5 = new String[2];
                    stringArray5[0] = "PORTAL";
                    stringArray3 = stringArray5;
                    stringArray5[1] = "WITCH";
                    break;
                }
                case "end": {
                    String[] stringArray6 = new String[3];
                    stringArray6[0] = "END_ROD";
                    stringArray6[1] = "PORTAL";
                    stringArray3 = stringArray6;
                    stringArray6[2] = "DRAGON_BREATH";
                    break;
                }
                default: {
                    String[] stringArray7 = new String[2];
                    stringArray7[0] = "HAPPY_VILLAGER";
                    stringArray3 = stringArray7;
                    stringArray7[1] = "WAX_ON";
                }
            }
            for (String string : stringArray2 = stringArray3) {
                FancyCrateSystem.spawnParticle(object2, object3, string, n2);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void spawnParticle(Object object, Object object2, String string, int n) {
        try {
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.Particle", true, classLoader);
            Object object3 = FancyCrateSystem.enumOrField(clazz, string);
            if (object3 == null) {
                return;
            }
            Class<?> clazz2 = Class.forName("org.bukkit.Location", true, classLoader);
            try {
                object.getClass().getMethod("spawnParticle", clazz, clazz2, Integer.TYPE, Double.TYPE, Double.TYPE, Double.TYPE, Double.TYPE).invoke(object, object3, object2, n, 0.28, 0.38, 0.28, 0.02);
            }
            catch (NoSuchMethodException noSuchMethodException) {
                double d = ((Number)clazz2.getMethod("getX", new Class[0]).invoke(object2, new Object[0])).doubleValue();
                double d2 = ((Number)clazz2.getMethod("getY", new Class[0]).invoke(object2, new Object[0])).doubleValue();
                double d3 = ((Number)clazz2.getMethod("getZ", new Class[0]).invoke(object2, new Object[0])).doubleValue();
                object.getClass().getMethod("spawnParticle", clazz, Double.TYPE, Double.TYPE, Double.TYPE, Integer.TYPE, Double.TYPE, Double.TYPE, Double.TYPE, Double.TYPE).invoke(object, object3, d, d2, d3, n, 0.28, 0.38, 0.28, 0.02);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void celebratePlayer(Object object, String string) {
        try {
            Object object2 = object.getClass().getMethod("getLocation", new Class[0]).invoke(object, new Object[0]);
            Object object3 = object.getClass().getMethod("getWorld", new Class[0]).invoke(object, new Object[0]);
            String string2 = string.equals("end") ? "END_ROD" : (string.equals("epic") ? "WITCH" : (string.equals("rare") ? "ENCHANT" : "HAPPY_VILLAGER"));
            FancyCrateSystem.spawnParticle(object3, object2, string2, string.equals("end") ? 80 : 45);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static boolean delegate(Object object, Object object2, Object object3, String string, String[] stringArray) {
        try {
            Boolean bl;
            Method method = FancyCrateSystem.findMethod(object.getClass(), "onCommand", 4);
            if (method == null) {
                return true;
            }
            method.setAccessible(true);
            Object object4 = method.invoke(object, object2, object3, string, stringArray);
            return !(object4 instanceof Boolean) || (bl = (Boolean)object4) != false;
        }
        catch (Throwable throwable) {
            FancyCrateSystem.send(object2, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7cCrate command ging mis: " + throwable.getClass().getSimpleName());
            return true;
        }
    }

    private static Object manager() {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ExtraBootstrap", true, plugin.getClass().getClassLoader());
            Field field = clazz.getDeclaredField("crateManager");
            field.setAccessible(true);
            return field.get(null);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object crateType(String string) {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.CrateManager$CrateType", true, plugin.getClass().getClassLoader());
            Method method = clazz.getDeclaredMethod("parse", String.class);
            method.setAccessible(true);
            return method.invoke(null, string);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static String rewardTitle(Object object) {
        try {
            Method method = object.getClass().getDeclaredMethod("title", new Class[0]);
            method.setAccessible(true);
            return String.valueOf(method.invoke(object, new Object[0]));
        }
        catch (Throwable throwable) {
            return "\u00a76Mystery Reward";
        }
    }

    private static void rewardGrant(Object object) throws Throwable {
        Method method = object.getClass().getDeclaredMethod("grant", new Class[0]);
        method.setAccessible(true);
        method.invoke(object, new Object[0]);
    }

    private static String[] previewPool(String string) {
        return CratePreview151.previewPool(string);
    }

    private static String randomPreview(String string) {
        String[] stringArray = FancyCrateSystem.previewPool(string);
        return stringArray[RNG.nextInt(stringArray.length)];
    }

    private static String iconFor(String string) {
        String string2 = string.toLowerCase(Locale.ROOT);
        if (string2.contains("end sword")) {
            return "NETHERITE_SWORD";
        }
        if (string2.contains("end pickaxe")) {
            return "NETHERITE_PICKAXE";
        }
        if (string2.contains("end axe")) {
            return "NETHERITE_AXE";
        }
        if (string2.contains("end shovel")) {
            return "NETHERITE_SHOVEL";
        }
        if (string2.contains("end hoe")) {
            return "NETHERITE_HOE";
        }
        if (string2.contains("end bow")) {
            return "BOW";
        }
        if (string2.contains("end helmet")) {
            return "NETHERITE_HELMET";
        }
        if (string2.contains("end chestplate") || string2.contains("complete end armor")) {
            return "NETHERITE_CHESTPLATE";
        }
        if (string2.contains("end leggings")) {
            return "NETHERITE_LEGGINGS";
        }
        if (string2.contains("end boots")) {
            return "NETHERITE_BOOTS";
        }
        if (string2.contains("diamond sword")) {
            return "DIAMOND_SWORD";
        }
        if (string2.contains("diamond axe")) {
            return "DIAMOND_AXE";
        }
        if (string2.contains("diamond helmet")) {
            return "DIAMOND_HELMET";
        }
        if (string2.contains("diamonds")) {
            return "DIAMOND";
        }
        if (string2.contains("iron sword")) {
            return "IRON_SWORD";
        }
        if (string2.contains("iron helmet")) {
            return "IRON_HELMET";
        }
        if (string2.contains("iron boots")) {
            return "IRON_BOOTS";
        }
        if (string2.contains("iron leggings")) {
            return "IRON_LEGGINGS";
        }
        if (string2.contains("iron")) {
            return "IRON_INGOT";
        }
        if (string2.contains("gold helmet")) {
            return "GOLDEN_HELMET";
        }
        if (string2.contains("enchanted golden apple")) {
            return "ENCHANTED_GOLDEN_APPLE";
        }
        if (string2.contains("golden apple")) {
            return "GOLDEN_APPLE";
        }
        if (string2.contains("gold")) {
            return "GOLD_INGOT";
        }
        if (string2.contains("brood") || string2.contains("bread")) {
            return "BREAD";
        }
        if (string2.contains("hout") || string2.contains("wood")) {
            return "OAK_LOG";
        }
        if (string2.contains("stick")) {
            return "STICK";
        }
        if (string2.contains("elytra")) {
            return "ELYTRA";
        }
        if (string2.contains("ender pearl")) {
            return "ENDER_PEARL";
        }
        if (string2.contains("shulker")) {
            return "SHULKER_BOX";
        }
        if (string2.contains("totem")) {
            return "TOTEM_OF_UNDYING";
        }
        if (string2.contains("netherite ingot")) {
            return "NETHERITE_INGOT";
        }
        if (string2.contains("beacon")) {
            return "BEACON";
        }
        if (string2.contains("dragon egg")) {
            return "DRAGON_EGG";
        }
        if (string2.contains("xp bottle")) {
            return "EXPERIENCE_BOTTLE";
        }
        if (string2.contains("crate key")) {
            return "TRIPWIRE_HOOK";
        }
        if (string2.contains("fly")) {
            return "FEATHER";
        }
        if (string2.contains("home")) {
            return "RESPAWN_ANCHOR";
        }
        if (string2.contains("rank")) {
            return "NAME_TAG";
        }
        if (string2.contains("pet")) {
            return "ALLAY_SPAWN_EGG";
        }
        if (string2.contains("wings")) {
            return "ELYTRA";
        }
        if (string2.contains("trail") || string2.contains("particle")) {
            return "FIREWORK_STAR";
        }
        if (string2.contains("titel") || string2.contains("prefix") || string2.contains("voucher")) {
            return "PAPER";
        }
        return "NETHER_STAR";
    }

    private static String pane(String string) {
        return switch (string) {
            case "rare" -> "LIGHT_BLUE_STAINED_GLASS_PANE";
            case "epic" -> "MAGENTA_STAINED_GLASS_PANE";
            case "end" -> "PURPLE_STAINED_GLASS_PANE";
            default -> "ORANGE_STAINED_GLASS_PANE";
        };
    }

    private static String keyMaterial(String string) {
        return switch (string) {
            case "rare" -> "HEART_OF_THE_SEA";
            case "epic" -> "AMETHYST_SHARD";
            case "end" -> "ECHO_SHARD";
            default -> "TRIPWIRE_HOOK";
        };
    }

    private static String color(String string) {
        return switch (string) {
            case "rare" -> "\u00a7b";
            case "epic" -> "\u00a7d";
            case "end" -> "\u00a75";
            default -> "\u00a76";
        };
    }

    private static String tierName(String string) {
        return switch (string) {
            case "rare" -> "\u00a7b\u00a7lRare Crate";
            case "epic" -> "\u00a7d\u00a7lEpic Crate";
            case "end" -> "\u00a75\u00a7lEnd Crate";
            default -> "\u00a76\u00a7lCommon Crate";
        };
    }

    private static String tierTitle(String string) {
        return switch (string) {
            case "rare" -> "\u00a7b\u00a7l\u2605 RARE CRATE \u2605";
            case "epic" -> "\u00a7d\u00a7l\u2605 EPIC CRATE \u2605";
            case "end" -> "\u00a75\u00a7l\u2605 \u00a7dEND CRATE \u00a75\u2605";
            default -> "\u00a76\u00a7l\u2605 COMMON CRATE \u2605";
        };
    }

    private static String rollTitle(String string) {
        return FancyCrateSystem.tierTitle(string) + " \u00a78\u2022 \u00a7fCRATE ROLL";
    }

    private static String openSound(String string) {
        return switch (string) {
            case "rare" -> "block.amethyst_block.chime";
            case "epic" -> "block.ender_chest.open";
            case "end" -> "entity.ender_dragon.growl";
            default -> "block.chest.open";
        };
    }

    private static String previewSound(String string) {
        return string.equals("end") ? "block.respawn_anchor.charge" : (string.equals("epic") ? "block.amethyst_block.resonate" : "ui.button.click");
    }

    private static String keyAllSound(String string) {
        return string.equals("end") ? "ui.toast.challenge_complete" : (string.equals("epic") ? "entity.player.levelup" : "entity.experience_orb.pickup");
    }

    private static String normalize(String string) {
        return CratePreview151.normalize(string);
    }

    private static int parseAmount(String string) {
        try {
            return Integer.parseInt(string);
        }
        catch (Exception exception) {
            return -1;
        }
    }

    private static boolean hasAdmin(Object object) {
        try {
            Method method = object.getClass().getMethod("hasPermission", String.class);
            if (Boolean.TRUE.equals(method.invoke(object, "onzesmp.crates.admin"))) {
                return true;
            }
            if (Boolean.TRUE.equals(method.invoke(object, "onzesmp.admin"))) {
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            return Boolean.TRUE.equals(object.getClass().getMethod("isOp", new Class[0]).invoke(object, new Object[0]));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean isPlayer(Object object) {
        try {
            return Class.forName("org.bukkit.entity.Player", true, plugin.getClass().getClassLoader()).isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static Collection<?> onlinePlayers() {
        try {
            Collection collection;
            Object object = plugin.getClass().getMethod("getServer", new Class[0]).invoke(plugin, new Object[0]);
            Object object2 = object.getClass().getMethod("getOnlinePlayers", new Class[0]).invoke(object, new Object[0]);
            if (object2 instanceof Collection) {
                Collection collection2 = (Collection)object2;
                collection = collection2;
            } else {
                collection = List.of();
            }
            return collection;
        }
        catch (Throwable throwable) {
            return List.of();
        }
    }

    private static void broadcast(String string) {
        for (Object obj : FancyCrateSystem.onlinePlayers()) {
            FancyCrateSystem.send(obj, string);
        }
        try {
            Object object = plugin.getClass().getMethod("getLogger", new Class[0]).invoke(plugin, new Object[0]);
            object.getClass().getMethod("info", String.class).invoke(object, FancyCrateSystem.strip(string));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = object.getClass().getMethod("getLocation", new Class[0]).invoke(object, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.Location", true, plugin.getClass().getClassLoader());
            object.getClass().getMethod("playSound", clazz, String.class, Float.TYPE, Float.TYPE).invoke(object, object2, string, Float.valueOf(f), Float.valueOf(f2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void sendTitle(Object object, String string, String string2, int n, int n2, int n3) {
        try {
            object.getClass().getMethod("sendTitle", String.class, String.class, Integer.TYPE, Integer.TYPE, Integer.TYPE).invoke(object, string, string2, n, n2, n3);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            object.getClass().getMethod("sendMessage", String.class).invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static String nameOf(Object object) {
        try {
            return String.valueOf(object.getClass().getMethod("getName", new Class[0]).invoke(object, new Object[0]));
        }
        catch (Throwable throwable) {
            return "Console";
        }
    }

    private static String uuidOf(Object object) {
        try {
            return String.valueOf(object.getClass().getMethod("getUniqueId", new Class[0]).invoke(object, new Object[0]));
        }
        catch (Throwable throwable) {
            return String.valueOf(System.identityHashCode(object));
        }
    }

    private static Method findMethod(Class<?> clazz, String string, int n) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            for (Method method : clazz2.getDeclaredMethods()) {
                if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
                return method;
            }
        }
        return null;
    }

    private static Object enumConstant(Class<?> clazz, String string) {
        try {
            Enum enum_ = Enum.valueOf(clazz.asSubclass(Enum.class), string);
            return enum_;
        }
        catch (Throwable throwable) {
            try {
                return clazz.getField(string).get(null);
            }
            catch (Throwable throwable2) {
                return null;
            }
        }
    }

    private static Object enumOrField(Class<?> clazz, String string) {
        return FancyCrateSystem.enumConstant(clazz, string);
    }

    private static void scheduleLater(Runnable runnable, long l) {
        try {
            Object object = plugin.getClass().getMethod("getServer", new Class[0]).invoke(plugin, new Object[0]);
            Object object2 = object.getClass().getMethod("getScheduler", new Class[0]).invoke(object, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.plugin.Plugin", true, plugin.getClass().getClassLoader());
            object2.getClass().getMethod("runTaskLater", clazz, Runnable.class, Long.TYPE).invoke(object2, plugin, runnable, l);
        }
        catch (Throwable throwable) {
            FancyCrateSystem.log("Scheduler later fout: " + FancyCrateSystem.shortErr(throwable));
        }
    }

    private static void scheduleRepeating(Runnable runnable, long l, long l2) {
        try {
            Object object = plugin.getClass().getMethod("getServer", new Class[0]).invoke(plugin, new Object[0]);
            Object object2 = object.getClass().getMethod("getScheduler", new Class[0]).invoke(object, new Object[0]);
            Class<?> clazz = Class.forName("org.bukkit.plugin.Plugin", true, plugin.getClass().getClassLoader());
            object2.getClass().getMethod("runTaskTimer", clazz, Runnable.class, Long.TYPE, Long.TYPE).invoke(object2, plugin, runnable, l, l2);
        }
        catch (Throwable throwable) {
            FancyCrateSystem.log("Scheduler repeating fout: " + FancyCrateSystem.shortErr(throwable));
        }
    }

    private static List<String> filter(List<String> list, String string) {
        String string2 = string == null ? "" : string.toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string3 : list) {
            if (!string3.startsWith(string2)) continue;
            arrayList.add(string3);
        }
        return arrayList;
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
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

    private static String shortErr(Throwable throwable) {
        InvocationTargetException invocationTargetException;
        Throwable throwable2 = throwable instanceof InvocationTargetException && (invocationTargetException = (InvocationTargetException)throwable).getCause() != null ? invocationTargetException.getCause() : throwable;
        return throwable2.getClass().getSimpleName() + (String)(throwable2.getMessage() == null ? "" : ": " + throwable2.getMessage());
    }

    private static void log(String string) {
        try {
            Object object = plugin.getClass().getMethod("getLogger", new Class[0]).invoke(plugin, new Object[0]);
            object.getClass().getMethod("info", String.class).invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        listenerKeepAlive = new ArrayList<Object>();
        executorKeepAlive = new ArrayList<Object>();
        activeRolls = ConcurrentHashMap.newKeySet();
        crateLocs = List.of();
        RNG = new Random();
    }

    @FunctionalInterface
    private static interface EventHandler {
        public void handle(Object var1) throws Throwable;
    }

    private record CrateLoc(String world, int x, int y, int z, String type) {
    }
}

