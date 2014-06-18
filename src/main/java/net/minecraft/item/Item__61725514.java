package net.minecraft.item;

import com.google.common.base.Function;
import net.minecraft.block.SpongeBlock;

final class Item__61725514 implements Function {
    public String apply(ItemStack var1) {
        return SpongeBlock.isWet(var1.getMetadata()) ? "wet" : "dry";
    }
}

