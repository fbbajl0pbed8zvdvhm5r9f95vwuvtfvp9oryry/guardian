package net.minecraft.entity.predicate;

import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;

final class InventoryEntityPredicate implements EntityPredicate {
    @Override
    public boolean test(Entity var1) {
        return var1 instanceof Inventory && var1.isAlive();
    }
}

