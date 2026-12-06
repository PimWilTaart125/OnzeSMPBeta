/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.GenericDeclaration;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

public final class SafeInvoke162 {
    private SafeInvoke162() {
    }

    public static Object call0(Object object, String string) throws Throwable {
        return SafeInvoke162.invoke(object, string, new Object[0]);
    }

    public static Object invoke(Object object, String string, Object ... objectArray) throws Throwable {
        if (object == null) {
            return null;
        }
        Method method = SafeInvoke162.findAccessible(object.getClass(), string, objectArray, new HashSet());
        if (method == null) {
            throw new NoSuchMethodException(object.getClass().getName() + "." + string + "/" + objectArray.length);
        }
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
        catch (IllegalAccessException illegalAccessException) {
            Method method2 = SafeInvoke162.findOnPublicType(object.getClass(), string, objectArray, new HashSet());
            if (method2 == null) {
                throw illegalAccessException;
            }
            try {
                return method2.invoke(object, objectArray);
            }
            catch (InvocationTargetException invocationTargetException) {
                throw invocationTargetException.getCause();
            }
        }
    }

    private static Method findAccessible(Class<?> clazz, String string, Object[] objectArray, Set<Class<?>> set) {
        if (clazz == null || !set.add(clazz)) {
            return null;
        }
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || !SafeInvoke162.compatible(method.getParameterTypes(), objectArray) || !Modifier.isPublic(method.getModifiers()) || !Modifier.isPublic(method.getDeclaringClass().getModifiers())) continue;
            return method;
        }
        Method method = SafeInvoke162.findOnPublicType(clazz, string, objectArray, new HashSet());
        if (method != null) {
            return method;
        }
        for (Method method2 : clazz.getMethods()) {
            if (!method2.getName().equals(string) || !SafeInvoke162.compatible(method2.getParameterTypes(), objectArray)) continue;
            try {
                if (!method2.trySetAccessible()) continue;
                return method2;
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return null;
    }

    private static Method findOnPublicType(Class<?> clazz, String string, Object[] objectArray, Set<Class<?>> set) {
        if (clazz == null || !set.add(clazz)) {
            return null;
        }
        if (Modifier.isPublic(clazz.getModifiers())) {
            for (Method genericDeclaration : clazz.getMethods()) {
                if (!((Method)genericDeclaration).getName().equals(string) || !SafeInvoke162.compatible(((Method)genericDeclaration).getParameterTypes(), objectArray) || !Modifier.isPublic(((Method)genericDeclaration).getModifiers()) || !Modifier.isPublic(((Method)genericDeclaration).getDeclaringClass().getModifiers())) continue;
                return genericDeclaration;
            }
        }
        for (Class<?> genericDeclaration : clazz.getInterfaces()) {
            Method method = SafeInvoke162.findOnPublicType(genericDeclaration, string, objectArray, set);
            if (method == null) continue;
            return method;
        }
        return SafeInvoke162.findOnPublicType(clazz.getSuperclass(), string, objectArray, set);
    }

    private static boolean compatible(Class<?>[] classArray, Object[] objectArray) {
        if (classArray.length != objectArray.length) {
            return false;
        }
        for (int i = 0; i < classArray.length; ++i) {
            if (!(objectArray[i] == null ? classArray[i].isPrimitive() : !SafeInvoke162.wrap(classArray[i]).isAssignableFrom(objectArray[i].getClass()))) continue;
            return false;
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }
}

