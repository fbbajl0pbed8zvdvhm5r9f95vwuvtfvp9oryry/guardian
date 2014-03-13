package net.minecraft.entity.living.mob.passive;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;

class VillagerEntity__37862438 implements Predicate {
    VillagerEntity__37862438(VillagerEntity var1) {
        this.f_87449202 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof ZombieEntity;
    }
}

