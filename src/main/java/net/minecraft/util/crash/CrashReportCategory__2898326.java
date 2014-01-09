package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.math.BlockPos;

final class CrashReportCategory__2898326 implements Callable {
    CrashReportCategory__2898326(BlockPos var1) {
        this.f_3314827 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_3314827);
    }
}

