package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.AnvilItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ColoredBlockItem;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.LeavesItem;
import net.minecraft.item.LilyPadItem;
import net.minecraft.item.PistonBlockItem;
import net.minecraft.item.PlantBlockItem;
import net.minecraft.item.SlabItem;
import net.minecraft.item.SnowLayerItem;
import net.minecraft.item.VariantBlockItem;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class Block {
    private CreativeModeTab creativeModeTab;
    protected String spriteName;
    public static final Block__Sounds DEFAULT_SOUNDS = new Block__Sounds("stone", 1.0F, 1.0F);
    public static final Block__Sounds WOOD_SOUNDS = new Block__Sounds("wood", 1.0F, 1.0F);
    public static final Block__Sounds GRAVEL_SOUNDS = new Block__Sounds("gravel", 1.0F, 1.0F);
    public static final Block__Sounds GRASS_SOUNDS = new Block__Sounds("grass", 1.0F, 1.0F);
    public static final Block__Sounds STONE_SOUNDS = new Block__Sounds("stone", 1.0F, 1.0F);
    public static final Block__Sounds METAL_SOUNDS = new Block__Sounds("stone", 1.0F, 1.5F);
    public static final Block__Sounds GLASS_SOUNDS = new Block__96978149("stone", 1.0F, 1.0F);
    public static final Block__Sounds CLOTH_SOUNDS = new Block__Sounds("cloth", 1.0F, 1.0F);
    public static final Block__Sounds SAND_SOUNDS = new Block__Sounds("sand", 1.0F, 1.0F);
    public static final Block__Sounds SNOW_SOUNDS = new Block__Sounds("snow", 1.0F, 1.0F);
    public static final Block__Sounds LADDER_SOUNDS = new Block__48198598("ladder", 1.0F, 1.0F);
    public static final Block__Sounds ANVIL_SOUNDS = new Block__23487049("anvil", 0.3F, 1.0F);
    public static final Block[] BY_ID = new Block[4096];
    public static final boolean[] IS_SOLID_RENDER = new boolean[4096];
    public static final int[] OPACITIES = new int[4096];
    public static final boolean[] IS_TRANSLUCENT = new boolean[4096];
    public static final int[] LIGHT = new int[4096];
    public static boolean[] USES_NEIGHBOR_LIGHT = new boolean[4096];
    public static final Block STONE = new StoneBlock(1)
        .setStrength(1.5F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("stone")
        .setSpriteName("stone");
    public static final GrassBlock GRASS = (GrassBlock)new GrassBlock(2).setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("grass").setSpriteName("grass");
    public static final Block DIRT = new DirtBlock(3).setStrength(0.5F).setSounds(GRAVEL_SOUNDS).setKey("dirt").setSpriteName("dirt");
    public static final Block COBBLESTONE = new Block(4, Material.STONE)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("stonebrick")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("cobblestone");
    public static final Block PLANKS = new PlanksBlock(5)
        .setStrength(2.0F)
        .setBlastResistance(5.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("wood")
        .setSpriteName("planks");
    public static final Block SAPLING = new SaplingBlock(6).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("sapling").setSpriteName("sapling");
    public static final Block BEDROCK = new Block(7, Material.STONE)
        .setUnbreakable()
        .setBlastResistance(6000000.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("bedrock")
        .disableStats()
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("bedrock");
    public static final LiquidBlock FLOWING_WATER = (LiquidBlock)new FlowingLiquidBlock(8, Material.WATER)
        .setStrength(100.0F)
        .setOpacity(3)
        .setKey("water")
        .disableStats()
        .setSpriteName("water_flow");
    public static final Block WATER = new LiquidSourceBlock(9, Material.WATER)
        .setStrength(100.0F)
        .setOpacity(3)
        .setKey("water")
        .disableStats()
        .setSpriteName("water_still");
    public static final LiquidBlock FLOWING_LAVA = (LiquidBlock)new FlowingLiquidBlock(10, Material.LAVA)
        .setStrength(0.0F)
        .setLight(1.0F)
        .setKey("lava")
        .disableStats()
        .setSpriteName("lava_flow");
    public static final Block LAVA = new LiquidSourceBlock(11, Material.LAVA)
        .setStrength(100.0F)
        .setLight(1.0F)
        .setKey("lava")
        .disableStats()
        .setSpriteName("lava_still");
    public static final Block SAND = new FallingBlock(12).setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("sand").setSpriteName("sand");
    public static final Block GRAVEL = new GravelBlock(13).setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("gravel").setSpriteName("gravel");
    public static final Block GOLD_ORE = new OreBlock(14)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreGold")
        .setSpriteName("gold_ore");
    public static final Block IRON_ORE = new OreBlock(15)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreIron")
        .setSpriteName("iron_ore");
    public static final Block COAL_ORE = new OreBlock(16)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreCoal")
        .setSpriteName("coal_ore");
    public static final Block LOG = new LogBlock(17).setStrength(2.0F).setSounds(WOOD_SOUNDS).setKey("log").setSpriteName("log");
    public static final LeavesBlock LEAVES = (LeavesBlock)new LeavesBlock(18)
        .setStrength(0.2F)
        .setOpacity(1)
        .setSounds(GRASS_SOUNDS)
        .setKey("leaves")
        .setSpriteName("leaves");
    public static final Block SPONGE = new SpongeBlock(19).setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("sponge").setSpriteName("sponge");
    public static final Block GLASS = new GlassBlock(20, Material.GLASS, false)
        .setStrength(0.3F)
        .setSounds(GLASS_SOUNDS)
        .setKey("glass")
        .setSpriteName("glass");
    public static final Block LAPIS_ORE = new OreBlock(21)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreLapis")
        .setSpriteName("lapis_ore");
    public static final Block LAPIS_BLOCK = new Block(22, Material.STONE)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("blockLapis")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("lapis_block");
    public static final Block DISPENSER = new DispenserBlock(23).setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dispenser").setSpriteName("dispenser");
    public static final Block SANDSTONE = new SandstoneBlock(24).setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("sandStone").setSpriteName("sandstone");
    public static final Block NOTEBLOCK = new NoteBlock(25).setStrength(0.8F).setKey("musicBlock").setSpriteName("noteblock");
    public static final Block BED = new BedBlock(26).setStrength(0.2F).setKey("bed").disableStats().setSpriteName("bed");
    public static final Block POWERED_RAIL = new PoweredRailBlock(27)
        .setStrength(0.7F)
        .setSounds(METAL_SOUNDS)
        .setKey("goldenRail")
        .setSpriteName("rail_golden");
    public static final Block DETECTOR_RAIL = new DetectorRailBlock(28)
        .setStrength(0.7F)
        .setSounds(METAL_SOUNDS)
        .setKey("detectorRail")
        .setSpriteName("rail_detector");
    public static final PistonBaseBlock STICKY_PISTON = (PistonBaseBlock)new PistonBaseBlock(29, true).setKey("pistonStickyBase");
    public static final Block WEB = new CobwebBlock(30).setOpacity(1).setStrength(4.0F).setKey("web").setSpriteName("web");
    public static final TallPlantBlock TALLGRASS = (TallPlantBlock)new TallPlantBlock(31).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tallgrass");
    public static final DeadBushBlock DEADBUSH = (DeadBushBlock)new DeadBushBlock(32)
        .setStrength(0.0F)
        .setSounds(GRASS_SOUNDS)
        .setKey("deadbush")
        .setSpriteName("deadbush");
    public static final PistonBaseBlock PISTON = (PistonBaseBlock)new PistonBaseBlock(33, false).setKey("pistonBase");
    public static final PistonHeadBlock PISTON_HEAD = new PistonHeadBlock(34);
    public static final Block WOOL = new ColoredBlock(35, Material.WOOL)
        .setStrength(0.8F)
        .setSounds(CLOTH_SOUNDS)
        .setKey("cloth")
        .setSpriteName("wool_colored");
    public static final MovingBlock MOVING_BLOCK = new MovingBlock(36);
    public static final PlantBlock YELLOW_FLOWER = (PlantBlock)new PlantBlock(37)
        .setStrength(0.0F)
        .setSounds(GRASS_SOUNDS)
        .setKey("flower")
        .setSpriteName("flower_dandelion");
    public static final PlantBlock RED_FLOWER = (PlantBlock)new PlantBlock(38)
        .setStrength(0.0F)
        .setSounds(GRASS_SOUNDS)
        .setKey("rose")
        .setSpriteName("flower_rose");
    public static final PlantBlock BROWN_MUSHROOM = (PlantBlock)new MushroomPlantBlock(39)
        .setStrength(0.0F)
        .setSounds(GRASS_SOUNDS)
        .setLight(0.125F)
        .setKey("mushroom")
        .setSpriteName("mushroom_brown");
    public static final PlantBlock RED_MUSHROOM = (PlantBlock)new MushroomPlantBlock(40)
        .setStrength(0.0F)
        .setSounds(GRASS_SOUNDS)
        .setKey("mushroom")
        .setSpriteName("mushroom_red");
    public static final Block GOLD_BLOCK = new MineralBlock(41)
        .setStrength(3.0F)
        .setBlastResistance(10.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("blockGold")
        .setSpriteName("gold_block");
    public static final Block IRON_BLOCK = new MineralBlock(42)
        .setStrength(5.0F)
        .setBlastResistance(10.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("blockIron")
        .setSpriteName("iron_block");
    public static final SlabBlock DOUBLE_STONE_SLAB = (SlabBlock)new StoneSlabBlock(43, true)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("stoneSlab");
    public static final SlabBlock STONE_SLAB = (SlabBlock)new StoneSlabBlock(44, false)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("stoneSlab");
    public static final Block BRICKS = new Block(45, Material.STONE)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("brick")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("brick");
    public static final Block TNT = new TntBlock(46).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tnt").setSpriteName("tnt");
    public static final Block BOOKSHELF = new BookshelfBlock(47).setStrength(1.5F).setSounds(WOOD_SOUNDS).setKey("bookshelf").setSpriteName("bookshelf");
    public static final Block MOSSY_COBBLESTONE = new Block(48, Material.STONE)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("stoneMoss")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("cobblestone_mossy");
    public static final Block OBSIDIAN = new ObsidianBlock(49)
        .setStrength(50.0F)
        .setBlastResistance(2000.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("obsidian")
        .setSpriteName("obsidian");
    public static final Block TORCH = new TorchBlock(50).setStrength(0.0F).setLight(0.9375F).setSounds(WOOD_SOUNDS).setKey("torch").setSpriteName("torch_on");
    public static final FireBlock FIRE = (FireBlock)new FireBlock(51)
        .setStrength(0.0F)
        .setLight(1.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("fire")
        .disableStats()
        .setSpriteName("fire");
    public static final Block MOB_SPAWNER = new MobSpawnerBlock(52)
        .setStrength(5.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("mobSpawner")
        .disableStats()
        .setSpriteName("mob_spawner");
    public static final Block OAK_STAIRS = new StairsBlock(53, PLANKS, 0).setKey("stairsWood");
    public static final ChestBlock CHEST = (ChestBlock)new ChestBlock(54, 0).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chest");
    public static final RedstoneWireBlock REDSTONE_WIRE = (RedstoneWireBlock)new RedstoneWireBlock(55)
        .setStrength(0.0F)
        .setSounds(DEFAULT_SOUNDS)
        .setKey("redstoneDust")
        .disableStats()
        .setSpriteName("redstone_dust");
    public static final Block DIAMOND_ORE = new OreBlock(56)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreDiamond")
        .setSpriteName("diamond_ore");
    public static final Block DIAMOND_BLOCK = new MineralBlock(57)
        .setStrength(5.0F)
        .setBlastResistance(10.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("blockDiamond")
        .setSpriteName("diamond_block");
    public static final Block CRAFTING_TABLE = new CraftingTableBlock(58)
        .setStrength(2.5F)
        .setSounds(WOOD_SOUNDS)
        .setKey("workbench")
        .setSpriteName("crafting_table");
    public static final Block WHEAT = new WheatBlock(59).setKey("crops").setSpriteName("wheat");
    public static final Block FARMLAND = new FarmlandBlock(60).setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("farmland").setSpriteName("farmland");
    public static final Block FURNACE = new FurnaceBlock(61, false)
        .setStrength(3.5F)
        .setSounds(STONE_SOUNDS)
        .setKey("furnace")
        .setCreativeModeTab(CreativeModeTab.DECORATIONS);
    public static final Block LIT_FURNACE = new FurnaceBlock(62, true).setStrength(3.5F).setSounds(STONE_SOUNDS).setLight(0.875F).setKey("furnace");
    public static final Block STANDING_SIGN = new SignBlock(63, SignBlockEntity.class, true)
        .setStrength(1.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("sign")
        .disableStats();
    public static final Block WOODEN_DOOR = new DoorBlock(64, Material.WOOD)
        .setStrength(3.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("doorWood")
        .disableStats()
        .setSpriteName("door_wood");
    public static final Block LADDER = new LadderBlock(65).setStrength(0.4F).setSounds(LADDER_SOUNDS).setKey("ladder").setSpriteName("ladder");
    public static final Block RAIL = new RailBlock(66).setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("rail").setSpriteName("rail_normal");
    public static final Block STONE_STAIRS = new StairsBlock(67, COBBLESTONE, 0).setKey("stairsStone");
    public static final Block WALL_SIGN = new SignBlock(68, SignBlockEntity.class, false)
        .setStrength(1.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("sign")
        .disableStats();
    public static final Block LEVER = new LeverBlock(69).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("lever").setSpriteName("lever");
    public static final Block STONE_PRESSURE_PLATE = new PressurePlateBlock(70, "stone", Material.STONE, PressurePlateBlock__ActivationRule.MOBS)
        .setStrength(0.5F)
        .setSounds(STONE_SOUNDS)
        .setKey("pressurePlate");
    public static final Block IRON_DOOR = new DoorBlock(71, Material.IRON)
        .setStrength(5.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("doorIron")
        .disableStats()
        .setSpriteName("door_iron");
    public static final Block WOODEN_PRESSURE_PLATE = new PressurePlateBlock(72, "planks_oak", Material.WOOD, PressurePlateBlock__ActivationRule.EVERYTHING)
        .setStrength(0.5F)
        .setSounds(WOOD_SOUNDS)
        .setKey("pressurePlate");
    public static final Block REDSTONE_ORE = new RedstoneOreBlock(73, false)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreRedstone")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("redstone_ore");
    public static final Block LIT_REDSTONE_ORE = new RedstoneOreBlock(74, true)
        .setLight(0.625F)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreRedstone")
        .setSpriteName("redstone_ore");
    public static final Block UNLIT_REDSTONE_TORCH = new RedstoneTorchBlock(75, false)
        .setStrength(0.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("notGate")
        .setSpriteName("redstone_torch_off");
    public static final Block REDSTONE_TORCH = new RedstoneTorchBlock(76, true)
        .setStrength(0.0F)
        .setLight(0.5F)
        .setSounds(WOOD_SOUNDS)
        .setKey("notGate")
        .setCreativeModeTab(CreativeModeTab.REDSTONE)
        .setSpriteName("redstone_torch_on");
    public static final Block STONE_BUTTON = new StoneButtonBlock(77).setStrength(0.5F).setSounds(STONE_SOUNDS).setKey("button");
    public static final Block SNOW_LAYER = new SnowLayerBlock(78).setStrength(0.1F).setSounds(SNOW_SOUNDS).setKey("snow").setOpacity(0).setSpriteName("snow");
    public static final Block ICE = new IceBlock(79).setStrength(0.5F).setOpacity(3).setSounds(GLASS_SOUNDS).setKey("ice").setSpriteName("ice");
    public static final Block SNOW = new SnowBlock(80).setStrength(0.2F).setSounds(SNOW_SOUNDS).setKey("snow").setSpriteName("snow");
    public static final Block CACTUS = new CactusBlock(81).setStrength(0.4F).setSounds(CLOTH_SOUNDS).setKey("cactus").setSpriteName("cactus");
    public static final Block CLAY = new ClayBlock(82).setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("clay").setSpriteName("clay");
    public static final Block REEDS = new SugarCaneBlock(83).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("reeds").disableStats().setSpriteName("reeds");
    public static final Block JUKEBOX = new JukeboxBlock(84)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("jukebox")
        .setSpriteName("jukebox");
    public static final Block FENCE = new FenceBlock(85, "planks_oak", Material.WOOD)
        .setStrength(2.0F)
        .setBlastResistance(5.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("fence");
    public static final Block PUMPKIN = new PumpkinBlock(86, false).setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("pumpkin").setSpriteName("pumpkin");
    public static final Block NETHERRACK = new NetherrackBlock(87).setStrength(0.4F).setSounds(STONE_SOUNDS).setKey("hellrock").setSpriteName("netherrack");
    public static final Block SOUL_SAND = new SoulSandBlock(88).setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("hellsand").setSpriteName("soul_sand");
    public static final Block GLOWSTONE = new GlowstoneBlock(89, Material.GLASS)
        .setStrength(0.3F)
        .setSounds(GLASS_SOUNDS)
        .setLight(1.0F)
        .setKey("lightgem")
        .setSpriteName("glowstone");
    public static final PortalBlock NETHER_PORTAL = (PortalBlock)new PortalBlock(90)
        .setStrength(-1.0F)
        .setSounds(GLASS_SOUNDS)
        .setLight(0.75F)
        .setKey("portal")
        .setSpriteName("portal");
    public static final Block LIT_PUMPKIN = new PumpkinBlock(91, true)
        .setStrength(1.0F)
        .setSounds(WOOD_SOUNDS)
        .setLight(1.0F)
        .setKey("litpumpkin")
        .setSpriteName("pumpkin");
    public static final Block CAKE = new CakeBlock(92).setStrength(0.5F).setSounds(CLOTH_SOUNDS).setKey("cake").disableStats().setSpriteName("cake");
    public static final RepeaterBlock REPEATER = (RepeaterBlock)new RepeaterBlock(93, false)
        .setStrength(0.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("diode")
        .disableStats()
        .setSpriteName("repeater_off");
    public static final RepeaterBlock POWERED_REPEATER = (RepeaterBlock)new RepeaterBlock(94, true)
        .setStrength(0.0F)
        .setLight(0.625F)
        .setSounds(WOOD_SOUNDS)
        .setKey("diode")
        .disableStats()
        .setSpriteName("repeater_on");
    public static final Block CHEST_LOCKED_APRIL_FOOLS = new AprilFoolsChestBlock(95)
        .setStrength(0.0F)
        .setLight(1.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("lockedchest")
        .setTicksRandomly(true);
    public static final Block TRAPDOOR = new TrapdoorBlock(96, Material.WOOD)
        .setStrength(3.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("trapdoor")
        .disableStats()
        .setSpriteName("trapdoor");
    public static final Block MONSTER_EGG = new InfestedBlock(97).setStrength(0.75F).setKey("monsterStoneEgg");
    public static final Block STONE_BRICKS = new StonebrickBlock(98)
        .setStrength(1.5F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("stonebricksmooth")
        .setSpriteName("stonebrick");
    public static final Block BROWN_MUSHROOM_BLOCK = new MushroomBlock(99, Material.WOOD, 0)
        .setStrength(0.2F)
        .setSounds(WOOD_SOUNDS)
        .setKey("mushroom")
        .setSpriteName("mushroom_block");
    public static final Block RED_MUSHROOM_BLOCK = new MushroomBlock(100, Material.WOOD, 1)
        .setStrength(0.2F)
        .setSounds(WOOD_SOUNDS)
        .setKey("mushroom")
        .setSpriteName("mushroom_block");
    public static final Block IRON_BARS = new PaneBlock(101, "iron_bars", "iron_bars", Material.IRON, true)
        .setStrength(5.0F)
        .setBlastResistance(10.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("fenceIron");
    public static final Block GLASS_PANE = new PaneBlock(102, "glass", "glass_pane_top", Material.GLASS, false)
        .setStrength(0.3F)
        .setSounds(GLASS_SOUNDS)
        .setKey("thinGlass");
    public static final Block MELON_BLOCK = new MelonBlock(103).setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("melon").setSpriteName("melon");
    public static final Block PUMPKIN_STEM = new StemBlock(104, PUMPKIN)
        .setStrength(0.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("pumpkinStem")
        .setSpriteName("pumpkin_stem");
    public static final Block MELON_STEM = new StemBlock(105, MELON_BLOCK)
        .setStrength(0.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("pumpkinStem")
        .setSpriteName("melon_stem");
    public static final Block VINE = new VineBlock(106).setStrength(0.2F).setSounds(GRASS_SOUNDS).setKey("vine").setSpriteName("vine");
    public static final Block FENCE_GATE = new FenceGateBlock(107).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("fenceGate");
    public static final Block BRICK_STAIRS = new StairsBlock(108, BRICKS, 0).setKey("stairsBrick");
    public static final Block STONE_BRICK_STAIRS = new StairsBlock(109, STONE_BRICKS, 0).setKey("stairsStoneBrickSmooth");
    public static final MyceliumBlock MYCELIUM = (MyceliumBlock)new MyceliumBlock(110)
        .setStrength(0.6F)
        .setSounds(GRASS_SOUNDS)
        .setKey("mycel")
        .setSpriteName("mycelium");
    public static final Block LILY_PAD = new LilyPadBlock(111).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("waterlily").setSpriteName("waterlily");
    public static final Block NETHER_BRICKS = new Block(112, Material.STONE)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("netherBrick")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("nether_brick");
    public static final Block NETHER_BRICK_FENCE = new FenceBlock(113, "nether_brick", Material.STONE)
        .setStrength(2.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("netherFence");
    public static final Block NETHER_BRICK_STAIRS = new StairsBlock(114, NETHER_BRICKS, 0).setKey("stairsNetherBrick");
    public static final Block NETHER_WART = new NetherWartBlock(115).setKey("netherStalk").setSpriteName("nether_wart");
    public static final Block ENCHANTING_TABLE = new EnchantingTableBlock(116)
        .setStrength(5.0F)
        .setBlastResistance(2000.0F)
        .setKey("enchantmentTable")
        .setSpriteName("enchanting_table");
    public static final Block BREWING_STAND = new BrewingStandBlock(117)
        .setStrength(0.5F)
        .setLight(0.125F)
        .setKey("brewingStand")
        .setSpriteName("brewing_stand");
    public static final CauldronBlock CAULDRON = (CauldronBlock)new CauldronBlock(118).setStrength(2.0F).setKey("cauldron").setSpriteName("cauldron");
    public static final Block END_PORTAL = new EndPortalBlock(119, Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F);
    public static final Block END_PORTAL_FRAME = new EndPortalFrameBlock(120)
        .setSounds(GLASS_SOUNDS)
        .setLight(0.125F)
        .setStrength(-1.0F)
        .setKey("endPortalFrame")
        .setBlastResistance(6000000.0F)
        .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        .setSpriteName("endframe");
    public static final Block END_STONE = new Block(121, Material.STONE)
        .setStrength(3.0F)
        .setBlastResistance(15.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("whiteStone")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("end_stone");
    public static final Block DRAGON_EGG = new DragonEggBlock(122)
        .setStrength(3.0F)
        .setBlastResistance(15.0F)
        .setSounds(STONE_SOUNDS)
        .setLight(0.125F)
        .setKey("dragonEgg")
        .setSpriteName("dragon_egg");
    public static final Block REDSTONE_LAMP = new RedstoneLampBlock(123, false)
        .setStrength(0.3F)
        .setSounds(GLASS_SOUNDS)
        .setKey("redstoneLight")
        .setCreativeModeTab(CreativeModeTab.REDSTONE)
        .setSpriteName("redstone_lamp_off");
    public static final Block LIT_REDSTONE_LAMP = new RedstoneLampBlock(124, true)
        .setStrength(0.3F)
        .setSounds(GLASS_SOUNDS)
        .setKey("redstoneLight")
        .setSpriteName("redstone_lamp_on");
    public static final SlabBlock DOUBLE_WOODEN_SLAB = (SlabBlock)new WoodenSlabBlock(125, true)
        .setStrength(2.0F)
        .setBlastResistance(5.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("woodSlab");
    public static final SlabBlock WOODEN_SLAB = (SlabBlock)new WoodenSlabBlock(126, false)
        .setStrength(2.0F)
        .setBlastResistance(5.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("woodSlab");
    public static final Block COCOA = new CocoaBlock(127)
        .setStrength(0.2F)
        .setBlastResistance(5.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("cocoa")
        .setSpriteName("cocoa");
    public static final Block SANDSTONE_STAIRS = new StairsBlock(128, SANDSTONE, 0).setKey("stairsSandStone");
    public static final Block EMERALD_ORE = new OreBlock(129)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("oreEmerald")
        .setSpriteName("emerald_ore");
    public static final Block ENDER_CHEST = new EnderChestBlock(130)
        .setStrength(22.5F)
        .setBlastResistance(1000.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("enderChest")
        .setLight(0.5F);
    public static final TripwireHookBlock TRIPWIRE_HOOK = (TripwireHookBlock)new TripwireHookBlock(131)
        .setKey("tripWireSource")
        .setSpriteName("trip_wire_source");
    public static final Block TRIPWIRE = new TripwireBlock(132).setKey("tripWire").setSpriteName("trip_wire");
    public static final Block EMERALD_BLOCK = new MineralBlock(133)
        .setStrength(5.0F)
        .setBlastResistance(10.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("blockEmerald")
        .setSpriteName("emerald_block");
    public static final Block SPRUCE_STAIRS = new StairsBlock(134, PLANKS, 1).setKey("stairsWoodSpruce");
    public static final Block BIRCH_STAIRS = new StairsBlock(135, PLANKS, 2).setKey("stairsWoodBirch");
    public static final Block JUNGLE_STAIRS = new StairsBlock(136, PLANKS, 3).setKey("stairsWoodJungle");
    public static final Block COMMAND_BLOCK = new CommandBlock(137)
        .setUnbreakable()
        .setBlastResistance(6000000.0F)
        .setKey("commandBlock")
        .setSpriteName("command_block");
    public static final BeaconBlock BEACON = (BeaconBlock)new BeaconBlock(138).setKey("beacon").setLight(1.0F).setSpriteName("beacon");
    public static final Block COBBLESTONE_WALL = new WallBlock(139, COBBLESTONE).setKey("cobbleWall");
    public static final Block FLOWER_POT = new FlowerPotBlock(140).setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("flowerPot").setSpriteName("flower_pot");
    public static final Block CARROTS = new CarrotsBlock(141).setKey("carrots").setSpriteName("carrots");
    public static final Block POTATOES = new PotatoesBlock(142).setKey("potatoes").setSpriteName("potatoes");
    public static final Block WOODEN_BUTTON = new WoodenButtonBlock(143).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("button");
    public static final Block SKULL = new SkullBlock(144).setStrength(1.0F).setSounds(STONE_SOUNDS).setKey("skull").setSpriteName("skull");
    public static final Block ANVIL = new AnvilBlock(145).setStrength(5.0F).setSounds(ANVIL_SOUNDS).setBlastResistance(2000.0F).setKey("anvil");
    public static final Block TRAPPED_CHEST = new ChestBlock(146, 1).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chestTrap");
    public static final Block LIGHT_WEIGHTED_PRESSURE_PLATE = new WeightedPressurePlateBlock(147, "gold_block", Material.IRON, 64)
        .setStrength(0.5F)
        .setSounds(WOOD_SOUNDS)
        .setKey("weightedPlate_light");
    public static final Block HEAVY_WEIGHTED_PRESSURE_PLATE = new WeightedPressurePlateBlock(148, "iron_block", Material.IRON, 640)
        .setStrength(0.5F)
        .setSounds(WOOD_SOUNDS)
        .setKey("weightedPlate_heavy");
    public static final ComparatorBlock COMPARATOR = (ComparatorBlock)new ComparatorBlock(149, false)
        .setStrength(0.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("comparator")
        .disableStats()
        .setSpriteName("comparator_off");
    public static final ComparatorBlock POWERED_COMPARATOR = (ComparatorBlock)new ComparatorBlock(150, true)
        .setStrength(0.0F)
        .setLight(0.625F)
        .setSounds(WOOD_SOUNDS)
        .setKey("comparator")
        .disableStats()
        .setSpriteName("comparator_on");
    public static final DaylightDetectorBlock DAYLIGHT_DETECTOR = (DaylightDetectorBlock)new DaylightDetectorBlock(151)
        .setStrength(0.2F)
        .setSounds(WOOD_SOUNDS)
        .setKey("daylightDetector")
        .setSpriteName("daylight_detector");
    public static final Block REDSTONE_BLOCK = new RedstoneBlock(152)
        .setStrength(5.0F)
        .setBlastResistance(10.0F)
        .setSounds(METAL_SOUNDS)
        .setKey("blockRedstone")
        .setSpriteName("redstone_block");
    public static final Block QUARTZ_ORE = new OreBlock(153)
        .setStrength(3.0F)
        .setBlastResistance(5.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("netherquartz")
        .setSpriteName("quartz_ore");
    public static final HopperBlock HOPPER = (HopperBlock)new HopperBlock(154)
        .setStrength(3.0F)
        .setBlastResistance(8.0F)
        .setSounds(WOOD_SOUNDS)
        .setKey("hopper")
        .setSpriteName("hopper");
    public static final Block QUARTZ_BLOCK = new QuartzBlock(155).setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("quartzBlock").setSpriteName("quartz_block");
    public static final Block QUARTZ_STAIRS = new StairsBlock(156, QUARTZ_BLOCK, 0).setKey("stairsQuartz");
    public static final Block ACTIVATOR_RAIL = new PoweredRailBlock(157)
        .setStrength(0.7F)
        .setSounds(METAL_SOUNDS)
        .setKey("activatorRail")
        .setSpriteName("rail_activator");
    public static final Block DROPPER = new DropperBlock(158).setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dropper").setSpriteName("dropper");
    public static final Block STAINED_HARDENED_CLAY = new ColoredBlock(159, Material.STONE)
        .setStrength(1.25F)
        .setBlastResistance(7.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("clayHardenedStained")
        .setSpriteName("hardened_clay_stained");
    public static final Block HAY = new HayBlock(170)
        .setStrength(0.5F)
        .setSounds(GRASS_SOUNDS)
        .setKey("hayBlock")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("hay_block");
    public static final Block CARPET = new CarpetBlock(171).setStrength(0.1F).setSounds(CLOTH_SOUNDS).setKey("woolCarpet").setOpacity(0);
    public static final Block HARDENED_CLAY = new Block(172, Material.STONE)
        .setStrength(1.25F)
        .setBlastResistance(7.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("clayHardened")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("hardened_clay");
    public static final Block COAL_BLOCK = new Block(173, Material.STONE)
        .setStrength(5.0F)
        .setBlastResistance(10.0F)
        .setSounds(STONE_SOUNDS)
        .setKey("blockCoal")
        .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        .setSpriteName("coal_block");
    public final int id;
    protected float miningTime;
    protected float blastResistance;
    protected boolean f_12284928 = true;
    protected boolean stats = true;
    protected boolean ticksRandomly;
    protected boolean hasBlockEntity;
    protected double minX;
    protected double minY;
    protected double minZ;
    protected double maxX;
    protected double maxY;
    protected double maxZ;
    public Block__Sounds sounds = DEFAULT_SOUNDS;
    public float gravity = 1.0F;
    public final Material material;
    public float slipperiness = 0.6F;
    private String key;
    @Environment(EnvType.CLIENT)
    protected Sprite sprite;

    protected Block(int var1, Material var2) {
        if (BY_ID[var1] != null) {
            throw new IllegalArgumentException("Slot " + var1 + " is already occupied by " + BY_ID[var1] + " when adding " + this);
        }

        this.material = var2;
        BY_ID[var1] = this;
        this.id = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        IS_SOLID_RENDER[var1] = this.isSolidRender();
        OPACITIES[var1] = this.isSolidRender() ? 255 : 0;
        IS_TRANSLUCENT[var1] = !var2.isOpaque();
    }

    protected void init() {
    }

    protected Block setSounds(Block__Sounds var1) {
        this.sounds = var1;
        return this;
    }

    protected Block setOpacity(int var1) {
        OPACITIES[this.id] = var1;
        return this;
    }

    protected Block setLight(float var1) {
        LIGHT[this.id] = (int)(15.0F * var1);
        return this;
    }

    protected Block setBlastResistance(float var1) {
        this.blastResistance = var1 * 3.0F;
        return this;
    }

    public static boolean isSolid(int var0) {
        Block var1 = BY_ID[var0];
        return var1 == null ? false : var1.material.isSolidBlocking() && var1.isCube() && !var1.isSignalSource();
    }

    public boolean isCube() {
        return true;
    }

    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return !this.material.blocksMovement();
    }

    public int getRenderType() {
        return 0;
    }

    protected Block setStrength(float var1) {
        this.miningTime = var1;
        if (this.blastResistance < var1 * 5.0F) {
            this.blastResistance = var1 * 5.0F;
        }

        return this;
    }

    protected Block setUnbreakable() {
        this.setStrength(-1.0F);
        return this;
    }

    public float getMiningTime(World var1, int var2, int var3, int var4) {
        return this.miningTime;
    }

    protected Block setTicksRandomly(boolean var1) {
        this.ticksRandomly = var1;
        return this;
    }

    public boolean ticksRandomly() {
        return this.ticksRandomly;
    }

    public boolean hasBlockEntity() {
        return this.hasBlockEntity;
    }

    protected final void setShape(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.minX = var1;
        this.minY = var2;
        this.minZ = var3;
        this.maxX = var4;
        this.maxY = var5;
        this.maxZ = var6;
    }

    @Environment(EnvType.CLIENT)
    public float getBrightness(WorldView var1, int var2, int var3, int var4) {
        return var1.getBrightness(var2, var3, var4, LIGHT[var1.getBlock(var2, var3, var4)]);
    }

    @Environment(EnvType.CLIENT)
    public int getLightColor(WorldView var1, int var2, int var3, int var4) {
        return var1.getLightColor(var2, var3, var4, LIGHT[var1.getBlock(var2, var3, var4)]);
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 0 && this.minY > 0.0) {
            return true;
        } else if (var5 == 1 && this.maxY < 1.0) {
            return true;
        } else if (var5 == 2 && this.minZ > 0.0) {
            return true;
        } else if (var5 == 3 && this.maxZ < 1.0) {
            return true;
        } else if (var5 == 4 && this.minX > 0.0) {
            return true;
        } else {
            return var5 == 5 && this.maxX < 1.0 ? true : !var1.isSolidRender(var2, var3, var4);
        }
    }

    public boolean isFaceSolid(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getMaterial(var2, var3, var4).isSolid();
    }

    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        Box var8 = this.getCollisionShape(var1, var2, var3, var4);
        if (var8 != null && var5.intersects(var8)) {
            var6.add(var8);
        }
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        return this.getSprite(var5, var1.getBlockMetadata(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(int var1, int var2) {
        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    public final Sprite getSprite(int var1) {
        return this.getSprite(var1, 0);
    }

    @Environment(EnvType.CLIENT)
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        return Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + this.maxY, var4 + this.maxZ);
    }

    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + this.maxY, var4 + this.maxZ);
    }

    public boolean isSolidRender() {
        return true;
    }

    public boolean canRayTrace(int var1, boolean var2) {
        return this.canRayTrace();
    }

    public boolean canRayTrace() {
        return true;
    }

    public void tick(World var1, int var2, int var3, int var4, Random var5) {
    }

    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
    }

    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
    }

    public int getTickRate(World var1) {
        return 10;
    }

    public void onAdded(World var1, int var2, int var3, int var4) {
    }

    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public int getBaseDropCount(Random var1) {
        return 1;
    }

    public int getDropItem(int var1, Random var2, int var3) {
        return this.id;
    }

    public float getMiningSpeed(PlayerEntity var1, World var2, int var3, int var4, int var5) {
        float var6 = this.getMiningTime(var2, var3, var4, var5);
        if (var6 < 0.0F) {
            return 0.0F;
        } else {
            return !var1.canMineBlock(this) ? var1.getMiningSpeed(this, false) / var6 / 100.0F : var1.getMiningSpeed(this, true) / var6 / 30.0F;
        }
    }

    public final void dropItems(World var1, int var2, int var3, int var4, int var5, int var6) {
        this.dropItems(var1, var2, var3, var4, var5, 1.0F, var6);
    }

    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isMultiplayer) {
            int var8 = this.getDropCount(var7, var1.random);

            for (int var9 = 0; var9 < var8; var9++) {
                if (!(var1.random.nextFloat() > var6)) {
                    int var10 = this.getDropItem(var5, var1.random, var7);
                    if (var10 > 0) {
                        this.dropItem(var1, var2, var3, var4, new ItemStack(var10, 1, this.getDropItemMetadata(var5)));
                    }
                }
            }
        }
    }

    protected void dropItem(World var1, int var2, int var3, int var4, ItemStack var5) {
        if (!var1.isMultiplayer && var1.getGameRules().getBoolean("doTileDrops")) {
            float var6 = 0.7F;
            double var7 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
            double var9 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
            double var11 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
            ItemEntity var13 = new ItemEntity(var1, var2 + var7, var3 + var9, var4 + var11, var5);
            var13.pickUpDelay = 10;
            var1.addEntity(var13);
        }
    }

    protected void dropXp(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            while (var5 > 0) {
                int var6 = ExperienceOrbEntity.roundSize(var5);
                var5 -= var6;
                var1.addEntity(new ExperienceOrbEntity(var1, var2 + 0.5, var3 + 0.5, var4 + 0.5, var6));
            }
        }
    }

    public int getDropItemMetadata(int var1) {
        return 0;
    }

    public float getBlastResistance(Entity var1) {
        return this.blastResistance / 5.0F;
    }

    public HitResult rayTrace(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.updateShape(var1, var2, var3, var4);
        var5 = var5.add(-var2, -var3, -var4);
        var6 = var6.add(-var2, -var3, -var4);
        Vec3d var7 = var5.intermediateWithX(var6, this.minX);
        Vec3d var8 = var5.intermediateWithX(var6, this.maxX);
        Vec3d var9 = var5.intermediateWithY(var6, this.minY);
        Vec3d var10 = var5.intermediateWithY(var6, this.maxY);
        Vec3d var11 = var5.intermediateWithZ(var6, this.minZ);
        Vec3d var12 = var5.intermediateWithZ(var6, this.maxZ);
        if (!this.containsX(var7)) {
            var7 = null;
        }

        if (!this.containsX(var8)) {
            var8 = null;
        }

        if (!this.containsY(var9)) {
            var9 = null;
        }

        if (!this.containsY(var10)) {
            var10 = null;
        }

        if (!this.containsZ(var11)) {
            var11 = null;
        }

        if (!this.containsZ(var12)) {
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

        return new HitResult(var2, var3, var4, var14, var13.add(var2, var3, var4));
    }

    private boolean containsX(Vec3d var1) {
        return var1 == null ? false : var1.y >= this.minY && var1.y <= this.maxY && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean containsY(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.z >= this.minZ && var1.z <= this.maxZ;
    }

    private boolean containsZ(Vec3d var1) {
        return var1 == null ? false : var1.x >= this.minX && var1.x <= this.maxX && var1.y >= this.minY && var1.y <= this.maxY;
    }

    public void onExploded(World var1, int var2, int var3, int var4, Explosion var5) {
    }

    @Environment(EnvType.CLIENT)
    public int getRenderLayer() {
        return 0;
    }

    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5, ItemStack var6) {
        return this.canBePlaced(var1, var2, var3, var4, var5);
    }

    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        return this.canBePlaced(var1, var2, var3, var4);
    }

    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        return var5 == 0 || BY_ID[var5].material.isReplaceable();
    }

    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return false;
    }

    public void onSteppedOn(World var1, int var2, int var3, int var4, Entity var5) {
    }

    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        return var9;
    }

    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
    }

    public void applyMaterialDrag(World var1, int var2, int var3, int var4, Entity var5, Vec3d var6) {
    }

    public void updateShape(WorldView var1, int var2, int var3, int var4) {
    }

    public final double getMinX() {
        return this.minX;
    }

    public final double getMaxX() {
        return this.maxX;
    }

    public final double getMinY() {
        return this.minY;
    }

    public final double getMaxY() {
        return this.maxY;
    }

    public final double getMinZ() {
        return this.minZ;
    }

    public final double getMaxZ() {
        return this.maxZ;
    }

    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(int var1) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        return 16777215;
    }

    public boolean isSignalSource() {
        return false;
    }

    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
    }

    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    public void resetShape() {
    }

    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        var2.incrementStat(Stats.BLOCKS_MINED[this.id], 1);
        var2.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var8 = this.getSilkTouchDrop(var6);
            if (var8 != null) {
                this.dropItem(var1, var3, var4, var5, var8);
            }
        } else {
            int var7 = EnchantmentHelper.getFortuneLevel(var2);
            this.dropItems(var1, var3, var4, var5, var6, var7);
        }
    }

    protected boolean hasSilkTouchDrops() {
        return this.isCube() && !this.hasBlockEntity;
    }

    protected ItemStack getSilkTouchDrop(int var1) {
        int var2 = 0;
        if (this.id >= 0 && this.id < Item.BY_ID.length && Item.BY_ID[this.id].hasCustomData()) {
            var2 = var1;
        }

        return new ItemStack(this.id, 1, var2);
    }

    public int getDropCount(int var1, Random var2) {
        return this.getBaseDropCount(var2);
    }

    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return true;
    }

    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
    }

    public void onPlaced(World var1, int var2, int var3, int var4, int var5) {
    }

    public Block setKey(String var1) {
        this.key = var1;
        return this;
    }

    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".name");
    }

    public String getTranslationKey() {
        return "tile." + this.key;
    }

    public boolean doEvent(World var1, int var2, int var3, int var4, int var5, int var6) {
        return false;
    }

    public boolean hasStats() {
        return this.stats;
    }

    protected Block disableStats() {
        this.stats = false;
        return this;
    }

    public int getPistonMoveBehavior() {
        return this.material.getPistonMoveBehavior();
    }

    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLight(WorldView var1, int var2, int var3, int var4) {
        return var1.isSolidBlock(var2, var3, var4) ? 0.2F : 1.0F;
    }

    public void onFallenOn(World var1, int var2, int var3, int var4, Entity var5, float var6) {
    }

    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return this.getDropItemMetadata(var1.getBlockMetadata(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
    }

    @Environment(EnvType.CLIENT)
    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public Block setCreativeModeTab(CreativeModeTab var1) {
        this.creativeModeTab = var1;
        return this;
    }

    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
    }

    public void beforeRemoved(World var1, int var2, int var3, int var4, int var5) {
    }

    public void randomPrecipitationTick(World var1, int var2, int var3, int var4) {
    }

    @Environment(EnvType.CLIENT)
    public boolean hasPickItemMetadata() {
        return false;
    }

    public boolean acceptsImmediateTicks() {
        return true;
    }

    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return true;
    }

    public boolean is(int var1) {
        return this.id == var1;
    }

    public static boolean areEqual(int var0, int var1) {
        if (var0 == var1) {
            return true;
        } else {
            return var0 != 0 && var1 != 0 && BY_ID[var0] != null && BY_ID[var1] != null ? BY_ID[var0].is(var1) : false;
        }
    }

    public boolean isAnalogSignalSource() {
        return false;
    }

    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    protected Block setSpriteName(String var1) {
        this.spriteName = var1;
        return this;
    }

    static {
        Item.BY_ID[WOOL.id] = new ColoredBlockItem(WOOL.id - 256).setKey("cloth");
        Item.BY_ID[STAINED_HARDENED_CLAY.id] = new ColoredBlockItem(STAINED_HARDENED_CLAY.id - 256).setKey("clayHardenedStained");
        Item.BY_ID[CARPET.id] = new ColoredBlockItem(CARPET.id - 256).setKey("woolCarpet");
        Item.BY_ID[LOG.id] = new VariantBlockItem(LOG.id - 256, LOG, LogBlock.VARIANTS).setKey("log");
        Item.BY_ID[PLANKS.id] = new VariantBlockItem(PLANKS.id - 256, PLANKS, PlanksBlock.VARIANTS).setKey("wood");
        Item.BY_ID[MONSTER_EGG.id] = new VariantBlockItem(MONSTER_EGG.id - 256, MONSTER_EGG, InfestedBlock.VARIANTS).setKey("monsterStoneEgg");
        Item.BY_ID[STONE_BRICKS.id] = new VariantBlockItem(STONE_BRICKS.id - 256, STONE_BRICKS, StonebrickBlock.VARIANTS).setKey("stonebricksmooth");
        Item.BY_ID[SANDSTONE.id] = new VariantBlockItem(SANDSTONE.id - 256, SANDSTONE, SandstoneBlock.VARIANTS).setKey("sandStone");
        Item.BY_ID[QUARTZ_BLOCK.id] = new VariantBlockItem(QUARTZ_BLOCK.id - 256, QUARTZ_BLOCK, QuartzBlock.VARIANTS).setKey("quartzBlock");
        Item.BY_ID[STONE_SLAB.id] = new SlabItem(STONE_SLAB.id - 256, STONE_SLAB, DOUBLE_STONE_SLAB, false).setKey("stoneSlab");
        Item.BY_ID[DOUBLE_STONE_SLAB.id] = new SlabItem(DOUBLE_STONE_SLAB.id - 256, STONE_SLAB, DOUBLE_STONE_SLAB, true).setKey("stoneSlab");
        Item.BY_ID[WOODEN_SLAB.id] = new SlabItem(WOODEN_SLAB.id - 256, WOODEN_SLAB, DOUBLE_WOODEN_SLAB, false).setKey("woodSlab");
        Item.BY_ID[DOUBLE_WOODEN_SLAB.id] = new SlabItem(DOUBLE_WOODEN_SLAB.id - 256, WOODEN_SLAB, DOUBLE_WOODEN_SLAB, true).setKey("woodSlab");
        Item.BY_ID[SAPLING.id] = new VariantBlockItem(SAPLING.id - 256, SAPLING, SaplingBlock.VARIANTS).setKey("sapling");
        Item.BY_ID[LEAVES.id] = new LeavesItem(LEAVES.id - 256).setKey("leaves");
        Item.BY_ID[VINE.id] = new PlantBlockItem(VINE.id - 256, false);
        Item.BY_ID[TALLGRASS.id] = new PlantBlockItem(TALLGRASS.id - 256, true).setNames(new String[]{"shrub", "grass", "fern"});
        Item.BY_ID[SNOW_LAYER.id] = new SnowLayerItem(SNOW_LAYER.id - 256, SNOW_LAYER);
        Item.BY_ID[LILY_PAD.id] = new LilyPadItem(LILY_PAD.id - 256);
        Item.BY_ID[PISTON.id] = new PistonBlockItem(PISTON.id - 256);
        Item.BY_ID[STICKY_PISTON.id] = new PistonBlockItem(STICKY_PISTON.id - 256);
        Item.BY_ID[COBBLESTONE_WALL.id] = new VariantBlockItem(COBBLESTONE_WALL.id - 256, COBBLESTONE_WALL, WallBlock.VARIANTS).setKey("cobbleWall");
        Item.BY_ID[ANVIL.id] = new AnvilItem(ANVIL).setKey("anvil");

        for (int var0 = 0; var0 < 256; var0++) {
            if (BY_ID[var0] != null) {
                if (Item.BY_ID[var0] == null) {
                    Item.BY_ID[var0] = new BlockItem(var0 - 256);
                    BY_ID[var0].init();
                }

                boolean var1 = false;
                if (var0 > 0 && BY_ID[var0].getRenderType() == 10) {
                    var1 = true;
                }

                if (var0 > 0 && BY_ID[var0] instanceof SlabBlock) {
                    var1 = true;
                }

                if (var0 == FARMLAND.id) {
                    var1 = true;
                }

                if (IS_TRANSLUCENT[var0]) {
                    var1 = true;
                }

                if (OPACITIES[var0] == 0) {
                    var1 = true;
                }

                USES_NEIGHBOR_LIGHT[var0] = var1;
            }
        }

        IS_TRANSLUCENT[0] = true;
        Stats.initBlockStats();
    }

    @Environment(EnvType.CLIENT)
    protected String getSpriteName() {
        return this.spriteName == null ? "MISSING_ICON_TILE_" + this.id + "_" + this.key : this.spriteName;
    }

    @Environment(EnvType.CLIENT)
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName());
    }

    @Environment(EnvType.CLIENT)
    public String getItemSpriteName() {
        return null;
    }
}

