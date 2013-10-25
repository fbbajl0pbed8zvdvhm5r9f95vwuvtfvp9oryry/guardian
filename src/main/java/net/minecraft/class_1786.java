package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class class_1786 implements Callable {
    class_1786(int var1) {
        this.field_7601 = var1;
    }

    public String call() {
        return String.valueOf(Biome.byId(this.field_7601));
    }
}

