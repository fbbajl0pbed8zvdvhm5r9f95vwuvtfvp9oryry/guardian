package net.minecraft.entity.living.mob.passive;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;

class VillagerEntity__1485748 implements Predicate {
    VillagerEntity__1485748(VillagerEntity var1) {
        this.f_1263142 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof ZombieEntity;
    }
}

