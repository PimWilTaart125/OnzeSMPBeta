/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import onzesmp.util.Reflect;

public final class SafeTools195 {
    private SafeTools195() {
    }

    public static Object construct(String string, Object ... objectArray) {
        for (Constructor<?> constructor : Reflect.type(string).getConstructors()) {
            if (constructor.getParameterCount() != objectArray.length) continue;
            boolean bl = true;
            Class<?>[] classArray = constructor.getParameterTypes();
            for (int i = 0; i < classArray.length; ++i) {
                if (objectArray[i] == null || Reflect.boxed(classArray[i]).isInstance(objectArray[i])) continue;
                bl = false;
            }
            if (!bl) continue;
            try {
                return constructor.newInstance(objectArray);
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                throw new IllegalStateException(reflectiveOperationException);
            }
        }
        throw new IllegalStateException("Constructor niet gevonden: " + string);
    }

    public static Object material(String string) {
        return Reflect.call(Reflect.type("org.bukkit.Material"), "valueOf", string);
    }

    public static Object stack(String string, int n) {
        return SafeTools195.construct("org.bukkit.inventory.ItemStack", SafeTools195.material(string), n);
    }

    public static boolean empty(Object object) {
        return object == null || (Boolean)Reflect.call(Reflect.call(object, "getType", new Object[0]), "isAir", new Object[0]) != false;
    }

    public static int emptySlots(Object object) {
        Object object2 = Reflect.call(object, "getStorageContents", new Object[0]);
        int n = 0;
        for (int i = 0; i < Array.getLength(object2); ++i) {
            if (!SafeTools195.empty(Array.get(object2, i))) continue;
            ++n;
        }
        return n;
    }

    public static Object itemArray(Object object) {
        Object object2 = Array.newInstance(Reflect.type("org.bukkit.inventory.ItemStack"), 1);
        Array.set(object2, 0, object);
        return object2;
    }

    public static boolean kit(Object object, Object object2, Object object3, String string, String[] stringArray) {
        if (Reflect.type("org.bukkit.entity.Player").isInstance(object2)) {
            Object object4 = Reflect.call(object2, "getInventory", new Object[0]);
            Object object5 = Reflect.call(object4, "getArmorContents", new Object[0]);
            int n = 9;
            for (int i = 0; i < Array.getLength(object5); ++i) {
                if (SafeTools195.empty(Array.get(object5, i))) continue;
                ++n;
            }
            if (SafeTools195.emptySlots(object4) < n) {
                Reflect.say(object2, "\u00a7cMaak minimaal " + n + " inventoryvakken vrij voor je kit en gedragen armor. Er is niets vervangen.");
                return true;
            }
        }
        return (Boolean)Reflect.call(object, "onCommandOriginal195", object2, object3, string, stringArray);
    }

    public static void armor(Object object, Object object2, String string) {
        Object object3 = Reflect.call(object, "get" + string, new Object[0]);
        if (!SafeTools195.empty(object3)) {
            if (SafeTools195.emptySlots(object) < 1) {
                throw new IllegalStateException("Geen ruimte voor oude armor; vervanging gestopt");
            }
            Map map = (Map)Reflect.call(object, "addItem", SafeTools195.itemArray(Reflect.call(object3, "clone", new Object[0])));
            if (!map.isEmpty()) {
                throw new IllegalStateException("Oude armor kon niet worden opgeslagen");
            }
        }
        Reflect.call(object, "set" + string, object2);
    }

    public static boolean canModify(Object object, Object object2) {
        Object object3 = Reflect.call(object, "getInventory", new Object[0]);
        Object object4 = Reflect.call(object3, "getItemInMainHand", new Object[0]);
        Object object5 = Reflect.call(Reflect.type("org.bukkit.inventory.EquipmentSlot"), "valueOf", "HAND");
        Object object6 = SafeTools195.construct("org.bukkit.event.block.BlockPlaceEvent", object2, Reflect.call(object2, "getState", new Object[0]), object2, object4, object, true, object5);
        Reflect.call(Reflect.bukkit("getPluginManager", new Object[0]), "callEvent", object6);
        return (Boolean)Reflect.call(object6, "isCancelled", new Object[0]) == false && (Boolean)Reflect.call(object6, "canBuild", new Object[0]) != false;
    }

    public static void till(Object object, Object object2) {
        String string = Reflect.call(object, "getGameMode", new Object[0]).toString();
        if (!Set.of("SURVIVAL", "CREATIVE").contains(string)) {
            return;
        }
        int n = 0;
        for (int i = -2; i <= 2; ++i) {
            for (int j = -2; j <= 2; ++j) {
                Object object3 = Reflect.call(object2, "getRelative", i, 0, j);
                String string2 = Reflect.call(object3, "getType", new Object[0]).toString();
                if (!Set.of("DIRT", "GRASS_BLOCK", "DIRT_PATH", "COARSE_DIRT", "ROOTED_DIRT").contains(string2) || !((Boolean)Reflect.call(Reflect.call(object3, "getRelative", 0, 1, 0), "isPassable", new Object[0])).booleanValue() || !SafeTools195.canModify(object, object3) || !Reflect.call(object3, "getType", new Object[0]).toString().equals(string2)) continue;
                Reflect.call(object3, "setType", SafeTools195.material("FARMLAND"));
                ++n;
            }
        }
        if (n > 0) {
            Reflect.call(object, "playSound", Reflect.call(object, "getLocation", new Object[0]), "item.hoe.till", Float.valueOf(0.75f), Float.valueOf(1.05f));
            Reflect.say(object, "End Hoe bewerkte " + n + " toegestane blokken.");
        }
    }

    public static Object privateCall(String string, String string2, Object ... objectArray) {
        for (Method method : Reflect.type(string).getDeclaredMethods()) {
            if (!method.getName().equals(string2) || method.getParameterCount() != objectArray.length) continue;
            try {
                method.setAccessible(true);
                return method.invoke(null, objectArray);
            }
            catch (ReflectiveOperationException reflectiveOperationException) {
                throw new IllegalStateException(string2, reflectiveOperationException);
            }
        }
        throw new IllegalStateException("Ontbrekende integratie: " + string2);
    }
}

