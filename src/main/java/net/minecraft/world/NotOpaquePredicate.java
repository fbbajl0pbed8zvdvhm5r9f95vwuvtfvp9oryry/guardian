package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class NotOpaquePredicate implements Predicate<BlockState> {
    private static final NotOpaquePredicate INSTANCE = new NotOpaquePredicate();

    public boolean test(@Nullable BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState != null && blockState.getOpacity(blockView, blockPos) == 0;
    }

    public static NotOpaquePredicate getInstance() {
        return INSTANCE;
    }
}

