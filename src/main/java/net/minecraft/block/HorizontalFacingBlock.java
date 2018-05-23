package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.state.property.DirectionProperty;

public abstract class HorizontalFacingBlock extends Block {
    public static final DirectionProperty FACING = net.minecraft.state.property.Properties.HORIZONTAL_FACING;

    protected HorizontalFacingBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }
}

