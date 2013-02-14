package net.minecraft.world;

import java.util.concurrent.Callable;

class World__2590521 implements Callable<String> {
    World__2590521(World var1) {
        this.f_1946675 = var1;
    }

    public String call() {
        return this.f_1946675.chunkSource.getDebugInfo();
    }
}

