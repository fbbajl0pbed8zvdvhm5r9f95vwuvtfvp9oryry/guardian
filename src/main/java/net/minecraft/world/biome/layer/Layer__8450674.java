package net.minecraft.world.biome.layer;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class Layer__8450674 implements Callable {
    Layer__8450674(int var1) {
        this.f_0205050 = var1;
    }

    public String call() {
        return String.valueOf(Biome.BY_ID[this.f_0205050]);
    }
}

