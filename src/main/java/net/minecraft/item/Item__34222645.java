package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.SandBlock__Variant;

final class Item__34222645 implements Function {
    public String apply(ItemStack var1) {
        return SandBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

