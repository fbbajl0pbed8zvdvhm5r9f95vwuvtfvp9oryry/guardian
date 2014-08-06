package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.RedSandstoneBlock__Type;

final class Item__64538043 implements Function {
    public String apply(ItemStack var1) {
        return RedSandstoneBlock__Type.byId(var1.getMetadata()).getKey();
    }
}

