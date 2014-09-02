package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4714 implements Callable {
    class_4714(LevelProperties var1) {
        this.field_4996 = var1;
    }

    public String call() {
        return String.format(
            "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b",
            LevelProperties.method_4146(this.field_4996).getGameModeName(),
            LevelProperties.method_4146(this.field_4996).getGameModeId(),
            LevelProperties.method_4147(this.field_4996),
            LevelProperties.method_4148(this.field_4996)
        );
    }
}

