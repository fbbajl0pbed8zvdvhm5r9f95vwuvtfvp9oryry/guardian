package net.minecraft.world;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

public interface ModifiableWorld {
    boolean setBlockState(BlockPos blockPos, BlockState blockState, int i);

    boolean addEntity(Entity entity);

    boolean removeBlock(BlockPos blockPos);

    void setLight(LightType lightType, BlockPos blockPos, int i);

    boolean breakBlock(BlockPos blockPos, boolean bl);
}

