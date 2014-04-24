package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.FlowerBlock__Group;
import net.minecraft.block.FlowerBlock__Type;

final class Item__27083736 implements Function {
    public String apply(ItemStack var1) {
        return FlowerBlock__Type.byId(FlowerBlock__Group.RED, var1.getMetadata()).getName();
    }
}

