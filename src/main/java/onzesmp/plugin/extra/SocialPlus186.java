/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin.extra;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import onzesmp.plugin.extra.CommunityFun185;
import onzesmp.plugin.update.Theme196;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class SocialPlus186
implements CommandExecutor {
    private static final String P = "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r";
    private static final int MAX_MESSAGE = 256;
    private static final int MAX_MAIL = 30;
    private final JavaPlugin plugin;
    private final File file;
    private final Properties data = new Properties();
    private final Map<UUID, UUID> replies = new ConcurrentHashMap<UUID, UUID>();
    private final Set<UUID> pmOff = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Set<UUID>> ignored = new ConcurrentHashMap<UUID, Set<UUID>>();

    private SocialPlus186(JavaPlugin javaPlugin) {
        this.plugin = javaPlugin;
        this.file = new File(javaPlugin.getDataFolder(), "social-plus.properties");
        this.load();
    }

    public static void init(JavaPlugin javaPlugin) {
        try {
            SocialPlus186 socialPlus186 = new SocialPlus186(javaPlugin);
            String[] stringArray = new String[]{"pm", "reply", "ignore", "unignore", "ignorelist", "msgtoggle", "mail", "wave", "thanks", "lastmsg", "social"};
            for (String string : stringArray) {
                socialPlus186.hook(string);
            }
            javaPlugin.getLogger().info("SocialPlus186 geladen: uitgebreide PMs, ignore, offline mail en social commands.");
        }
        catch (Throwable throwable) {
            javaPlugin.getLogger().log(Level.WARNING, "SocialPlus186 kon niet laden", throwable);
        }
    }

    private void hook(String string) {
        PluginCommand pluginCommand = this.plugin.getCommand(string);
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)this);
        }
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        try {
            return switch (command.getName().toLowerCase(Locale.ROOT)) {
                case "pm" -> this.pm(commandSender, stringArray);
                case "reply" -> this.reply(commandSender, stringArray);
                case "ignore" -> this.ignore(commandSender, stringArray, true);
                case "unignore" -> this.ignore(commandSender, stringArray, false);
                case "ignorelist" -> this.ignoreList(commandSender);
                case "msgtoggle" -> this.msgToggle(commandSender);
                case "mail" -> this.mail(commandSender, stringArray);
                case "wave" -> this.emote(commandSender, stringArray, "zwaait naar", "\u00a7b\ud83d\udc4b");
                case "thanks" -> this.emote(commandSender, stringArray, "bedankt", "\u00a7a\u2764");
                case "lastmsg" -> this.lastMsg(commandSender);
                case "social" -> this.socialHelp(commandSender);
                default -> false;
            };
        }
        catch (Throwable throwable) {
            Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cEr ging iets fout bij dit command.");
            this.plugin.getLogger().log(Level.WARNING, "Social command fout: " + command.getName(), throwable);
            return true;
        }
    }

    private Player requirePlayer(CommandSender commandSender) {
        if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            return player;
        }
        Theme196.send(commandSender, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cAlleen spelers kunnen dit gebruiken.");
        return null;
    }

    private boolean pm(CommandSender commandSender, String[] stringArray) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        if (stringArray.length < 2) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/msg <speler> <bericht>\u00a77. Ook: \u00a7b/tell /w /dm /message\u00a77.");
            return true;
        }
        Player player2 = Bukkit.getPlayer((String)stringArray[0]);
        if (player2 == null || !player2.isOnline()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler is niet online.");
            return true;
        }
        if (player2.getUniqueId().equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cJe kunt jezelf geen priv\u00e9bericht sturen.");
            return true;
        }
        if (this.pmOff.contains(player2.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cDeze speler heeft priv\u00e9berichten uitgeschakeld.");
            return true;
        }
        if (this.isIgnored(player2.getUniqueId(), player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cDeze speler ontvangt geen priv\u00e9berichten van jou.");
            return true;
        }
        String string = this.join(stringArray, 1);
        if (string.isBlank()) {
            return true;
        }
        Theme196.send(player, "\u00a78[\u00a7bPM\u00a78] \u00a77Jij \u00a78\u2192 \u00a7b" + player2.getName() + "\u00a77: \u00a7f" + string);
        Theme196.send(player2, "\u00a78[\u00a7bPM\u00a78] \u00a7b" + player.getName() + " \u00a78\u2192 \u00a77Jij\u00a77: \u00a7f" + string);
        this.replies.put(player.getUniqueId(), player2.getUniqueId());
        this.replies.put(player2.getUniqueId(), player.getUniqueId());
        return true;
    }

    private boolean reply(CommandSender commandSender, String[] stringArray) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        if (stringArray.length < 1) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/reply <bericht> \u00a78(\u00a7b/r\u00a78)");
            return true;
        }
        UUID uUID = this.replies.get(player.getUniqueId());
        if (uUID == null) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cJe hebt nog niemand om op te antwoorden.");
            return true;
        }
        Player player2 = this.online(uUID);
        if (player2 == null) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cDie speler is niet meer online.");
            return true;
        }
        String[] stringArray2 = new String[stringArray.length + 1];
        stringArray2[0] = player2.getName();
        System.arraycopy(stringArray, 0, stringArray2, 1, stringArray.length);
        return this.pm(commandSender, stringArray2);
    }

    private boolean ignore(CommandSender commandSender, String[] stringArray, boolean bl) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        if (stringArray.length != 1) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/" + (bl ? "ignore" : "unignore") + " <speler>");
            return true;
        }
        OfflinePlayer offlinePlayer = this.findKnown(stringArray[0]);
        if (offlinePlayer == null) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler niet gevonden.");
            return true;
        }
        if (offlinePlayer.getUniqueId().equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cJe kunt jezelf niet negeren.");
            return true;
        }
        Set set = this.ignored.computeIfAbsent(player.getUniqueId(), uUID -> ConcurrentHashMap.newKeySet());
        boolean bl2 = bl ? set.add(offlinePlayer.getUniqueId()) : set.remove(offlinePlayer.getUniqueId());
        this.saveIgnore(player.getUniqueId(), set);
        this.save();
        if (bl) {
            Theme196.send(player, P + (bl2 ? "\u00a7aJe negeert nu \u00a7f" : "\u00a77Je negeerde al \u00a7f") + this.safeName(offlinePlayer) + "\u00a7a.");
        } else {
            Theme196.send(player, P + (bl2 ? "\u00a7aJe negeert \u00a7f" : "\u00a77Je negeerde \u00a7f") + this.safeName(offlinePlayer) + (bl2 ? " \u00a7aniet meer." : " \u00a77niet."));
        }
        return true;
    }

    private boolean ignoreList(CommandSender commandSender) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        Set set = this.ignored.getOrDefault(player.getUniqueId(), Collections.emptySet());
        if (set.isEmpty()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je negeert momenteel niemand.");
            return true;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object t : set) {
            UUID uUID = (UUID)t;
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((UUID)uUID);
            arrayList.add(offlinePlayer.getName() == null ? uUID.toString().substring(0, 8) : offlinePlayer.getName());
        }
        arrayList.sort(String.CASE_INSENSITIVE_ORDER);
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7bGenegeerd \u00a78(\u00a7f" + arrayList.size() + "\u00a78)\u00a77: \u00a7f" + String.join((CharSequence)"\u00a78, \u00a7f", arrayList));
        return true;
    }

    private boolean msgToggle(CommandSender commandSender) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        UUID uUID = player.getUniqueId();
        if (this.pmOff.remove(uUID)) {
            this.data.remove("pmoff." + String.valueOf(uUID));
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7aPriv\u00e9berichten staan nu AAN.");
        } else {
            this.pmOff.add(uUID);
            this.data.setProperty("pmoff." + String.valueOf(uUID), "true");
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cPriv\u00e9berichten staan nu UIT.");
        }
        this.save();
        return true;
    }

    private boolean mail(CommandSender commandSender, String[] stringArray) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        if (stringArray.length == 0 || stringArray[0].equalsIgnoreCase("read") || stringArray[0].equalsIgnoreCase("inbox")) {
            this.showMail(player);
            return true;
        }
        if (stringArray[0].equalsIgnoreCase("clear")) {
            this.clearMail(player.getUniqueId());
            this.save();
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7aJe mailbox is leeggemaakt.");
            return true;
        }
        if (stringArray[0].equalsIgnoreCase("send")) {
            if (stringArray.length < 3) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/mail send <speler> <bericht>");
                return true;
            }
            OfflinePlayer offlinePlayer = this.findKnown(stringArray[1]);
            if (offlinePlayer == null) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler niet gevonden.");
                return true;
            }
            if (offlinePlayer.getUniqueId().equals(player.getUniqueId())) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cJe kunt jezelf geen mail sturen.");
                return true;
            }
            if (this.isIgnored(offlinePlayer.getUniqueId(), player.getUniqueId())) {
                Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cDeze speler ontvangt geen berichten van jou.");
                return true;
            }
            String string = this.join(stringArray, 2);
            this.addMail(offlinePlayer.getUniqueId(), player.getUniqueId(), player.getName(), string);
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7aMail verstuurd naar \u00a7f" + this.safeName(offlinePlayer) + "\u00a7a.");
            Player player2 = offlinePlayer.getPlayer();
            if (player2 != null) {
                Theme196.send(player2, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7bJe hebt nieuwe mail! \u00a77Gebruik \u00a7f/mail\u00a77.");
            }
            return true;
        }
        Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Mail: \u00a7b/mail\u00a77, \u00a7b/mail send <speler> <bericht>\u00a77, \u00a7b/mail clear\u00a77.");
        return true;
    }

    private void addMail(UUID uUID, UUID uUID2, String string, String string2) {
        List<String> list = this.mailKeys(uUID);
        while (list.size() >= 30) {
            this.data.remove(list.remove(0));
        }
        long l = System.currentTimeMillis();
        String string3 = "mail." + String.valueOf(uUID) + "." + l + "." + Math.abs(string2.hashCode() % 10000);
        String string4 = Base64.getEncoder().encodeToString(string2.getBytes(StandardCharsets.UTF_8));
        this.data.setProperty(string3, String.valueOf(uUID2) + "|" + string.replace("|", "") + "|" + string4);
        this.save();
    }

    private void showMail(Player player) {
        List<String> list = this.mailKeys(player.getUniqueId());
        if (list.isEmpty()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je mailbox is leeg.");
            return;
        }
        Theme196.send(player, "\u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u00a7r \u00a7b\u00a7lONZESMP MAIL \u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        int n = 0;
        for (String string : list) {
            String string2;
            if (++n > 12) break;
            String string3 = this.data.getProperty(string, "");
            String[] stringArray = string3.split("\\|", 3);
            if (stringArray.length < 3) continue;
            try {
                string2 = new String(Base64.getDecoder().decode(stringArray[2]), StandardCharsets.UTF_8);
            }
            catch (Exception exception) {
                string2 = "(onleesbaar bericht)";
            }
            Theme196.send(player, "\u00a78\u2022 \u00a7b" + stringArray[1] + "\u00a78: \u00a7f" + string2);
        }
        if (list.size() > 12) {
            Theme196.send(player, "\u00a77... en nog \u00a7f" + (list.size() - 12) + " \u00a77berichten.");
        }
        Theme196.send(player, "\u00a77Gebruik \u00a7b/mail clear \u00a77om alles te verwijderen.");
    }

    private boolean emote(CommandSender commandSender, String[] stringArray, String string, String string2) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        if (stringArray.length != 1) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Gebruik: \u00a7b/" + (string.equals("bedankt") ? "thanks" : "wave") + " <speler>");
            return true;
        }
        Player player2 = Bukkit.getPlayer((String)stringArray[0]);
        if (player2 == null || !player2.isOnline()) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cSpeler is niet online.");
            return true;
        }
        if (player2.getUniqueId().equals(player.getUniqueId())) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je kunt dit niet op jezelf gebruiken.");
            return true;
        }
        long l = CommunityFun185.claimSocialEmote(player.getUniqueId());
        if (l > 0L) {
            long l2 = (l + 999L) / 1000L;
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a7cWacht nog " + l2 + " seconde" + (l2 == 1L ? "" : "n") + " voordat je weer een emote doet.");
            return true;
        }
        Theme196.send(player, P + string2 + " \u00a7fJe " + string + " \u00a7b" + player2.getName() + "\u00a7f.");
        Theme196.send(player2, P + string2 + " \u00a7b" + player.getName() + " \u00a7f" + string + " jou!");
        return true;
    }

    private boolean lastMsg(CommandSender commandSender) {
        Player player = this.requirePlayer(commandSender);
        if (player == null) {
            return true;
        }
        UUID uUID = this.replies.get(player.getUniqueId());
        Player player2 = uUID == null ? null : this.online(uUID);
        Player player3 = player2;
        if (player2 == null) {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Je hebt nog geen actieve PM-partner.");
        } else {
            Theme196.send(player, "\u00a78[\u00a7bOnzeSMP\u00a78] \u00a7r\u00a77Laatste PM-partner: \u00a7b" + player2.getName() + "\u00a77. Antwoord met \u00a7f/r <bericht>\u00a77.");
        }
        return true;
    }

    private boolean socialHelp(CommandSender commandSender) {
        Theme196.send(commandSender, "\u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u00a7r \u00a7b\u00a7lONZESMP SOCIAL \u00a78\u00a7m\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        Theme196.send(commandSender, "\u00a7b/msg <speler> <bericht> \u00a78- \u00a77priv\u00e9bericht");
        Theme196.send(commandSender, "\u00a7b/r <bericht> \u00a78- \u00a77antwoord op laatste PM");
        Theme196.send(commandSender, "\u00a7b/ignore <speler> \u00a78- \u00a77negeer PM/mail van speler");
        Theme196.send(commandSender, "\u00a7b/unignore <speler> \u00a78- \u00a77stop met negeren");
        Theme196.send(commandSender, "\u00a7b/ignorelist \u00a78- \u00a77toon genegeerde spelers");
        Theme196.send(commandSender, "\u00a7b/msgtoggle \u00a78- \u00a77priv\u00e9berichten aan/uit");
        Theme196.send(commandSender, "\u00a7b/mail \u00a78- \u00a77bekijk je mailbox");
        Theme196.send(commandSender, "\u00a7b/mail send <speler> <bericht> \u00a78- \u00a77offline bericht");
        Theme196.send(commandSender, "\u00a7b/wave <speler> \u00a78- \u00a77zwaai naar een speler");
        Theme196.send(commandSender, "\u00a7b/thanks <speler> \u00a78- \u00a77bedank een speler");
        Theme196.send(commandSender, "\u00a7b/highfive, /knuffel, /kus, /vuistbump <speler> \u00a78- \u00a77sociale emotes");
        Theme196.send(commandSender, "\u00a7b/applaus, /dans, /lach, /juich, /buig, /respect <speler>");
        Theme196.send(commandSender, "\u00a7b/groet, /salute, /succes, /gg, /troost, /hartje <speler>");
        Theme196.send(commandSender, "\u00a7b/proost, /gefeliciteerd, /duim <speler>");
        Theme196.send(commandSender, "\u00a7b/lastmsg \u00a78- \u00a77toon je laatste PM-partner");
        return true;
    }

    private String join(String[] stringArray, int n) {
        String string = String.join((CharSequence)" ", Arrays.copyOfRange(stringArray, n, stringArray.length)).trim();
        if ((string = string.replace('\u00a7', '?')).length() > 256) {
            string = string.substring(0, 256);
        }
        return string;
    }

    private boolean isIgnored(UUID uUID, UUID uUID2) {
        return this.ignored.getOrDefault(uUID, Collections.emptySet()).contains(uUID2);
    }

    private Player online(UUID uUID) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getUniqueId().equals(uUID)) continue;
            return player;
        }
        return null;
    }

    private OfflinePlayer findKnown(String string) {
        Player player = Bukkit.getPlayer((String)string);
        if (player != null) {
            return player;
        }
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer((String)string);
        return offlinePlayer != null && (offlinePlayer.hasPlayedBefore() || offlinePlayer.isOnline()) ? offlinePlayer : null;
    }

    private String safeName(OfflinePlayer offlinePlayer) {
        return offlinePlayer.getName() == null ? offlinePlayer.getUniqueId().toString().substring(0, 8) : offlinePlayer.getName();
    }

    private List<String> mailKeys(UUID uUID) {
        String string = "mail." + String.valueOf(uUID) + ".";
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Object object : this.data.keySet()) {
            String string2 = String.valueOf(object);
            if (!string2.startsWith(string)) continue;
            arrayList.add(string2);
        }
        arrayList.sort(String::compareTo);
        return arrayList;
    }

    private void clearMail(UUID uUID) {
        for (String string : this.mailKeys(uUID)) {
            this.data.remove(string);
        }
    }

    private void saveIgnore(UUID uUID, Set<UUID> set) {
        String string = "ignore." + String.valueOf(uUID);
        if (set.isEmpty()) {
            this.data.remove(string);
        } else {
            this.data.setProperty(string, String.join((CharSequence)",", set.stream().map(UUID::toString).toList()));
        }
    }

    private void load() {
        if (this.file.isFile()) {
            try (FileInputStream fileInputStream = new FileInputStream(this.file);){
                this.data.load(fileInputStream);
            }
            catch (IOException iOException) {
                this.plugin.getLogger().warning("social-plus.properties lezen mislukt: " + iOException.getMessage());
            }
        }
        for (String string : this.data.stringPropertyNames()) {
            try {
                if (string.startsWith("pmoff.") && Boolean.parseBoolean(this.data.getProperty(string))) {
                    this.pmOff.add(UUID.fromString(string.substring("pmoff.".length())));
                    continue;
                }
                if (!string.startsWith("ignore.")) continue;
                UUID uUID = UUID.fromString(string.substring("ignore.".length()));
                ConcurrentHashMap.KeySetView<UUID, Boolean> keySetView = ConcurrentHashMap.newKeySet();
                for (String string2 : this.data.getProperty(string, "").split(",")) {
                    if (string2.isBlank()) continue;
                    keySetView.add(UUID.fromString(string2.trim()));
                }
                if (keySetView.isEmpty()) continue;
                this.ignored.put(uUID, keySetView);
            }
            catch (Exception exception) {
                this.plugin.getLogger().warning("Ongeldige social data genegeerd: " + string);
            }
        }
    }

    private synchronized void save() {
        try {
            File file = this.file.getParentFile();
            if (file != null && !file.exists()) {
                file.mkdirs();
            }
            try (FileOutputStream fileOutputStream = new FileOutputStream(this.file);){
                this.data.store(fileOutputStream, "OnzeSMP SocialPlus186");
            }
        }
        catch (IOException iOException) {
            this.plugin.getLogger().warning("social-plus.properties opslaan mislukt: " + iOException.getMessage());
        }
    }
}

