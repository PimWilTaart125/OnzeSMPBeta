package onzesmp.util;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Small reflection helper used by legacy patch code to reach APIs of systems that do not expose a
 * public interface yet. New feature code should avoid this class in favour of dependency
 * injection; it exists so the legacy patch sources can be compiled as-is.
 */
public final class Reflect {

    private Reflect() {}

    /** Loads a class by name, wrapping {@link ClassNotFoundException} in an {@link IllegalStateException}. */
    public static Class<?> type(String name) {
        try {
            return Class.forName(name, true, Reflect.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(name, e);
        }
    }

    /**
     * Invokes the first public method named {@code name} whose parameter count matches
     * {@code args} and whose declared types accept the given arguments. When {@code target} is a
     * {@link Class} the call is static; otherwise it is an instance call.
     */
    public static Object call(Object target, String name, Object... args) {
        Class<?> owner = target instanceof Class<?> c ? c : target.getClass();
        for (Method method : owner.getMethods()) {
            if (!method.getName().equals(name)
                    || method.getParameterCount() != args.length
                    || (target instanceof Class && !Modifier.isStatic(method.getModifiers()))) {
                continue;
            }
            if (!accepts(method.getParameterTypes(), args)) {
                continue;
            }
            try {
                Object receiver = target instanceof Class ? null : target;
                if (!method.canAccess(receiver)) {
                    method.setAccessible(true);
                }
                return method.invoke(receiver, args);
            } catch (InvocationTargetException e) {
                throw new IllegalStateException(name, e.getCause());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(name, e);
            }
        }
        throw new IllegalStateException("Method niet gevonden: " + owner.getName() + "." + name);
    }

    /** Returns true when every argument is assignable to the corresponding parameter type. */
    private static boolean accepts(Class<?>[] parameterTypes, Object[] args) {
        for (int i = 0; i < args.length; i++) {
            if (args[i] == null
                    ? parameterTypes[i].isPrimitive()
                    : !boxed(parameterTypes[i]).isInstance(args[i])) {
                return false;
            }
        }
        return true;
    }

    /** Maps a primitive type to its boxed counterpart. */
    public static Class<?> boxed(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == Integer.TYPE) return Integer.class;
        if (type == Long.TYPE) return Long.class;
        if (type == Double.TYPE) return Double.class;
        if (type == Boolean.TYPE) return Boolean.class;
        if (type == Float.TYPE) return Float.class;
        if (type == Short.TYPE) return Short.class;
        if (type == Byte.TYPE) return Byte.class;
        if (type == Character.TYPE) return Character.class;
        return Void.class;
    }

    /**
     * Reads a (possibly private/inherited) field. When {@code target} is a {@link Class} the
     * field is static; otherwise it is an instance field.
     */
    public static Object field(Object target, String name) {
        Class<?> owner = target instanceof Class<?> c ? c : target.getClass();
        while (owner != null) {
            try {
                Field f = owner.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target instanceof Class ? null : target);
            } catch (NoSuchFieldException e) {
                owner = owner.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        throw new IllegalStateException("Veld ontbreekt: " + name);
    }

    /**
     * Creates a dynamic proxy for the interface named {@code interfaceName} that keeps default
     * {@link Object} behaviour (identity equals/hashCode) and forwards everything else to the
     * given handler.
     */
    public static Object proxy(String interfaceName, InvocationHandler handler) {
        return Proxy.newProxyInstance(
                Reflect.class.getClassLoader(), new Class<?>[] {type(interfaceName)}, (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return switch (method.getName()) {
                            case "hashCode" -> System.identityHashCode(proxy);
                            case "equals" -> proxy == args[0];
                            default -> "OnzeSMP Orders listener";
                        };
                    }
                    return handler.invoke(proxy, method, args);
                });
    }

    /** Calls a static method on {@code org.bukkit.Bukkit}. */
    public static Object bukkit(String name, Object... args) {
        return call(type("org.bukkit.Bukkit"), name, args);
    }

    /** Sends a prefixed OnzeSMP chat line to a player-like object. */
    public static void say(Object receiver, String message) {
        call(receiver, "sendMessage", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77" + message);
    }
}
