package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.HorseBaseEntity;

final class class_4534 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof HorseBaseEntity && ((HorseBaseEntity)var1).isReadyToBreed();
    }
}

