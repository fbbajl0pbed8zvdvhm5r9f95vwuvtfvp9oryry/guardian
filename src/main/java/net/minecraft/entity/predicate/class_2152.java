package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;

final class class_2152 implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1.isAlive() && var1.rider == null && var1.vehicle == null;
    }
}

