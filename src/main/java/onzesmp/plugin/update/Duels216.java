/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import onzesmp.feature.rewards.Blind204;
import onzesmp.plugin.update.DuelAnimations228;
import onzesmp.plugin.update.DuelCombat227;
import onzesmp.plugin.update.DuelExpansion217;
import onzesmp.plugin.update.DuelMenu216;
import onzesmp.plugin.update.DuelPresentation224;
import onzesmp.plugin.update.DuelRecovery216;
import onzesmp.plugin.update.DuelSetup226;
import onzesmp.plugin.update.DuelStore203;
import onzesmp.feature.rewards.Opening203;
import onzesmp.feature.rewards.Season1Features;

public final class Duels216 {
    static Object plugin;
    static Object stats;
    static Path statsPath;
    static final Map<UUID, Match> matches;
    static final Map<String, Match> arenas;
    static final Map<UUID, Invite> invites;
    static final Map<UUID, Choice> choices;
    static final Map<UUID, Long> cooldown;
    static final Set<UUID> internalTeleport;
    static final Set<UUID> restoring;
    static final Map<UUID, UUID> rematches;
    static final Set<String> EDIT;

    static Object get(String string) throws Throwable {
        return DuelStore203.get(string);
    }

    static int integer(String string, int n) throws Throwable {
        Object object = Duels216.get(string);
        return object instanceof Number ? ((Number)object).intValue() : n;
    }

