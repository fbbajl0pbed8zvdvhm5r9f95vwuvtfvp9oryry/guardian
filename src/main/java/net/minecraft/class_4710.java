package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.level.LevelProperties;

class class_4710 implements Callable {
    class_4710(LevelProperties var1) {
        this.field_4992 = var1;
    }

    public String call() {
        return String.format("%d game time, %d day time", LevelProperties.method_4138(this.field_4992), LevelProperties.method_4139(this.field_4992));
    }
}

