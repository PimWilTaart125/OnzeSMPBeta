package onzesmp.feature.tags;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.SuffixNode;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Category-based tags without a custom resource pack. The old per-tag selection is replaced by one
 * category choice; rarity and tag follow automatically from progress.
 */
public final class TagSystem implements CommandExecutor, TabCompleter, Listener {

    private static final String P = "§bOnzeSMP §8» §f";
    private static final int SUFFIX_PRIORITY = 100;
    private static final int[] CONTENT_SLOTS = {
        10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43
    };

    private enum Category {
        PLAYTIME("playtime", "Playtime", "⌚", Material.CLOCK, "play"),
        PVP("pvp", "PvP Kills", "⚔", Material.DIAMOND_SWORD, "pkills"),
        MOBS("mobs", "Mob Kills", "☠", Material.SKELETON_SKULL, "mkills"),
        RAIDS("raids", "Raids", "⚑", Material.OMINOUS_BOTTLE, "raids"),
        FISHING("fishing", "Fishing", "⚓", Material.FISHING_ROD, "fish"),
        BREEDING("breeding", "Breeding", "♣", Material.WHEAT, "breed"),
        JUMPING("jumping", "Jumping", "⇧", Material.RABBIT_FOOT, "jump"),
        WALKING("walking", "Walking", "➤", Material.LEATHER_BOOTS, "walk"),
        SPRINTING("sprinting", "Sprinting", "≫", Material.SUGAR, "sprint"),
        SWIMMING("swimming", "Swimming", "≈", Material.HEART_OF_THE_SEA, "swim"),
        TRADING("trading", "Trading", "⇄", Material.EMERALD, "trade"),
        MONEY("money", "Money", "◈", Material.GOLD_INGOT, "money"),
        GEMS("gems", "Gems", "◆", Material.AMETHYST_SHARD, "gems"),
        CLAIMS("claims", "Claims", "⌂", Material.GOLDEN_SHOVEL, "claims"),
        CHAT("chat", "Chat", "✉", Material.PAPER, "messages"),
        STAFF("staff", "Staff", "♛", Material.NETHER_STAR, "perm:", "group:", "rank:", "staff");

        private final String id;
        private final String label;
        private final String icon;
        private final Material material;
        private final String[] types;

        Category(String id, String label, String icon, Material material, String... types) {
            this.id = id;
            this.label = label;
            this.icon = icon;
            this.material = material;
            this.types = types;
        }

        boolean matches(String type) {
            for (String candidate : types) {
                if (candidate.endsWith(":") ? type.startsWith(candidate) : type.equals(candidate)) {
                    return true;
                }
            }
            return false;
        }
    }

    private enum Tier {
        COMMON("&7"),
        UNCOMMON("&a"),
        RARE("&1"),
        EPIC("&5"),
        LEGENDARY("&b"),
        MYTHIC("&c"),
        UNIQUE("&6");

        private final String color;

        Tier(String color) {
            this.color = color;
        }
    }

    private record TagEntry(String id, String label, long value, String requirement) {}

    private static final Map<String, Category> CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, List<TagEntry>> CATALOG = new LinkedHashMap<>();
    private static final Map<String, Tier> TIERS = new HashMap<>();
    private static final Map<String, Integer> RANK_SENIORITY = Map.of(
            "creator", 0,
            "trial_helper", 1,
            "helper", 2,
            "mod", 3,
            "hoofd_mod", 4,
            "trial_admin", 5,
            "admin", 6,
            "hoofd_admin", 7,
            "developer", 8,
            "owner", 9);
    private static final Map<String, Object> TAG_OBJECTS = new HashMap<>();
    private static final Map<UUID, String> SELECTED = new ConcurrentHashMap<>();
    private static final TagSystem INSTANCE = new TagSystem();
    private static volatile JavaPlugin plugin;
    private static volatile DataFile data;
    private static volatile Class<?> tagClass;
    private static volatile Method unlockedMethod;
    private static volatile boolean installed;

