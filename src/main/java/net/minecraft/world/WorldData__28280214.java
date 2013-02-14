package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__28280214 implements Callable<String> {
    WorldData__28280214(WorldData var1) {
        this.f_25032664 = var1;
    }

    public String call() {
        return WorldData.m_39711676(this.f_25032664);
    }
}

