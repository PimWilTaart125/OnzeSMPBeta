/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.update.DuelRecovery216;
import onzesmp.plugin.update.DuelStore203;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Season1Features;

public final class DuelExpansion217 {
    static Object plugin;
    static final Map<UUID, Object[]> spectators;
    static final Set<String> disabled;

    public static void install(Object pluginObj) throws Throwable {
        plugin = pluginObj;
        Season1Features.registerCommand("duel", DuelExpansion217::command);
        Season1Features.event("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            DuelExpansion217.stopSpectate(object2);
        });
        Season1Features.event("org.bukkit.event.player.PlayerMoveEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            if (!spectators.containsKey(Season1Features.uuid(object2))) {
                return;
            }
            Object object3 = Season1Features.invoke(object, "getTo", new Object[0]);
            if (object3 == null) {
                return;
            }
            for (Duels216.Match match : new HashSet<Duels216.Match>(Duels216.matches.values())) {
                if (!Duels216.in(match, object3)) continue;
                return;
            }
            Season1Features.invoke(object, "setCancelled", true);
        });
        Season1Features.event("org.bukkit.event.entity.EntityDamageEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
            if (Season1Features.isPlayer(object2) && spectators.containsKey(Season1Features.uuid(object2))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.player.PlayerDropItemEvent", "HIGHEST", false, object -> {
            if (spectators.containsKey(Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0])))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.entity.EntityPickupItemEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
            if (Season1Features.isPlayer(object2) && spectators.containsKey(Season1Features.uuid(object2))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.block.BlockBreakEvent", "HIGHEST", false, object -> {
            if (spectators.containsKey(Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0])))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.block.BlockPlaceEvent", "HIGHEST", false, object -> {
            if (spectators.containsKey(Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0])))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", false, object -> {
            if (spectators.containsKey(Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0])))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getWhoClicked", new Object[0]);
            if (spectators.containsKey(Season1Features.uuid(object2))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", false, object -> {
            String string = String.valueOf(Season1Features.invoke(Season1Features.invoke(object, "getView", new Object[0]), "getTitle", new Object[0]));
            if (string.startsWith("Duel Kit: ")) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", false, object -> {
            String string = String.valueOf(Season1Features.invoke(Season1Features.invoke(object, "getView", new Object[0]), "getTitle", new Object[0]));
            if (string.startsWith("Duel Kit: ")) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.log("Duel Expansion 217 geladen: arena/kit beheer, pregeneration, spectators en compatibele commands.");
    }

    static boolean command(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length == 0) {
            return Duels216.command(object, stringArray);
        }
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("arena")) {
            return DuelExpansion217.arena(object, stringArray);
        }
        if (string.equals("kit")) {
            return DuelExpansion217.kit(object, stringArray);
        }
        if (string.equals("spectate")) {
            return DuelExpansion217.spectate(object, stringArray);
        }
        if (string.equals("reload")) {
            if (!Season1Features.perm(object, "onzesmp.admin")) {
                Season1Features.msg(object, "\u00a7cGeen toestemming.");
                return true;
            }
            Season1Features.msg(object, "\u00a7aDueldata staat op schijf en wordt direct gebruikt. Reload voltooid.");
            return true;
        }
        if (string.equals("stats") && stringArray.length == 2) {
            return DuelExpansion217.stats(object, stringArray[1]);
        }
        if (string.equals("help")) {
            DuelExpansion217.help(object);
            return true;
        }
        return Duels216.command(object, stringArray);
    }

    static boolean arena(Object object, String[] stringArray) throws Throwable {
        if (!Season1Features.perm(object, "onzesmp.admin")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming.");
            return true;
        }
        if (stringArray.length < 2) {
            DuelExpansion217.arenaHelp(object);
            return true;
        }
        String string = stringArray[1].toLowerCase(Locale.ROOT);
        if (string.equals("list")) {
            Season1Features.msg(object, "\u00a7bArena's: \u00a7f" + String.valueOf(DuelStore203.keys("maps")));
            return true;
        }
        if (stringArray.length < 3) {
            DuelExpansion217.arenaHelp(object);
            return true;
        }
        String string2 = stringArray[2].toLowerCase(Locale.ROOT);
        String string3 = "maps." + string2;
        switch (string) {
            case "create": {
                if (!DuelStore203.valid(string2)) {
                    Season1Features.msg(object, "\u00a7cOngeldige arenanaam.");
                    return true;
                }
                if (DuelStore203.get(string3) != null) {
                    Season1Features.msg(object, "\u00a7cArena bestaat al.");
                    return true;
                }
                DuelStore203.set(string3 + ".min", 1);
                DuelStore203.set(string3 + ".max", 10);
                DuelStore203.set(string3 + ".enabled", false);
                DuelStore203.save();
                DuelStore203.editors.put(Season1Features.uuid(object), string2);
                Season1Features.msg(object, "\u00a7aArena aangemaakt: \u00a7f" + string2 + "\u00a7a. Stel nu pos1 en pos2 in.");
                return true;
            }
            case "pos1": 
            case "pos2": {
                if (DuelStore203.get(string3) == null) {
                    Season1Features.msg(object, "\u00a7cArena bestaat niet.");
                    return true;
                }
                Object object2 = Season1Features.invoke(object, "getLocation", new Object[0]);
                DuelStore203.set(string3 + (string.equals("pos1") ? ".hoek1" : ".hoek2"), object2);
                DuelStore203.save();
                DuelStore203.editors.put(Season1Features.uuid(object), string2);
                Season1Features.msg(object, "\u00a7a" + string.toUpperCase(Locale.ROOT) + " opgeslagen voor " + string2 + ".");
                return true;
            }
            case "setspawn1": 
            case "setspawn2": {
                Object object3 = Season1Features.invoke(object, "getLocation", new Object[0]);
                Object object4 = DuelStore203.get(string3 + ".hoek1");
                Object object5 = DuelStore203.get(string3 + ".hoek2");
                if (!DuelStore203.inside(object3, object4, object5) || !DuelStore203.safe(object3)) {
                    Season1Features.msg(object, "\u00a7cSpawn ligt buiten de arena-border of is niet veilig.");
                    return true;
                }
                DuelStore203.set(string3 + (string.endsWith("1") ? ".team1" : ".team2"), object3);
                DuelStore203.save();
                Season1Features.msg(object, "\u00a7aSpawn opgeslagen.");
                return true;
            }
            case "save": {
                if (!DuelExpansion217.baseReady(string2)) {
                    Season1Features.msg(object, "\u00a7cArena mist Pos1, Pos2, veilige Spawn 1/2, tijd of kit.");
                    return true;
                }
                DuelStore203.set(string3 + ".enabled", true);
                DuelStore203.save();
                Season1Features.msg(object, "\u00a7aArena opgeslagen en beschikbaar: " + string2);
                return true;
            }
            case "enable": {
                DuelStore203.set(string3 + ".enabled", true);
                DuelStore203.save();
                disabled.remove(string2);
                Season1Features.msg(object, "\u00a7aArena ingeschakeld.");
                return true;
            }
            case "disable": {
                DuelStore203.set(string3 + ".enabled", false);
                DuelStore203.save();
                disabled.add(string2);
                Season1Features.msg(object, "\u00a7eArena uitgeschakeld.");
                return true;
            }
            case "delete": {
                if (Duels216.arenas.containsKey(string2)) {
                    Season1Features.msg(object, "\u00a7cArena is momenteel in gebruik.");
                    return true;
                }
                DuelStore203.set(string3, null);
                DuelStore203.save();
                Season1Features.msg(object, "\u00a7aArena verwijderd: " + string2);
                return true;
            }
            case "info": {
                DuelExpansion217.info(object, string2);
                return true;
            }
            case "pregenerate": {
                DuelExpansion217.pregenerate(object, string2);
                return true;
            }
        }
        DuelExpansion217.arenaHelp(object);
        return true;
    }

    static boolean baseReady(String string) throws Throwable {
        String string2 = "maps." + string;
        Object object = DuelStore203.get(string2 + ".hoek1");
        Object object2 = DuelStore203.get(string2 + ".hoek2");
        Object object3 = DuelStore203.get(string2 + ".team1");
        Object object4 = DuelStore203.get(string2 + ".team2");
        return DuelStore203.inside(object3, object, object2) && DuelStore203.inside(object4, object, object2) && DuelStore203.safe(object3) && DuelStore203.safe(object4) && !Duels216.kits(string).isEmpty();
    }

    static void info(Object object, String string) throws Throwable {
        String string2 = "maps." + string;
        if (DuelStore203.get(string2) == null) {
            Season1Features.msg(object, "\u00a7cArena niet gevonden.");
            return;
        }
        String string3 = disabled.contains(string) ? "DISABLED" : (Duels216.arenas.containsKey(string) ? "IN_USE" : (DuelExpansion217.baseReady(string) ? "AVAILABLE" : "DISABLED"));
        Season1Features.msg(object, "\u00a7b\u00a7l\u2694 DUEL ARENA INFO");
        Season1Features.msg(object, "\u00a77Naam: \u00a7f" + string);
        Object object2 = DuelStore203.get(string2 + ".hoek1");
        Season1Features.msg(object, "\u00a77World: \u00a7f" + (object2 == null ? "NIET INGESTELD" : String.valueOf(Season1Features.invoke(Season1Features.invoke(object2, "getWorld", new Object[0]), "getName", new Object[0]))));
        Season1Features.msg(object, "\u00a77Pos1: \u00a7f" + (object2 != null ? "SET" : "MISSING") + " \u00a77| Pos2: \u00a7f" + (DuelStore203.get(string2 + ".hoek2") != null ? "SET" : "MISSING"));
        Season1Features.msg(object, "\u00a77Spawn 1: \u00a7f" + (DuelStore203.get(string2 + ".team1") != null ? "SET" : "MISSING") + " \u00a77| Spawn 2: \u00a7f" + (DuelStore203.get(string2 + ".team2") != null ? "SET" : "MISSING"));
        Season1Features.msg(object, "\u00a77Pre-generated: \u00a7f" + (Boolean.TRUE.equals(DuelStore203.get(string2 + ".pregenerated")) ? "YES" : "NO") + " \u00a77| Status: \u00a7f" + string3);
    }

    static void pregenerate(Object object, String string) throws Throwable {
        String string2 = "maps." + string;
        Object object2 = DuelStore203.get(string2 + ".hoek1");
        Object object3 = DuelStore203.get(string2 + ".hoek2");
        if (object2 == null || object3 == null) {
            Season1Features.msg(object, "\u00a7cStel eerst Pos1 en Pos2 in.");
            return;
        }
        Object object4 = Season1Features.invoke(object2, "getWorld", new Object[0]);
        int n = Math.min(((Number)Season1Features.invoke(object2, "getBlockX", new Object[0])).intValue(), ((Number)Season1Features.invoke(object3, "getBlockX", new Object[0])).intValue()) >> 4;
        int n2 = Math.max(((Number)Season1Features.invoke(object2, "getBlockX", new Object[0])).intValue(), ((Number)Season1Features.invoke(object3, "getBlockX", new Object[0])).intValue()) >> 4;
        int n3 = Math.min(((Number)Season1Features.invoke(object2, "getBlockZ", new Object[0])).intValue(), ((Number)Season1Features.invoke(object3, "getBlockZ", new Object[0])).intValue()) >> 4;
        int n4 = Math.max(((Number)Season1Features.invoke(object2, "getBlockZ", new Object[0])).intValue(), ((Number)Season1Features.invoke(object3, "getBlockZ", new Object[0])).intValue()) >> 4;
        ArrayList<int[]> arrayList = new ArrayList<int[]>();
        for (int i = n; i <= n2; ++i) {
            int n5 = n3;
            while (n5 <= n4) {
                arrayList.add(new int[]{i, n5++});
            }
        }
        if (arrayList.size() > 4096) {
            Season1Features.msg(object, "\u00a7cArena is te groot voor veilige pregeneration (>4096 chunks).");
            return;
        }
        Season1Features.msg(object, "\u00a7bPregeneration gestart: \u00a7f" + arrayList.size() + " chunks.");
        Object object5 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        int[] nArray = new int[]{0};
        Runnable[] runnableArray = new Runnable[]{null};
        runnableArray[0] = () -> {
            try {
                int nBatch = 0;
                while (nArray[0] < arrayList.size() && nBatch++ < 4) {
                    int nIdx = nArray[0];
                    nArray[0] = nIdx + 1;
                    int[] nArray2 = (int[])arrayList.get(nIdx);
                    try {
                        Season1Features.invoke(object4, "getChunkAtAsync", nArray2[0], nArray2[1], true);
                    }
                    catch (Throwable throwable) {
                        Season1Features.invoke(object4, "getChunkAt", nArray2[0], nArray2[1]);
                    }
                }
                if (nArray[0] >= arrayList.size()) {
                    DuelStore203.set(string2 + ".pregenerated", true);
                    DuelStore203.save();
                    Season1Features.msg(object, "\u00a7aPregeneration voltooid voor " + string + ".");
                } else {
                    Season1Features.invoke(object5, "runTaskLater", plugin, runnableArray[0], 1L);
                }
            }
            catch (Throwable throwable) {
                Season1Features.msg(object, "\u00a7cPregeneration gestopt: " + throwable.getMessage());
            }
        };
        Season1Features.invoke(object5, "runTask", plugin, runnableArray[0]);
    }

    static boolean kit(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length < 2) {
            Season1Features.msg(object, "\u00a7b/duel kit create|save|edit|delete|list|info|preview <naam>");
            return true;
        }
        String string = stringArray[1].toLowerCase(Locale.ROOT);
        if (string.equals("list")) {
            Season1Features.msg(object, "\u00a7bKits: \u00a7f" + String.valueOf(DuelStore203.keys("kits")));
            return true;
        }
        if (stringArray.length < 3) {
            Season1Features.msg(object, "\u00a7cGeef een kitnaam op.");
            return true;
        }
        String string2 = stringArray[2].toLowerCase(Locale.ROOT);
        if (string.equals("preview")) {
            DuelExpansion217.preview(object, string2);
            return true;
        }
        if (!Season1Features.perm(object, "onzesmp.admin")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming.");
            return true;
        }
        switch (string) {
            case "create": {
                return DuelStore203.command(object, new String[]{"create", "kit", string2});
            }
            case "save": {
                return DuelStore203.command(object, new String[]{"setkit", string2});
            }
            case "edit": {
                Object object2 = DuelStore203.get("kits." + string2 + ".contents");
                if (!(object2 instanceof List)) {
                    Season1Features.msg(object, "\u00a7cKit bestaat niet.");
                    return true;
                }
                Object object3 = Season1Features.invoke(object, "getInventory", new Object[0]);
                Season1Features.invoke(object3, "setStorageContents", DuelRecovery216.items(object2, 36));
                Season1Features.invoke(object3, "setArmorContents", DuelRecovery216.items(DuelStore203.get("kits." + string2 + ".armor"), 4));
                Season1Features.invoke(object3, "setItemInOffHand", Season1Features.cloneItem(DuelStore203.get("kits." + string2 + ".offhand")));
                Season1Features.msg(object, "\u00a7aKit geladen. Pas aan en gebruik /duel kit save " + string2);
                return true;
            }
            case "delete": {
                DuelStore203.set("kits." + string2, null);
                for (Object obj : DuelStore203.keys("maps")) {
                    String string3 = obj.toString();
                    ArrayList arrayList = new ArrayList((List)Season1Features.invoke(DuelStore203.yaml, "getStringList", "maps." + string3 + ".kits"));
                    if (!arrayList.remove(string2)) continue;
                    DuelStore203.set("maps." + string3 + ".kits", arrayList);
                }
                DuelStore203.save();
                Season1Features.msg(object, "\u00a7aKit verwijderd.");
                return true;
            }
            case "info": {
                Object object4;
                Object object5 = DuelStore203.get("kits." + string2 + ".contents");
                if (object5 instanceof List) {
                    List list = (List)object5;
                    object4 = "\u00a7bKit " + string2 + " \u00a77| Slots opgeslagen: \u00a7f" + list.size();
                } else {
                    object4 = "\u00a7cKit bestaat niet.";
                }
                Season1Features.msg(object, (String)object4);
                return true;
            }
        }
        Season1Features.msg(object, "\u00a7b/duel kit create|save|edit|delete|list|info|preview <naam>");
        return true;
    }

    static void preview(Object object, String string) throws Throwable {
        Object object2 = DuelStore203.get("kits." + string + ".contents");
        if (!(object2 instanceof List)) {
            Season1Features.msg(object, "\u00a7cKit bestaat niet.");
            return;
        }
        Class<?> clazz = Class.forName("org.bukkit.Bukkit");
        Object object3 = Season1Features.invokeStatic(clazz, "createInventory", null, 54, "Duel Kit: " + string);
        List list = (List)object2;
        for (int i = 0; i < Math.min(36, list.size()); ++i) {
            if (list.get(i) == null) continue;
            Season1Features.invoke(object3, "setItem", i, Season1Features.cloneItem(list.get(i)));
        }
        Season1Features.invoke(object, "openInventory", object3);
    }

    static boolean spectate(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length < 2) {
            Season1Features.msg(object, "\u00a7cGebruik /duel spectate <player|stop>");
            return true;
        }
        if (stringArray[1].equalsIgnoreCase("stop")) {
            DuelExpansion217.stopSpectate(object);
            return true;
        }
        Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getPlayerExact", stringArray[1]);
        if (object2 == null) {
            Season1Features.msg(object, "\u00a7cSpeler niet gevonden.");
            return true;
        }
        Duels216.Match match = Duels216.matches.get(Season1Features.uuid(object2));
        if (match == null) {
            Season1Features.msg(object, "\u00a7cDeze speler zit niet in een actief duel.");
            return true;
        }
        if (Duels216.active(object)) {
            Season1Features.msg(object, "\u00a7cJe kunt niet spectaten tijdens een duel.");
            return true;
        }
        UUID uUID = Season1Features.uuid(object);
        if (!spectators.containsKey(uUID)) {
            spectators.put(uUID, new Object[]{Season1Features.invoke(object, "getLocation", new Object[0]), String.valueOf(Season1Features.invoke(object, "getGameMode", new Object[0]))});
        }
        Season1Features.invoke(object, "setGameMode", DuelRecovery216.mode("SPECTATOR"));
        Duels216.teleport(object, Season1Features.invoke(object2, "getLocation", new Object[0]));
        Season1Features.msg(object, "\u00a7bJe spectatet " + Season1Features.name(object2) + ". Gebruik /duel spectate stop om terug te gaan.");
        return true;
    }

    static void stopSpectate(Object object) {
        try {
            Object[] objectArray = spectators.remove(Season1Features.uuid(object));
            if (objectArray == null) {
                return;
            }
            Season1Features.invoke(object, "setGameMode", DuelRecovery216.mode(String.valueOf(objectArray[1])));
            Duels216.teleport(object, objectArray[0]);
            Season1Features.msg(object, "\u00a7bSpectator mode gestopt.");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static boolean stats(Object object, String string) throws Throwable {
        Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getOfflinePlayer", string);
        UUID uUID = Season1Features.uuid(object2);
        String string2 = "players." + String.valueOf(uUID);
        Season1Features.msg(object, "\u00a7b\u00a7l\u2694 DUEL STATS \u2013 " + String.valueOf(Season1Features.invoke(object2, "getName", new Object[0])));
        Season1Features.msg(object, "\u00a77Wins: \u00a7f" + Duels216.num(string2 + ".wins") + " \u00a77| Losses: \u00a7f" + Duels216.num(string2 + ".losses") + " \u00a77| Draws: \u00a7f" + Duels216.num(string2 + ".draws"));
        return true;
    }

    static void arenaHelp(Object object) {
        Season1Features.msg(object, "\u00a7b/duel arena create <naam> \u00a77| pos1/pos2 | setspawn1/setspawn2 | save | info | list | enable/disable | pregenerate | delete");
    }

    static void help(Object object) {
        Season1Features.msg(object, "\u00a7b\u00a7lOnzeSMP Duel System");
        Season1Features.msg(object, "\u00a7b/duel [player] \u00a77| accept | deny | leave | stats [player] | spectate <player>");
        if (Season1Features.perm(object, "onzesmp.admin")) {
            DuelExpansion217.arenaHelp(object);
            Season1Features.msg(object, "\u00a7b/duel kit create|save|edit|delete|list|info|preview <naam>");
        }
    }

    static {
        spectators = new HashMap<UUID, Object[]>();
        disabled = new HashSet<String>();
    }
}

