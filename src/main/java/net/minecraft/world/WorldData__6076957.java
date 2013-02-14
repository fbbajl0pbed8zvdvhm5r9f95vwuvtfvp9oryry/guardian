package net.minecraft.world;

import java.util.concurrent.Callable;

class WorldData__6076957 implements Callable<String> {
    WorldData__6076957(WorldData var1) {
        this.f_5575627 = var1;
    }

    public String call() {
        return String.format(
            "Game mode: %s (ID %d). Hardcore: %b. Cheats: %b",
            WorldData.m_3955648(this.f_5575627).getKey(),
            WorldData.m_3955648(this.f_5575627).getId(),
            WorldData.m_3156191(this.f_5575627),
            WorldData.m_4259124(this.f_5575627)
        );
    }
}

