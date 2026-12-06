/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import onzesmp.util.Reflect;

public final class Mining199 {
    private static final ThreadLocal<Object> event = new ThreadLocal();

    private Mining199() {
    }

    public static void onBreak(Object object, Object object2) {
        Object object3 = event.get();
        event.set(object2);
        try {
            Reflect.call(object, "onBreakOriginal199", object2);
        }
        finally {
            if (object3 == null) {
                event.remove();
            } else {
                event.set(object3);
            }
        }
    }

    public static int[] offset(float f, float f2, int n, int n2) {
        int[] nArray;
        if (Math.abs(f) > 50.0f) {
            return new int[]{n, 0, n2};
        }
        double d = Math.toRadians(f2);
        if (Math.abs(Math.sin(d)) > Math.abs(Math.cos(d))) {
            int[] nArray2 = new int[3];
            nArray2[0] = 0;
            nArray2[1] = n;
            nArray = nArray2;
            nArray2[2] = n2;
        } else {
            int[] nArray3 = new int[3];
            nArray3[0] = n;
            nArray3[1] = n2;
            nArray = nArray3;
            nArray3[2] = 0;
        }
        return nArray;
    }

    public static boolean breakable(Object object) {
        Object object2 = Reflect.call(object, "getType", new Object[0]);
        return !object2.toString().equals("BEDROCK") && (Boolean)Reflect.call(object2, "isAir", new Object[0]) == false && (Boolean)Reflect.call(object, "isLiquid", new Object[0]) == false && ((Number)Reflect.call(object2, "getHardness", new Object[0])).floatValue() >= 0.0f;
    }

    public static void plane(Object object, Object object2, Object object3, boolean bl) {
        Object object4 = event.get();
        if (object4 == null || ((Boolean)Reflect.call(object4, "isCancelled", new Object[0])).booleanValue()) {
            return;
        }
        Object object5 = Reflect.call(object2, "getLocation", new Object[0]);
        float f = ((Number)Reflect.call(object5, "getPitch", new Object[0])).floatValue();
        float f2 = ((Number)Reflect.call(object5, "getYaw", new Object[0])).floatValue();
        Object object6 = Reflect.call(Reflect.call(Reflect.call(object2, "getInventory", new Object[0]), "getItemInMainHand", new Object[0]), "clone", new Object[0]);
        Object object7 = Reflect.field(object, "plugin");
        Reflect.call(Reflect.bukkit("getScheduler", new Object[0]), "runTask", object7, (Runnable)() -> {
            try {
                if (((Boolean)Reflect.call(object4, "isCancelled", new Object[0])).booleanValue() || !((Boolean)Reflect.call(object2, "isOnline", new Object[0])).booleanValue()) {
                    return;
                }
                if (!Reflect.call(object2, "getWorld", new Object[0]).equals(Reflect.call(object3, "getWorld", new Object[0]))) {
                    return;
                }
                String string = Reflect.call(object2, "getGameMode", new Object[0]).toString();
                if (!Set.of("SURVIVAL", "CREATIVE").contains(string)) {
                    return;
                }
                if (!Mining199.matches(object2, object6)) {
                    return;
                }
                Set set = (Set)Reflect.field(object, "internalBreaks");
                Map map = (Map)Reflect.field(object, "crates");
                for (int i = -1; i <= 1; ++i) {
                    for (int j = -1; j <= 1; ++j) {
                        Object pos;
                        int[] nArray;
                        Object object8;
                        if (i == 0 && j == 0 || !Mining199.breakable(object8 = Reflect.call(object3, "getRelative", (nArray = Mining199.offset(f, f2, i, j))[0], nArray[1], nArray[2])) || !bl && !((Boolean)Mining199.privateInvoke(object, "isShovelBlock", Reflect.call(object8, "getType", new Object[0]).toString())).booleanValue() || map.containsKey(pos = Mining199.privateInvoke(Reflect.type("onzesmp.plugin.extra.CrateManager$BlockPos"), "of", object8))) continue;
                        if (!Mining199.matches(object2, object6)) {
                            return;
                        }
                        set.add(pos);
                        try {
                            Reflect.call(object2, "breakBlock", object8);
                            continue;
                        }
                        finally {
                            set.remove(pos);
                        }
                    }
                }
            }
            catch (RuntimeException runtimeException) {
                ((Logger)Reflect.call(object7, "getLogger", new Object[0])).log(Level.WARNING, "End 3x3 mining", runtimeException);
            }
        });
    }

    static Object privateInvoke(Object obj, String method, Object... args) {
        Class<?> c = obj instanceof Class<?> cls ? cls : obj.getClass();
        for (java.lang.reflect.Method m : c.getDeclaredMethods()) if (m.getName().equals(method) && m.getParameterCount() == args.length) { m.setAccessible(true); try { return m.invoke(obj instanceof Class<?> ? null : obj, args); } catch (IllegalAccessException e) { throw new IllegalStateException(method, e); } catch (java.lang.reflect.InvocationTargetException e) { if (e.getCause() instanceof RuntimeException re) throw re; throw new IllegalStateException(method, e.getCause()); } }
        throw new IllegalStateException(method);
    }

    private static boolean matches(Object object, Object object2) {
        return (Boolean)Reflect.call(Reflect.call(Reflect.call(object, "getInventory", new Object[0]), "getItemInMainHand", new Object[0]), "isSimilar", object2);
    }
}

