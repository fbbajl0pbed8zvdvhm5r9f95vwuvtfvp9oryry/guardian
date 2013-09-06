package net.minecraft.world.biome.layer;

import java.util.concurrent.Callable;
import net.minecraft.world.biome.Biome;

final class Layer__5619546 implements Callable {
    Layer__5619546(int var1) {
        this.f_0008627 = var1;
    }

    public String call() {
        return String.valueOf(Biome.BY_ID[this.f_0008627]);
    }
}

