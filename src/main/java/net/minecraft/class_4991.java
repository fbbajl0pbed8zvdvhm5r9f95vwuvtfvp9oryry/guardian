package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.passive.OcelotEntity;

class class_4991 implements Predicate {
    class_4991(CreeperEntity var1) {
        this.field_22423 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof OcelotEntity;
    }
}

