package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GlassPaneBlock extends IronBarsBlock {
    protected GlassPaneBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.AIR;
    }
}

