package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.math.BlockPos;

final class CrashReportCategory__44642056 implements Callable {
    CrashReportCategory__44642056(BlockPos var1) {
        this.f_60002551 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_60002551);
    }
}

