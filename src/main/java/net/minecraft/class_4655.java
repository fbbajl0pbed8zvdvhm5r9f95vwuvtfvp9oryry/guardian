package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

final class class_4655 implements Predicate {
    public boolean apply(BlockState var1) {
        return var1 != null && (var1.getBlock() == Blocks.PUMPKIN || var1.getBlock() == Blocks.JACK_O_LANTERN);
    }
}

