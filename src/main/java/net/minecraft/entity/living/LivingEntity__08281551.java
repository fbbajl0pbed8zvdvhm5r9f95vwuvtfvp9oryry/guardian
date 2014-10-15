package net.minecraft.entity.living;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

class LivingEntity__08281551 implements Predicate {
    LivingEntity__08281551(LivingEntity var1) {
        this.f_31302684 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.isPushable();
    }
}

