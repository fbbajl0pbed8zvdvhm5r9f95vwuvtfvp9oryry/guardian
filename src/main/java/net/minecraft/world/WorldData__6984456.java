package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__6984456 implements Callable<String> {
    WorldData__6984456(WorldData var1) {
        this.f_8717834 = var1;
    }

    public String call() {
        return String.valueOf(WorldData.m_8556789(this.f_8717834));
    }
}

