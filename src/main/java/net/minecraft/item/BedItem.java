package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;

public class BedItem extends BlockItem {
    public BedItem(Block block) {
        super(block);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        return blockPlaceContext.getWorld().setBlockState(blockPlaceContext.getPos(), blockState, 26);
    }
}

