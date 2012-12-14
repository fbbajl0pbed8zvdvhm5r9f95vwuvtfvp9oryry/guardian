package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelGeneratorOptionsProvider implements Callable {
    LevelGeneratorOptionsProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return LevelProperties.method_4133(this.properties);
    }
}

