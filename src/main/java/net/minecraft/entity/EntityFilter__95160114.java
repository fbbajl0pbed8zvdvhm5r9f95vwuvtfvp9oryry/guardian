package net.minecraft.entity;

import com.google.common.base.Predicate;
import net.minecraft.inventory.Inventory;

final class EntityFilter__95160114 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof Inventory && var1.isAlive();
    }
}

