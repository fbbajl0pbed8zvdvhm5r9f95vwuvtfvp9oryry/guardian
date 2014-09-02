package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class class_4704 implements Callable {
    class_4704(Biome var1) {
        this.field_10234 = var1;
    }

    public String call() {
        return String.valueOf(this.field_10234);
    }
}

