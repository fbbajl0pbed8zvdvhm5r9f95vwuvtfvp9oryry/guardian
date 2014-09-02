package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

class class_4682 implements Callable {
    class_4682(Chunk var1, int var2, int var3, int var4) {
        this.field_7508 = var1;
        this.field_7505 = var2;
        this.field_7506 = var3;
        this.field_7507 = var4;
    }

    public String call() {
        return CrashReportSection.addBlockData(
            new BlockPos(this.field_7508.chunkX * 16 + this.field_7505, this.field_7506, this.field_7508.chunkZ * 16 + this.field_7507)
        );
    }
}

