package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class WorldRenderer__8779800 implements Callable {
    WorldRenderer__8779800(WorldRenderer var1, RenderChunk var2) {
        this.f_9946706 = var1;
        this.f_8148903 = var2;
    }

    public String call() {
        return String.format("%d, %d, %d", this.f_8148903.originX, this.f_8148903.originY, this.f_8148903.originZ);
    }
}

