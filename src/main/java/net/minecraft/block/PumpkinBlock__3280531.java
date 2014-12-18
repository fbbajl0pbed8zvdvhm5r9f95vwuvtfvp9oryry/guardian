package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.state.BlockState;

final class PumpkinBlock__3280531 implements Predicate {
    public boolean apply(BlockState var1) {
        return var1 != null && (var1.getBlock() == Blocks.PUMPKIN || var1.getBlock() == Blocks.LIT_PUMPKIN);
    }
}

