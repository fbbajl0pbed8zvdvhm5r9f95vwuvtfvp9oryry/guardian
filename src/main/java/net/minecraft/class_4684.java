package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

class class_4684 implements Callable {
    class_4684(Chunk var1, BlockPos var2) {
        this.field_9950 = var1;
        this.field_9949 = var2;
    }

    public String call() {
        return CrashReportSection.addBlockData(this.field_9949);
    }
}

