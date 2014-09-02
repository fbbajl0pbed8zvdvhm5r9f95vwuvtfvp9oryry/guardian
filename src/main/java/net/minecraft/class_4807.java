package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.client.world.ChunkAssemblyHelper;

@Environment(EnvType.CLIENT)
class class_4807 implements Runnable {
    class_4807(ChunkBuilder var1, RenderLayer var2, BufferBuilder var3, BuiltChunk var4, ChunkAssemblyHelper var5) {
        this.field_11052 = var1;
        this.field_11048 = var2;
        this.field_11049 = var3;
        this.field_11050 = var4;
        this.field_11051 = var5;
    }

    @Override
    public void run() {
        this.field_11052.upload(this.field_11048, this.field_11049, this.field_11050, this.field_11051);
    }
}

