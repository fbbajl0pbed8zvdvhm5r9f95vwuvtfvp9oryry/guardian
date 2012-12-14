package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelWeatherProvider implements Callable {
    LevelWeatherProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return String.format(
            "Rain time: %d (now: %b), thunder time: %d (now: %b)",
            LevelProperties.method_4142(this.properties),
            LevelProperties.method_4143(this.properties),
            LevelProperties.method_4144(this.properties),
            LevelProperties.method_4145(this.properties)
        );
    }
}

