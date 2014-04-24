package net.minecraft.block;

import com.google.common.base.Predicate;
import net.minecraft.util.math.Direction;

final class TorchBlock__13746752 implements Predicate {
    public boolean apply(Direction var1) {
        return var1 != Direction.DOWN;
    }
}

