package net.minecraft.block;

import com.google.common.base.Predicate;

final class DetectorRailBlock__48902148 implements Predicate {
    public boolean apply(AbstractRailBlock__Shape var1) {
        return var1 != AbstractRailBlock__Shape.NORTH_EAST
            && var1 != AbstractRailBlock__Shape.NORTH_WEST
            && var1 != AbstractRailBlock__Shape.SOUTH_EAST
            && var1 != AbstractRailBlock__Shape.SOUTH_WEST;
    }
}

