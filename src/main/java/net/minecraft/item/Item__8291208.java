package net.minecraft.item;

import com.google.common.base.Function;

final class Item__8291208 implements Function {
    public String apply(ItemStack var1) {
        return (var1.getMetadata() & 1) == 1 ? "wet" : "dry";
    }
}

