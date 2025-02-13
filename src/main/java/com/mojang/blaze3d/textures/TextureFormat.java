package com.mojang.blaze3d.textures;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TextureFormat {
    RGBA8(32856, 6408, 5121),
    RED8(33321, 6403, 5121),
    DEPTH32(33191, 6402, 5126);

    private final int internalId;
    private final int externalId;
    private final int type;

    TextureFormat(final int i, final int j, final int k) {
        this.internalId = i;
        this.externalId = j;
        this.type = k;
    }

    int glInternalFormatId() {
        return this.internalId;
    }

    int glExternalFormatId() {
        return this.externalId;
    }

    int glType() {
        return this.type;
    }
}

