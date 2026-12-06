/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class JailAddonManager {
    private static volatile JailAddonManager INSTANCE;
    private final OnzeSMP plugin;
    private final JailManager jail;
    private final DataFile data;
    private BukkitTask task;
    private DataFile cachedJailData;
    private final Map<UUID, Long> buttonPromptSince = new HashMap<UUID, Long>();
    private final Map<UUID, JailManager.ButtonType> trackedButtons = new HashMap<UUID, JailManager.ButtonType>();
    private final Map<UUID, Long> lastPhysicalButtonAt = new HashMap<UUID, Long>();
    private final Map<UUID, JailManager.ButtonType> lastPhysicalButtonType = new HashMap<UUID, JailManager.ButtonType>();
    private final Map<UUID, Long> lastAcceptedButtonAt = new HashMap<UUID, Long>();
    private final Map<UUID, JailManager.ButtonType> lastAcceptedButtonType = new HashMap<UUID, JailManager.ButtonType>();

    public JailAddonManager(OnzeSMP onzeSMP, JailManager jailManager) {
        this.plugin = onzeSMP;
        this.jail = jailManager;
        this.data = new DataFile(onzeSMP, "jail-extra.yml");
        INSTANCE = this;
        this.task = Bukkit.getScheduler().runTaskTimer((Plugin)onzeSMP, this::tick, 1L, 10L);
    }

    public static JailAddonManager getInstance() {
        return INSTANCE;
    }

    public boolean isAwaitingSorry(UUID uUID) {
        return uUID != null && this.data.get().getBoolean("awaiting." + String.valueOf(uUID) + ".active", false);
    }

    public boolean isFinalChallenge(UUID uUID) {
        return uUID != null && this.data.get().getBoolean("final." + String.valueOf(uUID) + ".active", false);
    }

    public void recordReason(UUID uUID, String string) {
        if (uUID == null) {
            return;
        }
        this.data.get().set("reasons." + String.valueOf(uUID), (Object)(string == null || string.isBlank() ? "onbekende reden" : string));
        this.data.save();
    }

    public String reason(UUID uUID) {
        String string = this.data.get().getString("reasons." + String.valueOf(uUID), "onbekende reden");
        return string == null || string.isBlank() ? "onbekende reden" : string;
    }

    public void rememberReturnLocation(Player player) {
        if (player == null) {
            return;
        }
        UUID uUID = player.getUniqueId();
        String string = "return." + String.valueOf(uUID);
        this.data.get().set(string, null);
        ConfigurationSection configurationSection = this.data.get().createSection(string);
        LocationUtil.save(configurationSection, player.getLocation().clone());
        this.data.get().set("awaiting." + String.valueOf(uUID), null);
        this.data.get().set("final." + String.valueOf(uUID), null);
        this.data.save();
    }

    public Location getReturnLocation(UUID uUID) {
        if (uUID == null) {
            return null;
        }
        Location location = LocationUtil.load(this.data.get().getConfigurationSection("return." + String.valueOf(uUID)));
        return location == null ? null : location.clone();
    }

    public boolean releaseAndReturn(UUID uUID) {
        if (uUID == null) {
            return false;
        }
        Location location = this.getReturnLocation(uUID);
        boolean bl = this.jail.unjail(uUID);
        if (!bl) {
            return false;
        }
        this.data.get().set("awaiting." + String.valueOf(uUID), null);
        this.data.get().set("final." + String.valueOf(uUID), null);
        this.data.save();
        Player player = Bukkit.getPlayer((UUID)uUID);
        if (player != null && location != null) {
            this.teleportBack(player, location);
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> this.teleportBack(player, location), 2L);
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> this.teleportBack(player, location), 10L);
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                this.teleportBack(player, location);
                this.data.get().set("return." + String.valueOf(uUID), null);
                this.data.save();
            }, 30L);
        } else {
            this.plugin.getLogger().warning("Jail release voor " + String.valueOf(uUID) + " gelukt, maar return-locatie kon niet direct worden gebruikt.");
        }
        return true;
    }

    private void teleportBack(Player player, Location location) {
        try {
            if (player != null && player.isOnline() && location != null && !this.jail.isJailed(player.getUniqueId())) {
                player.teleport(location);
            }
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("Kon speler niet terug teleporteren na jail: " + throwable.getClass().getSimpleName());
        }
    }

    private Map<UUID, JailManager.ButtonType> expectedButtons() {
        try {
            Field field = JailManager.class.getDeclaredField("expectedButtons");
            field.setAccessible(true);
            return (Map)field.get(this.jail);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            this.plugin.getLogger().warning("Kon jail expectedButtons niet lezen: " + reflectiveOperationException.getClass().getSimpleName());
            return Collections.emptyMap();
        }
    }

    private DataFile jailData() {
        if (this.cachedJailData != null) {
            return this.cachedJailData;
        }
        try {
            Field field = JailManager.class.getDeclaredField("data");
            field.setAccessible(true);
            Object object = field.get(this.jail);
            if (object instanceof DataFile) {
                DataFile dataFile;
                this.cachedJailData = dataFile = (DataFile)object;
            }
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            this.plugin.getLogger().warning("Kon jail databestand niet openen voor final-button flow: " + reflectiveOperationException.getClass().getSimpleName());
        }
        return this.cachedJailData;
    }

    private long rawUntil(UUID uUID) {
        DataFile dataFile = this.jailData();
        return dataFile == null ? 0L : dataFile.get().getLong("players." + String.valueOf(uUID) + ".until", 0L);
    }

    private void setRawUntil(UUID uUID, long l) {
        DataFile dataFile = this.jailData();
        if (dataFile == null) {
            return;
        }
        dataFile.get().set("players." + String.valueOf(uUID) + ".until", (Object)l);
        dataFile.save();
    }

    private long holdMillis() {
        long l = Math.max(300L, this.plugin.getConfig().getLong("jail.sorry-hold-seconds", 315360000L));
        return l * 1000L;
    }

    private List<JailManager.ButtonType> availableButtons() {
        DataFile dataFile = this.jailData();
        ArrayList<JailManager.ButtonType> arrayList = new ArrayList<JailManager.ButtonType>();
        if (dataFile != null) {
            for (JailManager.ButtonType buttonType : JailManager.ButtonType.values()) {
                String string = "buttons." + buttonType.name().toLowerCase(Locale.ROOT);
                if (dataFile.get().getConfigurationSection(string + ".button") == null && dataFile.get().getConfigurationSection(string + ".base") == null) continue;
                arrayList.add(buttonType);
            }
        }
        return arrayList;
    }

    private JailManager.ButtonType assignFinalButton(Player player, boolean bl) {
        UUID uUID = player.getUniqueId();
        List<JailManager.ButtonType> list = this.availableButtons();
        if (list.isEmpty()) {
            this.expectedButtons().remove(uUID);
            this.trackedButtons.remove(uUID);
            this.buttonPromptSince.remove(uUID);
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je tijd is voorbij, maar er zijn geen jailknoppen ingesteld. Vraag staff om de jail setup te controleren."));
            return null;
        }
        JailManager.ButtonType buttonType = list.get(ThreadLocalRandom.current().nextInt(list.size()));
        this.expectedButtons().put(uUID, buttonType);
        this.trackedButtons.put(uUID, buttonType);
        this.buttonPromptSince.put(uUID, System.currentTimeMillis());
        int n = Math.max(1, this.plugin.getConfig().getInt("jail.button-response-seconds", 5));
        String string = bl ? "Nieuwe laatste opdracht: " : "Je normale jailtijd is voorbij. ";
        MessageUtil.send((CommandSender)player, MessageUtil.jail(string + "druk binnen \u00a7e" + n + " seconden \u00a7fop de \u00a7eLAATSTE " + buttonType.name() + " knop\u00a7f. Je moet binnen \u00a7e4 blokken \u00a7fvan de knop staan. Daarna moet je \u00a7b/sorry \u00a7ftypen om vrij te komen."));
        return buttonType;
    }

    private void activateFinalChallenge(Player player) {
        UUID uUID = player.getUniqueId();
        if (this.isAwaitingSorry(uUID) || this.isFinalChallenge(uUID)) {
            return;
        }
        this.setRawUntil(uUID, System.currentTimeMillis() + this.holdMillis());
        this.data.get().set("final." + String.valueOf(uUID) + ".active", (Object)true);
        this.data.get().set("final." + String.valueOf(uUID) + ".since", (Object)System.currentTimeMillis());
        this.data.save();
        this.assignFinalButton(player, false);
    }

    public void handlePhysicalButton(Player player, JailManager.ButtonType buttonType, Location location) {
        UUID uUID = player.getUniqueId();
        if (!this.jail.isJailed(uUID)) {
            return;
        }
        long l = System.currentTimeMillis();
        Long l2 = this.lastPhysicalButtonAt.get(uUID);
        JailManager.ButtonType buttonType2 = this.lastPhysicalButtonType.get(uUID);
        if (l2 != null && buttonType2 == buttonType && l - l2 < 750L) {
            return;
        }
        this.lastPhysicalButtonAt.put(uUID, l);
        this.lastPhysicalButtonType.put(uUID, buttonType);
        if (this.isAwaitingSorry(uUID)) {
            MessageUtil.send((CommandSender)player, MessageUtil.jail("Je laatste knop is al goed. Typ nu \u00a7b/sorry \u00a7fom vrij te komen."));
            return;
        }
        Map<UUID, JailManager.ButtonType> map = this.expectedButtons();
        JailManager.ButtonType buttonType3 = map.get(uUID);
        if (buttonType3 == null) {
            Long l3 = this.lastAcceptedButtonAt.get(uUID);
            JailManager.ButtonType buttonType4 = this.lastAcceptedButtonType.get(uUID);
            if (l3 != null && buttonType4 == buttonType && l - l3 < 2000L) {
                return;
            }
            long l4 = Math.max(0L, this.plugin.getConfig().getLong("jail.unsolicited-button-extra-seconds", 60L));
            if (l4 > 0L) {
                this.jail.addTime(uUID, l4);
            }
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Er was geen knop genoemd. +" + JailManager.formatDuration(l4) + " jailtijd."));
            return;
        }
        if (this.jail.isStandingOnBlackWool(player)) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je staat op BLACK_WOOL. Deze knop telt niet en je jailtijd blijft hetzelfde."));
            return;
        }
        double d = this.plugin.getConfig().getDouble("jail.button-max-distance", 4.0);
        if (!player.getWorld().equals((Object)location.getWorld()) || player.getLocation().distanceSquared(location) > d * d) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je staat te ver van de knop. Je moet binnen \u00a7e" + String.format(Locale.ROOT, "%.0f", d) + " blokken \u00a7fstaan. De knop telt niet."));
            return;
        }
        long l5 = this.buttonPromptSince.getOrDefault(uUID, System.currentTimeMillis());
        long l6 = Math.max(1000L, this.plugin.getConfig().getLong("jail.button-response-seconds", 5L) * 1000L);
        if (System.currentTimeMillis() - l5 > l6) {
            map.remove(uUID);
            this.trackedButtons.remove(uUID);
            this.buttonPromptSince.remove(uUID);
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Te laat! Je had maar " + l6 / 1000L + " seconden. Je jailtijd blijft hetzelfde."));
            if (this.isFinalChallenge(uUID)) {
                this.assignFinalButton(player, true);
            }
            return;
        }
        if (buttonType3 != buttonType) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Verkeerde knop. Je jailtijd blijft hetzelfde. Druk snel op \u00a7e" + buttonType3.name() + "\u00a7f."));
            return;
        }
        this.lastAcceptedButtonAt.put(uUID, l);
        this.lastAcceptedButtonType.put(uUID, buttonType);
        map.remove(uUID);
        this.trackedButtons.remove(uUID);
        this.buttonPromptSince.remove(uUID);
        if (this.isFinalChallenge(uUID)) {
            this.data.get().set("final." + String.valueOf(uUID), null);
            this.data.get().set("awaiting." + String.valueOf(uUID) + ".active", (Object)true);
            this.data.get().set("awaiting." + String.valueOf(uUID) + ".since", (Object)System.currentTimeMillis());
            this.data.save();
            this.setRawUntil(uUID, System.currentTimeMillis() + this.holdMillis());
            MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Laatste knop correct! Je hebt alle opdrachten voltooid. Typ nu ?b/sorry ?fom de jail te verlaten."));
            return;
        }
        long l7 = this.plugin.getConfig().getLong("jail.correct-button-reduce-seconds", 60L);
        long l8 = this.jail.remainingSeconds(uUID);
        if (l8 <= l7) {
            this.activateFinalChallenge(player);
            return;
        }
        this.jail.reduceTime(uUID, l7);
        long l9 = this.jail.remainingSeconds(uUID);
        MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Goed zo! \u00a7a-1 minuut\u00a7f. Je hebt nog \u00a7e" + JailManager.formatDuration(l9) + " \u00a7fjailtijd te gaan."));
    }

    public boolean saySorry(Player player) {
        UUID uUID = player.getUniqueId();
        if (!this.isAwaitingSorry(uUID)) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je moet eerst je laatste correcte knopopdracht afmaken voordat /sorry werkt."));
            return false;
        }
        String string = this.reason(uUID);
        Location location = this.getReturnLocation(uUID);
        if (!this.releaseAndReturn(uUID)) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailError("Je kon niet uit jail worden gehaald. Meld dit bij staff."));
            return false;
        }
        MessageUtil.broadcast("\u00a7b\u00a7lOnzeSMP \u00a76Jail \u00a78\u00bb \u00a7f" + player.getName() + " heeft \u00a7a/sorry \u00a7fgezegd voor \u00a7e" + string + "\u00a7f en is vrijgelaten.");
        if (location != null) {
            MessageUtil.send((CommandSender)player, MessageUtil.jailSuccess("Je bent vrij! Je wordt teruggezet naar de plek waar je v\u00f3\u00f3r jail stond."));
        }
        return true;
    }

    public long displayRemaining(UUID uUID) {
        if (this.isAwaitingSorry(uUID) || this.isFinalChallenge(uUID)) {
            return 0L;
        }
        long l = this.rawUntil(uUID);
        return l <= 0L ? 0L : Math.max(0L, (l - System.currentTimeMillis() + 999L) / 1000L);
    }

    private void tick() {
        long l = System.currentTimeMillis();
        Map<UUID, JailManager.ButtonType> map = this.expectedButtons();
        long l2 = Math.max(1000L, this.plugin.getConfig().getLong("jail.button-response-seconds", 5L) * 1000L);
        for (Player player : Bukkit.getOnlinePlayers()) {
            UUID uUID = player.getUniqueId();
            long l3 = this.rawUntil(uUID);
            if (l3 <= 0L) {
                this.trackedButtons.remove(uUID);
                this.buttonPromptSince.remove(uUID);
                continue;
            }
            player.setFoodLevel(20);
            player.setSaturation(20.0f);
            if (this.isAwaitingSorry(uUID)) {
                map.remove(uUID);
                this.trackedButtons.remove(uUID);
                this.buttonPromptSince.remove(uUID);
                if (l3 - l >= 60000L) continue;
                this.setRawUntil(uUID, l + this.holdMillis());
                continue;
            }
            JailManager.ButtonType buttonType = map.get(uUID);
            if (buttonType != null) {
                JailManager.ButtonType buttonType2 = this.trackedButtons.get(uUID);
                if (buttonType2 != buttonType || !this.buttonPromptSince.containsKey(uUID)) {
                    this.trackedButtons.put(uUID, buttonType);
                    this.buttonPromptSince.put(uUID, l);
                    int n = (int)Math.max(1L, l2 / 1000L);
                    MessageUtil.send((CommandSender)player, MessageUtil.jail("Je hebt \u00a7e" + n + " seconden \u00a7fom de \u00a7e" + buttonType.name() + " knop \u00a7fin te drukken. Je moet binnen \u00a7e4 blokken \u00a7fvan de knop staan."));
                } else if (l - this.buttonPromptSince.get(uUID) > l2) {
                    map.remove(uUID);
                    this.trackedButtons.remove(uUID);
                    this.buttonPromptSince.remove(uUID);
                    MessageUtil.send((CommandSender)player, MessageUtil.jailError("Te laat! De " + buttonType.name() + " knopopdracht is verlopen. Je jailtijd blijft hetzelfde."));
                    if (!this.isFinalChallenge(uUID)) continue;
                    this.assignFinalButton(player, true);
                    continue;
                }
            } else {
                this.trackedButtons.remove(uUID);
                this.buttonPromptSince.remove(uUID);
            }
            if (this.isFinalChallenge(uUID)) {
                if (l3 - l < 60000L) {
                    this.setRawUntil(uUID, l + this.holdMillis());
                }
                if (map.containsKey(uUID)) continue;
                this.assignFinalButton(player, true);
                continue;
            }
            if (l3 <= l || l3 - l > 2500L) continue;
            this.activateFinalChallenge(player);
        }
    }

    public void clear(UUID uUID) {
        this.data.get().set("awaiting." + String.valueOf(uUID), null);
        this.data.get().set("final." + String.valueOf(uUID), null);
        this.data.get().set("return." + String.valueOf(uUID), null);
        this.trackedButtons.remove(uUID);
        this.buttonPromptSince.remove(uUID);
        this.lastPhysicalButtonAt.remove(uUID);
        this.lastPhysicalButtonType.remove(uUID);
        this.lastAcceptedButtonAt.remove(uUID);
        this.lastAcceptedButtonType.remove(uUID);
        this.data.save();
    }

    public void shutdown() {
        if (this.task != null) {
            this.task.cancel();
        }
        this.trackedButtons.clear();
        this.buttonPromptSince.clear();
        this.lastPhysicalButtonAt.clear();
        this.lastPhysicalButtonType.clear();
        this.lastAcceptedButtonAt.clear();
        this.lastAcceptedButtonType.clear();
        if (INSTANCE == this) {
            INSTANCE = null;
        }
    }
}

