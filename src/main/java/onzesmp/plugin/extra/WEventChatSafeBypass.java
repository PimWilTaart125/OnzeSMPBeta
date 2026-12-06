/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class WEventChatSafeBypass {
    private WEventChatSafeBypass() {
    }

    public static boolean shouldBypass(Object object) {
        if (object == null) {
            return false;
        }
        try {
            Method method = object.getClass().getMethod("getMessage", new Class[0]);
            Object object2 = method.invoke(object, new Object[0]);
            String string = String.valueOf(object2);
            if (!"W".equals(string) && !"w".equals(string)) {
                return false;
            }
            Class<?> clazz = WEventChatSafeBypass.class.getClassLoader().loadClass("onzesmp.plugin.extra.ReleaseSystems160");
            Field field = clazz.getDeclaredField("activeW");
            field.setAccessible(true);
            Object object3 = field.get(null);
            if (object3 == null) {
                return false;
            }
            Field field2 = object3.getClass().getDeclaredField("endsAt");
            field2.setAccessible(true);
            long l = ((Number)field2.get(object3)).longValue();
            return System.currentTimeMillis() <= l;
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

