package net.minecraft.world.biome.layer;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class Layer__52146586 implements Callable {
    Layer__52146586(int var1) {
        this.f_32161317 = var1;
    }

    public String call() {
        return String.valueOf(Biome.BY_ID[this.f_32161317]);
    }
}

