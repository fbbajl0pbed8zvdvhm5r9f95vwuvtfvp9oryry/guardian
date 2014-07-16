package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ChunkRenderDispatcher__3150924 implements Runnable {
    ChunkRenderDispatcher__3150924(ChunkRenderDispatcher var1, ChunkCompileTask var2) {
        this.f_2474374 = var1;
        this.f_7708015 = var2;
    }

    @Override
    public void run() {
        ChunkRenderDispatcher.m_1020049(this.f_2474374).remove(this.f_7708015);
    }
}

