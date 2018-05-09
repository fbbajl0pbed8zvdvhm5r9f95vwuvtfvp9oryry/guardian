package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;

@Environment(EnvType.CLIENT)
public class RealmsBufferBuilder {
    private BufferBuilder f_7321008;

    public RealmsBufferBuilder(BufferBuilder bufferBuilder) {
        this.f_7321008 = bufferBuilder;
    }
}

