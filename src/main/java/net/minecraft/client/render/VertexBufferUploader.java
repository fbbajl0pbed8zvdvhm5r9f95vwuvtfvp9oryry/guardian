package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexBufferUploader extends BufferRenderer {
    private VertexBuffer buffer = null;

    @Override
    public void draw(BufferBuilder var1) {
        var1.reset();
        this.buffer.data(var1.getByteBuffer());
    }

    public void setBuffer(VertexBuffer var1) {
        this.buffer = var1;
    }
}

