package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.SandstoneBlock__Type;

final class Item__69894031 implements Function {
    public String apply(ItemStack var1) {
        return SandstoneBlock__Type.byId(var1.getMetadata()).getName();
    }
}

