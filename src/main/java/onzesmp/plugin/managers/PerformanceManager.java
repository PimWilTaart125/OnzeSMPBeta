/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 *  org.bukkit.util.Vector
 */
package onzesmp.plugin.managers;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.OnzeSMP;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

public final class PerformanceManager {
    private final OnzeSMP plugin;
    private final Map<UUID, PlayerDistances> originalDistances = new ConcurrentHashMap<UUID, PlayerDistances>();
    private final Map<UUID, Set<UUID>> hiddenEntities = new ConcurrentHashMap<UUID, Set<UUID>>();
    private BukkitTask distanceTask;
    private BukkitTask cullingTask;
    private static final Set<EntityType> SAFE_CULL_TYPES = EnumSet.of(EntityType.ITEM_FRAME, new EntityType[]{EntityType.ITEM_FRAME, EntityType.GLOW_ITEM_FRAME, EntityType.PAINTING, EntityType.TEXT_DISPLAY, EntityType.BLOCK_DISPLAY, EntityType.ITEM_DISPLAY});

    public PerformanceManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.reload();
    }

    public void reload() {
        this.stopTasks(false);
        if (!this.enabled()) {
            this.showAllHidden();
            this.restoreAll();
            return;
        }
        long l = Math.max(40L, this.plugin.getConfig().getLong("performance.dynamic-distance.adjust-seconds", 5L) * 20L);
        this.distanceTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::updateDistances, 20L, l);
        if (this.plugin.getConfig().getBoolean("performance.entity-culling.enabled", true)) {
            long l2 = Math.max(5L, this.plugin.getConfig().getLong("performance.entity-culling.interval-ticks", 10L));
            this.cullingTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, this::updateEntityCulling, 40L, l2);
        } else {
            this.showAllHidden();
        }
    }

    public boolean enabled() {
        return this.plugin.getConfig().getBoolean("performance.enabled", true);
    }

    public void handleJoin(Player player) {
        this.rememberOriginal(player);
        if (this.enabled()) {
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> this.applyTargetDistances(player), 20L);
        }
    }

    public void handleQuit(Player player) {
        this.showHiddenFor(player);
        this.originalDistances.remove(player.getUniqueId());
    }

    public void shutdown() {
        this.stopTasks(false);
        this.showAllHidden();
        this.restoreAll();
        this.originalDistances.clear();
    }

    public String status() {
        double d = this.currentTps();
        int n = Bukkit.getOnlinePlayers().size();
        TargetDistances targetDistances = this.calculateTargetDistances(d, n);
        int n2 = this.hiddenEntities.values().stream().mapToInt(Set::size).sum();
        return String.format(Locale.US, "TPS %.2f | spelers %d | view %d | send %d | simulation %d | verborgen visuele entities %d", d, n, targetDistances.view(), targetDistances.send(), targetDistances.simulation(), n2);
    }

    private void updateDistances() {
        if (!this.enabled()) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.applyTargetDistances(player);
        }
    }

    private void applyTargetDistances(Player player) {
        int n;
        if (!player.isOnline() || !this.enabled()) {
            return;
        }
        this.rememberOriginal(player);
        TargetDistances targetDistances = this.calculateTargetDistances(this.currentTps(), Bukkit.getOnlinePlayers().size());
        boolean bl = this.plugin.getConfig().getBoolean("performance.dynamic-distance.gradual-changes", true);
        int n2 = bl ? PerformanceManager.stepToward(player.getViewDistance(), targetDistances.view()) : targetDistances.view();
        int n3 = bl ? PerformanceManager.stepToward(player.getSendViewDistance(), targetDistances.send()) : targetDistances.send();
        int n4 = n = bl ? PerformanceManager.stepToward(player.getSimulationDistance(), targetDistances.simulation()) : targetDistances.simulation();
        if (player.getViewDistance() != n2) {
            player.setViewDistance(n2);
        }
        if (player.getSendViewDistance() != n3) {
            player.setSendViewDistance(n3);
        }
        if (player.getSimulationDistance() != n) {
            player.setSimulationDistance(n);
        }
    }

    private TargetDistances calculateTargetDistances(double d, int n) {
        int n2 = PerformanceManager.clamp(this.plugin.getConfig().getInt("performance.dynamic-distance.min-view-distance", 5), 2, 32);
        int n3 = PerformanceManager.clamp(this.plugin.getConfig().getInt("performance.dynamic-distance.max-view-distance", 10), n2, 32);
        int n4 = PerformanceManager.clamp(this.plugin.getConfig().getInt("performance.dynamic-distance.min-simulation-distance", 4), 2, 32);
        int n5 = PerformanceManager.clamp(this.plugin.getConfig().getInt("performance.dynamic-distance.max-simulation-distance", 8), n4, 32);
        int n6 = PerformanceManager.clamp(this.plugin.getConfig().getInt("performance.dynamic-distance.min-send-distance", n2), 2, 32);
        int n7 = PerformanceManager.clamp(this.plugin.getConfig().getInt("performance.dynamic-distance.max-send-distance", n3), n6, 32);
        double d2 = this.plugin.getConfig().getDouble("performance.dynamic-distance.healthy-tps", 19.5);
        double d3 = this.plugin.getConfig().getDouble("performance.dynamic-distance.emergency-tps", 17.0);
        int n8 = Math.max(1, this.plugin.getConfig().getInt("performance.dynamic-distance.soft-player-count", 20));
        int n9 = Math.max(n8 + 1, this.plugin.getConfig().getInt("performance.dynamic-distance.heavy-player-count", 40));
        double d4 = d >= d2 ? 1.0 : (d <= d3 ? 0.0 : (d - d3) / Math.max(0.1, d2 - d3));
        double d5 = n <= n8 ? 1.0 : (n >= n9 ? 0.0 : 1.0 - (double)(n - n8) / (double)(n9 - n8));
        double d6 = Math.min(d4, d5);
        int n10 = PerformanceManager.interpolate(n2, n3, d6);
        int n11 = PerformanceManager.interpolate(n6, n7, d6);
        int n12 = PerformanceManager.interpolate(n4, n5, d6);
        return new TargetDistances(n10, n11, n12);
    }

    private void updateEntityCulling() {
        if (!this.enabled() || !this.plugin.getConfig().getBoolean("performance.entity-culling.enabled", true)) {
            return;
        }
        double d = Math.max(16.0, this.plugin.getConfig().getDouble("performance.entity-culling.radius", 64.0));
        double d2 = Math.max(4.0, this.plugin.getConfig().getDouble("performance.entity-culling.min-distance", 18.0));
        double d3 = Math.max(-1.0, Math.min(1.0, this.plugin.getConfig().getDouble("performance.entity-culling.view-dot-threshold", -0.1)));
        double d4 = d * d;
        double d5 = d2 * d2;
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uUID2;
            UUID uUID3 = player.getUniqueId();
            Set set = this.hiddenEntities.computeIfAbsent(uUID3, uUID -> ConcurrentHashMap.newKeySet());
            HashSet<UUID> hashSet = new HashSet<UUID>();
            Location location = player.getEyeLocation();
            Vector vector = location.getDirection().normalize();
            for (Entity object : player.getWorld().getNearbyEntities(player.getLocation(), d, d, d)) {
                if (!this.shouldCullType(object.getType())) continue;
                uUID2 = object.getUniqueId();
                hashSet.add(uUID2);
                Location location2 = object.getLocation();
                double d6 = location2.distanceSquared(location);
                if (d6 < d5 || d6 > d4) {
                    this.showIfHidden(player, (Entity)object, set);
                    continue;
                }
                Vector vector2 = location2.toVector().subtract(location.toVector());
                if (vector2.lengthSquared() < 1.0E-4) {
                    this.showIfHidden(player, (Entity)object, set);
                    continue;
                }
                double d7 = vector.dot(vector2.normalize());
                if (d7 < d3) {
                    if (set.contains(uUID2)) continue;
                    player.hideEntity((Plugin)this.plugin, object);
                    set.add(uUID2);
                    continue;
                }
                this.showIfHidden(player, (Entity)object, set);
            }
            for (Object object : new HashSet<UUID>(set)) {
                if (hashSet.contains(object)) continue;
                Entity entity = Bukkit.getEntity((UUID)object);
                if (entity != null) {
                    player.showEntity((Plugin)this.plugin, entity);
                }
                set.remove(object);
            }
        }
    }

    private boolean shouldCullType(EntityType entityType) {
        if (!SAFE_CULL_TYPES.contains(entityType)) {
            return false;
        }
        List list = this.plugin.getConfig().getStringList("performance.entity-culling.types");
        if (list.isEmpty()) {
            return true;
        }
        String string = entityType.name();
        return list.stream().anyMatch(string2 -> string.equalsIgnoreCase((String)string2));
    }

    private void showIfHidden(Player player, Entity entity, Set<UUID> set) {
        if (set.remove(entity.getUniqueId())) {
            player.showEntity((Plugin)this.plugin, entity);
        }
    }

    private void showHiddenFor(Player player) {
        Set<UUID> set = this.hiddenEntities.remove(player.getUniqueId());
        if (set == null) {
            return;
        }
        for (UUID uUID : set) {
            Entity entity = Bukkit.getEntity((UUID)uUID);
            if (entity == null) continue;
            player.showEntity((Plugin)this.plugin, entity);
        }
    }

    private void showAllHidden() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.showHiddenFor(player);
        }
        this.hiddenEntities.clear();
    }

    private void rememberOriginal(Player player) {
        this.originalDistances.computeIfAbsent(player.getUniqueId(), uUID -> new PlayerDistances(player.getViewDistance(), player.getSendViewDistance(), player.getSimulationDistance()));
    }

    private void restoreAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerDistances playerDistances = this.originalDistances.get(player.getUniqueId());
            if (playerDistances == null) continue;
            player.setViewDistance(playerDistances.view());
            player.setSendViewDistance(playerDistances.send());
            player.setSimulationDistance(playerDistances.simulation());
        }
    }

    private void stopTasks(boolean bl) {
        if (this.distanceTask != null) {
            this.distanceTask.cancel();
            this.distanceTask = null;
        }
        if (this.cullingTask != null) {
            this.cullingTask.cancel();
            this.cullingTask = null;
        }
        if (bl) {
            this.showAllHidden();
            this.restoreAll();
        }
    }

    private double currentTps() {
        double[] dArray = Bukkit.getServer().getTPS();
        return dArray.length == 0 ? 20.0 : Math.min(20.0, dArray[0]);
    }

    private static int interpolate(int n, int n2, double d) {
        return PerformanceManager.clamp((int)Math.round((double)n + (double)(n2 - n) * Math.max(0.0, Math.min(1.0, d))), n, n2);
    }

    private static int stepToward(int n, int n2) {
        if (n < n2) {
            return n + 1;
        }
        if (n > n2) {
            return n - 1;
        }
        return n;
    }

    private static int clamp(int n, int n2, int n3) {
        return Math.max(n2, Math.min(n3, n));
    }

    private record TargetDistances(int view, int send, int simulation) {
    }

    private record PlayerDistances(int view, int send, int simulation) {
    }
}

