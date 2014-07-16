package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexBufferUploader extends BufferUploader {
    private VertexBuffer buffer = null;

    @Override
    public int end(BufferBuilder var1, int var2) {
        var1.clear();
        this.buffer.upload(var1.getBuffer(), var1.getLimit());
        return var2;
    }

    public void setBuffer(VertexBuffer var1) {
        this.buffer = var1;
    }
}

