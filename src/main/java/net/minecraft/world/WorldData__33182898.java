package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__33182898 implements Callable<String> {
    WorldData__33182898(WorldData var1) {
        this.f_63068436 = var1;
    }

    public String call() {
        return String.valueOf(this.f_63068436.getSeed());
    }
}

