package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.StoneBlock__Variant;

final class Item__29070181 implements Function {
    public String apply(ItemStack var1) {
        return StoneBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

