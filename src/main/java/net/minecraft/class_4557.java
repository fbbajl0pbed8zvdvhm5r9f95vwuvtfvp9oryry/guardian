package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.util.PlayerSelector;

final class class_4557 implements Predicate {
    class_4557(int var1, int var2) {
        this.field_11871 = var1;
        this.field_11872 = var2;
    }

    public boolean apply(Entity var1) {
        int var2 = PlayerSelector.method_10854((int)Math.floor(var1.pitch));
        return this.field_11871 > this.field_11872
            ? var2 >= this.field_11871 || var2 <= this.field_11872
            : var2 >= this.field_11871 && var2 <= this.field_11872;
    }
}

