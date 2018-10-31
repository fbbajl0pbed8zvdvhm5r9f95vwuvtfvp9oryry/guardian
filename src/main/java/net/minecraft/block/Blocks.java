package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.sapling.AcaciaTreeGenerator;
import net.minecraft.block.sapling.BirchTreeGenerator;
import net.minecraft.block.sapling.DarkOakTreeGenerator;
import net.minecraft.block.sapling.JungleTreeGenerator;
import net.minecraft.block.sapling.OakTreeGenerator;
import net.minecraft.block.sapling.SpruceTreeGenerator;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.DyeColor;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class Blocks {
    public static final Block AIR = register("air", new AirBlock(Block.Properties.of(Material.AIR).noCollision()));
    public static final Block STONE = register(
        "stone", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_4655696))
    );
    public static final Block GRANITE = register(
        "granite", new Block(Block.Properties.of(Material.STONE, MapColor.DIRT).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_2630105))
    );
    public static final Block POLISHED_GRANITE = register(
        "polished_granite", new Block(Block.Properties.of(Material.STONE, MapColor.DIRT).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_4709944))
    );
    public static final Block DIORITE = register(
        "diorite", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_7448693))
    );
    public static final Block POLISHED_DIORITE = register(
        "polished_diorite", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_9750822))
    );
    public static final Block ANDESITE = register(
        "andesite", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_1662266))
    );
    public static final Block POLISHED_ANDESITE = register(
        "polished_andesite", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_2880553))
    );
    public static final Block GRASS_BLOCK = register(
        "grass_block",
        new GrassBlock(Block.Properties.of(Material.GRASS).ticksRandomly().strength(0.6F).sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_9983564))
    );
    public static final Block DIRT = register(
        "dirt", new Block(Block.Properties.of(Material.DIRT, MapColor.DIRT).strength(0.5F).sounds(BlockSounds.GRAVEL).m_1386278(BuiltInLootTables.f_3887639))
    );
    public static final Block COARSE_DIRT = register(
        "coarse_dirt",
        new Block(Block.Properties.of(Material.DIRT, MapColor.DIRT).strength(0.5F).sounds(BlockSounds.GRAVEL).m_1386278(BuiltInLootTables.f_3345095))
    );
    public static final Block PODZOL = register(
        "podzol",
        new PodzolBlock(Block.Properties.of(Material.DIRT, MapColor.SPRUCE).strength(0.5F).sounds(BlockSounds.GRAVEL).m_1386278(BuiltInLootTables.f_1843008))
    );
    public static final Block COBBLESTONE = register(
        "cobblestone", new Block(Block.Properties.of(Material.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_2084391))
    );
    public static final Block OAK_PLANKS = register(
        "oak_planks",
        new Block(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3816490))
    );
    public static final Block SPRUCE_PLANKS = register(
        "spruce_planks",
        new Block(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3370741))
    );
    public static final Block BIRCH_PLANKS = register(
        "birch_planks",
        new Block(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8244535))
    );
    public static final Block JUNGLE_PLANKS = register(
        "jungle_planks",
        new Block(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1294795))
    );
    public static final Block ACACIA_PLANKS = register(
        "acacia_planks",
        new Block(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3946989))
    );
    public static final Block DARK_OAK_PLANKS = register(
        "dark_oak_planks",
        new Block(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9284499))
    );
    public static final Block OAK_SAPLING = register(
        "oak_sapling",
        new SaplingBlock(
            new OakTreeGenerator(),
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_3187766)
        )
    );
    public static final Block ALL = register(
        "spruce_sapling",
        new SaplingBlock(
            new SpruceTreeGenerator(),
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_0885596)
        )
    );
    public static final Block BIRCH_SAPLING = register(
        "birch_sapling",
        new SaplingBlock(
            new BirchTreeGenerator(),
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_7229436)
        )
    );
    public static final Block JUNGLE_SAPLING = register(
        "jungle_sapling",
        new SaplingBlock(
            new JungleTreeGenerator(),
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_9669207)
        )
    );
    public static final Block ACACIA_SAPLING = register(
        "acacia_sapling",
        new SaplingBlock(
            new AcaciaTreeGenerator(),
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5326090)
        )
    );
    public static final Block DARK_OAK_SAPLING = register(
        "dark_oak_sapling",
        new SaplingBlock(
            new DarkOakTreeGenerator(),
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_1633352)
        )
    );
    public static final Block BEDROCK = register("bedrock", new Block(Block.Properties.of(Material.STONE).strength(-1.0F, 3600000.0F)));
    public static final Block WATER = register("water", new LiquidBlock(Fluids.WATER, Block.Properties.of(Material.WATER).noCollision().strength(100.0F)));
    public static final Block LAVA = register(
        "lava", new LiquidBlock(Fluids.LAVA, Block.Properties.of(Material.LAVA).noCollision().ticksRandomly().strength(100.0F).lightLevel(15))
    );
    public static final Block SAND = register(
        "sand",
        new SandBlock(
            14406560, Block.Properties.of(Material.SAND, MapColor.SAND).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_1749877)
        )
    );
    public static final Block RED_SAND = register(
        "red_sand",
        new SandBlock(
            11098145, Block.Properties.of(Material.SAND, MapColor.ORANGE).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_7391659)
        )
    );
    public static final Block GRAVEL = register(
        "gravel",
        new GravelBlock(Block.Properties.of(Material.SAND, MapColor.STONE).strength(0.6F).sounds(BlockSounds.GRAVEL).m_1386278(BuiltInLootTables.f_8782794))
    );
    public static final Block GOLD_ORE = register(
        "gold_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_3378409))
    );
    public static final Block IRON_ORE = register(
        "iron_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_0965800))
    );
    public static final Block COAL_ORE = register(
        "coal_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_1693515))
    );
    public static final Block OAK_LOG = register(
        "oak_log",
        new AbstractLogBlock(
            MapColor.WOOD, Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4656392)
        )
    );
    public static final Block SPRUCE_LOG = register(
        "spruce_log",
        new AbstractLogBlock(
            MapColor.SPRUCE, Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7704653)
        )
    );
    public static final Block BIRCH_LOG = register(
        "birch_log",
        new AbstractLogBlock(
            MapColor.SAND, Block.Properties.of(Material.WOOD, MapColor.QUARTZ).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7285386)
        )
    );
    public static final Block JUNGLE_LOG = register(
        "jungle_log",
        new AbstractLogBlock(
            MapColor.DIRT, Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2666647)
        )
    );
    public static final Block ACACIA_LOG = register(
        "acacia_log",
        new AbstractLogBlock(
            MapColor.ORANGE, Block.Properties.of(Material.WOOD, MapColor.STONE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5751106)
        )
    );
    public static final Block DARK_OAK_LOG = register(
        "dark_oak_log",
        new AbstractLogBlock(
            MapColor.BROWN, Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3401664)
        )
    );
    public static final Block STRIPPED_SPRUCE_LOG = register(
        "stripped_spruce_log",
        new AbstractLogBlock(
            MapColor.SPRUCE, Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7480539)
        )
    );
    public static final Block STRIPPED_BIRCH_LOG = register(
        "stripped_birch_log",
        new AbstractLogBlock(
            MapColor.SAND, Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7244014)
        )
    );
    public static final Block STRIPPED_JUNGLE_LOG = register(
        "stripped_jungle_log",
        new AbstractLogBlock(
            MapColor.DIRT, Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9580318)
        )
    );
    public static final Block STRIPPED_ACACIA_LOG = register(
        "stripped_acacia_log",
        new AbstractLogBlock(
            MapColor.ORANGE, Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1861784)
        )
    );
    public static final Block STRIPPED_DARK_OAK_LOG = register(
        "stripped_dark_oak_log",
        new AbstractLogBlock(
            MapColor.BROWN, Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0017575)
        )
    );
    public static final Block STRIPPED_OAK_LOG = register(
        "stripped_oak_log",
        new AbstractLogBlock(
            MapColor.WOOD, Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4921059)
        )
    );
    public static final Block OAK_WOOD = register(
        "oak_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3185158))
    );
    public static final Block SPRUCE_WOOD = register(
        "spruce_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0226843))
    );
    public static final Block BIRCH_WOOD = register(
        "birch_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6647267))
    );
    public static final Block JUNGLE_WOOD = register(
        "jungle_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1987180))
    );
    public static final Block ACACIA_WOOD = register(
        "acacia_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5403349))
    );
    public static final Block DARK_OAK_WOOD = register(
        "dark_oak_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8033462))
    );
    public static final Block STRIPPED_OAK_WOOD = register(
        "stripped_oak_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3254026))
    );
    public static final Block STRIPPED_SPRUCE_WOOD = register(
        "stripped_spruce_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5270486))
    );
    public static final Block STRIPPED_BIRCH_WOOD = register(
        "stripped_birch_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9101330))
    );
    public static final Block STRIPPED_JUNGLE_WOOD = register(
        "stripped_jungle_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5069300))
    );
    public static final Block STRIPPED_ACACIA_WOOD = register(
        "stripped_acacia_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8468318))
    );
    public static final Block STRIPPED_DARK_OAK_WOOD = register(
        "stripped_dark_oak_wood",
        new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5139410))
    );
    public static final Block OAK_LEAVES = register(
        "oak_leaves",
        new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5668693))
    );
    public static final Block SPRUCE_LEAVES = register(
        "spruce_leaves",
        new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6958131))
    );
    public static final Block BIRCH_LEAVES = register(
        "birch_leaves",
        new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_8115615))
    );
    public static final Block JUNGLE_LEAVES = register(
        "jungle_leaves",
        new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_7702641))
    );
    public static final Block ACACIA_LEAVES = register(
        "acacia_leaves",
        new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_3106098))
    );
    public static final Block DARK_OAK_LEAVES = register(
        "dark_oak_leaves",
        new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_8000729))
    );
    public static final Block SPONGE = register(
        "sponge", new SpongeBlock(Block.Properties.of(Material.SPONGE).strength(0.6F).sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_9423480))
    );
    public static final Block WET_SPONGE = register(
        "wet_sponge", new WetSpongeBlock(Block.Properties.of(Material.SPONGE).strength(0.6F).sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6800763))
    );
    public static final Block GLASS = register(
        "glass", new GlassBlock(Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_1928065))
    );
    public static final Block LAPIS_ORE = register(
        "lapis_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_7677543))
    );
    public static final Block LAPIS_BLOCK = register(
        "lapis_block", new Block(Block.Properties.of(Material.IRON, MapColor.LAPIS).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_2081276))
    );
    public static final Block DISPENSER = register(
        "dispenser", new DispenserBlock(Block.Properties.of(Material.STONE).strength(3.5F).m_1386278(BuiltInLootTables.f_1032154))
    );
    public static final Block SANDSTONE = register(
        "sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F).m_1386278(BuiltInLootTables.f_7066793))
    );
    public static final Block CHISELED_SANDSTONE = register(
        "chiseled_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F).m_1386278(BuiltInLootTables.f_7522790))
    );
    public static final Block CUT_SANDSTONE = register(
        "cut_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F).m_1386278(BuiltInLootTables.f_4071186))
    );
    public static final Block NOTE_BLOCK = register(
        "note_block", new NoteBlock(Block.Properties.of(Material.WOOD).sounds(BlockSounds.WOOD).strength(0.8F).m_1386278(BuiltInLootTables.f_3737917))
    );
    public static final Block WHITE_BED = register(
        "white_bed",
        new BedBlock(DyeColor.WHITE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_9284523))
    );
    public static final Block ORANGE_BED = register(
        "orange_bed",
        new BedBlock(DyeColor.ORANGE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_9178755))
    );
    public static final Block MAGENTA_BED = register(
        "magenta_bed",
        new BedBlock(DyeColor.MAGENTA, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_3479219))
    );
    public static final Block LIGHT_BLUE_BED = register(
        "light_blue_bed",
        new BedBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_7901994))
    );
    public static final Block YELLOW_BED = register(
        "yellow_bed",
        new BedBlock(DyeColor.YELLOW, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_5569181))
    );
    public static final Block LIME_BED = register(
        "lime_bed",
        new BedBlock(DyeColor.LIME, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_9348083))
    );
    public static final Block PINK_BED = register(
        "pink_bed",
        new BedBlock(DyeColor.PINK, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_6988856))
    );
    public static final Block GRAY_BED = register(
        "gray_bed",
        new BedBlock(DyeColor.GRAY, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_3812355))
    );
    public static final Block LIGHT_GRAY_BED = register(
        "light_gray_bed",
        new BedBlock(DyeColor.SILVER, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_8907119))
    );
    public static final Block CYAN_BED = register(
        "cyan_bed",
        new BedBlock(DyeColor.CYAN, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_2245521))
    );
    public static final Block PURPLE_BED = register(
        "purple_bed",
        new BedBlock(DyeColor.PURPLE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_9632457))
    );
    public static final Block BLUE_BED = register(
        "blue_bed",
        new BedBlock(DyeColor.BLUE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_4350568))
    );
    public static final Block BROWN_BED = register(
        "brown_bed",
        new BedBlock(DyeColor.BROWN, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_3992575))
    );
    public static final Block GREEN_BED = register(
        "green_bed",
        new BedBlock(DyeColor.GREEN, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_0704590))
    );
    public static final Block RED_BED = register(
        "red_bed",
        new BedBlock(DyeColor.RED, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_9834979))
    );
    public static final Block BLACK_BED = register(
        "black_bed",
        new BedBlock(DyeColor.BLACK, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F).m_1386278(BuiltInLootTables.f_6582146))
    );
    public static final Block POWERED_RAIL = register(
        "powered_rail",
        new PoweredRailBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_8548911)
        )
    );
    public static final Block DETECTOR_RAIL = register(
        "detector_rail",
        new DetectorRailBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_3254454)
        )
    );
    public static final Block STICKY_PISTON = register(
        "sticky_piston", new PistonBaseBlock(true, Block.Properties.of(Material.PISTON).strength(0.5F).m_1386278(BuiltInLootTables.f_9366151))
    );
    public static final Block WEB = register(
        "cobweb", new CobwebBlock(Block.Properties.of(Material.COBWEB).noCollision().strength(4.0F).m_1386278(BuiltInLootTables.f_7138774))
    );
    public static final Block GRASS = register(
        "grass",
        new TallPlantBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_8839250)
        )
    );
    public static final Block FERN = register(
        "fern",
        new TallPlantBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5364801)
        )
    );
    public static final Block DEADBUSH = register(
        "dead_bush",
        new DeadBushBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT, MapColor.WOOD)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.GRASS)
                .m_1386278(BuiltInLootTables.f_9973315)
        )
    );
    public static final Block SEA_GRASS = register(
        "seagrass",
        new SeaGrassBlock(
            Block.Properties.of(Material.REPLACEABLE_WATER_PLANT)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_6067860)
        )
    );
    public static final Block TALL_SEAGRASS = register(
        "tall_seagrass",
        new TallSeaGrassBlock(
            Block.Properties.of(Material.REPLACEABLE_WATER_PLANT)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_3596685)
        )
    );
    public static final Block PISTON = register(
        "piston", new PistonBaseBlock(false, Block.Properties.of(Material.PISTON).strength(0.5F).m_1386278(BuiltInLootTables.f_7021808))
    );
    public static final Block PISTON_HEAD = register("piston_head", new PistonHeadBlock(Block.Properties.of(Material.PISTON).strength(0.5F)));
    public static final Block WHITE_WOOL = register(
        "white_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.WHITE).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_1929663))
    );
    public static final Block ORANGE_WOOL = register(
        "orange_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.ORANGE).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_0863333))
    );
    public static final Block MAGENTA_WOOL = register(
        "magenta_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.MAGENTA).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_5876122))
    );
    public static final Block LIGHT_BLUE_WOOL = register(
        "light_blue_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.LIGHT_BLUE).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_9026107))
    );
    public static final Block YELLOW_WOOL = register(
        "yellow_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.YELLOW).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3188342))
    );
    public static final Block LIME_WOOL = register(
        "lime_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.LIME).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_4684253))
    );
    public static final Block PINK_WOOL = register(
        "pink_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.PINK).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3569994))
    );
    public static final Block GRAY_WOOL = register(
        "gray_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.GRAY).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_0417457))
    );
    public static final Block LIGHT_GRAY_WOOL = register(
        "light_gray_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.LIGHT_GRAY).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_8061031))
    );
    public static final Block CYAN_WOOL = register(
        "cyan_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.CYAN).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3933851))
    );
    public static final Block PURPLE_WOOL = register(
        "purple_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.PURPLE).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_7758253))
    );
    public static final Block BLUE_WOOL = register(
        "blue_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.BLUE).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_0282413))
    );
    public static final Block BROWN_WOOL = register(
        "brown_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.BROWN).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_4890548))
    );
    public static final Block GREEN_WOOL = register(
        "green_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.GREEN).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3042473))
    );
    public static final Block RED_WOOL = register(
        "red_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.RED).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_2511773))
    );
    public static final Block BLACK_WOOL = register(
        "black_wool",
        new Block(Block.Properties.of(Material.WOOL, MapColor.BLACK).strength(0.8F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_0101083))
    );
    public static final Block MOVING_BLOCK = register("moving_piston", new MovingBlock(Block.Properties.of(Material.PISTON).strength(-1.0F).dynamicShape()));
    public static final Block DANDELION = register(
        "dandelion",
        new FlowerBlock(
            StatusEffects.SATURATION,
            5,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_8836241)
        )
    );
    public static final Block POPPY = register(
        "poppy",
        new FlowerBlock(
            StatusEffects.SPEED,
            6,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5356619)
        )
    );
    public static final Block BLUE_ORCHID = register(
        "blue_orchid",
        new FlowerBlock(
            StatusEffects.SATURATION,
            5,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_2162162)
        )
    );
    public static final Block ALLIUM = register(
        "allium",
        new FlowerBlock(
            StatusEffects.FIRE_RESISTANCE,
            4,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_9602077)
        )
    );
    public static final Block AZURE_BLUET = register(
        "azure_bluet",
        new FlowerBlock(
            StatusEffects.BLINDNESS,
            8,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_2888223)
        )
    );
    public static final Block RED_TULIP = register(
        "red_tulip",
        new FlowerBlock(
            StatusEffects.WEAKNESS,
            9,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_9741530)
        )
    );
    public static final Block ORANGE_TULIP = register(
        "orange_tulip",
        new FlowerBlock(
            StatusEffects.WEAKNESS,
            9,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6275377)
        )
    );
    public static final Block WHITE_TULIP = register(
        "white_tulip",
        new FlowerBlock(
            StatusEffects.WEAKNESS,
            9,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_1478255)
        )
    );
    public static final Block PINK_TULIP = register(
        "pink_tulip",
        new FlowerBlock(
            StatusEffects.WEAKNESS,
            9,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6598622)
        )
    );
    public static final Block OXEYE_DAISY = register(
        "oxeye_daisy",
        new FlowerBlock(
            StatusEffects.REGENERATION,
            8,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_2007197)
        )
    );
    public static final Block CORNFLOWER = register(
        "cornflower",
        new FlowerBlock(
            StatusEffects.JUMP_BOOST,
            6,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_4046861)
        )
    );
    public static final Block WITHER_ROSE = register(
        "wither_rose",
        new WitherFlowerBlock(
            StatusEffects.WITHER,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_7065633)
        )
    );
    public static final Block LILY_OF_THE_VALLEY = register(
        "lily_of_the_valley",
        new FlowerBlock(
            StatusEffects.POISON,
            12,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_0886871)
        )
    );
    public static final Block BROWN_MUSHROOM = register(
        "brown_mushroom",
        new MushroomPlantBlock(
            Block.Properties.of(Material.PLANT)
                .noCollision()
                .ticksRandomly()
                .instabreak()
                .sounds(BlockSounds.GRASS)
                .lightLevel(1)
                .m_1386278(BuiltInLootTables.f_0122041)
        )
    );
    public static final Block RED_MUSHROOM = register(
        "red_mushroom",
        new MushroomPlantBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6476588)
        )
    );
    public static final Block GOLD_BLOCK = register(
        "gold_block",
        new Block(Block.Properties.of(Material.IRON, MapColor.GOLD).strength(3.0F, 6.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_4395468))
    );
    public static final Block IRON_BLOCK = register(
        "iron_block",
        new Block(Block.Properties.of(Material.IRON, MapColor.IRON).strength(5.0F, 6.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_9842189))
    );
    public static final Block BRICKS = register(
        "bricks", new Block(Block.Properties.of(Material.STONE, MapColor.RED).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_1893826))
    );
    public static final Block TNT = register(
        "tnt", new TntBlock(Block.Properties.of(Material.TNT).instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_0807124))
    );
    public static final Block BOOKSHELF = register(
        "bookshelf", new Block(Block.Properties.of(Material.WOOD).strength(1.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3256790))
    );
    public static final Block MOSSY_COBBLESTONE = register(
        "mossy_cobblestone", new Block(Block.Properties.of(Material.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_4706541))
    );
    public static final Block OBSIDIAN = register(
        "obsidian", new Block(Block.Properties.of(Material.STONE, MapColor.BLACK).strength(50.0F, 1200.0F).m_1386278(BuiltInLootTables.f_2366003))
    );
    public static final Block TORCH = register(
        "torch",
        new TorchBlock(
            Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(14).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9803984)
        )
    );
    public static final Block WALL_TORCH = register(
        "wall_torch",
        new WallTorchBlock(
            Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(14).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9803984)
        )
    );
    public static final Block FIRE = register(
        "fire",
        new FireBlock(Block.Properties.of(Material.FIRE, MapColor.LAVA).noCollision().ticksRandomly().instabreak().lightLevel(15).sounds(BlockSounds.CLOTH))
    );
    public static final Block MOB_SPAWNER = register(
        "spawner", new MobSpawnerBlock(Block.Properties.of(Material.STONE).strength(5.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_9683334))
    );
    public static final Block OAK_STAIRS = register(
        "oak_stairs", new StairsBlock(OAK_PLANKS.defaultState(), Block.Properties.copy(OAK_PLANKS).m_1386278(BuiltInLootTables.f_5491076))
    );
    public static final Block CHEST = register(
        "chest", new ChestBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8155721))
    );
    public static final Block REDSTONE_WIRE = register(
        "redstone_wire", new RedstoneWireBlock(Block.Properties.of(Material.DECORATION).noCollision().instabreak().m_1386278(BuiltInLootTables.f_2641821))
    );
    public static final Block DIAMOND_ORE = register(
        "diamond_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_8947340))
    );
    public static final Block DIAMOND_BLOCK = register(
        "diamond_block",
        new Block(Block.Properties.of(Material.IRON, MapColor.DIAMOND).strength(5.0F, 6.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_3219905))
    );
    public static final Block CRAFTING_TABLE = register(
        "crafting_table",
        new CraftingTableBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2385165))
    );
    public static final Block WHEAT = register(
        "wheat",
        new WheatBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6203702)
        )
    );
    public static final Block FARMLAND = register(
        "farmland",
        new FarmlandBlock(Block.Properties.of(Material.DIRT).ticksRandomly().strength(0.6F).sounds(BlockSounds.GRAVEL).m_1386278(BuiltInLootTables.f_6220512))
    );
    public static final Block FURNACE = register(
        "furnace", new FurnaceBlock(Block.Properties.of(Material.STONE).strength(3.5F).lightLevel(13).m_1386278(BuiltInLootTables.f_9271560))
    );
    public static final Block OAK_STANDING_SIGN = register(
        "oak_sign",
        new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5070851))
    );
    public static final Block SPRUCE_STANDING_SIGN = register(
        "spruce_sign",
        new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8641300))
    );
    public static final Block BIRCH_STANDING_SIGN = register(
        "birch_sign",
        new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5754561))
    );
    public static final Block ACACIA_STANDING_SIGN = register(
        "acacia_sign",
        new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3061798))
    );
    public static final Block JUNGLE_STANDING_SIGN = register(
        "jungle_sign",
        new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1577550))
    );
    public static final Block DARK_OAK_STANDING_SIGN = register(
        "dark_oak_sign",
        new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6936672))
    );
    public static final Block WOODEN_DOOR = register(
        "oak_door",
        new DoorBlock(Block.Properties.of(Material.WOOD, OAK_PLANKS.mapColor).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8293296))
    );
    public static final Block LADDER = register(
        "ladder", new LadderBlock(Block.Properties.of(Material.DECORATION).strength(0.4F).sounds(BlockSounds.LADDER).m_1386278(BuiltInLootTables.f_2430217))
    );
    public static final Block RAIL = register(
        "rail",
        new RailBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_9788706))
    );
    public static final Block COBBLESTONE_STAIRS = register(
        "cobblestone_stairs", new StairsBlock(COBBLESTONE.defaultState(), Block.Properties.copy(COBBLESTONE).m_1386278(BuiltInLootTables.f_9506027))
    );
    public static final Block OAK_WALL_SIGN = register(
        "oak_wall_sign",
        new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5070851))
    );
    public static final Block SPRUCE_WALL_SIGN = register(
        "spruce_wall_sign",
        new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8641300))
    );
    public static final Block BIRCH_WALL_SIGN = register(
        "birch_wall_sign",
        new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5754561))
    );
    public static final Block ACACIA_WALL_SIGN = register(
        "acacia_wall_sign",
        new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3061798))
    );
    public static final Block JUNGLE_WALL_SIGN = register(
        "jungle_wall_sign",
        new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1577550))
    );
    public static final Block DARK_OAK_WALL_SIGN = register(
        "dark_oak_wall_sign",
        new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6936672))
    );
    public static final Block LEVER = register(
        "lever",
        new LeverBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6541115))
    );
    public static final Block STONE_PRESSURE_PLATE = register(
        "stone_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.MOBS, Block.Properties.of(Material.STONE).noCollision().strength(0.5F).m_1386278(BuiltInLootTables.f_2366765)
        )
    );
    public static final Block IRON_DOOR = register(
        "iron_door",
        new DoorBlock(Block.Properties.of(Material.IRON, MapColor.IRON).strength(5.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_7326080))
    );
    public static final Block OAK_PRESSURE_PLATE = register(
        "oak_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.EVERYTHING,
            Block.Properties.of(Material.WOOD, OAK_PLANKS.mapColor)
                .noCollision()
                .strength(0.5F)
                .sounds(BlockSounds.WOOD)
                .m_1386278(BuiltInLootTables.f_5511306)
        )
    );
    public static final Block SPRUCE_PRESSURE_PLATE = register(
        "spruce_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.EVERYTHING,
            Block.Properties.of(Material.WOOD, SPRUCE_PLANKS.mapColor)
                .noCollision()
                .strength(0.5F)
                .sounds(BlockSounds.WOOD)
                .m_1386278(BuiltInLootTables.f_0245158)
        )
    );
    public static final Block BIRCH_PRESSURE_PLATE = register(
        "birch_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.EVERYTHING,
            Block.Properties.of(Material.WOOD, BIRCH_PLANKS.mapColor)
                .noCollision()
                .strength(0.5F)
                .sounds(BlockSounds.WOOD)
                .m_1386278(BuiltInLootTables.f_1103138)
        )
    );
    public static final Block JUNGLE_PRESSURE_PLATE = register(
        "jungle_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.EVERYTHING,
            Block.Properties.of(Material.WOOD, JUNGLE_PLANKS.mapColor)
                .noCollision()
                .strength(0.5F)
                .sounds(BlockSounds.WOOD)
                .m_1386278(BuiltInLootTables.f_1721538)
        )
    );
    public static final Block ACACIA_PRESSURE_PLATE = register(
        "acacia_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.EVERYTHING,
            Block.Properties.of(Material.WOOD, ACACIA_PLANKS.mapColor)
                .noCollision()
                .strength(0.5F)
                .sounds(BlockSounds.WOOD)
                .m_1386278(BuiltInLootTables.f_4591241)
        )
    );
    public static final Block DARK_OAK_PRESSURE_PLATE = register(
        "dark_oak_pressure_plate",
        new PressurePlateBlock(
            PressurePlateBlock.ActivationRule.EVERYTHING,
            Block.Properties.of(Material.WOOD, DARK_OAK_PLANKS.mapColor)
                .noCollision()
                .strength(0.5F)
                .sounds(BlockSounds.WOOD)
                .m_1386278(BuiltInLootTables.f_7434007)
        )
    );
    public static final Block REDSTONE_ORE = register(
        "redstone_ore",
        new RedstoneOreBlock(Block.Properties.of(Material.STONE).ticksRandomly().lightLevel(9).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_2183617))
    );
    public static final Block REDSTONE_TORCH = register(
        "redstone_torch",
        new RedstoneTorchBlock(
            Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(7).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8255486)
        )
    );
    public static final Block REDSTONE_WALL_TORCH = register(
        "redstone_wall_torch",
        new RedstoneWallTorchBlock(
            Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(7).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8255486)
        )
    );
    public static final Block STONE_BUTTON = register(
        "stone_button", new StoneButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).m_1386278(BuiltInLootTables.f_6415092))
    );
    public static final Block SNOW_LAYER = register(
        "snow",
        new SnowLayerBlock(
            Block.Properties.of(Material.SNOW_LAYER).ticksRandomly().strength(0.1F).sounds(BlockSounds.SNOW).m_1386278(BuiltInLootTables.f_9362287)
        )
    );
    public static final Block ICE = register(
        "ice",
        new IceBlock(
            Block.Properties.of(Material.ICE)
                .slipperiness(0.98F)
                .ticksRandomly()
                .strength(0.5F)
                .sounds(BlockSounds.GLASS)
                .m_1386278(BuiltInLootTables.f_5691358)
        )
    );
    public static final Block SNOW = register(
        "snow_block", new Block(Block.Properties.of(Material.SNOW).strength(0.2F).sounds(BlockSounds.SNOW).m_1386278(BuiltInLootTables.f_4953906))
    );
    public static final Block CACTUS = register(
        "cactus",
        new CactusBlock(Block.Properties.of(Material.CACTUS).ticksRandomly().strength(0.4F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_2239483))
    );
    public static final Block CLAY = register(
        "clay", new Block(Block.Properties.of(Material.CLAY).strength(0.6F).sounds(BlockSounds.GRAVEL).m_1386278(BuiltInLootTables.f_5048685))
    );
    public static final Block REEDS = register(
        "sugar_cane",
        new SugarCaneBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_6306747)
        )
    );
    public static final Block JUKEBOX = register(
        "jukebox", new JukeboxBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_8710570))
    );
    public static final Block FENCE = register(
        "oak_fence",
        new FenceBlock(
            Block.Properties.of(Material.WOOD, OAK_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9507887)
        )
    );
    public static final Block PUMPKIN = register(
        "pumpkin",
        new PumpkinBlock(Block.Properties.of(Material.PUMPKIN, MapColor.ORANGE).strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8679870))
    );
    public static final Block NETHERRACK = register(
        "netherrack", new Block(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(0.4F).m_1386278(BuiltInLootTables.f_5195481))
    );
    public static final Block SOUL_SAND = register(
        "soul_sand",
        new SoulSandBlock(
            Block.Properties.of(Material.SAND, MapColor.BROWN).ticksRandomly().strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_7733020)
        )
    );
    public static final Block GLOWSTONE = register(
        "glowstone",
        new Block(
            Block.Properties.of(Material.GLASS, MapColor.SAND).strength(0.3F).sounds(BlockSounds.GLASS).lightLevel(15).m_1386278(BuiltInLootTables.f_4627998)
        )
    );
    public static final Block NETHER_PORTAL = register(
        "nether_portal",
        new PortalBlock(Block.Properties.of(Material.PORTAL).noCollision().ticksRandomly().strength(-1.0F).sounds(BlockSounds.GLASS).lightLevel(11))
    );
    public static final Block CARVED_PUMPKIN = register(
        "carved_pumpkin",
        new CarvedPumpkinBlock(
            Block.Properties.of(Material.PUMPKIN, MapColor.ORANGE).strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1006413)
        )
    );
    public static final Block LIT_PUMPKIN = register(
        "jack_o_lantern",
        new CarvedPumpkinBlock(
            Block.Properties.of(Material.PUMPKIN, MapColor.ORANGE)
                .strength(1.0F)
                .sounds(BlockSounds.WOOD)
                .lightLevel(15)
                .m_1386278(BuiltInLootTables.f_9090664)
        )
    );
    public static final Block CAKE = register(
        "cake", new CakeBlock(Block.Properties.of(Material.CAKE).strength(0.5F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_7546672))
    );
    public static final Block REPEATER = register(
        "repeater", new RepeaterBlock(Block.Properties.of(Material.DECORATION).instabreak().sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7969962))
    );
    public static final Block WHITE_STAINED_GLASS = register(
        "white_stained_glass",
        new StainedGlassBlock(
            DyeColor.WHITE, Block.Properties.of(Material.GLASS, DyeColor.WHITE).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_5100258)
        )
    );
    public static final Block ORANGE_STAINED_GLASS = register(
        "orange_stained_glass",
        new StainedGlassBlock(
            DyeColor.ORANGE,
            Block.Properties.of(Material.GLASS, DyeColor.ORANGE).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_2316066)
        )
    );
    public static final Block MAGENTA_STAINED_GLASS = register(
        "magenta_stained_glass",
        new StainedGlassBlock(
            DyeColor.MAGENTA,
            Block.Properties.of(Material.GLASS, DyeColor.MAGENTA).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_6086058)
        )
    );
    public static final Block LIGHT_BLUE_STAINED_GLASS = register(
        "light_blue_stained_glass",
        new StainedGlassBlock(
            DyeColor.LIGHT_BLUE,
            Block.Properties.of(Material.GLASS, DyeColor.LIGHT_BLUE).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_0504803)
        )
    );
    public static final Block YELLOW_STAINED_GLASS = register(
        "yellow_stained_glass",
        new StainedGlassBlock(
            DyeColor.YELLOW,
            Block.Properties.of(Material.GLASS, DyeColor.YELLOW).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_4722974)
        )
    );
    public static final Block LIME_STAINED_GLASS = register(
        "lime_stained_glass",
        new StainedGlassBlock(
            DyeColor.LIME, Block.Properties.of(Material.GLASS, DyeColor.LIME).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8635316)
        )
    );
    public static final Block PINK_STAINED_GLASS = register(
        "pink_stained_glass",
        new StainedGlassBlock(
            DyeColor.PINK, Block.Properties.of(Material.GLASS, DyeColor.PINK).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_5409388)
        )
    );
    public static final Block GRAY_STAINED_GLASS = register(
        "gray_stained_glass",
        new StainedGlassBlock(
            DyeColor.GRAY, Block.Properties.of(Material.GLASS, DyeColor.GRAY).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_5045858)
        )
    );
    public static final Block LIGHT_GRAY_STAINED_GLASS = register(
        "light_gray_stained_glass",
        new StainedGlassBlock(
            DyeColor.SILVER,
            Block.Properties.of(Material.GLASS, DyeColor.SILVER).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_5967122)
        )
    );
    public static final Block CYAN_STAINED_GLASS = register(
        "cyan_stained_glass",
        new StainedGlassBlock(
            DyeColor.CYAN, Block.Properties.of(Material.GLASS, DyeColor.CYAN).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_0250954)
        )
    );
    public static final Block PURPLE_STAINED_GLASS = register(
        "purple_stained_glass",
        new StainedGlassBlock(
            DyeColor.PURPLE,
            Block.Properties.of(Material.GLASS, DyeColor.PURPLE).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_2833189)
        )
    );
    public static final Block BLUE_STAINED_GLASS = register(
        "blue_stained_glass",
        new StainedGlassBlock(
            DyeColor.BLUE, Block.Properties.of(Material.GLASS, DyeColor.BLUE).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_1260204)
        )
    );
    public static final Block BROWN_STAINED_GLASS = register(
        "brown_stained_glass",
        new StainedGlassBlock(
            DyeColor.BROWN, Block.Properties.of(Material.GLASS, DyeColor.BROWN).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_6769832)
        )
    );
    public static final Block GREEN_STAINED_GLASS = register(
        "green_stained_glass",
        new StainedGlassBlock(
            DyeColor.GREEN, Block.Properties.of(Material.GLASS, DyeColor.GREEN).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8514541)
        )
    );
    public static final Block RED_STAINED_GLASS = register(
        "red_stained_glass",
        new StainedGlassBlock(
            DyeColor.RED, Block.Properties.of(Material.GLASS, DyeColor.RED).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_1368244)
        )
    );
    public static final Block BLACK_STAINED_GLASS = register(
        "black_stained_glass",
        new StainedGlassBlock(
            DyeColor.BLACK, Block.Properties.of(Material.GLASS, DyeColor.BLACK).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8926175)
        )
    );
    public static final Block OAK_TRAPDOOR = register(
        "oak_trapdoor",
        new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8244198))
    );
    public static final Block SPRUCE_TRAPDOOR = register(
        "spruce_trapdoor",
        new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8656116))
    );
    public static final Block BIRCH_TRAPDOOR = register(
        "birch_trapdoor",
        new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4115748))
    );
    public static final Block JUNGLE_TRAPDOOR = register(
        "jungle_trapdoor",
        new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4608610))
    );
    public static final Block ACACIA_TRAPDOOR = register(
        "acacia_trapdoor",
        new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7440661))
    );
    public static final Block DARK_OAK_TRAPDOOR = register(
        "dark_oak_trapdoor",
        new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1365110))
    );
    public static final Block STONE_BRICKS = register(
        "stone_bricks", new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_6342746))
    );
    public static final Block MOSSY_STONE_BRICKS = register(
        "mossy_stone_bricks", new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_1712076))
    );
    public static final Block CRACKED_STONE_BRICKS = register(
        "cracked_stone_bricks", new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_9984457))
    );
    public static final Block CHISELED_STONE_BRICKS = register(
        "chiseled_stone_bricks", new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_4861345))
    );
    public static final Block INFESTED_STONE = register(
        "infested_stone", new InfestedBlock(STONE, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F).m_1386278(BuiltInLootTables.f_7424182))
    );
    public static final Block INFESTED_COBBLESTONE = register(
        "infested_cobblestone", new InfestedBlock(COBBLESTONE, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F).m_1386278(BuiltInLootTables.f_9315392))
    );
    public static final Block INFESTED_STONE_BRICKS = register(
        "infested_stone_bricks",
        new InfestedBlock(STONE_BRICKS, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F).m_1386278(BuiltInLootTables.f_1026496))
    );
    public static final Block INFESTED_MOSSY_STONE_BRICKS = register(
        "infested_mossy_stone_bricks",
        new InfestedBlock(MOSSY_STONE_BRICKS, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F).m_1386278(BuiltInLootTables.f_8472370))
    );
    public static final Block INFESTED_CRACKED_STONE_BRICKS = register(
        "infested_cracked_stone_bricks",
        new InfestedBlock(CRACKED_STONE_BRICKS, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F).m_1386278(BuiltInLootTables.f_2291962))
    );
    public static final Block INFESTED_CHISELED_STONE_BRICKS = register(
        "infested_chiseled_stone_bricks",
        new InfestedBlock(CHISELED_STONE_BRICKS, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F).m_1386278(BuiltInLootTables.f_3889360))
    );
    public static final Block BROWN_MUSHROOM_BLOCK = register(
        "brown_mushroom_block",
        new MushroomBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(0.2F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7647596))
    );
    public static final Block RED_MUSHROOM_BLOCK = register(
        "red_mushroom_block",
        new MushroomBlock(Block.Properties.of(Material.WOOD, MapColor.RED).strength(0.2F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1270932))
    );
    public static final Block MUSHROOM_STEM = register(
        "mushroom_stem",
        new MushroomBlock(
            Block.Properties.of(Material.WOOD, MapColor.WHITE_TERRACOTTA).strength(0.2F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7767530)
        )
    );
    public static final Block IRON_BARS = register(
        "iron_bars",
        new IronBarsBlock(
            Block.Properties.of(Material.IRON, MapColor.AIR).strength(5.0F, 6.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_7182395)
        )
    );
    public static final Block GLASS_PANE = register(
        "glass_pane", new IronBarsBlock(Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_1891729))
    );
    public static final Block MELON_BLOCK = register(
        "melon",
        new MelonBlock(Block.Properties.of(Material.PUMPKIN, MapColor.LIME).strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6935990))
    );
    public static final Block ATTACHED_PUMPKIN_STEM = register(
        "attached_pumpkin_stem",
        new AttachedPlantStem(
            (GrowableBlock)PUMPKIN,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3848760)
        )
    );
    public static final Block ATTACHED_MELON_STEM = register(
        "attached_melon_stem",
        new AttachedPlantStem(
            (GrowableBlock)MELON_BLOCK,
            Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8143887)
        )
    );
    public static final Block PUMPKIN_STEM = register(
        "pumpkin_stem",
        new StemBlock(
            (GrowableBlock)PUMPKIN,
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0971897)
        )
    );
    public static final Block MELON_STEM = register(
        "melon_stem",
        new StemBlock(
            (GrowableBlock)MELON_BLOCK,
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9779035)
        )
    );
    public static final Block VINE = register(
        "vine",
        new VineBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT)
                .noCollision()
                .ticksRandomly()
                .strength(0.2F)
                .sounds(BlockSounds.GRASS)
                .m_1386278(BuiltInLootTables.f_3516585)
        )
    );
    public static final Block FENCE_GATE = register(
        "oak_fence_gate",
        new FenceGateBlock(
            Block.Properties.of(Material.WOOD, OAK_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1485812)
        )
    );
    public static final Block BRICK_STAIRS = register(
        "brick_stairs", new StairsBlock(BRICKS.defaultState(), Block.Properties.copy(BRICKS).m_1386278(BuiltInLootTables.f_0689213))
    );
    public static final Block STONE_BRICK_STAIRS = register(
        "stone_brick_stairs", new StairsBlock(STONE_BRICKS.defaultState(), Block.Properties.copy(STONE_BRICKS).m_1386278(BuiltInLootTables.f_3485325))
    );
    public static final Block MYCELIUM = register(
        "mycelium",
        new MyceliumBlock(
            Block.Properties.of(Material.GRASS, MapColor.PURPLE)
                .ticksRandomly()
                .strength(0.6F)
                .sounds(BlockSounds.GRASS)
                .m_1386278(BuiltInLootTables.f_1702801)
        )
    );
    public static final Block LILY_PAD = register(
        "lily_pad", new LilyPadBlock(Block.Properties.of(Material.PLANT).instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_3611831))
    );
    public static final Block NETHER_BRICKS = register(
        "nether_bricks", new Block(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_3595227))
    );
    public static final Block NETHER_BRICK_FENCE = register(
        "nether_brick_fence", new FenceBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_4262675))
    );
    public static final Block NETHER_BRICK_STAIRS = register(
        "nether_brick_stairs", new StairsBlock(NETHER_BRICKS.defaultState(), Block.Properties.copy(NETHER_BRICKS).m_1386278(BuiltInLootTables.f_3943147))
    );
    public static final Block NETHER_WART = register(
        "nether_wart",
        new NetherWartBlock(Block.Properties.of(Material.PLANT, MapColor.RED).noCollision().ticksRandomly().m_1386278(BuiltInLootTables.f_9215925))
    );
    public static final Block ENCHANTING_TABLE = register(
        "enchanting_table",
        new EnchantingTableBlock(Block.Properties.of(Material.STONE, MapColor.RED).strength(5.0F, 1200.0F).m_1386278(BuiltInLootTables.f_2359029))
    );
    public static final Block BREWING_STAND = register(
        "brewing_stand", new BrewingStandBlock(Block.Properties.of(Material.IRON).strength(0.5F).lightLevel(1).m_1386278(BuiltInLootTables.f_8283793))
    );
    public static final Block CAULDRON = register(
        "cauldron", new CauldronBlock(Block.Properties.of(Material.IRON, MapColor.STONE).strength(2.0F).m_1386278(BuiltInLootTables.f_4145887))
    );
    public static final Block END_PORTAL = register(
        "end_portal", new EndPortalBlock(Block.Properties.of(Material.PORTAL, MapColor.BLACK).noCollision().lightLevel(15).strength(-1.0F, 3600000.0F))
    );
    public static final Block END_PORTAL_FRAME = register(
        "end_portal_frame",
        new EndPortalFrameBlock(Block.Properties.of(Material.STONE, MapColor.GREEN).sounds(BlockSounds.GLASS).lightLevel(1).strength(-1.0F, 3600000.0F))
    );
    public static final Block END_STONE = register(
        "end_stone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(3.0F, 9.0F).m_1386278(BuiltInLootTables.f_4367441))
    );
    public static final Block DRAGON_EGG = register(
        "dragon_egg",
        new DragonEggBlock(Block.Properties.of(Material.EGG, MapColor.BLACK).strength(3.0F, 9.0F).lightLevel(1).m_1386278(BuiltInLootTables.f_7883304))
    );
    public static final Block REDSTONE_LAMP = register(
        "redstone_lamp",
        new RedstoneLampBlock(
            Block.Properties.of(Material.REDSTONE_LAMP).lightLevel(15).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_0710627)
        )
    );
    public static final Block COCOA = register(
        "cocoa",
        new CocoaBlock(Block.Properties.of(Material.PLANT).ticksRandomly().strength(0.2F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7958987))
    );
    public static final Block SANDSTONE_STAIRS = register(
        "sandstone_stairs", new StairsBlock(SANDSTONE.defaultState(), Block.Properties.copy(SANDSTONE).m_1386278(BuiltInLootTables.f_1253893))
    );
    public static final Block EMERALD_ORE = register(
        "emerald_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_6006347))
    );
    public static final Block ENDER_CHEST = register(
        "ender_chest", new EnderChestBlock(Block.Properties.of(Material.STONE).strength(22.5F, 600.0F).lightLevel(7).m_1386278(BuiltInLootTables.f_7884812))
    );
    public static final Block TRIPWIRE_HOOK = register(
        "tripwire_hook", new TripwireHookBlock(Block.Properties.of(Material.DECORATION).noCollision().m_1386278(BuiltInLootTables.f_5773522))
    );
    public static final Block TRIPWIRE = register(
        "tripwire",
        new TripwireBlock((TripwireHookBlock)TRIPWIRE_HOOK, Block.Properties.of(Material.DECORATION).noCollision().m_1386278(BuiltInLootTables.f_7043848))
    );
    public static final Block EMERALD_BLOCK = register(
        "emerald_block",
        new Block(Block.Properties.of(Material.IRON, MapColor.EMERALD).strength(5.0F, 6.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_6518579))
    );
    public static final Block SPRUCE_STAIRS = register(
        "spruce_stairs", new StairsBlock(SPRUCE_PLANKS.defaultState(), Block.Properties.copy(SPRUCE_PLANKS).m_1386278(BuiltInLootTables.f_6103446))
    );
    public static final Block BIRCH_STAIRS = register(
        "birch_stairs", new StairsBlock(BIRCH_PLANKS.defaultState(), Block.Properties.copy(BIRCH_PLANKS).m_1386278(BuiltInLootTables.f_5679144))
    );
    public static final Block JUNGLE_STAIRS = register(
        "jungle_stairs", new StairsBlock(JUNGLE_PLANKS.defaultState(), Block.Properties.copy(JUNGLE_PLANKS).m_1386278(BuiltInLootTables.f_1981643))
    );
    public static final Block COMMAND_BLOCK = register(
        "command_block", new CommandBlock(Block.Properties.of(Material.IRON, MapColor.BROWN).strength(-1.0F, 3600000.0F))
    );
    public static final Block BEACON = register(
        "beacon", new BeaconBlock(Block.Properties.of(Material.GLASS, MapColor.DIAMOND).strength(3.0F).lightLevel(15).m_1386278(BuiltInLootTables.f_2260122))
    );
    public static final Block COBBLESTONE_WALL = register(
        "cobblestone_wall", new WallBlock(Block.Properties.copy(COBBLESTONE).m_1386278(BuiltInLootTables.f_4353738))
    );
    public static final Block MOSSY_COBBLESTONE_WALL = register(
        "mossy_cobblestone_wall", new WallBlock(Block.Properties.copy(COBBLESTONE).m_1386278(BuiltInLootTables.f_2433749))
    );
    public static final Block FLOWER_POT = register(
        "flower_pot", new FlowerPotBlock(AIR, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6687733))
    );
    public static final Block POTTED_OAK_SAPLING = register(
        "potted_oak_sapling", new FlowerPotBlock(OAK_SAPLING, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_7226443))
    );
    public static final Block POTTED_SPRUCE_SAPLING = register(
        "potted_spruce_sapling", new FlowerPotBlock(ALL, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6893277))
    );
    public static final Block POTTED_BIRCH_SAPLING = register(
        "potted_birch_sapling", new FlowerPotBlock(BIRCH_SAPLING, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_3126355))
    );
    public static final Block POTTED_JUNGLE_SAPLING = register(
        "potted_jungle_sapling",
        new FlowerPotBlock(JUNGLE_SAPLING, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_4814292))
    );
    public static final Block POTTED_ACACIA_SAPLING = register(
        "potted_acacia_sapling",
        new FlowerPotBlock(ACACIA_SAPLING, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_0239772))
    );
    public static final Block POTTED_DARK_OAK_SAPLING = register(
        "potted_dark_oak_sapling",
        new FlowerPotBlock(DARK_OAK_SAPLING, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_3669189))
    );
    public static final Block POTTED_FERN = register(
        "potted_fern", new FlowerPotBlock(FERN, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6022697))
    );
    public static final Block POTTED_DANDELION = register(
        "potted_dandelion", new FlowerPotBlock(DANDELION, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6221170))
    );
    public static final Block POTTED_POPPY = register(
        "potted_poppy", new FlowerPotBlock(POPPY, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_9303872))
    );
    public static final Block POTTED_BLUE_ORCHID = register(
        "potted_blue_orchid", new FlowerPotBlock(BLUE_ORCHID, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6083422))
    );
    public static final Block POTTED_ALLIUM = register(
        "potted_allium", new FlowerPotBlock(ALLIUM, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_7172633))
    );
    public static final Block POTTED_AZURE_BLUET = register(
        "potted_azure_bluet", new FlowerPotBlock(AZURE_BLUET, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6372814))
    );
    public static final Block POTTED_RED_TULIP = register(
        "potted_red_tulip", new FlowerPotBlock(RED_TULIP, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_4091554))
    );
    public static final Block POTTED_ORANGE_TULIP = register(
        "potted_orange_tulip", new FlowerPotBlock(ORANGE_TULIP, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6040548))
    );
    public static final Block POTTED_WHITE_TULIP = register(
        "potted_white_tulip", new FlowerPotBlock(WHITE_TULIP, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_7810693))
    );
    public static final Block POTTED_PINK_TULIP = register(
        "potted_pink_tulip", new FlowerPotBlock(PINK_TULIP, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_8513817))
    );
    public static final Block POTTED_OXEYE_DAISY = register(
        "potted_oxeye_daisy", new FlowerPotBlock(OXEYE_DAISY, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_2272837))
    );
    public static final Block POTTED_CORNFLOWER = register(
        "potted_cornflower", new FlowerPotBlock(CORNFLOWER, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_6028157))
    );
    public static final Block POTTED_LILY_OF_THE_VALLEY = register(
        "potted_lily_of_the_valley",
        new FlowerPotBlock(LILY_OF_THE_VALLEY, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_8276496))
    );
    public static final Block POTTED_WITHER_ROSE = register(
        "potted_wither_rose", new FlowerPotBlock(WITHER_ROSE, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_7232692))
    );
    public static final Block POTTED_RED_MUSHROOM = register(
        "potted_red_mushroom", new FlowerPotBlock(RED_MUSHROOM, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_4043879))
    );
    public static final Block POTTED_BROWN_MUSHROOM = register(
        "potted_brown_mushroom",
        new FlowerPotBlock(BROWN_MUSHROOM, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_4316540))
    );
    public static final Block POTTED_DEAD_BUSH = register(
        "potted_dead_bush", new FlowerPotBlock(DEADBUSH, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_1580433))
    );
    public static final Block POTTED_CACTUS = register(
        "potted_cactus", new FlowerPotBlock(CACTUS, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_4870909))
    );
    public static final Block CARROTS = register(
        "carrots",
        new CarrotsBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_8374362)
        )
    );
    public static final Block POTATOES = register(
        "potatoes",
        new PotatoesBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_2126245)
        )
    );
    public static final Block OAK_BUTTON = register(
        "oak_button",
        new WoodenButtonBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6085688)
        )
    );
    public static final Block SPRUCE_BUTTON = register(
        "spruce_button",
        new WoodenButtonBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0915082)
        )
    );
    public static final Block BIRCH_BUTTON = register(
        "birch_button",
        new WoodenButtonBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6229216)
        )
    );
    public static final Block JUNGLE_BUTTON = register(
        "jungle_button",
        new WoodenButtonBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7081423)
        )
    );
    public static final Block ACACIA_BUTTON = register(
        "acacia_button",
        new WoodenButtonBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7412815)
        )
    );
    public static final Block DARK_OAK_BUTTON = register(
        "dark_oak_button",
        new WoodenButtonBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4422780)
        )
    );
    public static final Block SKELETON_WALL_SKULL = register(
        "skeleton_wall_skull",
        new WallSkullBlock(FloorSkullBlock.Types.SKELETON, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_3760753))
    );
    public static final Block SKELETON_SKULL = register(
        "skeleton_skull",
        new FloorSkullBlock(FloorSkullBlock.Types.SKELETON, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_3760753))
    );
    public static final Block WITHER_SKELETON_WALL_SKULL = register(
        "wither_skeleton_wall_skull", new WitherWallSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_0256826))
    );
    public static final Block WITHER_SKELETON_SKULL = register(
        "wither_skeleton_skull", new WitherFloorSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_0256826))
    );
    public static final Block ZOMBIE_WALL_HEAD = register(
        "zombie_wall_head",
        new WallSkullBlock(FloorSkullBlock.Types.ZOMBIE, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_1268475))
    );
    public static final Block ZOMBIE_HEAD = register(
        "zombie_head",
        new FloorSkullBlock(FloorSkullBlock.Types.ZOMBIE, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_1268475))
    );
    public static final Block PLAYER_WALL_HEAD = register(
        "player_wall_head", new PlayerWallSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_3590693))
    );
    public static final Block PLAYER_HEAD = register(
        "player_head", new PlayerFloorSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_3590693))
    );
    public static final Block CREEPER_WALL_HEAD = register(
        "creeper_wall_head",
        new WallSkullBlock(FloorSkullBlock.Types.CREEPER, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_3393042))
    );
    public static final Block CREEPER_HEAD = register(
        "creeper_head",
        new FloorSkullBlock(FloorSkullBlock.Types.CREEPER, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_3393042))
    );
    public static final Block DRAGON_WALL_HEAD = register(
        "dragon_wall_head",
        new WallSkullBlock(FloorSkullBlock.Types.DRAGON, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_0544864))
    );
    public static final Block DRAGON_HEAD = register(
        "dragon_head",
        new FloorSkullBlock(FloorSkullBlock.Types.DRAGON, Block.Properties.of(Material.DECORATION).strength(1.0F).m_1386278(BuiltInLootTables.f_0544864))
    );
    public static final Block ANVIL = register(
        "anvil",
        new AnvilBlock(
            Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.ANVIL).m_1386278(BuiltInLootTables.f_9101261)
        )
    );
    public static final Block CHIPPED_ANVIL = register(
        "chipped_anvil",
        new AnvilBlock(
            Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.ANVIL).m_1386278(BuiltInLootTables.f_7641459)
        )
    );
    public static final Block DAMAGED_ANVIL = register(
        "damaged_anvil",
        new AnvilBlock(
            Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.ANVIL).m_1386278(BuiltInLootTables.f_1652297)
        )
    );
    public static final Block TRAPPED_CHEST = register(
        "trapped_chest",
        new TrappedChestBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4892779))
    );
    public static final Block LIGHT_WEIGHTED_PRESSURE_PLATE = register(
        "light_weighted_pressure_plate",
        new WeightedPressurePlateBlock(
            15, Block.Properties.of(Material.IRON, MapColor.GOLD).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2671522)
        )
    );
    public static final Block HEAVY_WEIGHTED_PRESSURE_PLATE = register(
        "heavy_weighted_pressure_plate",
        new WeightedPressurePlateBlock(
            150, Block.Properties.of(Material.IRON).noCollision().strength(0.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3061499)
        )
    );
    public static final Block COMPARATOR = register(
        "comparator",
        new ComparatorBlock(Block.Properties.of(Material.DECORATION).instabreak().sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2243640))
    );
    public static final Block DAYLIGHT_DETECTOR = register(
        "daylight_detector",
        new DaylightDetectorBlock(Block.Properties.of(Material.WOOD).strength(0.2F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1814967))
    );
    public static final Block REDSTONE_BLOCK = register(
        "redstone_block",
        new RedstoneBlock(
            Block.Properties.of(Material.IRON, MapColor.LAVA).strength(5.0F, 6.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_9713738)
        )
    );
    public static final Block QUARTZ_ORE = register(
        "nether_quartz_ore", new OreBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(3.0F, 3.0F).m_1386278(BuiltInLootTables.f_6694099))
    );
    public static final Block HOPPER = register(
        "hopper",
        new HopperBlock(
            Block.Properties.of(Material.IRON, MapColor.STONE).strength(3.0F, 4.8F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_5463193)
        )
    );
    public static final Block QUARTZ_BLOCK = register(
        "quartz_block", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(0.8F).m_1386278(BuiltInLootTables.f_6609104))
    );
    public static final Block CHISELED_QUARTZ_BLOCK = register(
        "chiseled_quartz_block", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(0.8F).m_1386278(BuiltInLootTables.f_1071040))
    );
    public static final Block QUARTZ_PILLAR = register(
        "quartz_pillar", new AxisBlock(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(0.8F).m_1386278(BuiltInLootTables.f_3496226))
    );
    public static final Block QUARTZ_STAIRS = register(
        "quartz_stairs", new StairsBlock(QUARTZ_BLOCK.defaultState(), Block.Properties.copy(QUARTZ_BLOCK).m_1386278(BuiltInLootTables.f_8282091))
    );
    public static final Block ACTIVATOR_RAIL = register(
        "activator_rail",
        new PoweredRailBlock(
            Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_1885284)
        )
    );
    public static final Block DROPPER = register(
        "dropper", new DropperBlock(Block.Properties.of(Material.STONE).strength(3.5F).m_1386278(BuiltInLootTables.f_6368913))
    );
    public static final Block WHITE_TERRACOTTA = register(
        "white_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.WHITE_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_5574631))
    );
    public static final Block ORANGE_TERRACOTTA = register(
        "orange_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_7535717))
    );
    public static final Block MAGENTA_TERRACOTTA = register(
        "magenta_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.MAGENTA_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_9333931))
    );
    public static final Block LIGHT_BLUE_TERRACOTTA = register(
        "light_blue_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.LIGHT_BLUE_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_3438935))
    );
    public static final Block YELLOW_TERRACOTTA = register(
        "yellow_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.YELLOW_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_4916132))
    );
    public static final Block LIME_TERRACOTTA = register(
        "lime_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.LIME_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_8947049))
    );
    public static final Block PINK_TERRACOTTA = register(
        "pink_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.PINK_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_6120990))
    );
    public static final Block GRAY_TERRACOTTA = register(
        "gray_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.GRAY_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_9719583))
    );
    public static final Block LIGHT_GRAY_TERRACOTTA = register(
        "light_gray_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.LIGHT_GRAY_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_4413085))
    );
    public static final Block CYAN_TERRACOTTA = register(
        "cyan_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.CYAN_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_3272056))
    );
    public static final Block PURPLE_TERRACOTTA = register(
        "purple_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.PURPLE_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_8554537))
    );
    public static final Block BLUE_TERRACOTTA = register(
        "blue_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.BLUE_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_9120121))
    );
    public static final Block BROWN_TERRACOTTA = register(
        "brown_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.BROWN_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_8157212))
    );
    public static final Block GREEN_TERRACOTTA = register(
        "green_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.GREEN_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_3015023))
    );
    public static final Block RED_TERRACOTTA = register(
        "red_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.RED_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_7989335))
    );
    public static final Block BLACK_TERRACOTTA = register(
        "black_terracotta",
        new Block(Block.Properties.of(Material.STONE, MapColor.BLACK_TERRACOTTA).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_1953299))
    );
    public static final Block WHITE_STAINED_GLASS_PANE = register(
        "white_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.WHITE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8913091)
        )
    );
    public static final Block ORANGE_STAINED_GLASS_PANE = register(
        "orange_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.ORANGE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_2376074)
        )
    );
    public static final Block MAGENTA_STAINED_GLASS_PANE = register(
        "magenta_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.MAGENTA, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_2231116)
        )
    );
    public static final Block LIGHT_BLUE_STAINED_GLASS_PANE = register(
        "light_blue_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.LIGHT_BLUE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_9105408)
        )
    );
    public static final Block YELLOW_STAINED_GLASS_PANE = register(
        "yellow_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.YELLOW, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8788834)
        )
    );
    public static final Block LIME_STAINED_GLASS_PANE = register(
        "lime_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.LIME, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8573784)
        )
    );
    public static final Block PINK_STAINED_GLASS_PANE = register(
        "pink_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.PINK, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8564597)
        )
    );
    public static final Block GRAY_STAINED_GLASS_PANE = register(
        "gray_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.GRAY, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_4080047)
        )
    );
    public static final Block LIGHT_GRAY_STAINED_GLASS_PANE = register(
        "light_gray_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.SILVER, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_3795950)
        )
    );
    public static final Block CYAN_STAINED_GLASS_PANE = register(
        "cyan_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.CYAN, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_9030347)
        )
    );
    public static final Block PURPLE_STAINED_GLASS_PANE = register(
        "purple_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.PURPLE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_8462378)
        )
    );
    public static final Block BLUE_STAINED_GLASS_PANE = register(
        "blue_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.BLUE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_2864047)
        )
    );
    public static final Block BROWN_STAINED_GLASS_PANE = register(
        "brown_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.BROWN, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_1116002)
        )
    );
    public static final Block GREEN_STAINED_GLASS_PANE = register(
        "green_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.GREEN, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_4038188)
        )
    );
    public static final Block RED_STAINED_GLASS_PANE = register(
        "red_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.RED, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_6797769)
        )
    );
    public static final Block BLACK_STAINED_GLASS_PANE = register(
        "black_stained_glass_pane",
        new StainedGlassPaneBlock(
            DyeColor.BLACK, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_2457863)
        )
    );
    public static final Block ACACIA_STAIRS = register(
        "acacia_stairs", new StairsBlock(ACACIA_PLANKS.defaultState(), Block.Properties.copy(ACACIA_PLANKS).m_1386278(BuiltInLootTables.f_0530789))
    );
    public static final Block DARK_OAK_STAIRS = register(
        "dark_oak_stairs", new StairsBlock(DARK_OAK_PLANKS.defaultState(), Block.Properties.copy(DARK_OAK_PLANKS).m_1386278(BuiltInLootTables.f_9303055))
    );
    public static final Block SLIME = register(
        "slime_block",
        new SlimeBlock(Block.Properties.of(Material.CLAY, MapColor.GRASS).slipperiness(0.8F).sounds(BlockSounds.SLIME).m_1386278(BuiltInLootTables.f_9826996))
    );
    public static final Block BARRIER = register("barrier", new BarrierBlock(Block.Properties.of(Material.f_7389537).strength(-1.0F, 3600000.8F)));
    public static final Block IRON_TRAPDOOR = register(
        "iron_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.IRON).strength(5.0F).sounds(BlockSounds.METAL).m_1386278(BuiltInLootTables.f_7624813))
    );
    public static final Block PRISMARINE = register(
        "prismarine", new Block(Block.Properties.of(Material.STONE, MapColor.CYAN).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_0235298))
    );
    public static final Block PRISMARINE_BRICKS = register(
        "prismarine_bricks", new Block(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_4160435))
    );
    public static final Block DARK_PRISMARINE = register(
        "dark_prismarine", new Block(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_8269030))
    );
    public static final Block PRISMARINE_STAIRS = register(
        "prismarine_stairs", new StairsBlock(PRISMARINE.defaultState(), Block.Properties.copy(PRISMARINE).m_1386278(BuiltInLootTables.f_8828637))
    );
    public static final Block PRISMARINE_BRICK_STAIRS = register(
        "prismarine_brick_stairs",
        new StairsBlock(PRISMARINE_BRICKS.defaultState(), Block.Properties.copy(PRISMARINE_BRICKS).m_1386278(BuiltInLootTables.f_4612032))
    );
    public static final Block DARK_PRISMARINE_STAIRS = register(
        "dark_prismarine_stairs",
        new StairsBlock(DARK_PRISMARINE.defaultState(), Block.Properties.copy(DARK_PRISMARINE).m_1386278(BuiltInLootTables.f_3876166))
    );
    public static final Block PRISMARINE_SLAB = register(
        "prismarine_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.CYAN).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_9969077))
    );
    public static final Block PRISMARINE_BRICK_SLAB = register(
        "prismarine_brick_slab",
        new SlabBlock(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_1051941))
    );
    public static final Block DARK_PRISMARINE_SLAB = register(
        "dark_prismarine_slab",
        new SlabBlock(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_8252067))
    );
    public static final Block SEA_LANTERN = register(
        "sea_lantern",
        new Block(
            Block.Properties.of(Material.GLASS, MapColor.QUARTZ).strength(0.3F).sounds(BlockSounds.GLASS).lightLevel(15).m_1386278(BuiltInLootTables.f_7829507)
        )
    );
    public static final Block HAY = register(
        "hay_block",
        new HayBlock(Block.Properties.of(Material.GRASS, MapColor.YELLOW).strength(0.5F).sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5018683))
    );
    public static final Block WHITE_CARPET = register(
        "white_carpet",
        new CarpetBlock(
            DyeColor.WHITE,
            Block.Properties.of(Material.CARPET, MapColor.WHITE).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3080399)
        )
    );
    public static final Block ORANGE_CARPET = register(
        "orange_carpet",
        new CarpetBlock(
            DyeColor.ORANGE,
            Block.Properties.of(Material.CARPET, MapColor.ORANGE).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_4717593)
        )
    );
    public static final Block MAGENTA_CARPET = register(
        "magenta_carpet",
        new CarpetBlock(
            DyeColor.MAGENTA,
            Block.Properties.of(Material.CARPET, MapColor.MAGENTA).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_8845753)
        )
    );
    public static final Block LIGHT_BLUE_CARPET = register(
        "light_blue_carpet",
        new CarpetBlock(
            DyeColor.LIGHT_BLUE,
            Block.Properties.of(Material.CARPET, MapColor.LIGHT_BLUE).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_2433801)
        )
    );
    public static final Block YELLOW_CARPET = register(
        "yellow_carpet",
        new CarpetBlock(
            DyeColor.YELLOW,
            Block.Properties.of(Material.CARPET, MapColor.YELLOW).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_8503475)
        )
    );
    public static final Block LIME_CARPET = register(
        "lime_carpet",
        new CarpetBlock(
            DyeColor.LIME, Block.Properties.of(Material.CARPET, MapColor.LIME).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_0189504)
        )
    );
    public static final Block PINK_CARPET = register(
        "pink_carpet",
        new CarpetBlock(
            DyeColor.PINK, Block.Properties.of(Material.CARPET, MapColor.PINK).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_5919853)
        )
    );
    public static final Block GRAY_CARPET = register(
        "gray_carpet",
        new CarpetBlock(
            DyeColor.GRAY, Block.Properties.of(Material.CARPET, MapColor.GRAY).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3207457)
        )
    );
    public static final Block LIGHT_GRAY_CARPET = register(
        "light_gray_carpet",
        new CarpetBlock(
            DyeColor.SILVER,
            Block.Properties.of(Material.CARPET, MapColor.LIGHT_GRAY).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_5041484)
        )
    );
    public static final Block CYAN_CARPET = register(
        "cyan_carpet",
        new CarpetBlock(
            DyeColor.CYAN, Block.Properties.of(Material.CARPET, MapColor.CYAN).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_6169668)
        )
    );
    public static final Block PURPLE_CARPET = register(
        "purple_carpet",
        new CarpetBlock(
            DyeColor.PURPLE,
            Block.Properties.of(Material.CARPET, MapColor.PURPLE).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_5084610)
        )
    );
    public static final Block BLUE_CARPET = register(
        "blue_carpet",
        new CarpetBlock(
            DyeColor.BLUE, Block.Properties.of(Material.CARPET, MapColor.BLUE).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3804065)
        )
    );
    public static final Block BROWN_CARPET = register(
        "brown_carpet",
        new CarpetBlock(
            DyeColor.BROWN,
            Block.Properties.of(Material.CARPET, MapColor.BROWN).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_4992121)
        )
    );
    public static final Block GREEN_CARPET = register(
        "green_carpet",
        new CarpetBlock(
            DyeColor.GREEN,
            Block.Properties.of(Material.CARPET, MapColor.GREEN).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_9467811)
        )
    );
    public static final Block RED_CARPET = register(
        "red_carpet",
        new CarpetBlock(
            DyeColor.RED, Block.Properties.of(Material.CARPET, MapColor.RED).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_3214436)
        )
    );
    public static final Block BLACK_CARPET = register(
        "black_carpet",
        new CarpetBlock(
            DyeColor.BLACK,
            Block.Properties.of(Material.CARPET, MapColor.BLACK).strength(0.1F).sounds(BlockSounds.CLOTH).m_1386278(BuiltInLootTables.f_1023184)
        )
    );
    public static final Block HARDENED_CLAY = register(
        "terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(1.25F, 4.2F).m_1386278(BuiltInLootTables.f_7027190))
    );
    public static final Block COAL_BLOCK = register(
        "coal_block", new Block(Block.Properties.of(Material.STONE, MapColor.BLACK).strength(5.0F, 6.0F).m_1386278(BuiltInLootTables.f_9976819))
    );
    public static final Block PACKED_ICE = register(
        "packed_ice",
        new Block(Block.Properties.of(Material.PACKED_ICE).slipperiness(0.98F).strength(0.5F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_3399318))
    );
    public static final Block SUNFLOWER = register(
        "sunflower",
        new TallFlowerBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5116377)
        )
    );
    public static final Block LILAC = register(
        "lilac",
        new TallFlowerBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_0328906)
        )
    );
    public static final Block ROSE_BUSH = register(
        "rose_bush",
        new TallFlowerBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_5920950)
        )
    );
    public static final Block PEONY = register(
        "peony",
        new TallFlowerBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_1304282)
        )
    );
    public static final Block TALL_GRASS = register(
        "tall_grass",
        new BushBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_7478476)
        )
    );
    public static final Block LARGE_FERN = register(
        "large_fern",
        new BushBlock(
            Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_4590375)
        )
    );
    public static final Block WHITE_BANNER = register(
        "white_banner",
        new StandingBannerBlock(
            DyeColor.WHITE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2550336)
        )
    );
    public static final Block ORANGE_BANNER = register(
        "orange_banner",
        new StandingBannerBlock(
            DyeColor.ORANGE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2786926)
        )
    );
    public static final Block MAGENTA_BANNER = register(
        "magenta_banner",
        new StandingBannerBlock(
            DyeColor.MAGENTA, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2907608)
        )
    );
    public static final Block LIGHT_BLUE_BANNER = register(
        "light_blue_banner",
        new StandingBannerBlock(
            DyeColor.LIGHT_BLUE,
            Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6639479)
        )
    );
    public static final Block YELLOW_BANNER = register(
        "yellow_banner",
        new StandingBannerBlock(
            DyeColor.YELLOW, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1704389)
        )
    );
    public static final Block LIME_BANNER = register(
        "lime_banner",
        new StandingBannerBlock(
            DyeColor.LIME, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8015022)
        )
    );
    public static final Block PINK_BANNER = register(
        "pink_banner",
        new StandingBannerBlock(
            DyeColor.PINK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6465176)
        )
    );
    public static final Block GRAY_BANNER = register(
        "gray_banner",
        new StandingBannerBlock(
            DyeColor.GRAY, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1510768)
        )
    );
    public static final Block LIGHT_GRAY_BANNER = register(
        "light_gray_banner",
        new StandingBannerBlock(
            DyeColor.SILVER, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7136162)
        )
    );
    public static final Block CYAN_BANNER = register(
        "cyan_banner",
        new StandingBannerBlock(
            DyeColor.CYAN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0883906)
        )
    );
    public static final Block PURPLE_BANNER = register(
        "purple_banner",
        new StandingBannerBlock(
            DyeColor.PURPLE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0153136)
        )
    );
    public static final Block BLUE_BANNER = register(
        "blue_banner",
        new StandingBannerBlock(
            DyeColor.BLUE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3953690)
        )
    );
    public static final Block BROWN_BANNER = register(
        "brown_banner",
        new StandingBannerBlock(
            DyeColor.BROWN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2074573)
        )
    );
    public static final Block GREEN_BANNER = register(
        "green_banner",
        new StandingBannerBlock(
            DyeColor.GREEN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2797439)
        )
    );
    public static final Block RED_BANNER = register(
        "red_banner",
        new StandingBannerBlock(
            DyeColor.RED, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6136183)
        )
    );
    public static final Block BLACK_BANNER = register(
        "black_banner",
        new StandingBannerBlock(
            DyeColor.BLACK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9622812)
        )
    );
    public static final Block WHITE_WALL_BANNER = register(
        "white_wall_banner",
        new WallBannerBlock(
            DyeColor.WHITE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2550336)
        )
    );
    public static final Block ORANGE_WALL_BANNER = register(
        "orange_wall_banner",
        new WallBannerBlock(
            DyeColor.ORANGE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2786926)
        )
    );
    public static final Block MAGENTA_WALL_BANNER = register(
        "magenta_wall_banner",
        new WallBannerBlock(
            DyeColor.MAGENTA, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2907608)
        )
    );
    public static final Block LIGHT_BLUE_WALL_BANNER = register(
        "light_blue_wall_banner",
        new WallBannerBlock(
            DyeColor.LIGHT_BLUE,
            Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6639479)
        )
    );
    public static final Block YELLOW_WALL_BANNER = register(
        "yellow_wall_banner",
        new WallBannerBlock(
            DyeColor.YELLOW, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1704389)
        )
    );
    public static final Block LIME_WALL_BANNER = register(
        "lime_wall_banner",
        new WallBannerBlock(
            DyeColor.LIME, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8015022)
        )
    );
    public static final Block PINK_WALL_BANNER = register(
        "pink_wall_banner",
        new WallBannerBlock(
            DyeColor.PINK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6465176)
        )
    );
    public static final Block GRAY_WALL_BANNER = register(
        "gray_wall_banner",
        new WallBannerBlock(
            DyeColor.GRAY, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1510768)
        )
    );
    public static final Block LIGHT_GRAY_WALL_BANNER = register(
        "light_gray_wall_banner",
        new WallBannerBlock(
            DyeColor.SILVER, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7136162)
        )
    );
    public static final Block CYAN_WALL_BANNER = register(
        "cyan_wall_banner",
        new WallBannerBlock(
            DyeColor.CYAN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0883906)
        )
    );
    public static final Block PURPLE_WALL_BANNER = register(
        "purple_wall_banner",
        new WallBannerBlock(
            DyeColor.PURPLE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0153136)
        )
    );
    public static final Block BLUE_WALL_BANNER = register(
        "blue_wall_banner",
        new WallBannerBlock(
            DyeColor.BLUE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3953690)
        )
    );
    public static final Block BROWN_WALL_BANNER = register(
        "brown_wall_banner",
        new WallBannerBlock(
            DyeColor.BROWN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2074573)
        )
    );
    public static final Block GREEN_WALL_BANNER = register(
        "green_wall_banner",
        new WallBannerBlock(
            DyeColor.GREEN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2797439)
        )
    );
    public static final Block RED_WALL_BANNER = register(
        "red_wall_banner",
        new WallBannerBlock(
            DyeColor.RED, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6136183)
        )
    );
    public static final Block BLACK_WALL_BANNER = register(
        "black_wall_banner",
        new WallBannerBlock(
            DyeColor.BLACK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9622812)
        )
    );
    public static final Block RED_SANDSTONE = register(
        "red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(0.8F).m_1386278(BuiltInLootTables.f_1455988))
    );
    public static final Block CHISELED_RED_SANDSTONE = register(
        "chiseled_red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(0.8F).m_1386278(BuiltInLootTables.f_4725187))
    );
    public static final Block CUT_RED_SANDSTONE = register(
        "cut_red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(0.8F).m_1386278(BuiltInLootTables.f_2114595))
    );
    public static final Block RED_SANDSTONE_STAIRS = register(
        "red_sandstone_stairs", new StairsBlock(RED_SANDSTONE.defaultState(), Block.Properties.copy(RED_SANDSTONE).m_1386278(BuiltInLootTables.f_2252583))
    );
    public static final Block OAK_SLAB = register(
        "oak_slab",
        new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8409569))
    );
    public static final Block SPRUCE_SLAB = register(
        "spruce_slab",
        new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0694682))
    );
    public static final Block BIRCH_SLAB = register(
        "birch_slab",
        new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4479036))
    );
    public static final Block JUNGLE_SLAB = register(
        "jungle_slab",
        new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7758517))
    );
    public static final Block ACACIA_SLAB = register(
        "acacia_slab",
        new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3177409))
    );
    public static final Block DARK_OAK_SLAB = register(
        "dark_oak_slab",
        new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2121065))
    );
    public static final Block STONE_SLAB = register(
        "stone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_9967033))
    );
    public static final Block SMOOTH_STONE_SLAB = register(
        "smooth_stone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_4553993))
    );
    public static final Block SANDSTONE_SLAB = register(
        "sandstone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.SAND).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_2084959))
    );
    public static final Block PETRIFIED_OAK_SLAB = register(
        "petrified_oak_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.WOOD).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_2786355))
    );
    public static final Block COBBLESTONE_SLAB = register(
        "cobblestone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_4623512))
    );
    public static final Block BRICK_SLAB = register(
        "brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.RED).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_5284673))
    );
    public static final Block STONE_BRICK_SLAB = register(
        "stone_brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_9461924))
    );
    public static final Block NETHER_BRICK_SLAB = register(
        "nether_brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_6875543))
    );
    public static final Block QUARTZ_SLAB = register(
        "quartz_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_3535680))
    );
    public static final Block RED_SANDSTONE_SLAB = register(
        "red_sandstone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_1278071))
    );
    public static final Block PURPUR_SLAB = register(
        "purpur_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_6294560))
    );
    public static final Block SMOOTH_STONE = register(
        "smooth_stone", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_7956863))
    );
    public static final Block SMOOTH_SANDSTONE = register(
        "smooth_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_2944736))
    );
    public static final Block SMOOTH_QUARTZ = register(
        "smooth_quartz", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_1143008))
    );
    public static final Block SMOOTH_RED_SANDSTONE = register(
        "smooth_red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_9901475))
    );
    public static final Block SPRUCE_FENCE_GATE = register(
        "spruce_fence_gate",
        new FenceGateBlock(
            Block.Properties.of(Material.WOOD, SPRUCE_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1193588)
        )
    );
    public static final Block BIRCH_FENCE_GATE = register(
        "birch_fence_gate",
        new FenceGateBlock(
            Block.Properties.of(Material.WOOD, BIRCH_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4712121)
        )
    );
    public static final Block JUNGLE_FENCE_GATE = register(
        "jungle_fence_gate",
        new FenceGateBlock(
            Block.Properties.of(Material.WOOD, JUNGLE_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2384285)
        )
    );
    public static final Block ACACIA_FENCE_GATE = register(
        "acacia_fence_gate",
        new FenceGateBlock(
            Block.Properties.of(Material.WOOD, ACACIA_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_3040676)
        )
    );
    public static final Block DARK_OAK_FENCE_GATE = register(
        "dark_oak_fence_gate",
        new FenceGateBlock(
            Block.Properties.of(Material.WOOD, DARK_OAK_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8403530)
        )
    );
    public static final Block SPRUCE_FENCE = register(
        "spruce_fence",
        new FenceBlock(
            Block.Properties.of(Material.WOOD, SPRUCE_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_2085234)
        )
    );
    public static final Block BIRCH_FENCE = register(
        "birch_fence",
        new FenceBlock(
            Block.Properties.of(Material.WOOD, BIRCH_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6030165)
        )
    );
    public static final Block JUNGLE_FENCE = register(
        "jungle_fence",
        new FenceBlock(
            Block.Properties.of(Material.WOOD, JUNGLE_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4191203)
        )
    );
    public static final Block ACACIA_FENCE = register(
        "acacia_fence",
        new FenceBlock(
            Block.Properties.of(Material.WOOD, ACACIA_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7035751)
        )
    );
    public static final Block DARK_OAK_FENCE = register(
        "dark_oak_fence",
        new FenceBlock(
            Block.Properties.of(Material.WOOD, DARK_OAK_PLANKS.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_1155742)
        )
    );
    public static final Block SPRUCE_DOOR = register(
        "spruce_door",
        new DoorBlock(Block.Properties.of(Material.WOOD, SPRUCE_PLANKS.mapColor).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8811104))
    );
    public static final Block BIRCH_DOOR = register(
        "birch_door",
        new DoorBlock(Block.Properties.of(Material.WOOD, BIRCH_PLANKS.mapColor).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_7236023))
    );
    public static final Block JUNGLE_DOOR = register(
        "jungle_door",
        new DoorBlock(Block.Properties.of(Material.WOOD, JUNGLE_PLANKS.mapColor).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6101761))
    );
    public static final Block ACACIA_DOOR = register(
        "acacia_door",
        new DoorBlock(Block.Properties.of(Material.WOOD, ACACIA_PLANKS.mapColor).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_8766989))
    );
    public static final Block DARK_OAK_DOOR = register(
        "dark_oak_door",
        new DoorBlock(
            Block.Properties.of(Material.WOOD, DARK_OAK_PLANKS.mapColor).strength(3.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9514722)
        )
    );
    public static final Block END_ROD = register(
        "end_rod",
        new EndRodBlock(Block.Properties.of(Material.DECORATION).instabreak().lightLevel(14).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_0815207))
    );
    public static final Block CHORUS_PLANT = register(
        "chorus_plant",
        new ChorusPlantBlock(
            Block.Properties.of(Material.PLANT, MapColor.PURPLE).strength(0.4F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4485515)
        )
    );
    public static final Block CHORUS_FLOWER = register(
        "chorus_flower",
        new ChorusFlowerBlock(
            (ChorusPlantBlock)CHORUS_PLANT,
            Block.Properties.of(Material.PLANT, MapColor.PURPLE).ticksRandomly().strength(0.4F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4356225)
        )
    );
    public static final Block PURPUR_BLOCK = register(
        "purpur_block", new Block(Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_9008344))
    );
    public static final Block PURPUR_PILLAR = register(
        "purpur_pillar", new AxisBlock(Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_2297215))
    );
    public static final Block PURPUR_STAIRS = register(
        "purpur_stairs", new StairsBlock(PURPUR_BLOCK.defaultState(), Block.Properties.copy(PURPUR_BLOCK).m_1386278(BuiltInLootTables.f_6198071))
    );
    public static final Block END_BRICKS = register(
        "end_stone_bricks", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F).m_1386278(BuiltInLootTables.f_8790697))
    );
    public static final Block BEETROOTS = register(
        "beetroots",
        new BeetrootsBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_2307605)
        )
    );
    public static final Block GRASS_PATH = register(
        "grass_path", new GrassPathBlock(Block.Properties.of(Material.DIRT).strength(0.65F).sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_8020426))
    );
    public static final Block END_GATEWAY = register(
        "end_gateway", new EndGatewayBlock(Block.Properties.of(Material.PORTAL, MapColor.BLACK).noCollision().lightLevel(15).strength(-1.0F, 3600000.0F))
    );
    public static final Block REPEATING_COMMAND_BLOCK = register(
        "repeating_command_block", new CommandBlock(Block.Properties.of(Material.IRON, MapColor.PURPLE).strength(-1.0F, 3600000.0F))
    );
    public static final Block CHAIN_COMMAND_BLOCK = register(
        "chain_command_block", new CommandBlock(Block.Properties.of(Material.IRON, MapColor.GREEN).strength(-1.0F, 3600000.0F))
    );
    public static final Block FROSTED_ICE = register(
        "frosted_ice",
        new FrostedIceBlock(
            Block.Properties.of(Material.ICE)
                .slipperiness(0.98F)
                .ticksRandomly()
                .strength(0.5F)
                .sounds(BlockSounds.GLASS)
                .m_1386278(BuiltInLootTables.f_1353476)
        )
    );
    public static final Block MAGMA = register(
        "magma_block",
        new MagmaBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).lightLevel(3).ticksRandomly().strength(0.5F).m_1386278(BuiltInLootTables.f_5493949))
    );
    public static final Block NETHER_WART_BLOCK = register(
        "nether_wart_block",
        new Block(Block.Properties.of(Material.GRASS, MapColor.RED).strength(1.0F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5533891))
    );
    public static final Block RED_NETHER_BRICK = register(
        "red_nether_bricks", new Block(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F).m_1386278(BuiltInLootTables.f_3995402))
    );
    public static final Block BONE_BLOCK = register(
        "bone_block", new AxisBlock(Block.Properties.of(Material.STONE, MapColor.SAND).strength(2.0F).m_1386278(BuiltInLootTables.f_7875463))
    );
    public static final Block STRUCTURE_VOID = register("structure_void", new StructureVoidBlock(Block.Properties.of(Material.STRUCTURE_VOID).noCollision()));
    public static final Block OBSERVER = register(
        "observer", new ObserverBlock(Block.Properties.of(Material.STONE).strength(3.0F).m_1386278(BuiltInLootTables.f_9184673))
    );
    public static final Block SHULKER_BOX = register(
        "shulker_box",
        new ShulkerBoxBlock(null, Block.Properties.of(Material.STONE, MapColor.PURPLE).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_7211631))
    );
    public static final Block WHITE_SHULKER_BOX = register(
        "white_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.WHITE, Block.Properties.of(Material.STONE, MapColor.WHITE).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_7133979)
        )
    );
    public static final Block ORANGE_SHULKER_BOX = register(
        "orange_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.ORANGE, Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_6957140)
        )
    );
    public static final Block MAGENTA_SHULKER_BOX = register(
        "magenta_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.MAGENTA, Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_8731682)
        )
    );
    public static final Block LIGHT_BLUE_SHULKER_BOX = register(
        "light_blue_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.LIGHT_BLUE, Block.Properties.of(Material.STONE, MapColor.LIGHT_BLUE).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_0909236)
        )
    );
    public static final Block YELLOW_SHULKER_BOX = register(
        "yellow_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.YELLOW, Block.Properties.of(Material.STONE, MapColor.YELLOW).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_8668153)
        )
    );
    public static final Block LIME_SHULKER_BOX = register(
        "lime_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.LIME, Block.Properties.of(Material.STONE, MapColor.LIME).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_3330427)
        )
    );
    public static final Block PINK_SHULKER_BOX = register(
        "pink_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.PINK, Block.Properties.of(Material.STONE, MapColor.PINK).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_3326487)
        )
    );
    public static final Block GRAY_SHULKER_BOX = register(
        "gray_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.GRAY, Block.Properties.of(Material.STONE, MapColor.GRAY).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_0331140)
        )
    );
    public static final Block SILVER_SHULKER_BOX = register(
        "light_gray_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.SILVER, Block.Properties.of(Material.STONE, MapColor.LIGHT_GRAY).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_2546705)
        )
    );
    public static final Block CYAN_SHULKER_BOX = register(
        "cyan_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.CYAN, Block.Properties.of(Material.STONE, MapColor.CYAN).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_4779115)
        )
    );
    public static final Block PURPLE_SHULKER_BOX = register(
        "purple_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.PURPLE,
            Block.Properties.of(Material.STONE, MapColor.PURPLE_TERRACOTTA).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_4136982)
        )
    );
    public static final Block BLUE_SHULKER_BOX = register(
        "blue_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.BLUE, Block.Properties.of(Material.STONE, MapColor.BLUE).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_6836789)
        )
    );
    public static final Block BROWN_SHULKER_BOX = register(
        "brown_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.BROWN, Block.Properties.of(Material.STONE, MapColor.BROWN).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_1773500)
        )
    );
    public static final Block GREEN_SHULKER_BOX = register(
        "green_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.GREEN, Block.Properties.of(Material.STONE, MapColor.GREEN).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_0479408)
        )
    );
    public static final Block RED_SHULKER_BOX = register(
        "red_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.RED, Block.Properties.of(Material.STONE, MapColor.RED).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_7710496)
        )
    );
    public static final Block BLACK_SHULKER_BOX = register(
        "black_shulker_box",
        new ShulkerBoxBlock(
            DyeColor.BLACK, Block.Properties.of(Material.STONE, MapColor.BLACK).strength(2.0F).dynamicShape().m_1386278(BuiltInLootTables.f_3712817)
        )
    );
    public static final Block WHITE_GLAZED_TERRACOTTA = register(
        "white_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.WHITE).strength(1.4F).m_1386278(BuiltInLootTables.f_5524288))
    );
    public static final Block ORANGE_GLAZED_TERRACOTTA = register(
        "orange_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.ORANGE).strength(1.4F).m_1386278(BuiltInLootTables.f_4900486))
    );
    public static final Block MAGENTA_GLAZED_TERRACOTTA = register(
        "magenta_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.MAGENTA).strength(1.4F).m_1386278(BuiltInLootTables.f_6877969))
    );
    public static final Block LIGHT_BLUE_GLAZED_TERRACOTTA = register(
        "light_blue_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.LIGHT_BLUE).strength(1.4F).m_1386278(BuiltInLootTables.f_7286440))
    );
    public static final Block YELLOW_GLAZED_TERRACOTTA = register(
        "yellow_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.YELLOW).strength(1.4F).m_1386278(BuiltInLootTables.f_9903961))
    );
    public static final Block LIME_GLAZED_TERRACOTTA = register(
        "lime_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.LIME).strength(1.4F).m_1386278(BuiltInLootTables.f_4097503))
    );
    public static final Block PINK_GLAZED_TERRACOTTA = register(
        "pink_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.PINK).strength(1.4F).m_1386278(BuiltInLootTables.f_1999527))
    );
    public static final Block GRAY_GLAZED_TERRACOTTA = register(
        "gray_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.GRAY).strength(1.4F).m_1386278(BuiltInLootTables.f_1334358))
    );
    public static final Block SILVER_GLAZED_TERRACOTTA = register(
        "light_gray_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.SILVER).strength(1.4F).m_1386278(BuiltInLootTables.f_1379933))
    );
    public static final Block CYAN_GLAZED_TERRACOTTA = register(
        "cyan_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.CYAN).strength(1.4F).m_1386278(BuiltInLootTables.f_4494116))
    );
    public static final Block PURPLE_GLAZED_TERRACOTTA = register(
        "purple_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.PURPLE).strength(1.4F).m_1386278(BuiltInLootTables.f_9764768))
    );
    public static final Block BLUE_GLAZED_TERRACOTTA = register(
        "blue_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.BLUE).strength(1.4F).m_1386278(BuiltInLootTables.f_1386650))
    );
    public static final Block BROWN_GLAZED_TERRACOTTA = register(
        "brown_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.BROWN).strength(1.4F).m_1386278(BuiltInLootTables.f_2626417))
    );
    public static final Block GREEN_GLAZED_TERRACOTTA = register(
        "green_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.GREEN).strength(1.4F).m_1386278(BuiltInLootTables.f_2757825))
    );
    public static final Block RED_GLAZED_TERRACOTTA = register(
        "red_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.RED).strength(1.4F).m_1386278(BuiltInLootTables.f_9722798))
    );
    public static final Block BLACK_GLAZED_TERRACOTTA = register(
        "black_glazed_terracotta",
        new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.BLACK).strength(1.4F).m_1386278(BuiltInLootTables.f_7977363))
    );
    public static final Block WHITE_CONCRETE = register(
        "white_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.WHITE).strength(1.8F).m_1386278(BuiltInLootTables.f_4170612))
    );
    public static final Block ORANGE_CONCRETE = register(
        "orange_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.ORANGE).strength(1.8F).m_1386278(BuiltInLootTables.f_8249467))
    );
    public static final Block MAGENTA_CONCRETE = register(
        "magenta_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.MAGENTA).strength(1.8F).m_1386278(BuiltInLootTables.f_9255574))
    );
    public static final Block LIGHT_BLUE_CONCRETE = register(
        "light_blue_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.LIGHT_BLUE).strength(1.8F).m_1386278(BuiltInLootTables.f_3775251))
    );
    public static final Block YELLOW_CONCRETE = register(
        "yellow_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.YELLOW).strength(1.8F).m_1386278(BuiltInLootTables.f_6162584))
    );
    public static final Block LIME_CONCRETE = register(
        "lime_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.LIME).strength(1.8F).m_1386278(BuiltInLootTables.f_2008076))
    );
    public static final Block PINK_CONCRETE = register(
        "pink_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.PINK).strength(1.8F).m_1386278(BuiltInLootTables.f_3920862))
    );
    public static final Block GRAY_CONCRETE = register(
        "gray_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.GRAY).strength(1.8F).m_1386278(BuiltInLootTables.f_3984765))
    );
    public static final Block LIGHT_GRAY_CONCRETE = register(
        "light_gray_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.SILVER).strength(1.8F).m_1386278(BuiltInLootTables.f_1904089))
    );
    public static final Block CYAN_CONCRETE = register(
        "cyan_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.CYAN).strength(1.8F).m_1386278(BuiltInLootTables.f_2433559))
    );
    public static final Block PURPLE_CONCRETE = register(
        "purple_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.PURPLE).strength(1.8F).m_1386278(BuiltInLootTables.f_9554234))
    );
    public static final Block BLUE_CONCRETE = register(
        "blue_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.BLUE).strength(1.8F).m_1386278(BuiltInLootTables.f_7142549))
    );
    public static final Block BROWN_CONCRETE = register(
        "brown_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.BROWN).strength(1.8F).m_1386278(BuiltInLootTables.f_1380272))
    );
    public static final Block GREEN_CONCRETE = register(
        "green_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.GREEN).strength(1.8F).m_1386278(BuiltInLootTables.f_4284523))
    );
    public static final Block RED_CONCRETE = register(
        "red_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.RED).strength(1.8F).m_1386278(BuiltInLootTables.f_9027043))
    );
    public static final Block BLACK_CONCRETE = register(
        "black_concrete", new Block(Block.Properties.of(Material.STONE, DyeColor.BLACK).strength(1.8F).m_1386278(BuiltInLootTables.f_9932056))
    );
    public static final Block WHITE_CONCRETE_POWDER = register(
        "white_concrete_powder",
        new ConcretePowderBlock(
            WHITE_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.WHITE).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_0531270)
        )
    );
    public static final Block ORANGE_CONCRETE_POWDER = register(
        "orange_concrete_powder",
        new ConcretePowderBlock(
            ORANGE_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.ORANGE).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_3655874)
        )
    );
    public static final Block MAGENTA_CONCRETE_POWDER = register(
        "magenta_concrete_powder",
        new ConcretePowderBlock(
            MAGENTA_CONCRETE,
            Block.Properties.of(Material.SAND, DyeColor.MAGENTA).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_4526935)
        )
    );
    public static final Block LIGHT_BLUE_CONCRETE_POWDER = register(
        "light_blue_concrete_powder",
        new ConcretePowderBlock(
            LIGHT_BLUE_CONCRETE,
            Block.Properties.of(Material.SAND, DyeColor.LIGHT_BLUE).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_5856877)
        )
    );
    public static final Block YELLOW_CONCRETE_POWDER = register(
        "yellow_concrete_powder",
        new ConcretePowderBlock(
            YELLOW_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.YELLOW).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_0979162)
        )
    );
    public static final Block LIME_CONCRETE_POWDER = register(
        "lime_concrete_powder",
        new ConcretePowderBlock(
            LIME_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.LIME).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_9030757)
        )
    );
    public static final Block PINK_CONCRETE_POWDER = register(
        "pink_concrete_powder",
        new ConcretePowderBlock(
            PINK_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.PINK).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_7853512)
        )
    );
    public static final Block GRAY_CONCRETE_POWDER = register(
        "gray_concrete_powder",
        new ConcretePowderBlock(
            GRAY_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.GRAY).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_2585104)
        )
    );
    public static final Block LIGHT_GRAY_CONCRETE_POWDER = register(
        "light_gray_concrete_powder",
        new ConcretePowderBlock(
            LIGHT_GRAY_CONCRETE,
            Block.Properties.of(Material.SAND, DyeColor.SILVER).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_3565185)
        )
    );
    public static final Block CYAN_CONCRETE_POWDER = register(
        "cyan_concrete_powder",
        new ConcretePowderBlock(
            CYAN_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.CYAN).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_1438150)
        )
    );
    public static final Block PURPLE_CONCRETE_POWDER = register(
        "purple_concrete_powder",
        new ConcretePowderBlock(
            PURPLE_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.PURPLE).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_3873786)
        )
    );
    public static final Block BLUE_CONCRETE_POWDER = register(
        "blue_concrete_powder",
        new ConcretePowderBlock(
            BLUE_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.BLUE).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_7045065)
        )
    );
    public static final Block BROWN_CONCRETE_POWDER = register(
        "brown_concrete_powder",
        new ConcretePowderBlock(
            BROWN_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.BROWN).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_4504569)
        )
    );
    public static final Block GREEN_CONCRETE_POWDER = register(
        "green_concrete_powder",
        new ConcretePowderBlock(
            GREEN_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.GREEN).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_7622964)
        )
    );
    public static final Block RED_CONCRETE_POWDER = register(
        "red_concrete_powder",
        new ConcretePowderBlock(
            RED_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.RED).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_5288878)
        )
    );
    public static final Block BLACK_CONCRETE_POWDER = register(
        "black_concrete_powder",
        new ConcretePowderBlock(
            BLACK_CONCRETE, Block.Properties.of(Material.SAND, DyeColor.BLACK).strength(0.5F).sounds(BlockSounds.SAND).m_1386278(BuiltInLootTables.f_3582515)
        )
    );
    public static final Block KELP = register(
        "kelp",
        new KelpBlock(
            Block.Properties.of(Material.WATER_PLANT)
                .noCollision()
                .ticksRandomly()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_5307550)
        )
    );
    public static final Block KELP_PLANT = register(
        "kelp_plant",
        new KelpPlantBlock(
            (KelpBlock)KELP,
            Block.Properties.of(Material.WATER_PLANT).noCollision().instabreak().sounds(BlockSounds.WET_GRASS).m_1386278(BuiltInLootTables.f_9956832)
        )
    );
    public static final Block DRIED_KELP_BLOCK = register(
        "dried_kelp_block",
        new Block(Block.Properties.of(Material.GRASS, MapColor.BROWN).strength(0.5F, 2.5F).sounds(BlockSounds.GRASS).m_1386278(BuiltInLootTables.f_2720227))
    );
    public static final Block TURTLE_EGG = register(
        "turtle_egg",
        new TurtleEggBlock(
            Block.Properties.of(Material.EGG, MapColor.LIGHT_GRAY)
                .strength(0.5F)
                .sounds(BlockSounds.METAL)
                .ticksRandomly()
                .m_1386278(BuiltInLootTables.f_2723996)
        )
    );
    public static final Block DEAD_TUBE_CORAL_BLOCK = register(
        "dead_tube_coral_block", new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_6193841))
    );
    public static final Block DEAD_BRAIN_CORAL_BLOCK = register(
        "dead_brain_coral_block", new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_8378521))
    );
    public static final Block DEAD_BUBBLE_CORAL_BLOCK = register(
        "dead_bubble_coral_block", new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_4267839))
    );
    public static final Block DEAD_FIRE_CORAL_BLOCK = register(
        "dead_fire_coral_block", new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_6461300))
    );
    public static final Block DEAD_HORN_CORAL_BLOCK = register(
        "dead_horn_coral_block", new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F).m_1386278(BuiltInLootTables.f_9328737))
    );
    public static final Block TUBE_CORAL_BLOCK = register(
        "tube_coral_block",
        new CoralBlock(
            DEAD_TUBE_CORAL_BLOCK,
            Block.Properties.of(Material.STONE, MapColor.BLUE).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL).m_1386278(BuiltInLootTables.f_3261775)
        )
    );
    public static final Block BRAIN_CORAL_BLOCK = register(
        "brain_coral_block",
        new CoralBlock(
            DEAD_BRAIN_CORAL_BLOCK,
            Block.Properties.of(Material.STONE, MapColor.PINK).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL).m_1386278(BuiltInLootTables.f_5889887)
        )
    );
    public static final Block BUBBLE_CORAL_BLOCK = register(
        "bubble_coral_block",
        new CoralBlock(
            DEAD_BUBBLE_CORAL_BLOCK,
            Block.Properties.of(Material.STONE, MapColor.PURPLE).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL).m_1386278(BuiltInLootTables.f_9293551)
        )
    );
    public static final Block FIRE_CORAL_BLOCK = register(
        "fire_coral_block",
        new CoralBlock(
            DEAD_FIRE_CORAL_BLOCK,
            Block.Properties.of(Material.STONE, MapColor.RED).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL).m_1386278(BuiltInLootTables.f_9507038)
        )
    );
    public static final Block HORN_CORAL_BLOCK = register(
        "horn_coral_block",
        new CoralBlock(
            DEAD_HORN_CORAL_BLOCK,
            Block.Properties.of(Material.STONE, MapColor.YELLOW).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL).m_1386278(BuiltInLootTables.f_4142355)
        )
    );
    public static final Block DEAD_TUBE_CORAL = register(
        "dead_tube_coral",
        new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_0530543))
    );
    public static final Block DEAD_BRAIN_CORAL = register(
        "dead_brain_coral",
        new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_1263086))
    );
    public static final Block DEAD_BUBBLE_CORAL = register(
        "dead_bubble_coral",
        new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_4652660))
    );
    public static final Block DEAD_FIRE_CORAL = register(
        "dead_fire_coral",
        new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_4704472))
    );
    public static final Block DEAD_HORN_CORAL = register(
        "dead_horn_coral",
        new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_1480775))
    );
    public static final Block TUBE_CORAL = register(
        "tube_coral",
        new CoralPlantBlock(
            DEAD_TUBE_CORAL,
            Block.Properties.of(Material.WATER_PLANT, MapColor.BLUE)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_2637304)
        )
    );
    public static final Block BRAIN_CORAL = register(
        "brain_coral",
        new CoralPlantBlock(
            DEAD_BRAIN_CORAL,
            Block.Properties.of(Material.WATER_PLANT, MapColor.PINK)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_2382190)
        )
    );
    public static final Block BUBBLE_CORAL = register(
        "bubble_coral",
        new CoralPlantBlock(
            DEAD_BUBBLE_CORAL,
            Block.Properties.of(Material.WATER_PLANT, MapColor.PURPLE)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_0444715)
        )
    );
    public static final Block FIRE_CORAL = register(
        "fire_coral",
        new CoralPlantBlock(
            DEAD_FIRE_CORAL,
            Block.Properties.of(Material.WATER_PLANT, MapColor.RED)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_0945677)
        )
    );
    public static final Block HORN_CORAL = register(
        "horn_coral",
        new CoralPlantBlock(
            DEAD_HORN_CORAL,
            Block.Properties.of(Material.WATER_PLANT, MapColor.YELLOW)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_2738253)
        )
    );
    public static final Block DEAD_TUBE_CORAL_WALL_FAN = register(
        "dead_tube_coral_wall_fan",
        new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_1906670))
    );
    public static final Block DEAD_BRAIN_CORAL_WALL_FAN = register(
        "dead_brain_coral_wall_fan",
        new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_6803823))
    );
    public static final Block DEAD_BUBBLE_CORAL_WALL_FAN = register(
        "dead_bubble_coral_wall_fan",
        new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_2922310))
    );
    public static final Block DEAD_FIRE_CORAL_WALL_FAN = register(
        "dead_fire_coral_wall_fan",
        new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_8319954))
    );
    public static final Block DEAD_HORN_CORAL_WALL_FAN = register(
        "dead_horn_coral_wall_fan",
        new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_4155470))
    );
    public static final Block TUBE_CORAL_WALL_FAN = register(
        "tube_coral_wall_fan",
        new CoralWallFanBlock(
            DEAD_TUBE_CORAL_WALL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.BLUE)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_5277545)
        )
    );
    public static final Block BRAIN_CORAL_WALL_FAN = register(
        "brain_coral_wall_fan",
        new CoralWallFanBlock(
            DEAD_BRAIN_CORAL_WALL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.PINK)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_5002604)
        )
    );
    public static final Block BUBBLE_CORAL_WALL_FAN = register(
        "bubble_coral_wall_fan",
        new CoralWallFanBlock(
            DEAD_BUBBLE_CORAL_WALL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.PURPLE)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_6546538)
        )
    );
    public static final Block FIRE_CORAL_WALL_FAN = register(
        "fire_coral_wall_fan",
        new CoralWallFanBlock(
            DEAD_FIRE_CORAL_WALL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.RED)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_2181322)
        )
    );
    public static final Block HORN_CORAL_WALL_FAN = register(
        "horn_coral_wall_fan",
        new CoralWallFanBlock(
            DEAD_HORN_CORAL_WALL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.YELLOW)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_4985858)
        )
    );
    public static final Block DEAD_TUBE_CORAL_FAN = register(
        "dead_tube_coral_fan",
        new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_1906670))
    );
    public static final Block DEAD_BRAIN_CORAL_FAN = register(
        "dead_brain_coral_fan",
        new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_6803823))
    );
    public static final Block DEAD_BUBBLE_CORAL_FAN = register(
        "dead_bubble_coral_fan",
        new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_2922310))
    );
    public static final Block DEAD_FIRE_CORAL_FAN = register(
        "dead_fire_coral_fan",
        new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_8319954))
    );
    public static final Block DEAD_HORN_CORAL_FAN = register(
        "dead_horn_coral_fan",
        new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak().m_1386278(BuiltInLootTables.f_4155470))
    );
    public static final Block TUBE_CORAL_FAN = register(
        "tube_coral_fan",
        new CoralFanBlock(
            DEAD_TUBE_CORAL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.BLUE)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_5277545)
        )
    );
    public static final Block BRAIN_CORAL_FAN = register(
        "brain_coral_fan",
        new CoralFanBlock(
            DEAD_BRAIN_CORAL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.PINK)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_5002604)
        )
    );
    public static final Block BUBBLE_CORAL_FAN = register(
        "bubble_coral_fan",
        new CoralFanBlock(
            DEAD_BUBBLE_CORAL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.PURPLE)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_6546538)
        )
    );
    public static final Block FIRE_CORAL_FAN = register(
        "fire_coral_fan",
        new CoralFanBlock(
            DEAD_FIRE_CORAL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.RED)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_2181322)
        )
    );
    public static final Block HORN_CORAL_FAN = register(
        "horn_coral_fan",
        new CoralFanBlock(
            DEAD_HORN_CORAL_FAN,
            Block.Properties.of(Material.WATER_PLANT, MapColor.YELLOW)
                .noCollision()
                .instabreak()
                .sounds(BlockSounds.WET_GRASS)
                .m_1386278(BuiltInLootTables.f_4985858)
        )
    );
    public static final Block SEA_PICKLE = register(
        "sea_pickle",
        new SeaPickleBlock(
            Block.Properties.of(Material.WATER_PLANT, MapColor.GREEN).lightLevel(3).sounds(BlockSounds.SLIME).m_1386278(BuiltInLootTables.f_4986165)
        )
    );
    public static final Block BLUE_ICE = register(
        "blue_ice",
        new TransparentBlock(
            Block.Properties.of(Material.PACKED_ICE).strength(2.8F).slipperiness(0.989F).sounds(BlockSounds.GLASS).m_1386278(BuiltInLootTables.f_3287945)
        )
    );
    public static final Block CONDUIT = register(
        "conduit", new ConduitBlock(Block.Properties.of(Material.GLASS, MapColor.DIAMOND).strength(3.0F).lightLevel(15).m_1386278(BuiltInLootTables.f_1598347))
    );
    public static final Block BAMBOO_SAPLING = register(
        "bamboo_sapling",
        new BambooSaplingBlock(
            Block.Properties.of(Material.f_9544128)
                .ticksRandomly()
                .instabreak()
                .noCollision()
                .strength(1.0F)
                .sounds(BlockSounds.BAMBOO_SAPLING)
                .m_1386278(BuiltInLootTables.f_5417695)
        )
    );
    public static final Block BAMBOO = register(
        "bamboo",
        new BambooBlock(
            Block.Properties.of(Material.BARRIER).ticksRandomly().instabreak().strength(1.0F).sounds(BlockSounds.BAMBOO).m_1386278(BuiltInLootTables.f_5030327)
        )
    );
    public static final Block POTTED_BAMBOO = register(
        "potted_bamboo", new FlowerPotBlock(BAMBOO, Block.Properties.of(Material.DECORATION).instabreak().m_1386278(BuiltInLootTables.f_0340403))
    );
    public static final Block VOID_AIR = register("void_air", new AirBlock(Block.Properties.of(Material.AIR).noCollision()));
    public static final Block CAVE_AIR = register("cave_air", new AirBlock(Block.Properties.of(Material.AIR).noCollision()));
    public static final Block BUBBLE_COLUMN = register("bubble_column", new BubbleColumnBlock(Block.Properties.of(Material.BUBBLE_COLUMN).noCollision()));
    public static final Block POLISHED_GRANITE_STAIRS = register(
        "polished_granite_stairs",
        new StairsBlock(POLISHED_GRANITE.defaultState(), Block.Properties.copy(POLISHED_GRANITE).m_1386278(BuiltInLootTables.f_5351292))
    );
    public static final Block SMOOTH_RED_SANDSTONE_STAIRS = register(
        "smooth_red_sandstone_stairs",
        new StairsBlock(SMOOTH_RED_SANDSTONE.defaultState(), Block.Properties.copy(SMOOTH_RED_SANDSTONE).m_1386278(BuiltInLootTables.f_6520077))
    );
    public static final Block MOSSY_STONE_BRICK_STAIRS = register(
        "mossy_stone_brick_stairs",
        new StairsBlock(MOSSY_STONE_BRICKS.defaultState(), Block.Properties.copy(MOSSY_STONE_BRICKS).m_1386278(BuiltInLootTables.f_1605150))
    );
    public static final Block POLISHED_DIORITE_STAIRS = register(
        "polished_diorite_stairs",
        new StairsBlock(POLISHED_DIORITE.defaultState(), Block.Properties.copy(POLISHED_DIORITE).m_1386278(BuiltInLootTables.f_2672090))
    );
    public static final Block MOSSY_COBBLESTONE_STAIRS = register(
        "mossy_cobblestone_stairs",
        new StairsBlock(MOSSY_COBBLESTONE.defaultState(), Block.Properties.copy(MOSSY_COBBLESTONE).m_1386278(BuiltInLootTables.f_3638209))
    );
    public static final Block END_STONE_BRICK_STAIRS = register(
        "end_stone_brick_stairs", new StairsBlock(END_BRICKS.defaultState(), Block.Properties.copy(END_BRICKS).m_1386278(BuiltInLootTables.f_7735414))
    );
    public static final Block STONE_STAIRS = register(
        "stone_stairs", new StairsBlock(STONE.defaultState(), Block.Properties.copy(STONE).m_1386278(BuiltInLootTables.f_3293131))
    );
    public static final Block SMOOTH_SANDSTONE_STAIRS = register(
        "smooth_sandstone_stairs",
        new StairsBlock(SMOOTH_SANDSTONE.defaultState(), Block.Properties.copy(SMOOTH_SANDSTONE).m_1386278(BuiltInLootTables.f_6012045))
    );
    public static final Block SMOOTH_QUARTZ_STAIRS = register(
        "smooth_quartz_stairs", new StairsBlock(SMOOTH_QUARTZ.defaultState(), Block.Properties.copy(SMOOTH_QUARTZ).m_1386278(BuiltInLootTables.f_5720553))
    );
    public static final Block GRANITE_STAIRS = register(
        "granite_stairs", new StairsBlock(GRANITE.defaultState(), Block.Properties.copy(GRANITE).m_1386278(BuiltInLootTables.f_3549675))
    );
    public static final Block ANDESITE_STAIRS = register(
        "andesite_stairs", new StairsBlock(ANDESITE.defaultState(), Block.Properties.copy(ANDESITE).m_1386278(BuiltInLootTables.f_3815334))
    );
    public static final Block RED_NETHER_BRICK_STAIRS = register(
        "red_nether_brick_stairs",
        new StairsBlock(RED_NETHER_BRICK.defaultState(), Block.Properties.copy(RED_NETHER_BRICK).m_1386278(BuiltInLootTables.f_2813879))
    );
    public static final Block POLISHED_ANDESITE_STAIRS = register(
        "polished_andesite_stairs",
        new StairsBlock(POLISHED_ANDESITE.defaultState(), Block.Properties.copy(POLISHED_ANDESITE).m_1386278(BuiltInLootTables.f_2559025))
    );
    public static final Block DIORITE_STAIRS = register(
        "diorite_stairs", new StairsBlock(DIORITE.defaultState(), Block.Properties.copy(DIORITE).m_1386278(BuiltInLootTables.f_0666320))
    );
    public static final Block POLISHED_GRANITE_SLAB = register(
        "polished_granite_slab", new SlabBlock(Block.Properties.copy(POLISHED_GRANITE).m_1386278(BuiltInLootTables.f_6639023))
    );
    public static final Block SMOOTH_RED_SANDSTONE_SLAB = register(
        "smooth_red_sandstone_slab", new SlabBlock(Block.Properties.copy(SMOOTH_RED_SANDSTONE).m_1386278(BuiltInLootTables.f_5508914))
    );
    public static final Block MOSSY_STONE_BRICK_SLAB = register(
        "mossy_stone_brick_slab", new SlabBlock(Block.Properties.copy(MOSSY_STONE_BRICKS).m_1386278(BuiltInLootTables.f_1855419))
    );
    public static final Block POLISHED_DIORITE_SLAB = register(
        "polished_diorite_slab", new SlabBlock(Block.Properties.copy(POLISHED_DIORITE).m_1386278(BuiltInLootTables.f_5731321))
    );
    public static final Block MOSSY_COBBLESTONE_SLAB = register(
        "mossy_cobblestone_slab", new SlabBlock(Block.Properties.copy(MOSSY_COBBLESTONE).m_1386278(BuiltInLootTables.f_3540147))
    );
    public static final Block END_STONE_BRICK_SLAB = register(
        "end_stone_brick_slab", new SlabBlock(Block.Properties.copy(END_BRICKS).m_1386278(BuiltInLootTables.f_7749115))
    );
    public static final Block SMOOTH_SANDSTONE_SLAB = register(
        "smooth_sandstone_slab", new SlabBlock(Block.Properties.copy(SMOOTH_SANDSTONE).m_1386278(BuiltInLootTables.f_9935060))
    );
    public static final Block SMOOTH_QUARTZ_SLAB = register(
        "smooth_quartz_slab", new SlabBlock(Block.Properties.copy(SMOOTH_QUARTZ).m_1386278(BuiltInLootTables.f_3364994))
    );
    public static final Block GRANITE_SLAB = register("granite_slab", new SlabBlock(Block.Properties.copy(GRANITE).m_1386278(BuiltInLootTables.f_2467205)));
    public static final Block ANDESITE_SLAB = register("andesite_slab", new SlabBlock(Block.Properties.copy(ANDESITE).m_1386278(BuiltInLootTables.f_2776953)));
    public static final Block RED_NETHER_BRICK_SLAB = register(
        "red_nether_brick_slab", new SlabBlock(Block.Properties.copy(RED_NETHER_BRICK).m_1386278(BuiltInLootTables.f_4340932))
    );
    public static final Block POLISHED_ANDESITE_SLAB = register(
        "polished_andesite_slab", new SlabBlock(Block.Properties.copy(POLISHED_ANDESITE).m_1386278(BuiltInLootTables.f_0634485))
    );
    public static final Block DIORITE_SLAB = register("diorite_slab", new SlabBlock(Block.Properties.copy(DIORITE).m_1386278(BuiltInLootTables.f_1712720)));
    public static final Block BRICK_WALL = register("brick_wall", new WallBlock(Block.Properties.copy(BRICKS).m_1386278(BuiltInLootTables.f_8888251)));
    public static final Block PRISMARINE_WALL = register(
        "prismarine_wall", new WallBlock(Block.Properties.copy(PRISMARINE).m_1386278(BuiltInLootTables.f_7163754))
    );
    public static final Block RED_SANDSTONE_WALL = register(
        "red_sandstone_wall", new WallBlock(Block.Properties.copy(RED_SANDSTONE).m_1386278(BuiltInLootTables.f_8710170))
    );
    public static final Block MOSSY_STONE_BRICK_WALL = register(
        "mossy_stone_brick_wall", new WallBlock(Block.Properties.copy(MOSSY_STONE_BRICKS).m_1386278(BuiltInLootTables.f_2527430))
    );
    public static final Block GRANITE_WALL = register("granite_wall", new WallBlock(Block.Properties.copy(GRANITE).m_1386278(BuiltInLootTables.f_0255453)));
    public static final Block STONE_BRICK_WALL = register(
        "stone_brick_wall", new WallBlock(Block.Properties.copy(STONE_BRICKS).m_1386278(BuiltInLootTables.f_7662165))
    );
    public static final Block NETHER_BRICK_WALL = register(
        "nether_brick_wall", new WallBlock(Block.Properties.copy(NETHER_BRICKS).m_1386278(BuiltInLootTables.f_1829560))
    );
    public static final Block ANDESITE_WALL = register("andesite_wall", new WallBlock(Block.Properties.copy(ANDESITE).m_1386278(BuiltInLootTables.f_3312655)));
    public static final Block RED_NETHER_BRICK_WALL = register(
        "red_nether_brick_wall", new WallBlock(Block.Properties.copy(RED_NETHER_BRICK).m_1386278(BuiltInLootTables.f_0213123))
    );
    public static final Block SANDSTONE_WALL = register(
        "sandstone_wall", new WallBlock(Block.Properties.copy(SANDSTONE).m_1386278(BuiltInLootTables.f_2320719))
    );
    public static final Block END_STONE_BRICK_WALL = register(
        "end_stone_brick_wall", new WallBlock(Block.Properties.copy(END_BRICKS).m_1386278(BuiltInLootTables.f_0359536))
    );
    public static final Block DIORITE_WALL = register("diorite_wall", new WallBlock(Block.Properties.copy(DIORITE).m_1386278(BuiltInLootTables.f_4958151)));
    public static final Block LOOM = register(
        "loom", new LoomBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5946925))
    );
    public static final Block BARREL = register(
        "barrel", new BarrelBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_5046769))
    );
    public static final Block SMOKER = register(
        "smoker", new SmokerBlock(Block.Properties.of(Material.STONE).strength(3.5F).lightLevel(13).m_1386278(BuiltInLootTables.f_3581896))
    );
    public static final Block BLAST_FURNACE = register(
        "blast_furnace", new BlastFurnaceBlock(Block.Properties.of(Material.STONE).strength(3.5F).lightLevel(13).m_1386278(BuiltInLootTables.f_4899582))
    );
    public static final Block CARTOGRAPHY_TABLE = register(
        "cartography_table",
        new CartographyTableBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6135967))
    );
    public static final Block FLETCHING_TABLE = register(
        "fletching_table",
        new FletchingTableBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_9490559))
    );
    public static final Block GRINDSTONE = register(
        "grindstone",
        new GrindstoneBlock(
            Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.STONE).m_1386278(BuiltInLootTables.f_3963491)
        )
    );
    public static final Block LECTERN = register(
        "lectern", new LecternBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_4629240))
    );
    public static final Block SMITHING_TABLE = register(
        "smithing_table",
        new SmithingTableBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD).m_1386278(BuiltInLootTables.f_6859787))
    );
    public static final Block STONECUTTER = register(
        "stonecutter", new StonecutterBlock(Block.Properties.of(Material.STONE).strength(3.5F).m_1386278(BuiltInLootTables.f_8320416))
    );
    public static final Block BELL = register(
        "bell", new BellBlock(Block.Properties.of(Material.IRON).strength(5.0F).sounds(BlockSounds.ANVIL).m_1386278(BuiltInLootTables.f_7709281))
    );
    public static final Block STRUCTURE_BLOCK = register(
        "structure_block", new StructureBlock(Block.Properties.of(Material.IRON, MapColor.LIGHT_GRAY).strength(-1.0F, 3600000.0F))
    );

    private static Block register(String string, Block block) {
        return Registry.register(Registry.BLOCK, string, block);
    }

    static {
        for (Block block : Registry.BLOCK) {
            for (BlockState blockState : block.stateDefinition().all()) {
                blockState.m_5906754();
                Block.STATE_REGISTRY.put(blockState);
            }
        }
    }
}

