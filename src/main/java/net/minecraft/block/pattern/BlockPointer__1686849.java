package net.minecraft.block.pattern;

import com.google.common.base.Predicate;

final class BlockPointer__1686849 implements Predicate {
    BlockPointer__1686849(Predicate var1) {
        this.f_6262688 = var1;
    }

    public boolean apply(BlockPointer var1) {
        return var1 != null && this.f_6262688.apply(var1.getState());
    }
}

