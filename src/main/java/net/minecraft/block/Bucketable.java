package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public interface Bucketable {
    Fluid takeLiquid(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState);
}

