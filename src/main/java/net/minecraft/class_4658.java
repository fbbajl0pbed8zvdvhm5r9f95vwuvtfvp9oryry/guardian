package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.pattern.CachedBlockPosition;

final class class_4658 implements Predicate {
    public boolean apply(CachedBlockPosition var1) {
        return var1.getBlockState().getBlock() == Blocks.SKULL
            && var1.getBlockEntity() instanceof SkullBlockEntity
            && ((SkullBlockEntity)var1.getBlockEntity()).getSkullType() == 1;
    }
}

