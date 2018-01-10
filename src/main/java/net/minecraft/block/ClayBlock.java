package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ClayBlock extends Block {
    public ClayBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Items.CLAY_BALL;
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 4;
    }
}

