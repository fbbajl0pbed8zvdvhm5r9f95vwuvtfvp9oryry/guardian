package net.minecraft.world.level;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;

public interface LevelWriter {
    boolean setBlock(BlockPos var1, BlockState var2, int var3, int var4);

    default boolean setBlock(BlockPos blockPos, BlockState blockState, int i) {
        return this.setBlock(blockPos, blockState, i, 512);
    }

    boolean removeBlock(BlockPos var1, boolean var2);

    default boolean destroyBlock(BlockPos blockPos, boolean bl) {
        return this.destroyBlock(blockPos, bl, (Entity)null);
    }

    default boolean destroyBlock(BlockPos blockPos, boolean bl, @Nullable Entity entity) {
        return this.destroyBlock(blockPos, bl, entity, 512);
    }

    boolean destroyBlock(BlockPos var1, boolean var2, @Nullable Entity var3, int var4);

    default boolean addFreshEntity(Entity entity) {
        return false;
    }
}

