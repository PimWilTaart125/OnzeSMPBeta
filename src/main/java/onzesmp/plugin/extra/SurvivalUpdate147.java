/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.invoke.CallSite;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import onzesmp.plugin.extra.ChoiceCrateSystem148;
import onzesmp.plugin.extra.ReleaseSystems160;
import onzesmp.plugin.extra.SafeInvoke162;
import onzesmp.plugin.extra.SpecialCrateLabels149;
import onzesmp.feature.settings.Community196;
import onzesmp.plugin.update.Theme196;

public final class SurvivalUpdate147 {
    private static final String PREFIX = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77";
    private static final ZoneId ZONE = ZoneId.of("Europe/Amsterdam");
    private static final List<Object> KEEP = new ArrayList<Object>();
    private static final Random RANDOM = new Random();
    private static final Map<String, TpaView> TPA_VIEWS = new ConcurrentHashMap<String, TpaView>();
    private static final Map<String, HereRequest> HERE = new ConcurrentHashMap<String, HereRequest>();
    private static final Map<String, String> SPECIAL_CRATES = new ConcurrentHashMap<String, String>();
    private static final Map<String, RollSession> ROLLS = new ConcurrentHashMap<String, RollSession>();
    private static Object plugin;
    private static Object oldTpaExec;
    private static Object oldTpaTab;
    private static Object oldAcceptExec;
    private static Object oldDenyExec;
    private static Object oldCreateExec;
    private static Object oldCreateTab;
    private static Object oldKeyAllExec;
    private static Object oldKeyAllTab;
    private static Object oldDeleteExec;
    private static File crateFile;
    private static File rewardFile;
    private static Properties rewards;
    private static boolean initialized;

