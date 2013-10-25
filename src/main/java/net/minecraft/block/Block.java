package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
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
import net.minecraft.util.registry.BiDefaultedRegistry;
import net.minecraft.util.registry.SimpleRegistry;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

/**
 * The Block class provides useful methods and fields for creation of Blocks.
 * All blocks extend the Block class.
 * The Block class also registers all the blocks.
 */
public class Block {
    public static final SimpleRegistry REGISTRY = new BiDefaultedRegistry("air");
    private ItemGroup itemGroup;
    protected String textureName;
    public static final BlockSoundGroup UNKNOWN_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup WOOD_SOUND_GROUP = new BlockSoundGroup("wood", 1.0F, 1.0F);
    public static final BlockSoundGroup GRAVEL_SOUND_GROUP = new BlockSoundGroup("gravel", 1.0F, 1.0F);
    public static final BlockSoundGroup GRASS_SOUND_GROUP = new BlockSoundGroup("grass", 1.0F, 1.0F);
    public static final BlockSoundGroup STONE_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup RAIL_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.5F);
    public static final BlockSoundGroup GLASS_SOUND_GROUP = new GlassSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup CLOTH_SOUND_GROUP = new BlockSoundGroup("cloth", 1.0F, 1.0F);
    public static final BlockSoundGroup SAND_SOUND_GROUP = new BlockSoundGroup("sand", 1.0F, 1.0F);
    public static final BlockSoundGroup SNOW_SOUND_GROUP = new BlockSoundGroup("snow", 1.0F, 1.0F);
    public static final BlockSoundGroup LADDER_SOUND_GROUP = new LadderSoundGroup("ladder", 1.0F, 1.0F);
    public static final BlockSoundGroup ANVIL_SOUND_GROUP = new AnvilSoundGroup("anvil", 0.3F, 1.0F);
    /**
     * Specifies whether the current block is a full block
     */
    protected boolean fullBlock;
    /**
     * Stores the light opacity of the block
     */
    protected int opacity;
    /**
     * Specifies whether the current block is translucent
     */
    protected boolean translucent;
    /**
     * Stores the block's luminescence
     */
    protected int lightLevel;
    protected boolean useNeighbourLight;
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
    protected final Material material;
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

    /**
     * Returns a certain block's id
     * @return Block id
     * 
     * @param block the block for which the id is returned
     */
    public static int getIdByBlock(Block var0) {
        return REGISTRY.getRawId(var0);
    }

    /**
     * Returns a certain block from its id
     * @return The Block
     * 
     * @param id the id for which the Block is returned
     */
    public static Block getById(int var0) {
        return (Block)REGISTRY.getByRawId(var0);
    }

    /**
     * Returns a block by converting a item to a block
     * @return The block
     * 
     * @param item the item that must be converted to a block
     */
    public static Block getBlockFromItem(Item var0) {
        return getById(Item.getRawId(var0));
    }

    /**
     * Returns a block from it's name
     * @return The block
     * 
     * @param id the block's name
     */
    public static Block get(String var0) {
        if (REGISTRY.containsKey(var0)) {
            return (Block)REGISTRY.get(var0);
        }

        try {
            return (Block)REGISTRY.getByRawId(Integer.parseInt(var0));
        } catch (NumberFormatException var2) {
            return null;
        }
    }

    /**
     * Checks whether the current block is a full block
     * @return fullBlock
     */
    public boolean isFullBlock() {
        return this.fullBlock;
    }

    /**
     * Returns the current block's opacity
     * @return opacity
     */
    public int getOpacity() {
        return this.opacity;
    }

    /**
     * Checks whether the current block is translucent
     * @return translucent
     */
    @Environment(EnvType.CLIENT)
    public boolean isTranslucent() {
        return this.translucent;
    }

    /**
     * Returns the block's luminescence
     * @return lightLevel
     */
    public int getLightLevel() {
        return this.lightLevel;
    }

    /**
     * Checks whether the current block uses light from the adjacent block
     * @return useNeighbourLight
     */
    public boolean usesNeighbourLight() {
        return this.useNeighbourLight;
    }

    /**
     * Returns the block's material
     * @return material
     */
    public Material getMaterial() {
        return this.material;
    }

    public MaterialColor getMapColor(int var1) {
        return this.getMaterial().getColor();
    }

    /**
     * Registers all blocks
     */
    public static void setup() {
        REGISTRY.add(0, "air", new AirBlock().setTranslationKey("air"));
        REGISTRY.add(
            1,
            "stone",
            new StoneBlock().setStrength(1.5F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stone").method_5546("stone")
        );
        REGISTRY.add(2, "grass", new GrassBlock().setStrength(0.6F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("grass").method_5546("grass"));
        REGISTRY.add(3, "dirt", new DirtBlock().setStrength(0.5F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("dirt").method_5546("dirt"));
        Block var0 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("stonebrick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS)
            .method_5546("cobblestone");
        REGISTRY.add(4, "cobblestone", var0);
        Block var1 = new PlanksBlock()
            .setStrength(2.0F)
            .setResistance(5.0F)
            .setBlockSoundGroup(WOOD_SOUND_GROUP)
            .setTranslationKey("wood")
            .method_5546("planks");
        REGISTRY.add(5, "planks", var1);
        REGISTRY.add(
            6, "sapling", new SaplingBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("sapling").method_5546("sapling")
        );
        REGISTRY.add(
            7,
            "bedrock",
            new Block(Material.STONE)
                .setUnbreakable()
                .setResistance(6000000.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("bedrock")
                .disableStats()
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("bedrock")
        );
        REGISTRY.add(
            8,
            "flowing_water",
            new FlowingFluidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setTranslationKey("water").disableStats().method_5546("water_flow")
        );
        REGISTRY.add(
            9, "water", new FluidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setTranslationKey("water").disableStats().method_5546("water_still")
        );
        REGISTRY.add(
            10,
            "flowing_lava",
            new FlowingFluidBlock(Material.LAVA).setStrength(100.0F).setLightLevel(1.0F).setTranslationKey("lava").disableStats().method_5546("lava_flow")
        );
        REGISTRY.add(
            11,
            "lava",
            new FluidBlock(Material.LAVA).setStrength(100.0F).setLightLevel(1.0F).setTranslationKey("lava").disableStats().method_5546("lava_still")
        );
        REGISTRY.add(12, "sand", new SandBlock().setStrength(0.5F).setBlockSoundGroup(SAND_SOUND_GROUP).setTranslationKey("sand").method_5546("sand"));
        REGISTRY.add(13, "gravel", new GravelBlock().setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("gravel").method_5546("gravel"));
        REGISTRY.add(
            14,
            "gold_ore",
            new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreGold").method_5546("gold_ore")
        );
        REGISTRY.add(
            15,
            "iron_ore",
            new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreIron").method_5546("iron_ore")
        );
        REGISTRY.add(
            16,
            "coal_ore",
            new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreCoal").method_5546("coal_ore")
        );
        REGISTRY.add(17, "log", new Log1Block().setTranslationKey("log").method_5546("log"));
        REGISTRY.add(18, "leaves", new Leaves1Block().setTranslationKey("leaves").method_5546("leaves"));
        REGISTRY.add(19, "sponge", new SpongeBlock().setStrength(0.6F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("sponge").method_5546("sponge"));
        REGISTRY.add(
            20,
            "glass",
            new GlassBlock(Material.GLASS, false).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("glass").method_5546("glass")
        );
        REGISTRY.add(
            21,
            "lapis_ore",
            new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreLapis").method_5546("lapis_ore")
        );
        REGISTRY.add(
            22,
            "lapis_block",
            new MetalBlockBlock(MaterialColor.LAPIS)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("blockLapis")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("lapis_block")
        );
        REGISTRY.add(
            23,
            "dispenser",
            new DispenserBlock().setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("dispenser").method_5546("dispenser")
        );
        Block var2 = new SandstoneBlock().setBlockSoundGroup(STONE_SOUND_GROUP).setStrength(0.8F).setTranslationKey("sandStone").method_5546("sandstone");
        REGISTRY.add(24, "sandstone", var2);
        REGISTRY.add(25, "noteblock", new NoteBlock().setStrength(0.8F).setTranslationKey("musicBlock").method_5546("noteblock"));
        REGISTRY.add(26, "bed", new BedBlock().setStrength(0.2F).setTranslationKey("bed").disableStats().method_5546("bed"));
        REGISTRY.add(
            27,
            "golden_rail",
            new PoweredRailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("goldenRail").method_5546("rail_golden")
        );
        REGISTRY.add(
            28,
            "detector_rail",
            new DetectorRailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("detectorRail").method_5546("rail_detector")
        );
        REGISTRY.add(29, "sticky_piston", new PistonBlock(true).setTranslationKey("pistonStickyBase"));
        REGISTRY.add(30, "web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setTranslationKey("web").method_5546("web"));
        REGISTRY.add(31, "tallgrass", new TallPlantBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("tallgrass"));
        REGISTRY.add(
            32, "deadbush", new DeadBushBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("deadbush").method_5546("deadbush")
        );
        REGISTRY.add(33, "piston", new PistonBlock(false).setTranslationKey("pistonBase"));
        REGISTRY.add(34, "piston_head", new PistonHeadBlock());
        REGISTRY.add(
            35,
            "wool",
            new WoolBlock(Material.WOOL).setStrength(0.8F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("cloth").method_5546("wool_colored")
        );
        REGISTRY.add(36, "piston_extension", new PistonExtensionBlock());
        REGISTRY.add(
            37,
            "yellow_flower",
            new FlowerBlock(0).setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("flower1").method_5546("flower_dandelion")
        );
        REGISTRY.add(
            38,
            "red_flower",
            new FlowerBlock(1).setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("flower2").method_5546("flower_rose")
        );
        REGISTRY.add(
            39,
            "brown_mushroom",
            new MushroomPlantBlock()
                .setStrength(0.0F)
                .setBlockSoundGroup(GRASS_SOUND_GROUP)
                .setLightLevel(0.125F)
                .setTranslationKey("mushroom")
                .method_5546("mushroom_brown")
        );
        REGISTRY.add(
            40,
            "red_mushroom",
            new MushroomPlantBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("mushroom").method_5546("mushroom_red")
        );
        REGISTRY.add(
            41,
            "gold_block",
            new MetalBlockBlock(MaterialColor.GOLD)
                .setStrength(3.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockGold")
                .method_5546("gold_block")
        );
        REGISTRY.add(
            42,
            "iron_block",
            new MetalBlockBlock(MaterialColor.IRON)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockIron")
                .method_5546("iron_block")
        );
        REGISTRY.add(
            43,
            "double_stone_slab",
            new StoneSlabBlock(true).setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stoneSlab")
        );
        REGISTRY.add(
            44,
            "stone_slab",
            new StoneSlabBlock(false).setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stoneSlab")
        );
        Block var3 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("brick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS)
            .method_5546("brick");
        REGISTRY.add(45, "brick_block", var3);
        REGISTRY.add(46, "tnt", new TntBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("tnt").method_5546("tnt"));
        REGISTRY.add(
            47,
            "bookshelf",
            new BookshelfBlock().setStrength(1.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("bookshelf").method_5546("bookshelf")
        );
        REGISTRY.add(
            48,
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("stoneMoss")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("cobblestone_mossy")
        );
        REGISTRY.add(
            49,
            "obsidian",
            new ObsidianBlock()
                .setStrength(50.0F)
                .setResistance(2000.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("obsidian")
                .method_5546("obsidian")
        );
        REGISTRY.add(
            50,
            "torch",
            new TorchBlock().setStrength(0.0F).setLightLevel(0.9375F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("torch").method_5546("torch_on")
        );
        REGISTRY.add(
            51,
            "fire",
            new FireBlock()
                .setStrength(0.0F)
                .setLightLevel(1.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("fire")
                .disableStats()
                .method_5546("fire")
        );
        REGISTRY.add(
            52,
            "mob_spawner",
            new MobSpawnerBlock()
                .setStrength(5.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("mobSpawner")
                .disableStats()
                .method_5546("mob_spawner")
        );
        REGISTRY.add(53, "oak_stairs", new StairsBlock(var1, 0).setTranslationKey("stairsWood"));
        REGISTRY.add(54, "chest", new ChestBlock(0).setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("chest"));
        REGISTRY.add(
            55,
            "redstone_wire",
            new RedstoneWireBlock()
                .setStrength(0.0F)
                .setBlockSoundGroup(UNKNOWN_SOUND_GROUP)
                .setTranslationKey("redstoneDust")
                .disableStats()
                .method_5546("redstone_dust")
        );
        REGISTRY.add(
            56,
            "diamond_ore",
            new OreBlock()
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("oreDiamond")
                .method_5546("diamond_ore")
        );
        REGISTRY.add(
            57,
            "diamond_block",
            new MetalBlockBlock(MaterialColor.DIAMOND)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockDiamond")
                .method_5546("diamond_block")
        );
        REGISTRY.add(
            58,
            "crafting_table",
            new CraftingTableBlock().setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("workbench").method_5546("crafting_table")
        );
        REGISTRY.add(59, "wheat", new CropBlock().setTranslationKey("crops").method_5546("wheat"));
        Block var4 = new FarmlandBlock().setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("farmland").method_5546("farmland");
        REGISTRY.add(60, "farmland", var4);
        REGISTRY.add(
            61,
            "furnace",
            new FurnaceBlock(false).setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("furnace").setItemGroup(ItemGroup.DECORATIONS)
        );
        REGISTRY.add(
            62,
            "lit_furnace",
            new FurnaceBlock(true).setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setLightLevel(0.875F).setTranslationKey("furnace")
        );
        REGISTRY.add(
            63,
            "standing_sign",
            new AbstractSignBlock(SignBlockEntity.class, true).setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("sign").disableStats()
        );
        REGISTRY.add(
            64,
            "wooden_door",
            new DoorBlock(Material.WOOD)
                .setStrength(3.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("doorWood")
                .disableStats()
                .method_5546("door_wood")
        );
        REGISTRY.add(65, "ladder", new LadderBlock().setStrength(0.4F).setBlockSoundGroup(LADDER_SOUND_GROUP).setTranslationKey("ladder").method_5546("ladder"));
        REGISTRY.add(66, "rail", new RailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("rail").method_5546("rail_normal"));
        REGISTRY.add(67, "stone_stairs", new StairsBlock(var0, 0).setTranslationKey("stairsStone"));
        REGISTRY.add(
            68,
            "wall_sign",
            new AbstractSignBlock(SignBlockEntity.class, false).setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("sign").disableStats()
        );
        REGISTRY.add(69, "lever", new LeverBlock().setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("lever").method_5546("lever"));
        REGISTRY.add(
            70,
            "stone_pressure_plate",
            new PressurePlateBlock("stone", Material.STONE, class_171.MOBS)
                .setStrength(0.5F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("pressurePlate")
        );
        REGISTRY.add(
            71,
            "iron_door",
            new DoorBlock(Material.IRON)
                .setStrength(5.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("doorIron")
                .disableStats()
                .method_5546("door_iron")
        );
        REGISTRY.add(
            72,
            "wooden_pressure_plate",
            new PressurePlateBlock("planks_oak", Material.WOOD, class_171.EVERYTHING)
                .setStrength(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("pressurePlate")
        );
        REGISTRY.add(
            73,
            "redstone_ore",
            new RedstoneOreBlock(false)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("oreRedstone")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("redstone_ore")
        );
        REGISTRY.add(
            74,
            "lit_redstone_ore",
            new RedstoneOreBlock(true)
                .setLightLevel(0.625F)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("oreRedstone")
                .method_5546("redstone_ore")
        );
        REGISTRY.add(
            75,
            "unlit_redstone_torch",
            new RedstoneTorchBlock(false).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("notGate").method_5546("redstone_torch_off")
        );
        REGISTRY.add(
            76,
            "redstone_torch",
            new RedstoneTorchBlock(true)
                .setStrength(0.0F)
                .setLightLevel(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("notGate")
                .setItemGroup(ItemGroup.REDSTONE)
                .method_5546("redstone_torch_on")
        );
        REGISTRY.add(77, "stone_button", new StoneButtonBlock().setStrength(0.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("button"));
        REGISTRY.add(
            78,
            "snow_layer",
            new SnowLayerBlock().setStrength(0.1F).setBlockSoundGroup(SNOW_SOUND_GROUP).setTranslationKey("snow").setOpacity(0).method_5546("snow")
        );
        REGISTRY.add(
            79, "ice", new IceBlock().setStrength(0.5F).setOpacity(3).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("ice").method_5546("ice")
        );
        REGISTRY.add(80, "snow", new SnowBlock().setStrength(0.2F).setBlockSoundGroup(SNOW_SOUND_GROUP).setTranslationKey("snow").method_5546("snow"));
        REGISTRY.add(81, "cactus", new CactusBlock().setStrength(0.4F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("cactus").method_5546("cactus"));
        REGISTRY.add(82, "clay", new ClayBlock().setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("clay").method_5546("clay"));
        REGISTRY.add(
            83,
            "reeds",
            new SugarCaneBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("reeds").disableStats().method_5546("reeds")
        );
        REGISTRY.add(
            84,
            "jukebox",
            new JukeboxBlock().setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("jukebox").method_5546("jukebox")
        );
        REGISTRY.add(
            85,
            "fence",
            new FenceBlock("planks_oak", Material.WOOD).setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("fence")
        );
        Block var5 = new PumpkinBlock(false).setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("pumpkin").method_5546("pumpkin");
        REGISTRY.add(86, "pumpkin", var5);
        REGISTRY.add(
            87,
            "netherrack",
            new NetherrackBlock().setStrength(0.4F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("hellrock").method_5546("netherrack")
        );
        REGISTRY.add(
            88, "soul_sand", new SoulSandBlock().setStrength(0.5F).setBlockSoundGroup(SAND_SOUND_GROUP).setTranslationKey("hellsand").method_5546("soul_sand")
        );
        REGISTRY.add(
            89,
            "glowstone",
            new GlowstoneBlock(Material.GLASS)
                .setStrength(0.3F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setLightLevel(1.0F)
                .setTranslationKey("lightgem")
                .method_5546("glowstone")
        );
        REGISTRY.add(
            90,
            "portal",
            new NetherPortalBlock()
                .setStrength(-1.0F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setLightLevel(0.75F)
                .setTranslationKey("portal")
                .method_5546("portal")
        );
        REGISTRY.add(
            91,
            "lit_pumpkin",
            new PumpkinBlock(true)
                .setStrength(1.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setLightLevel(1.0F)
                .setTranslationKey("litpumpkin")
                .method_5546("pumpkin")
        );
        REGISTRY.add(
            92, "cake", new CakeBlock().setStrength(0.5F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("cake").disableStats().method_5546("cake")
        );
        REGISTRY.add(
            93,
            "unpowered_repeater",
            new RepeaterBlock(false)
                .setStrength(0.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("diode")
                .disableStats()
                .method_5546("repeater_off")
        );
        REGISTRY.add(
            94,
            "powered_repeater",
            new RepeaterBlock(true)
                .setStrength(0.0F)
                .setLightLevel(0.625F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("diode")
                .disableStats()
                .method_5546("repeater_on")
        );
        REGISTRY.add(
            95,
            "stained_glass",
            new StainedGlassBlock(Material.GLASS)
                .setStrength(0.3F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setTranslationKey("stainedGlass")
                .method_5546("glass")
        );
        REGISTRY.add(
            96,
            "trapdoor",
            new TrapdoorBlock(Material.WOOD)
                .setStrength(3.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("trapdoor")
                .disableStats()
                .method_5546("trapdoor")
        );
        REGISTRY.add(97, "monster_egg", new InfestedBlock().setStrength(0.75F).setTranslationKey("monsterStoneEgg"));
        Block var6 = new StoneBrickBlock()
            .setStrength(1.5F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("stonebricksmooth")
            .method_5546("stonebrick");
        REGISTRY.add(98, "stonebrick", var6);
        REGISTRY.add(
            99,
            "brown_mushroom_block",
            new MushroomBlock(Material.WOOD, 0)
                .setStrength(0.2F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("mushroom")
                .method_5546("mushroom_block")
        );
        REGISTRY.add(
            100,
            "red_mushroom_block",
            new MushroomBlock(Material.WOOD, 1)
                .setStrength(0.2F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("mushroom")
                .method_5546("mushroom_block")
        );
        REGISTRY.add(
            101,
            "iron_bars",
            new PaneBlock("iron_bars", "iron_bars", Material.IRON, true)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("fenceIron")
        );
        REGISTRY.add(
            102,
            "glass_pane",
            new PaneBlock("glass", "glass_pane_top", Material.GLASS, false)
                .setStrength(0.3F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setTranslationKey("thinGlass")
        );
        Block var7 = new MelonBlock().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("melon").method_5546("melon");
        REGISTRY.add(103, "melon_block", var7);
        REGISTRY.add(
            104,
            "pumpkin_stem",
            new StemBlock(var5).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("pumpkinStem").method_5546("pumpkin_stem")
        );
        REGISTRY.add(
            105,
            "melon_stem",
            new StemBlock(var7).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("pumpkinStem").method_5546("melon_stem")
        );
        REGISTRY.add(106, "vine", new VineBlock().setStrength(0.2F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("vine").method_5546("vine"));
        REGISTRY.add(
            107, "fence_gate", new FenceGateBlock().setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("fenceGate")
        );
        REGISTRY.add(108, "brick_stairs", new StairsBlock(var3, 0).setTranslationKey("stairsBrick"));
        REGISTRY.add(109, "stone_brick_stairs", new StairsBlock(var6, 0).setTranslationKey("stairsStoneBrickSmooth"));
        REGISTRY.add(
            110, "mycelium", new MyceliumBlock().setStrength(0.6F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("mycel").method_5546("mycelium")
        );
        REGISTRY.add(
            111,
            "waterlily",
            new LilyPadBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("waterlily").method_5546("waterlily")
        );
        Block var8 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("netherBrick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS)
            .method_5546("nether_brick");
        REGISTRY.add(112, "nether_brick", var8);
        REGISTRY.add(
            113,
            "nether_brick_fence",
            new FenceBlock("nether_brick", Material.STONE)
                .setStrength(2.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("netherFence")
        );
        REGISTRY.add(114, "nether_brick_stairs", new StairsBlock(var8, 0).setTranslationKey("stairsNetherBrick"));
        REGISTRY.add(115, "nether_wart", new NetherWartBlock().setTranslationKey("netherStalk").method_5546("nether_wart"));
        REGISTRY.add(
            116,
            "enchanting_table",
            new EnchantingTableBlock().setStrength(5.0F).setResistance(2000.0F).setTranslationKey("enchantmentTable").method_5546("enchanting_table")
        );
        REGISTRY.add(
            117,
            "brewing_stand",
            new BrewingStandBlock().setStrength(0.5F).setLightLevel(0.125F).setTranslationKey("brewingStand").method_5546("brewing_stand")
        );
        REGISTRY.add(118, "cauldron", new CauldronBlock().setStrength(2.0F).setTranslationKey("cauldron").method_5546("cauldron"));
        REGISTRY.add(119, "end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setResistance(6000000.0F));
        REGISTRY.add(
            120,
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setLightLevel(0.125F)
                .setStrength(-1.0F)
                .setTranslationKey("endPortalFrame")
                .setResistance(6000000.0F)
                .setItemGroup(ItemGroup.DECORATIONS)
                .method_5546("endframe")
        );
        REGISTRY.add(
            121,
            "end_stone",
            new Block(Material.STONE)
                .setStrength(3.0F)
                .setResistance(15.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("whiteStone")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("end_stone")
        );
        REGISTRY.add(
            122,
            "dragon_egg",
            new DragonEggBlock()
                .setStrength(3.0F)
                .setResistance(15.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setLightLevel(0.125F)
                .setTranslationKey("dragonEgg")
                .method_5546("dragon_egg")
        );
        REGISTRY.add(
            123,
            "redstone_lamp",
            new RedstoneLampBlock(false)
                .setStrength(0.3F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setTranslationKey("redstoneLight")
                .setItemGroup(ItemGroup.REDSTONE)
                .method_5546("redstone_lamp_off")
        );
        REGISTRY.add(
            124,
            "lit_redstone_lamp",
            new RedstoneLampBlock(true)
                .setStrength(0.3F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setTranslationKey("redstoneLight")
                .method_5546("redstone_lamp_on")
        );
        REGISTRY.add(
            125,
            "double_wooden_slab",
            new WoodSlabBlock(true).setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("woodSlab")
        );
        REGISTRY.add(
            126,
            "wooden_slab",
            new WoodSlabBlock(false).setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("woodSlab")
        );
        REGISTRY.add(
            127,
            "cocoa",
            new CocoaBlock().setStrength(0.2F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("cocoa").method_5546("cocoa")
        );
        REGISTRY.add(128, "sandstone_stairs", new StairsBlock(var2, 0).setTranslationKey("stairsSandStone"));
        REGISTRY.add(
            129,
            "emerald_ore",
            new OreBlock()
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("oreEmerald")
                .method_5546("emerald_ore")
        );
        REGISTRY.add(
            130,
            "ender_chest",
            new EnderChestBlock()
                .setStrength(22.5F)
                .setResistance(1000.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("enderChest")
                .setLightLevel(0.5F)
        );
        REGISTRY.add(131, "tripwire_hook", new TripwireHookBlock().setTranslationKey("tripWireSource").method_5546("trip_wire_source"));
        REGISTRY.add(132, "tripwire", new TripwireBlock().setTranslationKey("tripWire").method_5546("trip_wire"));
        REGISTRY.add(
            133,
            "emerald_block",
            new MetalBlockBlock(MaterialColor.EMERALD)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockEmerald")
                .method_5546("emerald_block")
        );
        REGISTRY.add(134, "spruce_stairs", new StairsBlock(var1, 1).setTranslationKey("stairsWoodSpruce"));
        REGISTRY.add(135, "birch_stairs", new StairsBlock(var1, 2).setTranslationKey("stairsWoodBirch"));
        REGISTRY.add(136, "jungle_stairs", new StairsBlock(var1, 3).setTranslationKey("stairsWoodJungle"));
        REGISTRY.add(
            137, "command_block", new CommandBlock().setUnbreakable().setResistance(6000000.0F).setTranslationKey("commandBlock").method_5546("command_block")
        );
        REGISTRY.add(138, "beacon", new BeaconBlock().setTranslationKey("beacon").setLightLevel(1.0F).method_5546("beacon"));
        REGISTRY.add(139, "cobblestone_wall", new WallBlock(var0).setTranslationKey("cobbleWall"));
        REGISTRY.add(
            140,
            "flower_pot",
            new FlowerPotBlock().setStrength(0.0F).setBlockSoundGroup(UNKNOWN_SOUND_GROUP).setTranslationKey("flowerPot").method_5546("flower_pot")
        );
        REGISTRY.add(141, "carrots", new CarrotsBlock().setTranslationKey("carrots").method_5546("carrots"));
        REGISTRY.add(142, "potatoes", new PotatoesBlock().setTranslationKey("potatoes").method_5546("potatoes"));
        REGISTRY.add(143, "wooden_button", new WoodButtonBlock().setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("button"));
        REGISTRY.add(144, "skull", new SkullBlock().setStrength(1.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("skull").method_5546("skull"));
        REGISTRY.add(145, "anvil", new AnvilBlock().setStrength(5.0F).setBlockSoundGroup(ANVIL_SOUND_GROUP).setResistance(2000.0F).setTranslationKey("anvil"));
        REGISTRY.add(146, "trapped_chest", new ChestBlock(1).setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("chestTrap"));
        REGISTRY.add(
            147,
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock("gold_block", Material.IRON, 15)
                .setStrength(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("weightedPlate_light")
        );
        REGISTRY.add(
            148,
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock("iron_block", Material.IRON, 150)
                .setStrength(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("weightedPlate_heavy")
        );
        REGISTRY.add(
            149,
            "unpowered_comparator",
            new ComparatorBlock(false)
                .setStrength(0.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("comparator")
                .disableStats()
                .method_5546("comparator_off")
        );
        REGISTRY.add(
            150,
            "powered_comparator",
            new ComparatorBlock(true)
                .setStrength(0.0F)
                .setLightLevel(0.625F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("comparator")
                .disableStats()
                .method_5546("comparator_on")
        );
        REGISTRY.add(
            151,
            "daylight_detector",
            new DaylightDetectorBlock()
                .setStrength(0.2F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("daylightDetector")
                .method_5546("daylight_detector")
        );
        REGISTRY.add(
            152,
            "redstone_block",
            new RedstoneBlock(MaterialColor.LAVA)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockRedstone")
                .method_5546("redstone_block")
        );
        REGISTRY.add(
            153,
            "quartz_ore",
            new OreBlock()
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("netherquartz")
                .method_5546("quartz_ore")
        );
        REGISTRY.add(
            154,
            "hopper",
            new HopperBlock().setStrength(3.0F).setResistance(8.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("hopper").method_5546("hopper")
        );
        Block var9 = new QuartzBlock().setBlockSoundGroup(STONE_SOUND_GROUP).setStrength(0.8F).setTranslationKey("quartzBlock").method_5546("quartz_block");
        REGISTRY.add(155, "quartz_block", var9);
        REGISTRY.add(156, "quartz_stairs", new StairsBlock(var9, 0).setTranslationKey("stairsQuartz"));
        REGISTRY.add(
            157,
            "activator_rail",
            new PoweredRailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("activatorRail").method_5546("rail_activator")
        );
        REGISTRY.add(
            158, "dropper", new DropperBlock().setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("dropper").method_5546("dropper")
        );
        REGISTRY.add(
            159,
            "stained_hardened_clay",
            new WoolBlock(Material.STONE)
                .setStrength(1.25F)
                .setResistance(7.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("clayHardenedStained")
                .method_5546("hardened_clay_stained")
        );
        REGISTRY.add(
            160,
            "stained_glass_pane",
            new StainedGlassPaneBlock().setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("thinStainedGlass").method_5546("glass")
        );
        REGISTRY.add(161, "leaves2", new Leaves2Block().setTranslationKey("leaves").method_5546("leaves"));
        REGISTRY.add(162, "log2", new Log2Block().setTranslationKey("log").method_5546("log"));
        REGISTRY.add(163, "acacia_stairs", new StairsBlock(var1, 4).setTranslationKey("stairsWoodAcacia"));
        REGISTRY.add(164, "dark_oak_stairs", new StairsBlock(var1, 5).setTranslationKey("stairsWoodDarkOak"));
        REGISTRY.add(
            170,
            "hay_block",
            new HayBlock()
                .setStrength(0.5F)
                .setBlockSoundGroup(GRASS_SOUND_GROUP)
                .setTranslationKey("hayBlock")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("hay_block")
        );
        REGISTRY.add(171, "carpet", new CarpetBlock().setStrength(0.1F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("woolCarpet").setOpacity(0));
        REGISTRY.add(
            172,
            "hardened_clay",
            new HardenedClayBlock()
                .setStrength(1.25F)
                .setResistance(7.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("clayHardened")
                .method_5546("hardened_clay")
        );
        REGISTRY.add(
            173,
            "coal_block",
            new Block(Material.STONE)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("blockCoal")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
                .method_5546("coal_block")
        );
        REGISTRY.add(
            174,
            "packed_ice",
            new PackedIceBlock().setStrength(0.5F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("icePacked").method_5546("ice_packed")
        );
        REGISTRY.add(175, "double_plant", new DoublePlantBlock());

        for (Block var11 : REGISTRY) {
            if (var11.material == Material.AIR) {
                var11.useNeighbourLight = false;
            } else {
                boolean var12 = false;
                boolean var13 = var11.getBlockType() == 10;
                boolean var14 = var11 instanceof SlabBlock;
                boolean var15 = var11 == var4;
                boolean var16 = var11.translucent;
                boolean var17 = var11.opacity == 0;
                if (var13 || var14 || var15 || var16 || var17) {
                    var12 = true;
                }

                var11.useNeighbourLight = var12;
            }
        }
    }

    protected Block(Material var1) {
        this.material = var1;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.fullBlock = this.hasTransparency();
        this.opacity = this.hasTransparency() ? 255 : 0;
        this.translucent = !var1.isTranslucent();
    }

    protected Block setBlockSoundGroup(BlockSoundGroup var1) {
        this.soundGroup = var1;
        return this;
    }

    /**
     * Sets the block's light opacity. Used in registering blocks.
     * @return The current block
     * 
     * @param opacity the block's light opacity
     */
    protected Block setOpacity(int var1) {
        this.opacity = var1;
        return this;
    }

    /**
     * Sets the block's luminescence. Used in registering blocks.
     * @return The current block
     * 
     * @param lightLevel the block's luminescence
     */
    protected Block setLightLevel(float var1) {
        this.lightLevel = (int)(15.0F * var1);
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

    /**
     * Checks whether the block is a normal block.
     * A normal block is one that blocks movement and can be rendered as a normal block.
     * @return Whether the block is a normal block
     */
    @Environment(EnvType.CLIENT)
    public boolean isNormalBlock() {
        return this.material.blocksMovement() && this.renderAsNormalBlock();
    }

    /**
     * Checks whether the current block is a full cube.
     * A block is a full cube when it can be rendered as a normal block, does not emit redstone power and is opaque.
     * @return Whether the current block is a full cube
     */
    public boolean isFullCube() {
        return this.material.isOpaque() && this.renderAsNormalBlock() && !this.emitsRedstonePower();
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

    public boolean method_452(BlockView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4).getMaterial().isSolid();
    }

    @Environment(EnvType.CLIENT)
    public int getLight(BlockView var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        int var6 = var1.getLightmapCoordinates(var2, var3, var4, var5.getLightLevel());
        if (var6 == 0 && var5 instanceof SlabBlock) {
            var5 = var1.getBlock(var2, --var3, var4);
            return var1.getLightmapCoordinates(var2, var3, var4, var5.getLightLevel());
        } else {
            return var6;
        }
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
            return var5 == 5 && this.boundingBoxMaxX < 1.0 ? true : !var1.getBlock(var2, var3, var4).hasTransparency();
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
        return Box.method_22400()
            .method_22403(
                var2 + this.boundingBoxMinX,
                var3 + this.boundingBoxMinY,
                var4 + this.boundingBoxMinZ,
                var2 + this.boundingBoxMaxX,
                var3 + this.boundingBoxMaxY,
                var4 + this.boundingBoxMaxZ
            );
    }

    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        Box var8 = this.getBoundingBox(var1, var2, var3, var4);
        if (var8 != null && var5.intersects(var8)) {
            var6.add(var8);
        }
    }

    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return Box.method_22400()
            .method_22403(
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

    @Environment(EnvType.CLIENT)
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
    }

    public void onDestroyed(World var1, int var2, int var3, int var4, int var5) {
    }

    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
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

    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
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

    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(this);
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
                    Item var10 = this.method_398(var5, var1.random, var7);
                    if (var10 != null) {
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
        var5 = var5.add(-var2, -var3, -var4);
        var6 = var6.add(-var2, -var3, -var4);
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

        return new BlockHitResult(var2, var3, var4, var14, var13.add(var2, var3, var4));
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

    public boolean method_4790(World var1, int var2, int var3, int var4, int var5, ItemStack var6) {
        return this.method_428(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    public int method_479() {
        return 0;
    }

    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        return this.canPlaceBlockAt(var1, var2, var3, var4);
    }

    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return var1.getBlock(var2, var3, var4).material.isReplaceable();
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

    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return 0;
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
        var2.incrementStat(Stats.BLOCK_STATS[getIdByBlock(this)], 1);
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
        Item var3 = Item.fromBlock(this);
        if (var3 != null && var3.isUnbreakable()) {
            var2 = var1;
        }

        return new ItemStack(var3, 1, var2);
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

    public void method_417(World var1, int var2, int var3, int var4, Entity var5, float var6) {
    }

    /**
     * Returns the block's ambient occlusion light level on the basis of whether it is a normal block.
     * Only called on the client.
     * @return The block's ambient occlusion light level
     */
    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel() {
        return this.isNormalBlock() ? 0.2F : 1.0F;
    }

    @Environment(EnvType.CLIENT)
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.fromBlock(this);
    }

    public int method_463(World var1, int var2, int var3, int var4) {
        return this.method_431(var1.getBlockData(var2, var3, var4));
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

    /**
     * Appends ItemStacks to an itemgroup.
     * Only called on the client.
     * 
     * @param item the Item that must be added
     * @param group the ItemGroup that the item must be added to
     * @param stacks the list of currently added ItemStacks to the ItemGroup
     */
    @Environment(EnvType.CLIENT)
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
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

    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
    }

    public void method_464(World var1, int var2, int var3, int var4, int var5) {
    }

    public void method_457(World var1, int var2, int var3, int var4) {
    }

    /**
     * Returns whether the block's onScheduledTick should be called directly if ServerWorld.immediateUpdates is true, or to schedule it and call it later.
     * Used by Fire (with false) for some reason.
     */
    public boolean doImmediateUpdates() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFlowerPot() {
        return false;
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

    /**
     * Returns whether the current block and another block are equal
     * @return Whether the current block and the other block are equal
     * 
     * @param block the other block
     */
    public boolean isEqualTo(Block var1) {
        return this == var1;
    }

    /**
     * Returns whether two blocks are equal.
     * @return Whether two blocks are equal
     */
    public static boolean areBlocksEqual(Block var0, Block var1) {
        if (var0 == null || var1 == null) {
            return false;
        } else {
            return var0 == var1 ? true : var0.isEqualTo(var1);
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

    @Environment(EnvType.CLIENT)
    protected String getTextureName() {
        return this.textureName == null ? "MISSING_ICON_BLOCK_" + getIdByBlock(this) + "_" + this.translationKey : this.textureName;
    }

    @Environment(EnvType.CLIENT)
    public Texture method_6444(int var1, int var2) {
        return this.getTexture(var1, var2);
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

