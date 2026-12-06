/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.Sound
 *  org.bukkit.Statistic
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class CommunityFun185
implements CommandExecutor,
TabCompleter,
Listener {
    private static final String P = "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r";
    private static final long DAY = 86400000L;
    private static final long SOCIAL_EMOTE_COOLDOWN_MILLIS = 3000L;
    private static final Map<UUID, Long> SOCIAL_EMOTE_LAST_USED = new ConcurrentHashMap<UUID, Long>();
    private static final String[] TIPS = new String[]{"\u00a77Tip: Gebruik \u00a7b/claim \u00a77om je basis te beschermen.", "\u00a77Tip: Bekijk handel van spelers met \u00a7b/ah\u00a77.", "\u00a77Tip: Gebruik \u00a7b/team \u00a77om samen te spelen en een teamhome te maken.", "\u00a77Tip: Vergeet je \u00a7b/dailybonus \u00a77niet voor je dagelijkse streak.", "\u00a77Tip: Met \u00a7b/playercard <speler> \u00a77zie je een snelle spelerkaart.", "\u00a77Tip: Typ \u00a7b@Speler \u00a77in chat om iemand een mention-ping te geven.", "\u00a77Tip: Gebruik \u00a7b/pm <speler> <bericht> \u00a77voor een priv\u00e9bericht.", "\u00a77Tip: Met \u00a7b/highfive <speler> \u00a77kun je iemand een high-five geven.", "\u00a77Tip: Gebruik Simple Voice Chat om makkelijker samen te bouwen en spelen."};
    private final JavaPlugin plugin;
    private final File file;
    private final Properties data = new Properties();
    private final Map<UUID, UUID> reply = new ConcurrentHashMap<UUID, UUID>();
    private final Random random = new Random();

    private CommunityFun185(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.file = new File(javaPlugin.getDataFolder(), "community-fun.properties");
        this.load();
    }

    public static void init(JavaPlugin javaPlugin) {
        try {
            CommunityFun185 communityFun185 = new CommunityFun185(javaPlugin);
            for (String string : new String[]{"dailybonus", "playercard", "pm", "reply", "highfive", "knuffel", "kus", "vuistbump", "applaus", "dans", "lach", "juich", "buig", "respect", "groet", "succes", "gg", "troost", "hartje", "proost", "gefeliciteerd", "duim", "salute", "tip"}) {
                communityFun185.hook(string);
            }
            javaPlugin.getServer().getPluginManager().registerEvents((Listener)communityFun185, (Plugin)javaPlugin);
            javaPlugin.getServer().getScheduler().runTaskTimer((Plugin)javaPlugin, communityFun185::broadcastTip, 12000L, 18000L);
            javaPlugin.getLogger().info("CommunityFun185 geladen: daily streak, profiles, PM/reply, mentions, 19 social emotes en server tips.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("CommunityFun185 kon niet laden: " + CommunityFun185.root(throwable));
        }
    }

    public static synchronized long claimSocialEmote(UUID uUID) {
        long l;
        if (uUID == null) {
            return 0L;
        }
        long l2 = System.currentTimeMillis();
        Long l3 = SOCIAL_EMOTE_LAST_USED.get(uUID);
        if (l3 != null && (l = 3000L - (l2 - l3)) > 0L) {
            return l;
        }
        SOCIAL_EMOTE_LAST_USED.put(uUID, l2);
        if (SOCIAL_EMOTE_LAST_USED.size() > 1000) {
            SOCIAL_EMOTE_LAST_USED.entrySet().removeIf(entry -> l2 - (Long)entry.getValue() > 60000L);
        }
        return 0L;
    }

    private void sendEmoteCooldown(Player player, long l) {
        long l2 = (l + 999L) / 1000L;
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cWacht nog " + l2 + " seconde" + (l2 == 1L ? "" : "n") + " voordat je weer een emote doet.");
    }

    private void hook(String string) {
        PluginCommand pluginCommand = this.plugin.getCommand(string);
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)this);
            pluginCommand.setTabCompleter((TabCompleter)this);
        }
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        try {
            String string2 = command.getName().toLowerCase(Locale.ROOT);
            if (string2.equals("dailybonus")) {
                return this.daily(commandSender);
            }
            if (string2.equals("playercard")) {
                return this.profile(commandSender, stringArray);
            }
            if (string2.equals("pm")) {
                return this.pm(commandSender, stringArray);
            }
            if (string2.equals("reply")) {
                return this.reply(commandSender, stringArray);
            }
            if (string2.equals("highfive")) {
                return this.highfive(commandSender, stringArray);
            }
            if (this.isSocialEmote(string2)) {
                return this.socialEmote(commandSender, stringArray, string2);
            }
            if (string2.equals("tip")) {
                Theme196.send(commandSender, P + TIPS[this.random.nextInt(TIPS.length)]);
                return true;
            }
        }
        catch (Throwable throwable) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cEr ging iets fout bij dit command.");
            this.plugin.getLogger().warning("CommunityFun command fout: " + CommunityFun185.root(throwable));
            return true;
        }
        return false;
    }

    private boolean daily(CommandSender commandSender) {
        long l;
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cAlleen spelers kunnen dit gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        if (!player.hasPermission("onzesmp.player")) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cGeen permission.");
            return true;
        }
        String string = player.getUniqueId().toString();
        long l2 = System.currentTimeMillis();
        long l3 = CommunityFun185.parseLong(this.data.getProperty(string + ".last"), 0L);
        long l4 = 86400000L - (l2 - l3);
        if (l3 > 0L && l4 > 0L) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je volgende daily bonus is over \u00a7b" + CommunityFun185.formatTime(l4) + "\u00a77.");
            return true;
        }
        int n = (int)CommunityFun185.parseLong(this.data.getProperty(string + ".streak"), 0L);
        int n2 = l3 > 0L && l2 - l3 <= 172800000L ? Math.min(7, n + 1) : 1;
        int n3 = 400 + n2 * 100;
        boolean bl = this.reward(player, n3, l = n2 == 7 ? 2L : 1L);
        if (!bl) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cDe daily bonus kon niet worden gegeven. Probeer later opnieuw.");
            return true;
        }
        this.data.setProperty(string + ".last", Long.toString(l2));
        this.data.setProperty(string + ".streak", Integer.toString(n2));
        this.save();
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7aDaily bonus geclaimd! \u00a7f\u20ac" + n3 + " \u00a78+ \u00a7d" + l + " Gem" + (l == 1L ? "" : "s"));
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Daily streak: \u00a7b" + n2 + "\u00a77/7" + (n2 == 7 ? " \u00a7dMAX BONUS!" : ""));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.25f);
        return true;
    }

    private boolean reward(Player player, int n, long l) {
        Object object = CommunityFun185.fieldDeep(this.plugin, "economyManager");
        if (object != null) {
            try {
                Method method = CommunityFun185.findMethod(object.getClass(), "deposit", 2);
                Method method2 = CommunityFun185.findMethod(object.getClass(), "addGems", 2);
                if (method != null && method2 != null) {
                    method.setAccessible(true);
                    method2.setAccessible(true);
                    method.invoke(object, player, n);
                    method2.invoke(object, player, l);
                    return true;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        try {
            boolean bl = Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)("money give " + player.getName() + " " + n));
            boolean bl2 = Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)("gems give " + player.getName() + " " + l));
            return bl && bl2;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private boolean profile(CommandSender commandSender, String[] stringArray) {
        Player player;
        if (stringArray.length == 0) {
            Player player2;
            if (!(commandSender instanceof Player)) {
                Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cGebruik /playercard <speler>.");
                return true;
            }
            player = player2 = (Player)commandSender;
        } else {
            player = Bukkit.getPlayer((String)stringArray[0]);
            if (player == null) {
                Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler is niet online.");
                return true;
            }
        }
        int n = this.safeStat(player, Statistic.PLAY_ONE_MINUTE);
        long l = (long)n / 20L;
        Theme196.send(commandSender, "\u00a78\u00a7m---------------- \u00a7b\u00a7lONZESMP PROFIEL \u00a78\u00a7m----------------");
        Theme196.send(commandSender, "\u00a77Speler: \u00a7f" + player.getName());
        Theme196.send(commandSender, "\u00a77Rank: \u00a7f" + this.ph(player, "%luckperms_prefix%"));
        Theme196.send(commandSender, "\u00a77Geld: \u00a7a" + this.ph(player, "%vault_eco_balance_formatted%") + " \u00a78| \u00a77Gems: \u00a7d" + this.ph(player, "%onzesmp_gems%"));
        Theme196.send(commandSender, "\u00a77Playtime: \u00a7b" + CommunityFun185.formatDuration(l) + " \u00a78| \u00a77Ping: \u00a7f" + player.getPing() + "ms");
        Theme196.send(commandSender, "\u00a77Kills: \u00a7c" + this.safeStat(player, Statistic.PLAYER_KILLS) + " \u00a78| \u00a77Deaths: \u00a7c" + this.safeStat(player, Statistic.DEATHS));
        Theme196.send(commandSender, "\u00a77Wereld: \u00a7f" + player.getWorld().getName() + " \u00a78| \u00a77HP: \u00a7c" + Math.round(player.getHealth()));
        Theme196.send(commandSender, "\u00a78\u00a7m------------------------------------------------");
        return true;
    }

    private boolean pm(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cAlleen spelers kunnen PM gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        if (stringArray.length < 2) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/pm <speler> <bericht>");
            return true;
        }
        Player player2 = Bukkit.getPlayer((String)stringArray[0]);
        if (player2 == null || !player2.isOnline()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler is niet online.");
            return true;
        }
        if (player2.getUniqueId().equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cJe kunt jezelf geen PM sturen.");
            return true;
        }
        String string = String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, 1, stringArray.length));
        if (string.length() > 256) {
            string = string.substring(0, 256);
        }
        Theme196.send(player, "\u00a78[\u00a7dPM \u00a77naar \u00a7f" + player2.getName() + "\u00a78] \u00a7f" + string);
        Theme196.send(player2, "\u00a78[\u00a7dPM \u00a77van \u00a7f" + player.getName() + "\u00a78] \u00a7f" + string);
        player2.playSound(player2.getLocation(), Sound.UI_BUTTON_CLICK, 0.7f, 1.4f);
        this.reply.put(player.getUniqueId(), player2.getUniqueId());
        this.reply.put(player2.getUniqueId(), player.getUniqueId());
        return true;
    }

    private boolean reply(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cAlleen spelers kunnen dit gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        if (stringArray.length < 1) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/reply <bericht>");
            return true;
        }
        UUID uUID = this.reply.get(player.getUniqueId());
        if (uUID == null) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cJe hebt niemand om op te antwoorden.");
            return true;
        }
        Player player2 = null;
        for (Player player3 : Bukkit.getOnlinePlayers()) {
            if (!player3.getUniqueId().equals(uUID)) continue;
            player2 = player3;
            break;
        }
        if (player2 == null) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cDie speler is niet meer online.");
            return true;
        }
        String[] stringArray2 = new String[stringArray.length + 1];
        stringArray2[0] = player2.getName();
        System.arraycopy(stringArray, 0, stringArray2, 1, stringArray.length);
        return this.pm(commandSender, stringArray2);
    }

    private boolean highfive(CommandSender commandSender, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cAlleen spelers kunnen dit gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        if (stringArray.length != 1) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/highfive <speler>");
            return true;
        }
        Player player2 = Bukkit.getPlayer((String)stringArray[0]);
        if (player2 == null || !player2.isOnline()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler is niet online.");
            return true;
        }
        if (player2.getUniqueId().equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je geeft jezelf een high-five. Dat telt half.");
            return true;
        }
        long l = CommunityFun185.claimSocialEmote(player.getUniqueId());
        if (l > 0L) {
            this.sendEmoteCooldown(player, l);
            return true;
        }
        Bukkit.broadcastMessage((String)("\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7b" + player.getName() + " \u00a77en \u00a7b" + player2.getName() + " \u00a77geven elkaar een \u00a7eHIGH-FIVE! \u270b"));
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.5f);
        player2.playSound(player2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.5f);
        return true;
    }

    private boolean isSocialEmote(String string) {
        return switch (string) {
            case "knuffel", "kus", "vuistbump", "applaus", "dans", "lach", "juich", "buig", "respect", "groet", "succes", "gg", "troost", "hartje", "proost", "gefeliciteerd", "duim", "salute" -> true;
            default -> false;
        };
    }

    private boolean socialEmote(CommandSender commandSender, String[] stringArray, String string) {
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cAlleen spelers kunnen dit gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        if (stringArray.length != 1) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/" + string + " <speler>");
            return true;
        }
        Player player2 = Bukkit.getPlayer((String)stringArray[0]);
        if (player2 == null || !player2.isOnline()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler is niet online.");
            return true;
        }
        if (player2.getUniqueId().equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je doet \u00a7b/" + string + " \u00a77naar jezelf. Zoek iemand anders erbij!");
            return true;
        }
        long l = CommunityFun185.claimSocialEmote(player.getUniqueId());
        if (l > 0L) {
            this.sendEmoteCooldown(player, l);
            return true;
        }
        String string2 = switch (string) {
            case "knuffel" -> "geeft " + player2.getName() + " een vriendelijke knuffel";
            case "kus" -> "geeft " + player2.getName() + " een vriendelijke kus op de wang";
            case "vuistbump" -> "geeft " + player2.getName() + " een vuistbump";
            case "applaus" -> "applaudisseert voor " + player2.getName();
            case "dans" -> "doet een dansje voor " + player2.getName();
            case "lach" -> "lacht samen met " + player2.getName();
            case "juich" -> "juicht voor " + player2.getName();
            case "buig" -> "buigt voor " + player2.getName();
            case "respect" -> "toont respect aan " + player2.getName();
            case "groet" -> "groet " + player2.getName();
            case "salute" -> "salueert " + player2.getName();
            case "succes" -> "wenst " + player2.getName() + " succes";
            case "gg" -> "zegt GG tegen " + player2.getName();
            case "troost" -> "biedt " + player2.getName() + " een hart onder de riem";
            case "hartje" -> "stuurt een hartje naar " + player2.getName();
            case "proost" -> "proost op " + player2.getName();
            case "gefeliciteerd" -> "feliciteert " + player2.getName();
            case "duim" -> "geeft " + player2.getName() + " een duim omhoog";
            default -> "stuurt " + player2.getName() + " een groet";
        };
        String string3 = switch (string) {
            case "knuffel", "troost" -> "\u2764";
            case "kus", "hartje" -> "\u2665";
            case "vuistbump" -> "\u270a";
            case "applaus" -> "\ud83d\udc4f";
            case "dans" -> "\u266b";
            case "lach" -> "\u263a";
            case "juich" -> "\u2605";
            case "buig", "respect", "salute" -> "\u2726";
            case "groet" -> "\u2691";
            case "succes", "gg", "gefeliciteerd" -> "\u2727";
            case "proost" -> "\u2668";
            default -> "\ud83d\udc4d";
        };
        Bukkit.broadcastMessage((String)("\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7b" + player.getName() + " \u00a7f" + string2 + " \u00a7d" + string3));
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.4f);
        player2.playSound(player2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.4f);
        return true;
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onChat(AsyncPlayerChatEvent asyncPlayerChatEvent) {
        String string = asyncPlayerChatEvent.getMessage();
        if (string == null || string.indexOf(64) < 0) {
            return;
        }
        Player player = asyncPlayerChatEvent.getPlayer();
        String string2 = string.toLowerCase(Locale.ROOT);
        for (Player player2 : Bukkit.getOnlinePlayers()) {
            String string3;
            if (player2.getUniqueId().equals(player.getUniqueId()) || !CommunityFun185.containsMention(string2, string3 = "@" + player2.getName().toLowerCase(Locale.ROOT))) continue;
            this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> {
                if (!player2.isOnline()) {
                    return;
                }
                Theme196.send(player2, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7b" + player.getName() + " \u00a77heeft je genoemd in de chat.");
                player2.playSound(player2.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 1.6f);
            });
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        UUID uUID = playerQuitEvent.getPlayer().getUniqueId();
        this.reply.remove(uUID);
        this.reply.entrySet().removeIf(entry -> ((UUID)entry.getValue()).equals(uUID));
        SOCIAL_EMOTE_LAST_USED.remove(uUID);
    }

    private static boolean containsMention(String string, String string2) {
        int n = string.indexOf(string2);
        while (n >= 0) {
            int n2 = n + string2.length();
            boolean bl = n == 0 || !Character.isLetterOrDigit(string.charAt(n - 1));
            boolean bl2 = n2 >= string.length() || !Character.isLetterOrDigit(string.charAt(n2));
            boolean bl3 = bl2;
            if (bl && bl2) {
                return true;
            }
            n = string.indexOf(string2, n + 1);
        }
        return false;
    }

    private void broadcastTip() {
        if (Bukkit.getOnlinePlayers().isEmpty()) {
            return;
        }
        Bukkit.broadcastMessage((String)(P + TIPS[this.random.nextInt(TIPS.length)]));
    }

    private String ph(Player player, String string) {
        try {
            Class<?> clazz = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
            Method method = clazz.getMethod("setPlaceholders", OfflinePlayer.class, String.class);
            Object object = method.invoke(null, player, string);
            String string2 = String.valueOf(object);
            if (string2.equals(string) || string2.isBlank()) {
                return "-";
            }
            return string2;
        }
        catch (Throwable throwable) {
            return "-";
        }
    }

    private int safeStat(Player player, Statistic statistic) {
        try {
            return player.getStatistic(statistic);
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private void load() {
        if (!this.file.isFile()) {
            return;
        }
        try (InputStreamReader inputStreamReader = new InputStreamReader((InputStream)new FileInputStream(this.file), StandardCharsets.UTF_8);){
            this.data.load(inputStreamReader);
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("community-fun.properties kon niet laden: " + CommunityFun185.root(throwable));
        }
    }

    private synchronized void save() {
        File file = this.file.getParentFile();
        if (file != null) {
            file.mkdirs();
        }
        try (OutputStreamWriter outputStreamWriter = new OutputStreamWriter((OutputStream)new FileOutputStream(this.file), StandardCharsets.UTF_8);){
            this.data.store(outputStreamWriter, "OnzeSMP community fun data");
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().warning("community-fun.properties kon niet opslaan: " + CommunityFun185.root(throwable));
        }
    }

    private static Object fieldDeep(Object object, String string) {
        for (Class<?> clazz = object.getClass(); clazz != null; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField(string);
                field.setAccessible(true);
                return field.get(object);
            }
            catch (Throwable throwable) {
                continue;
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> clazz, String string, int n) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            return method;
        }
        for (Method method : clazz.getDeclaredMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            return method;
        }
        return null;
    }

    private static long parseLong(String string, long l) {
        try {
            return Long.parseLong(string);
        }
        catch (Throwable throwable) {
            return l;
        }
    }

    private static String formatTime(long l) {
        long l2 = Math.max(0L, l / 1000L);
        long l3 = l2 / 3600L;
        long l4 = l2 % 3600L / 60L;
        return l3 + "u " + l4 + "m";
    }

    private static String formatDuration(long l) {
        long l2 = l / 3600L;
        long l3 = l % 3600L / 60L;
        return l2 + "u " + l3 + "m";
    }

    private static String root(Throwable throwable) {
        while (throwable.getCause() != null && throwable.getCause() != throwable) {
            throwable = throwable.getCause();
        }
        return throwable.getClass().getSimpleName() + ": " + String.valueOf(throwable.getMessage());
    }

    public List<String> onTabComplete(CommandSender commandSender, Command command, String string, String[] stringArray) {
        String string2 = command.getName().toLowerCase(Locale.ROOT);
        if ((string2.equals("playercard") || string2.equals("pm") || string2.equals("highfive") || this.isSocialEmote(string2)) && stringArray.length == 1) {
            String string3 = stringArray[0].toLowerCase(Locale.ROOT);
            ArrayList<String> arrayList = new ArrayList<String>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!player.getName().toLowerCase(Locale.ROOT).startsWith(string3)) continue;
                arrayList.add(player.getName());
            }
            return arrayList;
        }
        return Collections.emptyList();
    }
}