    static {
        for (Category category : Category.values()) {
            CATEGORIES.put(category.id, category);
        }
    }

    private TagSystem() {}

    /** Registreert command, GUI-listener en de periodieke suffix-refresh. */
    public static synchronized void install(JavaPlugin javaPlugin) {
        if (installed) {
            return;
        }
        installed = true;
        plugin = javaPlugin;
        data = new DataFile(javaPlugin, "tag-categories.yml");
        for (String key : data.get().getKeys(false)) {
            if (!key.startsWith("category.")) {
                continue;
            }
            String id = data.get().getString(key);
            if (id == null || !CATEGORIES.containsKey(id)) {
                continue;
            }
            try {
                SELECTED.put(UUID.fromString(key.substring("category.".length())), id);
            } catch (IllegalArgumentException ignored) {
                // geen geldige UUID: oude/slechte sleutel overslaan
            }
        }
        try {
            loadCatalog();
        } catch (Throwable throwable) {
            javaPlugin.getLogger().warning("Tag-catalogus kon niet worden geladen: " + throwable.getMessage());
        }
        javaPlugin.getServer().getPluginManager().registerEvents(INSTANCE, javaPlugin);
        PluginCommand command = javaPlugin.getCommand("tags");
        if (command != null) {
            command.setExecutor(INSTANCE);
            command.setTabCompleter(INSTANCE);
        }
        javaPlugin
                .getServer()
                .getScheduler()
                .runTaskTimer(javaPlugin, () -> Bukkit.getOnlinePlayers().forEach(TagSystem::applySuffix), 60L, 600L);
        javaPlugin
                .getLogger()
                .info("Tags geladen: " + CATEGORIES.size() + " categorieën, " + TAG_OBJECTS.size()
                        + " tags, LuckPerms suffix 100.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            Theme196.send(sender, P + "§cAlleen spelers kunnen tags kiezen.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("gui")) {
            openGui(player);
            return true;
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (sub.equals("off") || sub.equals("uit")) {
            select(player, null);
            Theme196.send(player, P + "§7Geen tagcategorie meer actief.");
            return true;
        }
        if (sub.equals("list") || sub.equals("lijst")) {
            showList(player);
            return true;
        }
        if (sub.equals("info") && args.length >= 2) {
            showInfo(player, CATEGORIES.get(normalize(args[1])));
            return true;
        }
        Category category = CATEGORIES.get(normalize(sub));
        if (category == null) {
            Theme196.send(player, P + "§cOnbekende categorie. Gebruik §f/tags list§c.");
            return true;
        }
        select(player, category.id);
        TagEntry current = highestUnlocked(category, player);
        if (current == null) {
            Theme196.send(
                    player,
                    P + "§e" + category.icon + " " + category.label + " §7geselecteerd; nog geen tag unlocked.");
        } else {
            Theme196.send(
                    player, P + "§a" + category.icon + " " + category.label + " §7» " + displayFor(category, current));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 1) {
            List<String> options = new ArrayList<>(CATEGORIES.keySet());
            options.addAll(List.of("gui", "list", "off", "info"));
            return filter(options, args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("info")) {
            return filter(new ArrayList<>(CATEGORIES.keySet()), args[1]);
        }
        return List.of();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        applySuffix(event.getPlayer());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof Holder) || !(event.getWhoClicked() instanceof Player)) {
            return;
        }
        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();
        if (slot == 49) {
            select(player, null);
            Theme196.send(player, P + "§7Tag verwijderd.");
            reopen(player);
            return;
        }
        for (int i = 0; i < CONTENT_SLOTS.length; i++) {
            if (CONTENT_SLOTS[i] != slot) {
                continue;
            }
            Category category = Category.values()[i];
            select(player, category.id);
            TagEntry current = highestUnlocked(category, player);
            Theme196.send(
                    player,
                    P + "§a" + category.icon + " " + category.label + " §7» "
                            + (current == null ? "nog geen tag unlocked." : displayFor(category, current)));
            reopen(player);
            return;
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof Holder) {
            event.setCancelled(true);
        }
    }

