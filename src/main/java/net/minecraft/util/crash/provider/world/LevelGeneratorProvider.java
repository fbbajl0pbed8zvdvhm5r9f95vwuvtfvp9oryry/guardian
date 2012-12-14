package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelGeneratorProvider implements Callable {
    LevelGeneratorProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return String.format(
            "ID %02d - %s, ver %d. Features enabled: %b",
            LevelProperties.method_4129(this.properties).getId(),
            LevelProperties.method_4129(this.properties).getName(),
            LevelProperties.method_4129(this.properties).getVersion(),
            LevelProperties.method_4132(this.properties)
        );
    }
}

