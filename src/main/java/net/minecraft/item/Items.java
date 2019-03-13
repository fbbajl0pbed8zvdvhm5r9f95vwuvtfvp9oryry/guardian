package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31649886;
import net.minecraft.unmapped.C_47293892;
import net.minecraft.unmapped.C_56151295;
import net.minecraft.unmapped.C_63588017;
import net.minecraft.unmapped.C_83676245;
import net.minecraft.unmapped.C_85101534;
import net.minecraft.unmapped.C_88890461;
import net.minecraft.unmapped.C_98104865;
import net.minecraft.util.registry.Registry;

public class Items {
    public static final Item AIR = m_67581304(Blocks.AIR, new AirItem(Blocks.AIR, new Item.Properties()));
    public static final Item STONE = m_36770979(Blocks.STONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRANITE = m_36770979(Blocks.GRANITE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_GRANITE = m_36770979(Blocks.POLISHED_GRANITE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DIORITE = m_36770979(Blocks.DIORITE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_DIORITE = m_36770979(Blocks.POLISHED_DIORITE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ANDESITE = m_36770979(Blocks.ANDESITE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_ANDESITE = m_36770979(Blocks.POLISHED_ANDESITE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRASS_BLOCK = m_36770979(Blocks.GRASS_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DIRT = m_36770979(Blocks.DIRT, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item COARSE_DIRT = m_36770979(Blocks.COARSE_DIRT, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PODZOL = m_36770979(Blocks.PODZOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item COBBLESTONE = m_36770979(Blocks.COBBLESTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_PLANKS = m_36770979(Blocks.OAK_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SPRUCE_PLANKS = m_36770979(Blocks.SPRUCE_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BIRCH_PLANKS = m_36770979(Blocks.BIRCH_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JUNGLE_PLANKS = m_36770979(Blocks.JUNGLE_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ACACIA_PLANKS = m_36770979(Blocks.ACACIA_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_OAK_PLANKS = m_36770979(Blocks.DARK_OAK_PLANKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_SAPLING = m_36770979(Blocks.OAK_SAPLING, CreativeModeTab.DECORATIONS);
    public static final Item SPRUCE_SAPLING = m_36770979(Blocks.ALL, CreativeModeTab.DECORATIONS);
    public static final Item BIRCH_SAPLING = m_36770979(Blocks.BIRCH_SAPLING, CreativeModeTab.DECORATIONS);
    public static final Item JUNGLE_SAPLING = m_36770979(Blocks.JUNGLE_SAPLING, CreativeModeTab.DECORATIONS);
    public static final Item ACACIA_SAPLING = m_36770979(Blocks.ACACIA_SAPLING, CreativeModeTab.DECORATIONS);
    public static final Item DARK_OAK_SAPLING = m_36770979(Blocks.DARK_OAK_SAPLING, CreativeModeTab.DECORATIONS);
    public static final Item BEDROCK = m_36770979(Blocks.BEDROCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SAND = m_36770979(Blocks.SAND, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_SAND = m_36770979(Blocks.RED_SAND, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRAVEL = m_36770979(Blocks.GRAVEL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GOLD_ORE = m_36770979(Blocks.GOLD_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item IRON_ORE = m_36770979(Blocks.IRON_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item COAL_ORE = m_36770979(Blocks.COAL_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_LOG = m_36770979(Blocks.OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SPRUCE_LOG = m_36770979(Blocks.SPRUCE_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BIRCH_LOG = m_36770979(Blocks.BIRCH_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JUNGLE_LOG = m_36770979(Blocks.JUNGLE_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ACACIA_LOG = m_36770979(Blocks.ACACIA_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_OAK_LOG = m_36770979(Blocks.DARK_OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_OAK_LOG = m_36770979(Blocks.STRIPPED_OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_SPRUCE_LOG = m_36770979(Blocks.STRIPPED_SPRUCE_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_BIRCH_LOG = m_36770979(Blocks.STRIPPED_BIRCH_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_JUNGLE_LOG = m_36770979(Blocks.STRIPPED_JUNGLE_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_ACACIA_LOG = m_36770979(Blocks.STRIPPED_ACACIA_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_DARK_OAK_LOG = m_36770979(Blocks.STRIPPED_DARK_OAK_LOG, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_OAK_WOOD = m_36770979(Blocks.STRIPPED_OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_SPRUCE_WOOD = m_36770979(Blocks.STRIPPED_SPRUCE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_BIRCH_WOOD = m_36770979(Blocks.STRIPPED_BIRCH_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_JUNGLE_WOOD = m_36770979(Blocks.STRIPPED_JUNGLE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_ACACIA_WOOD = m_36770979(Blocks.STRIPPED_ACACIA_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRIPPED_DARK_OAK_WOOD = m_36770979(Blocks.STRIPPED_DARK_OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_WOOD = m_36770979(Blocks.OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SPRUCE_WOOD = m_36770979(Blocks.SPRUCE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BIRCH_WOOD = m_36770979(Blocks.BIRCH_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JUNGLE_WOOD = m_36770979(Blocks.JUNGLE_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ACACIA_WOOD = m_36770979(Blocks.ACACIA_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_OAK_WOOD = m_36770979(Blocks.DARK_OAK_WOOD, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_LEAVES = m_36770979(Blocks.OAK_LEAVES, CreativeModeTab.DECORATIONS);
    public static final Item SPRUCE_LEAVES = m_36770979(Blocks.SPRUCE_LEAVES, CreativeModeTab.DECORATIONS);
    public static final Item BIRCH_LEAVES = m_36770979(Blocks.BIRCH_LEAVES, CreativeModeTab.DECORATIONS);
    public static final Item JUNGLE_LEAVES = m_36770979(Blocks.JUNGLE_LEAVES, CreativeModeTab.DECORATIONS);
    public static final Item ACACIA_LEAVES = m_36770979(Blocks.ACACIA_LEAVES, CreativeModeTab.DECORATIONS);
    public static final Item DARK_OAK_LEAVES = m_36770979(Blocks.DARK_OAK_LEAVES, CreativeModeTab.DECORATIONS);
    public static final Item SPONGE = m_36770979(Blocks.SPONGE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item WET_SPONGE = m_36770979(Blocks.WET_SPONGE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GLASS = m_36770979(Blocks.GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LAPIS_ORE = m_36770979(Blocks.LAPIS_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LAPIS_BLOCK = m_36770979(Blocks.LAPIS_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DISPENSER = m_36770979(Blocks.DISPENSER, CreativeModeTab.REDSTONE);
    public static final Item SANDSTONE = m_36770979(Blocks.SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CHISELED_SANDSTONE = m_36770979(Blocks.CHISELED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CUT_SANDSTONE = m_36770979(Blocks.CUT_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item NOTE_BLOCK = m_36770979(Blocks.NOTE_BLOCK, CreativeModeTab.REDSTONE);
    public static final Item POWERED_RAIL = m_36770979(Blocks.POWERED_RAIL, CreativeModeTab.TRANSPORTATION);
    public static final Item DETECTOR_RAIL = m_36770979(Blocks.DETECTOR_RAIL, CreativeModeTab.TRANSPORTATION);
    public static final Item STICKY_PISTON = m_36770979(Blocks.STICKY_PISTON, CreativeModeTab.REDSTONE);
    public static final Item COBWEB = m_36770979(Blocks.WEB, CreativeModeTab.DECORATIONS);
    public static final Item GRASS = m_36770979(Blocks.GRASS, CreativeModeTab.DECORATIONS);
    public static final Item FERN = m_36770979(Blocks.FERN, CreativeModeTab.DECORATIONS);
    public static final Item DEAD_BUSH = m_36770979(Blocks.DEADBUSH, CreativeModeTab.DECORATIONS);
    public static final Item SEAGRASS = m_36770979(Blocks.SEA_GRASS, CreativeModeTab.DECORATIONS);
    public static final Item SEA_PICKLE = m_36770979(Blocks.SEA_PICKLE, CreativeModeTab.DECORATIONS);
    public static final Item PISTON = m_36770979(Blocks.PISTON, CreativeModeTab.REDSTONE);
    public static final Item WHITE_WOOL = m_36770979(Blocks.WHITE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ORANGE_WOOL = m_36770979(Blocks.ORANGE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MAGENTA_WOOL = m_36770979(Blocks.MAGENTA_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_BLUE_WOOL = m_36770979(Blocks.LIGHT_BLUE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item YELLOW_WOOL = m_36770979(Blocks.YELLOW_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIME_WOOL = m_36770979(Blocks.LIME_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PINK_WOOL = m_36770979(Blocks.PINK_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRAY_WOOL = m_36770979(Blocks.GRAY_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_GRAY_WOOL = m_36770979(Blocks.LIGHT_GRAY_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CYAN_WOOL = m_36770979(Blocks.CYAN_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPLE_WOOL = m_36770979(Blocks.PURPLE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLUE_WOOL = m_36770979(Blocks.BLUE_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BROWN_WOOL = m_36770979(Blocks.BROWN_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GREEN_WOOL = m_36770979(Blocks.GREEN_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_WOOL = m_36770979(Blocks.RED_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLACK_WOOL = m_36770979(Blocks.BLACK_WOOL, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DANDELION = m_36770979(Blocks.DANDELION, CreativeModeTab.DECORATIONS);
    public static final Item POPPY = m_36770979(Blocks.POPPY, CreativeModeTab.DECORATIONS);
    public static final Item BLUE_ORCHID = m_36770979(Blocks.BLUE_ORCHID, CreativeModeTab.DECORATIONS);
    public static final Item ALLIUM = m_36770979(Blocks.ALLIUM, CreativeModeTab.DECORATIONS);
    public static final Item AZURE_BLUET = m_36770979(Blocks.AZURE_BLUET, CreativeModeTab.DECORATIONS);
    public static final Item RED_TULIP = m_36770979(Blocks.RED_TULIP, CreativeModeTab.DECORATIONS);
    public static final Item ORANGE_TULIP = m_36770979(Blocks.ORANGE_TULIP, CreativeModeTab.DECORATIONS);
    public static final Item WHITE_TULIP = m_36770979(Blocks.WHITE_TULIP, CreativeModeTab.DECORATIONS);
    public static final Item PINK_TULIP = m_36770979(Blocks.PINK_TULIP, CreativeModeTab.DECORATIONS);
    public static final Item OXEYE_DAISY = m_36770979(Blocks.OXEYE_DAISY, CreativeModeTab.DECORATIONS);
    public static final Item CORNFLOWER = m_36770979(Blocks.CORNFLOWER, CreativeModeTab.DECORATIONS);
    public static final Item LILY_OF_THE_VALLEY = m_36770979(Blocks.LILY_OF_THE_VALLEY, CreativeModeTab.DECORATIONS);
    public static final Item WITHER_ROSE = m_36770979(Blocks.WITHER_ROSE, CreativeModeTab.DECORATIONS);
    public static final Item BROWN_MUSHROOM = m_36770979(Blocks.BROWN_MUSHROOM, CreativeModeTab.DECORATIONS);
    public static final Item RED_MUSHROOM = m_36770979(Blocks.RED_MUSHROOM, CreativeModeTab.DECORATIONS);
    public static final Item GOLD_BLOCK = m_36770979(Blocks.GOLD_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item IRON_BLOCK = m_36770979(Blocks.IRON_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_SLAB = m_36770979(Blocks.OAK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SPRUCE_SLAB = m_36770979(Blocks.SPRUCE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BIRCH_SLAB = m_36770979(Blocks.BIRCH_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JUNGLE_SLAB = m_36770979(Blocks.JUNGLE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ACACIA_SLAB = m_36770979(Blocks.ACACIA_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_OAK_SLAB = m_36770979(Blocks.DARK_OAK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STONE_SLAB = m_36770979(Blocks.STONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_STONE_SLAB = m_36770979(Blocks.SMOOTH_STONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SANDSTONE_SLAB = m_36770979(Blocks.SANDSTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PETRIFIED_OAK_SLAB = m_36770979(Blocks.PETRIFIED_OAK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item COBBLESTONE_SLAB = m_36770979(Blocks.COBBLESTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BRICK_SLAB = m_36770979(Blocks.BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STONE_BRICK_SLAB = m_36770979(Blocks.STONE_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item NETHER_BRICK_SLAB = m_36770979(Blocks.NETHER_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item QUARTZ_SLAB = m_36770979(Blocks.QUARTZ_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_SANDSTONE_SLAB = m_36770979(Blocks.RED_SANDSTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPUR_SLAB = m_36770979(Blocks.PURPUR_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PRISMARINE_SLAB = m_36770979(Blocks.PRISMARINE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PRISMARINE_BRICK_SLAB = m_36770979(Blocks.PRISMARINE_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_PRISMARINE_SLAB = m_36770979(Blocks.DARK_PRISMARINE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_QUARTZ = m_36770979(Blocks.SMOOTH_QUARTZ, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_RED_SANDSTONE = m_36770979(Blocks.SMOOTH_RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_SANDSTONE = m_36770979(Blocks.SMOOTH_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_STONE = m_36770979(Blocks.SMOOTH_STONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BRICKS = m_36770979(Blocks.BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item TNT = m_36770979(Blocks.TNT, CreativeModeTab.REDSTONE);
    public static final Item BOOKSHELF = m_36770979(Blocks.BOOKSHELF, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MOSSY_COBBLESTONE = m_36770979(Blocks.MOSSY_COBBLESTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OBSIDIAN = m_36770979(Blocks.OBSIDIAN, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item TORCH = m_62370236(
        new WheatSeedsItem(Blocks.TORCH, Blocks.WALL_TORCH, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item END_ROD = m_36770979(Blocks.END_ROD, CreativeModeTab.DECORATIONS);
    public static final Item CHORUS_PLANT = m_36770979(Blocks.CHORUS_PLANT, CreativeModeTab.DECORATIONS);
    public static final Item CHORUS_FLOWER = m_36770979(Blocks.CHORUS_FLOWER, CreativeModeTab.DECORATIONS);
    public static final Item PURPUR_BLOCK = m_36770979(Blocks.PURPUR_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPUR_PILLAR = m_36770979(Blocks.PURPUR_PILLAR, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPUR_STAIRS = m_36770979(Blocks.PURPUR_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SPAWNER = m_61994509(Blocks.MOB_SPAWNER);
    public static final Item OAK_STAIRS = m_36770979(Blocks.OAK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CHEST = m_36770979(Blocks.CHEST, CreativeModeTab.DECORATIONS);
    public static final Item DIAMOND_ORE = m_36770979(Blocks.DIAMOND_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DIAMOND_BLOCK = m_36770979(Blocks.DIAMOND_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CRAFTING_TABLE = m_36770979(Blocks.CRAFTING_TABLE, CreativeModeTab.DECORATIONS);
    public static final Item FARMLAND = m_36770979(Blocks.FARMLAND, CreativeModeTab.DECORATIONS);
    public static final Item FURNACE = m_36770979(Blocks.FURNACE, CreativeModeTab.DECORATIONS);
    public static final Item LADDER = m_36770979(Blocks.LADDER, CreativeModeTab.DECORATIONS);
    public static final Item RAIL = m_36770979(Blocks.RAIL, CreativeModeTab.TRANSPORTATION);
    public static final Item COBBLESTONE_STAIRS = m_36770979(Blocks.COBBLESTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LEVER = m_36770979(Blocks.LEVER, CreativeModeTab.REDSTONE);
    public static final Item STONE_PRESSURE_PLATE = m_36770979(Blocks.STONE_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item OAK_PRESSURE_PLATE = m_36770979(Blocks.OAK_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item SPRUCE_PRESSURE_PLATE = m_36770979(Blocks.SPRUCE_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item BIRCH_PRESSURE_PLATE = m_36770979(Blocks.BIRCH_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item JUNGLE_PRESSURE_PLATE = m_36770979(Blocks.JUNGLE_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item ACACIA_PRESSURE_PLATE = m_36770979(Blocks.ACACIA_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item DARK_OAK_PRESSURE_PLATE = m_36770979(Blocks.DARK_OAK_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item REDSTONE_ORE = m_36770979(Blocks.REDSTONE_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item REDSTONE_TORCH = m_62370236(
        new WheatSeedsItem(Blocks.REDSTONE_TORCH, Blocks.REDSTONE_WALL_TORCH, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE))
    );
    public static final Item STONE_BUTTON = m_36770979(Blocks.STONE_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item SNOW = m_36770979(Blocks.SNOW_LAYER, CreativeModeTab.DECORATIONS);
    public static final Item ICE = m_36770979(Blocks.ICE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SNOW_BLOCK = m_36770979(Blocks.SNOW, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CACTUS = m_36770979(Blocks.CACTUS, CreativeModeTab.DECORATIONS);
    public static final Item CLAY = m_36770979(Blocks.CLAY, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JUKEBOX = m_36770979(Blocks.JUKEBOX, CreativeModeTab.DECORATIONS);
    public static final Item OAK_FENCE = m_36770979(Blocks.FENCE, CreativeModeTab.DECORATIONS);
    public static final Item SPRUCE_FENCE = m_36770979(Blocks.SPRUCE_FENCE, CreativeModeTab.DECORATIONS);
    public static final Item BIRCH_FENCE = m_36770979(Blocks.BIRCH_FENCE, CreativeModeTab.DECORATIONS);
    public static final Item JUNGLE_FENCE = m_36770979(Blocks.JUNGLE_FENCE, CreativeModeTab.DECORATIONS);
    public static final Item ACACIA_FENCE = m_36770979(Blocks.ACACIA_FENCE, CreativeModeTab.DECORATIONS);
    public static final Item DARK_OAK_FENCE = m_36770979(Blocks.DARK_OAK_FENCE, CreativeModeTab.DECORATIONS);
    public static final Item PUMPKIN = m_36770979(Blocks.PUMPKIN, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CARVED_PUMPKIN = m_36770979(Blocks.CARVED_PUMPKIN, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item NETHERRACK = m_36770979(Blocks.NETHERRACK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SOUL_SAND = m_36770979(Blocks.SOUL_SAND, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GLOWSTONE = m_36770979(Blocks.GLOWSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JACK_O_LANTERN = m_36770979(Blocks.LIT_PUMPKIN, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item OAK_TRAPDOOR = m_36770979(Blocks.OAK_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item SPRUCE_TRAPDOOR = m_36770979(Blocks.SPRUCE_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item BIRCH_TRAPDOOR = m_36770979(Blocks.BIRCH_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item JUNGLE_TRAPDOOR = m_36770979(Blocks.JUNGLE_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item ACACIA_TRAPDOOR = m_36770979(Blocks.ACACIA_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item DARK_OAK_TRAPDOOR = m_36770979(Blocks.DARK_OAK_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item INFESTED_STONE = m_36770979(Blocks.INFESTED_STONE, CreativeModeTab.DECORATIONS);
    public static final Item INFESTED_COBBLESTONE = m_36770979(Blocks.INFESTED_COBBLESTONE, CreativeModeTab.DECORATIONS);
    public static final Item INFESTED_STONE_BRICKS = m_36770979(Blocks.INFESTED_STONE_BRICKS, CreativeModeTab.DECORATIONS);
    public static final Item INFESTED_MOSSY_STONE_BRICKS = m_36770979(Blocks.INFESTED_MOSSY_STONE_BRICKS, CreativeModeTab.DECORATIONS);
    public static final Item INFESTED_CRACKED_STONE_BRICKS = m_36770979(Blocks.INFESTED_CRACKED_STONE_BRICKS, CreativeModeTab.DECORATIONS);
    public static final Item INFESTED_CHISELED_STONE_BRICKS = m_36770979(Blocks.INFESTED_CHISELED_STONE_BRICKS, CreativeModeTab.DECORATIONS);
    public static final Item STONE_BRICKS = m_36770979(Blocks.STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MOSSY_STONE_BRICKS = m_36770979(Blocks.MOSSY_STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CRACKED_STONE_BRICKS = m_36770979(Blocks.CRACKED_STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CHISELED_STONE_BRICKS = m_36770979(Blocks.CHISELED_STONE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BROWN_MUSHROOM_BLOCK = m_36770979(Blocks.BROWN_MUSHROOM_BLOCK, CreativeModeTab.DECORATIONS);
    public static final Item RED_MUSHROOM_BLOCK = m_36770979(Blocks.RED_MUSHROOM_BLOCK, CreativeModeTab.DECORATIONS);
    public static final Item MUSHROOM_STEM = m_36770979(Blocks.MUSHROOM_STEM, CreativeModeTab.DECORATIONS);
    public static final Item IRON_BARS = m_36770979(Blocks.IRON_BARS, CreativeModeTab.DECORATIONS);
    public static final Item GLASS_PANE = m_36770979(Blocks.GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item MELON = m_36770979(Blocks.MELON_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item VINE = m_36770979(Blocks.VINE, CreativeModeTab.DECORATIONS);
    public static final Item OAK_FENCE_GATE = m_36770979(Blocks.FENCE_GATE, CreativeModeTab.REDSTONE);
    public static final Item SPRUCE_FENCE_GATE = m_36770979(Blocks.SPRUCE_FENCE_GATE, CreativeModeTab.REDSTONE);
    public static final Item BIRCH_FENCE_GATE = m_36770979(Blocks.BIRCH_FENCE_GATE, CreativeModeTab.REDSTONE);
    public static final Item JUNGLE_FENCE_GATE = m_36770979(Blocks.JUNGLE_FENCE_GATE, CreativeModeTab.REDSTONE);
    public static final Item ACACIA_FENCE_GATE = m_36770979(Blocks.ACACIA_FENCE_GATE, CreativeModeTab.REDSTONE);
    public static final Item DARK_OAK_FENCE_GATE = m_36770979(Blocks.DARK_OAK_FENCE_GATE, CreativeModeTab.REDSTONE);
    public static final Item BRICK_STAIRS = m_36770979(Blocks.BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STONE_BRICK_STAIRS = m_36770979(Blocks.STONE_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MYCELIUM = m_36770979(Blocks.MYCELIUM, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LILY_PAD = m_62370236(new LilyPadItem(Blocks.LILY_PAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item NETHER_BRICKS = m_36770979(Blocks.NETHER_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item NETHER_BRICK_FENCE = m_36770979(Blocks.NETHER_BRICK_FENCE, CreativeModeTab.DECORATIONS);
    public static final Item NETHER_BRICK_STAIRS = m_36770979(Blocks.NETHER_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ENCHANTING_TABLE = m_36770979(Blocks.ENCHANTING_TABLE, CreativeModeTab.DECORATIONS);
    public static final Item END_PORTAL_FRAME = m_36770979(Blocks.END_PORTAL_FRAME, CreativeModeTab.DECORATIONS);
    public static final Item END_STONE = m_36770979(Blocks.END_STONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item END_STONE_BRICKS = m_36770979(Blocks.END_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DRAGON_EGG = m_62370236(new BlockItem(Blocks.DRAGON_EGG, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item REDSTONE_LAMP = m_36770979(Blocks.REDSTONE_LAMP, CreativeModeTab.REDSTONE);
    public static final Item SANDSTONE_STAIRS = m_36770979(Blocks.SANDSTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item EMERALD_ORE = m_36770979(Blocks.EMERALD_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ENDER_CHEST = m_36770979(Blocks.ENDER_CHEST, CreativeModeTab.DECORATIONS);
    public static final Item TRIPWIRE_HOOK = m_36770979(Blocks.TRIPWIRE_HOOK, CreativeModeTab.REDSTONE);
    public static final Item EMERALD_BLOCK = m_36770979(Blocks.EMERALD_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SPRUCE_STAIRS = m_36770979(Blocks.SPRUCE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BIRCH_STAIRS = m_36770979(Blocks.BIRCH_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item JUNGLE_STAIRS = m_36770979(Blocks.JUNGLE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item COMMAND_BLOCK = m_62370236(new ShulkerBoxItem(Blocks.COMMAND_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item BEACON = m_62370236(new BlockItem(Blocks.BEACON, new Item.Properties().creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE)));
    public static final Item COBBLESTONE_WALL = m_36770979(Blocks.COBBLESTONE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item MOSSY_COBBLESTONE_WALL = m_36770979(Blocks.MOSSY_COBBLESTONE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item BRICK_WALL = m_36770979(Blocks.BRICK_WALL, CreativeModeTab.DECORATIONS);
    public static final Item PRISMARINE_WALL = m_36770979(Blocks.PRISMARINE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item RED_SANDSTONE_WALL = m_36770979(Blocks.RED_SANDSTONE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item MOSSY_STONE_BRICK_WALL = m_36770979(Blocks.MOSSY_STONE_BRICK_WALL, CreativeModeTab.DECORATIONS);
    public static final Item GRANITE_WALL = m_36770979(Blocks.GRANITE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item STONE_BRICK_WALL = m_36770979(Blocks.STONE_BRICK_WALL, CreativeModeTab.DECORATIONS);
    public static final Item NETHER_BRICK_WALL = m_36770979(Blocks.NETHER_BRICK_WALL, CreativeModeTab.DECORATIONS);
    public static final Item ANDESITE_WALL = m_36770979(Blocks.ANDESITE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item RED_NETHER_BRICK_WALL = m_36770979(Blocks.RED_NETHER_BRICK_WALL, CreativeModeTab.DECORATIONS);
    public static final Item SANDSTONE_WALL = m_36770979(Blocks.SANDSTONE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item END_STONE_BRICK_WALL = m_36770979(Blocks.END_STONE_BRICK_WALL, CreativeModeTab.DECORATIONS);
    public static final Item DIORITE_WALL = m_36770979(Blocks.DIORITE_WALL, CreativeModeTab.DECORATIONS);
    public static final Item OAK_BUTTON = m_36770979(Blocks.OAK_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item SPRUCE_BUTTON = m_36770979(Blocks.SPRUCE_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item BIRCH_BUTTON = m_36770979(Blocks.BIRCH_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item JUNGLE_BUTTON = m_36770979(Blocks.JUNGLE_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item ACACIA_BUTTON = m_36770979(Blocks.ACACIA_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item DARK_OAK_BUTTON = m_36770979(Blocks.DARK_OAK_BUTTON, CreativeModeTab.REDSTONE);
    public static final Item ANVIL = m_36770979(Blocks.ANVIL, CreativeModeTab.DECORATIONS);
    public static final Item CHIPPED_ANVIL = m_36770979(Blocks.CHIPPED_ANVIL, CreativeModeTab.DECORATIONS);
    public static final Item DAMAGED_ANVIL = m_36770979(Blocks.DAMAGED_ANVIL, CreativeModeTab.DECORATIONS);
    public static final Item TRAPPED_CHEST = m_36770979(Blocks.TRAPPED_CHEST, CreativeModeTab.REDSTONE);
    public static final Item LIGHT_WEIGHTED_PRESSURE_PLATE = m_36770979(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item HEAVY_WEIGHTED_PRESSURE_PLATE = m_36770979(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE, CreativeModeTab.REDSTONE);
    public static final Item DAYLIGHT_DETECTOR = m_36770979(Blocks.DAYLIGHT_DETECTOR, CreativeModeTab.REDSTONE);
    public static final Item REDSTONE_BLOCK = m_36770979(Blocks.REDSTONE_BLOCK, CreativeModeTab.REDSTONE);
    public static final Item NETHER_QUARTZ_ORE = m_36770979(Blocks.QUARTZ_ORE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item HOPPER = m_36770979(Blocks.HOPPER, CreativeModeTab.REDSTONE);
    public static final Item CHISELED_QUARTZ_BLOCK = m_36770979(Blocks.CHISELED_QUARTZ_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item QUARTZ_BLOCK = m_36770979(Blocks.QUARTZ_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item QUARTZ_PILLAR = m_36770979(Blocks.QUARTZ_PILLAR, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item QUARTZ_STAIRS = m_36770979(Blocks.QUARTZ_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ACTIVATOR_RAIL = m_36770979(Blocks.ACTIVATOR_RAIL, CreativeModeTab.TRANSPORTATION);
    public static final Item DROPPER = m_36770979(Blocks.DROPPER, CreativeModeTab.REDSTONE);
    public static final Item WHITE_TERRACOTTA = m_36770979(Blocks.WHITE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ORANGE_TERRACOTTA = m_36770979(Blocks.ORANGE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MAGENTA_TERRACOTTA = m_36770979(Blocks.MAGENTA_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_BLUE_TERRACOTTA = m_36770979(Blocks.LIGHT_BLUE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item YELLOW_TERRACOTTA = m_36770979(Blocks.YELLOW_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIME_TERRACOTTA = m_36770979(Blocks.LIME_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PINK_TERRACOTTA = m_36770979(Blocks.PINK_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRAY_TERRACOTTA = m_36770979(Blocks.GRAY_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_GRAY_TERRACOTTA = m_36770979(Blocks.LIGHT_GRAY_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CYAN_TERRACOTTA = m_36770979(Blocks.CYAN_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPLE_TERRACOTTA = m_36770979(Blocks.PURPLE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLUE_TERRACOTTA = m_36770979(Blocks.BLUE_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BROWN_TERRACOTTA = m_36770979(Blocks.BROWN_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GREEN_TERRACOTTA = m_36770979(Blocks.GREEN_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_TERRACOTTA = m_36770979(Blocks.RED_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLACK_TERRACOTTA = m_36770979(Blocks.BLACK_TERRACOTTA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BARRIER = m_61994509(Blocks.BARRIER);
    public static final Item IRON_TRAPDOOR = m_36770979(Blocks.IRON_TRAPDOOR, CreativeModeTab.REDSTONE);
    public static final Item HAY = m_36770979(Blocks.HAY, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item WHITE_CARPET = m_36770979(Blocks.WHITE_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item ORANGE_CARPET = m_36770979(Blocks.ORANGE_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item MAGENTA_CARPET = m_36770979(Blocks.MAGENTA_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item LIGHT_BLUE_CARPET = m_36770979(Blocks.LIGHT_BLUE_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item YELLOW_CARPET = m_36770979(Blocks.YELLOW_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item LIME_CARPET = m_36770979(Blocks.LIME_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item PINK_CARPET = m_36770979(Blocks.PINK_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item GRAY_CARPET = m_36770979(Blocks.GRAY_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item LIGHT_GRAY_CARPET = m_36770979(Blocks.LIGHT_GRAY_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item CYAN_CARPET = m_36770979(Blocks.CYAN_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item PURPLE_CARPET = m_36770979(Blocks.PURPLE_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item BLUE_CARPET = m_36770979(Blocks.BLUE_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item BROWN_CARPET = m_36770979(Blocks.BROWN_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item GREEN_CARPET = m_36770979(Blocks.GREEN_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item RED_CARPET = m_36770979(Blocks.RED_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item BLACK_CARPET = m_36770979(Blocks.BLACK_CARPET, CreativeModeTab.DECORATIONS);
    public static final Item TERRACOTTA = m_36770979(Blocks.HARDENED_CLAY, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item COAL_BLOCK = m_36770979(Blocks.COAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PACKED_ICE = m_36770979(Blocks.PACKED_ICE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ACACIA_STAIRS = m_36770979(Blocks.ACACIA_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_OAK_STAIRS = m_36770979(Blocks.DARK_OAK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SLIME = m_36770979(Blocks.SLIME, CreativeModeTab.DECORATIONS);
    public static final Item GRASS_PATH = m_36770979(Blocks.GRASS_PATH, CreativeModeTab.DECORATIONS);
    public static final Item SUNFLOWER = m_62370236(new DoubleBlockItem(Blocks.SUNFLOWER, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item LILAC = m_62370236(new DoubleBlockItem(Blocks.LILAC, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item ROSE_BUSH = m_62370236(new DoubleBlockItem(Blocks.ROSE_BUSH, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item PEONY = m_62370236(new DoubleBlockItem(Blocks.PEONY, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item TALL_GRASS = m_62370236(new DoubleBlockItem(Blocks.TALL_GRASS, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item LARGE_FERN = m_62370236(new DoubleBlockItem(Blocks.LARGE_FERN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item WHITE_STAINED_GLASS = m_36770979(Blocks.WHITE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ORANGE_STAINED_GLASS = m_36770979(Blocks.ORANGE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MAGENTA_STAINED_GLASS = m_36770979(Blocks.MAGENTA_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_BLUE_STAINED_GLASS = m_36770979(Blocks.LIGHT_BLUE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item YELLOW_STAINED_GLASS = m_36770979(Blocks.YELLOW_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIME_STAINED_GLASS = m_36770979(Blocks.LIME_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PINK_STAINED_GLASS = m_36770979(Blocks.PINK_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRAY_STAINED_GLASS = m_36770979(Blocks.GRAY_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_GRAY_STAINED_GLASS = m_36770979(Blocks.LIGHT_GRAY_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CYAN_STAINED_GLASS = m_36770979(Blocks.CYAN_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPLE_STAINED_GLASS = m_36770979(Blocks.PURPLE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLUE_STAINED_GLASS = m_36770979(Blocks.BLUE_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BROWN_STAINED_GLASS = m_36770979(Blocks.BROWN_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GREEN_STAINED_GLASS = m_36770979(Blocks.GREEN_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_STAINED_GLASS = m_36770979(Blocks.RED_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLACK_STAINED_GLASS = m_36770979(Blocks.BLACK_STAINED_GLASS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item WHITE_STAINED_GLASS_PANE = m_36770979(Blocks.WHITE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item ORANGE_STAINED_GLASS_PANE = m_36770979(Blocks.ORANGE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item MAGENTA_STAINED_GLASS_PANE = m_36770979(Blocks.MAGENTA_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item LIGHT_BLUE_STAINED_GLASS_PANE = m_36770979(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item YELLOW_STAINED_GLASS_PANE = m_36770979(Blocks.YELLOW_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item LIME_STAINED_GLASS_PANE = m_36770979(Blocks.LIME_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item PINK_STAINED_GLASS_PANE = m_36770979(Blocks.PINK_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item GRAY_STAINED_GLASS_PANE = m_36770979(Blocks.GRAY_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item LIGHT_GRAY_STAINED_GLASS_PANE = m_36770979(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item CYAN_STAINED_GLASS_PANE = m_36770979(Blocks.CYAN_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item PURPLE_STAINED_GLASS_PANE = m_36770979(Blocks.PURPLE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item BLUE_STAINED_GLASS_PANE = m_36770979(Blocks.BLUE_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item BROWN_STAINED_GLASS_PANE = m_36770979(Blocks.BROWN_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item GREEN_STAINED_GLASS_PANE = m_36770979(Blocks.GREEN_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item RED_STAINED_GLASS_PANE = m_36770979(Blocks.RED_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item BLACK_STAINED_GLASS_PANE = m_36770979(Blocks.BLACK_STAINED_GLASS_PANE, CreativeModeTab.DECORATIONS);
    public static final Item PRISMARINE = m_36770979(Blocks.PRISMARINE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PRISMARINE_BRICKS = m_36770979(Blocks.PRISMARINE_BRICKS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_PRISMARINE = m_36770979(Blocks.DARK_PRISMARINE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PRISMARINE_STAIRS = m_36770979(Blocks.PRISMARINE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PRISMARINE_BRICK_STAIRS = m_36770979(Blocks.PRISMARINE_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DARK_PRISMARINE_STAIRS = m_36770979(Blocks.DARK_PRISMARINE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SEA_LANTERN = m_36770979(Blocks.SEA_LANTERN, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_SANDSTONE = m_36770979(Blocks.RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CHISELED_RED_SANDSTONE = m_36770979(Blocks.CHISELED_RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CUT_RED_SANDSTONE = m_36770979(Blocks.CUT_RED_SANDSTONE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_SANDSTONE_STAIRS = m_36770979(Blocks.RED_SANDSTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item REPEATING_COMMAND_BLOCK = m_62370236(new ShulkerBoxItem(Blocks.REPEATING_COMMAND_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item CHAIN_COMMAND_BLOCK = m_62370236(new ShulkerBoxItem(Blocks.CHAIN_COMMAND_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item MAGMA = m_36770979(Blocks.MAGMA, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item NETHER_WART_BLOCK = m_36770979(Blocks.NETHER_WART_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_NETHER_BRICKS = m_36770979(Blocks.RED_NETHER_BRICK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BONE_BLOCK = m_36770979(Blocks.BONE_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STRUCTURE_VOID = m_61994509(Blocks.STRUCTURE_VOID);
    public static final Item OBSERVER = m_36770979(Blocks.OBSERVER, CreativeModeTab.REDSTONE);
    public static final Item SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item WHITE_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.WHITE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item ORANGE_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.ORANGE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item MAGENTA_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.MAGENTA_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIGHT_BLUE_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.LIGHT_BLUE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item YELLOW_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.YELLOW_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIME_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.LIME_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item PINK_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.PINK_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GRAY_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.GRAY_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIGHT_GRAY_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.SILVER_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item CYAN_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.CYAN_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item PURPLE_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.PURPLE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLUE_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.BLUE_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BROWN_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.BROWN_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GREEN_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.GREEN_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item RED_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.RED_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLACK_SHULKER_BOX = m_62370236(
        new BlockItem(Blocks.BLACK_SHULKER_BOX, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item WHITE_GLAZED_TERRACOTTA = m_36770979(Blocks.WHITE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item ORANGE_GLAZED_TERRACOTTA = m_36770979(Blocks.ORANGE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item MAGENTA_GLAZED_TERRACOTTA = m_36770979(Blocks.MAGENTA_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item LIGHT_BLUE_GLAZED_TERRACOTTA = m_36770979(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item YELLOW_GLAZED_TERRACOTTA = m_36770979(Blocks.YELLOW_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item LIME_GLAZED_TERRACOTTA = m_36770979(Blocks.LIME_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item PINK_GLAZED_TERRACOTTA = m_36770979(Blocks.PINK_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item GRAY_GLAZED_TERRACOTTA = m_36770979(Blocks.GRAY_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item LIGHT_GRAY_GLAZED_TERRACOTTA = m_36770979(Blocks.SILVER_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item CYAN_GLAZED_TERRACOTTA = m_36770979(Blocks.CYAN_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item PURPLE_GLAZED_TERRACOTTA = m_36770979(Blocks.PURPLE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item BLUE_GLAZED_TERRACOTTA = m_36770979(Blocks.BLUE_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item BROWN_GLAZED_TERRACOTTA = m_36770979(Blocks.BROWN_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item GREEN_GLAZED_TERRACOTTA = m_36770979(Blocks.GREEN_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item RED_GLAZED_TERRACOTTA = m_36770979(Blocks.RED_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item BLACK_GLAZED_TERRACOTTA = m_36770979(Blocks.BLACK_GLAZED_TERRACOTTA, CreativeModeTab.DECORATIONS);
    public static final Item WHITE_CONCRETE = m_36770979(Blocks.WHITE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ORANGE_CONCRETE = m_36770979(Blocks.ORANGE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MAGENTA_CONCRETE = m_36770979(Blocks.MAGENTA_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_BLUE_CONCRETE = m_36770979(Blocks.LIGHT_BLUE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item YELLOW_CONCRETE = m_36770979(Blocks.YELLOW_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIME_CONCRETE = m_36770979(Blocks.LIME_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PINK_CONCRETE = m_36770979(Blocks.PINK_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRAY_CONCRETE = m_36770979(Blocks.GRAY_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_GRAY_CONCRETE = m_36770979(Blocks.LIGHT_GRAY_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CYAN_CONCRETE = m_36770979(Blocks.CYAN_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPLE_CONCRETE = m_36770979(Blocks.PURPLE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLUE_CONCRETE = m_36770979(Blocks.BLUE_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BROWN_CONCRETE = m_36770979(Blocks.BROWN_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GREEN_CONCRETE = m_36770979(Blocks.GREEN_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_CONCRETE = m_36770979(Blocks.RED_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLACK_CONCRETE = m_36770979(Blocks.BLACK_CONCRETE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item WHITE_CONCRETE_POWDER = m_36770979(Blocks.WHITE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ORANGE_CONCRETE_POWDER = m_36770979(Blocks.ORANGE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MAGENTA_CONCRETE_POWDER = m_36770979(Blocks.MAGENTA_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_BLUE_CONCRETE_POWDER = m_36770979(Blocks.LIGHT_BLUE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item YELLOW_CONCRETE_POWDER = m_36770979(Blocks.YELLOW_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIME_CONCRETE_POWDER = m_36770979(Blocks.LIME_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PINK_CONCRETE_POWDER = m_36770979(Blocks.PINK_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRAY_CONCRETE_POWDER = m_36770979(Blocks.GRAY_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item LIGHT_GRAY_CONCRETE_POWDER = m_36770979(Blocks.LIGHT_GRAY_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CYAN_CONCRETE_POWDER = m_36770979(Blocks.CYAN_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item PURPLE_CONCRETE_POWDER = m_36770979(Blocks.PURPLE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLUE_CONCRETE_POWDER = m_36770979(Blocks.BLUE_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BROWN_CONCRETE_POWDER = m_36770979(Blocks.BROWN_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GREEN_CONCRETE_POWDER = m_36770979(Blocks.GREEN_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_CONCRETE_POWDER = m_36770979(Blocks.RED_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BLACK_CONCRETE_POWDER = m_36770979(Blocks.BLACK_CONCRETE_POWDER, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item TURTLE_EGG = m_36770979(Blocks.TURTLE_EGG, CreativeModeTab.MISC);
    public static final Item DEAD_TUBE_CORAL_BLOCK = m_36770979(Blocks.DEAD_TUBE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DEAD_BRAIN_CORAL_BLOCK = m_36770979(Blocks.DEAD_BRAIN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DEAD_BUBBLE_CORAL_BLOCK = m_36770979(Blocks.DEAD_BUBBLE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DEAD_FIRE_CORAL_BLOCK = m_36770979(Blocks.DEAD_FIRE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DEAD_HORN_CORAL_BLOCK = m_36770979(Blocks.DEAD_HORN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item TUBE_CORAL_BLOCK = m_36770979(Blocks.TUBE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BRAIN_CORAL_BLOCK = m_36770979(Blocks.BRAIN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BUBBLE_CORAL_BLOCK = m_36770979(Blocks.BUBBLE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item FIRE_CORAL_BLOCK = m_36770979(Blocks.FIRE_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item HORN_CORAL_BLOCK = m_36770979(Blocks.HORN_CORAL_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item TUBE_CORAL = m_36770979(Blocks.TUBE_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item BRAIN_CORAL = m_36770979(Blocks.BRAIN_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item BUBBLE_CORAL = m_36770979(Blocks.BUBBLE_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item FIRE_CORAL = m_36770979(Blocks.FIRE_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item HORN_CORAL = m_36770979(Blocks.HORN_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item DEAD_BRAIN_CORAL = m_36770979(Blocks.DEAD_BRAIN_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item DEAD_BUBBLE_CORAL = m_36770979(Blocks.DEAD_BUBBLE_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item DEAD_FIRE_CORAL = m_36770979(Blocks.DEAD_FIRE_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item DEAD_HORN_CORAL = m_36770979(Blocks.DEAD_HORN_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item DEAD_TUBE_CORAL = m_36770979(Blocks.DEAD_TUBE_CORAL, CreativeModeTab.DECORATIONS);
    public static final Item TUBE_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.TUBE_CORAL_FAN, Blocks.TUBE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BRAIN_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.BRAIN_CORAL_FAN, Blocks.BRAIN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BUBBLE_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.BUBBLE_CORAL_FAN, Blocks.BUBBLE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item FIRE_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.FIRE_CORAL_FAN, Blocks.FIRE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item HORN_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.HORN_CORAL_FAN, Blocks.HORN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item DEAD_TUBE_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.DEAD_TUBE_CORAL_FAN, Blocks.DEAD_TUBE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item DEAD_BRAIN_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.DEAD_BRAIN_CORAL_FAN, Blocks.DEAD_BRAIN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item DEAD_BUBBLE_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.DEAD_BUBBLE_CORAL_FAN, Blocks.DEAD_BUBBLE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item DEAD_FIRE_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.DEAD_FIRE_CORAL_FAN, Blocks.DEAD_FIRE_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item DEAD_HORN_CORAL_FAN = m_62370236(
        new WheatSeedsItem(Blocks.DEAD_HORN_CORAL_FAN, Blocks.DEAD_HORN_CORAL_WALL_FAN, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLUE_ICE = m_36770979(Blocks.BLUE_ICE, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item CONDUIT = m_62370236(
        new BlockItem(Blocks.CONDUIT, new Item.Properties().creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item POLISHED_GRANITE_STAIRS = m_36770979(Blocks.POLISHED_GRANITE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_RED_SANDSTONE_STAIRS = m_36770979(Blocks.SMOOTH_RED_SANDSTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MOSSY_STONE_BRICK_STAIRS = m_36770979(Blocks.MOSSY_STONE_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_DIORITE_STAIRS = m_36770979(Blocks.POLISHED_DIORITE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MOSSY_COBBLESTONE_STAIRS = m_36770979(Blocks.MOSSY_COBBLESTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item END_STONE_BRICK_STAIRS = m_36770979(Blocks.END_STONE_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item STONE_STAIRS = m_36770979(Blocks.STONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_SANDSTONE_STAIRS = m_36770979(Blocks.SMOOTH_SANDSTONE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_QUARTZ_STAIRS = m_36770979(Blocks.SMOOTH_QUARTZ_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRANITE_STAIRS = m_36770979(Blocks.GRANITE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ANDESITE_STAIRS = m_36770979(Blocks.ANDESITE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_NETHER_BRICK_STAIRS = m_36770979(Blocks.RED_NETHER_BRICK_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_ANDESITE_STAIRS = m_36770979(Blocks.POLISHED_ANDESITE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DIORITE_STAIRS = m_36770979(Blocks.DIORITE_STAIRS, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_GRANITE_SLAB = m_36770979(Blocks.POLISHED_GRANITE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_RED_SANDSTONE_SLAB = m_36770979(Blocks.SMOOTH_RED_SANDSTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MOSSY_STONE_BRICK_SLAB = m_36770979(Blocks.MOSSY_STONE_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_DIORITE_SLAB = m_36770979(Blocks.POLISHED_DIORITE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item MOSSY_COBBLESTONE_SLAB = m_36770979(Blocks.MOSSY_COBBLESTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item END_STONE_BRICK_SLAB = m_36770979(Blocks.END_STONE_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_SANDSTONE_SLAB = m_36770979(Blocks.SMOOTH_SANDSTONE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SMOOTH_QUARTZ_SLAB = m_36770979(Blocks.SMOOTH_QUARTZ_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item GRANITE_SLAB = m_36770979(Blocks.GRANITE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item ANDESITE_SLAB = m_36770979(Blocks.ANDESITE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item RED_NETHER_BRICK_SLAB = m_36770979(Blocks.RED_NETHER_BRICK_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item POLISHED_ANDESITE_SLAB = m_36770979(Blocks.POLISHED_ANDESITE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item DIORITE_SLAB = m_36770979(Blocks.DIORITE_SLAB, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item SCAFFOLDING = m_62370236(new C_98104865(Blocks.SCAFFOLDING, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item IRON_DOOR = m_62370236(new DoubleBlockItem(Blocks.IRON_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
    public static final Item OAK_DOOR = m_62370236(new DoubleBlockItem(Blocks.WOODEN_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
    public static final Item SPRUCE_DOOR = m_62370236(new DoubleBlockItem(Blocks.SPRUCE_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
    public static final Item BIRCH_DOOR = m_62370236(new DoubleBlockItem(Blocks.BIRCH_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
    public static final Item JUNGLE_DOOR = m_62370236(new DoubleBlockItem(Blocks.JUNGLE_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
    public static final Item ACACIA_DOOR = m_62370236(new DoubleBlockItem(Blocks.ACACIA_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE)));
    public static final Item DARK_OAK_DOOR = m_62370236(
        new DoubleBlockItem(Blocks.DARK_OAK_DOOR, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE))
    );
    public static final Item REPEATER = m_36770979(Blocks.REPEATER, CreativeModeTab.REDSTONE);
    public static final Item COMPARATOR = m_36770979(Blocks.COMPARATOR, CreativeModeTab.REDSTONE);
    public static final Item STRUCTURE_BLOCK = m_62370236(new ShulkerBoxItem(Blocks.STRUCTURE_BLOCK, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item JIGSAW = m_62370236(new ShulkerBoxItem(Blocks.JIGSAW, new Item.Properties().rarity(Rarity.EPIC)));
    public static final Item COMPOSTER = m_36770979(Blocks.COMPOSTER, CreativeModeTab.MISC);
    public static final Item TURTLE_HELMET = m_15523418(
        "turtle_helmet", new ArmorItem(BuiltInArmorTiers.TURTLE, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item SCUTE = m_15523418("scute", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item IRON_SHOVEL = m_15523418(
        "iron_shovel", new ShovelItem(BuiltInTiers.IRON, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item IRON_PICKAXE = m_15523418(
        "iron_pickaxe", new PickaxeItem(BuiltInTiers.IRON, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item IRON_AXE = m_15523418(
        "iron_axe", new AxeItem(BuiltInTiers.IRON, 6.0F, -3.1F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item FLINT_AND_STEEL = m_15523418(
        "flint_and_steel", new FlintAndSteelItem(new Item.Properties().maxDamageUnstackable(64).creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item APPLE = m_15523418(
        "apple", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_95830197))
    );
    public static final Item BOW = m_15523418("bow", new BowItem(new Item.Properties().maxDamageUnstackable(384).creativeModeTab(CreativeModeTab.COMBAT)));
    public static final Item ARROW = m_15523418("arrow", new ArrowItem(new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
    public static final Item COAL = m_15523418("coal", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item CHARCOAL = m_15523418("charcoal", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item DIAMOND = m_15523418("diamond", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item IRON_INGOT = m_15523418("iron_ingot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item GOLD_INGOT = m_15523418("gold_ingot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item IRON_SWORD = m_15523418(
        "iron_sword", new SwordItem(BuiltInTiers.IRON, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item WOODEN_SWORD = m_15523418(
        "wooden_sword", new SwordItem(BuiltInTiers.WOOD, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item WOODEN_SHOVEL = m_15523418(
        "wooden_shovel", new ShovelItem(BuiltInTiers.WOOD, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item WOODEN_PICKAXE = m_15523418(
        "wooden_pickaxe", new PickaxeItem(BuiltInTiers.WOOD, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item WOODEN_AXE = m_15523418(
        "wooden_axe", new AxeItem(BuiltInTiers.WOOD, 6.0F, -3.2F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item STONE_SWORD = m_15523418(
        "stone_sword", new SwordItem(BuiltInTiers.STONE, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item STONE_SHOVEL = m_15523418(
        "stone_shovel", new ShovelItem(BuiltInTiers.STONE, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item STONE_PICKAXE = m_15523418(
        "stone_pickaxe", new PickaxeItem(BuiltInTiers.STONE, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item STONE_AXE = m_15523418(
        "stone_axe", new AxeItem(BuiltInTiers.STONE, 7.0F, -3.2F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item DIAMOND_SWORD = m_15523418(
        "diamond_sword", new SwordItem(BuiltInTiers.DIAMOND, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item DIAMOND_SHOVEL = m_15523418(
        "diamond_shovel", new ShovelItem(BuiltInTiers.DIAMOND, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item DIAMOND_PICKAXE = m_15523418(
        "diamond_pickaxe", new PickaxeItem(BuiltInTiers.DIAMOND, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item DIAMOND_AXE = m_15523418(
        "diamond_axe", new AxeItem(BuiltInTiers.DIAMOND, 5.0F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item STICK = m_15523418("stick", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BOWL = m_15523418("bowl", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item MUSHROOM_STEW = m_15523418(
        "mushroom_stew", new StewItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_23360775))
    );
    public static final Item GOLDEN_SWORD = m_15523418(
        "golden_sword", new SwordItem(BuiltInTiers.GOLD, 3, -2.4F, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item GOLDEN_SHOVEL = m_15523418(
        "golden_shovel", new ShovelItem(BuiltInTiers.GOLD, 1.5F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item GOLDEN_PICKAXE = m_15523418(
        "golden_pickaxe", new PickaxeItem(BuiltInTiers.GOLD, 1, -2.8F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item GOLDEN_AXE = m_15523418(
        "golden_axe", new AxeItem(BuiltInTiers.GOLD, 6.0F, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item STRING = m_15523418("string", new ItemNameBlockItem(Blocks.TRIPWIRE, new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item FEATHER = m_15523418("feather", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item GUNPOWDER = m_15523418("gunpowder", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item WOODEN_HOE = m_15523418(
        "wooden_hoe", new HoeItem(BuiltInTiers.WOOD, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item STONE_HOE = m_15523418(
        "stone_hoe", new HoeItem(BuiltInTiers.STONE, -2.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item IRON_HOE = m_15523418(
        "iron_hoe", new HoeItem(BuiltInTiers.IRON, -1.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item DIAMOND_HOE = m_15523418(
        "diamond_hoe", new HoeItem(BuiltInTiers.DIAMOND, 0.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item GOLDEN_HOE = m_15523418(
        "golden_hoe", new HoeItem(BuiltInTiers.GOLD, -3.0F, new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item WHEAT_SEEDS = m_15523418(
        "wheat_seeds", new C_56151295(Blocks.WHEAT, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item WHEAT = m_15523418("wheat", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BREAD = m_15523418(
        "bread", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_66037909))
    );
    public static final Item LEATHER_HELMET = m_15523418(
        "leather_helmet", new C_31649886(BuiltInArmorTiers.LEATHER, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item LEATHER_CHESTPLATE = m_15523418(
        "leather_chestplate", new C_31649886(BuiltInArmorTiers.LEATHER, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item LEATHER_LEGGINGS = m_15523418(
        "leather_leggings", new C_31649886(BuiltInArmorTiers.LEATHER, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item LEATHER_BOOTS = m_15523418(
        "leather_boots", new C_31649886(BuiltInArmorTiers.LEATHER, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item CHAINMAIL_HELMET = m_15523418(
        "chainmail_helmet", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item CHAINMAIL_CHESTPLATE = m_15523418(
        "chainmail_chestplate", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item CHAINMAIL_LEGGINGS = m_15523418(
        "chainmail_leggings", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item CHAINMAIL_BOOTS = m_15523418(
        "chainmail_boots", new ArmorItem(BuiltInArmorTiers.CHAIN, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item IRON_HELMET = m_15523418(
        "iron_helmet", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item IRON_CHESTPLATE = m_15523418(
        "iron_chestplate", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item IRON_LEGGINGS = m_15523418(
        "iron_leggings", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item IRON_BOOTS = m_15523418(
        "iron_boots", new ArmorItem(BuiltInArmorTiers.IRON, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item DIAMOND_HELMET = m_15523418(
        "diamond_helmet", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item DIAMOND_CHESTPLATE = m_15523418(
        "diamond_chestplate", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item DIAMOND_LEGGINGS = m_15523418(
        "diamond_leggings", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item DIAMOND_BOOTS = m_15523418(
        "diamond_boots", new ArmorItem(BuiltInArmorTiers.DIAMOND, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item GOLDEN_HELMET = m_15523418(
        "golden_helmet", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item GOLDEN_CHESTPLATE = m_15523418(
        "golden_chestplate", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.CHEST, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item GOLDEN_LEGGINGS = m_15523418(
        "golden_leggings", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.LEGS, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item GOLDEN_BOOTS = m_15523418(
        "golden_boots", new ArmorItem(BuiltInArmorTiers.GOLD, EquipmentSlot.FEET, new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item FLINT = m_15523418("flint", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item PORKCHOP = m_15523418(
        "porkchop", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_05525205))
    );
    public static final Item COOKED_PORKCHOP = m_15523418(
        "cooked_porkchop", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_63332655))
    );
    public static final Item PAINTING = m_15523418(
        "painting", new DecorationItem(EntityType.PAINTING, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GOLDEN_APPLE = m_15523418(
        "golden_apple", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).rarity(Rarity.RARE).m_20914725(C_88890461.f_07562649))
    );
    public static final Item ENCHANTED_GOLDEN_APPLE = m_15523418(
        "enchanted_golden_apple",
        new EnchantedGoldenAppleItem(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).rarity(Rarity.EPIC).m_20914725(C_88890461.f_04792685))
    );
    public static final Item OAK_SIGN = m_15523418(
        "oak_sign",
        new SignItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS), Blocks.OAK_STANDING_SIGN, Blocks.OAK_WALL_SIGN)
    );
    public static final Item SPRUCE_SIGN = m_15523418(
        "spruce_sign",
        new SignItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS), Blocks.SPRUCE_STANDING_SIGN, Blocks.SPRUCE_WALL_SIGN)
    );
    public static final Item BIRCH_SIGN = m_15523418(
        "birch_sign",
        new SignItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS), Blocks.BIRCH_STANDING_SIGN, Blocks.BIRCH_WALL_SIGN)
    );
    public static final Item JUNGLE_SIGN = m_15523418(
        "jungle_sign",
        new SignItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS), Blocks.JUNGLE_STANDING_SIGN, Blocks.JUNGLE_WALL_SIGN)
    );
    public static final Item ACACIA_SIGN = m_15523418(
        "acacia_sign",
        new SignItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS), Blocks.ACACIA_STANDING_SIGN, Blocks.ACACIA_WALL_SIGN)
    );
    public static final Item DARK_OAK_SIGN = m_15523418(
        "dark_oak_sign",
        new SignItem(
            new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS), Blocks.DARK_OAK_STANDING_SIGN, Blocks.DARK_OAK_WALL_SIGN
        )
    );
    public static final Item BUCKET = m_15523418(
        "bucket", new BucketItem(Fluids.EMPTY, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item WATER_BUCKET = m_15523418(
        "water_bucket", new BucketItem(Fluids.WATER, new Item.Properties().recipeRemainder(BUCKET).maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item LAVA_BUCKET = m_15523418(
        "lava_bucket", new BucketItem(Fluids.LAVA, new Item.Properties().recipeRemainder(BUCKET).maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item MINECART = m_15523418(
        "minecart", new MinecartItem(MinecartEntity.Type.RIDEABLE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item SADDLE = m_15523418(
        "saddle", new SaddleItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item REDSTONE = m_15523418(
        "redstone", new ItemNameBlockItem(Blocks.REDSTONE_WIRE, new Item.Properties().creativeModeTab(CreativeModeTab.REDSTONE))
    );
    public static final Item SNOWBALL = m_15523418("snowball", new SnowballItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MISC)));
    public static final Item OAK_BOAT = m_15523418(
        "oak_boat", new BoatItem(BoatEntity.Type.OAK, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item LEATHER = m_15523418("leather", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item MILK_BUCKET = m_15523418(
        "milk_bucket", new MilkBucketItem(new Item.Properties().recipeRemainder(BUCKET).maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PUFFERFISH_BUCKET = m_15523418(
        "pufferfish_bucket",
        new FishBucketItem(EntityType.PUFFERFISH, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SALMON_BUCKET = m_15523418(
        "salmon_bucket", new FishBucketItem(EntityType.SALMON, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item COD_BUCKET = m_15523418(
        "cod_bucket", new FishBucketItem(EntityType.COD, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item TROPICAL_FISH_BUCKET = m_15523418(
        "tropical_fish_bucket",
        new FishBucketItem(EntityType.TROPICAL_FISH, Fluids.WATER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item BRICK = m_15523418("brick", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item CLAY_BALL = m_15523418("clay_ball", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item SUGAR_CANE = m_36770979(Blocks.REEDS, CreativeModeTab.MISC);
    public static final Item KELP = m_36770979(Blocks.KELP, CreativeModeTab.MISC);
    public static final Item DRIED_KELP_BLOCK = m_36770979(Blocks.DRIED_KELP_BLOCK, CreativeModeTab.BUILDING_BLOCKS);
    public static final Item BAMBOO = m_36770979(Blocks.BAMBOO, CreativeModeTab.MATERIALS);
    public static final Item PAPER = m_15523418("paper", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item BOOK = m_15523418("book", new BookItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item SLIME_BALL = m_15523418("slime_ball", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item CHEST_MINECART = m_15523418(
        "chest_minecart", new MinecartItem(MinecartEntity.Type.CHEST, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item FURNACE_MINECART = m_15523418(
        "furnace_minecart",
        new MinecartItem(MinecartEntity.Type.FURNACE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item EGG = m_15523418("egg", new EggItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item COMPASS = m_15523418("compass", new CompassItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
    public static final Item FISHING_ROD = m_15523418(
        "fishing_rod", new FishingRodItem(new Item.Properties().maxDamageUnstackable(64).creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item CLOCK = m_15523418("clock", new ClockItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
    public static final Item GLOWSTONE_DUST = m_15523418("glowstone_dust", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item COD = m_15523418("cod", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_21574187)));
    public static final Item SALMON = m_15523418(
        "salmon", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_40507673))
    );
    public static final Item TROPICAL_FISH = m_15523418(
        "tropical_fish", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_34542706))
    );
    public static final Item PUFFERFISH = m_15523418(
        "pufferfish", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_90956155))
    );
    public static final Item COOKED_COD = m_15523418(
        "cooked_cod", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_08160484))
    );
    public static final Item COOKED_SALMON = m_15523418(
        "cooked_salmon", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_55863067))
    );
    public static final Item INK_SAC = m_15523418("ink_sac", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item RED_DYE = m_15523418("red_dye", new DyeItem(DyeColor.RED, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item GREEN_DYE = m_15523418("green_dye", new DyeItem(DyeColor.GREEN, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item COCOA_BEANS = m_15523418(
        "cocoa_beans", new BlockItem(Blocks.COCOA, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item LAPIS_LAZULI = m_15523418("lapis_lazuli", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item PURPLE_DYE = m_15523418(
        "purple_dye", new DyeItem(DyeColor.PURPLE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item CYAN_DYE = m_15523418("cyan_dye", new DyeItem(DyeColor.CYAN, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item LIGHT_GRAY_DYE = m_15523418(
        "light_gray_dye", new DyeItem(DyeColor.SILVER, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item GRAY_DYE = m_15523418("gray_dye", new DyeItem(DyeColor.GRAY, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item PINK_DYE = m_15523418("pink_dye", new DyeItem(DyeColor.PINK, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item LIME_DYE = m_15523418("lime_dye", new DyeItem(DyeColor.LIME, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item YELLOW_DYE = m_15523418(
        "yellow_dye", new DyeItem(DyeColor.YELLOW, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item LIGHT_BLUE_DYE = m_15523418(
        "light_blue_dye", new DyeItem(DyeColor.LIGHT_BLUE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item MAGENTA_DYE = m_15523418(
        "magenta_dye", new DyeItem(DyeColor.MAGENTA, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item ORANGE_DYE = m_15523418(
        "orange_dye", new DyeItem(DyeColor.ORANGE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item BONE_MEAL = m_15523418("bone_meal", new BoneMealItem(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BLUE_DYE = m_15523418("blue_dye", new DyeItem(DyeColor.BLUE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BROWN_DYE = m_15523418("brown_dye", new DyeItem(DyeColor.BROWN, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BLACK_DYE = m_15523418("black_dye", new DyeItem(DyeColor.BLACK, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item WHITE_DYE = m_15523418("white_dye", new DyeItem(DyeColor.WHITE, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BONE = m_15523418("bone", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item SUGAR = m_15523418("sugar", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item CAKE = m_62370236(new BlockItem(Blocks.CAKE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD)));
    public static final Item WHITE_BED = m_62370236(
        new BedItem(Blocks.WHITE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item ORANGE_BED = m_62370236(
        new BedItem(Blocks.ORANGE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item MAGENTA_BED = m_62370236(
        new BedItem(Blocks.MAGENTA_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIGHT_BLUE_BED = m_62370236(
        new BedItem(Blocks.LIGHT_BLUE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item YELLOW_BED = m_62370236(
        new BedItem(Blocks.YELLOW_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIME_BED = m_62370236(
        new BedItem(Blocks.LIME_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item PINK_BED = m_62370236(
        new BedItem(Blocks.PINK_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GRAY_BED = m_62370236(
        new BedItem(Blocks.GRAY_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIGHT_GRAY_BED = m_62370236(
        new BedItem(Blocks.LIGHT_GRAY_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item CYAN_BED = m_62370236(
        new BedItem(Blocks.CYAN_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item PURPLE_BED = m_62370236(
        new BedItem(Blocks.PURPLE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLUE_BED = m_62370236(
        new BedItem(Blocks.BLUE_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BROWN_BED = m_62370236(
        new BedItem(Blocks.BROWN_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GREEN_BED = m_62370236(
        new BedItem(Blocks.GREEN_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item RED_BED = m_62370236(
        new BedItem(Blocks.RED_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLACK_BED = m_62370236(
        new BedItem(Blocks.BLACK_BED, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item COOKIE = m_15523418(
        "cookie", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_13552740))
    );
    public static final Item FILLED_MAP = m_15523418("filled_map", new FilledMapItem(new Item.Properties()));
    public static final Item SHEARS = m_15523418(
        "shears", new ShearsItem(new Item.Properties().maxDamageUnstackable(238).creativeModeTab(CreativeModeTab.TOOLS))
    );
    public static final Item MELON_SLICE = m_15523418(
        "melon_slice", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_00227007))
    );
    public static final Item DRIED_KELP = m_15523418(
        "dried_kelp", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_34422601))
    );
    public static final Item PUMPKIN_SEEDS = m_15523418(
        "pumpkin_seeds", new C_56151295(Blocks.PUMPKIN_STEM, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item MELON_SEEDS = m_15523418(
        "melon_seeds", new C_56151295(Blocks.MELON_STEM, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item BEEF = m_15523418("beef", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_12181681)));
    public static final Item COOKED_BEEF = m_15523418(
        "cooked_beef", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_54964444))
    );
    public static final Item CHICKEN = m_15523418(
        "chicken", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_51705548))
    );
    public static final Item COOKED_CHICKEN = m_15523418(
        "cooked_chicken", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_94550506))
    );
    public static final Item ROTTEN_FLESH = m_15523418(
        "rotten_flesh", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_94261029))
    );
    public static final Item ENDER_PEARL = m_15523418(
        "ender_pearl", new EnderPearlItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item BLAZE_ROD = m_15523418("blaze_rod", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item GHAST_TEAR = m_15523418("ghast_tear", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item GOLD_NUGGET = m_15523418("gold_nugget", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item NETHER_WART = m_15523418(
        "nether_wart", new C_56151295(Blocks.NETHER_WART, SoundEvents.ITEM_NETHER_WART_PLANT, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item POTION = m_15523418("potion", new PotionItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item GLASS_BOTTLE = m_15523418("glass_bottle", new GlassBottleItem(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item SPIDER_EYE = m_15523418(
        "spider_eye", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_72475488))
    );
    public static final Item FERMENTED_SPIDER_EYE = m_15523418("fermented_spider_eye", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item BLAZE_POWDER = m_15523418("blaze_powder", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item MAGMA_CREAM = m_15523418("magma_cream", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item BREWING_STAND = m_36770979(Blocks.BREWING_STAND, CreativeModeTab.BREWING);
    public static final Item CAULDRON = m_36770979(Blocks.CAULDRON, CreativeModeTab.BREWING);
    public static final Item ENDER_EYE = m_15523418("ender_eye", new EnderEyeItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item SPECKLED_MELON = m_15523418("glistering_melon_slice", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item BAT_SPAWN_EGG = m_15523418(
        "bat_spawn_egg", new SpawnEggItem(EntityType.BAT, 4996656, 986895, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item BLAZE_SPAWN_EGG = m_15523418(
        "blaze_spawn_egg", new SpawnEggItem(EntityType.BLAZE, 16167425, 16775294, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item CAT_SPAWN_EGG = m_15523418(
        "cat_spawn_egg", new SpawnEggItem(EntityType.CAT, 15714446, 9794134, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item CAVE_SPIDER_SPAWN_EGG = m_15523418(
        "cave_spider_spawn_egg", new SpawnEggItem(EntityType.CAVE_SPIDER, 803406, 11013646, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item CHICKEN_SPAWN_EGG = m_15523418(
        "chicken_spawn_egg", new SpawnEggItem(EntityType.CHICKEN, 10592673, 16711680, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item COD_SPAWN_EGG = m_15523418(
        "cod_spawn_egg", new SpawnEggItem(EntityType.COD, 12691306, 15058059, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item COW_SPAWN_EGG = m_15523418(
        "cow_spawn_egg", new SpawnEggItem(EntityType.COW, 4470310, 10592673, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item CREEPER_SPAWN_EGG = m_15523418(
        "creeper_spawn_egg", new SpawnEggItem(EntityType.CREEPER, 894731, 0, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item DOLPHIN_SPAWN_EGG = m_15523418(
        "dolphin_spawn_egg", new SpawnEggItem(EntityType.DOLPHIN, 2243405, 16382457, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item DONKEY_SPAWN_EGG = m_15523418(
        "donkey_spawn_egg", new SpawnEggItem(EntityType.DONKEY, 5457209, 8811878, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item DROWNED_SPAWN_EGG = m_15523418(
        "drowned_spawn_egg", new SpawnEggItem(EntityType.DROWNED, 9433559, 7969893, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ELDER_GUARDIAN_SPAWN_EGG = m_15523418(
        "elder_guardian_spawn_egg", new SpawnEggItem(EntityType.ELDER_GUARDIAN, 13552826, 7632531, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ENDERMAN_SPAWN_EGG = m_15523418(
        "enderman_spawn_egg", new SpawnEggItem(EntityType.ENDERMAN, 1447446, 0, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ENDERMITE_SPAWN_EGG = m_15523418(
        "endermite_spawn_egg", new SpawnEggItem(EntityType.ENDERMITE, 1447446, 7237230, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item EVOKER_SPAWN_EGG = m_15523418(
        "evoker_spawn_egg", new SpawnEggItem(EntityType.EVOCATION_ILLAGER, 9804699, 1973274, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item FOX_SPAWN_EGG = m_15523418(
        "fox_spawn_egg", new SpawnEggItem(EntityType.FOX, 14005919, 13396256, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item GHAST_SPAWN_EGG = m_15523418(
        "ghast_spawn_egg", new SpawnEggItem(EntityType.GHAST, 16382457, 12369084, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item GUARDIAN_SPAWN_EGG = m_15523418(
        "guardian_spawn_egg", new SpawnEggItem(EntityType.GUARDIAN, 5931634, 15826224, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item HORSE_SPAWN_EGG = m_15523418(
        "horse_spawn_egg", new SpawnEggItem(EntityType.HORSE, 12623485, 15656192, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item HUSK_SPAWN_EGG = m_15523418(
        "husk_spawn_egg", new SpawnEggItem(EntityType.HUSK, 7958625, 15125652, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item LLAMA_SPAWN_EGG = m_15523418(
        "llama_spawn_egg", new SpawnEggItem(EntityType.LLAMA, 12623485, 10051392, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item MAGMA_CUBE_SPAWN_EGG = m_15523418(
        "magma_cube_spawn_egg", new SpawnEggItem(EntityType.MAGMA_CUBE, 3407872, 16579584, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item MOOSHROOM_SPAWN_EGG = m_15523418(
        "mooshroom_spawn_egg", new SpawnEggItem(EntityType.MOOSHROOM, 10489616, 12040119, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item MULE_SPAWN_EGG = m_15523418(
        "mule_spawn_egg", new SpawnEggItem(EntityType.MULE, 1769984, 5321501, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item OCELOT_SPAWN_EGG = m_15523418(
        "ocelot_spawn_egg", new SpawnEggItem(EntityType.OCELOT, 15720061, 5653556, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PANDA_SPAWN_EGG = m_15523418(
        "panda_spawn_egg", new SpawnEggItem(EntityType.PANDA, 15198183, 1776418, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PARROT_SPAWN_EGG = m_15523418(
        "parrot_spawn_egg", new SpawnEggItem(EntityType.PARROT, 894731, 16711680, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PHANTOM_SPAWN_EGG = m_15523418(
        "phantom_spawn_egg", new SpawnEggItem(EntityType.PHANTOM, 4411786, 8978176, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PIG_SPAWN_EGG = m_15523418(
        "pig_spawn_egg", new SpawnEggItem(EntityType.PIG, 15771042, 14377823, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PILLAGER_SPAWN_EGG = m_15523418(
        "pillager_spawn_egg", new SpawnEggItem(EntityType.PILLAGER, 5451574, 9804699, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item POLAR_BEAR_SPAWN_EGG = m_15523418(
        "polar_bear_spawn_egg", new SpawnEggItem(EntityType.POLAR_BEAR, 15921906, 9803152, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item PUFFERFISH_SPAWN_EGG = m_15523418(
        "pufferfish_spawn_egg", new SpawnEggItem(EntityType.PUFFERFISH, 16167425, 3654642, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item RABBIT_SPAWN_EGG = m_15523418(
        "rabbit_spawn_egg", new SpawnEggItem(EntityType.RABBIT, 10051392, 7555121, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item RAVAGER_SPAWN_EGG = m_15523418(
        "ravager_spawn_egg", new SpawnEggItem(EntityType.RAVAGER, 7697520, 5984329, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SALMON_SPAWN_EGG = m_15523418(
        "salmon_spawn_egg", new SpawnEggItem(EntityType.SALMON, 10489616, 951412, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SHEEP_SPAWN_EGG = m_15523418(
        "sheep_spawn_egg", new SpawnEggItem(EntityType.SHEEP, 15198183, 16758197, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SHULKER_SPAWN_EGG = m_15523418(
        "shulker_spawn_egg", new SpawnEggItem(EntityType.SHULKER, 9725844, 5060690, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SILVERFISH_SPAWN_EGG = m_15523418(
        "silverfish_spawn_egg", new SpawnEggItem(EntityType.SILVERFISH, 7237230, 3158064, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SKELETON_SPAWN_EGG = m_15523418(
        "skeleton_spawn_egg", new SpawnEggItem(EntityType.SKELETON, 12698049, 4802889, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SKELETON_HORSE_SPAWN_EGG = m_15523418(
        "skeleton_horse_spawn_egg", new SpawnEggItem(EntityType.SKELETON_HORSE, 6842447, 15066584, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SLIME_SPAWN_EGG = m_15523418(
        "slime_spawn_egg", new SpawnEggItem(EntityType.SLIME, 5349438, 8306542, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SPIDER_SPAWN_EGG = m_15523418(
        "spider_spawn_egg", new SpawnEggItem(EntityType.SPIDER, 3419431, 11013646, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item SQUID_SPAWN_EGG = m_15523418(
        "squid_spawn_egg", new SpawnEggItem(EntityType.SQUID, 2243405, 7375001, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item STRAY_SPAWN_EGG = m_15523418(
        "stray_spawn_egg", new SpawnEggItem(EntityType.STRAY, 6387319, 14543594, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item TRADER_LLAMA_SPAWN_EGG = m_15523418(
        "trader_llama_spawn_egg", new SpawnEggItem(EntityType.TRADER_LLAMA, 15377456, 4547222, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item TROPICAL_FISH_SPAWN_EGG = m_15523418(
        "tropical_fish_spawn_egg", new SpawnEggItem(EntityType.TROPICAL_FISH, 15690005, 16775663, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item TURTLE_SPAWN_EGG = m_15523418(
        "turtle_spawn_egg", new SpawnEggItem(EntityType.TURTLE, 15198183, 44975, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item VEX_SPAWN_EGG = m_15523418(
        "vex_spawn_egg", new SpawnEggItem(EntityType.VEX, 8032420, 15265265, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item VILLAGER_SPAWN_EGG = m_15523418(
        "villager_spawn_egg", new SpawnEggItem(EntityType.VILLAGER, 5651507, 12422002, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item VINDICATOR_SPAWN_EGG = m_15523418(
        "vindicator_spawn_egg", new SpawnEggItem(EntityType.VINDICATION_ILLAGER, 9804699, 2580065, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item WANDERING_TRADER_SPAWN_EGG = m_15523418(
        "wandering_trader_spawn_egg",
        new SpawnEggItem(EntityType.WANDERING_TRADER, 4547222, 15377456, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item WITCH_SPAWN_EGG = m_15523418(
        "witch_spawn_egg", new SpawnEggItem(EntityType.WITCH, 3407872, 5349438, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item WITHER_SKELETON_SPAWN_EGG = m_15523418(
        "wither_skeleton_spawn_egg",
        new SpawnEggItem(EntityType.WITHER_SKELETON, 1315860, 4672845, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item WOLF_SPAWN_EGG = m_15523418(
        "wolf_spawn_egg", new SpawnEggItem(EntityType.WOLF, 14144467, 13545366, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ZOMBIE_SPAWN_EGG = m_15523418(
        "zombie_spawn_egg", new SpawnEggItem(EntityType.ZOMBIE, 44975, 7969893, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ZOMBIE_HORSE_SPAWN_EGG = m_15523418(
        "zombie_horse_spawn_egg", new SpawnEggItem(EntityType.ZOMBIE_HORSE, 3232308, 9945732, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ZOMBIE_PIGMAN_SPAWN_EGG = m_15523418(
        "zombie_pigman_spawn_egg", new SpawnEggItem(EntityType.ZOMBIE_PIGMAN, 15373203, 5009705, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ZOMBIE_VILLAGER_SPAWN_EGG = m_15523418(
        "zombie_villager_spawn_egg",
        new SpawnEggItem(EntityType.ZOMBIE_VILLAGER, 5651507, 7969893, new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item EXPERIENCE_BOTTLE = m_15523418(
        "experience_bottle", new ExperienceBottleItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.UNCOMMON))
    );
    public static final Item FIRE_CHARGE = m_15523418("fire_charge", new FireChargeItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item WRITABLE_BOOK = m_15523418(
        "writable_book", new BookAndQuillItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item WRITTEN_BOOK = m_15523418("written_book", new WrittenBookItem(new Item.Properties().maxStackSize(16)));
    public static final Item EMERALD = m_15523418("emerald", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item ITEM_FRAME = m_15523418("item_frame", new ItemFrameItem(new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS)));
    public static final Item FLOWER_POT = m_36770979(Blocks.FLOWER_POT, CreativeModeTab.DECORATIONS);
    public static final Item CARROT = m_15523418(
        "carrot",
        new C_85101534(
            Blocks.CARROTS, SoundEvents.ITEM_CROP_PLANT, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_29853779)
        )
    );
    public static final Item POTATO = m_15523418(
        "potato",
        new C_85101534(
            Blocks.POTATOES, SoundEvents.ITEM_CROP_PLANT, new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_44472451)
        )
    );
    public static final Item BAKED_POTATO = m_15523418(
        "baked_potato", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_52931612))
    );
    public static final Item POISONOUS_POTATO = m_15523418(
        "poisonous_potato", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_31638730))
    );
    public static final Item EMPTY_MAP = m_15523418("map", new EmptyMapItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item GOLDEN_CARROT = m_15523418(
        "golden_carrot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING).m_20914725(C_88890461.f_06648257))
    );
    public static final Item SKELETON_SKULL = m_62370236(
        new WheatSeedsItem(
            Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
        )
    );
    public static final Item WITHER_SKELETON_SKULL = m_62370236(
        new WheatSeedsItem(
            Blocks.WITHER_SKELETON_SKULL,
            Blocks.WITHER_SKELETON_WALL_SKULL,
            new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
        )
    );
    public static final Item PLAYER_HEAD = m_62370236(
        new SkullItem(Blocks.PLAYER_HEAD, Blocks.PLAYER_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON))
    );
    public static final Item ZOMBIE_HEAD = m_62370236(
        new WheatSeedsItem(
            Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
        )
    );
    public static final Item CREEPER_HEAD = m_62370236(
        new WheatSeedsItem(
            Blocks.CREEPER_HEAD, Blocks.CREEPER_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
        )
    );
    public static final Item DRAGON_HEAD = m_62370236(
        new WheatSeedsItem(
            Blocks.DRAGON_HEAD, Blocks.DRAGON_WALL_HEAD, new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.UNCOMMON)
        )
    );
    public static final Item CARROT_ON_A_STICK = m_15523418(
        "carrot_on_a_stick", new CarrotOnAStickItem(new Item.Properties().maxDamageUnstackable(25).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item NETHER_STAR = m_15523418(
        "nether_star", new NetherStarItem(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS).rarity(Rarity.UNCOMMON))
    );
    public static final Item PUMPKIN_PIE = m_15523418(
        "pumpkin_pie", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_22743092))
    );
    public static final Item FIREWORKS = m_15523418("firework_rocket", new FireworksItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC)));
    public static final Item FIREWORKS_CHARGE = m_15523418(
        "firework_star", new FireworksChargeItem(new Item.Properties().creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item ENCHANTED_BOOK = m_15523418("enchanted_book", new EnchantedBookItem(new Item.Properties().maxStackSize(1).rarity(Rarity.UNCOMMON)));
    public static final Item NETHER_BRICK = m_15523418("nether_brick", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item QUARTZ = m_15523418("quartz", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item TNT_MINECART = m_15523418(
        "tnt_minecart", new MinecartItem(MinecartEntity.Type.TNT, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item HOPPER_MINECART = m_15523418(
        "hopper_minecart", new MinecartItem(MinecartEntity.Type.HOPPER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item PRISMARINE_SHARD = m_15523418("prismarine_shard", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item PRISMARINE_CRYSTALS = m_15523418("prismarine_crystals", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item RABBIT = m_15523418(
        "rabbit", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_06599037))
    );
    public static final Item COOKED_RABBIT = m_15523418(
        "cooked_rabbit", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_74209103))
    );
    public static final Item RABBIT_STEW = m_15523418(
        "rabbit_stew", new StewItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_67203890))
    );
    public static final Item RABBIT_FOOT = m_15523418("rabbit_foot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item RABBIT_HIDE = m_15523418("rabbit_hide", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item ARMOR_STAND = m_15523418(
        "armor_stand", new ArmorStandItem(new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item IRON_HORSE_ARMOR = m_15523418(
        "iron_horse_armor", new C_47293892(5, "iron", new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item GOLDEN_HORSE_ARMOR = m_15523418(
        "golden_horse_armor", new C_47293892(7, "gold", new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item DIAMOND_HORSE_ARMOR = m_15523418(
        "diamond_horse_armor", new C_47293892(11, "diamond", new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item LEATHER_HORSE_ARMOR = m_15523418(
        "leather_horse_armor", new C_63588017(3, "leather", new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item LEAD = m_15523418("lead", new LeadItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
    public static final Item NAME_TAG = m_15523418("name_tag", new NameTagItem(new Item.Properties().creativeModeTab(CreativeModeTab.TOOLS)));
    public static final Item COMMAND_BLOCK_MINECART = m_15523418(
        "command_block_minecart", new MinecartItem(MinecartEntity.Type.COMMAND_BLOCK, new Item.Properties().maxStackSize(1))
    );
    public static final Item MUTTON = m_15523418(
        "mutton", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_06449288))
    );
    public static final Item COOKED_MUTTON = m_15523418(
        "cooked_mutton", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_14466461))
    );
    public static final Item WHITE_BANNER = m_15523418(
        "white_banner",
        new BannerItem(Blocks.WHITE_BANNER, Blocks.WHITE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item ORANGE_BANNER = m_15523418(
        "orange_banner",
        new BannerItem(Blocks.ORANGE_BANNER, Blocks.ORANGE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item MAGENTA_BANNER = m_15523418(
        "magenta_banner",
        new BannerItem(Blocks.MAGENTA_BANNER, Blocks.MAGENTA_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIGHT_BLUE_BANNER = m_15523418(
        "light_blue_banner",
        new BannerItem(
            Blocks.LIGHT_BLUE_BANNER, Blocks.LIGHT_BLUE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)
        )
    );
    public static final Item YELLOW_BANNER = m_15523418(
        "yellow_banner",
        new BannerItem(Blocks.YELLOW_BANNER, Blocks.YELLOW_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIME_BANNER = m_15523418(
        "lime_banner",
        new BannerItem(Blocks.LIME_BANNER, Blocks.LIME_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item PINK_BANNER = m_15523418(
        "pink_banner",
        new BannerItem(Blocks.PINK_BANNER, Blocks.PINK_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GRAY_BANNER = m_15523418(
        "gray_banner",
        new BannerItem(Blocks.GRAY_BANNER, Blocks.GRAY_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item LIGHT_GRAY_BANNER = m_15523418(
        "light_gray_banner",
        new BannerItem(
            Blocks.LIGHT_GRAY_BANNER, Blocks.LIGHT_GRAY_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS)
        )
    );
    public static final Item CYAN_BANNER = m_15523418(
        "cyan_banner",
        new BannerItem(Blocks.CYAN_BANNER, Blocks.CYAN_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item PURPLE_BANNER = m_15523418(
        "purple_banner",
        new BannerItem(Blocks.PURPLE_BANNER, Blocks.PURPLE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLUE_BANNER = m_15523418(
        "blue_banner",
        new BannerItem(Blocks.BLUE_BANNER, Blocks.BLUE_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BROWN_BANNER = m_15523418(
        "brown_banner",
        new BannerItem(Blocks.BROWN_BANNER, Blocks.BROWN_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item GREEN_BANNER = m_15523418(
        "green_banner",
        new BannerItem(Blocks.GREEN_BANNER, Blocks.GREEN_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item RED_BANNER = m_15523418(
        "red_banner",
        new BannerItem(Blocks.RED_BANNER, Blocks.RED_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item BLACK_BANNER = m_15523418(
        "black_banner",
        new BannerItem(Blocks.BLACK_BANNER, Blocks.BLACK_WALL_BANNER, new Item.Properties().maxStackSize(16).creativeModeTab(CreativeModeTab.DECORATIONS))
    );
    public static final Item END_CRYSTAL = m_15523418(
        "end_crystal", new EndCrystalItem(new Item.Properties().creativeModeTab(CreativeModeTab.DECORATIONS).rarity(Rarity.RARE))
    );
    public static final Item CHORUS_FRUIT = m_15523418(
        "chorus_fruit", new ChorusFruitItem(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS).m_20914725(C_88890461.f_10547834))
    );
    public static final Item CHORUS_FRUIT_POPPED = m_15523418("popped_chorus_fruit", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item BEETROOT = m_15523418(
        "beetroot", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_63044730))
    );
    public static final Item BEETROOT_SEEDS = m_15523418(
        "beetroot_seeds", new C_56151295(Blocks.BEETROOTS, new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS))
    );
    public static final Item BEETROOT_SOUP = m_15523418(
        "beetroot_soup", new StewItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_75880194))
    );
    public static final Item DRAGON_BREATH = m_15523418(
        "dragon_breath", new Item(new Item.Properties().recipeRemainder(GLASS_BOTTLE).creativeModeTab(CreativeModeTab.BREWING).rarity(Rarity.UNCOMMON))
    );
    public static final Item SPLASH_POTION = m_15523418(
        "splash_potion", new SplashPotionItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.BREWING))
    );
    public static final Item SPECTRAL_ARROW = m_15523418("spectral_arrow", new SpectralArrowItem(new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
    public static final Item TIPPED_ARROW = m_15523418("tipped_arrow", new TippedArrowItem(new Item.Properties().creativeModeTab(CreativeModeTab.COMBAT)));
    public static final Item LINGERING_POTION = m_15523418(
        "lingering_potion", new LingeringPotionItem(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.BREWING))
    );
    public static final Item SHIELD = m_15523418(
        "shield", new ShieldItem(new Item.Properties().maxDamageUnstackable(336).creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item ELYTRA = m_15523418(
        "elytra", new ElytraItem(new Item.Properties().maxDamageUnstackable(432).creativeModeTab(CreativeModeTab.TRANSPORTATION).rarity(Rarity.UNCOMMON))
    );
    public static final Item SPRUCE_BOAT = m_15523418(
        "spruce_boat", new BoatItem(BoatEntity.Type.SPRUCE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item BIRCH_BOAT = m_15523418(
        "birch_boat", new BoatItem(BoatEntity.Type.BIRCH, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item JUNGLE_BOAT = m_15523418(
        "jungle_boat", new BoatItem(BoatEntity.Type.JUNGLE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item ACACIA_BOAT = m_15523418(
        "acacia_boat", new BoatItem(BoatEntity.Type.ACACIA, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item DARK_OAK_BOAT = m_15523418(
        "dark_oak_boat", new BoatItem(BoatEntity.Type.DARK_OAK, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.TRANSPORTATION))
    );
    public static final Item TOTEM_OF_UNDYING = m_15523418(
        "totem_of_undying", new Item(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.COMBAT).rarity(Rarity.UNCOMMON))
    );
    public static final Item SHULKER_SHELL = m_15523418("shulker_shell", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item IRON_NUGGET = m_15523418("iron_nugget", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item KNOWLEDGE_BOOK = m_15523418("knowledge_book", new KnowledgeBookItem(new Item.Properties().maxStackSize(1)));
    public static final Item DEBUG_STICK = m_15523418("debug_stick", new DebugStickItem(new Item.Properties().maxStackSize(1)));
    public static final Item RECORD_13 = m_15523418(
        "music_disc_13",
        new MusicDiscItem(1, SoundEvents.RECORD_13, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_CAT = m_15523418(
        "music_disc_cat",
        new MusicDiscItem(2, SoundEvents.RECORD_CAT, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_BLOCKS = m_15523418(
        "music_disc_blocks",
        new MusicDiscItem(3, SoundEvents.RECORD_BLOCKS, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_CHIRP = m_15523418(
        "music_disc_chirp",
        new MusicDiscItem(4, SoundEvents.RECORD_CHIRP, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_FAR = m_15523418(
        "music_disc_far",
        new MusicDiscItem(5, SoundEvents.RECORD_FAR, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_MALL = m_15523418(
        "music_disc_mall",
        new MusicDiscItem(6, SoundEvents.RECORD_MALL, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_MELLOHI = m_15523418(
        "music_disc_mellohi",
        new MusicDiscItem(7, SoundEvents.RECORD_MELLOHI, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_STAL = m_15523418(
        "music_disc_stal",
        new MusicDiscItem(8, SoundEvents.RECORD_STAL, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_STRAD = m_15523418(
        "music_disc_strad",
        new MusicDiscItem(9, SoundEvents.RECORD_STRAD, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_WARD = m_15523418(
        "music_disc_ward",
        new MusicDiscItem(10, SoundEvents.RECORD_WARD, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_11 = m_15523418(
        "music_disc_11",
        new MusicDiscItem(11, SoundEvents.RECORD_11, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item RECORD_WAIT = m_15523418(
        "music_disc_wait",
        new MusicDiscItem(12, SoundEvents.RECORD_WAIT, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.RARE))
    );
    public static final Item TRIDENT = m_15523418(
        "trident", new TridentItem(new Item.Properties().maxDamageUnstackable(250).creativeModeTab(CreativeModeTab.COMBAT))
    );
    public static final Item PHANTOM_MEMBRANE = m_15523418("phantom_membrane", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.BREWING)));
    public static final Item NAUTILUS_SHELL = m_15523418("nautilus_shell", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS)));
    public static final Item HEART_OF_THE_SEA = m_15523418(
        "heart_of_the_sea", new Item(new Item.Properties().creativeModeTab(CreativeModeTab.MATERIALS).rarity(Rarity.UNCOMMON))
    );
    public static final Item CROSSBOW = m_15523418(
        "crossbow", new C_83676245(new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.COMBAT).maxDamageUnstackable(326))
    );
    public static final Item SUSPICIOUS_STEW = m_15523418(
        "suspicious_stew", new SuspiciousStewItem(new Item.Properties().maxStackSize(1).m_20914725(C_88890461.f_53454875))
    );
    public static final Item LOOM = m_36770979(Blocks.LOOM, CreativeModeTab.DECORATIONS);
    public static final Item FLOWER_BANNER_PATTERN = m_15523418(
        "flower_banner_pattern", new BannerPatternItem(BannerPattern.FLOWER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item CREEPER_BANNER_PATTERN = m_15523418(
        "creeper_banner_pattern",
        new BannerPatternItem(BannerPattern.CREEPER, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.UNCOMMON))
    );
    public static final Item SKULL_BANNER_PATTERN = m_15523418(
        "skull_banner_pattern",
        new BannerPatternItem(BannerPattern.SKULL, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.UNCOMMON))
    );
    public static final Item MOJANG_BANNER_PATTERN = m_15523418(
        "mojang_banner_pattern",
        new BannerPatternItem(BannerPattern.MOJANG, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC).rarity(Rarity.EPIC))
    );
    public static final Item GLOBE_BANNER_PATTERN = m_15523418(
        "globe_banner_pattern", new BannerPatternItem(BannerPattern.GLOBE, new Item.Properties().maxStackSize(1).creativeModeTab(CreativeModeTab.MISC))
    );
    public static final Item BARREL = m_36770979(Blocks.BARREL, CreativeModeTab.DECORATIONS);
    public static final Item SMOKER = m_36770979(Blocks.SMOKER, CreativeModeTab.DECORATIONS);
    public static final Item BLAST_FURNACE = m_36770979(Blocks.BLAST_FURNACE, CreativeModeTab.DECORATIONS);
    public static final Item CARTOGRAPHY_TABLE = m_36770979(Blocks.CARTOGRAPHY_TABLE, CreativeModeTab.DECORATIONS);
    public static final Item FLETCHING_TABLE = m_36770979(Blocks.FLETCHING_TABLE, CreativeModeTab.DECORATIONS);
    public static final Item GRINDSTONE = m_36770979(Blocks.GRINDSTONE, CreativeModeTab.DECORATIONS);
    public static final Item LECTERN = m_36770979(Blocks.LECTERN, CreativeModeTab.REDSTONE);
    public static final Item SMITHING_TABLE = m_36770979(Blocks.SMITHING_TABLE, CreativeModeTab.DECORATIONS);
    public static final Item STONECUTTER = m_36770979(Blocks.STONECUTTER, CreativeModeTab.DECORATIONS);
    public static final Item BELL = m_36770979(Blocks.BELL, CreativeModeTab.DECORATIONS);
    public static final Item LANTERN = m_36770979(Blocks.LANTERN, CreativeModeTab.DECORATIONS);
    public static final Item SWEET_BERRIES = m_15523418(
        "sweet_berries",
        new C_85101534(
            Blocks.SWEET_BERRY_BUSH,
            SoundEvents.BLOCK_SWEET_BERRY_BUSH_PLACE,
            new Item.Properties().creativeModeTab(CreativeModeTab.FOOD).m_20914725(C_88890461.f_03302870)
        )
    );
    public static final Item CAMPFIRE = m_36770979(Blocks.CAMPFIRE, CreativeModeTab.DECORATIONS);

    private static Item m_61994509(Block block) {
        return m_62370236(new BlockItem(block, new Item.Properties()));
    }

    private static Item m_36770979(Block block, CreativeModeTab creativeModeTab) {
        return m_62370236(new BlockItem(block, new Item.Properties().creativeModeTab(creativeModeTab)));
    }

    private static Item m_62370236(BlockItem blockItem) {
        return m_67581304(blockItem.getBlock(), blockItem);
    }

    protected static Item m_67581304(Block block, Item item) {
        return m_49050318(Registry.BLOCK.getKey(block), item);
    }

    private static Item m_15523418(String string, Item item) {
        return m_49050318(new Identifier(string), item);
    }

    private static Item m_49050318(Identifier identifier, Item item) {
        if (item instanceof BlockItem) {
            ((BlockItem)item).register(Item.BLOCK_ITEMS, item);
        }

        return Registry.register(Registry.ITEM, identifier, item);
    }
}

