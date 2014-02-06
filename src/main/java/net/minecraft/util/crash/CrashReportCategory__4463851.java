package net.minecraft.util.crash;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
final class CrashReportCategory__4463851 implements Callable {
    CrashReportCategory__4463851(BlockPos var1) {
        this.f_6710602 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_6710602);
    }
}

