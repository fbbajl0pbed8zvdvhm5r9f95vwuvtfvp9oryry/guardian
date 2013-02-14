package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__1944834 implements Callable<String> {
    WorldData__1944834(WorldData var1) {
        this.f_9415933 = var1;
    }

    public String call() {
        return String.format(
            "Rain time: %d (now: %b), thunder time: %d (now: %b)",
            WorldData.m_1216562(this.f_9415933),
            WorldData.m_7478682(this.f_9415933),
            WorldData.m_5978671(this.f_9415933),
            WorldData.m_3618571(this.f_9415933)
        );
    }
}

