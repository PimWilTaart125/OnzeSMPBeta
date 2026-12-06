/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import onzesmp.feature.rewards.Season1Features;

public final class DuelStore203 {
    public static Object yaml;
    public static Path path;
    public static boolean healthy;
    public static final Map<UUID, String> editors;
    public static final Set<UUID> selecting;
    public static final Map<UUID, Object[]> corners;
    public static final Map<UUID, String> confirms;
    public static final Map<UUID, Long> expiry;

    public static void install(Object object2) throws Throwable {
        path = ((File)Season1Features.invoke(object2, "getDataFolder", new Object[0])).toPath().resolve("duel-editor203.yml");
        yaml = Class.forName("org.bukkit.configuration.file.YamlConfiguration").getConstructor(new Class[0]).newInstance(new Object[0]);
        if (Files.exists(path, new LinkOption[0])) {
            Season1Features.invoke(yaml, "load", path.toFile());
        }
        healthy = true;
        Season1Features.registerCommand("duel", DuelStore203::command);
        Season1Features.event("org.bukkit.event.block.BlockBreakEvent", "LOWEST", false, object -> DuelStore203.select(object));
        Season1Features.event("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", false, object -> {
            UUID uUID = Season1Features.uuid(Season1Features.invoke(object, "getPlayer", new Object[0]));
            editors.remove(uUID);
            selecting.remove(uUID);
            corners.remove(uUID);
            confirms.remove(uUID);
            expiry.remove(uUID);
        });
    }

    public static Object get(String string) throws Throwable {
        return Season1Features.invoke(yaml, "get", string);
    }

    public static void set(String string, Object object) throws Throwable {
        Season1Features.invoke(yaml, "set", string, object);
    }

    public static Set<?> keys(String string) throws Throwable {
        Object object = Season1Features.invoke(yaml, "getConfigurationSection", string);
        return object == null ? Set.of() : (Set)Season1Features.invoke(object, "getKeys", false);
    }

    public static boolean valid(String string) {
        return string.matches("[a-z0-9_-]{1,32}");
    }

