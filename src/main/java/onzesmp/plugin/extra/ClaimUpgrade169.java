/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.projectiles.ProjectileSource
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.extra.ClaimArenaUpgrade170;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.projectiles.ProjectileSource;

public final class ClaimUpgrade169
implements Listener {
    private static final Set<UUID> BYPASS = ConcurrentHashMap.newKeySet();
    private static volatile boolean initialized;
    private static volatile Object claimManager;

    private ClaimUpgrade169() {
    }

    public static synchronized void init(Object object, Object object2) {
        claimManager = object2;
        if (initialized || !(object instanceof Plugin)) {
            ClaimArenaUpgrade170.init(object, object2);
            return;
        }
        initialized = true;
        Bukkit.getPluginManager().registerEvents((Listener)new ClaimUpgrade169(), (Plugin)object);
        ClaimArenaUpgrade170.init(object, object2);
    }

    public static boolean isBypass(Player player) {
        return player != null && BYPASS.contains(player.getUniqueId());
    }

    public static boolean trusted(Object object, Object object2, Object object3) {
        boolean bl;
        if (!(object2 instanceof Player) || !(object3 instanceof Location) || object == null) {
            return false;
        }
        Player player = (Player)object2;
        Location location = (Location)object3;
        try {
            Method method = object.getClass().getMethod("isOwner", Player.class, Location.class);
            if (Boolean.TRUE.equals(method.invoke(object, player, location))) {
                return true;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (ClaimUpgrade169.isBypass(player)) {
            return true;
        }
        boolean bl2 = bl = player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.claim.bypass");
        if (!bl) {
            try {
                Method method = object.getClass().getMethod("trustedLegacy169", Player.class, Location.class);
                return Boolean.TRUE.equals(method.invoke(object, player, location));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return ClaimUpgrade169.explicitlyTrusted(object, player, location);
    }

    public static boolean unclaim(Object object, Object object2) {
        if (!(object2 instanceof Player) || object == null) {
            return false;
        }
        Player player = (Player)object2;
        try {
            boolean bl;
            Method method = player.getClass().getMethod("getLocation", new Class[0]);
            Object object3 = method.invoke(player, new Object[0]);
            Method method2 = object.getClass().getMethod("isOwner", Player.class, Location.class);
            boolean bl2 = bl = object3 instanceof Location && Boolean.TRUE.equals(method2.invoke(object, player, object3));
            if (!bl && !ClaimUpgrade169.isBypass(player)) {
                return false;
            }
            Method method3 = object.getClass().getMethod("unclaimLegacy169", Player.class);
            return Boolean.TRUE.equals(method3.invoke(object, player));
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onStaffBypass(PlayerCommandPreprocessEvent playerCommandPreprocessEvent) {
        String string = playerCommandPreprocessEvent.getMessage();
        if (string == null) {
            return;
        }
        String string2 = string.trim().toLowerCase(Locale.ROOT);
        if (!string2.equals("/staffbypass") && !string2.equals("/claimbypass")) {
            return;
        }
        playerCommandPreprocessEvent.setCancelled(true);
        Player player = playerCommandPreprocessEvent.getPlayer();
        if (player == null || !player.hasPermission("onzesmp.admin") && !player.isOp()) {
            if (player != null) {
                Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cGeen permissie.");
            }
            return;
        }
        UUID uUID = player.getUniqueId();
        if (BYPASS.remove(uUID)) {
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cStaff Claim Bypass: UIT");
        } else {
            BYPASS.add(uUID);
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7aStaff Claim Bypass: AAN");
            Theme196.send(player, "\u00a77Je kunt nu tijdelijk bouwen, interacten en entities raken in andere claims.");
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onProtectedEntityDamage(EntityDamageByEntityEvent entityDamageByEntityEvent) {
        Player player = this.attacker(entityDamageByEntityEvent.getDamager());
        if (player == null || claimManager == null || entityDamageByEntityEvent.getEntity() == null) {
            return;
        }
        Location location = entityDamageByEntityEvent.getEntity().getLocation();
        if (location == null) {
            return;
        }
        try {
            Method method = claimManager.getClass().getMethod("exists", Location.class);
            if (!Boolean.TRUE.equals(method.invoke(claimManager, location))) {
                return;
            }
            Method method2 = claimManager.getClass().getMethod("trusted", Player.class, Location.class);
            if (Boolean.TRUE.equals(method2.invoke(claimManager, player, location))) {
                return;
            }
            entityDamageByEntityEvent.setCancelled(true);
            Theme196.send(player, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7cJe bent niet vertrouwd in deze claim. Je kunt hier geen entities doden.");
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        if (playerQuitEvent.getPlayer() != null) {
            BYPASS.remove(playerQuitEvent.getPlayer().getUniqueId());
        }
    }

    private Player attacker(Entity entity) {
        ProjectileSource projectileSource;
        if (entity instanceof Player) {
            return (Player)entity;
        }
        if (entity instanceof Projectile && (projectileSource = ((Projectile)entity).getShooter()) instanceof Player) {
            return (Player)projectileSource;
        }
        return null;
    }

    private static boolean explicitlyTrusted(Object object, Player player, Location location) {
        try {
            Method method = object.getClass().getDeclaredMethod("findRegion", Location.class);
            method.setAccessible(true);
            Object object2 = method.invoke(object, location);
            if (object2 != null) {
                Field field = object2.getClass().getDeclaredField("trusted");
                field.setAccessible(true);
                Object object3 = field.get(object2);
                return object3 instanceof Set && ((Set)object3).contains(player.getUniqueId());
            }
            Method method2 = object.getClass().getDeclaredMethod("legacyExists", Location.class);
            method2.setAccessible(true);
            if (!Boolean.TRUE.equals(method2.invoke(object, location))) {
                return false;
            }
            Method method3 = object.getClass().getDeclaredMethod("legacyKey", Location.class);
            method3.setAccessible(true);
            String string = String.valueOf(method3.invoke(object, location));
            Field field = object.getClass().getDeclaredField("data");
            field.setAccessible(true);
            Object object4 = field.get(object);
            Method method4 = object4.getClass().getMethod("get", new Class[0]);
            Object object5 = method4.invoke(object4, new Object[0]);
            Method method5 = object5.getClass().getMethod("getStringList", String.class);
            Object object6 = method5.invoke(object5, string + ".trusted");
            return object6 instanceof List && ((List)object6).contains(player.getUniqueId().toString());
        }
        catch (Throwable throwable) {
            return false;
        }
    }
}

