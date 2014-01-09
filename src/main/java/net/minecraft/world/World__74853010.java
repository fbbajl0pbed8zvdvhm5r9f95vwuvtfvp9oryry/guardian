package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class World__74853010 implements Callable {
    World__74853010(World var1, BlockPos var2) {
        this.f_86439666 = var1;
        this.f_15049153 = var2;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_15049153);
    }
}