    private static void reopen(Player player) {
        if (plugin != null) {
            plugin.getServer().getScheduler().runTask(plugin, () -> openGui(player));
        }
    }

    private static void openGui(Player player) {
        Inventory inventory = Bukkit.createInventory(new Holder(), 54, "§b§lOnzeSMP §8• §fTags");
        for (int slot :
                new int[] {0, 1, 2, 3, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 50, 51, 52, 53}) {
            inventory.setItem(slot, item(Material.CYAN_STAINED_GLASS_PANE, "§8", List.of()));
        }
        String active = SELECTED.get(player.getUniqueId());
        int unlocked = 0;
        for (Category category : Category.values()) {
            if (highestUnlocked(category, player) != null) {
                unlocked++;
            }
        }
        inventory.setItem(
                4,
                item(
                        Material.NETHER_STAR,
                        "§b§lOnzeSMP §fTags",
                        List.of(
                                "§7Kies één categorie; de hoogste",
                                "§7unlocked tag wordt automatisch gebruikt.",
                                "",
                                "§7Actief: " + (active == null ? "§8geen" : "§f" + CATEGORIES.get(active).label),
                                "§7Categorieën beschikbaar: §f" + unlocked + "§8/§f" + CATEGORIES.size())));
        for (int i = 0; i < Category.values().length && i < CONTENT_SLOTS.length; i++) {
            Category category = Category.values()[i];
            TagEntry current = highestUnlocked(category, player);
            List<String> lore = new ArrayList<>();
            lore.add(current == null ? "§cNog geen tag unlocked" : "§a" + displayFor(category, current));
            lore.add("");
            lore.add(category.id.equals(active) ? "§a✔ ACTIEF" : "§e➜ Klik om te selecteren");
            lore.add("§8ID: " + category.id);
            inventory.setItem(CONTENT_SLOTS[i], item(category.material, category.icon + " §f" + category.label, lore));
        }
        inventory.setItem(
                49,
                item(
                        Material.NAME_TAG,
                        "§7§lGeen tag",
                        List.of("§7Verwijder je actieve tag.", "§e➜ Klik om te resetten")));
        player.openInventory(inventory);
    }

    private static void showList(Player player) {
        Theme196.send(player, "§8§m------------ §d§lOnzeSMP Tags §8§m------------");
        String active = SELECTED.get(player.getUniqueId());
        for (Category category : Category.values()) {
            TagEntry current = highestUnlocked(category, player);
            Theme196.send(
                    player,
                    (category.id.equals(active) ? "§a✔ " : "§8• ")
                            + category.icon
                            + " §f"
                            + category.id
                            + " §8- "
                            + (current == null ? "§cgeen tag" : displayFor(category, current)));
        }
        Theme196.send(player, P + "§7Gebruik §f/tags <categorie>§7 of §f/tags gui§7.");
    }

    private static void showInfo(Player player, Category category) {
        if (category == null) {
            Theme196.send(player, P + "§cOnbekende categorie. Gebruik §f/tags list§c.");
            return;
        }
        List<TagEntry> tags = CATALOG.getOrDefault(category.id, List.of());
        TagEntry current = highestUnlocked(category, player);
        Theme196.send(player, "§8§m------------ " + category.icon + " §d§l" + category.label + " §8§m------------");
        Theme196.send(player, P + "§7Actief: " + (current == null ? "§cgeen" : displayFor(category, current)));
        TagEntry next = null;
        for (TagEntry tag : tags) {
            if (!isUnlocked(tag.id, player)) {
                next = tag;
                break;
            }
        }
        if (next == null) {
            Theme196.send(player, P + "§aJe hebt alle tags in deze categorie unlocked.");
        } else {
            Tier tier = TIERS.get(category.id + "." + next.id());
            Theme196.send(
                    player,
                    P + "§7Volgende: " + (tier == null ? "" : tier.color) + "[" + next.label() + "] §8- "
                            + next.requirement());
        }
    }

