package net.minecraft.block.entity;

import java.util.concurrent.Callable;

class BlockEntity__6805889 implements Callable<String> {
    BlockEntity__6805889(BlockEntity var1) {
        this.f_4302471 = var1;
    }

    public String call() {
        int var1 = this.f_4302471.world.getBlockMetadata(this.f_4302471.x, this.f_4302471.y, this.f_4302471.z);
        if (var1 < 0) {
            return "Unknown? (Got " + var1 + ")";
        }

        String var2 = String.format("%4s", Integer.toBinaryString(var1)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", var1, var2);
    }
}

