package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexBufferUploader extends BufferUploader {
    private VertexBuffer buffer = null;

    @Override
    public void end(BufferBuilder var1) {
        var1.clear();
        this.buffer.upload(var1.getBuffer());
    }

    public void setBuffer(VertexBuffer var1) {
        this.buffer = var1;
    }
}

