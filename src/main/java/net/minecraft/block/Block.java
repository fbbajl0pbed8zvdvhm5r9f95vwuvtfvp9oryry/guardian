package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2172;
import net.minecraft.class_2173;
import net.minecraft.class_2177;
import net.minecraft.class_2202;
import net.minecraft.class_2205;
import net.minecraft.class_2208;
import net.minecraft.class_2211;
import net.minecraft.class_2218;
import net.minecraft.class_4621;
import net.minecraft.class_4622;
import net.minecraft.class_4623;
import net.minecraft.class_4624;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Identifier;
import net.minecraft.util.class_171;
import net.minecraft.util.collection.IdList;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.BiDefaultedRegistry;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

/**
 * The Block class provides useful methods and fields for creation of Blocks.
 * All blocks extend the Block class.
 * The Block class also registers all the blocks.
 */
public class Block {
    /**
     * The Identifier for Air
     */
    private static final Identifier AIR_ID = new Identifier("air");
    /**
     * The Registry object to which all blocks get registered to
     */
    public static final BiDefaultedRegistry REGISTRY = new BiDefaultedRegistry(AIR_ID);
    /**
     * A List of all BlockStates, used by Debug worlds
     */
    public static final IdList BLOCK_STATES = new IdList();
    private ItemGroup itemGroup;
    public static final BlockSoundGroup UNKNOWN_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup WOOD_SOUND_GROUP = new BlockSoundGroup("wood", 1.0F, 1.0F);
    public static final BlockSoundGroup GRAVEL_SOUND_GROUP = new BlockSoundGroup("gravel", 1.0F, 1.0F);
    public static final BlockSoundGroup GRASS_SOUND_GROUP = new BlockSoundGroup("grass", 1.0F, 1.0F);
    public static final BlockSoundGroup STONE_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup RAIL_SOUND_GROUP = new BlockSoundGroup("stone", 1.0F, 1.5F);
    public static final BlockSoundGroup GLASS_SOUND_GROUP = new class_4621("stone", 1.0F, 1.0F);
    public static final BlockSoundGroup CLOTH_SOUND_GROUP = new BlockSoundGroup("cloth", 1.0F, 1.0F);
    public static final BlockSoundGroup SAND_SOUND_GROUP = new BlockSoundGroup("sand", 1.0F, 1.0F);
    public static final BlockSoundGroup SNOW_SOUND_GROUP = new BlockSoundGroup("snow", 1.0F, 1.0F);
    public static final BlockSoundGroup LADDER_SOUND_GROUP = new class_4622("ladder", 1.0F, 1.0F);
    public static final BlockSoundGroup ANVIL_SOUND_GROUP = new class_4623("anvil", 0.3F, 1.0F);
    public static final BlockSoundGroup field_9285 = new class_4624("slime", 1.0F, 1.0F);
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
     * Stores the current block's material color
     * @see net.minecraft.block.material.MaterialColor
     */
    protected final MaterialColor materialColor;
    /**
     * Stores the current block's slipperiness
     * Used By Ice and Packed Ice
     */
    public float slipperiness = 0.6F;
    /**
     * Stores the block's state manager
     */
    protected final StateManager stateManager;
    /**
     * Stores the block's default state
     */
    private BlockState defaultState;
    /**
     * Stores the block's translation key
     */
    private String translationKey;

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
     * Returns a certain Block's id from a BlockState
     * @return Block id
     * 
     * @param state the BlockState for which the id is returned
     */
    public static int getByBlockState(BlockState var0) {
        Block var1 = var0.getBlock();
        return getIdByBlock(var1) + (var1.getData(var0) << 12);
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
     * Returns a BlockState from it's id
     * @return The BlockState
     * 
     * @param id the BlockState's id
     */
    public static BlockState getStateFromRawId(int var0) {
        int var1 = var0 & 4095;
        int var2 = var0 >> 12 & 15;
        return getById(var1).stateFromData(var2);
    }

    /**
     * Returns a block by converting a item to a block
     * @return The block
     * 
     * @param item the item that must be converted to a block
     */
    public static Block getBlockFromItem(Item var0) {
        return var0 instanceof BlockItem ? ((BlockItem)var0).getBlock() : null;
    }

    /**
     * Returns a block from it's name
     * @return The block
     * 
     * @param id the block's name
     */
    public static Block get(String var0) {
        Identifier var1 = new Identifier(var0);
        if (REGISTRY.containsKey(var1)) {
            return (Block)REGISTRY.get(var1);
        }

        try {
            return (Block)REGISTRY.getByRawId(Integer.parseInt(var0));
        } catch (NumberFormatException var3) {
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

    /**
     * Returns the block's material color from it's state
     * BlockStates can have different material colors
     * @return materialColor
     * 
     * @param state the BlockState for which the material color is returned
     */
    public MaterialColor getMaterialColor(BlockState var1) {
        return this.materialColor;
    }

    /**
     * Returns a BlockState of the current block from it's id
     * @return The Default state
     * 
     * @param data the BlockState's associated data value
     */
    public BlockState stateFromData(int var1) {
        return this.getDefaultState();
    }

    /**
     * Returns the data value for a BlockState
     * Throws an {@code IllegalArgumentException} as this method does not work
     * @return Zero
     * 
     * @param state the BlockState
     */
    public int getData(BlockState var1) {
        if (var1 != null && !var1.getProperties().isEmpty()) {
            throw new IllegalArgumentException("Don't know how to convert " + var1 + " back into data...");
        } else {
            return 0;
        }
    }

    /**
     * Returns the current block's BlockState at a certain position
     * @return state
     * 
     * @param state the original BlockState
     * @param view blockView instance
     * @param pos the block's position
     */
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        return var1;
    }

    public Block(Material var1, MaterialColor var2) {
        this.material = var1;
        this.materialColor = var2;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.fullBlock = this.hasTransparency();
        this.opacity = this.hasTransparency() ? 255 : 0;
        this.translucent = !var1.isTranslucent();
        this.stateManager = this.appendProperties();
        this.setDefaultState(this.stateManager.getDefaultState());
    }

    protected Block(Material var1) {
        this(var1, var1.getColor());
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
     * Checks whether the current block is a normal block (used only by {@code LeavesBlock})
     * @return Whether the current block is a normal block
     */
    public boolean isLeafBlock() {
        return this.material.blocksMovement() && this.renderAsNormalBlock();
    }

    /**
     * Returns whether the block can be rendered as a normal block
     * @return Whether the block can be rendered as a normal block
     */
    public boolean renderAsNormalBlock() {
        return true;
    }

    public boolean blocksMovement(BlockView var1, BlockPos var2) {
        return !this.material.blocksMovement();
    }

    public int getBlockType() {
        return 3;
    }

    public boolean isReplaceable(World var1, BlockPos var2) {
        return false;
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

    /**
     * Returns the current block's strength
     * @return The block's strength
     * 
     * @param world the world where the block is placed
     * @param pos the block's position
     */
    public float getStrength(World var1, BlockPos var2) {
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

    public boolean hasCollision(BlockView var1, BlockPos var2, Direction var3) {
        return var1.getBlockState(var2).getBlock().getMaterial().isSolid();
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(BlockView var1, BlockPos var2) {
        Block var3 = var1.getBlockState(var2).getBlock();
        int var4 = var1.getLight(var2, var3.getLightLevel());
        if (var4 == 0 && var3 instanceof SlabBlock) {
            var2 = var2.down();
            var3 = var1.getBlockState(var2).getBlock();
            return var1.getLight(var2, var3.getLightLevel());
        } else {
            return var4;
        }
    }

    /**
     * Returns whether the current block has connected sides, i.e its side faces are invisible when covered by other blocks. Used by glass to prevent the white dots from appearing everywhere through adjacent glass blocks.
     * @return Whether the current block has connected sides
     * 
     * @param view blockView instance
     * @param pos the current block's position
     * @param facing the direction the block is facing
     */
    @Environment(EnvType.CLIENT)
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        if (var3 == Direction.DOWN && this.boundingBoxMinY > 0.0) {
            return true;
        } else if (var3 == Direction.UP && this.boundingBoxMaxY < 1.0) {
            return true;
        } else if (var3 == Direction.NORTH && this.boundingBoxMinZ > 0.0) {
            return true;
        } else if (var3 == Direction.SOUTH && this.boundingBoxMaxZ < 1.0) {
            return true;
        } else if (var3 == Direction.WEST && this.boundingBoxMinX > 0.0) {
            return true;
        } else {
            return var3 == Direction.EAST && this.boundingBoxMaxX < 1.0 ? true : !var1.getBlockState(var2).getBlock().hasTransparency();
        }
    }

    @Environment(EnvType.CLIENT)
    public Box getSelectionBox(World var1, BlockPos var2) {
        return new Box(
            var2.getX() + this.boundingBoxMinX,
            var2.getY() + this.boundingBoxMinY,
            var2.getZ() + this.boundingBoxMinZ,
            var2.getX() + this.boundingBoxMaxX,
            var2.getY() + this.boundingBoxMaxY,
            var2.getZ() + this.boundingBoxMaxZ
        );
    }

    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        Box var7 = this.getCollisionBox(var1, var2, var3);
        if (var7 != null && var4.intersects(var7)) {
            var5.add(var7);
        }
    }

    /**
     * Returns a box by adding the block's current location and the block's corresponding value in its Bounding Box
     * @return The Collision box
     * 
     * @param world the world that the block has been placed
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return new Box(
            var2.getX() + this.boundingBoxMinX,
            var2.getY() + this.boundingBoxMinY,
            var2.getZ() + this.boundingBoxMinZ,
            var2.getX() + this.boundingBoxMaxX,
            var2.getY() + this.boundingBoxMaxY,
            var2.getZ() + this.boundingBoxMaxZ
        );
    }

    public boolean hasTransparency() {
        return true;
    }

    /**
     * Returns whether entities can collide with the block
     * @return Whether the block has collision
     * 
     * @param state the block's BlockState
     */
    public boolean canCollide(BlockState var1, boolean var2) {
        return this.hasCollision();
    }

    /**
     * Returns whether a block has collision, i.e. stops entities
     * @return Whether a block has collision
     */
    public boolean hasCollision() {
        return true;
    }

    /**
     * Runs when the block is updated
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param rand random object
     */
    public void onRandomTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.onScheduledTick(var1, var2, var3, var4);
    }

    /**
     * Runs when the block is updated as per a schedule
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param rand random object
     */
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    /**
     * Runs when the block is broken by the player
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3) {
    }

    /**
     * Runs every random display Tick. Useful for displaying particles around a block, like Redstone Ore.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param rand random object
     */
    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
    }

    /**
     * Runs when its adjacent blocks are updated.
     * It will also run when the block is placed or removed as Air is being updated.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param block the adjacent Block that updated the current block
     */
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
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

    /**
     * Runs when the block is placed (by a player or enderman).
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
    }

    /**
     * Runs when the block is removed (by an entity or explosion).
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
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

    /**
     * Returns the item that must be dropped when the block is broken
     * @return The Item that drops after the block breaks
     * 
     * @param random random object
     */
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(this);
    }

    /**
     * Calculates how fast or slow the block must be broken by a Player.
     *  Status effects such as Haste and Mining fatigue are taken into consideration.
     * @return Speed of breaking
     * 
     * @param player the player breaking the block
     * @param world the world that the block is placed in
     * @param pos the block's position
     */
    public float calcBlockBreakingData(PlayerEntity var1, World var2, BlockPos var3) {
        float var4 = this.getStrength(var2, var3);
        if (var4 < 0.0F) {
            return 0.0F;
        } else {
            return !var1.isUsingEffectiveTool(this) ? var1.getMiningSpeed(this) / var4 / 100.0F : var1.getMiningSpeed(this) / var4 / 30.0F;
        }
    }

    /**
     * Runs when the block must be dropped as an item.
     * Called when the block is broken or an enderman holding the block dies.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param id id
     */
    public final void dropAsItem(World var1, BlockPos var2, BlockState var3, int var4) {
        this.randomDropAsItem(var1, var2, var3, 1.0F, var4);
    }

    /**
     * Called when the block must be dropped as an item by {@code dropAsItem}, but luck is taken into consideration here.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param chance the chance (luck factor)
     * @param id id
     */
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = this.getBonusDrops(var5, var1.random);

            for (int var7 = 0; var7 < var6; var7++) {
                if (!(var1.random.nextFloat() > var4)) {
                    Item var8 = this.getDropItem(var3, var1.random, var5);
                    if (var8 != null) {
                        onBlockBreak(var1, var2, new ItemStack(var8, 1, this.getMeta(var3)));
                    }
                }
            }
        }
    }

    /**
     * Runs when a block is broken
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param item allows creating an ItemEntity
     */
    public static void onBlockBreak(World var0, BlockPos var1, ItemStack var2) {
        if (!var0.isClient && var0.getGameRules().getBoolean("doTileDrops")) {
            float var3 = 0.5F;
            double var4 = var0.random.nextFloat() * var3 + (1.0F - var3) * 0.5;
            double var6 = var0.random.nextFloat() * var3 + (1.0F - var3) * 0.5;
            double var8 = var0.random.nextFloat() * var3 + (1.0F - var3) * 0.5;
            ItemEntity var10 = new ItemEntity(var0, var1.getX() + var4, var1.getY() + var6, var1.getZ() + var8, var2);
            var10.setToDefaultPickupDelay();
            var0.spawnEntity(var10);
        }
    }

    /**
     * Runs when the block is broken to drop experience.
     * Since entities are being spawned, most of it only happens on a ServerWorld.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param size size
     */
    protected void dropExperience(World var1, BlockPos var2, int var3) {
        if (!var1.isClient) {
            while (var3 > 0) {
                int var4 = ExperienceOrbEntity.roundToOrbSize(var3);
                var3 -= var4;
                var1.spawnEntity(new ExperienceOrbEntity(var1, var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, var4));
            }
        }
    }

    /**
     * Returns the metadata value for a certain BlockState
     * @return Metadata value
     * 
     * @param state the BlockState
     */
    public int getMeta(BlockState var1) {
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

    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.setBoundingBox(var1, var2);
        var3 = var3.add(-var2.getX(), -var2.getY(), -var2.getZ());
        var4 = var4.add(-var2.getX(), -var2.getY(), -var2.getZ());
        Vec3d var5 = var3.lerpForX(var4, this.boundingBoxMinX);
        Vec3d var6 = var3.lerpForX(var4, this.boundingBoxMaxX);
        Vec3d var7 = var3.lerpForY(var4, this.boundingBoxMinY);
        Vec3d var8 = var3.lerpForY(var4, this.boundingBoxMaxY);
        Vec3d var9 = var3.lerpForZ(var4, this.boundingBoxMinZ);
        Vec3d var10 = var3.lerpForZ(var4, this.boundingBoxMaxZ);
        if (!this.isVecWithinYZBounds(var5)) {
            var5 = null;
        }

        if (!this.isVecWithinYZBounds(var6)) {
            var6 = null;
        }

        if (!this.isVecWithinXZBounds(var7)) {
            var7 = null;
        }

        if (!this.isVecWithinXZBounds(var8)) {
            var8 = null;
        }

        if (!this.isVecWithinXYBounds(var9)) {
            var9 = null;
        }

        if (!this.isVecWithinXYBounds(var10)) {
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

        return new BlockHitResult(var11.add(var2.getX(), var2.getY(), var2.getZ()), var12, var2);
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

    public void onDestroyedByExplosion(World var1, BlockPos var2, Explosion var3) {
    }

    /**
     * Returns the appropriate RenderLayer for a block.
     * Only called on the client.
     * @return The block's RenderLayer
     */
    @Environment(EnvType.CLIENT)
    public RenderLayer getRenderLayerType() {
        return RenderLayer.SOLID;
    }

    /**
     * Returns whether the current block can be replaced.
     * Useful for grass like blocks.
     * @return Whether the current block can be replaced
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param dir the block's direction
     * @param stack itemStack
     */
    public boolean canBeReplaced(World var1, BlockPos var2, Direction var3, ItemStack var4) {
        return this.canBePlacedAdjacent(var1, var2, var3);
    }

    /**
     * Returns whether blocks can be placed adjacent to it.
     * @return Whether blocks can be placed adjacent to it
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param direction the block's direction
     */
    public boolean canBePlacedAdjacent(World var1, BlockPos var2, Direction var3) {
        return this.canBePlacedAtPos(var1, var2);
    }

    /**
     * Returns whether the current block can be placed at a certain {@code BlockPos}
     * @return Whether the current block can be placed at a BlockPos
     */
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().material.isReplaceable();
    }

    /**
     * Runs when the block is <i>used</i>, i.e. right clicked in most cases.
     * It is similar to the same method in Item, but this method is called only when the player uses it when the block is placed, not when the player is holding the BlockItem.
     * @return Whether the action is successful
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param player the player who <i>used</i> the block
     * @param direction the direction that the block is facing
     */
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        return false;
    }

    /**
     * Runs every time an entity steps on the Block.
     * Used by redstone ore to change it's state.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param entity the entity who stepped on the block
     */
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
    }

    /**
     * Returns a BlockState from an id
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param dir the block's direction
     */
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.stateFromData(var7);
    }

    public void onBlockBreakStart(World var1, BlockPos var2, PlayerEntity var3) {
    }

    public Vec3d onEntityCollision(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return var4;
    }

    public void setBoundingBox(BlockView var1, BlockPos var2) {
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

    /**
     * Returns the block's weak redstone power.
     * @return Block's weak redstone power
     * 
     * @param view blockView instance
     * @param pos the block's position
     * @param state the block's BlockState
     * @param facing the block's direction
     */
    public int getWeakRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(BlockState var1) {
        return 16777215;
    }

    /**
     * Returns the current block's color
     * @return Block color
     * 
     * @param view blockView instance
     * @param pos the block's position
     * @param id id
     */
    @Environment(EnvType.CLIENT)
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public final int getBlendColor(BlockView var1, BlockPos var2) {
        return this.getBlockColor(var1, var2, 0);
    }

    /**
     * Returns whether the current block emits a redstone signal.
     * Used by comparators, Redstone Blocks, etc.
     * @return Whether the current block emits a redstone signal
     */
    public boolean emitsRedstonePower() {
        return false;
    }

    /**
     * Runs every time an entity collides with the block
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param entity the entity that collided with the block
     */
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
    }

    /**
     * Returns the block's strong redstone power.
     * @return The Block's strong redstone power
     * 
     * @param view blockView instance
     * @param pos the block's position
     * @param state the block's BlockState
     * @param facing the block's direction
     */
    public int getStrongRedstonePower(BlockView var1, BlockPos var2, BlockState var3, Direction var4) {
        return 0;
    }

    /**
     * Sets the bounds for the BlockItem
     */
    public void setBlockItemBounds() {
    }

    /**
     * Runs every time a player begins to break the block.
     * 
     * @param world the world that the block is placed in
     * @param player the player who is mining the block
     * @param pos the block's position
     * @param state the block's BlockState
     * @param be the block entity in the block
     */
    public void harvest(World var1, PlayerEntity var2, BlockPos var3, BlockState var4, BlockEntity var5) {
        var2.incrementStat(Stats.BLOCK_STATS[getIdByBlock(this)]);
        var2.addExhaustion(0.025F);
        if (this.requiresSilkTouch() && EnchantmentHelper.hasSilkTouch(var2)) {
            ItemStack var7 = this.createStackFromBlock(var4);
            if (var7 != null) {
                onBlockBreak(var1, var3, var7);
            }
        } else {
            int var6 = EnchantmentHelper.getFortune(var2);
            this.dropAsItem(var1, var3, var4, var6);
        }
    }

    protected boolean requiresSilkTouch() {
        return this.renderAsNormalBlock() && !this.blockEntity;
    }

    /**
     * Creates and returns and ItemStack from a block.
     * @return An ItemStack instance containing the block
     * 
     * @param state the block's BlockState
     */
    protected ItemStack createStackFromBlock(BlockState var1) {
        int var2 = 0;
        Item var3 = Item.fromBlock(this);
        if (var3 != null && var3.isUnbreakable()) {
            var2 = this.getData(var1);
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

    /**
     * Runs when the block is placed by an entity
     * 
     * @param world the world that the block is in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param placer the entity who placed the block
     * @param itemStack itemStack instance
     */
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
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

    /**
     * Runs when an event takes place
     * @return Whether the event is successful
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param id id
     */
    public boolean onEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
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

    /**
     * Returns the block's ambient occlusion light level on the basis of whether it is a normal block.
     * Only called on the client.
     * @return The block's ambient occlusion light level
     */
    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel() {
        return this.isNormalBlock() ? 0.2F : 1.0F;
    }

    /**
     * Runs when an entity falls on the block.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param entity the entity who fell on the block
     * @param distance the relative height from which the entity fell
     */
    public void onLandedUpon(World var1, BlockPos var2, Entity var3, float var4) {
        var3.handleFallDamage(var4, 1.0F);
    }

    /**
     * Sets the speed of an entity moving on the block
     * 
     * @param world the world that the block is placed in
     * @param entity the entity that the speed must be changed for
     */
    public void setEntityVelocity(World var1, Entity var2) {
        var2.velocityY = 0.0;
    }

    /**
     * Called when a player presses the pick block key while facing the block.
     * It returns the item that must be placed into the player's inventory.
     * @return The Item that must be placed into the player's inventory
     */
    @Environment(EnvType.CLIENT)
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(this);
    }

    /**
     * Returns metadata from a world and a BlockPos
     * @return Metadata
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     */
    public int getMeta(World var1, BlockPos var2) {
        return this.getMeta(var1.getBlockState(var2));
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

    /**
     * Runs when the block is broken by a player.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param player the player who broke the block
     */
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
    }

    /**
     * Runs every tick when raining.
     * Used by cauldrons to randomly fill up when raining.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     */
    public void onRainTick(World var1, BlockPos var2) {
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

    /**
     * Returns the block's comparator output value.
     * Used in blocks with entities like Chests and Droppers.
     * @return The block's comparator output value
     */
    public int getComparatorOutput(World var1, BlockPos var2) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public BlockState getRenderState(BlockState var1) {
        return var1;
    }

    /**
     * Returns a new state manager with a property array.
     * @return New state manager
     */
    protected StateManager appendProperties() {
        return new StateManager(this);
    }

    /**
     * Returns the current state manager.
     * @return The current state manager
     */
    public StateManager getStateManager() {
        return this.stateManager;
    }

    /**
     * Sets the block's default BlockState.
     * 
     * @param state the default state
     */
    protected final void setDefaultState(BlockState var1) {
        this.defaultState = var1;
    }

    /**
     * Returns the block's default BlockState.
     * @return The block's default BlockState
     */
    public final BlockState getDefaultState() {
        return this.defaultState;
    }

    @Environment(EnvType.CLIENT)
    public class_2177 method_8634() {
        return class_2177.NONE;
    }

    @Override
    public String toString() {
        return "Block{" + REGISTRY.getIdentifier(this) + "}";
    }

    /**
     * Registers all blocks
     */
    public static void setup() {
        register(0, AIR_ID, new AirBlock().setTranslationKey("air"));
        register(1, "stone", new StoneBlock().setStrength(1.5F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stone"));
        register(2, "grass", new GrassBlock().setStrength(0.6F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("grass"));
        register(3, "dirt", new DirtBlock().setStrength(0.5F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("dirt"));
        Block var0 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("stonebrick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS);
        register(4, "cobblestone", var0);
        Block var1 = new PlanksBlock().setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("wood");
        register(5, "planks", var1);
        register(6, "sapling", new SaplingBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("sapling"));
        register(
            7,
            "bedrock",
            new Block(Material.STONE)
                .setUnbreakable()
                .setResistance(6000000.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("bedrock")
                .disableStats()
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(8, "flowing_water", new FlowingFluidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setTranslationKey("water").disableStats());
        register(9, "water", new FluidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setTranslationKey("water").disableStats());
        register(10, "flowing_lava", new FlowingFluidBlock(Material.LAVA).setStrength(100.0F).setLightLevel(1.0F).setTranslationKey("lava").disableStats());
        register(11, "lava", new FluidBlock(Material.LAVA).setStrength(100.0F).setLightLevel(1.0F).setTranslationKey("lava").disableStats());
        register(12, "sand", new SandBlock().setStrength(0.5F).setBlockSoundGroup(SAND_SOUND_GROUP).setTranslationKey("sand"));
        register(13, "gravel", new GravelBlock().setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("gravel"));
        register(14, "gold_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreGold"));
        register(15, "iron_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreIron"));
        register(16, "coal_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreCoal"));
        register(17, "log", new Log1Block().setTranslationKey("log"));
        register(18, "leaves", new Leaves1Block().setTranslationKey("leaves"));
        register(19, "sponge", new SpongeBlock().setStrength(0.6F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("sponge"));
        register(20, "glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("glass"));
        register(21, "lapis_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreLapis"));
        register(
            22,
            "lapis_block",
            new Block(Material.IRON, MaterialColor.LAPIS)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("blockLapis")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(23, "dispenser", new DispenserBlock().setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("dispenser"));
        Block var2 = new SandstoneBlock().setBlockSoundGroup(STONE_SOUND_GROUP).setStrength(0.8F).setTranslationKey("sandStone");
        register(24, "sandstone", var2);
        register(25, "noteblock", new NoteBlock().setStrength(0.8F).setTranslationKey("musicBlock"));
        register(26, "bed", new BedBlock().setBlockSoundGroup(WOOD_SOUND_GROUP).setStrength(0.2F).setTranslationKey("bed").disableStats());
        register(27, "golden_rail", new PoweredRailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("goldenRail"));
        register(28, "detector_rail", new DetectorRailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("detectorRail"));
        register(29, "sticky_piston", new PistonBlock(true).setTranslationKey("pistonStickyBase"));
        register(30, "web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setTranslationKey("web"));
        register(31, "tallgrass", new TallPlantBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("tallgrass"));
        register(32, "deadbush", new DeadBushBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("deadbush"));
        register(33, "piston", new PistonBlock(false).setTranslationKey("pistonBase"));
        register(34, "piston_head", new PistonHeadBlock().setTranslationKey("pistonBase"));
        register(35, "wool", new WoolBlock(Material.WOOL).setStrength(0.8F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("cloth"));
        register(36, "piston_extension", new PistonExtensionBlock());
        register(37, "yellow_flower", new YellowFlowerBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("flower1"));
        register(38, "red_flower", new RedFlowerBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("flower2"));
        Block var3 = new MushroomPlantBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setLightLevel(0.125F).setTranslationKey("mushroom");
        register(39, "brown_mushroom", var3);
        Block var4 = new MushroomPlantBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("mushroom");
        register(40, "red_mushroom", var4);
        register(
            41,
            "gold_block",
            new Block(Material.IRON, MaterialColor.GOLD)
                .setStrength(3.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockGold")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            42,
            "iron_block",
            new Block(Material.IRON, MaterialColor.IRON)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockIron")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            43,
            "double_stone_slab",
            new DoubleStoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stoneSlab")
        );
        register(
            44,
            "stone_slab",
            new SingleStoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stoneSlab")
        );
        Block var5 = new Block(Material.STONE, MaterialColor.RED)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("brick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS);
        register(45, "brick_block", var5);
        register(46, "tnt", new TntBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("tnt"));
        register(47, "bookshelf", new BookshelfBlock().setStrength(1.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("bookshelf"));
        register(
            48,
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("stoneMoss")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            49, "obsidian", new ObsidianBlock().setStrength(50.0F).setResistance(2000.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("obsidian")
        );
        register(50, "torch", new TorchBlock().setStrength(0.0F).setLightLevel(0.9375F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("torch"));
        register(
            51, "fire", new FireBlock().setStrength(0.0F).setLightLevel(1.0F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("fire").disableStats()
        );
        register(52, "mob_spawner", new MobSpawnerBlock().setStrength(5.0F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("mobSpawner").disableStats());
        register(53, "oak_stairs", new StairsBlock(var1.getDefaultState().with(PlanksBlock.VARIANT, class_2202.OAK)).setTranslationKey("stairsWood"));
        register(54, "chest", new ChestBlock(0).setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("chest"));
        register(
            55,
            "redstone_wire",
            new RedstoneWireBlock().setStrength(0.0F).setBlockSoundGroup(UNKNOWN_SOUND_GROUP).setTranslationKey("redstoneDust").disableStats()
        );
        register(56, "diamond_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreDiamond"));
        register(
            57,
            "diamond_block",
            new Block(Material.IRON, MaterialColor.DIAMOND)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockDiamond")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(58, "crafting_table", new CraftingTableBlock().setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("workbench"));
        register(59, "wheat", new CropBlock().setTranslationKey("crops"));
        Block var6 = new FarmlandBlock().setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("farmland");
        register(60, "farmland", var6);
        register(
            61,
            "furnace",
            new FurnaceBlock(false).setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("furnace").setItemGroup(ItemGroup.DECORATIONS)
        );
        register(
            62,
            "lit_furnace",
            new FurnaceBlock(true).setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setLightLevel(0.875F).setTranslationKey("furnace")
        );
        register(63, "standing_sign", new StandingSignBlock().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("sign").disableStats());
        register(
            64, "wooden_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("doorOak").disableStats()
        );
        register(65, "ladder", new LadderBlock().setStrength(0.4F).setBlockSoundGroup(LADDER_SOUND_GROUP).setTranslationKey("ladder"));
        register(66, "rail", new RailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("rail"));
        register(67, "stone_stairs", new StairsBlock(var0.getDefaultState()).setTranslationKey("stairsStone"));
        register(68, "wall_sign", new WallSignBlock().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("sign").disableStats());
        register(69, "lever", new LeverBlock().setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("lever"));
        register(
            70,
            "stone_pressure_plate",
            new PressurePlateBlock(Material.STONE, class_171.MOBS)
                .setStrength(0.5F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("pressurePlateStone")
        );
        register(
            71, "iron_door", new DoorBlock(Material.IRON).setStrength(5.0F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("doorIron").disableStats()
        );
        register(
            72,
            "wooden_pressure_plate",
            new PressurePlateBlock(Material.WOOD, class_171.EVERYTHING)
                .setStrength(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("pressurePlateWood")
        );
        register(
            73,
            "redstone_ore",
            new RedstoneOreBlock(false)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("oreRedstone")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            74,
            "lit_redstone_ore",
            new RedstoneOreBlock(true)
                .setLightLevel(0.625F)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("oreRedstone")
        );
        register(75, "unlit_redstone_torch", new RedstoneTorchBlock(false).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("notGate"));
        register(
            76,
            "redstone_torch",
            new RedstoneTorchBlock(true)
                .setStrength(0.0F)
                .setLightLevel(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("notGate")
                .setItemGroup(ItemGroup.REDSTONE)
        );
        register(77, "stone_button", new StoneButtonBlock().setStrength(0.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("button"));
        register(78, "snow_layer", new SnowLayerBlock().setStrength(0.1F).setBlockSoundGroup(SNOW_SOUND_GROUP).setTranslationKey("snow").setOpacity(0));
        register(79, "ice", new IceBlock().setStrength(0.5F).setOpacity(3).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("ice"));
        register(80, "snow", new SnowBlock().setStrength(0.2F).setBlockSoundGroup(SNOW_SOUND_GROUP).setTranslationKey("snow"));
        register(81, "cactus", new CactusBlock().setStrength(0.4F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("cactus"));
        register(82, "clay", new ClayBlock().setStrength(0.6F).setBlockSoundGroup(GRAVEL_SOUND_GROUP).setTranslationKey("clay"));
        register(83, "reeds", new SugarCaneBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("reeds").disableStats());
        register(84, "jukebox", new JukeboxBlock().setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("jukebox"));
        register(
            85,
            "fence",
            new FenceBlock(Material.WOOD, class_2202.OAK.method_8844())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("fence")
        );
        Block var7 = new PumpkinBlock().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("pumpkin");
        register(86, "pumpkin", var7);
        register(87, "netherrack", new NetherrackBlock().setStrength(0.4F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("hellrock"));
        register(88, "soul_sand", new SoulSandBlock().setStrength(0.5F).setBlockSoundGroup(SAND_SOUND_GROUP).setTranslationKey("hellsand"));
        register(
            89,
            "glowstone",
            new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setLightLevel(1.0F).setTranslationKey("lightgem")
        );
        register(
            90, "portal", new NetherPortalBlock().setStrength(-1.0F).setBlockSoundGroup(GLASS_SOUND_GROUP).setLightLevel(0.75F).setTranslationKey("portal")
        );
        register(
            91, "lit_pumpkin", new PumpkinBlock().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setLightLevel(1.0F).setTranslationKey("litpumpkin")
        );
        register(92, "cake", new CakeBlock().setStrength(0.5F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("cake").disableStats());
        register(
            93, "unpowered_repeater", new RepeaterBlock(false).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("diode").disableStats()
        );
        register(
            94, "powered_repeater", new RepeaterBlock(true).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("diode").disableStats()
        );
        register(
            95,
            "stained_glass",
            new StainedGlassBlock(Material.GLASS).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("stainedGlass")
        );
        register(
            96,
            "trapdoor",
            new TrapdoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("trapdoor").disableStats()
        );
        register(97, "monster_egg", new InfestedBlock().setStrength(0.75F).setTranslationKey("monsterStoneEgg"));
        Block var8 = new StoneBrickBlock().setStrength(1.5F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stonebricksmooth");
        register(98, "stonebrick", var8);
        register(
            99,
            "brown_mushroom_block",
            new MushroomBlock(Material.WOOD, MaterialColor.DIRT, var3).setStrength(0.2F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("mushroom")
        );
        register(
            100,
            "red_mushroom_block",
            new MushroomBlock(Material.WOOD, MaterialColor.RED, var4).setStrength(0.2F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("mushroom")
        );
        register(
            101,
            "iron_bars",
            new PaneBlock(Material.IRON, true).setStrength(5.0F).setResistance(10.0F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("fenceIron")
        );
        register(102, "glass_pane", new PaneBlock(Material.GLASS, false).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("thinGlass"));
        Block var9 = new MelonBlock().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("melon");
        register(103, "melon_block", var9);
        register(104, "pumpkin_stem", new StemBlock(var7).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("pumpkinStem"));
        register(105, "melon_stem", new StemBlock(var9).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("pumpkinStem"));
        register(106, "vine", new VineBlock().setStrength(0.2F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("vine"));
        register(
            107,
            "fence_gate",
            new FenceGateBlock(class_2202.OAK).setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("fenceGate")
        );
        register(108, "brick_stairs", new StairsBlock(var5.getDefaultState()).setTranslationKey("stairsBrick"));
        register(
            109,
            "stone_brick_stairs",
            new StairsBlock(var8.getDefaultState().with(StoneBrickBlock.VARIANT, class_2218.DEFAULT)).setTranslationKey("stairsStoneBrickSmooth")
        );
        register(110, "mycelium", new MyceliumBlock().setStrength(0.6F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("mycel"));
        register(111, "waterlily", new LilyPadBlock().setStrength(0.0F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("waterlily"));
        Block var10 = new NetherBrickBlock()
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setBlockSoundGroup(STONE_SOUND_GROUP)
            .setTranslationKey("netherBrick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS);
        register(112, "nether_brick", var10);
        register(
            113,
            "nether_brick_fence",
            new FenceBlock(Material.STONE, MaterialColor.NETHER)
                .setStrength(2.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("netherFence")
        );
        register(114, "nether_brick_stairs", new StairsBlock(var10.getDefaultState()).setTranslationKey("stairsNetherBrick"));
        register(115, "nether_wart", new NetherWartBlock().setTranslationKey("netherStalk"));
        register(116, "enchanting_table", new EnchantingTableBlock().setStrength(5.0F).setResistance(2000.0F).setTranslationKey("enchantmentTable"));
        register(117, "brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLightLevel(0.125F).setTranslationKey("brewingStand"));
        register(118, "cauldron", new CauldronBlock().setStrength(2.0F).setTranslationKey("cauldron"));
        register(119, "end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setResistance(6000000.0F));
        register(
            120,
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setLightLevel(0.125F)
                .setStrength(-1.0F)
                .setTranslationKey("endPortalFrame")
                .setResistance(6000000.0F)
                .setItemGroup(ItemGroup.DECORATIONS)
        );
        register(
            121,
            "end_stone",
            new Block(Material.STONE, MaterialColor.SAND)
                .setStrength(3.0F)
                .setResistance(15.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("whiteStone")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            122,
            "dragon_egg",
            new DragonEggBlock()
                .setStrength(3.0F)
                .setResistance(15.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setLightLevel(0.125F)
                .setTranslationKey("dragonEgg")
        );
        register(
            123,
            "redstone_lamp",
            new RedstoneLampBlock(false)
                .setStrength(0.3F)
                .setBlockSoundGroup(GLASS_SOUND_GROUP)
                .setTranslationKey("redstoneLight")
                .setItemGroup(ItemGroup.REDSTONE)
        );
        register(
            124, "lit_redstone_lamp", new RedstoneLampBlock(true).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("redstoneLight")
        );
        register(
            125,
            "double_wooden_slab",
            new DoubleWoodSlabBlock().setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("woodSlab")
        );
        register(
            126,
            "wooden_slab",
            new SingleWoodSlabBlock().setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("woodSlab")
        );
        register(127, "cocoa", new CocoaBlock().setStrength(0.2F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("cocoa"));
        register(
            128,
            "sandstone_stairs",
            new StairsBlock(var2.getDefaultState().with(SandstoneBlock.VARIANT, class_2211.SMOOTH)).setTranslationKey("stairsSandStone")
        );
        register(129, "emerald_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("oreEmerald"));
        register(
            130,
            "ender_chest",
            new EnderChestBlock()
                .setStrength(22.5F)
                .setResistance(1000.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("enderChest")
                .setLightLevel(0.5F)
        );
        register(131, "tripwire_hook", new TripwireHookBlock().setTranslationKey("tripWireSource"));
        register(132, "tripwire", new TripwireBlock().setTranslationKey("tripWire"));
        register(
            133,
            "emerald_block",
            new Block(Material.IRON, MaterialColor.EMERALD)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockEmerald")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            134, "spruce_stairs", new StairsBlock(var1.getDefaultState().with(PlanksBlock.VARIANT, class_2202.SPRUCE)).setTranslationKey("stairsWoodSpruce")
        );
        register(135, "birch_stairs", new StairsBlock(var1.getDefaultState().with(PlanksBlock.VARIANT, class_2202.BIRCH)).setTranslationKey("stairsWoodBirch"));
        register(
            136, "jungle_stairs", new StairsBlock(var1.getDefaultState().with(PlanksBlock.VARIANT, class_2202.JUNGLE)).setTranslationKey("stairsWoodJungle")
        );
        register(137, "command_block", new CommandBlock().setUnbreakable().setResistance(6000000.0F).setTranslationKey("commandBlock"));
        register(138, "beacon", new BeaconBlock().setTranslationKey("beacon").setLightLevel(1.0F));
        register(139, "cobblestone_wall", new WallBlock(var0).setTranslationKey("cobbleWall"));
        register(140, "flower_pot", new FlowerPotBlock().setStrength(0.0F).setBlockSoundGroup(UNKNOWN_SOUND_GROUP).setTranslationKey("flowerPot"));
        register(141, "carrots", new CarrotsBlock().setTranslationKey("carrots"));
        register(142, "potatoes", new PotatoesBlock().setTranslationKey("potatoes"));
        register(143, "wooden_button", new WoodButtonBlock().setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("button"));
        register(144, "skull", new SkullBlock().setStrength(1.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("skull"));
        register(145, "anvil", new AnvilBlock().setStrength(5.0F).setBlockSoundGroup(ANVIL_SOUND_GROUP).setResistance(2000.0F).setTranslationKey("anvil"));
        register(146, "trapped_chest", new ChestBlock(1).setStrength(2.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("chestTrap"));
        register(
            147,
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 15, MaterialColor.GOLD)
                .setStrength(0.5F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("weightedPlate_light")
        );
        register(
            148,
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 150).setStrength(0.5F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("weightedPlate_heavy")
        );
        register(
            149,
            "unpowered_comparator",
            new ComparatorBlock(false).setStrength(0.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("comparator").disableStats()
        );
        register(
            150,
            "powered_comparator",
            new ComparatorBlock(true)
                .setStrength(0.0F)
                .setLightLevel(0.625F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("comparator")
                .disableStats()
        );
        register(151, "daylight_detector", new DaylightDetectorBlock(false));
        register(
            152,
            "redstone_block",
            new RedstoneBlock(Material.IRON, MaterialColor.LAVA)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(RAIL_SOUND_GROUP)
                .setTranslationKey("blockRedstone")
                .setItemGroup(ItemGroup.REDSTONE)
        );
        register(
            153,
            "quartz_ore",
            new OreBlock(MaterialColor.NETHER).setStrength(3.0F).setResistance(5.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("netherquartz")
        );
        register(154, "hopper", new HopperBlock().setStrength(3.0F).setResistance(8.0F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("hopper"));
        Block var11 = new QuartzBlock().setBlockSoundGroup(STONE_SOUND_GROUP).setStrength(0.8F).setTranslationKey("quartzBlock");
        register(155, "quartz_block", var11);
        register(156, "quartz_stairs", new StairsBlock(var11.getDefaultState().with(QuartzBlock.VARIANT, class_2205.DEFAULT)).setTranslationKey("stairsQuartz"));
        register(157, "activator_rail", new PoweredRailBlock().setStrength(0.7F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("activatorRail"));
        register(158, "dropper", new DropperBlock().setStrength(3.5F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("dropper"));
        register(
            159,
            "stained_hardened_clay",
            new WoolBlock(Material.STONE).setStrength(1.25F).setResistance(7.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("clayHardenedStained")
        );
        register(
            160,
            "stained_glass_pane",
            new StainedGlassPaneBlock().setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("thinStainedGlass")
        );
        register(161, "leaves2", new Leaves2Block().setTranslationKey("leaves"));
        register(162, "log2", new Log2Block().setTranslationKey("log"));
        register(
            163, "acacia_stairs", new StairsBlock(var1.getDefaultState().with(PlanksBlock.VARIANT, class_2202.ACACIA)).setTranslationKey("stairsWoodAcacia")
        );
        register(
            164,
            "dark_oak_stairs",
            new StairsBlock(var1.getDefaultState().with(PlanksBlock.VARIANT, class_2202.DARK_OAK)).setTranslationKey("stairsWoodDarkOak")
        );
        register(165, "slime", new SlimeBlock().setTranslationKey("slime").setBlockSoundGroup(field_9285));
        register(166, "barrier", new BarrierBlock().setTranslationKey("barrier"));
        register(
            167,
            "iron_trapdoor",
            new TrapdoorBlock(Material.IRON).setStrength(5.0F).setBlockSoundGroup(RAIL_SOUND_GROUP).setTranslationKey("ironTrapdoor").disableStats()
        );
        register(
            168,
            "prismarine",
            new PrismarineBlock().setStrength(1.5F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("prismarine")
        );
        register(
            169,
            "sea_lantern",
            new SeaLanternBlock(Material.GLASS).setStrength(0.3F).setBlockSoundGroup(GLASS_SOUND_GROUP).setLightLevel(1.0F).setTranslationKey("seaLantern")
        );
        register(
            170,
            "hay_block",
            new HayBlock().setStrength(0.5F).setBlockSoundGroup(GRASS_SOUND_GROUP).setTranslationKey("hayBlock").setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(171, "carpet", new CarpetBlock().setStrength(0.1F).setBlockSoundGroup(CLOTH_SOUND_GROUP).setTranslationKey("woolCarpet").setOpacity(0));
        register(
            172,
            "hardened_clay",
            new HardenedClayBlock().setStrength(1.25F).setResistance(7.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("clayHardened")
        );
        register(
            173,
            "coal_block",
            new Block(Material.STONE, MaterialColor.BLACK)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setBlockSoundGroup(STONE_SOUND_GROUP)
                .setTranslationKey("blockCoal")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(174, "packed_ice", new PackedIceBlock().setStrength(0.5F).setBlockSoundGroup(GLASS_SOUND_GROUP).setTranslationKey("icePacked"));
        register(175, "double_plant", new DoublePlantBlock());
        register(176, "standing_banner", new class_2172().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("banner").disableStats());
        register(177, "wall_banner", new class_2173().setStrength(1.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("banner").disableStats());
        register(178, "daylight_detector_inverted", new DaylightDetectorBlock(true));
        Block var12 = new RedSandstoneBlock().setBlockSoundGroup(STONE_SOUND_GROUP).setStrength(0.8F).setTranslationKey("redSandStone");
        register(179, "red_sandstone", var12);
        register(
            180,
            "red_sandstone_stairs",
            new StairsBlock(var12.getDefaultState().with(RedSandstoneBlock.TYPE, class_2208.SMOOTH)).setTranslationKey("stairsRedSandStone")
        );
        register(
            181,
            "double_stone_slab2",
            new DoubleRedSandstoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stoneSlab2")
        );
        register(
            182,
            "stone_slab2",
            new SingleRedSandstoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setBlockSoundGroup(STONE_SOUND_GROUP).setTranslationKey("stoneSlab2")
        );
        register(
            183,
            "spruce_fence_gate",
            new FenceGateBlock(class_2202.SPRUCE)
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("spruceFenceGate")
        );
        register(
            184,
            "birch_fence_gate",
            new FenceGateBlock(class_2202.BIRCH).setStrength(2.0F).setResistance(5.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("birchFenceGate")
        );
        register(
            185,
            "jungle_fence_gate",
            new FenceGateBlock(class_2202.JUNGLE)
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("jungleFenceGate")
        );
        register(
            186,
            "dark_oak_fence_gate",
            new FenceGateBlock(class_2202.DARK_OAK)
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("darkOakFenceGate")
        );
        register(
            187,
            "acacia_fence_gate",
            new FenceGateBlock(class_2202.ACACIA)
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("acaciaFenceGate")
        );
        register(
            188,
            "spruce_fence",
            new FenceBlock(Material.WOOD, class_2202.SPRUCE.method_8844())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("spruceFence")
        );
        register(
            189,
            "birch_fence",
            new FenceBlock(Material.WOOD, class_2202.BIRCH.method_8844())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("birchFence")
        );
        register(
            190,
            "jungle_fence",
            new FenceBlock(Material.WOOD, class_2202.JUNGLE.method_8844())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("jungleFence")
        );
        register(
            191,
            "dark_oak_fence",
            new FenceBlock(Material.WOOD, class_2202.DARK_OAK.method_8844())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("darkOakFence")
        );
        register(
            192,
            "acacia_fence",
            new FenceBlock(Material.WOOD, class_2202.ACACIA.method_8844())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setBlockSoundGroup(WOOD_SOUND_GROUP)
                .setTranslationKey("acaciaFence")
        );
        register(
            193,
            "spruce_door",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("doorSpruce").disableStats()
        );
        register(
            194,
            "birch_door",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("doorBirch").disableStats()
        );
        register(
            195,
            "jungle_door",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("doorJungle").disableStats()
        );
        register(
            196,
            "acacia_door",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("doorAcacia").disableStats()
        );
        register(
            197,
            "dark_oak_door",
            new DoorBlock(Material.WOOD).setStrength(3.0F).setBlockSoundGroup(WOOD_SOUND_GROUP).setTranslationKey("doorDarkOak").disableStats()
        );
        REGISTRY.validateDefaultKey();

        for (Block var14 : REGISTRY) {
            if (var14.material == Material.AIR) {
                var14.useNeighbourLight = false;
            } else {
                boolean var15 = false;
                boolean var16 = var14 instanceof StairsBlock;
                boolean var17 = var14 instanceof SlabBlock;
                boolean var18 = var14 == var6;
                boolean var19 = var14.translucent;
                boolean var20 = var14.opacity == 0;
                if (var16 || var17 || var18 || var19 || var20) {
                    var15 = true;
                }

                var14.useNeighbourLight = var15;
            }
        }

        for (Block var22 : REGISTRY) {
            for (BlockState var24 : var22.getStateManager().getBlockStates()) {
                int var25 = REGISTRY.getRawId(var22) << 4 | var22.getData(var24);
                BLOCK_STATES.set(var24, var25);
            }
        }
    }

    /**
     * Registers a block to the registry
     * 
     * @param id the block's Id
     * @param identifier the block's Identifier
     * @param block the block object
     */
    private static void register(int var0, Identifier var1, Block var2) {
        REGISTRY.add(var0, var1, var2);
    }

    /**
     * Registers a block to the registry
     * 
     * @param id the block's Id
     * @param name the block's name
     * @param block the block object
     */
    private static void register(int var0, String var1, Block var2) {
        register(var0, new Identifier(var1), var2);
    }
}

