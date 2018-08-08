package net.minecraft.block;

import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.sapling.AcaciaTreeGenerator;
import net.minecraft.block.sapling.BirchTreeGenerator;
import net.minecraft.block.sapling.DarkOakTreeGenerator;
import net.minecraft.block.sapling.JungleTreeGenerator;
import net.minecraft.block.sapling.OakTreeGenerator;
import net.minecraft.block.sapling.SpruceTreeGenerator;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.BlockStateImpl;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TooltipFlag;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Block implements ItemLike {
    protected static final Logger LOGGER = LogManager.getLogger();
    public static final Id2ObjectBiMap<BlockState> STATE_REGISTRY = new Id2ObjectBiMap<>();
    private static final Direction[] UPDATE_SHAPE_ORDER = new Direction[]{
        Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP
    };
    protected final int light;
    protected final float miningTime;
    protected final float blastResistance;
    protected final boolean ticksRandomly;
    protected final BlockSounds sounds;
    protected final Material material;
    protected final MapColor mapColor;
    private final float slipperiness;
    protected final StateDefinition<Block, BlockState> stateDefinition;
    private BlockState defaultState;
    protected final boolean hasCollision;
    private final boolean dynamicShape;
    @Nullable
    private String key;
    private static final ThreadLocal<Object2ByteLinkedOpenHashMap<Block.StatePair>> OCCLUSION_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteLinkedOpenHashMap<Block.StatePair> object2ByteLinkedOpenHashMap = new Object2ByteLinkedOpenHashMap<Block.StatePair>(200) {
            @Override
            protected void rehash(int i) {
            }
        };
        object2ByteLinkedOpenHashMap.defaultReturnValue((byte)127);
        return object2ByteLinkedOpenHashMap;
    });

    public static int serialize(@Nullable BlockState blockState) {
        if (blockState == null) {
            return 0;
        }

        int i = STATE_REGISTRY.getId(blockState);
        return i == -1 ? 0 : i;
    }

    public static BlockState deserialize(int i) {
        BlockState blockState = STATE_REGISTRY.get(i);
        return blockState == null ? Blocks.AIR.defaultState() : blockState;
    }

    public static Block byItem(@Nullable Item item) {
        return item instanceof BlockItem ? ((BlockItem)item).getBlock() : Blocks.AIR;
    }

    public static BlockState pushEntitiesUp(BlockState blockState, BlockState blockState2, World world, BlockPos blockPos) {
        VoxelShape voxelShape = VoxelShapes.joinUnoptimized(
                blockState.getCollisionShape(world, blockPos), blockState2.getCollisionShape(world, blockPos), BooleanOp.ONLY_SECOND
            )
            .move(blockPos.getX(), blockPos.getY(), blockPos.getZ());

        for (Entity entity : world.getEntities(null, voxelShape.bounds())) {
            double d = VoxelShapes.calculateMaxOffset(Direction.Axis.Y, entity.getShape().moved(0.0, 1.0, 0.0), Stream.of(voxelShape), -1.0);
            entity.teleport(entity.x, entity.y + 1.0 + d, entity.z);
        }

        return blockState2;
    }

    public static VoxelShape block(double d, double e, double f, double g, double h, double i) {
        return VoxelShapes.block(d / 16.0, e / 16.0, f / 16.0, g / 16.0, h / 16.0, i / 16.0);
    }

    @Deprecated
    public boolean canSpawn(BlockState blockState, Entity entity) {
        return true;
    }

    @Deprecated
    public boolean isAir(BlockState blockState) {
        return false;
    }

    @Deprecated
    public int getLight(BlockState blockState) {
        return this.light;
    }

    @Deprecated
    public Material getMaterial(BlockState blockState) {
        return this.material;
    }

    @Deprecated
    public MapColor getMapColor(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.mapColor;
    }

    @Deprecated
    public void updateNeighborShapes(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, int i) {
        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (Direction direction : UPDATE_SHAPE_ORDER) {
                pooledMutable.set(blockPos).move(direction);
                BlockState blockState2 = worldAccess.getBlockState(pooledMutable);
                BlockState blockState3 = blockState2.updateShape(direction.getOpposite(), blockState, worldAccess, pooledMutable, blockPos);
                updateOrBreak(blockState2, blockState3, worldAccess, pooledMutable, i);
            }
        }
    }

    public boolean is(Tag<Block> tag) {
        return tag.contains(this);
    }

    public static BlockState updateFromNeighborShapes(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
        BlockState blockState2 = blockState;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (Direction direction : UPDATE_SHAPE_ORDER) {
            mutable.set(blockPos).move(direction);
            blockState2 = blockState2.updateShape(direction, worldAccess.getBlockState(mutable), worldAccess, blockPos, mutable);
        }

        return blockState2;
    }

    public static void updateOrBreak(BlockState blockState, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, int i) {
        if (blockState2 != blockState) {
            if (blockState2.isAir()) {
                if (!worldAccess.isClient()) {
                    worldAccess.breakBlock(blockPos, (i & 32) == 0);
                }
            } else {
                worldAccess.setBlockState(blockPos, blockState2, i & -33);
            }
        }
    }

    @Deprecated
    public void updateIndirectNeighborShapes(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, int i) {
    }

    @Deprecated
    public BlockState updateShape(
        BlockState blockState, Direction direction, BlockState blockState2, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2
    ) {
        return blockState;
    }

    @Deprecated
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState;
    }

    @Deprecated
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState;
    }

    public Block(Block.Properties properties) {
        StateDefinition.Builder<Block, BlockState> builder = new StateDefinition.Builder<>(this);
        this.buildStateDefinition(builder);
        this.stateDefinition = builder.build(BlockStateImpl::new);
        this.setDefaultState(this.stateDefinition.any());
        this.material = properties.material;
        this.mapColor = properties.color;
        this.hasCollision = properties.hasCollision;
        this.sounds = properties.sounds;
        this.light = properties.lightLevel;
        this.blastResistance = properties.blastResistance;
        this.miningTime = properties.miningTime;
        this.ticksRandomly = properties.ticksRandomly;
        this.slipperiness = properties.slipperiness;
        this.dynamicShape = properties.dynamicShape;
    }

    protected static boolean isExceptionForPlacement(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof LeavesBlock
            || block.is(BlockTags.TRAPDOORS)
            || block instanceof StainedGlassBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.SEA_LANTERN
            || block == Blocks.CONDUIT;
    }

    public static boolean isExceptionForAttachment(Block block) {
        return isExceptionForPlacement(block) || block == Blocks.PISTON || block == Blocks.STICKY_PISTON || block == Blocks.PISTON_HEAD;
    }

    @Deprecated
    public boolean blocksAmbientLight(BlockState blockState) {
        return blockState.getMaterial().blocksMovement() && blockState.isCube();
    }

    @Deprecated
    public boolean isSolid(BlockState blockState) {
        return blockState.getMaterial().isSolidBlocking() && blockState.isCube() && !blockState.isSignalSource();
    }

    @Deprecated
    public boolean isViewBlocking(BlockState blockState) {
        return this.material.blocksMovement() && blockState.isCube();
    }

    @Deprecated
    public boolean isCube(BlockState blockState) {
        return true;
    }

    @Deprecated
    public boolean isFullBlock(BlockState blockState) {
        return blockState.getMaterial().isSolidBlocking() && blockState.isCube();
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return false;
    }

    @Deprecated
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        switch (entityNavigationType) {
            case LAND:
                return !isShapeFullBlock(this.getCollisionShape(blockState, blockView, blockPos));
            case WATER:
                return blockView.getFluidState(blockPos).is(FluidTags.WATER);
            case AIR:
                return !isShapeFullBlock(this.getCollisionShape(blockState, blockView, blockPos));
            default:
                return false;
        }
    }

    @Deprecated
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Deprecated
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        return this.material.isReplaceable() && blockPlaceContext.getItem().getItem() != this.asItem();
    }

    @Deprecated
    public float getMiningTime(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.miningTime;
    }

    public boolean ticksRandomly(BlockState blockState) {
        return this.ticksRandomly;
    }

    public boolean hasBlockEntity() {
        return this instanceof BlockEntityProvider;
    }

    @Deprecated
    public boolean needsPostProcessing(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Deprecated
    public boolean hasAmbientOcclusion(BlockState blockState) {
        return this.hasCollision && blockState.getBlock().getRenderLayer() == BlockLayer.SOLID;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public int getLightColor(BlockState blockState, BlockLightView blockLightView, BlockPos blockPos) {
        int i = blockLightView.getLightColor(blockPos, blockState.getLight());
        if (i == 0 && blockState.getBlock() instanceof SlabBlock) {
            blockPos = blockPos.down();
            blockState = blockLightView.getBlockState(blockPos);
            return blockLightView.getLightColor(blockPos, blockState.getLight());
        } else {
            return i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean shouldRender(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = blockView.getBlockState(blockPos2);
        if (blockState.shouldNotRender(blockState2, direction)) {
            return false;
        }

        if (blockState2.hasAmbientOcclusion()) {
            Block.StatePair statePair = new Block.StatePair(blockState, blockState2, direction);
            Object2ByteLinkedOpenHashMap<Block.StatePair> object2ByteLinkedOpenHashMap = OCCLUSION_CACHE.get();
            byte b = object2ByteLinkedOpenHashMap.getAndMoveToFirst(statePair);
            if (b != 127) {
                return b != 0;
            }

            VoxelShape voxelShape = blockState.getOcclusionShape(blockView, blockPos);
            VoxelShape voxelShape2 = blockState2.getOcclusionShape(blockView, blockPos2);
            boolean bl = !VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
            if (object2ByteLinkedOpenHashMap.size() == 200) {
                object2ByteLinkedOpenHashMap.removeLastByte();
            }

            object2ByteLinkedOpenHashMap.putAndMoveToFirst(statePair, (byte)(bl ? 1 : 0));
            return bl;
        } else {
            return true;
        }
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean shouldNotRender(BlockState blockState, BlockState blockState2, Direction direction) {
        return false;
    }

    @Deprecated
    public FaceShape getFaceShape(BlockView blockView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.SOLID;
    }

    @Deprecated
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.block();
    }

    @Deprecated
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.hasCollision ? blockState.getShape(blockView, blockPos) : VoxelShapes.empty();
    }

    @Deprecated
    public VoxelShape getOcclusionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.getShape(blockView, blockPos);
    }

    @Deprecated
    public VoxelShape getInteractionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    public static boolean isFaceFull(VoxelShape voxelShape, Direction direction) {
        VoxelShape voxelShape2 = voxelShape.getFaceShape(direction);
        return isShapeFullBlock(voxelShape2);
    }

    public static boolean isShapeFullBlock(VoxelShape voxelShape) {
        return !VoxelShapes.overlap(VoxelShapes.block(), voxelShape, BooleanOp.ONLY_FIRST);
    }

    @Deprecated
    public final boolean isSolidRender(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        boolean bl = blockState.hasAmbientOcclusion();
        VoxelShape voxelShape = bl ? blockState.getOcclusionShape(blockView, blockPos) : VoxelShapes.empty();
        return isShapeFullBlock(voxelShape);
    }

    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !isShapeFullBlock(blockState.getShape(blockView, blockPos)) && blockState.getFluidState().isEmpty();
    }

    @Deprecated
    public int getOpacity(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        if (blockState.isSolidRender(blockView, blockPos)) {
            return blockView.getMaxLight();
        } else {
            return blockState.propagateSkylight(blockView, blockPos) ? 0 : 1;
        }
    }

    @Deprecated
    public final boolean usesNeighborLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !blockState.isSolidRender(blockView, blockPos) && blockState.getOpacity(blockView, blockPos) == blockView.getMaxLight();
    }

    public boolean canRayTrace(BlockState blockState) {
        return this.canRayTrace();
    }

    public boolean canRayTrace() {
        return true;
    }

    @Deprecated
    public void randomTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        this.tick(blockState, world, blockPos, random);
    }

    @Deprecated
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    public void onBroken(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Deprecated
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
    }

    public int getTickRate(WorldView worldView) {
        return 10;
    }

    @Deprecated
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
    }

    @Deprecated
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
    }

    public int getBaseDropCount(BlockState blockState, Random random) {
        return 1;
    }

    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return this;
    }

    @Deprecated
    public float getMiningSpeed(BlockState blockState, PlayerEntity playerEntity, BlockView blockView, BlockPos blockPos) {
        float f = blockState.getMiningSpeed(blockView, blockPos);
        if (f == -1.0F) {
            return 0.0F;
        }

        int i = playerEntity.canMineBlock(blockState) ? 30 : 100;
        return playerEntity.getMiningSpeed(blockState) / f / i;
    }

    @Deprecated
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        if (!world.isClient) {
            int j = this.getDropCount(blockState, i, world, blockPos, world.random);

            for (int k = 0; k < j; k++) {
                if (!(f < 1.0F) || !(world.random.nextFloat() > f)) {
                    Item item = this.getDropItem(blockState, world, blockPos, i).asItem();
                    if (item != Items.AIR) {
                        dropItem(world, blockPos, new ItemStack(item));
                    }
                }
            }
        }
    }

    public static void dropItem(World world, BlockPos blockPos, ItemStack itemStack) {
        if (!world.isClient && !itemStack.isEmpty() && world.getGameRules().getBoolean("doTileDrops")) {
            float f = 0.5F;
            double d = world.random.nextFloat() * 0.5F + 0.25;
            double e = world.random.nextFloat() * 0.5F + 0.25;
            double g = world.random.nextFloat() * 0.5F + 0.25;
            ItemEntity itemEntity = new ItemEntity(world, blockPos.getX() + d, blockPos.getY() + e, blockPos.getZ() + g, itemStack);
            itemEntity.setDefaultPickUpDelay();
            world.addEntity(itemEntity);
        }
    }

    protected void dropXp(World world, BlockPos blockPos, int i) {
        if (!world.isClient && world.getGameRules().getBoolean("doTileDrops")) {
            while (i > 0) {
                int j = ExperienceOrbEntity.roundSize(i);
                i -= j;
                world.addEntity(new ExperienceOrbEntity(world, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, j));
            }
        }
    }

    public float getBlastResistance() {
        return this.blastResistance;
    }

    @Nullable
    public static HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        HitResult hitResult = blockState.getShape(world, blockPos).raycast(vec3d, vec3d2, blockPos);
        if (hitResult != null) {
            HitResult hitResult2 = blockState.getInteractionShape(world, blockPos).raycast(vec3d, vec3d2, blockPos);
            if (hitResult2 != null
                && hitResult2.facePos.subtract(vec3d).squaredDistanceToOrigin() < hitResult.facePos.subtract(vec3d).squaredDistanceToOrigin()) {
                hitResult.face = hitResult2.face;
            }
        }

        return hitResult;
    }

    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
    }

    public BlockLayer getRenderLayer() {
        return BlockLayer.SOLID;
    }

    @Deprecated
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return true;
    }

    @Deprecated
    public boolean use(
        BlockState blockState,
        World world,
        BlockPos blockPos,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return false;
    }

    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
    }

    @Nullable
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState();
    }

    @Deprecated
    public void startMining(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
    }

    @Deprecated
    public int getSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return 0;
    }

    @Deprecated
    public boolean isSignalSource(BlockState blockState) {
        return false;
    }

    @Deprecated
    public void onEntityCollision(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
    }

    @Deprecated
    public int getDirectSignal(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return 0;
    }

    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        playerEntity.incrementStat(Stats.MINED.get(this));
        playerEntity.addFatigue(0.005F);
        if (this.hasSilkTouchDrops() && EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, itemStack) > 0) {
            ItemStack itemStack2 = this.getSilkTouchDrop(blockState);
            dropItem(world, blockPos, itemStack2);
        } else {
            int i = EnchantmentHelper.getLevel(Enchantments.FORTUNE, itemStack);
            blockState.dropItems(world, blockPos, i);
        }
    }

    protected boolean hasSilkTouchDrops() {
        return this.defaultState().isCube() && !this.hasBlockEntity();
    }

    protected ItemStack getSilkTouchDrop(BlockState blockState) {
        return new ItemStack(this);
    }

    public int getDropCount(BlockState blockState, int i, World world, BlockPos blockPos, Random random) {
        return this.getBaseDropCount(blockState, random);
    }

    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
    }

    public boolean canRespawnIn() {
        return !this.material.isSolid() && !this.material.isLiquid();
    }

    public String getTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("block", Registry.BLOCK.getKey(this));
        }

        return this.key;
    }

    @Environment(EnvType.CLIENT)
    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
    }

    @Deprecated
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        return false;
    }

    @Deprecated
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return this.material.getPistonMoveBehavior();
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel(BlockState blockState) {
        return blockState.blocksAmbientLight() ? 0.2F : 1.0F;
    }

    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        entity.takeFallDamage(f, 1.0F);
    }

    public void beforeCollision(BlockView blockView, Entity entity) {
        entity.velocityY = 0.0;
    }

    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this);
    }

    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(this));
    }

    @Deprecated
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.defaultState();
    }

    public float getSlipperiness() {
        return this.slipperiness;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public long getSeed(BlockState blockState, BlockPos blockPos) {
        return MathHelper.hashCode(blockPos);
    }

    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        world.doEvent(playerEntity, 2001, blockPos, serialize(blockState));
    }

    public void randomPrecipitationTick(World world, BlockPos blockPos) {
    }

    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return true;
    }

    @Deprecated
    public boolean isAnalogSignalSource(BlockState blockState) {
        return false;
    }

    @Deprecated
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return 0;
    }

    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    }

    public StateDefinition<Block, BlockState> stateDefinition() {
        return this.stateDefinition;
    }

    protected final void setDefaultState(BlockState blockState) {
        this.defaultState = blockState;
    }

    public final BlockState defaultState() {
        return this.defaultState;
    }

    public Block.OffsetType getOffsetType() {
        return Block.OffsetType.NONE;
    }

    @Deprecated
    public Vec3d getOffset(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        Block.OffsetType offsetType = this.getOffsetType();
        if (offsetType == Block.OffsetType.NONE) {
            return Vec3d.ZERO;
        }

        long l = MathHelper.hashCode(blockPos.getX(), 0, blockPos.getZ());
        return new Vec3d(
            ((float)(l & 15L) / 15.0F - 0.5) * 0.5,
            offsetType == Block.OffsetType.XYZ ? ((float)(l >> 4 & 15L) / 15.0F - 1.0) * 0.2 : 0.0,
            ((float)(l >> 8 & 15L) / 15.0F - 0.5) * 0.5
        );
    }

    public BlockSounds getSounds() {
        return this.sounds;
    }

    @Override
    public Item asItem() {
        return Item.byBlock(this);
    }

    public boolean hasDynamicShape() {
        return this.dynamicShape;
    }

    @Override
    public String toString() {
        return "Block{" + Registry.BLOCK.getKey(this) + "}";
    }

    public static boolean isStone(Block block) {
        return block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.DIORITE || block == Blocks.ANDESITE;
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable BlockView blockView, List<Text> list, TooltipFlag tooltipFlag) {
    }

    public static boolean isDirt(Block block) {
        return block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL;
    }

    public static void init() {
        Block block = new AirBlock(Block.Properties.of(Material.AIR).noCollision());
        register(Registry.BLOCK.getDefaultKey(), block);
        Block block2 = new StoneBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(1.5F, 6.0F));
        register("stone", block2);
        register("granite", new Block(Block.Properties.of(Material.STONE, MapColor.DIRT).strength(1.5F, 6.0F)));
        register("polished_granite", new Block(Block.Properties.of(Material.STONE, MapColor.DIRT).strength(1.5F, 6.0F)));
        register("diorite", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(1.5F, 6.0F)));
        register("polished_diorite", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(1.5F, 6.0F)));
        register("andesite", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(1.5F, 6.0F)));
        register("polished_andesite", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(1.5F, 6.0F)));
        register("grass_block", new GrassBlock(Block.Properties.of(Material.GRASS).ticksRandomly().strength(0.6F).sounds(BlockSounds.GRASS)));
        register("dirt", new Block(Block.Properties.of(Material.DIRT, MapColor.DIRT).strength(0.5F).sounds(BlockSounds.GRAVEL)));
        register("coarse_dirt", new Block(Block.Properties.of(Material.DIRT, MapColor.DIRT).strength(0.5F).sounds(BlockSounds.GRAVEL)));
        register("podzol", new PodzolBlock(Block.Properties.of(Material.DIRT, MapColor.SPRUCE).strength(0.5F).sounds(BlockSounds.GRAVEL)));
        Block block3 = new Block(Block.Properties.of(Material.STONE).strength(2.0F, 6.0F));
        register("cobblestone", block3);
        Block block4 = new Block(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD));
        Block block5 = new Block(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD));
        Block block6 = new Block(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD));
        Block block7 = new Block(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD));
        Block block8 = new Block(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD));
        Block block9 = new Block(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD));
        register("oak_planks", block4);
        register("spruce_planks", block5);
        register("birch_planks", block6);
        register("jungle_planks", block7);
        register("acacia_planks", block8);
        register("dark_oak_planks", block9);
        Block block10 = new SaplingBlock(
            new OakTreeGenerator(), Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)
        );
        Block block11 = new SaplingBlock(
            new SpruceTreeGenerator(), Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)
        );
        Block block12 = new SaplingBlock(
            new BirchTreeGenerator(), Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)
        );
        Block block13 = new SaplingBlock(
            new JungleTreeGenerator(), Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)
        );
        Block block14 = new SaplingBlock(
            new AcaciaTreeGenerator(), Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)
        );
        Block block15 = new SaplingBlock(
            new DarkOakTreeGenerator(), Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)
        );
        register("oak_sapling", block10);
        register("spruce_sapling", block11);
        register("birch_sapling", block12);
        register("jungle_sapling", block13);
        register("acacia_sapling", block14);
        register("dark_oak_sapling", block15);
        register("bedrock", new BedrockBlock(Block.Properties.of(Material.STONE).strength(-1.0F, 3600000.0F)));
        register("water", new LiquidBlock(Fluids.WATER, Block.Properties.of(Material.WATER).noCollision().strength(100.0F).dynamicShape()));
        register(
            "lava",
            new LiquidBlock(Fluids.LAVA, Block.Properties.of(Material.LAVA).noCollision().ticksRandomly().strength(100.0F).lightLevel(15).dynamicShape())
        );
        register("sand", new SandBlock(14406560, Block.Properties.of(Material.SAND, MapColor.SAND).strength(0.5F).sounds(BlockSounds.SAND)));
        register("red_sand", new SandBlock(11098145, Block.Properties.of(Material.SAND, MapColor.ORANGE).strength(0.5F).sounds(BlockSounds.SAND)));
        register("gravel", new GravelBlock(Block.Properties.of(Material.SAND, MapColor.STONE).strength(0.6F).sounds(BlockSounds.GRAVEL)));
        register("gold_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F)));
        register("iron_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F)));
        register("coal_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F)));
        register("oak_log", new AbstractLogBlock(MapColor.WOOD, Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD)));
        register(
            "spruce_log", new AbstractLogBlock(MapColor.SPRUCE, Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register("birch_log", new AbstractLogBlock(MapColor.SAND, Block.Properties.of(Material.WOOD, MapColor.QUARTZ).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("jungle_log", new AbstractLogBlock(MapColor.DIRT, Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD)));
        register(
            "acacia_log", new AbstractLogBlock(MapColor.ORANGE, Block.Properties.of(Material.WOOD, MapColor.STONE).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "dark_oak_log", new AbstractLogBlock(MapColor.BROWN, Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "stripped_spruce_log",
            new AbstractLogBlock(MapColor.SPRUCE, Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "stripped_birch_log",
            new AbstractLogBlock(MapColor.SAND, Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "stripped_jungle_log",
            new AbstractLogBlock(MapColor.DIRT, Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "stripped_acacia_log",
            new AbstractLogBlock(MapColor.ORANGE, Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "stripped_dark_oak_log",
            new AbstractLogBlock(MapColor.BROWN, Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "stripped_oak_log", new AbstractLogBlock(MapColor.WOOD, Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F).sounds(BlockSounds.WOOD))
        );
        register("oak_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("spruce_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("birch_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("jungle_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("acacia_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("dark_oak_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("stripped_oak_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("stripped_spruce_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("stripped_birch_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("stripped_jungle_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("stripped_acacia_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("stripped_dark_oak_wood", new AxisBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F).sounds(BlockSounds.WOOD)));
        register("oak_leaves", new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS)));
        register("spruce_leaves", new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS)));
        register("birch_leaves", new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS)));
        register("jungle_leaves", new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS)));
        register("acacia_leaves", new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS)));
        register("dark_oak_leaves", new LeavesBlock(Block.Properties.of(Material.LEAVES).strength(0.2F).ticksRandomly().sounds(BlockSounds.GRASS)));
        register("sponge", new SpongeBlock(Block.Properties.of(Material.SPONGE).strength(0.6F).sounds(BlockSounds.GRASS)));
        register("wet_sponge", new WetSpongeBlock(Block.Properties.of(Material.SPONGE).strength(0.6F).sounds(BlockSounds.GRASS)));
        register("glass", new GlassBlock(Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS)));
        register("lapis_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F)));
        register("lapis_block", new Block(Block.Properties.of(Material.IRON, MapColor.LAPIS).strength(3.0F, 3.0F)));
        register("dispenser", new DispenserBlock(Block.Properties.of(Material.STONE).strength(3.5F)));
        Block block16 = new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F));
        register("sandstone", block16);
        register("chiseled_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F)));
        register("cut_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F)));
        register("note_block", new NoteBlock(Block.Properties.of(Material.WOOD).sounds(BlockSounds.WOOD).strength(0.8F)));
        register("white_bed", new BedBlock(DyeColor.WHITE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("orange_bed", new BedBlock(DyeColor.ORANGE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("magenta_bed", new BedBlock(DyeColor.MAGENTA, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("light_blue_bed", new BedBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("yellow_bed", new BedBlock(DyeColor.YELLOW, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("lime_bed", new BedBlock(DyeColor.LIME, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("pink_bed", new BedBlock(DyeColor.PINK, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("gray_bed", new BedBlock(DyeColor.GRAY, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("light_gray_bed", new BedBlock(DyeColor.SILVER, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("cyan_bed", new BedBlock(DyeColor.CYAN, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("purple_bed", new BedBlock(DyeColor.PURPLE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("blue_bed", new BedBlock(DyeColor.BLUE, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("brown_bed", new BedBlock(DyeColor.BROWN, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("green_bed", new BedBlock(DyeColor.GREEN, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("red_bed", new BedBlock(DyeColor.RED, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("black_bed", new BedBlock(DyeColor.BLACK, Block.Properties.of(Material.WOOL).sounds(BlockSounds.WOOD).strength(0.2F)));
        register("powered_rail", new PoweredRailBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL)));
        register("detector_rail", new DetectorRailBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL)));
        register("sticky_piston", new PistonBaseBlock(true, Block.Properties.of(Material.PISTON).strength(0.5F)));
        register("cobweb", new CobwebBlock(Block.Properties.of(Material.COBWEB).noCollision().strength(4.0F)));
        Block block17 = new TallPlantBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block18 = new TallPlantBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block19 = new DeadBushBlock(Block.Properties.of(Material.REPLACEABLE_PLANT, MapColor.WOOD).noCollision().instabreak().sounds(BlockSounds.GRASS));
        register("grass", block17);
        register("fern", block18);
        register("dead_bush", block19);
        Block block20 = new SeaGrassBlock(Block.Properties.of(Material.REPLACEABLE_WATER_PLANT).noCollision().instabreak().sounds(BlockSounds.WET_GRASS));
        register("seagrass", block20);
        register(
            "tall_seagrass",
            new TallSeaGrassBlock(block20, Block.Properties.of(Material.REPLACEABLE_WATER_PLANT).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register("piston", new PistonBaseBlock(false, Block.Properties.of(Material.PISTON).strength(0.5F)));
        register("piston_head", new PistonHeadBlock(Block.Properties.of(Material.PISTON).strength(0.5F)));
        register("white_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.WHITE).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("orange_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.ORANGE).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("magenta_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.MAGENTA).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("light_blue_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.LIGHT_BLUE).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("yellow_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.YELLOW).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("lime_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.LIME).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("pink_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.PINK).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("gray_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.GRAY).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("light_gray_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.LIGHT_GRAY).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("cyan_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.CYAN).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("purple_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.PURPLE).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("blue_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.BLUE).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("brown_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.BROWN).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("green_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.GREEN).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("red_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.RED).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("black_wool", new Block(Block.Properties.of(Material.WOOL, MapColor.BLACK).strength(0.8F).sounds(BlockSounds.CLOTH)));
        register("moving_piston", new MovingBlock(Block.Properties.of(Material.PISTON).strength(-1.0F).dynamicShape()));
        Block block21 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block22 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block23 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block24 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block25 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block26 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block27 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block28 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block29 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        Block block30 = new FlowerBlock(Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS));
        register("dandelion", block21);
        register("poppy", block22);
        register("blue_orchid", block23);
        register("allium", block24);
        register("azure_bluet", block25);
        register("red_tulip", block26);
        register("orange_tulip", block27);
        register("white_tulip", block28);
        register("pink_tulip", block29);
        register("oxeye_daisy", block30);
        Block block31 = new MushroomPlantBlock(
            Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS).lightLevel(1)
        );
        Block block32 = new MushroomPlantBlock(Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS));
        register("brown_mushroom", block31);
        register("red_mushroom", block32);
        register("gold_block", new Block(Block.Properties.of(Material.IRON, MapColor.GOLD).strength(3.0F, 6.0F).sounds(BlockSounds.METAL)));
        register("iron_block", new Block(Block.Properties.of(Material.IRON, MapColor.IRON).strength(5.0F, 6.0F).sounds(BlockSounds.METAL)));
        Block block33 = new Block(Block.Properties.of(Material.STONE, MapColor.RED).strength(2.0F, 6.0F));
        register("bricks", block33);
        register("tnt", new TntBlock(Block.Properties.of(Material.TNT).instabreak().sounds(BlockSounds.GRASS)));
        register("bookshelf", new BookshelfBlock(Block.Properties.of(Material.WOOD).strength(1.5F).sounds(BlockSounds.WOOD)));
        register("mossy_cobblestone", new Block(Block.Properties.of(Material.STONE).strength(2.0F, 6.0F)));
        register("obsidian", new Block(Block.Properties.of(Material.STONE, MapColor.BLACK).strength(50.0F, 1200.0F)));
        register("torch", new TorchBlock(Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(14).sounds(BlockSounds.WOOD)));
        register("wall_torch", new WallTorchBlock(Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(14).sounds(BlockSounds.WOOD)));
        register(
            "fire",
            new FireBlock(Block.Properties.of(Material.FIRE, MapColor.LAVA).noCollision().ticksRandomly().instabreak().lightLevel(15).sounds(BlockSounds.CLOTH))
        );
        register("spawner", new MobSpawnerBlock(Block.Properties.of(Material.STONE).strength(5.0F).sounds(BlockSounds.METAL)));
        register("oak_stairs", new StairsBlock(block4.defaultState(), Block.Properties.copy(block4)));
        register("chest", new ChestBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD)));
        register("redstone_wire", new RedstoneWireBlock(Block.Properties.of(Material.DECORATION).noCollision().instabreak()));
        register("diamond_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F)));
        register("diamond_block", new Block(Block.Properties.of(Material.IRON, MapColor.DIAMOND).strength(5.0F, 6.0F).sounds(BlockSounds.METAL)));
        register("crafting_table", new CraftingTableBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD)));
        register("wheat", new WheatBlock(Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)));
        Block block34 = new FarmlandBlock(Block.Properties.of(Material.DIRT).ticksRandomly().strength(0.6F).sounds(BlockSounds.GRAVEL));
        register("farmland", block34);
        register("furnace", new FurnaceBlock(Block.Properties.of(Material.STONE).strength(3.5F).lightLevel(13)));
        register("sign", new StandingSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD)));
        register("oak_door", new DoorBlock(Block.Properties.of(Material.WOOD, block4.mapColor).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("ladder", new LadderBlock(Block.Properties.of(Material.DECORATION).strength(0.4F).sounds(BlockSounds.LADDER)));
        register("rail", new RailBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL)));
        register("cobblestone_stairs", new StairsBlock(block3.defaultState(), Block.Properties.copy(block3)));
        register("wall_sign", new WallSignBlock(Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD)));
        register("lever", new LeverBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register(
            "stone_pressure_plate",
            new PressurePlateBlock(PressurePlateBlock.ActivationRule.MOBS, Block.Properties.of(Material.STONE).noCollision().strength(0.5F))
        );
        register("iron_door", new DoorBlock(Block.Properties.of(Material.IRON, MapColor.IRON).strength(5.0F).sounds(BlockSounds.METAL)));
        register(
            "oak_pressure_plate",
            new PressurePlateBlock(
                PressurePlateBlock.ActivationRule.EVERYTHING,
                Block.Properties.of(Material.WOOD, block4.mapColor).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)
            )
        );
        register(
            "spruce_pressure_plate",
            new PressurePlateBlock(
                PressurePlateBlock.ActivationRule.EVERYTHING,
                Block.Properties.of(Material.WOOD, block5.mapColor).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)
            )
        );
        register(
            "birch_pressure_plate",
            new PressurePlateBlock(
                PressurePlateBlock.ActivationRule.EVERYTHING,
                Block.Properties.of(Material.WOOD, block6.mapColor).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)
            )
        );
        register(
            "jungle_pressure_plate",
            new PressurePlateBlock(
                PressurePlateBlock.ActivationRule.EVERYTHING,
                Block.Properties.of(Material.WOOD, block7.mapColor).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)
            )
        );
        register(
            "acacia_pressure_plate",
            new PressurePlateBlock(
                PressurePlateBlock.ActivationRule.EVERYTHING,
                Block.Properties.of(Material.WOOD, block8.mapColor).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)
            )
        );
        register(
            "dark_oak_pressure_plate",
            new PressurePlateBlock(
                PressurePlateBlock.ActivationRule.EVERYTHING,
                Block.Properties.of(Material.WOOD, block9.mapColor).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)
            )
        );
        register("redstone_ore", new RedstoneOreBlock(Block.Properties.of(Material.STONE).ticksRandomly().lightLevel(9).strength(3.0F, 3.0F)));
        register(
            "redstone_torch",
            new RedstoneTorchBlock(Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(7).sounds(BlockSounds.WOOD))
        );
        register(
            "redstone_wall_torch",
            new RedstoneWallTorchBlock(Block.Properties.of(Material.DECORATION).noCollision().instabreak().lightLevel(7).sounds(BlockSounds.WOOD))
        );
        register("stone_button", new StoneButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F)));
        register("snow", new SnowLayerBlock(Block.Properties.of(Material.SNOW_LAYER).ticksRandomly().strength(0.1F).sounds(BlockSounds.SNOW)));
        register("ice", new IceBlock(Block.Properties.of(Material.ICE).slipperiness(0.98F).ticksRandomly().strength(0.5F).sounds(BlockSounds.GLASS)));
        register("snow_block", new SnowBlock(Block.Properties.of(Material.SNOW).ticksRandomly().strength(0.2F).sounds(BlockSounds.SNOW)));
        Block block35 = new CactusBlock(Block.Properties.of(Material.CACTUS).ticksRandomly().strength(0.4F).sounds(BlockSounds.CLOTH));
        register("cactus", block35);
        register("clay", new ClayBlock(Block.Properties.of(Material.CLAY).strength(0.6F).sounds(BlockSounds.GRAVEL)));
        register("sugar_cane", new SugarCaneBlock(Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)));
        register("jukebox", new JukeboxBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F, 6.0F)));
        register("oak_fence", new FenceBlock(Block.Properties.of(Material.WOOD, block4.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        GrowableBlock growableBlock = new PumpkinBlock(Block.Properties.of(Material.PUMPKIN, MapColor.ORANGE).strength(1.0F).sounds(BlockSounds.WOOD));
        register("pumpkin", growableBlock);
        register("netherrack", new Block(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(0.4F)));
        register("soul_sand", new SoulSandBlock(Block.Properties.of(Material.SAND, MapColor.BROWN).ticksRandomly().strength(0.5F).sounds(BlockSounds.SAND)));
        register("glowstone", new GlowstoneBlock(Block.Properties.of(Material.GLASS, MapColor.SAND).strength(0.3F).sounds(BlockSounds.GLASS).lightLevel(15)));
        register(
            "nether_portal",
            new PortalBlock(Block.Properties.of(Material.PORTAL).noCollision().ticksRandomly().strength(-1.0F).sounds(BlockSounds.GLASS).lightLevel(11))
        );
        register("carved_pumpkin", new CarvedPumpkinBlock(Block.Properties.of(Material.PUMPKIN, MapColor.ORANGE).strength(1.0F).sounds(BlockSounds.WOOD)));
        register(
            "jack_o_lantern",
            new CarvedPumpkinBlock(Block.Properties.of(Material.PUMPKIN, MapColor.ORANGE).strength(1.0F).sounds(BlockSounds.WOOD).lightLevel(15))
        );
        register("cake", new CakeBlock(Block.Properties.of(Material.CAKE).strength(0.5F).sounds(BlockSounds.CLOTH)));
        register("repeater", new RepeaterBlock(Block.Properties.of(Material.DECORATION).instabreak().sounds(BlockSounds.WOOD)));
        register(
            "white_stained_glass",
            new StainedGlassBlock(DyeColor.WHITE, Block.Properties.of(Material.GLASS, DyeColor.WHITE).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "orange_stained_glass",
            new StainedGlassBlock(DyeColor.ORANGE, Block.Properties.of(Material.GLASS, DyeColor.ORANGE).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "magenta_stained_glass",
            new StainedGlassBlock(DyeColor.MAGENTA, Block.Properties.of(Material.GLASS, DyeColor.MAGENTA).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "light_blue_stained_glass",
            new StainedGlassBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.GLASS, DyeColor.LIGHT_BLUE).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "yellow_stained_glass",
            new StainedGlassBlock(DyeColor.YELLOW, Block.Properties.of(Material.GLASS, DyeColor.YELLOW).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "lime_stained_glass",
            new StainedGlassBlock(DyeColor.LIME, Block.Properties.of(Material.GLASS, DyeColor.LIME).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "pink_stained_glass",
            new StainedGlassBlock(DyeColor.PINK, Block.Properties.of(Material.GLASS, DyeColor.PINK).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "gray_stained_glass",
            new StainedGlassBlock(DyeColor.GRAY, Block.Properties.of(Material.GLASS, DyeColor.GRAY).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "light_gray_stained_glass",
            new StainedGlassBlock(DyeColor.SILVER, Block.Properties.of(Material.GLASS, DyeColor.SILVER).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "cyan_stained_glass",
            new StainedGlassBlock(DyeColor.CYAN, Block.Properties.of(Material.GLASS, DyeColor.CYAN).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "purple_stained_glass",
            new StainedGlassBlock(DyeColor.PURPLE, Block.Properties.of(Material.GLASS, DyeColor.PURPLE).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "blue_stained_glass",
            new StainedGlassBlock(DyeColor.BLUE, Block.Properties.of(Material.GLASS, DyeColor.BLUE).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "brown_stained_glass",
            new StainedGlassBlock(DyeColor.BROWN, Block.Properties.of(Material.GLASS, DyeColor.BROWN).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "green_stained_glass",
            new StainedGlassBlock(DyeColor.GREEN, Block.Properties.of(Material.GLASS, DyeColor.GREEN).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "red_stained_glass",
            new StainedGlassBlock(DyeColor.RED, Block.Properties.of(Material.GLASS, DyeColor.RED).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "black_stained_glass",
            new StainedGlassBlock(DyeColor.BLACK, Block.Properties.of(Material.GLASS, DyeColor.BLACK).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register("oak_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("spruce_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("birch_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("jungle_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("acacia_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("dark_oak_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(3.0F).sounds(BlockSounds.WOOD)));
        Block block36 = new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F));
        Block block37 = new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F));
        Block block38 = new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F));
        Block block39 = new Block(Block.Properties.of(Material.STONE).strength(1.5F, 6.0F));
        register("infested_stone", new InfestedBlock(block2, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F)));
        register("infested_cobblestone", new InfestedBlock(block3, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F)));
        register("infested_stone_bricks", new InfestedBlock(block36, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F)));
        register("infested_mossy_stone_bricks", new InfestedBlock(block37, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F)));
        register("infested_cracked_stone_bricks", new InfestedBlock(block38, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F)));
        register("infested_chiseled_stone_bricks", new InfestedBlock(block39, Block.Properties.of(Material.CLAY).strength(0.0F, 0.75F)));
        register("stone_bricks", block36);
        register("mossy_stone_bricks", block37);
        register("cracked_stone_bricks", block38);
        register("chiseled_stone_bricks", block39);
        Block block40 = new MushroomBlock(block31, Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(0.2F).sounds(BlockSounds.WOOD));
        register("brown_mushroom_block", block40);
        Block block41 = new MushroomBlock(block32, Block.Properties.of(Material.WOOD, MapColor.RED).strength(0.2F).sounds(BlockSounds.WOOD));
        register("red_mushroom_block", block41);
        register(
            "mushroom_stem", new MushroomBlock(null, Block.Properties.of(Material.WOOD, MapColor.WHITE_TERRACOTTA).strength(0.2F).sounds(BlockSounds.WOOD))
        );
        register("iron_bars", new IronBarsBlock(Block.Properties.of(Material.IRON, MapColor.AIR).strength(5.0F, 6.0F).sounds(BlockSounds.METAL)));
        register("glass_pane", new GlassPaneBlock(Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS)));
        GrowableBlock growableBlock2 = new MelonBlock(Block.Properties.of(Material.PUMPKIN, MapColor.LIME).strength(1.0F).sounds(BlockSounds.WOOD));
        register("melon", growableBlock2);
        register(
            "attached_pumpkin_stem",
            new AttachedPlantStem(growableBlock, Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.WOOD))
        );
        register(
            "attached_melon_stem",
            new AttachedPlantStem(growableBlock2, Block.Properties.of(Material.PLANT).noCollision().instabreak().sounds(BlockSounds.WOOD))
        );
        register(
            "pumpkin_stem",
            new StemBlock(growableBlock, Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.WOOD))
        );
        register(
            "melon_stem",
            new StemBlock(growableBlock2, Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.WOOD))
        );
        register("vine", new VineBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().ticksRandomly().strength(0.2F).sounds(BlockSounds.GRASS)));
        register("oak_fence_gate", new FenceGateBlock(Block.Properties.of(Material.WOOD, block4.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("brick_stairs", new StairsBlock(block33.defaultState(), Block.Properties.copy(block33)));
        register("stone_brick_stairs", new StairsBlock(block36.defaultState(), Block.Properties.copy(block36)));
        register("mycelium", new MyceliumBlock(Block.Properties.of(Material.GRASS, MapColor.PURPLE).ticksRandomly().strength(0.6F).sounds(BlockSounds.GRASS)));
        register("lily_pad", new LilyPadBlock(Block.Properties.of(Material.PLANT).instabreak().sounds(BlockSounds.GRASS)));
        Block block42 = new Block(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F));
        register("nether_bricks", block42);
        register("nether_brick_fence", new FenceBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F)));
        register("nether_brick_stairs", new StairsBlock(block42.defaultState(), Block.Properties.copy(block42)));
        register("nether_wart", new NetherWartBlock(Block.Properties.of(Material.PLANT, MapColor.RED).noCollision().ticksRandomly()));
        register("enchanting_table", new EnchantingTableBlock(Block.Properties.of(Material.STONE, MapColor.RED).strength(5.0F, 1200.0F)));
        register("brewing_stand", new BrewingStandBlock(Block.Properties.of(Material.IRON).strength(0.5F).lightLevel(1)));
        register("cauldron", new CauldronBlock(Block.Properties.of(Material.IRON, MapColor.STONE).strength(2.0F)));
        register(
            "end_portal", new EndPortalBlock(Block.Properties.of(Material.PORTAL, MapColor.BLACK).noCollision().lightLevel(15).strength(-1.0F, 3600000.0F))
        );
        register(
            "end_portal_frame",
            new EndPortalFrameBlock(Block.Properties.of(Material.STONE, MapColor.GREEN).sounds(BlockSounds.GLASS).lightLevel(1).strength(-1.0F, 3600000.0F))
        );
        register("end_stone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(3.0F, 9.0F)));
        register("dragon_egg", new DragonEggBlock(Block.Properties.of(Material.EGG, MapColor.BLACK).strength(3.0F, 9.0F).lightLevel(1)));
        register("redstone_lamp", new RedstoneLampBlock(Block.Properties.of(Material.REDSTONE_LAMP).lightLevel(15).strength(0.3F).sounds(BlockSounds.GLASS)));
        register("cocoa", new CocoaBlock(Block.Properties.of(Material.PLANT).ticksRandomly().strength(0.2F, 3.0F).sounds(BlockSounds.WOOD)));
        register("sandstone_stairs", new StairsBlock(block16.defaultState(), Block.Properties.copy(block16)));
        register("emerald_ore", new OreBlock(Block.Properties.of(Material.STONE).strength(3.0F, 3.0F)));
        register("ender_chest", new EnderChestBlock(Block.Properties.of(Material.STONE).strength(22.5F, 600.0F).lightLevel(7)));
        TripwireHookBlock tripwireHookBlock = new TripwireHookBlock(Block.Properties.of(Material.DECORATION).noCollision());
        register("tripwire_hook", tripwireHookBlock);
        register("tripwire", new TripwireBlock(tripwireHookBlock, Block.Properties.of(Material.DECORATION).noCollision()));
        register("emerald_block", new Block(Block.Properties.of(Material.IRON, MapColor.EMERALD).strength(5.0F, 6.0F).sounds(BlockSounds.METAL)));
        register("spruce_stairs", new StairsBlock(block5.defaultState(), Block.Properties.copy(block5)));
        register("birch_stairs", new StairsBlock(block6.defaultState(), Block.Properties.copy(block6)));
        register("jungle_stairs", new StairsBlock(block7.defaultState(), Block.Properties.copy(block7)));
        register("command_block", new CommandBlock(Block.Properties.of(Material.IRON, MapColor.BROWN).strength(-1.0F, 3600000.0F)));
        register("beacon", new BeaconBlock(Block.Properties.of(Material.GLASS, MapColor.DIAMOND).strength(3.0F).lightLevel(15)));
        register("cobblestone_wall", new WallBlock(Block.Properties.copy(block3)));
        register("mossy_cobblestone_wall", new WallBlock(Block.Properties.copy(block3)));
        register("flower_pot", new FlowerPotBlock(block, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_oak_sapling", new FlowerPotBlock(block10, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_spruce_sapling", new FlowerPotBlock(block11, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_birch_sapling", new FlowerPotBlock(block12, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_jungle_sapling", new FlowerPotBlock(block13, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_acacia_sapling", new FlowerPotBlock(block14, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_dark_oak_sapling", new FlowerPotBlock(block15, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_fern", new FlowerPotBlock(block18, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_dandelion", new FlowerPotBlock(block21, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_poppy", new FlowerPotBlock(block22, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_blue_orchid", new FlowerPotBlock(block23, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_allium", new FlowerPotBlock(block24, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_azure_bluet", new FlowerPotBlock(block25, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_red_tulip", new FlowerPotBlock(block26, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_orange_tulip", new FlowerPotBlock(block27, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_white_tulip", new FlowerPotBlock(block28, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_pink_tulip", new FlowerPotBlock(block29, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_oxeye_daisy", new FlowerPotBlock(block30, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_red_mushroom", new FlowerPotBlock(block32, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_brown_mushroom", new FlowerPotBlock(block31, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_dead_bush", new FlowerPotBlock(block19, Block.Properties.of(Material.DECORATION).instabreak()));
        register("potted_cactus", new FlowerPotBlock(block35, Block.Properties.of(Material.DECORATION).instabreak()));
        register("carrots", new CarrotsBlock(Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)));
        register("potatoes", new PotatoesBlock(Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)));
        register("oak_button", new WoodenButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register("spruce_button", new WoodenButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register("birch_button", new WoodenButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register("jungle_button", new WoodenButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register("acacia_button", new WoodenButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register("dark_oak_button", new WoodenButtonBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.5F).sounds(BlockSounds.WOOD)));
        register("skeleton_wall_skull", new WallSkullBlock(FloorSkullBlock.Types.SKELETON, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("skeleton_skull", new FloorSkullBlock(FloorSkullBlock.Types.SKELETON, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("wither_skeleton_wall_skull", new WitherWallSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("wither_skeleton_skull", new WitherFloorSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("zombie_wall_head", new WallSkullBlock(FloorSkullBlock.Types.ZOMBIE, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("zombie_head", new FloorSkullBlock(FloorSkullBlock.Types.ZOMBIE, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("player_wall_head", new PlayerWallSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("player_head", new PlayerFloorSkullBlock(Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("creeper_wall_head", new WallSkullBlock(FloorSkullBlock.Types.CREEPER, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("creeper_head", new FloorSkullBlock(FloorSkullBlock.Types.CREEPER, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("dragon_wall_head", new WallSkullBlock(FloorSkullBlock.Types.DRAGON, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("dragon_head", new FloorSkullBlock(FloorSkullBlock.Types.DRAGON, Block.Properties.of(Material.DECORATION).strength(1.0F)));
        register("anvil", new AnvilBlock(Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.ANVIL)));
        register("chipped_anvil", new AnvilBlock(Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.ANVIL)));
        register("damaged_anvil", new AnvilBlock(Block.Properties.of(Material.ANVIL, MapColor.IRON).strength(5.0F, 1200.0F).sounds(BlockSounds.ANVIL)));
        register("trapped_chest", new TrappedChestBlock(Block.Properties.of(Material.WOOD).strength(2.5F).sounds(BlockSounds.WOOD)));
        register(
            "light_weighted_pressure_plate",
            new WeightedPressurePlateBlock(15, Block.Properties.of(Material.IRON, MapColor.GOLD).noCollision().strength(0.5F).sounds(BlockSounds.WOOD))
        );
        register(
            "heavy_weighted_pressure_plate",
            new WeightedPressurePlateBlock(150, Block.Properties.of(Material.IRON).noCollision().strength(0.5F).sounds(BlockSounds.WOOD))
        );
        register("comparator", new ComparatorBlock(Block.Properties.of(Material.DECORATION).instabreak().sounds(BlockSounds.WOOD)));
        register("daylight_detector", new DaylightDetectorBlock(Block.Properties.of(Material.WOOD).strength(0.2F).sounds(BlockSounds.WOOD)));
        register("redstone_block", new RedstoneBlock(Block.Properties.of(Material.IRON, MapColor.LAVA).strength(5.0F, 6.0F).sounds(BlockSounds.METAL)));
        register("nether_quartz_ore", new OreBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(3.0F, 3.0F)));
        register("hopper", new HopperBlock(Block.Properties.of(Material.IRON, MapColor.STONE).strength(3.0F, 4.8F).sounds(BlockSounds.METAL)));
        Block block43 = new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(0.8F));
        register("quartz_block", block43);
        register("chiseled_quartz_block", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(0.8F)));
        register("quartz_pillar", new AxisBlock(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(0.8F)));
        register("quartz_stairs", new StairsBlock(block43.defaultState(), Block.Properties.copy(block43)));
        register("activator_rail", new PoweredRailBlock(Block.Properties.of(Material.DECORATION).noCollision().strength(0.7F).sounds(BlockSounds.METAL)));
        register("dropper", new DropperBlock(Block.Properties.of(Material.STONE).strength(3.5F)));
        register("white_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.WHITE_TERRACOTTA).strength(1.25F, 4.2F)));
        register("orange_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE_TERRACOTTA).strength(1.25F, 4.2F)));
        register("magenta_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.MAGENTA_TERRACOTTA).strength(1.25F, 4.2F)));
        register("light_blue_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.LIGHT_BLUE_TERRACOTTA).strength(1.25F, 4.2F)));
        register("yellow_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.YELLOW_TERRACOTTA).strength(1.25F, 4.2F)));
        register("lime_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.LIME_TERRACOTTA).strength(1.25F, 4.2F)));
        register("pink_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.PINK_TERRACOTTA).strength(1.25F, 4.2F)));
        register("gray_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.GRAY_TERRACOTTA).strength(1.25F, 4.2F)));
        register("light_gray_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.LIGHT_GRAY_TERRACOTTA).strength(1.25F, 4.2F)));
        register("cyan_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.CYAN_TERRACOTTA).strength(1.25F, 4.2F)));
        register("purple_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.PURPLE_TERRACOTTA).strength(1.25F, 4.2F)));
        register("blue_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.BLUE_TERRACOTTA).strength(1.25F, 4.2F)));
        register("brown_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.BROWN_TERRACOTTA).strength(1.25F, 4.2F)));
        register("green_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.GREEN_TERRACOTTA).strength(1.25F, 4.2F)));
        register("red_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.RED_TERRACOTTA).strength(1.25F, 4.2F)));
        register("black_terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.BLACK_TERRACOTTA).strength(1.25F, 4.2F)));
        register(
            "white_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.WHITE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "orange_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.ORANGE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "magenta_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.MAGENTA, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "light_blue_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "yellow_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.YELLOW, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "lime_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.LIME, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "pink_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.PINK, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "gray_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.GRAY, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "light_gray_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.SILVER, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "cyan_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.CYAN, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "purple_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.PURPLE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "blue_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.BLUE, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "brown_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.BROWN, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "green_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.GREEN, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "red_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.RED, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register(
            "black_stained_glass_pane", new StainedGlassPaneBlock(DyeColor.BLACK, Block.Properties.of(Material.GLASS).strength(0.3F).sounds(BlockSounds.GLASS))
        );
        register("acacia_stairs", new StairsBlock(block8.defaultState(), Block.Properties.copy(block8)));
        register("dark_oak_stairs", new StairsBlock(block9.defaultState(), Block.Properties.copy(block9)));
        register("slime_block", new SlimeBlock(Block.Properties.of(Material.CLAY, MapColor.GRASS).slipperiness(0.8F).sounds(BlockSounds.SLIME)));
        register("barrier", new BarrierBlock(Block.Properties.of(Material.BARRIER).strength(-1.0F, 3600000.8F)));
        register("iron_trapdoor", new TrapdoorBlock(Block.Properties.of(Material.IRON).strength(5.0F).sounds(BlockSounds.METAL)));
        Block block44 = new Block(Block.Properties.of(Material.STONE, MapColor.CYAN).strength(1.5F, 6.0F));
        register("prismarine", block44);
        Block block45 = new Block(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F));
        register("prismarine_bricks", block45);
        Block block46 = new Block(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F));
        register("dark_prismarine", block46);
        register("prismarine_stairs", new StairsBlock(block44.defaultState(), Block.Properties.copy(block44)));
        register("prismarine_brick_stairs", new StairsBlock(block45.defaultState(), Block.Properties.copy(block45)));
        register("dark_prismarine_stairs", new StairsBlock(block46.defaultState(), Block.Properties.copy(block46)));
        register("prismarine_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.CYAN).strength(1.5F, 6.0F)));
        register("prismarine_brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F)));
        register("dark_prismarine_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.DIAMOND).strength(1.5F, 6.0F)));
        register(
            "sea_lantern", new SeaLanternBlock(Block.Properties.of(Material.GLASS, MapColor.QUARTZ).strength(0.3F).sounds(BlockSounds.GLASS).lightLevel(15))
        );
        register("hay_block", new HayBlock(Block.Properties.of(Material.GRASS, MapColor.YELLOW).strength(0.5F).sounds(BlockSounds.GRASS)));
        register("white_carpet", new CarpetBlock(DyeColor.WHITE, Block.Properties.of(Material.CARPET, MapColor.WHITE).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register(
            "orange_carpet", new CarpetBlock(DyeColor.ORANGE, Block.Properties.of(Material.CARPET, MapColor.ORANGE).strength(0.1F).sounds(BlockSounds.CLOTH))
        );
        register(
            "magenta_carpet",
            new CarpetBlock(DyeColor.MAGENTA, Block.Properties.of(Material.CARPET, MapColor.MAGENTA).strength(0.1F).sounds(BlockSounds.CLOTH))
        );
        register(
            "light_blue_carpet",
            new CarpetBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.CARPET, MapColor.LIGHT_BLUE).strength(0.1F).sounds(BlockSounds.CLOTH))
        );
        register(
            "yellow_carpet", new CarpetBlock(DyeColor.YELLOW, Block.Properties.of(Material.CARPET, MapColor.YELLOW).strength(0.1F).sounds(BlockSounds.CLOTH))
        );
        register("lime_carpet", new CarpetBlock(DyeColor.LIME, Block.Properties.of(Material.CARPET, MapColor.LIME).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("pink_carpet", new CarpetBlock(DyeColor.PINK, Block.Properties.of(Material.CARPET, MapColor.PINK).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("gray_carpet", new CarpetBlock(DyeColor.GRAY, Block.Properties.of(Material.CARPET, MapColor.GRAY).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register(
            "light_gray_carpet",
            new CarpetBlock(DyeColor.SILVER, Block.Properties.of(Material.CARPET, MapColor.LIGHT_GRAY).strength(0.1F).sounds(BlockSounds.CLOTH))
        );
        register("cyan_carpet", new CarpetBlock(DyeColor.CYAN, Block.Properties.of(Material.CARPET, MapColor.CYAN).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register(
            "purple_carpet", new CarpetBlock(DyeColor.PURPLE, Block.Properties.of(Material.CARPET, MapColor.PURPLE).strength(0.1F).sounds(BlockSounds.CLOTH))
        );
        register("blue_carpet", new CarpetBlock(DyeColor.BLUE, Block.Properties.of(Material.CARPET, MapColor.BLUE).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("brown_carpet", new CarpetBlock(DyeColor.BROWN, Block.Properties.of(Material.CARPET, MapColor.BROWN).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("green_carpet", new CarpetBlock(DyeColor.GREEN, Block.Properties.of(Material.CARPET, MapColor.GREEN).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("red_carpet", new CarpetBlock(DyeColor.RED, Block.Properties.of(Material.CARPET, MapColor.RED).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("black_carpet", new CarpetBlock(DyeColor.BLACK, Block.Properties.of(Material.CARPET, MapColor.BLACK).strength(0.1F).sounds(BlockSounds.CLOTH)));
        register("terracotta", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(1.25F, 4.2F)));
        register("coal_block", new Block(Block.Properties.of(Material.STONE, MapColor.BLACK).strength(5.0F, 6.0F)));
        register("packed_ice", new PackedIceBlock(Block.Properties.of(Material.PACKED_ICE).slipperiness(0.98F).strength(0.5F).sounds(BlockSounds.GLASS)));
        register("sunflower", new TallFlowerBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS)));
        register("lilac", new TallFlowerBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS)));
        register("rose_bush", new TallFlowerBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS)));
        register("peony", new TallFlowerBlock(Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS)));
        register(
            "tall_grass", new DoublePlantBlock(block17, Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS))
        );
        register(
            "large_fern", new DoublePlantBlock(block18, Block.Properties.of(Material.REPLACEABLE_PLANT).noCollision().instabreak().sounds(BlockSounds.GRASS))
        );
        register(
            "white_banner", new StandingBannerBlock(DyeColor.WHITE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "orange_banner", new StandingBannerBlock(DyeColor.ORANGE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "magenta_banner",
            new StandingBannerBlock(DyeColor.MAGENTA, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "light_blue_banner",
            new StandingBannerBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "yellow_banner", new StandingBannerBlock(DyeColor.YELLOW, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "lime_banner", new StandingBannerBlock(DyeColor.LIME, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "pink_banner", new StandingBannerBlock(DyeColor.PINK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "gray_banner", new StandingBannerBlock(DyeColor.GRAY, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "light_gray_banner",
            new StandingBannerBlock(DyeColor.SILVER, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "cyan_banner", new StandingBannerBlock(DyeColor.CYAN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "purple_banner", new StandingBannerBlock(DyeColor.PURPLE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "blue_banner", new StandingBannerBlock(DyeColor.BLUE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "brown_banner", new StandingBannerBlock(DyeColor.BROWN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "green_banner", new StandingBannerBlock(DyeColor.GREEN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register("red_banner", new StandingBannerBlock(DyeColor.RED, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD)));
        register(
            "black_banner", new StandingBannerBlock(DyeColor.BLACK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "white_wall_banner", new WallBannerBlock(DyeColor.WHITE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "orange_wall_banner",
            new WallBannerBlock(DyeColor.ORANGE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "magenta_wall_banner",
            new WallBannerBlock(DyeColor.MAGENTA, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "light_blue_wall_banner",
            new WallBannerBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "yellow_wall_banner",
            new WallBannerBlock(DyeColor.YELLOW, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "lime_wall_banner", new WallBannerBlock(DyeColor.LIME, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "pink_wall_banner", new WallBannerBlock(DyeColor.PINK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "gray_wall_banner", new WallBannerBlock(DyeColor.GRAY, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "light_gray_wall_banner",
            new WallBannerBlock(DyeColor.SILVER, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "cyan_wall_banner", new WallBannerBlock(DyeColor.CYAN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "purple_wall_banner",
            new WallBannerBlock(DyeColor.PURPLE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "blue_wall_banner", new WallBannerBlock(DyeColor.BLUE, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "brown_wall_banner", new WallBannerBlock(DyeColor.BROWN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register(
            "green_wall_banner", new WallBannerBlock(DyeColor.GREEN, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        register("red_wall_banner", new WallBannerBlock(DyeColor.RED, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD)));
        register(
            "black_wall_banner", new WallBannerBlock(DyeColor.BLACK, Block.Properties.of(Material.WOOD).noCollision().strength(1.0F).sounds(BlockSounds.WOOD))
        );
        Block block47 = new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(0.8F));
        register("red_sandstone", block47);
        register("chiseled_red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(0.8F)));
        register("cut_red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(0.8F)));
        register("red_sandstone_stairs", new StairsBlock(block47.defaultState(), Block.Properties.copy(block47)));
        register("oak_slab", new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.WOOD).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("spruce_slab", new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.SPRUCE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("birch_slab", new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.SAND).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("jungle_slab", new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.DIRT).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("acacia_slab", new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.ORANGE).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("dark_oak_slab", new SlabBlock(Block.Properties.of(Material.WOOD, MapColor.BROWN).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("stone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F)));
        register("sandstone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.SAND).strength(2.0F, 6.0F)));
        register("petrified_oak_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.WOOD).strength(2.0F, 6.0F)));
        register("cobblestone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F)));
        register("brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.RED).strength(2.0F, 6.0F)));
        register("stone_brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F)));
        register("nether_brick_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F)));
        register("quartz_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(2.0F, 6.0F)));
        register("red_sandstone_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(2.0F, 6.0F)));
        register("purpur_slab", new SlabBlock(Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(2.0F, 6.0F)));
        register("smooth_stone", new Block(Block.Properties.of(Material.STONE, MapColor.STONE).strength(2.0F, 6.0F)));
        register("smooth_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(2.0F, 6.0F)));
        register("smooth_quartz", new Block(Block.Properties.of(Material.STONE, MapColor.QUARTZ).strength(2.0F, 6.0F)));
        register("smooth_red_sandstone", new Block(Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(2.0F, 6.0F)));
        register("spruce_fence_gate", new FenceGateBlock(Block.Properties.of(Material.WOOD, block5.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("birch_fence_gate", new FenceGateBlock(Block.Properties.of(Material.WOOD, block6.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("jungle_fence_gate", new FenceGateBlock(Block.Properties.of(Material.WOOD, block7.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("acacia_fence_gate", new FenceGateBlock(Block.Properties.of(Material.WOOD, block8.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("dark_oak_fence_gate", new FenceGateBlock(Block.Properties.of(Material.WOOD, block9.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("spruce_fence", new FenceBlock(Block.Properties.of(Material.WOOD, block5.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("birch_fence", new FenceBlock(Block.Properties.of(Material.WOOD, block6.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("jungle_fence", new FenceBlock(Block.Properties.of(Material.WOOD, block7.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("acacia_fence", new FenceBlock(Block.Properties.of(Material.WOOD, block8.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("dark_oak_fence", new FenceBlock(Block.Properties.of(Material.WOOD, block9.mapColor).strength(2.0F, 3.0F).sounds(BlockSounds.WOOD)));
        register("spruce_door", new DoorBlock(Block.Properties.of(Material.WOOD, block5.mapColor).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("birch_door", new DoorBlock(Block.Properties.of(Material.WOOD, block6.mapColor).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("jungle_door", new DoorBlock(Block.Properties.of(Material.WOOD, block7.mapColor).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("acacia_door", new DoorBlock(Block.Properties.of(Material.WOOD, block8.mapColor).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("dark_oak_door", new DoorBlock(Block.Properties.of(Material.WOOD, block9.mapColor).strength(3.0F).sounds(BlockSounds.WOOD)));
        register("end_rod", new EndRodBlock(Block.Properties.of(Material.DECORATION).instabreak().lightLevel(14).sounds(BlockSounds.WOOD)));
        ChorusPlantBlock chorusPlantBlock = new ChorusPlantBlock(Block.Properties.of(Material.PLANT, MapColor.PURPLE).strength(0.4F).sounds(BlockSounds.WOOD));
        register("chorus_plant", chorusPlantBlock);
        register(
            "chorus_flower",
            new ChorusFlowerBlock(
                chorusPlantBlock, Block.Properties.of(Material.PLANT, MapColor.PURPLE).ticksRandomly().strength(0.4F).sounds(BlockSounds.WOOD)
            )
        );
        Block block48 = new Block(Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(1.5F, 6.0F));
        register("purpur_block", block48);
        register("purpur_pillar", new AxisBlock(Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(1.5F, 6.0F)));
        register("purpur_stairs", new StairsBlock(block48.defaultState(), Block.Properties.copy(block48)));
        register("end_stone_bricks", new Block(Block.Properties.of(Material.STONE, MapColor.SAND).strength(0.8F)));
        register("beetroots", new BeetrootsBlock(Block.Properties.of(Material.PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.GRASS)));
        Block block49 = new GrassPathBlock(Block.Properties.of(Material.DIRT).strength(0.65F).sounds(BlockSounds.GRASS));
        register("grass_path", block49);
        register(
            "end_gateway", new EndGatewayBlock(Block.Properties.of(Material.PORTAL, MapColor.BLACK).noCollision().lightLevel(15).strength(-1.0F, 3600000.0F))
        );
        register("repeating_command_block", new CommandBlock(Block.Properties.of(Material.IRON, MapColor.PURPLE).strength(-1.0F, 3600000.0F)));
        register("chain_command_block", new CommandBlock(Block.Properties.of(Material.IRON, MapColor.GREEN).strength(-1.0F, 3600000.0F)));
        register(
            "frosted_ice", new FrostedIceBlock(Block.Properties.of(Material.ICE).slipperiness(0.98F).ticksRandomly().strength(0.5F).sounds(BlockSounds.GLASS))
        );
        register("magma_block", new MagmaBlock(Block.Properties.of(Material.STONE, MapColor.NETHER).lightLevel(3).ticksRandomly().strength(0.5F)));
        register("nether_wart_block", new Block(Block.Properties.of(Material.GRASS, MapColor.RED).strength(1.0F).sounds(BlockSounds.WOOD)));
        register("red_nether_bricks", new Block(Block.Properties.of(Material.STONE, MapColor.NETHER).strength(2.0F, 6.0F)));
        register("bone_block", new AxisBlock(Block.Properties.of(Material.STONE, MapColor.SAND).strength(2.0F)));
        register("structure_void", new StructureVoidBlock(Block.Properties.of(Material.STRUCTURE_VOID).noCollision()));
        register("observer", new ObserverBlock(Block.Properties.of(Material.STONE).strength(3.0F)));
        register("shulker_box", new ShulkerBoxBlock(null, Block.Properties.of(Material.STONE, MapColor.PURPLE).strength(2.0F).dynamicShape()));
        register("white_shulker_box", new ShulkerBoxBlock(DyeColor.WHITE, Block.Properties.of(Material.STONE, MapColor.WHITE).strength(2.0F).dynamicShape()));
        register("orange_shulker_box", new ShulkerBoxBlock(DyeColor.ORANGE, Block.Properties.of(Material.STONE, MapColor.ORANGE).strength(2.0F).dynamicShape()));
        register(
            "magenta_shulker_box", new ShulkerBoxBlock(DyeColor.MAGENTA, Block.Properties.of(Material.STONE, MapColor.MAGENTA).strength(2.0F).dynamicShape())
        );
        register(
            "light_blue_shulker_box",
            new ShulkerBoxBlock(DyeColor.LIGHT_BLUE, Block.Properties.of(Material.STONE, MapColor.LIGHT_BLUE).strength(2.0F).dynamicShape())
        );
        register("yellow_shulker_box", new ShulkerBoxBlock(DyeColor.YELLOW, Block.Properties.of(Material.STONE, MapColor.YELLOW).strength(2.0F).dynamicShape()));
        register("lime_shulker_box", new ShulkerBoxBlock(DyeColor.LIME, Block.Properties.of(Material.STONE, MapColor.LIME).strength(2.0F).dynamicShape()));
        register("pink_shulker_box", new ShulkerBoxBlock(DyeColor.PINK, Block.Properties.of(Material.STONE, MapColor.PINK).strength(2.0F).dynamicShape()));
        register("gray_shulker_box", new ShulkerBoxBlock(DyeColor.GRAY, Block.Properties.of(Material.STONE, MapColor.GRAY).strength(2.0F).dynamicShape()));
        register(
            "light_gray_shulker_box",
            new ShulkerBoxBlock(DyeColor.SILVER, Block.Properties.of(Material.STONE, MapColor.LIGHT_GRAY).strength(2.0F).dynamicShape())
        );
        register("cyan_shulker_box", new ShulkerBoxBlock(DyeColor.CYAN, Block.Properties.of(Material.STONE, MapColor.CYAN).strength(2.0F).dynamicShape()));
        register(
            "purple_shulker_box",
            new ShulkerBoxBlock(DyeColor.PURPLE, Block.Properties.of(Material.STONE, MapColor.PURPLE_TERRACOTTA).strength(2.0F).dynamicShape())
        );
        register("blue_shulker_box", new ShulkerBoxBlock(DyeColor.BLUE, Block.Properties.of(Material.STONE, MapColor.BLUE).strength(2.0F).dynamicShape()));
        register("brown_shulker_box", new ShulkerBoxBlock(DyeColor.BROWN, Block.Properties.of(Material.STONE, MapColor.BROWN).strength(2.0F).dynamicShape()));
        register("green_shulker_box", new ShulkerBoxBlock(DyeColor.GREEN, Block.Properties.of(Material.STONE, MapColor.GREEN).strength(2.0F).dynamicShape()));
        register("red_shulker_box", new ShulkerBoxBlock(DyeColor.RED, Block.Properties.of(Material.STONE, MapColor.RED).strength(2.0F).dynamicShape()));
        register("black_shulker_box", new ShulkerBoxBlock(DyeColor.BLACK, Block.Properties.of(Material.STONE, MapColor.BLACK).strength(2.0F).dynamicShape()));
        register("white_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.WHITE).strength(1.4F)));
        register("orange_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.ORANGE).strength(1.4F)));
        register("magenta_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.MAGENTA).strength(1.4F)));
        register("light_blue_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.LIGHT_BLUE).strength(1.4F)));
        register("yellow_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.YELLOW).strength(1.4F)));
        register("lime_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.LIME).strength(1.4F)));
        register("pink_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.PINK).strength(1.4F)));
        register("gray_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.GRAY).strength(1.4F)));
        register("light_gray_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.SILVER).strength(1.4F)));
        register("cyan_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.CYAN).strength(1.4F)));
        register("purple_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.PURPLE).strength(1.4F)));
        register("blue_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.BLUE).strength(1.4F)));
        register("brown_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.BROWN).strength(1.4F)));
        register("green_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.GREEN).strength(1.4F)));
        register("red_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.RED).strength(1.4F)));
        register("black_glazed_terracotta", new GlazedTerracottaBlock(Block.Properties.of(Material.STONE, DyeColor.BLACK).strength(1.4F)));
        Block block50 = new Block(Block.Properties.of(Material.STONE, DyeColor.WHITE).strength(1.8F));
        Block block51 = new Block(Block.Properties.of(Material.STONE, DyeColor.ORANGE).strength(1.8F));
        Block block52 = new Block(Block.Properties.of(Material.STONE, DyeColor.MAGENTA).strength(1.8F));
        Block block53 = new Block(Block.Properties.of(Material.STONE, DyeColor.LIGHT_BLUE).strength(1.8F));
        Block block54 = new Block(Block.Properties.of(Material.STONE, DyeColor.YELLOW).strength(1.8F));
        Block block55 = new Block(Block.Properties.of(Material.STONE, DyeColor.LIME).strength(1.8F));
        Block block56 = new Block(Block.Properties.of(Material.STONE, DyeColor.PINK).strength(1.8F));
        Block block57 = new Block(Block.Properties.of(Material.STONE, DyeColor.GRAY).strength(1.8F));
        Block block58 = new Block(Block.Properties.of(Material.STONE, DyeColor.SILVER).strength(1.8F));
        Block block59 = new Block(Block.Properties.of(Material.STONE, DyeColor.CYAN).strength(1.8F));
        Block block60 = new Block(Block.Properties.of(Material.STONE, DyeColor.PURPLE).strength(1.8F));
        Block block61 = new Block(Block.Properties.of(Material.STONE, DyeColor.BLUE).strength(1.8F));
        Block block62 = new Block(Block.Properties.of(Material.STONE, DyeColor.BROWN).strength(1.8F));
        Block block63 = new Block(Block.Properties.of(Material.STONE, DyeColor.GREEN).strength(1.8F));
        Block block64 = new Block(Block.Properties.of(Material.STONE, DyeColor.RED).strength(1.8F));
        Block block65 = new Block(Block.Properties.of(Material.STONE, DyeColor.BLACK).strength(1.8F));
        register("white_concrete", block50);
        register("orange_concrete", block51);
        register("magenta_concrete", block52);
        register("light_blue_concrete", block53);
        register("yellow_concrete", block54);
        register("lime_concrete", block55);
        register("pink_concrete", block56);
        register("gray_concrete", block57);
        register("light_gray_concrete", block58);
        register("cyan_concrete", block59);
        register("purple_concrete", block60);
        register("blue_concrete", block61);
        register("brown_concrete", block62);
        register("green_concrete", block63);
        register("red_concrete", block64);
        register("black_concrete", block65);
        register(
            "white_concrete_powder",
            new ConcretePowderBlock(block50, Block.Properties.of(Material.SAND, DyeColor.WHITE).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "orange_concrete_powder",
            new ConcretePowderBlock(block51, Block.Properties.of(Material.SAND, DyeColor.ORANGE).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "magenta_concrete_powder",
            new ConcretePowderBlock(block52, Block.Properties.of(Material.SAND, DyeColor.MAGENTA).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "light_blue_concrete_powder",
            new ConcretePowderBlock(block53, Block.Properties.of(Material.SAND, DyeColor.LIGHT_BLUE).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "yellow_concrete_powder",
            new ConcretePowderBlock(block54, Block.Properties.of(Material.SAND, DyeColor.YELLOW).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "lime_concrete_powder", new ConcretePowderBlock(block55, Block.Properties.of(Material.SAND, DyeColor.LIME).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "pink_concrete_powder", new ConcretePowderBlock(block56, Block.Properties.of(Material.SAND, DyeColor.PINK).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "gray_concrete_powder", new ConcretePowderBlock(block57, Block.Properties.of(Material.SAND, DyeColor.GRAY).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "light_gray_concrete_powder",
            new ConcretePowderBlock(block58, Block.Properties.of(Material.SAND, DyeColor.SILVER).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "cyan_concrete_powder", new ConcretePowderBlock(block59, Block.Properties.of(Material.SAND, DyeColor.CYAN).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "purple_concrete_powder",
            new ConcretePowderBlock(block60, Block.Properties.of(Material.SAND, DyeColor.PURPLE).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "blue_concrete_powder", new ConcretePowderBlock(block61, Block.Properties.of(Material.SAND, DyeColor.BLUE).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "brown_concrete_powder",
            new ConcretePowderBlock(block62, Block.Properties.of(Material.SAND, DyeColor.BROWN).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "green_concrete_powder",
            new ConcretePowderBlock(block63, Block.Properties.of(Material.SAND, DyeColor.GREEN).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "red_concrete_powder", new ConcretePowderBlock(block64, Block.Properties.of(Material.SAND, DyeColor.RED).strength(0.5F).sounds(BlockSounds.SAND))
        );
        register(
            "black_concrete_powder",
            new ConcretePowderBlock(block65, Block.Properties.of(Material.SAND, DyeColor.BLACK).strength(0.5F).sounds(BlockSounds.SAND))
        );
        KelpBlock kelpBlock = new KelpBlock(Block.Properties.of(Material.WATER_PLANT).noCollision().ticksRandomly().instabreak().sounds(BlockSounds.WET_GRASS));
        register("kelp", kelpBlock);
        register(
            "kelp_plant", new KelpPlantBlock(kelpBlock, Block.Properties.of(Material.WATER_PLANT).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register("dried_kelp_block", new Block(Block.Properties.of(Material.GRASS, MapColor.BROWN).strength(0.5F, 2.5F).sounds(BlockSounds.GRASS)));
        register(
            "turtle_egg", new TurtleEggBlock(Block.Properties.of(Material.EGG, MapColor.LIGHT_GRAY).strength(0.5F).sounds(BlockSounds.METAL).ticksRandomly())
        );
        Block block66 = new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F));
        Block block67 = new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F));
        Block block68 = new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F));
        Block block69 = new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F));
        Block block70 = new Block(Block.Properties.of(Material.STONE, MapColor.GRAY).strength(1.5F, 6.0F));
        register("dead_tube_coral_block", block66);
        register("dead_brain_coral_block", block67);
        register("dead_bubble_coral_block", block68);
        register("dead_fire_coral_block", block69);
        register("dead_horn_coral_block", block70);
        register("tube_coral_block", new CoralBlock(block66, Block.Properties.of(Material.STONE, MapColor.BLUE).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL)));
        register(
            "brain_coral_block", new CoralBlock(block67, Block.Properties.of(Material.STONE, MapColor.PINK).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL))
        );
        register(
            "bubble_coral_block", new CoralBlock(block68, Block.Properties.of(Material.STONE, MapColor.PURPLE).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL))
        );
        register("fire_coral_block", new CoralBlock(block69, Block.Properties.of(Material.STONE, MapColor.RED).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL)));
        register(
            "horn_coral_block", new CoralBlock(block70, Block.Properties.of(Material.STONE, MapColor.YELLOW).strength(1.5F, 6.0F).sounds(BlockSounds.CORAL))
        );
        Block block71 = new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block72 = new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block73 = new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block74 = new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block75 = new BaseCoralPlantBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        register("dead_tube_coral", block71);
        register("dead_brain_coral", block72);
        register("dead_bubble_coral", block73);
        register("dead_fire_coral", block74);
        register("dead_horn_coral", block75);
        register(
            "tube_coral",
            new CoralPlantBlock(block71, Block.Properties.of(Material.WATER_PLANT, MapColor.BLUE).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "brain_coral",
            new CoralPlantBlock(block72, Block.Properties.of(Material.WATER_PLANT, MapColor.PINK).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "bubble_coral",
            new CoralPlantBlock(block73, Block.Properties.of(Material.WATER_PLANT, MapColor.PURPLE).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "fire_coral",
            new CoralPlantBlock(block74, Block.Properties.of(Material.WATER_PLANT, MapColor.RED).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "horn_coral",
            new CoralPlantBlock(block75, Block.Properties.of(Material.WATER_PLANT, MapColor.YELLOW).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        Block block76 = new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block77 = new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block78 = new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block79 = new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block80 = new BaseCoralWallFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        register("dead_tube_coral_wall_fan", block76);
        register("dead_brain_coral_wall_fan", block77);
        register("dead_bubble_coral_wall_fan", block78);
        register("dead_fire_coral_wall_fan", block79);
        register("dead_horn_coral_wall_fan", block80);
        register(
            "tube_coral_wall_fan",
            new CoralWallFanBlock(block76, Block.Properties.of(Material.WATER_PLANT, MapColor.BLUE).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "brain_coral_wall_fan",
            new CoralWallFanBlock(block77, Block.Properties.of(Material.WATER_PLANT, MapColor.PINK).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "bubble_coral_wall_fan",
            new CoralWallFanBlock(block78, Block.Properties.of(Material.WATER_PLANT, MapColor.PURPLE).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "fire_coral_wall_fan",
            new CoralWallFanBlock(block79, Block.Properties.of(Material.WATER_PLANT, MapColor.RED).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "horn_coral_wall_fan",
            new CoralWallFanBlock(block80, Block.Properties.of(Material.WATER_PLANT, MapColor.YELLOW).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        Block block81 = new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block82 = new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block83 = new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block84 = new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        Block block85 = new BaseCoralFanBlock(Block.Properties.of(Material.STONE, MapColor.GRAY).noCollision().instabreak());
        register("dead_tube_coral_fan", block81);
        register("dead_brain_coral_fan", block82);
        register("dead_bubble_coral_fan", block83);
        register("dead_fire_coral_fan", block84);
        register("dead_horn_coral_fan", block85);
        register(
            "tube_coral_fan",
            new CoralFanBlock(block81, Block.Properties.of(Material.WATER_PLANT, MapColor.BLUE).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "brain_coral_fan",
            new CoralFanBlock(block82, Block.Properties.of(Material.WATER_PLANT, MapColor.PINK).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "bubble_coral_fan",
            new CoralFanBlock(block83, Block.Properties.of(Material.WATER_PLANT, MapColor.PURPLE).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "fire_coral_fan",
            new CoralFanBlock(block84, Block.Properties.of(Material.WATER_PLANT, MapColor.RED).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register(
            "horn_coral_fan",
            new CoralFanBlock(block85, Block.Properties.of(Material.WATER_PLANT, MapColor.YELLOW).noCollision().instabreak().sounds(BlockSounds.WET_GRASS))
        );
        register("sea_pickle", new SeaPickleBlock(Block.Properties.of(Material.WATER_PLANT, MapColor.GREEN).lightLevel(3).sounds(BlockSounds.SLIME)));
        register("blue_ice", new BlueIceBlock(Block.Properties.of(Material.PACKED_ICE).strength(2.8F).slipperiness(0.989F).sounds(BlockSounds.GLASS)));
        register("conduit", new ConduitBlock(Block.Properties.of(Material.GLASS, MapColor.DIAMOND).strength(3.0F).lightLevel(15)));
        register("void_air", new AirBlock(Block.Properties.of(Material.AIR).noCollision()));
        register("cave_air", new AirBlock(Block.Properties.of(Material.AIR).noCollision()));
        register("bubble_column", new BubbleColumnBlock(Block.Properties.of(Material.BUBBLE_COLUMN).noCollision()));
        register("structure_block", new StructureBlock(Block.Properties.of(Material.IRON, MapColor.LIGHT_GRAY).strength(-1.0F, 3600000.0F)));

        for (Block block86 : Registry.BLOCK) {
            for (BlockState blockState : block86.stateDefinition().all()) {
                STATE_REGISTRY.put(blockState);
            }
        }
    }

    private static void register(Identifier identifier, Block block) {
        Registry.BLOCK.register(identifier, block);
    }

    private static void register(String string, Block block) {
        register(new Identifier(string), block);
    }

    public enum OffsetType {
        NONE,
        XZ,
        XYZ;
    }

    public static class Properties {
        private Material material;
        private MapColor color;
        private boolean hasCollision = true;
        private BlockSounds sounds = BlockSounds.STONE;
        private int lightLevel;
        private float blastResistance;
        private float miningTime;
        private boolean ticksRandomly;
        private float slipperiness = 0.6F;
        private boolean dynamicShape;

        private Properties(Material material, MapColor mapColor) {
            this.material = material;
            this.color = mapColor;
        }

        public static Block.Properties of(Material material) {
            return of(material, material.getColor());
        }

        public static Block.Properties of(Material material, DyeColor dyeColor) {
            return of(material, dyeColor.getMapColor());
        }

        public static Block.Properties of(Material material, MapColor mapColor) {
            return new Block.Properties(material, mapColor);
        }

        public static Block.Properties copy(Block block) {
            Block.Properties properties = new Block.Properties(block.material, block.mapColor);
            properties.material = block.material;
            properties.miningTime = block.miningTime;
            properties.blastResistance = block.blastResistance;
            properties.hasCollision = block.hasCollision;
            properties.ticksRandomly = block.ticksRandomly;
            properties.lightLevel = block.light;
            properties.material = block.material;
            properties.color = block.mapColor;
            properties.sounds = block.sounds;
            properties.slipperiness = block.getSlipperiness();
            properties.dynamicShape = block.dynamicShape;
            return properties;
        }

        public Block.Properties noCollision() {
            this.hasCollision = false;
            return this;
        }

        public Block.Properties slipperiness(float f) {
            this.slipperiness = f;
            return this;
        }

        protected Block.Properties sounds(BlockSounds blockSounds) {
            this.sounds = blockSounds;
            return this;
        }

        protected Block.Properties lightLevel(int i) {
            this.lightLevel = i;
            return this;
        }

        public Block.Properties strength(float f, float g) {
            this.miningTime = f;
            this.blastResistance = Math.max(0.0F, g);
            return this;
        }

        protected Block.Properties instabreak() {
            return this.strength(0.0F);
        }

        protected Block.Properties strength(float f) {
            this.strength(f, f);
            return this;
        }

        protected Block.Properties ticksRandomly() {
            this.ticksRandomly = true;
            return this;
        }

        protected Block.Properties dynamicShape() {
            this.dynamicShape = true;
            return this;
        }
    }

    @Environment(EnvType.CLIENT)
    static final class StatePair {
        private final BlockState from;
        private final BlockState to;
        private final Direction dir;

        private StatePair(BlockState blockState, BlockState blockState2, Direction direction) {
            this.from = blockState;
            this.to = blockState2;
            this.dir = direction;
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }

            if (!(object instanceof Block.StatePair)) {
                return false;
            }

            Block.StatePair statePair = (Block.StatePair)object;
            return this.from == statePair.from && this.to == statePair.to && this.dir == statePair.dir;
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.from, this.to, this.dir);
        }
    }
}

