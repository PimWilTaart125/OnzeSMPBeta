/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.update;

import java.util.List;
import onzesmp.feature.rewards.Season1Features;

public final class RtpWorld209 {
    static final String WORLD = "OnzeSMPs1";
    static final String MIGRATION = "rtp.migrations.season1-world-209";

    public static void install(Object object) throws Throwable {
        RtpWorld209.migrate(object);
        if (Season1Features.invokeStatic(Class.forName("org.bukkit.Bukkit"), "getWorld", WORLD) == null) {
            Season1Features.log("RTP: wereld OnzeSMPs1 is nog niet geladen. Laad de bestaande wereld voordat spelers /rtp gebruiken.");
        }
    }

    static void migrate(Object object) throws Throwable {
        Object object2 = Season1Features.invoke(object, "getConfig", new Object[0]);
        if (Season1Features.invokeBoolean(object2, "getBoolean", MIGRATION, false)) {
            return;
        }
        Season1Features.invoke(object2, "set", "rtp.default-world", WORLD);
        Season1Features.invoke(object2, "set", "rtp.allowed-worlds", List.of(WORLD));
        Season1Features.invoke(object2, "set", MIGRATION, true);
        Season1Features.invoke(object, "saveConfig", new Object[0]);
    }
}

