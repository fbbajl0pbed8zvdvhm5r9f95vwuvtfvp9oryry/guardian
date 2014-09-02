package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.block.enums.RailShape;

final class class_4628 implements Predicate {
    public boolean apply(RailShape var1) {
        return var1 != RailShape.NORTH_EAST && var1 != RailShape.NORTH_WEST && var1 != RailShape.SOUTH_EAST && var1 != RailShape.SOUTH_WEST;
    }
}

