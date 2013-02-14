package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__38668081 implements Callable<String> {
    WorldData__38668081(WorldData var1) {
        this.f_98905285 = var1;
    }

    public String call() {
        return String.format(
            "Rain time: %d (now: %b), thunder time: %d (now: %b)",
            WorldData.m_33969451(this.f_98905285),
            WorldData.m_46142115(this.f_98905285),
            WorldData.m_08942545(this.f_98905285),
            WorldData.m_78986011(this.f_98905285)
        );
    }
}

