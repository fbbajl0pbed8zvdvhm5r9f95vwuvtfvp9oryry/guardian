package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__18062868 implements Callable<String> {
    WorldData__18062868(WorldData var1) {
        this.f_03404513 = var1;
    }

    public String call() {
        return String.format(
            "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b",
            WorldData.m_17856661(this.f_03404513).getKey(),
            WorldData.m_17856661(this.f_03404513).getId(),
            WorldData.m_05532349(this.f_03404513),
            WorldData.m_68968902(this.f_03404513)
        );
    }
}

