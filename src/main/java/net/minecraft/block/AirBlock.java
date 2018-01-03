package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.RayTraceFluidContext;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AirBlock extends Block {
    protected AirBlock() {
        super(Material.AIR, Material.AIR.getColor(), false);
    }

    @Override
    public RenderType getRenderType(BlockState blockState) {
        return RenderType.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return VoxelShapes.empty();
    }

    @Override
    public boolean canRayTrace(BlockState blockState, RayTraceFluidContext rayTraceFluidContext) {
        return false;
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
    }

    @Override
    public boolean isAir(BlockState blockState) {
        return true;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

