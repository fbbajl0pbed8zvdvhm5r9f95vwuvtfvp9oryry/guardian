package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class GlassBlock extends TransparentBlock {
    public GlassBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean propagatesSkyLight(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return true;
    }

    @Override
    public boolean m_20883305(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }

    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public boolean isSolid(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return false;
    }
}

