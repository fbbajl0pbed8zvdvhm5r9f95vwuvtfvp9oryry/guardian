package net.minecraft.client.gl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum GlBufferTarget {
    VERTICES,
    INDICES,
    PIXEL_PACK,
    COPY_READ,
    COPY_WRITE,
    PIXEL_UNPACK,
    UNIFORM;
}

