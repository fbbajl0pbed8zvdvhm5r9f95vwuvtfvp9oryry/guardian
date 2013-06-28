package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.LivingEntity;

final class UndeadEntityPredicate implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1 instanceof LivingEntity && ((LivingEntity)var1).getGroup() != EntityGroup.UNDEAD;
    }
}

