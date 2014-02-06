package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class WorldRenderer__6773785 implements Callable {
    WorldRenderer__6773785(WorldRenderer var1, RenderChunk var2) {
        this.f_4008419 = var1;
        this.f_6349496 = var2;
    }

    public String call() {
        return String.format("%d, %d, %d", this.f_6349496.originX, this.f_6349496.originY, this.f_6349496.originZ);
    }
}

