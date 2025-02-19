package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TextureType {
    RGBA8(32856, 6408, 5121, 4),
    RED8(33321, 6403, 5121, 1),
    DEPTH32(33191, 6402, 5126, 4);

    private final int glId;
    private final int formatId;
    private final int glType;
    private final int pixelSize;

    TextureType(final int glId, final int formatId, final int glType, final int size) {
        this.glId = glId;
        this.formatId = formatId;
        this.glType = glType;
        this.pixelSize = size;
    }

    int getGlId() {
        return this.glId;
    }

    int getFormatId() {
        return this.formatId;
    }

    int getGlType() {
        return this.glType;
    }

    public int getPixelSize() {
        return this.pixelSize;
    }
}

