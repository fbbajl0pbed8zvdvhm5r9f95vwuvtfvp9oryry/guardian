package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;

class SkeletonEntity__11590245 implements Predicate {
    SkeletonEntity__11590245(SkeletonEntity var1) {
        this.f_51449486 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof WolfEntity;
    }
}

