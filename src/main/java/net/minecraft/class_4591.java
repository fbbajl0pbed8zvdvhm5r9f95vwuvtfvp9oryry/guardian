package net.minecraft;

import com.google.common.base.Function;
import net.minecraft.item.ItemStack;

final class class_4591 implements Function {
    public String apply(ItemStack var1) {
        return (var1.getData() & 1) == 1 ? "wet" : "dry";
    }
}

