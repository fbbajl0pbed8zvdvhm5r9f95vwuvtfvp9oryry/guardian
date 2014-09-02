package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class class_4604 implements Callable {
    class_4604(World var1, BlockPos var2) {
        this.field_7176 = var1;
        this.field_9215 = var2;
    }

    public String call() {
        return CrashReportSection.addBlockData(this.field_9215);
    }
}

