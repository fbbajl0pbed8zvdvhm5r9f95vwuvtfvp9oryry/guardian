package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class BlockPredicate implements Predicate<BlockState> {
    private final Block block;

    public BlockPredicate(Block block) {
        this.block = block;
    }

    public static BlockPredicate of(Block block) {
        return new BlockPredicate(block);
    }

    public boolean test(@Nullable BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState != null && blockState.getBlock() == this.block;
    }
}

