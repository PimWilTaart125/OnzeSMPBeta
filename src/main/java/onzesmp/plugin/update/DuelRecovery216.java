/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.io.File;
import java.lang.reflect.Array;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import onzesmp.plugin.update.Duels216;
import onzesmp.feature.rewards.Season1Features;

final class DuelRecovery216 {
    static Path folder;

    DuelRecovery216() {
    }

    static void init(Object object) throws Throwable {
        folder = ((File)Season1Features.invoke(object, "getDataFolder", new Object[0])).toPath().resolve("duel-recovery216");
        Files.createDirectories(folder, new FileAttribute[0]);
    }

    static Path file(Object object) throws Throwable {
        return folder.resolve(String.valueOf(Season1Features.uuid(object)) + ".yml");
    }

    static boolean pending(Object object) throws Throwable {
        return Files.exists(DuelRecovery216.file(object), new LinkOption[0]);
    }

    static Object yaml() throws Throwable {
        return Class.forName("org.bukkit.configuration.file.YamlConfiguration").getConstructor(new Class[0]).newInstance(new Object[0]);
    }

    static void put(Object object, String string, Object object2) throws Throwable {
        Season1Features.invoke(object, "set", string, object2);
    }

    static Object get(Object object, String string) throws Throwable {
        return Season1Features.invoke(object, "get", string);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void write(Object object, Path path) throws Throwable {
        Path path2 = Files.createTempFile(path.getParent(), "duel-", ".tmp", new FileAttribute[0]);
        try {
            Season1Features.invoke(object, "save", path2.toFile());
            try {
                Files.move(path2, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(path2);
        }
    }

    static void capture(Object object) throws Throwable {
        if (DuelRecovery216.pending(object)) {
            throw new IllegalStateException("Openstaand inventarisherstel");
        }
        Object object2 = DuelRecovery216.yaml();
        Object object3 = Season1Features.invoke(object, "getInventory", new Object[0]);
        DuelRecovery216.put(object2, "inventory", Season1Features.elements(Season1Features.cloneArray(Season1Features.invoke(object3, "getContents", new Object[0]))));
        DuelRecovery216.put(object2, "heldSlot", Season1Features.invoke(object3, "getHeldItemSlot", new Object[0]));
        DuelRecovery216.put(object2, "location", Season1Features.invoke(object, "getLocation", new Object[0]));
        DuelRecovery216.put(object2, "mode", String.valueOf(Season1Features.invoke(object, "getGameMode", new Object[0])));
        for (String[] stringArray : new String[][]{{"health", "getHealth"}, {"food", "getFoodLevel"}, {"saturation", "getSaturation"}, {"exhaustion", "getExhaustion"}, {"exp", "getExp"}, {"level", "getLevel"}, {"totalExp", "getTotalExperience"}, {"fire", "getFireTicks"}, {"absorption", "getAbsorptionAmount"}}) {
            DuelRecovery216.put(object2, stringArray[0], Season1Features.invoke(object, stringArray[1], new Object[0]));
        }
        DuelRecovery216.put(object2, "effects", new ArrayList((Collection)Season1Features.invoke(object, "getActivePotionEffects", new Object[0])));
        DuelRecovery216.put(object2, "time", System.currentTimeMillis());
        DuelRecovery216.write(object2, DuelRecovery216.file(object));
    }

    static Object items(Object object, int n) throws Throwable {
        Object object2 = Array.newInstance(Class.forName("org.bukkit.inventory.ItemStack"), n);
        if (object instanceof List) {
            List list = (List)object;
            for (int i = 0; i < Math.min(n, list.size()); ++i) {
                Array.set(object2, i, Season1Features.cloneItem(list.get(i)));
            }
        }
        return object2;
    }

    static void clearEffects(Object object) throws Throwable {
        for (Object e : new ArrayList((Collection)Season1Features.invoke(object, "getActivePotionEffects", new Object[0]))) {
            Season1Features.invoke(object, "removePotionEffect", Season1Features.invoke(e, "getType", new Object[0]));
        }
    }

    static Object mode(String string) throws Throwable {
        return Class.forName("org.bukkit.GameMode").getField(string).get(null);
    }

    static boolean restore(Object object) throws Throwable {
        Path path = DuelRecovery216.file(object);
        if (!Files.exists(path, new LinkOption[0])) {
            return true;
        }
        if (Season1Features.invokeBoolean(object, "isDead", new Object[0])) {
            return false;
        }
        Object object2 = DuelRecovery216.yaml();
        Season1Features.invoke(object2, "load", path.toFile());
        Object object3 = DuelRecovery216.get(object2, "location");
        if (object3 == null || Season1Features.invoke(object3, "getWorld", new Object[0]) == null) {
            Season1Features.msg(object, "\u00a7cJe duelherstel wacht op de oorspronkelijke wereld. Vraag staff om hulp.");
            return false;
        }
        Season1Features.invoke(object, "closeInventory", new Object[0]);
        if (!Duels216.teleport(object, object3)) {
            return false;
        }
        Object object4 = Season1Features.invoke(object, "getInventory", new Object[0]);
        Season1Features.invoke(object4, "setContents", DuelRecovery216.items(DuelRecovery216.get(object2, "inventory"), Array.getLength(Season1Features.invoke(object4, "getContents", new Object[0]))));
        Season1Features.invoke(object4, "setHeldItemSlot", ((Number)DuelRecovery216.get(object2, "heldSlot")).intValue());
        Season1Features.invoke(object, "setItemOnCursor", new Object[]{null});
        Season1Features.invoke(object, "setGameMode", DuelRecovery216.mode(String.valueOf(DuelRecovery216.get(object2, "mode"))));
        DuelRecovery216.clearEffects(object);
        long l = Math.max(0L, (System.currentTimeMillis() - ((Number)DuelRecovery216.get(object2, "time")).longValue()) / 50L);
        Object object5 = DuelRecovery216.get(object2, "effects");
        if (object5 instanceof List) {
            List list = (List)object5;
            for (Object e : list) {
                int n;
                int n2 = ((Number)Season1Features.invoke(e, "getDuration", new Object[0])).intValue();
                int n3 = n = n2 < 0 ? n2 : (int)Math.max(0L, (long)n2 - l);
                if (n == 0) continue;
                Object obj = e.getClass().getConstructor(Class.forName("org.bukkit.potion.PotionEffectType"), Integer.TYPE, Integer.TYPE, Boolean.TYPE, Boolean.TYPE, Boolean.TYPE).newInstance(Season1Features.invoke(e, "getType", new Object[0]), n, Season1Features.invoke(e, "getAmplifier", new Object[0]), Season1Features.invoke(e, "isAmbient", new Object[0]), Season1Features.invoke(e, "hasParticles", new Object[0]), Season1Features.invoke(e, "hasIcon", new Object[0]));
                Season1Features.invoke(object, "addPotionEffect", obj);
            }
        }
        Season1Features.invoke(object, "setFoodLevel", ((Number)DuelRecovery216.get(object2, "food")).intValue());
        Season1Features.invoke(object, "setSaturation", Float.valueOf(((Number)DuelRecovery216.get(object2, "saturation")).floatValue()));
        Season1Features.invoke(object, "setExhaustion", Float.valueOf(((Number)DuelRecovery216.get(object2, "exhaustion")).floatValue()));
        Season1Features.invoke(object, "setTotalExperience", ((Number)DuelRecovery216.get(object2, "totalExp")).intValue());
        Season1Features.invoke(object, "setLevel", ((Number)DuelRecovery216.get(object2, "level")).intValue());
        Season1Features.invoke(object, "setExp", Float.valueOf(((Number)DuelRecovery216.get(object2, "exp")).floatValue()));
        Season1Features.invoke(object, "setFireTicks", (int)Math.max(0L, ((Number)DuelRecovery216.get(object2, "fire")).longValue() - l));
        Season1Features.invoke(object, "setFallDistance", Float.valueOf(0.0f));
        Season1Features.invoke(object, "setAbsorptionAmount", ((Number)DuelRecovery216.get(object2, "absorption")).doubleValue());
        Season1Features.invoke(object, "setHealth", Math.max(0.5, Math.min(((Number)DuelRecovery216.get(object2, "health")).doubleValue(), ((Number)Season1Features.invoke(object, "getMaxHealth", new Object[0])).doubleValue())));
        Season1Features.invoke(object, "saveData", new Object[0]);
        Files.delete(path);
        return true;
    }
}

