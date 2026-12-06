/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;

public final class TagClickFix153 {
    private TagClickFix153() {
    }

    public static void handle(Object object) throws Throwable {
        String string;
        if (object == null) {
            return;
        }
        Object object2 = TagClickFix153.invoke0(object, "getWhoClicked");
        if (object2 == null) {
            return;
        }
        Object object3 = TagClickFix153.invoke0(object, "getRawSlot");
        if (!(object3 instanceof Number)) {
            return;
        }
        int n = ((Number)object3).intValue();
        Class<?> clazz = Class.forName("onzesmp.plugin.extra.TagOverhaul149", true, TagClickFix153.class.getClassLoader());
        Map map = (Map)TagClickFix153.staticField(clazz, "STATES");
        Object v = map.get(string = String.valueOf(TagClickFix153.invoke0(object2, "getUniqueId")));
        if (v == null) {
            return;
        }
        int n2 = ((Number)TagClickFix153.invoke0(v, "page")).intValue();
        int n3 = ((Number)TagClickFix153.invoke0(v, "pages")).intValue();
        Map map2 = (Map)TagClickFix153.invoke0(v, "slots");
        if (n == 45 && n2 > 0) {
            TagClickFix153.safeOpen(clazz, object2, n2 - 1);
            return;
        }
        if (n == 53 && n2 + 1 < n3) {
            TagClickFix153.safeOpen(clazz, object2, n2 + 1);
            return;
        }
        if (n == 49) {
            TagClickFix153.invokePrivate(clazz, "setCurrent", new Class[]{Object.class, String.class}, null, object2, "newbie");
            TagClickFix153.send(clazz, object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Tag \u00a78\u2022 \u00a77[Newbie] \u00a7fis nu actief.");
            TagClickFix153.safeOpen(clazz, object2, n2);
            return;
        }
        String string2 = (String)map2.get(n);
        if (string2 == null) {
            return;
        }
        Map map3 = (Map)TagClickFix153.invokePrivate(clazz, "tags", new Class[0], null, new Object[0]);
        Object v2 = map3.get(string2);
        if (v2 == null) {
            return;
        }
        boolean bl = (Boolean)TagClickFix153.invokePrivate(clazz, "unlocked", new Class[]{Object.class, Object.class}, null, v2, object2);
        if (!bl) {
            String string3 = String.valueOf(TagClickFix153.invokePrivate(clazz, "tagRequirement", new Class[]{Object.class}, null, v2));
            TagClickFix153.send(clazz, object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cTag locked \u00a78\u2022 \u00a77" + string3);
            return;
        }
        String string4 = String.valueOf(TagClickFix153.invokePrivate(clazz, "current", new Class[]{Object.class}, null, object2));
        if (string2.equals(string4) && !"newbie".equals(string2)) {
            TagClickFix153.invokePrivate(clazz, "setCurrent", new Class[]{Object.class, String.class}, null, object2, "newbie");
            TagClickFix153.send(clazz, object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Tag \u00a78\u2022 \u00a77[Newbie] \u00a7fis nu actief.");
        } else {
            TagClickFix153.invokePrivate(clazz, "setCurrent", new Class[]{Object.class, String.class}, null, object2, string2);
            String string5 = String.valueOf(TagClickFix153.invokePrivate(clazz, "tagColor", new Class[]{Object.class}, null, v2));
            String string6 = String.valueOf(TagClickFix153.invokePrivate(clazz, "tagLabel", new Class[]{Object.class}, null, v2));
            TagClickFix153.send(clazz, object2, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Tag \u00a78\u2022 " + string5 + "[" + string6 + "] \u00a7fis nu actief.");
        }
        TagClickFix153.safeOpen(clazz, object2, n2);
    }

    private static void safeOpen(Class<?> clazz, Object object, int n) throws Throwable {
        TagClickFix153.invokePrivate(clazz, "safeOpen", new Class[]{Object.class, Integer.TYPE}, null, object, n);
    }

    private static void send(Class<?> clazz, Object object, String string) {
        try {
            TagClickFix153.invokePrivate(clazz, "send", new Class[]{Object.class, String.class}, null, object, string);
        }
        catch (Throwable throwable) {
            try {
                Method method = object.getClass().getMethod("sendMessage", String.class);
                method.invoke(object, string);
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
        }
    }

    private static Object staticField(Class<?> clazz, String string) throws Throwable {
        Field field = clazz.getDeclaredField(string);
        field.setAccessible(true);
        return field.get(null);
    }

    private static Object invokePrivate(Class<?> clazz, String string, Class<?>[] classArray, Object object, Object ... objectArray) throws Throwable {
        Method method = clazz.getDeclaredMethod(string, classArray);
        method.setAccessible(true);
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Object invoke0(Object object, String string) throws Throwable {
        Method method = object.getClass().getMethod(string, new Class[0]);
        try {
            return method.invoke(object, new Object[0]);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }
}

