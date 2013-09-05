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
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.IdRegistry;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class Block {
    public static final IdRegistry REGISTRY = new IdRegistry();
    private CreativeModeTab creativeModeTab;
    protected String spriteName;
    public static final Block__Sounds DEFAULT_SOUNDS = new Block__Sounds("stone", 1.0F, 1.0F);
    public static final Block__Sounds WOOD_SOUNDS = new Block__Sounds("wood", 1.0F, 1.0F);
    public static final Block__Sounds GRAVEL_SOUNDS = new Block__Sounds("gravel", 1.0F, 1.0F);
    public static final Block__Sounds GRASS_SOUNDS = new Block__Sounds("grass", 1.0F, 1.0F);
    public static final Block__Sounds STONE_SOUNDS = new Block__Sounds("stone", 1.0F, 1.0F);
    public static final Block__Sounds METAL_SOUNDS = new Block__Sounds("stone", 1.0F, 1.5F);
    public static final Block__Sounds GLASS_SOUNDS = new Block__7961705("stone", 1.0F, 1.0F);
    public static final Block__Sounds CLOTH_SOUNDS = new Block__Sounds("cloth", 1.0F, 1.0F);
    public static final Block__Sounds SAND_SOUNDS = new Block__Sounds("sand", 1.0F, 1.0F);
    public static final Block__Sounds SNOW_SOUNDS = new Block__Sounds("snow", 1.0F, 1.0F);
    public static final Block__Sounds LADDER_SOUNDS = new Block__9895803("ladder", 1.0F, 1.0F);
    public static final Block__Sounds ANVIL_SOUNDS = new Block__6244094("anvil", 0.3F, 1.0F);
    protected boolean opaqueCube;
    private int opacity;
    private boolean isTranslucent;
    private int light;
    private boolean useNeighborLight;
    protected float miningTime;
    protected float blastResistance;
    protected boolean f_4597922 = true;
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

    public static boolean isOpaqueCube(Block var0) {
        return var0 != null && var0.opaqueCube;
    }

    @Environment(EnvType.CLIENT)
    public static boolean isTranslucent(Block var0) {
        return var0 == null || var0.isTranslucent;
    }

    public static boolean usesNeighborLight(Block var0) {
        return var0 != null && var0.useNeighborLight;
    }

    public static int getLight(Block var0) {
        return var0 == null ? 0 : var0.light;
    }

    public static int getOpacity(Block var0) {
        return var0 == null ? 0 : var0.opacity;
    }

    public static int getId(Block var0) {
        return var0 == null ? 0 : REGISTRY.getId(var0);
    }

    public static Block byId(int var0) {
        return (Block)REGISTRY.get(var0);
    }

    public static Block byItem(Item var0) {
        return byId(Item.getId(var0));
    }

    public static void init() {
        REGISTRY.register(
            1, "minecraft:stone", new StoneBlock().setStrength(1.5F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stone").setSpriteName("stone")
        );
        REGISTRY.register(2, "minecraft:grass", new GrassBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("grass").setSpriteName("grass"));
        REGISTRY.register(3, "minecraft:dirt", new DirtBlock().setStrength(0.5F).setSounds(GRAVEL_SOUNDS).setKey("dirt").setSpriteName("dirt"));
        Block var0 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("stonebrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setSpriteName("cobblestone");
        REGISTRY.register(4, "minecraft:cobblestone", var0);
        Block var1 = new PlanksBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("wood").setSpriteName("planks");
        REGISTRY.register(5, "minecraft:planks", var1);
        REGISTRY.register(6, "minecraft:sapling", new SaplingBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("sapling").setSpriteName("sapling"));
        REGISTRY.register(
            7,
            "minecraft:bedrock",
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
            "minecraft:water_flow",
            new FlowingLiquidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats().setSpriteName("water_flow")
        );
        REGISTRY.register(
            9,
            "minecraft:water_still",
            new LiquidSourceBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setKey("water").disableStats().setSpriteName("water_still")
        );
        REGISTRY.register(
            10,
            "minecraft:lava_flow",
            new FlowingLiquidBlock(Material.LAVA).setStrength(0.0F).setLight(1.0F).setKey("lava").disableStats().setSpriteName("lava_flow")
        );
        REGISTRY.register(
            11,
            "minecraft:lava_still",
            new LiquidSourceBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).setKey("lava").disableStats().setSpriteName("lava_still")
        );
        REGISTRY.register(12, "minecraft:sand", new FallingBlock().setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("sand").setSpriteName("sand"));
        REGISTRY.register(13, "minecraft:gravel", new GravelBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("gravel").setSpriteName("gravel"));
        REGISTRY.register(
            14,
            "minecraft:gold_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreGold").setSpriteName("gold_ore")
        );
        REGISTRY.register(
            15,
            "minecraft:iron_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreIron").setSpriteName("iron_ore")
        );
        REGISTRY.register(
            16,
            "minecraft:coal_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreCoal").setSpriteName("coal_ore")
        );
        REGISTRY.register(17, "minecraft:log", new LogBlock().setStrength(2.0F).setSounds(WOOD_SOUNDS).setKey("log").setSpriteName("log"));
        REGISTRY.register(
            18, "minecraft:leaves", new LeavesBlock().setStrength(0.2F).setOpacity(1).setSounds(GRASS_SOUNDS).setKey("leaves").setSpriteName("leaves")
        );
        REGISTRY.register(19, "minecraft:sponge", new SpongeBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("sponge").setSpriteName("sponge"));
        REGISTRY.register(
            20, "minecraft:glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("glass").setSpriteName("glass")
        );
        REGISTRY.register(
            21,
            "minecraft:lapis_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreLapis").setSpriteName("lapis_ore")
        );
        REGISTRY.register(
            22,
            "minecraft:lapis_block",
            new Block(Material.STONE)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("blockLapis")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("lapis_block")
        );
        REGISTRY.register(
            23, "minecraft:dispenser", new DispenserBlock().setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dispenser").setSpriteName("dispenser")
        );
        Block var2 = new SandstoneBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("sandStone").setSpriteName("sandstone");
        REGISTRY.register(24, "minecraft:sandstone", var2);
        REGISTRY.register(25, "minecraft:noteblock", new NoteBlock().setStrength(0.8F).setKey("musicBlock").setSpriteName("noteblock"));
        REGISTRY.register(26, "minecraft:bed", new BedBlock().setStrength(0.2F).setKey("bed").disableStats().setSpriteName("bed"));
        REGISTRY.register(
            27, "minecraft:rail_golden", new PoweredRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("goldenRail").setSpriteName("rail_golden")
        );
        REGISTRY.register(
            28,
            "minecraft:rail_detector",
            new DetectorRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("detectorRail").setSpriteName("rail_detector")
        );
        REGISTRY.register(29, "minecraft:piston_base_sticky", new PistonBaseBlock(true).setKey("pistonStickyBase"));
        REGISTRY.register(30, "minecraft:web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setKey("web").setSpriteName("web"));
        REGISTRY.register(31, "minecraft:tallgrass", new TallPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tallgrass"));
        REGISTRY.register(32, "minecraft:deadbush", new DeadBushBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("deadbush").setSpriteName("deadbush"));
        REGISTRY.register(33, "minecraft:piston_base", new PistonBaseBlock(false).setKey("pistonBase"));
        REGISTRY.register(34, "minecraft:piston_extension", new PistonHeadBlock());
        REGISTRY.register(
            35,
            "minecraft:wool_colored",
            new ColoredBlock(Material.WOOL).setStrength(0.8F).setSounds(CLOTH_SOUNDS).setKey("cloth").setSpriteName("wool_colored")
        );
        REGISTRY.register(36, "minecraft:piston_moving_piece", new MovingBlock());
        REGISTRY.register(
            37, "minecraft:flower1", new FlowerBlock(0).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("flower1").setSpriteName("flower_dandelion")
        );
        REGISTRY.register(38, "minecraft:flower2", new FlowerBlock(1).setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("flower2").setSpriteName("flower_rose"));
        REGISTRY.register(
            39,
            "minecraft:mushroom_brown",
            new MushroomPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setLight(0.125F).setKey("mushroom").setSpriteName("mushroom_brown")
        );
        REGISTRY.register(
            40, "minecraft:mushroom_red", new MushroomPlantBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("mushroom").setSpriteName("mushroom_red")
        );
        REGISTRY.register(
            41,
            "minecraft:gold_block",
            new MineralBlock().setStrength(3.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockGold").setSpriteName("gold_block")
        );
        REGISTRY.register(
            42,
            "minecraft:iron_block",
            new MineralBlock().setStrength(5.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockIron").setSpriteName("iron_block")
        );
        REGISTRY.register(
            43, "minecraft:stone_slab", new StoneSlabBlock(true).setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab")
        );
        REGISTRY.register(
            44, "minecraft:stone_slab_half", new StoneSlabBlock(false).setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("stoneSlab")
        );
        Block var3 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("brick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setSpriteName("brick");
        REGISTRY.register(45, "minecraft:brick", var3);
        REGISTRY.register(46, "minecraft:tnt", new TntBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("tnt").setSpriteName("tnt"));
        REGISTRY.register(
            47, "minecraft:bookshelf", new BookshelfBlock().setStrength(1.5F).setSounds(WOOD_SOUNDS).setKey("bookshelf").setSpriteName("bookshelf")
        );
        REGISTRY.register(
            48,
            "minecraft:cobblestone_mossy",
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
            "minecraft:obsidian",
            new ObsidianBlock().setStrength(50.0F).setBlastResistance(2000.0F).setSounds(STONE_SOUNDS).setKey("obsidian").setSpriteName("obsidian")
        );
        REGISTRY.register(
            50, "minecraft:torch_on", new TorchBlock().setStrength(0.0F).setLight(0.9375F).setSounds(WOOD_SOUNDS).setKey("torch").setSpriteName("torch_on")
        );
        REGISTRY.register(
            51, "minecraft:fire", new FireBlock().setStrength(0.0F).setLight(1.0F).setSounds(WOOD_SOUNDS).setKey("fire").disableStats().setSpriteName("fire")
        );
        REGISTRY.register(
            52,
            "minecraft:mob_spawner",
            new MobSpawnerBlock().setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("mobSpawner").disableStats().setSpriteName("mob_spawner")
        );
        REGISTRY.register(53, "minecraft:stairs_oak", new StairsBlock(var1, 0).setKey("stairsWood"));
        REGISTRY.register(54, "minecraft:chest", new ChestBlock(0).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chest"));
        REGISTRY.register(
            55,
            "minecraft:redstone_dust",
            new RedstoneWireBlock().setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("redstoneDust").disableStats().setSpriteName("redstone_dust")
        );
        REGISTRY.register(
            56,
            "minecraft:diamond_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreDiamond").setSpriteName("diamond_ore")
        );
        REGISTRY.register(
            57,
            "minecraft:diamond_block",
            new MineralBlock().setStrength(5.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockDiamond").setSpriteName("diamond_block")
        );
        REGISTRY.register(
            58,
            "minecraft:crafting_table",
            new CraftingTableBlock().setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("workbench").setSpriteName("crafting_table")
        );
        REGISTRY.register(59, "minecraft:wheat", new WheatBlock().setKey("crops").setSpriteName("wheat"));
        Block var4 = new FarmlandBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("farmland").setSpriteName("farmland");
        REGISTRY.register(60, "minecraft:farmland", var4);
        REGISTRY.register(
            61,
            "minecraft:furnace",
            new FurnaceBlock(false).setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("furnace").setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        REGISTRY.register(62, "minecraft:furnace_on", new FurnaceBlock(true).setStrength(3.5F).setSounds(STONE_SOUNDS).setLight(0.875F).setKey("furnace"));
        REGISTRY.register(
            63, "minecraft:sign", new SignBlock(SignBlockEntity.class, true).setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("sign").disableStats()
        );
        REGISTRY.register(
            64,
            "minecraft:door_wood",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("doorWood").disableStats().setSpriteName("door_wood")
        );
        REGISTRY.register(65, "minecraft:ladder", new LadderBlock().setStrength(0.4F).setSounds(LADDER_SOUNDS).setKey("ladder").setSpriteName("ladder"));
        REGISTRY.register(66, "minecraft:rail_normal", new RailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("rail").setSpriteName("rail_normal"));
        REGISTRY.register(67, "minecraft:stairs_stone", new StairsBlock(var0, 0).setKey("stairsStone"));
        REGISTRY.register(
            68, "minecraft:sign_wall", new SignBlock(SignBlockEntity.class, false).setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("sign").disableStats()
        );
        REGISTRY.register(69, "minecraft:lever", new LeverBlock().setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("lever").setSpriteName("lever"));
        REGISTRY.register(
            70,
            "minecraft:pressureplate_stone",
            new PressurePlateBlock("stone", Material.STONE, PressurePlateBlock__ActivationRule.MOBS)
                .setStrength(0.5F)
                .setSounds(STONE_SOUNDS)
                .setKey("pressurePlate")
        );
        REGISTRY.register(
            71,
            "minecraft:door_iron",
            new DoorBlock(Material.IRON).setStrength(5.0F).setSounds(METAL_SOUNDS).setKey("doorIron").disableStats().setSpriteName("door_iron")
        );
        REGISTRY.register(
            72,
            "minecraft:pressureplate_wood",
            new PressurePlateBlock("planks_oak", Material.WOOD, PressurePlateBlock__ActivationRule.EVERYTHING)
                .setStrength(0.5F)
                .setSounds(WOOD_SOUNDS)
                .setKey("pressurePlate")
        );
        REGISTRY.register(
            73,
            "minecraft:redstone_ore",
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
            "minecraft:redstone_ore_on",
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
            "minecraft:redstone_torch_off",
            new RedstoneTorchBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("notGate").setSpriteName("redstone_torch_off")
        );
        REGISTRY.register(
            76,
            "minecraft:redstone_torch_on",
            new RedstoneTorchBlock(true)
                .setStrength(0.0F)
                .setLight(0.5F)
                .setSounds(WOOD_SOUNDS)
                .setKey("notGate")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
                .setSpriteName("redstone_torch_on")
        );
        REGISTRY.register(77, "minecraft:button_stone", new StoneButtonBlock().setStrength(0.5F).setSounds(STONE_SOUNDS).setKey("button"));
        REGISTRY.register(
            78, "minecraft:snow_top", new SnowLayerBlock().setStrength(0.1F).setSounds(SNOW_SOUNDS).setKey("snow").setOpacity(0).setSpriteName("snow")
        );
        REGISTRY.register(79, "minecraft:ice", new IceBlock().setStrength(0.5F).setOpacity(3).setSounds(GLASS_SOUNDS).setKey("ice").setSpriteName("ice"));
        REGISTRY.register(80, "minecraft:snow", new SnowBlock().setStrength(0.2F).setSounds(SNOW_SOUNDS).setKey("snow").setSpriteName("snow"));
        REGISTRY.register(81, "minecraft:cactus", new CactusBlock().setStrength(0.4F).setSounds(CLOTH_SOUNDS).setKey("cactus").setSpriteName("cactus"));
        REGISTRY.register(82, "minecraft:clay", new ClayBlock().setStrength(0.6F).setSounds(GRAVEL_SOUNDS).setKey("clay").setSpriteName("clay"));
        REGISTRY.register(
            83, "minecraft:reeds", new SugarCaneBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("reeds").disableStats().setSpriteName("reeds")
        );
        REGISTRY.register(
            84,
            "minecraft:jukebox",
            new JukeboxBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("jukebox").setSpriteName("jukebox")
        );
        REGISTRY.register(
            85,
            "minecraft:fence",
            new FenceBlock("planks_oak", Material.WOOD).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("fence")
        );
        Block var5 = new PumpkinBlock(false).setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("pumpkin").setSpriteName("pumpkin");
        REGISTRY.register(86, "minecraft:pumpkin", var5);
        REGISTRY.register(
            87, "minecraft:netherrack", new NetherrackBlock().setStrength(0.4F).setSounds(STONE_SOUNDS).setKey("hellrock").setSpriteName("netherrack")
        );
        REGISTRY.register(88, "minecraft:soul_sand", new SoulSandBlock().setStrength(0.5F).setSounds(SAND_SOUNDS).setKey("hellsand").setSpriteName("soul_sand"));
        REGISTRY.register(
            89,
            "minecraft:glowstone",
            new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setSounds(GLASS_SOUNDS).setLight(1.0F).setKey("lightgem").setSpriteName("glowstone")
        );
        REGISTRY.register(
            90, "minecraft:portal", new PortalBlock().setStrength(-1.0F).setSounds(GLASS_SOUNDS).setLight(0.75F).setKey("portal").setSpriteName("portal")
        );
        REGISTRY.register(
            91,
            "minecraft:pumpkin_lit",
            new PumpkinBlock(true).setStrength(1.0F).setSounds(WOOD_SOUNDS).setLight(1.0F).setKey("litpumpkin").setSpriteName("pumpkin")
        );
        REGISTRY.register(92, "minecraft:cake", new CakeBlock().setStrength(0.5F).setSounds(CLOTH_SOUNDS).setKey("cake").disableStats().setSpriteName("cake"));
        REGISTRY.register(
            93,
            "minecraft:repeater_off",
            new RepeaterBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("diode").disableStats().setSpriteName("repeater_off")
        );
        REGISTRY.register(
            94,
            "minecraft:repeater_on",
            new RepeaterBlock(true).setStrength(0.0F).setLight(0.625F).setSounds(WOOD_SOUNDS).setKey("diode").disableStats().setSpriteName("repeater_on")
        );
        REGISTRY.register(
            95,
            "minecraft:chest_locked_aprilfools",
            new AprilFoolsChestBlock().setStrength(0.0F).setLight(1.0F).setSounds(WOOD_SOUNDS).setKey("lockedchest").setTicksRandomly(true)
        );
        REGISTRY.register(
            96,
            "minecraft:trapdoor",
            new TrapdoorBlock(Material.WOOD).setStrength(3.0F).setSounds(WOOD_SOUNDS).setKey("trapdoor").disableStats().setSpriteName("trapdoor")
        );
        REGISTRY.register(97, "minecraft:monster_egg", new InfestedBlock().setStrength(0.75F).setKey("monsterStoneEgg"));
        Block var6 = new StonebrickBlock()
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("stonebricksmooth")
            .setSpriteName("stonebrick");
        REGISTRY.register(98, "minecraft:stonebrick", var6);
        REGISTRY.register(
            99,
            "minecraft:mushroom_block_brown",
            new MushroomBlock(Material.WOOD, 0).setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("mushroom").setSpriteName("mushroom_block")
        );
        REGISTRY.register(
            100,
            "minecraft:mushroom_block_red",
            new MushroomBlock(Material.WOOD, 1).setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("mushroom").setSpriteName("mushroom_block")
        );
        REGISTRY.register(
            101,
            "minecraft:iron_bars",
            new PaneBlock("iron_bars", "iron_bars", Material.IRON, true)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(METAL_SOUNDS)
                .setKey("fenceIron")
        );
        REGISTRY.register(
            102,
            "minecraft:glass_pane",
            new PaneBlock("glass", "glass_pane_top", Material.GLASS, false).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("thinGlass")
        );
        Block var7 = new MelonBlock().setStrength(1.0F).setSounds(WOOD_SOUNDS).setKey("melon").setSpriteName("melon");
        REGISTRY.register(103, "minecraft:melon", var7);
        REGISTRY.register(
            104, "minecraft:pumpkin_stem", new StemBlock(var5).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("pumpkinStem").setSpriteName("pumpkin_stem")
        );
        REGISTRY.register(
            105, "minecraft:melon_stem", new StemBlock(var7).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("pumpkinStem").setSpriteName("melon_stem")
        );
        REGISTRY.register(106, "minecraft:vine", new VineBlock().setStrength(0.2F).setSounds(GRASS_SOUNDS).setKey("vine").setSpriteName("vine"));
        REGISTRY.register(
            107, "minecraft:fence_gate", new FenceGateBlock().setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("fenceGate")
        );
        REGISTRY.register(108, "minecraft:stair_brick", new StairsBlock(var3, 0).setKey("stairsBrick"));
        REGISTRY.register(109, "minecraft:stair_stonebrick", new StairsBlock(var6, 0).setKey("stairsStoneBrickSmooth"));
        REGISTRY.register(110, "minecraft:mycelium", new MyceliumBlock().setStrength(0.6F).setSounds(GRASS_SOUNDS).setKey("mycel").setSpriteName("mycelium"));
        REGISTRY.register(
            111, "minecraft:waterlily", new LilyPadBlock().setStrength(0.0F).setSounds(GRASS_SOUNDS).setKey("waterlily").setSpriteName("waterlily")
        );
        Block var8 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(STONE_SOUNDS)
            .setKey("netherBrick")
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
            .setSpriteName("nether_brick");
        REGISTRY.register(112, "minecraft:nether_brick", var8);
        REGISTRY.register(
            113,
            "minecraft:fence_nether",
            new FenceBlock("nether_brick", Material.STONE).setStrength(2.0F).setBlastResistance(10.0F).setSounds(STONE_SOUNDS).setKey("netherFence")
        );
        REGISTRY.register(114, "minecraft:stairs_netherbrick", new StairsBlock(var8, 0).setKey("stairsNetherBrick"));
        REGISTRY.register(115, "minecraft:nether_wart", new NetherWartBlock().setKey("netherStalk").setSpriteName("nether_wart"));
        REGISTRY.register(
            116,
            "minecraft:enchanting_table",
            new EnchantingTableBlock().setStrength(5.0F).setBlastResistance(2000.0F).setKey("enchantmentTable").setSpriteName("enchanting_table")
        );
        REGISTRY.register(
            117, "minecraft:brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLight(0.125F).setKey("brewingStand").setSpriteName("brewing_stand")
        );
        REGISTRY.register(118, "minecraft:cauldron", new CauldronBlock().setStrength(2.0F).setKey("cauldron").setSpriteName("cauldron"));
        REGISTRY.register(119, "minecraft:portal_end", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        REGISTRY.register(
            120,
            "minecraft:endframe",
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
            "minecraft:end_stone",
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
            "minecraft:dragon_egg",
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
            "minecraft:redstone_lamp_off",
            new RedstoneLampBlock(false)
                .setStrength(0.3F)
                .setSounds(GLASS_SOUNDS)
                .setKey("redstoneLight")
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
                .setSpriteName("redstone_lamp_off")
        );
        REGISTRY.register(
            124,
            "minecraft:redstone_lamp_on",
            new RedstoneLampBlock(true).setStrength(0.3F).setSounds(GLASS_SOUNDS).setKey("redstoneLight").setSpriteName("redstone_lamp_on")
        );
        REGISTRY.register(
            125, "minecraft:slab_wood", new WoodenSlabBlock(true).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("woodSlab")
        );
        REGISTRY.register(
            126, "minecraft:slab_wood_half", new WoodenSlabBlock(false).setStrength(2.0F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("woodSlab")
        );
        REGISTRY.register(
            127, "minecraft:cocoa", new CocoaBlock().setStrength(0.2F).setBlastResistance(5.0F).setSounds(WOOD_SOUNDS).setKey("cocoa").setSpriteName("cocoa")
        );
        REGISTRY.register(128, "minecraft:stairs_sandstone", new StairsBlock(var2, 0).setKey("stairsSandStone"));
        REGISTRY.register(
            129,
            "minecraft:emerald_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("oreEmerald").setSpriteName("emerald_ore")
        );
        REGISTRY.register(
            130,
            "minecraft:chest_ender",
            new EnderChestBlock().setStrength(22.5F).setBlastResistance(1000.0F).setSounds(STONE_SOUNDS).setKey("enderChest").setLight(0.5F)
        );
        REGISTRY.register(131, "minecraft:trip_wire_source", new TripwireHookBlock().setKey("tripWireSource").setSpriteName("trip_wire_source"));
        REGISTRY.register(132, "minecraft:trip_wire", new TripwireBlock().setKey("tripWire").setSpriteName("trip_wire"));
        REGISTRY.register(
            133,
            "minecraft:emerald_block",
            new MineralBlock().setStrength(5.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockEmerald").setSpriteName("emerald_block")
        );
        REGISTRY.register(134, "minecraft:stairs_wood_spruce", new StairsBlock(var1, 1).setKey("stairsWoodSpruce"));
        REGISTRY.register(135, "minecraft:stairs_wood_birch", new StairsBlock(var1, 2).setKey("stairsWoodBirch"));
        REGISTRY.register(136, "minecraft:stairs_wood_jungle", new StairsBlock(var1, 3).setKey("stairsWoodJungle"));
        REGISTRY.register(
            137,
            "minecraft:command_block",
            new CommandBlock().setUnbreakable().setBlastResistance(6000000.0F).setKey("commandBlock").setSpriteName("command_block")
        );
        REGISTRY.register(138, "minecraft:beacon", new BeaconBlock().setKey("beacon").setLight(1.0F).setSpriteName("beacon"));
        REGISTRY.register(139, "minecraft:wall_cobble", new WallBlock(var0).setKey("cobbleWall"));
        REGISTRY.register(
            140, "minecraft:flower_pot", new FlowerPotBlock().setStrength(0.0F).setSounds(DEFAULT_SOUNDS).setKey("flowerPot").setSpriteName("flower_pot")
        );
        REGISTRY.register(141, "minecraft:carrots", new CarrotsBlock().setKey("carrots").setSpriteName("carrots"));
        REGISTRY.register(142, "minecraft:potatoes", new PotatoesBlock().setKey("potatoes").setSpriteName("potatoes"));
        REGISTRY.register(143, "minecraft:button_wood", new WoodenButtonBlock().setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("button"));
        REGISTRY.register(144, "minecraft:skull", new SkullBlock().setStrength(1.0F).setSounds(STONE_SOUNDS).setKey("skull").setSpriteName("skull"));
        REGISTRY.register(145, "minecraft:anvil", new AnvilBlock().setStrength(5.0F).setSounds(ANVIL_SOUNDS).setBlastResistance(2000.0F).setKey("anvil"));
        REGISTRY.register(146, "minecraft:chest_trap", new ChestBlock(1).setStrength(2.5F).setSounds(WOOD_SOUNDS).setKey("chestTrap"));
        REGISTRY.register(
            147,
            "minecraft:weighted_plate_light",
            new WeightedPressurePlateBlock("gold_block", Material.IRON, 15).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("weightedPlate_light")
        );
        REGISTRY.register(
            148,
            "minecraft:weighted_plate_heavy",
            new WeightedPressurePlateBlock("iron_block", Material.IRON, 150).setStrength(0.5F).setSounds(WOOD_SOUNDS).setKey("weightedPlate_heavy")
        );
        REGISTRY.register(
            149,
            "minecraft:comparator_off",
            new ComparatorBlock(false).setStrength(0.0F).setSounds(WOOD_SOUNDS).setKey("comparator").disableStats().setSpriteName("comparator_off")
        );
        REGISTRY.register(
            150,
            "minecraft:comparator_on",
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
            "minecraft:daylight_detector",
            new DaylightDetectorBlock().setStrength(0.2F).setSounds(WOOD_SOUNDS).setKey("daylightDetector").setSpriteName("daylight_detector")
        );
        REGISTRY.register(
            152,
            "minecraft:redstone_block",
            new RedstoneBlock().setStrength(5.0F).setBlastResistance(10.0F).setSounds(METAL_SOUNDS).setKey("blockRedstone").setSpriteName("redstone_block")
        );
        REGISTRY.register(
            153,
            "minecraft:quartz_ore",
            new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(STONE_SOUNDS).setKey("netherquartz").setSpriteName("quartz_ore")
        );
        REGISTRY.register(
            154,
            "minecraft:hopper",
            new HopperBlock().setStrength(3.0F).setBlastResistance(8.0F).setSounds(WOOD_SOUNDS).setKey("hopper").setSpriteName("hopper")
        );
        Block var9 = new QuartzBlock().setSounds(STONE_SOUNDS).setStrength(0.8F).setKey("quartzBlock").setSpriteName("quartz_block");
        REGISTRY.register(155, "minecraft:quartz_block", var9);
        REGISTRY.register(156, "minecraft:stairs_quartz", new StairsBlock(var9, 0).setKey("stairsQuartz"));
        REGISTRY.register(
            157,
            "minecraft:rail_activator",
            new PoweredRailBlock().setStrength(0.7F).setSounds(METAL_SOUNDS).setKey("activatorRail").setSpriteName("rail_activator")
        );
        REGISTRY.register(158, "minecraft:dropper", new DropperBlock().setStrength(3.5F).setSounds(STONE_SOUNDS).setKey("dropper").setSpriteName("dropper"));
        REGISTRY.register(
            159,
            "minecraft:hardened_clay_stained",
            new ColoredBlock(Material.STONE)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("clayHardenedStained")
                .setSpriteName("hardened_clay_stained")
        );
        REGISTRY.register(
            170,
            "minecraft:hay_block",
            new HayBlock()
                .setStrength(0.5F)
                .setSounds(GRASS_SOUNDS)
                .setKey("hayBlock")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("hay_block")
        );
        REGISTRY.register(171, "minecraft:wool_carpet", new CarpetBlock().setStrength(0.1F).setSounds(CLOTH_SOUNDS).setKey("woolCarpet").setOpacity(0));
        REGISTRY.register(
            172,
            "minecraft:hardened_clay",
            new Block(Material.STONE)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("clayHardened")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("hardened_clay")
        );
        REGISTRY.register(
            173,
            "minecraft:coal_block",
            new Block(Material.STONE)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(STONE_SOUNDS)
                .setKey("blockCoal")
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
                .setSpriteName("coal_block")
        );
        REGISTRY.register(
            174, "minecraft:ice_packed", new PackedIceBlock().setStrength(0.5F).setSounds(GLASS_SOUNDS).setKey("icePacked").setSpriteName("ice_packed")
        );
        REGISTRY.register(175, "minecraft:double_plant", new DoublePlantBlock());

        for (Block var11 : REGISTRY.values()) {
            if (var11 != null) {
                boolean var12 = false;
                boolean var13 = var11.getRenderType() == 10;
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

    protected Block(Material var1) {
        this.material = var1;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.opaqueCube = this.isSolidRender();
        this.opacity = this.isSolidRender() ? 255 : 0;
        this.isTranslucent = !var1.isOpaque();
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

    public static boolean isSolid(Block var0) {
        return var0 == null ? false : var0.material.isSolidBlocking() && var0.isCube() && !var0.isSignalSource();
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

    public boolean isFaceSolid(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getMaterial(var2, var3, var4).isSolid();
    }

    @Environment(EnvType.CLIENT)
    public float getBrightness(WorldView var1, int var2, int var3, int var4) {
        return var1.getBrightness(var2, var3, var4, getLight(var1.getBlock(var2, var3, var4)));
    }

    @Environment(EnvType.CLIENT)
    public int getLightColor(WorldView var1, int var2, int var3, int var4) {
        return var1.getLightColor(var2, var3, var4, getLight(var1.getBlock(var2, var3, var4)));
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

    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        Box var8 = this.getCollisionShape(var1, var2, var3, var4);
        if (var8 != null && var5.intersects(var8)) {
            var6.add(var8);
        }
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

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
    }

    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
    }

    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
    }

    public int getTickRate(World var1) {
        return 10;
    }

    public void onAdded(World var1, int var2, int var3, int var4) {
    }

    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
    }

    public int getBaseDropCount(Random var1) {
        return 1;
    }

    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(this);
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
                    Item var10 = this.getDropItem(var5, var1.random, var7);
                    if (var10 != null) {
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

    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5, ItemStack var6) {
        return this.canBePlaced(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    public int getRenderLayer() {
        return 0;
    }

    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        return this.canBePlaced(var1, var2, var3, var4);
    }

    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        return var5 == null || var5.material.isReplaceable();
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

    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return 0;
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
        var2.incrementStat(Stats.BLOCKS_MINED[getId(this)], 1);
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
        Item var3 = Item.byBlock(this);
        if (var3 != null && var3.hasCustomData()) {
            var2 = var1;
        }

        return new ItemStack(var3, 1, var2);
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

    public void onFallenOn(World var1, int var2, int var3, int var4, Entity var5, float var6) {
    }

    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLight(WorldView var1, int var2, int var3, int var4) {
        return var1.isSolidBlock(var2, var3, var4) ? 0.2F : 1.0F;
    }

    @Environment(EnvType.CLIENT)
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byBlock(this);
    }

    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return this.getDropItemMetadata(var1.getBlockMetadata(var2, var3, var4));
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

    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
    }

    public void beforeRemoved(World var1, int var2, int var3, int var4, int var5) {
    }

    public void randomPrecipitationTick(World var1, int var2, int var3, int var4) {
    }

    public boolean acceptsImmediateTicks() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasPickItemMetadata() {
        return false;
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

    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return 0;
    }

    protected Block setSpriteName(String var1) {
        this.spriteName = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    protected String getSpriteName() {
        return this.spriteName == null ? "MISSING_ICON_TILE_" + getId(this) + "_" + this.key : this.spriteName;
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

