package net.minecraft.entity.living.mob.passive.animal.tameable;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;

class OcelotEntity__12043182 implements Predicate {
    OcelotEntity__12043182(OcelotEntity var1) {
        this.f_37378870 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof PlayerEntity;
    }
}

