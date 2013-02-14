package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__85761579 implements Callable<String> {
    WorldData__85761579(WorldData var1) {
        this.f_69693825 = var1;
    }

    public String call() {
        return String.valueOf(WorldData.m_46281154(this.f_69693825));
    }
}

