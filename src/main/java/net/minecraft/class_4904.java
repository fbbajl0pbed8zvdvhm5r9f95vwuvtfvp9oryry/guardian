package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;

final class class_4904 implements Callable {
    class_4904(BlockPos var1) {
        this.field_11423 = var1;
    }

    public String call() {
        return CrashReportSection.addBlockData(this.field_11423);
    }
}

