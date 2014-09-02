package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;

class class_4669 implements Callable {
    class_4669(BlockEntity var1) {
        this.field_5666 = var1;
    }

    public String call() {
        BlockState var1 = this.field_5666.world.getBlockState(this.field_5666.pos);
        int var2 = var1.getBlock().getData(var1);
        if (var2 < 0) {
            return "Unknown? (Got " + var2 + ")";
        }

        String var3 = String.format("%4s", Integer.toBinaryString(var2)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", var2, var3);
    }
}

