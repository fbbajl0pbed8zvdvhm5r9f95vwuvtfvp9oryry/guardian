package net.minecraft.entity.living.mob.passive.animal.tameable;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;

class OcelotEntity__6603455 implements Predicate {
    OcelotEntity__6603455(OcelotEntity var1) {
        this.f_8045771 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof PlayerEntity;
    }
}

