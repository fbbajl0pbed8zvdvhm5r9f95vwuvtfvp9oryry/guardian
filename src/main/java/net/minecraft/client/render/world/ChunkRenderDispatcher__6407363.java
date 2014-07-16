package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ChunkRenderDispatcher__6407363 implements Runnable {
    ChunkRenderDispatcher__6407363(ChunkRenderDispatcher var1, ChunkCompileTask var2) {
        this.f_9690629 = var1;
        this.f_8813633 = var2;
    }

    @Override
    public void run() {
        ChunkRenderDispatcher.m_1020049(this.f_9690629).remove(this.f_8813633);
    }
}

