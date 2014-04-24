package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.StonebrickBlock__Variant;

final class Item__05263166 implements Function {
    public String apply(ItemStack var1) {
        return StonebrickBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

