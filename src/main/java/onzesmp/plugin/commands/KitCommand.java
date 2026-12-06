/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package onzesmp.plugin.commands;

import java.util.Map;
import onzesmp.plugin.OnzeSMP;
import onzesmp.plugin.extra.KitCooldownFix;
import onzesmp.plugin.update.SafeTools195;
import onzesmp.plugin.utils.DataFile;
import onzesmp.plugin.utils.MessageUtil;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class KitCommand
implements CommandExecutor {
    private final OnzeSMP plugin;
    private final DataFile data;

    public KitCommand(OnzeSMP onzeSMP) {
        this.plugin = onzeSMP;
        this.data = new DataFile(onzeSMP, "kits.yml");
    }

    public boolean onCommandOriginal195(CommandSender commandSender, Command command, String string, String[] stringArray) {
        if (!(commandSender instanceof Player)) {
            MessageUtil.send(commandSender, MessageUtil.error("Alleen spelers."));
            return true;
        }
        Player player = (Player)commandSender;
        long l = this.plugin.getConfig().getLong("kit.cooldown-minutes", 10L) * 60000L;
        long l2 = this.data.get().getLong("last." + String.valueOf(player.getUniqueId()), 0L);
        long l3 = l2 + l - KitCooldownFix.nowForKit();
        if (l > 0L && l3 > 0L && !player.hasPermission("onzesmp.kit.bypass")) {
            MessageUtil.send((CommandSender)player, MessageUtil.error("Je kit is over " + this.format(l3 / 1000L) + " weer beschikbaar."));
            return true;
        }
        SafeTools195.armor(player.getInventory(), new ItemStack(Material.IRON_HELMET), "Helmet");
        SafeTools195.armor(player.getInventory(), new ItemStack(Material.IRON_CHESTPLATE), "Chestplate");
        SafeTools195.armor(player.getInventory(), new ItemStack(Material.IRON_LEGGINGS), "Leggings");
        SafeTools195.armor(player.getInventory(), new ItemStack(Material.IRON_BOOTS), "Boots");
        player.getInventory().addItem(new ItemStack[]{this.tool(Material.DIAMOND_PICKAXE, Map.of(Enchantment.EFFICIENCY, 5, Enchantment.FORTUNE, 3, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)), this.tool(Material.IRON_SWORD, Map.of(Enchantment.SHARPNESS, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1, Enchantment.FIRE_ASPECT, 2, Enchantment.SWEEPING_EDGE, 3)), new ItemStack(Material.IRON_AXE), new ItemStack(Material.IRON_SHOVEL), new ItemStack(Material.IRON_HOE)});
        player.getInventory().addItem(new ItemStack[]{new ItemStack(Material.CRAFTING_TABLE), new ItemStack(Material.FURNACE), new ItemStack(Material.WATER_BUCKET), new ItemStack(Material.GOLDEN_CARROT, 16)});
        this.data.get().set("last." + String.valueOf(player.getUniqueId()), (Object)System.currentTimeMillis());
        this.data.save();
        MessageUtil.send((CommandSender)player, MessageUtil.success("Je OnzeSMP starterkit is gegeven!"));
        return true;
    }

    private ItemStack tool(Material material, Map<Enchantment, Integer> map) {
        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();
        for (Map.Entry<Enchantment, Integer> entry : map.entrySet()) {
            itemMeta.addEnchant(entry.getKey(), entry.getValue().intValue(), true);
        }
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private String format(long l) {
        long l2 = (l += 60L) / 3600L;
        long l3 = (l %= 3600L) / 60L;
        return l2 + "u " + l3 + "m";
    }

    public boolean onCommand(CommandSender commandSender, Command command, String string, String[] stringArray) {
        return SafeTools195.kit(this, commandSender, command, string, stringArray);
    }
}

