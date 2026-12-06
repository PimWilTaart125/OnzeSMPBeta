/*
 * Decompiled with CFR 0.152.
 */
package onzesmp.plugin.extra;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import onzesmp.plugin.extra.PremiumShop135$Entry;
import onzesmp.plugin.extra.ShopSecurity154;
import onzesmp.plugin.update.CreatorAccess;
import onzesmp.plugin.update.Theme196;

public final class PremiumShop135 {
    private static final String P = "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77";
    private static final String MAIN_TITLE = "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fPremium Shop";
    private static final Map<String, Category> CATS = new LinkedHashMap<String, Category>();
    private static final Map<String, Category> SEARCH = new ConcurrentHashMap<String, Category>();
    private static final Map<String, View> VIEWS = new ConcurrentHashMap<String, View>();
    private static final List<Object> KEEP = new ArrayList<Object>();
    private static Object plugin;
    private static Object luckPermsHook;
    private static volatile boolean initialized;
    private static final int[] QUANTITIES;
    private static final int[] BUY_SLOTS;
    private static final int[] SELL_SLOTS;

    private PremiumShop135() {
    }

    public static synchronized void init(Object object) {
        if (initialized || object == null) {
            return;
        }
        initialized = true;
        plugin = object;
        PremiumShop135.buildCatalogue();
        try {
            PremiumShop135.hookCommand();
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop command kon niet laden: " + PremiumShop135.err(throwable), true);
        }
        try {
            PremiumShop135.registerEvents();
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop GUI events konden niet laden: " + PremiumShop135.err(throwable), true);
        }
        PremiumShop135.log("Premium SMP Shop geladen met " + CATS.size() + " categorie\u00ebn en " + PremiumShop135.itemCount() + " shop-items.", false);
    }

    private static int itemCount() {
        int n = 0;
        for (Category category : CATS.values()) {
            n += category.items.size();
        }
        return n;
    }

