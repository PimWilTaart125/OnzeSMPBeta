/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.update.DuelExpansion217;
import onzesmp.plugin.update.DuelStore203;
import onzesmp.feature.rewards.Season1Features;

public final class DuelMapTool218 {
    private static Object plugin;
    private static final Map<UUID, String> selecting;
    private static final Set<UUID> pos1Done;
    private static final String TOOL_NAME = "\u00a7b\u00a7lDuel Map Selector";

    private DuelMapTool218() {
    }

    public static void install(Object pluginObj) throws Throwable {
        plugin = pluginObj;
        Season1Features.registerCommand("duel", DuelMapTool218::command);
        Season1Features.event("org.bukkit.event.player.PlayerInteractEvent", "HIGHEST", false, DuelMapTool218::interact);
        Season1Features.event("org.bukkit.event.player.PlayerQuitEvent", "MONITOR", true, object -> {
            Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
            UUID uUID = Season1Features.uuid(object2);
            selecting.remove(uUID);
            pos1Done.remove(uUID);
        });
        Season1Features.log("Duel Map Tool 218 geladen: /duel map create <naam> + Pos1/Pos2 selection tool.");
    }

    static boolean command(Object object, String[] stringArray) throws Throwable {
        if (stringArray.length > 0 && stringArray[0].equalsIgnoreCase("map")) {
            if (!Season1Features.perm(object, "onzesmp.admin")) {
                Season1Features.msg(object, "\u00a7cGeen toestemming.");
                return true;
            }
            if (!Season1Features.isPlayer(object)) {
                Season1Features.msg(object, "\u00a7cDeze map-editor moet door een speler gebruikt worden.");
                return true;
            }
            if (stringArray.length < 2) {
                DuelMapTool218.mapHelp(object);
                return true;
            }
            String string = stringArray[1].toLowerCase(Locale.ROOT);
            if (string.equals("create")) {
                if (stringArray.length < 3) {
                    Season1Features.msg(object, "\u00a7eGebruik: /duel map create <naam>");
                    return true;
                }
                String string2 = stringArray[2].toLowerCase(Locale.ROOT);
                boolean bl = DuelExpansion217.arena(object, new String[]{"arena", "create", string2});
                Object object2 = DuelStore203.get("maps." + string2);
                if (object2 != null) {
                    UUID uUID = Season1Features.uuid(object);
                    selecting.put(uUID, string2);
                    pos1Done.remove(uUID);
                    DuelMapTool218.giveTool(object);
                    Season1Features.msg(object, "\u00a7b\u00a7lDUEL MAP EDITOR \u00a78\u2022 \u00a7f" + string2);
                    Season1Features.msg(object, "\u00a77Je hebt de \u00a7bDuel Map Selector \u00a77gekregen.");
                    Season1Features.msg(object, "\u00a7fLinkerklik \u00a77op een block voor \u00a7bPos1\u00a77.");
                    Season1Features.msg(object, "\u00a7fRechterklik \u00a77op een block voor \u00a7bPos2\u00a77.");
                    Season1Features.msg(object, "\u00a77Daarna: \u00a7f/duel map setspawn1 " + string2 + " \u00a78en \u00a7f/duel map setspawn2 " + string2);
                    Season1Features.msg(object, "\u00a77Opslaan met: \u00a7f/duel map save " + string2);
                }
                return bl;
            }
            if (string.equals("select") || string.equals("tool")) {
                if (stringArray.length < 3 || DuelStore203.get("maps." + stringArray[2].toLowerCase(Locale.ROOT)) == null) {
                    Season1Features.msg(object, "\u00a7eGebruik: /duel map tool <naam>");
                    return true;
                }
                String string3 = stringArray[2].toLowerCase(Locale.ROOT);
                selecting.put(Season1Features.uuid(object), string3);
                pos1Done.remove(Season1Features.uuid(object));
                DuelStore203.editors.put(Season1Features.uuid(object), string3);
                DuelMapTool218.giveTool(object);
                Season1Features.msg(object, "\u00a7aSelection tool gegeven voor \u00a7f" + string3 + "\u00a7a.");
                return true;
            }
            String[] stringArray2 = (String[])stringArray.clone();
            stringArray2[0] = "arena";
            return DuelExpansion217.arena(object, stringArray2);
        }
        return DuelExpansion217.command(object, stringArray);
    }

