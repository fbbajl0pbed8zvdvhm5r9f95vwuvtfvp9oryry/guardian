package net.minecraft.client.render.world;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class WorldRenderer__14597591 implements Callable {
    WorldRenderer__14597591(WorldRenderer var1, RenderChunk var2) {
        this.f_76317602 = var1;
        this.f_73569088 = var2;
    }

    public String call() {
        return String.format("%d, %d, %d", this.f_73569088.originX, this.f_73569088.originY, this.f_73569088.originZ);
    }
}

