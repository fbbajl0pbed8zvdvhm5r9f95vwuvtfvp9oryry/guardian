package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4711 implements Callable {
    class_4711(LevelProperties var1) {
        this.field_4993 = var1;
    }

    public String call() {
        return String.valueOf(LevelProperties.method_4140(this.field_4993));
    }
}

