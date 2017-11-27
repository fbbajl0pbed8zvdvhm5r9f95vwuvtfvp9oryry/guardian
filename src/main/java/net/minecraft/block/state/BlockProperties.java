package net.minecraft.block.state;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.FaceShape;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public interface BlockProperties {
    Material getMaterial();

    boolean isOpaque();

    boolean canSpawn(Entity entity);

    int getOpacity();

    int getLight();

    @Environment(EnvType.CLIENT)
    boolean isTranslucent();

    boolean isAir();

    boolean usesNeighborLight();

    MapColor getMapColor(WorldView worldView, BlockPos blockPos);

    BlockState rotate(BlockRotation blockRotation);

    BlockState mirror(BlockMirror blockMirror);

    boolean isCube();

    @Environment(EnvType.CLIENT)
    boolean hasCustomMiningProgress();

    RenderType getRenderType();

    boolean blocksAmbientLight();

    @Environment(EnvType.CLIENT)
    int getLightColor(WorldView worldView, BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    float getAmbientOcclusionLight();

    boolean isSolid();

    boolean isSignalSource();

    int getSignal(WorldView worldView, BlockPos blockPos, Direction direction);

    boolean isAnalogSignalSource();

    int getAnalogSignal(World world, BlockPos blockPos);

    float getMiningSpeed(World world, BlockPos blockPos);

    float getMiningSpeed(PlayerEntity playerEntity, World world, BlockPos blockPos);

    int getDirectSignal(WorldView worldView, BlockPos blockPos, Direction direction);

    PistonMoveBehavior getPistonMoveBehavior();

    VoxelShape getShape(WorldView worldView, BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    boolean shouldRenderFace(WorldView worldView, BlockPos blockPos, Direction direction);

    boolean isSolidRender();

    VoxelShape getCollisionShape(WorldView worldView, BlockPos blockPos);

    @Environment(EnvType.CLIENT)
    VoxelShape getOcclusionShape(WorldView worldView, BlockPos blockPos);

    VoxelShape getInteractionShape(WorldView worldView, BlockPos blockPos);

    HitResult rayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2);

    boolean isFullBlock();

    Vec3d getOffset(WorldView worldView, BlockPos blockPos);

    boolean isViewBlocking();

    FaceShape getFaceShape(WorldView worldView, BlockPos blockPos, Direction direction);

    BlockState updateShape(Direction direction, BlockState blockState, World world, BlockPos blockPos, BlockPos blockPos2);

    boolean canWalkThrough(WorldView worldView, BlockPos blockPos);

    boolean canBeReplaced(BlockPlaceContext blockPlaceContext);

    boolean getOutlineShape(World world, BlockPos blockPos);
}

