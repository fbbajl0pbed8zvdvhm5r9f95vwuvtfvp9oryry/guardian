package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;

public class BedItem extends BlockItem {
    public BedItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        return blockPlaceContext.getWorld().setBlockState(blockPlaceContext.getPos(), blockState, 26);
    }
}

