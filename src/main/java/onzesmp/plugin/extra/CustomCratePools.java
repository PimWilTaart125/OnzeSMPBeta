/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class CustomCratePools {
    private static final Constructor<?> REWARD_CONSTRUCTOR;

    private CustomCratePools() {
    }

    public static List<Object> pool(String string) {
        String string2;
        switch (string2 = string == null ? "" : string.toLowerCase(Locale.ROOT)) {
            case "daily": {
                return CustomCratePools.daily();
            }
            case "common": {
                return CustomCratePools.common();
            }
            case "rare": {
                return CustomCratePools.rare();
            }
            case "epic": {
                return CustomCratePools.epic();
            }
            case "weekly": {
                return CustomCratePools.weekly();
            }
            case "end": {
                return CustomCratePools.end();
            }
        }
        return List.of(CustomCratePools.item("16 Iron Ingots", "IRON_INGOT", 16), CustomCratePools.money("\u20ac2.500", 2500.0), CustomCratePools.gems("10 Gems", 10L));
    }

    private static List<Object> daily() {
        return CustomCratePools.rewards(CustomCratePools.item("24 Iron Ingots", "IRON_INGOT", 24), CustomCratePools.item("Daily Iron Sword", "IRON_SWORD", 1), CustomCratePools.item("Daily Iron Pickaxe", "IRON_PICKAXE", 1), CustomCratePools.item("Daily Iron Axe", "IRON_AXE", 1), CustomCratePools.item("Daily Iron Helmet", "IRON_HELMET", 1), CustomCratePools.item("Daily Iron Boots", "IRON_BOOTS", 1), CustomCratePools.item("16 Gold Ingots", "GOLD_INGOT", 16), CustomCratePools.item("32 Coal", "COAL", 32), CustomCratePools.item("32 Redstone", "REDSTONE", 32), CustomCratePools.item("24 Lapis Lazuli", "LAPIS_LAZULI", 24), CustomCratePools.item("32 Oak Logs", "OAK_LOG", 32), CustomCratePools.item("2 Diamonds", "DIAMOND", 2), CustomCratePools.item("16 XP Bottles", "EXPERIENCE_BOTTLE", 16), CustomCratePools.money("\u20ac3.500", 3500.0), CustomCratePools.gems("15 Gems", 15L));
    }

    private static List<Object> common() {
        return CustomCratePools.rewards(CustomCratePools.item("64 Iron Ingots", "IRON_INGOT", 64), CustomCratePools.item("32 Gold Ingots", "GOLD_INGOT", 32), CustomCratePools.item("64 Redstone", "REDSTONE", 64), CustomCratePools.item("64 Oak Logs", "OAK_LOG", 64), CustomCratePools.item("Iron Sword", "IRON_SWORD", 1), CustomCratePools.item("Iron Pickaxe", "IRON_PICKAXE", 1), CustomCratePools.item("Iron Chestplate", "IRON_CHESTPLATE", 1), CustomCratePools.item("Iron Leggings", "IRON_LEGGINGS", 1), CustomCratePools.item("8 Diamonds", "DIAMOND", 8), CustomCratePools.item("2 Golden Apples", "GOLDEN_APPLE", 2), CustomCratePools.item("32 XP Bottles", "EXPERIENCE_BOTTLE", 32), CustomCratePools.money("\u20ac7.500", 7500.0), CustomCratePools.gems("35 Gems", 35L));
    }

    private static List<Object> rare() {
        return CustomCratePools.rewards(CustomCratePools.item("Rare Iron Sword", "IRON_SWORD", 1), CustomCratePools.item("Rare Iron Pickaxe", "IRON_PICKAXE", 1), CustomCratePools.item("Rare Iron Axe", "IRON_AXE", 1), CustomCratePools.item("Rare Iron Helmet", "IRON_HELMET", 1), CustomCratePools.item("Rare Iron Chestplate", "IRON_CHESTPLATE", 1), CustomCratePools.item("Rare Iron Leggings", "IRON_LEGGINGS", 1), CustomCratePools.item("Rare Iron Boots", "IRON_BOOTS", 1), CustomCratePools.item("64 Iron Ingots", "IRON_INGOT", 64), CustomCratePools.item("48 Gold Ingots", "GOLD_INGOT", 48), CustomCratePools.item("12 Diamonds", "DIAMOND", 12), CustomCratePools.item("48 Emeralds", "EMERALD", 48), CustomCratePools.item("2 Golden Apples", "GOLDEN_APPLE", 2), CustomCratePools.item("4 Shulker Shells", "SHULKER_SHELL", 4), CustomCratePools.item("48 XP Bottles", "EXPERIENCE_BOTTLE", 48), CustomCratePools.money("\u20ac12.500", 12500.0), CustomCratePools.gems("60 Gems", 60L));
    }

    private static List<Object> epic() {
        return CustomCratePools.rewards(CustomCratePools.item("Epic Diamond Sword", "DIAMOND_SWORD", 1), CustomCratePools.item("Epic Diamond Pickaxe", "DIAMOND_PICKAXE", 1), CustomCratePools.item("Epic Diamond Axe", "DIAMOND_AXE", 1), CustomCratePools.item("Epic Diamond Shovel", "DIAMOND_SHOVEL", 1), CustomCratePools.item("Epic Diamond Helmet", "DIAMOND_HELMET", 1), CustomCratePools.item("Epic Diamond Chestplate", "DIAMOND_CHESTPLATE", 1), CustomCratePools.item("Epic Diamond Leggings", "DIAMOND_LEGGINGS", 1), CustomCratePools.item("Epic Diamond Boots", "DIAMOND_BOOTS", 1), CustomCratePools.item("24 Diamonds", "DIAMOND", 24), CustomCratePools.item("64 Emeralds", "EMERALD", 64), CustomCratePools.item("4 Ancient Debris", "ANCIENT_DEBRIS", 4), CustomCratePools.item("Totem of Undying", "TOTEM_OF_UNDYING", 1), CustomCratePools.item("Enchanted Golden Apple", "ENCHANTED_GOLDEN_APPLE", 1), CustomCratePools.item("8 Shulker Shells", "SHULKER_SHELL", 8), CustomCratePools.item("64 XP Bottles", "EXPERIENCE_BOTTLE", 64), CustomCratePools.money("\u20ac25.000", 25000.0), CustomCratePools.gems("110 Gems", 110L));
    }

    private static List<Object> weekly() {
        return CustomCratePools.rewards(CustomCratePools.item("Weekly Netherite Sword", "NETHERITE_SWORD", 1), CustomCratePools.item("Weekly Netherite Pickaxe", "NETHERITE_PICKAXE", 1), CustomCratePools.item("Weekly Netherite Axe", "NETHERITE_AXE", 1), CustomCratePools.item("Weekly Diamond Chestplate", "DIAMOND_CHESTPLATE", 1), CustomCratePools.item("Weekly Diamond Leggings", "DIAMOND_LEGGINGS", 1), CustomCratePools.item("Weekly Diamond Boots", "DIAMOND_BOOTS", 1), CustomCratePools.item("1 Netherite Ingot", "NETHERITE_INGOT", 1), CustomCratePools.item("Netherite Upgrade Template", "NETHERITE_UPGRADE_SMITHING_TEMPLATE", 1), CustomCratePools.item("32 Diamonds", "DIAMOND", 32), CustomCratePools.item("8 Ancient Debris", "ANCIENT_DEBRIS", 8), CustomCratePools.item("6 Netherite Scrap", "NETHERITE_SCRAP", 6), CustomCratePools.item("Totem of Undying", "TOTEM_OF_UNDYING", 1), CustomCratePools.item("2 Enchanted Golden Apples", "ENCHANTED_GOLDEN_APPLE", 2), CustomCratePools.item("12 Shulker Shells", "SHULKER_SHELL", 12), CustomCratePools.item("64 Emeralds", "EMERALD", 64), CustomCratePools.item("64 XP Bottles", "EXPERIENCE_BOTTLE", 64), CustomCratePools.money("\u20ac40.000", 40000.0), CustomCratePools.gems("175 Gems", 175L));
    }

    private static List<Object> end() {
        return CustomCratePools.rewards(CustomCratePools.endItem("End Sword", "NETHERITE_SWORD", "sword"), CustomCratePools.endItem("End Pickaxe", "NETHERITE_PICKAXE", "pickaxe"), CustomCratePools.endItem("End Bow", "BOW", "bow"), CustomCratePools.endItem("End Helmet", "NETHERITE_HELMET", "helmet"), CustomCratePools.endItem("End Chestplate", "NETHERITE_CHESTPLATE", "chestplate"), CustomCratePools.endItem("End Leggings", "NETHERITE_LEGGINGS", "leggings"), CustomCratePools.endItem("End Boots", "NETHERITE_BOOTS", "boots"), CustomCratePools.item("Netherite Sword", "NETHERITE_SWORD", 1), CustomCratePools.item("Netherite Pickaxe", "NETHERITE_PICKAXE", 1), CustomCratePools.item("Netherite Chestplate", "NETHERITE_CHESTPLATE", 1), CustomCratePools.item("Netherite Leggings", "NETHERITE_LEGGINGS", 1), CustomCratePools.item("Totem of Undying", "TOTEM_OF_UNDYING", 1), CustomCratePools.item("2 Enchanted Golden Apples", "ENCHANTED_GOLDEN_APPLE", 2), CustomCratePools.money("\u20ac100.000", 100000.0), CustomCratePools.gems("300 Gems", 300L));
    }

    private static List<Object> rewards(Object ... objectArray) {
        ArrayList<Object> arrayList = new ArrayList<Object>(objectArray.length);
        for (Object object : objectArray) {
            if (object == null) continue;
            arrayList.add(object);
        }
        return arrayList;
    }

    private static Object item(String string, String string2, int n) {
        return CustomCratePools.reward(string, string2, n, 0.0, 0L, null);
    }

    private static Object money(String string, double d) {
        return CustomCratePools.reward(string, "GOLD_INGOT", 1, d, 0L, null);
    }

    private static Object gems(String string, long l) {
        return CustomCratePools.reward(string, "AMETHYST_SHARD", 1, 0.0, l, null);
    }

    private static Object endItem(String string, String string2, String string3) {
        return CustomCratePools.reward(string, string2, 1, 0.0, 0L, string3);
    }

    private static Object reward(String string, String string2, int n, double d, long l, String string3) {
        try {
            return REWARD_CONSTRUCTOR.newInstance(string, string2, n, d, l, string3);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new IllegalStateException("Kon crate reward niet maken: " + string, reflectiveOperationException);
        }
    }

    static {
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.extra.ChoiceCrateSystem148$Reward");
            REWARD_CONSTRUCTOR = clazz.getDeclaredConstructor(String.class, String.class, Integer.TYPE, Double.TYPE, Long.TYPE, String.class);
            REWARD_CONSTRUCTOR.setAccessible(true);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            throw new ExceptionInInitializerError(reflectiveOperationException);
        }
    }
}

