package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.Direction;

public class TransparentBlock extends Block {
    protected TransparentBlock(Block.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldNotRender(BlockState blockState, BlockState blockState2, Direction direction) {
        return blockState2.getBlock() == this ? true : super.shouldNotRender(blockState, blockState2, direction);
    }
}

