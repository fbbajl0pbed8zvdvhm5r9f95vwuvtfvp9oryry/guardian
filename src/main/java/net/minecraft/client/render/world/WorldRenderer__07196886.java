package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class WorldRenderer__07196886 implements Callable {
    WorldRenderer__07196886(WorldRenderer var1, RenderChunk var2) {
        this.f_35993790 = var1;
        this.f_50016421 = var2;
    }

    public String call() {
        return String.format("%d, %d, %d", this.f_50016421.originX, this.f_50016421.originY, this.f_50016421.originZ);
    }
}