    private static void interact(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getPlayer", new Object[0]);
        UUID uUID = Season1Features.uuid(object2);
        String string = selecting.get(uUID);
        if (string == null) {
            return;
        }
        Object object3 = null;
        try {
            object3 = Season1Features.invoke(object, "getItem", new Object[0]);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (!DuelMapTool218.isTool(object3)) {
            return;
        }
        Object object4 = Season1Features.invoke(object, "getClickedBlock", new Object[0]);
        if (object4 == null) {
            return;
        }
        String string2 = String.valueOf(Season1Features.invoke(object, "getAction", new Object[0]));
        boolean bl = string2.contains("LEFT_CLICK_BLOCK");
        boolean bl2 = string2.contains("RIGHT_CLICK_BLOCK");
        if (!bl && !bl2) {
            return;
        }
        Season1Features.invoke(object, "setCancelled", true);
        Object object5 = Season1Features.invoke(object4, "getLocation", new Object[0]);
        String string3 = "maps." + string;
        if (bl) {
            DuelStore203.set(string3 + ".hoek1", object5);
            DuelStore203.editors.put(uUID, string);
            pos1Done.add(uUID);
            DuelStore203.save();
            Season1Features.msg(object2, "\u00a7aPos1 ingesteld voor \u00a7f" + string + " \u00a77(" + DuelMapTool218.xyz(object5) + ")");
        } else {
            DuelStore203.set(string3 + ".hoek2", object5);
            DuelStore203.editors.put(uUID, string);
            DuelStore203.save();
            Season1Features.msg(object2, "\u00a7aPos2 ingesteld voor \u00a7f" + string + " \u00a77(" + DuelMapTool218.xyz(object5) + ")");
            if (pos1Done.contains(uUID) || DuelStore203.get(string3 + ".hoek1") != null) {
                Season1Features.msg(object2, "\u00a7bBorder compleet. \u00a77Stel nu Spawn 1 en Spawn 2 in en gebruik daarna \u00a7f/duel map save " + string + "\u00a77.");
            }
        }
    }

    private static String xyz(Object object) {
        try {
            int n = ((Number)Season1Features.invoke(object, "getBlockX", new Object[0])).intValue();
            int n2 = ((Number)Season1Features.invoke(object, "getBlockY", new Object[0])).intValue();
            int n3 = ((Number)Season1Features.invoke(object, "getBlockZ", new Object[0])).intValue();
            return n + ", " + n2 + ", " + n3;
        }
        catch (Throwable throwable) {
            return "positie opgeslagen";
        }
    }

    private static boolean isTool(Object object) {
        if (object == null) {
            return false;
        }
        try {
            if (!String.valueOf(Season1Features.invoke(object, "getType", new Object[0])).equals("BLAZE_ROD")) {
                return false;
            }
            Object object2 = Season1Features.invoke(object, "getItemMeta", new Object[0]);
            if (object2 == null) {
                return false;
            }
            String string = String.valueOf(Season1Features.invoke(object2, "getDisplayName", new Object[0]));
            return TOOL_NAME.equals(string);
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void giveTool(Object object) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.Material");
        Object obj = Enum.valueOf((Class<? extends Enum>)clazz, "BLAZE_ROD");
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack");
        Constructor<?> constructor = clazz2.getConstructor(clazz);
        Object obj2 = constructor.newInstance(obj);
        Object object2 = Season1Features.invoke(obj2, "getItemMeta", new Object[0]);
        Season1Features.invoke(object2, "setDisplayName", TOOL_NAME);
        try {
            Season1Features.invoke(object2, "setLore", Arrays.asList("\u00a77Linkerklik: \u00a7bPos1", "\u00a77Rechterklik: \u00a7bPos2", "\u00a78Alleen voor OnzeSMP duelmaps"));
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        Season1Features.invoke(obj2, "setItemMeta", object2);
        Object object3 = Season1Features.invoke(object, "getInventory", new Object[0]);
        Season1Features.invoke(object3, "setItem", 8, obj2);
    }

    private static void mapHelp(Object object) {
        Season1Features.msg(object, "\u00a7b\u00a7lDUEL MAP COMMANDS");
        Season1Features.msg(object, "\u00a7f/duel map create <naam> \u00a77- maak map + ontvang selection tool");
        Season1Features.msg(object, "\u00a7f/duel map tool <naam> \u00a77- ontvang selection tool opnieuw");
        Season1Features.msg(object, "\u00a7f/duel map setspawn1 <naam>");
        Season1Features.msg(object, "\u00a7f/duel map setspawn2 <naam>");
        Season1Features.msg(object, "\u00a7f/duel map save <naam>");
        Season1Features.msg(object, "\u00a7f/duel map info <naam> \u00a78| \u00a7f/duel map list");
        Season1Features.msg(object, "\u00a7f/duel map enable/disable/delete/pregenerate <naam>");
    }

    static {
        selecting = new HashMap<UUID, String>();
        pos1Done = new HashSet<UUID>();
    }
}

