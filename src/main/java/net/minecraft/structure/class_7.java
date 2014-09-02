package net.minecraft.structure;

import java.util.Random;
import net.minecraft.block.Blocks;

class class_7 extends class_35 {
    private class_7() {
    }

    @Override
    public void method_77(Random var1, int var2, int var3, int var4, boolean var5) {
        if (var1.nextFloat() < 0.4F) {
            this.field_10228 = Blocks.COBBLESTONE.getDefaultState();
        } else {
            this.field_10228 = Blocks.MOSSY_COBBLESTONE.getDefaultState();
        }
    }
}

