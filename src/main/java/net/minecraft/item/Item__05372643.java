package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.DirtBlock__Variant;

final class Item__05372643 implements Function {
    public String apply(ItemStack var1) {
        return DirtBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

