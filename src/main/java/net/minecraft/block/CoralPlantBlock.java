package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class CoralPlantBlock extends PlantBlock {
    protected CoralPlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean canBePlacedOn(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return blockState.isSolid();
    }

    @Override
    public FluidState getFluidState(BlockState blockState) {
        return Fluids.EMPTY.createState(8, false, true);
    }

    @Override
    public boolean canBePlaced(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        Block block = worldView.getBlockState(blockPos.up()).getBlock();
        BlockPos blockPos2 = blockPos.down();
        return this.canBePlacedOn(worldView.getBlockState(blockPos2), worldView, blockPos2) && block == Blocks.WATER;
    }
}

