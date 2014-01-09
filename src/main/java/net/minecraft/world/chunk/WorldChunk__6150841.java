package net.minecraft.world.chunk;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class WorldChunk__6150841 implements Callable {
    WorldChunk__6150841(WorldChunk var1, BlockPos var2) {
        this.f_0079615 = var1;
        this.f_5280998 = var2;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_5280998);
    }
}

