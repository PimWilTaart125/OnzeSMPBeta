/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.lang.reflect.Proxy;
import java.util.Set;
import onzesmp.feature.rewards.Season1Features;

public final class GuiGuard211 {
    static final int NONE = 0;
    static final int MENU = 1;
    static final int SELL = 2;
    static final Set<String> HOLDERS = Set.of("onzesmp.plugin.extra.PremiumShopHolder140", "onzesmp.plugin.extra.HomeWarpHolder142", "onzesmp.plugin.extra.TagGuiHolder151");

    public static void install(Object object) throws Throwable {
        Object object2 = Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getScheduler", new Object[0]);
        Season1Features.invoke(object2, "runTask", object, (Runnable)() -> {
            try {
                Season1Features.event("org.bukkit.event.inventory.InventoryClickEvent", "HIGHEST", false, GuiGuard211::click);
                Season1Features.event("org.bukkit.event.inventory.InventoryDragEvent", "HIGHEST", false, GuiGuard211::drag);
                Season1Features.log("GUI-itembeveiliging actief.");
            }
            catch (Throwable throwable) {
                Season1Features.log("GUI-itembeveiliging kon niet laden: " + String.valueOf(throwable));
            }
        });
    }

    static String plain(String string) {
        return string.replaceAll("\u00a7.", "").trim();
    }

    static int classify(String string, String string2, String string3) {
        if (HOLDERS.contains(string2)) {
            return 1;
        }
        if (string3.startsWith("onzesmp.plugin.update.OrdersUpdate")) {
            return 1;
        }
        if (!string2.isEmpty()) {
            return 0;
        }
        String string4 = GuiGuard211.plain(string);
        if (string4.equals("OnzeSMP \u2022 Prullenbak")) {
            return 0;
        }
        if (string4.equals("OnzeSMP \u2022 Sell")) {
            return 2;
        }
        if (string4.startsWith("OnzeSMP \u2022 ") || string4.startsWith("OnzeSMP Auction House") || string4.equals("AH \u2022 Koop bevestigen") || string4.startsWith("OnzeSMP Tags") || string4.endsWith(" \u2022 CRATE ROLL")) {
            return 1;
        }
        return 0;
    }

    static int kind(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getTopInventory", new Object[0]);
        Object object3 = Season1Features.invoke(object2, "getHolder", new Object[0]);
        String string = "";
        if (object3 != null && Proxy.isProxyClass(object3.getClass())) {
            string = Proxy.getInvocationHandler(object3).getClass().getName();
        }
        return GuiGuard211.classify(String.valueOf(Season1Features.invoke(object, "getTitle", new Object[0])), object3 == null ? "" : object3.getClass().getName(), string);
    }

    static boolean blockClick(int n, int n2, int n3, String string, String string2) {
        if (n == 0) {
            return false;
        }
        if (n == 2) {
            if (n2 >= 45 && n2 < n3) {
                return true;
            }
            return string.equals("COLLECT_TO_CURSOR") || string.equals("MOVE_TO_OTHER_INVENTORY") || string2.equals("DOUBLE_CLICK") || string2.equals("NUMBER_KEY") || string2.equals("SWAP_OFFHAND") || string2.equals("SHIFT_LEFT") || string2.contains("DROP") || string2.equals("MIDDLE") || string2.equals("CREATIVE");
        }
        return n2 >= 0 && n2 < n3 || string.equals("MOVE_TO_OTHER_INVENTORY") || string.equals("COLLECT_TO_CURSOR") || string.equals("UNKNOWN");
    }

    static boolean blockDrag(int n, int n2, Iterable<?> iterable) {
        if (n == 0) {
            return false;
        }
        for (Object obj : iterable) {
            int n3 = ((Number)obj).intValue();
            if (n3 < 0 || n3 >= n2 || n != 1 && n3 < 45) continue;
            return true;
        }
        return false;
    }

    static void click(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getView", new Object[0]);
        int n = GuiGuard211.kind(object2);
        if (n == 0) {
            return;
        }
        int n2 = ((Number)Season1Features.invoke(Season1Features.invoke(object2, "getTopInventory", new Object[0]), "getSize", new Object[0])).intValue();
        if (GuiGuard211.blockClick(n, ((Number)Season1Features.invoke(object, "getRawSlot", new Object[0])).intValue(), n2, String.valueOf(Season1Features.invoke(object, "getAction", new Object[0])), String.valueOf(Season1Features.invoke(object, "getClick", new Object[0])))) {
            Season1Features.invoke(object, "setCancelled", true);
        }
    }

    static void drag(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getView", new Object[0]);
        int n = GuiGuard211.kind(object2);
        if (n == 0) {
            return;
        }
        int n2 = ((Number)Season1Features.invoke(Season1Features.invoke(object2, "getTopInventory", new Object[0]), "getSize", new Object[0])).intValue();
        if (GuiGuard211.blockDrag(n, n2, (Iterable)Season1Features.invoke(object, "getRawSlots", new Object[0]))) {
            Season1Features.invoke(object, "setCancelled", true);
        }
    }
}

