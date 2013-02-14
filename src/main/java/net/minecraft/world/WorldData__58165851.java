package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__58165851 implements Callable<String> {
    WorldData__58165851(WorldData var1) {
        this.f_17655782 = var1;
    }

    public String call() {
        return String.format(
            "ID %02d - %s, ver %d. Features enabled: %b",
            WorldData.m_13898404(this.f_17655782).getId(),
            WorldData.m_13898404(this.f_17655782).getKey(),
            WorldData.m_13898404(this.f_17655782).getVersion(),
            WorldData.m_56851413(this.f_17655782)
        );
    }
}

