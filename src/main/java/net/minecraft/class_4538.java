package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;

final class class_4538 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof LivingEntity && ((LivingEntity)var1).getGroup() != EntityGroup.UNDEAD;
    }
}

