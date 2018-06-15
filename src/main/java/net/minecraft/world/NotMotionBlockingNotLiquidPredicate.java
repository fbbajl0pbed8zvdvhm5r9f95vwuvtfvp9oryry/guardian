package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class NotMotionBlockingNotLiquidPredicate implements Predicate<BlockState> {
    private static final NotMotionBlockingNotLiquidPredicate INSTANCE = new NotMotionBlockingNotLiquidPredicate();

    public boolean test(@Nullable BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState != null && !blockState.getMaterial().blocksMovement() && blockState.getFluidState().isEmpty();
    }

    public static NotMotionBlockingNotLiquidPredicate getInstance() {
        return INSTANCE;
    }
}

