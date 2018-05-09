package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;

@Environment(EnvType.CLIENT)
public class RealmsBufferBuilder {
    private BufferBuilder f_93408902;

    public RealmsBufferBuilder(BufferBuilder bufferBuilder) {
        this.f_93408902 = bufferBuilder;
    }
}

