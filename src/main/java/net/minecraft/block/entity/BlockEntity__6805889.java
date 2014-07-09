package net.minecraft.block.entity;

import java.util.concurrent.Callable;
import net.minecraft.block.state.BlockState;

class BlockEntity__6805889 implements Callable {
    BlockEntity__6805889(BlockEntity var1) {
        this.f_4302471 = var1;
    }

    public String call() {
        BlockState var1 = this.f_4302471.world.getBlockState(this.f_4302471.pos);
        int var2 = var1.getBlock().getMetadataFromState(var1);
        if (var2 < 0) {
            return "Unknown? (Got " + var2 + ")";
        }

        String var3 = String.format("%4s", Integer.toBinaryString(var2)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", var2, var3);
    }
}

