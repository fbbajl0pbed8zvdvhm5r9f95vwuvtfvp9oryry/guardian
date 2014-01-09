package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;

class World__5791946 implements Callable {
    World__5791946(World var1, BlockPos var2) {
        this.f_5500189 = var1;
        this.f_8703393 = var2;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_8703393);
    }
}

