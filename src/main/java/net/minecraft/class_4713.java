package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4713 implements Callable {
    class_4713(LevelProperties var1) {
        this.field_4995 = var1;
    }

    public String call() {
        return String.format(
            "Rain time: %d (now: %b), thunder time: %d (now: %b)",
            LevelProperties.method_4142(this.field_4995),
            LevelProperties.method_4143(this.field_4995),
            LevelProperties.method_4144(this.field_4995),
            LevelProperties.method_4145(this.field_4995)
        );
    }
}

