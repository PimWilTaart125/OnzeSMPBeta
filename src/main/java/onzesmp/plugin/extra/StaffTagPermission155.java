/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Method;

public final class StaffTagPermission155 {
    private StaffTagPermission155() {
    }

    public static int specialUnlock(Object object, Object object2) {
        if (object == null || object2 == null) {
            return -1;
        }
        try {
            Method method;
            Method method2 = object.getClass().getMethod("type", new Class[0]);
            String string = String.valueOf(method2.invoke(object, new Object[0]));
            if (!string.startsWith("rank:")) {
                return -1;
            }
            try {
                method = object2.getClass().getMethod("isOp", new Class[0]);
                if (Boolean.TRUE.equals(method.invoke(object2, new Object[0]))) {
                    return 1;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            try {
                method = object2.getClass().getMethod("hasPermission", String.class);
                if (Boolean.TRUE.equals(method.invoke(object2, "onzesmp.admin"))) {
                    return 1;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            return 0;
        }
        catch (Throwable throwable) {
            return -1;
        }
    }
}

