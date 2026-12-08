/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package onzesmp.plugin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import onzesmp.plugin.commands.AnnCommand;
import onzesmp.plugin.commands.ChatCommands;
import onzesmp.plugin.commands.ChatGameCommand;
import onzesmp.plugin.commands.ChatSafetyCommand;
import onzesmp.plugin.commands.ClaimBlocksCommand;
import onzesmp.plugin.commands.ClaimCommand;
import onzesmp.plugin.commands.CountdownCommand;
import onzesmp.plugin.commands.EconomyCommand;
import onzesmp.plugin.commands.EventCommand;
import onzesmp.plugin.commands.HomeCommands;
import onzesmp.plugin.commands.JailCommandsV2;
import onzesmp.plugin.commands.JailMeCommand;
import onzesmp.plugin.commands.JailPlayerCommand;
import onzesmp.plugin.commands.KitCommand;
import onzesmp.plugin.commands.LanguageCommand;
import onzesmp.plugin.commands.MainCommand;
import onzesmp.plugin.commands.ModCheckCommand;
import onzesmp.plugin.commands.ModerationCommand;
import onzesmp.plugin.commands.PlaytimeCommand;
import onzesmp.plugin.commands.ProtCommand;
import onzesmp.plugin.commands.SitCommand;
import onzesmp.plugin.commands.SorryCommand;
import onzesmp.plugin.commands.SpawnCommands;
import onzesmp.plugin.commands.SpawnProtectCommand;
import onzesmp.plugin.commands.TpaCommands;
import onzesmp.plugin.commands.WarpCommands;
import onzesmp.plugin.commands.WelcomeCommand;
import onzesmp.plugin.extra.AdminResetNpc146;
import onzesmp.plugin.extra.AutoKeyAll164;
import onzesmp.plugin.extra.BadgeTags154;
import onzesmp.plugin.extra.ChoiceCrateSystem148;
import onzesmp.plugin.extra.ClaimWorldUpgrade165;
import onzesmp.plugin.extra.EasyTags150;
import onzesmp.plugin.extra.ExtraBootstrap;
import onzesmp.plugin.extra.FeatureUpgrade134;
import onzesmp.plugin.extra.HomeWarpPolish142;
import onzesmp.plugin.extra.JailFood143;
import onzesmp.plugin.extra.LeaderboardSystem162;
import onzesmp.plugin.extra.NametagBadgeSync158;
import onzesmp.plugin.extra.PluginListHider;
import onzesmp.plugin.extra.PremiumShop135;
import onzesmp.plugin.extra.QualityPatch;
import onzesmp.plugin.extra.ReleaseExpansion163;
import onzesmp.plugin.extra.ReleaseFix162;
import onzesmp.plugin.extra.ReleaseSystems160;
import onzesmp.plugin.extra.SmpEnhancements;
import onzesmp.plugin.extra.SpecialCrateLabels149;
import onzesmp.plugin.extra.CrateDisplaySystem;
import onzesmp.plugin.extra.SurvivalPlus148;
import onzesmp.plugin.extra.SurvivalUpdate147;
import onzesmp.plugin.extra.TagGuiGuard151;
import onzesmp.plugin.extra.TagOverhaul149;
import onzesmp.plugin.extra.VoteSystem166;
import onzesmp.plugin.hooks.LuckPermsHook;
import onzesmp.plugin.hooks.VaultHook;
import onzesmp.plugin.listeners.ChatListener;
import onzesmp.plugin.listeners.ChatSafetyListener;
import onzesmp.plugin.listeners.ClaimListener;
import onzesmp.plugin.listeners.ClaimProgressListener;
import onzesmp.plugin.listeners.JailListener;
import onzesmp.plugin.listeners.LanguageListener;
import onzesmp.plugin.listeners.ModerationListener;
import onzesmp.plugin.listeners.PerformanceListener;
import onzesmp.plugin.listeners.PlayerListener;
import onzesmp.plugin.listeners.ProtListener;
import onzesmp.plugin.listeners.SpawnEnvironmentListener;
import onzesmp.plugin.listeners.SpawnProtectListener;
import onzesmp.plugin.listeners.UtilityListener;
import onzesmp.plugin.managers.AntiCheatManager;
import onzesmp.plugin.managers.BackManager;
import onzesmp.plugin.managers.ChatManager;
import onzesmp.plugin.managers.ChatMinigameManager;
import onzesmp.plugin.managers.ChatSafetyManager;
import onzesmp.plugin.managers.ClaimManager;
import onzesmp.plugin.managers.CountdownManager;
import onzesmp.plugin.managers.EconomyManager;
import onzesmp.plugin.managers.EventManager;
import onzesmp.plugin.managers.HomeManager;
import onzesmp.plugin.managers.JailAddonManager;
import onzesmp.plugin.managers.JailManager;
import onzesmp.plugin.managers.LanguageManager;
import onzesmp.plugin.managers.ModCheckerManager;
import onzesmp.plugin.managers.ModerationManager;
import onzesmp.plugin.managers.PerformanceManager;
import onzesmp.plugin.managers.PlayerDataManager;
import onzesmp.plugin.managers.ProtManager;
import onzesmp.plugin.managers.SitManager;
import onzesmp.plugin.managers.SpawnManager;
import onzesmp.plugin.managers.SpawnProtectManager;
import onzesmp.plugin.managers.TpaManager;
import onzesmp.plugin.managers.WarpManager;
import onzesmp.plugin.managers.WelcomeManager;
import onzesmp.plugin.staff.StaffBootstrap;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class OnzeSMP
extends JavaPlugin {
    private TpaManager tpaManager;
    private JailManager jailManager;
    private AntiCheatManager antiCheatManager;
    private PlayerDataManager playerDataManager;
    private PerformanceManager performanceManager;
    private SitManager sitManager;
    private EventManager eventManager;
    private CountdownManager countdownManager;
    private EconomyManager economyManager;
    private ChatMinigameManager chatMinigameManager;
    private JailAddonManager jailAddonManager;
    public ClaimManager claimManager;
    private LanguageManager languageManager;

    public void onEnable() {
        PluginListHider.register((Object)this);
        this.saveDefaultConfig();
        this.ensureConfigDefaults();
        SurvivalPlus148.preInit((Object)this);
        LuckPermsHook luckPermsHook = new LuckPermsHook(this);
        BackManager backManager = new BackManager();
        this.playerDataManager = new PlayerDataManager(this);
        this.economyManager = new EconomyManager(this);
        this.languageManager = new LanguageManager(this);
        MessageUtil.setLanguageManager(this.languageManager);
        this.performanceManager = new PerformanceManager(this);
        HomeManager homeManager = new HomeManager(this, luckPermsHook, backManager);
        SpawnManager spawnManager = new SpawnManager(this, backManager, this.playerDataManager);
        WarpManager warpManager = new WarpManager(this, backManager);
        SpawnProtectManager spawnProtectManager = new SpawnProtectManager(this, luckPermsHook);
        this.jailManager = new JailManager(this, luckPermsHook);
        this.jailAddonManager = new JailAddonManager(this, this.jailManager);
        this.antiCheatManager = new AntiCheatManager(this, this.jailManager, this.playerDataManager);
        ChatManager chatManager = new ChatManager(this, luckPermsHook, this.playerDataManager);
        this.tpaManager = new TpaManager(this, this.playerDataManager, backManager);
        this.countdownManager = new CountdownManager(this);
        this.eventManager = new EventManager(this, this.countdownManager);
        this.sitManager = new SitManager(this);
        this.chatMinigameManager = new ChatMinigameManager(this, this.economyManager);
        ProtManager protManager = new ProtManager(this, luckPermsHook);
        this.claimManager = new ClaimManager(this, spawnProtectManager, this.jailManager, protManager, this.playerDataManager);
        WelcomeManager welcomeManager = new WelcomeManager(this, this.economyManager);
        this.languageManager.setWelcomeManager(welcomeManager);
        ModerationManager moderationManager = new ModerationManager(this);
        ChatSafetyManager chatSafetyManager = new ChatSafetyManager(this);
        ModCheckerManager modCheckerManager = new ModCheckerManager(this);
        try {
            if (this.getServer().getPluginManager().getPlugin("Vault") != null && !VaultHook.register(this, this.economyManager)) {
                this.getLogger().warning("Vault is geladen, maar de economy-provider kon niet worden geregistreerd.");
            }
        }
        catch (Throwable throwable) {
            this.getLogger().warning("Vault koppeling overgeslagen: " + throwable.getClass().getSimpleName());
        }
        TpaCommands tpaCommands = new TpaCommands(this.tpaManager, this.jailManager);
        this.register("tpa", tpaCommands, tpaCommands);
        this.register("tpaccept", tpaCommands, null);
        this.register("tpdeny", tpaCommands, null);
        this.register("tptoggle", tpaCommands, null);
        HomeCommands homeCommands = new HomeCommands(homeManager, this.jailManager);
        this.register("sethome", homeCommands, null);
        this.register("home", homeCommands, homeCommands);
        this.register("delhome", homeCommands, homeCommands);
        this.register("homes", homeCommands, null);
        SpawnCommands spawnCommands = new SpawnCommands(spawnManager, backManager, this.jailManager);
        this.register("setspawn", spawnCommands, null);
        this.register("spawn", spawnCommands, null);
        this.register("spawnjoin", spawnCommands, null);
        this.register("back", spawnCommands, null);
        WarpCommands warpCommands = new WarpCommands(warpManager, this.jailManager);
        this.register("setwarp", warpCommands, null);
        this.register("delwarp", warpCommands, warpCommands);
        this.register("warp", warpCommands, warpCommands);
        this.register("warps", warpCommands, null);
        ChatCommands chatCommands = new ChatCommands(chatManager);
        this.register("global", chatCommands, null);
        this.register("near", chatCommands, null);
        this.register("staffchat", chatCommands, null);
        this.register("ann", new AnnCommand(this), null);
        this.register("playtime", new PlaytimeCommand(this.playerDataManager), null);
        SpawnProtectCommand spawnProtectCommand = new SpawnProtectCommand(spawnProtectManager);
        this.register("setspawnprot", spawnProtectCommand, spawnProtectCommand);
        this.register("spawnprot", spawnProtectCommand, spawnProtectCommand);
        this.register("sit", new SitCommand(this.sitManager, this.jailManager), null);
        EventCommand eventCommand = new EventCommand(this.eventManager, this.jailManager);
        this.register("event", eventCommand, eventCommand);
        this.register("countdown", new CountdownCommand(this.countdownManager), null);
        JailCommandsV2 jailCommandsV2 = new JailCommandsV2(this.jailManager, this.jailAddonManager);
        this.register("jail", jailCommandsV2, jailCommandsV2);
        this.register("unjail", jailCommandsV2, jailCommandsV2);
        this.register("jailtime", jailCommandsV2, jailCommandsV2);
        JailPlayerCommand jailPlayerCommand = new JailPlayerCommand(this.jailManager, this.jailAddonManager);
        this.register("jailplayer", jailPlayerCommand, jailPlayerCommand);
        this.register("jailme", new JailMeCommand(this.jailManager, this.jailAddonManager), null);
        this.register("sorry", new SorryCommand(this.jailAddonManager), null);
        EconomyCommand economyCommand = new EconomyCommand(this.economyManager);
        this.register("money", economyCommand, economyCommand);
        this.register("pay", economyCommand, economyCommand);
        this.register("gems", economyCommand, economyCommand);
        ChatGameCommand chatGameCommand = new ChatGameCommand(this.chatMinigameManager);
        this.register("chatgame", chatGameCommand, chatGameCommand);
        ClaimCommand claimCommand = new ClaimCommand(this.claimManager);
        this.register("claim", claimCommand, claimCommand);
        this.register("unclaim", claimCommand, claimCommand);
        this.register("trust", claimCommand, claimCommand);
        this.register("untrust", claimCommand, claimCommand);
        this.register("claims", claimCommand, claimCommand);
        this.register("claiminfo", claimCommand, claimCommand);
        this.register("claimsettings", claimCommand, claimCommand);
        this.register("claimblocks", new ClaimBlocksCommand(this.claimManager), null);
        ProtCommand protCommand = new ProtCommand(protManager);
        this.register("prot", protCommand, protCommand);
        this.register("welkom", new WelcomeCommand(welcomeManager), null);
        this.register("kit", new KitCommand(this), null);
        ModerationCommand moderationCommand = new ModerationCommand(moderationManager);
        this.register("permban", moderationCommand, moderationCommand);
        this.register("ban", moderationCommand, moderationCommand);
        this.register("tempban", moderationCommand, moderationCommand);
        this.register("unban", moderationCommand, moderationCommand);
        this.register("kick", moderationCommand, moderationCommand);
        this.register("warn", moderationCommand, moderationCommand);
        this.register("warnings", moderationCommand, moderationCommand);
        this.register("mute", moderationCommand, moderationCommand);
        this.register("unmute", moderationCommand, moderationCommand);
        this.register("chatsafe", new ChatSafetyCommand(chatSafetyManager), null);
        ModCheckCommand modCheckCommand = new ModCheckCommand(modCheckerManager);
        this.register("mods", modCheckCommand, modCheckCommand);
        LanguageCommand languageCommand = new LanguageCommand(this.languageManager);
        this.register("language", languageCommand, languageCommand);
        MainCommand mainCommand = new MainCommand(this, spawnProtectManager, this.jailManager, this.antiCheatManager, this.performanceManager, this.economyManager, this.chatMinigameManager);
        this.register("onzesmp", mainCommand, mainCommand);
        this.getServer().getPluginManager().registerEvents((Listener)new PlayerListener(this, spawnManager, this.jailManager, backManager, this.playerDataManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new LanguageListener(this, this.languageManager, welcomeManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ChatSafetyListener(chatSafetyManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ChatListener(chatManager, this.jailManager, this.chatMinigameManager, this.languageManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new SpawnProtectListener(spawnProtectManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new SpawnEnvironmentListener(this, spawnProtectManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new JailListener(this.jailManager, this.jailAddonManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ClaimListener(this.claimManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ClaimProgressListener(this, this.claimManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ProtListener(protManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ModerationListener(moderationManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new PerformanceListener(this.performanceManager), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new UtilityListener(this.sitManager, this.eventManager), (Plugin)this);
        for (Player player : this.getServer().getOnlinePlayers()) {
            this.performanceManager.handleJoin(player);
        }
        this.getLogger().info("OnzeSMPBeta 1.13.41 is ingeschakeld.");
        StaffBootstrap.init(this);
        ExtraBootstrap.init(this);
        SmpEnhancements.init((Object)this);
        QualityPatch.init((Object)this);
        FeatureUpgrade134.init((Object)this);
        PremiumShop135.init((Object)this);
        HomeWarpPolish142.init((Object)this);
        JailFood143.init((Object)this);
        AdminResetNpc146.init((Object)this);
        SurvivalUpdate147.init((Object)this);
        SurvivalPlus148.init((Object)this);
        SpecialCrateLabels149.init((Object)this);
        CrateDisplaySystem.init((Object)this);
        ChoiceCrateSystem148.init((Object)this);
        TagOverhaul149.init((Object)this);
        EasyTags150.init((Object)this);
        TagGuiGuard151.init((Plugin)this);
        BadgeTags154.init((Object)this);
        NametagBadgeSync158.init((Object)this);
        ReleaseSystems160.init((Object)this);
        ReleaseFix162.init((Object)this);
        LeaderboardSystem162.init((Object)this);
        ReleaseExpansion163.init((Object)this);
        AutoKeyAll164.init((Object)this);
        ClaimWorldUpgrade165.init((Object)this);
        VoteSystem166.init(this);
    }

    private void ensureConfigDefaults() {
        LinkedHashMap<String, Object> linkedHashMap = new LinkedHashMap<String, Object>();
        linkedHashMap.put("claims.claim-blocks.start", 1000L);
        linkedHashMap.put("claims.claim-blocks.playtime-interval-seconds", 1800L);
        linkedHashMap.put("claims.claim-blocks.playtime-reward", 100L);
        linkedHashMap.put("claims.claim-blocks.message-interval", 100L);
        linkedHashMap.put("claims.claim-blocks.message-reward", 100L);
        linkedHashMap.put("chat-safe.enabled", true);
        linkedHashMap.put("chat-safe.min-delay-ms", 900L);
        linkedHashMap.put("chat-safe.burst-window-ms", 10000L);
        linkedHashMap.put("chat-safe.max-messages-per-window", 6);
        linkedHashMap.put("chat-safe.duplicate-window-ms", 30000L);
        linkedHashMap.put("chat-safe.caps-min-letters", 6);
        linkedHashMap.put("chat-safe.max-caps-ratio", 0.7);
        linkedHashMap.put("chat-safe.max-repeated-character", 6);
        linkedHashMap.put("chat-safe.max-repeated-word", 4);
        linkedHashMap.put("chat-safe.max-length", 200);
        linkedHashMap.put("chat-safe.violation-window-ms", 60000L);
        linkedHashMap.put("chat-safe.temp-block-after-violations", 3);
        linkedHashMap.put("chat-safe.temp-block-seconds", 10L);
        linkedHashMap.put("mods.enabled", true);
        linkedHashMap.put("mods.banned-mods", List.of("wurst", "meteor", "meteor-client", "impact", "aristois", "liquidbounce"));
        linkedHashMap.put("moderation.discord", "https://discord.gg/3Q7C9tEP5s");
        linkedHashMap.put("language.translation.plugin-messages", true);
        linkedHashMap.put("language.translation.player-chat", true);
        linkedHashMap.put("language.translation.provider", "mymemory");
        linkedHashMap.put("language.translation.timeout-ms", 2500L);
        linkedHashMap.put("language.translation.cache-size", 5000);
        linkedHashMap.put("language.translation.threads", 3);
        linkedHashMap.put("language.translation.mymemory-email", "");
        linkedHashMap.put("language.translation.libretranslate-url", "");
        linkedHashMap.put("language.translation.libretranslate-api-key", "");
        boolean bl = false;
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            if (this.getConfig().contains((String)entry.getKey())) continue;
            this.getConfig().set((String)entry.getKey(), entry.getValue());
            bl = true;
        }
        if (bl) {
            this.saveConfig();
        }
    }

    private void register(String string, CommandExecutor commandExecutor, TabCompleter tabCompleter) {
        PluginCommand pluginCommand = this.getCommand(string);
        if (pluginCommand == null) {
            throw new IllegalStateException("Command ontbreekt in plugin.yml: " + string);
        }
        pluginCommand.setExecutor(commandExecutor);
        if (tabCompleter != null) {
            pluginCommand.setTabCompleter(tabCompleter);
        }
    }

    public void onDisable() {
        if (this.tpaManager != null) {
            this.tpaManager.shutdown();
        }
        if (this.jailManager != null) {
            this.jailManager.shutdown();
        }
        if (this.jailAddonManager != null) {
            this.jailAddonManager.shutdown();
        }
        if (this.antiCheatManager != null) {
            this.antiCheatManager.shutdown();
        }
        if (this.performanceManager != null) {
            this.performanceManager.shutdown();
        }
        if (this.sitManager != null) {
            this.sitManager.shutdown();
        }
        if (this.eventManager != null) {
            this.eventManager.shutdown();
        }
        if (this.countdownManager != null) {
            this.countdownManager.shutdown();
        }
        if (this.chatMinigameManager != null) {
            this.chatMinigameManager.shutdown();
        }
        if (this.economyManager != null) {
            this.economyManager.shutdown();
        }
        if (this.claimManager != null) {
            this.claimManager.shutdown();
        }
        if (this.languageManager != null) {
            this.languageManager.shutdown();
        }
        if (this.playerDataManager != null) {
            this.playerDataManager.shutdown();
        }
        this.getLogger().info("OnzeSMPBeta is uitgeschakeld.");
        LeaderboardSystem162.shutdown();
    }
}

