package net.minecraft.world;

import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class NotLiquidPredicate implements Predicate<BlockState> {
    private static final NotLiquidPredicate INSTANCE = new NotLiquidPredicate();

    public boolean test(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState.getMaterial().isLiquid();
    }

    public static NotLiquidPredicate getInstance() {
        return INSTANCE;
    }
}

