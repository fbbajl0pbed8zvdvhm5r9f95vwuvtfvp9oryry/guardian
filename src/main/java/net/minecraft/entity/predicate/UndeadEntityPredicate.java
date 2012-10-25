package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.mob.MobEntity;

final class UndeadEntityPredicate implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1 instanceof MobEntity && ((MobEntity)var1).getEntityGroup() != EntityGroup.UNDEAD;
    }
}

