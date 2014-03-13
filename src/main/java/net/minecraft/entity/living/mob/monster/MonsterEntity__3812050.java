package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

class MonsterEntity__3812050 implements Predicate {
    MonsterEntity__3812050(MonsterEntity var1) {
        this.f_2042174 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof CreeperEntity && ((CreeperEntity)var1).getFuseDirection() > 0;
    }
}

