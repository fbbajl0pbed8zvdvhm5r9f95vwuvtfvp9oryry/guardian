package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class Block {
    private static final List DEFAULT_MODEL_VARIANTS = Lists.newArrayList("normal");
    public static final IdRegistry REGISTRY = new DefaultedIdRegistry("air");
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
    protected boolean opaqueCube;
    protected int opacity;
    protected boolean isTranslucent;
    protected int light;
    protected boolean useNeighborLight;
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
    protected final Material material;
    public float slipperiness = 0.6F;
    protected final StateDefinition stateDefinition;
    private String key;
    @Environment(EnvType.CLIENT)
    protected Sprite sprite;

    public static int getId(Block var0) {
        return REGISTRY.getId(var0);
    }

    public static Block byId(int var0) {
        return (Block)REGISTRY.get(var0);
    }

    public static Block byItem(Item var0) {
        return byId(Item.getId(var0));
    }

    public static Block byKey(String var0) {
        if (REGISTRY.containsKey(var0)) {
            return (Block)REGISTRY.get(var0);
        }

        try {
            return (Block)REGISTRY.get(Integer.parseInt(var0));
        } catch (NumberFormatException var2) {
            return null;
        }
    }

    public boolean isOpaque() {
        return this.opaqueCube;
    }

    public int getOpacity() {
        return this.opacity;
    }

    @Environment(EnvType.CLIENT)
    public boolean isTranslucent() {
        return this.isTranslucent;
    }

    public int getLight() {
        return this.light;
    }

    public boolean usesNeighborLight() {
        return this.useNeighborLight;
    }

    public Material getMaterial() {
        return this.material;
    }

    public MapColor getMapColor(int var1) {
        return this.getMaterial().getColor();
    }

    public List getModelVariants() {
        return DEFAULT_MODEL_VARIANTS;
    }

    public static void init() {
        REGISTRY.register(0, "air", new AirBlock().setKey("air"));
        REGISTRY.register(
            1, "stone", new StoneBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stone").setSpriteName("stone")
        );
        REGISTRY.register(2, "grass", new GrassBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("grass").setSpriteName("grass"));
        REGISTRY.register(3, "dirt", new DirtBlock().setStrength(0.5F).setSounds(GRAVEL_SOUNDS).setKey("dirt").setSpriteName("dirt"));
        Block var0 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("stonebrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setSpriteName("cobblestone");
        REGISTRY.register(4, "cobblestone", var0);
        Block var1 = new PlanksBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("wood").setSpriteName("planks");
        REGISTRY.register(5, "planks", var1);
        REGISTRY.register(6, "sapling", new SaplingBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("sapling").setSpriteName("sapling"));
        REGISTRY.register(
            7,
            "bedrock",
            new Block(Material.STONE)
                .setUnbreakable()
                .setBlastResistance(6000000.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("bedrock")
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("bedrock")
        );
        REGISTRY.register(
            8,
            "flowing_water",
            new FlowingLiquidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats().setSpriteName("water_flow")
        );
        REGISTRY.register(
            9, "water", new LiquidSourceBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats().setSpriteName("water_still")
        );
        REGISTRY.register(
            10,
            "flowing_lava",
            new FlowingLiquidBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats().setSpriteName("lava_flow")
        );
        REGISTRY.register(
            11, "lava", new LiquidSourceBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats().setSpriteName("lava_still")
        );
        REGISTRY.register(12, "sand", new SandBlock().setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("sand").setSpriteName("sand"));
        REGISTRY.register(13, "gravel", new GravelBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("gravel").setSpriteName("gravel"));
        REGISTRY.register(
            14, "gold_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreGold").setSpriteName("gold_ore")
        );
        REGISTRY.register(
            15, "iron_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreIron").setSpriteName("iron_ore")
        );
        REGISTRY.register(
            16, "coal_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreCoal").setSpriteName("coal_ore")
        );
        REGISTRY.register(17, "log", new LogBlock().setKey("log").setSpriteName("log"));
        REGISTRY.register(18, "leaves", new LeavesBlock().setKey("leaves").setSpriteName("leaves"));
        REGISTRY.register(19, "sponge", new SpongeBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("sponge").setSpriteName("sponge"));
        REGISTRY.register(20, "glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("glass").setSpriteName("glass"));
        REGISTRY.register(
            21, "lapis_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreLapis").setSpriteName("lapis_ore")
        );
        REGISTRY.register(
            22,
            "lapis_block",
            new MineralBlock(MapColor.LAPIS)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("blockLapis")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("lapis_block")
        );
        REGISTRY.register(23, "dispenser", new DispenserBlock().setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dispenser").setSpriteName("dispenser"));
        Block var2 = new SandstoneBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("sandStone").setSpriteName("sandstone");
        REGISTRY.register(24, "sandstone", var2);
        REGISTRY.register(25, "noteblock", new NoteBlock().setStrength(0.8F).setKey("musicBlock").setSpriteName("noteblock"));
        REGISTRY.register(26, "bed", new BedBlock().setStrength(0.2F).setKey("bed").disableStats().setSpriteName("bed"));
        REGISTRY.register(27, "golden_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("goldenRail").setSpriteName("rail_golden"));
        REGISTRY.register(
            28, "detector_rail", new DetectorRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("detectorRail").setSpriteName("rail_detector")
        );
        REGISTRY.register(29, "sticky_piston", new PistonBaseBlock(true).setKey("pistonStickyBase"));
        REGISTRY.register(30, "web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setKey("web").setSpriteName("web"));
        REGISTRY.register(31, "tallgrass", new TallPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tallgrass"));
        REGISTRY.register(32, "deadbush", new DeadBushBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("deadbush").setSpriteName("deadbush"));
        REGISTRY.register(33, "piston", new PistonBaseBlock(false).setKey("pistonBase"));
        REGISTRY.register(34, "piston_head", new PistonHeadBlock());
        REGISTRY.register(35, "wool", new ColoredBlock(Material.WOOL).setStrength(0.8F).setSounds(CLOTH_SOUNDS).setKey("cloth").setSpriteName("wool_colored"));
        REGISTRY.register(36, "piston_extension", new MovingBlock());
        REGISTRY.register(
            37, "yellow_flower", new YellowFlowerBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("flower1").setSpriteName("flower_dandelion")
        );
        REGISTRY.register(38, "red_flower", new RedFlowerBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("flower2").setSpriteName("flower_rose"));
        REGISTRY.register(
            39,
            "brown_mushroom",
            new MushroomPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setLight(0.125F).setKey("mushroom").setSpriteName("mushroom_brown")
        );
        REGISTRY.register(
            40, "red_mushroom", new MushroomPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("mushroom").setSpriteName("mushroom_red")
        );
        REGISTRY.register(
            41,
            "gold_block",
            new MineralBlock(MapColor.GOLD).setStrength(3.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockGold").setSpriteName("gold_block")
        );
        REGISTRY.register(
            42,
            "iron_block",
            new MineralBlock(MapColor.IRON).setStrength(5.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockIron").setSpriteName("iron_block")
        );
        REGISTRY.register(
            43, "double_stone_slab", new DoubleStoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab")
        );
        REGISTRY.register(44, "stone_slab", new SingleStoneSlabBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab"));
        Block var3 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("brick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setSpriteName("brick");
        REGISTRY.register(45, "brick_block", var3);
        REGISTRY.register(46, "tnt", new TntBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tnt").setSpriteName("tnt"));
        REGISTRY.register(47, "bookshelf", new BookshelfBlock().setStrength(1.5F).setSounds(WOOD_SOUNDS).setKey("bookshelf").setSpriteName("bookshelf"));
        REGISTRY.register(
            48,
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("stoneMoss")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("cobblestone_mossy")
        );
        REGISTRY.register(
            49,
            "obsidian",
            new ObsidianBlock().setStrength(50.0F).setBlastResistance(2000.0F).setSounds(STONE_SOUNDS).setKey("obsidian").setSpriteName("obsidian")
        );
        REGISTRY.register(50, "torch", new TorchBlock().setStrength(0.0F).setLight(0.9375F).setSounds(WOOD_SOUNDS).setKey("torch").setSpriteName("torch_on"));
        REGISTRY.register(
            51, "fire", new FireBlock().setStrength(0.0F).setLight(1.0F).setSounds(WOOD_SOUNDS).setKey("fire").disableStats().setSpriteName("fire")
        );
        REGISTRY.register(
            52, "mob_spawner", new MobSpawnerBlock().setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("mobSpawner").disableStats().setSpriteName("mob_spawner")
        );
        REGISTRY.register(53, "oak_stairs", new StairsBlock(var1, 0).setKey("stairsWood"));
        REGISTRY.register(54, "chest", new ChestBlock(0).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chest"));
        REGISTRY.register(
            55,
            "redstone_wire",
            new RedstoneWireBlock().setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("redstoneDust").disableStats().setSpriteName("redstone_dust")
        );
        REGISTRY.register(
            56,
            "diamond_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreDiamond").setSpriteName("diamond_ore")
        );
        REGISTRY.register(
            57,
            "diamond_block",
            new MineralBlock(MapColor.DIAMOND)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockDiamond")
                .setSpriteName("diamond_block")
        );
        REGISTRY.register(
            58, "crafting_table", new CraftingTableBlock().setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("workbench").setSpriteName("crafting_table")
        );
        REGISTRY.register(59, "wheat", new WheatBlock().setKey("crops").setSpriteName("wheat"));
        Block var4 = new FarmlandBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("farmland").setSpriteName("farmland");
        REGISTRY.register(60, "farmland", var4);
        REGISTRY.register(
            61, "furnace", new FurnaceBlock(false).setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("furnace").setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        REGISTRY.register(62, "lit_furnace", new FurnaceBlock(true).setStrength(3.5F).setSounds(STONE_SOUNDS).setLight(0.875F).setKey("furnace"));
        REGISTRY.register(63, "standing_sign", new StandingSignBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("sign").disableStats());
        REGISTRY.register(
            64,
            "wooden_door",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorWood").disableStats().setSpriteName("door_wood")
        );
        REGISTRY.register(65, "ladder", new LadderBlock().setStrength(0.4F).setSounds(LADDER_SOUNDS).setKey("ladder").setSpriteName("ladder"));
        REGISTRY.register(66, "rail", new RailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("rail").setSpriteName("rail_normal"));
        REGISTRY.register(67, "stone_stairs", new StairsBlock(var0, 0).setKey("stairsStone"));
        REGISTRY.register(68, "wall_sign", new WallSignBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("sign").disableStats());
        REGISTRY.register(69, "lever", new LeverBlock().setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("lever").setSpriteName("lever"));
        REGISTRY.register(
            70,
            "stone_pressure_plate",
            new PressurePlateBlock("stone", Material.STONE, PressurePlateBlock__ActivationRule.MOBS)
                .setStrength(0.5F)
                .setSounds(STONE_SOUNDS)
                .setKey("pressurePlate")
        );
        REGISTRY.register(
            71,
            "iron_door",
            new DoorBlock(Material.IRON).setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("doorIron").disableStats().setSpriteName("door_iron")
        );
        REGISTRY.register(
            72,
            "wooden_pressure_plate",
            new PressurePlateBlock("planks_oak", Material.WOOD, PressurePlateBlock__ActivationRule.EVERYTHING)
                .setStrength(0.5F)
                .setSounds(WOOD_SOUNDS)
                .setKey("pressurePlate")
        );
        REGISTRY.register(
            73,
            "redstone_ore",
            new RedstoneOreBlock(false)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("oreRedstone")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("redstone_ore")
        );
        REGISTRY.register(
            74,
            "lit_redstone_ore",
            new RedstoneOreBlock(true)
                .setLight(0.625F)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("oreRedstone")
                .setSpriteName("redstone_ore")
        );
        REGISTRY.register(
            75,
            "unlit_redstone_torch",
            new RedstoneTorchBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("notGate").setSpriteName("redstone_torch_off")
        );
        REGISTRY.register(
            76,
            "redstone_torch",
            new RedstoneTorchBlock(true)
                .setStrength(0.0F)
                .setLight(0.5F)
                .setSounds(WOOD_SOUNDS)
                .setKey("notGate")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
                .setSpriteName("redstone_torch_on")
        );
        REGISTRY.register(77, "stone_button", new StoneButtonBlock().setStrength(0.5F).setSounds(STONE_SOUNDS).setKey("button"));
        REGISTRY.register(78, "snow_layer", new SnowLayerBlock().setStrength(0.1F).setSounds(SNOW_SOUNDS).setKey("snow").setOpacity(0).setSpriteName("snow"));
        REGISTRY.register(79, "ice", new IceBlock().setStrength(0.5F).setOpacity(3).setSounds(GLASS_SOUNDS).setKey("ice").setSpriteName("ice"));
        REGISTRY.register(80, "snow", new SnowBlock().setStrength(0.2F).setSounds(SNOW_SOUNDS).setKey("snow").setSpriteName("snow"));
        REGISTRY.register(81, "cactus", new CactusBlock().setStrength(0.4F).setSounds(CLOTH_SOUNDS).setKey("cactus").setSpriteName("cactus"));
        REGISTRY.register(82, "clay", new ClayBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("clay").setSpriteName("clay"));
        REGISTRY.register(83, "reeds", new SugarCaneBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("reeds").disableStats().setSpriteName("reeds"));
        REGISTRY.register(
            84, "jukebox", new JukeboxBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("jukebox").setSpriteName("jukebox")
        );
        REGISTRY.register(
            85, "fence", new FenceBlock("planks_oak", Material.WOOD).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("fence")
        );
        Block var5 = new PumpkinBlock(false).setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("pumpkin").setSpriteName("pumpkin");
        REGISTRY.register(86, "pumpkin", var5);
        REGISTRY.register(87, "netherrack", new NetherrackBlock().setStrength(0.4F).setSounds(STONE_SOUNDS).setKey("hellrock").setSpriteName("netherrack"));
        REGISTRY.register(88, "soul_sand", new SoulSandBlock().setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("hellsand").setSpriteName("soul_sand"));
        REGISTRY.register(
            89,
            "glowstone",
            new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setSounds(GLASS_SOUNDS).setLight(1.0F).setKey("lightgem").setSpriteName("glowstone")
        );
        REGISTRY.register(90, "portal", new PortalBlock().setStrength(-1.0F).setSounds(GLASS_SOUNDS).setLight(0.75F).setKey("portal").setSpriteName("portal"));
        REGISTRY.register(
            91, "lit_pumpkin", new PumpkinBlock(true).setStrength(1.0F).setSounds(WOOD_SOUNDS).setLight(1.0F).setKey("litpumpkin").setSpriteName("pumpkin")
        );
        REGISTRY.register(92, "cake", new CakeBlock().setStrength(0.5F).setSounds(CLOTH_SOUNDS).setKey("cake").disableStats().setSpriteName("cake"));
        REGISTRY.register(
            93,
            "unpowered_repeater",
            new RepeaterBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("diode").disableStats().setSpriteName("repeater_off")
        );
        REGISTRY.register(
            94,
            "powered_repeater",
            new RepeaterBlock(true).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("diode").disableStats().setSpriteName("repeater_on")
        );
        REGISTRY.register(
            95, "stained_glass", new StainedGlassBlock(Material.GLASS).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("stainedGlass").setSpriteName("glass")
        );
        REGISTRY.register(
            96,
            "trapdoor",
            new TrapdoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("trapdoor").disableStats().setSpriteName("trapdoor")
        );
        REGISTRY.register(97, "monster_egg", new InfestedBlock().setStrength(0.75F).setKey("monsterStoneEgg"));
        Block var6 = new StonebrickBlock()
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("stonebricksmooth")
            .setSpriteName("stonebrick");
        REGISTRY.register(98, "stonebrick", var6);
        REGISTRY.register(
            99,
            "brown_mushroom_block",
            new MushroomBlock(Material.WOOD, 0).setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("mushroom").setSpriteName("mushroom_block")
        );
        REGISTRY.register(
            100,
            "red_mushroom_block",
            new MushroomBlock(Material.WOOD, 1).setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("mushroom").setSpriteName("mushroom_block")
        );
        REGISTRY.register(
            101,
            "iron_bars",
            new PaneBlock("iron_bars", "iron_bars", Material.IRON, true)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("fenceIron")
        );
        REGISTRY.register(
            102, "glass_pane", new PaneBlock("glass", "glass_pane_top", Material.GLASS, false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("thinGlass")
        );
        Block var7 = new MelonBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("melon").setSpriteName("melon");
        REGISTRY.register(103, "melon_block", var7);
        REGISTRY.register(104, "pumpkin_stem", new StemBlock(var5).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("pumpkinStem").setSpriteName("pumpkin_stem"));
        REGISTRY.register(105, "melon_stem", new StemBlock(var7).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("pumpkinStem").setSpriteName("melon_stem"));
        REGISTRY.register(106, "vine", new VineBlock().setStrength(0.2F).setSounds(GRASS_SOUNDS).setKey("vine").setSpriteName("vine"));
        REGISTRY.register(107, "fence_gate", new FenceGateBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("fenceGate"));
        REGISTRY.register(108, "brick_stairs", new StairsBlock(var3, 0).setKey("stairsBrick"));
        REGISTRY.register(109, "stone_brick_stairs", new StairsBlock(var6, 0).setKey("stairsStoneBrickSmooth"));
        REGISTRY.register(110, "mycelium", new MyceliumBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("mycel").setSpriteName("mycelium"));
        REGISTRY.register(111, "waterlily", new LilyPadBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("waterlily").setSpriteName("waterlily"));
        Block var8 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("netherBrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setSpriteName("nether_brick");
        REGISTRY.register(112, "nether_brick", var8);
        REGISTRY.register(
            113,
            "nether_brick_fence",
            new FenceBlock("nether_brick", Material.STONE).setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("netherFence")
        );
        REGISTRY.register(114, "nether_brick_stairs", new StairsBlock(var8, 0).setKey("stairsNetherBrick"));
        REGISTRY.register(115, "nether_wart", new NetherWartBlock().setKey("netherStalk").setSpriteName("nether_wart"));
        REGISTRY.register(
            116,
            "enchanting_table",
            new EnchantingTableBlock().setStrength(5.0F).setBlastResistance(2000.0F).setKey("enchantmentTable").setSpriteName("enchanting_table")
        );
        REGISTRY.register(
            117, "brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLight(0.125F).setKey("brewingStand").setSpriteName("brewing_stand")
        );
        REGISTRY.register(118, "cauldron", new CauldronBlock().setStrength(2.0F).setKey("cauldron").setSpriteName("cauldron"));
        REGISTRY.register(119, "end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        REGISTRY.register(
            120,
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setSounds(GLASS_SOUNDS)
                .setLight(0.125F)
                .setStrength(-1.0F)
                .setKey("endPortalFrame")
                .setBlastResistance(6000000.0F)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
                .setSpriteName("endframe")
        );
        REGISTRY.register(
            121,
            "end_stone",
            new Block(Material.STONE)
                .setStrength(3.0F)
                .setBlastResistance(15.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("whiteStone")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("end_stone")
        );
        REGISTRY.register(
            122,
            "dragon_egg",
            new DragonEggBlock()
                .setStrength(3.0F)
                .setBlastResistance(15.0F)
                .setSounds(STONE_SOUNDS)
                .setLight(0.125F)
                .setKey("dragonEgg")
                .setSpriteName("dragon_egg")
        );
        REGISTRY.register(
            123,
            "redstone_lamp",
            new RedstoneLampBlock(false)
                .setStrength(0.3F)
                .setSounds(GLASS_SOUNDS)
                .setKey("redstoneLight")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
                .setSpriteName("redstone_lamp_off")
        );
        REGISTRY.register(
            124,
            "lit_redstone_lamp",
            new RedstoneLampBlock(true).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("redstoneLight").setSpriteName("redstone_lamp_on")
        );
        REGISTRY.register(
            125, "double_wooden_slab", new DoubleWoodenSlabBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("woodSlab")
        );
        REGISTRY.register(126, "wooden_slab", new SingleWoodenSlabBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("woodSlab"));
        REGISTRY.register(
            127, "cocoa", new CocoaBlock().setStrength(0.2F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("cocoa").setSpriteName("cocoa")
        );
        REGISTRY.register(128, "sandstone_stairs", new StairsBlock(var2, 0).setKey("stairsSandStone"));
        REGISTRY.register(
            129,
            "emerald_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreEmerald").setSpriteName("emerald_ore")
        );
        REGISTRY.register(
            130,
            "ender_chest",
            new EnderChestBlock().setStrength(22.5F).setBlastResistance(1000.0F).setSounds(STONE_SOUNDS).setKey("enderChest").setLight(0.5F)
        );
        REGISTRY.register(131, "tripwire_hook", new TripwireHookBlock().setKey("tripWireSource").setSpriteName("trip_wire_source"));
        REGISTRY.register(132, "tripwire", new TripwireBlock().setKey("tripWire").setSpriteName("trip_wire"));
        REGISTRY.register(
            133,
            "emerald_block",
            new MineralBlock(MapColor.EMERALD)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockEmerald")
                .setSpriteName("emerald_block")
        );
        REGISTRY.register(134, "spruce_stairs", new StairsBlock(var1, PlanksBlock__Variant.SPRUCE.getId()).setKey("stairsWoodSpruce"));
        REGISTRY.register(135, "birch_stairs", new StairsBlock(var1, PlanksBlock__Variant.BIRCH.getId()).setKey("stairsWoodBirch"));
        REGISTRY.register(136, "jungle_stairs", new StairsBlock(var1, PlanksBlock__Variant.JUNGLE.getId()).setKey("stairsWoodJungle"));
        REGISTRY.register(
            137, "command_block", new CommandBlock().setUnbreakable().setBlastResistance(6000000.0F).setKey("commandBlock").setSpriteName("command_block")
        );
        REGISTRY.register(138, "beacon", new BeaconBlock().setKey("beacon").setLight(1.0F).setSpriteName("beacon"));
        REGISTRY.register(139, "cobblestone_wall", new WallBlock(var0).setKey("cobbleWall"));
        REGISTRY.register(140, "flower_pot", new FlowerPotBlock().setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("flowerPot").setSpriteName("flower_pot"));
        REGISTRY.register(141, "carrots", new CarrotsBlock().setKey("carrots").setSpriteName("carrots"));
        REGISTRY.register(142, "potatoes", new PotatoesBlock().setKey("potatoes").setSpriteName("potatoes"));
        REGISTRY.register(143, "wooden_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("button"));
        REGISTRY.register(144, "skull", new SkullBlock().setStrength(1.0F).setSounds(STONE_SOUNDS).setKey("skull").setSpriteName("skull"));
        REGISTRY.register(145, "anvil", new AnvilBlock().setStrength(5.0F).setSounds(ANVIL_SOUNDS).setBlastResistance(2000.0F).setKey("anvil"));
        REGISTRY.register(146, "trapped_chest", new ChestBlock(1).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chestTrap"));
        REGISTRY.register(
            147,
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock("gold_block", Material.IRON, 15).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("weightedPlate_light")
        );
        REGISTRY.register(
            148,
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock("iron_block", Material.IRON, 150).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("weightedPlate_heavy")
        );
        REGISTRY.register(
            149,
            "unpowered_comparator",
            new ComparatorBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("comparator").disableStats().setSpriteName("comparator_off")
        );
        REGISTRY.register(
            150,
            "powered_comparator",
            new ComparatorBlock(true)
                .setStrength(0.0F)
                .setLight(0.625F)
                .setSounds(WOOD_SOUNDS)
                .setKey("comparator")
                .disableStats()
                .setSpriteName("comparator_on")
        );
        REGISTRY.register(
            151,
            "daylight_detector",
            new DaylightDetectorBlock().setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("daylightDetector").setSpriteName("daylight_detector")
        );
        REGISTRY.register(
            152,
            "redstone_block",
            new RedstoneBlock(MapColor.LAVA)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("blockRedstone")
                .setSpriteName("redstone_block")
        );
        REGISTRY.register(
            153,
            "quartz_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("netherquartz").setSpriteName("quartz_ore")
        );
        REGISTRY.register(
            154, "hopper", new HopperBlock().setStrength(3.0F).setBlastResistance(8.0F).setSounds(WOOD_SOUNDS).setKey("hopper").setSpriteName("hopper")
        );
        Block var9 = new QuartzBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("quartzBlock").setSpriteName("quartz_block");
        REGISTRY.register(155, "quartz_block", var9);
        REGISTRY.register(156, "quartz_stairs", new StairsBlock(var9, 0).setKey("stairsQuartz"));
        REGISTRY.register(
            157, "activator_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("activatorRail").setSpriteName("rail_activator")
        );
        REGISTRY.register(158, "dropper", new DropperBlock().setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dropper").setSpriteName("dropper"));
        REGISTRY.register(
            159,
            "stained_hardened_clay",
            new ColoredBlock(Material.STONE)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("clayHardenedStained")
                .setSpriteName("hardened_clay_stained")
        );
        REGISTRY.register(
            160, "stained_glass_pane", new StainedGlassPaneBlock().setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("thinStainedGlass").setSpriteName("glass")
        );
        REGISTRY.register(161, "leaves2", new Leaves2Block().setKey("leaves").setSpriteName("leaves"));
        REGISTRY.register(162, "log2", new Log2Block().setKey("log").setSpriteName("log"));
        REGISTRY.register(163, "acacia_stairs", new StairsBlock(var1, 4 + PlanksBlock__Variant.ACACIA.getId() - 4).setKey("stairsWoodAcacia"));
        REGISTRY.register(164, "dark_oak_stairs", new StairsBlock(var1, 4 + PlanksBlock__Variant.DARK_OAK.getId() - 4).setKey("stairsWoodDarkOak"));
        REGISTRY.register(165, "slime", new SlimeBlock().setKey("slime"));
        REGISTRY.register(166, "barrier", new BarrierBlock().setKey("barrier"));
        REGISTRY.register(
            167,
            "iron_trapdoor",
            new TrapdoorBlock(Material.IRON).setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("ironTrapdoor").disableStats().setSpriteName("iron_trapdoor")
        );
        REGISTRY.register(
            170,
            "hay_block",
            new HayBlock()
                .setStrength(0.5F)
                .setSounds(GRASS_SOUNDS)
                .setKey("hayBlock")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("hay_block")
        );
        REGISTRY.register(171, "carpet", new CarpetBlock().setStrength(0.1F).setSounds(CLOTH_SOUNDS).setKey("woolCarpet").setOpacity(0));
        REGISTRY.register(
            172,
            "hardened_clay",
            new HardenedClayBlock().setStrength(1.25F).setBlastResistance(7.0F).setSounds(STONE_SOUNDS).setKey("clayHardened").setSpriteName("hardened_clay")
        );
        REGISTRY.register(
            173,
            "coal_block",
            new Block(Material.STONE)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("blockCoal")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("coal_block")
        );
        REGISTRY.register(174, "packed_ice", new PackedIceBlock().setStrength(0.5F).setSounds(GLASS_SOUNDS).setKey("icePacked").setSpriteName("ice_packed"));
        REGISTRY.register(175, "double_plant", new DoublePlantBlock());

        for (Block var11 : REGISTRY) {
            if (var11.material == Material.AIR) {
                var11.useNeighborLight = false;
            } else {
                boolean var12 = false;
                boolean var13 = var11 instanceof StairsBlock;
                boolean var14 = var11 instanceof SlabBlock;
                boolean var15 = var11 == var4;
                boolean var16 = var11.isTranslucent;
                boolean var17 = var11.opacity == 0;
                if (var13 || var14 || var15 || var16 || var17) {
                    var12 = true;
                }

                var11.useNeighborLight = var12;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return new Block__68420429(this);
    }

    @Environment(EnvType.CLIENT)
    public int getMetadataFromState(BlockState var1) {
        if (var1 != null && !var1.properties().isEmpty()) {
            throw new IllegalArgumentException("Don't know how to convert " + var1 + " back into data...");
        } else {
            return 0;
        }
    }

    protected Block(Material var1) {
        this.material = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.opaqueCube = this.isSolidRender();
        this.opacity = this.isSolidRender() ? 255 : 0;
        this.isTranslucent = !var1.isOpaque();
        this.stateDefinition = this.createStateDefinition();
    }

    protected Block setSounds(Block__Sounds var1) {
        this.sounds = var1;
        return this;
    }

    protected Block setOpacity(int var1) {
        this.opacity = var1;
        return this;
    }

    protected Block setLight(float var1) {
        this.light = (int)(15.0F * var1);
        return this;
    }

    protected Block setBlastResistance(float var1) {
        this.blastResistance = var1 * 3.0F;
        return this;
    }

    public boolean isSolid() {
        return this.material.isSolidBlocking() && this.isCube() && !this.isSignalSource();
    }

    @Environment(EnvType.CLIENT)
    public boolean blocksAmbientLight() {
        return this.material.blocksMovement() && this.isCube();
    }

    public boolean isViewBlocking() {
        return this.material.blocksMovement() && this.isCube();
    }

    public boolean isCube() {
        return true;
    }

    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        return !this.material.blocksMovement();
    }

    public int getRenderType() {
        return 3;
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

    public float getMiningTime(World var1, BlockPos var2) {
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

    public boolean isFaceSolid(WorldView var1, BlockPos var2, Direction var3) {
        return var1.getBlock(var2).getMaterial().isSolid();
    }

    @Environment(EnvType.CLIENT)
    public int getLightColor(WorldView var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        int var4 = var1.getLightColor(var2, var3.getLight());
        if (var4 == 0 && var3 instanceof SlabBlock) {
            var2 = var2.down();
            var3 = var1.getBlock(var2);
            return var1.getLightColor(var2, var3.getLight());
        } else {
            return var4;
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        if (var3 == Direction.DOWN && this.minY > 0.0) {
            return true;
        } else if (var3 == Direction.UP && this.maxY < 1.0) {
            return true;
        } else if (var3 == Direction.NORTH && this.minZ > 0.0) {
            return true;
        } else if (var3 == Direction.SOUTH && this.maxZ < 1.0) {
            return true;
        } else if (var3 == Direction.WEST && this.minX > 0.0) {
            return true;
        } else {
            return var3 == Direction.EAST && this.maxX < 1.0 ? true : !var1.getBlock(var2).isSolidRender();
        }
    }

    @Environment(EnvType.CLIENT)
    public Sprite getModelSprite(WorldView var1, BlockPos var2, Direction var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasColor(Direction var1) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        return this.getSprite(var3, var1.getBlockMetadata(var2));
    }

    @Environment(EnvType.CLIENT)
    public final Sprite getSprite(Direction var1) {
        return this.getSprite(var1, 0);
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite(Direction var1, int var2) {
        return this.sprite;
    }

    @Environment(EnvType.CLIENT)
    public Box getOutlineShape(World var1, BlockPos var2) {
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + this.maxY,
            var2.getZ() + this.maxZ
        );
    }

    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        Box var6 = this.getCollisionShape(var1, var2);
        if (var6 != null && var3.intersects(var6)) {
            var4.add(var6);
        }
    }

    public Box getCollisionShape(World var1, BlockPos var2) {
        return new Box(
            var2.getX() + this.minX,
            var2.getY() + this.minY,
            var2.getZ() + this.minZ,
            var2.getX() + this.maxX,
            var2.getY() + this.maxY,
            var2.getZ() + this.maxZ
        );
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

    public void tick(World var1, BlockPos var2, Random var3) {
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
    }

    public void onBroken(World var1, BlockPos var2, int var3) {
    }

    public void neighborChanged(World var1, BlockPos var2, Block var3) {
    }

    public int getTickRate(World var1) {
        return 10;
    }

    public void onAdded(World var1, BlockPos var2) {
    }

    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
    }

    public int getBaseDropCount(Random var1) {
        return 1;
    }

    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(this);
    }

    public float getMiningSpeed(PlayerEntity var1, World var2, BlockPos var3) {
        float var4 = this.getMiningTime(var2, var3);
        if (var4 < 0.0F) {
            return 0.0F;
        } else {
            return !var1.canMineBlock(this) ? var1.getMiningSpeed(this, false) / var4 / 100.0F : var1.getMiningSpeed(this, true) / var4 / 30.0F;
        }
    }

    public final void dropItems(World var1, BlockPos var2, int var3, int var4) {
        this.dropItems(var1, var2, var3, 1.0F, var4);
    }

    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = this.getDropCount(var5, var1.random);

            for (int var7 = 0; var7 < var6; var7++) {
                if (!(var1.random.nextFloat() > var4)) {
                    Item var8 = this.getDropItem(var3, var1.random, var5);
                    if (var8 != null) {
                        this.dropItem(var1, var2, new ItemStack(var8, 1, this.getDropItemMetadata(var3)));
                    }
                }
            }
        }
    }

    protected void dropItem(World var1, BlockPos var2, ItemStack var3) {
        if (!var1.isClient && var1.getGameRules().getBoolean("doTileDrops")) {
            float var4 = 0.5F;
            double var5 = var1.random.nextFloat() * var4 + (1.0F - var4) * 0.5;
            double var7 = var1.random.nextFloat() * var4 + (1.0F - var4) * 0.5;
            double var9 = var1.random.nextFloat() * var4 + (1.0F - var4) * 0.5;
            ItemEntity var11 = new ItemEntity(var1, var2.getX() + var5, var2.getY() + var7, var2.getZ() + var9, var3);
            var11.setDefaultPickUpDelay();
            var1.addEntity(var11);
        }
    }

    protected void dropXp(World var1, BlockPos var2, int var3) {
        if (!var1.isClient) {
            while (var3 > 0) {
                int var4 = ExperienceOrbEntity.roundSize(var3);
                var3 -= var4;
                var1.addEntity(new ExperienceOrbEntity(var1, var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, var4));
            }
        }
    }

    public int getDropItemMetadata(int var1) {
        return 0;
    }

    public float getBlastResistance(Entity var1) {
        return this.blastResistance / 5.0F;
    }

    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        var3 = var3.add(-var2.getX(), -var2.getY(), -var2.getZ());
        var4 = var4.add(-var2.getX(), -var2.getY(), -var2.getZ());
        Vec3d var5 = var3.intermediateWithX(var4, this.minX);
        Vec3d var6 = var3.intermediateWithX(var4, this.maxX);
        Vec3d var7 = var3.intermediateWithY(var4, this.minY);
        Vec3d var8 = var3.intermediateWithY(var4, this.maxY);
        Vec3d var9 = var3.intermediateWithZ(var4, this.minZ);
        Vec3d var10 = var3.intermediateWithZ(var4, this.maxZ);
        if (!this.containsX(var5)) {
            var5 = null;
        }

        if (!this.containsX(var6)) {
            var6 = null;
        }

        if (!this.containsY(var7)) {
            var7 = null;
        }

        if (!this.containsY(var8)) {
            var8 = null;
        }

        if (!this.containsZ(var9)) {
            var9 = null;
        }

        if (!this.containsZ(var10)) {
            var10 = null;
        }

        Vec3d var11 = null;
        if (var5 != null && (var11 == null || var3.squaredDistanceTo(var5) < var3.squaredDistanceTo(var11))) {
            var11 = var5;
        }

        if (var6 != null && (var11 == null || var3.squaredDistanceTo(var6) < var3.squaredDistanceTo(var11))) {
            var11 = var6;
        }

        if (var7 != null && (var11 == null || var3.squaredDistanceTo(var7) < var3.squaredDistanceTo(var11))) {
            var11 = var7;
        }

        if (var8 != null && (var11 == null || var3.squaredDistanceTo(var8) < var3.squaredDistanceTo(var11))) {
            var11 = var8;
        }

        if (var9 != null && (var11 == null || var3.squaredDistanceTo(var9) < var3.squaredDistanceTo(var11))) {
            var11 = var9;
        }

        if (var10 != null && (var11 == null || var3.squaredDistanceTo(var10) < var3.squaredDistanceTo(var11))) {
            var11 = var10;
        }

        if (var11 == null) {
            return null;
        }

        Direction var12 = null;
        if (var11 == var5) {
            var12 = Direction.WEST;
        }

        if (var11 == var6) {
            var12 = Direction.EAST;
        }

        if (var11 == var7) {
            var12 = Direction.DOWN;
        }

        if (var11 == var8) {
            var12 = Direction.UP;
        }

        if (var11 == var9) {
            var12 = Direction.NORTH;
        }

        if (var11 == var10) {
            var12 = Direction.SOUTH;
        }

        return new HitResult(var11.add(var2.getX(), var2.getY(), var2.getZ()), var12, var2);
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

    public void onExploded(World var1, BlockPos var2, Explosion var3) {
    }

    public boolean canBePlaced(World var1, BlockPos var2, Direction var3, ItemStack var4) {
        return this.canBePlaced(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        return this.canBePlaced(var1, var2);
    }

    public boolean canBePlaced(World var1, BlockPos var2) {
        return var1.getBlock(var2).material.isReplaceable();
    }

    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        return false;
    }

    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
    }

    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        return var7;
    }

    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
    }

    public Vec3d applyMaterialDrag(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return var4;
    }

    public void updateShape(WorldView var1, BlockPos var2) {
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

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(int var1) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(WorldView var1, BlockPos var2) {
        return 16777215;
    }

    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return 0;
    }

    public boolean isSignalSource() {
        return false;
    }

    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
    }

    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        return 0;
    }

    public void resetShape() {
    }

    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        var2.incrementStat(Stats.BLOCKS_MINED[getId(this)]);
        var2.addFatigue(0.025F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var6 = this.getSilkTouchDrop(var4);
            if (var6 != null) {
                this.dropItem(var1, var3, var6);
            }
        } else {
            int var5 = EnchantmentHelper.getFortuneLevel(var2);
            this.dropItems(var1, var3, var4, var5);
        }
    }

    protected boolean hasSilkTouchDrops() {
        return this.isCube() && !this.hasBlockEntity;
    }

    protected ItemStack getSilkTouchDrop(int var1) {
        int var2 = 0;
        Item var3 = Item.byBlock(this);
        if (var3 != null && var3.hasCustomData()) {
            var2 = var1;
        }

        return new ItemStack(var3, 1, var2);
    }

    public int getDropCount(int var1, Random var2) {
        return this.getBaseDropCount(var2);
    }

    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
    }

    public void onPlaced(World var1, BlockPos var2, int var3) {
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

    public boolean doEvent(World var1, BlockPos var2, int var3, int var4) {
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
    public float getAmbientOcclusionLight() {
        return this.blocksAmbientLight() ? 0.2F : 1.0F;
    }

    public void onFallenOn(World var1, BlockPos var2, Entity var3, float var4) {
        var3.takeFallDamage(var4, 1.0F);
    }

    public void beforeCollision(World var1, Entity var2) {
        var2.velocityY = 0.0;
    }

    @Environment(EnvType.CLIENT)
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(this);
    }

    public int getPickItemMetadata(World var1, BlockPos var2) {
        return this.getDropItemMetadata(var1.getBlockMetadata(var2));
    }

    public Block setCreativeModeTab(CreativeModeTab var1) {
        this.creativeModeTab = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
    }

    @Environment(EnvType.CLIENT)
    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
    }

    public void randomPrecipitationTick(World var1, BlockPos var2) {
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

    public boolean is(Block var1) {
        return this == var1;
    }

    public static boolean areEqual(Block var0, Block var1) {
        if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0 == var1 ? true : var0.is(var1);
        }
    }

    public boolean isAnalogSignalSource() {
        return false;
    }

    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        return 0;
    }

    protected Block setSpriteName(String var1) {
        this.spriteName = var1;
        return this;
    }

    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this);
    }

    @Environment(EnvType.CLIENT)
    protected String getSpriteName() {
        return this.spriteName == null ? "MISSING_ICON_BLOCK_" + getId(this) + "_" + this.key : this.spriteName;
    }

    @Environment(EnvType.CLIENT)
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName());
    }

    @Environment(EnvType.CLIENT)
    public int getMetadataForRendering(int var1) {
        return -1;
    }

    @Environment(EnvType.CLIENT)
    public StateDefinition stateDefinition() {
        return this.stateDefinition;
    }
}

