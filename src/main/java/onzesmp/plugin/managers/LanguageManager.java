/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  java.lang.MatchException
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 */
package onzesmp.plugin.managers;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.LuckPermsPrefix156;
import onzesmp.plugin.extra.SurvivalPlus148;
import onzesmp.plugin.managers.WelcomeManager;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.update.WelcomeLanguage193;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class LanguageManager {
    private static volatile LanguageManager active;
    private final OnzeSMP plugin;
    private final DataFile data;
    private final Map<UUID, Language> languages = new ConcurrentHashMap<UUID, Language>();
    private final Set<UUID> pending = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Boolean> pendingFirstJoin = new ConcurrentHashMap<UUID, Boolean>();
    private final Map<UUID, List<String>> pendingMessages = new ConcurrentHashMap<UUID, List<String>>();
    private final ExecutorService translationPool;
    private final HttpClient http;
    private final Map<String, String> cache;
    private WelcomeManager welcomeManager;
    private static final Pattern COLOR;
    private static final Pattern PROTECTED;
    private static final Pattern JSON_TRANSLATED;

    public LanguageManager(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.data = new DataFile(onzeSMP, "languages.yml");
        this.translationPool = Executors.newFixedThreadPool(Math.max(2, onzeSMP.getConfig().getInt("language.translation.threads", 3)), runnable -> {
            Thread thread = new Thread(runnable, "OnzeSMP-Translator");
            thread.setDaemon(true);
            return thread;
        });
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(Math.max(500L, onzeSMP.getConfig().getLong("language.translation.timeout-ms", 2500L)))).build();
        final int n = Math.max(250, onzeSMP.getConfig().getInt("language.translation.cache-size", 5000));
        this.cache = Collections.synchronizedMap(new LinkedHashMap<String, String>(256, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> entry) {
                return this.size() > n;
            }
        });
        this.load();
        active = this;
    }

    public static LanguageManager getActive() {
        return active;
    }

    public void setWelcomeManager(WelcomeManager welcomeManager) {
        this.welcomeManager = welcomeManager;
    }

    private void load() {
        for (String string : this.data.get().getKeys(false)) {
            try {
                UUID uUID = UUID.fromString(string);
                Language language = Language.parse(this.data.get().getString(string + ".language", ""));
                if (language == null) continue;
                this.languages.put(uUID, language);
            }
            catch (IllegalArgumentException illegalArgumentException) {}
        }
    }

    public boolean hasLanguage(Player player) {
        return this.languages.containsKey(player.getUniqueId());
    }

    public boolean isPending(Player player) {
        return this.pending.contains(player.getUniqueId());
    }

    public Language getLanguage(Player player) {
        return this.getLanguage(player.getUniqueId());
    }

    public Language getLanguage(UUID uUID) {
        return this.languages.getOrDefault(uUID, Language.NL);
    }

    public void beginSelection(Player player, boolean bl) {
        UUID uUID2 = player.getUniqueId();
        this.pending.add(uUID2);
        this.pendingFirstJoin.put(uUID2, bl);
        this.pendingMessages.computeIfAbsent(uUID2, uUID -> Collections.synchronizedList(new ArrayList()));
    }

    public void clearPending(Player player) {
        UUID uUID = player.getUniqueId();
        this.pending.remove(uUID);
        this.pendingFirstJoin.remove(uUID);
        this.pendingMessages.remove(uUID);
    }

    public void prompt(Player player) {
        WelcomeLanguage193.prompt(this, player);
    }

    public boolean select(Player player, String string) {
        Language language = Language.parse(string);
        if (language == null) {
            return false;
        }
        UUID uUID = player.getUniqueId();
        boolean bl = this.pending.remove(uUID);
        boolean bl2 = Boolean.TRUE.equals(this.pendingFirstJoin.remove(uUID));
        this.languages.put(uUID, language);
        this.data.get().set(String.valueOf(uUID) + ".language", (Object)language.code);
        this.data.get().set(String.valueOf(uUID) + ".name", (Object)player.getName());
        this.data.save();
        this.raw(player, this.selectionConfirmation(language));
        this.flushBuffered(player);
        if (bl && this.welcomeManager != null) {
            this.welcomeManager.joined(player, bl2);
        }
        return true;
    }

    private String selectionConfirmation(Language language) {
        return switch (language.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u2714 \u00a7fTaal ingesteld op \u00a7bNederlands\u00a7f. Berichten en spelerchat worden voor jou vertaald.";
            case 1 -> "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u2714 \u00a7fLanguage set to \u00a7bEnglish\u00a7f. Plugin messages and player chat will be translated for you.";
            case 2 -> "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u2714 \u00a7fSprache auf \u00a7bDeutsch \u00a7feingestellt. Plugin-Nachrichten und Spielerchat werden f\u00fcr dich \u00fcbersetzt.";
            case 3 -> "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a7a\u2714 \u00a7fIdioma cambiado a \u00a7bEspa\u00f1ol\u00a7f. Los mensajes del plugin y el chat se traducir\u00e1n para ti.";
        };
    }

    public void sendPluginMessage(Player player, String string) {
        if (player == null || string == null) {
            return;
        }
        if (this.pending.contains(player.getUniqueId())) {
            this.pendingMessages.computeIfAbsent(player.getUniqueId(), uUID -> Collections.synchronizedList(new ArrayList())).add(string);
            return;
        }
        Language language = this.getLanguage(player);
        if (language == Language.NL || !this.plugin.getConfig().getBoolean("language.translation.plugin-messages", true)) {
            this.raw(player, string);
            return;
        }
        this.translateAndSend(player, string, Language.NL, language);
    }

    public void broadcastPluginMessage(String string) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.sendPluginMessage(player, string);
        }
    }

    /** Publieke chat zonder modus-label; opmaak komt volledig uit deze plugin. */
    public void sendPublicChat(Player player, Player player2, String string2) {
        this.sendChat(player, player2, "", string2);
    }

    public void sendPlayerChat(Player player, Player player2, String string, String string2) {
        this.sendChat(player, player2, string, string2);
    }

    private void sendChat(Player player, Player player2, String string, String string2) {
        if (player == null || player2 == null || string2 == null) {
            return;
        }
        Language language = this.getLanguage(player2);
        Language language2 = this.getLanguage(player);
        String string3 = this.modeLabel(string, language2);
        String string4 = string.equalsIgnoreCase("STAFF")
                ? "\u00a78[\u00a7d\u00a7l" + string3 + "\u00a78] \u00a78\u2022 \u00a7r"
                : "";
        String name = LuckPermsPrefix156.applySuffix(
                SurvivalPlus148.decorateName(player2.getName(), player2), player2);
        String object = string4 + LuckPermsPrefix156.applyChat(name, player2);
        if (!this.plugin.getConfig().getBoolean("language.translation.player-chat", true) || language == language2) {
            this.raw(player, (String)object + string2);
            return;
        }
        String string5 = "chat|" + language.code + "|" + language2.code + "|" + string2;
        String string6 = this.cache.get(string5);
        if (string6 != null) {
            this.raw(player, (String)object + string6);
            return;
        }
        ((CompletableFuture<String>)CompletableFuture.supplyAsync(() -> this.translateNetwork(string2, language, language2), this.translationPool).completeOnTimeout(string2, Math.max(1L, this.plugin.getConfig().getLong("language.translation.timeout-ms", 2500L)), TimeUnit.MILLISECONDS).exceptionally(throwable -> string2)).thenAccept(arg_0 -> this.lambda$sendPlayerChat$5x(string5, player, (String)object, arg_0));
    }

    public void sendYesNo(Player player, String string, String string2, String string4) {
        Language language = this.getLanguage(player);
        RunnableSendYesNo runnableSendYesNo = string3 -> {
            String string7 = switch (language.ordinal()) {
                case 1 -> "YES";
                case 2 -> "JA";
                case 3 -> "S\u00cd";
                default -> "JA";
            };
            String string5 = switch (language.ordinal()) {
                case 1 -> "NO";
                case 2 -> "NEIN";
                case 3 -> "NO";
                default -> "NEE";
            };
            String string6 = "{\"text\":\"\",\"extra\":[{\"text\":\"OnzeSMP \u00bb \",\"color\":\"aqua\",\"bold\":true},{\"text\":\"" + this.escapeJson(string3) + " \",\"color\":\"gray\"},{\"text\":\"[" + this.escapeJson(string7) + "]\",\"color\":\"green\",\"bold\":true,\"clickEvent\":{\"action\":\"run_command\",\"value\":\"" + this.escapeJson(string2) + "\"}},{\"text\":\"  \",\"color\":\"gray\"},{\"text\":\"[" + this.escapeJson(string5) + "]\",\"color\":\"red\",\"bold\":true,\"clickEvent\":{\"action\":\"run_command\",\"value\":\"" + this.escapeJson(string4) + "\"}}]}";
            this.runMain(() -> Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)("minecraft:tellraw " + player.getName() + " " + string6)));
        };
        if (language == Language.NL || !this.plugin.getConfig().getBoolean("language.translation.plugin-messages", true)) {
            runnableSendYesNo.send(string);
            return;
        }
        ((CompletableFuture<String>)CompletableFuture.supplyAsync(() -> this.translateNetwork(string, Language.NL, language), this.translationPool).completeOnTimeout(string, Math.max(1L, this.plugin.getConfig().getLong("language.translation.timeout-ms", 2500L)), TimeUnit.MILLISECONDS).exceptionally(throwable -> string)).thenAccept(runnableSendYesNo::send);
    }

    public void sendTranslatedTitle(Player player, String string3, String string4, int n, int n2, int n3) {
        Language language = this.getLanguage(player);
        if (language == Language.NL || !this.plugin.getConfig().getBoolean("language.translation.plugin-messages", true)) {
            this.runMain(() -> player.sendTitle(string3, string4, n, n2, n3));
            return;
        }
        CompletableFuture<String> completableFuture = CompletableFuture.supplyAsync(() -> this.translateNetwork(string3, Language.NL, language), this.translationPool);
        CompletableFuture<String> completableFuture2 = CompletableFuture.supplyAsync(() -> this.translateNetwork(string4, Language.NL, language), this.translationPool);
        ((CompletableFuture<String[]>)(CompletableFuture)completableFuture.thenCombine(completableFuture2, (string, string2) -> new String[]{string, string2})).orTimeout(Math.max(1L, this.plugin.getConfig().getLong("language.translation.timeout-ms", 2500L)), TimeUnit.MILLISECONDS).exceptionally(throwable -> new String[]{string3, string4}).thenAccept(stringArray -> this.runMain(() -> player.sendTitle(stringArray[0], stringArray[1], n, n2, n3)));
    }

    public String localizeBanScreen(UUID uUID, boolean bl, String string, String string2, long l, String string3) {
        Language language = this.getLanguage(uUID);
        return switch (language.ordinal()) {
            case 1 -> this.banTemplate("PERMANENTLY BANNED!", "TEMPORARILY BANNED!", "You were banned by ", "Reason: ", "Duration: Permanent", "Your ban expires in: ", "Appeal your ban?", "Create a ticket in our Discord:", bl, string, string2, l, string3);
            case 2 -> this.banTemplate("PERMANENT GEBANNT!", "TEMPOR\u00c4R GEBANNT!", "Du wurdest gebannt von ", "Grund: ", "Dauer: Permanent", "Dein Ban l\u00e4uft ab in: ", "Ban anfechten?", "Erstelle ein Ticket auf unserem Discord:", bl, string, string2, l, string3);
            case 3 -> this.banTemplate("\u00a1BANEADO PERMANENTEMENTE!", "\u00a1BANEADO TEMPORALMENTE!", "Has sido baneado por ", "Raz\u00f3n: ", "Duraci\u00f3n: Permanente", "Tu baneo termina en: ", "\u00bfApelar el baneo?", "Crea un ticket en nuestro Discord:", bl, string, string2, l, string3);
            default -> this.banTemplate("PERMANENT GEBANNED!", "TIJDELIJK GEBANNED!", "Je bent verbannen door ", "Reden: ", "Duur: Permanent", "Je ban verloopt over: ", "Bezwaar maken?", "Maak een ticket in onze Discord:", bl, string, string2, l, string3);
        };
    }

    private String banTemplate(String string, String string2, String string3, String string4, String string5, String string6, String string7, String string8, boolean bl, String string9, String string10, long l, String string11) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("\u00a7b\u00a7lOnzeSMP\n\u00a78\u00a7m------------------------------\u00a7r\n");
        stringBuilder.append(bl ? "\u00a74\u00a7l" + string : "\u00a7c\u00a7l" + string2).append("\n\n");
        stringBuilder.append("\u00a7f").append(string3).append("\u00a7c").append(string9).append("\u00a7f.\n");
        stringBuilder.append("\u00a7f").append(string4).append("\u00a7e").append(string10).append("\n");
        stringBuilder.append("\u00a7f").append((String)(bl ? string5 : string6 + "\u00a7e" + this.formatDuration(l, this.getLanguageFromText(string, string2)))).append("\n\n");
        stringBuilder.append("\u00a7b\u00a7l").append(string7).append("\n\u00a7f").append(string8).append("\n\u00a7b").append(string11).append("\n\u00a78\u00a7m------------------------------");
        return stringBuilder.toString();
    }

    private Language getLanguageFromText(String string, String string2) {
        String string3 = (string + string2).toLowerCase(Locale.ROOT);
        if (string3.contains("banned")) {
            return Language.EN;
        }
        if (string3.contains("gebannt")) {
            return Language.DE;
        }
        if (string3.contains("baneado")) {
            return Language.ES;
        }
        return Language.NL;
    }

    public String localizeKickScreen(UUID uUID, String string, String string2, String string3) {
        Language language = this.getLanguage(uUID);
        return switch (language.ordinal()) {
            case 1 -> this.kickTemplate("KICKED!", "You were kicked from OnzeSMP by ", "Reason: ", "Need help?", "Create a ticket: ", string, string2, string3);
            case 2 -> this.kickTemplate("GEKICKT!", "Du wurdest von OnzeSMP gekickt von ", "Grund: ", "Brauchst du Hilfe?", "Erstelle ein Ticket: ", string, string2, string3);
            case 3 -> this.kickTemplate("\u00a1EXPULSADO!", "Has sido expulsado de OnzeSMP por ", "Raz\u00f3n: ", "\u00bfNecesitas ayuda?", "Crea un ticket: ", string, string2, string3);
            default -> this.kickTemplate("GEKICKT!", "Je bent van OnzeSMP gekickt door ", "Reden: ", "Hulp nodig?", "Maak een ticket: ", string, string2, string3);
        };
    }

    private String kickTemplate(String string, String string2, String string3, String string4, String string5, String string6, String string7, String string8) {
        return "\u00a7b\u00a7lOnzeSMP\n\u00a78\u00a7m------------------------------\u00a7r\n\u00a76\u00a7l" + string + "\n\n\u00a7f" + string2 + "\u00a7c" + string7 + "\u00a7f.\n\u00a7f" + string3 + "\u00a7e" + string6 + "\n\n\u00a7b\u00a7l" + string4 + "\n\u00a7f" + string5 + "\u00a7b" + string8 + "\n\u00a78\u00a7m------------------------------";
    }

    public String formatDuration(long l, Language language) {
        l = Math.max(0L, l);
        long l2 = l / 86400L;
        long l3 = (l %= 86400L) / 3600L;
        long l4 = (l %= 3600L) / 60L;
        long l5 = l % 60L;
        StringBuilder stringBuilder = new StringBuilder();
        if (l2 > 0L) {
            stringBuilder.append(l2).append(language == Language.ES ? "d " : "d ");
        }
        if (l3 > 0L) {
            stringBuilder.append(l3).append(language == Language.NL ? "u " : "h ");
        }
        if (l4 > 0L) {
            stringBuilder.append(l4).append("m ");
        }
        if (l5 > 0L || stringBuilder.length() == 0) {
            stringBuilder.append(l5).append("s");
        }
        return stringBuilder.toString().trim();
    }

    private String modeLabel(String string, Language language) {
        String string2 = string.toUpperCase(Locale.ROOT);
        if (string2.equals("STAFF")) {
            return "STAFF";
        }
        if (string2.equals("NEAR")) {
            return switch (language.ordinal()) {
                case 0 -> "NEAR";
                case 2 -> "NEAR";
                case 3 -> "NEAR";
                default -> "NEAR";
            };
        }
        return switch (language.ordinal()) {
            case 2 -> "GLOBAL";
            case 3 -> "GLOBAL";
            default -> "GLOBAL";
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void flushBuffered(Player player) {
        ArrayList<String> arrayList;
        List<String> list = this.pendingMessages.remove(player.getUniqueId());
        if (list == null) {
            return;
        }
        List<String> list2 = list;
        synchronized (list2) {
            arrayList = new ArrayList<String>(list);
            list.clear();
        }
        for (String string : arrayList) {
            this.sendPluginMessage(player, string);
        }
    }

    private void translateAndSend(Player player, String string, Language language, Language language2) {
        String string3 = "plugin|" + language.code + "|" + language2.code + "|" + string;
        String string4 = this.cache.get(string3);
        if (string4 != null) {
            this.raw(player, string4);
            return;
        }
        ((CompletableFuture)CompletableFuture.supplyAsync(() -> this.translateNetwork(string, language, language2), this.translationPool).completeOnTimeout(string, Math.max(1L, this.plugin.getConfig().getLong("language.translation.timeout-ms", 2500L)), TimeUnit.MILLISECONDS).exceptionally(throwable -> string)).thenAccept(string2 -> {
            this.cache.put(string3, (String)string2);
            this.raw(player, (String)string2);
        });
    }

    private String translateNetwork(String string, Language language, Language language2) {
        if (string == null || string.isBlank() || language == language2) {
            return string;
        }
        Masked masked = this.mask(string);
        String string2 = this.plugin.getConfig().getString("language.translation.provider", "mymemory");
        String string3 = string2 != null && string2.equalsIgnoreCase("libretranslate") ? this.translateLibre(masked.text, language, language2) : this.translateMyMemory(masked.text, language, language2);
        if (string3 == null || string3.isBlank()) {
            return string;
        }
        return this.unmask(string3, masked.tokens);
    }

    private String translateMyMemory(String string, Language language, Language language2) {
        try {
            Matcher matcher;
            HttpRequest httpRequest;
            HttpResponse<String> httpResponse;
            if (string.getBytes(StandardCharsets.UTF_8).length > 490) {
                return this.translateLong(string, language, language2);
            }
            String string2 = URLEncoder.encode(string, StandardCharsets.UTF_8);
            String string3 = URLEncoder.encode(language.code + "|" + language2.code, StandardCharsets.UTF_8);
            StringBuilder stringBuilder = new StringBuilder("https://api.mymemory.translated.net/get?q=").append(string2).append("&langpair=").append(string3);
            String string4 = this.plugin.getConfig().getString("language.translation.mymemory-email", "");
            if (string4 != null && !string4.isBlank()) {
                stringBuilder.append("&de=").append(URLEncoder.encode(string4, StandardCharsets.UTF_8));
            }
            if ((httpResponse = this.http.send(httpRequest = HttpRequest.newBuilder(URI.create(stringBuilder.toString())).timeout(Duration.ofMillis(Math.max(500L, this.plugin.getConfig().getLong("language.translation.timeout-ms", 2500L)))).header("User-Agent", "OnzeSMPBeta/1.12.0").GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))).statusCode() < 200 || httpResponse.statusCode() >= 300) {
                return string;
            }
            String string5 = httpResponse.body();
            int n = string5.indexOf("\"responseData\"");
            if (n >= 0 && (matcher = JSON_TRANSLATED.matcher(string5.substring(n))).find()) {
                return this.decodeJson(matcher.group(1));
            }
            matcher = JSON_TRANSLATED.matcher(string5);
            return matcher.find() ? this.decodeJson(matcher.group(1)) : string;
        }
        catch (Exception exception) {
            return string;
        }
    }

    private String translateLibre(String string, Language language, Language language2) {
        try {
            String string2 = this.plugin.getConfig().getString("language.translation.libretranslate-url", "");
            if (string2 == null || string2.isBlank()) {
                return string;
            }
            if (string2.endsWith("/")) {
                string2 = string2.substring(0, string2.length() - 1);
            }
            String string3 = this.plugin.getConfig().getString("language.translation.libretranslate-api-key", "");
            String string4 = "{\"q\":\"" + this.escapeJson(string) + "\",\"source\":\"" + language.code + "\",\"target\":\"" + language2.code + "\",\"format\":\"text\"" + (String)(string3 != null && !string3.isBlank() ? ",\"api_key\":\"" + this.escapeJson(string3) + "\"" : "") + "}";
            HttpRequest httpRequest = HttpRequest.newBuilder(URI.create(string2 + "/translate")).timeout(Duration.ofMillis(Math.max(500L, this.plugin.getConfig().getLong("language.translation.timeout-ms", 2500L)))).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(string4, StandardCharsets.UTF_8)).build();
            HttpResponse<String> httpResponse = this.http.send(httpRequest, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (httpResponse.statusCode() < 200 || httpResponse.statusCode() >= 300) {
                return string;
            }
            Matcher matcher = JSON_TRANSLATED.matcher(httpResponse.body());
            return matcher.find() ? this.decodeJson(matcher.group(1)) : string;
        }
        catch (Exception exception) {
            return string;
        }
    }

    private String translateLong(String string, Language language, Language language2) {
        StringBuilder stringBuilder = new StringBuilder();
        int n = 0;
        while (n < string.length()) {
            int n2;
            int n3 = Math.min(string.length(), n + 350);
            if (n3 < string.length() && (n2 = string.lastIndexOf(32, n3)) > n + 100) {
                n3 = n2;
            }
            String string2 = string.substring(n, n3);
            String string3 = this.translateMyMemory(string2, language, language2);
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(string3);
            for (n = n3; n < string.length() && string.charAt(n) == ' '; ++n) {
            }
        }
        return stringBuilder.toString();
    }

    private Masked mask(String string) {
        Object object;
        ArrayList<String> arrayList = new ArrayList<String>();
        String string2 = string;
        Matcher matcher = COLOR.matcher(string2);
        StringBuffer stringBuffer = new StringBuffer();
        while (matcher.find()) {
            object = "ZXQCLR" + arrayList.size() + "QXZ";
            arrayList.add(matcher.group());
            matcher.appendReplacement(stringBuffer, Matcher.quoteReplacement((String)object));
        }
        matcher.appendTail(stringBuffer);
        string2 = stringBuffer.toString();
        object = PROTECTED.matcher(string2);
        stringBuffer = new StringBuffer();
        while (((Matcher)object).find()) {
            String string3 = "ZXQPRT" + arrayList.size() + "QXZ";
            arrayList.add(((Matcher)object).group());
            ((Matcher)object).appendReplacement(stringBuffer, Matcher.quoteReplacement(string3));
        }
        ((Matcher)object).appendTail(stringBuffer);
        return new Masked(stringBuffer.toString(), arrayList);
    }

    private String unmask(String string, List<String> list) {
        String string2 = string;
        for (int i = 0; i < list.size(); ++i) {
            string2 = string2.replace("ZXQCLR" + i + "QXZ", list.get(i));
            string2 = string2.replace("ZXQPRT" + i + "QXZ", list.get(i));
            string2 = string2.replace("zxqclr" + i + "qxz", list.get(i));
            string2 = string2.replace("zxqprt" + i + "qxz", list.get(i));
        }
        return this.decodeEntities(string2);
    }

    private String decodeJson(String string) {
        return this.decodeEntities(string.replace("\\n", "\n").replace("\\r", "\r").replace("\\t", "\t").replace("\\\"", "\"").replace("\\/", "/").replace("\\\\", "\\"));
    }

    private String escapeJson(String string) {
        return string.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private String decodeEntities(String string) {
        return string.replace("&quot;", "\"").replace("&#39;", "'").replace("&amp;", "&").replace("&lt;", "<").replace("&gt;", ">");
    }

    private void raw(Player player, String string) {
        this.runMain(() -> {
            if (player.isOnline()) {
                Theme196.send(player, string);
            }
        });
    }

    private void runMain(Runnable runnable) {
        Bukkit.getScheduler().runTask((Plugin)this.plugin, runnable);
    }

    public void shutdown() {
        this.translationPool.shutdownNow();
        if (active == this) {
            active = null;
        }
    }

    private /* synthetic */ void lambda$sendPlayerChat$5x(String string, Player player, String string2, String string3) {
        this.cache.put(string, string3);
        this.raw(player, string2 + string3);
    }

    static {
        COLOR = Pattern.compile("\u00a7[0-9A-FK-ORa-fk-or]");
        PROTECTED = Pattern.compile("(?i)(https?://\\S+|/[a-z0-9_:-]+(?:\\s+<[^>]+>)?|OnzeSMPBeta|OnzeSMP|SpawnProtect|AntiCheat|Claim Blocks|Gems|TPA)");
        JSON_TRANSLATED = Pattern.compile("\\\"translatedText\\\"\\s*:\\s*\\\"((?:\\\\.|[^\\\"])*)\\\"");
    }

    public static enum Language {
        NL("nl", "Nederlands"),
        EN("en", "English"),
        DE("de", "Deutsch"),
        ES("es", "Espa\u00f1ol");

        public final String code;
        public final String display;

        private Language(String string2, String string3) {
            this.code = string2;
            this.display = string3;
        }

        public static Language parse(String string) {
            String string2;
            if ((string = WelcomeLanguage193.normalizeChoice(string)) == null) {
                return null;
            }
            return switch (string2 = string.trim().toLowerCase(Locale.ROOT)) {
                case "1", "nl", "nederlands", "dutch" -> NL;
                case "2", "en", "english", "engels" -> EN;
                case "3", "de", "deutsch", "duits", "german" -> DE;
                case "4", "es", "espanol", "espa\u00f1ol", "spaans", "spanish" -> ES;
                default -> null;
            };
        }
    }

    @FunctionalInterface
    private static interface RunnableSendYesNo {
        public void send(String var1);
    }

    private record Masked(String text, List<String> tokens) {
    }
}

