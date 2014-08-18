package net.minecraft.entity.living.mob.passive.animal;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;

class RabbitEntity__6087773 implements Predicate {
    RabbitEntity__6087773(RabbitEntity var1) {
        this.f_6740827 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof WolfEntity;
    }
}

