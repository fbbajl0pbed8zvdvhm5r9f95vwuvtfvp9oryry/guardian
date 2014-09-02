package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.passive.WolfEntity;

class class_4993 implements Predicate {
    class_4993(SkeletonEntity var1) {
        this.field_22426 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof WolfEntity;
    }
}