    public static void save() throws Throwable {
        Files.createDirectories(path.getParent(), new FileAttribute[0]);
        Path path = Files.createTempFile(DuelStore203.path.getParent(), "duel-", ".tmp", new FileAttribute[0]);
        try {
            Season1Features.invoke(yaml, "save", path.toFile());
            Files.move(path, DuelStore203.path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (Throwable throwable) {
            healthy = false;
            throw throwable;
        }
        finally {
            Files.deleteIfExists(path);
        }
    }

    public static void select(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        UUID uUID2 = Season1Features.uuid(object2);
        if (!selecting.contains(uUID2)) {
            return;
        }
        Season1Features.invoke(object, "setCancelled", true);
        if (!Season1Features.perm(object2, "onzesmp.admin")) {
            selecting.remove(uUID2);
            return;
        }
        Object[] objectArray = corners.computeIfAbsent(uUID2, uUID -> new Object[2]);
        Object object3 = Season1Features.invoke(Season1Features.invoke(object, "getBlock", new Object[0]), "getLocation", new Object[0]);
        if (objectArray[0] == null) {
            objectArray[0] = object3;
            Season1Features.msg(object2, "\u00a7bHoek 1 opgeslagen. Selecteer hoek 2.");
            return;
        }
        if (!Objects.equals(Season1Features.invoke(objectArray[0], "getWorld", new Object[0]), Season1Features.invoke(object3, "getWorld", new Object[0]))) {
            Season1Features.msg(object2, "\u00a7cBeide hoeken moeten in dezelfde wereld liggen.");
            return;
        }
        objectArray[1] = object3;
        selecting.remove(uUID2);
        Season1Features.msg(object2, "\u00a7bGebied geselecteerd. Gebruik /duel setmap <naam>.");
    }

    public static boolean inside(Object object, Object object2, Object object3) throws Throwable {
        if (object == null || object2 == null || object3 == null) {
            return false;
        }
        if (!Objects.equals(Season1Features.invoke(object, "getWorld", new Object[0]), Season1Features.invoke(object2, "getWorld", new Object[0])) || !Objects.equals(Season1Features.invoke(object2, "getWorld", new Object[0]), Season1Features.invoke(object3, "getWorld", new Object[0]))) {
            return false;
        }
        for (String string : List.of("getBlockX", "getBlockY", "getBlockZ")) {
            int n;
            int n2;
            int n3 = ((Number)Season1Features.invoke(object, string, new Object[0])).intValue();
            if (n3 >= Math.min(n2 = ((Number)Season1Features.invoke(object2, string, new Object[0])).intValue(), n = ((Number)Season1Features.invoke(object3, string, new Object[0])).intValue()) && n3 <= Math.max(n2, n)) continue;
            return false;
        }
        return true;
    }

    public static boolean safe(Object object) throws Throwable {
        if (object == null || Season1Features.invoke(object, "getWorld", new Object[0]) == null) {
            return false;
        }
        Object object2 = Season1Features.invoke(object, "getBlock", new Object[0]);
        Object object3 = Season1Features.invoke(object2, "getRelative", 0, 1, 0);
        Object object4 = Season1Features.invoke(object2, "getRelative", 0, -1, 0);
        return Season1Features.invokeBoolean(object2, "isPassable", new Object[0]) && Season1Features.invokeBoolean(object3, "isPassable", new Object[0]) && !Season1Features.invokeBoolean(object2, "isLiquid", new Object[0]) && !Season1Features.invokeBoolean(object3, "isLiquid", new Object[0]) && Season1Features.invokeBoolean(Season1Features.invoke(object4, "getType", new Object[0]), "isSolid", new Object[0]) && !Set.of("MAGMA_BLOCK", "CAMPFIRE", "SOUL_CAMPFIRE", "CACTUS").contains(String.valueOf(Season1Features.invoke(object4, "getType", new Object[0])));
    }

    public static boolean command(Object object, String[] stringArray) throws Throwable {
        if (!Season1Features.isPlayer(object)) {
            Season1Features.msg(object, "\u00a7cAlleen spelers.");
            return true;
        }
        if (!healthy) {
            Season1Features.msg(object, "\u00a7cDuelopslag niet beschikbaar. Laat staff de console controleren.");
            return true;
        }
        if (stringArray.length == 0) {
            Season1Features.msg(object, "\u00a7bDuelmaps: \u00a7f" + String.valueOf(DuelStore203.keys("maps")));
            Season1Features.msg(object, "\u00a7eDe map-editor is beschikbaar; duelgevechten zijn in deze preview nog niet actief.");
            return true;
        }
        if (!Season1Features.perm(object, "onzesmp.admin")) {
            Season1Features.msg(object, "\u00a7cGeen toestemming voor duelbeheer.");
            return true;
        }
        UUID uUID = Season1Features.uuid(object);
        String string = stringArray[0].toLowerCase(Locale.ROOT);
        if (string.equals("setprot")) {
            selecting.add(uUID);
            corners.put(uUID, new Object[2]);
            Season1Features.msg(object, "\u00a7bSelecteer twee hoeken door blokken te breken; de geselecteerde blokken blijven staan.");
            return true;
        }
        if (string.equals("edit")) {
            if (stringArray.length == 2 && stringArray[1].equalsIgnoreCase("stop")) {
                editors.remove(uUID);
                selecting.remove(uUID);
                corners.remove(uUID);
                Season1Features.msg(object, "\u00a7bEditor afgesloten.");
                return true;
            }
            if (stringArray.length == 3 && stringArray[1].equalsIgnoreCase("map")) {
                String string2 = stringArray[2].toLowerCase(Locale.ROOT);
                if (!DuelStore203.valid(string2) || DuelStore203.get("maps." + string2) == null) {
                    Season1Features.msg(object, "\u00a7cMap bestaat niet.");
                    return true;
                }
                editors.put(uUID, string2);
                Season1Features.msg(object, "\u00a7bMap geselecteerd: " + string2);
                return true;
            }
            Season1Features.msg(object, "\u00a7e/duel edit map <naam> of /duel edit stop");
            return true;
        }
        if (string.equals("setmap") && stringArray.length == 2) {
            String string3 = stringArray[1].toLowerCase(Locale.ROOT);
            Object[] objectArray = corners.get(uUID);
            if (!DuelStore203.valid(string3)) {
                Season1Features.msg(object, "\u00a7cGebruik 1-32 letters, cijfers, - of _.");
                return true;
            }
            if (DuelStore203.get("maps." + string3) != null) {
                Season1Features.msg(object, "\u00a7cMap bestaat al; gebruik /duel edit map " + string3);
                return true;
            }
            if (objectArray == null || objectArray[0] == null || objectArray[1] == null) {
                Season1Features.msg(object, "\u00a7cSelecteer eerst beide hoeken met /duel setprot.");
                return true;
            }
            DuelStore203.set("maps." + string3 + ".hoek1", objectArray[0]);
            DuelStore203.set("maps." + string3 + ".hoek2", objectArray[1]);
            DuelStore203.set("maps." + string3 + ".min", 1);
            DuelStore203.set("maps." + string3 + ".max", 10);
            DuelStore203.save();
            editors.put(uUID, string3);
            Season1Features.msg(object, "\u00a7bMap opgeslagen. Stel team1/team2, kits en tijd in.");
            return true;
        }
        if (string.equals("create") && stringArray.length == 3 && stringArray[1].equalsIgnoreCase("kit")) {
            if (!DuelStore203.valid(stringArray[2].toLowerCase(Locale.ROOT))) {
                Season1Features.msg(object, "\u00a7cOngeldige kitnaam.");
                return true;
            }
            Season1Features.msg(object, "\u00a7bStel je inventaris, hotbar, armor en offhand samen. Gebruik /duel setkit " + stringArray[2].toLowerCase(Locale.ROOT));
            return true;
        }
        if (string.equals("setkit") && (stringArray.length == 2 || stringArray.length == 3)) {
            String string4 = stringArray[1].toLowerCase(Locale.ROOT);
            if (!DuelStore203.valid(string4)) {
                Season1Features.msg(object, "\u00a7cOngeldige kitnaam.");
                return true;
            }
            if (!(DuelStore203.get("kits." + string4) == null || stringArray.length == 3 && stringArray[2].equalsIgnoreCase("bevestig") && string4.equals(confirms.get(uUID)) && System.currentTimeMillis() < expiry.getOrDefault(uUID, 0L))) {
                confirms.put(uUID, string4);
                expiry.put(uUID, System.currentTimeMillis() + 30000L);
                Season1Features.msg(object, "\u00a7eKit bestaat al. Bevestig binnen 30 seconden: /duel setkit " + string4 + " bevestig");
                return true;
            }
            Object object2 = Season1Features.invoke(object, "getInventory", new Object[0]);
            DuelStore203.set("kits." + string4 + ".contents", Season1Features.elements(Season1Features.cloneArray(Season1Features.invoke(object2, "getStorageContents", new Object[0]))));
            DuelStore203.set("kits." + string4 + ".armor", Season1Features.elements(Season1Features.cloneArray(Season1Features.invoke(object2, "getArmorContents", new Object[0]))));
            DuelStore203.set("kits." + string4 + ".offhand", Season1Features.cloneItem(Season1Features.invoke(object2, "getItemInOffHand", new Object[0])));
            DuelStore203.save();
            confirms.remove(uUID);
            expiry.remove(uUID);
            Season1Features.msg(object, "\u00a7bKit permanent opgeslagen: " + string4);
            return true;
        }
        String string5 = editors.get(uUID);
        if (string.equals("info")) {
            if (stringArray.length == 2) {
                string5 = stringArray[1].toLowerCase(Locale.ROOT);
            }
            if (string5 == null || !DuelStore203.valid(string5) || DuelStore203.get("maps." + string5) == null) {
                Season1Features.msg(object, "\u00a7cMap niet gevonden.");
                return true;
            }
            Season1Features.msg(object, "\u00a7bMap " + string5 + " \u00a77| Kits: " + String.valueOf(DuelStore203.get("maps." + string5 + ".kits")) + " | Tijd: " + String.valueOf(DuelStore203.get("maps." + string5 + ".min")) + "-" + String.valueOf(DuelStore203.get("maps." + string5 + ".max")) + " min");
            Season1Features.msg(object, "\u00a77Team 1: " + (DuelStore203.get("maps." + string5 + ".team1") != null) + " | Team 2: " + (DuelStore203.get("maps." + string5 + ".team2") != null));
            return true;
        }
        if (string5 == null) {
            Season1Features.msg(object, "\u00a7cSelecteer eerst /duel edit map <naam>.");
            return true;
        }
        String string6 = "maps." + string5;
        if (string.equals("setspawn")) {
            String string7 = stringArray.length == 3 && stringArray[1].equalsIgnoreCase("team") ? "team" + stringArray[2] : (stringArray.length == 2 ? stringArray[1].toLowerCase(Locale.ROOT) : "");
            Object object3 = string7;
            if (!Set.of("team1", "team2").contains(string7)) {
                Season1Features.msg(object, "\u00a7e/duel setspawn team 1 of team 2");
                return true;
            }
            Object object4 = Season1Features.invoke(object, "getLocation", new Object[0]);
            if (!DuelStore203.inside(object4, DuelStore203.get(string6 + ".hoek1"), DuelStore203.get(string6 + ".hoek2")) || !DuelStore203.safe(object4)) {
                Season1Features.msg(object, "\u00a7cKies een veilige startplek binnen het geselecteerde gebied.");
                return true;
            }
            Object object5 = DuelStore203.get(string6 + (string7.equals("team1") ? ".team2" : ".team1"));
            if (object5 != null) {
                Object[] objectArray = new Object[]{object5};
                if (((Number)Season1Features.invoke(object4, "distanceSquared", objectArray)).doubleValue() < 4.0) {
                    Season1Features.msg(object, "\u00a7cHoud minimaal 2 blokken afstand tussen startposities.");
                    return true;
                }
            }
            DuelStore203.set(string6 + "." + string7, object4);
            DuelStore203.save();
            Season1Features.msg(object, "\u00a7bStartpositie opgeslagen voor " + string7);
            return true;
        }
        if (string.equals("allowkit") && stringArray.length == 2) {
            String string8 = stringArray[1].toLowerCase(Locale.ROOT);
            if (!DuelStore203.valid(string8) || DuelStore203.get("kits." + string8) == null) {
                Season1Features.msg(object, "\u00a7cKit bestaat niet.");
                return true;
            }
            ArrayList<String> arrayList = new ArrayList<String>((List)Season1Features.invoke(yaml, "getStringList", string6 + ".kits"));
            if (!arrayList.contains(string8)) {
                arrayList.add(string8);
            }
            DuelStore203.set(string6 + ".kits", arrayList);
            DuelStore203.save();
            Season1Features.msg(object, "\u00a7bKit gekoppeld.");
            return true;
        }
        if (string.equals("settime") && stringArray.length == 3) {
            int n;
            int n2;
            try {
                n2 = Integer.parseInt(stringArray[1]);
                n = Integer.parseInt(stringArray[2]);
            }
            catch (NumberFormatException numberFormatException) {
                n2 = 0;
                n = 0;
            }
            if (n2 < 1 || n < n2 || n > 60) {
                Season1Features.msg(object, "\u00a7cGebruik 1-60 minuten; maximum moet minstens minimum zijn.");
                return true;
            }
            DuelStore203.set(string6 + ".min", n2);
            DuelStore203.set(string6 + ".max", n);
            DuelStore203.save();
            Season1Features.msg(object, "\u00a7bRondetijden opgeslagen.");
            return true;
        }
        Season1Features.msg(object, "\u00a7eGebruik /duel setprot, setmap, edit, setspawn, create kit, setkit, allowkit, settime of info.");
        return true;
    }

    static {
        editors = new HashMap<UUID, String>();
        selecting = new HashSet<UUID>();
        corners = new HashMap<UUID, Object[]>();
        confirms = new HashMap<UUID, String>();
        expiry = new HashMap<UUID, Long>();
    }
}

