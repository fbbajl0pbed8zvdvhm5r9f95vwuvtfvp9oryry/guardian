package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class LevelGameModeProvider implements Callable {
    LevelGameModeProvider(LevelProperties var1) {
        this.properties = var1;
    }

    public String call() {
        return String.format(
            "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b",
            LevelProperties.method_4146(this.properties).getGameModeName(),
            LevelProperties.method_4146(this.properties).getGameModeId(),
            LevelProperties.method_4147(this.properties),
            LevelProperties.method_4148(this.properties)
        );
    }
}

