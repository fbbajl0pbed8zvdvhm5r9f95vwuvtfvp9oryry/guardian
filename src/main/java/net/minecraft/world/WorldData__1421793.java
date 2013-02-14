package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__1421793 implements Callable<String> {
    WorldData__1421793(WorldData var1) {
        this.f_1187124 = var1;
    }

    public String call() {
        return String.format(
            "ID %02d - %s, ver %d. Features enabled: %b",
            WorldData.m_8092781(this.f_1187124).getId(),
            WorldData.m_8092781(this.f_1187124).getKey(),
            WorldData.m_8092781(this.f_1187124).getVersion(),
            WorldData.m_4319759(this.f_1187124)
        );
    }
}

