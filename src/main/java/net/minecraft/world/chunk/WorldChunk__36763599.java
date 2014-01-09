package net.minecraft.world.chunk;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class WorldChunk__36763599 implements Callable {
    WorldChunk__36763599(WorldChunk var1, BlockPos var2) {
        this.f_92039001 = var1;
        this.f_94600003 = var2;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_94600003);
    }
}

