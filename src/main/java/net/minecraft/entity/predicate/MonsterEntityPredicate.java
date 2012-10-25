package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.Monster;

final class MonsterEntityPredicate implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1 instanceof Monster;
    }
}

