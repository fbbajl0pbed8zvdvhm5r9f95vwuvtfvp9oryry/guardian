package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;

final class class_4549 implements Predicate {
    class_4549(String var1, boolean var2) {
        this.field_11860 = var1;
        this.field_11861 = var2;
    }

    public boolean apply(Entity var1) {
        return EntityType.equals(var1, this.field_11860) != this.field_11861;
    }
}

