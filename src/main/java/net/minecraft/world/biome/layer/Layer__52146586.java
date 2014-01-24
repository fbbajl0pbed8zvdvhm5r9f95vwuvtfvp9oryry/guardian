package net.minecraft.world.biome.layer;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class Layer__52146586 implements Callable {
    Layer__52146586(Biome var1) {
        this.biomeId = var1;
    }

    public String call() {
        return String.valueOf(this.biomeId);
    }
}

