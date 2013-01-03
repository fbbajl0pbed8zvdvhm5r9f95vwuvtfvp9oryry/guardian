package net.minecraft.block.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.inventory.Inventory;

final class HopperBlockEntity__9131040 implements EntityFilter {
    @Override
    public boolean apply(Entity var1) {
        return var1 instanceof Inventory;
    }
}

