package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;

class World__5791946 implements Callable {
    World__5791946(World var1, int var2, int var3) {
        this.f_5500189 = var1;
        this.f_8056976 = var2;
        this.f_9286204 = var3;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_8056976, 0, this.f_9286204);
    }
}