    private SurvivalUpdate147() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        try {
            SurvivalUpdate147.loadData();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Data laden mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookTpa();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("TPA GUI hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookTpAcceptDeny();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("TP accept/deny hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookTpHere();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("TPAHERE hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookCrateCreate();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Daily/Weekly cratecreate hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookKeyAll();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Daily/Weekly keyall hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookCrateDelete();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Daily/Weekly cratedelete hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.hookSurvivalCommands();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Survival commands hook mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        try {
            SurvivalUpdate147.registerEvent("org.bukkit.event.inventory.InventoryClickEvent", SurvivalUpdate147::onInventoryClick);
            SurvivalUpdate147.registerEvent("org.bukkit.event.inventory.InventoryDragEvent", SurvivalUpdate147::onInventoryDrag);
            SurvivalUpdate147.registerEvent("org.bukkit.event.player.PlayerJoinEvent", SurvivalUpdate147::onJoin);
            SurvivalUpdate147.registerEvent("org.bukkit.event.player.PlayerInteractEvent", SurvivalUpdate147::onInteract);
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Events registreren mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
        SurvivalUpdate147.log("1.13.41 release polish + TPA + Daily/Weekly Crates geladen.", false);
    }

    private static void hookTpa() throws Throwable {
        Object object = SurvivalUpdate147.getCommand("tpa");
        if (object == null) {
            return;
        }
        oldTpaExec = SurvivalUpdate147.call0(object, "getExecutor");
        oldTpaTab = SurvivalUpdate147.call0(object, "getTabCompleter");
        SurvivalUpdate147.setExecutor(object, SurvivalUpdate147.proxyCommand((string, objectArray) -> {
            if (string.equals("onCommand")) {
                Object sender = objectArray[0];
                String[] stringArray = (String[])objectArray[3];
                if (!SurvivalUpdate147.isPlayer(sender)) {
                    SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik dit command in-game.");
                    return Boolean.TRUE;
                }
                if (SurvivalUpdate147.isJailed(sender)) {
                    SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe kunt TPA niet gebruiken terwijl je in jail zit.");
                    return Boolean.TRUE;
                }
                if (stringArray.length == 0 || stringArray.length == 1 && stringArray[0].equalsIgnoreCase("gui")) {
                    SurvivalUpdate147.openSelect(sender, "TPA", 0);
                    return Boolean.TRUE;
                }
                if (stringArray.length == 1) {
                    Object object2 = SurvivalUpdate147.findPlayer(stringArray[0]);
                    if (object2 == null) {
                        SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cSpeler niet gevonden.");
                        return Boolean.TRUE;
                    }
                    SurvivalUpdate147.openConfirm(sender, "TPA", object2, 0);
                    return Boolean.TRUE;
                }
                SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik \u00a7b/tpa [speler]\u00a77.");
                return Boolean.TRUE;
            }
            if (string.equals("onTabComplete")) {
                return SurvivalUpdate147.playerTabs((String[])objectArray[3], true);
            }
            return null;
        }, true));
    }

    private static void hookTpHere() throws Throwable {
        Object object = SurvivalUpdate147.getCommand("tpahere");
        if (object == null) {
            return;
        }
        SurvivalUpdate147.setExecutor(object, SurvivalUpdate147.proxyCommand((string, objectArray) -> {
            if (string.equals("onCommand")) {
                Object sender = objectArray[0];
                String[] stringArray = (String[])objectArray[3];
                if (!SurvivalUpdate147.isPlayer(sender)) {
                    SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik dit command in-game.");
                    return Boolean.TRUE;
                }
                if (SurvivalUpdate147.isJailed(sender)) {
                    SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe kunt TPAHERE niet gebruiken terwijl je in jail zit.");
                    return Boolean.TRUE;
                }
                if (stringArray.length == 0 || stringArray.length == 1 && stringArray[0].equalsIgnoreCase("gui")) {
                    SurvivalUpdate147.openSelect(sender, "HERE", 0);
                    return Boolean.TRUE;
                }
                if (stringArray.length == 1) {
                    Object object2 = SurvivalUpdate147.findPlayer(stringArray[0]);
                    if (object2 == null) {
                        SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cSpeler niet gevonden.");
                        return Boolean.TRUE;
                    }
                    SurvivalUpdate147.openConfirm(sender, "HERE", object2, 0);
                    return Boolean.TRUE;
                }
                SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik \u00a7b/tpahere [speler]\u00a77.");
                return Boolean.TRUE;
            }
            if (string.equals("onTabComplete")) {
                return SurvivalUpdate147.playerTabs((String[])objectArray[3], true);
            }
            return null;
        }, true));
    }

    private static void hookTpAcceptDeny() throws Throwable {
        Object object = SurvivalUpdate147.getCommand("tpaccept");
        Object object2 = SurvivalUpdate147.getCommand("tpdeny");
        if (object != null) {
            oldAcceptExec = SurvivalUpdate147.call0(object, "getExecutor");
            SurvivalUpdate147.setExecutor(object, SurvivalUpdate147.proxyCommand((string, objectArray) -> {
                String string2;
                HereRequest hereRequest;
                if (string.equals("onCommand") && SurvivalUpdate147.isPlayer(objectArray[0]) && (hereRequest = HERE.get(string2 = SurvivalUpdate147.uuid(objectArray[0]))) != null && hereRequest.expiresAt >= System.currentTimeMillis()) {
                    HERE.remove(string2);
                    SurvivalUpdate147.acceptHere(objectArray[0], hereRequest);
                    return Boolean.TRUE;
                }
                return SurvivalUpdate147.delegate(oldAcceptExec, string, objectArray, Boolean.TRUE);
            }, false));
        }
        if (object2 != null) {
            oldDenyExec = SurvivalUpdate147.call0(object2, "getExecutor");
            SurvivalUpdate147.setExecutor(object2, SurvivalUpdate147.proxyCommand((string, objectArray) -> {
                String string2;
                HereRequest hereRequest;
                if (string.equals("onCommand") && SurvivalUpdate147.isPlayer(objectArray[0]) && (hereRequest = HERE.remove(string2 = SurvivalUpdate147.uuid(objectArray[0]))) != null && hereRequest.expiresAt >= System.currentTimeMillis()) {
                    Object sender = SurvivalUpdate147.findPlayerByUuid(hereRequest.sender);
                    SurvivalUpdate147.send(objectArray[0], "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cTPAHERE-verzoek geweigerd.");
                    if (sender != null) {
                        SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7c" + SurvivalUpdate147.name(objectArray[0]) + " heeft je TPAHERE-verzoek geweigerd.");
                    }
                    return Boolean.TRUE;
                }
                return SurvivalUpdate147.delegate(oldDenyExec, string, objectArray, Boolean.TRUE);
            }, false));
        }
    }

    private static void acceptHere(Object object, HereRequest hereRequest) throws Throwable {
        Object object2 = SurvivalUpdate147.findPlayerByUuid(hereRequest.sender);
        if (object2 == null) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDe speler is niet meer online.");
            return;
        }
        if (SurvivalUpdate147.isJailed(object) || SurvivalUpdate147.isJailed(object2)) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cTeleporteren kan niet terwijl iemand in jail zit.");
            return;
        }
        try {
            Object object3 = SurvivalUpdate147.field(plugin, "tpaManager");
            Object object4 = SurvivalUpdate147.field(object3, "backManager");
            if (object4 != null) {
                SurvivalUpdate147.callCompatible(object4, "remember", object);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        SurvivalUpdate147.callCompatible(object, "teleport", SurvivalUpdate147.call0(object2, "getLocation"));
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aJe bent naar \u00a7f" + SurvivalUpdate147.name(object2) + " \u00a7agetelporteerd.");
        SurvivalUpdate147.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7a" + SurvivalUpdate147.name(object) + " \u00a7ais naar jou geteleporteerd.");
        SurvivalUpdate147.play(object, "entity.enderman.teleport", 0.8f, 1.15f);
        SurvivalUpdate147.play(object2, "entity.enderman.teleport", 0.8f, 1.15f);
    }

    private static void openSelect(Object object, String string, int n) throws Throwable {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (Object obj : SurvivalUpdate147.onlinePlayers()) {
            if (SurvivalUpdate147.uuid(obj).equals(SurvivalUpdate147.uuid(object))) continue;
            arrayList.add(obj);
        }
        arrayList.sort(Comparator.comparing(SurvivalUpdate147::name, String.CASE_INSENSITIVE_ORDER));
        int n2 = 28;
        int n3 = Math.max(0, (arrayList.size() - 1) / n2);
        n = Math.max(0, Math.min(n, n3));
        String string2 = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f" + (string.equals("TPA") ? "TPA" : "TPAHERE");
        Object object2 = SurvivalUpdate147.createInventory(54, string2);
        SurvivalUpdate147.fillBorder(object2, "LIGHT_BLUE_STAINED_GLASS_PANE", "\u00a7b");
        SurvivalUpdate147.setItem(object2, 4, SurvivalUpdate147.item(string.equals("TPA") ? "ENDER_PEARL" : "LEAD", "\u00a7b\u00a7l" + (string.equals("TPA") ? "TPA" : "TPAHERE"), Arrays.asList("\u00a77Kies een speler.", string.equals("TPA") ? "\u00a77Daarna bevestig je dat jij naar die speler gaat." : "\u00a77Daarna bevestig je dat die speler naar jou komt.")));
        int[] nArray = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        int n4 = n * n2;
        for (int i = 0; i < nArray.length && n4 + i < arrayList.size(); ++i) {
            Object e = arrayList.get(n4 + i);
            int n5 = nArray[i];
            SurvivalUpdate147.setItem(object2, n5, SurvivalUpdate147.playerHead(e, "\u00a7b\u00a7l" + SurvivalUpdate147.name(e), Arrays.asList("\u00a77Klik om te selecteren.", "", "\u00a7b\u279c Klik")));
            hashMap.put(n5, SurvivalUpdate147.uuid(e));
        }
        if (n > 0) {
            SurvivalUpdate147.setItem(object2, 45, SurvivalUpdate147.item("ARROW", "\u00a7bVorige pagina", Collections.singletonList("\u00a77Pagina " + n + " / " + (n3 + 1))));
        }
        if (n < n3) {
            SurvivalUpdate147.setItem(object2, 53, SurvivalUpdate147.item("ARROW", "\u00a7bVolgende pagina", Collections.singletonList("\u00a77Pagina " + (n + 2) + " / " + (n3 + 1))));
        }
        if (arrayList.isEmpty()) {
            SurvivalUpdate147.setItem(object2, 22, SurvivalUpdate147.item("BARRIER", "\u00a7cNiemand online", Collections.singletonList("\u00a77Er zijn geen andere spelers online.")));
        }
        TPA_VIEWS.put(SurvivalUpdate147.uuid(object), new TpaView(string, null, n, hashMap));
        SurvivalUpdate147.openInventory(object, object2);
        SurvivalUpdate147.play(object, "ui.button.click", 0.7f, 1.25f);
    }

    private static void openConfirm(Object object, String string, Object object2, int n) throws Throwable {
        if (SurvivalUpdate147.uuid(object).equals(SurvivalUpdate147.uuid(object2))) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe kunt dit niet met jezelf doen.");
            return;
        }
        Object object3 = SurvivalUpdate147.createInventory(27, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fBevestigen");
        for (int i = 0; i < 27; ++i) {
            SurvivalUpdate147.setItem(object3, i, SurvivalUpdate147.item(i % 2 == 0 ? "LIGHT_BLUE_STAINED_GLASS_PANE" : "BLUE_STAINED_GLASS_PANE", "\u00a7b", Collections.emptyList()));
        }
        String string2 = string.equals("TPA") ? "\u00a7fWeet je zeker dat je naar \u00a7b" + SurvivalUpdate147.name(object2) + " \u00a7fwilt TPA'en?" : "\u00a7fWeet je zeker dat je \u00a7b" + SurvivalUpdate147.name(object2) + " \u00a7fnaar jou wilt laten komen?";
        SurvivalUpdate147.setItem(object3, 4, SurvivalUpdate147.item("NETHER_STAR", "\u00a7b\u00a7lOnzeSMP Bevestiging", Arrays.asList(string2, "\u00a77Controleer dit voordat je verstuurt.")));
        SurvivalUpdate147.setItem(object3, 13, SurvivalUpdate147.playerHead(object2, "\u00a7f\u00a7l" + SurvivalUpdate147.name(object2), Arrays.asList(string2, "")));
        SurvivalUpdate147.setItem(object3, 11, SurvivalUpdate147.item("LIME_CONCRETE", "\u00a7a\u00a7lJA, VERSTUREN", Arrays.asList(string2, "", "\u00a7aKlik om te bevestigen.")));
        SurvivalUpdate147.setItem(object3, 15, SurvivalUpdate147.item("RED_CONCRETE", "\u00a7c\u00a7lNEE, TERUG", Arrays.asList("\u00a77Annuleer en ga terug.", "", "\u00a7cKlik om terug te gaan.")));
        TPA_VIEWS.put(SurvivalUpdate147.uuid(object), new TpaView(string, SurvivalUpdate147.uuid(object2), n, new HashMap<Integer, String>()));
        SurvivalUpdate147.openInventory(object, object3);
        SurvivalUpdate147.play(object, "ui.button.click", 0.7f, 1.35f);
    }

    private static void confirmTpa(Object object, TpaView tpaView) throws Throwable {
        Object object2 = SurvivalUpdate147.findPlayerByUuid(tpaView.target);
        if (object2 == null) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDie speler is niet meer online.");
            return;
        }
        SurvivalUpdate147.call0(object, "closeInventory");
        if (tpaView.mode.equals("TPA")) {
            Object object3 = SurvivalUpdate147.field(plugin, "tpaManager");
            SurvivalUpdate147.callCompatible(object3, "request", object, object2);
        } else {
            if (SurvivalUpdate147.isJailed(object2)) {
                SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDie speler zit in jail.");
                return;
            }
            if (!Community196.hereEnabled(object2)) {
                SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7c" + SurvivalUpdate147.name(object2) + " accepteert geen TPAHere-verzoeken.");
                return;
            }
            HereRequest hereRequest = new HereRequest(SurvivalUpdate147.uuid(object), System.currentTimeMillis() + 60000L);
            HERE.put(SurvivalUpdate147.uuid(object2), hereRequest);
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aTPAHERE-verzoek gestuurd naar \u00a7f" + SurvivalUpdate147.name(object2) + "\u00a7a.");
            SurvivalUpdate147.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7b" + SurvivalUpdate147.name(object) + " \u00a77wil dat jij naar hen toe teleporteert.");
            SurvivalUpdate147.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik \u00a7a/tpaccept \u00a77of \u00a7c/tpdeny\u00a77. Verloopt over 60 seconden.");
            SurvivalUpdate147.schedule(() -> {
                HereRequest hereRequest2 = HERE.get(SurvivalUpdate147.uuid(object2));
                if (hereRequest2 == hereRequest) {
                    HERE.remove(SurvivalUpdate147.uuid(object2));
                    try {
                        SurvivalUpdate147.send(object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cHet TPAHERE-verzoek is verlopen.");
                        Object sender = SurvivalUpdate147.findPlayerByUuid(hereRequest.sender);
                        if (sender != null) {
                            SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe TPAHERE-verzoek is verlopen.");
                        }
                    }
                    catch (Throwable throwable) {
                        // empty catch block
                    }
                }
            }, 1200L);
        }
    }

    private static boolean tpaEnabled(Object object) {
        try {
            Object object2 = SurvivalUpdate147.field(plugin, "playerDataManager");
            Object object3 = SurvivalUpdate147.callCompatible(object2, "isTpaEnabled", UUID.fromString(SurvivalUpdate147.uuid(object)));
            return Boolean.TRUE.equals(object3);
        }
        catch (Throwable throwable) {
            return true;
        }
    }

    private static boolean isJailed(Object object) {
        try {
            Object object2 = SurvivalUpdate147.field(plugin, "jailManager");
            return object2 != null && Boolean.TRUE.equals(SurvivalUpdate147.callCompatible(object2, "isJailed", UUID.fromString(SurvivalUpdate147.uuid(object))));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void hookCrateCreate() throws Throwable {
        Object object = SurvivalUpdate147.getCommand("createcrate");
        if (object == null) {
            return;
        }
        oldCreateExec = SurvivalUpdate147.call0(object, "getExecutor");
        oldCreateTab = SurvivalUpdate147.call0(object, "getTabCompleter");
        Object object2 = SurvivalUpdate147.proxyCommand((string, objectArray) -> {
            if (string.equals("onCommand")) {
                String[] stringArray = (String[])objectArray[3];
                if (stringArray.length > 0 && (stringArray[0].equalsIgnoreCase("daily") || stringArray[0].equalsIgnoreCase("weekly"))) {
                    Object sender = objectArray[0];
                    if (!SurvivalUpdate147.isPlayer(sender)) {
                        SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik dit in-game.");
                        return Boolean.TRUE;
                    }
                    if (!SurvivalUpdate147.hasPerm(object, "onzesmp.crates.admin")) {
                        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cGeen toegang.");
                        return Boolean.TRUE;
                    }
                    SurvivalUpdate147.createSpecialCrate(object, stringArray[0].toUpperCase(Locale.ROOT));
                    return Boolean.TRUE;
                }
                return SurvivalUpdate147.delegate(oldCreateExec, string, objectArray, Boolean.TRUE);
            }
            if (string.equals("onTabComplete")) {
                LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
                linkedHashSet.add("daily");
                linkedHashSet.add("weekly");
                Object sender = SurvivalUpdate147.delegate(oldCreateTab, string, objectArray, Collections.emptyList());
                if (sender instanceof Collection) {
                    for (Object e : (Collection)sender) {
                        linkedHashSet.add(String.valueOf(e));
                    }
                }
                return new ArrayList(linkedHashSet);
            }
            return null;
        }, true);
        SurvivalUpdate147.setExecutor(object, object2);
        SurvivalUpdate147.setTabCompleter(object, object2);
    }

    private static void hookKeyAll() throws Throwable {
        Object object = SurvivalUpdate147.getCommand("keyall");
        if (object == null) {
            return;
        }
        oldKeyAllExec = SurvivalUpdate147.call0(object, "getExecutor");
        oldKeyAllTab = SurvivalUpdate147.call0(object, "getTabCompleter");
        Object object2 = SurvivalUpdate147.proxyCommand((string, objectArray) -> {
            if (string.equals("onCommand")) {
                String[] stringArray = (String[])objectArray[3];
                if (stringArray.length > 0 && (stringArray[0].equalsIgnoreCase("daily") || stringArray[0].equalsIgnoreCase("weekly"))) {
                    Object sender = objectArray[0];
                    if (!SurvivalUpdate147.hasPerm(sender, "onzesmp.crates.admin")) {
                        SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cGeen toegang.");
                        return Boolean.TRUE;
                    }
                    int n = stringArray.length > 1 ? SurvivalUpdate147.parseInt(stringArray[1], 1) : 1;
                    n = Math.max(1, Math.min(64, n));
                    String string2 = stringArray[0].toUpperCase(Locale.ROOT);
                    for (Object obj : SurvivalUpdate147.onlinePlayers()) {
                        SurvivalUpdate147.giveSpecialKey(obj, string2, n);
                    }
                    SurvivalUpdate147.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7fIedereen kreeg \u00a7e" + n + "x \u00a7f" + SurvivalUpdate147.pretty(string2) + " Key\u00a7f!");
                    return Boolean.TRUE;
                }
                return SurvivalUpdate147.delegate(oldKeyAllExec, string, objectArray, Boolean.TRUE);
            }
            if (string.equals("onTabComplete")) {
                LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
                linkedHashSet.add("daily");
                linkedHashSet.add("weekly");
                Object sender = SurvivalUpdate147.delegate(oldKeyAllTab, string, objectArray, Collections.emptyList());
                if (sender instanceof Collection) {
                    for (Object e : (Collection)sender) {
                        linkedHashSet.add(String.valueOf(e));
                    }
                }
                return new ArrayList(linkedHashSet);
            }
            return null;
        }, true);
        SurvivalUpdate147.setExecutor(object, object2);
        SurvivalUpdate147.setTabCompleter(object, object2);
    }

    private static void hookCrateDelete() throws Throwable {
        Object object = SurvivalUpdate147.getCommand("cratedelete");
        if (object == null) {
            return;
        }
        oldDeleteExec = SurvivalUpdate147.call0(object, "getExecutor");
        SurvivalUpdate147.setExecutor(object, SurvivalUpdate147.proxyCommand((string, objectArray) -> {
            String string2;
            String string3;
            Object sender;
            Object block2;
            if (string.equals("onCommand") && SurvivalUpdate147.isPlayer(objectArray[0]) && (block2 = SurvivalUpdate147.callCompatible(sender = objectArray[0], "getTargetBlockExact", 7)) != null && (string3 = SPECIAL_CRATES.remove(string2 = SurvivalUpdate147.blockKey(block2))) != null) {
                SurvivalUpdate147.saveCrates();
                SpecialCrateLabels149.refreshSoon();
                SurvivalUpdate147.callCompatible(block2, "setType", SurvivalUpdate147.material("AIR"));
                SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7a" + SurvivalUpdate147.pretty(string3) + " Crate verwijderd.");
                return Boolean.TRUE;
            }
            return SurvivalUpdate147.delegate(oldDeleteExec, string, objectArray, Boolean.TRUE);
        }, false));
    }

    private static void createSpecialCrate(Object object, String string) throws Throwable {
        Object object2;
        Object object3 = SurvivalUpdate147.callCompatible(object, "getTargetBlockExact", 7);
        if (object3 == null) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cKijk naar een block binnen 7 blocks.");
            return;
        }
        String string2 = string.equals("DAILY") ? "BARREL" : "ENDER_CHEST";
        SurvivalUpdate147.callCompatible(object3, "setType", SurvivalUpdate147.material(string2));
        try {
            object2 = SurvivalUpdate147.cls("onzesmp.plugin.extra.FeatureUpgrade134");
            for (Method method : ((Class)object2).getDeclaredMethods()) {
                if (!method.getName().equals("orientBlockToPlayer") || method.getParameterCount() != 2) continue;
                method.setAccessible(true);
                method.invoke(null, object3, object);
                break;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        object2 = SurvivalUpdate147.blockKey(object3);
        SPECIAL_CRATES.put((String)object2, string);
        SurvivalUpdate147.saveCrates();
        SpecialCrateLabels149.refreshSoon();
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7a" + SurvivalUpdate147.pretty(string) + " Crate gemaakt. \u00a77Rechtsklik hem met een " + SurvivalUpdate147.pretty(string) + " Key.");
        SurvivalUpdate147.play(object, "block.beacon.activate", 0.8f, string.equals("DAILY") ? 1.3f : 0.8f);
    }

    private static void onInteract(Object object) {
        ReleaseSystems160.captureCrateInteraction(object);
        if (ChoiceCrateSystem148.interceptSpecial(object)) {
            return;
        }
        try {
            String string = String.valueOf(SurvivalUpdate147.call0(object, "getAction"));
            if (!string.equals("RIGHT_CLICK_BLOCK")) {
                return;
            }
            Object object2 = SurvivalUpdate147.call0(object, "getClickedBlock");
            if (object2 == null) {
                return;
            }
            String string2 = SPECIAL_CRATES.get(SurvivalUpdate147.blockKey(object2));
            if (string2 == null) {
                return;
            }
            SurvivalUpdate147.callCompatible(object, "setCancelled", Boolean.TRUE);
            Object object3 = SurvivalUpdate147.call0(object, "getPlayer");
            if (ROLLS.containsKey(SurvivalUpdate147.uuid(object3))) {
                SurvivalUpdate147.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe hebt al een crate-roll bezig.");
                return;
            }
            if (!SurvivalUpdate147.consumeSpecialKey(object3, string2)) {
                SurvivalUpdate147.send(object3, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe hebt een \u00a7f" + SurvivalUpdate147.pretty(string2) + " Key \u00a7cnodig.");
                SurvivalUpdate147.play(object3, "entity.villager.no", 0.8f, 1.0f);
                return;
            }
            SurvivalUpdate147.startRoll(object3, string2);
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Special crate interact error: " + SurvivalUpdate147.root(throwable), true);
        }
    }

    private static void startRoll(Object object, String string) throws Throwable {
        Reward reward = SurvivalUpdate147.rollReward(string);
        Object object2 = SurvivalUpdate147.createInventory(27, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7f" + SurvivalUpdate147.pretty(string) + " Crate");
        for (int i = 0; i < 27; ++i) {
            SurvivalUpdate147.setItem(object2, i, SurvivalUpdate147.item(i % 2 == 0 ? (string.equals("DAILY") ? "LIGHT_BLUE_STAINED_GLASS_PANE" : "ORANGE_STAINED_GLASS_PANE") : "BLACK_STAINED_GLASS_PANE", "\u00a78", Collections.emptyList()));
        }
        SurvivalUpdate147.setItem(object2, 4, SurvivalUpdate147.item(string.equals("DAILY") ? "CLOCK" : "NETHER_STAR", "\u00a7b\u00a7l" + SurvivalUpdate147.pretty(string) + " Crate", Arrays.asList("\u00a7fDe roulette draait... \u00a77Veel succes!", "\u00a77De middelste reward wint en wordt automatisch gegeven.")));
        RollSession rollSession = new RollSession(string, reward, object2);
        ROLLS.put(SurvivalUpdate147.uuid(object), rollSession);
        SurvivalUpdate147.openInventory(object, object2);
        SurvivalUpdate147.spin(object, rollSession, 0);
    }

    private static void spin(Object object, RollSession rollSession, int n) {
        ReleaseSystems160.cratePulse(object, rollSession.type, n);
        try {
            int[] nArray;
            if (!ROLLS.containsKey(SurvivalUpdate147.uuid(object))) {
                return;
            }
            for (int n2 : nArray = new int[]{10, 11, 12, 13, 14, 15, 16}) {
                Reward reward = SurvivalUpdate147.rollReward(rollSession.type);
                SurvivalUpdate147.setItem(rollSession.inv, n2, SurvivalUpdate147.rewardIcon(reward, false));
            }
            SurvivalUpdate147.play(object, "ui.button.click", 0.45f, 0.8f + (float)Math.min(n, 20) * 0.025f);
            if (n >= 24) {
                for (int n2 : nArray) {
                    SurvivalUpdate147.setItem(rollSession.inv, n2, SurvivalUpdate147.item("GRAY_STAINED_GLASS_PANE", "\u00a78", Collections.emptyList()));
                }
                SurvivalUpdate147.setItem(rollSession.inv, 13, SurvivalUpdate147.rewardIcon(rollSession.reward, true));
                SurvivalUpdate147.play(object, "ui.toast.challenge_complete", 1.0f, 1.1f);
                SurvivalUpdate147.giveReward(object, rollSession.reward);
                SurvivalUpdate147.broadcast("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f" + SurvivalUpdate147.name(object) + " \u00a77heeft in een \u00a7b" + SurvivalUpdate147.pretty(rollSession.type) + " Crate \u00a7feen \u00a7e" + rollSession.reward.display + " \u00a7fGewonnen!!!");
                ReleaseSystems160.onCrateWin(object, rollSession.type, rollSession.reward.display);
                ROLLS.remove(SurvivalUpdate147.uuid(object));
                return;
            }
            long l = n < 10 ? 2L : (n < 18 ? 3L : 5L);
            SurvivalUpdate147.schedule(() -> SurvivalUpdate147.spin(object, rollSession, n + 1), l);
        }
        catch (Throwable throwable) {
            ROLLS.remove(SurvivalUpdate147.uuid(object));
            SurvivalUpdate147.log("Crate roll error: " + SurvivalUpdate147.root(throwable), true);
        }
    }

    private static Reward rollReward(String string) {
        ArrayList<Reward> arrayList = new ArrayList<Reward>();
        if (string.equals("DAILY")) {
            arrayList.add(new Reward("16 Iron Ingots", "IRON_INGOT", 16, 0.0, 0L));
            arrayList.add(new Reward("8 Gold Ingots", "GOLD_INGOT", 8, 0.0, 0L));
            arrayList.add(new Reward("2 Diamonds", "DIAMOND", 2, 0.0, 0L));
            arrayList.add(new Reward("32 Redstone", "REDSTONE", 32, 0.0, 0L));
            arrayList.add(new Reward("32 Oak Logs", "OAK_LOG", 32, 0.0, 0L));
            arrayList.add(new Reward("32 Steak", "COOKED_BEEF", 32, 0.0, 0L));
            arrayList.add(new Reward("16 XP Bottles", "EXPERIENCE_BOTTLE", 16, 0.0, 0L));
            arrayList.add(new Reward("\u20ac500", "GOLD_INGOT", 0, 500.0, 0L));
            arrayList.add(new Reward("\u20ac750", "GOLD_INGOT", 0, 750.0, 0L));
            arrayList.add(new Reward("10 Gems", "AMETHYST_SHARD", 0, 0.0, 10L));
            arrayList.add(new Reward("32 Sugar Cane", "SUGAR_CANE", 32, 0.0, 0L));
        } else {
            arrayList.add(new Reward("6 Diamonds", "DIAMOND", 6, 0.0, 0L));
            arrayList.add(new Reward("24 Emeralds", "EMERALD", 24, 0.0, 0L));
            arrayList.add(new Reward("1 Netherite Scrap", "NETHERITE_SCRAP", 1, 0.0, 0L));
            arrayList.add(new Reward("2 Shulker Shells", "SHULKER_SHELL", 2, 0.0, 0L));
            arrayList.add(new Reward("32 XP Bottles", "EXPERIENCE_BOTTLE", 32, 0.0, 0L));
            arrayList.add(new Reward("3 Golden Apples", "GOLDEN_APPLE", 3, 0.0, 0L));
            arrayList.add(new Reward("1 Totem of Undying", "TOTEM_OF_UNDYING", 1, 0.0, 0L));
            arrayList.add(new Reward("\u20ac3.000", "GOLD_INGOT", 0, 3000.0, 0L));
            arrayList.add(new Reward("\u20ac5.000", "GOLD_INGOT", 0, 5000.0, 0L));
            arrayList.add(new Reward("35 Gems", "AMETHYST_SHARD", 0, 0.0, 35L));
            arrayList.add(new Reward("64 Redstone", "REDSTONE", 64, 0.0, 0L));
        }
        return (Reward)arrayList.get(RANDOM.nextInt(arrayList.size()));
    }

    private static Object rewardIcon(Reward reward, boolean bl) throws Throwable {
        return SurvivalUpdate147.item(reward.icon, (bl ? "\u00a7a\u00a7l\u2605 GEWONNEN \u2605 \u00a7f" : "\u00a7e") + reward.display, Arrays.asList(bl ? "\u00a7aDeze reward is van jou!" : "\u00a78Roulette reward", bl ? "\u00a77Hij is automatisch toegevoegd." : "\u00a77De middelste reward wint."));
    }

    private static void giveReward(Object object, Reward reward) throws Throwable {
        Object object2;
        if (reward.amount > 0) {
            object2 = SurvivalUpdate147.itemStack(reward.icon, reward.amount);
            Object object3 = SurvivalUpdate147.call0(object, "getInventory");
            SurvivalUpdate147.callCompatible(object3, "addItem", SurvivalUpdate147.itemStackArray(object2));
        }
        if (reward.money > 0.0) {
            object2 = SurvivalUpdate147.field(plugin, "economyManager");
            SurvivalUpdate147.callCompatible(object2, "deposit", object, reward.money);
        }
        if (reward.gems > 0L) {
            object2 = SurvivalUpdate147.field(plugin, "economyManager");
            SurvivalUpdate147.callCompatible(object2, "addGems", object, reward.gems);
        }
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7aJe won \u00a7f" + reward.display + "\u00a7a!");
    }

    private static void onJoin(Object object) {
        try {
            Object object2 = SurvivalUpdate147.call0(object, "getPlayer");
            SurvivalUpdate147.schedule(() -> SurvivalUpdate147.grantLoginKeys(object2), 20L);
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Join rewards error: " + SurvivalUpdate147.root(throwable), true);
        }
    }

    private static void grantLoginKeys(Object object) {
        try {
            LocalDate localDate;
            String string;
            LocalDate localDate2 = LocalDate.now(ZONE);
            String string2 = SurvivalUpdate147.uuid(object);
            String string3 = localDate2.toString();
            if (!string3.equals(rewards.getProperty("daily." + string2))) {
                SurvivalUpdate147.giveSpecialKey(object, "DAILY", 1);
                rewards.setProperty("daily." + string2, string3);
                SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7b\u00a7lDAILY CRATE");
            }
            if (!(string = (localDate = localDate2.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))).toString()).equals(rewards.getProperty("weekly." + string2))) {
                SurvivalUpdate147.giveSpecialKey(object, "WEEKLY", 1);
                rewards.setProperty("weekly." + string2, string);
                SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a76\u00a7lWEEKLY CRATE");
            }
            SurvivalUpdate147.saveRewards();
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("Login keys geven mislukt: " + SurvivalUpdate147.root(throwable), true);
        }
    }

    private static void giveSpecialKey(Object object, String string, int n) throws Throwable {
        Object object2 = SurvivalUpdate147.createKey(string, n);
        Object object3 = SurvivalUpdate147.call0(object, "getInventory");
        SurvivalUpdate147.callCompatible(object3, "addItem", SurvivalUpdate147.itemStackArray(object2));
        SurvivalUpdate147.play(object, "entity.experience_orb.pickup", 0.7f, string.equals("DAILY") ? 1.4f : 0.9f);
    }

    private static Object createKey(String string, int n) throws Throwable {
        return SurvivalUpdate147.itemStackMeta(string.equals("DAILY") ? "TRIAL_KEY" : "OMINOUS_TRIAL_KEY", n, string.equals("DAILY") ? "\u00a7b\u00a7lDAILY CRATE KEY" : "\u00a76\u00a7lWEEKLY CRATE KEY", Arrays.asList("\u00a77OnzeSMP " + SurvivalUpdate147.pretty(string) + " Crate Key", "", "\u00a7fRechtsklik de \u00a7b" + SurvivalUpdate147.pretty(string) + " Crate \u00a7fom te openen.", "\u00a78Niet verkoopbaar in /shop."));
    }

    private static boolean consumeSpecialKey(Object object, String string) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(object, "getInventory");
        Object object3 = SurvivalUpdate147.call0(object2, "getStorageContents");
        if (!(object3 instanceof Object[])) {
            return false;
        }
        Object[] objectArray = (Object[])object3;
        String string2 = string.equals("DAILY") ? "\u00a7b\u00a7lDAILY CRATE KEY" : "\u00a76\u00a7lWEEKLY CRATE KEY";
        for (int i = 0; i < objectArray.length; ++i) {
            String string3;
            Object object4 = objectArray[i];
            if (object4 == null || !string2.equals(string3 = SurvivalUpdate147.displayName(object4))) continue;
            int n = ((Number)SurvivalUpdate147.call0(object4, "getAmount")).intValue();
            if (n <= 1) {
                SurvivalUpdate147.callCompatible(object2, "setItem", i, null);
            } else {
                SurvivalUpdate147.callCompatible(object4, "setAmount", n - 1);
            }
            return true;
        }
        return false;
    }

    private static void hookSurvivalCommands() throws Throwable {
        SurvivalUpdate147.hookSimple("trash", (object, stringArray) -> {
            Object object2 = SurvivalUpdate147.createInventory(27, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fPrullenbak");
            SurvivalUpdate147.openInventory(object, object2);
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Items die je hierin achterlaat verdwijnen wanneer je hem sluit.");
        });
        SurvivalUpdate147.hookSimple("craft", (object, stringArray) -> {
            try {
                SurvivalUpdate147.callCompatible(object, "openWorkbench", null, Boolean.TRUE);
            }
            catch (Throwable throwable) {
                SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cCrafting GUI kon niet worden geopend.");
            }
        });
        SurvivalUpdate147.hookSimple("enderchest", (object, stringArray) -> SurvivalUpdate147.openInventory(object, SurvivalUpdate147.call0(object, "getEnderChest")));
        SurvivalUpdate147.hookSimple("nearby", SurvivalUpdate147::cmdNearby);
        SurvivalUpdate147.hookSimple("deathcoords", SurvivalUpdate147::cmdDeathCoords);
        SurvivalUpdate147.hookSimple("biome", SurvivalUpdate147::cmdBiome);
        SurvivalUpdate147.hookSimple("chunkinfo", SurvivalUpdate147::cmdChunk);
        SurvivalUpdate147.hookSimple("worldtime", SurvivalUpdate147::cmdTime);
        SurvivalUpdate147.hookSimple("durability", SurvivalUpdate147::cmdDurability);
        SurvivalUpdate147.hookSimple("farmvalue", SurvivalUpdate147::cmdFarmValue);
    }

    private static void hookSimple(String string2, SimpleCmd simpleCmd) throws Throwable {
        Object object = SurvivalUpdate147.getCommand(string2);
        if (object == null) {
            return;
        }
        SurvivalUpdate147.setExecutor(object, SurvivalUpdate147.proxyCommand((string, objectArray) -> {
            if (!string.equals("onCommand")) {
                return null;
            }
            Object sender = objectArray[0];
            if (!SurvivalUpdate147.isPlayer(sender)) {
                SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik dit in-game.");
                return Boolean.TRUE;
            }
            try {
                simpleCmd.run(sender, (String[])objectArray[3]);
            }
            catch (Throwable throwable) {
                SurvivalUpdate147.send(sender, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cEr ging iets mis: " + SurvivalUpdate147.root(throwable));
            }
            return Boolean.TRUE;
        }, false));
    }

    private static void cmdNearby(Object object, String[] stringArray) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(object, "getLocation");
        Object object3 = SurvivalUpdate147.call0(object, "getWorld");
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object obj : SurvivalUpdate147.onlinePlayers()) {
            if (SurvivalUpdate147.uuid(obj).equals(SurvivalUpdate147.uuid(object)) || SurvivalUpdate147.call0(obj, "getWorld") != object3) continue;
            Object[] objectArray = new Object[]{SurvivalUpdate147.call0(obj, "getLocation")};
            double d = ((Number)SurvivalUpdate147.callCompatible(object2, "distance", objectArray)).doubleValue();
            if (!(d <= 100.0)) continue;
            arrayList.add((String)((Object)(SurvivalUpdate147.name(obj) + " \u00a78(" + (int)d + "m\u00a78)")));
        }
        SurvivalUpdate147.send(object, PREFIX + (String)(arrayList.isEmpty() ? "Geen spelers binnen 100 blocks." : "\u00a7bSpelers binnen 100 blocks: \u00a7f" + String.join((CharSequence)"\u00a77, \u00a7f", arrayList)));
    }

    private static void cmdDeathCoords(Object object, String[] stringArray) throws Throwable {
        Object object2 = null;
        try {
            object2 = SurvivalUpdate147.call0(object, "getLastDeathLocation");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (object2 == null) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cGeen recente death-location gevonden.");
            return;
        }
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Laatste death: \u00a7b" + SurvivalUpdate147.locationText(object2));
    }

    private static void cmdBiome(Object object, String[] stringArray) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(SurvivalUpdate147.call0(object, "getLocation"), "getBlock");
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Biome: \u00a7b" + SurvivalUpdate147.prettyEnum(String.valueOf(SurvivalUpdate147.call0(object2, "getBiome"))));
    }

    private static void cmdChunk(Object object, String[] stringArray) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(SurvivalUpdate147.call0(object, "getLocation"), "getChunk");
        int n = ((Number)SurvivalUpdate147.call0(object2, "getX")).intValue();
        int n2 = ((Number)SurvivalUpdate147.call0(object2, "getZ")).intValue();
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Chunk: \u00a7b" + n + ", " + n2 + " \u00a77| Blocks X \u00a7f" + n * 16 + "-" + (n * 16 + 15) + " \u00a77Z \u00a7f" + n2 * 16 + "-" + (n2 * 16 + 15));
    }

    private static void cmdTime(Object object, String[] stringArray) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(object, "getWorld");
        long l = ((Number)SurvivalUpdate147.call0(object2, "getTime")).longValue();
        long l2 = ((Number)SurvivalUpdate147.call0(object2, "getFullTime")).longValue();
        int n = (int)((l / 1000L + 6L) % 24L);
        int n2 = (int)(l % 1000L * 60L / 1000L);
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Dag \u00a7b" + (l2 / 24000L + 1L) + " \u00a77| Tijd \u00a7b" + String.format(Locale.ROOT, "%02d:%02d", n, n2));
    }

    private static void cmdDurability(Object object, String[] stringArray) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(object, "getInventory");
        Object object3 = SurvivalUpdate147.call0(object2, "getItemInMainHand");
        Object object4 = SurvivalUpdate147.call0(object3, "getType");
        int n = ((Number)SurvivalUpdate147.call0(object4, "getMaxDurability")).intValue();
        if (n <= 0) {
            SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDit item heeft geen durability.");
            return;
        }
        Object object5 = SurvivalUpdate147.call0(object3, "getItemMeta");
        int n2 = 0;
        try {
            Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.inventory.meta.Damageable");
            if (object5 != null && clazz.isInstance(object5)) {
                n2 = ((Number)clazz.getMethod("getDamage", new Class[0]).invoke(object5, new Object[0])).intValue();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Durability: \u00a7b" + (n - n2) + "\u00a77/\u00a7f" + n + " \u00a78(" + Math.max(0, (n - n2) * 100 / n) + "%\u00a78)");
    }

    private static void cmdFarmValue(Object object, String[] stringArray) throws Throwable {
        Map<String, Double> map = SurvivalUpdate147.farmPrices();
        Object[] objectArray = (Object[])SurvivalUpdate147.call0(SurvivalUpdate147.call0(object, "getInventory"), "getStorageContents");
        double d = 0.0;
        int n = 0;
        for (Object object2 : objectArray) {
            String string;
            Double d2;
            if (object2 == null || (d2 = map.get(string = String.valueOf(SurvivalUpdate147.call0(object2, "getType")))) == null) continue;
            int n2 = ((Number)SurvivalUpdate147.call0(object2, "getAmount")).intValue();
            d += d2 * (double)n2;
            n += n2;
        }
        SurvivalUpdate147.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Farm-items: \u00a7b" + n + " \u00a77| Geschatte /shop sellwaarde: \u00a7a\u20ac" + String.format(Locale.ROOT, "%,.0f", d));
    }

    private static Map<String, Double> farmPrices() {
        HashMap<String, Double> hashMap = new HashMap<String, Double>();
        hashMap.put("SUGAR_CANE", 100.0);
        hashMap.put("BAMBOO", 60.0);
        hashMap.put("CACTUS", 90.0);
        hashMap.put("KELP", 50.0);
        hashMap.put("WHEAT", 80.0);
        hashMap.put("CARROT", 70.0);
        hashMap.put("POTATO", 70.0);
        hashMap.put("BEETROOT", 60.0);
        hashMap.put("PUMPKIN", 120.0);
        hashMap.put("MELON", 110.0);
        hashMap.put("COCOA_BEANS", 90.0);
        hashMap.put("SWEET_BERRIES", 60.0);
        hashMap.put("GLOW_BERRIES", 80.0);
        hashMap.put("NETHER_WART", 150.0);
        hashMap.put("BONE_MEAL", 50.0);
        hashMap.put("HONEYCOMB", 120.0);
        hashMap.put("HONEY_BOTTLE", 100.0);
        return hashMap;
    }

    private static void onInventoryClick(Object object) {
        try {
            Object object2;
            boolean bl;
            Object object3 = SurvivalUpdate147.call0(object, "getWhoClicked");
            if (!SurvivalUpdate147.isPlayer(object3)) {
                return;
            }
            String string = SurvivalUpdate147.strip(String.valueOf(SurvivalUpdate147.call0(SurvivalUpdate147.call0(object, "getView"), "getTitle")));
            boolean bl2 = string.startsWith("OnzeSMP \u2022 TPA") || string.startsWith("OnzeSMP \u2022 TPAHERE") || string.startsWith("OnzeSMP \u2022 Bevestigen");
            boolean bl3 = bl = string.startsWith("\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7b\u00a7lDAILY CRATE") || string.startsWith("\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a76\u00a7lWEEKLY CRATE");
            if (!bl2 && !bl) {
                return;
            }
            SurvivalUpdate147.callCompatible(object, "setCancelled", Boolean.TRUE);
            if (bl) {
                return;
            }
            int n = ((Number)SurvivalUpdate147.call0(object, "getRawSlot")).intValue();
            TpaView tpaView = TPA_VIEWS.get(SurvivalUpdate147.uuid(object3));
            if (tpaView == null) {
                return;
            }
            if (string.startsWith("OnzeSMP \u2022 Bevestigen")) {
                if (n == 11) {
                    TPA_VIEWS.remove(SurvivalUpdate147.uuid(object3));
                    SurvivalUpdate147.confirmTpa(object3, tpaView);
                } else if (n == 15) {
                    SurvivalUpdate147.openSelect(object3, tpaView.mode, tpaView.page);
                }
                return;
            }
            if (n == 45 && tpaView.page > 0) {
                SurvivalUpdate147.openSelect(object3, tpaView.mode, tpaView.page - 1);
                return;
            }
            if (n == 53) {
                SurvivalUpdate147.openSelect(object3, tpaView.mode, tpaView.page + 1);
                return;
            }
            String string2 = tpaView.slots.get(n);
            if (string2 != null && (object2 = SurvivalUpdate147.findPlayerByUuid(string2)) != null) {
                SurvivalUpdate147.openConfirm(object3, tpaView.mode, object2, tpaView.page);
            }
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("TPA GUI click error: " + SurvivalUpdate147.root(throwable), true);
        }
    }

    private static void onInventoryDrag(Object object) {
        try {
            String string = SurvivalUpdate147.strip(String.valueOf(SurvivalUpdate147.call0(SurvivalUpdate147.call0(object, "getView"), "getTitle")));
            if (string.startsWith("OnzeSMP \u2022 TPA") || string.startsWith("OnzeSMP \u2022 TPAHERE") || string.startsWith("OnzeSMP \u2022 Bevestigen") || string.startsWith("\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7b\u00a7lDAILY CRATE") || string.startsWith("\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a76\u00a7lWEEKLY CRATE")) {
                SurvivalUpdate147.callCompatible(object, "setCancelled", Boolean.TRUE);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void loadData() throws Throwable {
        Object object;
        File file = (File)SurvivalUpdate147.call0(plugin, "getDataFolder");
        if (!file.exists()) {
            file.mkdirs();
        }
        crateFile = new File(file, "special-crates.properties");
        rewardFile = new File(file, "daily-weekly-rewards.properties");
        if (crateFile.exists()) {
            object = new Properties();
            try (FileInputStream fileInputStream = new FileInputStream(crateFile);){
                ((Properties)object).load(fileInputStream);
            }
            for (String string : ((Properties)object).stringPropertyNames()) {
                SPECIAL_CRATES.put(string, ((Properties)object).getProperty(string));
            }
        }
        if (rewardFile.exists()) {
            object = new FileInputStream(rewardFile);
            try {
                rewards.load((InputStream)object);
            }
            finally {
                ((InputStream)object).close();
            }
        }
    }

    private static synchronized void saveCrates() {
        if (crateFile == null) {
            return;
        }
        Properties properties = new Properties();
        properties.putAll(SPECIAL_CRATES);
        try (FileOutputStream fileOutputStream = new FileOutputStream(crateFile);){
            properties.store(fileOutputStream, "OnzeSMP Daily/Weekly physical crates");
        }
        catch (Exception exception) {
            SurvivalUpdate147.log("special-crates save: " + exception.getMessage(), true);
        }
    }

    private static synchronized void saveRewards() {
        if (rewardFile == null) {
            return;
        }
        try (FileOutputStream fileOutputStream = new FileOutputStream(rewardFile);){
            rewards.store(fileOutputStream, "OnzeSMP daily/weekly key claims - Europe/Amsterdam");
        }
        catch (Exception exception) {
            SurvivalUpdate147.log("rewards save: " + exception.getMessage(), true);
        }
    }

    private static Object proxyCommand(ProxyHandler proxyHandler, boolean bl) throws Throwable {
        Class[] classArray;
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.command.CommandExecutor");
        Class<?> clazz2 = SurvivalUpdate147.cls("org.bukkit.command.TabCompleter");
        if (bl) {
            Class[] classArray2 = new Class[2];
            classArray2[0] = clazz;
            classArray = classArray2;
            classArray2[1] = clazz2;
        } else {
            Class[] classArray3 = new Class[1];
            classArray = classArray3;
            classArray3[0] = clazz;
        }
        Class[] classArray4 = classArray;
        Object object2 = Proxy.newProxyInstance(classLoader, classArray4, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                switch (method.getName()) {
                    case "toString": {
                        return "OnzeSMP 1.13.17 Command";
                    }
                    case "hashCode": {
                        return System.identityHashCode(object);
                    }
                    case "equals": {
                        return object == objectArray[0];
                    }
                }
            }
            return proxyHandler.invoke(method.getName(), objectArray == null ? new Object[]{} : objectArray);
        });
        KEEP.add(object2);
        return object2;
    }

    private static void setExecutor(Object object, Object object2) throws Throwable {
        SurvivalUpdate147.callExact(object, "setExecutor", new Class[]{SurvivalUpdate147.cls("org.bukkit.command.CommandExecutor")}, new Object[]{object2});
    }

    private static void setTabCompleter(Object object, Object object2) throws Throwable {
        SurvivalUpdate147.callExact(object, "setTabCompleter", new Class[]{SurvivalUpdate147.cls("org.bukkit.command.TabCompleter")}, new Object[]{object2});
    }

    private static Object delegate(Object object, String string, Object[] objectArray, Object object2) {
        if (object == null) {
            return object2;
        }
        try {
            return SurvivalUpdate147.callCompatible(object, string, objectArray);
        }
        catch (Throwable throwable) {
            SurvivalUpdate147.log("delegate " + string + ": " + SurvivalUpdate147.root(throwable), true);
            return object2;
        }
    }

    private static void registerEvent(String string, Consumer<Object> consumer) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.event.Listener");
        Class<?> clazz2 = SurvivalUpdate147.cls("org.bukkit.plugin.EventExecutor");
        Class<?> clazz3 = SurvivalUpdate147.cls(string);
        Class<?> clazz4 = SurvivalUpdate147.cls("org.bukkit.event.EventPriority");
        Object object2 = Proxy.newProxyInstance(classLoader, new Class[]{clazz}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                if (method.getName().equals("hashCode")) {
                    return System.identityHashCode(object);
                }
                if (method.getName().equals("equals")) {
                    return object == objectArray[0];
                }
                return "OnzeSMP 1.13.17 Listener";
            }
            return null;
        });
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz2}, (object, method, objectArray) -> {
            if (method.getName().equals("execute") && objectArray != null && objectArray.length >= 2) {
                consumer.accept(objectArray[1]);
            }
            return null;
        });
        KEEP.add(object2);
        KEEP.add(object3);
        Object object4 = SurvivalUpdate147.call0(SurvivalUpdate147.call0(plugin, "getServer"), "getPluginManager");
        Object obj = Enum.valueOf(((Class)clazz4).asSubclass(Enum.class), "NORMAL");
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

    private static Object getCommand(String string) throws Throwable {
        return SurvivalUpdate147.callCompatible(plugin, "getCommand", string);
    }

    private static Class<?> cls(String string) throws ClassNotFoundException {
        return Class.forName(string, true, plugin.getClass().getClassLoader());
    }

    private static Object call0(Object object, String string) throws Throwable {
        return SafeInvoke162.call0(object, string);
    }

    private static Object callExact(Object object, String string, Class<?>[] classArray, Object[] objectArray) throws Throwable {
        try {
            return object.getClass().getMethod(string, classArray).invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object callCompatible(Object object, String string, Object ... objectArray) throws Throwable {
        return SafeInvoke162.invoke(object, string, objectArray);
    }

    private static Object staticCall(Class<?> clazz, String string, Object ... objectArray) throws Throwable {
        for (Method method : clazz.getMethods()) {
            if (!Modifier.isStatic(method.getModifiers()) || !method.getName().equals(string) || method.getParameterCount() != objectArray.length || !SurvivalUpdate147.compatible(method.getParameterTypes(), objectArray)) continue;
            try {
                return method.invoke(null, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
            catch (IllegalAccessException | IllegalArgumentException exception) {
                // empty catch block
            }
        }
        throw new NoSuchMethodException(clazz.getName() + "." + string);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        for (int i = 0; i < classArray.length; ++i) {
            Class<?> clazz;
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !(clazz = SurvivalUpdate147.wrap(classArray[i])).isInstance(objectArray[i]))) continue;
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

    private static Object field(Object object, String string) throws Throwable {
        if (object == null) {
            return null;
        }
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

    private static Object material(String string) throws Throwable {
        return Enum.valueOf(SurvivalUpdate147.cls("org.bukkit.Material").asSubclass(Enum.class), string);
    }

    private static Object itemStack(String string, int n) throws Throwable {
        Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.inventory.ItemStack");
        Class<?> clazz2 = SurvivalUpdate147.cls("org.bukkit.Material");
        return clazz.getConstructor(clazz2, Integer.TYPE).newInstance(SurvivalUpdate147.material(string), n);
    }

    private static Object itemStackArray(Object object) throws Throwable {
        Object object2 = Array.newInstance(SurvivalUpdate147.cls("org.bukkit.inventory.ItemStack"), 1);
        Array.set(object2, 0, object);
        return object2;
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        return SurvivalUpdate147.itemStackMeta(string, 1, string2, list);
    }

    private static Object itemStackMeta(String string, int n, String string2, List<String> list) throws Throwable {
        Object object = SurvivalUpdate147.itemStack(string, n);
        Object object2 = SurvivalUpdate147.call0(object, "getItemMeta");
        if (object2 != null) {
            Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.inventory.meta.ItemMeta");
            clazz.getMethod("setDisplayName", String.class).invoke(object2, string2);
            try {
                clazz.getMethod("setLore", List.class).invoke(object2, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            SurvivalUpdate147.callCompatible(object, "setItemMeta", object2);
        }
        return object;
    }

    private static Object playerHead(Object object, String string, List<String> list) throws Throwable {
        Object object2 = SurvivalUpdate147.item("PLAYER_HEAD", string, list);
        Object object3 = SurvivalUpdate147.call0(object2, "getItemMeta");
        try {
            Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.inventory.meta.SkullMeta");
            if (clazz.isInstance(object3)) {
                clazz.getMethod("setOwningPlayer", SurvivalUpdate147.cls("org.bukkit.OfflinePlayer")).invoke(object3, object);
                SurvivalUpdate147.callCompatible(object2, "setItemMeta", object3);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return object2;
    }

    private static Object createInventory(int n, String string) throws Throwable {
        return SurvivalUpdate147.staticCall(SurvivalUpdate147.cls("org.bukkit.Bukkit"), "createInventory", null, n, string);
    }

    private static void openInventory(Object object, Object object2) throws Throwable {
        SurvivalUpdate147.callCompatible(object, "openInventory", object2);
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        SurvivalUpdate147.callCompatible(object, "setItem", n, object2);
    }

    private static void fillBorder(Object object, String string, String string2) throws Throwable {
        int[] nArray = new int[]{0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53};
        Object object2 = SurvivalUpdate147.item(string, string2, Collections.emptyList());
        for (int n : nArray) {
            SurvivalUpdate147.setItem(object, n, object2);
        }
    }

    private static Collection<?> onlinePlayers() throws Throwable {
        return (Collection)SurvivalUpdate147.staticCall(SurvivalUpdate147.cls("org.bukkit.Bukkit"), "getOnlinePlayers", new Object[0]);
    }

    private static Object findPlayer(String string) throws Throwable {
        Object object = null;
        try {
            object = SurvivalUpdate147.staticCall(SurvivalUpdate147.cls("org.bukkit.Bukkit"), "getPlayerExact", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (object != null) {
            return object;
        }
        for (Object obj : SurvivalUpdate147.onlinePlayers()) {
            if (!SurvivalUpdate147.name(obj).equalsIgnoreCase(string)) continue;
            return obj;
        }
        return null;
    }

    private static Object findPlayerByUuid(String string) {
        try {
            return SurvivalUpdate147.staticCall(SurvivalUpdate147.cls("org.bukkit.Bukkit"), "getPlayer", UUID.fromString(string));
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static boolean isPlayer(Object object) {
        try {
            return SurvivalUpdate147.cls("org.bukkit.entity.Player").isInstance(object);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(SurvivalUpdate147.call0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String name(Object object) {
        try {
            return String.valueOf(SurvivalUpdate147.call0(object, "getName"));
        }
        catch (Throwable throwable) {
            return "?";
        }
    }

    private static boolean hasPerm(Object object, String string) {
        try {
            return Boolean.TRUE.equals(SurvivalUpdate147.callCompatible(object, "hasPermission", string));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            SurvivalUpdate147.callCompatible(object, "sendMessage", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void broadcast(String string) {
        try {
            for (Object obj : SurvivalUpdate147.onlinePlayers()) {
                SurvivalUpdate147.send(obj, string);
            }
            Object object = SurvivalUpdate147.call0(plugin, "getLogger");
            SurvivalUpdate147.callCompatible(object, "info", SurvivalUpdate147.strip(string));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            SurvivalUpdate147.callCompatible(object, "playSound", SurvivalUpdate147.call0(object, "getLocation"), string, Float.valueOf(f), Float.valueOf(f2));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void schedule(Runnable runnable, long l) throws Throwable {
        Object object = SurvivalUpdate147.staticCall(SurvivalUpdate147.cls("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.scheduler.BukkitScheduler");
        Class<?> clazz2 = SurvivalUpdate147.cls("org.bukkit.plugin.Plugin");
        try {
            clazz.getMethod("runTaskLater", clazz2, Runnable.class, Long.TYPE).invoke(object, plugin, runnable, l);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static String displayName(Object object) {
        try {
            Object object2 = SurvivalUpdate147.call0(object, "getItemMeta");
            if (object2 == null) {
                return "";
            }
            Class<?> clazz = SurvivalUpdate147.cls("org.bukkit.inventory.meta.ItemMeta");
            Object object3 = clazz.getMethod("getDisplayName", new Class[0]).invoke(object2, new Object[0]);
            return object3 == null ? "" : String.valueOf(object3);
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static String blockKey(Object object) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(object, "getLocation");
        Object object3 = SurvivalUpdate147.call0(object2, "getWorld");
        return String.valueOf(SurvivalUpdate147.call0(object3, "getName")) + "," + String.valueOf(SurvivalUpdate147.call0(object2, "getBlockX")) + "," + String.valueOf(SurvivalUpdate147.call0(object2, "getBlockY")) + "," + String.valueOf(SurvivalUpdate147.call0(object2, "getBlockZ"));
    }

    private static String locationText(Object object) throws Throwable {
        Object object2 = SurvivalUpdate147.call0(object, "getWorld");
        return String.valueOf(SurvivalUpdate147.call0(object2, "getName")) + " \u00a77X:\u00a7f" + String.valueOf(SurvivalUpdate147.call0(object, "getBlockX")) + " \u00a77Y:\u00a7f" + String.valueOf(SurvivalUpdate147.call0(object, "getBlockY")) + " \u00a77Z:\u00a7f" + String.valueOf(SurvivalUpdate147.call0(object, "getBlockZ"));
    }

    private static List<String> playerTabs(String[] stringArray, boolean bl) {
        String string = stringArray.length == 0 ? "" : stringArray[stringArray.length - 1].toLowerCase(Locale.ROOT);
        ArrayList<String> arrayList = new ArrayList<String>();
        if (bl && "gui".startsWith(string)) {
            arrayList.add("gui");
        }
        try {
            for (Object obj : SurvivalUpdate147.onlinePlayers()) {
                if (!SurvivalUpdate147.name(obj).toLowerCase(Locale.ROOT).startsWith(string)) continue;
                arrayList.add(SurvivalUpdate147.name(obj));
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return arrayList;
    }

    private static int parseInt(String string, int n) {
        try {
            return Integer.parseInt(string);
        }
        catch (Exception exception) {
            return n;
        }
    }

    private static String pretty(String string) {
        return string.equalsIgnoreCase("DAILY") ? "Daily" : "Weekly";
    }

    private static String prettyEnum(String string) {
        String[] stringArray = string.toLowerCase(Locale.ROOT).split("_");
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : stringArray) {
            if (string2.isEmpty()) continue;
            stringBuilder.append(Character.toUpperCase(string2.charAt(0))).append(string2.substring(1)).append(' ');
        }
        return stringBuilder.toString().trim();
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
    }

    private static String root(Throwable throwable) {
        while (throwable instanceof InvocationTargetException && ((InvocationTargetException)throwable).getCause() != null) {
            throwable = ((InvocationTargetException)throwable).getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = SurvivalUpdate147.call0(plugin, "getLogger");
            SurvivalUpdate147.callCompatible(object, bl ? "warning" : "info", string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static {
        rewards = new Properties();
    }

    private static interface ProxyHandler {
        public Object invoke(String var1, Object[] var2) throws Throwable;
    }

    private static final class HereRequest {
        final String sender;
        final long expiresAt;

        HereRequest(String string, long l) {
            this.sender = string;
            this.expiresAt = l;
        }
    }

    private static final class TpaView {
        final String mode;
        final String target;
        final int page;
        final Map<Integer, String> slots;

        TpaView(String string, String string2, int n, Map<Integer, String> map) {
            this.mode = string;
            this.target = string2;
            this.page = n;
            this.slots = map;
        }
    }

    private static final class Reward {
        final String display;
        final String icon;
        final int amount;
        final double money;
        final long gems;

        Reward(String string, String string2, int n, double d, long l) {
            this.display = string;
            this.icon = string2;
            this.amount = n;
            this.money = d;
            this.gems = l;
        }
    }

    private static final class RollSession {
        final String type;
        final Reward reward;
        final Object inv;

        RollSession(String string, Reward reward, Object object) {
            this.type = string;
            this.reward = reward;
            this.inv = object;
        }
    }

    private static interface SimpleCmd {
        public void run(Object var1, String[] var2) throws Throwable;
    }
}

