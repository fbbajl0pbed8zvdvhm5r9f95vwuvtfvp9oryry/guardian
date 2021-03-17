package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;

@Environment(EnvType.CLIENT)
class class_761$class_5972 {
    private final WorldRenderer.ChunkInfo[] field_29620;
    private final WorldRenderer.ChunkInfo[] field_29621;

    private class_761$class_5972(int i) {
        this.field_29620 = new WorldRenderer.ChunkInfo[i];
        this.field_29621 = new WorldRenderer.ChunkInfo[i];
    }

    private void method_34818() {
        System.arraycopy(this.field_29621, 0, this.field_29620, 0, this.field_29620.length);
    }

    public void method_34821(ChunkBuilder.BuiltChunk builtChunk, WorldRenderer.ChunkInfo chunkInfo) {
        this.field_29620[builtChunk.field_29641] = chunkInfo;
    }

    public WorldRenderer.ChunkInfo method_34820(ChunkBuilder.BuiltChunk builtChunk) {
        return this.field_29620[builtChunk.field_29641];
    }
}

