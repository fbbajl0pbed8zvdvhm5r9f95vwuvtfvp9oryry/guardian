package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__4750885 implements Callable<String> {
    WorldData__4750885(WorldData var1) {
        this.f_2517827 = var1;
    }

    public String call() {
        return String.format("%d game time, %d day time", WorldData.m_9394854(this.f_2517827), WorldData.m_3435655(this.f_2517827));
    }
}

