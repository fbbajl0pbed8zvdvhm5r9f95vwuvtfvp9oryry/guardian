package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.InfestedBlock__Variant;

final class Item__7719052 implements Function {
    public String apply(ItemStack var1) {
        return InfestedBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

