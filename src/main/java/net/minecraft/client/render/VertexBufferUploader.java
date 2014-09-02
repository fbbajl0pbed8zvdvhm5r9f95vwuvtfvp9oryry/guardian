package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class VertexBufferUploader extends BufferRenderer {
    private VertexBuffer buffer = null;

    @Override
    public int method_9763(BufferBuilder var1, int var2) {
        var1.reset();
        this.buffer.method_10329(var1.getByteBuffer(), var1.method_9757());
        return var2;
    }

    public void setBuffer(VertexBuffer var1) {
        this.buffer = var1;
    }
}

