package net.minecraft.item;

import com.google.common.base.Function;

class VariantBlockItem__58481355 implements Function {
    VariantBlockItem__58481355(String[] var1) {
        this.f_39648753 = var1;
    }

    public String apply(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= this.f_39648753.length) {
            var2 = 0;
        }

        return this.f_39648753[var2];
    }
}

