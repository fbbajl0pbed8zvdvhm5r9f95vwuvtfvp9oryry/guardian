package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.WolfEntity;

class class_4537 implements Predicate {
    class_4537(WolfEntity var1) {
        this.field_12014 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof SheepEntity || var1 instanceof RabbitEntity;
    }
}

