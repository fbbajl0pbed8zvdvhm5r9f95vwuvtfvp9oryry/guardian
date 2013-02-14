package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__1159255 implements Callable<String> {
    WorldData__1159255(WorldData var1) {
        this.f_4704852 = var1;
    }

    public String call() {
        return WorldData.m_1204649(this.f_4704852);
    }
}

