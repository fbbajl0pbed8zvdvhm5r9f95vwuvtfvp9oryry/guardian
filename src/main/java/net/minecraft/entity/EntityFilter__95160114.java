package net.minecraft.entity;

import net.minecraft.inventory.Inventory;

final class EntityFilter__95160114 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof Inventory && var1.isAlive();
    }
}

