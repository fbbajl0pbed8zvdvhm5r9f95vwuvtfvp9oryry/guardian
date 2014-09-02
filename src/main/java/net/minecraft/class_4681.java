package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.block.pattern.CachedBlockPosition;

final class class_4681 implements Predicate {
    class_4681(Predicate var1) {
        this.field_9900 = var1;
    }

    public boolean apply(CachedBlockPosition var1) {
        return var1 != null && this.field_9900.apply(var1.getBlockState());
    }
}

