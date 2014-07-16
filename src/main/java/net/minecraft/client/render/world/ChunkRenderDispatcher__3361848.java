package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.vertex.BufferBuilder;

@Environment(EnvType.CLIENT)
class ChunkRenderDispatcher__3361848 implements Runnable {
    ChunkRenderDispatcher__3361848(ChunkRenderDispatcher var1, BlockLayer var2, BufferBuilder var3, RenderChunk var4, CompiledChunk var5) {
        this.f_2776900 = var1;
        this.f_7568934 = var2;
        this.f_7035728 = var3;
        this.f_4946340 = var4;
        this.f_6743692 = var5;
    }

    @Override
    public void run() {
        this.f_2776900.upload(this.f_7568934, this.f_7035728, this.f_4946340, this.f_6743692);
    }
}

