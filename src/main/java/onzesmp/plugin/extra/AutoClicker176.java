/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerAnimationEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAnimationEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class AutoClicker176
implements Listener,
CommandExecutor {
    private static final String PREFIX = "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7f";
    private static final List<String> DEFAULT_RULES = Arrays.asList("&fGeen hacked clients, cheats, AutoClickers, macros of scripts die een oneerlijk voordeel geven.", "&fGeen X-Ray, cave finder, seed-cracking of andere manieren om verborgen informatie te vinden.", "&fGeen dupes, exploits of misbruik van bugs. Meld bugs aan staff in plaats van ze te gebruiken.", "&fGeen griefen, stelen of expres spullen van andere spelers vernietigen.", "&fRespecteer claims. Probeer claimbeveiliging niet te omzeilen.", "&fGeen scammen of spelers bewust misleiden bij trades, auctions of shops.", "&fGeen spam, chatflood, overmatig CAPS-gebruik of command-spam.", "&fGeen haatdragende taal, ernstige beledigingen, intimidatie of bedreigingen.", "&fGeen ongepaste of expliciete content in chat, builds, skins, namen of items.", "&fGeen reclame voor andere Minecraft-servers of Discord-servers zonder toestemming van staff.", "&fDoe je niet voor als staff, Developer, Eigenaar of een andere speler.", "&fGeen punishment-evasion met alts. Een mute, jail of ban proberen te omzeilen is niet toegestaan.", "&fGeen lagmachines, crashmachines of systemen die bewust serverlag veroorzaken.", "&fGeen misbruik van AFK-, crate-, key-, gem-, spawner-, shop- of economy-systemen.", "&fGeen real-money trading tussen spelers. Alleen officiele OnzeSMP-aankopen zijn toegestaan.", "&fLuister naar redelijke aanwijzingen van staff tijdens events, onderzoeken en serverproblemen.", "&fGebruik geen glitches om in afgesloten werelden, events, jails of beschermde gebieden te komen.", "&fGebruik gezond verstand. Iets dat duidelijk bedoeld is om anderen of de server te beschadigen kan worden bestraft.");
    private static AutoClicker176 instance;
    private final JavaPlugin plugin;
    private final Map<UUID, State> states = new HashMap<UUID, State>();
    private final Map<UUID, Boolean> alertToggles = new HashMap<UUID, Boolean>();

    private AutoClicker176(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
    }

    public static void init(JavaPlugin javaPlugin) {
        try {
            AutoClicker176 autoClicker176;
            instance = autoClicker176 = new AutoClicker176(javaPlugin);
            autoClicker176.ensureConfig();
            Bukkit.getPluginManager().registerEvents((Listener)autoClicker176, (Plugin)javaPlugin);
            PluginCommand pluginCommand = javaPlugin.getCommand("autoclicker");
            if (pluginCommand != null) {
                pluginCommand.setExecutor((CommandExecutor)autoClicker176);
            }
            javaPlugin.getLogger().info("AutoClicker detector geladen (alerts-only, geen automatische straf). /autoclicker <speler>");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().warning("AutoClicker detector kon niet laden: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    private void ensureConfig() {
        List list;
        FileConfiguration fileConfiguration = this.plugin.getConfig();
        boolean bl = false;
        if (!fileConfiguration.contains("autoclicker.enabled")) {
            fileConfiguration.set("autoclicker.enabled", (Object)true);
            bl = true;
        }
        if (!fileConfiguration.contains("autoclicker.warning-cps")) {
            fileConfiguration.set("autoclicker.warning-cps", (Object)18);
            bl = true;
        }
        if (!fileConfiguration.contains("autoclicker.high-cps")) {
            fileConfiguration.set("autoclicker.high-cps", (Object)22);
            bl = true;
        }
        if (!fileConfiguration.contains("autoclicker.required-streak-seconds")) {
            fileConfiguration.set("autoclicker.required-streak-seconds", (Object)3);
            bl = true;
        }
        if (!fileConfiguration.contains("autoclicker.alert-cooldown-seconds")) {
            fileConfiguration.set("autoclicker.alert-cooldown-seconds", (Object)15);
            bl = true;
        }
        if ((list = fileConfiguration.getStringList("smp.rules")) == null || list.size() <= 4) {
            fileConfiguration.set("smp.rules", new ArrayList<String>(DEFAULT_RULES));
            bl = true;
        }
        if (bl) {
            this.plugin.saveConfig();
        }
    }

    private boolean enabled() {
        return this.plugin.getConfig().getBoolean("autoclicker.enabled", true);
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onAnimation(PlayerAnimationEvent playerAnimationEvent) {
        long l;
        int n;
        if (!this.enabled()) {
            return;
        }
        Player player = playerAnimationEvent.getPlayer();
        if (player == null || player.hasPermission("onzesmp.autoclicker.bypass")) {
            return;
        }
        long l2 = System.currentTimeMillis();
        State state = this.states.computeIfAbsent(player.getUniqueId(), uUID -> new State());
        state.swings.addLast(l2);
        AutoClicker176.prune(state, l2);
        state.currentCps = n = AutoClicker176.countSince(state.swings, l2 - 1000L);
        if (n > state.peakCps) {
            state.peakCps = n;
        }
        if (l2 - state.lastEvaluation < 1000L) {
            return;
        }
        state.lastEvaluation = l2;
        int n2 = Math.max(10, this.plugin.getConfig().getInt("autoclicker.warning-cps", 18));
        int n3 = Math.max(n2 + 1, this.plugin.getConfig().getInt("autoclicker.high-cps", 22));
        int n4 = Math.max(2, this.plugin.getConfig().getInt("autoclicker.required-streak-seconds", 3));
        if (n >= n3) {
            ++state.streak;
            state.score += 2;
        } else if (n >= n2) {
            ++state.streak;
            ++state.score;
        } else {
            state.streak = Math.max(0, state.streak - 1);
            state.score = Math.max(0, state.score - 1);
        }
        if (state.score > 20) {
            state.score = 20;
        }
        if (state.streak >= n4 && state.score >= n4 + 1 && l2 - state.lastAlert >= (l = (long)Math.max(5, this.plugin.getConfig().getInt("autoclicker.alert-cooldown-seconds", 15)) * 1000L)) {
            state.lastAlert = l2;
            ++state.flags;
            this.alert(player, state, n, n2, n3);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent playerQuitEvent) {
        if (playerQuitEvent.getPlayer() != null) {
            UUID uUID = playerQuitEvent.getPlayer().getUniqueId();
            this.states.remove(uUID);
            this.alertToggles.remove(uUID);
        }
    }

    private void alert(Player player, State state, int n, int n2, int n3) {
        String string = n >= n3 ? "\u00a7cZEER VERDACHT" : "\u00a76VERDACHT";
        String string2 = "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7f\u00a7e" + player.getName() + " \u00a77mogelijk AutoClicker: " + string + " \u00a78(\u00a7f" + n + " CPS\u00a78, \u00a7fscore " + state.score + "\u00a78, \u00a7fflags " + state.flags + "\u00a78)";
        for (Player player2 : Bukkit.getOnlinePlayers()) {
            Boolean bl;
            if (!player2.hasPermission("onzesmp.autoclicker.alerts") && !player2.hasPermission("onzesmp.admin") || (bl = this.alertToggles.get(player2.getUniqueId())) != null && !bl.booleanValue()) continue;
            Theme196.send(player2, string2);
        }
        this.plugin.getLogger().warning("[AutoClicker] " + player.getName() + " mogelijk verdacht: " + n + " CPS, score=" + state.score + ", flags=" + state.flags + ". Dit is alleen een detectie-alert, geen bewijs of automatische straf.");
    }

    private static void prune(State state, long l) {
        long l2 = l - 5000L;
        while (!state.swings.isEmpty() && state.swings.peekFirst() < l2) {
            state.swings.removeFirst();
        }
    }

    private static int countSince(Deque<Long> deque, long l) {
        int n = 0;
        for (Long l2 : deque) {
            if (l2 < l) continue;
            ++n;
        }
        return n;
    }

    private State state(Player player) {
        State state = this.states.computeIfAbsent(player.getUniqueId(), uUID -> new State());
        AutoClicker176.prune(state, System.currentTimeMillis());
        state.currentCps = AutoClicker176.countSince(state.swings, System.currentTimeMillis() - 1000L);
        return state;
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!commandSender.hasPermission("onzesmp.autoclicker.admin") && !commandSender.hasPermission("onzesmp.admin")) {
            Theme196.send(commandSender, "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7f\u00a7cGeen permission.");
            return true;
        }
        if (stringArray.length == 1 && stringArray[0].equalsIgnoreCase("alerts") && commandSender instanceof Player) {
            Player player = (Player)commandSender;
            boolean bl = this.alertToggles.getOrDefault(player.getUniqueId(), Boolean.TRUE) == false;
            this.alertToggles.put(player.getUniqueId(), bl);
            Theme196.send(commandSender, "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7fStaff alerts: " + (bl ? "\u00a7aAAN" : "\u00a7cUIT"));
            return true;
        }
        if (stringArray.length >= 2 && stringArray[0].equalsIgnoreCase("reset")) {
            Player player = Bukkit.getPlayer((String)stringArray[1]);
            if (player == null) {
                Theme196.send(commandSender, "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7f\u00a7cSpeler niet online.");
                return true;
            }
            this.states.remove(player.getUniqueId());
            Theme196.send(commandSender, "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7f\u00a7aAutoClicker-data van \u00a7f" + player.getName() + " \u00a7ais gereset.");
            return true;
        }
        if (stringArray.length < 1) {
            Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
            Theme196.send(commandSender, "\u00a7c\u00a7lONZESMP AUTOCLICKER");
            Theme196.send(commandSender, "\u00a77/autoclicker <speler> \u00a78- \u00a7fBekijk CPS en verdachtheid");
            Theme196.send(commandSender, "\u00a77/autoclicker reset <speler> \u00a78- \u00a7fReset metingen");
            Theme196.send(commandSender, "\u00a77/autoclicker alerts \u00a78- \u00a7fZet je staff alerts aan/uit");
            Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
            return true;
        }
        Player player = Bukkit.getPlayer((String)stringArray[0]);
        if (player == null) {
            Theme196.send(commandSender, "\u00a78[\u00a7c\u00a7lAUTOCLICKER\u00a78] \u00a7f\u00a7cSpeler niet online.");
            return true;
        }
        State state = this.state(player);
        String string2 = state.score >= 7 || state.flags >= 2 ? "\u00a7cZEER VERDACHT" : (state.score >= 4 || state.flags >= 1 ? "\u00a76VERDACHT" : (state.currentCps >= 15 ? "\u00a7eOPLETTEN" : "\u00a7aNORMAAL"));
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
        Theme196.send(commandSender, "\u00a7c\u00a7lAUTOCLICKER CHECK \u00a78- \u00a7f" + player.getName());
        Theme196.send(commandSender, "\u00a77Huidige CPS: \u00a7f" + state.currentCps);
        Theme196.send(commandSender, "\u00a77Piek CPS: \u00a7f" + state.peakCps);
        Theme196.send(commandSender, "\u00a77Verdacht-score: \u00a7f" + state.score + "\u00a78/20");
        Theme196.send(commandSender, "\u00a77Alerts/flags: \u00a7f" + state.flags);
        Theme196.send(commandSender, "\u00a77Status: " + string2);
        Theme196.send(commandSender, "\u00a78Let op: CPS-detectie is een aanwijzing, geen automatisch bewijs.");
        Theme196.send(commandSender, "\u00a78\u00a7m--------------------------------");
        return true;
    }

    private static final class State {
        final Deque<Long> swings = new ArrayDeque<Long>();
        int currentCps;
        int peakCps;
        int streak;
        int score;
        int flags;
        long lastEvaluation;
        long lastAlert;

        private State() {
        }
    }
}

