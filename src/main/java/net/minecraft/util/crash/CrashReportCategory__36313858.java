package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
final class CrashReportCategory__36313858 implements Callable {
    CrashReportCategory__36313858(BlockPos var1) {
        this.f_07305601 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_07305601);
    }
}