    private static void buildCatalogue() {
        CATS.clear();
        PremiumShop135.cat("building", "Building Blocks", "BRICKS", "\u00a7b", "Alles voor mega-bases, wegen en muren.");
        PremiumShop135.cat("wood", "Wood & Stone", "OAK_LOG", "\u00a76", "Houtsoorten, steenvarianten en basisbouw.");
        PremiumShop135.cat("redstone", "Redstone", "REDSTONE", "\u00a7c", "Voor farms, sorters, deuren en machines.");
        PremiumShop135.cat("decoration", "Decoration", "CYAN_CONCRETE", "\u00a7d", "Kleur, glas, wol en decoratieblokken.");
        PremiumShop135.cat("resources", "Resources & Ores", "DIAMOND", "\u00a7a", "Grondstoffen van coal tot diamond.");
        PremiumShop135.cat("gear", "Gear", "DIAMOND_PICKAXE", "\u00a79", "Van iron tools tot sterke diamond gear.");
        PremiumShop135.cat("farming", "Farming & Money", "WHEAT", "\u00a72", "Farm crops met sterke verkoopprijzen om eerlijk geld te verdienen.");
        PremiumShop135.cat("drops", "Mob Drops", "BONE", "\u00a77", "Drops voor crafting, potions en farms.");
        PremiumShop135.cat("nether", "Nether", "NETHER_BRICKS", "\u00a74", "Nether blocks, brewing resources en bouwspul.");
        PremiumShop135.cat("end", "End Stuff", "END_STONE", "\u00a75", "End building en utility, zonder progression-trofee\u00ebn.");
        PremiumShop135.cat("food", "Food", "COOKED_BEEF", "\u00a7e", "Normaal eten voor survival en adventures.");
        PremiumShop135.cat("utility", "Utility & Transport", "HOPPER_MINECART", "\u00a73", "Opslag, transport, verlichting en handige SMP-items.");
        PremiumShop135.cat("vip", "Content Maker VIP", "TOTEM_OF_UNDYING", "\u00a76", "Exclusieve goodies voor spelers met de permissie onzesmp.shop.vip.");
        PremiumShop135.addB("building", 5.0, "COBBLESTONE", "STONE", "ANDESITE", "DIORITE", "GRANITE", "TUFF", "DEEPSLATE", "COBBLED_DEEPSLATE");
        PremiumShop135.addB("building", 9.0, "STONE_BRICKS", "MOSSY_STONE_BRICKS", "CRACKED_STONE_BRICKS", "CHISELED_STONE_BRICKS", "POLISHED_ANDESITE", "POLISHED_DIORITE", "POLISHED_GRANITE", "POLISHED_TUFF");
        PremiumShop135.addB("building", 12.0, "DEEPSLATE_BRICKS", "DEEPSLATE_TILES", "POLISHED_DEEPSLATE", "CHISELED_DEEPSLATE", "MUD_BRICKS", "PACKED_MUD", "BRICKS");
        PremiumShop135.addB("building", 4.0, "DIRT", "COARSE_DIRT", "ROOTED_DIRT", "MUD");
        PremiumShop135.addB("building", 10.0, "SAND", "RED_SAND", "GRAVEL", "CLAY");
        PremiumShop135.addB("building", 16.0, "GLASS", "GLASS_PANE");
        PremiumShop135.addB("building", 28.0, "SMOOTH_STONE", "SMOOTH_SANDSTONE", "SMOOTH_RED_SANDSTONE", "SANDSTONE", "RED_SANDSTONE", "CUT_SANDSTONE", "CUT_RED_SANDSTONE");
        PremiumShop135.add("building", "QUARTZ_BLOCK", 300.0, 110.0);
        PremiumShop135.add("building", "QUARTZ_BRICKS", 320.0, 110.0);
        PremiumShop135.add("building", "QUARTZ_PILLAR", 320.0, 110.0);
        PremiumShop135.add("building", "CHISELED_QUARTZ_BLOCK", 330.0, 110.0);
        PremiumShop135.add("building", "SMOOTH_QUARTZ", 330.0, 110.0);
        PremiumShop135.add("building", "PRISMARINE", 350.0, 95.0);
        PremiumShop135.add("building", "PRISMARINE_BRICKS", 750.0, 200.0);
        PremiumShop135.add("building", "DARK_PRISMARINE", 700.0, 185.0);
        PremiumShop135.add("building", "SEA_LANTERN", 900.0, 240.0);
        PremiumShop135.add("building", "MOSS_BLOCK", 35.0, 6.0);
        PremiumShop135.add("building", "MOSS_CARPET", 18.0, 4.0);
        PremiumShop135.add("building", "AZALEA_LEAVES", 18.0, 5.0);
        PremiumShop135.add("building", "FLOWERING_AZALEA_LEAVES", 24.0, 6.0);
        PremiumShop135.addB("building", 16.0, "SNOW_BLOCK", "ICE");
        PremiumShop135.addB("building", 35.0, "PACKED_ICE");
        PremiumShop135.addB("building", 75.0, "BLUE_ICE");
        String[] stringArray = new String[]{"OAK", "SPRUCE", "BIRCH", "JUNGLE", "ACACIA", "DARK_OAK", "MANGROVE", "CHERRY", "PALE_OAK"};
        for (String string : stringArray) {
            PremiumShop135.add("wood", string + "_LOG", 22.0, 8.0);
            PremiumShop135.add("wood", string + "_WOOD", 24.0, 8.0);
            PremiumShop135.add("wood", string + "_PLANKS", 7.0, 2.0);
            PremiumShop135.add("wood", string + "_SLAB", 4.0, 1.0);
            PremiumShop135.add("wood", string + "_STAIRS", 10.0, 3.0);
            PremiumShop135.add("wood", string + "_FENCE", 12.0, 3.0);
            PremiumShop135.add("wood", string + "_FENCE_GATE", 16.0, 4.0);
            PremiumShop135.add("wood", string + "_DOOR", 18.0, 5.0);
            PremiumShop135.add("wood", string + "_TRAPDOOR", 18.0, 5.0);
        }
        PremiumShop135.add("wood", "BAMBOO_BLOCK", 20.0, 6.0);
        PremiumShop135.add("wood", "BAMBOO_PLANKS", 7.0, 2.0);
        PremiumShop135.add("wood", "BAMBOO_MOSAIC", 10.0, 3.0);
        PremiumShop135.add("wood", "STONE_SLAB", 5.0, 1.0);
        PremiumShop135.add("wood", "STONE_STAIRS", 9.0, 2.0);
        PremiumShop135.add("wood", "STONE_BRICK_SLAB", 6.0, 2.0);
        PremiumShop135.add("wood", "STONE_BRICK_STAIRS", 12.0, 3.0);
        PremiumShop135.add("wood", "DEEPSLATE_BRICK_SLAB", 8.0, 2.0);
        PremiumShop135.add("wood", "DEEPSLATE_BRICK_STAIRS", 15.0, 4.0);
        PremiumShop135.add("wood", "DEEPSLATE_TILE_SLAB", 8.0, 2.0);
        PremiumShop135.add("wood", "DEEPSLATE_TILE_STAIRS", 15.0, 4.0);
        PremiumShop135.add("redstone", "REDSTONE", 40.0, 14.0);
        PremiumShop135.add("redstone", "REDSTONE_TORCH", 45.0, 14.0);
        PremiumShop135.add("redstone", "REDSTONE_BLOCK", 360.0, 125.0);
        PremiumShop135.add("redstone", "REPEATER", 150.0, 45.0);
        PremiumShop135.add("redstone", "COMPARATOR", 240.0, 70.0);
        PremiumShop135.add("redstone", "PISTON", 180.0, 55.0);
        PremiumShop135.add("redstone", "STICKY_PISTON", 320.0, 95.0);
        PremiumShop135.add("redstone", "OBSERVER", 250.0, 75.0);
        PremiumShop135.add("redstone", "HOPPER", 500.0, 150.0);
        PremiumShop135.add("redstone", "DROPPER", 130.0, 35.0);
        PremiumShop135.add("redstone", "DISPENSER", 190.0, 55.0);
        PremiumShop135.add("redstone", "CRAFTER", 500.0, 150.0);
        PremiumShop135.add("redstone", "TARGET", 320.0, 85.0);
        PremiumShop135.add("redstone", "NOTE_BLOCK", 110.0, 30.0);
        PremiumShop135.add("redstone", "JUKEBOX", 5000.0, 1200.0);
        PremiumShop135.add("redstone", "LEVER", 15.0, 4.0);
        PremiumShop135.add("redstone", "STONE_BUTTON", 10.0, 2.0);
        PremiumShop135.add("redstone", "OAK_BUTTON", 10.0, 2.0);
        PremiumShop135.add("redstone", "STONE_PRESSURE_PLATE", 24.0, 6.0);
        PremiumShop135.add("redstone", "LIGHT_WEIGHTED_PRESSURE_PLATE", 180.0, 50.0);
        PremiumShop135.add("redstone", "HEAVY_WEIGHTED_PRESSURE_PLATE", 120.0, 35.0);
        PremiumShop135.add("redstone", "DAYLIGHT_DETECTOR", 240.0, 70.0);
        PremiumShop135.add("redstone", "TRIPWIRE_HOOK", 55.0, 15.0);
        PremiumShop135.add("redstone", "SCULK_SENSOR", 900.0, 250.0);
        PremiumShop135.add("redstone", "CALIBRATED_SCULK_SENSOR", 1600.0, 450.0);
        PremiumShop135.add("redstone", "RAIL", 30.0, 8.0);
        PremiumShop135.add("redstone", "POWERED_RAIL", 180.0, 50.0);
        PremiumShop135.add("redstone", "DETECTOR_RAIL", 120.0, 35.0);
        PremiumShop135.add("redstone", "ACTIVATOR_RAIL", 110.0, 30.0);
        PremiumShop135.add("redstone", "MINECART", 350.0, 100.0);
        PremiumShop135.add("redstone", "CHEST_MINECART", 500.0, 140.0);
        PremiumShop135.add("redstone", "HOPPER_MINECART", 900.0, 260.0);
        PremiumShop135.add("redstone", "TNT_MINECART", 900.0, 220.0);
        PremiumShop135.add("redstone", "TNT", 450.0, 100.0);
        PremiumShop135.add("redstone", "SLIME_BLOCK", 280.0, 80.0);
        PremiumShop135.add("redstone", "HONEY_BLOCK", 320.0, 90.0);
        PremiumShop135.add("redstone", "IRON_TRAPDOOR", 220.0, 60.0);
        PremiumShop135.add("redstone", "IRON_DOOR", 260.0, 70.0);
        String[] stringArray2 = new String[]{"WHITE", "LIGHT_GRAY", "GRAY", "BLACK", "BROWN", "RED", "ORANGE", "YELLOW", "LIME", "GREEN", "CYAN", "LIGHT_BLUE", "BLUE", "PURPLE", "MAGENTA", "PINK"};
        for (String string : stringArray2) {
            PremiumShop135.add("decoration", string + "_CONCRETE", 32.0, 9.0);
            PremiumShop135.add("decoration", string + "_CONCRETE_POWDER", 26.0, 7.0);
            PremiumShop135.add("decoration", string + "_TERRACOTTA", 22.0, 6.0);
            PremiumShop135.add("decoration", string + "_GLAZED_TERRACOTTA", 40.0, 11.0);
            PremiumShop135.add("decoration", string + "_WOOL", 24.0, 6.0);
            PremiumShop135.add("decoration", string + "_CARPET", 8.0, 2.0);
            PremiumShop135.add("decoration", string + "_STAINED_GLASS", 24.0, 6.0);
            PremiumShop135.add("decoration", string + "_STAINED_GLASS_PANE", 8.0, 2.0);
            PremiumShop135.add("decoration", string + "_CANDLE", 55.0, 12.0);
        }
        PremiumShop135.add("decoration", "LANTERN", 85.0, 22.0);
        PremiumShop135.add("decoration", "SOUL_LANTERN", 110.0, 28.0);
        PremiumShop135.add("decoration", "CHAIN", 45.0, 12.0);
        PremiumShop135.add("decoration", "IRON_BARS", 30.0, 8.0);
        PremiumShop135.add("decoration", "BOOKSHELF", 180.0, 45.0);
        PremiumShop135.add("decoration", "CHISELED_BOOKSHELF", 220.0, 55.0);
        PremiumShop135.add("decoration", "LECTERN", 150.0, 40.0);
        PremiumShop135.add("decoration", "ITEM_FRAME", 75.0, 18.0);
        PremiumShop135.add("decoration", "GLOW_ITEM_FRAME", 180.0, 45.0);
        PremiumShop135.add("decoration", "PAINTING", 90.0, 20.0);
        PremiumShop135.add("decoration", "FLOWER_POT", 35.0, 8.0);
        PremiumShop135.add("decoration", "ARMOR_STAND", 220.0, 55.0);
        PremiumShop135.add("decoration", "END_ROD", 160.0, 40.0);
        PremiumShop135.add("resources", "COAL", 35.0, 16.0);
        PremiumShop135.add("resources", "CHARCOAL", 30.0, 12.0);
        PremiumShop135.add("resources", "RAW_IRON", 75.0, 34.0);
        PremiumShop135.add("resources", "IRON_INGOT", 100.0, 45.0);
        PremiumShop135.add("resources", "IRON_BLOCK", 900.0, 405.0);
        PremiumShop135.add("resources", "RAW_COPPER", 35.0, 14.0);
        PremiumShop135.add("resources", "COPPER_INGOT", 50.0, 20.0);
        PremiumShop135.add("resources", "COPPER_BLOCK", 450.0, 180.0);
        PremiumShop135.add("resources", "RAW_GOLD", 160.0, 70.0);
        PremiumShop135.add("resources", "GOLD_INGOT", 220.0, 95.0);
        PremiumShop135.add("resources", "GOLD_BLOCK", 1980.0, 850.0);
        PremiumShop135.add("resources", "LAPIS_LAZULI", 45.0, 18.0);
        PremiumShop135.add("resources", "REDSTONE", 40.0, 14.0);
        PremiumShop135.add("resources", "QUARTZ", 75.0, 30.0);
        PremiumShop135.add("resources", "AMETHYST_SHARD", 90.0, 35.0);
        PremiumShop135.add("resources", "DIAMOND", 4500.0, 1900.0);
        PremiumShop135.add("resources", "DIAMOND_BLOCK", 40500.0, 17100.0);
        PremiumShop135.add("resources", "EMERALD", 2800.0, 1150.0);
        PremiumShop135.add("resources", "EMERALD_BLOCK", 25200.0, 10350.0);
        PremiumShop135.add("resources", "NETHERITE_SCRAP", 9000.0, 3500.0);
        PremiumShop135.add("resources", "NETHERITE_INGOT", 42000.0, 16000.0);
        PremiumShop135.addNoSell("gear", "WOODEN_PICKAXE", 80.0);
        PremiumShop135.addNoSell("gear", "STONE_PICKAXE", 160.0);
        PremiumShop135.addNoSell("gear", "IRON_PICKAXE", 550.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_PICKAXE", 6500.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_PICKAXE", 48000.0);
        PremiumShop135.addNoSell("gear", "IRON_AXE", 550.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_AXE", 6200.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_AXE", 46000.0);
        PremiumShop135.addNoSell("gear", "IRON_SHOVEL", 280.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_SHOVEL", 2800.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_SHOVEL", 38000.0);
        PremiumShop135.addNoSell("gear", "IRON_HOE", 300.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_HOE", 3000.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_HOE", 39000.0);
        PremiumShop135.addNoSell("gear", "IRON_SWORD", 500.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_SWORD", 5500.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_SWORD", 43000.0);
        PremiumShop135.addNoSell("gear", "SHIELD", 400.0);
        PremiumShop135.addNoSell("gear", "BOW", 500.0);
        PremiumShop135.addNoSell("gear", "CROSSBOW", 950.0);
        PremiumShop135.add("gear", "ARROW", 12.0, 2.0);
        PremiumShop135.addNoSell("gear", "IRON_HELMET", 700.0);
        PremiumShop135.addNoSell("gear", "IRON_CHESTPLATE", 1100.0);
        PremiumShop135.addNoSell("gear", "IRON_LEGGINGS", 950.0);
        PremiumShop135.addNoSell("gear", "IRON_BOOTS", 600.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_HELMET", 7000.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_CHESTPLATE", 12000.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_LEGGINGS", 10500.0);
        PremiumShop135.addNoSell("gear", "DIAMOND_BOOTS", 6000.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_HELMET", 52000.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_CHESTPLATE", 65000.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_LEGGINGS", 60000.0);
        PremiumShop135.addNoSell("gear", "NETHERITE_BOOTS", 50000.0);
        PremiumShop135.add("farming", "WHEAT_SEEDS", 10.0, 2.0);
        PremiumShop135.add("farming", "WHEAT", 250.0, 80.0);
        PremiumShop135.add("farming", "CARROT", 220.0, 70.0);
        PremiumShop135.add("farming", "POTATO", 220.0, 70.0);
        PremiumShop135.add("farming", "BEETROOT_SEEDS", 10.0, 2.0);
        PremiumShop135.add("farming", "BEETROOT", 200.0, 60.0);
        PremiumShop135.add("farming", "PUMPKIN_SEEDS", 18.0, 2.0);
        PremiumShop135.add("farming", "MELON_SEEDS", 18.0, 2.0);
        PremiumShop135.add("farming", "PUMPKIN", 360.0, 120.0);
        PremiumShop135.add("farming", "MELON", 330.0, 110.0);
        PremiumShop135.add("farming", "MELON_SLICE", 60.0, 15.0);
        PremiumShop135.add("farming", "SUGAR_CANE", 300.0, 100.0);
        PremiumShop135.add("farming", "BAMBOO", 180.0, 60.0);
        PremiumShop135.add("farming", "CACTUS", 270.0, 90.0);
        PremiumShop135.add("farming", "KELP", 150.0, 50.0);
        PremiumShop135.add("farming", "COCOA_BEANS", 270.0, 90.0);
        PremiumShop135.add("farming", "SWEET_BERRIES", 180.0, 60.0);
        PremiumShop135.add("farming", "GLOW_BERRIES", 240.0, 80.0);
        PremiumShop135.add("farming", "NETHER_WART", 450.0, 150.0);
        PremiumShop135.add("farming", "BONE_MEAL", 180.0, 50.0);
        PremiumShop135.add("farming", "HAY_BLOCK", 900.0, 700.0);
        PremiumShop135.add("farming", "COMPOSTER", 90.0, 18.0);
        PremiumShop135.add("farming", "BEEHIVE", 700.0, 150.0);
        PremiumShop135.add("farming", "HONEYCOMB", 360.0, 120.0);
        for (String string : stringArray) {
            PremiumShop135.add("farming", string + "_SAPLING", 80.0, 12.0);
        }
        PremiumShop135.add("farming", "AZALEA", 70.0, 10.0);
        PremiumShop135.add("farming", "FLOWERING_AZALEA", 100.0, 15.0);
        PremiumShop135.add("farming", "LILY_PAD", 45.0, 8.0);
        PremiumShop135.add("farming", "VINE", 35.0, 6.0);
        PremiumShop135.add("farming", "GLOW_LICHEN", 55.0, 9.0);
        PremiumShop135.add("farming", "POINTED_DRIPSTONE", 45.0, 8.0);
        PremiumShop135.add("farming", "DRIPSTONE_BLOCK", 100.0, 18.0);
        PremiumShop135.add("farming", "MOSS_BLOCK", 35.0, 6.0);
        PremiumShop135.add("drops", "ROTTEN_FLESH", 12.0, 3.0);
        PremiumShop135.add("drops", "BONE", 180.0, 40.0);
        PremiumShop135.add("drops", "STRING", 35.0, 9.0);
        PremiumShop135.add("drops", "SPIDER_EYE", 45.0, 10.0);
        PremiumShop135.add("drops", "GUNPOWDER", 90.0, 22.0);
        PremiumShop135.add("drops", "FEATHER", 22.0, 5.0);
        PremiumShop135.add("drops", "LEATHER", 70.0, 16.0);
        PremiumShop135.add("drops", "RABBIT_HIDE", 50.0, 10.0);
        PremiumShop135.add("drops", "RABBIT_FOOT", 450.0, 90.0);
        PremiumShop135.add("drops", "SLIME_BALL", 85.0, 20.0);
        PremiumShop135.add("drops", "MAGMA_CREAM", 120.0, 28.0);
        PremiumShop135.add("drops", "ENDER_PEARL", 350.0, 80.0);
        PremiumShop135.add("drops", "BLAZE_ROD", 450.0, 100.0);
        PremiumShop135.add("drops", "GHAST_TEAR", 1600.0, 350.0);
        PremiumShop135.add("drops", "PHANTOM_MEMBRANE", 600.0, 125.0);
        PremiumShop135.add("drops", "PRISMARINE_SHARD", 80.0, 18.0);
        PremiumShop135.add("drops", "PRISMARINE_CRYSTALS", 110.0, 25.0);
        PremiumShop135.add("drops", "INK_SAC", 30.0, 6.0);
        PremiumShop135.add("drops", "GLOW_INK_SAC", 85.0, 18.0);
        PremiumShop135.add("nether", "NETHERRACK", 8.0, 2.0);
        PremiumShop135.add("nether", "SOUL_SAND", 35.0, 8.0);
        PremiumShop135.add("nether", "SOUL_SOIL", 35.0, 8.0);
        PremiumShop135.add("nether", "MAGMA_BLOCK", 65.0, 15.0);
        PremiumShop135.add("nether", "BASALT", 24.0, 6.0);
        PremiumShop135.add("nether", "SMOOTH_BASALT", 30.0, 7.0);
        PremiumShop135.add("nether", "BLACKSTONE", 26.0, 6.0);
        PremiumShop135.add("nether", "POLISHED_BLACKSTONE", 35.0, 8.0);
        PremiumShop135.add("nether", "POLISHED_BLACKSTONE_BRICKS", 45.0, 10.0);
        PremiumShop135.add("nether", "NETHER_BRICKS", 35.0, 8.0);
        PremiumShop135.add("nether", "RED_NETHER_BRICKS", 50.0, 12.0);
        PremiumShop135.add("nether", "GLOWSTONE", 140.0, 32.0);
        PremiumShop135.add("nether", "SHROOMLIGHT", 180.0, 40.0);
        PremiumShop135.add("nether", "QUARTZ", 75.0, 30.0);
        PremiumShop135.add("nether", "QUARTZ_BLOCK", 300.0, 110.0);
        PremiumShop135.add("nether", "OBSIDIAN", 300.0, 100.0);
        PremiumShop135.add("nether", "CRYING_OBSIDIAN", 650.0, 190.0);
        PremiumShop135.add("nether", "CRIMSON_STEM", 28.0, 8.0);
        PremiumShop135.add("nether", "WARPED_STEM", 28.0, 8.0);
        PremiumShop135.add("nether", "CRIMSON_PLANKS", 9.0, 2.0);
        PremiumShop135.add("nether", "WARPED_PLANKS", 9.0, 2.0);
        PremiumShop135.add("nether", "NETHER_WART_BLOCK", 45.0, 10.0);
        PremiumShop135.add("nether", "WARPED_WART_BLOCK", 45.0, 10.0);
        PremiumShop135.add("nether", "BLAZE_ROD", 450.0, 100.0);
        PremiumShop135.add("nether", "BLAZE_POWDER", 240.0, 50.0);
        PremiumShop135.add("nether", "GHAST_TEAR", 1600.0, 350.0);
        PremiumShop135.add("nether", "MAGMA_CREAM", 120.0, 28.0);
        PremiumShop135.add("end", "END_STONE", 28.0, 7.0);
        PremiumShop135.add("end", "END_STONE_BRICKS", 38.0, 9.0);
        PremiumShop135.add("end", "PURPUR_BLOCK", 55.0, 12.0);
        PremiumShop135.add("end", "PURPUR_PILLAR", 65.0, 14.0);
        PremiumShop135.add("end", "PURPUR_STAIRS", 70.0, 15.0);
        PremiumShop135.add("end", "PURPUR_SLAB", 30.0, 7.0);
        PremiumShop135.add("end", "CHORUS_FRUIT", 80.0, 18.0);
        PremiumShop135.add("end", "POPPED_CHORUS_FRUIT", 110.0, 25.0);
        PremiumShop135.add("end", "END_ROD", 160.0, 40.0);
        PremiumShop135.add("end", "ENDER_PEARL", 350.0, 80.0);
        PremiumShop135.add("end", "ENDER_EYE", 900.0, 200.0);
        PremiumShop135.add("end", "SHULKER_SHELL", 6500.0, 1800.0);
        PremiumShop135.add("end", "SHULKER_BOX", 14500.0, 4000.0);
        PremiumShop135.add("end", "END_CRYSTAL", 3500.0, 800.0);
        PremiumShop135.add("food", "BREAD", 35.0, 6.0);
        PremiumShop135.add("food", "COOKED_BEEF", 55.0, 10.0);
        PremiumShop135.add("food", "COOKED_PORKCHOP", 55.0, 10.0);
        PremiumShop135.add("food", "COOKED_CHICKEN", 45.0, 8.0);
        PremiumShop135.add("food", "COOKED_MUTTON", 48.0, 9.0);
        PremiumShop135.add("food", "COOKED_COD", 40.0, 7.0);
        PremiumShop135.add("food", "COOKED_SALMON", 45.0, 8.0);
        PremiumShop135.add("food", "BAKED_POTATO", 28.0, 5.0);
        PremiumShop135.add("food", "CARROT", 220.0, 70.0);
        PremiumShop135.add("food", "GOLDEN_CARROT", 220.0, 45.0);
        PremiumShop135.add("food", "APPLE", 35.0, 6.0);
        PremiumShop135.add("food", "MELON_SLICE", 60.0, 15.0);
        PremiumShop135.add("food", "PUMPKIN_PIE", 55.0, 10.0);
        PremiumShop135.add("food", "COOKIE", 18.0, 3.0);
        PremiumShop135.add("food", "DRIED_KELP", 10.0, 1.0);
        PremiumShop135.add("food", "MUSHROOM_STEW", 80.0, 12.0);
        PremiumShop135.add("food", "RABBIT_STEW", 140.0, 20.0);
        PremiumShop135.add("food", "HONEY_BOTTLE", 300.0, 100.0);
        PremiumShop135.add("utility", "CHEST", 90.0, 20.0);
        PremiumShop135.add("utility", "TRAPPED_CHEST", 140.0, 32.0);
        PremiumShop135.add("utility", "BARREL", 100.0, 22.0);
        PremiumShop135.add("utility", "ENDER_CHEST", 1800.0, 450.0);
        PremiumShop135.add("utility", "HOPPER", 500.0, 150.0);
        PremiumShop135.add("utility", "FURNACE", 100.0, 22.0);
        PremiumShop135.add("utility", "BLAST_FURNACE", 700.0, 160.0);
        PremiumShop135.add("utility", "SMOKER", 280.0, 60.0);
        PremiumShop135.add("utility", "CRAFTING_TABLE", 45.0, 8.0);
        PremiumShop135.add("utility", "STONECUTTER", 180.0, 40.0);
        PremiumShop135.add("utility", "ANVIL", 3500.0, 850.0);
        PremiumShop135.add("utility", "GRINDSTONE", 130.0, 28.0);
        PremiumShop135.add("utility", "SMITHING_TABLE", 240.0, 55.0);
        PremiumShop135.add("utility", "CARTOGRAPHY_TABLE", 140.0, 30.0);
        PremiumShop135.add("utility", "LOOM", 120.0, 25.0);
        PremiumShop135.add("utility", "LADDER", 12.0, 2.0);
        PremiumShop135.add("utility", "SCAFFOLDING", 20.0, 4.0);
        PremiumShop135.add("utility", "TORCH", 12.0, 2.0);
        PremiumShop135.add("utility", "SOUL_TORCH", 18.0, 3.0);
        PremiumShop135.add("utility", "LANTERN", 85.0, 22.0);
        PremiumShop135.add("utility", "SOUL_LANTERN", 110.0, 28.0);
        PremiumShop135.add("utility", "BUCKET", 180.0, 40.0);
        PremiumShop135.add("utility", "WATER_BUCKET", 220.0, 45.0);
        PremiumShop135.add("utility", "LAVA_BUCKET", 350.0, 70.0);
        PremiumShop135.add("utility", "POWDER_SNOW_BUCKET", 300.0, 60.0);
        PremiumShop135.add("utility", "SHEARS", 160.0, 35.0);
        PremiumShop135.add("utility", "FLINT_AND_STEEL", 150.0, 30.0);
        PremiumShop135.add("utility", "COMPASS", 220.0, 45.0);
        PremiumShop135.add("utility", "CLOCK", 300.0, 65.0);
        PremiumShop135.add("utility", "SPYGLASS", 350.0, 70.0);
        PremiumShop135.add("utility", "LEAD", 120.0, 25.0);
        PremiumShop135.add("utility", "SADDLE", 1200.0, 250.0);
        PremiumShop135.add("utility", "RAIL", 30.0, 8.0);
        PremiumShop135.add("utility", "POWERED_RAIL", 180.0, 50.0);
        PremiumShop135.add("utility", "MINECART", 350.0, 100.0);
        PremiumShop135.add("utility", "CHEST_MINECART", 500.0, 140.0);
        PremiumShop135.add("utility", "HOPPER_MINECART", 900.0, 260.0);
        PremiumShop135.add("utility", "OAK_BOAT", 180.0, 35.0);
        PremiumShop135.add("utility", "SPRUCE_BOAT", 180.0, 35.0);
        PremiumShop135.add("utility", "BIRCH_BOAT", 180.0, 35.0);
        PremiumShop135.add("utility", "DARK_OAK_BOAT", 180.0, 35.0);
        PremiumShop135.add("utility", "MANGROVE_BOAT", 180.0, 35.0);
        PremiumShop135.add("utility", "CHERRY_BOAT", 180.0, 35.0);
        PremiumShop135.addNoSell("vip", "GOLDEN_APPLE", 3500.0);
        PremiumShop135.addNoSell("vip", "ENCHANTED_GOLDEN_APPLE", 85000.0);
        PremiumShop135.addNoSell("vip", "TOTEM_OF_UNDYING", 35000.0);
        PremiumShop135.addNoSell("vip", "EXPERIENCE_BOTTLE", 500.0);
        PremiumShop135.addNoSell("vip", "NAME_TAG", 2500.0);
        PremiumShop135.addNoSell("vip", "SADDLE", 1800.0);
        PremiumShop135.addNoSell("vip", "BEACON", 65000.0);
        PremiumShop135.addNoSell("vip", "CONDUIT", 55000.0);
        PremiumShop135.addNoSell("vip", "HEART_OF_THE_SEA", 30000.0);
        PremiumShop135.addNoSell("vip", "NAUTILUS_SHELL", 1500.0);
        PremiumShop135.addNoSell("vip", "SHULKER_SHELL", 8000.0);
        PremiumShop135.addNoSell("vip", "ENDER_PEARL", 600.0);
        PremiumShop135.addNoSell("vip", "FIREWORK_ROCKET", 100.0);
        PremiumShop135.addNoSell("vip", "PHANTOM_MEMBRANE", 1200.0);
        PremiumShop135.addNoSell("vip", "GHAST_TEAR", 2200.0);
        PremiumShop135.addNoSell("vip", "BLAZE_ROD", 900.0);
        PremiumShop135.addNoSell("vip", "ENDER_EYE", 1400.0);
        PremiumShop135.addNoSell("vip", "ENDER_CHEST", 5000.0);
        PremiumShop135.addNoSell("vip", "RESPAWN_ANCHOR", 6000.0);
        PremiumShop135.addNoSell("vip", "LODESTONE", 20000.0);
        PremiumShop135.addNoSell("vip", "TRIDENT", 75000.0);
    }

    private static void cat(String string, String string2, String string3, String string4, String string5) {
        if ("nether".equals(string)) {
            return;
        }
        CATS.put(string, new Category(string, string2, string3, string4, string5));
    }

    private static void addB(String string, double d, String ... stringArray) {
        for (String string2 : stringArray) {
            PremiumShop135.add(string, string2, d, Math.max(1.0, Math.floor(d * 0.28)));
        }
    }

    private static void add(String string, String string2, double d, double d2) {
        if (string2.startsWith("NETHERITE_")) {
            return;
        }
        Category category = CATS.get(string);
        if (category != null) {
            category.items.add(new PremiumShop135$Entry(string2, d, d2));
        }
    }

    private static void addNoSell(String string, String string2, double d) {
        PremiumShop135.add(string, string2, d, 0.0);
    }

    private static void hookCommand() throws Throwable {
        Object object2 = PremiumShop135.getCommand("shop");
        if (object2 == null) {
            throw new IllegalStateException("/shop ontbreekt in plugin.yml");
        }
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.command.CommandExecutor", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.command.TabCompleter", true, classLoader);
        Object object3 = Proxy.newProxyInstance(classLoader, new Class[]{clazz, clazz2}, (object, method, objectArray) -> {
            if (method.getDeclaringClass() == Object.class) {
                return PremiumShop135.objectMethod(object, method, objectArray, "OnzeSMP Premium Shop");
            }
            if ("onCommand".equals(method.getName())) {
                Object object2b = objectArray[0];
                String[] charSequenceArray = (String[])objectArray[3];
                if (!PremiumShop135.isPlayer(object2b)) {
                    PremiumShop135.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Gebruik \u00a7f/shop \u00a77in-game.");
                    return Boolean.TRUE;
                }
                if (charSequenceArray.length == 0) {
                    PremiumShop135.openMain(object2b);
                    return Boolean.TRUE;
                }
                String string = PremiumShop135.categoryId(charSequenceArray[0]);
                if (string != null && charSequenceArray.length == 1) {
                    if ("vip".equals(string) && !PremiumShop135.isContentMaker(object2b)) {
                        PremiumShop135.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDeze shop vereist de permissie \u00a76onzesmp.shop.vip\u00a7c.");
                        PremiumShop135.play(object2b, "entity.villager.no", 0.8f, 0.9f);
                        return Boolean.TRUE;
                    }
                    PremiumShop135.openCategory(object2b, CATS.get(string), 0);
                    return Boolean.TRUE;
                }
                String string2 = String.join((CharSequence)" ", charSequenceArray).trim();
                if (string2.isEmpty() || !PremiumShop135.openSearch(object2b, string2)) {
                    PremiumShop135.send(object2b, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Geen items gevonden voor \u00a7f" + string2 + "\u00a77. Gebruik \u00a7f/shop\u00a77.");
                }
                return Boolean.TRUE;
            }
            if ("onTabComplete".equals(method.getName())) {
                String[] stringArray = (String[])objectArray[3];
                return stringArray.length == 1 ? List.of("<zoekterm>") : List.of();
            }
            return null;
        });
        KEEP.add(object3);
        PremiumShop135.invoke1ByType(object2, "setExecutor", clazz, object3);
        PremiumShop135.invoke1ByType(object2, "setTabCompleter", clazz2, object3);
    }

    private static void registerEvents() throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.event.Listener", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
        Class<?> clazz3 = Class.forName("onzesmp.plugin.extra.PremiumShopListener140", true, classLoader);
        Object obj = clazz3.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
        KEEP.add(obj);
        Object object = PremiumShop135.invoke0(PremiumShop135.invoke0(plugin, "getServer"), "getPluginManager");
        Class<?> clazz4 = Class.forName("org.bukkit.plugin.PluginManager", true, classLoader);
        clazz4.getMethod("registerEvents", clazz, clazz2).invoke(object, obj, plugin);
        PremiumShop135.log("Shop GUI beveiliging actief (InventoryHolder + click/drag guard).", false);
    }

    public static void onClick(Object object) {
        try {
            Object object2 = PremiumShop135.invoke0(object, "getView");
            if (!PremiumShop135.isShopView(object2)) {
                return;
            }
            PremiumShop135.invoke1(object, "setCancelled", Boolean.TYPE, true);
            Object object3 = PremiumShop135.invoke0(object, "getWhoClicked");
            if (!PremiumShop135.isPlayer(object3)) {
                return;
            }
            int n = ((Number)PremiumShop135.invoke0(object, "getRawSlot")).intValue();
            String string = String.valueOf(PremiumShop135.invoke0(object, "getClick"));
            PremiumShop135.onClickDirect(object3, n, string);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop click bridge fout: " + PremiumShop135.err(throwable), true);
            try {
                PremiumShop135.invoke1(object, "setCancelled", Boolean.TYPE, true);
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
        }
    }

    public static void onClickDirect(Object object, int n, String string) {
        try {
            if (!PremiumShop135.isPlayer(object)) {
                return;
            }
            View view = VIEWS.get(PremiumShop135.uuid(object));
            if (view == null) {
                PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7eShop vernieuwd.");
                PremiumShop135.laterOpenMain(object);
                return;
            }
            if (view.main) {
                Category category;
                String string2 = view.catSlots.get(n);
                if (string2 != null && (category = CATS.get(string2)) != null) {
                    PremiumShop135.play(object, "ui.button.click", 0.8f, 1.25f);
                    PremiumShop135.laterOpenCategory(object, category, 0);
                }
                return;
            }
            if (view.quantity) {
                int n2;
                Category category = PremiumShop135.category(view.category);
                PremiumShop135$Entry premiumShop135$Entry = view.selected;
                if (category == null || premiumShop135$Entry == null) {
                    PremiumShop135.laterOpenMain(object);
                    return;
                }
                if (n == 49) {
                    PremiumShop135.play(object, "ui.button.click", 0.8f, 1.0f);
                    PremiumShop135.laterOpenCategory(object, category, view.page);
                    return;
                }
                int n3 = PremiumShop135.quantityForSlot(n, BUY_SLOTS);
                int n4 = 0;
                if (n3 < 0) {
                    n3 = PremiumShop135.quantityForSlot(n, SELL_SLOTS);
                    n4 = n3 > 0 ? 1 : 0;
                    n2 = n4;
                }
                if (n3 <= 0) {
                    return;
                }
                if (n4 != 0 && premiumShop135$Entry.sell <= 0.0) {
                    PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDit item kan niet worden verkocht.");
                    PremiumShop135.play(object, "entity.villager.no", 0.8f, 1.0f);
                    return;
                }
                n2 = n3;
                int n5 = n4;
                int n6 = view.page;
                final int nQuantity = n3;
                PremiumShop135.nextTick(() -> PremiumShop135.lambda$onClickDirect$0(premiumShop135$Entry, n5 != 0, object, nQuantity, category, n6));
                return;
            }
            if (n == 49) {
                PremiumShop135.play(object, "ui.button.click", 0.8f, 1.0f);
                PremiumShop135.laterOpenMain(object);
                return;
            }
            Category category = PremiumShop135.category(view.category);
            if (category == null) {
                PremiumShop135.laterOpenMain(object);
                return;
            }
            if (n == 45 && view.page > 0) {
                PremiumShop135.play(object, "ui.button.click", 0.8f, 1.1f);
                PremiumShop135.laterOpenCategory(object, category, view.page - 1);
                return;
            }
            int n7 = PremiumShop135.maxPage(category);
            if (n == 53 && view.page < n7) {
                PremiumShop135.play(object, "ui.button.click", 0.8f, 1.1f);
                PremiumShop135.laterOpenCategory(object, category, view.page + 1);
                return;
            }
            PremiumShop135$Entry premiumShop135$Entry = view.itemSlots.get(n);
            if (premiumShop135$Entry == null) {
                return;
            }
            String string3 = string == null ? "" : string.toUpperCase(Locale.ROOT);
            String string4 = string3;
            if (string3.contains("MIDDLE") || string3.contains("DROP") || string3.contains("NUMBER_KEY") || string3.contains("DOUBLE_CLICK") || string3.contains("CREATIVE") || string3.contains("SWAP_OFFHAND")) {
                return;
            }
            if (!string3.contains("LEFT") && !string3.contains("RIGHT")) {
                return;
            }
            PremiumShop135.play(object, "ui.button.click", 0.8f, 1.25f);
            PremiumShop135.laterOpenQuantity(object, category, premiumShop135$Entry, view.page);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop click actie fout: " + PremiumShop135.err(throwable), true);
        }
    }

    private static int quantityForSlot(int n, int[] nArray) {
        for (int i = 0; i < nArray.length; ++i) {
            if (nArray[i] != n) continue;
            return QUANTITIES[i];
        }
        return -1;
    }

    public static void onDrag(Object object) {
        try {
            Object object2 = PremiumShop135.invoke0(object, "getView");
            if (!PremiumShop135.isShopView(object2)) {
                return;
            }
            PremiumShop135.invoke1(object, "setCancelled", Boolean.TYPE, true);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop drag fout: " + PremiumShop135.err(throwable), true);
            try {
                PremiumShop135.invoke1(object, "setCancelled", Boolean.TYPE, true);
            }
            catch (Throwable throwable2) {
                // empty catch block
            }
        }
    }

    private static boolean isShopView(Object object) {
        if (object == null) {
            return false;
        }
        try {
            Object object2;
            Object object3 = PremiumShop135.invoke0(object, "getTopInventory");
            if (object3 != null && (object2 = PremiumShop135.invoke0(object3, "getHolder")) != null && object2.getClass().getName().equals("onzesmp.plugin.extra.PremiumShopHolder140")) {
                return true;
            }
            object2 = String.valueOf(PremiumShop135.invoke0(object, "getTitle"));
            String string = PremiumShop135.strip((String)object2).trim();
            return string.startsWith("OnzeSMP") && string.contains("Shop");
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static void laterOpenMain(Object object) {
        PremiumShop135.nextTick(() -> {
            try {
                PremiumShop135.openMain(object);
            }
            catch (Throwable throwable) {
                PremiumShop135.log("Shop openen fout: " + PremiumShop135.err(throwable), true);
            }
        });
    }

    private static void laterOpenCategory(Object object, Category category, int n) {
        PremiumShop135.nextTick(() -> {
            try {
                PremiumShop135.openCategory(object, category, n);
            }
            catch (Throwable throwable) {
                PremiumShop135.log("Shop categorie openen fout: " + PremiumShop135.err(throwable), true);
            }
        });
    }

    private static void laterOpenQuantity(Object object, Category category, PremiumShop135$Entry premiumShop135$Entry, int n) {
        PremiumShop135.nextTick(() -> {
            try {
                PremiumShop135.openQuantity(object, category, premiumShop135$Entry, n);
            }
            catch (Throwable throwable) {
                PremiumShop135.log("Shop hoeveelheid openen fout: " + PremiumShop135.err(throwable), true);
            }
        });
    }

    private static void nextTick(Runnable runnable) {
        try {
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Object object = PremiumShop135.invoke0(plugin, "getServer");
            Object object2 = PremiumShop135.invoke0(object, "getScheduler");
            Class<?> clazz = Class.forName("org.bukkit.scheduler.BukkitScheduler", true, classLoader);
            Class<?> clazz2 = Class.forName("org.bukkit.plugin.Plugin", true, classLoader);
            Method method = clazz.getMethod("runTask", clazz2, Runnable.class);
            method.invoke(object2, plugin, runnable);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop scheduler fout: " + PremiumShop135.err(throwable), true);
        }
    }

    private static void openMain(Object object) throws Throwable {
        Object object2 = PremiumShop135.createInventory(54, MAIN_TITLE);
        PremiumShop135.fillFrame(object2);
        View view = new View(true, null, 0);
        int[] nArray = new int[]{10, 12, 14, 16, 19, 21, 23, 25, 28, 30, 32, 34, 48};
        int n = 0;
        for (Category category : CATS.values()) {
            if ("vip".equals(category.id)) {
                // empty if block
            }
            int n2 = nArray[n++];
            List<String> list = "vip".equals(category.id) ? List.of("\u00a78EXCLUSIEF \u2022 Content Maker", "", "\u00a77" + category.desc, "", "\u00a7fVIP items: \u00a76" + PremiumShop135.availableCount(category), "", "\u00a76\u2726 Toegang: \u00a7eonzesmp.shop.vip", "\u00a7e\u25b6 Klik om VIP Shop te openen") : List.of("\u00a78Premium SMP categorie", "", "\u00a77" + category.desc, "", "\u00a7fItems: \u00a7b" + PremiumShop135.availableCount(category), "", "\u00a7b\u25b6 Klik om te openen");
            List<String> list2 = list;
            Object object3 = PremiumShop135.item(category.icon, category.color + "\u00a7l\u2726 " + category.name + " \u00a78\u2726", list);
            if (object3 == null) continue;
            PremiumShop135.setItem(object2, n2, object3);
            view.catSlots.put(n2, category.id);
        }
        PremiumShop135.setItem(object2, 4, PremiumShop135.item("NETHER_STAR", "\u00a7b\u00a7lOnzeSMP \u00a7fPremium Shop", List.of("\u00a77De complete survival shop.", "\u00a77Fair geprijsd voor een echte SMP.", "\u00a78Zoek direct: \u00a7f/shop <item>", "", "\u00a78Geen Mace \u2022 Geen Elytra \u2022 Geen Dragon Egg")));
        PremiumShop135.setItem(object2, 40, PremiumShop135.item("GOLD_INGOT", "\u00a7e\u00a7lJouw saldo", List.of("\u00a77Beschikbaar: \u00a7a\u20ac" + PremiumShop135.moneyText(object), "", "\u00a78Prijzen stijgen mee met zeldzaamheid.")));
        PremiumShop135.setItem(object2, 42, PremiumShop135.item("EMERALD", "\u00a7a\u00a7lKoop & verkoop", List.of("\u00a7bKlik op een item \u00a78\u2022 \u00a7fKies daarna je aantal", "\u00a7fBeschikbaar: \u00a7b1 \u00a78\u2022 \u00a7b5 \u00a78\u2022 \u00a7b10 \u00a78\u2022 \u00a7b32 \u00a78\u2022 \u00a7b64", "", "\u00a77Daarna kies je netjes kopen of verkopen.", "\u00a77Gear is koop-only om custom-item exploits te voorkomen.")));
        VIEWS.put(PremiumShop135.uuid(object), view);
        PremiumShop135.invoke1ByName(object, "openInventory", object2);
        PremiumShop135.play(object, "block.ender_chest.open", 0.7f, 1.2f);
    }

    private static void openCategory(Object object, Category category, int n) throws Throwable {
        if (category == null) {
            PremiumShop135.openMain(object);
            return;
        }
        if ("vip".equals(category.id) && !PremiumShop135.isContentMaker(object)) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDeze shop vereist de permissie \u00a76onzesmp.shop.vip\u00a7c.");
            PremiumShop135.play(object, "entity.villager.no", 0.8f, 0.9f);
            PremiumShop135.openMain(object);
            return;
        }
        List<PremiumShop135$Entry> list = PremiumShop135.available(category);
        int n2 = PremiumShop135.maxPage(category);
        if (n < 0) {
            n = 0;
        }
        if (n > n2) {
            n = n2;
        }
        Object object2 = PremiumShop135.createInventory(54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 " + category.color + category.name + " \u00a7fShop");
        if ("vip".equals(category.id)) {
            PremiumShop135.fillVipFrame(object2);
        } else {
            PremiumShop135.fillFrame(object2);
        }
        View view = new View(false, category.id, n);
        PremiumShop135.setItem(object2, 4, PremiumShop135.item(category.icon, category.color + "\u00a7l\u2726 " + category.name + " \u00a78\u2726", "vip".equals(category.id) ? List.of("\u00a76\u00a7lCONTENT MAKER EXCLUSIVE", "\u00a77" + category.desc, "", "\u00a7fSaldo: \u00a7a\u20ac" + PremiumShop135.moneyText(object), "\u00a7fPagina: \u00a76" + (n + 1) + "\u00a78/\u00a76" + (n2 + 1), "", "\u00a78Alle VIP-items zijn buy-only.") : List.of("\u00a77" + category.desc, "", "\u00a7fSaldo: \u00a7a\u20ac" + PremiumShop135.moneyText(object), "\u00a7fPagina: \u00a7b" + (n + 1) + "\u00a78/\u00a7b" + (n2 + 1))));
        int[] nArray = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
        int n3 = n * nArray.length;
        for (int i = 0; i < nArray.length && n3 + i < list.size(); ++i) {
            PremiumShop135$Entry premiumShop135$Entry = list.get(n3 + i);
            Object object3 = PremiumShop135.preview(premiumShop135$Entry, category);
            if (object3 == null) continue;
            PremiumShop135.setItem(object2, nArray[i], object3);
            view.itemSlots.put(nArray[i], premiumShop135$Entry);
        }
        if (n > 0) {
            PremiumShop135.setItem(object2, 45, PremiumShop135.item("ARROW", "\u00a7b\u00a7l\u2190 Vorige pagina", List.of("\u00a77Pagina \u00a7f" + n + " \u00a77van \u00a7f" + (n2 + 1))));
        }
        PremiumShop135.setItem(object2, 49, PremiumShop135.item("OAK_DOOR", "\u00a7c\u00a7l\u2190 Terug naar Shop", List.of("\u00a77Terug naar alle categorie\u00ebn.")));
        if (n < n2) {
            PremiumShop135.setItem(object2, 53, PremiumShop135.item("ARROW", "\u00a7b\u00a7lVolgende pagina \u2192", List.of("\u00a77Pagina \u00a7f" + (n + 2) + " \u00a77van \u00a7f" + (n2 + 1))));
        }
        VIEWS.put(PremiumShop135.uuid(object), view);
        PremiumShop135.invoke1ByName(object, "openInventory", object2);
    }

    private static void openQuantity(Object object, Category category, PremiumShop135$Entry premiumShop135$Entry, int n) throws Throwable {
        Object object2 = PremiumShop135.createInventory(54, "\u00a7b\u00a7lOnzeSMP \u00a78\u2022 \u00a7fAantal kiezen");
        PremiumShop135.fillFrame(object2);
        View view = new View(false, true, category.id, n, premiumShop135$Entry);
        PremiumShop135.setItem(object2, 4, PremiumShop135.item("NETHER_STAR", "\u00a7b\u00a7lOnzeSMP \u00a7fShop", List.of("\u00a77Kies hoeveel je wilt kopen of verkopen.", "", "\u00a7fSaldo: \u00a7a\u20ac" + PremiumShop135.moneyText(object))));
        PremiumShop135.setItem(object2, 13, PremiumShop135.item(premiumShop135$Entry.material, category.color + "\u00a7l" + PremiumShop135.pretty(premiumShop135$Entry.material), List.of("\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500", "\u00a77Koop per stuk: \u00a7a\u20ac" + PremiumShop135.price(premiumShop135$Entry.buy), premiumShop135$Entry.sell > 0.0 ? "\u00a77Verkoop per stuk: \u00a76\u20ac" + PremiumShop135.price(premiumShop135$Entry.sell) : "\u00a77Verkoop: \u00a7cNiet beschikbaar", "", "\u00a7fKies hieronder een hoeveelheid.", "\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500")));
        for (int i = 0; i < QUANTITIES.length; ++i) {
            int n2 = QUANTITIES[i];
            PremiumShop135.setItem(object2, BUY_SLOTS[i], PremiumShop135.item(i < 3 ? "LIME_DYE" : "EMERALD", "\u00a7a\u00a7lKOOP \u00a7f" + n2 + "x", List.of("\u00a77Totaal: \u00a7a\u20ac" + PremiumShop135.price(premiumShop135$Entry.buy * (double)n2), "", "\u00a7a\u25b6 Klik om " + n2 + "x te kopen")));
            if (premiumShop135$Entry.sell > 0.0) {
                PremiumShop135.setItem(object2, SELL_SLOTS[i], PremiumShop135.item(i < 3 ? "ORANGE_DYE" : "GOLD_INGOT", "\u00a76\u00a7lVERKOOP \u00a7f" + n2 + "x", List.of("\u00a77Opbrengst: \u00a7a\u20ac" + PremiumShop135.price(premiumShop135$Entry.sell * (double)n2), "", "\u00a76\u25b6 Klik om " + n2 + "x te verkopen")));
                continue;
            }
            PremiumShop135.setItem(object2, SELL_SLOTS[i], PremiumShop135.item("GRAY_DYE", "\u00a78Verkoop niet beschikbaar", List.of("\u00a77Dit item is buy-only.")));
        }
        PremiumShop135.setItem(object2, 40, PremiumShop135.item("GOLD_INGOT", "\u00a7e\u00a7lJouw saldo", List.of("\u00a77Beschikbaar: \u00a7a\u20ac" + PremiumShop135.moneyText(object))));
        PremiumShop135.setItem(object2, 49, PremiumShop135.item("OAK_DOOR", "\u00a7c\u00a7l\u2190 Terug", List.of("\u00a77Terug naar \u00a7f" + category.name + "\u00a77.")));
        VIEWS.put(PremiumShop135.uuid(object), view);
        PremiumShop135.invoke1ByName(object, "openInventory", object2);
        PremiumShop135.play(object, "ui.button.click", 0.7f, 1.2f);
    }

    private static Object preview(PremiumShop135$Entry premiumShop135$Entry, Category category) throws Throwable {
        if (PremiumShop135.material(premiumShop135$Entry.material) == null) {
            return null;
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        if ("vip".equals(category.id)) {
            arrayList.add("\u00a76\u00a7l\u2726 CONTENT MAKER VIP \u2726");
            arrayList.add("\u00a78Exclusief verkrijgbaar in deze shop.");
            arrayList.add("");
        }
        arrayList.add("\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        arrayList.add("\u00a77Koopprijs: \u00a7a\u20ac" + PremiumShop135.price(premiumShop135$Entry.buy) + " \u00a78/per stuk");
        arrayList.add((String)(premiumShop135$Entry.sell > 0.0 ? "\u00a77Verkoopprijs: \u00a76\u20ac" + PremiumShop135.price(premiumShop135$Entry.sell) + " \u00a78/per stuk" : "\u00a77Verkoopprijs: \u00a7cNiet beschikbaar"));
        arrayList.add("");
        arrayList.add("\u00a7b\u25b6 KLIK \u00a78\u2022 \u00a7fKies je hoeveelheid");
        arrayList.add("\u00a77Opties: \u00a7f1 \u00a78\u2022 \u00a7f5 \u00a78\u2022 \u00a7f10 \u00a78\u2022 \u00a7f32 \u00a78\u2022 \u00a7f64");
        arrayList.add("\u00a78\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        return PremiumShop135.item(premiumShop135$Entry.material, category.color + "\u00a7l" + PremiumShop135.pretty(premiumShop135$Entry.material), arrayList);
    }

    private static void buyOriginal192(Object object, PremiumShop135$Entry premiumShop135$Entry, Object object2, int n) throws Throwable {
        Map map;
        double d = premiumShop135$Entry.buy * (double)n;
        double d2 = PremiumShop135.getMoney(object);
        if (d2 + 1.0E-4 < d) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cNiet genoeg geld. \u00a77Je hebt \u00a7f\u20ac" + PremiumShop135.price(d2) + "\u00a77, nodig: \u00a7f\u20ac" + PremiumShop135.price(d) + "\u00a77.");
            PremiumShop135.play(object, "entity.villager.no", 0.8f, 1.0f);
            return;
        }
        if (!PremiumShop135.canFit(object, object2, n)) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe inventory heeft niet genoeg ruimte.");
            PremiumShop135.play(object, "entity.villager.no", 0.8f, 1.0f);
            return;
        }
        if (!PremiumShop135.withdraw(object, d)) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cBetaling mislukt. Probeer het opnieuw.");
            return;
        }
        Object object3 = PremiumShop135.invoke0(object, "getInventory");
        Object object4 = ShopSecurity154.invoke1ByNameAtomic(object3, "addItem", PremiumShop135.arrayOfStacks(object2, n));
        if (object4 instanceof Map && !(map = (Map)object4).isEmpty()) {
            PremiumShop135.deposit(object, d);
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cInventory veranderde tijdens de aankoop. Geld is teruggestort.");
            return;
        }
        PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Je kocht \u00a7b" + n + "x \u00a7f" + PremiumShop135.pretty(premiumShop135$Entry.material) + " \u00a77voor \u00a7a\u20ac" + PremiumShop135.price(d) + "\u00a77.");
        PremiumShop135.play(object, "entity.experience_orb.pickup", 0.8f, 1.35f);
    }

    private static void sell(Object object, PremiumShop135$Entry premiumShop135$Entry, Object object2, int n) throws Throwable {
        if (premiumShop135$Entry.sell <= 0.0) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cDit item kan niet aan de shop worden verkocht.");
            return;
        }
        int n2 = PremiumShop135.countPlain(object, premiumShop135$Entry.material);
        if (n2 < n) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cJe hebt niet genoeg normale \u00a7f" + PremiumShop135.pretty(premiumShop135$Entry.material) + "\u00a7c. \u00a77Custom items tellen niet mee.");
            PremiumShop135.play(object, "entity.villager.no", 0.8f, 1.0f);
            return;
        }
        if (!PremiumShop135.removePlain(object, premiumShop135$Entry.material, n)) {
            PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77\u00a7cVerkoop kon niet worden uitgevoerd.");
            return;
        }
        double d = premiumShop135$Entry.sell * (double)n;
        PremiumShop135.deposit(object, d);
        PremiumShop135.send(object, "\u00a7b\u00a7lOnzeSMP \u00a78\u00bb \u00a77Je verkocht \u00a7e" + n + "x \u00a7f" + PremiumShop135.pretty(premiumShop135$Entry.material) + " \u00a77voor \u00a7a\u20ac" + PremiumShop135.price(d) + "\u00a77.");
        PremiumShop135.play(object, "entity.experience_orb.pickup", 0.8f, 1.1f);
    }

    private static boolean canFit(Object object, Object object2, int n) {
        try {
            Object object3 = PremiumShop135.invoke0(object, "getInventory");
            Object object4 = PremiumShop135.invoke0(object3, "getStorageContents");
            int n2 = PremiumShop135.maxStack(object2);
            int n3 = 0;
            if (object4 instanceof Object[]) {
                Object[] objectArray;
                for (Object object5 : objectArray = (Object[])object4) {
                    if (object5 == null) {
                        n3 += n2;
                        continue;
                    }
                    Object object6 = PremiumShop135.invoke0(object5, "getType");
                    if (String.valueOf(object6).equals(String.valueOf(object2)) && !((Boolean)PremiumShop135.invoke0(object5, "hasItemMeta")).booleanValue()) {
                        int n4 = ((Number)PremiumShop135.invoke0(object5, "getAmount")).intValue();
                        n3 += Math.max(0, n2 - n4);
                    }
                    if (n3 < n) continue;
                    return true;
                }
            }
            return n3 >= n;
        }
        catch (Throwable throwable) {
            return false;
        }
    }

    private static int countPlain(Object object, String string) {
        try {
            Object object2 = PremiumShop135.invoke0(object, "getInventory");
            Object object3 = PremiumShop135.invoke0(object2, "getStorageContents");
            int n = 0;
            if (object3 instanceof Object[]) {
                Object[] objectArray;
                for (Object object4 : objectArray = (Object[])object3) {
                    if (object4 == null || !String.valueOf(PremiumShop135.invoke0(object4, "getType")).equals(string) || ((Boolean)PremiumShop135.invoke0(object4, "hasItemMeta")).booleanValue()) continue;
                    n += ((Number)PremiumShop135.invoke0(object4, "getAmount")).intValue();
                }
            }
            return n;
        }
        catch (Throwable throwable) {
            return 0;
        }
    }

    private static boolean removePlain(Object object, String string, int n) {
        try {
            Object object2 = PremiumShop135.invoke0(object, "getInventory");
            int n2 = ((Number)PremiumShop135.invoke0(object2, "getSize")).intValue();
            int n3 = n;
            for (int i = 0; i < n2 && n3 > 0; ++i) {
                Object object3 = PremiumShop135.invoke1(object2, "getItem", Integer.TYPE, i);
                if (object3 == null || !String.valueOf(PremiumShop135.invoke0(object3, "getType")).equals(string) || ((Boolean)PremiumShop135.invoke0(object3, "hasItemMeta")).booleanValue()) continue;
                int n4 = ((Number)PremiumShop135.invoke0(object3, "getAmount")).intValue();
                if (n4 <= n3) {
                    n3 -= n4;
                    PremiumShop135.invoke2ByName(object2, "setItem", i, null);
                    continue;
                }
                PremiumShop135.invoke1(object3, "setAmount", Integer.TYPE, n4 - n3);
                PremiumShop135.invoke2ByName(object2, "setItem", i, object3);
                n3 = 0;
            }
            return n3 == 0;
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Sell remove fout: " + PremiumShop135.err(throwable), true);
            return false;
        }
    }

    private static Object economyManager() throws Throwable {
        Field field = PremiumShop135.findField(plugin.getClass(), "economyManager");
        if (field == null) {
            throw new NoSuchFieldException("economyManager");
        }
        field.setAccessible(true);
        Object object = field.get(plugin);
        if (object == null) {
            throw new IllegalStateException("EconomyManager niet geladen");
        }
        return object;
    }

    private static double getMoney(Object object) {
        try {
            return ((Number)PremiumShop135.invokeOneCompatible(PremiumShop135.economyManager(), "getMoney", object)).doubleValue();
        }
        catch (Throwable throwable) {
            return 0.0;
        }
    }

    private static boolean withdraw(Object object, double d) {
        try {
            return (Boolean)PremiumShop135.invokeTwoCompatible(PremiumShop135.economyManager(), "withdraw", object, d);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop withdraw fout: " + PremiumShop135.err(throwable), true);
            return false;
        }
    }

    private static void deposit(Object object, double d) {
        try {
            PremiumShop135.invokeTwoCompatible(PremiumShop135.economyManager(), "deposit", object, d);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop deposit fout: " + PremiumShop135.err(throwable), true);
        }
    }

    private static String moneyText(Object object) {
        return PremiumShop135.price(PremiumShop135.getMoney(object));
    }

    private static void fillVipFrame(Object object) throws Throwable {
        int[] nArray = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53};
        String[] stringArray = new String[]{"YELLOW_STAINED_GLASS_PANE", "ORANGE_STAINED_GLASS_PANE", "PURPLE_STAINED_GLASS_PANE"};
        for (int n : nArray) {
            Object object2 = PremiumShop135.item(stringArray[Math.floorMod(n, 3)], "\u00a76", List.of());
            if (object2 == null) continue;
            PremiumShop135.setItem(object, n, object2);
        }
    }

    private static void fillFrame(Object object) throws Throwable {
        int[] nArray = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 17, 18, 26, 27, 35, 36, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53};
        for (int n : nArray) {
            String string = n % 3 == 0 ? "CYAN_STAINED_GLASS_PANE" : (n % 3 == 1 ? "LIGHT_BLUE_STAINED_GLASS_PANE" : "BLUE_STAINED_GLASS_PANE");
            Object object2 = PremiumShop135.item(string, "\u00a7b", List.of());
            if (object2 == null) continue;
            PremiumShop135.setItem(object, n, object2);
        }
    }

