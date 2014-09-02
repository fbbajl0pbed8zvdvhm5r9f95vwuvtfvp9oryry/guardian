package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.WolfEntity;

class class_4990 implements Predicate {
    class_4990(RabbitEntity var1) {
        this.field_22422 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof WolfEntity;
    }
}

