package net.minecraft.item;

import com.google.common.base.Function;

class VariantBlockItem__5022798 implements Function {
    VariantBlockItem__5022798(String[] var1) {
        this.f_2438204 = var1;
    }

    public String apply(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= this.f_2438204.length) {
            var2 = 0;
        }

        return this.f_2438204[var2];
    }
}

