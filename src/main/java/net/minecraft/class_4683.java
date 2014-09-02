package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

class class_4683 implements Callable {
    class_4683(Chunk var1, BlockPos var2) {
        this.field_9948 = var1;
        this.field_9947 = var2;
    }

    public String call() {
        return CrashReportSection.addBlockData(this.field_9947);
    }
}

