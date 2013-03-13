package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;

final class ValidEntityPredicate implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1.isAlive();
    }
}

