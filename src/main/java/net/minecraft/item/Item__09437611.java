package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.PlanksBlock__Variant;

final class Item__09437611 implements Function {
    public String apply(ItemStack var1) {
        return PlanksBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