    static List<String> kits(String string) throws Throwable {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object e : (List)Season1Features.invoke(DuelStore203.yaml, "getStringList", "maps." + string + ".kits")) {
            List list;
            List list2;
            String string2 = e.toString();
            Object object = Duels216.get("kits." + string2 + ".contents");
            Object object2 = Duels216.get("kits." + string2 + ".armor");
            if (!(object instanceof List) || (list2 = (List)object).size() != 36 || !(object2 instanceof List) || (list = (List)object2).size() != 4) continue;
            arrayList.add(string2);
        }
        return arrayList;
    }

    static boolean ready(String string) throws Throwable {
        String string2 = "maps." + string;
        if (Boolean.FALSE.equals(Duels216.get(string2 + ".enabled")) || DuelExpansion217.disabled.contains(string) || DuelSetup226.jobs.containsKey(string)) {
            return false;
        }
        Object object = Duels216.get(string2 + ".hoek1");
        Object object2 = Duels216.get(string2 + ".hoek2");
        Object object3 = Duels216.get(string2 + ".team1");
        Object object4 = Duels216.get(string2 + ".team2");
        if (!(DuelStore203.inside(object3, object, object2) && DuelStore203.inside(object4, object, object2) && DuelStore203.safe(object3) && DuelStore203.safe(object4))) {
            return false;
        }
        Object[] objectArray = new Object[]{object4};
        if (((Number)Season1Features.invoke(object3, "distanceSquared", objectArray)).doubleValue() < 4.0) {
            return false;
        }
        int n = Duels216.integer(string2 + ".min", 0);
        int n2 = Duels216.integer(string2 + ".max", 0);
        if (n < 1 || n2 < n || n2 > 60) {
            return false;
        }
        for (String string3 : Duels216.kits(string)) {
            if (!(Duels216.get("kits." + string3 + ".contents") instanceof List)) continue;
            return true;
        }
        return false;
    }

    static List<String> maps() throws Throwable {
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object obj : DuelStore203.keys("maps")) {
            String string = obj.toString();
            if (!Duels216.ready(string)) continue;
            arrayList.add(string);
        }
        Collections.sort(arrayList);
        return arrayList;
    }

    static boolean in(Match match, Object object) throws Throwable {
        return DuelStore203.inside(object, match.corner1, match.corner2);
    }

    static boolean reserved(Object object) throws Throwable {
        for (Match match : arenas.values()) {
            if (!Duels216.in(match, object)) continue;
            return true;
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static boolean teleport(Object object, Object object2) throws Throwable {
        UUID uUID = Season1Features.uuid(object);
        internalTeleport.add(uUID);
        try {
            boolean bl = Season1Features.invokeBoolean(object, "teleport", object2);
            return bl;
        }
        finally {
            internalTeleport.remove(uUID);
        }
    }

    static boolean active(Object object) throws Throwable {
        return matches.containsKey(Season1Features.uuid(object)) || restoring.contains(Season1Features.uuid(object));
    }

    public static void install(Object pluginObj) throws Throwable {
        plugin = pluginObj;
        DuelRecovery216.init(pluginObj);
        statsPath = ((File)Season1Features.invoke(pluginObj, "getDataFolder", new Object[0])).toPath().resolve("duel-stats216.yml");
        stats = DuelRecovery216.yaml();
        if (Files.exists(statsPath, new LinkOption[0])) {
            Season1Features.invoke(stats, "load", statsPath.toFile());
        }
        Season1Features.registerCommand("duel", Duels216::command);
        DuelMenu216.install(pluginObj);
        Season1Features.event("org.bukkit.event.player.PlayerQuitEvent", "LOWEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            Match match = matches.get(Season1Features.uuid(object2));
            if (match != null) {
                Duels216.finish(match, match.other(Season1Features.uuid(object2)), "Tegenstander heeft uitgelogd");
            }
            Duels216.attemptRestore(object2);
            invites.remove(Season1Features.uuid(object2));
            choices.remove(Season1Features.uuid(object2));
            cooldown.remove(Season1Features.uuid(object2));
        });
        Season1Features.event("org.bukkit.event.player.PlayerJoinEvent", "MONITOR", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            if (DuelRecovery216.pending(object2)) {
                restoring.add(Season1Features.uuid(object2));
            }
            Season1Features.schedule(2L, () -> Duels216.attemptRestore(object2));
        });
        Season1Features.event("org.bukkit.event.player.PlayerRespawnEvent", "MONITOR", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            Season1Features.schedule(2L, () -> Duels216.attemptRestore(object2));
        });
        Season1Features.event("org.bukkit.event.entity.PlayerDeathEvent", "HIGHEST", false, Duels216::death);
        Season1Features.event("org.bukkit.event.entity.EntityDamageEvent", "HIGHEST", false, Duels216::damage);
        Season1Features.event("org.bukkit.event.player.PlayerMoveEvent", "HIGHEST", true, Duels216::move);
        Season1Features.event("org.bukkit.event.player.PlayerTeleportEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            UUID uUID = Season1Features.uuid(object2);
            if (internalTeleport.contains(uUID)) {
                return;
            }
            Object object3 = Season1Features.invoke(object, "getTo", new Object[0]);
            Match match = matches.get(uUID);
            String string = String.valueOf(Season1Features.invoke(object, "getCause", new Object[0]));
            if (match != null && match.live && string.equals("ENDER_PEARL") && object3 != null && Duels216.in(match, object3)) {
                Season1Features.invoke(object, "setCancelled", false);
                return;
            }
            if (Duels216.active(object2) || Duels216.reserved(object3)) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.player.PlayerCommandPreprocessEvent", "LOWEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            if (!Duels216.active(object2)) {
                return;
            }
            String string = String.valueOf(Season1Features.invoke(object, "getMessage", new Object[0])).trim().toLowerCase(Locale.ROOT);
            if (!string.equals("/duel leave") && !string.equals("/onzesmpbeta:duel leave")) {
                Season1Features.invoke(object, "setCancelled", true);
                Season1Features.msg(object2, "\u00a7cTijdens een duel: /duel leave om te stoppen.");
            }
        });
        for (String object3 : List.of("InventoryClickEvent", "InventoryDragEvent")) {
            Season1Features.event("org.bukkit.event.inventory." + object3, "HIGHEST", false, object -> {
                Object object2 = Season1Features.invoke(object, "getWhoClicked", new Object[0]);
                if (!Duels216.active(object2)) {
                    return;
                }
                if (restoring.contains(Season1Features.uuid(object2)) || !Set.of("CRAFTING", "CREATIVE").contains(String.valueOf(Season1Features.invoke(Season1Features.invoke(object, "getView", new Object[0]), "getType", new Object[0])))) {
                    Season1Features.invoke(object, "setCancelled", true);
                }
            });
        }
        Season1Features.event("org.bukkit.event.inventory.InventoryOpenEvent", "HIGHEST", false, object -> {
            if (Duels216.active(Season1Features.invoke(object, "getPlayer", new Object[0]))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.player.PlayerDropItemEvent", "HIGHEST", false, object -> {
            if (Duels216.active(Season1Features.invoke(object, "getPlayer", new Object[0]))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.entity.EntityPickupItemEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
            if (Season1Features.isPlayer(object2) && Duels216.active(object2)) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.player.PlayerPickupArrowEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getArrow", new Object[0]);
            for (Match match : arenas.values()) {
                if (!match.projectiles.contains(object2)) continue;
                Season1Features.invoke(object, "setCancelled", true);
                return;
            }
        });
        Season1Features.event("org.bukkit.event.player.PlayerInteractEntityEvent", "LOWEST", false, object -> {
            if (Duels216.active(Season1Features.invoke(object, "getPlayer", new Object[0]))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        DuelCombat227.install();
        for (String string : List.of("PlayerBucketEmptyEvent", "PlayerBucketFillEvent")) {
            Season1Features.event("org.bukkit.event.player." + string, "HIGHEST", false, object -> {
                if (Duels216.active(Season1Features.invoke(object, "getPlayer", new Object[0])) || Duels216.reserved(Season1Features.invoke(Season1Features.invoke(object, "getBlockClicked", new Object[0]), "getLocation", new Object[0]))) {
                    Season1Features.invoke(object, "setCancelled", true);
                }
            });
        }
        Season1Features.event("org.bukkit.event.entity.EntityExplodeEvent", "HIGHEST", false, object -> {
            List list = (List)Season1Features.invoke(object, "blockList", new Object[0]);
            for (Object e : new ArrayList(list)) {
                if (!Duels216.reserved(Season1Features.invoke(e, "getLocation", new Object[0]))) continue;
                list.remove(e);
            }
        });
        Season1Features.event("org.bukkit.event.block.BlockExplodeEvent", "HIGHEST", false, object -> {
            List list = (List)Season1Features.invoke(object, "blockList", new Object[0]);
            for (Object e : new ArrayList(list)) {
                if (!Duels216.reserved(Season1Features.invoke(e, "getLocation", new Object[0]))) continue;
                list.remove(e);
            }
        });
        Season1Features.event("org.bukkit.event.entity.ProjectileLaunchEvent", "HIGHEST", false, object -> {
            Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
            Object object3 = Season1Features.invoke(object2, "getShooter", new Object[0]);
            if (object3 == null || !Season1Features.isPlayer(object3)) {
                return;
            }
            Match match = matches.get(Season1Features.uuid(object3));
            if (match != null) {
                if (!match.live || match.projectiles.size() >= 128) {
                    Season1Features.invoke(object, "setCancelled", true);
                    return;
                }
                match.projectiles.add(object2);
                if (String.valueOf(Season1Features.invoke(object2, "getType", new Object[0])).equals("ENDER_PEARL")) {
                    Season1Features.schedule(60L, () -> {
                        try {
                            if (match.projectiles.remove(object2) && Season1Features.invokeBoolean(object2, "isValid", new Object[0])) {
                                Season1Features.invoke(object2, "remove", new Object[0]);
                            }
                        }
                        catch (Throwable throwable) {
                            // empty catch block
                        }
                    });
                }
            }
        });
        for (String string : List.of("BlockIgniteEvent", "BlockBurnEvent", "BlockSpreadEvent", "BlockFromToEvent")) {
            Season1Features.event("org.bukkit.event.block." + string, "HIGHEST", false, object -> {
                if (Duels216.reserved(Season1Features.invoke(Season1Features.invoke(object, "getBlock", new Object[0]), "getLocation", new Object[0]))) {
                    Season1Features.invoke(object, "setCancelled", true);
                }
                if (string.equals("BlockFromToEvent") && Duels216.reserved(Season1Features.invoke(Season1Features.invoke(object, "getToBlock", new Object[0]), "getLocation", new Object[0]))) {
                    Season1Features.invoke(object, "setCancelled", true);
                }
            });
        }
        Season1Features.event("org.bukkit.event.entity.EntityChangeBlockEvent", "HIGHEST", false, object -> {
            if (Duels216.reserved(Season1Features.invoke(Season1Features.invoke(object, "getBlock", new Object[0]), "getLocation", new Object[0]))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
        });
        Season1Features.event("org.bukkit.event.server.PluginDisableEvent", "MONITOR", false, object -> {
            if (Season1Features.invoke(object, "getPlugin", new Object[0]) == plugin) {
                for (Match object2 : new HashSet<Match>(matches.values())) {
                    Duels216.finish(object2, null, "Server stopt");
                }
                for (Object object2 : Opening203.online()) {
                    Duels216.attemptRestore(object2);
                }
            }
        });
        Object object4 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        Runnable tickRunner = () -> Duels216.tick();
        Season1Features.invoke(object4, "runTaskTimer", pluginObj, tickRunner, 20L, 20L);
        for (Object object3 : Opening203.online()) {
            Duels216.attemptRestore(object3);
        }
    }

    static void attemptRestore(Object object) {
        try {
            if (!DuelRecovery216.pending(object)) {
                restoring.remove(Season1Features.uuid(object));
                return;
            }
            restoring.add(Season1Features.uuid(object));
            if (DuelRecovery216.restore(object)) {
                restoring.remove(Season1Features.uuid(object));
                Season1Features.msg(object, "\u00a7bJe eigen uitrusting is hersteld.");
            }
        }
        catch (Throwable throwable) {
            try {
                restoring.add(Season1Features.uuid(object));
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
            Season1Features.log("Duelherstel blijft bewaard: " + String.valueOf(throwable));
            Season1Features.msg(object, "\u00a7cDuelherstel wacht op staff. Je backup is bewaard.");
        }
    }

    static boolean available(Object object) throws Throwable {
        if (object == null || !Season1Features.invokeBoolean(object, "isOnline", new Object[0]) || Season1Features.invokeBoolean(object, "isDead", new Object[0]) || Duels216.active(object) || DuelRecovery216.pending(object)) {
            return false;
        }
        if (!String.valueOf(Season1Features.invoke(object, "getGameMode", new Object[0])).equals("SURVIVAL") || Season1Features.invokeBoolean(object, "isInsideVehicle", new Object[0])) {
            return false;
        }
        if (Season1Features.inStaffMode(Season1Features.uuid(object))) {
            return false;
        }
        Object object2 = Season1Features.field(plugin, "eventManager");
        if (object2 != null && Season1Features.invokeBoolean(object2, "isParticipant", Season1Features.uuid(object))) {
            return false;
        }
        Object object3 = Season1Features.field(plugin, "jailManager");
        return object3 == null || !Season1Features.invokeBoolean(object3, "isJailed", Season1Features.uuid(object));
    }

    static Choice choice(Object object) throws Throwable {
        Choice choice = choices.computeIfAbsent(Season1Features.uuid(object), uUID -> new Choice());
        List<String> list = Duels216.maps();
        if (!list.contains(choice.map)) {
            String string = choice.map = list.isEmpty() ? null : list.get(0);
        }
        if (choice.map != null) {
            List<String> list2 = Duels216.kits(choice.map);
            if (!list2.contains(choice.kit)) {
                choice.kit = list2.isEmpty() ? null : list2.get(0);
            }
            choice.minutes = Math.max(Duels216.integer("maps." + choice.map + ".min", 1), Math.min(choice.minutes, Duels216.integer("maps." + choice.map + ".max", 10)));
        }
        return choice;
    }

    static boolean command(Object object, String[] stringArray) throws Throwable {
        if (!Season1Features.isPlayer(object)) {
            Season1Features.msg(object, "\u00a7cGebruik /duel in het spel.");
            return true;
        }
        if (!Season1Features.perm(object, "onzesmp.player") && !Season1Features.perm(object, "onzesmp.admin")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming.");
            return true;
        }
        String string = stringArray.length == 0 ? "" : stringArray[0].toLowerCase(Locale.ROOT);
        UUID uUID = Season1Features.uuid(object);
        if (string.equals("leave")) {
            Match match = matches.get(uUID);
            if (match != null) {
                Duels216.finish(match, match.other(uUID), "Tegenstander heeft opgegeven");
            } else {
                Duels216.attemptRestore(object);
            }
            return true;
        }
        if (string.equals("stop") && Season1Features.perm(object, "onzesmp.admin")) {
            if (stringArray.length == 2 && stringArray[1].equalsIgnoreCase("all")) {
                for (Match match : new HashSet<Match>(matches.values())) {
                    Duels216.finish(match, null, "Gestopt door staff");
                }
                return true;
            }
            Season1Features.msg(object, "\u00a7b/duel stop all");
            return true;
        }
        if (Duels216.active(object)) {
            Season1Features.msg(object, "\u00a7cGebruik /duel leave om je duel te verlaten.");
            return true;
        }
        if (EDIT.contains(string)) {
            if (!arenas.isEmpty()) {
                Season1Features.msg(object, "\u00a7cPas arena's en kits aan wanneer er geen duels actief zijn.");
                return true;
            }
            boolean bl = DuelStore203.command(object, stringArray);
            if (Set.of("setmap", "edit", "allowkit", "settime", "setspawn").contains(string) && DuelStore203.editors.containsKey(uUID)) {
                DuelMenu216.editor(object);
            }
            return bl;
        }
        if (string.equals("accept")) {
            Duels216.accept(object);
            return true;
        }
        if (string.equals("deny")) {
            Invite invite = invites.remove(uUID);
            Season1Features.msg(object, "\u00a77Uitnodiging geweigerd.");
            if (invite != null) {
                Duels216.tell(invite.from, "\u00a77Je dueluitnodiging is geweigerd.");
            }
            return true;
        }
        if (string.equals("stats")) {
            String string2 = "players." + String.valueOf(uUID);
            Season1Features.msg(object, "\u00a7bDuels: \u00a7f" + Duels216.num(string2 + ".wins") + " gewonnen / " + Duels216.num(string2 + ".losses") + " verloren / " + Duels216.num(string2 + ".draws") + " gelijk");
            return true;
        }
        if (string.equals("rematch")) {
            Choice choice = Duels216.choice(object);
            choice.target = rematches.get(uUID);
            Duels216.invite(object, choice);
            return true;
        }
        if (string.equals("help")) {
            Season1Features.msg(object, "\u00a7b/duel [speler] \u00a77| \u00a7b/duel accept \u00a77| \u00a7b/duel deny \u00a77| \u00a7b/duel leave \u00a77| \u00a7b/duel stats \u00a77| \u00a7b/duel rematch");
            if (Season1Features.perm(object, "onzesmp.admin")) {
                Season1Features.msg(object, "\u00a77Beheer: setprot, setmap, edit map, create kit, setkit, setspawn team1/team2, allowkit, settime, info.");
            }
            return true;
        }
        Choice choice = Duels216.choice(object);
        if (stringArray.length == 1) {
            Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getPlayerExact", stringArray[0]);
            if (object2 == null) {
                Season1Features.msg(object, "\u00a7cSpeler niet gevonden. Gebruik /duel help.");
                return true;
            }
            choice.target = Season1Features.uuid(object2);
        } else if (stringArray.length > 1) {
            Season1Features.msg(object, "\u00a7bGebruik /duel [speler].");
            return true;
        }
        DuelMenu216.open(object);
        return true;
    }

    static Object player(UUID uUID) throws Throwable {
        return uUID == null ? null : Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getPlayer", uUID);
    }

    static void tell(UUID uUID, String string) throws Throwable {
        Object object = Duels216.player(uUID);
        if (object != null) {
            Season1Features.msg(object, string);
        }
    }

    static void invite(Object object, Choice choice) throws Throwable {
        if (Opening203.freezeAll || Blind204.active()) {
            Season1Features.msg(object, "\u00a7cDuels zijn uit tijdens de opening.");
            return;
        }
        Object object2 = Duels216.player(choice.target);
        if (!Duels216.available(object) || !Duels216.available(object2) || Season1Features.uuid(object).equals(choice.target)) {
            Season1Features.msg(object, "\u00a7cKies een andere beschikbare speler in survival.");
            return;
        }
        if (choice.map == null || choice.kit == null || !Duels216.ready(choice.map) || !Duels216.kits(choice.map).contains(choice.kit)) {
            Season1Features.msg(object, "\u00a7cEr is nog geen complete arena met kit beschikbaar.");
            return;
        }
        if (choice.minutes < Duels216.integer("maps." + choice.map + ".min", 1) || choice.minutes > Duels216.integer("maps." + choice.map + ".max", 60) || !List.of(Integer.valueOf(1), Integer.valueOf(3), Integer.valueOf(5), Integer.valueOf(7)).contains(choice.rounds)) {
            Season1Features.msg(object, "\u00a7cKies geldige rondes en tijd via /duel.");
            return;
        }
        long l = System.currentTimeMillis();
        if (cooldown.getOrDefault(Season1Features.uuid(object), 0L) > l) {
            Season1Features.msg(object, "\u00a7cWacht 5 seconden tussen uitnodigingen.");
            return;
        }
        if (invites.containsKey(choice.target) && Duels216.invites.get((Object)choice.target).until > l) {
            Season1Features.msg(object, "\u00a7cDeze speler heeft al een openstaande uitnodiging.");
            return;
        }
        invites.entrySet().removeIf(entry -> ((Invite)entry.getValue()).from.equals(Duels216.safeId(object)));
        invites.put(choice.target, new Invite(Season1Features.uuid(object), choice.target, choice.map, choice.kit, choice.minutes, choice.rounds, l + 60000L));
        cooldown.put(Season1Features.uuid(object), l + 5000L);
        Season1Features.invoke(object, "closeInventory", new Object[0]);
        Season1Features.msg(object, "\u00a7bUitnodiging verstuurd naar \u00a7f" + Season1Features.name(object2) + "\u00a7b. Je krijgt bericht zodra die reageert.");
        DuelPresentation224.sound(object, "minecraft:block.note_block.pling", 0.6f, 1.4f);
        DuelPresentation224.sound(object2, "minecraft:block.note_block.chime", 0.7f, 1.2f);
        DuelPresentation224.screen(object2, "\u00a7b\u00a7lDUELUITNODIGING", "\u00a7f" + Season1Features.name(object) + " \u00a77daagt je uit \u2022 /duel", 50);
        Season1Features.msg(object2, "\u00a7b" + Season1Features.name(object) + " daagt je uit! \u00a7f" + choice.map + " / " + choice.kit + " / " + choice.minutes + " min / best-of-" + choice.rounds);
        Season1Features.msg(object2, "\u00a7a/duel accept \u00a77om te accepteren, \u00a7c/duel deny \u00a77om te weigeren.");
    }

    static UUID safeId(Object object) {
        try {
            return Season1Features.uuid(object);
        }
        catch (Throwable throwable) {
            throw new IllegalStateException(throwable);
        }
    }

    static boolean overlaps(Match match) throws Throwable {
        for (Match match2 : arenas.values()) {
            if (!Objects.equals(Season1Features.invoke(match.corner1, "getWorld", new Object[0]), Season1Features.invoke(match2.corner1, "getWorld", new Object[0]))) continue;
            boolean bl = true;
            for (String string : List.of("getBlockX", "getBlockY", "getBlockZ")) {
                int n = ((Number)Season1Features.invoke(match.corner1, string, new Object[0])).intValue();
                int n2 = ((Number)Season1Features.invoke(match.corner2, string, new Object[0])).intValue();
                int n3 = ((Number)Season1Features.invoke(match2.corner1, string, new Object[0])).intValue();
                int n4 = ((Number)Season1Features.invoke(match2.corner2, string, new Object[0])).intValue();
                if (Math.max(n, n2) >= Math.min(n3, n4) && Math.max(n3, n4) >= Math.min(n, n2)) continue;
                bl = false;
            }
            if (!bl) continue;
            return true;
        }
        return false;
    }

    static void accept(Object object) throws Throwable {
        Invite invite = invites.remove(Season1Features.uuid(object));
        if (invite == null || invite.until < System.currentTimeMillis()) {
            Season1Features.msg(object, "\u00a7cGeen geldige uitnodiging.");
            return;
        }
        Object object2 = Duels216.player(invite.from);
        if (!Duels216.available(object2) || !Duels216.available(object) || Opening203.freezeAll || Blind204.active() || !Duels216.ready(invite.map) || !Duels216.kits(invite.map).contains(invite.kit) || invite.minutes < Duels216.integer("maps." + invite.map + ".min", 1) || invite.minutes > Duels216.integer("maps." + invite.map + ".max", 60)) {
            Season1Features.msg(object, "\u00a7cDit duel kan nu niet starten.");
            return;
        }
        Match match = new Match(object2, object, invite);
        if (arenas.containsKey(invite.map) || Duels216.overlaps(match)) {
            Season1Features.msg(object, "\u00a7cDe arena is bezet.");
            return;
        }
        for (Object object3 : Opening203.online()) {
            if (Season1Features.uuid(object3).equals(match.aid) || Season1Features.uuid(object3).equals(match.bid) || !Duels216.in(match, Season1Features.invoke(object3, "getLocation", new Object[0]))) continue;
            Season1Features.msg(object, "\u00a7cEr staat nog iemand in de arena.");
            return;
        }
        Season1Features.invoke(object2, "closeInventory", new Object[0]);
        Season1Features.invoke(object, "closeInventory", new Object[0]);
        if (!Duels216.empty(Season1Features.invoke(object2, "getItemOnCursor", new Object[0])) || !Duels216.empty(Season1Features.invoke(object, "getItemOnCursor", new Object[0]))) {
            Season1Features.msg(object, "\u00a7cMaak eerst beide cursors leeg.");
            return;
        }
        try {
            Season1Features.invoke(object2, "performCommand", "pvp on");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        try {
            Season1Features.invoke(object, "performCommand", "pvp on");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        DuelRecovery216.capture(object2);
        try {
            DuelRecovery216.capture(object);
        }
        catch (Throwable throwable) {
            Files.deleteIfExists(DuelRecovery216.file(object2));
            throw throwable;
        }
        matches.put(match.aid, match);
        matches.put(match.bid, match);
        arenas.put(match.map, match);
        try {
            Duels216.round(match);
        }
        catch (Throwable throwable) {
            Duels216.finish(match, null, "Start mislukt");
            throw throwable;
        }
    }

    static boolean empty(Object object) throws Throwable {
        return object == null || String.valueOf(Season1Features.invoke(object, "getType", new Object[0])).equals("AIR");
    }

    static void equip(Object object, String string) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getInventory", new Object[0]);
        Season1Features.invoke(object2, "clear", new Object[0]);
        Season1Features.invoke(object, "setItemOnCursor", new Object[]{null});
        Season1Features.invoke(object2, "setStorageContents", DuelRecovery216.items(Duels216.get("kits." + string + ".contents"), 36));
        Season1Features.invoke(object2, "setArmorContents", DuelRecovery216.items(Duels216.get("kits." + string + ".armor"), 4));
        Season1Features.invoke(object2, "setItemInOffHand", Season1Features.cloneItem(Duels216.get("kits." + string + ".offhand")));
        DuelRecovery216.clearEffects(object);
        Season1Features.invoke(object, "setGameMode", DuelRecovery216.mode("SURVIVAL"));
        Season1Features.invoke(object, "setHealth", ((Number)Season1Features.invoke(object, "getMaxHealth", new Object[0])).doubleValue());
        Season1Features.invoke(object, "setFoodLevel", 20);
        Season1Features.invoke(object, "setSaturation", Float.valueOf(20.0f));
        Season1Features.invoke(object, "setFireTicks", 0);
        Season1Features.invoke(object, "setFallDistance", Float.valueOf(0.0f));
        Season1Features.invoke(object, "setAbsorptionAmount", 0.0);
        Season1Features.invoke(object, "setNoDamageTicks", 0);
    }

    static void clearProjectiles(Match match) {
        DuelCombat227.clearWebs(match);
        for (Object object : match.projectiles) {
            try {
                Season1Features.invoke(object, "remove", new Object[0]);
            }
            catch (Throwable throwable) {}
        }
        match.projectiles.clear();
    }

    static void title(Object object, String string, String string2) {
        try {
            Season1Features.invoke(object, "sendTitle", string, string2, 0, 22, 0);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    static void later(Match match, long l, Runnable runnable) throws Throwable {
        Object[] objectArray = new Object[1];
        Object object = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        Runnable phaseTask = () -> {
            match.phaseTasks.remove(objectArray[0]);
            if (!match.done) {
                runnable.run();
            }
        };
        objectArray[0] = Season1Features.invoke(object, "runTaskLater", plugin, phaseTask, l);
        match.phaseTasks.add(objectArray[0]);
    }

    static void round(Match match) throws Throwable {
        match.live = false;
        match.pendingRound = true;
        match.lastHudSeconds = -1L;
        match.countdownShown = 3;
        ++match.phase;
        Duels216.clearProjectiles(match);
        Duels216.equip(match.a, match.kit);
        Duels216.equip(match.b, match.kit);
        if (!(DuelStore203.safe(match.spawn1) && DuelStore203.safe(match.spawn2) && Duels216.teleport(match.a, match.spawn1) && Duels216.teleport(match.b, match.spawn2))) {
            throw new IllegalStateException("Duelspawn niet veilig of teleport geweigerd");
        }
        int n = match.phase;
        if (match.played == 0) {
            DuelPresentation224.intro(match);
            Duels216.later(match, 30L, () -> Duels216.countdown(match, n, 3));
        } else {
            Duels216.countdown(match, n, 3);
        }
    }

    static void countdown(Match match, int n, int n2) {
        if (match.done || match.phase != n) {
            return;
        }
        try {
            if (n2 == 0) {
                DuelCombat227.buffs(match.a);
                DuelCombat227.buffs(match.b);
                match.pendingRound = false;
                match.live = true;
                match.countdownShown = 0;
                match.deadline = System.currentTimeMillis() + (long)match.minutes * 60000L;
                DuelPresentation224.fight(match);
                return;
            }
            match.countdownShown = n2;
            DuelPresentation224.countdown(match, n2);
            Duels216.later(match, 20L, () -> Duels216.countdown(match, n, n2 - 1));
        }
        catch (Throwable throwable) {
            Duels216.fail(match, throwable);
        }
    }

    static int winner(int n, int n2) {
        return Integer.compare(n, n2);
    }

    static boolean completed(int n, int n2, int n3, int n4) {
        return n >= n4 / 2 + 1 || n2 >= n4 / 2 + 1 || n3 >= n4;
    }

    static void roundEnd(Match match, Object object) throws Throwable {
        if (!match.live || match.done) {
            return;
        }
        match.live = false;
        ++match.played;
        if (object != null) {
            if (Season1Features.uuid(object).equals(match.aid)) {
                ++match.aw;
            } else {
                ++match.bw;
            }
        }
        Object object2 = object == null ? null : match.other(Season1Features.uuid(object));
        match.pendingRound = true;
        Duels216.clearProjectiles(match);
        if (object2 != null) {
            Season1Features.invoke(object2, "setFireTicks", 0);
            Season1Features.invoke(object2, "setFallDistance", Float.valueOf(0.0f));
            Season1Features.invoke(object2, "setGameMode", DuelRecovery216.mode("SPECTATOR"));
        }
        DuelPresentation224.roundResult(match, object);
        DuelAnimations228.play(match, object, object2);
        DuelPresentation224.pause(match, 5);
        for (int i = 4; i >= 1; --i) {
            int n = i;
            Duels216.later(match, (5 - i) * 20, () -> DuelPresentation224.pause(match, n));
        }
        Duels216.later(match, 100L, () -> {
            try {
                if (Duels216.completed(match.aw, match.bw, match.played, match.rounds)) {
                    int n = Duels216.winner(match.aw, match.bw);
                    Duels216.finish(match, n > 0 ? match.a : (n < 0 ? match.b : null), "Duel afgelopen");
                } else {
                    Duels216.round(match);
                }
            }
            catch (Throwable throwable) {
                Duels216.fail(match, throwable);
            }
        });
    }

    static boolean holdsTotem(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getInventory", new Object[0]);
        for (String string : List.of("getItemInMainHand", "getItemInOffHand")) {
            Object object3 = Season1Features.invoke(object2, string, new Object[0]);
            if (object3 == null || !"TOTEM_OF_UNDYING".equals(String.valueOf(Season1Features.invoke(object3, "getType", new Object[0]))) || ((Number)Season1Features.invoke(object3, "getAmount", new Object[0])).intValue() <= 0) continue;
            return true;
        }
        return false;
    }

    static void loseRound(Match match, Object object) throws Throwable {
        if (!match.live || match.done || match.pendingRound) {
            return;
        }
        Object object2 = match.other(Season1Features.uuid(object));
        match.live = false;
        match.pendingRound = true;
        Duels216.later(match, 1L, () -> {
            try {
                match.pendingRound = false;
                match.live = true;
                Duels216.roundEnd(match, object2);
            }
            catch (Throwable throwable) {
                Duels216.fail(match, throwable);
            }
        });
    }

    static void death(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
        if (!Duels216.active(object2)) {
            return;
        }
        Season1Features.invoke(object, "setCancelled", true);
        Season1Features.invoke(object, "setReviveHealth", 1.0);
        Season1Features.invoke(object, "setShouldPlayDeathSound", false);
        ((List)Season1Features.invoke(object, "getDrops", new Object[0])).clear();
        Season1Features.invoke(object, "setDroppedExp", 0);
        Season1Features.invoke(object, "setKeepInventory", true);
        Season1Features.invoke(object, "setKeepLevel", true);
        Match match = matches.get(Season1Features.uuid(object2));
        if (match != null) {
            Duels216.loseRound(match, object2);
        }
    }

    static void damage(Object object) throws Throwable {
        double d;
        Match match;
        Object object2 = Season1Features.invoke(object, "getEntity", new Object[0]);
        Object object3 = null;
        try {
            object3 = Season1Features.invoke(object, "getDamager", new Object[0]);
            if (object3 != null && !Season1Features.isPlayer(object3)) {
                try {
                    object3 = Season1Features.invoke(object3, "getShooter", new Object[0]);
                }
                catch (Throwable throwable) {
                    object3 = null;
                }
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        Match match2 = object3 != null && Season1Features.isPlayer(object3) ? matches.get(Season1Features.uuid(object3)) : null;
        Match match3 = match = Season1Features.isPlayer(object2) ? matches.get(Season1Features.uuid(object2)) : null;
        if (match == null) {
            if (match2 != null || Season1Features.isPlayer(object2) && restoring.contains(Season1Features.uuid(object2))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
            return;
        }
        if (!match.live || match.done) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        if (object3 != null && (match2 != match || Season1Features.uuid(object3).equals(Season1Features.uuid(object2)))) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        String string = String.valueOf(Season1Features.invoke(object, "getCause", new Object[0]));
        if (Set.of("BLOCK_EXPLOSION", "ENTITY_EXPLOSION").contains(string)) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        if (match2 == match && Duels216.in(match, Season1Features.invoke(object2, "getLocation", new Object[0])) && Duels216.in(match, Season1Features.invoke(object3, "getLocation", new Object[0]))) {
            Season1Features.invoke(object, "setCancelled", false);
        }
        if (Season1Features.invokeBoolean(object, "isCancelled", new Object[0])) {
            return;
        }
        double d2 = ((Number)Season1Features.invoke(object, "getFinalDamage", new Object[0])).doubleValue();
        if (d2 >= (d = ((Number)Season1Features.invoke(object2, "getHealth", new Object[0])).doubleValue())) {
            if (Duels216.holdsTotem(object2)) {
                return;
            }
            Season1Features.invoke(object, "setCancelled", true);
            try {
                Duels216.loseRound(match, object2);
            }
            catch (Throwable throwable) {
                Duels216.fail(match, throwable);
            }
        }
    }

    static void move(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        if (internalTeleport.contains(Season1Features.uuid(object2))) {
            return;
        }
        Object object3 = Season1Features.invoke(object, "getTo", new Object[0]);
        if (object3 == null) {
            return;
        }
        Match match = matches.get(Season1Features.uuid(object2));
        if (restoring.contains(Season1Features.uuid(object2))) {
            Season1Features.invoke(object, "setCancelled", true);
            return;
        }
        if (match == null) {
            if (Duels216.reserved(object3) && !DuelExpansion217.spectators.containsKey(Season1Features.uuid(object2))) {
                Season1Features.invoke(object, "setCancelled", true);
            }
            return;
        }
        boolean bl = String.valueOf(Season1Features.invoke(object2, "getGameMode", new Object[0])).equals("SPECTATOR");
        if (!match.live && !bl || !Duels216.in(match, object3)) {
            Object object4 = Season1Features.invoke(object, "getFrom", new Object[0]);
            Object object5 = Season1Features.invoke(object4, "clone", new Object[0]);
            Season1Features.invoke(object5, "setYaw", Season1Features.invoke(object3, "getYaw", new Object[0]));
            Season1Features.invoke(object5, "setPitch", Season1Features.invoke(object3, "getPitch", new Object[0]));
            Season1Features.invoke(object, "setTo", object5);
        }
    }

    static void announce(Match match, String string) {
        Season1Features.msg(match.a, string);
        Season1Features.msg(match.b, string);
    }

    static long num(String string) throws Throwable {
        return ((Number)Season1Features.invoke(stats, "getLong", string, 0L)).longValue();
    }

    static void increment(UUID uUID, String string) throws Throwable {
        String string2 = "players." + String.valueOf(uUID) + "." + string;
        Season1Features.invoke(stats, "set", string2, Duels216.num(string2) + 1L);
    }

    static void finish(Match match, Object object, String string) {
        if (match.done) {
            return;
        }
        match.done = true;
        match.live = false;
        Duels216.clearProjectiles(match);
        ++match.phase;
        for (Object arrayList : new ArrayList<Object>(match.phaseTasks)) {
            try {
                Season1Features.invoke(arrayList, "cancel", new Object[0]);
            }
            catch (Throwable throwable) {}
        }
        match.phaseTasks.clear();
        matches.remove(match.aid);
        matches.remove(match.bid);
        arenas.remove(match.map, match);
        for (UUID uUID : new ArrayList<UUID>(DuelExpansion217.spectators.keySet())) {
            try {
                Object object2 = Duels216.player(uUID);
                if (object2 == null || !Duels216.in(match, Season1Features.invoke(object2, "getLocation", new Object[0]))) continue;
                DuelExpansion217.stopSpectate(object2);
            }
            catch (Throwable throwable) {
                Season1Features.log("Duelkijker terugsturen: " + String.valueOf(throwable));
            }
        }
        rematches.put(match.aid, match.bid);
        rematches.put(match.bid, match.aid);
        Duels216.announce(match, "\u00a7b" + string + ". \u00a7f" + match.aw + " - " + match.bw);
        if (object != null) {
            try {
                Duels216.announce(match, "\u00a7aWinnaar: " + Season1Features.name(object));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        for (Object object3 : List.of(match.a, match.b)) {
            Duels216.attemptRestore(object3);
        }
        if (string.equals("Server stopt") || string.equals("Start mislukt") || string.equals("Gestopt door staff")) {
            return;
        }
        DuelPresentation224.finish(match, object);
        try {
            Object object3;
            if (object == null) {
                Duels216.increment(match.aid, "draws");
                Duels216.increment(match.bid, "draws");
            } else {
                object3 = Season1Features.uuid(object);
                UUID uUID = ((UUID)object3).equals(match.aid) ? match.bid : match.aid;
                Duels216.increment((UUID)object3, "wins");
                Duels216.increment(uUID, "losses");
            }
            object3 = System.currentTimeMillis() + " | " + String.valueOf(match.aid) + " vs " + String.valueOf(match.bid) + " | " + match.map + " | " + match.aw + "-" + match.bw + " | " + string;
            ArrayList<Object> arrayList = new ArrayList<Object>((List)Season1Features.invoke(stats, "getStringList", "history"));
            arrayList.add(object3);
            while (arrayList.size() > 200) {
                arrayList.remove(0);
            }
            Season1Features.invoke(stats, "set", "history", arrayList);
            DuelRecovery216.write(stats, statsPath);
            if (object != null) {
                for (int i = 0; i < DuelAnimations228.WINS.length; ++i) {
                    if (DuelAnimations228.wins(object) != (long)DuelAnimations228.WINS[i]) continue;
                    Season1Features.msg(object, "\u00a7dAnimaties vrijgespeeld: \u00a7f" + DuelAnimations228.KILLS[i] + " \u00a77en \u00a7f" + DuelAnimations228.DEATHS[i] + "\u00a77. Kies met \u00a7d/duel animaties\u00a77!");
                }
            }
        }
        catch (Throwable throwable) {
            Season1Features.log("Duelstatistieken konden niet worden opgeslagen: " + String.valueOf(throwable));
        }
    }

    static void fail(Match match, Throwable throwable) {
        Season1Features.log("Duel afgebroken: " + String.valueOf(throwable));
        Duels216.finish(match, null, "Start mislukt");
    }

    static void tick() {
        long l = System.currentTimeMillis();
        for (Invite object : new ArrayList<Invite>(invites.values())) {
            if (object.until >= l || !invites.remove(object.to, object)) continue;
            try {
                Duels216.tell(object.from, "\u00a77Je dueluitnodiging is verlopen. Stuur gerust een nieuwe via /duel.");
                Duels216.tell(object.to, "\u00a77De dueluitnodiging is verlopen.");
            }
            catch (Throwable throwable) {
                Season1Features.log("Dueluitnodiging: " + String.valueOf(throwable));
            }
        }
        cooldown.entrySet().removeIf(entry -> (Long)entry.getValue() < l);
        for (Match match : new HashSet<Match>(matches.values())) {
            try {
                if (Opening203.freezeAll || Blind204.active()) {
                    Duels216.finish(match, null, "Gestopt door staff");
                    continue;
                }
                if (match.pendingRound || !match.live) continue;
                DuelPresentation224.hud(match, l);
                if (l < match.deadline) continue;
                Duels216.roundEnd(match, null);
            }
            catch (Throwable throwable) {
                Duels216.fail(match, throwable);
            }
        }
    }

    static {
        matches = new HashMap<UUID, Match>();
        arenas = new HashMap<String, Match>();
        invites = new HashMap<UUID, Invite>();
        choices = new HashMap<UUID, Choice>();
        cooldown = new HashMap<UUID, Long>();
        internalTeleport = new HashSet<UUID>();
        restoring = new HashSet<UUID>();
        rematches = new HashMap<UUID, UUID>();
        EDIT = Set.of("setprot", "setmap", "edit", "setspawn", "create", "setkit", "allowkit", "settime", "info");
    }

    static final class Match {
        final Object a;
        final Object b;
        final UUID aid;
        final UUID bid;
        final String map;
        final String kit;
        final int minutes;
        final int rounds;
        final Object corner1;
        final Object corner2;
        final Object spawn1;
        final Object spawn2;
        final List<Object> projectiles = new ArrayList<Object>();
        int aw;
        int bw;
        int played;
        int countdownShown;
        int phase;
        boolean live;
        boolean done;
        boolean pendingRound;
        long deadline;
        long lastHudSeconds = -1L;
        final Set<Object> phaseTasks = new HashSet<Object>();

        Match(Object object, Object object2, Invite invite) throws Throwable {
            this.a = object;
            this.b = object2;
            this.aid = Season1Features.uuid(object);
            this.bid = Season1Features.uuid(object2);
            this.map = invite.map;
            this.kit = invite.kit;
            this.minutes = invite.minutes;
            this.rounds = invite.rounds;
            this.corner1 = Duels216.get("maps." + this.map + ".hoek1");
            this.corner2 = Duels216.get("maps." + this.map + ".hoek2");
            this.spawn1 = Duels216.get("maps." + this.map + ".team1");
            this.spawn2 = Duels216.get("maps." + this.map + ".team2");
        }

        Object other(UUID uUID) {
            return this.aid.equals(uUID) ? this.b : this.a;
        }
    }

    static final class Choice {
        String map;
        String kit;
        int minutes = 3;
        int rounds = 3;
        UUID target;

        Choice() {
        }
    }

    record Invite(UUID from, UUID to, String map, String kit, int minutes, int rounds, long until) {
    }
}

