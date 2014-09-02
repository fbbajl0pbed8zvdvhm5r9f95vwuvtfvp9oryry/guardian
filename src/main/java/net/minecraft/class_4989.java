package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.player.PlayerEntity;

class class_4989 implements Predicate {
    class_4989(OcelotEntity var1) {
        this.field_22421 = var1;
    }

    public boolean apply(Entity var1) {
        return var1 instanceof PlayerEntity;
    }
}

