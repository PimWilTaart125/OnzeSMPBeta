/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Server
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.PluginManager
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.regex.Pattern;
import onzesmp.plugin.extra.PetSystem169;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class VoteSystem166
implements CommandExecutor {
    private static final String PREFIX = "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f";
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
    private static final Listener LISTENER = new Listener(){};
    private static VoteSystem166 instance;
    private final JavaPlugin plugin;
    private final File dataFile;
    private final Properties data = new Properties();
    private long cooldownMillis;
    private int rareKeys;
    private boolean broadcast;

    private VoteSystem166(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.dataFile = new File(javaPlugin.getDataFolder(), "vote-data.properties");
        this.loadConfig();
        this.loadData();
    }

    public static synchronized void init(JavaPlugin javaPlugin) {
        if (instance != null) {
            return;
        }
        instance = new VoteSystem166(javaPlugin);
        if (javaPlugin.getCommand("votetijd") != null) {
            javaPlugin.getCommand("votetijd").setExecutor((CommandExecutor)instance);
        } else {
            javaPlugin.getLogger().warning("/votetijd ontbreekt in plugin.yml.");
        }
        instance.registerJoinListener();
        instance.registerVoteListener();
        PetSystem169.init(javaPlugin);
    }

    private void loadConfig() {
        boolean bl = false;
        if (!this.plugin.getConfig().contains("vote.cooldown-hours")) {
            this.plugin.getConfig().set("vote.cooldown-hours", (Object)24L);
            bl = true;
        }
        if (!this.plugin.getConfig().contains("vote.reward.rare-keys")) {
            this.plugin.getConfig().set("vote.reward.rare-keys", (Object)1);
            bl = true;
        }
        if (!this.plugin.getConfig().contains("vote.broadcast")) {
            this.plugin.getConfig().set("vote.broadcast", (Object)true);
            bl = true;
        }
        if (bl) {
            this.plugin.saveConfig();
        }
        long l = Math.max(1L, this.plugin.getConfig().getLong("vote.cooldown-hours", 24L));
        this.cooldownMillis = TimeUnit.HOURS.toMillis(l);
        this.rareKeys = Math.max(1, Math.min(64, this.plugin.getConfig().getInt("vote.reward.rare-keys", 1)));
        this.broadcast = this.plugin.getConfig().getBoolean("vote.broadcast", true);
    }

    private synchronized void loadData() {
        if (!this.dataFile.isFile()) {
            return;
        }
        try (FileInputStream fileInputStream = new FileInputStream(this.dataFile);){
            this.data.load(fileInputStream);
        }
        catch (Exception exception) {
            this.plugin.getLogger().log(Level.WARNING, "Kon vote-data.properties niet laden.", exception);
        }
    }

    private synchronized void saveData() {
        try {
            File file = this.dataFile.getParentFile();
            if (file != null && !file.exists()) {
                file.mkdirs();
            }
            try (FileOutputStream fileOutputStream = new FileOutputStream(this.dataFile);){
                this.data.store(fileOutputStream, "OnzeSMP vote data");
            }
        }
        catch (Exception exception) {
            this.plugin.getLogger().log(Level.WARNING, "Kon vote-data.properties niet opslaan.", exception);
        }
    }

    private void registerVoteListener() {
        try {
            PluginManager pluginManager = this.plugin.getServer().getPluginManager();
            Plugin plugin = pluginManager.getPlugin("Votifier");
            if (plugin == null) {
                this.plugin.getLogger().warning("Votifier/NuVotifier niet gevonden. Vote rewards zijn uitgeschakeld tot Votifier is ge\u00efnstalleerd.");
                return;
            }
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<? extends Event> clazz = Class.forName("com.vexsoftware.votifier.model.VotifierEvent", false, classLoader).asSubclass(Event.class);
            pluginManager.registerEvent(clazz, LISTENER, EventPriority.MONITOR, (listener, event) -> {
                try {
                    Object object = event.getClass().getMethod("getVote", new Class[0]).invoke(event, new Object[0]);
                    if (object == null) {
                        return;
                    }
                    Method method = object.getClass().getMethod("getUsername", new Class[0]);
                    Object object2 = method.invoke(object, new Object[0]);
                    if (object2 == null) {
                        return;
                    }
                    String string = object2.toString().trim();
                    if (!USERNAME.matcher(string).matches()) {
                        this.plugin.getLogger().warning("Ongeldige username in vote genegeerd: " + string);
                        return;
                    }
                    this.plugin.getServer().getScheduler().runTask((Plugin)this.plugin, () -> this.processVote(string));
                }
                catch (Throwable throwable) {
                    this.plugin.getLogger().log(Level.WARNING, "Kon Votifier vote niet verwerken.", throwable);
                }
            }, (Plugin)this.plugin, true);
            this.plugin.getLogger().info("Vote rewards gekoppeld aan Votifier/NuVotifier.");
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().log(Level.WARNING, "Kon Votifier listener niet registreren.", throwable);
        }
    }

    private void registerJoinListener() {
        try {
            Class<? extends Event> clazz = Class.forName("org.bukkit.event.player.PlayerJoinEvent").asSubclass(Event.class);
            this.plugin.getServer().getPluginManager().registerEvent(clazz, LISTENER, EventPriority.MONITOR, (listener, event) -> {
                try {
                    Object object = event.getClass().getMethod("getPlayer", new Class[0]).invoke(event, new Object[0]);
                    if (object instanceof Player) {
                        Player player = (Player)object;
                        this.deliverPending(player);
                    }
                }
                catch (Throwable throwable) {
                    this.plugin.getLogger().log(Level.WARNING, "Kon pending vote reward niet geven.", throwable);
                }
            }, (Plugin)this.plugin, true);
        }
        catch (Throwable throwable) {
            this.plugin.getLogger().log(Level.WARNING, "Kon vote join-listener niet registreren.", throwable);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void processVote(String string) {
        long l = System.currentTimeMillis();
        String string2 = VoteSystem166.normalize(string);
        VoteSystem166 voteSystem166 = this;
        synchronized (voteSystem166) {
            this.data.setProperty("last." + string2, Long.toString(l));
            this.data.setProperty("name." + string2, string);
        }
        Player player = this.plugin.getServer().getPlayerExact(string);
        if (player != null) {
            this.giveRareKeys(player.getName(), this.rareKeys);
        } else {
            VoteSystem166 voteSystem1662 = this;
            synchronized (voteSystem1662) {
                int n = VoteSystem166.parseInt(this.data.getProperty("pending." + string2), 0);
                this.data.setProperty("pending." + string2, Integer.toString(Math.min(999, n + this.rareKeys)));
            }
        }
        this.saveData();
        MessageUtil.broadcast("\u00a7bOnzeSMP \u00a78\u00bb \u00a7fHey \u00a7b" + string + "\u00a7f, bedankt voor het voten op de website! \u00a77Je kreeg \u00a7d" + this.rareKeys + (this.rareKeys == 1 ? " Rare Key" : " Rare Keys") + "\u00a77.");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void deliverPending(Player player) {
        int n;
        String string = VoteSystem166.normalize(player.getName());
        VoteSystem166 voteSystem166 = this;
        synchronized (voteSystem166) {
            n = VoteSystem166.parseInt(this.data.getProperty("pending." + string), 0);
            if (n <= 0) {
                return;
            }
            this.data.remove("pending." + string);
        }
        this.giveRareKeys(player.getName(), n);
        this.saveData();
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fJe pending vote reward is gegeven: \u00a7d" + n + (n == 1 ? " Rare Key" : " Rare Keys") + "\u00a7f.");
    }

    private void giveRareKeys(String string, int n) {
        String string2;
        Server server = this.plugin.getServer();
        String string3 = string2 = USERNAME.matcher(string).matches() ? string : null;
        if (string2 == null) {
            return;
        }
        int n2 = Math.max(1, Math.min(64, n));
        boolean bl = server.dispatchCommand((CommandSender)server.getConsoleSender(), "crate key give " + string2 + " rare " + n2);
        if (!bl) {
            this.plugin.getLogger().warning("Rare Key reward kon niet worden uitgevoerd voor " + string2 + ".");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        long l;
        if (!(commandSender instanceof Player)) {
            Theme196.send(commandSender, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fAlleen spelers kunnen /votetijd gebruiken.");
            return true;
        }
        Player player = (Player)commandSender;
        String string2 = VoteSystem166.normalize(player.getName());
        VoteSystem166 voteSystem166 = this;
        synchronized (voteSystem166) {
            l = VoteSystem166.parseLong(this.data.getProperty("last." + string2), 0L);
        }
        long l2 = l + this.cooldownMillis - System.currentTimeMillis();
        if (l <= 0L || l2 <= 0L) {
            Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7f\u00a7aJe kunt nu weer voten!");
            return true;
        }
        long l3 = (l2 + 999L) / 1000L;
        long l4 = l3 / 3600L;
        long l5 = l3 % 3600L / 60L;
        long l6 = l3 % 60L;
        Theme196.send(player, "\u00a7bOnzeSMP \u00a78\u00bb \u00a7fJe kunt over \u00a7b" + l4 + "u " + l5 + "m " + l6 + "s \u00a7fweer voten.");
        return true;
    }

    private static String normalize(String string) {
        return string.toLowerCase(Locale.ROOT);
    }

    private static int parseInt(String string, int n) {
        try {
            return Integer.parseInt(string);
        }
        catch (Exception exception) {
            return n;
        }
    }

    private static long parseLong(String string, long l) {
        try {
            return Long.parseLong(string);
        }
        catch (Exception exception) {
            return l;
        }
    }
}

