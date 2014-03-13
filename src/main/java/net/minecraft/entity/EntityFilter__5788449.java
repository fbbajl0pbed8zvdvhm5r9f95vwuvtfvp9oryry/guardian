package net.minecraft.entity;

import com.google.common.base.Predicate;
import net.minecraft.inventory.Inventory;

final class EntityFilter__5788449 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof Inventory && var1.isAlive();
    }
}

