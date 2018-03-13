package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import java.util.Collection;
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
import net.minecraft.block.state.property.Property;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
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

public interface BlockState {
    Collection<Property<?>> properties();

    @Environment(EnvType.CLIENT)
    <T extends Comparable<T>> boolean has(Property<T> property);

    <T extends Comparable<T>> T get(Property<T> property);

    <T extends Comparable<T>, V extends T> BlockState set(Property<T> property, V comparable);

    <T extends Comparable<T>> BlockState next(Property<T> property);

    ImmutableMap<Property<?>, Comparable<?>> values();

    Block getBlock();

    default Material getMaterial() {
        return this.getBlock().getMaterial(this);
    }

    default boolean canSpawn(Entity entity) {
        return this.getBlock().canSpawn(this, entity);
    }

    default boolean propagateSkylight(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().propagatesSkyLight(this, blockView, blockPos);
    }

    default int getOpacity(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOpacity(this, blockView, blockPos);
    }

    default int getLight() {
        return this.getBlock().getLight(this);
    }

    default boolean isAir() {
        return this.getBlock().isAir(this);
    }

    default boolean usesNeighborLight(BlockLightView blockLightView, BlockPos blockPos) {
        return this.getBlock().usesNeighborLight(this, blockLightView, blockPos);
    }

    default MapColor getMapColor(BlockLightView blockLightView, BlockPos blockPos) {
        return this.getBlock().getMapColor(this, blockLightView, blockPos);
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

    default int getSignal(WorldView worldView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getSignal(this, worldView, blockPos, direction);
    }

    default boolean isAnalogSignalSource() {
        return this.getBlock().isAnalogSignalSource(this);
    }

    default int getAnalogSignal(World world, BlockPos blockPos) {
        return this.getBlock().getAnalogSignal(this, world, blockPos);
    }

    default float getMiningSpeed(World world, BlockPos blockPos) {
        return this.getBlock().getMiningTime(this, world, blockPos);
    }

    default float getMiningSpeed(PlayerEntity playerEntity, World world, BlockPos blockPos) {
        return this.getBlock().getMiningSpeed(this, playerEntity, world, blockPos);
    }

    default int getDirectSignal(WorldView worldView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getDirectSignal(this, worldView, blockPos, direction);
    }

    default PistonMoveBehavior getPistonMoveBehavior() {
        return this.getBlock().getPistonMoveBehavior(this);
    }

    default boolean isSolidRender(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().isSolidRender(this, blockView, blockPos);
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

    default VoxelShape getCollisionShape(WorldView worldView, BlockPos blockPos) {
        return this.getBlock().getCollisionShape(this, worldView, blockPos);
    }

    default VoxelShape getOcclusionShape(BlockView blockView, BlockPos blockPos) {
        return this.getBlock().getOcclusionShape(this, blockView, blockPos);
    }

    default VoxelShape getInteractionShape(BlockLightView blockLightView, BlockPos blockPos) {
        return this.getBlock().getInteractionShape(this, blockLightView, blockPos);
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

    default void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        this.getBlock().onRemoved(this, world, blockPos, blockState);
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

    default FaceShape getFaceShape(WorldView worldView, BlockPos blockPos, Direction direction) {
        return this.getBlock().getFaceShape(worldView, this, blockPos, direction);
    }

    default BlockState updateShape(Direction direction, BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, BlockPos blockPos2) {
        return this.getBlock().updateShape(this, direction, blockState, worldAccess, blockPos, blockPos2);
    }

    default boolean canWalkThrough(BlockLightView blockLightView, BlockPos blockPos) {
        return this.getBlock().canWalkThrough(this, blockLightView, blockPos);
    }

    default boolean canBeReplaced(BlockPlaceContext blockPlaceContext) {
        return this.getBlock().canBeReplaced(this, blockPlaceContext);
    }

    default boolean canSurvive(WorldView worldView, BlockPos blockPos) {
        return this.getBlock().canBePlaced(this, worldView, blockPos);
    }

    default boolean needsPostProcessing(WorldView worldView, BlockPos blockPos) {
        return this.getBlock().needsPostProcessing(this, worldView, blockPos);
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
}

