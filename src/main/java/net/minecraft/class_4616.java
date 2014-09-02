package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.PlayerSelector;

final class class_4616 implements Predicate {
    class_4616(int var1, int var2) {
        this.field_11869 = var1;
        this.field_11870 = var2;
    }

    public boolean apply(Entity var1) {
        int var2 = PlayerSelector.method_10854((int)Math.floor(var1.yaw));
        return this.field_11869 > this.field_11870
            ? var2 >= this.field_11869 || var2 <= this.field_11870
            : var2 >= this.field_11869 && var2 <= this.field_11870;
    }
}

