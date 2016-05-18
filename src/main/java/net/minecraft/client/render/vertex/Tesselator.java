package net.minecraft.client.render.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Tesselator {
    private final BufferBuilder bufferBuilder;
    private final BufferUploader uploader = new BufferUploader();
    private static final Tesselator INSTANCE = new Tesselator(2097152);

    public static Tesselator getInstance() {
        return INSTANCE;
    }

    public Tesselator(int i) {
        this.bufferBuilder = new BufferBuilder(i);
    }

    public void end() {
        this.bufferBuilder.end();
        this.uploader.end(this.bufferBuilder);
    }

    public BufferBuilder getBuffer() {
        return this.bufferBuilder;
    }
}

