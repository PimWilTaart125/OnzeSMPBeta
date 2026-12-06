/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.WeatherType
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package onzesmp.plugin.managers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.hooks.LuckPermsHook;
import onzesmp.plugin.utils.ClickMessageUtil;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.LocationUtil;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.WeatherType;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class SpawnProtectManager {
    private static final List<String> FLAGS = List.of("pvp", "player-damage", "mob-damage", "block-break", "block-place", "interact", "entity-interact", "chests", "doors", "trapdoors", "tnt", "explosions", "fire", "mob-spawning", "mob-griefing", "item-drop", "item-pickup", "buckets", "projectiles", "ender-pearls", "armor-stands", "item-frames", "crop-trample", "pistons", "fluid-flow", "block-spread", "block-growth");
    private static final List<Question> QUESTIONS;
    private final OnzeSMP plugin;
    private final LuckPermsHook luckPerms;
    private final DataFile data;
    private final Set<UUID> setupPlayers = new HashSet<UUID>();
    private final Map<UUID, Location> lastBroken = new HashMap<UUID, Location>();
    private final Map<UUID, Location> pos1 = new HashMap<UUID, Location>();
    private final Map<UUID, Integer> wizardIndex = new HashMap<UUID, Integer>();

    public SpawnProtectManager(OnzeSMP onzeSMP, LuckPermsHook luckPermsHook) {
        this.plugin = onzeSMP;
        this.luckPerms = luckPermsHook;
        this.data = new DataFile(onzeSMP, "spawnprotect.yml");
    }

    public boolean canAdmin(Player player) {
        if (player.isOp() || player.hasPermission("onzesmp.admin") || player.hasPermission("onzesmp.spawnprot.admin")) {
            return true;
        }
        return this.luckPerms != null && this.luckPerms.isInAnyGroup(player, this.plugin.getConfig().getStringList("admin-access.luckperms-groups"));
    }

    public void giveTool(Player player) {
        this.beginSetup(player);
    }

    public void beginSetup(Player player) {
        this.setupPlayers.add(player.getUniqueId());
        this.lastBroken.remove(player.getUniqueId());
        this.pos1.remove(player.getUniqueId());
        this.wizardIndex.remove(player.getUniqueId());
        player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.IRON_PICKAXE)});
        MessageUtil.send((CommandSender)player, MessageUtil.success("SpawnProtect setup gestart. Break 1 block met de pickaxe en doe daarna /setspawnprot hoek 1."));
    }

    public boolean isSetupTool(Player player) {
        return this.setupPlayers.contains(player.getUniqueId()) && player.getInventory().getItemInMainHand().getType() == Material.IRON_PICKAXE;
    }

    public void captureBrokenBlock(Player player, Location location) {
        if (!this.setupPlayers.contains(player.getUniqueId())) {
            return;
        }
        this.lastBroken.put(player.getUniqueId(), location.getBlock().getLocation());
        if (!this.pos1.containsKey(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Block geselecteerd. Doe nu \u00a7f/setspawnprot hoek 1\u00a77."));
        } else {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Tegenovergesteld block geselecteerd. Doe nu \u00a7f/setspawnprot hoek 2\u00a77."));
        }
    }

    public void confirmCorner(Player player, int n) {
        if (!this.setupPlayers.contains(player.getUniqueId())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Start eerst met /setspawnprot."));
            return;
        }
        Location location = this.lastBroken.get(player.getUniqueId());
        if (location == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Break eerst een block met de selector-pickaxe."));
            return;
        }
        if (n == 1) {
            this.pos1.put(player.getUniqueId(), location);
            this.lastBroken.remove(player.getUniqueId());
            MessageUtil.send((CommandSender)player, MessageUtil.success("Hoek 1 opgeslagen. Ga nu naar de tegenovergestelde kant, break een block en doe /setspawnprot hoek 2."));
            return;
        }
        if (n != 2) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Gebruik /setspawnprot hoek 1 of /setspawnprot hoek 2."));
            return;
        }
        Location location2 = this.pos1.get(player.getUniqueId());
        if (location2 == null) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Stel eerst hoek 1 in."));
            return;
        }
        if (!location2.getWorld().equals((Object)location.getWorld())) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Hoek 1 en hoek 2 moeten in dezelfde wereld staan."));
            return;
        }
        ConfigurationSection configurationSection = this.data.get().createSection("region");
        LocationUtil.save(configurationSection.createSection("pos1"), location2);
        LocationUtil.save(configurationSection.createSection("pos2"), location);
        this.data.save();
        this.setupPlayers.remove(player.getUniqueId());
        this.lastBroken.remove(player.getUniqueId());
        this.pos1.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.success("Spawn is gemaakt. Selecteer nu wat er beveiligd wordt."));
        MessageUtil.send((CommandSender)player, MessageUtil.normal("Pagina 1/2: beveiliging. Klik steeds op JA of NEE in de chat."));
        this.startWizard(player);
    }

    public void cancelSetup(Player player) {
        this.setupPlayers.remove(player.getUniqueId());
        this.lastBroken.remove(player.getUniqueId());
        this.pos1.remove(player.getUniqueId());
        this.wizardIndex.remove(player.getUniqueId());
        MessageUtil.send((CommandSender)player, MessageUtil.normal("SpawnProtect setup geannuleerd."));
    }

    public void startWizard(Player player) {
        this.wizardIndex.put(player.getUniqueId(), 0);
        this.askCurrentQuestion(player);
    }

    public void answerWizard(Player player, boolean bl) {
        Integer n = this.wizardIndex.get(player.getUniqueId());
        if (n == null || n < 0 || n >= QUESTIONS.size()) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Er is geen actieve SpawnProtect vraag."));
            return;
        }
        Question question = QUESTIONS.get(n);
        if (question.flagQuestion()) {
            this.setAllowed(question.key(), !bl);
        } else {
            switch (question.key()) {
                case "env-day": {
                    if (!bl) break;
                    this.setEnvironment("time", "day");
                    break;
                }
                case "env-night": {
                    if (!bl) break;
                    this.setEnvironment("time", "night");
                    break;
                }
                case "env-clear": {
                    if (!bl) break;
                    this.setEnvironment("weather", "clear");
                    break;
                }
                case "env-rain": {
                    if (!bl) break;
                    this.setEnvironment("weather", "rain");
                    break;
                }
            }
        }
        int n2 = n + 1;
        if (n2 >= QUESTIONS.size()) {
            this.wizardIndex.remove(player.getUniqueId());
            MessageUtil.send((CommandSender)player, MessageUtil.success("SpawnProtect setup compleet. De spawn en alle gekozen beveiligingen zijn opgeslagen."));
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Je kunt later alles aanpassen met /spawnprot flag <flag> <allow|deny> en opnieuw /setspawnprot gebruiken."));
            this.applyEnvironment(player, player.getLocation());
            return;
        }
        this.wizardIndex.put(player.getUniqueId(), n2);
        if (n2 == FLAGS.size()) {
            MessageUtil.send((CommandSender)player, MessageUtil.normal("Pagina 2/2: tijd en weer in de spawn."));
        }
        this.askCurrentQuestion(player);
    }

    private void askCurrentQuestion(Player player) {
        int n = this.wizardIndex.getOrDefault(player.getUniqueId(), -1);
        if (n < 0 || n >= QUESTIONS.size()) {
            return;
        }
        Question question = QUESTIONS.get(n);
        ClickMessageUtil.sendYesNo(player, question.label(), "/setspawnprot ja", "/setspawnprot nee");
    }

    private void setEnvironment(String string, String string2) {
        this.data.get().set("environment." + string, (Object)string2);
        this.data.save();
    }

    public boolean isInside(Location location) {
        Location location2 = LocationUtil.load(this.data.get().getConfigurationSection("region.pos1"));
        Location location3 = LocationUtil.load(this.data.get().getConfigurationSection("region.pos2"));
        if (location2 == null || location3 == null || location == null || location.getWorld() == null || !location.getWorld().equals((Object)location2.getWorld())) {
            return false;
        }
        double d = Math.min(location2.getX(), location3.getX());
        double d2 = Math.max(location2.getX(), location3.getX()) + 1.0;
        double d3 = Math.min(location2.getY(), location3.getY());
        double d4 = Math.max(location2.getY(), location3.getY()) + 1.0;
        double d5 = Math.min(location2.getZ(), location3.getZ());
        double d6 = Math.max(location2.getZ(), location3.getZ()) + 1.0;
        return location.getX() >= d && location.getX() <= d2 && location.getY() >= d3 && location.getY() <= d4 && location.getZ() >= d5 && location.getZ() <= d6;
    }

    public void applyEnvironment(Player player, Location location) {
        if (!this.isInside(location)) {
            player.resetPlayerTime();
            player.resetPlayerWeather();
            return;
        }
        String string = this.data.get().getString("environment.time", "default");
        if ("day".equalsIgnoreCase(string)) {
            player.setPlayerTime(6000L, false);
        } else if ("night".equalsIgnoreCase(string)) {
            player.setPlayerTime(18000L, false);
        } else {
            player.resetPlayerTime();
        }
        String string2 = this.data.get().getString("environment.weather", "default");
        if ("clear".equalsIgnoreCase(string2)) {
            player.setPlayerWeather(WeatherType.CLEAR);
        } else if ("rain".equalsIgnoreCase(string2)) {
            player.setPlayerWeather(WeatherType.DOWNFALL);
        } else {
            player.resetPlayerWeather();
        }
    }

    public boolean allowed(String string) {
        return this.plugin.getConfig().getBoolean("spawn-protection.flags." + string, false);
    }

    public List<String> flags() {
        return FLAGS;
    }

    public void setAllowed(String string, boolean bl) {
        if (!FLAGS.contains(string)) {
            return;
        }
        this.plugin.getConfig().set("spawn-protection.flags." + string, (Object)bl);
        this.plugin.saveConfig();
    }

    public boolean hasBypass(Player player) {
        return player.hasPermission("onzesmp.spawnprot.bypass") || player.hasPermission("spawnprot.bypass") || this.canAdmin(player);
    }

    public String describe() {
        Location location = LocationUtil.load(this.data.get().getConfigurationSection("region.pos1"));
        Location location2 = LocationUtil.load(this.data.get().getConfigurationSection("region.pos2"));
        if (location == null || location2 == null) {
            return "Geen SpawnProtect gebied ingesteld.";
        }
        return "Wereld=" + location.getWorld().getName() + " | hoek1=" + location.getBlockX() + "," + location.getBlockY() + "," + location.getBlockZ() + " | hoek2=" + location2.getBlockX() + "," + location2.getBlockY() + "," + location2.getBlockZ();
    }

    static {
        ArrayList<Question> arrayList = new ArrayList<Question>();
        arrayList.add(new Question("pvp", "PvP beveiligen? JA = blokkeren, NEE = toestaan.", true));
        arrayList.add(new Question("player-damage", "Schade aan spelers beveiligen?", true));
        arrayList.add(new Question("mob-damage", "Schade door/aan mobs beveiligen?", true));
        arrayList.add(new Question("block-break", "Blocks breken beveiligen?", true));
        arrayList.add(new Question("block-place", "Blocks plaatsen beveiligen?", true));
        arrayList.add(new Question("interact", "Algemene interacties beveiligen?", true));
        arrayList.add(new Question("entity-interact", "Entity-interacties beveiligen?", true));
        arrayList.add(new Question("chests", "Chests, barrels en shulkers beveiligen?", true));
        arrayList.add(new Question("doors", "Deuren beveiligen?", true));
        arrayList.add(new Question("trapdoors", "Trapdoors beveiligen?", true));
        arrayList.add(new Question("tnt", "TNT beveiligen?", true));
        arrayList.add(new Question("explosions", "Explosies beveiligen?", true));
        arrayList.add(new Question("fire", "Vuur beveiligen?", true));
        arrayList.add(new Question("mob-spawning", "Mob spawning blokkeren?", true));
        arrayList.add(new Question("mob-griefing", "Mob griefing blokkeren?", true));
        arrayList.add(new Question("item-drop", "Items droppen beveiligen?", true));
        arrayList.add(new Question("item-pickup", "Items oppakken beveiligen?", true));
        arrayList.add(new Question("buckets", "Buckets beveiligen?", true));
        arrayList.add(new Question("projectiles", "Projectiles beveiligen?", true));
        arrayList.add(new Question("ender-pearls", "Ender pearls blokkeren?", true));
        arrayList.add(new Question("armor-stands", "Armor stands beveiligen?", true));
        arrayList.add(new Question("item-frames", "Item frames en paintings beveiligen?", true));
        arrayList.add(new Question("crop-trample", "Crops/farmland beveiligen tegen trappen?", true));
        arrayList.add(new Question("pistons", "Pistons beveiligen?", true));
        arrayList.add(new Question("fluid-flow", "Water/lava flow beveiligen?", true));
        arrayList.add(new Question("block-spread", "Block spread beveiligen?", true));
        arrayList.add(new Question("block-growth", "Block growth beveiligen?", true));
        arrayList.add(new Question("env-day", "Pagina 2/2: altijd DAG in de spawn?", false));
        arrayList.add(new Question("env-night", "Altijd NACHT in de spawn?", false));
        arrayList.add(new Question("env-clear", "Altijd ZON/helder weer in de spawn?", false));
        arrayList.add(new Question("env-rain", "Altijd REGEN in de spawn?", false));
        QUESTIONS = List.copyOf(arrayList);
    }

    private record Question(String key, String label, boolean flagQuestion) {
    }
}

