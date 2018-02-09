package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class NotMotionBlockingPredicate implements Predicate<BlockState> {
    private static final NotMotionBlockingPredicate INSTANCE = new NotMotionBlockingPredicate();

    public boolean test(@Nullable BlockState blockState, BlockView blockView, BlockPos blockPos) {
        Material material = blockState.getMaterial();
        return blockState != null && !material.blocksMovement() && !material.isLiquid();
    }

    public static NotMotionBlockingPredicate getInstance() {
        return INSTANCE;
    }
}

