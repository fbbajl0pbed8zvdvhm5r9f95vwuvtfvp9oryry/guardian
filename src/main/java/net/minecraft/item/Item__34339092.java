package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.WallBlock__Variant;

final class Item__34339092 implements Function {
    public String apply(ItemStack var1) {
        return WallBlock__Variant.byId(var1.getMetadata()).getName();
    }
}

