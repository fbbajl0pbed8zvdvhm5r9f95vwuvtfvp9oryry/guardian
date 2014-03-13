package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;

class SkeletonEntity__9397884 implements Predicate {
    SkeletonEntity__9397884(SkeletonEntity var1) {
        this.f_8621424 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof WolfEntity;
    }
}

