package net.minecraft.block;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import java.util.Collections;
import java.util.List;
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
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TooltipFlag;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.state.StateDefinition;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.Tag;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_58640458;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Block implements ItemLike {
    protected static final Logger LOGGER = LogManager.getLogger();
    public static final Id2ObjectBiMap<BlockState> STATE_REGISTRY = new Id2ObjectBiMap<>();
    private static final Direction[] UPDATE_SHAPE_ORDER = new Direction[]{
        Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP
    };
    private static final LoadingCache<VoxelShape, Boolean> f_66983806 = CacheBuilder.newBuilder()
        .maximumSize(512L)
        .weakKeys()
        .build(new CacheLoader<VoxelShape, Boolean>() {
            public Boolean load(VoxelShape voxelShape) {
                return !VoxelShapes.overlap(VoxelShapes.block(), voxelShape, BooleanOp.NOT_EQUALS);
            }
        });
    private static final VoxelShape f_74398438 = VoxelShapes.join(VoxelShapes.block(), block(2.0, 0.0, 2.0, 14.0, 16.0, 14.0), BooleanOp.ONLY_FIRST);
    private static final VoxelShape f_15659838 = block(6.0, 0.0, 6.0, 10.0, 10.0, 10.0);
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
    private Identifier lootTable;
    @Nullable
    private String key;
    @Nullable
    private Item f_31469265;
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
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return m_32626984(blockState, blockView, blockPos, Direction.UP) && this.light < 14;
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
        this.lootTable = properties.lootTable;
        this.stateDefinition = builder.build(BlockState::new);
        this.setDefaultState(this.stateDefinition.any());
    }

    public static boolean isExceptionForAttachment(Block block) {
        return block instanceof LeavesBlock
            || block == Blocks.BARRIER
            || block == Blocks.CARVED_PUMPKIN
            || block == Blocks.LIT_PUMPKIN
            || block == Blocks.MELON_BLOCK
            || block == Blocks.PUMPKIN;
    }

    @Deprecated
    public boolean isSolid(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.getMaterial().isSolidBlocking()
            && isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos))
            && !blockState.isSignalSource();
    }

    @Deprecated
    public boolean m_20883305(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.material.blocksMovement() && isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos));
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
                return !isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos));
            case WATER:
                return blockView.getFluidState(blockPos).is(FluidTags.WATER);
            case AIR:
                return !isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos));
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
        return this.material.isReplaceable() && (blockPlaceContext.getItem().isEmpty() || blockPlaceContext.getItem().getItem() != this.asItem());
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
        return this.hasCollision && this.getRenderLayer() == BlockLayer.SOLID;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public int getLightColor(BlockState blockState, BlockBiomeView blockBiomeView, BlockPos blockPos) {
        return blockBiomeView.getLightColor(blockPos, blockState.getLight());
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

            VoxelShape voxelShape = blockState.m_54568982(blockView, blockPos, direction);
            VoxelShape voxelShape2 = blockState2.m_54568982(blockView, blockPos2, direction.getOpposite());
            boolean bl = VoxelShapes.overlap(voxelShape, voxelShape2, BooleanOp.ONLY_FIRST);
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
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return VoxelShapes.block();
    }

    @Deprecated
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return this.hasCollision ? blockState.m_61086433(blockView, blockPos) : VoxelShapes.empty();
    }

    @Deprecated
    public VoxelShape getOcclusionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.m_61086433(blockView, blockPos);
    }

    @Deprecated
    public VoxelShape getInteractionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    public static boolean m_18288584(BlockView blockView, BlockPos blockPos) {
        BlockState blockState = blockView.getBlockState(blockPos);
        return !blockState.is(BlockTags.LEAVES)
            && !VoxelShapes.overlap(blockState.getCollisionShape(blockView, blockPos).m_67423623(Direction.UP), f_74398438, BooleanOp.ONLY_SECOND);
    }

    public static boolean m_30289923(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        return !blockState.is(BlockTags.LEAVES)
            && !VoxelShapes.overlap(blockState.getCollisionShape(worldView, blockPos).m_67423623(direction), f_15659838, BooleanOp.ONLY_SECOND);
    }

    public static boolean m_32626984(BlockState blockState, BlockView blockView, BlockPos blockPos, Direction direction) {
        return !blockState.is(BlockTags.LEAVES) && isFaceFull(blockState.getCollisionShape(blockView, blockPos), direction);
    }

    public static boolean isFaceFull(VoxelShape voxelShape, Direction direction) {
        VoxelShape voxelShape2 = voxelShape.m_67423623(direction);
        return isShapeFullBlock(voxelShape2);
    }

    public static boolean isShapeFullBlock(VoxelShape voxelShape) {
        return f_66983806.getUnchecked(voxelShape);
    }

    @Deprecated
    public final boolean isSolidRender(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.hasAmbientOcclusion() ? isShapeFullBlock(blockState.getOcclusionShape(blockView, blockPos)) : false;
    }

    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return !isShapeFullBlock(blockState.m_61086433(blockView, blockPos)) && blockState.getFluidState().isEmpty();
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
    public boolean isCube(BlockState blockState) {
        return false;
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
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        C_58640458.m_62029002(world, blockPos);
    }

    public int getTickRate(WorldView worldView) {
        return 10;
    }

    @Nullable
    @Deprecated
    public NamedMenuProvider m_68246705(BlockState blockState, World world, BlockPos blockPos) {
        return null;
    }

    @Deprecated
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
    }

    @Deprecated
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (this.hasBlockEntity() && blockState.getBlock() != blockState2.getBlock()) {
            world.removeBlockEntity(blockPos);
        }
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
    public void handleSpecialDrops(BlockState blockState, World world, BlockPos blockPos, ItemStack itemStack) {
    }

    public Identifier getLootTable() {
        if (this.lootTable == null) {
            Identifier identifier = Registry.BLOCK.getKey(this);
            this.lootTable = new Identifier(identifier.getNamespace(), "blocks/" + identifier.getPath());
        }

        return this.lootTable;
    }

    @Deprecated
    public List<ItemStack> getDropItems(BlockState blockState, LootContext.Builder builder) {
        Identifier identifier = this.getLootTable();
        if (identifier == BuiltInLootTables.EMPTY) {
            return Collections.emptyList();
        }

        LootContext lootContext = builder.setParameter(LootContextParameters.BLOCK_STATE, blockState).build(C_70034155.f_02220120);
        ServerWorld serverWorld = lootContext.getWorld();
        LootTable lootTable = serverWorld.getServer().getLootTables().get(identifier);
        return lootTable.m_91464349(lootContext);
    }

    public static List<ItemStack> getDropItems(BlockState blockState, ServerWorld serverWorld, BlockPos blockPos, @Nullable BlockEntity blockEntity) {
        LootContext.Builder builder = new LootContext.Builder(serverWorld)
            .setRandom(serverWorld.random)
            .setParameter(LootContextParameters.POSITION, blockPos)
            .setParameter(LootContextParameters.TOOL, ItemStack.EMPTY)
            .setOptionalParameter(LootContextParameters.BLOCK_ENTITY, blockEntity);
        return blockState.getDropItems(builder);
    }

    public static List<ItemStack> getDropItems(
        BlockState blockState, ServerWorld serverWorld, BlockPos blockPos, @Nullable BlockEntity blockEntity, Entity entity, ItemStack itemStack
    ) {
        LootContext.Builder builder = new LootContext.Builder(serverWorld)
            .setRandom(serverWorld.random)
            .setParameter(LootContextParameters.POSITION, blockPos)
            .setParameter(LootContextParameters.TOOL, itemStack)
            .setParameter(LootContextParameters.THIS_ENTITY, entity)
            .setOptionalParameter(LootContextParameters.BLOCK_ENTITY, blockEntity);
        return blockState.getDropItems(builder);
    }

    public static void dropItems(BlockState blockState, LootContext.Builder builder) {
        ServerWorld serverWorld = builder.getWorld();
        BlockPos blockPos = builder.getParameter(LootContextParameters.POSITION);
        blockState.getDropItems(builder).forEach(itemStack -> dropItem(serverWorld, blockPos, itemStack));
        blockState.handleSpecialDrops(serverWorld, blockPos, ItemStack.EMPTY);
    }

    public static void dropItems(BlockState blockState, World world, BlockPos blockPos) {
        if (world instanceof ServerWorld) {
            getDropItems(blockState, (ServerWorld)world, blockPos, null).forEach(itemStack -> dropItem(world, blockPos, itemStack));
        }

        blockState.handleSpecialDrops(world, blockPos, ItemStack.EMPTY);
    }

    public static void dropItems(BlockState blockState, World world, BlockPos blockPos, @Nullable BlockEntity blockEntity) {
        if (world instanceof ServerWorld) {
            getDropItems(blockState, (ServerWorld)world, blockPos, blockEntity).forEach(itemStack -> dropItem(world, blockPos, itemStack));
        }

        blockState.handleSpecialDrops(world, blockPos, ItemStack.EMPTY);
    }

    public static void dropItems(BlockState blockState, World world, BlockPos blockPos, @Nullable BlockEntity blockEntity, Entity entity, ItemStack itemStack) {
        if (world instanceof ServerWorld) {
            getDropItems(blockState, (ServerWorld)world, blockPos, blockEntity, entity, itemStack).forEach(itemStackx -> dropItem(world, blockPos, itemStackx));
        }

        blockState.handleSpecialDrops(world, blockPos, itemStack);
    }

    public static void dropItem(World world, BlockPos blockPos, ItemStack itemStack) {
        if (!world.isClient && !itemStack.isEmpty() && world.getGameRules().getBoolean(GameRules.DO_TILE_DROPS)) {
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
        if (!world.isClient && world.getGameRules().getBoolean(GameRules.DO_TILE_DROPS)) {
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
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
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
        dropItems(blockState, world, blockPos, blockEntity, playerEntity, itemStack);
    }

    public void onPlaced(World world, BlockPos blockPos, BlockState blockState, @Nullable LivingEntity livingEntity, ItemStack itemStack) {
    }

    public boolean canRespawnIn() {
        return !this.material.isSolid() && !this.material.isLiquid();
    }

    @Environment(EnvType.CLIENT)
    public Text getName() {
        return new TranslatableText(this.getTranslationKey());
    }

    public String getTranslationKey() {
        if (this.key == null) {
            this.key = Utils.makeTranslationKey("block", Registry.BLOCK.getKey(this));
        }

        return this.key;
    }

    @Deprecated
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        return false;
    }

    @Deprecated
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return this.material.getPistonMoveBehavior();
    }

    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        entity.takeFallDamage(f, 1.0F);
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public float getAmbientOcclusionLightLevel(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos)) ? 0.2F : 1.0F;
    }

    public void beforeCollision(BlockView blockView, Entity entity) {
        entity.m_28162558(entity.m_94091929().m_17023014(1.0, 0.0, 1.0));
    }

    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(this));
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this);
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

    public void m_58009607(World world, BlockState blockState, BlockHitResult blockHitResult, Entity entity) {
    }

    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        world.m_92696259(playerEntity, 2001, blockPos, serialize(blockState));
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

    public BlockSounds getSounds(BlockState blockState) {
        return this.sounds;
    }

    @Override
    public Item asItem() {
        if (this.f_31469265 == null) {
            this.f_31469265 = Item.byBlock(this);
        }

        return this.f_31469265;
    }

    public boolean hasDynamicShape() {
        return this.dynamicShape;
    }

    @Override
    public String toString() {
        return "Block{" + Registry.BLOCK.getKey(this) + "}";
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable BlockView blockView, List<Text> list, TooltipFlag tooltipFlag) {
    }

    public static boolean isStone(Block block) {
        return block == Blocks.STONE || block == Blocks.GRANITE || block == Blocks.DIORITE || block == Blocks.ANDESITE;
    }

    public static boolean isDirt(Block block) {
        return block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL;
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
        private Identifier lootTable;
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

        protected Block.Properties m_04992092() {
            this.lootTable = BuiltInLootTables.EMPTY;
            return this;
        }

        public Block.Properties m_99389029(Block block) {
            this.lootTable = block.getLootTable();
            return this;
        }
    }

    public static final class StatePair {
        private final BlockState from;
        private final BlockState to;
        private final Direction dir;

        public StatePair(BlockState blockState, BlockState blockState2, Direction direction) {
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
            int i = this.from.hashCode();
            i = 31 * i + this.to.hashCode();
            return 31 * i + this.dir.hashCode();
        }
    }
}

