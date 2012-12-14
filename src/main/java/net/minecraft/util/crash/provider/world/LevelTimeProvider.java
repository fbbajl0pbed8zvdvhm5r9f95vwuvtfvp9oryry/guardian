package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelTimeProvider implements Callable {
    LevelTimeProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return String.format("%d game time, %d day time", LevelProperties.method_4138(this.properties), LevelProperties.method_4139(this.properties));
    }
}

