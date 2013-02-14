package net.minecraft.world;

import java.util.concurrent.Callable;

class World__76511190 implements Callable<String> {
    World__76511190(World var1) {
        this.f_63058228 = var1;
    }

    public String call() {
        return this.f_63058228.chunkSource.getDebugInfo();
    }
}

