package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;

final class class_4982 implements Predicate {
    public boolean apply(Entity var1) {
        return var1 instanceof Inventory && var1.isAlive();
    }
}

