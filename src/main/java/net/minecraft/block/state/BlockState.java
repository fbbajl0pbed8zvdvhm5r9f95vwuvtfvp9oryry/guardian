package net.minecraft.block.state;

import it.unimi.dsi.fastutil.objects.Object2ByteMap;
import it.unimi.dsi.fastutil.objects.Object2ByteOpenHashMap;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.FaceShape;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.State;
import net.minecraft.tag.Tag;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public interface BlockState extends State<BlockState> {
    ThreadLocal<Object2ByteMap<BlockState>> PROPAGATE_SKYLIGHT_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteOpenHashMap<BlockState> object2ByteOpenHashMap = new Object2ByteOpenHashMap<>();
        object2ByteOpenHashMap.defaultReturnValue((byte)127);
        return object2ByteOpenHashMap;
    });
    ThreadLocal<Object2ByteMap<BlockState>> OPACITY_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteOpenHashMap<BlockState> object2ByteOpenHashMap = new Object2ByteOpenHashMap<>();
        object2ByteOpenHashMap.defaultReturnValue((byte)127);
        return object2ByteOpenHashMap;
    });
    ThreadLocal<Object2ByteMap<BlockState>> OPAQUE_CACHE = ThreadLocal.withInitial(() -> {
        Object2ByteOpenHashMap<BlockState> object2ByteOpenHashMap = new Object2ByteOpenHashMap<>();
        object2ByteOpenHashMap.defaultReturnValue((byte)127);
        return object2ByteOpenHashMap;
    });

    Block getBlock();

    default Material getMaterial() {
        return this.getBlock().getMaterial(this);
    }

    default boolean canSpawn(Entity entity) {
        return this.getBlock().canSpawn(this, entity);
    }

    default boolean propagateSkylight(BlockView blockView, BlockPos blockPos) {
        Block block = this.getBlock();
        Object2ByteMap<BlockState> object2ByteMap = block.hasDynamicShape() ? null : PROPAGATE_SKYLIGHT_CACHE.get();
        if (object2ByteMap != null) {
            byte b = object2ByteMap.getByte(this);
            if (b != object2ByteMap.defaultReturnValue()) {
                return b != 0;
            }
        }

        boolean bl = block.propagatesSkyLight(this, blockView, blockPos);
        if (object2ByteMap != null) {
            object2ByteMap.put(this, (byte)(bl ? 1 : 0));
        }

        return bl;
    }

    default int getOpacity(BlockView blockView, BlockPos blockPos) {
        Block block = this.getBlock();
        Object2ByteMap<BlockState> object2ByteMap = block.hasDynamicShape() ? null : OPACITY_CACHE.get();
        if (object2ByteMap != null) {
            byte b = object2ByteMap.getByte(this);
            if (b != object2ByteMap.defaultReturnValue()) {
                return b;
            }
        }

        int i = block.getOpacity(this, blockView, blockPos);
        if (object2ByteMap != null) {
            object2ByteMap.put(this, (byte)Math.min(i, blockView.getMaxLight()));
        }

        return i;
    }

    default int getLight() {
        return this.getBlock().getLight(this);
    }

    default boolean isAir() {
        return this.getBlock().isAir(this);
    }

    default boolean usesNeighborLight(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().usesNeighborLight(this, blockView, blockPos);
    }

    default MapColor getMapColor(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getMapColor(this, blockView, blockPos);
    }

    default BlockState rotate(BlockRotation blockRotation) {
        return this.getBlock().rotate(this, blockRotation);
    }

    default BlockState mirror(BlockMirror blockMirror) {
        return this.getBlock().mirror(this, blockMirror);
    }

    default boolean isCube() {
        return this.getBlock().isCube(this);
    }

    @Environment(EnvType.CLIENT)
    default boolean hasCustomMiningProgress() {
        return this.getBlock().hasCustomMiningProgress(this);
    }

    default RenderType getRenderType() {
        return this.getBlock().getRenderType(this);
    }

    default boolean blocksAmbientLight() {
        return this.getBlock().blocksAmbientLight(this);
    }

    @Environment(EnvType.CLIENT)
    default int getLightColor(BlockLightView blockLightView, BlockPos blockPos) {
        return this.getBlock().getLightColor(this, blockLightView, blockPos);
    }

    @Environment(EnvType.CLIENT)
    default float getAmbientOcclusionLightLevel() {
        return this.getBlock().getAmbientOcclusionLightLevel(this);
    }

    default boolean isSolid() {
        return this.getBlock().isSolid(this);
    }

    default boolean isSignalSource() {
        return this.getBlock().isSignalSource(this);
    }

    default int getSignal(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getSignal(this, blockView, blockPos, direction);
    }

    default boolean isAnalogSignalSource() {
        return this.getBlock().isAnalogSignalSource(this);
    }

    default int getAnalogSignal(World world, BlockPos blockPos) {
        return this.getBlock().getAnalogSignal(this, world, blockPos);
    }

    default float getMiningSpeed(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getMiningTime(this, blockView, blockPos);
    }

    default float getMiningSpeed(PlayerEntity playerEntity, BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getMiningSpeed(this, playerEntity, blockView, blockPos);
    }

    default int getDirectSignal(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getDirectSignal(this, blockView, blockPos, direction);
    }

    default PistonMoveBehavior getPistonMoveBehavior() {
        return this.getBlock().getPistonMoveBehavior(this);
    }

    default boolean isSolidRender(BlockView blockView, BlockPos blockPos) {
        Block block = this.getBlock();
        Object2ByteMap<BlockState> object2ByteMap = block.hasDynamicShape() ? null : OPAQUE_CACHE.get();
        if (object2ByteMap != null) {
            byte b = object2ByteMap.getByte(this);
            if (b != object2ByteMap.defaultReturnValue()) {
                return b != 0;
            }
        }

        boolean bl = block.isSolidRender(this, blockView, blockPos);
        if (object2ByteMap != null) {
            object2ByteMap.put(this, (byte)(bl ? 1 : 0));
        }

        return bl;
    }

    default boolean hasAmbientOcclusion() {
        return this.getBlock().hasAmbientOcclusion(this);
    }

    default VoxelShape getShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getShape(this, blockView, blockPos);
    }

    @Environment(EnvType.CLIENT)
    default boolean shouldNotRender(BlockState blockState, Direction direction) {
        return this.getBlock().shouldNotRender(this, blockState, direction);
    }

    default VoxelShape getCollisionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getCollisionShape(this, blockView, blockPos);
    }

    default VoxelShape getOcclusionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOcclusionShape(this, blockView, blockPos);
    }

    default VoxelShape getInteractionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getInteractionShape(this, blockView, blockPos);
    }

    default boolean isFullBlock() {
        return this.getBlock().isFullBlock(this);
    }

    default Vec3d getOffset(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOffset(this, blockView, blockPos);
    }

    default boolean doEvent(World world, BlockPos blockPos, int i, int j) {
        return this.getBlock().doEvent(this, world, blockPos, i, j);
    }

    default void neighborChanged(World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.getBlock().neighborChanged(this, world, blockPos, block, blockPos2);
    }

    default void updateNeighborShapes(WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.getBlock().updateNeighborShapes(this, worldAccess, blockPos, i);
    }

    default void updateIndirectNeighborShapes(WorldAccess worldAccess, BlockPos blockPos, int i) {
        this.getBlock().updateIndirectNeighborShapes(this, worldAccess, blockPos, i);
    }

    default void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.getBlock().onAdded(this, world, blockPos, blockState);
    }

    default void onRemoved(World world, BlockPos blockPos, BlockState blockState, boolean bl) {
        this.getBlock().onRemoved(this, world, blockPos, blockState, bl);
    }

    default void tick(World world, BlockPos blockPos, Random random) {
        this.getBlock().tick(this, world, blockPos, random);
    }

    default void randomTick(World world, BlockPos blockPos, Random random) {
        this.getBlock().randomTick(this, world, blockPos, random);
    }

    default void onEntityCollision(World world, BlockPos blockPos, Entity entity) {
        this.getBlock().onEntityCollision(this, world, blockPos, entity);
    }

    default void dropItems(World world, BlockPos blockPos, int i) {
        this.dropItems(world, blockPos, 1.0F, i);
    }

    default void dropItems(World world, BlockPos blockPos, float f, int i) {
        this.getBlock().dropItems(this, world, blockPos, f, i);
    }

    default boolean use(
        World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        return this.getBlock().use(this, world, blockPos, playerEntity, interactionHand, direction, f, g, h);
    }

    default void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.getBlock().startMining(this, world, blockPos, playerEntity);
    }

    default boolean isViewBlocking() {
        return this.getBlock().isViewBlocking(this);
    }

    default FaceShape getFaceShape(BlockView blockView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getFaceShape(blockView, this, blockPos, direction);
    }

    default BlockState updateShape(Direction direction, BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2) {
        return this.getBlock().updateShape(this, direction, blockState, worldAccess, blockPos, blockPos2);
    }

    default boolean canWalkThrough(BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return this.getBlock().canWalkThrough(this, blockView, blockPos, entityNavigationType);
    }

    default boolean canBeReplaced(BlockPlaceContext blockPlaceContext) {
        return this.getBlock().canBeReplaced(this, blockPlaceContext);
    }

    default boolean canSurvive(WorldView worldView, BlockPos blockPos) {
        return this.getBlock().canBePlaced(this, worldView, blockPos);
    }

    default boolean needsPostProcessing(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().needsPostProcessing(this, blockView, blockPos);
    }

    default boolean is(Tag<Block> tag) {
        return this.getBlock().is(tag);
    }

    default FluidState getFluidState() {
        return this.getBlock().getFluidState(this);
    }

    default boolean ticksRandomly() {
        return this.getBlock().ticksRandomly(this);
    }

    @Environment(EnvType.CLIENT)
    default long getSeed(BlockPos blockPos) {
        return this.getBlock().getSeed(this, blockPos);
    }
}

