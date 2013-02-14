package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__54775284 implements Callable<String> {
    WorldData__54775284(WorldData var1) {
        this.f_18354305 = var1;
    }

    public String call() {
        return String.format("%d game time, %d day time", WorldData.m_39910374(this.f_18354305), WorldData.m_52749708(this.f_18354305));
    }
}

