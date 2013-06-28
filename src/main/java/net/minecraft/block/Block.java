package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AnvilItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.GrassBlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.LeavesItem;
import net.minecraft.item.LilyPadItem;
import net.minecraft.item.SnowLayerItem;
import net.minecraft.item.StickyPistonBlockItem;
import net.minecraft.item.StoneSlabItem;
import net.minecraft.item.VariantBlockItem;
import net.minecraft.item.WoolItem;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.sound.AnvilSoundGroup;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.GlassSoundGroup;
import net.minecraft.sound.LadderSoundGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.class_171;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

/**
 * The Block class provides useful methods and fields for creation of Blocks.
 * All blocks extend the Block class.
 * The Block class also registers all the blocks.
 */
public class Block {
    private ItemGroup itemGroup;
    protected String textureName;
    public static final BlockSoundGroup UNKNOWN_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup WOOD_SOUND_GROUP = new BlockSoundGroup("wood", 1.0F, 1.0F);
    public static final BlockSoundGroup GRAVEL_SOUND_GROUP = new BlockSoundGroup("gravel", 1.0F, 1.0F);
    public static final BlockSoundGroup GRASS_SOUND_GROUP = new BlockSoundGroup("grass", 1.0F, 1.0F);
    public static final BlockSoundGroup STONE_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup METAL_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.5F);
    public static final BlockSoundGroup GLASS_SOUND_GROUP = new GlassSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup CLOTH_SOUND_GROUP = new BlockSoundGroup("cloth", 1.0F, 1.0F);
    public static final BlockSoundGroup SAND_SOUND_GROUP = new BlockSoundGroup("sand", 1.0F, 1.0F);
    public static final BlockSoundGroup SNOW_SOUND_GROUP = new BlockSoundGroup("snow", 1.0F, 1.0F);
    public static final BlockSoundGroup LADDER_SOUND_GROUP = new LadderSoundGroup("ladder", 1.0F, 1.0F);
    public static final BlockSoundGroup ANVIL_SOUND_GROUP = new AnvilSoundGroup("anvil", 0.3F, 1.0F);
    public static final Block[] BLOCKS = new Block[4096];
    public static final boolean[] field_493 = new boolean[4096];
    public static final int[] field_494 = new int[4096];
    public static final boolean[] field_495 = new boolean[4096];
    public static final int[] field_496 = new int[4096];
    public static boolean[] field_498 = new boolean[4096];
    public static final Block STONE_BLOCK = new StoneBlock(1)
        .setStrength(1.5F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("stone")
        .method_5546("stone");
    public static final GrassBlock GRASS_BLOCK = (GrassBlock)new GrassBlock(2)
        .setStrength(0.6F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("grass")
        .method_5546("grass");
    public static final Block DIRT = new DirtBlock(3).setStrength(0.5F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("dirt").method_5546("dirt");
    public static final Block STONE_BRICKS = new Block(4, Material.STONE)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("stonebrick")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("cobblestone");
    public static final Block PLANKS = new PlanksBlock(5)
        .setStrength(2.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("wood")
        .method_5546("planks");
    public static final Block SAPLING = new SaplingBlock(6)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("sapling")
        .method_5546("sapling");
    public static final Block BEDROCK = new Block(7, Material.STONE)
        .setUnbreakable()
        .setResistance(6000000.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("bedrock")
        .disableStats()
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("bedrock");
    public static final AbstractFluidBlock FLOWING_WATER = (AbstractFluidBlock)new FlowingFluidBlock(8, Material.WATER)
        .setStrength(100.0F)
        .method_462(3)
        .setTranslationKey("water")
        .disableStats()
        .method_5546("water_flow");
    public static final Block WATER = new FluidBlock(9, Material.WATER)
        .setStrength(100.0F)
        .method_462(3)
        .setTranslationKey("water")
        .disableStats()
        .method_5546("water_still");
    public static final AbstractFluidBlock FLOWING_LAVA = (AbstractFluidBlock)new FlowingFluidBlock(10, Material.LAVA)
        .setStrength(0.0F)
        .method_393(1.0F)
        .setTranslationKey("lava")
        .disableStats()
        .method_5546("lava_flow");
    public static final Block LAVA = new FluidBlock(11, Material.LAVA)
        .setStrength(100.0F)
        .method_393(1.0F)
        .setTranslationKey("lava")
        .disableStats()
        .method_5546("lava_still");
    public static final Block SAND_BLOCK = new SandBlock(12)
        .setStrength(0.5F)
        .setBlockSoundGroup(SAND_SOUND_GROUP)
        .setTranslationKey("sand")
        .method_5546("sand");
    public static final Block GRAVEL_BLOCK = new GravelBlock(13)
        .setStrength(0.6F)
        .setBlockSoundGroup(GRAVEL_SOUND_GROUP)
        .setTranslationKey("gravel")
        .method_5546("gravel");
    public static final Block GOLD_ORE = new OreBlock(14)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreGold")
        .method_5546("gold_ore");
    public static final Block IRON_ORE = new OreBlock(15)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreIron")
        .method_5546("iron_ore");
    public static final Block COAL_ORE = new OreBlock(16)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreCoal")
        .method_5546("coal_ore");
    public static final Block LOG = new LogBlock(17).setStrength(2.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("log").method_5546("log");
    public static final LeavesBlock LEAVES = (LeavesBlock)new LeavesBlock(18)
        .setStrength(0.2F)
        .method_462(1)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("leaves")
        .method_5546("leaves");
    public static final Block SPONGE = new SpongeBlock(19)
        .setStrength(0.6F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("sponge")
        .method_5546("sponge");
    public static final Block GLASS_BLOCK = new GlassBlock(20, Material.GLASS, false)
        .setStrength(0.3F)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .setTranslationKey("glass")
        .method_5546("glass");
    public static final Block LAPIS_ORE = new OreBlock(21)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreLapis")
        .method_5546("lapis_ore");
    public static final Block LAPIS_BLOCK = new Block(22, Material.STONE)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("blockLapis")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("lapis_block");
    public static final Block DISPENSER = new DispenserBlock(23)
        .setStrength(3.5F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("dispenser")
        .method_5546("dispenser");
    public static final Block SANDSTONE = new SandstoneBlock(24)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setStrength(0.8F)
        .setTranslationKey("sandStone")
        .method_5546("sandstone");
    public static final Block NOTEBLOCK = new NoteBlock(25).setStrength(0.8F).setTranslationKey("musicBlock").method_5546("noteblock");
    public static final Block BED = new BedBlock(26).setStrength(0.2F).setTranslationKey("bed").disableStats().method_5546("bed");
    public static final Block POWERED_RAIL = new PoweredRailBlock(27)
        .setStrength(0.7F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("goldenRail")
        .method_5546("rail_golden");
    public static final Block DETECTOR_RAIL = new DetectorRailBlock(28)
        .setStrength(0.7F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("detectorRail")
        .method_5546("rail_detector");
    public static final PistonBlock STICKY_PISTON = (PistonBlock)new PistonBlock(29, true).setTranslationKey("pistonStickyBase");
    public static final Block COBWEB = new CobwebBlock(30).method_462(1).setStrength(4.0F).setTranslationKey("web").method_5546("web");
    public static final TallPlantBlock TALLGRASS = (TallPlantBlock)new TallPlantBlock(31)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("tallgrass");
    public static final DeadBushBlock DEADBUSH = (DeadBushBlock)new DeadBushBlock(32)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("deadbush")
        .method_5546("deadbush");
    public static final PistonBlock PISTON = (PistonBlock)new PistonBlock(33, false).setTranslationKey("pistonBase");
    public static final PistonHeadBlock PISTON_HEAD = new PistonHeadBlock(34);
    public static final Block WOOL = new WoolBlock(35, Material.WOOL)
        .setStrength(0.8F)
        .setBlockSoundGroup(CLOTH_SOUND_GROUP)
        .setTranslationKey("cloth")
        .method_5546("wool_colored");
    public static final PistonExtensionBlock PISTON_EXTENSION = new PistonExtensionBlock(36);
    public static final FlowerBlock YELLOW_FLOWER = (FlowerBlock)new FlowerBlock(37)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("flower")
        .method_5546("flower_dandelion");
    public static final FlowerBlock RED_FLOWER = (FlowerBlock)new FlowerBlock(38)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("rose")
        .method_5546("flower_rose");
    public static final FlowerBlock BROWN_MUSHROOM = (FlowerBlock)new MushroomPlantBlock(39)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .method_393(0.125F)
        .setTranslationKey("mushroom")
        .method_5546("mushroom_brown");
    public static final FlowerBlock RED_MUSHROOM = (FlowerBlock)new MushroomPlantBlock(40)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("mushroom")
        .method_5546("mushroom_red");
    public static final Block GOLD_BLOCK = new MetalBlockBlock(41)
        .setStrength(3.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("blockGold")
        .method_5546("gold_block");
    public static final Block IRON_BLOCK = new MetalBlockBlock(42)
        .setStrength(5.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("blockIron")
        .method_5546("iron_block");
    public static final SlabBlock DOUBLE_STONE_SLAB = (SlabBlock)new StoneSlabBlock(43, true)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("stoneSlab");
    public static final SlabBlock STONE_SLAB = (SlabBlock)new StoneSlabBlock(44, false)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("stoneSlab");
    public static final Block BRICKS = new Block(45, Material.STONE)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("brick")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("brick");
    public static final Block TNT = new TntBlock(46).setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("tnt").method_5546("tnt");
    public static final Block BOOKSHELF = new BookshelfBlock(47)
        .setStrength(1.5F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("bookshelf")
        .method_5546("bookshelf");
    public static final Block MOSSY_COBBLESTONE = new Block(48, Material.STONE)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("stoneMoss")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("cobblestone_mossy");
    public static final Block OBSIDIAN = new ObsidianBlock(49)
        .setStrength(50.0F)
        .setResistance(2000.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("obsidian")
        .method_5546("obsidian");
    public static final Block TORCH = new TorchBlock(50)
        .setStrength(0.0F)
        .method_393(0.9375F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("torch")
        .method_5546("torch_on");
    public static final FireBlock FIRE = (FireBlock)new FireBlock(51)
        .setStrength(0.0F)
        .method_393(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("fire")
        .disableStats()
        .method_5546("fire");
    public static final Block SPAWNER = new MobSpawnerBlock(52)
        .setStrength(5.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("mobSpawner")
        .disableStats()
        .method_5546("mob_spawner");
    public static final Block WOODEN_STAIRS = new StairsBlock(53, PLANKS, 0).setTranslationKey("stairsWood");
    public static final ChestBlock CHEST = (ChestBlock)new ChestBlock(54, 0).setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("chest");
    public static final RedstoneWireBlock REDSTONE_WIRE = (RedstoneWireBlock)new RedstoneWireBlock(55)
        .setStrength(0.0F)
        .setBlockSoundGroup(UNKNOWN_SOUND_GROUP)
        .setTranslationKey("redstoneDust")
        .disableStats()
        .method_5546("redstone_dust");
    public static final Block DIAMOND_ORE = new OreBlock(56)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreDiamond")
        .method_5546("diamond_ore");
    public static final Block DIAMOND_BLOCK = new MetalBlockBlock(57)
        .setStrength(5.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("blockDiamond")
        .method_5546("diamond_block");
    public static final Block CRAFTING_TABLE = new CraftingTableBlock(58)
        .setStrength(2.5F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("workbench")
        .method_5546("crafting_table");
    public static final Block WHEAT = new CropBlock(59).setTranslationKey("crops").method_5546("wheat");
    public static final Block FARMLAND = new FarmlandBlock(60)
        .setStrength(0.6F)
        .setBlockSoundGroup(GRAVEL_SOUND_GROUP)
        .setTranslationKey("farmland")
        .method_5546("farmland");
    public static final Block FURNACE = new FurnaceBlock(61, false)
        .setStrength(3.5F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("furnace")
        .setItemGroup(ItemGroup.DECORATIONS);
    public static final Block LIT_FURNACE = new FurnaceBlock(62, true)
        .setStrength(3.5F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .method_393(0.875F)
        .setTranslationKey("furnace");
    public static final Block STANDING_SIGN = new AbstractSignBlock(63, SignBlockEntity.class, true)
        .setStrength(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("sign")
        .disableStats();
    public static final Block WOODEN_DOOR = new DoorBlock(64, Material.WOOD)
        .setStrength(3.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("doorWood")
        .disableStats()
        .method_5546("door_wood");
    public static final Block LADDER_BLOCK = new LadderBlock(65)
        .setStrength(0.4F)
        .setBlockSoundGroup(LADDER_SOUND_GROUP)
        .setTranslationKey("ladder")
        .method_5546("ladder");
    public static final Block RAIL_BLOCK = new RailBlock(66)
        .setStrength(0.7F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("rail")
        .method_5546("rail_normal");
    public static final Block STONE_STAIRS = new StairsBlock(67, STONE_BRICKS, 0).setTranslationKey("stairsStone");
    public static final Block WALL_SIGN = new AbstractSignBlock(68, SignBlockEntity.class, false)
        .setStrength(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("sign")
        .disableStats();
    public static final Block LEVER = new LeverBlock(69).setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("lever").method_5546("lever");
    public static final Block STONE_PRESSURE_PLATE = new PressurePlateBlock(70, "stone", Material.STONE, class_171.MOBS)
        .setStrength(0.5F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("pressurePlate");
    public static final Block IRON_DOOR = new DoorBlock(71, Material.IRON)
        .setStrength(5.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("doorIron")
        .disableStats()
        .method_5546("door_iron");
    public static final Block WOODEN_PRESSURE_PLATE = new PressurePlateBlock(72, "planks_oak", Material.WOOD, class_171.EVERYTHING)
        .setStrength(0.5F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("pressurePlate");
    public static final Block REDSTONE_ORE = new RedstoneOreBlock(73, false)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreRedstone")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("redstone_ore");
    public static final Block LIT_REDSTONE_ORE = new RedstoneOreBlock(74, true)
        .method_393(0.625F)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreRedstone")
        .method_5546("redstone_ore");
    public static final Block REDSTONE_TORCH = new RedstoneTorchBlock(75, false)
        .setStrength(0.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("notGate")
        .method_5546("redstone_torch_off");
    public static final Block LIT_REDSTONE_TORCH = new RedstoneTorchBlock(76, true)
        .setStrength(0.0F)
        .method_393(0.5F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("notGate")
        .setItemGroup(ItemGroup.REDSTONE)
        .method_5546("redstone_torch_on");
    public static final Block STONE_BUTTON = new StoneButtonBlock(77).setStrength(0.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("button");
    public static final Block SNOW_LAYER = new SnowLayerBlock(78)
        .setStrength(0.1F)
        .setBlockSoundGroup(SNOW_SOUND_GROUP)
        .setTranslationKey("snow")
        .method_462(0)
        .method_5546("snow");
    public static final Block ICE = new IceBlock(79)
        .setStrength(0.5F)
        .method_462(3)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .setTranslationKey("ice")
        .method_5546("ice");
    public static final Block SNOW_BLOCK = new SnowBlock(80)
        .setStrength(0.2F)
        .setBlockSoundGroup(SNOW_SOUND_GROUP)
        .setTranslationKey("snow")
        .method_5546("snow");
    public static final Block CACTUS = new CactusBlock(81)
        .setStrength(0.4F)
        .setBlockSoundGroup(CLOTH_SOUND_GROUP)
        .setTranslationKey("cactus")
        .method_5546("cactus");
    public static final Block CLAY = new ClayBlock(82).setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("clay").method_5546("clay");
    public static final Block SUGARCANE = new SugarCaneBlock(83)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("reeds")
        .disableStats()
        .method_5546("reeds");
    public static final Block JUKEBOX = new JukeboxBlock(84)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("jukebox")
        .method_5546("jukebox");
    public static final Block WOODEN_FENCE = new FenceBlock(85, "planks_oak", Material.WOOD)
        .setStrength(2.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("fence");
    public static final Block PUMPKIN = new PumpkinBlock(86, false)
        .setStrength(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("pumpkin")
        .method_5546("pumpkin");
    public static final Block NETHERRACK = new NetherrackBlock(87)
        .setStrength(0.4F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("hellrock")
        .method_5546("netherrack");
    public static final Block SOULSAND = new SoulSandBlock(88)
        .setStrength(0.5F)
        .setBlockSoundGroup(SAND_SOUND_GROUP)
        .setTranslationKey("hellsand")
        .method_5546("soul_sand");
    public static final Block GLOWSTONE = new GlowstoneBlock(89, Material.GLASS)
        .setStrength(0.3F)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .method_393(1.0F)
        .setTranslationKey("lightgem")
        .method_5546("glowstone");
    public static final NetherPortalBlock NETHER_PORTAL = (NetherPortalBlock)new NetherPortalBlock(90)
        .setStrength(-1.0F)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .method_393(0.75F)
        .setTranslationKey("portal")
        .method_5546("portal");
    public static final Block JACK_O_LANTERN = new PumpkinBlock(91, true)
        .setStrength(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .method_393(1.0F)
        .setTranslationKey("litpumpkin")
        .method_5546("pumpkin");
    public static final Block CAKE = new CakeBlock(92)
        .setStrength(0.5F)
        .setBlockSoundGroup(CLOTH_SOUND_GROUP)
        .setTranslationKey("cake")
        .disableStats()
        .method_5546("cake");
    public static final RepeaterBlock UNPOWERED_REPEATER = (RepeaterBlock)new RepeaterBlock(93, false)
        .setStrength(0.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("diode")
        .disableStats()
        .method_5546("repeater_off");
    public static final RepeaterBlock POWERED_REPEATER = (RepeaterBlock)new RepeaterBlock(94, true)
        .setStrength(0.0F)
        .method_393(0.625F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("diode")
        .disableStats()
        .method_5546("repeater_on");
    public static final Block LOCKED_CHEST = new LockedChestBlock(95)
        .setStrength(0.0F)
        .method_393(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("lockedchest")
        .setTickRandomly(true);
    public static final Block TRAPDOOR = new TrapdoorBlock(96, Material.WOOD)
        .setStrength(3.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("trapdoor")
        .disableStats()
        .method_5546("trapdoor");
    public static final Block MONSTER_EGG = new InfestedBlock(97).setStrength(0.75F).setTranslationKey("monsterStoneEgg");
    public static final Block STONE_BRICK = new StoneBrickBlock(98)
        .setStrength(1.5F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("stonebricksmooth")
        .method_5546("stonebrick");
    public static final Block BROWN_MUSHROOM_BLOCK = new MushroomBlock(99, Material.WOOD, 0)
        .setStrength(0.2F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("mushroom")
        .method_5546("mushroom_block");
    public static final Block RED_MUSHROOM_BLOCK = new MushroomBlock(100, Material.WOOD, 1)
        .setStrength(0.2F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("mushroom")
        .method_5546("mushroom_block");
    public static final Block IRON_BARS = new PaneBlock(101, "iron_bars", "iron_bars", Material.IRON, true)
        .setStrength(5.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("fenceIron");
    public static final Block GLASS_PANE = new PaneBlock(102, "glass", "glass_pane_top", Material.GLASS, false)
        .setStrength(0.3F)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .setTranslationKey("thinGlass");
    public static final Block MELON = new MelonBlock(103)
        .setStrength(1.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("melon")
        .method_5546("melon");
    public static final Block PUMPKIN_STEM = new StemBlock(104, PUMPKIN)
        .setStrength(0.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("pumpkinStem")
        .method_5546("pumpkin_stem");
    public static final Block MELON_STEM = new StemBlock(105, MELON)
        .setStrength(0.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("pumpkinStem")
        .method_5546("melon_stem");
    public static final Block VINE = new VineBlock(106).setStrength(0.2F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("vine").method_5546("vine");
    public static final Block FENCE_GATE = new FenceGateBlock(107)
        .setStrength(2.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("fenceGate");
    public static final Block BRICK_STAIRS = new StairsBlock(108, BRICKS, 0).setTranslationKey("stairsBrick");
    public static final Block STONE_BRICK_STAIRS = new StairsBlock(109, STONE_BRICK, 0).setTranslationKey("stairsStoneBrickSmooth");
    public static final MyceliumBlock MYCELIUM = (MyceliumBlock)new MyceliumBlock(110)
        .setStrength(0.6F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("mycel")
        .method_5546("mycelium");
    public static final Block LILY_PAD = new LilyPadBlock(111)
        .setStrength(0.0F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("waterlily")
        .method_5546("waterlily");
    public static final Block NETHER_BRICKS = new Block(112, Material.STONE)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("netherBrick")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("nether_brick");
    public static final Block NETHER_BRICK_FENCE = new FenceBlock(113, "nether_brick", Material.STONE)
        .setStrength(2.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("netherFence");
    public static final Block NETHER_BRICK_STAIRS = new StairsBlock(114, NETHER_BRICKS, 0).setTranslationKey("stairsNetherBrick");
    public static final Block NETHER_WART = new NetherWartBlock(115).setTranslationKey("netherStalk").method_5546("nether_wart");
    public static final Block ENCHANTING_TABLE = new EnchantingTableBlock(116)
        .setStrength(5.0F)
        .setResistance(2000.0F)
        .setTranslationKey("enchantmentTable")
        .method_5546("enchanting_table");
    public static final Block BREWING_STAND = new BrewingStandBlock(117)
        .setStrength(0.5F)
        .method_393(0.125F)
        .setTranslationKey("brewingStand")
        .method_5546("brewing_stand");
    public static final CauldronBlock CAULDRON = (CauldronBlock)new CauldronBlock(118).setStrength(2.0F).setTranslationKey("cauldron").method_5546("cauldron");
    public static final Block END_PORTAL = new EndPortalBlock(119, Material.PORTAL).setStrength(-1.0F).setResistance(6000000.0F);
    public static final Block END_PORTAL_FRAME = new EndPortalFrameBlock(120)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .method_393(0.125F)
        .setStrength(-1.0F)
        .setTranslationKey("endPortalFrame")
        .setResistance(6000000.0F)
        .setItemGroup(ItemGroup.DECORATIONS)
        .method_5546("endframe");
    public static final Block END_STONE = new Block(121, Material.STONE)
        .setStrength(3.0F)
        .setResistance(15.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("whiteStone")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("end_stone");
    public static final Block DRAGON_EGG = new DragonEggBlock(122)
        .setStrength(3.0F)
        .setResistance(15.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .method_393(0.125F)
        .setTranslationKey("dragonEgg")
        .method_5546("dragon_egg");
    public static final Block REDSTONE_LAMP = new RedstoneLampBlock(123, false)
        .setStrength(0.3F)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .setTranslationKey("redstoneLight")
        .setItemGroup(ItemGroup.REDSTONE)
        .method_5546("redstone_lamp_off");
    public static final Block LIT_REDSTONE_LAMP = new RedstoneLampBlock(124, true)
        .setStrength(0.3F)
        .setBlockSoundGroup(GLASS_SOUND_GROUP)
        .setTranslationKey("redstoneLight")
        .method_5546("redstone_lamp_on");
    public static final SlabBlock DOUBLE_WOODEN_SLAB = (SlabBlock)new WoodSlabBlock(125, true)
        .setStrength(2.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("woodSlab");
    public static final SlabBlock WOODEN_SLAB = (SlabBlock)new WoodSlabBlock(126, false)
        .setStrength(2.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("woodSlab");
    public static final Block COCOA = new CocoaBlock(127)
        .setStrength(0.2F)
        .setResistance(5.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("cocoa")
        .method_5546("cocoa");
    public static final Block SANDSTONE_STAIRS = new StairsBlock(128, SANDSTONE, 0).setTranslationKey("stairsSandStone");
    public static final Block EMERALD_ORE = new OreBlock(129)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("oreEmerald")
        .method_5546("emerald_ore");
    public static final Block ENDERCHEST = new EnderChestBlock(130)
        .setStrength(22.5F)
        .setResistance(1000.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("enderChest")
        .method_393(0.5F);
    public static final TripwireHookBlock TRIPWIRE_HOOK = (TripwireHookBlock)new TripwireHookBlock(131)
        .setTranslationKey("tripWireSource")
        .method_5546("trip_wire_source");
    public static final Block TRIPWIRE = new TripwireBlock(132).setTranslationKey("tripWire").method_5546("trip_wire");
    public static final Block EMERALD_BLOCK = new MetalBlockBlock(133)
        .setStrength(5.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("blockEmerald")
        .method_5546("emerald_block");
    public static final Block SPRUCE_STAIRS = new StairsBlock(134, PLANKS, 1).setTranslationKey("stairsWoodSpruce");
    public static final Block BIRCH_STAIRS = new StairsBlock(135, PLANKS, 2).setTranslationKey("stairsWoodBirch");
    public static final Block JUNGLE_STAIRS = new StairsBlock(136, PLANKS, 3).setTranslationKey("stairsWoodJungle");
    public static final Block COMMAND_BLOCK = new CommandBlock(137)
        .setUnbreakable()
        .setResistance(6000000.0F)
        .setTranslationKey("commandBlock")
        .method_5546("command_block");
    public static final BeaconBlock BEACON = (BeaconBlock)new BeaconBlock(138).setTranslationKey("beacon").method_393(1.0F).method_5546("beacon");
    public static final Block COBBLESTONE_WALL = new WallBlock(139, STONE_BRICKS).setTranslationKey("cobbleWall");
    public static final Block FLOWER_POT = new FlowerPotBlock(140)
        .setStrength(0.0F)
        .setBlockSoundGroup(UNKNOWN_SOUND_GROUP)
        .setTranslationKey("flowerPot")
        .method_5546("flower_pot");
    public static final Block CARROTS = new CarrotsBlock(141).setTranslationKey("carrots").method_5546("carrots");
    public static final Block POTATOES = new PotatoesBlock(142).setTranslationKey("potatoes").method_5546("potatoes");
    public static final Block WOODEN_BUTTON = new WoodButtonBlock(143).setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("button");
    public static final Block SKULL = new SkullBlock(144)
        .setStrength(1.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("skull")
        .method_5546("skull");
    public static final Block ANVIL_BLOCK = new AnvilBlock(145)
        .setStrength(5.0F)
        .setBlockSoundGroup(ANVIL_SOUND_GROUP)
        .setResistance(2000.0F)
        .setTranslationKey("anvil");
    public static final Block TRAPPED_CHEST = new ChestBlock(146, 1).setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("chestTrap");
    public static final Block LIGHT_WEIGHTED_PRESSURE_PLATE = new WeightedPressurePlateBlock(147, "gold_block", Material.IRON, 64)
        .setStrength(0.5F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("weightedPlate_light");
    public static final Block HEAVY_WEIGHTED_PRESSURE_PLATE = new WeightedPressurePlateBlock(148, "iron_block", Material.IRON, 640)
        .setStrength(0.5F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("weightedPlate_heavy");
    public static final ComparatorBlock UNPOWERED_COMPARATOR = (ComparatorBlock)new ComparatorBlock(149, false)
        .setStrength(0.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("comparator")
        .disableStats()
        .method_5546("comparator_off");
    public static final ComparatorBlock POWERED_COMPARATOR = (ComparatorBlock)new ComparatorBlock(150, true)
        .setStrength(0.0F)
        .method_393(0.625F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("comparator")
        .disableStats()
        .method_5546("comparator_on");
    public static final DaylightDetectorBlock DAYLIGHT_DETECTOR = (DaylightDetectorBlock)new DaylightDetectorBlock(151)
        .setStrength(0.2F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("daylightDetector")
        .method_5546("daylight_detector");
    public static final Block REDSTONE_BLOCK = new RedstoneBlock(152)
        .setStrength(5.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("blockRedstone")
        .method_5546("redstone_block");
    public static final Block NETHER_QUARTZ_ORE = new OreBlock(153)
        .setStrength(3.0F)
        .setResistance(5.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("netherquartz")
        .method_5546("quartz_ore");
    public static final HopperBlock HOPPER = (HopperBlock)new HopperBlock(154)
        .setStrength(3.0F)
        .setResistance(8.0F)
        .setBlockSoundGroup(WOOD_SOUND_GROUP)
        .setTranslationKey("hopper")
        .method_5546("hopper");
    public static final Block QUARTZ_BLOCK = new QuartzBlock(155)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setStrength(0.8F)
        .setTranslationKey("quartzBlock")
        .method_5546("quartz_block");
    public static final Block QUARTZ_STAIRS = new StairsBlock(156, QUARTZ_BLOCK, 0).setTranslationKey("stairsQuartz");
    public static final Block ACTIVATOR_RAIL = new PoweredRailBlock(157)
        .setStrength(0.7F)
        .setBlockSoundGroup(METAL_SOUND_GROUP)
        .setTranslationKey("activatorRail")
        .method_5546("rail_activator");
    public static final Block DROPPER = new DropperBlock(158)
        .setStrength(3.5F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("dropper")
        .method_5546("dropper");
    public static final Block TAINTED_HARDENED_CLAY = new WoolBlock(159, Material.STONE)
        .setStrength(1.25F)
        .setResistance(7.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("clayHardenedStained")
        .method_5546("hardened_clay_stained");
    public static final Block HAY = new HayBlock(170)
        .setStrength(0.5F)
        .setBlockSoundGroup(GRASS_SOUND_GROUP)
        .setTranslationKey("hayBlock")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("hay_block");
    public static final Block CARPET = new CarpetBlock(171)
        .setStrength(0.1F)
        .setBlockSoundGroup(CLOTH_SOUND_GROUP)
        .setTranslationKey("woolCarpet")
        .method_462(0);
    public static final Block HARDENED_CLAY = new Block(172, Material.STONE)
        .setStrength(1.25F)
        .setResistance(7.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("clayHardened")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("hardened_clay");
    public static final Block COAL_BLOCK = new Block(173, Material.STONE)
        .setStrength(5.0F)
        .setResistance(10.0F)
        .setBlockSoundGroup(STONE_SOUND_GROUP)
        .setTranslationKey("blockCoal")
        .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        .method_5546("coal_block");
    public final int id;
    /**
     * Stores the current block's hardness
     */
    protected float hardness;
    /**
     * Stores the current block's resistance
     */
    protected float blastResistance;
    protected boolean field_469 = true;
    /**
     * Specifies whether the current block is tracked for stats
     */
    protected boolean stats = true;
    /**
     * Specifies whether the current block ticks randomly
     */
    protected boolean randomTicks;
    /**
     * Specifies whether the current block has a block entity
     */
    protected boolean blockEntity;
    /**
     * Stores the Minimum value on the X axis for the voxel shape
     */
    protected double boundingBoxMinX;
    /**
     * Stores the Minimum value on the Y axis for the voxel shape
     */
    protected double boundingBoxMinY;
    /**
     * Stores the Minimum value on the Z axis for the voxel shape
     */
    protected double boundingBoxMinZ;
    /**
     * Stores the Maximum value on the X axis for the voxel shape
     */
    protected double boundingBoxMaxX;
    /**
     * Stores the Maximum value on the Y axis for the voxel shape
     */
    protected double boundingBoxMaxY;
    /**
     * Stores the Maximum value on the Z axis for the voxel shape
     */
    protected double boundingBoxMaxZ;
    public BlockSoundGroup soundGroup = UNKNOWN_SOUND_GROUP;
    /**
     * Stores the current block's particles' gravity
     */
    public float particleGravity = 1.0F;
    /**
     * Stores the current block's material
     * @see net.minecraft.block.material.Material
     */
    public final Material material;
    /**
     * Stores the current block's slipperiness
     * Used By Ice and Packed Ice
     */
    public float slipperiness = 0.6F;
    /**
     * Stores the block's translation key
     */
    private String translationKey;
    @Environment(EnvType.CLIENT)
    protected Texture side;

    protected Block(int var1, Material var2) {
        if (BLOCKS[var1] != null) {
            throw new IllegalArgumentException("Slot " + var1 + " is already occupied by " + BLOCKS[var1] + " when adding " + this);
        }

        this.material = var2;
        BLOCKS[var1] = this;
        this.id = var1;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        field_493[var1] = this.hasTransparency();
        field_494[var1] = this.hasTransparency() ? 255 : 0;
        field_495[var1] = !var2.isTranslucent();
    }

    protected void method_477() {
    }

    protected Block setBlockSoundGroup(BlockSoundGroup var1) {
        this.soundGroup = var1;
        return this;
    }

    protected Block method_462(int var1) {
        field_494[this.id] = var1;
        return this;
    }

    protected Block method_393(float var1) {
        field_496[this.id] = (int)(15.0F * var1);
        return this;
    }

    /**
     * Sets the block's resistance. Used in registering blocks.
     * @return The current block
     * 
     * @param resistance the block's resistance
     */
    protected Block setResistance(float var1) {
        this.blastResistance = var1 * 3.0F;
        return this;
    }

    public static boolean isSolid(int var0) {
        Block var1 = BLOCKS[var0];
        return var1 == null ? false : var1.material.isOpaque() && var1.renderAsNormalBlock() && !var1.emitsRedstonePower();
    }

    /**
     * Returns whether the block can be rendered as a normal block
     * @return Whether the block can be rendered as a normal block
     */
    public boolean renderAsNormalBlock() {
        return true;
    }

    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return !this.material.blocksMovement();
    }

    public int getBlockType() {
        return 0;
    }

    /**
     * Sets the current block's strength. Used in registering blocks.
     * @return The current block
     * 
     * @param strength the block's strength
     */
    protected Block setStrength(float var1) {
        this.hardness = var1;
        if (this.blastResistance < var1 * 5.0F) {
            this.blastResistance = var1 * 5.0F;
        }

        return this;
    }

    /**
     * Sets the current block as unbreakable. Used in registering blocks.
     * Setting the strength as -1 makes the block unbreakable. Used by barriers and command blocks.
     * @return The current block
     */
    protected Block setUnbreakable() {
        this.setStrength(-1.0F);
        return this;
    }

    public float getHardness(World var1, int var2, int var3, int var4) {
        return this.hardness;
    }

    /**
     * Sets whether the current block has random ticks. Used in registering blocks.
     * @return The current block
     * 
     * @param tickRandomly whether the current block should have random ticks
     */
    protected Block setTickRandomly(boolean var1) {
        this.randomTicks = var1;
        return this;
    }

    /**
     * Returns whether the current block has random ticks
     * @return Whether the current block has random ticks
     */
    public boolean ticksRandomly() {
        return this.randomTicks;
    }

    /**
     * Returns whether the current block has a block entity
     * @return Whether the current block has a block entity
     */
    public boolean hasBlockEntity() {
        return this.blockEntity;
    }

    /**
     * Sets the block's bounding box. It accepts six parameters: The minimum and maximum for each of the three axes.
     * 
     * @param minX minimum X value
     * @param minY minimum Y value
     * @param minZ minimum Z value
     * @param maxX maximum X value
     * @param maxY maximum Y value
     * @param maxZ maximum Z value
     */
    protected final void setBoundingBox(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.boundingBoxMinX = var1;
        this.boundingBoxMinY = var2;
        this.boundingBoxMinZ = var3;
        this.boundingBoxMaxX = var4;
        this.boundingBoxMaxY = var5;
        this.boundingBoxMaxZ = var6;
    }

    @Environment(EnvType.CLIENT)
    public float method_458(BlockView var1, int var2, int var3, int var4) {
        return var1.method_3779(var2, var3, var4, field_496[var1.getBlock(var2, var3, var4)]);
    }

    @Environment(EnvType.CLIENT)
    public int getLight(BlockView var1, int var2, int var3, int var4) {
        return var1.getLightmapCoordinates(var2, var3, var4, field_496[var1.getBlock(var2, var3, var4)]);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 0 && this.boundingBoxMinY > 0.0) {
            return true;
        } else if (var5 == 1 && this.boundingBoxMaxY < 1.0) {
            return true;
        } else if (var5 == 2 && this.boundingBoxMinZ > 0.0) {
            return true;
        } else if (var5 == 3 && this.boundingBoxMaxZ < 1.0) {
            return true;
        } else if (var5 == 4 && this.boundingBoxMinX > 0.0) {
            return true;
        } else {
            return var5 == 5 && this.boundingBoxMaxX < 1.0 ? true : !var1.isTransparent(var2, var3, var4);
        }
    }

    public boolean method_452(BlockView var1, int var2, int var3, int var4, int var5) {
        return var1.getMaterial(var2, var3, var4).isSolid();
    }

    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        Box var8 = this.getBoundingBox(var1, var2, var3, var4);
        if (var8 != null && var5.intersects(var8)) {
            var6.add(var8);
        }
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4794(BlockView var1, int var2, int var3, int var4, int var5) {
        return this.getTexture(var5, var1.getBlockData(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    public Texture getTexture(int var1, int var2) {
        return this.side;
    }

    @Environment(EnvType.CLIENT)
    public final Texture getSideTexture(int var1) {
        return this.getTexture(var1, 0);
    }

    @Environment(EnvType.CLIENT)
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        return Box.getLocalPool()
            .getOrCreate(
                var2 + this.boundingBoxMinX,
                var3 + this.boundingBoxMinY,
                var4 + this.boundingBoxMinZ,
                var2 + this.boundingBoxMaxX,
                var3 + this.boundingBoxMaxY,
                var4 + this.boundingBoxMaxZ
            );
    }

    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return Box.getLocalPool()
            .getOrCreate(
                var2 + this.boundingBoxMinX,
                var3 + this.boundingBoxMinY,
                var4 + this.boundingBoxMinZ,
                var2 + this.boundingBoxMaxX,
                var3 + this.boundingBoxMaxY,
                var4 + this.boundingBoxMaxZ
            );
    }

    public boolean hasTransparency() {
        return true;
    }

    public boolean method_400(int var1, boolean var2) {
        return this.hasCollision();
    }

    /**
     * Returns whether a block has collision, i.e. stops entities
     * @return Whether a block has collision
     */
    public boolean hasCollision() {
        return true;
    }

    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
    }

    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
    }

    @Environment(EnvType.CLIENT)
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
    }

    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
    }

    /**
     * Returns the block's tick rate.
     * Default is 10.
     * @return Tick rate
     * 
     * @param world the world that the block is placed in
     */
    public int getTickRate(World var1) {
        return 10;
    }

    public void breakNaturally(World var1, int var2, int var3, int var4) {
    }

    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
    }

    /**
     * Returns the amount of items the block should drop on breaking without bonus rolls.
     * @return Amount of items to be dropped
     * 
     * @param rand random object
     */
    public int getDropCount(Random var1) {
        return 1;
    }

    public int method_398(int var1, Random var2, int var3) {
        return this.id;
    }

    public float method_405(PlayerEntity var1, World var2, int var3, int var4, int var5) {
        float var6 = this.getHardness(var2, var3, var4, var5);
        if (var6 < 0.0F) {
            return 0.0F;
        } else {
            return !var1.isUsingEffectiveTool(this) ? var1.method_3153(this, false) / var6 / 100.0F : var1.method_3153(this, true) / var6 / 30.0F;
        }
    }

    public final void canStayPlaced(World var1, int var2, int var3, int var4, int var5, int var6) {
        this.method_410(var1, var2, var3, var4, var5, 1.0F, var6);
    }

    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isClient) {
            int var8 = this.getBonusDrops(var7, var1.random);

            for (int var9 = 0; var9 < var8; var9++) {
                if (!(var1.random.nextFloat() > var6)) {
                    int var10 = this.method_398(var5, var1.random, var7);
                    if (var10 > 0) {
                        this.method_422(var1, var2, var3, var4, new ItemStack(var10, 1, this.method_431(var5)));
                    }
                }
            }
        }
    }

    protected void method_422(World var1, int var2, int var3, int var4, ItemStack var5) {
        if (!var1.isClient && var1.getGameRules().getBoolean("doTileDrops")) {
            float var6 = 0.7F;
            double var7 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
            double var9 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
            double var11 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
            ItemEntity var13 = new ItemEntity(var1, var2 + var7, var3 + var9, var4 + var11, var5);
            var13.pickupDelay = 10;
            var1.spawnEntity(var13);
        }
    }

    protected void method_461(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            while (var5 > 0) {
                int var6 = ExperienceOrbEntity.roundToOrbSize(var5);
                var5 -= var6;
                var1.spawnEntity(new ExperienceOrbEntity(var1, var2 + 0.5, var3 + 0.5, var4 + 0.5, var6));
            }
        }
    }

    public int method_431(int var1) {
        return 0;
    }

    /**
     * Returns the block's blast resistance as per the entity provided.
     * @return Blast Resistance
     * 
     * @param entity the entity that blast resistance must be calculated for
     */
    public float getBlastResistance(Entity var1) {
        return this.blastResistance / 5.0F;
    }

    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.onRender(var1, var2, var3, var4);
        var5 = var5.offset(-var2, -var3, -var4);
        var6 = var6.offset(-var2, -var3, -var4);
        Vec3d var7 = var5.lerpForX(var6, this.boundingBoxMinX);
        Vec3d var8 = var5.lerpForX(var6, this.boundingBoxMaxX);
        Vec3d var9 = var5.lerpForY(var6, this.boundingBoxMinY);
        Vec3d var10 = var5.lerpForY(var6, this.boundingBoxMaxY);
        Vec3d var11 = var5.lerpForZ(var6, this.boundingBoxMinZ);
        Vec3d var12 = var5.lerpForZ(var6, this.boundingBoxMaxZ);
        if (!this.isVecWithinYZBounds(var7)) {
            var7 = null;
        }

        if (!this.isVecWithinYZBounds(var8)) {
            var8 = null;
        }

        if (!this.isVecWithinXZBounds(var9)) {
            var9 = null;
        }

        if (!this.isVecWithinXZBounds(var10)) {
            var10 = null;
        }

        if (!this.isVecWithinXYBounds(var11)) {
            var11 = null;
        }

        if (!this.isVecWithinXYBounds(var12)) {
            var12 = null;
        }

        Vec3d var13 = null;
        if (var7 != null && (var13 == null || var5.squaredDistanceTo(var7) < var5.squaredDistanceTo(var13))) {
            var13 = var7;
        }

        if (var8 != null && (var13 == null || var5.squaredDistanceTo(var8) < var5.squaredDistanceTo(var13))) {
            var13 = var8;
        }

        if (var9 != null && (var13 == null || var5.squaredDistanceTo(var9) < var5.squaredDistanceTo(var13))) {
            var13 = var9;
        }

        if (var10 != null && (var13 == null || var5.squaredDistanceTo(var10) < var5.squaredDistanceTo(var13))) {
            var13 = var10;
        }

        if (var11 != null && (var13 == null || var5.squaredDistanceTo(var11) < var5.squaredDistanceTo(var13))) {
            var13 = var11;
        }

        if (var12 != null && (var13 == null || var5.squaredDistanceTo(var12) < var5.squaredDistanceTo(var13))) {
            var13 = var12;
        }

        if (var13 == null) {
            return null;
        }

        byte var14 = -1;
        if (var13 == var7) {
            var14 = 4;
        }

        if (var13 == var8) {
            var14 = 5;
        }

        if (var13 == var9) {
            var14 = 0;
        }

        if (var13 == var10) {
            var14 = 1;
        }

        if (var13 == var11) {
            var14 = 2;
        }

        if (var13 == var12) {
            var14 = 3;
        }

        return new BlockHitResult(var2, var3, var4, var14, var13.offset(var2, var3, var4));
    }

    private boolean isVecWithinYZBounds(Vec3d var1) {
        return var1 == null
            ? false
            : var1.y >= this.boundingBoxMinY && var1.y <= this.boundingBoxMaxY && var1.z >= this.boundingBoxMinZ && var1.z <= this.boundingBoxMaxZ;
    }

    private boolean isVecWithinXZBounds(Vec3d var1) {
        return var1 == null
            ? false
            : var1.x >= this.boundingBoxMinX && var1.x <= this.boundingBoxMaxX && var1.z >= this.boundingBoxMinZ && var1.z <= this.boundingBoxMaxZ;
    }

    private boolean isVecWithinXYBounds(Vec3d var1) {
        return var1 == null
            ? false
            : var1.x >= this.boundingBoxMinX && var1.x <= this.boundingBoxMaxX && var1.y >= this.boundingBoxMinY && var1.y <= this.boundingBoxMaxY;
    }

    public void method_468(World var1, int var2, int var3, int var4, Explosion var5) {
    }

    @Environment(EnvType.CLIENT)
    public int method_479() {
        return 0;
    }

    public boolean method_4790(World var1, int var2, int var3, int var4, int var5, ItemStack var6) {
        return this.method_428(var1, var2, var3, var4, var5);
    }

    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        return this.canPlaceBlockAt(var1, var2, var3, var4);
    }

    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        return var5 == 0 || BLOCKS[var5].material.isReplaceable();
    }

    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return false;
    }

    public void method_437(World var1, int var2, int var3, int var4, Entity var5) {
    }

    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        return var9;
    }

    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
    }

    public void method_418(World var1, int var2, int var3, int var4, Entity var5, Vec3d var6) {
    }

    public void onRender(BlockView var1, int var2, int var3, int var4) {
    }

    /**
     * Returns the block's bounding box' minimum X value
     * @return Minimum X value
     */
    public final double getMinX() {
        return this.boundingBoxMinX;
    }

    /**
     * Returns the block's bounding box' minimum Y value
     * @return Minimum Y value
     */
    public final double getMaxX() {
        return this.boundingBoxMaxX;
    }

    /**
     * Returns the block's bounding box' minimum Z value
     * @return Minimum Z value
     */
    public final double getMinY() {
        return this.boundingBoxMinY;
    }

    /**
     * Returns the block's bounding box' maximum X value
     * @return Maximum X value
     */
    public final double getMaxY() {
        return this.boundingBoxMaxY;
    }

    /**
     * Returns the block's bounding box' maximum Y value
     * @return Maximum Y value
     */
    public final double getMinZ() {
        return this.boundingBoxMinZ;
    }

    /**
     * Returns the block's bounding box' maximum Z value
     * @return Maximum Z value
     */
    public final double getMaxZ() {
        return this.boundingBoxMaxZ;
    }

    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int method_459(int var1) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        return 16777215;
    }

    /**
     * Returns whether the current block emits a redstone signal.
     * Used by comparators, Redstone Blocks, etc.
     * @return Whether the current block emits a redstone signal
     */
    public boolean emitsRedstonePower() {
        return false;
    }

    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
    }

    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    /**
     * Sets the bounds for the BlockItem
     */
    public void setBlockItemBounds() {
    }

    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        var2.incrementStat(Stats.BLOCK_STATS[this.id], 1);
        var2.addExhaustion(0.025F);
        if (this.requiresSilkTouch() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var8 = this.method_448(var6);
            if (var8 != null) {
                this.method_422(var1, var3, var4, var5, var8);
            }
        } else {
            int var7 = EnchantmentHelper.getFortune(var2);
            this.canStayPlaced(var1, var3, var4, var5, var6, var7);
        }
    }

    protected boolean requiresSilkTouch() {
        return this.renderAsNormalBlock() && !this.blockEntity;
    }

    protected ItemStack method_448(int var1) {
        int var2 = 0;
        if (this.id >= 0 && this.id < Item.ITEMS.length && Item.ITEMS[this.id].isUnbreakable()) {
            var2 = var1;
        }

        return new ItemStack(this.id, 1, var2);
    }

    /**
     * Returns the number bonus drops for a block when broken.
     * @return Bonus drops for a block
     * 
     * @param id id
     * @param rand random object
     */
    public int getBonusDrops(int var1, Random var2) {
        return this.getDropCount(var2);
    }

    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return true;
    }

    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
    }

    public void method_4186(World var1, int var2, int var3, int var4, int var5) {
    }

    /**
     * Sets the block's localization key. Used in registering blocks.
     * @return The Current block
     * 
     * @param key the Translation key
     */
    public Block setTranslationKey(String var1) {
        this.translationKey = var1;
        return this;
    }

    /**
     * Translates and returns the translation key
     * @return Translated name
     */
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + ".name");
    }

    /**
     * Returns the block's translation key
     * @return Translation Key
     */
    public String getTranslationKey() {
        return "tile." + this.translationKey;
    }

    public boolean method_435(World var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    /**
     * Returns whether the current block should be tracked for stats
     * @return Whether the current block should be tracked for stats
     */
    public boolean hasStats() {
        return this.stats;
    }

    /**
     * Disables tracking by stats for the current block. Used in registering blocks.
     * @return The current block
     */
    protected Block disableStats() {
        this.stats = false;
        return this;
    }

    /**
     * Returns the block's piston interaction type, as provided by it's material.
     * @return Current block's piston interaction type
     */
    public int getPistonInteractionType() {
        return this.material.getPistonInteractionType();
    }

    @Environment(EnvType.CLIENT)
    public float method_465(BlockView var1, int var2, int var3, int var4) {
        return var1.isBlockSolid(var2, var3, var4) ? 0.2F : 1.0F;
    }

    public void method_417(World var1, int var2, int var3, int var4, Entity var5, float var6) {
    }

    public int method_463(World var1, int var2, int var3, int var4) {
        return this.method_431(var1.getBlockData(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    public int method_407(World var1, int var2, int var3, int var4) {
        return this.id;
    }

    /**
     * Appends ItemStacks to an itemgroup.
     * Only called on the client.
     */
    @Environment(EnvType.CLIENT)
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
    }

    /**
     * Returns the block's ItemGroup.
     * Only called on the client.
     * @return The Block's item group
     */
    @Environment(EnvType.CLIENT)
    public ItemGroup getItemGroup() {
        return this.itemGroup;
    }

    /**
     * Sets the block's ItemGroup. Used in registering blocks.
     * @return The current block
     * 
     * @param group the itemgroup that the block must be added to
     */
    public Block setItemGroup(ItemGroup var1) {
        this.itemGroup = var1;
        return this;
    }

    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
    }

    public void method_464(World var1, int var2, int var3, int var4, int var5) {
    }

    public void method_457(World var1, int var2, int var3, int var4) {
    }

    @Environment(EnvType.CLIENT)
    public boolean isFlowerPot() {
        return false;
    }

    /**
     * Returns whether the block's onScheduledTick should be called directly if ServerWorld.immediateUpdates is true, or to schedule it and call it later.
     * Used by Fire (with false) for some reason.
     */
    public boolean doImmediateUpdates() {
        return true;
    }

    /**
     * Returns whether the block should drop as an Item during an explosion.
     * @return Whether the block should drop as an item during an explosion
     * 
     * @param explosion the explosion that caused the block to break
     */
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return true;
    }

    public boolean is(int var1) {
        return this.id == var1;
    }

    public static boolean isEqual(int var0, int var1) {
        if (var0 == var1) {
            return true;
        } else {
            return var0 != 0 && var1 != 0 && BLOCKS[var0] != null && BLOCKS[var1] != null ? BLOCKS[var0].is(var1) : false;
        }
    }

    /**
     * Returns whether the block provides comparator output.
     * Used in blocks with entities like Chests and Droppers.
     * @return Whether the block provides comparator output
     */
    public boolean hasComparatorOutput() {
        return false;
    }

    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    protected Block method_5546(String var1) {
        this.textureName = var1;
        return this;
    }

    static {
        Item.ITEMS[WOOL.id] = new WoolItem(WOOL.id - 256).setName("cloth");
        Item.ITEMS[TAINTED_HARDENED_CLAY.id] = new WoolItem(TAINTED_HARDENED_CLAY.id - 256).setName("clayHardenedStained");
        Item.ITEMS[CARPET.id] = new WoolItem(CARPET.id - 256).setName("woolCarpet");
        Item.ITEMS[LOG.id] = new VariantBlockItem(LOG.id - 256, LOG, LogBlock.field_510).setName("log");
        Item.ITEMS[PLANKS.id] = new VariantBlockItem(PLANKS.id - 256, PLANKS, PlanksBlock.field_512).setName("wood");
        Item.ITEMS[MONSTER_EGG.id] = new VariantBlockItem(MONSTER_EGG.id - 256, MONSTER_EGG, InfestedBlock.field_329).setName("monsterStoneEgg");
        Item.ITEMS[STONE_BRICK.id] = new VariantBlockItem(STONE_BRICK.id - 256, STONE_BRICK, StoneBrickBlock.field_322).setName("stonebricksmooth");
        Item.ITEMS[SANDSTONE.id] = new VariantBlockItem(SANDSTONE.id - 256, SANDSTONE, SandstoneBlock.field_317).setName("sandStone");
        Item.ITEMS[QUARTZ_BLOCK.id] = new VariantBlockItem(QUARTZ_BLOCK.id - 256, QUARTZ_BLOCK, QuartzBlock.field_5581).setName("quartzBlock");
        Item.ITEMS[STONE_SLAB.id] = new StoneSlabItem(STONE_SLAB.id - 256, STONE_SLAB, DOUBLE_STONE_SLAB, false).setName("stoneSlab");
        Item.ITEMS[DOUBLE_STONE_SLAB.id] = new StoneSlabItem(DOUBLE_STONE_SLAB.id - 256, STONE_SLAB, DOUBLE_STONE_SLAB, true).setName("stoneSlab");
        Item.ITEMS[WOODEN_SLAB.id] = new StoneSlabItem(WOODEN_SLAB.id - 256, WOODEN_SLAB, DOUBLE_WOODEN_SLAB, false).setName("woodSlab");
        Item.ITEMS[DOUBLE_WOODEN_SLAB.id] = new StoneSlabItem(DOUBLE_WOODEN_SLAB.id - 256, WOODEN_SLAB, DOUBLE_WOODEN_SLAB, true).setName("woodSlab");
        Item.ITEMS[SAPLING.id] = new VariantBlockItem(SAPLING.id - 256, SAPLING, SaplingBlock.field_319).setName("sapling");
        Item.ITEMS[LEAVES.id] = new LeavesItem(LEAVES.id - 256).setName("leaves");
        Item.ITEMS[VINE.id] = new GrassBlockItem(VINE.id - 256, false);
        Item.ITEMS[TALLGRASS.id] = new GrassBlockItem(TALLGRASS.id - 256, true).setNamed(new String[]{"shrub", "grass", "fern"});
        Item.ITEMS[SNOW_LAYER.id] = new SnowLayerItem(SNOW_LAYER.id - 256, SNOW_LAYER);
        Item.ITEMS[LILY_PAD.id] = new LilyPadItem(LILY_PAD.id - 256);
        Item.ITEMS[PISTON.id] = new StickyPistonBlockItem(PISTON.id - 256);
        Item.ITEMS[STICKY_PISTON.id] = new StickyPistonBlockItem(STICKY_PISTON.id - 256);
        Item.ITEMS[COBBLESTONE_WALL.id] = new VariantBlockItem(COBBLESTONE_WALL.id - 256, COBBLESTONE_WALL, WallBlock.field_5016).setName("cobbleWall");
        Item.ITEMS[ANVIL_BLOCK.id] = new AnvilItem(ANVIL_BLOCK).setName("anvil");

        for (int var0 = 0; var0 < 256; var0++) {
            if (BLOCKS[var0] != null) {
                if (Item.ITEMS[var0] == null) {
                    Item.ITEMS[var0] = new BlockItem(var0 - 256);
                    BLOCKS[var0].method_477();
                }

                boolean var1 = false;
                if (var0 > 0 && BLOCKS[var0].getBlockType() == 10) {
                    var1 = true;
                }

                if (var0 > 0 && BLOCKS[var0] instanceof SlabBlock) {
                    var1 = true;
                }

                if (var0 == FARMLAND.id) {
                    var1 = true;
                }

                if (field_495[var0]) {
                    var1 = true;
                }

                if (field_494[var0] == 0) {
                    var1 = true;
                }

                field_498[var0] = var1;
            }
        }

        field_495[0] = true;
        Stats.method_2275();
    }

    @Environment(EnvType.CLIENT)
    protected String getTextureName() {
        return this.textureName == null ? "MISSING_ICON_TILE_" + this.id + "_" + this.translationKey : this.textureName;
    }

    @Environment(EnvType.CLIENT)
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName());
    }

    @Environment(EnvType.CLIENT)
    public String method_4798() {
        return null;
    }
}

