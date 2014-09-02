package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.util.math.Direction;

final class class_4660 implements Predicate {
    public boolean apply(Direction var1) {
        return var1 != Direction.DOWN;
    }
}

