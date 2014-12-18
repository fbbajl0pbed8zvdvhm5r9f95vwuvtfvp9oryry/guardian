package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BufferBuilder__State {
    private final int[] buffer;
    private final VertexFormat format;

    public BufferBuilder__State(BufferBuilder var1, int[] var2, VertexFormat var3) {
        this.f_24098608 = var1;
        this.buffer = var2;
        this.format = var3;
    }

    public int[] getBuffer() {
        return this.buffer;
    }

    public int getVertexCount() {
        return this.buffer.length / this.format.getIntSize();
    }

    public VertexFormat getFormat() {
        return this.format;
    }
}

