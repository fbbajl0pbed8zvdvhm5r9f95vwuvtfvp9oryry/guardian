package net.minecraft.client.render.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.vertex.BufferBuilder;

@Environment(EnvType.CLIENT)
class ChunkRenderDispatcher__18371494 implements Runnable {
    ChunkRenderDispatcher__18371494(ChunkRenderDispatcher var1, BlockLayer var2, BufferBuilder var3, RenderChunk var4, CompiledChunk var5) {
        this.f_17511242 = var1;
        this.f_30212547 = var2;
        this.f_23943347 = var3;
        this.f_24525532 = var4;
        this.f_07609450 = var5;
    }

    @Override
    public void run() {
        this.f_17511242.upload(this.f_30212547, this.f_23943347, this.f_24525532, this.f_07609450);
    }
}

