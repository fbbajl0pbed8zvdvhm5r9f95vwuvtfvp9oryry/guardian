package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;

class World__74853010 implements Callable {
    World__74853010(World var1, int var2, int var3) {
        this.f_86439666 = var1;
        this.f_40384466 = var2;
        this.f_65267435 = var3;
    }

    public String call() {
        return CrashReportCategory.formatPosition(this.f_40384466, 0, this.f_65267435);
    }
}

