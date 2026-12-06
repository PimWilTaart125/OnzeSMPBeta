/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.logging.Logger;

public final class EasyTags150 {
    private static volatile boolean initialized;

    private EasyTags150() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        try {
            ClassLoader classLoader = object.getClass().getClassLoader();
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.SurvivalPlus148", true, classLoader);
            Field field = clazz.getDeclaredField("TAGS");
            field.setAccessible(true);
            Map map = (Map)field.get(null);
            Method method = clazz.getDeclaredMethod("add", String.class, String.class, String.class, String.class, String.class, Long.TYPE);
            method.setAccessible(true);
            Object[][] objectArrayArray = new Object[][]{{"fresh_spawn", "Fresh Spawn", "\u00a7a", "Gratis beginner-tag", "always", 0L}, {"first_steps", "First Steps", "\u00a7b", "5 minuten playtime", "play", 300L}, {"warming_up", "Warming Up", "\u00a7e", "15 minuten playtime", "play", 900L}, {"getting_started", "Getting Started", "\u00a73", "20 minuten playtime", "play", 1200L}, {"mob_poke", "Mob Poke", "\u00a77", "1 mob kill", "mkills", 1L}, {"creature_hunter", "Creature Hunter", "\u00a72", "10 mob kills", "mkills", 10L}, {"bouncy", "Bouncy", "\u00a7d", "50 keer springen", "jump", 50L}, {"hop_hop", "Hop Hop", "\u00a75", "250 keer springen", "jump", 250L}, {"short_walk", "First Journey", "\u00a7a", "100 meter lopen", "walk", 10000L}, {"quick_feet", "Quick Feet", "\u00a7e", "250 meter sprinten", "sprint", 25000L}, {"splash", "Splash", "\u00a7b", "50 meter zwemmen", "swim", 5000L}, {"hooked", "Hooked", "\u00a73", "1 vis vangen", "fish", 1L}, {"ranch_hand", "Ranch Hand", "\u00a76", "1 dier fokken", "breed", 1L}, {"merchant", "Merchant", "\u00a7a", "1 keer met een villager handelen", "trade", 1L}, {"pocket_change", "Pocket Change", "\u00a76", "\u20ac500 bezitten", "money", 500L}, {"saver", "Saver", "\u00a7e", "\u20ac2.000 bezitten", "money", 2000L}, {"gem_rookie", "Gem Rookie", "\u00a7d", "5 gems bezitten", "gems", 5L}, {"homesteader", "Homesteader", "\u00a72", "1 claim bezitten", "claims", 1L}, {"hello_there", "Hello There", "\u00a7f", "10 chatberichten sturen", "messages", 10L}, {"chatterbox", "Chatterbox", "\u00a7b", "50 chatberichten sturen", "messages", 50L}};
            int n = 0;
            for (Object[] objectArray : objectArrayArray) {
                String string = (String)objectArray[0];
                if (map.containsKey(string)) continue;
                method.invoke(null, objectArray[0], objectArray[1], objectArray[2], objectArray[3], objectArray[4], (Long)objectArray[5]);
                ++n;
            }
            try {
                Object throwable = object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]);
                if (throwable instanceof Logger) {
                    Logger logger = (Logger)throwable;
                    logger.info("[OnzeSMP] Easy starter tags geladen: " + n + " extra tags (140 totaal). Newbie blijft default.");
                }
            }
            catch (Throwable throwable) {}
        }
        catch (Throwable throwable) {
            try {
                Object object3 = object.getClass().getMethod("getLogger", new Class[0]).invoke(object, new Object[0]);
                if (object3 instanceof Logger) {
                    Logger logger = (Logger)object3;
                    logger.warning("[OnzeSMP] Kon easy starter tags niet laden: " + EasyTags150.root(throwable));
                }
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
        }
    }

    private static String root(Throwable throwable) {
        Throwable throwable2;
        for (throwable2 = throwable; throwable2.getCause() != null && throwable2.getCause() != throwable2; throwable2 = throwable2.getCause()) {
        }
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }
}

