package net.minecraft.block;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CoralPlantBlock extends Block {
    protected CoralPlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        World world = blockPlaceContext.getWorld();
        BlockState blockState = world.getBlockState(blockPos);
        FluidState fluidState = blockState.getFluidState();
        return fluidState.getFluid() == Fluids.EMPTY && fluidState.isFalling() && world.getBlockState(blockPos.down()).isSolid()
            ? super.getPlacementState(blockPlaceContext)
            : null;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

