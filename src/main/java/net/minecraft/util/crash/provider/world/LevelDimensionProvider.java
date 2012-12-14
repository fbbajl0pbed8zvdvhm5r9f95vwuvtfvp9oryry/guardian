package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelDimensionProvider implements Callable {
    LevelDimensionProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return String.valueOf(LevelProperties.method_4140(this.properties));
    }
}

