package net.minecraft.block.pattern;

import com.google.common.base.Predicate;

final class BlockPointer__57933502 implements Predicate {
    BlockPointer__57933502(Predicate var1) {
        this.f_38173222 = var1;
    }

    public boolean apply(BlockPointer var1) {
        return var1 != null && this.f_38173222.apply(var1.getState());
    }
}

