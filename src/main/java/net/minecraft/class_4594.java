package net.minecraft;

import com.google.common.base.Function;
import net.minecraft.item.ItemStack;

class class_4594 implements Function {
    class_4594(String[] var1) {
        this.field_9150 = var1;
    }

    public String apply(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= this.field_9150.length) {
            var2 = 0;
        }

        return this.field_9150[var2];
    }
}

