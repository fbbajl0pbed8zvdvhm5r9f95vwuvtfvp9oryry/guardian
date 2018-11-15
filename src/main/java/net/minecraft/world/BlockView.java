package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;

public interface BlockView {
    default int getBlockLight(BlockPos blockPos) {
        return this.getBlockState(blockPos).getLight();
    }

    @Nullable
    BlockEntity getBlockEntity(BlockPos blockPos);

    BlockState getBlockState(BlockPos blockPos);

    FluidState getFluidState(BlockPos blockPos);

    default int getMaxLight() {
        return 15;
    }

    default int getHeight() {
        return 256;
    }
}

