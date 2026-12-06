/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import static onzesmp.feature.rewards.Season1Features.*;

import java.util.Collection;
import java.util.Map;
import onzesmp.util.Reflect;

public final class CreatorAccess {
    private static final String PERMISSION = "onzesmp.shop.vip";

    private CreatorAccess() {
    }

    public static boolean allowed(Object object) {
        try {
            Object result = Reflect.call(object, "hasPermission", PERMISSION);
            return result instanceof Boolean && (Boolean)result;
        }
        catch (RuntimeException runtimeException) {
            return false;
        }
    }

    public static void checkBuy(Object object, Object object2) {
        Map map = (Map)Reflect.field(Reflect.type("onzesmp.plugin.extra.PremiumShop135"), "CATS");
        Object v = map.get("vip");
        if (v == null) {
            throw new IllegalStateException("VIP-categorie ontbreekt");
        }
        Collection collection = (Collection)Reflect.field(v, "items");
        if (collection.contains(object2) && !CreatorAccess.allowed(object)) {
            Reflect.say(object, "\u00a7cDeze shop vereist de permissie \u00a76onzesmp.shop.vip\u00a7c.");
            throw new SecurityException("Content Maker toegang geweigerd");
        }
    }
}

