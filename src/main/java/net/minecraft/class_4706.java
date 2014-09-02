package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4706 implements Callable {
    class_4706(LevelProperties var1) {
        this.field_4988 = var1;
    }

    public String call() {
        return String.valueOf(this.field_4988.getSeed());
    }
}

