package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelSeedProvider implements Callable {
    LevelSeedProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return String.valueOf(this.properties.getSeed());
    }
}

