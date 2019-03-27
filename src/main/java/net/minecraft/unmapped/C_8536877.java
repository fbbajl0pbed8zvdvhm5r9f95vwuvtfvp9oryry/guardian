package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.TransparentBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public abstract class C_8536877 extends TransparentBlock {
    protected C_8536877(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean m_9148842(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean isSolid(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public boolean canSpawn(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityType<?> entityType) {
        return false;
    }
}

