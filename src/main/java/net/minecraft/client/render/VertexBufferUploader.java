package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexBufferUploader extends BufferRenderer {
    private VertexBuffer buffer = null;

    @Override
    public void draw(BufferBuilder builder) {
        builder.reset();
        this.buffer.data(builder.getByteBuffer());
    }

    public void setBuffer(VertexBuffer buffer) {
        this.buffer = buffer;
    }
}

