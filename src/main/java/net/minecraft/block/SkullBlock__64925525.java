package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.pattern.BlockPointer;

final class SkullBlock__64925525 implements Predicate {
    public boolean apply(BlockPointer var1) {
        return var1.getState().getBlock() == Blocks.SKULL
            && var1.getBlockEntity() instanceof SkullBlockEntity
            && ((SkullBlockEntity)var1.getBlockEntity()).getType() == 1;
    }
}

