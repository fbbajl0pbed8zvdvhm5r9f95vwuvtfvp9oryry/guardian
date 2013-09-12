package net.minecraft.world.biome.layer;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class Layer__26875692 implements Callable {
    Layer__26875692(int var1) {
        this.f_34670438 = var1;
    }

    public String call() {
        return String.valueOf(Biome.BY_ID[this.f_34670438]);
    }
}

