package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BufferBuilder__State {
    private final int[] buffer;
    private final int index;
    private final int vertexCount;
    private final VertexFormat format;

    public BufferBuilder__State(BufferBuilder var1, int[] var2, int var3, int var4, VertexFormat var5) {
        this.f_24098608 = var1;
        this.buffer = var2;
        this.index = var3;
        this.vertexCount = var4;
        this.format = var5;
    }

    public int[] getBuffer() {
        return this.buffer;
    }

    public int getIndex() {
        return this.index;
    }

    public int getVertexCount() {
        return this.vertexCount;
    }

    public VertexFormat getFormat() {
        return this.format;
    }
}

