/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 *  org.bukkit.scheduler.BukkitTask
 */
package onzesmp.plugin.managers;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class TpaManager {
    private final JavaPlugin plugin;
    private final PlayerDataManager playerData;
    private final BackManager backManager;
    private final Map<UUID, Request> byTarget = new HashMap<UUID, Request>();
    private final Map<UUID, Long> cooldowns = new HashMap<UUID, Long>();

    public TpaManager(JavaPlugin javaPlugin, PlayerDataManager playerDataManager, BackManager backManager) {
        this.plugin = javaPlugin;
        this.playerData = playerDataManager;
        this.backManager = backManager;
    }

    public void request(Player player, Player player2) {
        if (player.getUniqueId().equals(player2.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je kunt geen TPA naar jezelf sturen."));
            return;
        }
        if (!this.playerData.isTpaEnabled(player2.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error(player2.getName() + " heeft TPA-verzoeken uitgeschakeld."));
            return;
        }
        long l = System.currentTimeMillis();
        long l2 = this.plugin.getConfig().getLong("tpa.cooldown-seconds", 5L) * 1000L;
        long l3 = this.cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (l - l3 < l2) {
            long l4 = Math.max(1L, (l2 - (l - l3) + 999L) / 1000L);
            MessageUtil.send((CommandSender)player, MessageUtil.error("Wacht nog " + l4 + " seconde(n) voor een nieuw TPA-verzoek."));
            return;
        }
        Request request = this.byTarget.get(player2.getUniqueId());
        if (request != null && request.expiresAt > l) {
            Player player3 = Bukkit.getPlayer((UUID)request.sender);
            if (player3 != null && player3.getUniqueId().equals(player.getUniqueId())) {
                MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt al een actief TPA-verzoek naar deze speler."));
            } else {
                MessageUtil.send((CommandSender)player, MessageUtil.error(player2.getName() + " heeft al een openstaand TPA-verzoek."));
            }
            return;
        }
        this.remove(player2.getUniqueId(), true);
        long l5 = this.plugin.getConfig().getLong("tpa.expire-seconds", 60L);
        BukkitTask bukkitTask = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> this.expire(player2.getUniqueId()), l5 * 20L);
        this.byTarget.put(player2.getUniqueId(), new Request(player.getUniqueId(), player2.getUniqueId(), l + l5 * 1000L, bukkitTask));
        this.cooldowns.put(player.getUniqueId(), l);
        MessageUtil.send((CommandSender)player, MessageUtil.success("TPA-verzoek verzonden naar " + player2.getName() + "."));
        MessageUtil.send((CommandSender)player2, MessageUtil.normal(player.getName() + " wil naar je teleporteren."));
        MessageUtil.send((CommandSender)player2, MessageUtil.normal("Gebruik /tpaccept of /tpdeny."));
    }

    public void accept(Player player) {
        Request request = this.byTarget.get(player.getUniqueId());
        if (request == null || request.expiresAt < System.currentTimeMillis()) {
            this.remove(player.getUniqueId(), true);
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt geen geldig TPA-verzoek."));
            return;
        }
        Player player2 = Bukkit.getPlayer((UUID)request.sender);
        if (player2 == null) {
            this.remove(player.getUniqueId(), true);
            MessageUtil.send((CommandSender)player, MessageUtil.error("De speler is niet meer online."));
            return;
        }
        this.backManager.remember(player2);
        player2.teleport(player.getLocation());
        MessageUtil.send((CommandSender)player2, MessageUtil.success("Je bent naar " + player.getName() + " geteleporteerd."));
        MessageUtil.send((CommandSender)player, MessageUtil.success("Je hebt het TPA-verzoek geaccepteerd."));
        this.remove(player.getUniqueId(), true);
    }

    public void deny(Player player) {
        Request request = this.byTarget.get(player.getUniqueId());
        if (request == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je hebt geen TPA-verzoek."));
            return;
        }
        Player player2 = Bukkit.getPlayer((UUID)request.sender);
        if (player2 != null) {
            MessageUtil.send((CommandSender)player2, MessageUtil.error(player.getName() + " heeft je TPA-verzoek geweigerd."));
        }
        MessageUtil.send((CommandSender)player, MessageUtil.success("TPA-verzoek geweigerd."));
        this.remove(player.getUniqueId(), true);
    }

    public void toggle(Player player) {
        boolean bl = !this.playerData.isTpaEnabled(player.getUniqueId());
        this.playerData.setTpaEnabled(player.getUniqueId(), bl);
        if (!bl) {
            this.remove(player.getUniqueId(), true);
        }
        MessageUtil.send((CommandSender)player, bl ? MessageUtil.success("TPA-verzoeken staan aan.") : MessageUtil.normal("TPA-verzoeken staan uit."));
    }

    private void expire(UUID uUID) {
        Request request = this.byTarget.remove(uUID);
        if (request == null) {
            return;
        }
        Player player = Bukkit.getPlayer((UUID)request.sender);
        Player player2 = Bukkit.getPlayer((UUID)request.target);
        if (player != null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Het TPA-verzoek is verlopen."));
        }
        if (player2 != null) {
            MessageUtil.send((CommandSender)player2, MessageUtil.error("Het TPA-verzoek is verlopen."));
        }
    }

    private void remove(UUID uUID, boolean bl) {
        Request request = this.byTarget.remove(uUID);
        if (request != null && bl) {
            request.expiryTask.cancel();
        }
    }

    public void shutdown() {
        this.byTarget.values().forEach(request -> request.expiryTask.cancel());
        this.byTarget.clear();
    }

    private record Request(UUID sender, UUID target, long expiresAt, BukkitTask expiryTask) {
    }
}

