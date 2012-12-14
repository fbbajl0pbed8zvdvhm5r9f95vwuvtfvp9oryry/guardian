package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;

final class BlockLocationProvider implements Callable {
    BlockLocationProvider(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public String call() {
        return CrashReportSection.createPositionStringInt(this.x, this.y, this.z);
    }
}

