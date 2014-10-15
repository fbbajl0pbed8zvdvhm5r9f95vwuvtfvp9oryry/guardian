package net.minecraft.entity.living;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

class LivingEntity__4685640 implements Predicate {
    LivingEntity__4685640(LivingEntity var1) {
        this.f_7921339 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.isPushable();
    }
}

