package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.util.math.Direction;

final class HopperBlock__35666812 implements Predicate {
    public boolean apply(Direction var1) {
        return var1 != Direction.UP;
    }
}

