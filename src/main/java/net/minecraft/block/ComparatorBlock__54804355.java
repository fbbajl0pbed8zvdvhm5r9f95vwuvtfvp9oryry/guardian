package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Direction;

class ComparatorBlock__54804355 implements Predicate {
    ComparatorBlock__54804355(ComparatorBlock var1, Direction var2) {
        this.f_14958328 = var1;
        this.f_29552416 = var2;
    }

    public boolean apply(Entity var1) {
        return var1 != null && var1.getHorizontalFacing() == this.f_29552416;
    }
}

