package net.minecraft.world.item;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.InstrumentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

public class CreativeModeTabs {
    public static final CreativeModeTab TAB_BUILDING_BLOCKS = new CreativeModeTab(0, Component.translatable("itemGroup.buildingBlocks")) {
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.BRICKS);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.OAK_LOG);
            output.accept((ItemLike)Items.OAK_WOOD);
            output.accept((ItemLike)Items.STRIPPED_OAK_LOG);
            output.accept((ItemLike)Items.STRIPPED_OAK_WOOD);
            output.accept((ItemLike)Items.OAK_PLANKS);
            output.accept((ItemLike)Items.OAK_STAIRS);
            output.accept((ItemLike)Items.OAK_SLAB);
            output.accept((ItemLike)Items.OAK_FENCE);
            output.accept((ItemLike)Items.OAK_FENCE_GATE);
            output.accept((ItemLike)Items.OAK_DOOR);
            output.accept((ItemLike)Items.OAK_TRAPDOOR);
            output.accept((ItemLike)Items.SPRUCE_LOG);
            output.accept((ItemLike)Items.SPRUCE_WOOD);
            output.accept((ItemLike)Items.STRIPPED_SPRUCE_LOG);
            output.accept((ItemLike)Items.STRIPPED_SPRUCE_WOOD);
            output.accept((ItemLike)Items.SPRUCE_PLANKS);
            output.accept((ItemLike)Items.SPRUCE_STAIRS);
            output.accept((ItemLike)Items.SPRUCE_SLAB);
            output.accept((ItemLike)Items.SPRUCE_FENCE);
            output.accept((ItemLike)Items.SPRUCE_FENCE_GATE);
            output.accept((ItemLike)Items.SPRUCE_DOOR);
            output.accept((ItemLike)Items.SPRUCE_TRAPDOOR);
            output.accept((ItemLike)Items.BIRCH_LOG);
            output.accept((ItemLike)Items.BIRCH_WOOD);
            output.accept((ItemLike)Items.STRIPPED_BIRCH_LOG);
            output.accept((ItemLike)Items.STRIPPED_BIRCH_WOOD);
            output.accept((ItemLike)Items.BIRCH_PLANKS);
            output.accept((ItemLike)Items.BIRCH_STAIRS);
            output.accept((ItemLike)Items.BIRCH_SLAB);
            output.accept((ItemLike)Items.BIRCH_FENCE);
            output.accept((ItemLike)Items.BIRCH_FENCE_GATE);
            output.accept((ItemLike)Items.BIRCH_DOOR);
            output.accept((ItemLike)Items.BIRCH_TRAPDOOR);
            output.accept((ItemLike)Items.JUNGLE_LOG);
            output.accept((ItemLike)Items.JUNGLE_WOOD);
            output.accept((ItemLike)Items.STRIPPED_JUNGLE_LOG);
            output.accept((ItemLike)Items.STRIPPED_JUNGLE_WOOD);
            output.accept((ItemLike)Items.JUNGLE_PLANKS);
            output.accept((ItemLike)Items.JUNGLE_STAIRS);
            output.accept((ItemLike)Items.JUNGLE_SLAB);
            output.accept((ItemLike)Items.JUNGLE_FENCE);
            output.accept((ItemLike)Items.JUNGLE_FENCE_GATE);
            output.accept((ItemLike)Items.JUNGLE_DOOR);
            output.accept((ItemLike)Items.JUNGLE_TRAPDOOR);
            output.accept((ItemLike)Items.ACACIA_LOG);
            output.accept((ItemLike)Items.ACACIA_WOOD);
            output.accept((ItemLike)Items.STRIPPED_ACACIA_LOG);
            output.accept((ItemLike)Items.STRIPPED_ACACIA_WOOD);
            output.accept((ItemLike)Items.ACACIA_PLANKS);
            output.accept((ItemLike)Items.ACACIA_STAIRS);
            output.accept((ItemLike)Items.ACACIA_SLAB);
            output.accept((ItemLike)Items.ACACIA_FENCE);
            output.accept((ItemLike)Items.ACACIA_FENCE_GATE);
            output.accept((ItemLike)Items.ACACIA_DOOR);
            output.accept((ItemLike)Items.ACACIA_TRAPDOOR);
            output.accept((ItemLike)Items.DARK_OAK_LOG);
            output.accept((ItemLike)Items.DARK_OAK_WOOD);
            output.accept((ItemLike)Items.STRIPPED_DARK_OAK_LOG);
            output.accept((ItemLike)Items.STRIPPED_DARK_OAK_WOOD);
            output.accept((ItemLike)Items.DARK_OAK_PLANKS);
            output.accept((ItemLike)Items.DARK_OAK_STAIRS);
            output.accept((ItemLike)Items.DARK_OAK_SLAB);
            output.accept((ItemLike)Items.DARK_OAK_FENCE);
            output.accept((ItemLike)Items.DARK_OAK_FENCE_GATE);
            output.accept((ItemLike)Items.DARK_OAK_DOOR);
            output.accept((ItemLike)Items.DARK_OAK_TRAPDOOR);
            output.accept((ItemLike)Items.MANGROVE_LOG);
            output.accept((ItemLike)Items.MANGROVE_WOOD);
            output.accept((ItemLike)Items.STRIPPED_MANGROVE_LOG);
            output.accept((ItemLike)Items.STRIPPED_MANGROVE_WOOD);
            output.accept((ItemLike)Items.MANGROVE_PLANKS);
            output.accept((ItemLike)Items.MANGROVE_STAIRS);
            output.accept((ItemLike)Items.MANGROVE_SLAB);
            output.accept((ItemLike)Items.MANGROVE_FENCE);
            output.accept((ItemLike)Items.MANGROVE_FENCE_GATE);
            output.accept((ItemLike)Items.MANGROVE_DOOR);
            output.accept((ItemLike)Items.MANGROVE_TRAPDOOR);
            output.accept((ItemLike)Items.BAMBOO_PLANKS);
            output.accept((ItemLike)Items.BAMBOO_MOSAIC);
            output.accept((ItemLike)Items.BAMBOO_STAIRS);
            output.accept((ItemLike)Items.BAMBOO_MOSAIC_STAIRS);
            output.accept((ItemLike)Items.BAMBOO_SLAB);
            output.accept((ItemLike)Items.BAMBOO_MOSAIC_SLAB);
            output.accept((ItemLike)Items.BAMBOO_FENCE);
            output.accept((ItemLike)Items.BAMBOO_FENCE_GATE);
            output.accept((ItemLike)Items.BAMBOO_DOOR);
            output.accept((ItemLike)Items.BAMBOO_TRAPDOOR);
            output.accept((ItemLike)Items.CRIMSON_STEM);
            output.accept((ItemLike)Items.CRIMSON_HYPHAE);
            output.accept((ItemLike)Items.STRIPPED_CRIMSON_STEM);
            output.accept((ItemLike)Items.STRIPPED_CRIMSON_HYPHAE);
            output.accept((ItemLike)Items.CRIMSON_PLANKS);
            output.accept((ItemLike)Items.CRIMSON_STAIRS);
            output.accept((ItemLike)Items.CRIMSON_SLAB);
            output.accept((ItemLike)Items.CRIMSON_FENCE);
            output.accept((ItemLike)Items.CRIMSON_FENCE_GATE);
            output.accept((ItemLike)Items.CRIMSON_DOOR);
            output.accept((ItemLike)Items.CRIMSON_TRAPDOOR);
            output.accept((ItemLike)Items.WARPED_STEM);
            output.accept((ItemLike)Items.WARPED_HYPHAE);
            output.accept((ItemLike)Items.STRIPPED_WARPED_STEM);
            output.accept((ItemLike)Items.STRIPPED_WARPED_HYPHAE);
            output.accept((ItemLike)Items.WARPED_PLANKS);
            output.accept((ItemLike)Items.WARPED_STAIRS);
            output.accept((ItemLike)Items.WARPED_SLAB);
            output.accept((ItemLike)Items.WARPED_FENCE);
            output.accept((ItemLike)Items.WARPED_FENCE_GATE);
            output.accept((ItemLike)Items.WARPED_DOOR);
            output.accept((ItemLike)Items.WARPED_TRAPDOOR);
            output.accept((ItemLike)Items.STONE);
            output.accept((ItemLike)Items.STONE_STAIRS);
            output.accept((ItemLike)Items.STONE_SLAB);
            output.accept((ItemLike)Items.COBBLESTONE);
            output.accept((ItemLike)Items.COBBLESTONE_STAIRS);
            output.accept((ItemLike)Items.COBBLESTONE_SLAB);
            output.accept((ItemLike)Items.COBBLESTONE_WALL);
            output.accept((ItemLike)Items.MOSSY_COBBLESTONE);
            output.accept((ItemLike)Items.MOSSY_COBBLESTONE_STAIRS);
            output.accept((ItemLike)Items.MOSSY_COBBLESTONE_SLAB);
            output.accept((ItemLike)Items.MOSSY_COBBLESTONE_WALL);
            output.accept((ItemLike)Items.SMOOTH_STONE);
            output.accept((ItemLike)Items.SMOOTH_STONE_SLAB);
            output.accept((ItemLike)Items.STONE_BRICKS);
            output.accept((ItemLike)Items.CRACKED_STONE_BRICKS);
            output.accept((ItemLike)Items.STONE_BRICK_STAIRS);
            output.accept((ItemLike)Items.STONE_BRICK_SLAB);
            output.accept((ItemLike)Items.STONE_BRICK_WALL);
            output.accept((ItemLike)Items.CHISELED_STONE_BRICKS);
            output.accept((ItemLike)Items.MOSSY_STONE_BRICKS);
            output.accept((ItemLike)Items.MOSSY_STONE_BRICK_STAIRS);
            output.accept((ItemLike)Items.MOSSY_STONE_BRICK_SLAB);
            output.accept((ItemLike)Items.MOSSY_STONE_BRICK_WALL);
            output.accept((ItemLike)Items.GRANITE);
            output.accept((ItemLike)Items.GRANITE_STAIRS);
            output.accept((ItemLike)Items.GRANITE_SLAB);
            output.accept((ItemLike)Items.GRANITE_WALL);
            output.accept((ItemLike)Items.POLISHED_GRANITE);
            output.accept((ItemLike)Items.POLISHED_GRANITE_STAIRS);
            output.accept((ItemLike)Items.POLISHED_GRANITE_SLAB);
            output.accept((ItemLike)Items.DIORITE);
            output.accept((ItemLike)Items.DIORITE_STAIRS);
            output.accept((ItemLike)Items.DIORITE_SLAB);
            output.accept((ItemLike)Items.DIORITE_WALL);
            output.accept((ItemLike)Items.POLISHED_DIORITE);
            output.accept((ItemLike)Items.POLISHED_DIORITE_STAIRS);
            output.accept((ItemLike)Items.POLISHED_DIORITE_SLAB);
            output.accept((ItemLike)Items.ANDESITE);
            output.accept((ItemLike)Items.ANDESITE_STAIRS);
            output.accept((ItemLike)Items.ANDESITE_SLAB);
            output.accept((ItemLike)Items.ANDESITE_WALL);
            output.accept((ItemLike)Items.POLISHED_ANDESITE);
            output.accept((ItemLike)Items.POLISHED_ANDESITE_STAIRS);
            output.accept((ItemLike)Items.POLISHED_ANDESITE_SLAB);
            output.accept((ItemLike)Items.DEEPSLATE);
            output.accept((ItemLike)Items.COBBLED_DEEPSLATE);
            output.accept((ItemLike)Items.COBBLED_DEEPSLATE_STAIRS);
            output.accept((ItemLike)Items.COBBLED_DEEPSLATE_SLAB);
            output.accept((ItemLike)Items.COBBLED_DEEPSLATE_WALL);
            output.accept((ItemLike)Items.CHISELED_DEEPSLATE);
            output.accept((ItemLike)Items.POLISHED_DEEPSLATE);
            output.accept((ItemLike)Items.POLISHED_DEEPSLATE_STAIRS);
            output.accept((ItemLike)Items.POLISHED_DEEPSLATE_SLAB);
            output.accept((ItemLike)Items.POLISHED_DEEPSLATE_WALL);
            output.accept((ItemLike)Items.DEEPSLATE_BRICKS);
            output.accept((ItemLike)Items.CRACKED_DEEPSLATE_BRICKS);
            output.accept((ItemLike)Items.DEEPSLATE_BRICK_STAIRS);
            output.accept((ItemLike)Items.DEEPSLATE_BRICK_SLAB);
            output.accept((ItemLike)Items.DEEPSLATE_BRICK_WALL);
            output.accept((ItemLike)Items.DEEPSLATE_TILES);
            output.accept((ItemLike)Items.CRACKED_DEEPSLATE_TILES);
            output.accept((ItemLike)Items.DEEPSLATE_TILE_STAIRS);
            output.accept((ItemLike)Items.DEEPSLATE_TILE_SLAB);
            output.accept((ItemLike)Items.DEEPSLATE_TILE_WALL);
            output.accept((ItemLike)Items.REINFORCED_DEEPSLATE);
            output.accept((ItemLike)Items.BRICKS);
            output.accept((ItemLike)Items.BRICK_STAIRS);
            output.accept((ItemLike)Items.BRICK_SLAB);
            output.accept((ItemLike)Items.BRICK_WALL);
            output.accept((ItemLike)Items.PACKED_MUD);
            output.accept((ItemLike)Items.MUD_BRICKS);
            output.accept((ItemLike)Items.MUD_BRICK_STAIRS);
            output.accept((ItemLike)Items.MUD_BRICK_SLAB);
            output.accept((ItemLike)Items.MUD_BRICK_WALL);
            output.accept((ItemLike)Items.SANDSTONE);
            output.accept((ItemLike)Items.SANDSTONE_STAIRS);
            output.accept((ItemLike)Items.SANDSTONE_SLAB);
            output.accept((ItemLike)Items.SANDSTONE_WALL);
            output.accept((ItemLike)Items.CHISELED_SANDSTONE);
            output.accept((ItemLike)Items.SMOOTH_SANDSTONE);
            output.accept((ItemLike)Items.SMOOTH_SANDSTONE_STAIRS);
            output.accept((ItemLike)Items.SMOOTH_SANDSTONE_SLAB);
            output.accept((ItemLike)Items.CUT_SANDSTONE);
            output.accept((ItemLike)Items.CUT_STANDSTONE_SLAB);
            output.accept((ItemLike)Items.RED_SANDSTONE);
            output.accept((ItemLike)Items.RED_SANDSTONE_STAIRS);
            output.accept((ItemLike)Items.RED_SANDSTONE_SLAB);
            output.accept((ItemLike)Items.RED_SANDSTONE_WALL);
            output.accept((ItemLike)Items.CHISELED_RED_SANDSTONE);
            output.accept((ItemLike)Items.SMOOTH_RED_SANDSTONE);
            output.accept((ItemLike)Items.SMOOTH_RED_SANDSTONE_STAIRS);
            output.accept((ItemLike)Items.SMOOTH_RED_SANDSTONE_SLAB);
            output.accept((ItemLike)Items.CUT_RED_SANDSTONE);
            output.accept((ItemLike)Items.CUT_RED_SANDSTONE_SLAB);
            output.accept((ItemLike)Items.SEA_LANTERN);
            output.accept((ItemLike)Items.PRISMARINE);
            output.accept((ItemLike)Items.PRISMARINE_STAIRS);
            output.accept((ItemLike)Items.PRISMARINE_SLAB);
            output.accept((ItemLike)Items.PRISMARINE_WALL);
            output.accept((ItemLike)Items.PRISMARINE_BRICKS);
            output.accept((ItemLike)Items.PRISMARINE_BRICK_STAIRS);
            output.accept((ItemLike)Items.PRISMARINE_BRICK_SLAB);
            output.accept((ItemLike)Items.DARK_PRISMARINE);
            output.accept((ItemLike)Items.DARK_PRISMARINE_STAIRS);
            output.accept((ItemLike)Items.DARK_PRISMARINE_SLAB);
            output.accept((ItemLike)Items.NETHERRACK);
            output.accept((ItemLike)Items.NETHER_BRICKS);
            output.accept((ItemLike)Items.CRACKED_NETHER_BRICKS);
            output.accept((ItemLike)Items.NETHER_BRICK_STAIRS);
            output.accept((ItemLike)Items.NETHER_BRICK_SLAB);
            output.accept((ItemLike)Items.NETHER_BRICK_WALL);
            output.accept((ItemLike)Items.NETHER_BRICK_FENCE);
            output.accept((ItemLike)Items.CHISELED_NETHER_BRICKS);
            output.accept((ItemLike)Items.RED_NETHER_BRICKS);
            output.accept((ItemLike)Items.RED_NETHER_BRICK_STAIRS);
            output.accept((ItemLike)Items.RED_NETHER_BRICK_SLAB);
            output.accept((ItemLike)Items.RED_NETHER_BRICK_WALL);
            output.accept((ItemLike)Items.BASALT);
            output.accept((ItemLike)Items.SMOOTH_BASALT);
            output.accept((ItemLike)Items.POLISHED_BASALT);
            output.accept((ItemLike)Items.BLACKSTONE);
            output.accept((ItemLike)Items.GILDED_BLACKSTONE);
            output.accept((ItemLike)Items.BLACKSTONE_STAIRS);
            output.accept((ItemLike)Items.BLACKSTONE_SLAB);
            output.accept((ItemLike)Items.BLACKSTONE_WALL);
            output.accept((ItemLike)Items.CHISELED_POLISHED_BLACKSTONE);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_STAIRS);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_SLAB);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_WALL);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_BRICKS);
            output.accept((ItemLike)Items.CRACKED_POLISHED_BLACKSTONE_BRICKS);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_BRICK_STAIRS);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_BRICK_SLAB);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_BRICK_WALL);
            output.accept((ItemLike)Items.END_STONE);
            output.accept((ItemLike)Items.END_STONE_BRICKS);
            output.accept((ItemLike)Items.END_STONE_BRICK_STAIRS);
            output.accept((ItemLike)Items.END_STONE_BRICK_SLAB);
            output.accept((ItemLike)Items.END_STONE_BRICK_WALL);
            output.accept((ItemLike)Items.PURPUR_BLOCK);
            output.accept((ItemLike)Items.PURPUR_PILLAR);
            output.accept((ItemLike)Items.PURPUR_STAIRS);
            output.accept((ItemLike)Items.PURPUR_SLAB);
            output.accept((ItemLike)Items.COAL_BLOCK);
            output.accept((ItemLike)Items.IRON_BLOCK);
            output.accept((ItemLike)Items.IRON_BARS);
            output.accept((ItemLike)Items.IRON_DOOR);
            output.accept((ItemLike)Items.IRON_TRAPDOOR);
            output.accept((ItemLike)Items.CHAIN);
            output.accept((ItemLike)Items.GOLD_BLOCK);
            output.accept((ItemLike)Items.REDSTONE_BLOCK);
            output.accept((ItemLike)Items.EMERALD_BLOCK);
            output.accept((ItemLike)Items.LAPIS_BLOCK);
            output.accept((ItemLike)Items.DIAMOND_BLOCK);
            output.accept((ItemLike)Items.NETHERITE_BLOCK);
            output.accept((ItemLike)Items.QUARTZ_BLOCK);
            output.accept((ItemLike)Items.QUARTZ_STAIRS);
            output.accept((ItemLike)Items.QUARTZ_SLAB);
            output.accept((ItemLike)Items.CHISELED_QUARTZ_BLOCK);
            output.accept((ItemLike)Items.QUARTZ_BRICKS);
            output.accept((ItemLike)Items.QUARTZ_PILLAR);
            output.accept((ItemLike)Items.SMOOTH_QUARTZ);
            output.accept((ItemLike)Items.SMOOTH_QUARTZ_STAIRS);
            output.accept((ItemLike)Items.SMOOTH_QUARTZ_SLAB);
            output.accept((ItemLike)Items.AMETHYST_BLOCK);
            output.accept((ItemLike)Items.COPPER_BLOCK);
            output.accept((ItemLike)Items.CUT_COPPER);
            output.accept((ItemLike)Items.CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.EXPOSED_COPPER);
            output.accept((ItemLike)Items.EXPOSED_CUT_COPPER);
            output.accept((ItemLike)Items.EXPOSED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.EXPOSED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.WEATHERED_COPPER);
            output.accept((ItemLike)Items.WEATHERED_CUT_COPPER);
            output.accept((ItemLike)Items.WEATHERED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.WEATHERED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.OXIDIZED_COPPER);
            output.accept((ItemLike)Items.OXIDIZED_CUT_COPPER);
            output.accept((ItemLike)Items.OXIDIZED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.OXIDIZED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.WAXED_COPPER_BLOCK);
            output.accept((ItemLike)Items.WAXED_CUT_COPPER);
            output.accept((ItemLike)Items.WAXED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.WAXED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.WAXED_EXPOSED_COPPER);
            output.accept((ItemLike)Items.WAXED_EXPOSED_CUT_COPPER);
            output.accept((ItemLike)Items.WAXED_EXPOSED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.WAXED_EXPOSED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.WAXED_WEATHERED_COPPER);
            output.accept((ItemLike)Items.WAXED_WEATHERED_CUT_COPPER);
            output.accept((ItemLike)Items.WAXED_WEATHERED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.WAXED_WEATHERED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.WAXED_OXIDIZED_COPPER);
            output.accept((ItemLike)Items.WAXED_OXIDIZED_CUT_COPPER);
            output.accept((ItemLike)Items.WAXED_OXIDIZED_CUT_COPPER_STAIRS);
            output.accept((ItemLike)Items.WAXED_OXIDIZED_CUT_COPPER_SLAB);
            output.accept((ItemLike)Items.WHITE_WOOL);
            output.accept((ItemLike)Items.LIGHT_GRAY_WOOL);
            output.accept((ItemLike)Items.GRAY_WOOL);
            output.accept((ItemLike)Items.BLACK_WOOL);
            output.accept((ItemLike)Items.BROWN_WOOL);
            output.accept((ItemLike)Items.RED_WOOL);
            output.accept((ItemLike)Items.ORANGE_WOOL);
            output.accept((ItemLike)Items.YELLOW_WOOL);
            output.accept((ItemLike)Items.LIME_WOOL);
            output.accept((ItemLike)Items.GREEN_WOOL);
            output.accept((ItemLike)Items.CYAN_WOOL);
            output.accept((ItemLike)Items.LIGHT_BLUE_WOOL);
            output.accept((ItemLike)Items.BLUE_WOOL);
            output.accept((ItemLike)Items.PURPLE_WOOL);
            output.accept((ItemLike)Items.MAGENTA_WOOL);
            output.accept((ItemLike)Items.PINK_WOOL);
            output.accept((ItemLike)Items.WHITE_CARPET);
            output.accept((ItemLike)Items.LIGHT_GRAY_CARPET);
            output.accept((ItemLike)Items.GRAY_CARPET);
            output.accept((ItemLike)Items.BLACK_CARPET);
            output.accept((ItemLike)Items.BROWN_CARPET);
            output.accept((ItemLike)Items.RED_CARPET);
            output.accept((ItemLike)Items.ORANGE_CARPET);
            output.accept((ItemLike)Items.YELLOW_CARPET);
            output.accept((ItemLike)Items.LIME_CARPET);
            output.accept((ItemLike)Items.GREEN_CARPET);
            output.accept((ItemLike)Items.CYAN_CARPET);
            output.accept((ItemLike)Items.LIGHT_BLUE_CARPET);
            output.accept((ItemLike)Items.BLUE_CARPET);
            output.accept((ItemLike)Items.PURPLE_CARPET);
            output.accept((ItemLike)Items.MAGENTA_CARPET);
            output.accept((ItemLike)Items.PINK_CARPET);
            output.accept((ItemLike)Items.TERRACOTTA);
            output.accept((ItemLike)Items.WHITE_TERRACOTTA);
            output.accept((ItemLike)Items.LIGHT_GRAY_TERRACOTTA);
            output.accept((ItemLike)Items.GRAY_TERRACOTTA);
            output.accept((ItemLike)Items.BLACK_TERRACOTTA);
            output.accept((ItemLike)Items.BROWN_TERRACOTTA);
            output.accept((ItemLike)Items.RED_TERRACOTTA);
            output.accept((ItemLike)Items.ORANGE_TERRACOTTA);
            output.accept((ItemLike)Items.YELLOW_TERRACOTTA);
            output.accept((ItemLike)Items.LIME_TERRACOTTA);
            output.accept((ItemLike)Items.GREEN_TERRACOTTA);
            output.accept((ItemLike)Items.CYAN_TERRACOTTA);
            output.accept((ItemLike)Items.LIGHT_BLUE_TERRACOTTA);
            output.accept((ItemLike)Items.BLUE_TERRACOTTA);
            output.accept((ItemLike)Items.PURPLE_TERRACOTTA);
            output.accept((ItemLike)Items.MAGENTA_TERRACOTTA);
            output.accept((ItemLike)Items.PINK_TERRACOTTA);
            output.accept((ItemLike)Items.WHITE_CONCRETE);
            output.accept((ItemLike)Items.LIGHT_GRAY_CONCRETE);
            output.accept((ItemLike)Items.GRAY_CONCRETE);
            output.accept((ItemLike)Items.BLACK_CONCRETE);
            output.accept((ItemLike)Items.BROWN_CONCRETE);
            output.accept((ItemLike)Items.RED_CONCRETE);
            output.accept((ItemLike)Items.ORANGE_CONCRETE);
            output.accept((ItemLike)Items.YELLOW_CONCRETE);
            output.accept((ItemLike)Items.LIME_CONCRETE);
            output.accept((ItemLike)Items.GREEN_CONCRETE);
            output.accept((ItemLike)Items.CYAN_CONCRETE);
            output.accept((ItemLike)Items.LIGHT_BLUE_CONCRETE);
            output.accept((ItemLike)Items.BLUE_CONCRETE);
            output.accept((ItemLike)Items.PURPLE_CONCRETE);
            output.accept((ItemLike)Items.MAGENTA_CONCRETE);
            output.accept((ItemLike)Items.PINK_CONCRETE);
            output.accept((ItemLike)Items.WHITE_CONCRETE_POWDER);
            output.accept((ItemLike)Items.LIGHT_GRAY_CONCRETE_POWDER);
            output.accept((ItemLike)Items.GRAY_CONCRETE_POWDER);
            output.accept((ItemLike)Items.BLACK_CONCRETE_POWDER);
            output.accept((ItemLike)Items.BROWN_CONCRETE_POWDER);
            output.accept((ItemLike)Items.RED_CONCRETE_POWDER);
            output.accept((ItemLike)Items.ORANGE_CONCRETE_POWDER);
            output.accept((ItemLike)Items.YELLOW_CONCRETE_POWDER);
            output.accept((ItemLike)Items.LIME_CONCRETE_POWDER);
            output.accept((ItemLike)Items.GREEN_CONCRETE_POWDER);
            output.accept((ItemLike)Items.CYAN_CONCRETE_POWDER);
            output.accept((ItemLike)Items.LIGHT_BLUE_CONCRETE_POWDER);
            output.accept((ItemLike)Items.BLUE_CONCRETE_POWDER);
            output.accept((ItemLike)Items.PURPLE_CONCRETE_POWDER);
            output.accept((ItemLike)Items.MAGENTA_CONCRETE_POWDER);
            output.accept((ItemLike)Items.PINK_CONCRETE_POWDER);
            output.accept((ItemLike)Items.WHITE_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.LIGHT_GRAY_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.GRAY_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.BLACK_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.BROWN_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.RED_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.ORANGE_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.YELLOW_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.LIME_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.GREEN_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.CYAN_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.LIGHT_BLUE_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.BLUE_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.PURPLE_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.MAGENTA_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.PINK_GLAZED_TERRACOTTA);
            output.accept((ItemLike)Items.GLASS);
            output.accept((ItemLike)Items.TINTED_GLASS);
            output.accept((ItemLike)Items.WHITE_STAINED_GLASS);
            output.accept((ItemLike)Items.LIGHT_GRAY_STAINED_GLASS);
            output.accept((ItemLike)Items.GRAY_STAINED_GLASS);
            output.accept((ItemLike)Items.BLACK_STAINED_GLASS);
            output.accept((ItemLike)Items.BROWN_STAINED_GLASS);
            output.accept((ItemLike)Items.RED_STAINED_GLASS);
            output.accept((ItemLike)Items.ORANGE_STAINED_GLASS);
            output.accept((ItemLike)Items.YELLOW_STAINED_GLASS);
            output.accept((ItemLike)Items.LIME_STAINED_GLASS);
            output.accept((ItemLike)Items.GREEN_STAINED_GLASS);
            output.accept((ItemLike)Items.CYAN_STAINED_GLASS);
            output.accept((ItemLike)Items.LIGHT_BLUE_STAINED_GLASS);
            output.accept((ItemLike)Items.BLUE_STAINED_GLASS);
            output.accept((ItemLike)Items.PURPLE_STAINED_GLASS);
            output.accept((ItemLike)Items.MAGENTA_STAINED_GLASS);
            output.accept((ItemLike)Items.PINK_STAINED_GLASS);
            output.accept((ItemLike)Items.GLASS_PANE);
            output.accept((ItemLike)Items.WHITE_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.LIGHT_GRAY_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.GRAY_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.BLACK_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.BROWN_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.RED_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.ORANGE_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.YELLOW_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.LIME_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.GREEN_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.CYAN_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.LIGHT_BLUE_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.BLUE_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.PURPLE_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.MAGENTA_STAINED_GLASS_PANE);
            output.accept((ItemLike)Items.PINK_STAINED_GLASS_PANE);
        }
    };
    public static final CreativeModeTab TAB_NATURAL = new CreativeModeTab(1, Component.translatable("itemGroup.natural")) {
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.GRASS_BLOCK);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.GRASS_BLOCK);
            output.accept((ItemLike)Items.MOSS_BLOCK);
            output.accept((ItemLike)Items.MOSS_CARPET);
            output.accept((ItemLike)Items.PODZOL);
            output.accept((ItemLike)Items.MYCELIUM);
            output.accept((ItemLike)Items.DIRT);
            output.accept((ItemLike)Items.FARMLAND);
            output.accept((ItemLike)Items.DIRT_PATH);
            output.accept((ItemLike)Items.COARSE_DIRT);
            output.accept((ItemLike)Items.ROOTED_DIRT);
            output.accept((ItemLike)Items.MUD);
            output.accept((ItemLike)Items.CLAY);
            output.accept((ItemLike)Items.GRAVEL);
            output.accept((ItemLike)Items.SAND);
            output.accept((ItemLike)Items.RED_SAND);
            output.accept((ItemLike)Items.NETHERRACK);
            output.accept((ItemLike)Items.CRIMSON_NYLIUM);
            output.accept((ItemLike)Items.WARPED_NYLIUM);
            output.accept((ItemLike)Items.SOUL_SAND);
            output.accept((ItemLike)Items.SOUL_SOIL);
            output.accept((ItemLike)Items.BONE_BLOCK);
            output.accept((ItemLike)Items.ICE);
            output.accept((ItemLike)Items.PACKED_ICE);
            output.accept((ItemLike)Items.BLUE_ICE);
            output.accept((ItemLike)Items.SNOW_BLOCK);
            output.accept((ItemLike)Items.SNOW);
            output.accept((ItemLike)Items.STONE);
            output.accept((ItemLike)Items.DEEPSLATE);
            output.accept((ItemLike)Items.GRANITE);
            output.accept((ItemLike)Items.DIORITE);
            output.accept((ItemLike)Items.ANDESITE);
            output.accept((ItemLike)Items.CALCITE);
            output.accept((ItemLike)Items.TUFF);
            output.accept((ItemLike)Items.DRIPSTONE_BLOCK);
            output.accept((ItemLike)Items.POINTED_DRIPSTONE);
            output.accept((ItemLike)Items.SANDSTONE);
            output.accept((ItemLike)Items.RED_SANDSTONE);
            output.accept((ItemLike)Items.PRISMARINE);
            output.accept((ItemLike)Items.MAGMA_BLOCK);
            output.accept((ItemLike)Items.OBSIDIAN);
            output.accept((ItemLike)Items.CRYING_OBSIDIAN);
            output.accept((ItemLike)Items.BLACKSTONE);
            output.accept((ItemLike)Items.BASALT);
            output.accept((ItemLike)Items.SMOOTH_BASALT);
            output.accept((ItemLike)Items.END_STONE);
            output.accept((ItemLike)Items.COAL_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_COAL_ORE);
            output.accept((ItemLike)Items.IRON_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_IRON_ORE);
            output.accept((ItemLike)Items.COPPER_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_COPPER_ORE);
            output.accept((ItemLike)Items.GOLD_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_GOLD_ORE);
            output.accept((ItemLike)Items.REDSTONE_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_REDSTONE_ORE);
            output.accept((ItemLike)Items.EMERALD_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_EMERALD_ORE);
            output.accept((ItemLike)Items.LAPIS_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_LAPIS_ORE);
            output.accept((ItemLike)Items.DIAMOND_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_DIAMOND_ORE);
            output.accept((ItemLike)Items.NETHER_GOLD_ORE);
            output.accept((ItemLike)Items.NETHER_QUARTZ_ORE);
            output.accept((ItemLike)Items.ANCIENT_DEBRIS);
            output.accept((ItemLike)Items.RAW_IRON_BLOCK);
            output.accept((ItemLike)Items.RAW_COPPER_BLOCK);
            output.accept((ItemLike)Items.RAW_GOLD_BLOCK);
            output.accept((ItemLike)Items.GLOWSTONE);
            output.accept((ItemLike)Items.AMETHYST_BLOCK);
            output.accept((ItemLike)Items.BUDDING_AMETHYST);
            output.accept((ItemLike)Items.SMALL_AMETHYST_BUD);
            output.accept((ItemLike)Items.MEDIUM_AMETHYST_BUD);
            output.accept((ItemLike)Items.LARGE_AMETHYST_BUD);
            output.accept((ItemLike)Items.AMETHYST_CLUSTER);
            output.accept((ItemLike)Items.OAK_SAPLING);
            output.accept((ItemLike)Items.SPRUCE_SAPLING);
            output.accept((ItemLike)Items.BIRCH_SAPLING);
            output.accept((ItemLike)Items.JUNGLE_SAPLING);
            output.accept((ItemLike)Items.ACACIA_SAPLING);
            output.accept((ItemLike)Items.DARK_OAK_SAPLING);
            output.accept((ItemLike)Items.MANGROVE_PROPAGULE);
            output.accept((ItemLike)Items.AZALEA);
            output.accept((ItemLike)Items.FLOWERING_AZALEA);
            output.accept((ItemLike)Items.BROWN_MUSHROOM);
            output.accept((ItemLike)Items.RED_MUSHROOM);
            output.accept((ItemLike)Items.CRIMSON_FUNGUS);
            output.accept((ItemLike)Items.WARPED_FUNGUS);
            output.accept((ItemLike)Items.OAK_LOG);
            output.accept((ItemLike)Items.SPRUCE_LOG);
            output.accept((ItemLike)Items.BIRCH_LOG);
            output.accept((ItemLike)Items.JUNGLE_LOG);
            output.accept((ItemLike)Items.ACACIA_LOG);
            output.accept((ItemLike)Items.DARK_OAK_LOG);
            output.accept((ItemLike)Items.MANGROVE_LOG);
            output.accept((ItemLike)Items.MUSHROOM_STEM);
            output.accept((ItemLike)Items.CRIMSON_STEM);
            output.accept((ItemLike)Items.WARPED_STEM);
            output.accept((ItemLike)Items.OAK_LEAVES);
            output.accept((ItemLike)Items.SPRUCE_LEAVES);
            output.accept((ItemLike)Items.BIRCH_LEAVES);
            output.accept((ItemLike)Items.JUNGLE_LEAVES);
            output.accept((ItemLike)Items.ACACIA_LEAVES);
            output.accept((ItemLike)Items.DARK_OAK_LEAVES);
            output.accept((ItemLike)Items.MANGROVE_LEAVES);
            output.accept((ItemLike)Items.MANGROVE_ROOTS);
            output.accept((ItemLike)Items.MUDDY_MANGROVE_ROOTS);
            output.accept((ItemLike)Items.AZALEA_LEAVES);
            output.accept((ItemLike)Items.FLOWERING_AZALEA_LEAVES);
            output.accept((ItemLike)Items.BROWN_MUSHROOM_BLOCK);
            output.accept((ItemLike)Items.RED_MUSHROOM_BLOCK);
            output.accept((ItemLike)Items.NETHER_WART_BLOCK);
            output.accept((ItemLike)Items.WARPED_WART_BLOCK);
            output.accept((ItemLike)Items.SHROOMLIGHT);
            output.accept((ItemLike)Items.GRASS);
            output.accept((ItemLike)Items.FERN);
            output.accept((ItemLike)Items.DEAD_BUSH);
            output.accept((ItemLike)Items.DANDELION);
            output.accept((ItemLike)Items.POPPY);
            output.accept((ItemLike)Items.BLUE_ORCHID);
            output.accept((ItemLike)Items.ALLIUM);
            output.accept((ItemLike)Items.AZURE_BLUET);
            output.accept((ItemLike)Items.RED_TULIP);
            output.accept((ItemLike)Items.ORANGE_TULIP);
            output.accept((ItemLike)Items.WHITE_TULIP);
            output.accept((ItemLike)Items.PINK_TULIP);
            output.accept((ItemLike)Items.OXEYE_DAISY);
            output.accept((ItemLike)Items.CORNFLOWER);
            output.accept((ItemLike)Items.LILY_OF_THE_VALLEY);
            output.accept((ItemLike)Items.SPORE_BLOSSOM);
            output.accept((ItemLike)Items.BAMBOO);
            output.accept((ItemLike)Items.SUGAR_CANE);
            output.accept((ItemLike)Items.CACTUS);
            output.accept((ItemLike)Items.WITHER_ROSE);
            output.accept((ItemLike)Items.CRIMSON_ROOTS);
            output.accept((ItemLike)Items.WARPED_ROOTS);
            output.accept((ItemLike)Items.NETHER_SPROUTS);
            output.accept((ItemLike)Items.TALL_GRASS);
            output.accept((ItemLike)Items.LARGE_FERN);
            output.accept((ItemLike)Items.SUNFLOWER);
            output.accept((ItemLike)Items.LILAC);
            output.accept((ItemLike)Items.ROSE_BUSH);
            output.accept((ItemLike)Items.PEONY);
            output.accept((ItemLike)Items.BIG_DRIPLEAF);
            output.accept((ItemLike)Items.SMALL_DRIPLEAF);
            output.accept((ItemLike)Items.CHORUS_PLANT);
            output.accept((ItemLike)Items.CHORUS_FLOWER);
            output.accept((ItemLike)Items.WEEPING_VINES);
            output.accept((ItemLike)Items.TWISTING_VINES);
            output.accept((ItemLike)Items.VINE);
            output.accept((ItemLike)Items.GLOW_LICHEN);
            output.accept((ItemLike)Items.HANGING_ROOTS);
            output.accept((ItemLike)Items.WHEAT_SEEDS);
            output.accept((ItemLike)Items.COCOA_BEANS);
            output.accept((ItemLike)Items.PUMPKIN_SEEDS);
            output.accept((ItemLike)Items.MELON_SEEDS);
            output.accept((ItemLike)Items.BEETROOT_SEEDS);
            output.accept((ItemLike)Items.GLOW_BERRIES);
            output.accept((ItemLike)Items.SWEET_BERRIES);
            output.accept((ItemLike)Items.NETHER_WART);
            output.accept((ItemLike)Items.LILY_PAD);
            output.accept((ItemLike)Items.SEAGRASS);
            output.accept((ItemLike)Items.SEA_PICKLE);
            output.accept((ItemLike)Items.KELP);
            output.accept((ItemLike)Items.DRIED_KELP_BLOCK);
            output.accept((ItemLike)Items.TUBE_CORAL_BLOCK);
            output.accept((ItemLike)Items.BRAIN_CORAL_BLOCK);
            output.accept((ItemLike)Items.BUBBLE_CORAL_BLOCK);
            output.accept((ItemLike)Items.FIRE_CORAL_BLOCK);
            output.accept((ItemLike)Items.HORN_CORAL_BLOCK);
            output.accept((ItemLike)Items.DEAD_TUBE_CORAL_BLOCK);
            output.accept((ItemLike)Items.DEAD_BRAIN_CORAL_BLOCK);
            output.accept((ItemLike)Items.DEAD_BUBBLE_CORAL_BLOCK);
            output.accept((ItemLike)Items.DEAD_FIRE_CORAL_BLOCK);
            output.accept((ItemLike)Items.DEAD_HORN_CORAL_BLOCK);
            output.accept((ItemLike)Items.TUBE_CORAL);
            output.accept((ItemLike)Items.BRAIN_CORAL);
            output.accept((ItemLike)Items.BUBBLE_CORAL);
            output.accept((ItemLike)Items.FIRE_CORAL);
            output.accept((ItemLike)Items.HORN_CORAL);
            output.accept((ItemLike)Items.DEAD_BRAIN_CORAL);
            output.accept((ItemLike)Items.DEAD_BUBBLE_CORAL);
            output.accept((ItemLike)Items.DEAD_FIRE_CORAL);
            output.accept((ItemLike)Items.DEAD_HORN_CORAL);
            output.accept((ItemLike)Items.DEAD_TUBE_CORAL);
            output.accept((ItemLike)Items.TUBE_CORAL_FAN);
            output.accept((ItemLike)Items.BRAIN_CORAL_FAN);
            output.accept((ItemLike)Items.BUBBLE_CORAL_FAN);
            output.accept((ItemLike)Items.FIRE_CORAL_FAN);
            output.accept((ItemLike)Items.HORN_CORAL_FAN);
            output.accept((ItemLike)Items.DEAD_TUBE_CORAL_FAN);
            output.accept((ItemLike)Items.DEAD_BRAIN_CORAL_FAN);
            output.accept((ItemLike)Items.DEAD_BUBBLE_CORAL_FAN);
            output.accept((ItemLike)Items.DEAD_FIRE_CORAL_FAN);
            output.accept((ItemLike)Items.DEAD_HORN_CORAL_FAN);
            output.accept((ItemLike)Items.SPONGE);
            output.accept((ItemLike)Items.WET_SPONGE);
            output.accept((ItemLike)Items.MELON);
            output.accept((ItemLike)Items.PUMPKIN);
            output.accept((ItemLike)Items.CARVED_PUMPKIN);
            output.accept((ItemLike)Items.JACK_O_LANTERN);
            output.accept((ItemLike)Items.HAY_BLOCK);
            output.accept((ItemLike)Items.BEE_NEST);
            output.accept((ItemLike)Items.HONEYCOMB_BLOCK);
            output.accept((ItemLike)Items.SLIME_BLOCK);
            output.accept((ItemLike)Items.HONEY_BLOCK);
            output.accept((ItemLike)Items.OCHRE_FROGLIGHT);
            output.accept((ItemLike)Items.VERDANT_FROGLIGHT);
            output.accept((ItemLike)Items.PEARLESCENT_FROGLIGHT);
            output.accept((ItemLike)Items.SCULK);
            output.accept((ItemLike)Items.SCULK_VEIN);
            output.accept((ItemLike)Items.SCULK_CATALYST);
            output.accept((ItemLike)Items.SCULK_SHRIEKER);
            output.accept((ItemLike)Items.SCULK_SENSOR);
            output.accept((ItemLike)Items.COBWEB);
            output.accept((ItemLike)Items.FROGSPAWN);
            output.accept((ItemLike)Items.TURTLE_EGG);
            output.accept((ItemLike)Items.BEDROCK);
        }
    };
    public static final CreativeModeTab TAB_FUNCTIONAL = new CreativeModeTab(2, Component.translatable("itemGroup.functional")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.OAK_SIGN);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.TORCH);
            output.accept((ItemLike)Items.SOUL_TORCH);
            output.accept((ItemLike)Items.LANTERN);
            output.accept((ItemLike)Items.SOUL_LANTERN);
            output.accept((ItemLike)Items.CHAIN);
            output.accept((ItemLike)Items.END_ROD);
            output.accept((ItemLike)Items.CRAFTING_TABLE);
            output.accept((ItemLike)Items.STONECUTTER);
            output.accept((ItemLike)Items.CARTOGRAPHY_TABLE);
            output.accept((ItemLike)Items.FLETCHING_TABLE);
            output.accept((ItemLike)Items.SMITHING_TABLE);
            output.accept((ItemLike)Items.GRINDSTONE);
            output.accept((ItemLike)Items.LOOM);
            output.accept((ItemLike)Items.FURNACE);
            output.accept((ItemLike)Items.SMOKER);
            output.accept((ItemLike)Items.BLAST_FURNACE);
            output.accept((ItemLike)Items.CAMPFIRE);
            output.accept((ItemLike)Items.SOUL_CAMPFIRE);
            output.accept((ItemLike)Items.ANVIL);
            output.accept((ItemLike)Items.CHIPPED_ANVIL);
            output.accept((ItemLike)Items.DAMAGED_ANVIL);
            output.accept((ItemLike)Items.COMPOSTER);
            output.accept((ItemLike)Items.NOTE_BLOCK);
            output.accept((ItemLike)Items.JUKEBOX);
            output.accept((ItemLike)Items.ENCHANTING_TABLE);
            output.accept((ItemLike)Items.END_CRYSTAL);
            output.accept((ItemLike)Items.BREWING_STAND);
            output.accept((ItemLike)Items.CAULDRON);
            output.accept((ItemLike)Items.BELL);
            output.accept((ItemLike)Items.BEACON);
            output.accept((ItemLike)Items.CONDUIT);
            output.accept((ItemLike)Items.LODESTONE);
            output.accept((ItemLike)Items.LADDER);
            output.accept((ItemLike)Items.SCAFFOLDING);
            output.accept((ItemLike)Items.BEE_NEST);
            output.accept((ItemLike)Items.BEEHIVE);
            output.accept((ItemLike)Items.LIGHTNING_ROD);
            output.accept((ItemLike)Items.FLOWER_POT);
            output.accept((ItemLike)Items.ARMOR_STAND);
            output.accept((ItemLike)Items.ITEM_FRAME);
            output.accept((ItemLike)Items.GLOW_ITEM_FRAME);
            output.accept((ItemLike)Items.PAINTING);
            output.accept((ItemLike)Items.BOOKSHELF);
            output.accept((ItemLike)Items.CHISELED_BOOKSHELF);
            output.accept((ItemLike)Items.LECTERN);
            output.accept((ItemLike)Items.TINTED_GLASS);
            output.accept((ItemLike)Items.OAK_SIGN);
            output.accept((ItemLike)Items.OAK_HANGING_SIGN);
            output.accept((ItemLike)Items.SPRUCE_SIGN);
            output.accept((ItemLike)Items.SPRUCE_HANGING_SIGN);
            output.accept((ItemLike)Items.BIRCH_SIGN);
            output.accept((ItemLike)Items.BIRCH_HANGING_SIGN);
            output.accept((ItemLike)Items.JUNGLE_SIGN);
            output.accept((ItemLike)Items.JUNGLE_HANGING_SIGN);
            output.accept((ItemLike)Items.ACACIA_SIGN);
            output.accept((ItemLike)Items.ACACIA_HANGING_SIGN);
            output.accept((ItemLike)Items.DARK_OAK_SIGN);
            output.accept((ItemLike)Items.DARK_OAK_HANGING_SIGN);
            output.accept((ItemLike)Items.MANGROVE_SIGN);
            output.accept((ItemLike)Items.MANGROVE_HANGING_SIGN);
            output.accept((ItemLike)Items.BAMBOO_SIGN);
            output.accept((ItemLike)Items.BAMBOO_HANGING_SIGN);
            output.accept((ItemLike)Items.CRIMSON_SIGN);
            output.accept((ItemLike)Items.CRIMSON_HANGING_SIGN);
            output.accept((ItemLike)Items.WARPED_SIGN);
            output.accept((ItemLike)Items.WARPED_HANGING_SIGN);
            output.accept((ItemLike)Items.CHEST);
            output.accept((ItemLike)Items.BARREL);
            output.accept((ItemLike)Items.ENDER_CHEST);
            output.accept((ItemLike)Items.SHULKER_BOX);
            output.accept((ItemLike)Items.WHITE_SHULKER_BOX);
            output.accept((ItemLike)Items.LIGHT_GRAY_SHULKER_BOX);
            output.accept((ItemLike)Items.GRAY_SHULKER_BOX);
            output.accept((ItemLike)Items.BLACK_SHULKER_BOX);
            output.accept((ItemLike)Items.BROWN_SHULKER_BOX);
            output.accept((ItemLike)Items.RED_SHULKER_BOX);
            output.accept((ItemLike)Items.ORANGE_SHULKER_BOX);
            output.accept((ItemLike)Items.YELLOW_SHULKER_BOX);
            output.accept((ItemLike)Items.LIME_SHULKER_BOX);
            output.accept((ItemLike)Items.GREEN_SHULKER_BOX);
            output.accept((ItemLike)Items.CYAN_SHULKER_BOX);
            output.accept((ItemLike)Items.LIGHT_BLUE_SHULKER_BOX);
            output.accept((ItemLike)Items.BLUE_SHULKER_BOX);
            output.accept((ItemLike)Items.PURPLE_SHULKER_BOX);
            output.accept((ItemLike)Items.MAGENTA_SHULKER_BOX);
            output.accept((ItemLike)Items.PINK_SHULKER_BOX);
            output.accept((ItemLike)Items.RESPAWN_ANCHOR);
            output.accept((ItemLike)Items.WHITE_BED);
            output.accept((ItemLike)Items.LIGHT_GRAY_BED);
            output.accept((ItemLike)Items.GRAY_BED);
            output.accept((ItemLike)Items.BLACK_BED);
            output.accept((ItemLike)Items.BROWN_BED);
            output.accept((ItemLike)Items.RED_BED);
            output.accept((ItemLike)Items.ORANGE_BED);
            output.accept((ItemLike)Items.YELLOW_BED);
            output.accept((ItemLike)Items.LIME_BED);
            output.accept((ItemLike)Items.GREEN_BED);
            output.accept((ItemLike)Items.CYAN_BED);
            output.accept((ItemLike)Items.LIGHT_BLUE_BED);
            output.accept((ItemLike)Items.BLUE_BED);
            output.accept((ItemLike)Items.PURPLE_BED);
            output.accept((ItemLike)Items.MAGENTA_BED);
            output.accept((ItemLike)Items.PINK_BED);
            output.accept((ItemLike)Items.CANDLE);
            output.accept((ItemLike)Items.WHITE_CANDLE);
            output.accept((ItemLike)Items.LIGHT_GRAY_CANDLE);
            output.accept((ItemLike)Items.GRAY_CANDLE);
            output.accept((ItemLike)Items.BLACK_CANDLE);
            output.accept((ItemLike)Items.BROWN_CANDLE);
            output.accept((ItemLike)Items.RED_CANDLE);
            output.accept((ItemLike)Items.ORANGE_CANDLE);
            output.accept((ItemLike)Items.YELLOW_CANDLE);
            output.accept((ItemLike)Items.LIME_CANDLE);
            output.accept((ItemLike)Items.GREEN_CANDLE);
            output.accept((ItemLike)Items.CYAN_CANDLE);
            output.accept((ItemLike)Items.LIGHT_BLUE_CANDLE);
            output.accept((ItemLike)Items.BLUE_CANDLE);
            output.accept((ItemLike)Items.PURPLE_CANDLE);
            output.accept((ItemLike)Items.MAGENTA_CANDLE);
            output.accept((ItemLike)Items.PINK_CANDLE);
            output.accept((ItemLike)Items.WHITE_BANNER);
            output.accept((ItemLike)Items.LIGHT_GRAY_BANNER);
            output.accept((ItemLike)Items.GRAY_BANNER);
            output.accept((ItemLike)Items.BLACK_BANNER);
            output.accept((ItemLike)Items.BROWN_BANNER);
            output.accept((ItemLike)Items.RED_BANNER);
            output.accept((ItemLike)Items.ORANGE_BANNER);
            output.accept((ItemLike)Items.YELLOW_BANNER);
            output.accept((ItemLike)Items.LIME_BANNER);
            output.accept((ItemLike)Items.GREEN_BANNER);
            output.accept((ItemLike)Items.CYAN_BANNER);
            output.accept((ItemLike)Items.LIGHT_BLUE_BANNER);
            output.accept((ItemLike)Items.BLUE_BANNER);
            output.accept((ItemLike)Items.PURPLE_BANNER);
            output.accept((ItemLike)Items.MAGENTA_BANNER);
            output.accept((ItemLike)Items.PINK_BANNER);
            output.accept(Raid.getLeaderBannerInstance());
            output.accept((ItemLike)Items.SKELETON_SKULL);
            output.accept((ItemLike)Items.WITHER_SKELETON_SKULL);
            output.accept((ItemLike)Items.PLAYER_HEAD);
            output.accept((ItemLike)Items.ZOMBIE_HEAD);
            output.accept((ItemLike)Items.CREEPER_HEAD);
            output.accept((ItemLike)Items.DRAGON_HEAD);
            output.accept((ItemLike)Items.DRAGON_EGG);
            output.accept((ItemLike)Items.END_PORTAL_FRAME);
            output.accept((ItemLike)Items.INFESTED_STONE);
            output.accept((ItemLike)Items.INFESTED_COBBLESTONE);
            output.accept((ItemLike)Items.INFESTED_STONE_BRICKS);
            output.accept((ItemLike)Items.INFESTED_MOSSY_STONE_BRICKS);
            output.accept((ItemLike)Items.INFESTED_CRACKED_STONE_BRICKS);
            output.accept((ItemLike)Items.INFESTED_CHISELED_STONE_BRICKS);
            output.accept((ItemLike)Items.INFESTED_DEEPSLATE);
        }
    };
    public static final CreativeModeTab TAB_REDSTONE = new CreativeModeTab(3, Component.translatable("itemGroup.redstone")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.REDSTONE);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.REDSTONE);
            output.accept((ItemLike)Items.REDSTONE_TORCH);
            output.accept((ItemLike)Items.REDSTONE_ORE);
            output.accept((ItemLike)Items.DEEPSLATE_REDSTONE_ORE);
            output.accept((ItemLike)Items.REDSTONE_BLOCK);
            output.accept((ItemLike)Items.REPEATER);
            output.accept((ItemLike)Items.COMPARATOR);
            output.accept((ItemLike)Items.PISTON);
            output.accept((ItemLike)Items.STICKY_PISTON);
            output.accept((ItemLike)Items.SLIME_BLOCK);
            output.accept((ItemLike)Items.HONEY_BLOCK);
            output.accept((ItemLike)Items.OBSERVER);
            output.accept((ItemLike)Items.HOPPER);
            output.accept((ItemLike)Items.DISPENSER);
            output.accept((ItemLike)Items.DROPPER);
            output.accept((ItemLike)Items.CHEST);
            output.accept((ItemLike)Items.BARREL);
            output.accept((ItemLike)Items.CAULDRON);
            output.accept((ItemLike)Items.LECTERN);
            output.accept((ItemLike)Items.TARGET);
            output.accept((ItemLike)Items.LEVER);
            output.accept((ItemLike)Items.LIGHTNING_ROD);
            output.accept((ItemLike)Items.DAYLIGHT_DETECTOR);
            output.accept((ItemLike)Items.SCULK_SENSOR);
            output.accept((ItemLike)Items.WHITE_WOOL);
            output.accept((ItemLike)Items.TRIPWIRE_HOOK);
            output.accept((ItemLike)Items.STRING);
            output.accept((ItemLike)Items.TRAPPED_CHEST);
            output.accept((ItemLike)Items.TNT);
            output.accept((ItemLike)Items.REDSTONE_LAMP);
            output.accept((ItemLike)Items.NOTE_BLOCK);
            output.accept((ItemLike)Items.BIG_DRIPLEAF);
            output.accept((ItemLike)Items.BELL);
            output.accept((ItemLike)Items.CHISELED_BOOKSHELF);
            output.accept((ItemLike)Items.FURNACE);
            output.accept((ItemLike)Items.COMPOSTER);
            output.accept((ItemLike)Items.RAIL);
            output.accept((ItemLike)Items.POWERED_RAIL);
            output.accept((ItemLike)Items.DETECTOR_RAIL);
            output.accept((ItemLike)Items.ACTIVATOR_RAIL);
            output.accept((ItemLike)Items.MINECART);
            output.accept((ItemLike)Items.CHEST_MINECART);
            output.accept((ItemLike)Items.FURNACE_MINECART);
            output.accept((ItemLike)Items.TNT_MINECART);
            output.accept((ItemLike)Items.HOPPER_MINECART);
            if (bl) {
                output.accept((ItemLike)Items.COMMAND_BLOCK_MINECART);
            }

            output.accept((ItemLike)Items.OAK_CHEST_BOAT);
            output.accept((ItemLike)Items.SPRUCE_CHEST_BOAT);
            output.accept((ItemLike)Items.BIRCH_CHEST_BOAT);
            output.accept((ItemLike)Items.JUNGLE_CHEST_BOAT);
            output.accept((ItemLike)Items.ACACIA_CHEST_BOAT);
            output.accept((ItemLike)Items.DARK_OAK_CHEST_BOAT);
            output.accept((ItemLike)Items.MANGROVE_CHEST_BOAT);
            output.accept((ItemLike)Items.BAMBOO_CHEST_RAFT);
            output.accept((ItemLike)Items.STONE_BUTTON);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_BUTTON);
            output.accept((ItemLike)Items.OAK_BUTTON);
            output.accept((ItemLike)Items.SPRUCE_BUTTON);
            output.accept((ItemLike)Items.BIRCH_BUTTON);
            output.accept((ItemLike)Items.JUNGLE_BUTTON);
            output.accept((ItemLike)Items.ACACIA_BUTTON);
            output.accept((ItemLike)Items.DARK_OAK_BUTTON);
            output.accept((ItemLike)Items.MANGROVE_BUTTON);
            output.accept((ItemLike)Items.BAMBOO_BUTTON);
            output.accept((ItemLike)Items.CRIMSON_BUTTON);
            output.accept((ItemLike)Items.WARPED_BUTTON);
            output.accept((ItemLike)Items.OAK_PRESSURE_PLATE);
            output.accept((ItemLike)Items.SPRUCE_PRESSURE_PLATE);
            output.accept((ItemLike)Items.BIRCH_PRESSURE_PLATE);
            output.accept((ItemLike)Items.JUNGLE_PRESSURE_PLATE);
            output.accept((ItemLike)Items.ACACIA_PRESSURE_PLATE);
            output.accept((ItemLike)Items.DARK_OAK_PRESSURE_PLATE);
            output.accept((ItemLike)Items.MANGROVE_PRESSURE_PLATE);
            output.accept((ItemLike)Items.BAMBOO_PRESSURE_PLATE);
            output.accept((ItemLike)Items.CRIMSON_PRESSURE_PLATE);
            output.accept((ItemLike)Items.WARPED_PRESSURE_PLATE);
            output.accept((ItemLike)Items.LIGHT_WEIGHTED_PRESSURE_PLATE);
            output.accept((ItemLike)Items.HEAVY_WEIGHTED_PRESSURE_PLATE);
            output.accept((ItemLike)Items.STONE_PRESSURE_PLATE);
            output.accept((ItemLike)Items.POLISHED_BLACKSTONE_PRESSURE_PLATE);
            output.accept((ItemLike)Items.IRON_DOOR);
            output.accept((ItemLike)Items.OAK_DOOR);
            output.accept((ItemLike)Items.SPRUCE_DOOR);
            output.accept((ItemLike)Items.BIRCH_DOOR);
            output.accept((ItemLike)Items.JUNGLE_DOOR);
            output.accept((ItemLike)Items.ACACIA_DOOR);
            output.accept((ItemLike)Items.DARK_OAK_DOOR);
            output.accept((ItemLike)Items.MANGROVE_DOOR);
            output.accept((ItemLike)Items.BAMBOO_DOOR);
            output.accept((ItemLike)Items.CRIMSON_DOOR);
            output.accept((ItemLike)Items.WARPED_DOOR);
            output.accept((ItemLike)Items.IRON_TRAPDOOR);
            output.accept((ItemLike)Items.OAK_TRAPDOOR);
            output.accept((ItemLike)Items.SPRUCE_TRAPDOOR);
            output.accept((ItemLike)Items.BIRCH_TRAPDOOR);
            output.accept((ItemLike)Items.JUNGLE_TRAPDOOR);
            output.accept((ItemLike)Items.ACACIA_TRAPDOOR);
            output.accept((ItemLike)Items.DARK_OAK_TRAPDOOR);
            output.accept((ItemLike)Items.MANGROVE_TRAPDOOR);
            output.accept((ItemLike)Items.BAMBOO_TRAPDOOR);
            output.accept((ItemLike)Items.CRIMSON_TRAPDOOR);
            output.accept((ItemLike)Items.WARPED_TRAPDOOR);
            output.accept((ItemLike)Items.OAK_FENCE_GATE);
            output.accept((ItemLike)Items.SPRUCE_FENCE_GATE);
            output.accept((ItemLike)Items.BIRCH_FENCE_GATE);
            output.accept((ItemLike)Items.JUNGLE_FENCE_GATE);
            output.accept((ItemLike)Items.ACACIA_FENCE_GATE);
            output.accept((ItemLike)Items.DARK_OAK_FENCE_GATE);
            output.accept((ItemLike)Items.MANGROVE_FENCE_GATE);
            output.accept((ItemLike)Items.BAMBOO_FENCE_GATE);
            output.accept((ItemLike)Items.CRIMSON_FENCE_GATE);
            output.accept((ItemLike)Items.WARPED_FENCE_GATE);
            if (bl) {
                output.accept((ItemLike)Items.COMMAND_BLOCK);
                output.accept((ItemLike)Items.CHAIN_COMMAND_BLOCK);
                output.accept((ItemLike)Items.REPEATING_COMMAND_BLOCK);
                output.accept((ItemLike)Items.JIGSAW);
                output.accept((ItemLike)Items.STRUCTURE_VOID);
                output.accept((ItemLike)Items.BARRIER);
                output.accept((ItemLike)Items.LIGHT);
                output.accept((ItemLike)Items.DEBUG_STICK);
            }

        }
    };
    public static final CreativeModeTab TAB_HOTBAR = new CreativeModeTab(4, Component.translatable("itemGroup.hotbar")) {
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.BOOKSHELF);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
        }

        public boolean isAlignedRight() {
            return true;
        }
    };
    public static final CreativeModeTab TAB_SEARCH = (new CreativeModeTab(5, Component.translatable("itemGroup.search")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.COMPASS);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            Set<ItemStack> set = new ItemStackLinkedSet();
            CreativeModeTab[] var5 = CreativeModeTabs.TABS;
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                CreativeModeTab creativeModeTab = var5[var7];
                if (creativeModeTab != this) {
                    set.addAll(creativeModeTab.getSearchTabDisplayItems(featureFlagSet, bl));
                }
            }

            output.acceptAll(set);
        }
    }).setBackgroundSuffix("item_search.png");
    public static final CreativeModeTab TAB_TOOLS = new CreativeModeTab(6, Component.translatable("itemGroup.tools")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.DIAMOND_PICKAXE);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.WOODEN_SHOVEL);
            output.accept((ItemLike)Items.WOODEN_PICKAXE);
            output.accept((ItemLike)Items.WOODEN_AXE);
            output.accept((ItemLike)Items.WOODEN_HOE);
            output.accept((ItemLike)Items.STONE_SHOVEL);
            output.accept((ItemLike)Items.STONE_PICKAXE);
            output.accept((ItemLike)Items.STONE_AXE);
            output.accept((ItemLike)Items.STONE_HOE);
            output.accept((ItemLike)Items.IRON_SHOVEL);
            output.accept((ItemLike)Items.IRON_PICKAXE);
            output.accept((ItemLike)Items.IRON_AXE);
            output.accept((ItemLike)Items.IRON_HOE);
            output.accept((ItemLike)Items.GOLDEN_SHOVEL);
            output.accept((ItemLike)Items.GOLDEN_PICKAXE);
            output.accept((ItemLike)Items.GOLDEN_AXE);
            output.accept((ItemLike)Items.GOLDEN_HOE);
            output.accept((ItemLike)Items.DIAMOND_SHOVEL);
            output.accept((ItemLike)Items.DIAMOND_PICKAXE);
            output.accept((ItemLike)Items.DIAMOND_AXE);
            output.accept((ItemLike)Items.DIAMOND_HOE);
            output.accept((ItemLike)Items.NETHERITE_SHOVEL);
            output.accept((ItemLike)Items.NETHERITE_PICKAXE);
            output.accept((ItemLike)Items.NETHERITE_AXE);
            output.accept((ItemLike)Items.NETHERITE_HOE);
            output.accept((ItemLike)Items.BUCKET);
            output.accept((ItemLike)Items.WATER_BUCKET);
            output.accept((ItemLike)Items.PUFFERFISH_BUCKET);
            output.accept((ItemLike)Items.SALMON_BUCKET);
            output.accept((ItemLike)Items.COD_BUCKET);
            output.accept((ItemLike)Items.TROPICAL_FISH_BUCKET);
            output.accept((ItemLike)Items.AXOLOTL_BUCKET);
            output.accept((ItemLike)Items.TADPOLE_BUCKET);
            output.accept((ItemLike)Items.LAVA_BUCKET);
            output.accept((ItemLike)Items.POWDER_SNOW_BUCKET);
            output.accept((ItemLike)Items.MILK_BUCKET);
            output.accept((ItemLike)Items.FISHING_ROD);
            output.accept((ItemLike)Items.FLINT_AND_STEEL);
            output.accept((ItemLike)Items.FIRE_CHARGE);
            output.accept((ItemLike)Items.BONE_MEAL);
            output.accept((ItemLike)Items.SHEARS);
            output.accept((ItemLike)Items.NAME_TAG);
            output.accept((ItemLike)Items.LEAD);
            if (featureFlagSet.contains(FeatureFlags.BUNDLE)) {
                output.accept((ItemLike)Items.BUNDLE);
            }

            output.accept((ItemLike)Items.COMPASS);
            output.accept((ItemLike)Items.RECOVERY_COMPASS);
            output.accept((ItemLike)Items.CLOCK);
            output.accept((ItemLike)Items.SPYGLASS);
            output.accept((ItemLike)Items.MAP);
            output.accept((ItemLike)Items.WRITABLE_BOOK);
            output.accept((ItemLike)Items.ENDER_PEARL);
            output.accept((ItemLike)Items.ENDER_EYE);
            output.accept((ItemLike)Items.ELYTRA);
            output.accept((ItemLike)Items.FIREWORK_ROCKET);
            output.accept((ItemLike)Items.SADDLE);
            output.accept((ItemLike)Items.CARROT_ON_A_STICK);
            output.accept((ItemLike)Items.WARPED_FUNGUS_ON_A_STICK);
            output.accept((ItemLike)Items.OAK_BOAT);
            output.accept((ItemLike)Items.OAK_CHEST_BOAT);
            output.accept((ItemLike)Items.SPRUCE_BOAT);
            output.accept((ItemLike)Items.SPRUCE_CHEST_BOAT);
            output.accept((ItemLike)Items.BIRCH_BOAT);
            output.accept((ItemLike)Items.BIRCH_CHEST_BOAT);
            output.accept((ItemLike)Items.JUNGLE_BOAT);
            output.accept((ItemLike)Items.JUNGLE_CHEST_BOAT);
            output.accept((ItemLike)Items.ACACIA_BOAT);
            output.accept((ItemLike)Items.ACACIA_CHEST_BOAT);
            output.accept((ItemLike)Items.DARK_OAK_BOAT);
            output.accept((ItemLike)Items.DARK_OAK_CHEST_BOAT);
            output.accept((ItemLike)Items.MANGROVE_BOAT);
            output.accept((ItemLike)Items.MANGROVE_CHEST_BOAT);
            output.accept((ItemLike)Items.BAMBOO_RAFT);
            output.accept((ItemLike)Items.BAMBOO_CHEST_RAFT);
            output.accept((ItemLike)Items.MINECART);
            output.accept((ItemLike)Items.CHEST_MINECART);
            output.accept((ItemLike)Items.FURNACE_MINECART);
            output.accept((ItemLike)Items.TNT_MINECART);
            output.accept((ItemLike)Items.HOPPER_MINECART);
            CreativeModeTabs.generateInstrumentTypes(output, Items.GOAT_HORN, InstrumentTags.GOAT_HORNS, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            output.accept((ItemLike)Items.MUSIC_DISC_13);
            output.accept((ItemLike)Items.MUSIC_DISC_CAT);
            output.accept((ItemLike)Items.MUSIC_DISC_BLOCKS);
            output.accept((ItemLike)Items.MUSIC_DISC_CHIRP);
            output.accept((ItemLike)Items.MUSIC_DISC_FAR);
            output.accept((ItemLike)Items.MUSIC_DISC_MALL);
            output.accept((ItemLike)Items.MUSIC_DISC_MELLOHI);
            output.accept((ItemLike)Items.MUSIC_DISC_STAL);
            output.accept((ItemLike)Items.MUSIC_DISC_STRAD);
            output.accept((ItemLike)Items.MUSIC_DISC_WARD);
            output.accept((ItemLike)Items.MUSIC_DISC_11);
            output.accept((ItemLike)Items.MUSIC_DISC_WAIT);
            output.accept((ItemLike)Items.MUSIC_DISC_OTHERSIDE);
            output.accept((ItemLike)Items.MUSIC_DISC_5);
            output.accept((ItemLike)Items.MUSIC_DISC_PIGSTEP);
            output.accept((ItemLike)Items.EXPERIENCE_BOTTLE);
        }
    };
    public static final CreativeModeTab TAB_COMBAT = new CreativeModeTab(7, Component.translatable("itemGroup.combat")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.NETHERITE_SWORD);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.WOODEN_SWORD);
            output.accept((ItemLike)Items.STONE_SWORD);
            output.accept((ItemLike)Items.IRON_SWORD);
            output.accept((ItemLike)Items.GOLDEN_SWORD);
            output.accept((ItemLike)Items.DIAMOND_SWORD);
            output.accept((ItemLike)Items.NETHERITE_SWORD);
            output.accept((ItemLike)Items.TRIDENT);
            output.accept((ItemLike)Items.SHIELD);
            output.accept((ItemLike)Items.LEATHER_HELMET);
            output.accept((ItemLike)Items.LEATHER_CHESTPLATE);
            output.accept((ItemLike)Items.LEATHER_LEGGINGS);
            output.accept((ItemLike)Items.LEATHER_BOOTS);
            output.accept((ItemLike)Items.CHAINMAIL_HELMET);
            output.accept((ItemLike)Items.CHAINMAIL_CHESTPLATE);
            output.accept((ItemLike)Items.CHAINMAIL_LEGGINGS);
            output.accept((ItemLike)Items.CHAINMAIL_BOOTS);
            output.accept((ItemLike)Items.IRON_HELMET);
            output.accept((ItemLike)Items.IRON_CHESTPLATE);
            output.accept((ItemLike)Items.IRON_LEGGINGS);
            output.accept((ItemLike)Items.IRON_BOOTS);
            output.accept((ItemLike)Items.GOLDEN_HELMET);
            output.accept((ItemLike)Items.GOLDEN_CHESTPLATE);
            output.accept((ItemLike)Items.GOLDEN_LEGGINGS);
            output.accept((ItemLike)Items.GOLDEN_BOOTS);
            output.accept((ItemLike)Items.DIAMOND_HELMET);
            output.accept((ItemLike)Items.DIAMOND_CHESTPLATE);
            output.accept((ItemLike)Items.DIAMOND_LEGGINGS);
            output.accept((ItemLike)Items.DIAMOND_BOOTS);
            output.accept((ItemLike)Items.NETHERITE_HELMET);
            output.accept((ItemLike)Items.NETHERITE_CHESTPLATE);
            output.accept((ItemLike)Items.NETHERITE_LEGGINGS);
            output.accept((ItemLike)Items.NETHERITE_BOOTS);
            output.accept((ItemLike)Items.TURTLE_HELMET);
            output.accept((ItemLike)Items.LEATHER_HORSE_ARMOR);
            output.accept((ItemLike)Items.IRON_HORSE_ARMOR);
            output.accept((ItemLike)Items.GOLDEN_HORSE_ARMOR);
            output.accept((ItemLike)Items.DIAMOND_HORSE_ARMOR);
            output.accept((ItemLike)Items.TOTEM_OF_UNDYING);
            output.accept((ItemLike)Items.TNT);
            output.accept((ItemLike)Items.END_CRYSTAL);
            output.accept((ItemLike)Items.SNOWBALL);
            output.accept((ItemLike)Items.EGG);
            output.accept((ItemLike)Items.BOW);
            output.accept((ItemLike)Items.CROSSBOW);
            output.accept((ItemLike)Items.ARROW);
            output.accept((ItemLike)Items.SPECTRAL_ARROW);
            CreativeModeTabs.generatePotionEffectTypes(output, Items.TIPPED_ARROW, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    };
    public static final CreativeModeTab TAB_CONSUMABLES = new CreativeModeTab(8, Component.translatable("itemGroup.consumables")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.GOLDEN_APPLE);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.APPLE);
            output.accept((ItemLike)Items.GOLDEN_APPLE);
            output.accept((ItemLike)Items.ENCHANTED_GOLDEN_APPLE);
            output.accept((ItemLike)Items.MELON_SLICE);
            output.accept((ItemLike)Items.SWEET_BERRIES);
            output.accept((ItemLike)Items.GLOW_BERRIES);
            output.accept((ItemLike)Items.CHORUS_FRUIT);
            output.accept((ItemLike)Items.CARROT);
            output.accept((ItemLike)Items.GOLDEN_CARROT);
            output.accept((ItemLike)Items.POTATO);
            output.accept((ItemLike)Items.BAKED_POTATO);
            output.accept((ItemLike)Items.POISONOUS_POTATO);
            output.accept((ItemLike)Items.BEETROOT);
            output.accept((ItemLike)Items.DRIED_KELP);
            output.accept((ItemLike)Items.COD);
            output.accept((ItemLike)Items.SALMON);
            output.accept((ItemLike)Items.TROPICAL_FISH);
            output.accept((ItemLike)Items.PUFFERFISH);
            output.accept((ItemLike)Items.BEEF);
            output.accept((ItemLike)Items.PORKCHOP);
            output.accept((ItemLike)Items.CHICKEN);
            output.accept((ItemLike)Items.RABBIT);
            output.accept((ItemLike)Items.MUTTON);
            output.accept((ItemLike)Items.COOKED_COD);
            output.accept((ItemLike)Items.COOKED_SALMON);
            output.accept((ItemLike)Items.COOKED_BEEF);
            output.accept((ItemLike)Items.COOKED_PORKCHOP);
            output.accept((ItemLike)Items.COOKED_CHICKEN);
            output.accept((ItemLike)Items.COOKED_RABBIT);
            output.accept((ItemLike)Items.COOKED_MUTTON);
            output.accept((ItemLike)Items.BREAD);
            output.accept((ItemLike)Items.COOKIE);
            output.accept((ItemLike)Items.CAKE);
            output.accept((ItemLike)Items.PUMPKIN_PIE);
            output.accept((ItemLike)Items.ROTTEN_FLESH);
            output.accept((ItemLike)Items.SPIDER_EYE);
            output.accept((ItemLike)Items.MUSHROOM_STEW);
            output.accept((ItemLike)Items.BEETROOT_SOUP);
            output.accept((ItemLike)Items.RABBIT_STEW);
            output.accept((ItemLike)Items.MILK_BUCKET);
            output.accept((ItemLike)Items.HONEY_BOTTLE);
            CreativeModeTabs.generatePotionEffectTypes(output, Items.POTION, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            CreativeModeTabs.generatePotionEffectTypes(output, Items.SPLASH_POTION, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            CreativeModeTabs.generatePotionEffectTypes(output, Items.LINGERING_POTION, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    };
    public static final CreativeModeTab TAB_CRAFTING = new CreativeModeTab(9, Component.translatable("itemGroup.crafting")) {
        private static final Set<EnchantmentCategory> ENCHANTMENT_CATEGORIES;

        public ItemStack makeIcon() {
            return new ItemStack(Items.IRON_INGOT);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.COAL);
            output.accept((ItemLike)Items.CHARCOAL);
            output.accept((ItemLike)Items.RAW_IRON);
            output.accept((ItemLike)Items.RAW_COPPER);
            output.accept((ItemLike)Items.RAW_GOLD);
            output.accept((ItemLike)Items.LAPIS_LAZULI);
            output.accept((ItemLike)Items.EMERALD);
            output.accept((ItemLike)Items.DIAMOND);
            output.accept((ItemLike)Items.ANCIENT_DEBRIS);
            output.accept((ItemLike)Items.QUARTZ);
            output.accept((ItemLike)Items.AMETHYST_SHARD);
            output.accept((ItemLike)Items.IRON_NUGGET);
            output.accept((ItemLike)Items.GOLD_NUGGET);
            output.accept((ItemLike)Items.IRON_INGOT);
            output.accept((ItemLike)Items.COPPER_INGOT);
            output.accept((ItemLike)Items.GOLD_INGOT);
            output.accept((ItemLike)Items.NETHERITE_SCRAP);
            output.accept((ItemLike)Items.NETHERITE_INGOT);
            output.accept((ItemLike)Items.STICK);
            output.accept((ItemLike)Items.FLINT);
            output.accept((ItemLike)Items.WHEAT);
            output.accept((ItemLike)Items.BONE);
            output.accept((ItemLike)Items.BONE_MEAL);
            output.accept((ItemLike)Items.STRING);
            output.accept((ItemLike)Items.FEATHER);
            output.accept((ItemLike)Items.SNOWBALL);
            output.accept((ItemLike)Items.EGG);
            output.accept((ItemLike)Items.LEATHER);
            output.accept((ItemLike)Items.RABBIT_HIDE);
            output.accept((ItemLike)Items.HONEYCOMB);
            output.accept((ItemLike)Items.INK_SAC);
            output.accept((ItemLike)Items.GLOW_INK_SAC);
            output.accept((ItemLike)Items.SCUTE);
            output.accept((ItemLike)Items.SLIME_BALL);
            output.accept((ItemLike)Items.CLAY_BALL);
            output.accept((ItemLike)Items.PRISMARINE_SHARD);
            output.accept((ItemLike)Items.PRISMARINE_CRYSTALS);
            output.accept((ItemLike)Items.NAUTILUS_SHELL);
            output.accept((ItemLike)Items.HEART_OF_THE_SEA);
            output.accept((ItemLike)Items.BLAZE_ROD);
            output.accept((ItemLike)Items.NETHER_STAR);
            output.accept((ItemLike)Items.ENDER_PEARL);
            output.accept((ItemLike)Items.ENDER_EYE);
            output.accept((ItemLike)Items.SHULKER_SHELL);
            output.accept((ItemLike)Items.POPPED_CHORUS_FRUIT);
            output.accept((ItemLike)Items.ECHO_SHARD);
            output.accept((ItemLike)Items.DISC_FRAGMENT_5);
            output.accept((ItemLike)Items.WHITE_DYE);
            output.accept((ItemLike)Items.LIGHT_GRAY_DYE);
            output.accept((ItemLike)Items.GRAY_DYE);
            output.accept((ItemLike)Items.BLACK_DYE);
            output.accept((ItemLike)Items.BROWN_DYE);
            output.accept((ItemLike)Items.RED_DYE);
            output.accept((ItemLike)Items.ORANGE_DYE);
            output.accept((ItemLike)Items.YELLOW_DYE);
            output.accept((ItemLike)Items.LIME_DYE);
            output.accept((ItemLike)Items.GREEN_DYE);
            output.accept((ItemLike)Items.CYAN_DYE);
            output.accept((ItemLike)Items.LIGHT_BLUE_DYE);
            output.accept((ItemLike)Items.BLUE_DYE);
            output.accept((ItemLike)Items.PURPLE_DYE);
            output.accept((ItemLike)Items.MAGENTA_DYE);
            output.accept((ItemLike)Items.PINK_DYE);
            output.accept((ItemLike)Items.BOWL);
            output.accept((ItemLike)Items.BRICK);
            output.accept((ItemLike)Items.NETHER_BRICK);
            output.accept((ItemLike)Items.PAPER);
            output.accept((ItemLike)Items.BOOK);
            output.accept((ItemLike)Items.FIREWORK_STAR);
            output.accept((ItemLike)Items.GLASS_BOTTLE);
            output.accept((ItemLike)Items.NETHER_WART);
            output.accept((ItemLike)Items.REDSTONE);
            output.accept((ItemLike)Items.GLOWSTONE_DUST);
            output.accept((ItemLike)Items.GUNPOWDER);
            output.accept((ItemLike)Items.DRAGON_BREATH);
            output.accept((ItemLike)Items.FERMENTED_SPIDER_EYE);
            output.accept((ItemLike)Items.BLAZE_POWDER);
            output.accept((ItemLike)Items.SUGAR);
            output.accept((ItemLike)Items.RABBIT_FOOT);
            output.accept((ItemLike)Items.GLISTERING_MELON_SLICE);
            output.accept((ItemLike)Items.SPIDER_EYE);
            output.accept((ItemLike)Items.PUFFERFISH);
            output.accept((ItemLike)Items.MAGMA_CREAM);
            output.accept((ItemLike)Items.GOLDEN_CARROT);
            output.accept((ItemLike)Items.GHAST_TEAR);
            output.accept((ItemLike)Items.TURTLE_HELMET);
            output.accept((ItemLike)Items.PHANTOM_MEMBRANE);
            output.accept((ItemLike)Items.FLOWER_BANNER_PATTERN);
            output.accept((ItemLike)Items.CREEPER_BANNER_PATTERN);
            output.accept((ItemLike)Items.SKULL_BANNER_PATTERN);
            output.accept((ItemLike)Items.MOJANG_BANNER_PATTERN);
            output.accept((ItemLike)Items.GLOBE_BANNER_PATTERN);
            output.accept((ItemLike)Items.PIGLIN_BANNER_PATTERN);
            CreativeModeTabs.generateEnchantmentBookTypesOnlyMaxLevel(output, ENCHANTMENT_CATEGORIES, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            CreativeModeTabs.generateEnchantmentBookTypesAllLevels(output, ENCHANTMENT_CATEGORIES, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
        }

        static {
            ENCHANTMENT_CATEGORIES = EnumSet.of(EnchantmentCategory.VANISHABLE, EnchantmentCategory.DIGGER, EnchantmentCategory.FISHING_ROD, EnchantmentCategory.BREAKABLE, EnchantmentCategory.ARMOR, EnchantmentCategory.ARMOR_FEET, EnchantmentCategory.ARMOR_HEAD, EnchantmentCategory.ARMOR_LEGS, EnchantmentCategory.ARMOR_CHEST, EnchantmentCategory.BOW, EnchantmentCategory.WEAPON, EnchantmentCategory.WEARABLE, EnchantmentCategory.TRIDENT, EnchantmentCategory.CROSSBOW);
        }
    };
    public static final CreativeModeTab TAB_SPAWN_EGGS = new CreativeModeTab(10, Component.translatable("itemGroup.spawnEggs")) {
        public ItemStack makeIcon() {
            return new ItemStack(Items.PIG_SPAWN_EGG);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
            output.accept((ItemLike)Items.SPAWNER);
            output.accept((ItemLike)Items.ALLAY_SPAWN_EGG);
            output.accept((ItemLike)Items.AXOLOTL_SPAWN_EGG);
            output.accept((ItemLike)Items.BAT_SPAWN_EGG);
            output.accept((ItemLike)Items.BEE_SPAWN_EGG);
            output.accept((ItemLike)Items.BLAZE_SPAWN_EGG);
            output.accept((ItemLike)Items.CAMEL_SPAWN_EGG);
            output.accept((ItemLike)Items.CAT_SPAWN_EGG);
            output.accept((ItemLike)Items.CAVE_SPIDER_SPAWN_EGG);
            output.accept((ItemLike)Items.CHICKEN_SPAWN_EGG);
            output.accept((ItemLike)Items.COD_SPAWN_EGG);
            output.accept((ItemLike)Items.COW_SPAWN_EGG);
            output.accept((ItemLike)Items.CREEPER_SPAWN_EGG);
            output.accept((ItemLike)Items.DOLPHIN_SPAWN_EGG);
            output.accept((ItemLike)Items.DONKEY_SPAWN_EGG);
            output.accept((ItemLike)Items.DROWNED_SPAWN_EGG);
            output.accept((ItemLike)Items.ELDER_GUARDIAN_SPAWN_EGG);
            output.accept((ItemLike)Items.ENDERMAN_SPAWN_EGG);
            output.accept((ItemLike)Items.ENDERMITE_SPAWN_EGG);
            output.accept((ItemLike)Items.EVOKER_SPAWN_EGG);
            output.accept((ItemLike)Items.FOX_SPAWN_EGG);
            output.accept((ItemLike)Items.FROG_SPAWN_EGG);
            output.accept((ItemLike)Items.GHAST_SPAWN_EGG);
            output.accept((ItemLike)Items.GLOW_SQUID_SPAWN_EGG);
            output.accept((ItemLike)Items.GOAT_SPAWN_EGG);
            output.accept((ItemLike)Items.GUARDIAN_SPAWN_EGG);
            output.accept((ItemLike)Items.HOGLIN_SPAWN_EGG);
            output.accept((ItemLike)Items.HORSE_SPAWN_EGG);
            output.accept((ItemLike)Items.HUSK_SPAWN_EGG);
            output.accept((ItemLike)Items.IRON_GOLEM_SPAWN_EGG);
            output.accept((ItemLike)Items.LLAMA_SPAWN_EGG);
            output.accept((ItemLike)Items.MAGMA_CUBE_SPAWN_EGG);
            output.accept((ItemLike)Items.MOOSHROOM_SPAWN_EGG);
            output.accept((ItemLike)Items.MULE_SPAWN_EGG);
            output.accept((ItemLike)Items.OCELOT_SPAWN_EGG);
            output.accept((ItemLike)Items.PANDA_SPAWN_EGG);
            output.accept((ItemLike)Items.PARROT_SPAWN_EGG);
            output.accept((ItemLike)Items.PHANTOM_SPAWN_EGG);
            output.accept((ItemLike)Items.PIG_SPAWN_EGG);
            output.accept((ItemLike)Items.PIGLIN_SPAWN_EGG);
            output.accept((ItemLike)Items.PIGLIN_BRUTE_SPAWN_EGG);
            output.accept((ItemLike)Items.PILLAGER_SPAWN_EGG);
            output.accept((ItemLike)Items.POLAR_BEAR_SPAWN_EGG);
            output.accept((ItemLike)Items.PUFFERFISH_SPAWN_EGG);
            output.accept((ItemLike)Items.RABBIT_SPAWN_EGG);
            output.accept((ItemLike)Items.RAVAGER_SPAWN_EGG);
            output.accept((ItemLike)Items.SALMON_SPAWN_EGG);
            output.accept((ItemLike)Items.SHEEP_SPAWN_EGG);
            output.accept((ItemLike)Items.SHULKER_SPAWN_EGG);
            output.accept((ItemLike)Items.SILVERFISH_SPAWN_EGG);
            output.accept((ItemLike)Items.SKELETON_SPAWN_EGG);
            output.accept((ItemLike)Items.SKELETON_HORSE_SPAWN_EGG);
            output.accept((ItemLike)Items.SLIME_SPAWN_EGG);
            output.accept((ItemLike)Items.SNOW_GOLEM_SPAWN_EGG);
            output.accept((ItemLike)Items.SPIDER_SPAWN_EGG);
            output.accept((ItemLike)Items.SQUID_SPAWN_EGG);
            output.accept((ItemLike)Items.STRAY_SPAWN_EGG);
            output.accept((ItemLike)Items.STRIDER_SPAWN_EGG);
            output.accept((ItemLike)Items.TADPOLE_SPAWN_EGG);
            output.accept((ItemLike)Items.TRADER_LLAMA_SPAWN_EGG);
            output.accept((ItemLike)Items.TROPICAL_FISH_SPAWN_EGG);
            output.accept((ItemLike)Items.TURTLE_SPAWN_EGG);
            output.accept((ItemLike)Items.VEX_SPAWN_EGG);
            output.accept((ItemLike)Items.VILLAGER_SPAWN_EGG);
            output.accept((ItemLike)Items.VINDICATOR_SPAWN_EGG);
            output.accept((ItemLike)Items.WANDERING_TRADER_SPAWN_EGG);
            output.accept((ItemLike)Items.WARDEN_SPAWN_EGG);
            output.accept((ItemLike)Items.WITCH_SPAWN_EGG);
            output.accept((ItemLike)Items.WITHER_SKELETON_SPAWN_EGG);
            output.accept((ItemLike)Items.WOLF_SPAWN_EGG);
            output.accept((ItemLike)Items.ZOGLIN_SPAWN_EGG);
            output.accept((ItemLike)Items.ZOMBIE_SPAWN_EGG);
            output.accept((ItemLike)Items.ZOMBIE_HORSE_SPAWN_EGG);
            output.accept((ItemLike)Items.ZOMBIE_VILLAGER_SPAWN_EGG);
            output.accept((ItemLike)Items.ZOMBIFIED_PIGLIN_SPAWN_EGG);
        }
    };
    public static final CreativeModeTab TAB_INVENTORY = (new CreativeModeTab(11, Component.translatable("itemGroup.inventory")) {
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.CHEST);
        }

        public void generateDisplayItems(FeatureFlagSet featureFlagSet, CreativeModeTab.Output output, boolean bl) {
        }
    }).setBackgroundSuffix("inventory.png").hideScroll().hideTitle();
    public static final CreativeModeTab[] TABS;

    private static CreativeModeTab[] createTabList(CreativeModeTab... creativeModeTabs) {
        CreativeModeTab[] creativeModeTabs2 = new CreativeModeTab[creativeModeTabs.length];
        CreativeModeTab[] var2 = creativeModeTabs;
        int var3 = creativeModeTabs.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            CreativeModeTab creativeModeTab = var2[var4];
            int i = creativeModeTab.getId();
            CreativeModeTab creativeModeTab2 = creativeModeTabs2[i];
            if (creativeModeTab2 != null) {
                throw new IllegalStateException("Duplicate tab on id " + i + ": " + creativeModeTab2.getDisplayName().getString() + " vs. " + creativeModeTab.getDisplayName().getString());
            }

            creativeModeTabs2[i] = creativeModeTab;
        }

        for(int j = 0; j < creativeModeTabs2.length; ++j) {
            if (creativeModeTabs2[j] == null) {
                throw new IllegalStateException("Missing tab id " + j);
            }
        }

        return creativeModeTabs2;
    }

    static void generatePotionEffectTypes(CreativeModeTab.Output output, Item item, CreativeModeTab.TabVisibility tabVisibility) {
        Iterator var3 = Registry.POTION.iterator();

        while(var3.hasNext()) {
            Potion potion = (Potion)var3.next();
            if (potion != Potions.EMPTY) {
                output.accept(PotionUtils.setPotion(new ItemStack(item), potion), tabVisibility);
            }
        }

    }

    static void generateEnchantmentBookTypesOnlyMaxLevel(CreativeModeTab.Output output, Set<EnchantmentCategory> set, CreativeModeTab.TabVisibility tabVisibility) {
        Iterator var3 = Registry.ENCHANTMENT.iterator();

        while(var3.hasNext()) {
            Enchantment enchantment = (Enchantment)var3.next();
            if (set.contains(enchantment.category)) {
                output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, enchantment.getMaxLevel())), tabVisibility);
            }
        }

    }

    static void generateEnchantmentBookTypesAllLevels(CreativeModeTab.Output output, Set<EnchantmentCategory> set, CreativeModeTab.TabVisibility tabVisibility) {
        Iterator var3 = Registry.ENCHANTMENT.iterator();

        while(true) {
            Enchantment enchantment;
            do {
                if (!var3.hasNext()) {
                    return;
                }

                enchantment = (Enchantment)var3.next();
            } while(!set.contains(enchantment.category));

            for(int i = enchantment.getMinLevel(); i <= enchantment.getMaxLevel(); ++i) {
                output.accept(EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantment, i)), tabVisibility);
            }
        }
    }

    static void generateInstrumentTypes(CreativeModeTab.Output output, Item item, TagKey<Instrument> tagKey, CreativeModeTab.TabVisibility tabVisibility) {
        Iterator var4 = Registry.INSTRUMENT.getTagOrEmpty(tagKey).iterator();

        while(var4.hasNext()) {
            Holder<Instrument> holder = (Holder)var4.next();
            output.accept(InstrumentItem.create(item, holder), tabVisibility);
        }

    }

    static {
        TABS = createTabList(TAB_BUILDING_BLOCKS, TAB_NATURAL, TAB_FUNCTIONAL, TAB_REDSTONE, TAB_HOTBAR, TAB_SEARCH, TAB_TOOLS, TAB_COMBAT, TAB_CONSUMABLES, TAB_CRAFTING, TAB_SPAWN_EGGS, TAB_INVENTORY);
    }
}

