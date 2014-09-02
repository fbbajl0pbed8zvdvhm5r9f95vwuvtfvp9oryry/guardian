package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4708 implements Callable {
    class_4708(LevelProperties var1) {
        this.field_4990 = var1;
    }

    public String call() {
        return LevelProperties.method_4133(this.field_4990);
    }
}

