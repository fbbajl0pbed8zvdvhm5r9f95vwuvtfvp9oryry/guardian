package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.minecraft.util.math.BlockPos;

final class CrashReportCategory__76938331 implements Callable {
    CrashReportCategory__76938331(BlockPos var1) {
        this.f_78506213 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_78506213);
    }
}

