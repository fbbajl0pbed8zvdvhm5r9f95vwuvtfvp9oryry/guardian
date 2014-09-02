package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Direction;

class class_4627 implements Predicate {
    class_4627(ComparatorBlock var1, Direction var2) {
        this.field_9342 = var1;
        this.field_9341 = var2;
    }

    public boolean apply(Entity var1) {
        return var1 != null && var1.getHorizontalDirection() == this.field_9341;
    }
}

