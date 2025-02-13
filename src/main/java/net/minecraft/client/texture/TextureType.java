package net.minecraft.client.texture;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TextureType {
    RGBA8(32856, 6408, 5121),
    RED8(33321, 6403, 5121),
    DEPTH32(33191, 6402, 5126);

    private final int glId;
    private final int formatId;
    private final int glType;

    TextureType(final int glId, final int formatId, final int glType) {
        this.glId = glId;
        this.formatId = formatId;
        this.glType = glType;
    }

    int glId() {
        return this.glId;
    }

    int formatId() {
        return this.formatId;
    }

    int glType() {
        return this.glType;
    }
}

