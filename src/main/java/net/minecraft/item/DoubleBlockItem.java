package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class DoubleBlockItem extends BlockItem {
    public DoubleBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        blockPlaceContext.getWorld().setBlockState(blockPlaceContext.getPos().up(), Blocks.AIR.defaultState(), 27);
        return super.placeBlock(blockPlaceContext, blockState);
    }
}

