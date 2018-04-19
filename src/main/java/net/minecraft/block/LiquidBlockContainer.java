package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public interface LiquidBlockContainer {
    boolean canPlaceLiquid(BlockView blockView, BlockPos blockPos, BlockState blockState, Fluid fluid);

    boolean placeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState);
}

