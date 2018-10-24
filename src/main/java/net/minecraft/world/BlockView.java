package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;

public interface BlockView {
    default int getBlockOpacity(int i, int j, int k) {
        return this.getBlockState(i, j, k).getOpacity(this, new BlockPos(i, j, k));
    }

    default int getBlockLight(int i, int j, int k) {
        return this.getBlockState(i, j, k).getLight();
    }

    @Nullable
    BlockEntity getBlockEntity(BlockPos blockPos);

    default BlockState getBlockState(BlockPos blockPos) {
        return this.getBlockState(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    BlockState getBlockState(int i, int j, int k);

    FluidState getFluidState(BlockPos blockPos);

    default int getMaxLight() {
        return 15;
    }

    default int getHeight() {
        return 256;
    }
}

