package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.block.entity.BlockEntity;

class ActualBlockDataValueProvider implements Callable {
    ActualBlockDataValueProvider(BlockEntity var1) {
        this.blockEntity = var1;
    }

    public String call() {
        int var1 = this.blockEntity.world.getBlockData(this.blockEntity.x, this.blockEntity.y, this.blockEntity.z);
        if (var1 < 0) {
            return "Unknown? (Got " + var1 + ")";
        }

        String var2 = String.format("%4s", Integer.toBinaryString(var1)).replace(" ", "0");
        return String.format("%1$d / 0x%1$X / 0b%2$s", var1, var2);
    }
}

