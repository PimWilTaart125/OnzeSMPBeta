package onzesmp.feature.vouchers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.data.DataMutateResult;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.types.PermissionNode;
import net.luckperms.api.node.types.PrefixNode;
import onzesmp.plugin.update.Theme196;
import onzesmp.plugin.utils.DataFile;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Eén catalogus voor alle vouchers uit de End/algemene crates. De vier cosmetic vouchers worden
 * al door {@code ClaimArenaUpgrade170} ingewisseld; hier worden de overige zes self-service via
 * rechtsklik ingewisseld en kunnen admins vouchers maken met {@code /voucher}.
 */
public final class VoucherSystem implements Listener, CommandExecutor, TabCompleter {

    private static final String P = "§bOnzeSMP §8» §f";
    private static final String TAG = "crate_voucher";
    private static final Set<String> COSMETIC_IDS = Set.of("wings", "trail", "particle", "pet");
    private static final Map<String, Voucher> CATALOG = new LinkedHashMap<>();
    private static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("egg", "dragon_egg"),
            Map.entry("dragon", "dragon_egg"),
            Map.entry("extrahome", "extra_home"),
            Map.entry("endpet", "pet"),
            Map.entry("endwings", "wings"),
            Map.entry("endtrail", "trail"),
            Map.entry("particleeffect", "particle"),
            Map.entry("endtitle", "title"),
            Map.entry("endprefix", "prefix"));

    static {
        String hint = "§7Rechtsklik om in te wisselen.";
        CATALOG.put("dragon_egg", new Voucher("§5§lDragon Egg Voucher", hint));
        CATALOG.put("fly", new Voucher("§b§lFly Voucher", hint));
        CATALOG.put("extra_home", new Voucher("§a§lExtra Home Voucher", hint));
        CATALOG.put("rank", new Voucher("§6§lRank Voucher", hint));
        CATALOG.put("pet", new Voucher("§d§lExclusieve End Pet", "§7Cosmetische voucher."));
        CATALOG.put("wings", new Voucher("§5§lEnd Wings", "§7Cosmetische voucher."));
        CATALOG.put("trail", new Voucher("§5§lEnd Trail", "§7Cosmetische voucher."));
        CATALOG.put("particle", new Voucher("§d§lEnd Particle Effect", "§7Cosmetische voucher."));
        CATALOG.put("title", new Voucher("§5§lExclusieve End Titel", hint));
        CATALOG.put("prefix", new Voucher("§5§lExclusieve End Prefix", hint));
    }

    private static final VoucherSystem INSTANCE = new VoucherSystem();
    private static volatile JavaPlugin plugin;
    private static volatile NamespacedKey voucherKey;
    private static volatile DataFile data;
    private static volatile boolean installed;

    private VoucherSystem() {}

    /** Registreert listener, command en data; idempotent per serverstart. */
    public static synchronized void install(JavaPlugin javaPlugin) {
        if (installed) {
            return;
        }
        installed = true;
        plugin = javaPlugin;
        voucherKey = new NamespacedKey(javaPlugin, TAG);
        data = new DataFile(javaPlugin, "voucher-data.yml");
        javaPlugin.getServer().getPluginManager().registerEvents(INSTANCE, javaPlugin);
        PluginCommand command = javaPlugin.getCommand("voucher");
        if (command != null) {
            command.setExecutor(INSTANCE);
            command.setTabCompleter(INSTANCE);
        } else {
            javaPlugin.getLogger().warning("/voucher staat niet in plugin.yml; het command is niet beschikbaar.");
        }
        javaPlugin.getLogger().info("Vouchers geladen: 10 crate-vouchers, rechtsklik redeem en /voucher.");
    }

    /** Item voor een voucher-id, identiek aan de items die uit crates rollen. */
    public static ItemStack create(String rawId) {
        String id = normalize(rawId);
        Voucher voucher = CATALOG.get(id);
        if (voucher == null || voucherKey == null) {
            return null;
        }
        ItemStack item = new ItemStack(Material.PAPER, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        meta.setDisplayName(voucher.name());
        meta.setLore(Arrays.asList("§8OnzeSMP End Crate", "", voucher.lore(), "§7Voucher-ID: §f" + id));
        meta.getPersistentDataContainer().set(voucherKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    /** Extra home-limiet die iemand via vouchers heeft verzameld. */
    public static int homeBonus(UUID uuid) {
        if (data == null || uuid == null) {
            return 0;
        }
        return Math.max(0, data.get().getInt("home-bonus." + uuid, 0));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onVoucherInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        String id = voucherId(held);
        if (id == null || COSMETIC_IDS.contains(id)) {
            return;
        }
        event.setCancelled(true);
        if (!grant(player, id)) {
            Theme196.send(
                    player,
                    P + "§cInwisselen mislukt. Vraag staff om dit te controleren; je voucher is niet verbruikt.");
            return;
        }
        consume(player, held);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("onzesmp.admin") && !sender.hasPermission("onzesmp.crates.admin")) {
            Theme196.send(sender, P + "§cGeen permissie voor /voucher.");
            return true;
        }
        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            Theme196.send(sender, "§8§m------------- §d§lOnzeSMP Vouchers §8§m-------------");
            for (String id : CATALOG.keySet()) {
                Theme196.send(
                        sender,
                        "§8• §f/voucher " + id + " §8- " + CATALOG.get(id).name());
            }
            Theme196.send(sender, P + "§7Gebruik §f/voucher <id> [speler] [aantal]§7.");
            return true;
        }
        String id = normalize(args[0]);
        if (!CATALOG.containsKey(id)) {
            Theme196.send(sender, P + "§cOnbekend voucher-type. Gebruik §f/voucher list§c.");
            return true;
        }
        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                target = Bukkit.getPlayer(args[1]);
            }
            if (target == null) {
                Theme196.send(sender, P + "§cSpeler niet online.");
                return true;
            }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            Theme196.send(sender, P + "§cGebruik vanaf de console: §f/voucher <id> <speler> [aantal]§c.");
            return true;
        }
        int amount = 1;
        if (args.length >= 3) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[2])));
            } catch (NumberFormatException ignored) {
                Theme196.send(sender, P + "§cOngeldig aantal; 1 gebruikt.");
            }
        }
        ItemStack item = create(id);
        if (item == null) {
            Theme196.send(sender, P + "§cVoucher kon niet worden gemaakt.");
            return true;
        }
        item.setAmount(amount);
        give(target, item);
        Theme196.send(
                sender,
                P + "§a✓ §f" + amount + "x " + CATALOG.get(id).name() + " §fgegeven aan §d" + target.getName() + "§f.");
        if (!sender.equals(target)) {
            Theme196.send(
                    target,
                    P + "§aJe hebt §f" + amount + "x " + CATALOG.get(id).name()
                            + " §aontvangen. Rechtsklik om in te wisselen.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("onzesmp.admin") && !sender.hasPermission("onzesmp.crates.admin")) {
            return List.of();
        }
        if (args.length == 1) {
            List<String> options = new ArrayList<>(CATALOG.keySet());
            options.add("list");
            return filter(options, args[0]);
        }
        if (args.length == 2) {
            List<String> names = new ArrayList<>();
            Bukkit.getOnlinePlayers().forEach(player -> names.add(player.getName()));
            return filter(names, args[1]);
        }
        if (args.length == 3) {
            return filter(List.of("1", "2", "3", "5", "10", "16", "32", "64"), args[2]);
        }
        return List.of();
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
        if (raw == null) {
            return "";
        }
        String id = raw.toLowerCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        return ALIASES.getOrDefault(id, id);
    }

    private static String voucherId(ItemStack item) {
        if (item == null || voucherKey == null) {
            return null;
        }
        try {
            ItemMeta meta = item.getItemMeta();
            if (meta == null) {
                return null;
            }
            String id = meta.getPersistentDataContainer().get(voucherKey, PersistentDataType.STRING);
            return id == null ? null : id.toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Past de beloning toe; geeft false door als niets is veranderd (voucher blijft dan in hand). */
    private static boolean grant(Player player, String id) {
        UUID uuid = player.getUniqueId();
        switch (id) {
            case "dragon_egg" -> {
                give(player, new ItemStack(Material.DRAGON_EGG, 1));
                Theme196.send(player, P + "§aDragon Egg Voucher ingewisseld: §f1 Dragon Egg §aontvangen!");
                return true;
            }
            case "fly" -> {
                if (!grantNode(
                        player, PermissionNode.builder("onzesmp.staff.fly").build())) {
                    return false;
                }
                player.setAllowFlight(true);
                Theme196.send(player, P + "§aFly-voucher ingewisseld: je mag nu vliegen §8(onzesmp.staff.fly)§a.");
                return true;
            }
            case "extra_home" -> {
                if (data == null) {
                    return false;
                }
                int bonus = homeBonus(uuid) + 1;
                try {
                    data.get().set("home-bonus." + uuid, bonus);
                    data.save();
                } catch (Throwable throwable) {
                    if (plugin != null) {
                        plugin.getLogger().warning("Kon extra home-voucher niet opslaan: " + throwable.getMessage());
                    }
                    return false;
                }
                Theme196.send(
                        player, P + "§aExtra Home-voucher ingewisseld: §f+1 home §a(huidige bonus: " + bonus + ").");
                return true;
            }
            case "rank" -> {
                if (!grantNode(
                        player, PermissionNode.builder("onzesmp.rank.taksi").build())) {
                    return false;
                }
                Theme196.send(player, P + "§aRank-voucher ingewisseld: §fTaksi-rank §aontgrendeld.");
                return true;
            }
            case "title" -> {
                if (!grantNode(
                        player,
                        PrefixNode.builder()
                                .prefix("&5✦ End Titel ✦")
                                .priority(50)
                                .build())) {
                    return false;
                }
                Theme196.send(player, P + "§aTitel-voucher ingewisseld: §f✦ End Titel ✦ §a staat nu in je naam/chat.");
                return true;
            }
            case "prefix" -> {
                if (!grantNode(
                        player,
                        PrefixNode.builder()
                                .prefix("&8[&d&lEND&r&8] &f")
                                .priority(100)
                                .build())) {
                    return false;
                }
                Theme196.send(player, P + "§aPrefix-voucher ingewisseld: §f[END] §a staat nu in je naam/chat.");
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /** Schrijft een permanent LuckPerms-node weg; faalt netjes als LuckPerms ontbreekt. */
    private static boolean grantNode(Player player, Node node) {
        try {
            LuckPerms api = luckPerms();
            if (api == null) {
                return false;
            }
            User user = api.getUserManager().getUser(player.getUniqueId());
            if (user == null) {
                return false;
            }
            DataMutateResult result = user.data().add(node);
            if (result != DataMutateResult.SUCCESS && result != DataMutateResult.FAIL_ALREADY_HAS) {
                return false;
            }
            api.getUserManager().saveUser(user).exceptionally(throwable -> {
                if (plugin != null) {
                    plugin.getLogger()
                            .warning("Kon voucher-permissie niet opslaan voor " + player.getName() + ": "
                                    + throwable.getMessage());
                }
                return null;
            });
            return true;
        } catch (Throwable throwable) {
            if (plugin != null) {
                plugin.getLogger()
                        .warning("Voucher-permissie fout: "
                                + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
            }
            return false;
        }
    }

    private static LuckPerms luckPerms() {
        RegisteredServiceProvider<LuckPerms> registration =
                Bukkit.getServicesManager().getRegistration(LuckPerms.class);
        return registration == null ? null : registration.getProvider();
    }

    private static void give(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }

    private static void consume(Player player, ItemStack held) {
        if (held.getAmount() > 1) {
            held.setAmount(held.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
    }

    private record Voucher(String name, String lore) {}
}
