package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.EnumMap;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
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
import net.minecraft.block.state.StateDefinition;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TooltipFlag;
import net.minecraft.locale.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Id2ObjectBiMap;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.DefaultedIdRegistry;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Block implements ItemLike {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier AIR_KEY = new Identifier("air");
    public static final DefaultedIdRegistry<Identifier, Block> REGISTRY = new DefaultedIdRegistry<>(AIR_KEY);
    public static final Id2ObjectBiMap<BlockState> STATE_REGISTRY = new Id2ObjectBiMap<>();
    private static final EnumMap<Direction, VoxelShape> f_00356802 = Utils.make(() -> {
        EnumMap<Direction, VoxelShape> enumMap = Maps.newEnumMap(Direction.class);
        enumMap.put(Direction.DOWN, VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0E-5, 1.0));
        enumMap.put(Direction.UP, VoxelShapes.block(0.0, 0.99999, 0.0, 1.0, 1.0, 1.0));
        enumMap.put(Direction.NORTH, VoxelShapes.block(0.0, 0.0, 0.0, 1.0, 1.0, 1.0E-5));
        enumMap.put(Direction.SOUTH, VoxelShapes.block(0.0, 0.0, 0.99999, 1.0, 1.0, 1.0));
        enumMap.put(Direction.WEST, VoxelShapes.block(0.0, 0.0, 0.0, 1.0E-5, 1.0, 1.0));
        enumMap.put(Direction.EAST, VoxelShapes.block(0.99999, 0.0, 0.0, 1.0, 1.0, 1.0));
        return enumMap;
    });
    private CreativeModeTab creativeModeTab;
    protected int opacity;
    protected boolean opaqueCube;
    protected int light;
    protected boolean useNeighborLight;
    protected float miningTime;
    protected float blastResistance;
    protected boolean stats = true;
    protected boolean ticksRandomly;
    protected boolean hasBlockEntity;
    protected BlockSounds sounds = BlockSounds.STONE;
    public float gravity = 1.0F;
    protected final Material material;
    protected final MapColor mapColor;
    public float slipperiness = 0.6F;
    protected final StateDefinition stateDefinition;
    private BlockState defaultState;
    protected final boolean hasCollision;
    public String key;

    public static int getId(Block block) {
        return REGISTRY.getId(block);
    }

    public static int serialize(@Nullable BlockState blockState) {
        if (blockState == null) {
            return 0;
        }

        int i = STATE_REGISTRY.getId(blockState);
        return i == -1 ? 0 : i;
    }

    public static Block byId(int i) {
        return REGISTRY.get(i);
    }

    public static BlockState deserialize(int i) {
        BlockState blockState = STATE_REGISTRY.get(i);
        return blockState == null ? Blocks.AIR.defaultState() : blockState;
    }

    public static Block byItem(@Nullable Item item) {
        return item instanceof BlockItem ? ((BlockItem)item).getBlock() : Blocks.AIR;
    }

    @Nullable
    public static Block byKey(String string) {
        try {
            Identifier identifier = new Identifier(string);
            if (REGISTRY.containsKey(identifier)) {
                return REGISTRY.get(identifier);
            }
        } catch (IllegalArgumentException illegalArgumentException) {
            LOGGER.warn("Invalid blockstate: {}", string, illegalArgumentException);
        }

        return null;
    }

    public static BlockState pushEntitiesUp(BlockState blockState, BlockState blockState2, World world, BlockPos blockPos) {
        VoxelShape voxelShape = VoxelShapes.joinUnoptimized(
                blockState.getCollisionShape(world, blockPos), blockState2.getCollisionShape(world, blockPos), BooleanOp.ONLY_SECOND
            )
            .move(blockPos.getX(), blockPos.getY(), blockPos.getZ());

        for (Entity entity : world.getEntities(null, voxelShape.bounds())) {
            double d = VoxelShapes.m_84966497(Direction.Axis.Y, entity.getShape().moved(0.0, 1.0, 0.0), voxelShape, -1.0);
            entity.teleport(entity.x, entity.y + 1.0 + d, entity.z);
        }

        return blockState2;
    }

    @Deprecated
    public boolean isFullBlock(BlockState blockState) {
        return blockState.getMaterial().isSolidBlocking() && blockState.isCube();
    }

    @Deprecated
    public boolean canSpawn(BlockState blockState, Entity entity) {
        return true;
    }

    @Deprecated
    public int getOpacity(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (this.opacity == -1) {
            return blockState.isSolidRender(worldView, blockPos) ? 255 : 0;
        } else {
            return this.opacity;
        }
    }

    @Deprecated
    public boolean isAir(BlockState blockState) {
        return false;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean isTranslucent(BlockState blockState) {
        return this.opaqueCube;
    }

    @Deprecated
    public int getLight(BlockState blockState) {
        return this.light;
    }

    @Deprecated
    public boolean usesNeighborLight(BlockState blockState) {
        return this.useNeighborLight;
    }

    @Deprecated
    public Material getMaterial(BlockState blockState) {
        return this.material;
    }

    @Deprecated
    public MapColor getMapColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.mapColor;
    }

    @Deprecated
    public void updateNeighborShapes(BlockState blockState, World world, BlockPos blockPos, int i) {
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (Direction direction : Direction.values()) {
                pooledMutable.set(blockPos).move(direction);
                BlockState blockState2 = world.getBlockState(pooledMutable);
                BlockState blockState3 = blockState2.updateShape(direction.getOpposite(), blockState, world, pooledMutable, blockPos);
                updateOrBreak(blockState2, blockState3, world, pooledMutable, i);
            }
        } finally {
            pooledMutable.release();
        }
    }

    public static BlockState updateFromNeighborShapes(BlockState blockState, World world, BlockPos blockPos) {
        BlockState blockState2 = blockState;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (Direction direction : Direction.values()) {
            mutable.set(blockPos).move(direction);
            blockState2 = blockState2.updateShape(direction, world.getBlockState(mutable), world, blockPos, mutable);
        }

        return blockState2;
    }

    protected static void updateOrBreak(BlockState blockState, BlockState blockState2, World world, BlockPos blockPos, int i) {
        if (blockState2 != blockState) {
            if (blockState2.isAir()) {
                if (!world.isClient) {
                    world.breakBlock(blockPos, !world.isClient);
                }
            } else {
                world.setBlockState(blockPos, blockState2, i);
            }
        }
    }

    @Deprecated
    public void updateIndirectNeighborShapes(BlockState blockState, World world, BlockPos blockPos, int i) {
    }

    @Deprecated
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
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

    public Block(Material material, MapColor mapColor) {
        this(material, mapColor, true);
    }

    public Block(Material material, MapColor mapColor, boolean bl) {
        this.material = material;
        this.mapColor = mapColor;
        this.hasCollision = bl;
        this.stateDefinition = this.createStateDefinition();
        this.setDefaultState(this.stateDefinition.any());
        this.opacity = -1;
        this.opaqueCube = !material.isOpaque();
        if (this.opaqueCube) {
            this.useNeighborLight = true;
        }
    }

    protected Block(Material material, boolean bl) {
        this(material, material.getColor(), bl);
    }

    protected Block(Material material) {
        this(material, material.getColor(), true);
    }

    protected Block setSounds(BlockSounds blockSounds) {
        this.sounds = blockSounds;
        return this;
    }

    protected Block setOpacity(int i) {
        if (i == 0) {
            this.useNeighborLight = true;
        }

        this.opacity = i;
        return this;
    }

    protected Block setLight(float f) {
        this.light = (int)(15.0F * f);
        return this;
    }

    protected Block setBlastResistance(float f) {
        this.blastResistance = f * 3.0F;
        return this;
    }

    protected static boolean isExceptionForPlacement(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof LeavesBlock
            || block instanceof TrapdoorBlock
            || block instanceof StainedGlassBlock
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.SEA_LANTERN;
    }

    protected static boolean isExceptionForAttachment(Block block) {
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
        return this.material.blocksMovement() && this.defaultState().isCube();
    }

    @Deprecated
    public boolean isCube(BlockState blockState) {
        return true;
    }

    @Deprecated
    public boolean canWalkThrough(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return !this.material.blocksMovement();
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public boolean hasCustomMiningProgress(BlockState blockState) {
        return false;
    }

    @Deprecated
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.MODEL;
    }

    @Deprecated
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        return this.material.isReplaceable();
    }

    protected Block setStrength(float f) {
        this.miningTime = f;
        if (this.blastResistance < f * 5.0F) {
            this.blastResistance = f * 5.0F;
        }

        return this;
    }

    protected Block setUnbreakable() {
        this.setStrength(-1.0F);
        return this;
    }

    @Deprecated
    public float getMiningTime(BlockState blockState, World world, BlockPos blockPos) {
        return this.miningTime;
    }

    protected Block setTicksRandomly(boolean bl) {
        this.ticksRandomly = bl;
        return this;
    }

    public boolean ticksRandomly() {
        return this.ticksRandomly;
    }

    public boolean hasBlockEntity() {
        return this.hasBlockEntity;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public int getLightColor(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        int i = worldView.getLightColor(blockPos, blockState.getLight());
        if (i == 0 && blockState.getBlock() instanceof SlabBlock) {
            blockPos = blockPos.down();
            blockState = worldView.getBlockState(blockPos);
            return worldView.getLightColor(blockPos, blockState.getLight());
        } else {
            return i;
        }
    }

    @Environment(EnvType.CLIENT)
    public static boolean shouldRender(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        VoxelShape voxelShape = blockState.getOcclusionShape(worldView, blockPos);
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState2 = worldView.getBlockState(blockPos2);
        if (blockState2.shouldRenderFace(blockState, direction)) {
            VoxelShape voxelShape2 = blockState2.getOcclusionShape(worldView, blockPos2);
            return !VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return true;
        }
    }

    @Deprecated
    public boolean shouldNotRender(BlockState blockState, @Nullable BlockState blockState2, @Nullable Direction direction) {
        return this.hasCollision && blockState.getBlock().getRenderLayer() == BlockLayer.SOLID;
    }

    @Deprecated
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.SOLID;
    }

    @Deprecated
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return VoxelShapes.block();
    }

    @Deprecated
    public VoxelShape getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return this.hasCollision ? blockState.getShape(worldView, blockPos) : VoxelShapes.empty();
    }

    @Deprecated
    public VoxelShape getOcclusionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.getShape(worldView, blockPos);
    }

    @Deprecated
    public VoxelShape getInteractionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    @Deprecated
    public final boolean isSolidRender(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        boolean bl = blockState.shouldRenderFace(null, null);
        VoxelShape voxelShape = bl ? blockState.getOcclusionShape(worldView, blockPos) : VoxelShapes.empty();
        return !VoxelShapes.overlap(VoxelShapes.block(), voxelShape, BooleanOp.ONLY_FIRST);
    }

    public boolean canRayTrace(BlockState blockState, boolean bl) {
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

    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
    }

    @Environment(EnvType.CLIENT)
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
    }

    @Deprecated
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
    }

    public int getTickRate(World world) {
        return 10;
    }

    @Deprecated
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
    }

    @Deprecated
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
    }

    public int getBaseDropCount(BlockState blockState, Random random) {
        return 1;
    }

    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return this;
    }

    @Deprecated
    public float getMiningSpeed(BlockState blockState, PlayerEntity playerEntity, World world, BlockPos blockPos) {
        float f = blockState.getMiningSpeed(world, blockPos);
        if (f < 0.0F) {
            return 0.0F;
        } else {
            return !playerEntity.canMineBlock(blockState)
                ? playerEntity.getMiningSpeed(blockState) / f / 100.0F
                : playerEntity.getMiningSpeed(blockState) / f / 30.0F;
        }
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

    public float getBlastResistance(Entity entity) {
        return this.blastResistance / 5.0F;
    }

    @Nullable
    public static HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        HitResult hitResult = VoxelShapes.m_78713367(blockState.getShape(world, blockPos), vec3d, vec3d2, blockPos);
        if (hitResult != null) {
            HitResult hitResult2 = VoxelShapes.m_78713367(blockState.getInteractionShape(world, blockPos), vec3d, vec3d2, blockPos);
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
    public boolean canBePlaced(BlockState blockState, World world, BlockPos blockPos) {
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

    public Vec3d applyMaterialDrag(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
        return vec3d;
    }

    @Deprecated
    public int getSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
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
    public int getDirectSignal(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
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
        return this.defaultState().isCube() && !this.hasBlockEntity;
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

    @Environment(EnvType.CLIENT)
    public String getName() {
        return I18n.translate(this.getTranslationKey());
    }

    public String getTranslationKey() {
        if (this.key == null) {
            Identifier identifier = REGISTRY.getKey(this);
            this.key = "block." + identifier.getNamespace() + '.' + identifier.getPath().replace('/', '.');
        }

        return this.key;
    }

    @Deprecated
    public boolean doEvent(BlockState blockState, World world, BlockPos blockPos, int i, int j) {
        return false;
    }

    protected Block disableStats() {
        this.stats = false;
        return this;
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

    public void beforeCollision(World world, Entity entity) {
        entity.velocityY = 0.0;
    }

    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return new ItemStack(this);
    }

    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        defaultedList.add(new ItemStack(this));
    }

    public CreativeModeTab getCreativeModeTab() {
        return this.creativeModeTab;
    }

    public Block setCreativeModeTab(CreativeModeTab creativeModeTab) {
        this.creativeModeTab = creativeModeTab;
        return this;
    }

    public void beforeMinedByPlayer(World world, BlockPos blockPos, BlockState blockState, PlayerEntity playerEntity) {
        world.doEvent(playerEntity, 2001, blockPos, serialize(blockState));
    }

    public void randomPrecipitationTick(World world, BlockPos blockPos) {
    }

    public boolean acceptsImmediateTicks() {
        return true;
    }

    public boolean shouldDropItemsOnExplosion(Explosion explosion) {
        return true;
    }

    public boolean is(Block block) {
        return this == block;
    }

    public static boolean areEqual(Block block, Block block2) {
        if (block == null || block2 == null) {
            return false;
        } else {
            return block == block2 ? true : block.is(block2);
        }
    }

    @Deprecated
    public boolean isAnalogSignalSource(BlockState blockState) {
        return false;
    }

    @Deprecated
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return 0;
    }

    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this);
    }

    public StateDefinition stateDefinition() {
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
    public Vec3d getOffset(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block.OffsetType offsetType = this.getOffsetType();
        if (offsetType == Block.OffsetType.NONE) {
            return Vec3d.ZERO;
        }

        long l = MathHelper.hashCode(blockPos.getX(), 0, blockPos.getZ());
        return new Vec3d(
            ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5,
            offsetType == Block.OffsetType.XYZ ? ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.2 : 0.0,
            ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5
        );
    }

    public BlockSounds getSounds() {
        return this.sounds;
    }

    @Override
    public Item asItem() {
        return Item.byBlock(this);
    }

    @Override
    public String toString() {
        return "Block{" + REGISTRY.getKey(this) + "}";
    }

    public static boolean isStone(Block block) {
        return block == Blocks.STONE
            || block == Blocks.GRANITE
            || block == Blocks.POLISHED_GRANITE
            || block == Blocks.DIORITE
            || block == Blocks.POLISHED_DIORITE
            || block == Blocks.ANDESITE
            || block == Blocks.POLISHED_ANDESITE;
    }

    @Environment(EnvType.CLIENT)
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
    }

    public static boolean isDirt(Block block) {
        return block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL;
    }

    public static boolean isAnvil(Block block) {
        return block == Blocks.ANVIL || block == Blocks.CHIPPED_ANVIL || block == Blocks.DAMAGED_ANVIL;
    }

    public static void init() {
        AirBlock airBlock = new AirBlock();
        register(AIR_KEY, airBlock);
        Block block = new StoneBlock(Material.STONE, MapColor.STONE)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("stone", block);
        register(
            "granite",
            new Block(Material.STONE, MapColor.DIRT)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "polished_granite",
            new Block(Material.STONE, MapColor.DIRT)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "diorite",
            new Block(Material.STONE, MapColor.QUARTZ)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "polished_diorite",
            new Block(Material.STONE, MapColor.QUARTZ)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "andesite",
            new Block(Material.STONE, MapColor.STONE)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "polished_andesite",
            new Block(Material.STONE, MapColor.STONE)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("grass_block", new GrassBlock().setStrength(0.6F).setSounds(BlockSounds.GRASS));
        register(
            "dirt", new Block(Material.DIRT, MapColor.DIRT).setStrength(0.5F).setSounds(BlockSounds.GRAVEL).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "coarse_dirt",
            new Block(Material.DIRT, MapColor.DIRT).setStrength(0.5F).setSounds(BlockSounds.GRAVEL).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "podzol",
            new PodzolBlock(Material.DIRT, MapColor.SPRUCE).setStrength(0.5F).setSounds(BlockSounds.GRAVEL).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        Block block2 = new Block(Material.STONE)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("cobblestone", block2);
        Block block3 = new Block(Material.WOOD, MapColor.WOOD)
            .setStrength(2.0F)
            .setBlastResistance(5.0F)
            .setSounds(BlockSounds.WOOD)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block4 = new Block(Material.WOOD, MapColor.SPRUCE)
            .setStrength(2.0F)
            .setBlastResistance(5.0F)
            .setSounds(BlockSounds.WOOD)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block5 = new Block(Material.WOOD, MapColor.SAND)
            .setStrength(2.0F)
            .setBlastResistance(5.0F)
            .setSounds(BlockSounds.WOOD)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block6 = new Block(Material.WOOD, MapColor.DIRT)
            .setStrength(2.0F)
            .setBlastResistance(5.0F)
            .setSounds(BlockSounds.WOOD)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block7 = new Block(Material.WOOD, MapColor.ORANGE)
            .setStrength(2.0F)
            .setBlastResistance(5.0F)
            .setSounds(BlockSounds.WOOD)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block8 = new Block(Material.WOOD, MapColor.BROWN)
            .setStrength(2.0F)
            .setBlastResistance(5.0F)
            .setSounds(BlockSounds.WOOD)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("oak_planks", block3);
        register("spruce_planks", block4);
        register("birch_planks", block5);
        register("jungle_planks", block6);
        register("acacia_planks", block7);
        register("dark_oak_planks", block8);
        Block block9 = new SaplingBlock(new OakTreeGenerator()).setStrength(0.0F).setSounds(BlockSounds.GRASS).setCreativeModeTab(CreativeModeTab.DECORATIONS);
        Block block10 = new SaplingBlock(new SpruceTreeGenerator())
            .setStrength(0.0F)
            .setSounds(BlockSounds.GRASS)
            .setCreativeModeTab(CreativeModeTab.DECORATIONS);
        Block block11 = new SaplingBlock(new BirchTreeGenerator())
            .setStrength(0.0F)
            .setSounds(BlockSounds.GRASS)
            .setCreativeModeTab(CreativeModeTab.DECORATIONS);
        Block block12 = new SaplingBlock(new JungleTreeGenerator())
            .setStrength(0.0F)
            .setSounds(BlockSounds.GRASS)
            .setCreativeModeTab(CreativeModeTab.DECORATIONS);
        Block block13 = new SaplingBlock(new AcaciaTreeGenerator())
            .setStrength(0.0F)
            .setSounds(BlockSounds.GRASS)
            .setCreativeModeTab(CreativeModeTab.DECORATIONS);
        Block block14 = new SaplingBlock(new DarkOakTreeGenerator())
            .setStrength(0.0F)
            .setSounds(BlockSounds.GRASS)
            .setCreativeModeTab(CreativeModeTab.DECORATIONS);
        register("oak_sapling", block9);
        register("spruce_sapling", block10);
        register("birch_sapling", block11);
        register("jungle_sapling", block12);
        register("acacia_sapling", block13);
        register("dark_oak_sapling", block14);
        register(
            "bedrock",
            new BedrockBlock(Material.STONE)
                .setUnbreakable()
                .setBlastResistance(6000000.0F)
                .setSounds(BlockSounds.STONE)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("flowing_water", new FlowingLiquidBlock(Material.WATER).setStrength(100.0F).setOpacity(3).disableStats());
        register("water", new LiquidSourceBlock(Material.WATER).setStrength(100.0F).setOpacity(3).disableStats());
        register("flowing_lava", new FlowingLiquidBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).disableStats());
        register("lava", new LiquidSourceBlock(Material.LAVA).setStrength(100.0F).setLight(1.0F).disableStats());
        register(
            "sand",
            new SandBlock(Material.SAND, MapColor.SAND, -2370656)
                .setStrength(0.5F)
                .setSounds(BlockSounds.SAND)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_sand",
            new SandBlock(Material.SAND, MapColor.ORANGE, -5679071)
                .setStrength(0.5F)
                .setSounds(BlockSounds.SAND)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("gravel", new GravelBlock().setStrength(0.6F).setSounds(BlockSounds.GRAVEL));
        register("gold_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register("iron_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register("coal_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register(
            "oak_log",
            new AbstractLogBlock(Material.WOOD, MapColor.SPRUCE, MapColor.WOOD)
                .setStrength(2.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "spruce_log",
            new AbstractLogBlock(Material.WOOD, MapColor.BROWN, MapColor.SPRUCE)
                .setStrength(2.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "birch_log",
            new AbstractLogBlock(Material.WOOD, MapColor.QUARTZ, MapColor.SAND)
                .setStrength(2.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "jungle_log",
            new AbstractLogBlock(Material.WOOD, MapColor.SPRUCE, MapColor.DIRT)
                .setStrength(2.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "acacia_log",
            new AbstractLogBlock(Material.WOOD, MapColor.STONE, MapColor.ORANGE)
                .setStrength(2.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "dark_oak_log",
            new AbstractLogBlock(Material.WOOD, MapColor.BROWN, MapColor.BROWN)
                .setStrength(2.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "oak_bark",
            new Block(Material.WOOD, MapColor.WOOD).setStrength(2.0F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "spruce_bark",
            new Block(Material.WOOD, MapColor.SPRUCE).setStrength(2.0F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "birch_bark",
            new Block(Material.WOOD, MapColor.SAND).setStrength(2.0F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "jungle_bark",
            new Block(Material.WOOD, MapColor.DIRT).setStrength(2.0F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "acacia_bark",
            new Block(Material.WOOD, MapColor.ORANGE).setStrength(2.0F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "dark_oak_bark",
            new Block(Material.WOOD, MapColor.BROWN).setStrength(2.0F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "oak_leaves",
            new LeavesBlock()
                .setStrength(0.2F)
                .setOpacity(1)
                .setTicksRandomly(true)
                .setSounds(BlockSounds.GRASS)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "spruce_leaves",
            new LeavesBlock()
                .setStrength(0.2F)
                .setOpacity(1)
                .setTicksRandomly(true)
                .setSounds(BlockSounds.GRASS)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "birch_leaves",
            new LeavesBlock()
                .setStrength(0.2F)
                .setOpacity(1)
                .setTicksRandomly(true)
                .setSounds(BlockSounds.GRASS)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "jungle_leaves",
            new LeavesBlock()
                .setStrength(0.2F)
                .setOpacity(1)
                .setTicksRandomly(true)
                .setSounds(BlockSounds.GRASS)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "acacia_leaves",
            new LeavesBlock()
                .setStrength(0.2F)
                .setOpacity(1)
                .setTicksRandomly(true)
                .setSounds(BlockSounds.GRASS)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "dark_oak_leaves",
            new LeavesBlock()
                .setStrength(0.2F)
                .setOpacity(1)
                .setTicksRandomly(true)
                .setSounds(BlockSounds.GRASS)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("sponge", new SpongeBlock(Material.SPONGE).setStrength(0.6F).setSounds(BlockSounds.GRASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS));
        register(
            "wet_sponge",
            new WetSpongeBlock(Material.SPONGE).setStrength(0.6F).setSounds(BlockSounds.GRASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("glass", new GlassBlock(Material.GLASS, false).setStrength(0.3F).setSounds(BlockSounds.GLASS));
        register("lapis_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register(
            "lapis_block",
            new Block(Material.IRON, MapColor.LAPIS)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("dispenser", new DispenserBlock().setStrength(3.5F).setSounds(BlockSounds.STONE));
        Block block15 = new Block(Material.STONE, MapColor.SAND)
            .setSounds(BlockSounds.STONE)
            .setStrength(0.8F)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("sandstone", block15);
        register(
            "chiseled_sandstone",
            new Block(Material.STONE, MapColor.SAND).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cut_sandstone",
            new Block(Material.STONE, MapColor.SAND).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("note_block", new NoteBlock().setSounds(BlockSounds.WOOD).setStrength(0.8F));
        register("white_bed", new BedBlock(DyeColor.WHITE).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("orange_bed", new BedBlock(DyeColor.ORANGE).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("magenta_bed", new BedBlock(DyeColor.MAGENTA).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "light_blue_bed", new BedBlock(DyeColor.LIGHT_BLUE).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("yellow_bed", new BedBlock(DyeColor.YELLOW).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("lime_bed", new BedBlock(DyeColor.LIME).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("pink_bed", new BedBlock(DyeColor.PINK).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("gray_bed", new BedBlock(DyeColor.GRAY).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("light_gray_bed", new BedBlock(DyeColor.SILVER).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("cyan_bed", new BedBlock(DyeColor.CYAN).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("purple_bed", new BedBlock(DyeColor.PURPLE).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("blue_bed", new BedBlock(DyeColor.BLUE).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("brown_bed", new BedBlock(DyeColor.BROWN).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("green_bed", new BedBlock(DyeColor.GREEN).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("red_bed", new BedBlock(DyeColor.RED).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("black_bed", new BedBlock(DyeColor.BLACK).setSounds(BlockSounds.WOOD).setStrength(0.2F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("powered_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL));
        register("detector_rail", new DetectorRailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL));
        register("sticky_piston", new PistonBaseBlock(true));
        register("cobweb", new CobwebBlock().setOpacity(1).setStrength(4.0F));
        Block block16 = new TallPlantBlock(Material.REPLACEABLE_PLANT).setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block17 = new TallPlantBlock(Material.REPLACEABLE_PLANT).setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block18 = new DeadBushBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        register("grass", block16);
        register("fern", block17);
        register("dead_bush", block18);
        register("piston", new PistonBaseBlock(false));
        register("piston_head", new PistonHeadBlock());
        register(
            "white_wool",
            new Block(Material.WOOL, MapColor.WHITE).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "orange_wool",
            new Block(Material.WOOL, MapColor.ORANGE).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "magenta_wool",
            new Block(Material.WOOL, MapColor.MAGENTA).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_blue_wool",
            new Block(Material.WOOL, MapColor.LIGHT_BLUE).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "yellow_wool",
            new Block(Material.WOOL, MapColor.YELLOW).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "lime_wool",
            new Block(Material.WOOL, MapColor.LIME).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "pink_wool",
            new Block(Material.WOOL, MapColor.PINK).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "gray_wool",
            new Block(Material.WOOL, MapColor.GRAY).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_gray_wool",
            new Block(Material.WOOL, MapColor.LIGHT_GRAY).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cyan_wool",
            new Block(Material.WOOL, MapColor.CYAN).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "purple_wool",
            new Block(Material.WOOL, MapColor.PURPLE).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "blue_wool",
            new Block(Material.WOOL, MapColor.BLUE).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "brown_wool",
            new Block(Material.WOOL, MapColor.BROWN).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "green_wool",
            new Block(Material.WOOL, MapColor.GREEN).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_wool",
            new Block(Material.WOOL, MapColor.RED).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "black_wool",
            new Block(Material.WOOL, MapColor.BLACK).setStrength(0.8F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("moving_piston", new MovingBlock());
        Block block19 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block20 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block21 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block22 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block23 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block24 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block25 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block26 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block27 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        Block block28 = new FlowerBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        register("dandelion", block19);
        register("poppy", block20);
        register("blue_orchid", block21);
        register("allium", block22);
        register("azure_bluet", block23);
        register("red_tulip", block24);
        register("orange_tulip", block25);
        register("white_tulip", block26);
        register("pink_tulip", block27);
        register("oxeye_daisy", block28);
        Block block29 = new MushroomPlantBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).setLight(0.125F);
        Block block30 = new MushroomPlantBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS);
        register("brown_mushroom", block29);
        register("red_mushroom", block30);
        register(
            "gold_block",
            new Block(Material.IRON, MapColor.GOLD)
                .setStrength(3.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "iron_block",
            new Block(Material.IRON, MapColor.IRON)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        Block block31 = new Block(Material.STONE, MapColor.RED)
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("bricks", block31);
        register("tnt", new TntBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register("bookshelf", new BookshelfBlock().setStrength(1.5F).setSounds(BlockSounds.WOOD));
        register(
            "mossy_cobblestone",
            new Block(Material.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("obsidian", new ObsidianBlock().setStrength(50.0F).setBlastResistance(2000.0F).setSounds(BlockSounds.STONE));
        register("torch", new TorchBlock().setStrength(0.0F).setLight(0.9375F).setSounds(BlockSounds.WOOD));
        register("wall_torch", new WallTorchBlock().setStrength(0.0F).setLight(0.9375F).setSounds(BlockSounds.WOOD));
        register("fire", new FireBlock().setStrength(0.0F).setLight(1.0F).setSounds(BlockSounds.CLOTH).disableStats());
        register("mob_spawner", new MobSpawnerBlock().setStrength(5.0F).setSounds(BlockSounds.METAL).disableStats());
        register("oak_stairs", new StairsBlock(block3.defaultState()));
        register("chest", new ChestBlock().setStrength(2.5F).setSounds(BlockSounds.WOOD));
        register(
            "redstone_wire", new RedstoneWireBlock().setStrength(0.0F).setSounds(BlockSounds.STONE).disableStats().setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register("diamond_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register(
            "diamond_block",
            new Block(Material.IRON, MapColor.DIAMOND)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("crafting_table", new CraftingTableBlock().setStrength(2.5F).setSounds(BlockSounds.WOOD));
        register("wheat", new WheatBlock());
        Block block32 = new FarmlandBlock().setStrength(0.6F).setSounds(BlockSounds.GRAVEL).setCreativeModeTab(CreativeModeTab.DECORATIONS);
        register("farmland", block32);
        register("furnace", new FurnaceBlock().setStrength(3.5F).setSounds(BlockSounds.STONE).setLight(0.875F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("sign", new StandingSignBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("oak_door", new DoorBlock(Material.WOOD, block3.mapColor).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("ladder", new LadderBlock().setStrength(0.4F).setSounds(BlockSounds.LADDER));
        register("rail", new RailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL));
        register("cobblestone_stairs", new StairsBlock(block2.defaultState()));
        register("wall_sign", new WallSignBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("lever", new LeverBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register(
            "stone_pressure_plate",
            new PressurePlateBlock(Material.STONE, Material.STONE.getColor(), PressurePlateBlock.ActivationRule.MOBS)
                .setStrength(0.5F)
                .setSounds(BlockSounds.STONE)
        );
        register("iron_door", new DoorBlock(Material.IRON, MapColor.IRON).setStrength(5.0F).setSounds(BlockSounds.METAL).disableStats());
        register(
            "oak_pressure_plate",
            new PressurePlateBlock(Material.WOOD, block3.mapColor, PressurePlateBlock.ActivationRule.EVERYTHING).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register(
            "spruce_pressure_plate",
            new PressurePlateBlock(Material.WOOD, block4.mapColor, PressurePlateBlock.ActivationRule.EVERYTHING).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register(
            "birch_pressure_plate",
            new PressurePlateBlock(Material.WOOD, block5.mapColor, PressurePlateBlock.ActivationRule.EVERYTHING).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register(
            "jungle_pressure_plate",
            new PressurePlateBlock(Material.WOOD, block6.mapColor, PressurePlateBlock.ActivationRule.EVERYTHING).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register(
            "acacia_pressure_plate",
            new PressurePlateBlock(Material.WOOD, block7.mapColor, PressurePlateBlock.ActivationRule.EVERYTHING).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register(
            "dark_oak_pressure_plate",
            new PressurePlateBlock(Material.WOOD, block8.mapColor, PressurePlateBlock.ActivationRule.EVERYTHING).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register(
            "redstone_ore",
            new RedstoneOreBlock()
                .setLight(0.625F)
                .setStrength(3.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "redstone_torch",
            new RedstoneTorchBlock().setStrength(0.0F).setLight(0.5F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register(
            "redstone_wall_torch",
            new RedstoneWallTorchBlock().setStrength(0.0F).setLight(0.5F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register("stone_button", new StoneButtonBlock().setStrength(0.5F).setSounds(BlockSounds.STONE));
        register("snow", new SnowLayerBlock().setStrength(0.1F).setSounds(BlockSounds.SNOW));
        register("ice", new IceBlock().setStrength(0.5F).setOpacity(3).setSounds(BlockSounds.GLASS));
        register("snow_block", new SnowBlock().setStrength(0.2F).setSounds(BlockSounds.SNOW));
        Block block33 = new CactusBlock().setStrength(0.4F).setSounds(BlockSounds.CLOTH);
        register("cactus", block33);
        register("clay", new ClayBlock().setStrength(0.6F).setSounds(BlockSounds.GRAVEL));
        register("sugar_cane", new SugarCaneBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS).disableStats().setCreativeModeTab(CreativeModeTab.MATERIALS));
        register("jukebox", new JukeboxBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE));
        register("oak_fence", new FenceBlock(Material.WOOD, block3.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        GrowableBlock growableBlock = (GrowableBlock)new PumpkinBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD);
        register("pumpkin", growableBlock);
        register("netherrack", new NetherrackBlock().setStrength(0.4F).setSounds(BlockSounds.STONE));
        register("soul_sand", new SoulSandBlock().setStrength(0.5F).setSounds(BlockSounds.SAND));
        register("glowstone", new GlowstoneBlock(Material.GLASS).setStrength(0.3F).setSounds(BlockSounds.GLASS).setLight(1.0F));
        register("portal", new PortalBlock().setStrength(-1.0F).setSounds(BlockSounds.GLASS).setLight(0.75F));
        register("carved_pumpkin", new CarvedPumpkinBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD));
        register("jack_o_lantern", new CarvedPumpkinBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD).setLight(1.0F));
        register("cake", new CakeBlock().setStrength(0.5F).setSounds(BlockSounds.CLOTH).disableStats().setCreativeModeTab(CreativeModeTab.FOOD));
        register("repeater", new RepeaterBlock().setStrength(0.0F).setSounds(BlockSounds.WOOD).disableStats());
        register(
            "white_stained_glass",
            new StainedGlassBlock(DyeColor.WHITE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "orange_stained_glass",
            new StainedGlassBlock(DyeColor.ORANGE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "magenta_stained_glass",
            new StainedGlassBlock(DyeColor.MAGENTA).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_blue_stained_glass",
            new StainedGlassBlock(DyeColor.LIGHT_BLUE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "yellow_stained_glass",
            new StainedGlassBlock(DyeColor.YELLOW).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "lime_stained_glass",
            new StainedGlassBlock(DyeColor.LIME).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "pink_stained_glass",
            new StainedGlassBlock(DyeColor.PINK).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "gray_stained_glass",
            new StainedGlassBlock(DyeColor.GRAY).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_gray_stained_glass",
            new StainedGlassBlock(DyeColor.SILVER).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cyan_stained_glass",
            new StainedGlassBlock(DyeColor.CYAN).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "purple_stained_glass",
            new StainedGlassBlock(DyeColor.PURPLE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "blue_stained_glass",
            new StainedGlassBlock(DyeColor.BLUE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "brown_stained_glass",
            new StainedGlassBlock(DyeColor.BROWN).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "green_stained_glass",
            new StainedGlassBlock(DyeColor.GREEN).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_stained_glass",
            new StainedGlassBlock(DyeColor.RED).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "black_stained_glass",
            new StainedGlassBlock(DyeColor.BLACK).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("oak_trapdoor", new TrapdoorBlock(Material.WOOD, MapColor.WOOD).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("spruce_trapdoor", new TrapdoorBlock(Material.WOOD, MapColor.SPRUCE).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("birch_trapdoor", new TrapdoorBlock(Material.WOOD, MapColor.SAND).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("jungle_trapdoor", new TrapdoorBlock(Material.WOOD, MapColor.DIRT).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("acacia_trapdoor", new TrapdoorBlock(Material.WOOD, MapColor.ORANGE).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("dark_oak_trapdoor", new TrapdoorBlock(Material.WOOD, MapColor.BROWN).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        Block block34 = new Block(Material.STONE)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block35 = new Block(Material.STONE)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block36 = new Block(Material.STONE)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        Block block37 = new Block(Material.STONE)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("infested_stone", new InfestedBlock(block).setStrength(0.75F).setStrength(0.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("infested_cobblestone", new InfestedBlock(block2).setStrength(0.75F).setStrength(0.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("infested_stone_bricks", new InfestedBlock(block34).setStrength(0.75F).setStrength(0.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("infested_mossy_stone_bricks", new InfestedBlock(block35).setStrength(0.75F).setStrength(0.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "infested_cracked_stone_bricks", new InfestedBlock(block36).setStrength(0.75F).setStrength(0.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "infested_chiseled_stone_bricks", new InfestedBlock(block37).setStrength(0.75F).setStrength(0.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("stone_bricks", block34);
        register("mossy_stone_bricks", block35);
        register("cracked_stone_bricks", block36);
        register("chiseled_stone_bricks", block37);
        Block block38 = new MushroomBlock(Material.WOOD, MapColor.DIRT, block29);
        register("brown_mushroom_block", block38.setStrength(0.2F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        Block block39 = new MushroomBlock(Material.WOOD, MapColor.RED, block30);
        register("red_mushroom_block", block39.setStrength(0.2F).setSounds(BlockSounds.WOOD).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "mushroom_stem",
            new MushroomBlock(Material.WOOD, MapColor.WHITE_TERRACOTTA, null)
                .setStrength(0.2F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("iron_bars", new IronBarsBlock(Material.IRON).setStrength(5.0F).setBlastResistance(10.0F).setSounds(BlockSounds.METAL));
        register("glass_pane", new GlassPaneBlock(Material.GLASS).setStrength(0.3F).setSounds(BlockSounds.GLASS));
        GrowableBlock growableBlock2 = (GrowableBlock)new MelonBlock().setStrength(1.0F).setSounds(BlockSounds.WOOD);
        register("melon_block", growableBlock2);
        register("attached_pumpkin_stem", new AttachedPlantStem(growableBlock).setStrength(0.0F).setSounds(BlockSounds.WOOD));
        register("attached_melon_stem", new AttachedPlantStem(growableBlock2).setStrength(0.0F).setSounds(BlockSounds.WOOD));
        register("pumpkin_stem", new StemBlock(growableBlock).setStrength(0.0F).setSounds(BlockSounds.WOOD));
        register("melon_stem", new StemBlock(growableBlock2).setStrength(0.0F).setSounds(BlockSounds.WOOD));
        register("vine", new VineBlock().setStrength(0.2F).setSounds(BlockSounds.GRASS));
        register("oak_fence_gate", new FenceGateBlock(block3.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("brick_stairs", new StairsBlock(block31.defaultState()));
        register("stone_brick_stairs", new StairsBlock(block34.defaultState()));
        register("mycelium", new MyceliumBlock().setStrength(0.6F).setSounds(BlockSounds.GRASS));
        register("lily_pad", new LilyPadBlock().setStrength(0.0F).setSounds(BlockSounds.GRASS));
        Block block40 = new NetherBrickBlock()
            .setStrength(2.0F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("nether_bricks", block40);
        register("nether_brick_fence", new FenceBlock(Material.STONE, MapColor.NETHER).setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE));
        register("nether_brick_stairs", new StairsBlock(block40.defaultState()));
        register("nether_wart", new NetherWartBlock());
        register("enchanting_table", new EnchantingTableBlock().setStrength(5.0F).setBlastResistance(2000.0F));
        register("brewing_stand", new BrewingStandBlock().setStrength(0.5F).setLight(0.125F).setCreativeModeTab(CreativeModeTab.BREWING));
        register("cauldron", new CauldronBlock().setStrength(2.0F).setCreativeModeTab(CreativeModeTab.BREWING));
        register("end_portal", new EndPortalBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        register(
            "end_portal_frame",
            new EndPortalFrameBlock()
                .setSounds(BlockSounds.GLASS)
                .setLight(0.125F)
                .setStrength(-1.0F)
                .setBlastResistance(6000000.0F)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "end_stone",
            new Block(Material.STONE, MapColor.SAND)
                .setStrength(3.0F)
                .setBlastResistance(15.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("dragon_egg", new DragonEggBlock().setStrength(3.0F).setBlastResistance(15.0F).setSounds(BlockSounds.STONE).setLight(0.125F));
        register(
            "redstone_lamp", new RedstoneLampBlock().setLight(1.0F).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register("cocoa", new CocoaBlock().setStrength(0.2F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("sandstone_stairs", new StairsBlock(block15.defaultState()));
        register("emerald_ore", new OreBlock().setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register("ender_chest", new EnderChestBlock().setStrength(22.5F).setBlastResistance(1000.0F).setSounds(BlockSounds.STONE).setLight(0.5F));
        TripwireHookBlock tripwireHookBlock = new TripwireHookBlock();
        register("tripwire_hook", tripwireHookBlock);
        register("tripwire", new TripwireBlock(tripwireHookBlock).setCreativeModeTab(CreativeModeTab.MATERIALS));
        register(
            "emerald_block",
            new Block(Material.IRON, MapColor.EMERALD)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("spruce_stairs", new StairsBlock(block4.defaultState()));
        register("birch_stairs", new StairsBlock(block5.defaultState()));
        register("jungle_stairs", new StairsBlock(block6.defaultState()));
        register("command_block", new CommandBlock(MapColor.BROWN).setUnbreakable().setBlastResistance(6000000.0F));
        register("beacon", new BeaconBlock().setLight(1.0F));
        register(
            "cobblestone_wall",
            new WallBlock(block2.material)
                .setStrength(block2.miningTime)
                .setBlastResistance(block2.blastResistance / 3.0F)
                .setSounds(block2.sounds)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "mossy_cobblestone_wall",
            new WallBlock(block2.material)
                .setStrength(block2.miningTime)
                .setBlastResistance(block2.blastResistance / 3.0F)
                .setSounds(block2.sounds)
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("flower_pot", new FlowerPotBlock(airBlock).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "potted_oak_sapling", new FlowerPotBlock(block9).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_spruce_sapling", new FlowerPotBlock(block10).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_birch_sapling", new FlowerPotBlock(block11).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_jungle_sapling", new FlowerPotBlock(block12).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_acacia_sapling", new FlowerPotBlock(block13).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_dark_oak_sapling",
            new FlowerPotBlock(block14).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("potted_fern", new FlowerPotBlock(block17).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("potted_dandelion", new FlowerPotBlock(block19).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("potted_poppy", new FlowerPotBlock(block20).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "potted_blue_orchid", new FlowerPotBlock(block21).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("potted_allium", new FlowerPotBlock(block22).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "potted_azure_bluet", new FlowerPotBlock(block23).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("potted_red_tulip", new FlowerPotBlock(block24).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "potted_orange_tulip", new FlowerPotBlock(block25).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_white_tulip", new FlowerPotBlock(block26).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_pink_tulip", new FlowerPotBlock(block27).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_oxeye_daisy", new FlowerPotBlock(block28).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_red_mushroom", new FlowerPotBlock(block30).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "potted_brown_mushroom", new FlowerPotBlock(block29).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("potted_dead_bush", new FlowerPotBlock(block18).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("potted_cactus", new FlowerPotBlock(block33).setStrength(0.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("carrots", new CarrotsBlock());
        register("potatoes", new PotatoesBlock());
        register("oak_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register("spruce_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register("birch_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register("jungle_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register("acacia_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register("dark_oak_button", new WoodenButtonBlock().setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register(
            "skeleton_wall_skull",
            new WallSkullBlock(FloorSkullBlock.Types.SKELETON).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "skeleton_skull",
            new FloorSkullBlock(FloorSkullBlock.Types.SKELETON).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "wither_skeleton_wall_skull",
            new WitherWallSkullBlock().setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "wither_skeleton_skull", new WitherFloorSkullBlock().setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "zombie_wall_head",
            new WallSkullBlock(FloorSkullBlock.Types.ZOMBIE).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "zombie_head",
            new FloorSkullBlock(FloorSkullBlock.Types.ZOMBIE).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("player_wall_head", new PlayerWallSkullBlock().setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("player_head", new PlayerFloorSkullBlock().setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "creeper_wall_head",
            new WallSkullBlock(FloorSkullBlock.Types.CREEPER).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "creeper_head",
            new FloorSkullBlock(FloorSkullBlock.Types.CREEPER).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "dragon_wall_head",
            new WallSkullBlock(FloorSkullBlock.Types.DRAGON).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "dragon_head",
            new FloorSkullBlock(FloorSkullBlock.Types.DRAGON).setStrength(1.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "anvil",
            new AnvilBlock().setStrength(5.0F).setSounds(BlockSounds.ANVIL).setBlastResistance(2000.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "chipped_anvil",
            new AnvilBlock().setStrength(5.0F).setSounds(BlockSounds.ANVIL).setBlastResistance(2000.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "damaged_anvil",
            new AnvilBlock().setStrength(5.0F).setSounds(BlockSounds.ANVIL).setBlastResistance(2000.0F).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("trapped_chest", new TrappedChestBlock().setStrength(2.5F).setSounds(BlockSounds.WOOD));
        register(
            "light_weighted_pressure_plate", new WeightedPressurePlateBlock(Material.IRON, 15, MapColor.GOLD).setStrength(0.5F).setSounds(BlockSounds.WOOD)
        );
        register("heavy_weighted_pressure_plate", new WeightedPressurePlateBlock(Material.IRON, 150).setStrength(0.5F).setSounds(BlockSounds.WOOD));
        register("comparator", new ComparatorBlock().setStrength(0.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("daylight_detector", new DaylightDetectorBlock());
        register(
            "redstone_block",
            new RedstoneBlock(Material.IRON, MapColor.LAVA)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.METAL)
                .setCreativeModeTab(CreativeModeTab.REDSTONE)
        );
        register("nether_quartz_ore", new OreBlock(MapColor.NETHER).setStrength(3.0F).setBlastResistance(5.0F).setSounds(BlockSounds.STONE));
        register("hopper", new HopperBlock().setStrength(3.0F).setBlastResistance(8.0F).setSounds(BlockSounds.METAL));
        Block block41 = new Block(Material.STONE, MapColor.QUARTZ)
            .setSounds(BlockSounds.STONE)
            .setStrength(0.8F)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("quartz_block", block41);
        register(
            "chiseled_quartz_block",
            new Block(Material.STONE, MapColor.QUARTZ).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "quartz_pillar",
            new AxisBlock(Material.STONE, MapColor.QUARTZ).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("quartz_stairs", new StairsBlock(block41.defaultState()));
        register("activator_rail", new PoweredRailBlock().setStrength(0.7F).setSounds(BlockSounds.METAL));
        register("dropper", new DropperBlock().setStrength(3.5F).setSounds(BlockSounds.STONE));
        register(
            "white_terracotta",
            new Block(Material.STONE, MapColor.WHITE_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "orange_terracotta",
            new Block(Material.STONE, MapColor.ORANGE_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "magenta_terracotta",
            new Block(Material.STONE, MapColor.MAGENTA_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_blue_terracotta",
            new Block(Material.STONE, MapColor.LIGHT_BLUE_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "yellow_terracotta",
            new Block(Material.STONE, MapColor.YELLOW_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "lime_terracotta",
            new Block(Material.STONE, MapColor.LIME_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "pink_terracotta",
            new Block(Material.STONE, MapColor.PINK_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "gray_terracotta",
            new Block(Material.STONE, MapColor.GRAY_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_gray_terracotta",
            new Block(Material.STONE, MapColor.LIGHT_GRAY_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cyan_terracotta",
            new Block(Material.STONE, MapColor.CYAN_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "purple_terracotta",
            new Block(Material.STONE, MapColor.PURPLE_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "blue_terracotta",
            new Block(Material.STONE, MapColor.BLUE_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "brown_terracotta",
            new Block(Material.STONE, MapColor.BROWN_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "green_terracotta",
            new Block(Material.STONE, MapColor.GREEN_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_terracotta",
            new Block(Material.STONE, MapColor.RED_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "black_terracotta",
            new Block(Material.STONE, MapColor.BLACK_TERRACOTTA)
                .setStrength(1.25F)
                .setBlastResistance(7.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "white_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.WHITE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "orange_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.ORANGE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "magenta_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.MAGENTA).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_blue_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.LIGHT_BLUE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "yellow_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.YELLOW).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "lime_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.LIME).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "pink_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.PINK).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "gray_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.GRAY).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_gray_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.SILVER).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "cyan_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.CYAN).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "purple_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.PURPLE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "blue_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.BLUE).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "brown_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.BROWN).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "green_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.GREEN).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "red_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.RED).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "black_stained_glass_pane",
            new StainedGlassPaneBlock(DyeColor.BLACK).setStrength(0.3F).setSounds(BlockSounds.GLASS).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("acacia_stairs", new StairsBlock(block7.defaultState()));
        register("dark_oak_stairs", new StairsBlock(block8.defaultState()));
        register("slime_block", new SlimeBlock().setSounds(BlockSounds.SLIME));
        register("barrier", new BarrierBlock());
        register("iron_trapdoor", new TrapdoorBlock(Material.IRON).setStrength(5.0F).setSounds(BlockSounds.METAL).disableStats());
        register(
            "prismarine",
            new Block(Material.STONE, MapColor.CYAN)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "prismarine_bricks",
            new Block(Material.STONE, MapColor.DIAMOND)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "dark_prismarine",
            new Block(Material.STONE, MapColor.DIAMOND)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("sea_lantern", new SeaLanternBlock(Material.GLASS).setStrength(0.3F).setSounds(BlockSounds.GLASS).setLight(1.0F));
        register("hay_block", new HayBlock().setStrength(0.5F).setSounds(BlockSounds.GRASS).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS));
        register("white_carpet", new CarpetBlock(DyeColor.WHITE).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "orange_carpet", new CarpetBlock(DyeColor.ORANGE).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "magenta_carpet", new CarpetBlock(DyeColor.MAGENTA).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_blue_carpet",
            new CarpetBlock(DyeColor.LIGHT_BLUE).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "yellow_carpet", new CarpetBlock(DyeColor.YELLOW).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("lime_carpet", new CarpetBlock(DyeColor.LIME).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("pink_carpet", new CarpetBlock(DyeColor.PINK).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("gray_carpet", new CarpetBlock(DyeColor.GRAY).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "light_gray_carpet",
            new CarpetBlock(DyeColor.SILVER).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("cyan_carpet", new CarpetBlock(DyeColor.CYAN).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register(
            "purple_carpet", new CarpetBlock(DyeColor.PURPLE).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register("blue_carpet", new CarpetBlock(DyeColor.BLUE).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("brown_carpet", new CarpetBlock(DyeColor.BROWN).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("green_carpet", new CarpetBlock(DyeColor.GREEN).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("red_carpet", new CarpetBlock(DyeColor.RED).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("black_carpet", new CarpetBlock(DyeColor.BLACK).setStrength(0.1F).setSounds(BlockSounds.CLOTH).setCreativeModeTab(CreativeModeTab.DECORATIONS));
        register("terracotta", new HardenedClayBlock().setStrength(1.25F).setBlastResistance(7.0F).setSounds(BlockSounds.STONE));
        register(
            "coal_block",
            new Block(Material.STONE, MapColor.BLACK)
                .setStrength(5.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("packed_ice", new PackedIceBlock().setStrength(0.5F).setSounds(BlockSounds.GLASS));
        register("sunflower", new TallFlowerBlock(Material.REPLACEABLE_PLANT).setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register("lilac", new TallFlowerBlock(Material.REPLACEABLE_PLANT).setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register("rose_bush", new TallFlowerBlock(Material.REPLACEABLE_PLANT).setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register("peony", new TallFlowerBlock(Material.REPLACEABLE_PLANT).setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register("tall_grass", new DoublePlantBlock(Material.REPLACEABLE_PLANT, block16).setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register("large_fern", new DoublePlantBlock(Material.REPLACEABLE_PLANT, block17).setStrength(0.0F).setSounds(BlockSounds.GRASS));
        register(
            "white_banner",
            new StandingBannerBlock(DyeColor.WHITE)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "orange_banner",
            new StandingBannerBlock(DyeColor.ORANGE)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "magenta_banner",
            new StandingBannerBlock(DyeColor.MAGENTA)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_blue_banner",
            new StandingBannerBlock(DyeColor.LIGHT_BLUE)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "yellow_banner",
            new StandingBannerBlock(DyeColor.YELLOW)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "lime_banner",
            new StandingBannerBlock(DyeColor.LIME).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "pink_banner",
            new StandingBannerBlock(DyeColor.PINK).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "gray_banner",
            new StandingBannerBlock(DyeColor.GRAY).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_gray_banner",
            new StandingBannerBlock(DyeColor.SILVER)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "cyan_banner",
            new StandingBannerBlock(DyeColor.CYAN).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "purple_banner",
            new StandingBannerBlock(DyeColor.PURPLE)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "blue_banner",
            new StandingBannerBlock(DyeColor.BLUE).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "brown_banner",
            new StandingBannerBlock(DyeColor.BROWN)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "green_banner",
            new StandingBannerBlock(DyeColor.GREEN)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "red_banner",
            new StandingBannerBlock(DyeColor.RED).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "black_banner",
            new StandingBannerBlock(DyeColor.BLACK)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "white_wall_banner",
            new WallBannerBlock(DyeColor.WHITE).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "orange_wall_banner",
            new WallBannerBlock(DyeColor.ORANGE).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "magenta_wall_banner",
            new WallBannerBlock(DyeColor.MAGENTA).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_blue_wall_banner",
            new WallBannerBlock(DyeColor.LIGHT_BLUE)
                .setStrength(1.0F)
                .setSounds(BlockSounds.WOOD)
                .disableStats()
                .setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "yellow_wall_banner",
            new WallBannerBlock(DyeColor.YELLOW).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "lime_wall_banner",
            new WallBannerBlock(DyeColor.LIME).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "pink_wall_banner",
            new WallBannerBlock(DyeColor.PINK).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "gray_wall_banner",
            new WallBannerBlock(DyeColor.GRAY).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_gray_wall_banner",
            new WallBannerBlock(DyeColor.SILVER).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "cyan_wall_banner",
            new WallBannerBlock(DyeColor.CYAN).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "purple_wall_banner",
            new WallBannerBlock(DyeColor.PURPLE).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "blue_wall_banner",
            new WallBannerBlock(DyeColor.BLUE).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "brown_wall_banner",
            new WallBannerBlock(DyeColor.BROWN).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "green_wall_banner",
            new WallBannerBlock(DyeColor.GREEN).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "red_wall_banner",
            new WallBannerBlock(DyeColor.RED).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "black_wall_banner",
            new WallBannerBlock(DyeColor.BLACK).setStrength(1.0F).setSounds(BlockSounds.WOOD).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        Block block42 = new Block(Material.STONE, MapColor.ORANGE)
            .setSounds(BlockSounds.STONE)
            .setStrength(0.8F)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("red_sandstone", block42);
        register(
            "chiseled_red_sandstone",
            new Block(Material.STONE, MapColor.ORANGE).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cut_red_sandstone",
            new Block(Material.STONE, MapColor.ORANGE).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("red_sandstone_stairs", new StairsBlock(block42.defaultState()));
        register(
            "oak_slab",
            new SlabBlock(Material.WOOD, MapColor.WOOD)
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "spruce_slab",
            new SlabBlock(Material.WOOD, MapColor.SPRUCE)
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "birch_slab",
            new SlabBlock(Material.WOOD, MapColor.SAND)
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "jungle_slab",
            new SlabBlock(Material.WOOD, MapColor.DIRT)
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "acacia_slab",
            new SlabBlock(Material.WOOD, MapColor.ORANGE)
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "dark_oak_slab",
            new SlabBlock(Material.WOOD, MapColor.BROWN)
                .setStrength(2.0F)
                .setBlastResistance(5.0F)
                .setSounds(BlockSounds.WOOD)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "stone_slab",
            new SlabBlock(Material.STONE, MapColor.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "sandstone_slab",
            new SlabBlock(Material.STONE, MapColor.SAND)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "petrified_oak_slab",
            new SlabBlock(Material.STONE, MapColor.WOOD)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cobblestone_slab",
            new SlabBlock(Material.STONE, MapColor.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "brick_slab",
            new SlabBlock(Material.STONE, MapColor.RED)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "stone_brick_slab",
            new SlabBlock(Material.STONE, MapColor.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "nether_brick_slab",
            new SlabBlock(Material.STONE, MapColor.NETHER)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "quartz_slab",
            new SlabBlock(Material.STONE, MapColor.QUARTZ)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_sandstone_slab",
            new SlabBlock(Material.STONE, MapColor.ORANGE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "purpur_slab",
            new SlabBlock(Material.STONE, MapColor.MAGENTA)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "smooth_stone",
            new Block(Material.STONE, MapColor.STONE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "smooth_sandstone",
            new Block(Material.STONE, MapColor.SAND)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "smooth_quartz",
            new Block(Material.STONE, MapColor.QUARTZ)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "smooth_red_sandstone",
            new Block(Material.STONE, MapColor.ORANGE)
                .setStrength(2.0F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("spruce_fence_gate", new FenceGateBlock(block4.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("birch_fence_gate", new FenceGateBlock(block5.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("jungle_fence_gate", new FenceGateBlock(block6.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("acacia_fence_gate", new FenceGateBlock(block7.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("dark_oak_fence_gate", new FenceGateBlock(block8.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("spruce_fence", new FenceBlock(Material.WOOD, block4.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("birch_fence", new FenceBlock(Material.WOOD, block5.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("jungle_fence", new FenceBlock(Material.WOOD, block6.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("acacia_fence", new FenceBlock(Material.WOOD, block7.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("dark_oak_fence", new FenceBlock(Material.WOOD, block8.mapColor).setStrength(2.0F).setBlastResistance(5.0F).setSounds(BlockSounds.WOOD));
        register("spruce_door", new DoorBlock(Material.WOOD, MapColor.IRON).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("birch_door", new DoorBlock(Material.WOOD, MapColor.IRON).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("jungle_door", new DoorBlock(Material.WOOD, MapColor.IRON).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("acacia_door", new DoorBlock(Material.WOOD, MapColor.IRON).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("dark_oak_door", new DoorBlock(Material.WOOD, MapColor.IRON).setStrength(3.0F).setSounds(BlockSounds.WOOD).disableStats());
        register("end_rod", new EndRodBlock().setStrength(0.0F).setLight(0.9375F).setSounds(BlockSounds.WOOD));
        ChorusPlantBlock chorusPlantBlock = (ChorusPlantBlock)new ChorusPlantBlock().setStrength(0.4F).setSounds(BlockSounds.WOOD);
        register("chorus_plant", chorusPlantBlock);
        register("chorus_flower", new ChorusFlowerBlock(chorusPlantBlock).setStrength(0.4F).setSounds(BlockSounds.WOOD));
        Block block43 = new Block(Material.STONE, MapColor.MAGENTA)
            .setStrength(1.5F)
            .setBlastResistance(10.0F)
            .setSounds(BlockSounds.STONE)
            .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        register("purpur_block", block43);
        register(
            "purpur_pillar",
            new AxisBlock(Material.STONE, MapColor.MAGENTA)
                .setStrength(1.5F)
                .setBlastResistance(10.0F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("purpur_stairs", new StairsBlock(block43.defaultState()));
        register(
            "end_stone_bricks",
            new Block(Material.STONE, MapColor.SAND).setSounds(BlockSounds.STONE).setStrength(0.8F).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("beetroots", new BeetrootsBlock());
        Block block44 = new GrassPathBlock().setStrength(0.65F).setSounds(BlockSounds.GRASS).disableStats().setCreativeModeTab(CreativeModeTab.DECORATIONS);
        register("grass_path", block44);
        register("end_gateway", new EndGatewayBlock(Material.PORTAL).setStrength(-1.0F).setBlastResistance(6000000.0F));
        register("repeating_command_block", new CommandBlock(MapColor.PURPLE).setUnbreakable().setBlastResistance(6000000.0F));
        register("chain_command_block", new CommandBlock(MapColor.GREEN).setUnbreakable().setBlastResistance(6000000.0F));
        register("frosted_ice", new FrostedIceBlock().setStrength(0.5F).setOpacity(3).setSounds(BlockSounds.GLASS));
        register("magma_block", new MagmaBlock().setStrength(0.5F).setSounds(BlockSounds.STONE));
        register(
            "nether_wart_block",
            new Block(Material.GRASS, MapColor.RED).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS).setStrength(1.0F).setSounds(BlockSounds.WOOD)
        );
        register(
            "red_nether_bricks",
            new NetherBrickBlock().setStrength(2.0F).setBlastResistance(10.0F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("bone_block", new BoneBlock());
        register("structure_void", new StructureVoidBlock());
        register("observer", new ObserverBlock().setStrength(3.0F));
        register("white_shulker_box", new ShulkerBoxBlock(DyeColor.WHITE).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("orange_shulker_box", new ShulkerBoxBlock(DyeColor.ORANGE).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("magenta_shulker_box", new ShulkerBoxBlock(DyeColor.MAGENTA).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("light_blue_shulker_box", new ShulkerBoxBlock(DyeColor.LIGHT_BLUE).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("yellow_shulker_box", new ShulkerBoxBlock(DyeColor.YELLOW).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("lime_shulker_box", new ShulkerBoxBlock(DyeColor.LIME).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("pink_shulker_box", new ShulkerBoxBlock(DyeColor.PINK).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("gray_shulker_box", new ShulkerBoxBlock(DyeColor.GRAY).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("light_gray_shulker_box", new ShulkerBoxBlock(DyeColor.SILVER).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("cyan_shulker_box", new ShulkerBoxBlock(DyeColor.CYAN).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("purple_shulker_box", new ShulkerBoxBlock(DyeColor.PURPLE).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("blue_shulker_box", new ShulkerBoxBlock(DyeColor.BLUE).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("brown_shulker_box", new ShulkerBoxBlock(DyeColor.BROWN).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("green_shulker_box", new ShulkerBoxBlock(DyeColor.GREEN).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("red_shulker_box", new ShulkerBoxBlock(DyeColor.RED).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register("black_shulker_box", new ShulkerBoxBlock(DyeColor.BLACK).setStrength(2.0F).setSounds(BlockSounds.STONE));
        register(
            "white_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.WHITE).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "orange_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.ORANGE).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "magenta_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.MAGENTA).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_blue_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.LIGHT_BLUE).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "yellow_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.YELLOW).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "lime_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.LIME).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "pink_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.PINK).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "gray_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.GRAY).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "light_gray_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.SILVER).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "cyan_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.CYAN).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "purple_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.PURPLE).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "blue_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.BLUE).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "brown_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.BROWN).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "green_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.GREEN).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "red_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.RED).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "black_glazed_terracotta",
            new GlazedTerracottaBlock(DyeColor.BLACK).setStrength(1.4F).setSounds(BlockSounds.STONE).setCreativeModeTab(CreativeModeTab.DECORATIONS)
        );
        register(
            "white_concrete",
            new Block(Material.STONE, DyeColor.WHITE.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "orange_concrete",
            new Block(Material.STONE, DyeColor.ORANGE.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "magenta_concrete",
            new Block(Material.STONE, DyeColor.MAGENTA.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_blue_concrete",
            new Block(Material.STONE, DyeColor.LIGHT_BLUE.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "yellow_concrete",
            new Block(Material.STONE, DyeColor.YELLOW.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "lime_concrete",
            new Block(Material.STONE, DyeColor.LIME.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "pink_concrete",
            new Block(Material.STONE, DyeColor.PINK.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "gray_concrete",
            new Block(Material.STONE, DyeColor.GRAY.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_gray_concrete",
            new Block(Material.STONE, DyeColor.SILVER.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cyan_concrete",
            new Block(Material.STONE, DyeColor.CYAN.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "purple_concrete",
            new Block(Material.STONE, DyeColor.PURPLE.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "blue_concrete",
            new Block(Material.STONE, DyeColor.BLUE.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "brown_concrete",
            new Block(Material.STONE, DyeColor.BROWN.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "green_concrete",
            new Block(Material.STONE, DyeColor.GREEN.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_concrete",
            new Block(Material.STONE, DyeColor.RED.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "black_concrete",
            new Block(Material.STONE, DyeColor.BLACK.getMapColor())
                .setStrength(1.8F)
                .setSounds(BlockSounds.STONE)
                .setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "white_concrete_powder",
            new ConcretePowderBlock(DyeColor.WHITE).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "orange_concrete_powder",
            new ConcretePowderBlock(DyeColor.ORANGE).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "magenta_concrete_powder",
            new ConcretePowderBlock(DyeColor.MAGENTA).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_blue_concrete_powder",
            new ConcretePowderBlock(DyeColor.LIGHT_BLUE).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "yellow_concrete_powder",
            new ConcretePowderBlock(DyeColor.YELLOW).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "lime_concrete_powder",
            new ConcretePowderBlock(DyeColor.LIME).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "pink_concrete_powder",
            new ConcretePowderBlock(DyeColor.PINK).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "gray_concrete_powder",
            new ConcretePowderBlock(DyeColor.GRAY).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "light_gray_concrete_powder",
            new ConcretePowderBlock(DyeColor.SILVER).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "cyan_concrete_powder",
            new ConcretePowderBlock(DyeColor.CYAN).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "purple_concrete_powder",
            new ConcretePowderBlock(DyeColor.PURPLE).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "blue_concrete_powder",
            new ConcretePowderBlock(DyeColor.BLUE).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "brown_concrete_powder",
            new ConcretePowderBlock(DyeColor.BROWN).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "green_concrete_powder",
            new ConcretePowderBlock(DyeColor.GREEN).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "red_concrete_powder",
            new ConcretePowderBlock(DyeColor.RED).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register(
            "black_concrete_powder",
            new ConcretePowderBlock(DyeColor.BLACK).setStrength(0.5F).setSounds(BlockSounds.SAND).setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS)
        );
        register("structure_block", new StructureBlock().setUnbreakable().setBlastResistance(6000000.0F));
        REGISTRY.validate();

        for (Block block45 : REGISTRY) {
            for (BlockState blockState : block45.stateDefinition().all()) {
                STATE_REGISTRY.put(blockState);
            }
        }
    }

    private static void register(Identifier identifier, Block block) {
        REGISTRY.put(identifier, block);
    }

    private static void register(String string, Block block) {
        register(new Identifier(string), block);
    }

    public enum OffsetType {
        NONE,
        XZ,
        XYZ;
    }
}