    private static void select(Player player, String categoryId) {
        UUID uuid = player.getUniqueId();
        if (categoryId == null) {
            SELECTED.remove(uuid);
            data.get().set("category." + uuid, null);
        } else {
            SELECTED.put(uuid, categoryId);
            data.get().set("category." + uuid, categoryId);
        }
        try {
            data.save();
        } catch (Throwable throwable) {
            plugin.getLogger().warning("Kon tagcategorie opslaan: " + throwable.getMessage());
        }
        applySuffix(player);
    }

    private static void applySuffix(Player player) {
        String desired = null;
        String categoryId = SELECTED.get(player.getUniqueId());
        Category category = categoryId == null ? null : CATEGORIES.get(categoryId);
        if (category != null) {
            TagEntry current = highestUnlocked(category, player);
            if (current != null) {
                desired = suffixFor(category, current);
            }
        }
        try {
            LuckPerms api = luckPerms();
            if (api == null) {
                return;
            }
            User user = api.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return;
            }
            List<SuffixNode> managed = new ArrayList<>();
            for (SuffixNode node : user.getNodes(NodeType.SUFFIX)) {
                if (node.getPriority() == SUFFIX_PRIORITY && node.getContexts().isEmpty()) {
                    managed.add(node);
                }
            }
            if (managed.size() == 1 && Objects.equals(managed.get(0).getMetaValue(), desired)) {
                return;
            }
            boolean changed = false;
            for (SuffixNode node : managed) {
                changed |= user.data().remove(node).wasSuccessful();
            }
            if (desired != null) {
                changed |= user.data()
                        .add(SuffixNode.builder()
                                .suffix(desired)
                                .priority(SUFFIX_PRIORITY)
                                .build())
                        .wasSuccessful();
            }
            if (changed) {
                api.getUserManager().saveUser(user).exceptionally(throwable -> {
                    plugin.getLogger().warning("Kon tagsuffix opslaan: " + throwable.getMessage());
                    return null;
                });
            }
        } catch (Throwable throwable) {
            plugin.getLogger()
                    .warning("Tagsuffix fout: " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
        }
    }

    /** Alleen het gekleurde icoon: dit is de LuckPerms-suffix voor TAB én chat. */
    private static String suffixFor(Category category, TagEntry tag) {
        return tierForTag(category, tag).color + category.icon;
    }

    /** Uitgebreide weergave voor GUI en command-uitvoer. */
    private static String displayFor(Category category, TagEntry tag) {
        return tierForTag(category, tag).color + category.icon + " [" + tag.label() + "]";
    }

    private static Tier tierForTag(Category category, TagEntry tag) {
        Tier tier = TIERS.get(category.id + "." + tag.id());
        return tier == null ? Tier.COMMON : tier;
    }

    private static TagEntry highestUnlocked(Category category, Player player) {
        List<TagEntry> tags = CATALOG.get(category.id);
        if (tags == null) {
            return null;
        }
        for (int i = tags.size() - 1; i >= 0; i--) {
            if (isUnlocked(tags.get(i).id(), player)) {
                return tags.get(i);
            }
        }
        return null;
    }

