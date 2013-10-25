package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class class_1787 implements Callable {
    class_1787(int var1) {
        this.field_7602 = var1;
    }

    public String call() {
        return String.valueOf(Biome.byId(this.field_7602));
    }
}

