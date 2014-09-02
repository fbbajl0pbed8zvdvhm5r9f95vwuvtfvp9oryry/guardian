package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;

final class class_4544 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof Monster && !var1.isInvisible();
    }
}