    private static List<PremiumShop135$Entry> available(Category category) {
        ArrayList<PremiumShop135$Entry> arrayList = new ArrayList<PremiumShop135$Entry>();
        for (PremiumShop135$Entry premiumShop135$Entry : category.items) {
            if (PremiumShop135.material(premiumShop135$Entry.material) == null) continue;
            arrayList.add(premiumShop135$Entry);
        }
        return arrayList;
    }

    private static int availableCount(Category category) {
        return PremiumShop135.available(category).size();
    }

    private static int maxPage(Category category) {
        int n = PremiumShop135.availableCount(category);
        return Math.max(0, (n - 1) / 28);
    }

    private static String categoryId(String string) {
        String string2 = string.toLowerCase(Locale.ROOT).replace("_", "-");
        if (CATS.containsKey(string2)) {
            return string2;
        }
        for (Category category : CATS.values()) {
            if (!category.name.toLowerCase(Locale.ROOT).replace(" & ", "-").replace(" ", "-").startsWith(string2)) continue;
            return category.id;
        }
        return null;
    }

    private static Category category(String string) {
        Category category = CATS.get(string);
        return category != null ? category : SEARCH.get(string);
    }

    private static boolean openSearch(Object object, String string) {
        String string2 = string.toLowerCase(Locale.ROOT).replace('_', ' ').trim();
        String[] stringArray = string2.split("\\s+");
        ArrayList<PremiumShop135$Entry> arrayList = new ArrayList<PremiumShop135$Entry>();
        HashSet<String> hashSet = new HashSet<String>();
        for (Category category2 : CATS.values()) {
            if ("vip".equals(category2.id) && !PremiumShop135.isContentMaker(object)) continue;
            for (PremiumShop135$Entry premiumShop135$Entry : category2.items) {
                if (PremiumShop135.material(premiumShop135$Entry.material) == null || !hashSet.add(premiumShop135$Entry.material)) continue;
                String string3 = (premiumShop135$Entry.material + " " + PremiumShop135.pretty(premiumShop135$Entry.material)).toLowerCase(Locale.ROOT).replace('_', ' ');
                boolean bl = true;
                for (String string4 : stringArray) {
                    if (string3.contains(string4)) continue;
                    bl = false;
                    break;
                }
                if (!bl) continue;
                arrayList.add(premiumShop135$Entry);
            }
        }
        if (arrayList.isEmpty()) {
            return false;
        }
        if (SEARCH.size() > 30) {
            SEARCH.clear();
        }
        String string5 = "__search_" + Integer.toHexString(string2.hashCode());
        Category category2 = new Category(string5, "Zoek: " + string, "COMPASS", "\u00a7e", "Resultaten voor \"" + string + "\"");
        category2.items.addAll(arrayList);
        SEARCH.put(string5, category2);
        try {
            PremiumShop135.openCategory(object, category2, 0);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop zoekfunctie fout: " + PremiumShop135.err(throwable), true);
            return false;
        }
        return true;
    }

