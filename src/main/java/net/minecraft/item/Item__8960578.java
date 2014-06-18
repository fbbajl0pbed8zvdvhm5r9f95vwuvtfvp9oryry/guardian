package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.PrismarineBlock__Variant;

final class Item__8960578 implements Function {
    public String apply(ItemStack var1) {
        return PrismarineBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

