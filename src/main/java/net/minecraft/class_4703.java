package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class class_4703 implements Callable {
    class_4703(Biome var1) {
        this.field_10233 = var1;
    }

    public String call() {
        return String.valueOf(this.field_10233);
    }
}

