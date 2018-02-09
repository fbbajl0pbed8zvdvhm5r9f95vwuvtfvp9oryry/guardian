package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public interface BlockView {
    @Nullable
    BlockEntity getBlockEntity(BlockPos blockPos);

    @Nullable
    BlockState getBlockState(BlockPos blockPos);

    default int getMaxLight() {
        return 15;
    }
}

