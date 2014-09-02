package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;

class class_4994 implements Predicate {
    class_4994(VillagerEntity var1) {
        this.field_22427 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof ZombieEntity;
    }
}

