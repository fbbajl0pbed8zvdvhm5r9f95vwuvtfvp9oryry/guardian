package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__3727036 implements Callable<String> {
    WorldData__3727036(WorldData var1) {
        this.f_8225648 = var1;
    }

    public String call() {
        return String.valueOf(this.f_8225648.getSeed());
    }
}

