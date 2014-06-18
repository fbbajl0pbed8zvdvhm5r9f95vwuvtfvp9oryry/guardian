package net.minecraft.world.chunk;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class WorldChunk__2577635 implements Callable {
    WorldChunk__2577635(WorldChunk var1, BlockPos var2) {
        this.f_7981121 = var1;
        this.f_2221455 = var2;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_2221455);
    }
}

