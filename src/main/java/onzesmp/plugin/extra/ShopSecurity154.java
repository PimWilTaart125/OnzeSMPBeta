/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

public final class ShopSecurity154 {
    private ShopSecurity154() {
    }

    public static Object invoke1ByNameAtomic(Object object, String string, Object object2) throws Throwable {
        Map map;
        Object object3;
        if (object == null) {
            throw new NullPointerException("target");
        }
        if (string == null) {
            throw new NullPointerException("methodName");
        }
        if (!"addItem".equals(string)) {
            return ShopSecurity154.invokeCompatible(object, string, object2);
        }
        Object object4 = ShopSecurity154.snapshotStorage(object);
        try {
            object3 = ShopSecurity154.invokeCompatible(object, string, object2);
        }
        catch (Throwable throwable) {
            ShopSecurity154.restoreStorage(object, object4);
            throw throwable;
        }
        if (object3 instanceof Map && !(map = (Map)object3).isEmpty()) {
            ShopSecurity154.restoreStorage(object, object4);
        }
        return object3;
    }

    private static Object snapshotStorage(Object object) throws Throwable {
        Object object2 = ShopSecurity154.invokeNoArgs(object, "getStorageContents");
        if (object2 == null || !object2.getClass().isArray()) {
            throw new IllegalStateException("Inventory storage contents are not an array");
        }
        int n = Array.getLength(object2);
        Class<?> clazz = object2.getClass().getComponentType();
        Object object3 = Array.newInstance(clazz, n);
        for (int i = 0; i < n; ++i) {
            Object object4 = Array.get(object2, i);
            Array.set(object3, i, object4 == null ? null : ShopSecurity154.cloneObject(object4));
        }
        return object3;
    }

    private static void restoreStorage(Object object, Object object2) throws Throwable {
        Method method = ShopSecurity154.findCompatibleMethod(object.getClass(), "setStorageContents", object2);
        if (method != null) {
            method.setAccessible(true);
            try {
                method.invoke(object, object2);
                return;
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
        int n = Array.getLength(object2);
        for (int i = 0; i < n; ++i) {
            Object object3 = Array.get(object2, i);
            Method method2 = ShopSecurity154.findTwoArgSetItem(object.getClass(), object3);
            if (method2 == null) {
                throw new NoSuchMethodException("setStorageContents/setItem");
            }
            method2.setAccessible(true);
            try {
                method2.invoke(object, i, object3);
                continue;
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
    }

    private static Method findTwoArgSetItem(Class<?> clazz, Object object) {
        for (Method method : clazz.getMethods()) {
            Class<?>[] classArray;
            if (!method.getName().equals("setItem") || method.getParameterCount() != 2 || (classArray = method.getParameterTypes())[0] != Integer.TYPE && classArray[0] != Integer.class || object != null && !classArray[1].isInstance(object)) continue;
            return method;
        }
        return null;
    }

    private static Object cloneObject(Object object) throws Throwable {
        try {
            Method method = object.getClass().getMethod("clone", new Class[0]);
            method.setAccessible(true);
            try {
                return method.invoke(object, new Object[0]);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
        catch (NoSuchMethodException noSuchMethodException) {
            return object;
        }
    }

    private static Object invokeNoArgs(Object object, String string) throws Throwable {
        Method method = object.getClass().getMethod(string, new Class[0]);
        method.setAccessible(true);
        try {
            return method.invoke(object, new Object[0]);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object invokeCompatible(Object object, String string, Object object2) throws Throwable {
        Method method = ShopSecurity154.findCompatibleMethod(object.getClass(), string, object2);
        if (method == null) {
            throw new NoSuchMethodException(object.getClass().getName() + "." + string);
        }
        method.setAccessible(true);
        try {
            return method.invoke(object, object2);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Method findCompatibleMethod(Class<?> clazz, String string, Object object) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 1) continue;
            Class<?> clazz2 = method.getParameterTypes()[0];
            if (object != null && !clazz2.isInstance(object) && !clazz2.isAssignableFrom(object.getClass())) continue;
            return method;
        }
        return null;
    }
}