    private static boolean isUnlocked(String tagId, Player player) {
        Object tag = TAG_OBJECTS.get(tagId);
        if (tag == null) {
            return false;
        }
        try {
            if (unlockedMethod == null || tagClass == null) {
                return false;
            }
            return Boolean.TRUE.equals(unlockedMethod.invoke(null, tag, player));
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Leest de bestaande tagdefinities en groepeert ze per categorie; al het gedrag blijft gelijk. */
    private static void loadCatalog() throws Throwable {
        Class<?> owner = Class.forName("onzesmp.plugin.extra.SurvivalPlus148");
        tagClass = Class.forName("onzesmp.plugin.extra.SurvivalPlus148$Tag");
        Method unlock = owner.getDeclaredMethod("unlocked", tagClass, Object.class);
        unlock.setAccessible(true);
        unlockedMethod = unlock;
        Field field = owner.getDeclaredField("TAGS");
        field.setAccessible(true);
        Map<?, ?> tags = (Map<?, ?>) field.get(null);
        Method id = accessor(tagClass, "id");
        Method label = accessor(tagClass, "label");
        Method value = accessor(tagClass, "value");
        Method type = accessor(tagClass, "type");
        Method requirement = accessor(tagClass, "requirement");
        for (Object tag : tags.values()) {
            String tagId = (String) id.invoke(tag);
            String tagType = (String) type.invoke(tag);
            if ("always".equals(tagType)) {
                continue;
            }
            Category category = null;
            for (Category candidate : Category.values()) {
                if (candidate.matches(tagType)) {
                    category = candidate;
                    break;
                }
            }
            if (category == null) {
                continue;
            }
            TAG_OBJECTS.put(tagId, tag);
            CATALOG.computeIfAbsent(category.id, key -> new ArrayList<>())
                    .add(new TagEntry(
                            tagId,
                            cleanLabel((String) label.invoke(tag)),
                            ((Number) value.invoke(tag)).longValue(),
                            (String) requirement.invoke(tag)));
        }
        for (Map.Entry<String, List<TagEntry>> entry : CATALOG.entrySet()) {
            if (entry.getKey().equals("staff")) {
                entry.getValue()
                        .sort(Comparator.comparingInt((TagEntry tag) -> RANK_SENIORITY.getOrDefault(tag.id(), 0))
                                .thenComparing(TagEntry::id));
            } else {
                entry.getValue().sort(Comparator.comparingLong(TagEntry::value).thenComparing(TagEntry::id));
            }
            List<TagEntry> tagsInCategory = entry.getValue();
            for (int i = 0; i < tagsInCategory.size(); i++) {
                TIERS.put(entry.getKey() + "." + tagsInCategory.get(i).id(), tierFor(i, tagsInCategory.size()));
            }
        }
    }

    /** Verwijdert het icoon dat de oude BadgeTagsPatch al in labels zette. */
    private static String cleanLabel(String label) {
        String cleaned = label == null ? "" : label.trim();
        int index = 0;
        while (index < cleaned.length() && !Character.isLetterOrDigit(cleaned.charAt(index))) {
            index++;
        }
        if (index > 0) {
            cleaned = cleaned.substring(index).trim();
        }
        return cleaned.isEmpty() ? (label == null ? "" : label) : cleaned;
    }

    private static Method accessor(Class<?> tagClass, String name) throws Exception {
        Method method = tagClass.getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    private static Tier tierFor(int index, int size) {
        if (size <= 1) {
            return Tier.COMMON;
        }
        if (index == size - 1) {
            return Tier.UNIQUE;
        }
        double position = (double) index / (size - 2);
        if (position < 0.40) {
            return Tier.COMMON;
        }
        if (position < 0.60) {
            return Tier.UNCOMMON;
        }
        if (position < 0.75) {
            return Tier.RARE;
        }
        if (position < 0.85) {
            return Tier.EPIC;
        }
        if (position < 0.93) {
            return Tier.LEGENDARY;
        }
        return Tier.MYTHIC;
    }

    private static LuckPerms luckPerms() {
        RegisteredServiceProvider<LuckPerms> registration =
                Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        return registration == null ? null : registration.getProvider();
    }

    private static ItemStack item(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private static List<String> filter(List<String> values, String prefix) {
        String needle = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(needle)) {
                result.add(value);
            }
        }
        return result;
    }

    private static String normalize(String raw) {
        return raw == null ? "" : raw.toLowerCase(Locale.ROOT).replace(' ', '_');
    }

    /** Eigen holder, zodat de oude Tag GUI-guards deze GUI niet aanraken. */
    public static final class Holder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }
    }
}
