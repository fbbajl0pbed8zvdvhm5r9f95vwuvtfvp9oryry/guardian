package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TextureType {
    RGBA8(4),
    RED8(1),
    DEPTH32(4);

    private final int pixelSize;

    TextureType(final int glId) {
        this.pixelSize = glId;
    }

    public int getPixelSize() {
        return this.pixelSize;
    }

    public boolean isColor() {
        return this == RGBA8 || this == RED8;
    }

    public boolean isDepth() {
        return this == DEPTH32;
    }
}

