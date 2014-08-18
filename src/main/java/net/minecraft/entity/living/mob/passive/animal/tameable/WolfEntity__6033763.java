package net.minecraft.entity.living.mob.passive.animal.tameable;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;

class WolfEntity__6033763 implements Predicate {
    WolfEntity__6033763(WolfEntity var1) {
        this.f_5423448 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof SheepEntity || var1 instanceof RabbitEntity;
    }
}

