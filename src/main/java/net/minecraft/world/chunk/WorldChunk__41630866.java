package net.minecraft.world.chunk;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class WorldChunk__41630866 implements Callable {
    WorldChunk__41630866(WorldChunk var1, BlockPos var2) {
        this.f_78520099 = var1;
        this.f_24193624 = var2;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_24193624);
    }
}

