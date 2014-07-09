package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Direction;

class ComparatorBlock__7771090 implements Predicate {
    ComparatorBlock__7771090(ComparatorBlock var1, Direction var2) {
        this.f_1619068 = var1;
        this.f_9928970 = var2;
    }

    public boolean apply(Entity var1) {
        return var1 != null && var1.getHorizontalFacing() == this.f_9928970;
    }
}

