package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.state.BlockState;

public class PackedIceBlock extends Block {
    public PackedIceBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return 0;
    }
}

