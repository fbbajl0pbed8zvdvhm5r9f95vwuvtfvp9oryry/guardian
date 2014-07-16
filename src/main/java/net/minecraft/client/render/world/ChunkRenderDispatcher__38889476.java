package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class ChunkRenderDispatcher__38889476 implements Runnable {
    ChunkRenderDispatcher__38889476(ChunkRenderDispatcher var1, ChunkCompileTask var2) {
        this.f_87988968 = var1;
        this.f_57418142 = var2;
    }

    @Override
    public void run() {
        ChunkRenderDispatcher.m_14613296(this.f_87988968).remove(this.f_57418142);
    }
}

