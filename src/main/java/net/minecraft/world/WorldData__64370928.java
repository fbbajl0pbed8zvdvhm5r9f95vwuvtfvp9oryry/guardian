package net.minecraft.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportCategory;

class WorldData__64370928 implements Callable<String> {
    WorldData__64370928(WorldData var1) {
        this.f_38834393 = var1;
    }

    public String call() {
        return CrashReportCategory.formatPosition(
            WorldData.m_13761020(this.f_38834393), WorldData.m_92839955(this.f_38834393), WorldData.m_67599988(this.f_38834393)
        );
    }
}

