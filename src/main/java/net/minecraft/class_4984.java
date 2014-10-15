package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

class class_4984 implements Predicate {
    class_4984(LivingEntity var1) {
        this.field_11914 = var1;
    }

    public boolean apply(Entity var1) {
        return var1.isPushable();
    }
}

