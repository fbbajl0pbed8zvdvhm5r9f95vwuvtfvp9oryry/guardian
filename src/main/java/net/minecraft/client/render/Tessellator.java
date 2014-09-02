package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Tessellator {
    private BufferBuilder buffer;
    private BufferRenderer renderer = new BufferRenderer();
    private static final Tessellator INSTANCE = new Tessellator(2097152);

    public static Tessellator getInstance() {
        return INSTANCE;
    }

    public Tessellator(int var1) {
        this.buffer = new BufferBuilder(var1);
    }

    public int method_9927() {
        return this.renderer.method_9763(this.buffer, this.buffer.method_9752());
    }

    public BufferBuilder getBuffer() {
        return this.buffer;
    }
}