    private static boolean isContentMaker(Object object) {
        return CreatorAccess.allowed(object);
    }

    private static boolean isContentMakerGroup(String string) {
        String string2 = String.valueOf(string).toLowerCase(Locale.ROOT).trim().replace('_', '-').replace(' ', '-');
        return string2.equals("content-maker") || string2.equals("content-makers") || string2.equals("contentmaker") || string2.equals("contentmakers") || string2.equals("content-creator") || string2.equals("content-creators") || string2.equals("contentcreator") || string2.equals("contentcreators");
    }

    private static synchronized Object luckPermsHook() {
        if (luckPermsHook != null) {
            return luckPermsHook;
        }
        try {
            Class<?> clazz = Class.forName("onzesmp.plugin.hooks.LuckPermsHook", true, plugin.getClass().getClassLoader());
            Constructor<?> constructor = null;
            for (Constructor<?> constructor2 : clazz.getConstructors()) {
                if (constructor2.getParameterCount() != 1 || !constructor2.getParameterTypes()[0].isAssignableFrom(plugin.getClass())) continue;
                constructor = constructor2;
                break;
            }
            if (constructor == null) {
                for (Constructor<?> constructor2 : clazz.getConstructors()) {
                    if (constructor2.getParameterCount() != 1) continue;
                    constructor = constructor2;
                    break;
                }
            }
            if (constructor == null) {
                return null;
            }
            Object t = constructor.newInstance(plugin);
            try {
                PremiumShop135.invoke0(t, "hook");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            luckPermsHook = t;
            return t;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static Object material(String string) {
        try {
            Class<?> clazz = Class.forName("org.bukkit.Material", true, plugin.getClass().getClassLoader());
            return Enum.valueOf((Class)clazz, string);
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    private static int maxStack(Object object) {
        try {
            Object object2 = PremiumShop135.newStack(object, 1);
            return ((Number)PremiumShop135.invoke0(object2, "getMaxStackSize")).intValue();
        }
        catch (Throwable throwable) {
            return 64;
        }
    }

    private static Object newStack(Object object, int n) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Material", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.ItemStack", true, classLoader);
        try {
            return clazz2.getConstructor(clazz, Integer.TYPE).newInstance(object, n);
        }
        catch (NoSuchMethodException noSuchMethodException) {
            Object obj = clazz2.getConstructor(clazz).newInstance(object);
            PremiumShop135.invoke1(obj, "setAmount", Integer.TYPE, n);
            return obj;
        }
    }

    private static Object arrayOf(Object object) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack", true, plugin.getClass().getClassLoader());
        Object object2 = Array.newInstance(clazz, 1);
        Array.set(object2, 0, object);
        return object2;
    }

    private static Object arrayOfStacks(Object object, int n) throws Throwable {
        Class<?> clazz = Class.forName("org.bukkit.inventory.ItemStack", true, plugin.getClass().getClassLoader());
        int n2 = Math.max(1, PremiumShop135.maxStack(object));
        int n3 = (n + n2 - 1) / n2;
        Object object2 = Array.newInstance(clazz, n3);
        int n4 = n;
        for (int i = 0; i < n3; ++i) {
            int n5 = Math.min(n2, n4);
            Array.set(object2, i, PremiumShop135.newStack(object, n5));
            n4 -= n5;
        }
        return object2;
    }

    private static Object item(String string, String string2, List<String> list) throws Throwable {
        Object object = PremiumShop135.material(string);
        if (object == null) {
            return null;
        }
        Object object2 = PremiumShop135.newStack(object, 1);
        Object object3 = PremiumShop135.invoke0(object2, "getItemMeta");
        if (object3 != null) {
            ClassLoader classLoader = plugin.getClass().getClassLoader();
            Class<?> clazz = Class.forName("org.bukkit.inventory.meta.ItemMeta", true, classLoader);
            clazz.getMethod("setDisplayName", String.class).invoke(object3, string2);
            try {
                clazz.getMethod("setLore", List.class).invoke(object3, list);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            PremiumShop135.invoke1ByName(object2, "setItemMeta", object3);
        }
        return object2;
    }

    private static Object createInventory(int n, String string) throws Throwable {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        Class<?> clazz = Class.forName("org.bukkit.Bukkit", true, classLoader);
        Class<?> clazz2 = Class.forName("org.bukkit.inventory.InventoryHolder", true, classLoader);
        Object obj = Class.forName("onzesmp.plugin.extra.PremiumShopHolder140", true, classLoader).getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals("createInventory") || method.getParameterCount() != 3 || !method.getParameterTypes()[0].isAssignableFrom(clazz2) || method.getParameterTypes()[1] != Integer.TYPE || method.getParameterTypes()[2] != String.class) continue;
            Object object = method.invoke(null, obj, n, string);
            PremiumShop135.invoke1ByName(obj, "bind", object);
            return object;
        }
        throw new NoSuchMethodException("Bukkit.createInventory(InventoryHolder,int,String)");
    }

    private static void setItem(Object object, int n, Object object2) throws Throwable {
        if (object2 == null) {
            return;
        }
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals("setItem") || method.getParameterCount() != 2) continue;
            method.invoke(object, n, object2);
            return;
        }
    }

    private static String pretty(String string) {
        String[] stringArray = string.toLowerCase(Locale.ROOT).split("_");
        StringBuilder stringBuilder = new StringBuilder();
        for (String string2 : stringArray) {
            if (stringBuilder.length() > 0) {
                stringBuilder.append(' ');
            }
            stringBuilder.append(Character.toUpperCase(string2.charAt(0))).append(string2.substring(1));
        }
        return stringBuilder.toString();
    }

    private static String price(double d) {
        if (Math.abs(d - Math.rint(d)) < 1.0E-5) {
            String string = String.format(Locale.US, "%,.0f", d);
            return string.replace(',', '.');
        }
        String string = String.format(Locale.US, "%,.2f", d);
        return string.replace(',', 'X').replace('.', ',').replace('X', '.');
    }

    private static boolean isPlayer(Object object) {
        return object != null && PremiumShop135.implementsName(object.getClass(), "org.bukkit.entity.Player");
    }

    private static boolean implementsName(Class<?> clazz, String string) {
        if (clazz == null) {
            return false;
        }
        for (Class<?> clazz2 : clazz.getInterfaces()) {
            if (!clazz2.getName().equals(string) && !PremiumShop135.implementsName(clazz2, string)) continue;
            return true;
        }
        return PremiumShop135.implementsName(clazz.getSuperclass(), string);
    }

    private static String uuid(Object object) {
        try {
            return String.valueOf(PremiumShop135.invoke0(object, "getUniqueId"));
        }
        catch (Throwable throwable) {
            return "";
        }
    }

    private static void send(Object object, String string) {
        string = Theme196.style(string);
        try {
            PremiumShop135.invoke1(object, "sendMessage", String.class, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void play(Object object, String string, float f, float f2) {
        try {
            Object object2 = PremiumShop135.invoke0(object, "getLocation");
            for (Method method : object.getClass().getMethods()) {
                if (!method.getName().equals("playSound") || method.getParameterCount() != 4 || method.getParameterTypes()[1] != String.class) continue;
                method.invoke(object, object2, string, Float.valueOf(f), Float.valueOf(f2));
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Object getCommand(String string) throws Exception {
        return plugin.getClass().getMethod("getCommand", String.class).invoke(plugin, string);
    }

    private static Field findField(Class<?> clazz, String string) {
        for (Class<?> clazz2 = clazz; clazz2 != null; clazz2 = clazz2.getSuperclass()) {
            try {
                return clazz2.getDeclaredField(string);
            }
            catch (NoSuchFieldException noSuchFieldException) {
                continue;
            }
        }
        return null;
    }

    private static Object invoke0(Object object, String string) throws Throwable {
        Method method = PremiumShop135.findByName(object.getClass(), string, 0);
        if (method == null) {
            throw new NoSuchMethodException(string);
        }
        return PremiumShop135.unwrap(method, object, new Object[0]);
    }

    private static Object invoke1(Object object, String string, Class<?> clazz, Object object2) throws Throwable {
        Method method = object.getClass().getMethod(string, clazz);
        return PremiumShop135.unwrap(method, object, new Object[]{object2});
    }

    private static Object invoke1ByName(Object object, String string, Object object2) throws Throwable {
        return PremiumShop135.invokeOneCompatible(object, string, object2);
    }

    private static Object invoke2ByName(Object object, String string, Object object2, Object object3) throws Throwable {
        return PremiumShop135.invokeTwoCompatible(object, string, object2, object3);
    }

    private static Object invokeOneCompatible(Object object, String string, Object object2) throws Throwable {
        IllegalArgumentException illegalArgumentException = null;
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 1 || !PremiumShop135.compatible(method.getParameterTypes()[0], object2)) continue;
            try {
                return PremiumShop135.unwrap(method, object, new Object[]{object2});
            }
            catch (IllegalArgumentException illegalArgumentException2) {
                illegalArgumentException = illegalArgumentException2;
            }
        }
        if (illegalArgumentException != null) {
            throw illegalArgumentException;
        }
        throw new NoSuchMethodException(string);
    }

    private static Object invokeTwoCompatible(Object object, String string, Object object2, Object object3) throws Throwable {
        IllegalArgumentException illegalArgumentException = null;
        for (Method method : object.getClass().getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != 2 || !PremiumShop135.compatible(method.getParameterTypes()[0], object2) || !PremiumShop135.compatible(method.getParameterTypes()[1], object3)) continue;
            try {
                return PremiumShop135.unwrap(method, object, new Object[]{object2, object3});
            }
            catch (IllegalArgumentException illegalArgumentException2) {
                illegalArgumentException = illegalArgumentException2;
            }
        }
        if (illegalArgumentException != null) {
            throw illegalArgumentException;
        }
        throw new NoSuchMethodException(string);
    }

    private static boolean compatible(Class<?> clazz, Object object) {
        if (object == null) {
            return !clazz.isPrimitive();
        }
        Class<?> clazz2 = clazz.isPrimitive() ? PremiumShop135.boxed(clazz) : clazz;
        return clazz2.isInstance(object);
    }

    private static Class<?> boxed(Class<?> clazz) {
        if (clazz == Boolean.TYPE) {
            return Boolean.class;
        }
        if (clazz == Byte.TYPE) {
            return Byte.class;
        }
        if (clazz == Short.TYPE) {
            return Short.class;
        }
        if (clazz == Integer.TYPE) {
            return Integer.class;
        }
        if (clazz == Long.TYPE) {
            return Long.class;
        }
        if (clazz == Float.TYPE) {
            return Float.class;
        }
        if (clazz == Double.TYPE) {
            return Double.class;
        }
        if (clazz == Character.TYPE) {
            return Character.class;
        }
        return clazz;
    }

    private static Object unwrap(Method method, Object object, Object[] objectArray) throws Throwable {
        try {
            return method.invoke(object, objectArray);
        }
        catch (InvocationTargetException invocationTargetException) {
            throw invocationTargetException.getCause();
        }
    }

    private static Method findByName(Class<?> clazz, String string, int n) {
        for (Method method : clazz.getMethods()) {
            if (!method.getName().equals(string) || method.getParameterCount() != n) continue;
            return method;
        }
        return null;
    }

    private static void invoke1ByType(Object object, String string, Class<?> clazz, Object object2) throws Exception {
        object.getClass().getMethod(string, clazz).invoke(object, object2);
    }

    private static Object objectMethod(Object object, Method method, Object[] objectArray, String string) {
        return switch (method.getName()) {
            case "toString" -> string;
            case "hashCode" -> System.identityHashCode(object);
            case "equals" -> object == (objectArray == null ? null : objectArray[0]);
            default -> null;
        };
    }

    private static String strip(String string) {
        return string == null ? "" : string.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
    }

    private static String err(Throwable throwable) {
        InvocationTargetException invocationTargetException;
        Throwable throwable2 = throwable instanceof InvocationTargetException && (invocationTargetException = (InvocationTargetException)throwable).getCause() != null ? invocationTargetException.getCause() : throwable;
        return throwable2.getClass().getSimpleName() + ": " + String.valueOf(throwable2.getMessage());
    }

    private static void log(String string, boolean bl) {
        try {
            Object object = PremiumShop135.invoke0(plugin, "getLogger");
            Method method = object.getClass().getMethod(bl ? "warning" : "info", String.class);
            method.invoke(object, string);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static void buy(Object object, PremiumShop135$Entry premiumShop135$Entry, Object object2, int n) throws Throwable {
        CreatorAccess.checkBuy(object, premiumShop135$Entry);
        PremiumShop135.buyOriginal192(object, premiumShop135$Entry, object2, n);
    }

    private static /* synthetic */ void lambda$onClickDirect$0(PremiumShop135$Entry premiumShop135$Entry, boolean bl, Object object, int n, Category category, int n2) {
        try {
            Object object2 = PremiumShop135.material(premiumShop135$Entry.material);
            if (object2 == null) {
                return;
            }
            if (bl) {
                PremiumShop135.sell(object, premiumShop135$Entry, object2, n);
            } else {
                PremiumShop135.buy(object, premiumShop135$Entry, object2, n);
            }
            PremiumShop135.openQuantity(object, category, premiumShop135$Entry, n2);
        }
        catch (Throwable throwable) {
            PremiumShop135.log("Shop hoeveelheid-transactie fout: " + PremiumShop135.err(throwable), true);
        }
    }

    static {
        QUANTITIES = new int[]{1, 5, 10, 32, 64};
        BUY_SLOTS = new int[]{19, 20, 21, 22, 23};
        SELL_SLOTS = new int[]{28, 29, 30, 31, 32};
    }

    private static final class Category {
        final String id;
        final String name;
        final String icon;
        final String color;
        final String desc;
        final List<PremiumShop135$Entry> items = new ArrayList<PremiumShop135$Entry>();

        Category(String string, String string2, String string3, String string4, String string5) {
            this.id = string;
            this.name = string2;
            this.icon = string3;
            this.color = string4;
            this.desc = string5;
        }
    }

    private static final class View {
        final boolean main;
        final boolean quantity;
        final String category;
        final int page;
        final PremiumShop135$Entry selected;
        final Map<Integer, String> catSlots = new HashMap<Integer, String>();
        final Map<Integer, PremiumShop135$Entry> itemSlots = new HashMap<Integer, PremiumShop135$Entry>();

        View(boolean bl, String string, int n) {
            this(bl, false, string, n, null);
        }

        View(boolean bl, boolean bl2, String string, int n, PremiumShop135$Entry premiumShop135$Entry) {
            this.main = bl;
            this.quantity = bl2;
            this.category = string;
            this.page = n;
            this.selected = premiumShop135$Entry;
        }
    }
}

