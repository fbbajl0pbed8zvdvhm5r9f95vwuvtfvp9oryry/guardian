package com.mojang.blaze3d.vertex;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Tessellator {
    private final BufferBuilder bufferBuilder;
    private final BufferUploader uploader = new BufferUploader();
    private static final Tessellator INSTANCE = new Tessellator(2097152);

    public static Tessellator getInstance() {
        return INSTANCE;
    }

    public Tessellator(int i) {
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

