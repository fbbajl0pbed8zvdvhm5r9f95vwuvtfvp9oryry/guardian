package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.level.LevelProperties;

class LevelSpawnLocationProvider implements Callable {
    LevelSpawnLocationProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return CrashReportSection.createPositionStringInt(
            LevelProperties.method_4134(this.properties), LevelProperties.method_4135(this.properties), LevelProperties.method_4137(this.properties)
        );
    }
}

