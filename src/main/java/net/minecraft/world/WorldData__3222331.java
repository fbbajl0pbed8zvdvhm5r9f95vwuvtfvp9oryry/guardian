package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;

class WorldData__3222331 implements Callable<String> {
    WorldData__3222331(WorldData var1) {
        this.f_0520197 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(WorldData.m_4729855(this.f_0520197), WorldData.m_6288214(this.f_0520197), WorldData.m_2437123(this.f_0520197));
    }
}

