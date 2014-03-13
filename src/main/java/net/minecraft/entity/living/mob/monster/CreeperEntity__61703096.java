package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;

class CreeperEntity__61703096 implements Predicate {
    CreeperEntity__61703096(CreeperEntity var1) {
        this.f_23200251 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof OcelotEntity;
    }
}

