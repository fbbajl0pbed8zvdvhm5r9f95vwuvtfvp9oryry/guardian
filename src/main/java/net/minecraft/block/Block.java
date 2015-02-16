package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.stat.Stats;
import net.minecraft.state.StateManager;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Identifier;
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
    public static final BiDefaultedRegistry<Identifier, Block> REGISTRY = new BiDefaultedRegistry<>(AIR_ID);
    /**
     * A List of all BlockStates, used by Debug worlds
     */
    public static final IdList<BlockState> BLOCK_STATES = new IdList<>();
    private ItemGroup itemGroup;
    /**
     * Ore sound type
     */
    public static final Block.Sound ORE = new Block.Sound("stone", 1.0F, 1.0F);
    /**
     * Wood sound type
     */
    public static final Block.Sound WOOD = new Block.Sound("wood", 1.0F, 1.0F);
    /**
     * Gravel sound type
     */
    public static final Block.Sound GRAVEL = new Block.Sound("gravel", 1.0F, 1.0F);
    /**
     * Grass sound type
     */
    public static final Block.Sound GRASS = new Block.Sound("grass", 1.0F, 1.0F);
    /**
     * Stone sound type
     */
    public static final Block.Sound STONE = new Block.Sound("stone", 1.0F, 1.0F);
    /**
     * Rail sound type
     */
    public static final Block.Sound RAIL = new Block.Sound("stone", 1.0F, 1.5F);
    /**
     * Glass sound type
     */
    public static final Block.Sound GLASS = new Block.Sound("stone", 1.0F, 1.0F) {
        @Override
        public String getDigSound() {
            return "dig.glass";
        }

        @Override
        public String getSound() {
            return "step.stone";
        }
    };
    /**
     * Cloth sound type
     */
    public static final Block.Sound CLOTH = new Block.Sound("cloth", 1.0F, 1.0F);
    /**
     * Sand sound type
     */
    public static final Block.Sound SAND = new Block.Sound("sand", 1.0F, 1.0F);
    /**
     * Snow sound type
     */
    public static final Block.Sound SNOW = new Block.Sound("snow", 1.0F, 1.0F);
    /**
     * Ladder sound type
     */
    public static final Block.Sound LADDER = new Block.Sound("ladder", 1.0F, 1.0F) {
        @Override
        public String getDigSound() {
            return "dig.wood";
        }
    };
    /**
     * Anvil sound type
     */
    public static final Block.Sound ANVIL = new Block.Sound("anvil", 0.3F, 1.0F) {
        @Override
        public String getDigSound() {
            return "dig.stone";
        }

        @Override
        public String getSound() {
            return "random.anvil_land";
        }
    };
    /**
     * Slime sound type
     */
    public static final Block.Sound SLIME = new Block.Sound("slime", 1.0F, 1.0F) {
        @Override
        public String getDigSound() {
            return "mob.slime.big";
        }

        @Override
        public String getSound() {
            return "mob.slime.big";
        }

        @Override
        public String getStepSound() {
            return "mob.slime.small";
        }
    };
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
    /**
     * Stores the current block's sound type
     */
    public Block.Sound sound = ORE;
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
    public static int getIdByBlock(Block block) {
        return REGISTRY.getRawId(block);
    }

    /**
     * Returns a certain Block's id from a BlockState
     * @return Block id
     * 
     * @param state the BlockState for which the id is returned
     */
    public static int getByBlockState(BlockState state) {
        Block block = state.getBlock();
        return getIdByBlock(block) + (block.getData(state) << 12);
    }

    /**
     * Returns a certain block from its id
     * @return The Block
     * 
     * @param id the id for which the Block is returned
     */
    public static Block getById(int id) {
        return REGISTRY.getByRawId(id);
    }

    /**
     * Returns a BlockState from it's id
     * @return The BlockState
     * 
     * @param id the BlockState's id
     */
    public static BlockState getStateFromRawId(int id) {
        int i = id & 4095;
        int j = id >> 12 & 15;
        return getById(i).stateFromData(j);
    }

    /**
     * Returns a block by converting a item to a block
     * @return The block
     * 
     * @param item the item that must be converted to a block
     */
    public static Block getBlockFromItem(Item item) {
        return item instanceof BlockItem ? ((BlockItem)item).getBlock() : null;
    }

    /**
     * Returns a block from it's name
     * @return The block
     * 
     * @param id the block's name
     */
    public static Block get(String id) {
        Identifier identifier = new Identifier(id);
        if (REGISTRY.containsKey(identifier)) {
            return REGISTRY.get(identifier);
        }

        try {
            return REGISTRY.getByRawId(Integer.parseInt(id));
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
    public MaterialColor getMaterialColor(BlockState state) {
        return this.materialColor;
    }

    /**
     * Returns a BlockState of the current block from it's id
     * @return The Default state
     * 
     * @param data the BlockState's associated data value
     */
    public BlockState stateFromData(int data) {
        return this.getDefaultState();
    }

    /**
     * Returns the data value for a BlockState
     * Throws an {@code IllegalArgumentException} as this method does not work
     * @return Zero
     * 
     * @param state the BlockState
     */
    public int getData(BlockState state) {
        if (state != null && !state.getProperties().isEmpty()) {
            throw new IllegalArgumentException("Don't know how to convert " + state + " back into data...");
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
    public BlockState getBlockState(BlockState state, BlockView view, BlockPos pos) {
        return state;
    }

    public Block(Material material, MaterialColor materialColor) {
        this.material = material;
        this.materialColor = materialColor;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        this.fullBlock = this.hasTransparency();
        this.opacity = this.hasTransparency() ? 255 : 0;
        this.translucent = !material.isTranslucent();
        this.stateManager = this.appendProperties();
        this.setDefaultState(this.stateManager.getDefaultState());
    }

    protected Block(Material material) {
        this(material, material.getColor());
    }

    /**
     * Sets the block's sound type. Used in registering blocks.
     * @return The current block
     * 
     * @param sound the block's sound type
     */
    protected Block setSound(Block.Sound sound) {
        this.sound = sound;
        return this;
    }

    /**
     * Sets the block's light opacity. Used in registering blocks.
     * @return The current block
     * 
     * @param opacity the block's light opacity
     */
    protected Block setOpacity(int opacity) {
        this.opacity = opacity;
        return this;
    }

    /**
     * Sets the block's luminescence. Used in registering blocks.
     * @return The current block
     * 
     * @param lightLevel the block's luminescence
     */
    protected Block setLightLevel(float lightLevel) {
        this.lightLevel = (int)(15.0F * lightLevel);
        return this;
    }

    /**
     * Sets the block's resistance. Used in registering blocks.
     * @return The current block
     * 
     * @param resistance the block's resistance
     */
    protected Block setResistance(float resistance) {
        this.blastResistance = resistance * 3.0F;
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

    public boolean blocksMovement(BlockView view, BlockPos pos) {
        return !this.material.blocksMovement();
    }

    public int getBlockType() {
        return 3;
    }

    public boolean isReplaceable(World world, BlockPos pos) {
        return false;
    }

    /**
     * Sets the current block's strength. Used in registering blocks.
     * @return The current block
     * 
     * @param strength the block's strength
     */
    protected Block setStrength(float strength) {
        this.hardness = strength;
        if (this.blastResistance < strength * 5.0F) {
            this.blastResistance = strength * 5.0F;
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
    public float getStrength(World world, BlockPos pos) {
        return this.hardness;
    }

    /**
     * Sets whether the current block has random ticks. Used in registering blocks.
     * @return The current block
     * 
     * @param tickRandomly whether the current block should have random ticks
     */
    protected Block setTickRandomly(boolean tickRandomly) {
        this.randomTicks = tickRandomly;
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
    protected final void setBoundingBox(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        this.boundingBoxMinX = minX;
        this.boundingBoxMinY = minY;
        this.boundingBoxMinZ = minZ;
        this.boundingBoxMaxX = maxX;
        this.boundingBoxMaxY = maxY;
        this.boundingBoxMaxZ = maxZ;
    }

    public boolean hasCollision(BlockView blockView, BlockPos pos, Direction direction) {
        return blockView.getBlockState(pos).getBlock().getMaterial().isSolid();
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(BlockView blockView, BlockPos pos) {
        Block block = blockView.getBlockState(pos).getBlock();
        int i = blockView.getLight(pos, block.getLightLevel());
        if (i == 0 && block instanceof SlabBlock) {
            pos = pos.down();
            block = blockView.getBlockState(pos).getBlock();
            return blockView.getLight(pos, block.getLightLevel());
        } else {
            return i;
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
    public boolean isSideInvisible(BlockView view, BlockPos pos, Direction facing) {
        if (facing == Direction.DOWN && this.boundingBoxMinY > 0.0) {
            return true;
        } else if (facing == Direction.UP && this.boundingBoxMaxY < 1.0) {
            return true;
        } else if (facing == Direction.NORTH && this.boundingBoxMinZ > 0.0) {
            return true;
        } else if (facing == Direction.SOUTH && this.boundingBoxMaxZ < 1.0) {
            return true;
        } else if (facing == Direction.WEST && this.boundingBoxMinX > 0.0) {
            return true;
        } else {
            return facing == Direction.EAST && this.boundingBoxMaxX < 1.0 ? true : !view.getBlockState(pos).getBlock().hasTransparency();
        }
    }

    @Environment(EnvType.CLIENT)
    public Box getSelectionBox(World world, BlockPos pos) {
        return new Box(
            pos.getX() + this.boundingBoxMinX,
            pos.getY() + this.boundingBoxMinY,
            pos.getZ() + this.boundingBoxMinZ,
            pos.getX() + this.boundingBoxMaxX,
            pos.getY() + this.boundingBoxMaxY,
            pos.getZ() + this.boundingBoxMaxZ
        );
    }

    public void appendCollisionBoxes(World world, BlockPos pos, BlockState state, Box box, List<Box> list, Entity entity) {
        Box box2 = this.getCollisionBox(world, pos, state);
        if (box2 != null && box.intersects(box2)) {
            list.add(box2);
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
    public Box getCollisionBox(World world, BlockPos pos, BlockState state) {
        return new Box(
            pos.getX() + this.boundingBoxMinX,
            pos.getY() + this.boundingBoxMinY,
            pos.getZ() + this.boundingBoxMinZ,
            pos.getX() + this.boundingBoxMaxX,
            pos.getY() + this.boundingBoxMaxY,
            pos.getZ() + this.boundingBoxMaxZ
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
    public boolean canCollide(BlockState state, boolean bl) {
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
    public void onRandomTick(World world, BlockPos pos, BlockState state, Random rand) {
        this.onScheduledTick(world, pos, state, rand);
    }

    /**
     * Runs when the block is updated as per a schedule
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param rand random object
     */
    public void onScheduledTick(World world, BlockPos pos, BlockState state, Random rand) {
    }

    /**
     * Runs when the block is broken by the player
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public void onBreakByPlayer(World world, BlockPos pos, BlockState state) {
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
    public void randomDisplayTick(World world, BlockPos pos, BlockState state, Random rand) {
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
    public void neighborUpdate(World world, BlockPos pos, BlockState state, Block block) {
    }

    /**
     * Returns the block's tick rate.
     * Default is 10.
     * @return Tick rate
     * 
     * @param world the world that the block is placed in
     */
    public int getTickRate(World world) {
        return 10;
    }

    /**
     * Runs when the block is placed (by a player or enderman).
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public void onCreation(World world, BlockPos pos, BlockState state) {
    }

    /**
     * Runs when the block is removed (by an entity or explosion).
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     */
    public void onBreaking(World world, BlockPos pos, BlockState state) {
    }

    /**
     * Returns the amount of items the block should drop on breaking without bonus rolls.
     * @return Amount of items to be dropped
     * 
     * @param rand random object
     */
    public int getDropCount(Random rand) {
        return 1;
    }

    /**
     * Returns the item that must be dropped when the block is broken
     * @return The Item that drops after the block breaks
     * 
     * @param random random object
     */
    public Item getDropItem(BlockState state, Random random, int id) {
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
    public float calcBlockBreakingData(PlayerEntity player, World world, BlockPos pos) {
        float f = this.getStrength(world, pos);
        if (f < 0.0F) {
            return 0.0F;
        } else {
            return !player.isUsingEffectiveTool(this) ? player.getMiningSpeed(this) / f / 100.0F : player.getMiningSpeed(this) / f / 30.0F;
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
    public final void dropAsItem(World world, BlockPos pos, BlockState state, int id) {
        this.randomDropAsItem(world, pos, state, 1.0F, id);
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
    public void randomDropAsItem(World world, BlockPos pos, BlockState state, float chance, int id) {
        if (!world.isClient) {
            int i = this.getBonusDrops(id, world.random);

            for (int j = 0; j < i; j++) {
                if (!(world.random.nextFloat() > chance)) {
                    Item item = this.getDropItem(state, world.random, id);
                    if (item != null) {
                        onBlockBreak(world, pos, new ItemStack(item, 1, this.getMeta(state)));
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
    public static void onBlockBreak(World world, BlockPos pos, ItemStack item) {
        if (!world.isClient && world.getGameRules().getBoolean("doTileDrops")) {
            float f = 0.5F;
            double d = world.random.nextFloat() * f + (1.0F - f) * 0.5;
            double e = world.random.nextFloat() * f + (1.0F - f) * 0.5;
            double g = world.random.nextFloat() * f + (1.0F - f) * 0.5;
            ItemEntity itemEntity = new ItemEntity(world, pos.getX() + d, pos.getY() + e, pos.getZ() + g, item);
            itemEntity.setToDefaultPickupDelay();
            world.spawnEntity(itemEntity);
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
    protected void dropExperience(World world, BlockPos pos, int size) {
        if (!world.isClient) {
            while (size > 0) {
                int i = ExperienceOrbEntity.roundToOrbSize(size);
                size -= i;
                world.spawnEntity(new ExperienceOrbEntity(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, i));
            }
        }
    }

    /**
     * Returns the metadata value for a certain BlockState
     * @return Metadata value
     * 
     * @param state the BlockState
     */
    public int getMeta(BlockState state) {
        return 0;
    }

    /**
     * Returns the block's blast resistance as per the entity provided.
     * @return Blast Resistance
     * 
     * @param entity the entity that blast resistance must be calculated for
     */
    public float getBlastResistance(Entity entity) {
        return this.blastResistance / 5.0F;
    }

    public BlockHitResult rayTrace(World world, BlockPos pos, Vec3d start, Vec3d end) {
        this.setBoundingBox(world, pos);
        start = start.add(-pos.getX(), -pos.getY(), -pos.getZ());
        end = end.add(-pos.getX(), -pos.getY(), -pos.getZ());
        Vec3d vec3d = start.lerpForX(end, this.boundingBoxMinX);
        Vec3d vec3d2 = start.lerpForX(end, this.boundingBoxMaxX);
        Vec3d vec3d3 = start.lerpForY(end, this.boundingBoxMinY);
        Vec3d vec3d4 = start.lerpForY(end, this.boundingBoxMaxY);
        Vec3d vec3d5 = start.lerpForZ(end, this.boundingBoxMinZ);
        Vec3d vec3d6 = start.lerpForZ(end, this.boundingBoxMaxZ);
        if (!this.isVecWithinYZBounds(vec3d)) {
            vec3d = null;
        }

        if (!this.isVecWithinYZBounds(vec3d2)) {
            vec3d2 = null;
        }

        if (!this.isVecWithinXZBounds(vec3d3)) {
            vec3d3 = null;
        }

        if (!this.isVecWithinXZBounds(vec3d4)) {
            vec3d4 = null;
        }

        if (!this.isVecWithinXYBounds(vec3d5)) {
            vec3d5 = null;
        }

        if (!this.isVecWithinXYBounds(vec3d6)) {
            vec3d6 = null;
        }

        Vec3d vec3d7 = null;
        if (vec3d != null && (vec3d7 == null || start.squaredDistanceTo(vec3d) < start.squaredDistanceTo(vec3d7))) {
            vec3d7 = vec3d;
        }

        if (vec3d2 != null && (vec3d7 == null || start.squaredDistanceTo(vec3d2) < start.squaredDistanceTo(vec3d7))) {
            vec3d7 = vec3d2;
        }

        if (vec3d3 != null && (vec3d7 == null || start.squaredDistanceTo(vec3d3) < start.squaredDistanceTo(vec3d7))) {
            vec3d7 = vec3d3;
        }

        if (vec3d4 != null && (vec3d7 == null || start.squaredDistanceTo(vec3d4) < start.squaredDistanceTo(vec3d7))) {
            vec3d7 = vec3d4;
        }

        if (vec3d5 != null && (vec3d7 == null || start.squaredDistanceTo(vec3d5) < start.squaredDistanceTo(vec3d7))) {
            vec3d7 = vec3d5;
        }

        if (vec3d6 != null && (vec3d7 == null || start.squaredDistanceTo(vec3d6) < start.squaredDistanceTo(vec3d7))) {
            vec3d7 = vec3d6;
        }

        if (vec3d7 == null) {
            return null;
        }

        Direction direction = null;
        if (vec3d7 == vec3d) {
            direction = Direction.WEST;
        }

        if (vec3d7 == vec3d2) {
            direction = Direction.EAST;
        }

        if (vec3d7 == vec3d3) {
            direction = Direction.DOWN;
        }

        if (vec3d7 == vec3d4) {
            direction = Direction.UP;
        }

        if (vec3d7 == vec3d5) {
            direction = Direction.NORTH;
        }

        if (vec3d7 == vec3d6) {
            direction = Direction.SOUTH;
        }

        return new BlockHitResult(vec3d7.add(pos.getX(), pos.getY(), pos.getZ()), direction, pos);
    }

    private boolean isVecWithinYZBounds(Vec3d other) {
        return other == null
            ? false
            : other.y >= this.boundingBoxMinY && other.y <= this.boundingBoxMaxY && other.z >= this.boundingBoxMinZ && other.z <= this.boundingBoxMaxZ;
    }

    private boolean isVecWithinXZBounds(Vec3d other) {
        return other == null
            ? false
            : other.x >= this.boundingBoxMinX && other.x <= this.boundingBoxMaxX && other.z >= this.boundingBoxMinZ && other.z <= this.boundingBoxMaxZ;
    }

    private boolean isVecWithinXYBounds(Vec3d other) {
        return other == null
            ? false
            : other.x >= this.boundingBoxMinX && other.x <= this.boundingBoxMaxX && other.y >= this.boundingBoxMinY && other.y <= this.boundingBoxMaxY;
    }

    public void onDestroyedByExplosion(World world, BlockPos pos, Explosion explosion) {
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
    public boolean canBeReplaced(World world, BlockPos pos, Direction dir, ItemStack stack) {
        return this.canBePlacedAdjacent(world, pos, dir);
    }

    /**
     * Returns whether blocks can be placed adjacent to it.
     * @return Whether blocks can be placed adjacent to it
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param direction the block's direction
     */
    public boolean canBePlacedAdjacent(World world, BlockPos pos, Direction direction) {
        return this.canBePlacedAtPos(world, pos);
    }

    /**
     * Returns whether the current block can be placed at a certain {@code BlockPos}
     * @return Whether the current block can be placed at a BlockPos
     */
    public boolean canBePlacedAtPos(World world, BlockPos pos) {
        return world.getBlockState(pos).getBlock().material.isReplaceable();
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
    public boolean onUse(World world, BlockPos pos, BlockState state, PlayerEntity player, Direction direction, float posX, float posY, float posZ) {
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
    public void onSteppedOn(World world, BlockPos pos, Entity entity) {
    }

    /**
     * Returns a BlockState from an id
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param dir the block's direction
     */
    public BlockState getStateFromData(World world, BlockPos pos, Direction dir, float x, float y, float z, int id, LivingEntity entity) {
        return this.stateFromData(id);
    }

    public void onBlockBreakStart(World world, BlockPos pos, PlayerEntity player) {
    }

    public Vec3d onEntityCollision(World world, BlockPos pos, Entity entity, Vec3d velocity) {
        return velocity;
    }

    public void setBoundingBox(BlockView view, BlockPos pos) {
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
    public int getWeakRedstonePower(BlockView view, BlockPos pos, BlockState state, Direction facing) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getColor() {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public int getColor(BlockState state) {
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
    public int getBlockColor(BlockView view, BlockPos pos, int id) {
        return 16777215;
    }

    @Environment(EnvType.CLIENT)
    public final int getBlendColor(BlockView world, BlockPos pos) {
        return this.getBlockColor(world, pos, 0);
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
    public void onEntityCollision(World world, BlockPos pos, BlockState state, Entity entity) {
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
    public int getStrongRedstonePower(BlockView view, BlockPos pos, BlockState state, Direction facing) {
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
    public void harvest(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity be) {
        player.incrementStat(Stats.BLOCK_STATS[getIdByBlock(this)]);
        player.addExhaustion(0.025F);
        if (this.requiresSilkTouch() && EnchantmentHelper.hasSilkTouch(player)) {
            ItemStack itemStack = this.createStackFromBlock(state);
            if (itemStack != null) {
                onBlockBreak(world, pos, itemStack);
            }
        } else {
            int i = EnchantmentHelper.getFortune(player);
            this.dropAsItem(world, pos, state, i);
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
    protected ItemStack createStackFromBlock(BlockState state) {
        int i = 0;
        Item item = Item.fromBlock(this);
        if (item != null && item.isUnbreakable()) {
            i = this.getData(state);
        }

        return new ItemStack(item, 1, i);
    }

    /**
     * Returns the number bonus drops for a block when broken.
     * @return Bonus drops for a block
     * 
     * @param id id
     * @param rand random object
     */
    public int getBonusDrops(int id, Random rand) {
        return this.getDropCount(rand);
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
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
    }

    /**
     * Returns whether mobs can spawn inside the block.
     * Used for Air.
     * @return Whether mobs can spawn inside the block
     */
    public boolean canMobSpawnInside() {
        return !this.material.isSolid() && !this.material.isFluid();
    }

    /**
     * Sets the block's localization key. Used in registering blocks.
     * @return The Current block
     * 
     * @param key the Translation key
     */
    public Block setTranslationKey(String key) {
        this.translationKey = key;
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
    public boolean onEvent(World world, BlockPos pos, BlockState state, int id, int data) {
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
     * Runs when an entity falls on the block.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param entity the entity who fell on the block
     * @param distance the relative height from which the entity fell
     */
    public void onLandedUpon(World world, BlockPos pos, Entity entity, float distance) {
        entity.handleFallDamage(distance, 1.0F);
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
     * Sets the speed of an entity moving on the block
     * 
     * @param world the world that the block is placed in
     * @param entity the entity that the speed must be changed for
     */
    public void setEntityVelocity(World world, Entity entity) {
        entity.velocityY = 0.0;
    }

    /**
     * Returns metadata from a world and a BlockPos
     * @return Metadata
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     */
    public int getMeta(World world, BlockPos pos) {
        return this.getMeta(world.getBlockState(pos));
    }

    /**
     * Called when a player presses the pick block key while facing the block.
     * It returns the item that must be placed into the player's inventory.
     * @return The Item that must be placed into the player's inventory
     */
    @Environment(EnvType.CLIENT)
    public Item getPickItem(World world, BlockPos pos) {
        return Item.fromBlock(this);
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
    public void appendItemStacks(Item item, ItemGroup group, List<ItemStack> stacks) {
        stacks.add(new ItemStack(item, 1, 0));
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
    public Block setItemGroup(ItemGroup group) {
        this.itemGroup = group;
        return this;
    }

    /**
     * Runs when the block is broken by a player.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     * @param state the block's BlockState
     * @param player the player who broke the block
     */
    public void onBreakByPlayer(World world, BlockPos pos, BlockState state, PlayerEntity player) {
    }

    /**
     * Runs every tick when raining.
     * Used by cauldrons to randomly fill up when raining.
     * 
     * @param world the world that the block is placed in
     * @param pos the block's position
     */
    public void onRainTick(World world, BlockPos pos) {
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
    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return true;
    }

    /**
     * Returns whether the current block and another block are equal
     * @return Whether the current block and the other block are equal
     * 
     * @param block the other block
     */
    public boolean isEqualTo(Block block) {
        return this == block;
    }

    /**
     * Returns whether two blocks are equal.
     * @return Whether two blocks are equal
     */
    public static boolean areBlocksEqual(Block one, Block two) {
        if (one == null || two == null) {
            return false;
        } else {
            return one == two ? true : one.isEqualTo(two);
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
    public int getComparatorOutput(World world, BlockPos pos) {
        return 0;
    }

    /**
     * Returns a new state manager with a property array.
     * @return New state manager
     */
    protected StateManager appendProperties() {
        return new StateManager(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockState getRenderState(BlockState state) {
        return state;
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
    protected final void setDefaultState(BlockState state) {
        this.defaultState = state;
    }

    /**
     * Returns the block's default BlockState.
     * @return The block's default BlockState
     */
    public final BlockState getDefaultState() {
        return this.defaultState;
    }

    @Override
    public String toString() {
        return "Block{" + REGISTRY.getIdentifier(this) + "}";
    }

    /**
     * Returns the block's offset type.
     * Used by grass and flowers.
     * @return The block's offset type
     */
    @Environment(EnvType.CLIENT)
    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.NONE;
    }

    /**
     * Registers all blocks
     */
    public static void setup() {
        register(0, AIR_ID, new AirBlock().setTranslationKey("air"));
        register(1, "stone", new StoneBlock().setStrength(1.5F).setResistance(10.0F).setSound(STONE).setTranslationKey("stone"));
        register(2, "grass", new GrassBlock().setStrength(0.6F).setSound(GRASS).setTranslationKey("grass"));
        register(3, "dirt", new DirtBlock().setStrength(0.5F).setSound(GRAVEL).setTranslationKey("dirt"));
        Block block = new Block(Material.STONE)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setSound(STONE)
            .setTranslationKey("stonebrick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS);
        register(4, "cobblestone", block);
        Block block2 = new PlanksBlock().setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("wood");
        register(5, "planks", block2);
        register(6, "sapling", new SaplingBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("sapling"));
        register(
            7,
            "bedrock",
            new Block(Material.STONE)
                .setUnbreakable()
                .setResistance(6000000.0F)
                .setSound(STONE)
                .setTranslationKey("bedrock")
                .disableStats()
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(8, "flowing_water", new FlowingFluidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setTranslationKey("water").disableStats());
        register(9, "water", new FluidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).setTranslationKey("water").disableStats());
        register(10, "flowing_lava", new FlowingFluidBlock(Material.LAVA).setStrength(100.0F).setLightLevel(1.0F).setTranslationKey("lava").disableStats());
        register(11, "lava", new FluidBlock(Material.LAVA).setStrength(100.0F).setLightLevel(1.0F).setTranslationKey("lava").disableStats());
        register(12, "sand", new SandBlock().setStrength(0.5F).setSound(SAND).setTranslationKey("sand"));
        register(13, "gravel", new GravelBlock().setStrength(0.6F).setSound(GRAVEL).setTranslationKey("gravel"));
        register(14, "gold_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreGold"));
        register(15, "iron_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreIron"));
        register(16, "coal_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreCoal"));
        register(17, "log", new Log1Block().setTranslationKey("log"));
        register(18, "leaves", new Leaves1Block().setTranslationKey("leaves"));
        register(19, "sponge", new SpongeBlock().setStrength(0.6F).setSound(GRASS).setTranslationKey("sponge"));
        register(20, "glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setSound(GLASS).setTranslationKey("glass"));
        register(21, "lapis_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreLapis"));
        register(
            22,
            "lapis_block",
            new Block(Material.IRON, MaterialColor.LAPIS)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setSound(STONE)
                .setTranslationKey("blockLapis")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(23, "dispenser", new DispenserBlock().setStrength(3.5F).setSound(STONE).setTranslationKey("dispenser"));
        Block block3 = new SandstoneBlock().setSound(STONE).setStrength(0.8F).setTranslationKey("sandStone");
        register(24, "sandstone", block3);
        register(25, "noteblock", new NoteBlock().setStrength(0.8F).setTranslationKey("musicBlock"));
        register(26, "bed", new BedBlock().setSound(WOOD).setStrength(0.2F).setTranslationKey("bed").disableStats());
        register(27, "golden_rail", new PoweredRailBlock().setStrength(0.7F).setSound(RAIL).setTranslationKey("goldenRail"));
        register(28, "detector_rail", new DetectorRailBlock().setStrength(0.7F).setSound(RAIL).setTranslationKey("detectorRail"));
        register(29, "sticky_piston", new PistonBlock(true).setTranslationKey("pistonStickyBase"));
        register(30, "web", new CobwebBlock().setOpacity(1).setStrength(4.0F).setTranslationKey("web"));
        register(31, "tallgrass", new TallPlantBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("tallgrass"));
        register(32, "deadbush", new DeadBushBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("deadbush"));
        register(33, "piston", new PistonBlock(false).setTranslationKey("pistonBase"));
        register(34, "piston_head", new PistonHeadBlock().setTranslationKey("pistonBase"));
        register(35, "wool", new WoolBlock(Material.WOOL).setStrength(0.8F).setSound(CLOTH).setTranslationKey("cloth"));
        register(36, "piston_extension", new PistonExtensionBlock());
        register(37, "yellow_flower", new YellowFlowerBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("flower1"));
        register(38, "red_flower", new RedFlowerBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("flower2"));
        Block block4 = new MushroomPlantBlock().setStrength(0.0F).setSound(GRASS).setLightLevel(0.125F).setTranslationKey("mushroom");
        register(39, "brown_mushroom", block4);
        Block block5 = new MushroomPlantBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("mushroom");
        register(40, "red_mushroom", block5);
        register(
            41,
            "gold_block",
            new Block(Material.IRON, MaterialColor.GOLD)
                .setStrength(3.0F)
                .setResistance(10.0F)
                .setSound(RAIL)
                .setTranslationKey("blockGold")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            42,
            "iron_block",
            new Block(Material.IRON, MaterialColor.IRON)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setSound(RAIL)
                .setTranslationKey("blockIron")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(43, "double_stone_slab", new DoubleStoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setSound(STONE).setTranslationKey("stoneSlab"));
        register(44, "stone_slab", new SingleStoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setSound(STONE).setTranslationKey("stoneSlab"));
        Block block6 = new Block(Material.STONE, MaterialColor.RED)
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setSound(STONE)
            .setTranslationKey("brick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS);
        register(45, "brick_block", block6);
        register(46, "tnt", new TntBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("tnt"));
        register(47, "bookshelf", new BookshelfBlock().setStrength(1.5F).setSound(WOOD).setTranslationKey("bookshelf"));
        register(
            48,
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setResistance(10.0F)
                .setSound(STONE)
                .setTranslationKey("stoneMoss")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(49, "obsidian", new ObsidianBlock().setStrength(50.0F).setResistance(2000.0F).setSound(STONE).setTranslationKey("obsidian"));
        register(50, "torch", new TorchBlock().setStrength(0.0F).setLightLevel(0.9375F).setSound(WOOD).setTranslationKey("torch"));
        register(51, "fire", new FireBlock().setStrength(0.0F).setLightLevel(1.0F).setSound(CLOTH).setTranslationKey("fire").disableStats());
        register(52, "mob_spawner", new MobSpawnerBlock().setStrength(5.0F).setSound(RAIL).setTranslationKey("mobSpawner").disableStats());
        register(
            53, "oak_stairs", new StairsBlock(block2.getDefaultState().with(PlanksBlock.VARIANT, PlanksBlock.WoodType.OAK)).setTranslationKey("stairsWood")
        );
        register(54, "chest", new ChestBlock(0).setStrength(2.5F).setSound(WOOD).setTranslationKey("chest"));
        register(55, "redstone_wire", new RedstoneWireBlock().setStrength(0.0F).setSound(ORE).setTranslationKey("redstoneDust").disableStats());
        register(56, "diamond_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreDiamond"));
        register(
            57,
            "diamond_block",
            new Block(Material.IRON, MaterialColor.DIAMOND)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setSound(RAIL)
                .setTranslationKey("blockDiamond")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(58, "crafting_table", new CraftingTableBlock().setStrength(2.5F).setSound(WOOD).setTranslationKey("workbench"));
        register(59, "wheat", new CropBlock().setTranslationKey("crops"));
        Block block7 = new FarmlandBlock().setStrength(0.6F).setSound(GRAVEL).setTranslationKey("farmland");
        register(60, "farmland", block7);
        register(61, "furnace", new FurnaceBlock(false).setStrength(3.5F).setSound(STONE).setTranslationKey("furnace").setItemGroup(ItemGroup.DECORATIONS));
        register(62, "lit_furnace", new FurnaceBlock(true).setStrength(3.5F).setSound(STONE).setLightLevel(0.875F).setTranslationKey("furnace"));
        register(63, "standing_sign", new StandingSignBlock().setStrength(1.0F).setSound(WOOD).setTranslationKey("sign").disableStats());
        register(64, "wooden_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("doorOak").disableStats());
        register(65, "ladder", new LadderBlock().setStrength(0.4F).setSound(LADDER).setTranslationKey("ladder"));
        register(66, "rail", new RailBlock().setStrength(0.7F).setSound(RAIL).setTranslationKey("rail"));
        register(67, "stone_stairs", new StairsBlock(block.getDefaultState()).setTranslationKey("stairsStone"));
        register(68, "wall_sign", new WallSignBlock().setStrength(1.0F).setSound(WOOD).setTranslationKey("sign").disableStats());
        register(69, "lever", new LeverBlock().setStrength(0.5F).setSound(WOOD).setTranslationKey("lever"));
        register(
            70,
            "stone_pressure_plate",
            new PressurePlateBlock(Material.STONE, PressurePlateBlock.ActivationRule.MOBS)
                .setStrength(0.5F)
                .setSound(STONE)
                .setTranslationKey("pressurePlateStone")
        );
        register(71, "iron_door", new DoorBlock(Material.IRON).setStrength(5.0F).setSound(RAIL).setTranslationKey("doorIron").disableStats());
        register(
            72,
            "wooden_pressure_plate",
            new PressurePlateBlock(Material.WOOD, PressurePlateBlock.ActivationRule.ALL)
                .setStrength(0.5F)
                .setSound(WOOD)
                .setTranslationKey("pressurePlateWood")
        );
        register(
            73,
            "redstone_ore",
            new RedstoneOreBlock(false)
                .setStrength(3.0F)
                .setResistance(5.0F)
                .setSound(STONE)
                .setTranslationKey("oreRedstone")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            74,
            "lit_redstone_ore",
            new RedstoneOreBlock(true).setLightLevel(0.625F).setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreRedstone")
        );
        register(75, "unlit_redstone_torch", new RedstoneTorchBlock(false).setStrength(0.0F).setSound(WOOD).setTranslationKey("notGate"));
        register(
            76,
            "redstone_torch",
            new RedstoneTorchBlock(true).setStrength(0.0F).setLightLevel(0.5F).setSound(WOOD).setTranslationKey("notGate").setItemGroup(ItemGroup.REDSTONE)
        );
        register(77, "stone_button", new StoneButtonBlock().setStrength(0.5F).setSound(STONE).setTranslationKey("button"));
        register(78, "snow_layer", new SnowLayerBlock().setStrength(0.1F).setSound(SNOW).setTranslationKey("snow").setOpacity(0));
        register(79, "ice", new IceBlock().setStrength(0.5F).setOpacity(3).setSound(GLASS).setTranslationKey("ice"));
        register(80, "snow", new SnowBlock().setStrength(0.2F).setSound(SNOW).setTranslationKey("snow"));
        register(81, "cactus", new CactusBlock().setStrength(0.4F).setSound(CLOTH).setTranslationKey("cactus"));
        register(82, "clay", new ClayBlock().setStrength(0.6F).setSound(GRAVEL).setTranslationKey("clay"));
        register(83, "reeds", new SugarCaneBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("reeds").disableStats());
        register(84, "jukebox", new JukeboxBlock().setStrength(2.0F).setResistance(10.0F).setSound(STONE).setTranslationKey("jukebox"));
        register(
            85,
            "fence",
            new FenceBlock(Material.WOOD, PlanksBlock.WoodType.OAK.getMaterialColor())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setSound(WOOD)
                .setTranslationKey("fence")
        );
        Block block8 = new PumpkinBlock().setStrength(1.0F).setSound(WOOD).setTranslationKey("pumpkin");
        register(86, "pumpkin", block8);
        register(87, "netherrack", new NetherrackBlock().setStrength(0.4F).setSound(STONE).setTranslationKey("hellrock"));
        register(88, "soul_sand", new SoulSandBlock().setStrength(0.5F).setSound(SAND).setTranslationKey("hellsand"));
        register(89, "glowstone", new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setSound(GLASS).setLightLevel(1.0F).setTranslationKey("lightgem"));
        register(90, "portal", new NetherPortalBlock().setStrength(-1.0F).setSound(GLASS).setLightLevel(0.75F).setTranslationKey("portal"));
        register(91, "lit_pumpkin", new PumpkinBlock().setStrength(1.0F).setSound(WOOD).setLightLevel(1.0F).setTranslationKey("litpumpkin"));
        register(92, "cake", new CakeBlock().setStrength(0.5F).setSound(CLOTH).setTranslationKey("cake").disableStats());
        register(93, "unpowered_repeater", new RepeaterBlock(false).setStrength(0.0F).setSound(WOOD).setTranslationKey("diode").disableStats());
        register(94, "powered_repeater", new RepeaterBlock(true).setStrength(0.0F).setSound(WOOD).setTranslationKey("diode").disableStats());
        register(95, "stained_glass", new StainedGlassBlock(Material.GLASS).setStrength(0.3F).setSound(GLASS).setTranslationKey("stainedGlass"));
        register(96, "trapdoor", new TrapdoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("trapdoor").disableStats());
        register(97, "monster_egg", new InfestedBlock().setStrength(0.75F).setTranslationKey("monsterStoneEgg"));
        Block block9 = new StoneBrickBlock().setStrength(1.5F).setResistance(10.0F).setSound(STONE).setTranslationKey("stonebricksmooth");
        register(98, "stonebrick", block9);
        register(
            99,
            "brown_mushroom_block",
            new MushroomBlock(Material.WOOD, MaterialColor.DIRT, block4).setStrength(0.2F).setSound(WOOD).setTranslationKey("mushroom")
        );
        register(
            100,
            "red_mushroom_block",
            new MushroomBlock(Material.WOOD, MaterialColor.RED, block5).setStrength(0.2F).setSound(WOOD).setTranslationKey("mushroom")
        );
        register(101, "iron_bars", new PaneBlock(Material.IRON, true).setStrength(5.0F).setResistance(10.0F).setSound(RAIL).setTranslationKey("fenceIron"));
        register(102, "glass_pane", new PaneBlock(Material.GLASS, false).setStrength(0.3F).setSound(GLASS).setTranslationKey("thinGlass"));
        Block block10 = new MelonBlock().setStrength(1.0F).setSound(WOOD).setTranslationKey("melon");
        register(103, "melon_block", block10);
        register(104, "pumpkin_stem", new StemBlock(block8).setStrength(0.0F).setSound(WOOD).setTranslationKey("pumpkinStem"));
        register(105, "melon_stem", new StemBlock(block10).setStrength(0.0F).setSound(WOOD).setTranslationKey("pumpkinStem"));
        register(106, "vine", new VineBlock().setStrength(0.2F).setSound(GRASS).setTranslationKey("vine"));
        register(
            107, "fence_gate", new FenceGateBlock(PlanksBlock.WoodType.OAK).setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("fenceGate")
        );
        register(108, "brick_stairs", new StairsBlock(block6.getDefaultState()).setTranslationKey("stairsBrick"));
        register(
            109,
            "stone_brick_stairs",
            new StairsBlock(block9.getDefaultState().with(StoneBrickBlock.VARIANT, StoneBrickBlock.Type.DEFAULT)).setTranslationKey("stairsStoneBrickSmooth")
        );
        register(110, "mycelium", new MyceliumBlock().setStrength(0.6F).setSound(GRASS).setTranslationKey("mycel"));
        register(111, "waterlily", new LilyPadBlock().setStrength(0.0F).setSound(GRASS).setTranslationKey("waterlily"));
        Block block11 = new NetherBrickBlock()
            .setStrength(2.0F)
            .setResistance(10.0F)
            .setSound(STONE)
            .setTranslationKey("netherBrick")
            .setItemGroup(ItemGroup.BUILDING_BLOCKS);
        register(112, "nether_brick", block11);
        register(
            113,
            "nether_brick_fence",
            new FenceBlock(Material.STONE, MaterialColor.NETHER).setStrength(2.0F).setResistance(10.0F).setSound(STONE).setTranslationKey("netherFence")
        );
        register(114, "nether_brick_stairs", new StairsBlock(block11.getDefaultState()).setTranslationKey("stairsNetherBrick"));
        register(115, "nether_wart", new NetherWartBlock().setTranslationKey("netherStalk"));
        register(116, "enchanting_table", new EnchantingTableBlock().setStrength(5.0F).setResistance(2000.0F).setTranslationKey("enchantmentTable"));
        register(117, "brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLightLevel(0.125F).setTranslationKey("brewingStand"));
        register(118, "cauldron", new CauldronBlock().setStrength(2.0F).setTranslationKey("cauldron"));
        register(119, "end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setResistance(6000000.0F));
        register(
            120,
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setSound(GLASS)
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
                .setSound(STONE)
                .setTranslationKey("whiteStone")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            122, "dragon_egg", new DragonEggBlock().setStrength(3.0F).setResistance(15.0F).setSound(STONE).setLightLevel(0.125F).setTranslationKey("dragonEgg")
        );
        register(
            123,
            "redstone_lamp",
            new RedstoneLampBlock(false).setStrength(0.3F).setSound(GLASS).setTranslationKey("redstoneLight").setItemGroup(ItemGroup.REDSTONE)
        );
        register(124, "lit_redstone_lamp", new RedstoneLampBlock(true).setStrength(0.3F).setSound(GLASS).setTranslationKey("redstoneLight"));
        register(125, "double_wooden_slab", new DoubleWoodSlabBlock().setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("woodSlab"));
        register(126, "wooden_slab", new SingleWoodSlabBlock().setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("woodSlab"));
        register(127, "cocoa", new CocoaBlock().setStrength(0.2F).setResistance(5.0F).setSound(WOOD).setTranslationKey("cocoa"));
        register(
            128,
            "sandstone_stairs",
            new StairsBlock(block3.getDefaultState().with(SandstoneBlock.VARIANT, SandstoneBlock.SandstoneType.SMOOTH)).setTranslationKey("stairsSandStone")
        );
        register(129, "emerald_ore", new OreBlock().setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("oreEmerald"));
        register(
            130,
            "ender_chest",
            new EnderChestBlock().setStrength(22.5F).setResistance(1000.0F).setSound(STONE).setTranslationKey("enderChest").setLightLevel(0.5F)
        );
        register(131, "tripwire_hook", new TripwireHookBlock().setTranslationKey("tripWireSource"));
        register(132, "tripwire", new TripwireBlock().setTranslationKey("tripWire"));
        register(
            133,
            "emerald_block",
            new Block(Material.IRON, MaterialColor.EMERALD)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setSound(RAIL)
                .setTranslationKey("blockEmerald")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(
            134,
            "spruce_stairs",
            new StairsBlock(block2.getDefaultState().with(PlanksBlock.VARIANT, PlanksBlock.WoodType.SPRUCE)).setTranslationKey("stairsWoodSpruce")
        );
        register(
            135,
            "birch_stairs",
            new StairsBlock(block2.getDefaultState().with(PlanksBlock.VARIANT, PlanksBlock.WoodType.BIRCH)).setTranslationKey("stairsWoodBirch")
        );
        register(
            136,
            "jungle_stairs",
            new StairsBlock(block2.getDefaultState().with(PlanksBlock.VARIANT, PlanksBlock.WoodType.JUNGLE)).setTranslationKey("stairsWoodJungle")
        );
        register(137, "command_block", new CommandBlock().setUnbreakable().setResistance(6000000.0F).setTranslationKey("commandBlock"));
        register(138, "beacon", new BeaconBlock().setTranslationKey("beacon").setLightLevel(1.0F));
        register(139, "cobblestone_wall", new WallBlock(block).setTranslationKey("cobbleWall"));
        register(140, "flower_pot", new FlowerPotBlock().setStrength(0.0F).setSound(ORE).setTranslationKey("flowerPot"));
        register(141, "carrots", new CarrotsBlock().setTranslationKey("carrots"));
        register(142, "potatoes", new PotatoesBlock().setTranslationKey("potatoes"));
        register(143, "wooden_button", new WoodButtonBlock().setStrength(0.5F).setSound(WOOD).setTranslationKey("button"));
        register(144, "skull", new SkullBlock().setStrength(1.0F).setSound(STONE).setTranslationKey("skull"));
        register(145, "anvil", new AnvilBlock().setStrength(5.0F).setSound(ANVIL).setResistance(2000.0F).setTranslationKey("anvil"));
        register(146, "trapped_chest", new ChestBlock(1).setStrength(2.5F).setSound(WOOD).setTranslationKey("chestTrap"));
        register(
            147,
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 15, MaterialColor.GOLD).setStrength(0.5F).setSound(WOOD).setTranslationKey("weightedPlate_light")
        );
        register(
            148,
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock(Material.IRON, 150).setStrength(0.5F).setSound(WOOD).setTranslationKey("weightedPlate_heavy")
        );
        register(149, "unpowered_comparator", new ComparatorBlock(false).setStrength(0.0F).setSound(WOOD).setTranslationKey("comparator").disableStats());
        register(
            150,
            "powered_comparator",
            new ComparatorBlock(true).setStrength(0.0F).setLightLevel(0.625F).setSound(WOOD).setTranslationKey("comparator").disableStats()
        );
        register(151, "daylight_detector", new DaylightDetectorBlock(false));
        register(
            152,
            "redstone_block",
            new RedstoneBlock(Material.IRON, MaterialColor.LAVA)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setSound(RAIL)
                .setTranslationKey("blockRedstone")
                .setItemGroup(ItemGroup.REDSTONE)
        );
        register(153, "quartz_ore", new OreBlock(MaterialColor.NETHER).setStrength(3.0F).setResistance(5.0F).setSound(STONE).setTranslationKey("netherquartz"));
        register(154, "hopper", new HopperBlock().setStrength(3.0F).setResistance(8.0F).setSound(RAIL).setTranslationKey("hopper"));
        Block block12 = new QuartzBlock().setSound(STONE).setStrength(0.8F).setTranslationKey("quartzBlock");
        register(155, "quartz_block", block12);
        register(
            156,
            "quartz_stairs",
            new StairsBlock(block12.getDefaultState().with(QuartzBlock.VARIANT, QuartzBlock.QuartzType.DEFAULT)).setTranslationKey("stairsQuartz")
        );
        register(157, "activator_rail", new PoweredRailBlock().setStrength(0.7F).setSound(RAIL).setTranslationKey("activatorRail"));
        register(158, "dropper", new DropperBlock().setStrength(3.5F).setSound(STONE).setTranslationKey("dropper"));
        register(
            159,
            "stained_hardened_clay",
            new WoolBlock(Material.STONE).setStrength(1.25F).setResistance(7.0F).setSound(STONE).setTranslationKey("clayHardenedStained")
        );
        register(160, "stained_glass_pane", new StainedGlassPaneBlock().setStrength(0.3F).setSound(GLASS).setTranslationKey("thinStainedGlass"));
        register(161, "leaves2", new Leaves2Block().setTranslationKey("leaves"));
        register(162, "log2", new Log2Block().setTranslationKey("log"));
        register(
            163,
            "acacia_stairs",
            new StairsBlock(block2.getDefaultState().with(PlanksBlock.VARIANT, PlanksBlock.WoodType.ACACIA)).setTranslationKey("stairsWoodAcacia")
        );
        register(
            164,
            "dark_oak_stairs",
            new StairsBlock(block2.getDefaultState().with(PlanksBlock.VARIANT, PlanksBlock.WoodType.DARK_OAK)).setTranslationKey("stairsWoodDarkOak")
        );
        register(165, "slime", new SlimeBlock().setTranslationKey("slime").setSound(SLIME));
        register(166, "barrier", new BarrierBlock().setTranslationKey("barrier"));
        register(167, "iron_trapdoor", new TrapdoorBlock(Material.IRON).setStrength(5.0F).setSound(RAIL).setTranslationKey("ironTrapdoor").disableStats());
        register(168, "prismarine", new PrismarineBlock().setStrength(1.5F).setResistance(10.0F).setSound(STONE).setTranslationKey("prismarine"));
        register(169, "sea_lantern", new SeaLanternBlock(Material.GLASS).setStrength(0.3F).setSound(GLASS).setLightLevel(1.0F).setTranslationKey("seaLantern"));
        register(170, "hay_block", new HayBlock().setStrength(0.5F).setSound(GRASS).setTranslationKey("hayBlock").setItemGroup(ItemGroup.BUILDING_BLOCKS));
        register(171, "carpet", new CarpetBlock().setStrength(0.1F).setSound(CLOTH).setTranslationKey("woolCarpet").setOpacity(0));
        register(172, "hardened_clay", new HardenedClayBlock().setStrength(1.25F).setResistance(7.0F).setSound(STONE).setTranslationKey("clayHardened"));
        register(
            173,
            "coal_block",
            new Block(Material.STONE, MaterialColor.BLACK)
                .setStrength(5.0F)
                .setResistance(10.0F)
                .setSound(STONE)
                .setTranslationKey("blockCoal")
                .setItemGroup(ItemGroup.BUILDING_BLOCKS)
        );
        register(174, "packed_ice", new PackedIceBlock().setStrength(0.5F).setSound(GLASS).setTranslationKey("icePacked"));
        register(175, "double_plant", new DoublePlantBlock());
        register(176, "standing_banner", new BannerBlock.StandingBannerBlock().setStrength(1.0F).setSound(WOOD).setTranslationKey("banner").disableStats());
        register(177, "wall_banner", new BannerBlock.WallBannerBlock().setStrength(1.0F).setSound(WOOD).setTranslationKey("banner").disableStats());
        register(178, "daylight_detector_inverted", new DaylightDetectorBlock(true));
        Block block13 = new RedSandstoneBlock().setSound(STONE).setStrength(0.8F).setTranslationKey("redSandStone");
        register(179, "red_sandstone", block13);
        register(
            180,
            "red_sandstone_stairs",
            new StairsBlock(block13.getDefaultState().with(RedSandstoneBlock.TYPE, RedSandstoneBlock.RedSandstoneType.SMOOTH))
                .setTranslationKey("stairsRedSandStone")
        );
        register(
            181, "double_stone_slab2", new DoubleRedSandstoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setSound(STONE).setTranslationKey("stoneSlab2")
        );
        register(182, "stone_slab2", new SingleRedSandstoneSlabBlock().setStrength(2.0F).setResistance(10.0F).setSound(STONE).setTranslationKey("stoneSlab2"));
        register(
            183,
            "spruce_fence_gate",
            new FenceGateBlock(PlanksBlock.WoodType.SPRUCE).setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("spruceFenceGate")
        );
        register(
            184,
            "birch_fence_gate",
            new FenceGateBlock(PlanksBlock.WoodType.BIRCH).setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("birchFenceGate")
        );
        register(
            185,
            "jungle_fence_gate",
            new FenceGateBlock(PlanksBlock.WoodType.JUNGLE).setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("jungleFenceGate")
        );
        register(
            186,
            "dark_oak_fence_gate",
            new FenceGateBlock(PlanksBlock.WoodType.DARK_OAK).setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("darkOakFenceGate")
        );
        register(
            187,
            "acacia_fence_gate",
            new FenceGateBlock(PlanksBlock.WoodType.ACACIA).setStrength(2.0F).setResistance(5.0F).setSound(WOOD).setTranslationKey("acaciaFenceGate")
        );
        register(
            188,
            "spruce_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.WoodType.SPRUCE.getMaterialColor())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setSound(WOOD)
                .setTranslationKey("spruceFence")
        );
        register(
            189,
            "birch_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.WoodType.BIRCH.getMaterialColor())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setSound(WOOD)
                .setTranslationKey("birchFence")
        );
        register(
            190,
            "jungle_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.WoodType.JUNGLE.getMaterialColor())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setSound(WOOD)
                .setTranslationKey("jungleFence")
        );
        register(
            191,
            "dark_oak_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.WoodType.DARK_OAK.getMaterialColor())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setSound(WOOD)
                .setTranslationKey("darkOakFence")
        );
        register(
            192,
            "acacia_fence",
            new FenceBlock(Material.WOOD, PlanksBlock.WoodType.ACACIA.getMaterialColor())
                .setStrength(2.0F)
                .setResistance(5.0F)
                .setSound(WOOD)
                .setTranslationKey("acaciaFence")
        );
        register(193, "spruce_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("doorSpruce").disableStats());
        register(194, "birch_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("doorBirch").disableStats());
        register(195, "jungle_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("doorJungle").disableStats());
        register(196, "acacia_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("doorAcacia").disableStats());
        register(197, "dark_oak_door", new DoorBlock(Material.WOOD).setStrength(3.0F).setSound(WOOD).setTranslationKey("doorDarkOak").disableStats());
        REGISTRY.validateDefaultKey();

        for (Block block14 : REGISTRY) {
            if (block14.material == Material.AIR) {
                block14.useNeighbourLight = false;
            } else {
                boolean bl = false;
                boolean bl2 = block14 instanceof StairsBlock;
                boolean bl3 = block14 instanceof SlabBlock;
                boolean bl4 = block14 == block7;
                boolean bl5 = block14.translucent;
                boolean bl6 = block14.opacity == 0;
                if (bl2 || bl3 || bl4 || bl5 || bl6) {
                    bl = true;
                }

                block14.useNeighbourLight = bl;
            }
        }

        for (Block block15 : REGISTRY) {
            for (BlockState blockState : block15.getStateManager().getBlockStates()) {
                int i = REGISTRY.getRawId(block15) << 4 | block15.getData(blockState);
                BLOCK_STATES.set(blockState, i);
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
    private static void register(int id, Identifier identifier, Block block) {
        REGISTRY.add(id, identifier, block);
    }

    /**
     * Registers a block to the registry
     * 
     * @param id the block's Id
     * @param name the block's name
     * @param block the block object
     */
    private static void register(int id, String name, Block block) {
        register(id, new Identifier(name), block);
    }

    @Environment(EnvType.CLIENT)
    public enum OffsetType {
        NONE,
        XZ,
        XYZ;
    }

    public static class Sound {
        public final String id;
        public final float volume;
        public final float pitch;

        public Sound(String string, float f, float g) {
            this.id = string;
            this.volume = f;
            this.pitch = g;
        }

        public float getVolume() {
            return this.volume;
        }

        public float getPitch() {
            return this.pitch;
        }

        public String getDigSound() {
            return "dig." + this.id;
        }

        public String getStepSound() {
            return "step." + this.id;
        }

        public String getSound() {
            return this.getDigSound();
        }
    }
}

