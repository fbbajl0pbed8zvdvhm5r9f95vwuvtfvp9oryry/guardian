package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class Monster__38222375 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof Monster && !var1.isInvisible();
    }
}

