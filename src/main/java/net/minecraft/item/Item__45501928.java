package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.DoublePlantBlock__Variant;

final class Item__45501928 implements Function {
    public String apply(ItemStack var1) {
        return DoublePlantBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

