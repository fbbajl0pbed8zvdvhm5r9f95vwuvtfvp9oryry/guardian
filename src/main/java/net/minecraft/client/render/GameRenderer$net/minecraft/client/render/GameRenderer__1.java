package net.minecraft.client.render.GameRenderer$net.minecraft.client.render;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.GameRenderer;

@Environment(EnvType.CLIENT)
class GameRenderer__1 implements Callable<String> {
    GameRenderer__1(GameRenderer var1) {
        this.f_7180151 = var1;
    }

    public String call() {
        return GameRenderer.m_4610196(this.f_7180151).screen.getClass().getCanonicalName();
    }
}

