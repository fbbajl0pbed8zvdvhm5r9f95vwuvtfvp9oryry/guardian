package net.minecraft.block.entity;

import java.util.concurrent.Callable;

class BlockEntity__42200068 implements Callable<String> {
    BlockEntity__42200068(BlockEntity var1) {
        this.f_42622226 = var1;
    }

    public String call() {
        int var1 = this.f_42622226.world.getBlockMetadata(this.f_42622226.x, this.f_42622226.y, this.f_42622226.z);
        if (var1 < 0) {
            return "Unknown? (Got " + var1 + ")";
        }

        String var2 = String.format("%4s", Integer.toBinaryString(var1)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", var1, var2);
    }
}

