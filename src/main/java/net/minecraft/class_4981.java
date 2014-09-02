package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;

final class class_4981 implements Predicate {
    public boolean apply(Entity var1) {
        return var1.isAlive() && var1.rider == null && var1.vehicle == null;
    }
}

