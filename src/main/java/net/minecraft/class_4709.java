package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.level.LevelProperties;

class class_4709 implements Callable {
    class_4709(LevelProperties var1) {
        this.field_4991 = var1;
    }

    public String call() {
        return CrashReportSection.createPositionString(
            LevelProperties.method_4134(this.field_4991), LevelProperties.method_4135(this.field_4991), LevelProperties.method_4137(this.field_4991)
        );
    }
}

