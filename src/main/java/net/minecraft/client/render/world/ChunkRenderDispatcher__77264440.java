package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ChunkRenderDispatcher__77264440 implements Runnable {
    ChunkRenderDispatcher__77264440(ChunkRenderDispatcher var1, ChunkCompileTask var2) {
        this.f_51552706 = var1;
        this.f_35006925 = var2;
    }

    @Override
    public void run() {
        ChunkRenderDispatcher.m_14613296(this.f_51552706).remove(this.f_35006925);
    }
}

