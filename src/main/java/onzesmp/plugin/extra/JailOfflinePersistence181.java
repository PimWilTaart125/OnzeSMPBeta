/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class JailOfflinePersistence181
implements Listener {
    private static final long PAUSED_UNTIL = Long.MAX_VALUE;
    private final JavaPlugin plugin;
    private final JailManager jail;
    private final DataFile data;

    private JailOfflinePersistence181(JavaPlugin javaPlugin, JailManager jailManager, DataFile dataFile) {
        this.plugin = javaPlugin;
        this.jail = jailManager;
        this.data = dataFile;
    }

    public static void init(JavaPlugin javaPlugin) {
        try {
            Field field = OnzeSMP.class.getDeclaredField("jailManager");
            field.setAccessible(true);
            Object object = field.get(javaPlugin);
            if (!(object instanceof JailManager)) {
                return;
            }
            JailManager jailManager = (JailManager)object;
            Field field2 = JailManager.class.getDeclaredField("data");
            field2.setAccessible(true);
            Object object2 = field2.get(jailManager);
            if (!(object2 instanceof DataFile)) {
                return;
            }
            DataFile dataFile = (DataFile)object2;
            Bukkit.getPluginManager().registerEvents((Listener)new JailOfflinePersistence181(javaPlugin, jailManager, dataFile), (Plugin)javaPlugin);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            // empty catch block
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        Player player = playerQuitEvent.getPlayer();
        UUID uUID = player.getUniqueId();
        if (!this.jail.isJailed(uUID)) {
            return;
        }
        long l = this.jail.remainingSeconds(uUID);
        if (l <= 0L) {
            return;
        }
        String string = "players." + String.valueOf(uUID);
        YamlConfiguration yamlConfiguration = this.data.get();
        yamlConfiguration.set(string + ".offline-remaining-seconds", (Object)l);
        yamlConfiguration.set(string + ".offline-paused-at", (Object)System.currentTimeMillis());
        yamlConfiguration.set(string + ".until", (Object)Long.MAX_VALUE);
        this.data.save();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent playerJoinEvent) {
        long l;
        String string;
        Player player = playerJoinEvent.getPlayer();
        UUID uUID = player.getUniqueId();
        String string2 = "players." + String.valueOf(uUID);
        YamlConfiguration yamlConfiguration = this.data.get();
        if (!yamlConfiguration.contains(string = string2 + ".offline-remaining-seconds")) {
            return;
        }
        long l2 = yamlConfiguration.getLong(string);
        if (l2 <= 0L) {
            yamlConfiguration.set(string, null);
            yamlConfiguration.set(string2 + ".offline-paused-at", null);
            this.data.save();
            this.jail.unjail(uUID);
            return;
        }
        long l3 = System.currentTimeMillis();
        try {
            l = Math.addExact(l3, Math.multiplyExact(l2, 1000L));
        }
        catch (ArithmeticException arithmeticException) {
            l = 0x7FFFFFFFFFFFFFFEL;
        }
        yamlConfiguration.set(string2 + ".until", (Object)l);
        yamlConfiguration.set(string, null);
        yamlConfiguration.set(string2 + ".offline-paused-at", null);
        this.data.save();
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.jail.enforce(player));
    }
}

