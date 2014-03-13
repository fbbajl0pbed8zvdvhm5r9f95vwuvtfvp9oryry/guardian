package net.minecraft.entity;

import com.google.common.base.Predicate;

final class EntityFilter__4665214 implements Predicate {
    public boolean apply(Entity var1) {
        return var1.isAlive() && var1.rider == null && var1.vehicle == null;
    }
}

