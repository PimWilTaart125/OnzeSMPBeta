/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import onzesmp.util.Reflect;

public final class Theme196 {
    private Theme196() {
    }

    public static String style(String string) {
        if (string == null) {
            return "";
        }
        string = string.replace("\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a");
        if ((string = string.replace("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a").replace("\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7f", "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a")).contains("OnzeSMP")) {
            string = string.replace("\u00a7e", "\u00a7b").replace("\u00a76", "\u00a7b");
        }
        return string;
    }

    public static void send(Object object, String string) {
        Reflect.call(object, "sendMessage", Theme196.style(string));
    }
}

