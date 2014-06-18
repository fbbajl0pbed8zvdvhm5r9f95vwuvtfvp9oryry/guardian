package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.math.BlockPos;

final class CrashReportCategory__6262092 implements Callable {
    CrashReportCategory__6262092(BlockPos var1) {
        this.f_2413428 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_2413428);
    }
}

